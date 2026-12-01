package com.example.betablockers;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.util.ArrayList;
import java.util.List;

public class ProfileFragment extends Fragment {

    private String username;
    private TextView tvStreak, tvGoalTitle, tvBooksRead;
    private View layoutStreak;
    private LinearProgressIndicator progressGoal;
    private RecyclerView rvCompleted, rvAchievements;

    private static class ProfileData {
        int streak;
        GoalCheck.Progress goal;
        List<Book> completed;
        List<Achievement> achievements;
    }
    static class Stats {
        int booksCompleted;
        int streak;
        int clubsJoined;
        int clubsCreated;
        int comments;
        boolean goalReached;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView tvHeader = view.findViewById(R.id.tv_profile_header);
        MaterialButton btnLogout = view.findViewById(R.id.btn_logout);

        SharedPreferences prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        username = prefs.getString("username", null);
        tvHeader.setText(username != null ? username : getString(R.string.my_profile));

        tvStreak = view.findViewById(R.id.tv_profile_streak);
        layoutStreak = (View) tvStreak.getParent();
        tvGoalTitle = view.findViewById(R.id.tv_profile_goal_title);
        progressGoal = view.findViewById(R.id.progress_profile_goal);
        tvBooksRead = view.findViewById(R.id.tv_profile_books_read);
        rvCompleted = view.findViewById(R.id.rv_profile_completed);
        rvAchievements = view.findViewById(R.id.rv_profile_achievements);

