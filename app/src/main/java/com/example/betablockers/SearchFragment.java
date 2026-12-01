package com.example.betablockers;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchFragment extends Fragment {

    public static final String ARG_SHOW_CLUBS = "show_clubs";

    private static final String DEFAULT_BOOK_QUERY = "Fantasy";
    private static final int MAX_RESULTS = 20;

    private RecyclerView rvResults;
    private View progressSearch;
    private TextView tvStatus;
    private MaterialButton btnCreateClub;
    private EditText etSearch;
    private SearchAdapter adapter;
    private String currentUsername;
    private MaterialButtonToggleGroup toggleGroup;
    private boolean showingClubs = false;
    private int searchToken = 0; // ignores results from older searches that finish late

    public static SearchFragment newInstance(boolean showClubsInitially) {
        SearchFragment fragment = new SearchFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_SHOW_CLUBS, showClubsInitially);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);

        etSearch = view.findViewById(R.id.et_search);
        rvResults = view.findViewById(R.id.rv_search_results);
        progressSearch = view.findViewById(R.id.progress_search);
        tvStatus = view.findViewById(R.id.tv_search_status);
        btnCreateClub = view.findViewById(R.id.btn_search_create_club);
        toggleGroup = view.findViewById(R.id.toggle_search_type);

        SharedPreferences prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("username", null);

        adapter = new SearchAdapter();
        rvResults.setAdapter(adapter);

        adapter.setOnAddClickListener(this::showAddDialog);
        adapter.setOnJoinClubListener(this::joinClub);
        adapter.setOnOpenClubListener(club -> openClub(club.id));

        btnCreateClub.setOnClickListener(v ->
                ClubCreateDialog.show(this, currentUsername, etSearch.getText().toString().trim(), this::openClub));

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard();
                runSearch();
                return true;
            }
            return false;
        });

        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                showingClubs = checkedId == R.id.btn_search_clubs;
                runSearch();
            }
        });

        boolean showClubsInitially = getArguments() != null && getArguments().getBoolean(ARG_SHOW_CLUBS, false);
        if (showClubsInitially) {
            toggleGroup.check(R.id.btn_search_clubs); // fires the listener above, which runs the club search
        } else {
            runSearch();
        }

        return view;
    }

    private void runSearch() {
        String query = etSearch.getText().toString().trim();
        int token = ++searchToken;
        if (showingClubs) {
            searchClubs(query, token);
        } else {
            searchBooks(query, token);
        }
    }


    private void searchBooks(String query, int token) {
        btnCreateClub.setVisibility(View.GONE);
        showLoading(true);
        String q = query.isEmpty() ? DEFAULT_BOOK_QUERY : query;

        OpenLibraryClient.api().searchBooks(q, MAX_RESULTS).enqueue(new Callback<BookResponse>() {
            @Override
            public void onResponse(Call<BookResponse> call, Response<BookResponse> response) {
                if (!isAdded() || getView() == null || token != searchToken) return;
                showLoading(false);
                if (!response.isSuccessful() || response.body() == null) {
                    adapter.setBooks(new ArrayList<>());
                    showStatus(getString(R.string.search_error));
                    return;
                }
                List<Book> books = new ArrayList<>();
                if (response.body().docs != null) {
                    for (BookResponse.Doc doc : response.body().docs) {
                        if (doc.title != null) books.add(doc.toBook());
                    }
                }
                adapter.setBooks(books);
                if (books.isEmpty()) {
                    showStatus(getString(R.string.no_books_found));
                } else if (query.isEmpty()) {
                    showStatus(getString(R.string.search_suggestions));
                } else {
                    showStatus(null);
                }
            }

            @Override
            public void onFailure(Call<BookResponse> call, Throwable t) {
                if (!isAdded() || getView() == null || token != searchToken) return;
                showLoading(false);
                adapter.setBooks(new ArrayList<>());
                showStatus(getString(R.string.search_error));
            }
        });
    }

    private void showAddDialog(Book book) {
        String[] statuses = {Book.STATUS_READING, Book.STATUS_WANT, Book.STATUS_COMPLETED, Book.STATUS_DNF};
        String[] labels = new String[statuses.length];
        for (int i = 0; i < statuses.length; i++) labels[i] = Book.statusLabel(statuses[i]);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.add_to_shelf)
                .setItems(labels, (dialog, which) -> addBookToShelf(book, statuses[which]))
                .show();
    }

    private void addBookToShelf(Book result, String status) {
        if (currentUsername == null) return;
        // Returns null if the book was added, or the shelf it was already on (it gets moved instead).
        DbTask.query(this, db -> {
            Book existing = db.bookDao().findExisting(currentUsername, result.sourceId, result.title, result.author);
            if (existing != null) {
                String previous = existing.status;
                existing.status = status;
                applyStatusSideEffects(existing, status);
                db.bookDao().update(existing);
                return previous;
            }
            Book newBook = Book.copyForUser(result, currentUsername, status);
            applyStatusSideEffects(newBook, status);
            db.bookDao().insert(newBook);
            return null;
        }, previousStatus -> {
            String label = Book.statusLabel(status);
            String msg;
            if (previousStatus == null) {
                msg = getString(R.string.added_to, label);
            } else if (previousStatus.equals(status)) {
                msg = getString(R.string.already_on_shelf, label);
            } else {
                msg = getString(R.string.moved_to, label);
            }
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        });
    }

    private static void applyStatusSideEffects(Book book, String status) {
        if (Book.STATUS_COMPLETED.equals(status)) {
            if (book.dateCompleted == 0) book.dateCompleted = System.currentTimeMillis();
            if (book.totalPages > 0) book.currentPage = book.totalPages;
        } else {
            book.dateCompleted = 0;
        }
    }

    private static class ClubResults {
        List<Club> clubs;
        Map<Integer, Integer> memberCounts = new HashMap<>();
        Set<Integer> joined;
    }

    private void searchClubs(String query, int token) {
        showLoading(true);
        DbTask.query(this, db -> {
            ClubResults r = new ClubResults();
            r.clubs = db.clubDao().searchClubs(query);
            for (Club c : r.clubs) r.memberCounts.put(c.id, db.clubDao().countMembers(c.id));
            r.joined = new HashSet<>(db.clubDao().getClubIdsForUser(currentUsername));
            return r;
        }, r -> {
            if (token != searchToken) return;
            showLoading(false);
            adapter.setClubs(r.clubs, r.memberCounts, r.joined);
            showStatus(r.clubs.isEmpty() ? getString(R.string.no_clubs_found) : null);
            btnCreateClub.setVisibility(View.VISIBLE);

            // Clubs only store a title; fetch missing covers once and refresh the list as they arrive.
            for (Club c : r.clubs) {
                ClubCoverFetcher.fillIfMissing(requireContext(), c, url -> {
                    if (isAdded() && showingClubs) adapter.notifyDataSetChanged();
                });
            }
        });
    }

    private void joinClub(Club club) {
        if (currentUsername == null) return;
        DbTask.run(this,
                db -> db.clubDao().insertMembership(new Membership(club.id, currentUsername, System.currentTimeMillis())),
                () -> {
                    Toast.makeText(getContext(), getString(R.string.joined_club, club.name), Toast.LENGTH_SHORT).show();
                    openClub(club.id);
                });
    }

    private void openClub(int clubId) {
        if (getActivity() instanceof MainActivity) {
            Bundle args = new Bundle();
            args.putInt(ClubsFragment.ARG_CLUB_ID, clubId);
            ((MainActivity) getActivity()).navigateTo(R.id.nav_clubs, args);
        }
    }



    private void showLoading(boolean loading) {
        progressSearch.setVisibility(loading ? View.VISIBLE : View.GONE);
        rvResults.setVisibility(loading ? View.GONE : View.VISIBLE);
        if (loading) tvStatus.setVisibility(View.GONE);
    }

    private void showStatus(@Nullable String message) {
        tvStatus.setVisibility(message == null ? View.GONE : View.VISIBLE);
        if (message != null) tvStatus.setText(message);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
    }
}
