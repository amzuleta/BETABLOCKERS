package com.example.betablockers;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.util.Calendar;

import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private String selectedDate = "";
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        TextView tvHeader = view.findViewById(R.id.tv_home_header);
        TextView tvGoalTitle = view.findViewById(R.id.tv_home_goal_title);
        TextView tvSetGoalAction = view.findViewById(R.id.tv_set_goal_action);
        LinearProgressIndicator progressGoal = view.findViewById(R.id.progress_home_goal);
        TextView tvBooksRead = view.findViewById(R.id.tv_home_books_read);
        MaterialButton btnSearch = view.findViewById(R.id.btn_home_search);
        RecyclerView rvUpdates = view.findViewById(R.id.rv_home_club_updates);
        TextView tvStreak = view.findViewById(R.id.tv_home_streak);
        View layoutStreak = (View) tvStreak.getParent();

        // Currently Reading Views
        View layoutNoReads = view.findViewById(R.id.layout_no_reads);
        View layoutCurrentBook = view.findViewById(R.id.layout_current_book);
        android.widget.ImageView ivCurrentCover = view.findViewById(R.id.iv_home_current_cover);
        TextView tvCurrentTitle = view.findViewById(R.id.tv_home_current_title);
        TextView tvCurrentAuthor = view.findViewById(R.id.tv_home_current_author);
        LinearProgressIndicator progressChapter = view.findViewById(R.id.progress_home_chapter);
        TextView tvCurrentChapter = view.findViewById(R.id.tv_home_current_chapter);

        SharedPreferences prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String username = prefs.getString("username", "User");

        tvHeader.setText(getString(R.string.welcome_back_user, username));

        AppDatabase db = AppDatabase.getInstance(getContext());
        new Thread(() -> {
            currentUser = db.userDao().findByUsername(username);
            int booksRead = db.bookDao().getBooksByStatus(username, "COMPLETED").size();
            List<Book> readingBooks = db.bookDao().getBooksByStatus(username, "READING");
            
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    updateGoalUI(tvGoalTitle, tvSetGoalAction, progressGoal, tvBooksRead, booksRead);
                    
                    if (!readingBooks.isEmpty()) {
                        Book currentBook = readingBooks.get(0);
                        layoutNoReads.setVisibility(View.GONE);
                        layoutCurrentBook.setVisibility(View.VISIBLE);
                        tvCurrentTitle.setText(currentBook.title);
                        tvCurrentAuthor.setText(currentBook.author);
                        
                        // Mock progress for "started" book
                        progressChapter.setMax(100);
                        progressChapter.setProgress(15); 
                        tvCurrentChapter.setText(getString(R.string.chapter_number, 2));

                        if (currentBook.coverResource != null) {
                            if (currentBook.coverResource.startsWith("http")) {
                                Glide.with(this)
                                        .load(currentBook.coverResource)
                                        .placeholder(R.drawable.bg_cover_placeholder)
                                        .error(R.drawable.bg_cover_placeholder)
                                        .into(ivCurrentCover);
                            } else {
                                int resId = getResources().getIdentifier(currentBook.coverResource, "drawable", requireContext().getPackageName());
                                ivCurrentCover.setImageResource(resId != 0 ? resId : R.drawable.bg_cover_placeholder);
                            }
                        } else {
                            ivCurrentCover.setImageResource(R.drawable.bg_cover_placeholder);
                        }
                    } else {
                        layoutNoReads.setVisibility(View.VISIBLE);
                        layoutCurrentBook.setVisibility(View.GONE);
                    }

                    if (currentUser != null && currentUser.streak > 0) {
                        layoutStreak.setVisibility(View.VISIBLE);
                        tvStreak.setText(String.valueOf(currentUser.streak));
                    } else {
                        layoutStreak.setVisibility(View.GONE);
                    }
                });
            }
        }).start();

        View.OnClickListener goalClickListener = v -> {
            showSetGoalDialog(db, tvGoalTitle, tvSetGoalAction, progressGoal, tvBooksRead);
        };

        tvGoalTitle.setOnClickListener(goalClickListener);
        if (tvSetGoalAction != null) {
            tvSetGoalAction.setOnClickListener(goalClickListener);
        }

        if (btnSearch != null) {
            btnSearch.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToSearch(false);
                }
            });
        }

        setupUpdates(rvUpdates);

        return view;
    }

    private void setupUpdates(RecyclerView rv) {
        List<ClubUpdate> updates = new ArrayList<>();
        updates.add(new ClubUpdate("Fantasy Readers - Voting Open", "Members, please vote for the next monthly pick in the club discussion!"));
        updates.add(new ClubUpdate("Sci-Fi Book Club - New Event", "Join us this Friday for a live discussion of 'Project Hail Mary'."));
        
        rv.setAdapter(new UpdatesAdapter(updates));
    }

    static class ClubUpdate {
        String title, body;
        ClubUpdate(String title, String body) {
            this.title = title;
            this.body = body;
        }
    }

    static class UpdatesAdapter extends RecyclerView.Adapter<UpdatesAdapter.ViewHolder> {
        private final List<ClubUpdate> updates;

        UpdatesAdapter(List<ClubUpdate> updates) { this.updates = updates; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_club_update, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ClubUpdate update = updates.get(position);
            holder.tvTitle.setText(update.title);
            holder.tvBody.setText(update.body);
        }

        @Override
        public int getItemCount() { return updates.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvBody;
            ViewHolder(View v) {
                super(v);
                tvTitle = v.findViewById(R.id.tv_update_title);
                tvBody = v.findViewById(R.id.tv_update_body);
            }
        }
    }

    private void updateGoalUI(TextView tvGoalTitle, TextView tvSetGoalAction, LinearProgressIndicator progressGoal, TextView tvBooksRead, int booksRead) {
        if (currentUser != null && currentUser.readingGoal > 0) {
            tvGoalTitle.setText(getString(R.string.reading_goal, currentUser.readingGoal));
            if (tvSetGoalAction != null) tvSetGoalAction.setVisibility(View.GONE);
            progressGoal.setVisibility(View.VISIBLE);
            progressGoal.setMax(currentUser.readingGoal);
            progressGoal.setProgress(booksRead);
            tvBooksRead.setVisibility(View.VISIBLE);
            tvBooksRead.setText(getString(R.string.books_read, booksRead));
        } else {
            tvGoalTitle.setText(R.string.no_reading_goal);
            if (tvSetGoalAction != null) tvSetGoalAction.setVisibility(View.VISIBLE);
            progressGoal.setVisibility(View.GONE);
            tvBooksRead.setVisibility(View.GONE);
        }
    }

    private void showSetGoalDialog(AppDatabase db, TextView tvGoalTitle, TextView tvSetGoalAction, LinearProgressIndicator progressGoal, TextView tvBooksRead) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_set_goal, null);
        NumberPicker npBooks = dialogView.findViewById(R.id.np_books);
        MaterialButton btnDate = dialogView.findViewById(R.id.btn_select_date);
        TextView tvDate = dialogView.findViewById(R.id.tv_selected_date);

        npBooks.setMinValue(1);
        npBooks.setMaxValue(100);
        npBooks.setValue(currentUser != null && currentUser.readingGoal > 0 ? currentUser.readingGoal : 10);

        btnDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(getContext(), (view, year, month, dayOfMonth) -> {
                selectedDate = dayOfMonth + "/" + (month + 1) + "/" + year;
                tvDate.setText(getString(R.string.deadline_label, selectedDate));
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        new AlertDialog.Builder(getContext())
                .setTitle(R.string.set_reading_goal)
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    int goal = npBooks.getValue();
                    if (currentUser != null) {
                        currentUser.readingGoal = goal;
                        currentUser.goalDeadline = selectedDate;
                        new Thread(() -> {
                            db.userDao().update(currentUser);
                            int booksRead = db.bookDao().getBooksByStatus(currentUser.username, "COMPLETED").size();
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() -> {
                                    updateGoalUI(tvGoalTitle, tvSetGoalAction, progressGoal, tvBooksRead, booksRead);
                                    Toast.makeText(getContext(), R.string.goal_updated, Toast.LENGTH_SHORT).show();
                                });
                            }
                        }).start();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
