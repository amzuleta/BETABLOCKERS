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

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {

    private RecyclerView rvResults;
    private View progressSearch;
    private SearchAdapter adapter;
    private AppDatabase db;
    private String currentUsername;
    private OpenLibraryApi api;

    private com.google.android.material.button.MaterialButtonToggleGroup toggleGroup;

    public static SearchFragment newInstance(boolean showClubsInitially) {
        SearchFragment fragment = new SearchFragment();
        Bundle args = new Bundle();
        args.putBoolean("show_clubs", showClubsInitially);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);

        EditText etSearch = view.findViewById(R.id.et_search);
        rvResults = view.findViewById(R.id.rv_search_results);
        progressSearch = view.findViewById(R.id.progress_search);
        toggleGroup = view.findViewById(R.id.toggle_search_type);

        db = AppDatabase.getInstance(requireContext());
        SharedPreferences prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("username", null);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://openlibrary.org/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        api = retrofit.create(OpenLibraryApi.class);

        adapter = new SearchAdapter();
        rvResults.setAdapter(adapter);

        adapter.setOnAddClickListener(book -> showAddDialog(book));
        adapter.setOnJoinClubListener(club -> joinClub(club));

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(etSearch.getText().toString());
                return true;
            }
            return false;
        });

        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btn_search_books) {
                    performSearch(etSearch.getText().toString().isEmpty() ? "Fantasy" : etSearch.getText().toString());
                } else if (checkedId == R.id.btn_search_clubs) {
                    showClubs();
                }
            }
        });

        boolean showClubsInitially = getArguments() != null && getArguments().getBoolean("show_clubs", false);
        if (showClubsInitially) {
            toggleGroup.check(R.id.btn_search_clubs);
            showClubs();
        } else {
            // Load some initial data
            performSearch("Fantasy");
        }

        return view;
    }

    private void showClubs() {
        List<Club> clubs = new ArrayList<>();
        clubs.add(new Club("Harry Potter Lovers", "Harry Potter and the Chamber of Secrets", "J.K. Rowling", "cover_hp_2", 8, "Chapter 14"));
        clubs.add(new Club("Classic Lit", "The Great Gatsby", "F. Scott Fitzgerald", "cover_gatsby", 45, "Chapter 3"));
        clubs.add(new Club("Sci-Fi Enthusiasts", "Dune", "Frank Herbert", "cover_dune", 128, "Chapter 10"));
        clubs.add(new Club("Mystery Solvers", "The Big Sleep", "Raymond Chandler", "cover_big_sleep", 32, "Page 84"));
        
        adapter.setClubs(clubs);
    }

    private void joinClub(Club club) {
        if (currentUsername != null) {
            // For the demo, we'll just insert the club into the DB to mark it as joined.
            // In a real app, we'd have a mapping table (UserClubs).
            db.clubDao().insert(club);
            Toast.makeText(getContext(), "Joined " + club.name, Toast.LENGTH_SHORT).show();
            
            // Switch to Clubs tab to see the new club
            if (getActivity() != null) {
                com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_nav);
                if (bottomNav != null) {
                    bottomNav.setSelectedItemId(R.id.nav_clubs);
                }
            }
        }
    }

    private void performSearch(String query) {
        if (query.isEmpty()) return;

        progressSearch.setVisibility(View.VISIBLE);
        rvResults.setVisibility(View.GONE);

        api.searchBooks(query).enqueue(new Callback<BookResponse>() {
            @Override
            public void onResponse(Call<BookResponse> call, Response<BookResponse> response) {
                progressSearch.setVisibility(View.GONE);
                rvResults.setVisibility(View.VISIBLE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Book> books = new ArrayList<>();
                    for (BookResponse.Doc doc : response.body().docs) {
                        books.add(new Book(doc.title, doc.getAuthor(), "WANT_TO_READ", currentUsername, doc.getCoverUrl()));
                    }
                    adapter.setBooks(books);
                }
            }

            @Override
            public void onFailure(Call<BookResponse> call, Throwable t) {
                progressSearch.setVisibility(View.GONE);
                rvResults.setVisibility(View.VISIBLE);
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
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
