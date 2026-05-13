package com.example.android.mybooklistingapp;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "favorite_books")
public class BookListing {

    @PrimaryKey
    @NonNull
    private final String mId;
    private final String mBookTitle;
    private final String mAuthor;
    private final String mThumbnailUrl;
    private final String mDescription;
    private final String mInfoLink;

    public BookListing(@NonNull String id, String bookTitle, String author, String thumbnailUrl, String description, String infoLink) {
        this.mId = id;
        this.mBookTitle = bookTitle;
        this.mAuthor = author;
        this.mThumbnailUrl = thumbnailUrl;
        this.mDescription = description;
        this.mInfoLink = infoLink;
    }

    @NonNull
    public String getId() {
        return mId;
    }

    public String getBookTitle() {
        return mBookTitle;
    }

    public String getAuthor() {
        return mAuthor;
    }

    public String getThumbnailUrl() {
        return mThumbnailUrl;
    }

    public String getDescription() {
        return mDescription;
    }

    public String getInfoLink() {
        return mInfoLink;
    }
}
