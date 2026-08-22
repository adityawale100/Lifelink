package com.example.splashscreendemo;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;

public class profileFragment extends Fragment {
    MaterialCardView cardEditProfile;
    MaterialCardView cardHealth;
    MaterialCardView cardMedicine;
    MaterialCardView cardSettings;
    MaterialCardView cardHelp;
    MaterialCardView cardLogout;
    TextView tvEmail,tvName;
    String height = "170";
    String weight = "65";
    String age = "20";
    String bloodGroup = "B+";
    String gender = "Male";
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        // Find cards
        cardEditProfile = view.findViewById(R.id.cardEditProfile);
        cardHealth = view.findViewById(R.id.cardHealth);
        cardMedicine = view.findViewById(R.id.cardMedicine);
        cardSettings = view.findViewById(R.id.cardSettings);
        cardHelp = view.findViewById(R.id.cardHelp);
        cardLogout = view.findViewById(R.id.cardLogout);
        tvName=view.findViewById(R.id.tvName);
        tvEmail=view.findViewById(R.id.tvEmail);

        // Edit Profile
        cardEditProfile.setOnClickListener(v -> {

            // Create input fields
            EditText nameInput = new EditText(requireContext());
            nameInput.setHint("Enter your name");
            nameInput.setText("Aditya");

            EditText emailInput = new EditText(requireContext());
            emailInput.setHint("Enter your email");
            emailInput.setText("aditya@email.com");

            // Create layout for dialog
            android.widget.LinearLayout layout = new android.widget.LinearLayout(requireContext());
            layout.setOrientation(android.widget.LinearLayout.VERTICAL);
            layout.setPadding(50, 10, 50, 10);

            layout.addView(nameInput);
            layout.addView(emailInput);

            // Create dialog
            new AlertDialog.Builder(requireContext())
                    .setTitle("Edit Profile")
                    .setView(layout)
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Save", (dialog, which) -> {

                        String name = nameInput.getText().toString().trim();
                        String email = emailInput.getText().toString().trim();

                        tvName.setText(name);
                        tvEmail.setText(email);
                        Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show();
                    }).show();
        });

        // Health Information
        cardHealth.setOnClickListener(v -> {
            // Create input fields
            EditText heightInput = new EditText(requireContext());
            heightInput.setHint("Height in cm");
            heightInput.setText(height);

            EditText weightInput = new EditText(requireContext());
            weightInput.setHint("Weight in kg");
            weightInput.setText(weight);

            EditText ageInput = new EditText(requireContext());
            ageInput.setHint("Age");
            ageInput.setText(age);

            EditText bloodInput = new EditText(requireContext());
            bloodInput.setHint("Blood Group");
            bloodInput.setText(bloodGroup);

            EditText genderInput = new EditText(requireContext());
            genderInput.setHint("Gender");
            genderInput.setText(gender);

            // Create layout
            LinearLayout layout = new LinearLayout(requireContext());
            layout.setOrientation(LinearLayout.VERTICAL);
            int padding = 40;
            layout.setPadding(padding, 10, padding, 10);
            layout.addView(heightInput);
            layout.addView(weightInput);
            layout.addView(ageInput);
            layout.addView(bloodInput);
            layout.addView(genderInput);
            new AlertDialog.Builder(requireContext())
                    .setTitle("Health Information")
                    .setView(layout)
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Save", (dialog, which) -> {
                        height = heightInput.getText().toString().trim();
                        weight = weightInput.getText().toString().trim();
                        age = ageInput.getText().toString().trim();
                        bloodGroup = bloodInput.getText().toString().trim();
                        gender = genderInput.getText().toString().trim();

                        Toast.makeText(requireContext(), "Health information updated", Toast.LENGTH_SHORT).show();
                    }).show();
        });

        // Medicine Reminders
        cardMedicine.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Medicine Reminders", Toast.LENGTH_SHORT).show()
        );

        // Settings
        cardSettings.setOnClickListener(v -> {
            Switch notificationSwitch = new Switch(requireContext());
            notificationSwitch.setText("Notifications");
            notificationSwitch.setTextSize(18);
            notificationSwitch.setChecked(true);

            notificationSwitch.setPadding(30, 25, 30, 25);
            new AlertDialog.Builder(requireContext())
                    .setTitle("Settings")
                    .setView(notificationSwitch)
                    .setPositiveButton("Close", null)
                    .show();
        });

        // Help & Support
        cardHelp.setOnClickListener(v -> {
            LinearLayout layout = new LinearLayout(requireContext());
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(40, 10, 40, 10);
            TextView supportText = new TextView(requireContext());
            supportText.setText(
                    "Need help with Lifelink AI?\n\n" +
                            "For any issue or assistance, please contact support.\n\n" + "Email: support@lifelinkai.com"
            );
            supportText.setTextSize(17);
            supportText.setTextColor(getResources().getColor(android.R.color.black));
            layout.addView(supportText);
            new AlertDialog.Builder(requireContext())
                    .setTitle("Help & Support ❓")
                    .setView(layout).setPositiveButton("Close", null).show();
        });

        // Logout
        cardLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(requireActivity(), Login.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });
        return view;
    }
}