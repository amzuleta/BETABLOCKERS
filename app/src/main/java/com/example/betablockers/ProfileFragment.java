package com.example.betablockers;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.ArrayList;

public class ProfileFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView tvHeader = view.findViewById(R.id.tv_profile_header);
        MaterialButton btnLogout = view.findViewById(R.id.btn_logout);

        SharedPreferences prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String username = prefs.getString("username", "My Profile");

        if (tvHeader != null) {
            tvHeader.setText(username);
        }

        TextView tvStreak = view.findViewById(R.id.tv_profile_streak);
        View layoutStreak = (View) tvStreak.getParent();

        TextView tvGoalTitle = view.findViewById(R.id.tv_profile_goal_title);
        LinearProgressIndicator progressGoal = view.findViewById(R.id.progress_profile_goal);
        TextView tvBooksRead = view.findViewById(R.id.tv_profile_books_read);
        RecyclerView rvCompleted = view.findViewById(R.id.rv_profile_completed);
        RecyclerView rvAchievements = view.findViewById(R.id.rv_profile_achievements);
        
        AppDatabase db = AppDatabase.getInstance(getContext());
        new Thread(() -> {
            User user = db.userDao().findByUsername(username);
            List<Book> completedBooks = db.bookDao().getBooksByStatus(username, "COMPLETED");
            int commentCount = db.clubDao().getCommentCountByUser(username);
            
            List<Achievement> achievements = new ArrayList<>();
            if (completedBooks.size() >= 1) {
                achievements.add(new Achievement("First book completed!", "You've finished your first book on BookMarked.", R.drawable.ic_trophy));
            }
            if (completedBooks.size() >= 5) {
                achievements.add(new Achievement("5 books read!", "Way to go! You've read 5 books.", R.drawable.ic_trophy));
            }
            // For demo purposes, we'll assume they joined a club if they have any comments or we can just mock it for now
            // In a real app, we'd have a UserClubs table.
            if (commentCount > 0) {
                achievements.add(new Achievement("Joined my first book club!", "Welcome to the community!", R.drawable.ic_group));
                achievements.add(new Achievement("Posted in a discussion!", "Shared your first thoughts with your club.", R.drawable.ic_group));
            }

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (user != null && user.streak > 0) {
                        layoutStreak.setVisibility(View.VISIBLE);
                        tvStreak.setText(String.valueOf(user.streak));
                    } else {
                        layoutStreak.setVisibility(View.GONE);
                    }

                    if (user != null && user.readingGoal > 0) {
                        tvGoalTitle.setText(getString(R.string.reading_goal, user.readingGoal));
                        progressGoal.setMax(user.readingGoal);
                        progressGoal.setProgress(completedBooks.size());
                        tvBooksRead.setText(getString(R.string.books_read, completedBooks.size()));
                    } else {
                        tvGoalTitle.setText(R.string.no_reading_goal);
                        progressGoal.setVisibility(View.GONE);
                        tvBooksRead.setVisibility(View.GONE);
                    }

                    rvCompleted.setAdapter(new CompletedBooksAdapter(completedBooks));
                    rvAchievements.setAdapter(new AchievementsAdapter(achievements));
                });
            }
        }).start();

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                prefs.edit().clear().apply();
                Toast.makeText(getActivity(), "Logged out", Toast.LENGTH_SHORT).show();
                
                Intent intent = new Intent(getActivity(), WelcomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        }

        View btnSeeAll = view.findViewById(R.id.btn_profile_see_all_completed);
        if (btnSeeAll != null) {
            btnSeeAll.setOnClickListener(v -> {
                if (getActivity() != null) {
                    getActivity().getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, new CompletedBooksFragment())
                            .addToBackStack(null)
                            .commit();
                }
            });
        }

        return view;
    }

    static class Achievement {
        String title, subtitle;
        int iconRes;
        Achievement(String title, String subtitle, int iconRes) {
            this.title = title;
            this.subtitle = subtitle;
            this.iconRes = iconRes;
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
        }

        @Override
        public int getItemCount() { return achievements.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvSubtitle;
            android.widget.ImageView ivIcon;
            ViewHolder(View v) {
                super(v);
                tvTitle = v.findViewById(R.id.tv_achievement_title);
                tvSubtitle = v.findViewById(R.id.tv_achievement_subtitle);
                ivIcon = v.findViewById(R.id.iv_achievement_icon);
            }
        }
    }

    static class CompletedBooksAdapter extends RecyclerView.Adapter<CompletedBooksAdapter.ViewHolder> {
        private final List<Book> books;

        CompletedBooksAdapter(List<Book> books) { this.books = books; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_completed_cover, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Book book = books.get(position);
            if (book.coverResource != null) {
                if (book.coverResource.startsWith("http")) {
                    Glide.with(holder.itemView.getContext())
                            .load(book.coverResource)
                            .placeholder(R.drawable.bg_cover_placeholder)
                            .error(R.drawable.bg_cover_placeholder)
                            .into(holder.ivCover);
                } else {
                    int resId = holder.itemView.getContext().getResources().getIdentifier(book.coverResource, "drawable", holder.itemView.getContext().getPackageName());
                    holder.ivCover.setImageResource(resId != 0 ? resId : R.drawable.bg_cover_placeholder);
                }
            } else {
                holder.ivCover.setImageResource(R.drawable.bg_cover_placeholder);
            }
        }

        @Override
        public int getItemCount() { return books.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            android.widget.ImageView ivCover;
            ViewHolder(View v) {
                super(v);
                ivCover = v.findViewById(R.id.iv_completed_cover);
            }
        }
    }
}
