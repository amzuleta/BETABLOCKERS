package com.example.betablockers;

import android.content.Context;
import retrofit2.Response;

public final class ClubCoverFetcher {

    public interface OnCover {
        void onCover(String coverUrl);
    }

    private ClubCoverFetcher() {}

    public static void fillIfMissing(Context context, Club club, OnCover onCover) {
        if (club.currentlyReadingCover != null || club.currentlyReadingTitle == null) return;
        Context app = context.getApplicationContext();
        DbTask.background(() -> {
            try {
                Response<BookResponse> response = OpenLibraryClient.api()
                        .findBook(club.currentlyReadingTitle, club.currentlyReadingAuthor, 5)
                        .execute();
                if (!response.isSuccessful() || response.body() == null || response.body().docs == null) return;
                for (BookResponse.Doc doc : response.body().docs) {
                    String url = doc.getCoverUrl();
                    if (url != null) {
                        club.currentlyReadingCover = url;
                        DbTask.run(app, db -> db.clubDao().update(club),
                                () -> { if (onCover != null) onCover.onCover(url); });
                        return;
                    }
                }
            } catch (Exception ignored) {
                // Offline or no match: keep the placeholder and try again next time.
            }
        });
    }
}