        // Tapping the goal card opens the same set-goal dialog as Home.
        ((View) tvGoalTitle.getParent()).setOnClickListener(v -> GoalCheck.showDialog(this, username, this::loadData));

        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Toast.makeText(getActivity(), "Logged out", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(getActivity(), WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        View btnSeeAll = view.findViewById(R.id.btn_profile_see_all_completed);
        btnSeeAll.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new CompletedBooksFragment())
                        .addToBackStack(null)
                        .commit();
            }
        });

        loadData();
        return view;
    }

    private void loadData() {
        if (username == null) return;
        DbTask.query(this, db -> {
            ProfileData d = new ProfileData();
            d.streak = StreakManager.currentStreak(db.userDao().findByUsername(username), StreakManager.today());
            d.goal = GoalCheck.load(db, username);
            d.completed = db.bookDao().getCompleted(username);

            Stats s = new Stats();
            s.booksCompleted = d.completed.size();
            s.streak = d.streak;
            s.clubsJoined = db.clubDao().getClubIdsForUser(username).size();
            s.clubsCreated = db.clubDao().countClubsCreatedBy(username);
            s.comments = db.clubDao().getCommentCountByUser(username);
            s.goalReached = d.goal.goal > 0 && d.goal.read >= d.goal.goal;
            d.achievements = buildAchievements(s);
            return d;
        }, this::bind);
    }

    private void bind(ProfileData d) {
        if (d.streak > 0) {
            layoutStreak.setVisibility(View.VISIBLE);
            tvStreak.setText(String.valueOf(d.streak));
        } else {
            layoutStreak.setVisibility(View.GONE);
        }

        if (d.goal.goal > 0) {
            tvGoalTitle.setText(getString(R.string.reading_goal, d.goal.goal));
            progressGoal.setVisibility(View.VISIBLE);
            progressGoal.setMax(d.goal.goal);
            progressGoal.setProgress(Math.min(d.goal.read, d.goal.goal));
            tvBooksRead.setVisibility(View.VISIBLE);
            tvBooksRead.setText(GoalCheck.describe(this, d.goal));
        } else {
            tvGoalTitle.setText(R.string.no_reading_goal);
            progressGoal.setVisibility(View.GONE);
            tvBooksRead.setVisibility(View.VISIBLE);
            tvBooksRead.setText(R.string.set_goal_action);
        }

        rvCompleted.setAdapter(new CompletedBooksAdapter(d.completed,
                book -> BookDetailSheet.show(this, book, this::loadData)));
        rvAchievements.setAdapter(new AchievementsAdapter(d.achievements));
    }

    static List<Achievement> buildAchievements(Stats s) {
        List<Achievement> list = new ArrayList<>();
        if (s.booksCompleted >= 1) {
            list.add(new Achievement("First book completed!", "You've finished your first book on BookMarked.", R.drawable.ic_trophy, true));
        }
        if (s.booksCompleted >= 5) {
            list.add(new Achievement("5 books read!", "Way to go! You've read 5 books.", R.drawable.ic_trophy, true));
        }
        if (s.booksCompleted >= 10) {
            list.add(new Achievement("10 books read!", "Double digits! You've read " + s.booksCompleted + " books.", R.drawable.ic_trophy, true));
        }
        if (s.streak >= 7) {
            list.add(new Achievement("7-day streak!", "You've read " + s.streak + " days in a row.", R.drawable.ic_trophy, true));
        } else if (s.streak >= 3) {
            list.add(new Achievement("3-day streak!", "You've read " + s.streak + " days in a row.", R.drawable.ic_trophy, true));
        }
        if (s.goalReached) {
            list.add(new Achievement("Goal crushed!", "You reached your reading goal.", R.drawable.ic_trophy, true));
        }
        if (s.clubsJoined > 0) {
            list.add(new Achievement("Joined my first book club!", "Welcome to the community!", R.drawable.ic_group, true));
        }
        if (s.clubsCreated > 0) {
            list.add(new Achievement("Club founder!", "You started your own book club.", R.drawable.ic_group, true));
        }
        if (s.comments > 0) {
            list.add(new Achievement("Posted in a discussion!", "Shared your first thoughts with your club.", R.drawable.ic_group, true));
        }
        if (list.isEmpty()) {
            list.add(new Achievement("No achievements yet", "Finish a book or join a club to earn your first one.", R.drawable.ic_trophy, false));
        }
        return list;
    }

    static class Achievement {
        final String title, subtitle;
        final int iconRes;
        final boolean earned;

        Achievement(String title, String subtitle, int iconRes, boolean earned) {
            this.title = title;
            this.subtitle = subtitle;
            this.iconRes = iconRes;
            this.earned = earned;
        }
    }

    static class AchievementsAdapter extends RecyclerView.Adapter<AchievementsAdapter.ViewHolder> {
        private final List<Achievement> achievements;
        AchievementsAdapter(List<Achievement> achievements) { this.achievements = achievements; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_achievement, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Achievement a = achievements.get(position);
            holder.tvTitle.setText(a.title);
            holder.tvSubtitle.setText(a.subtitle);
            holder.ivIcon.setImageResource(a.iconRes);
            holder.itemView.setAlpha(a.earned ? 1f : 0.6f); // dim the "not earned yet" hint
        }

        @Override
        public int getItemCount() { return achievements.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvSubtitle;
            ImageView ivIcon;
            ViewHolder(View v) {
                super(v);
                tvTitle = v.findViewById(R.id.tv_achievement_title);
                tvSubtitle = v.findViewById(R.id.tv_achievement_subtitle);
                ivIcon = v.findViewById(R.id.iv_achievement_icon);
            }
        }
    }

    interface OnBookClick {
        void onBookClick(Book book);
    }

    static class CompletedBooksAdapter extends RecyclerView.Adapter<CompletedBooksAdapter.ViewHolder> {
        private final List<Book> books;
        private final OnBookClick onBookClick;

        CompletedBooksAdapter(List<Book> books, OnBookClick onBookClick) {
            this.books = books;
            this.onBookClick = onBookClick;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_completed_cover, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Book book = books.get(position);
            CoverLoader.load(holder.ivCover, book.coverResource);
            holder.ivCover.setContentDescription(book.title);
            holder.ivCover.setOnClickListener(v -> onBookClick.onBookClick(book));
        }

        @Override
        public int getItemCount() { return books.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivCover;
            ViewHolder(View v) {
                super(v);
                ivCover = v.findViewById(R.id.iv_completed_cover);
            }
        }
    }
}
