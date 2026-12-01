package com.example.betablockers;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;
public final class GoalCheck {

    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    private GoalCheck() {}

    public static class Progress {
        public int goal;          // 0 = no goal
        public int read;          // books completed since the goal was set
        public long deadline;     // 0 = none
    }

    public static Progress load(AppDatabase db, String username) {
        Progress p = new Progress();
        User user = db.userDao().findByUsername(username);
        if (user != null && user.readingGoal > 0) {
            p.goal = user.readingGoal;
            p.deadline = user.goalDeadline;
            p.read = db.bookDao().countCompletedSince(username, user.goalSetAt);
        }
        return p;
    }

    public static boolean justReachedGoal(AppDatabase db, String username) {
        Progress p = load(db, username);
        return p.goal > 0 && p.read == p.goal;
    }

    public static String describe(Fragment f, Progress p) {
        String text = f.getString(R.string.books_read_of_goal, p.read, p.goal);
        if (p.read >= p.goal) {
            return text + " · " + f.getString(R.string.goal_complete);
        }
        if (p.deadline > 0) {
            long remaining = p.deadline - System.currentTimeMillis();
            if (remaining < 0) {
                text += " · " + f.getString(R.string.deadline_passed);
            } else {
                long daysLeft = (remaining + DAY_MS - 1) / DAY_MS;
                text += " · " + f.getResources().getQuantityString(R.plurals.days_left, (int) daysLeft, (int) daysLeft);
            }
        }
        return text;
    }

    public static String formatDate(long millis) {
        return DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(millis));
    }

    public static void showDialog(Fragment fragment, String username, Runnable onSaved) {
        DbTask.query(fragment, db -> db.userDao().findByUsername(username), user -> {
            if (user == null) return;

            View dialogView = LayoutInflater.from(fragment.requireContext()).inflate(R.layout.dialog_set_goal, null);
            NumberPicker npBooks = dialogView.findViewById(R.id.np_books);
            MaterialButton btnDate = dialogView.findViewById(R.id.btn_select_date);
            TextView tvDate = dialogView.findViewById(R.id.tv_selected_date);

            npBooks.setMinValue(1);
            npBooks.setMaxValue(100);
            npBooks.setValue(user.readingGoal > 0 ? user.readingGoal : 10);

            final long[] deadline = {user.goalDeadline};
            if (deadline[0] > 0) {
                tvDate.setText(fragment.getString(R.string.deadline_label, formatDate(deadline[0])));
            }

            btnDate.setOnClickListener(v -> {
                Calendar cal = Calendar.getInstance();
                if (deadline[0] > 0) cal.setTimeInMillis(deadline[0]);
                DatePickerDialog picker = new DatePickerDialog(fragment.requireContext(), (view, year, month, day) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(year, month, day, 23, 59, 59); // end of the chosen day
                    deadline[0] = chosen.getTimeInMillis();
                    tvDate.setText(fragment.getString(R.string.deadline_label, formatDate(deadline[0])));
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
                picker.getDatePicker().setMinDate(System.currentTimeMillis());
                picker.show();
            });

            AlertDialog.Builder builder = new AlertDialog.Builder(fragment.requireContext())
                    .setTitle(R.string.set_reading_goal)
                    .setView(dialogView)
                    .setPositiveButton(R.string.save, (dialog, which) -> {
                        if (user.readingGoal <= 0) {
                            // New goal: only books finished from now on count toward it.
                            user.goalSetAt = System.currentTimeMillis();
                        }
                        user.readingGoal = npBooks.getValue();
                        user.goalDeadline = deadline[0];
                        DbTask.run(fragment, db -> db.userDao().update(user), () -> {
                            Toast.makeText(fragment.getContext(), R.string.goal_updated, Toast.LENGTH_SHORT).show();
                            if (onSaved != null) onSaved.run();
                        });
                    })
                    .setNegativeButton(android.R.string.cancel, null);
            if (user.readingGoal > 0) {
                builder.setNeutralButton(R.string.clear_goal, (dialog, which) -> {
                    user.readingGoal = 0;
                    user.goalDeadline = 0;
                    user.goalSetAt = 0;
                    DbTask.run(fragment, db -> db.userDao().update(user), onSaved);
                });
            }
            builder.show();
        });
    }
}
