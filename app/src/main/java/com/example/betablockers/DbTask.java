package com.example.betablockers;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.fragment.app.Fragment;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public final class DbTask {

    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final ExecutorService NETWORK = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public interface Work<T> {
        T run(AppDatabase db);
    }

    public interface Callback<T> {
        void onResult(T result);
    }

    public interface VoidWork {
        void run(AppDatabase db);
    }

    private DbTask() {}

    public static <T> void query(Context context, Work<T> work, Callback<T> callback) {
        AppDatabase db = AppDatabase.getInstance(context);
        IO.execute(() -> {
            T result = work.run(db);
            if (callback != null) MAIN.post(() -> callback.onResult(result));
        });
    }

    public static <T> void query(Fragment fragment, Work<T> work, Callback<T> callback) {
        AppDatabase db = AppDatabase.getInstance(fragment.requireContext());
        IO.execute(() -> {
            T result = work.run(db);
            if (callback != null) {
                MAIN.post(() -> {
                    if (fragment.isAdded() && fragment.getView() != null) {
                        callback.onResult(result);
                    }
                });
            }
        });
    }

    public static void run(Fragment fragment, VoidWork work, Runnable done) {
        query(fragment, db -> { work.run(db); return Boolean.TRUE; }, ignored -> { if (done != null) done.run(); });
    }

    public static void run(Context context, VoidWork work, Runnable done) {
        query(context, db -> { work.run(db); return Boolean.TRUE; }, ignored -> { if (done != null) done.run(); });
    }

    public static void background(Runnable work) {
        NETWORK.execute(work);
    }

    public static void onMain(Runnable work) {
        MAIN.post(work);
    }
}
