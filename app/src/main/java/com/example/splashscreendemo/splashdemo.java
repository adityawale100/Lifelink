package com.example.splashscreendemo;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class splashdemo extends AppCompatActivity {

    private ProgressBar progressBar;
    private ImageView iv;
    private FirebaseAuth auth;

    private int progress = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splashdemo);

        progressBar = findViewById(R.id.progressBar);
        iv = findViewById(R.id.splashImage);

        auth = FirebaseAuth.getInstance();

        Animation animation = AnimationUtils.loadAnimation(this, R.anim.animation);
        iv.startAnimation(animation);

        Handler handler = new Handler(Looper.getMainLooper());

        Runnable runnable = new Runnable() {
            @Override
            public void run() {

                progress += 2;
                progressBar.setProgress(progress);

                if (progress < 100) {
                    handler.postDelayed(this, 60);
                } else {

                    // Splash completed, now check login status
                    if (auth.getCurrentUser() != null) {
                        startActivity(new Intent(splashdemo.this, MainActivity.class));
                    } else {
                        startActivity(new Intent(splashdemo.this, Login.class));
                    }

                    finish();
                }
            }
        };

        handler.post(runnable);
    }
}