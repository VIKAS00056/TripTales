package com.example.triptales;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Launcher trampoline that forwards to activities.MainActivity.
 */
public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = new Intent(this, com.example.triptales.activities.MainActivity.class);
        startActivity(intent);
        finish();
    }
}
