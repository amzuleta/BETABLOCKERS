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
            List<Book> books = db.bookDao().getBooksByStatus(currentUsername, currentStatus);
            adapter.setBooks(books);
        }
    }
}
