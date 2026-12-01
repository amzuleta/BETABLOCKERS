package com.example.betablockers;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;

public class BookshelfAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_BOOK = 0;
    private static final int VIEW_TYPE_ADD = 1;

    private List<Book> books = new ArrayList<>();
    private OnAddClickListener onAddClickListener;
    private OnBookClickListener onBookClickListener;

    public interface OnAddClickListener {
        void onAddClick();
    }

    public interface OnBookClickListener {
        void onBookClick(Book book);
    }

    public void setOnAddClickListener(OnAddClickListener listener) {
        this.onAddClickListener = listener;
    }

    public void setOnBookClickListener(OnBookClickListener listener) {
        this.onBookClickListener = listener;
    }

    public void setBooks(List<Book> books) {
        this.books = books;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        if (position < books.size()) {
            return VIEW_TYPE_BOOK;
        } else {
            return VIEW_TYPE_ADD;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_BOOK) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_book_cover, parent, false);
            return new BookViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_add_to_shelf, parent, false);
            return new AddViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == VIEW_TYPE_BOOK) {
            Book book = books.get(position);
            BookViewHolder bookHolder = (BookViewHolder) holder;
            if (book.coverResource != null) {
                if (book.coverResource.startsWith("http")) {
                    Glide.with(holder.itemView.getContext())
                            .load(book.coverResource)
                            .placeholder(R.drawable.bg_cover_placeholder)
                            .error(R.drawable.bg_cover_placeholder)
                            .into(bookHolder.ivCover);
                } else {
                    int resId = holder.itemView.getContext().getResources().getIdentifier(book.coverResource, "drawable", holder.itemView.getContext().getPackageName());
                    if (resId != 0) {
                        bookHolder.ivCover.setImageResource(resId);
                    } else {
                        bookHolder.ivCover.setImageResource(R.drawable.bg_cover_placeholder);
                    }
                }
            } else {
                bookHolder.ivCover.setImageResource(R.drawable.bg_cover_placeholder);
            }
            
            bookHolder.itemView.setOnClickListener(v -> {
                if (onBookClickListener != null) {
                    onBookClickListener.onBookClick(book);
                }
            });
        } else {
            AddViewHolder addHolder = (AddViewHolder) holder;
            addHolder.itemView.setOnClickListener(v -> {
                if (onAddClickListener != null) {
                    onAddClickListener.onAddClick();
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return books.size() + 1;
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_book_cover);
        }
    }

    static class AddViewHolder extends RecyclerView.ViewHolder {
        public AddViewHolder(@NonNull View itemView) {
            super(itemView);
            itemView.findViewById(R.id.layout_add_to_shelf).setClickable(false);
        }
    }
}
