package com.example.triptales.utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.triptales.api.ApiClient;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class ServerConfigDialog {

    public static void show(Context context, Runnable onUpdated) {
        String currentUrl = SharedPrefManager.getInstance(context).getBaseUrl();

        LinearLayout rootLayout = new LinearLayout(context);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        int marginPx = (int) (16 * context.getResources().getDisplayMetrics().density);
        rootLayout.setPadding(marginPx, marginPx / 2, marginPx, marginPx / 2);

        TextView tvInstructions = new TextView(context);
        tvInstructions.setText("Select a connection mode or enter your PC's IP address:");
        tvInstructions.setTextSize(13);
        rootLayout.addView(tvInstructions);

        final EditText input = new EditText(context);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setHint("e.g. 127.0.0.1:8080 or 10.178.95.172:8080");
        input.setText(currentUrl);
        input.setSelection(input.getText().length());
        rootLayout.addView(input);

        // Quick Preset Buttons container
        LinearLayout presetsLayout = new LinearLayout(context);
        presetsLayout.setOrientation(LinearLayout.HORIZONTAL);
        presetsLayout.setWeightSum(2);
        LinearLayout.LayoutParams presetParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        presetParams.topMargin = (int) (8 * context.getResources().getDisplayMetrics().density);
        presetsLayout.setLayoutParams(presetParams);

        Button btnUsb = new MaterialButton(context, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        btnUsb.setText("🔌 USB Mode\n(127.0.0.1)");
        btnUsb.setTextSize(11);
        LinearLayout.LayoutParams btnParams1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        btnParams1.rightMargin = (int) (4 * context.getResources().getDisplayMetrics().density);
        btnUsb.setLayoutParams(btnParams1);
        btnUsb.setOnClickListener(v -> input.setText("http://127.0.0.1:8080/api/"));
        presetsLayout.addView(btnUsb);

        Button btnWifi = new MaterialButton(context, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        btnWifi.setText("📶 Wi-Fi Mode\n(Default IP)");
        btnWifi.setTextSize(11);
        LinearLayout.LayoutParams btnParams2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        btnParams2.leftMargin = (int) (4 * context.getResources().getDisplayMetrics().density);
        btnWifi.setLayoutParams(btnParams2);
        btnWifi.setOnClickListener(v -> input.setText(Constants.BASE_URL));
        presetsLayout.addView(btnWifi);

        rootLayout.addView(presetsLayout);

        // Status text for testing
        TextView tvStatus = new TextView(context);
        tvStatus.setTextSize(12);
        tvStatus.setVisibility(View.GONE);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        statusParams.topMargin = (int) (8 * context.getResources().getDisplayMetrics().density);
        tvStatus.setLayoutParams(statusParams);
        rootLayout.addView(tvStatus);

        // Test connection button
        Button btnTest = new MaterialButton(context, null, com.google.android.material.R.attr.borderlessButtonStyle);
        btnTest.setText("⚡ Test Server Connection");
        btnTest.setTextSize(12);
        btnTest.setOnClickListener(v -> {
            String testUrl = sanitizeUrl(input.getText().toString().trim()) + "trips";
            tvStatus.setVisibility(View.VISIBLE);
            tvStatus.setText("⏳ Testing connection to: " + testUrl + "...");
            tvStatus.setTextColor(0xFF555555);

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(3, TimeUnit.SECONDS)
                    .readTimeout(3, TimeUnit.SECONDS)
                    .build();

            Request req = new Request.Builder().url(testUrl).build();
            client.newCall(req).enqueue(new Callback() {
                final Handler mainHandler = new Handler(Looper.getMainLooper());

                @Override
                public void onFailure(Call call, IOException e) {
                    mainHandler.post(() -> {
                        tvStatus.setText("❌ Connection failed: " + e.getClass().getSimpleName() + "\n" + e.getMessage() +
                                "\nTip: If on USB, run 'adb reverse tcp:8080 tcp:8080'. If on Wi-Fi, ensure Windows Wi-Fi is 'Private'.");
                        tvStatus.setTextColor(0xFFD32F2F);
                    });
                }

                @Override
                public void onResponse(Call call, Response response) {
                    mainHandler.post(() -> {
                        if (response.isSuccessful()) {
                            tvStatus.setText("✅ Connected successfully! Backend responded (HTTP " + response.code() + ").");
                            tvStatus.setTextColor(0xFF2E7D32);
                        } else {
                            tvStatus.setText("⚠️ Server reached, but status code is: " + response.code());
                            tvStatus.setTextColor(0xFFF57C00);
                        }
                    });
                }
            });
        });
        rootLayout.addView(btnTest);

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle("Backend Server Connection")
                .setView(rootLayout)
                .setPositiveButton("Save & Connect", (d, which) -> {
                    String entered = input.getText().toString().trim();
                    if (entered.isEmpty()) {
                        Toast.makeText(context, "IP address / URL cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String formattedUrl = sanitizeUrl(entered);
                    SharedPrefManager.getInstance(context).saveBaseUrl(formattedUrl);
                    ApiClient.resetClient();

                    Toast.makeText(context, "Server updated to:\n" + formattedUrl, Toast.LENGTH_LONG).show();

                    if (onUpdated != null) {
                        onUpdated.run();
                    }
                })
                .setNeutralButton("Reset Default", (d, which) -> {
                    SharedPrefManager.getInstance(context).resetBaseUrl();
                    ApiClient.resetClient();
                    Toast.makeText(context, "Reset to default: " + Constants.BASE_URL, Toast.LENGTH_SHORT).show();
                    if (onUpdated != null) {
                        onUpdated.run();
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();
    }

    public static String sanitizeUrl(String raw) {
        String trimmed = raw.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }

        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            if (!trimmed.endsWith("/api")) {
                trimmed += "/api/";
            } else {
                trimmed += "/";
            }
            return trimmed;
        }

        if (!trimmed.contains(":")) {
            trimmed = trimmed + ":8080";
        }

        return "http://" + trimmed + "/api/";
    }
}
