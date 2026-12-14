package com.example.triptales.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.triptales.models.TripResponse;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

public class BookmarkManager {

    public interface OnBookmarkChangeListener {
        void onBookmarkChanged();
    }

    private static final String PREF_BOOKMARKS = "TripTalesBookmarks";
    private static final String KEY_SAVED_IDS = "saved_trip_ids";
    private static final String KEY_SAVED_TRIPS_JSON = "saved_trips_json";

    private static BookmarkManager instance;
    private final SharedPreferences prefs;
    private final Gson gson;
    private final List<OnBookmarkChangeListener> listeners = new CopyOnWriteArrayList<>();

    private BookmarkManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_BOOKMARKS, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    public static synchronized BookmarkManager getInstance(Context context) {
        if (instance == null) {
            instance = new BookmarkManager(context);
        }
        return instance;
    }

    public void addListener(OnBookmarkChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(OnBookmarkChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    private void notifyListeners() {
        for (OnBookmarkChangeListener listener : listeners) {
            try {
                listener.onBookmarkChanged();
            } catch (Exception ignored) {}
        }
    }

    public synchronized boolean isBookmarked(Long tripId) {
        if (tripId == null) return false;
        Set<String> idSet = prefs.getStringSet(KEY_SAVED_IDS, null);
        return idSet != null && idSet.contains(String.valueOf(tripId));
    }

    public synchronized void saveBookmark(TripResponse trip) {
        if (trip == null || trip.getId() == null) return;

        trip.setIsSaved(true);

        // Update ID Set
        Set<String> currentIds = new HashSet<>(prefs.getStringSet(KEY_SAVED_IDS, new HashSet<>()));
        currentIds.add(String.valueOf(trip.getId()));

        // Update Full Trip List
        List<TripResponse> trips = getSavedTrips();
        // Remove existing copy if present
        Iterator<TripResponse> it = trips.iterator();
        while (it.hasNext()) {
            TripResponse t = it.next();
            if (t.getId() != null && t.getId().equals(trip.getId())) {
                it.remove();
                break;
            }
        }
        trips.add(0, trip); // Add to the top of saved trips

        prefs.edit()
                .putStringSet(KEY_SAVED_IDS, currentIds)
                .putString(KEY_SAVED_TRIPS_JSON, gson.toJson(trips))
                .apply();

        notifyListeners();
    }

    public synchronized void removeBookmark(Long tripId) {
        if (tripId == null) return;

        // Update ID Set
        Set<String> currentIds = new HashSet<>(prefs.getStringSet(KEY_SAVED_IDS, new HashSet<>()));
        currentIds.remove(String.valueOf(tripId));

        // Update Full Trip List
        List<TripResponse> trips = getSavedTrips();
        Iterator<TripResponse> it = trips.iterator();
        while (it.hasNext()) {
            TripResponse t = it.next();
            if (t.getId() != null && t.getId().equals(tripId)) {
                it.remove();
                break;
            }
        }

        prefs.edit()
                .putStringSet(KEY_SAVED_IDS, currentIds)
                .putString(KEY_SAVED_TRIPS_JSON, gson.toJson(trips))
                .apply();

        notifyListeners();
    }

    public synchronized List<TripResponse> getSavedTrips() {
        String json = prefs.getString(KEY_SAVED_TRIPS_JSON, null);
        if (json != null && !json.trim().isEmpty()) {
            try {
                Type listType = new TypeToken<List<TripResponse>>() {}.getType();
                List<TripResponse> list = gson.fromJson(json, listType);
                if (list != null) {
                    for (TripResponse t : list) {
                        t.setIsSaved(true);
                    }
                    return list;
                }
            } catch (Exception ignored) {}
        }
        return new ArrayList<>();
    }

    public synchronized void syncFromBackend(List<TripResponse> backendTrips) {
        if (backendTrips == null || backendTrips.isEmpty()) return;

        Set<String> idSet = new HashSet<>(prefs.getStringSet(KEY_SAVED_IDS, new HashSet<>()));
        List<TripResponse> localList = getSavedTrips();

        for (TripResponse remote : backendTrips) {
            if (remote.getId() != null) {
                remote.setIsSaved(true);
                idSet.add(String.valueOf(remote.getId()));

                boolean found = false;
                for (int i = 0; i < localList.size(); i++) {
                    if (remote.getId().equals(localList.get(i).getId())) {
                        localList.set(i, remote);
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    localList.add(remote);
                }
            }
        }

        prefs.edit()
                .putStringSet(KEY_SAVED_IDS, idSet)
                .putString(KEY_SAVED_TRIPS_JSON, gson.toJson(localList))
                .apply();

        notifyListeners();
    }
}
