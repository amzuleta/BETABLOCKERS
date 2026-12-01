package com.example.betablockers;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButtonToggleGroup;

public class BookshelfFragment extends Fragment {

    private BookshelfAdapter adapter;
    private String currentUsername;
    private String currentStatus = Book.STATUS_READING;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bookshelf, container, false);

        RecyclerView rvBookshelf = view.findViewById(R.id.rv_bookshelf);
        MaterialButtonToggleGroup toggleGroup = view.findViewById(R.id.toggle_shelf_tabs);

        SharedPreferences prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("username", null);

        adapter = new BookshelfAdapter();
        rvBookshelf.setAdapter(adapter);

        adapter.setOnBookClickListener(book -> BookDetailSheet.show(this, book, this::loadBooks));

        adapter.setOnAddClickListener(() -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToSearch(false);
            }
        });

        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btn_tab_reading) {
                    currentStatus = Book.STATUS_READING;
                } else if (checkedId == R.id.btn_tab_want) {
                    currentStatus = Book.STATUS_WANT;
                } else if (checkedId == R.id.btn_tab_completed) {
                    currentStatus = Book.STATUS_COMPLETED;
                } else if (checkedId == R.id.btn_tab_dnf) {
                    currentStatus = Book.STATUS_DNF;
                }
                loadBooks();
            }
        });

        loadBooks();

        return view;
    }

    private void loadBooks() {
        if (currentUsername == null) return;
        String status = currentStatus;
        DbTask.query(this, db -> db.bookDao().getBooksByStatus(currentUsername, status), books -> {
            // Ignore results for a tab the user has already switched away from.
            if (status.equals(currentStatus)) adapter.setBooks(books);
        });
    }
}
