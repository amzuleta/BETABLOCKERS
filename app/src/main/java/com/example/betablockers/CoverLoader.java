package com.example.betablockers;

import android.content.Context;
import android.widget.ImageView;
import com.bumptech.glide.Glide;

public final class CoverLoader {

    private CoverLoader() {}

    public static void load(ImageView view, String cover) {
        Context ctx = view.getContext();
        if (cover == null || cover.isEmpty()) {
            Glide.with(ctx).clear(view);
            view.setImageResource(R.drawable.bg_cover_placeholder);
            return;
        }
        if (cover.startsWith("http")) {
            Glide.with(ctx)
                    .load(cover)
                    .placeholder(R.drawable.bg_cover_placeholder)
                    .error(R.drawable.bg_cover_placeholder)
                    .centerCrop()
                    .into(view);
            return;
        }
        int resId = ctx.getResources().getIdentifier(cover, "drawable", ctx.getPackageName());
        Glide.with(ctx).clear(view);
        view.setImageResource(resId != 0 ? resId : R.drawable.bg_cover_placeholder);
    }
}
