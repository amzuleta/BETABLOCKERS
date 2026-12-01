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

public class CompletedBooksFragment extends Fragment {

    private BookshelfAdapter adapter;
    private String username;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_completed_books, container, false);

        RecyclerView rvCompleted = view.findViewById(R.id.rv_completed_all);
        View btnBack = view.findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });

        SharedPreferences prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        username = prefs.getString("username", null);

        adapter = new BookshelfAdapter();
        adapter.setShowAddTile(false); // this is a read-only list, no "Add to shelf" tile
        adapter.setOnBookClickListener(book -> BookDetailSheet.show(this, book, this::loadBooks));
        rvCompleted.setAdapter(adapter);

        loadBooks();
        return view;
    }

    private void loadBooks() {
        if (username == null) return;
        DbTask.query(this, db -> db.bookDao().getCompleted(username), books -> adapter.setBooks(books));
    }
}
