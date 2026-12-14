package com.example.triptales.api;

import android.content.Context;

import com.example.triptales.utils.Constants;
import com.example.triptales.utils.SharedPrefManager;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static Retrofit retrofit = null;
    private static ApiService apiService = null;
    private static String currentBaseUrl = null;

    public static synchronized void resetClient() {
        retrofit = null;
        apiService = null;
        currentBaseUrl = null;
    }

    public static synchronized ApiService getApiService(Context context) {
        String baseUrl = SharedPrefManager.getInstance(context).getBaseUrl();
        if (apiService == null || currentBaseUrl == null || !currentBaseUrl.equals(baseUrl)) {
            currentBaseUrl = baseUrl;
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(2, TimeUnit.SECONDS)
                    .readTimeout(5, TimeUnit.SECONDS)
                    .writeTimeout(5, TimeUnit.SECONDS)
                    .addInterceptor(chain -> {
                        Request originalRequest = chain.request();
                        Request.Builder builder = originalRequest.newBuilder()
                                .header("Accept", "application/json")
                                .header("Content-Type", "application/json");

                        String token = SharedPrefManager.getInstance(context).getAuthToken();
                        if (token != null && !token.isEmpty()) {
                            builder.header("Authorization", "Bearer " + token);
                        }

                        return chain.proceed(builder.build());
                    })
                    .addInterceptor(chain -> {
                        Request request = chain.request();
                        try {
                            return chain.proceed(request);
                        } catch (IOException originalException) {
                            HttpUrl url = request.url();
                            String currentHost = url.host();
                            String fallbackHost = null;

                            // Fallback logic: if Wi-Fi IP failed, try 127.0.0.1 (USB adb reverse)
                            if (!"127.0.0.1".equals(currentHost) && !"localhost".equals(currentHost)) {
                                fallbackHost = "127.0.0.1";
                            } else {
                                try {
                                    HttpUrl defaultUrl = HttpUrl.parse(Constants.BASE_URL);
                                    if (defaultUrl != null && !defaultUrl.host().equals(currentHost)) {
                                        fallbackHost = defaultUrl.host();
                                    }
                                } catch (Exception ignored) {}
                            }

                            if (fallbackHost != null && !fallbackHost.equals(currentHost)) {
                                HttpUrl newUrl = url.newBuilder().host(fallbackHost).build();
                                Request retryRequest = request.newBuilder().url(newUrl).build();
                                try {
                                    Response response = chain.proceed(retryRequest);
                                    if (response.isSuccessful()) {
                                        SharedPrefManager.getInstance(context)
                                                .saveBaseUrl("http://" + fallbackHost + ":" + url.port() + "/api/");
                                    }
                                    return response;
                                } catch (IOException retryException) {
                                    throw originalException;
                                }
                            }
                            throw originalException;
                        }
                    })
                    .addInterceptor(loggingInterceptor)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            apiService = retrofit.create(ApiService.class);
        }
        return apiService;
    }
}
