
package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class SplashActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            // Initialize SessionManager
            SessionManager sessionManager =
                    new SessionManager(SplashActivity.this);

            Intent intent;

            // Check saved login status
            if (sessionManager.isLoggedIn()) {

                // User is already logged in
                intent = new Intent(
                        SplashActivity.this,
                        DashboardActivity.class
                );

            } else {

                // User is not logged in
                intent = new Intent(
                        SplashActivity.this,
                        LoginActivity.class
                );
            }

            startActivity(intent);
            finish();

        }, 2000);
    }
}
