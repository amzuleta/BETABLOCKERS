package com.example.betablockers;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.fragment.app.Fragment;

public final class ClubCreateDialog {

    public interface OnCreated {
        void onCreated(int clubId);
    }

    private ClubCreateDialog() {}

    public static void show(Fragment fragment, String username, String suggestedName, OnCreated onCreated) {
        if (username == null) return;
        View view = LayoutInflater.from(fragment.requireContext()).inflate(R.layout.dialog_create_club, null);
        EditText etName = view.findViewById(R.id.et_create_club_name);
        EditText etTitle = view.findViewById(R.id.et_create_club_book_title);
        EditText etAuthor = view.findViewById(R.id.et_create_club_book_author);
        EditText etChapter = view.findViewById(R.id.et_create_club_chapter);
        if (suggestedName != null) etName.setText(suggestedName);

        AlertDialog dialog = new AlertDialog.Builder(fragment.requireContext())
                .setTitle(R.string.create_club)
                .setView(view)
                .setPositiveButton(R.string.create, null) // wired below so we can validate first
                .setNegativeButton(android.R.string.cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String title = etTitle.getText().toString().trim();
            String author = etAuthor.getText().toString().trim();
            String chapter = etChapter.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError(fragment.getString(R.string.required));
                return;
            }
            if (title.isEmpty()) {
                etTitle.setError(fragment.getString(R.string.required));
                return;
            }
            String chapterLabel = chapter.isEmpty() ? null : "Chapter " + chapter;

            Club club = new Club(name, title, author, null, chapterLabel, username);
            DbTask.query(fragment, db -> {
                int id = (int) db.clubDao().insert(club);
                db.clubDao().insertMembership(new Membership(id, username, System.currentTimeMillis()));
                return id;
            }, id -> {
                dialog.dismiss();
                Toast.makeText(fragment.getContext(), fragment.getString(R.string.club_created, name), Toast.LENGTH_SHORT).show();
                if (onCreated != null) onCreated.onCreated(id);
            });
        }));
        dialog.show();
    }
}
