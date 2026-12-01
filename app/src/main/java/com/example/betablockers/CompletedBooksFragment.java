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
import java.util.List;

public class CompletedBooksFragment extends Fragment {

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
        String username = prefs.getString("username", null);

        if (username != null) {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            new Thread(() -> {
                List<Book> completedBooks = db.bookDao().getBooksByStatus(username, "COMPLETED");
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        BookshelfAdapter adapter = new BookshelfAdapter();
                        rvCompleted.setAdapter(adapter);
                        adapter.setBooks(completedBooks);
                    });
                }
            }).start();
        }

        return view;
    }
}
