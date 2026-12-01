package com.example.betablockers;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.ViewHolder> {

    private List<Book> books = new ArrayList<>();
    private List<Club> clubs = new ArrayList<>();
    private boolean isShowingClubs = false;
    private OnAddClickListener onAddClickListener;

    public interface OnAddClickListener {
        void onAddClick(Book book);
    }

    public interface OnJoinClubListener {
        void onJoinClub(Club club);
    }

    private OnJoinClubListener onJoinClubListener;

    public void setOnJoinClubListener(OnJoinClubListener listener) {
        this.onJoinClubListener = listener;
    }

    public void setBooks(List<Book> books) {
        this.books = books;
        this.isShowingClubs = false;
        notifyDataSetChanged();
    }

    public void setClubs(List<Club> clubs) {
        this.clubs = clubs;
        this.isShowingClubs = true;
        notifyDataSetChanged();
    }

    public void setOnAddClickListener(OnAddClickListener listener) {
        this.onAddClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == 1 ? R.layout.item_search_club : R.layout.item_search_book;
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public int getItemViewType(int position) {
        return isShowingClubs ? 1 : 0;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (isShowingClubs) {
            Club club = clubs.get(position);
            holder.tvTitle.setText(club.name);
            if (holder.tvSubtitle != null) {
                holder.tvSubtitle.setText(holder.itemView.getContext().getString(R.string.members_count, club.memberCount));
            }
            if (holder.tvBookTitle != null) {
                holder.tvBookTitle.setText(club.currentlyReadingTitle);
            }
            if (holder.tvBookAuthor != null) {
                holder.tvBookAuthor.setText(club.currentlyReadingAuthor);
            }

            int resId = holder.itemView.getContext().getResources().getIdentifier(club.currentlyReadingCover, "drawable", holder.itemView.getContext().getPackageName());
            holder.ivCover.setImageResource(resId != 0 ? resId : R.drawable.bg_cover_placeholder);

            holder.btnAdd.setOnClickListener(v -> {
                if (onJoinClubListener != null) {
                    onJoinClubListener.onJoinClub(club);
                }
            });
        } else {
            Book book = books.get(position);
            holder.tvTitle.setText(book.title);
            if (holder.tvAuthor != null) {
                holder.tvAuthor.setText(book.author);
            }
            holder.btnAdd.setText(R.string.add);

            if (book.coverResource != null) {
                if (book.coverResource.startsWith("http")) {
                    Glide.with(holder.itemView.getContext())
                            .load(book.coverResource)
                            .placeholder(R.drawable.bg_cover_placeholder)
                            .error(R.drawable.bg_cover_placeholder)
                            .into(holder.ivCover);
                } else {
                    int resId = holder.itemView.getContext().getResources().getIdentifier(book.coverResource, "drawable", holder.itemView.getContext().getPackageName());
                    if (resId != 0) {
                        holder.ivCover.setImageResource(resId);
                    } else {
                        holder.ivCover.setImageResource(R.drawable.bg_cover_placeholder);
                    }
                }
            } else {
                holder.ivCover.setImageResource(R.drawable.bg_cover_placeholder);
            }

            holder.btnAdd.setOnClickListener(v -> {
                if (onAddClickListener != null) {
                    onAddClickListener.onAddClick(book);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return isShowingClubs ? clubs.size() : books.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvTitle, tvAuthor, tvSubtitle, tvBookTitle, tvBookAuthor;
        MaterialButton btnAdd;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_search_book_cover);
            if (ivCover == null) ivCover = itemView.findViewById(R.id.iv_search_club_cover);
            
            tvTitle = itemView.findViewById(R.id.tv_search_book_title);
            if (tvTitle == null) tvTitle = itemView.findViewById(R.id.tv_search_club_name);
            
            tvAuthor = itemView.findViewById(R.id.tv_search_book_author);
            
            tvSubtitle = itemView.findViewById(R.id.tv_search_club_members);
            tvBookTitle = itemView.findViewById(R.id.tv_search_club_book_title);
            tvBookAuthor = itemView.findViewById(R.id.tv_search_club_book_author);
            
            btnAdd = itemView.findViewById(R.id.btn_search_add_to_shelf);
            if (btnAdd == null) btnAdd = itemView.findViewById(R.id.btn_search_join_club);
        }
    }
}
