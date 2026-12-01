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
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
    public interface OnOpenClubListener {
        void onOpenClub(Club club);
    }

    private OnJoinClubListener onJoinClubListener;
    private OnOpenClubListener onOpenClubListener;
    private Map<Integer, Integer> memberCounts = Collections.emptyMap();
    private Set<Integer> joinedClubIds = Collections.emptySet();

    public void setOnJoinClubListener(OnJoinClubListener listener) {
        this.onJoinClubListener = listener;
    }

    public void setOnOpenClubListener(OnOpenClubListener listener) {
        this.onOpenClubListener = listener;
    }

    public void setBooks(List<Book> books) {
        this.books = books;
        this.isShowingClubs = false;
        notifyDataSetChanged();
    }

    public void setClubs(List<Club> clubs, Map<Integer, Integer> memberCounts, Set<Integer> joinedClubIds) {
        this.clubs = clubs;
        this.memberCounts = memberCounts;
        this.joinedClubIds = joinedClubIds;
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
                Integer count = memberCounts.get(club.id);
                int members = count != null ? count : 0;
                holder.tvSubtitle.setText(holder.itemView.getResources()
                        .getQuantityString(R.plurals.member_count_plural, members, members));
            }
            if (holder.tvBookTitle != null) {
                holder.tvBookTitle.setText(club.currentlyReadingTitle);
            }
            if (holder.tvBookAuthor != null) {
                holder.tvBookAuthor.setText(club.currentlyReadingAuthor);
            }

            CoverLoader.load(holder.ivCover, club.currentlyReadingCover);

            boolean joined = joinedClubIds.contains(club.id);
            holder.btnAdd.setText(joined ? R.string.open_club : R.string.join_club);
            holder.btnAdd.setOnClickListener(v -> {
                if (joined) {
                    if (onOpenClubListener != null) onOpenClubListener.onOpenClub(club);
                } else if (onJoinClubListener != null) {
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

            CoverLoader.load(holder.ivCover, book.coverResource);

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
