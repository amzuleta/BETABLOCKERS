package com.example.betablockers;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.Toast;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButtonToggleGroup;
import java.util.List;

public class BookshelfFragment extends Fragment {

    private BookshelfAdapter adapter;
    private AppDatabase db;
    private String currentUsername;
    private String currentStatus = "READING";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bookshelf, container, false);

        RecyclerView rvBookshelf = view.findViewById(R.id.rv_bookshelf);
        MaterialButtonToggleGroup toggleGroup = view.findViewById(R.id.toggle_shelf_tabs);

        db = AppDatabase.getInstance(requireContext());
        SharedPreferences prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("username", null);

        adapter = new BookshelfAdapter();
        rvBookshelf.setAdapter(adapter);

        adapter.setOnBookClickListener(this::showBookOptionsDialog);

        // When "add to bookshelf" is clicked, navigate to search page
        adapter.setOnAddClickListener(() -> {
            if (getActivity() != null) {
                BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_nav);
                if (bottomNav != null) {
                    bottomNav.setSelectedItemId(R.id.nav_search);
                }
            }
        });

        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btn_tab_reading) {
                    currentStatus = "READING";
                } else if (checkedId == R.id.btn_tab_want) {
                    currentStatus = "WANT_TO_READ";
                } else if (checkedId == R.id.btn_tab_completed) {
                    currentStatus = "COMPLETED";
                } else if (checkedId == R.id.btn_tab_dnf) {
                    currentStatus = "DNF";
                }
                loadBooks();
            }
        });

        loadBooks();

        return view;
    }

    private void loadBooks() {
        if (currentUsername != null) {
            new Thread(() -> {
                List<Book> books = db.bookDao().getBooksByStatus(currentUsername, currentStatus);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> adapter.setBooks(books));
                }
            }).start();
        }
    }

    private void showBookOptionsDialog(Book book) {
        String[] options = {"Mark as Finished", "Mark as DNF", "Remove from Library"};
        new AlertDialog.Builder(requireContext())
                .setTitle(book.title)
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // Finished
                            updateBookStatus(book, "COMPLETED");
                            break;
                        case 1: // DNF
                            updateBookStatus(book, "DNF");
                            break;
                        case 2: // Remove
                            removeBook(book);
                            break;
                    }
                })
                .show();
    }

    private void updateBookStatus(Book book, String newStatus) {
        new Thread(() -> {
            book.status = newStatus;
            db.bookDao().update(book);

            if ("COMPLETED".equals(newStatus)) {
                User user = db.userDao().findByUsername(currentUsername);
                if (user != null) {
                    user.streak++;
                    db.userDao().update(user);
                }
            }

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    loadBooks();
                    Toast.makeText(getContext(), "Moved to " + newStatus, Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void removeBook(Book book) {
        new Thread(() -> {
            db.bookDao().delete(book);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    loadBooks();
                    Toast.makeText(getContext(), "Removed from library", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
}
