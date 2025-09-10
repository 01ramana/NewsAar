package com.ramana.newslibrary;

import org.ramana.NewsSDK;
import org.ramana.Model.Article;
import android.content.Context;
import android.util.Log;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.ramana.listeners.NewsSDKCallback;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Type;

/**
 * Wrapper around NewsSDK (from JAR)
 * Provides simplified methods for Android apps
 */
public class NewsSdkWrapper {

    private static final String TAG = "NewsSdkWrapper";
    private final NewsSDK newsSDK;
    private final Gson gson;

    /**
     * Constructor with context and debug flag only
     * API key will be passed per request
     */
    public NewsSdkWrapper(Context context, boolean enableLogs) {
        this.newsSDK = NewsSDK.builder()
                .enableLogging(enableLogs)
                .build();
        this.gson = new Gson();
        Log.d(TAG, "NewsSdkWrapper initialized with logging: " + enableLogs);
    }

    /**
     * Get Top Headlines with all parameters
     *
     * @param country Country code (e.g., "in")
     * @param category Category (e.g., "technology")
     * @param apiKey News API key
     * @param callback Response callback
     */
    public void getTopHeadlines(String country, String category, String apiKey, ApiCallback callback) {
        Log.d(TAG, "getTopHeadlines called with country=" + country + ", category=" + category + ", apiKey=" + (apiKey != null ? "***" : "null"));
        Log.d(TAG, "Making API call...");

        newsSDK.getTopHeadlines(
                country,
                category,
                apiKey,
                new NewsSDKCallback() {
                    @Override
                    public void onSuccess(JsonObject response) {
                        try {
                            Log.d(TAG, "API Success! Raw response: " + (response != null ? response.toString() : "null"));

                            if (response == null) {
                                Log.e(TAG, "Response is null in onSuccess");
                                if (callback != null) callback.onError("Empty response from API");
                                return;
                            }

                            List<Article> articles = new ArrayList<>();

                            // Handle the nested structure from JAR: response.data.articles
                            if (response.has("data")) {
                                Log.d(TAG, "Found 'data' field in response");
                                JsonObject dataObject = response.getAsJsonObject("data");
                                if (dataObject.has("articles")) {
                                    JsonArray articlesArray = dataObject.getAsJsonArray("articles");
                                    Type listType = new TypeToken<List<Article>>(){}.getType();
                                    articles = gson.fromJson(articlesArray, listType);
                                    Log.d(TAG, "Parsed " + (articles != null ? articles.size() : 0) + " articles from data.articles");
                                }
                            }
                            // Fallback: try direct articles array
                            else if (response.has("articles")) {
                                Log.d(TAG, "Found direct 'articles' field in response");
                                JsonArray articlesArray = response.getAsJsonArray("articles");
                                Type listType = new TypeToken<List<Article>>(){}.getType();
                                articles = gson.fromJson(articlesArray, listType);
                                Log.d(TAG, "Parsed " + (articles != null ? articles.size() : 0) + " articles from direct articles");
                            } else {
                                Log.w(TAG, "No 'articles' or 'data' field found in response");
                                // Log all available fields
                                Log.d(TAG, "Available fields: " + response.keySet());
                            }

                            if (callback != null) {
                                List<Article> finalArticles = articles != null ? articles : new ArrayList<>();
                                Log.d(TAG, "Calling success callback with " + finalArticles.size() + " articles");
                                callback.onSuccess(finalArticles);
                            }

                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing articles", e);
                            if (callback != null) {
                                callback.onError("Failed to parse articles: " + e.getMessage());
                            }
                        }
                    }

                    @Override
                    public void onError(JsonObject response) {
                        Log.e(TAG, "API onError called with response: " + (response != null ? response.toString() : "null"));

                        String errorMessage = "API request failed";

                        if (response != null) {
                            Log.d(TAG, "Error response fields: " + response.keySet());

                            if (response.has("message")) {
                                errorMessage = response.get("message").getAsString();
                                Log.e(TAG, "Error message: " + errorMessage);
                            } else if (response.has("error")) {
                                errorMessage = response.get("error").getAsString();
                                Log.e(TAG, "Error field: " + errorMessage);
                            } else if (response.has("details")) {
                                errorMessage = response.get("details").getAsString();
                                Log.e(TAG, "Error details: " + errorMessage);
                            } else {
                                Log.e(TAG, "No standard error fields found, full response: " + response.toString());
                                errorMessage = "API Error: " + response.toString();
                            }
                        } else {
                            Log.e(TAG, "Error response is null");
                            errorMessage = "API Error: Empty error response";
                        }

                        if (callback != null) {
                            Log.d(TAG, "Calling error callback with message: " + errorMessage);
                            callback.onError(errorMessage);
                        }
                    }
                }
        );
    }

    /**
     * Get version of the underlying SDK
     */
    public String getSDKVersion() {
        try {
            String version = NewsSDK.getVersion();
            Log.d(TAG, "SDK Version: " + version);
            return version;
        } catch (Exception e) {
            Log.e(TAG, "Error getting SDK version", e);
            return "Unknown";
        }
    }

    /**
     * Cleanup resources
     */
    public void cleanup() {
        // Add any cleanup logic for the SDK if needed
        if (newsSDK != null) {
            // Call any cleanup methods on the SDK if available
            Log.d(TAG, "NewsSdkWrapper cleaned up");
        }
    }

    /**
     * Callback interface for API responses
     */
    public interface ApiCallback {
        void onSuccess(List<Article> articles);
        void onError(String error);
    }
}