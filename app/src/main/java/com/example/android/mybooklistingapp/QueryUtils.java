package com.example.android.mybooklistingapp;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class QueryUtils {

    private static final String LOG_TAG = QueryUtils.class.getSimpleName();

    public static List<BookListing> extractBookListings(String json) {
        List<BookListing> bookListings = new ArrayList<>();

        try {
            JSONObject jsonResponse = new JSONObject(json);
            if (jsonResponse.optInt("totalItems") == 0 || !jsonResponse.has("items")) {
                return bookListings;
            }
            JSONArray jsonArray = jsonResponse.getJSONArray("items");

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject bookListObject = jsonArray.getJSONObject(i);
                String id = bookListObject.getString("id");
                JSONObject bookListInfo = bookListObject.getJSONObject("volumeInfo");
                
                String title = bookListInfo.optString("title", "No Title");
                String description = bookListInfo.optString("description", "No description available.");
                String infoLink = bookListInfo.optString("infoLink", "");
                
                String authors;
                if (bookListInfo.has("authors")) {
                    authors = formatAuthorsList(bookListInfo.getJSONArray("authors"));
                } else {
                    authors = "Unknown Author";
                }

                String thumbnailUrl = "";
                if (bookListInfo.has("imageLinks")) {
                    JSONObject imageLinks = bookListInfo.getJSONObject("imageLinks");
                    thumbnailUrl = imageLinks.optString("thumbnail", "");
                    // Ensure the URL uses https
                    if (thumbnailUrl.startsWith("http://")) {
                        thumbnailUrl = thumbnailUrl.replace("http://", "https://");
                    }
                }

                bookListings.add(new BookListing(id, title, authors, thumbnailUrl, description, infoLink));
            }
        } catch (JSONException e) {
            Log.e(LOG_TAG, "Problem parsing the book JSON results", e);
        }

        return bookListings;
    }

    private static String formatAuthorsList(JSONArray authorsList) throws JSONException {
        if (authorsList == null || authorsList.length() == 0) {
            return "";
        }

        StringBuilder authorsBuilder = new StringBuilder();
        for (int i = 0; i < authorsList.length(); i++) {
            if (i > 0) {
                authorsBuilder.append(", ");
            }
            authorsBuilder.append(authorsList.getString(i));
        }
        return authorsBuilder.toString();
    }
}
