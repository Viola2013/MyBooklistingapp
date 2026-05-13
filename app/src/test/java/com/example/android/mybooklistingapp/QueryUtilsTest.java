package com.example.android.mybooklistingapp;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class QueryUtilsTest {

    private static final String SAMPLE_JSON_RESPONSE = "{\"totalItems\": 2, \"items\": [" +
            "{\"id\": \"1\", \"volumeInfo\": {" +
            "\"title\": \"Android Programming\"," +
            "\"authors\": [\"John Doe\", \"Jane Smith\"]," +
            "\"description\": \"A comprehensive guide to Android.\"," +
            "\"infoLink\": \"https://books.google.com/android\"," +
            "\"imageLinks\": {\"thumbnail\": \"http://books.google.com/android.jpg\"}" +
            "}}," +
            "{\"id\": \"2\", \"volumeInfo\": {" +
            "\"title\": \"Clean Code\"," +
            "\"authors\": [\"Robert C. Martin\"]," +
            "\"infoLink\": \"https://books.google.com/cleancode\"" +
            "}}" +
            "]}";

    @Test
    public void testExtractBookListings() {
        List<BookListing> books = QueryUtils.extractBookListings(SAMPLE_JSON_RESPONSE);

        assertEquals(2, books.size());

        BookListing book1 = books.get(0);
        assertEquals("Android Programming", book1.getBookTitle());
        assertEquals("John Doe, Jane Smith", book1.getAuthor());
        assertEquals("https://books.google.com/android.jpg", book1.getThumbnailUrl()); // Should be upgraded to https
        assertEquals("A comprehensive guide to Android.", book1.getDescription());
        assertEquals("https://books.google.com/android", book1.getInfoLink());

        BookListing book2 = books.get(1);
        assertEquals("Clean Code", book2.getBookTitle());
        assertEquals("Robert C. Martin", book2.getAuthor());
        assertEquals("", book2.getThumbnailUrl());
        assertEquals("No description available.", book2.getDescription());
        assertEquals("https://books.google.com/cleancode", book2.getInfoLink());
    }

    @Test
    public void testExtractBookListingsWithEmptyJson() {
        String emptyJson = "{\"totalItems\": 0}";
        List<BookListing> books = QueryUtils.extractBookListings(emptyJson);
        assertTrue(books.isEmpty());
    }
}
