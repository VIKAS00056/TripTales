package com.example.triptales.api;

import com.example.triptales.models.ApiResponse;
import com.example.triptales.models.AuthResponse;
import com.example.triptales.models.ForgotPasswordRequest;
import com.example.triptales.models.LoginRequest;
import com.example.triptales.models.RegisterRequest;
import com.example.triptales.models.TripResponse;
import com.example.triptales.models.UpdateProfileRequest;
import com.example.triptales.models.UserResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // Authentication Endpoints
    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("auth/forgot-password")
    Call<ApiResponse> forgotPassword(@Body ForgotPasswordRequest request);

    // User Endpoints
    @GET("users/me")
    Call<UserResponse> getCurrentUser();

    @PUT("users/me")
    Call<UserResponse> updateCurrentUser(@Body UpdateProfileRequest request);

    @GET("users/{id}")
    Call<UserResponse> getUserById(@Path("id") Long id);

    // Trip Exploration Endpoints
    @GET("trips")
    Call<List<TripResponse>> getTrips();

    @GET("trips/popular")
    Call<List<TripResponse>> getPopularTrips();

    @GET("trips/budget")
    Call<List<TripResponse>> getBudgetTrips(@Query("maxBudget") Double maxBudget);

    @GET("trips/search")
    Call<List<TripResponse>> searchTrips(@Query("query") String query);

    @GET("trips/filter")
    Call<List<TripResponse>> filterTrips(
            @Query("category") String category,
            @Query("transportType") String transportType,
            @Query("maxBudget") Double maxBudget,
            @Query("minDuration") Integer minDuration,
            @Query("maxDuration") Integer maxDuration
    );

    @GET("trips/{id}")
    Call<TripResponse> getTripById(@Path("id") Long id);

    @POST("trips")
    Call<TripResponse> createTrip(@Body com.example.triptales.models.CreateTripRequest request);

    // Social Interactions (Likes & Comments)
    @POST("trips/{id}/likes")
    Call<com.example.triptales.models.LikeResponse> likeTrip(@Path("id") Long tripId);

    @DELETE("trips/{id}/likes")
    Call<com.example.triptales.models.LikeResponse> unlikeTrip(@Path("id") Long tripId);

    @GET("trips/{id}/comments")
    Call<List<com.example.triptales.models.CommentResponse>> getComments(@Path("id") Long tripId);

    @POST("trips/{id}/comments")
    Call<com.example.triptales.models.CommentResponse> addComment(
            @Path("id") Long tripId,
            @Body com.example.triptales.models.CommentRequest request
    );

    // Saved Trips / Bookmarks
    @POST("trips/{id}/save")
    Call<ApiResponse> saveTrip(@Path("id") Long tripId);

    @DELETE("trips/{id}/save")
    Call<ApiResponse> unsaveTrip(@Path("id") Long tripId);

    @GET("users/me/saved-trips")
    Call<List<TripResponse>> getSavedTrips();

    // Traveler Insights (Local Foods & Ground Reports)
    @GET("trips/{id}/insights")
    Call<com.example.triptales.models.TripInsightsResponse> getTripInsights(@Path("id") Long tripId);

    // Live Destination Forecast (WeatherAPI.com)
    @GET("trips/{id}/live-forecast")
    Call<com.example.triptales.models.LiveForecastResponse> getLiveForecast(@Path("id") Long tripId);
}
