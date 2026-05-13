package com.example.android.mybooklistingapp;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.mybooklistingapp.databinding.ActivityMainBinding;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String GOOGLE_BOOKS_API_URL = "https://www.googleapis.com/books/v1/volumes?q=";
    private static final String API_KEY = BuildConfig.API_KEY;

    private ActivityMainBinding binding;
    private BookAdapter mAdapter;
    private BookDatabase mDb;
    private boolean mShowingFavorites = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mDb = BookDatabase.getInstance(this);
        mAdapter = new BookAdapter();
        
        mDb.bookDao().getAllFavorites().observe(this, favorites -> {
            List<String> ids = new ArrayList<>();
            for (BookListing book : favorites) {
                ids.add(book.getId());
            }
            mAdapter.setFavoriteIds(ids);
            if (mShowingFavorites) {
                mAdapter.setBooks(favorites);
                if (favorites.isEmpty()) {
                    binding.noBooksFound.setText(R.string.no_favorites);
                    binding.emptyStateContainer.setVisibility(View.VISIBLE);
                } else {
                    binding.emptyStateContainer.setVisibility(View.GONE);
                }
            }
        });

        mAdapter.setOnFavoriteClickListener(this::toggleFavorite);

        binding.recyclerView.setAdapter(mAdapter);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));

        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_favorites) {
                toggleShowFavorites();
                return true;
            }
            return false;
        });

        binding.searchBtn.setOnClickListener(v -> {
            String query = Objects.requireNonNull(binding.editText.getText()).toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter a search term", Toast.LENGTH_SHORT).show();
            } else {
                searchBooks(query);
            }
        });

        binding.editText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE || 
                actionId == EditorInfo.IME_ACTION_GO || (event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER)) {
                String query = Objects.requireNonNull(binding.editText.getText()).toString().trim();
                if (!query.isEmpty()) {
                    searchBooks(query);
                    return true;
                }
            }
            return false;
        });

        binding.swipeRefresh.setOnRefreshListener(() -> {
            String query = Objects.requireNonNull(binding.editText.getText()).toString().trim();
            if (!query.isEmpty()) {
                searchBooks(query);
            } else {
                binding.swipeRefresh.setRefreshing(false);
            }
        });

        if (savedInstanceState != null) {
            mShowingFavorites = savedInstanceState.getBoolean("showing_favorites", false);
            String savedQuery = savedInstanceState.getString("search_query", "");
            if (mShowingFavorites) {
                mShowingFavorites = false; 
                toggleShowFavorites();
            } else if (!savedQuery.isEmpty()) {
                binding.editText.setText(savedQuery);
                // Ensure initial state is hidden immediately to avoid test race conditions
                binding.emptyStateContainer.setVisibility(View.GONE);
                binding.progressIndicator.setVisibility(View.VISIBLE);
                // Delay slightly to ensure UI is settled after rotation
                binding.editText.postDelayed(() -> searchBooks(savedQuery), 200);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("showing_favorites", mShowingFavorites);
        outState.putString("search_query", Objects.requireNonNull(binding.editText.getText()).toString());
    }

    private void searchBooks(String query) {
        if (query == null || query.trim().isEmpty()) {
            Log.d("MainActivity", "searchBooks: query is empty, skipping");
            return;
        }
        
        // Prevent multiple simultaneous requests
        if (binding.progressIndicator.getVisibility() == View.VISIBLE) {
            Log.d("MainActivity", "searchBooks: search already in progress, skipping");
            return;
        }

        Log.d("MainActivity", "searchBooks: starting search for query=" + query);
        mShowingFavorites = false;
        
        // Ensure initial state is hidden immediately
        binding.emptyStateContainer.setVisibility(View.GONE);
        binding.progressIndicator.setVisibility(View.VISIBLE);
        
        if (isNetworkAvailable()) {
            ExecutorService executor = Executors.newSingleThreadExecutor();
            Handler handler = new Handler(Looper.getMainLooper());

            executor.execute(() -> {
                String response = null;
                try {
                    String encodedQuery = URLEncoder.encode(query, "UTF-8");
                    String url = GOOGLE_BOOKS_API_URL + encodedQuery + "&maxResults=20&key=" + API_KEY;
                    Log.d("MainActivity", "searchBooks: making request to " + url);
                    response = makeHttpRequest(url);
                } catch (IOException e) {
                    Log.e("MainActivity", "Error making HTTP request", e);
                }

                final String finalResponse = response;
                handler.post(() -> {
                    Log.d("MainActivity", "searchBooks: response received, finalResponse null? " + (finalResponse == null));
                    binding.progressIndicator.setVisibility(View.GONE);
                    binding.swipeRefresh.setRefreshing(false);

                    if (finalResponse != null) {
                        List<BookListing> books = QueryUtils.extractBookListings(finalResponse);
                        Log.d("MainActivity", "searchBooks: books extracted, count=" + (books != null ? books.size() : 0));
                        if (books != null && !books.isEmpty()) {
                            mAdapter.setBooks(books);
                            binding.emptyStateContainer.setVisibility(View.GONE);
                        } else {
                            mAdapter.clear();
                            binding.noBooksFound.setText(R.string.no_books_found);
                            binding.emptyStateContainer.setVisibility(View.VISIBLE);
                        }
                    } else {
                        mAdapter.clear();
                        binding.noBooksFound.setText(R.string.error_fetching_data);
                        binding.emptyStateContainer.setVisibility(View.VISIBLE);
                    }
                });
            });
        } else {
            Log.d("MainActivity", "searchBooks: no network available");
            binding.swipeRefresh.setRefreshing(false);
            mAdapter.clear();
            binding.noBooksFound.setText(R.string.no_internet_connection);
            binding.emptyStateContainer.setVisibility(View.VISIBLE);
        }
    }

    private String makeHttpRequest(String urlString) throws IOException {
        String jsonResponse = null;
        HttpURLConnection urlConnection = null;
        InputStream inputStream = null;
        try {
            URL url = new URL(urlString);
            urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setReadTimeout(10000 /* milliseconds */);
            urlConnection.setConnectTimeout(15000 /* milliseconds */);
            urlConnection.setRequestMethod("GET");
            urlConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 11; Pixel 5) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/90.0.4430.91 Mobile Safari/537.36");
            urlConnection.setRequestProperty("X-Android-Package", getPackageName());
            // Note: In a real app, you should fetch the SHA-1 at runtime, but for now we'll try with just the package name
            // or suggest the user to remove restrictions in the console.
            urlConnection.connect();

            int responseCode = urlConnection.getResponseCode();
            if (responseCode == 200) {
                inputStream = urlConnection.getInputStream();
                jsonResponse = readFromStream(inputStream);
            } else {
                Log.e("MainActivity", "Error response code: " + responseCode);
                InputStream errorStream = urlConnection.getErrorStream();
                if (errorStream != null) {
                    String errorDetail = readFromStream(errorStream);
                    Log.e("MainActivity", "Error details: " + errorDetail);
                }
            }
        } finally {
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
            if (inputStream != null) {
                inputStream.close();
            }
        }
        return jsonResponse;
    }

    private String readFromStream(InputStream inputStream) throws IOException {
        StringBuilder output = new StringBuilder();
        if (inputStream != null) {
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
            BufferedReader reader = new BufferedReader(inputStreamReader);
            String line = reader.readLine();
            while (line != null) {
                output.append(line);
                line = reader.readLine();
            }
        }
        return output.toString();
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {
            Network activeNetwork = connectivityManager.getActiveNetwork();
            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
            return capabilities != null && (
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            );
        }
        return false;
    }

    private void toggleFavorite(BookListing book) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            if (checkFavoriteSync(book.getId())) {
                mDb.bookDao().delete(book);
            } else {
                mDb.bookDao().insert(book);
            }
        });
    }

    private boolean checkFavoriteSync(String bookId) {
        return mDb.bookDao().isFavorite(bookId);
    }

    private void toggleShowFavorites() {
        mShowingFavorites = !mShowingFavorites;
        if (mShowingFavorites) {
            // Trigger UI update by fetching current favorites
            ExecutorService executor = Executors.newSingleThreadExecutor();
            Handler handler = new Handler(Looper.getMainLooper());
            executor.execute(() -> {
                List<BookListing> favorites = mDb.bookDao().getAllFavoritesSync();
                handler.post(() -> {
                    if (mShowingFavorites) {
                        if (favorites != null && !favorites.isEmpty()) {
                            mAdapter.setBooks(favorites);
                            binding.emptyStateContainer.setVisibility(View.GONE);
                        } else {
                            mAdapter.clear();
                            binding.noBooksFound.setText(R.string.no_favorites);
                            binding.emptyStateContainer.setVisibility(View.VISIBLE);
                        }
                    }
                });
            });
        } else {
            mAdapter.clear();
            binding.noBooksFound.setText(R.string.search_instruction);
            binding.emptyStateContainer.setVisibility(View.VISIBLE);
        }
    }
}
