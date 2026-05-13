package com.example.android.mybooklistingapp;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface BookDao {

    @Query("SELECT * FROM favorite_books")
    LiveData<List<BookListing>> getAllFavorites();

    @Query("SELECT * FROM favorite_books")
    List<BookListing> getAllFavoritesSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(BookListing book);

    @Delete
    void delete(BookListing book);

    @Query("SELECT EXISTS(SELECT * FROM favorite_books WHERE mId = :id)")
    boolean isFavorite(String id);
}
