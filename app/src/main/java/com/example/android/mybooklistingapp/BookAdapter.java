package com.example.android.mybooklistingapp;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.android.mybooklistingapp.databinding.BookItemBinding;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BookAdapter extends ListAdapter<BookListing, BookAdapter.BookViewHolder> {

    private static final String PAYLOAD_FAVORITE = "PAYLOAD_FAVORITE";

    public interface OnFavoriteClickListener {
        void onFavoriteClick(BookListing book);
    }

    private final Set<String> mFavoriteIds = new HashSet<>();
    private OnFavoriteClickListener mFavoriteListener;

    private static final DiffUtil.ItemCallback<BookListing> DIFF_CALLBACK = new DiffUtil.ItemCallback<BookListing>() {
        @Override
        public boolean areItemsTheSame(@NonNull BookListing oldItem, @NonNull BookListing newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull BookListing oldItem, @NonNull BookListing newItem) {
            return oldItem.getBookTitle().equals(newItem.getBookTitle()) &&
                    oldItem.getAuthor().equals(newItem.getAuthor()) &&
                    oldItem.getDescription().equals(newItem.getDescription()) &&
                    oldItem.getThumbnailUrl().equals(newItem.getThumbnailUrl()) &&
                    oldItem.getInfoLink().equals(newItem.getInfoLink());
        }
    };

    public BookAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setFavoriteIds(List<String> ids) {
        Set<String> oldIds = new HashSet<>(mFavoriteIds);
        mFavoriteIds.clear();
        if (ids != null) {
            mFavoriteIds.addAll(ids);
        }

        List<BookListing> currentBooks = getCurrentList();
        if (currentBooks.isEmpty()) return;

        // Efficiently notify only items whose favorite status changed
        for (int i = 0; i < currentBooks.size(); i++) {
            String id = currentBooks.get(i).getId();
            if (oldIds.contains(id) != mFavoriteIds.contains(id)) {
                notifyItemChanged(i, PAYLOAD_FAVORITE);
            }
        }
    }

    public void setOnFavoriteClickListener(OnFavoriteClickListener listener) {
        this.mFavoriteListener = listener;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        BookItemBinding binding = BookItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new BookViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        BookListing currentBook = getItem(position);
        boolean isFav = mFavoriteIds.contains(currentBook.getId());
        holder.bind(currentBook, mFavoriteListener, isFav);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position, @NonNull List<Object> payloads) {
        if (!payloads.isEmpty()) {
            for (Object payload : payloads) {
                if (PAYLOAD_FAVORITE.equals(payload)) {
                    BookListing currentBook = getItem(position);
                    boolean isFav = mFavoriteIds.contains(currentBook.getId());
                    holder.updateFavoriteIcon(isFav);
                }
            }
        } else {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    /**
     * Set the list of books to display. ListAdapter handles the diffing on a background thread.
     */
    public void setBooks(List<BookListing> newBooks) {
        submitList(newBooks);
    }

    /**
     * Clear the list of books.
     */
    public void clear() {
        submitList(null);
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        private final BookItemBinding binding;

        public BookViewHolder(BookItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(BookListing book, OnFavoriteClickListener listener, boolean isFavorite) {
            binding.bookTitle.setText(book.getBookTitle());
            binding.bookAuthor.setText(book.getAuthor());
            binding.bookDescription.setText(book.getDescription());

            updateFavoriteIcon(isFavorite);

            binding.btnFavorite.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFavoriteClick(book);
                }
            });

            binding.getRoot().setOnClickListener(v -> {
                if (book.getInfoLink() != null && !book.getInfoLink().isEmpty()) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(book.getInfoLink()));
                    v.getContext().startActivity(intent);
                }
            });

            Glide.with(binding.bookThumbnail.getContext())
                    .load(book.getThumbnailUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(binding.bookThumbnail);
        }

        public void updateFavoriteIcon(boolean isFavorite) {
            if (isFavorite) {
                binding.btnFavorite.setImageResource(R.drawable.ic_favorite_filled);
            } else {
                binding.btnFavorite.setImageResource(R.drawable.ic_favorite_border);
            }
        }
    }
}
