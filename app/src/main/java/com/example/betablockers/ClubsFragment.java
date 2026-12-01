package com.example.betablockers;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ClubsFragment extends Fragment {

    private AppDatabase db;
    private CommentAdapter commentAdapter;
    private MemberAdapter memberAdapter;
    private int currentClubId = -1;
    private String currentUsername;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_club, container, false);

        db = AppDatabase.getInstance(requireContext());
        SharedPreferences prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("username", "Anonymous");

        setupUI(view);
        loadClubData(view);

        return view;
    }

    private void setupUI(View view) {
        RecyclerView rvMembers = view.findViewById(R.id.rv_club_members);
        memberAdapter = new MemberAdapter();
        rvMembers.setAdapter(memberAdapter);

        RecyclerView rvComments = view.findViewById(R.id.rv_club_comments);
        commentAdapter = new CommentAdapter();
        rvComments.setAdapter(commentAdapter);

        EditText etComment = view.findViewById(R.id.et_club_comment);
        ImageButton btnSend = view.findViewById(R.id.btn_club_send_comment);

        btnSend.setOnClickListener(v -> {
            String body = etComment.getText().toString().trim();
            if (!body.isEmpty() && currentClubId != -1) {
                Comment comment = new Comment(currentClubId, currentUsername, body, System.currentTimeMillis());
                db.clubDao().insertComment(comment);
                etComment.setText("");
                refreshComments();
            }
        });
    }

    private void loadClubData(View view) {
        View layoutNoClubs = view.findViewById(R.id.layout_no_clubs);
        View scrollDetails = view.findViewById(R.id.scroll_club_details);
        View layoutHeader = view.findViewById(R.id.layout_club_header);

        // List<Club> clubs = db.clubDao().getAllClubs();
        
        // FOR DEMO: Let's assume the user hasn't joined any clubs if the DB is empty.
        // We clear the DB on startup or via version bump to ensure empty state.
        List<Club> joinedClubs = db.clubDao().getAllClubs();
        
        if (joinedClubs.isEmpty()) {
            layoutNoClubs.setVisibility(View.VISIBLE);
            scrollDetails.setVisibility(View.GONE);
            // layoutHeader is now inside scrollDetails, so this visibility call is redundant but safe
            
            view.findViewById(R.id.btn_find_clubs).setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToSearch(true);
                }
            });
        } else {
            layoutNoClubs.setVisibility(View.GONE);
            scrollDetails.setVisibility(View.VISIBLE);

            Club club = joinedClubs.get(0);
            currentClubId = club.id;

            ((TextView) view.findViewById(R.id.tv_club_name)).setText(club.name);
            String subtitle = getString(R.string.club_subtitle, club.memberCount);
            ((TextView) view.findViewById(R.id.tv_club_subtitle)).setText(subtitle);
            ((TextView) view.findViewById(R.id.tv_club_book_title)).setText(club.currentlyReadingTitle);
            ((TextView) view.findViewById(R.id.tv_club_book_author)).setText(club.currentlyReadingAuthor);
            ((TextView) view.findViewById(R.id.tv_club_chapter_tag)).setText(club.currentChapter);

            ImageView ivCover = view.findViewById(R.id.tv_club_book_cover);
            int resId = getResources().getIdentifier(club.currentlyReadingCover, "drawable", requireContext().getPackageName());
            ivCover.setImageResource(resId != 0 ? resId : R.drawable.bg_cover_placeholder);

            view.findViewById(R.id.btn_leave_club).setOnClickListener(v -> {
                new Thread(() -> {
                    db.clubDao().delete(club);
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Left " + club.name, Toast.LENGTH_SHORT).show();
                            loadClubData(view);
                        });
                    }
                }).start();
            });

            // Mock members
            List<String> members = new ArrayList<>();
            members.add("Ana");
            members.add("Bob");
            members.add("Charlie");
            members.add("Diana");
            members.add("Ethan");
            memberAdapter.setMembers(members);

            refreshComments();
        }
    }

    private void refreshComments() {
        if (currentClubId != -1) {
            List<Comment> comments = db.clubDao().getCommentsForClub(currentClubId);
            commentAdapter.setComments(comments);
        }
    }
}
