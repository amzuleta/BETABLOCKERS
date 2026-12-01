package com.example.betablockers;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ClubsFragment extends Fragment {

    public static final String ARG_CLUB_ID = "club_id";

    private static final int MENU_SWITCH_BASE = 1000;
    private static final int MENU_CHAPTER = 1;
    private static final int MENU_CREATE = 2;

    private CommentAdapter commentAdapter;
    private MemberAdapter memberAdapter;
    private SharedPreferences prefs;
    private String currentUsername;
    private Club currentClub;
    private List<Club> myClubs = new ArrayList<>();

    private View layoutNoClubs, scrollDetails;
    private TextView tvName, tvSubtitle, tvBookTitle, tvBookAuthor, tvChapter;
    private ImageView ivCover;
    private RecyclerView rvComments;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_club, container, false);

        prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("username", null);

        layoutNoClubs = view.findViewById(R.id.layout_no_clubs);
        scrollDetails = view.findViewById(R.id.scroll_club_details);
        tvName = view.findViewById(R.id.tv_club_name);
        tvSubtitle = view.findViewById(R.id.tv_club_subtitle);
        tvBookTitle = view.findViewById(R.id.tv_club_book_title);
        tvBookAuthor = view.findViewById(R.id.tv_club_book_author);
        tvChapter = view.findViewById(R.id.tv_club_chapter_tag);
        ivCover = view.findViewById(R.id.tv_club_book_cover);
        rvComments = view.findViewById(R.id.rv_club_comments);

        setupUI(view);

        int requestedId = getArguments() != null ? getArguments().getInt(ARG_CLUB_ID, -1) : -1;
        loadClubs(requestedId);

        return view;
    }

    private void setupUI(View view) {
        RecyclerView rvMembers = view.findViewById(R.id.rv_club_members);
        memberAdapter = new MemberAdapter();
        rvMembers.setAdapter(memberAdapter);

        commentAdapter = new CommentAdapter();
        rvComments.setAdapter(commentAdapter);

        EditText etComment = view.findViewById(R.id.et_club_comment);
        ImageButton btnSend = view.findViewById(R.id.btn_club_send_comment);
        btnSend.setOnClickListener(v -> sendComment(etComment));
        etComment.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendComment(etComment);
                return true;
            }
            return false;
        });

        view.findViewById(R.id.btn_find_clubs).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToSearch(true);
            }
        });
        view.findViewById(R.id.btn_create_club).setOnClickListener(v -> createClub());
        view.findViewById(R.id.btn_leave_club).setOnClickListener(v -> leaveClub());
        view.findViewById(R.id.btn_club_menu).setOnClickListener(this::showClubMenu);
    }

    /** Loads the clubs this user has joined and shows the requested one (or the last viewed, or the first). */
    private void loadClubs(int requestedId) {
        if (currentUsername == null) return;
        DbTask.query(this, db -> db.clubDao().getClubsForUser(currentUsername), clubs -> {
            myClubs = clubs;
            if (clubs.isEmpty()) {
                currentClub = null;
                layoutNoClubs.setVisibility(View.VISIBLE);
                scrollDetails.setVisibility(View.GONE);
                return;
            }
            layoutNoClubs.setVisibility(View.GONE);
            scrollDetails.setVisibility(View.VISIBLE);

            int wanted = requestedId != -1 ? requestedId : prefs.getInt(lastClubKey(), -1);
            Club toShow = clubs.get(0);
            for (Club c : clubs) {
                if (c.id == wanted) {
                    toShow = c;
                    break;
                }
            }
            showClub(toShow);
        });
    }

    private void showClub(Club club) {
        currentClub = club;
        prefs.edit().putInt(lastClubKey(), club.id).apply();

        tvName.setText(club.name);
        tvBookTitle.setText(club.currentlyReadingTitle);
        tvBookAuthor.setText(club.currentlyReadingAuthor);
        bindChapter(club);
        CoverLoader.load(ivCover, club.currentlyReadingCover);
        ClubCoverFetcher.fillIfMissing(requireContext(), club, url -> {
            if (isAdded() && currentClub != null && currentClub.id == club.id) {
                CoverLoader.load(ivCover, url);
            }
        });

        int clubId = club.id;
        DbTask.query(this, db -> db.clubDao().getMemberNames(clubId), members -> {
            if (currentClub == null || currentClub.id != clubId) return;
            memberAdapter.setMembers(members);
            tvSubtitle.setText(getResources().getQuantityString(R.plurals.club_subtitle_plural, members.size(), members.size()));
        });
        refreshComments();
    }

    private void bindChapter(Club club) {
        boolean hasChapter = club.currentChapter != null && !club.currentChapter.isEmpty();
        tvChapter.setVisibility(hasChapter ? View.VISIBLE : View.GONE);
        if (hasChapter) tvChapter.setText(club.currentChapter);
    }

    private void sendComment(EditText etComment) {
        String body = etComment.getText().toString().trim();
        if (body.isEmpty() || currentClub == null || currentUsername == null) return;
        Comment comment = new Comment(currentClub.id, currentUsername, body, System.currentTimeMillis());
        etComment.setText("");
        DbTask.run(this, db -> db.clubDao().insertComment(comment), this::refreshComments);
    }

    private void refreshComments() {
        if (currentClub == null) return;
        int clubId = currentClub.id;
        DbTask.query(this, db -> db.clubDao().getCommentsForClub(clubId), comments -> {
            if (currentClub == null || currentClub.id != clubId) return;
            commentAdapter.setComments(comments);
        });
    }

    private void showClubMenu(View anchor) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        Menu menu = popup.getMenu();
        for (int i = 0; i < myClubs.size(); i++) {
            Club c = myClubs.get(i);
            if (currentClub != null && c.id == currentClub.id) continue;
            menu.add(Menu.NONE, MENU_SWITCH_BASE + i, Menu.NONE, getString(R.string.switch_to_club, c.name));
        }
        menu.add(Menu.NONE, MENU_CHAPTER, Menu.NONE, R.string.update_chapter);
        menu.add(Menu.NONE, MENU_CREATE, Menu.NONE, R.string.create_club);

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id >= MENU_SWITCH_BASE) {
                showClub(myClubs.get(id - MENU_SWITCH_BASE));
            } else if (id == MENU_CHAPTER) {
                updateChapter();
            } else if (id == MENU_CREATE) {
                createClub();
            }
            return true;
        });
        popup.show();
    }

    private void updateChapter() {
        if (currentClub == null) return;
        EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint(R.string.club_chapter_hint);

        Club club = currentClub;
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.update_chapter)
                .setView(input)
                .setPositiveButton(R.string.save, (d, w) -> {
                    String n = input.getText().toString().trim();
                    club.currentChapter = n.isEmpty() ? null : "Chapter " + n;
                    DbTask.run(this, db -> db.clubDao().update(club), () -> bindChapter(club));
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void createClub() {
        ClubCreateDialog.show(this, currentUsername, null, this::loadClubs);
    }

    private void leaveClub() {
        if (currentClub == null) return;
        Club club = currentClub;
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.leave_club)
                .setMessage(getString(R.string.leave_club_confirm, club.name))
                .setPositiveButton(R.string.leave, (d, w) ->
                        DbTask.run(this, db -> db.clubDao().deleteMembership(club.id, currentUsername), () -> {
                            Toast.makeText(getContext(), getString(R.string.left_club, club.name), Toast.LENGTH_SHORT).show();
                            prefs.edit().remove(lastClubKey()).apply();
                            loadClubs(-1);
                        }))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private String lastClubKey() {
        return "last_club_" + currentUsername;
    }
}
