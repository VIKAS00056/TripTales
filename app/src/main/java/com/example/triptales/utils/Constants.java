package com.example.triptales.utils;

public class Constants {
    // Backend API Base URL (Configured for wireless Wi-Fi connection to your PC)
    public static final String BASE_URL = "http://10.178.95.172:8080/api/";

    // SharedPreferences Keys
    public static final String PREF_NAME = "TripTalesPrefs";
    public static final String KEY_BASE_URL = "customBaseUrl";
    public static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    public static final String KEY_TOKEN = "jwtToken";
    public static final String KEY_USER_ID = "userId";
    public static final String KEY_USER_NAME = "userName";
    public static final String KEY_USER_EMAIL = "userEmail";
    public static final String KEY_USER_BIO = "userBio";
    public static final String KEY_USER_AVATAR = "userAvatar";

    // Intent Extras
    public static final String EXTRA_TRIP_ID = "tripId";
    public static final String EXTRA_TRIP_TITLE = "tripTitle";
    public static final String EXTRA_CATEGORY = "categoryName";

    // Travel Categories
    public static final String[] CATEGORIES = {
            "All",
            "Adventure",
            "Nature",
            "Beach",
            "Historical",
            "Religious",
            "Road Trips",
            "Trekking",
            "Wildlife"
    };

    // Transportation Modes
    public static final String[] TRANSPORT_MODES = {
            "Bus",
            "Train",
            "Car",
            "Bike",
            "Flight",
            "Other"
    };
}
