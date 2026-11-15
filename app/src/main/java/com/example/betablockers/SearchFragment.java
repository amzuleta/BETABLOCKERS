package com.example.betablockers;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {

    private RecyclerView rvResults;
    private SearchAdapter adapter;
    private AppDatabase db;
    private String currentUsername;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);

        EditText etSearch = view.findViewById(R.id.et_search);
        rvResults = view.findViewById(R.id.rv_search_results);

        db = AppDatabase.getInstance(requireContext());
        SharedPreferences prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("username", null);

        adapter = new SearchAdapter();
        rvResults.setAdapter(adapter);

        adapter.setOnAddClickListener(book -> showAddDialog(book));

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(etSearch.getText().toString());
                return true;
            }
            return false;
        });

        // Load some initial mock data
        performSearch("");

        return view;
    }

    private void performSearch(String query) {
        // Mock search logic
        List<Book> mockBooks = new ArrayList<>();
        mockBooks.add(new Book("Project Hail Mary", "Andy Weir", "WANT_TO_READ", "", "cover_hail_mary"));
        mockBooks.add(new Book("The Midnight Library", "Matt Haig", "WANT_TO_READ", "", "cover_midnight_library"));
        mockBooks.add(new Book("Dune", "Frank Herbert", "WANT_TO_READ", "", "cover_dune"));
        mockBooks.add(new Book("Atomic Habits", "James Clear", "WANT_TO_READ", "", "cover_atomic_habits"));

        if (query.isEmpty()) {
            adapter.setBooks(mockBooks);
        } else {
            List<Book> filtered = new ArrayList<>();
            for (Book b : mockBooks) {
                if (b.title.toLowerCase().contains(query.toLowerCase()) || b.author.toLowerCase().contains(query.toLowerCase())) {
                    filtered.add(b);
                }
            }
            adapter.setBooks(filtered);
        }
    }

    private void showAddDialog(Book book) {
        String[] statuses = {"READING", "WANT_TO_READ", "COMPLETED", "DNF"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Add to Shelf")
                .setItems(statuses, (dialog, which) -> {
                    String selectedStatus = statuses[which];
                    addBookToShelf(book, selectedStatus);
                })
                .show();
    }

    private void addBookToShelf(Book book, String status) {
        if (currentUsername != null) {
            Book newBook = new Book(book.title, book.author, status, currentUsername, book.coverResource);
            db.bookDao().insert(newBook);
            Toast.makeText(getContext(), "Added to " + status, Toast.LENGTH_SHORT).show();
        }
    }
}
