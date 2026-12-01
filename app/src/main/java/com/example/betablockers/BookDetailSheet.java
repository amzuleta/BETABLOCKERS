package com.example.betablockers;

import android.app.AlertDialog;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;

public final class BookDetailSheet {

    public interface OnChanged {
        void onChanged();
    }

    private BookDetailSheet() {}

    public static void show(Fragment fragment, Book book, OnChanged onChanged) {
        View view = LayoutInflater.from(fragment.requireContext()).inflate(R.layout.dialog_book_detail, null);
        BottomSheetDialog dialog = new BottomSheetDialog(fragment.requireContext());
        dialog.setContentView(view);

        ImageView ivCover = view.findViewById(R.id.iv_detail_cover);
        TextView tvTitle = view.findViewById(R.id.tv_detail_title);
        TextView tvAuthor = view.findViewById(R.id.tv_detail_author);
        MaterialButtonToggleGroup toggle = view.findViewById(R.id.toggle_detail_status);
        EditText etCurrent = view.findViewById(R.id.et_detail_current_page);
        EditText etTotal = view.findViewById(R.id.et_detail_total_pages);
        LinearProgressIndicator progress = view.findViewById(R.id.progress_detail);
        TextView tvProgress = view.findViewById(R.id.tv_detail_progress);
        MaterialButton btnRemove = view.findViewById(R.id.btn_detail_remove);
        MaterialButton btnSave = view.findViewById(R.id.btn_detail_save);

        CoverLoader.load(ivCover, book.coverResource);
        tvTitle.setText(book.title);
        tvAuthor.setText(book.author);
        toggle.check(buttonForStatus(book.status));
        if (book.currentPage > 0) etCurrent.setText(String.valueOf(book.currentPage));
        if (book.totalPages > 0) etTotal.setText(String.valueOf(book.totalPages));

        Runnable refreshProgress = () -> {
            int cur = parse(etCurrent);
            int total = parse(etTotal);
            if (total > 0) {
                int pct = Math.max(0, Math.min(100, Math.round(100f * cur / total)));
                progress.setVisibility(View.VISIBLE);
                progress.setProgress(pct);
                tvProgress.setText(fragment.getString(R.string.percent_read, pct));
            } else {
                progress.setVisibility(View.GONE);
                tvProgress.setText(R.string.enter_total_pages);
            }
        };
        TextWatcher watcher = new SimpleWatcher(refreshProgress);
        etCurrent.addTextChangedListener(watcher);
        etTotal.addTextChangedListener(watcher);
        refreshProgress.run();

        // Marking a book completed fills the progress bar.
        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked && checkedId == R.id.btn_detail_completed && parse(etTotal) > 0) {
                etCurrent.setText(etTotal.getText());
            }
        });

        btnSave.setOnClickListener(v -> {
            String newStatus = statusForButton(toggle.getCheckedButtonId());
            int total = parse(etTotal);
            int current = parse(etCurrent);
            if (total > 0 && current > total) {
                etCurrent.setError(fragment.getString(R.string.page_too_high, total));
                return;
            }

            String oldStatus = book.status;
            int oldPage = book.currentPage;

            // Logging pages on a want to reaad book = started it
            if (Book.STATUS_WANT.equals(newStatus) && Book.STATUS_WANT.equals(oldStatus) && current > oldPage) {
                newStatus = Book.STATUS_READING;
            }
            //  the last page = finishes the book.
            if (total > 0 && current == total && Book.STATUS_READING.equals(newStatus) && current > oldPage) {
                newStatus = Book.STATUS_COMPLETED;
            }

            book.totalPages = total;
            book.currentPage = current;
            book.status = newStatus;
            boolean justCompleted = Book.STATUS_COMPLETED.equals(newStatus) && !Book.STATUS_COMPLETED.equals(oldStatus);
            if (justCompleted) {
                book.dateCompleted = System.currentTimeMillis();
                if (total > 0) book.currentPage = total;
            } else if (!Book.STATUS_COMPLETED.equals(newStatus)) {
                book.dateCompleted = 0;
            }
            boolean readToday = current > oldPage || justCompleted;
            String finalStatus = newStatus;

            DbTask.query(fragment, db -> {
                db.bookDao().update(book);
                if (readToday) StreakManager.recordReadingToday(db, book.username);
                return justCompleted ? GoalCheck.justReachedGoal(db, book.username) : Boolean.FALSE;
            }, reachedGoal -> {
                dialog.dismiss();
                if (reachedGoal) {
                    Toast.makeText(fragment.getContext(), R.string.goal_reached, Toast.LENGTH_LONG).show();
                } else if (!finalStatus.equals(oldStatus)) {
                    Toast.makeText(fragment.getContext(),
                            fragment.getString(R.string.moved_to, Book.statusLabel(finalStatus)), Toast.LENGTH_SHORT).show();
                }
                if (onChanged != null) onChanged.onChanged();
            });
        });

        btnRemove.setOnClickListener(v -> new AlertDialog.Builder(fragment.requireContext())
                .setTitle(R.string.remove_from_shelf)
                .setMessage(fragment.getString(R.string.remove_confirm, book.title))
                .setPositiveButton(R.string.remove, (d, w) ->
                        DbTask.run(fragment, db -> db.bookDao().delete(book), () -> {
                            dialog.dismiss();
                            if (onChanged != null) onChanged.onChanged();
                        }))
                .setNegativeButton(android.R.string.cancel, null)
                .show());

        dialog.show();
    }

    static int buttonForStatus(String status) {
        if (Book.STATUS_WANT.equals(status)) return R.id.btn_detail_want;
        if (Book.STATUS_COMPLETED.equals(status)) return R.id.btn_detail_completed;
        if (Book.STATUS_DNF.equals(status)) return R.id.btn_detail_dnf;
        return R.id.btn_detail_reading;
    }

    static String statusForButton(int id) {
        if (id == R.id.btn_detail_want) return Book.STATUS_WANT;
        if (id == R.id.btn_detail_completed) return Book.STATUS_COMPLETED;
        if (id == R.id.btn_detail_dnf) return Book.STATUS_DNF;
        return Book.STATUS_READING;
    }

    private static int parse(EditText et) {
        try {
            return Integer.parseInt(et.getText().toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static class SimpleWatcher implements TextWatcher {
        private final Runnable onChange;
        SimpleWatcher(Runnable onChange) { this.onChange = onChange; }
        @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
        @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
        @Override public void afterTextChanged(Editable s) { onChange.run(); }
    }
}
