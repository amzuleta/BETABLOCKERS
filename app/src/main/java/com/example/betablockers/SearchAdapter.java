package com.example.betablockers;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.ViewHolder> {

    private List<Book> books = new ArrayList<>();
    private OnAddClickListener onAddClickListener;

    public interface OnAddClickListener {
        void onAddClick(Book book);
    }

    public void setBooks(List<Book> books) {
        this.books = books;
        notifyDataSetChanged();
    }

    public void setOnAddClickListener(OnAddClickListener listener) {
        this.onAddClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_search_book, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Book book = books.get(position);
        holder.tvTitle.setText(book.title);
        holder.tvAuthor.setText(book.author);

        int resId = holder.itemView.getContext().getResources().getIdentifier(book.coverResource, "drawable", holder.itemView.getContext().getPackageName());
        if (resId != 0) {
            holder.ivCover.setImageResource(resId);
        } else {
            holder.ivCover.setImageResource(R.drawable.bg_cover_placeholder);
        }

        holder.btnAdd.setOnClickListener(v -> {
            if (onAddClickListener != null) {
                onAddClickListener.onAddClick(book);
            }
        });
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvTitle, tvAuthor;
        MaterialButton btnAdd;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_search_book_cover);
            tvTitle = itemView.findViewById(R.id.tv_search_book_title);
            tvAuthor = itemView.findViewById(R.id.tv_search_book_author);
            btnAdd = itemView.findViewById(R.id.btn_search_add_to_shelf);
        }
    }
}
