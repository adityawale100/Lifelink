package com.example.splashscreendemo;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

public class nearbyhospitalFragment extends Fragment {

    MaterialButton btnGoogleMaps;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,@Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_nearbyhospital, container, false);
        btnGoogleMaps = view.findViewById(R.id.btnGoogleMaps);
        btnGoogleMaps.setOnClickListener(v -> openGoogleMaps());
        return view;
    }
    void openGoogleMaps() {
        // Search nearby hospitals
        Uri uri = Uri.parse("geo:0,0?q=nearby hospitals");
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);

        // Open in Google Maps
        intent.setPackage("com.google.android.apps.maps");

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {

            // If GMaps is not in devies
            Uri browserUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=hospitals");

            Intent browserIntent = new Intent(Intent.ACTION_VIEW, browserUri);
            startActivity(browserIntent);
        }
    }
}