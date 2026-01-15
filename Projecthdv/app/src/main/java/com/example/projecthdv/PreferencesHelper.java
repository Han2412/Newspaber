package com.example.projecthdv;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class PreferencesHelper {

    private static final String PREFS_NAME = "MyAppPrefs";
    private static final String FAVOURITES_KEY = "favourites";

    public static boolean isFavourite(Context context, String newspaperId) {
        SharedPreferences preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return preferences.getStringSet(FAVOURITES_KEY, new HashSet<>()).contains(newspaperId);
    }

    public static void addFavourite(Context context, String newspaperId) {
        SharedPreferences preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Set<String> favourites = new HashSet<>(preferences.getStringSet(FAVOURITES_KEY, new HashSet<>()));
        favourites.add(newspaperId);
        preferences.edit().putStringSet(FAVOURITES_KEY, favourites).apply();
    }

    public static void removeFavourite(Context context, String newspaperId) {
        SharedPreferences preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Set<String> favourites = new HashSet<>(preferences.getStringSet(FAVOURITES_KEY, new HashSet<>()));
        favourites.remove(newspaperId);
        preferences.edit().putStringSet(FAVOURITES_KEY, favourites).apply();
    }


}

