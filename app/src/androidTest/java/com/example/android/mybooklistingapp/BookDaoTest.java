package com.example.android.mybooklistingapp;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class BookDaoTest {
    private BookDao bookDao;
    private BookDatabase db;

    @Before
    public void createDb() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, BookDatabase.class).build();
        bookDao = db.bookDao();
    }

    @After
    public void closeDb() throws IOException {
        db.close();
    }

    @Test
    public void writeBookAndReadInList() throws Exception {
        BookListing book = new BookListing("id123", "Title", "Author", "url", "desc", "link");
        bookDao.insert(book);
        List<BookListing> favorites = bookDao.getAllFavoritesSync();
        assertEquals(1, favorites.size());
        assertEquals("id123", favorites.get(0).getId());
    }

    @Test
    public void deleteBook() throws Exception {
        BookListing book = new BookListing("id123", "Title", "Author", "url", "desc", "link");
        bookDao.insert(book);
        bookDao.delete(book);
        List<BookListing> favorites = bookDao.getAllFavoritesSync();
        assertTrue(favorites.isEmpty());
    }

    @Test
    public void checkIsFavorite() throws Exception {
        BookListing book = new BookListing("id123", "Title", "Author", "url", "desc", "link");
        assertFalse(bookDao.isFavorite("id123"));
        bookDao.insert(book);
        assertTrue(bookDao.isFavorite("id123"));
    }
}
