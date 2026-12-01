package com.example.betablockers;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private String username;

    private TextView tvGoalTitle, tvSetGoalAction, tvBooksRead, tvStreak;
    private LinearProgressIndicator progressGoal;
    private View layoutStreak;

    private View layoutNoReads, layoutCurrentBook;
    private ImageView ivCurrentCover;
    private TextView tvCurrentTitle, tvCurrentAuthor, tvCurrentProgress;
    private LinearProgressIndicator progressCurrent;

    private RecyclerView rvUpdates;

    private static class HomeData {
        int streak;
        GoalCheck.Progress goal;
        List<Book> reading;
        List<ClubDao.ClubActivity> activity;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        TextView tvHeader = view.findViewById(R.id.tv_home_header);
        tvGoalTitle = view.findViewById(R.id.tv_home_goal_title);
        tvSetGoalAction = view.findViewById(R.id.tv_set_goal_action);
        progressGoal = view.findViewById(R.id.progress_home_goal);
        tvBooksRead = view.findViewById(R.id.tv_home_books_read);
        tvStreak = view.findViewById(R.id.tv_home_streak);
        layoutStreak = (View) tvStreak.getParent();

        layoutNoReads = view.findViewById(R.id.layout_no_reads);
        layoutCurrentBook = view.findViewById(R.id.layout_current_book);
        ivCurrentCover = view.findViewById(R.id.iv_home_current_cover);
        tvCurrentTitle = view.findViewById(R.id.tv_home_current_title);
        tvCurrentAuthor = view.findViewById(R.id.tv_home_current_author);
        tvCurrentProgress = view.findViewById(R.id.tv_home_current_chapter);
        progressCurrent = view.findViewById(R.id.progress_home_chapter);
        rvUpdates = view.findViewById(R.id.rv_home_club_updates);
        MaterialButton btnSearch = view.findViewById(R.id.btn_home_search);

        SharedPreferences prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        username = prefs.getString("username", "User");
        tvHeader.setText(getString(R.string.welcome_back_user, username));

        View.OnClickListener goalClick = v -> GoalCheck.showDialog(this, username, this::loadData);
        tvGoalTitle.setOnClickListener(goalClick);
        tvSetGoalAction.setOnClickListener(goalClick);

        btnSearch.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToSearch(false);
            }
        });

        loadData();
        return view;
    }

    private void loadData() {
        DbTask.query(this, db -> {
            HomeData d = new HomeData();
            d.streak = StreakManager.currentStreak(db.userDao().findByUsername(username), StreakManager.today());
            d.goal = GoalCheck.load(db, username);
            d.reading = db.bookDao().getBooksByStatus(username, Book.STATUS_READING);
            d.activity = db.clubDao().getRecentActivity(username, 5);
            return d;
        }, this::bind);
    }

    private void bind(HomeData d) {
        // Streak
        if (d.streak > 0) {
            layoutStreak.setVisibility(View.VISIBLE);
            tvStreak.setText(String.valueOf(d.streak));
        } else {
            layoutStreak.setVisibility(View.GONE);
        }

        // Reading goal
        if (d.goal.goal > 0) {
            tvGoalTitle.setText(getString(R.string.reading_goal, d.goal.goal));
            tvSetGoalAction.setVisibility(View.GONE);
            progressGoal.setVisibility(View.VISIBLE);
            progressGoal.setMax(d.goal.goal);
            progressGoal.setProgress(Math.min(d.goal.read, d.goal.goal));
            tvBooksRead.setVisibility(View.VISIBLE);
            tvBooksRead.setText(GoalCheck.describe(this, d.goal));
        } else {
            tvGoalTitle.setText(R.string.no_reading_goal);
            tvSetGoalAction.setVisibility(View.VISIBLE);
            progressGoal.setVisibility(View.GONE);
            tvBooksRead.setVisibility(View.GONE);
        }

        // Currently reading: the most recently added book on the Reading shelf
        if (d.reading.isEmpty()) {
            layoutNoReads.setVisibility(View.VISIBLE);
            layoutCurrentBook.setVisibility(View.GONE);
        } else {
            Book book = d.reading.get(0);
            layoutNoReads.setVisibility(View.GONE);
            layoutCurrentBook.setVisibility(View.VISIBLE);
            CoverLoader.load(ivCurrentCover, book.coverResource);
            tvCurrentTitle.setText(book.title);
            tvCurrentAuthor.setText(book.author);

            int pct = book.progressPercent();
            String progressText;
            if (pct >= 0) {
                progressCurrent.setVisibility(View.VISIBLE);
                progressCurrent.setMax(100);
                progressCurrent.setProgress(pct);
                progressText = getString(R.string.page_of_total, book.currentPage, book.totalPages);
            } else {
                progressCurrent.setVisibility(View.GONE);
                progressText = getString(R.string.tap_to_log_progress);
            }
            int others = d.reading.size() - 1;
            if (others > 0) {
                progressText += "\n" + getResources().getQuantityString(R.plurals.other_books_in_progress, others, others);
            }
            tvCurrentProgress.setText(progressText);
            layoutCurrentBook.setOnClickListener(v -> BookDetailSheet.show(this, book, this::loadData));
        }

        // Club updates: latest comments from other members of the user's clubs
        List<ClubUpdate> updates = new ArrayList<>();
        for (ClubDao.ClubActivity a : d.activity) {
            updates.add(new ClubUpdate(a.clubId, a.clubName, a.author + ": " + a.body));
        }
        rvUpdates.setAdapter(new UpdatesAdapter(updates, update -> {
            Bundle args = new Bundle();
            args.putInt(ClubsFragment.ARG_CLUB_ID, update.clubId);
            navigate(R.id.nav_clubs, args);
        }));
    }

    private void navigate(int navId, Bundle args) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateTo(navId, args);
        }
    }

    static class ClubUpdate {
        final int clubId;
        final String title, body;

        ClubUpdate(int clubId, String title, String body) {
            this.clubId = clubId;
            this.title = title;
            this.body = body;
        }
    }

    interface OnUpdateClick {
        void onClick(ClubUpdate update);
    }

    static class UpdatesAdapter extends RecyclerView.Adapter<UpdatesAdapter.ViewHolder> {
        private final List<ClubUpdate> updates;
        private final OnUpdateClick onClick;

        UpdatesAdapter(List<ClubUpdate> updates, OnUpdateClick onClick) {
            this.updates = updates;
            this.onClick = onClick;
        }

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
            holder.itemView.setOnClickListener(v -> onClick.onClick(update));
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
}
