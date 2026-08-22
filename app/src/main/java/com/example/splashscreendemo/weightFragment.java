package com.example.splashscreendemo;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

public class weightFragment extends Fragment {

    TextInputEditText etHeight, etWeight, etAge;
    RadioGroup radioGender;
    RadioButton rbMale, rbFemale;
    MaterialButton btnCalculate;
    CircularProgressIndicator bmiProgress;
    MaterialCardView resultCard;

    TextView tvBMI, tvStatus, tvTips,weightt,heightt,agee;

    public weightFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_weight, container, false);

        etHeight = view.findViewById(R.id.etHeight);
        etWeight = view.findViewById(R.id.etWeight);
        etAge = view.findViewById(R.id.etAge);
        bmiProgress=view.findViewById(R.id.bmiProgress);
        weightt=view.findViewById(R.id.weight);
        heightt=view.findViewById(R.id.height);
        agee=view.findViewById(R.id.age);

        radioGender = view.findViewById(R.id.radioGender);
        rbMale = view.findViewById(R.id.rbMale);
        rbFemale = view.findViewById(R.id.rbFemale);

        btnCalculate = view.findViewById(R.id.btnCalculate);

        resultCard = view.findViewById(R.id.resultcard);

        tvBMI = view.findViewById(R.id.bmiValue);
        tvStatus = view.findViewById(R.id.bmiStatus);
        tvTips = view.findViewById(R.id.tips);

        resultCard.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateBMI());

        return view;
    }

    private void calculateBMI() {

        String heightText = etHeight.getText().toString().trim();
        String weightText = etWeight.getText().toString().trim();
        String ageText = etAge.getText().toString().trim();

        if (TextUtils.isEmpty(heightText) ||
                TextUtils.isEmpty(weightText) ||
                TextUtils.isEmpty(ageText)) {

            Toast.makeText(getContext(),
                    "Please fill all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (radioGender.getCheckedRadioButtonId() == -1) {

            Toast.makeText(getContext(),
                    "Please select gender",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        double height = Double.parseDouble(heightText);
        double weight = Double.parseDouble(weightText);

        // cm to mtr
        height = height / 100;

        // Formula
        double bmi = weight / (height * height);

        String status;
        String tips;
        int vbmi;

        if (bmi < 18.5) {
            vbmi=30;
            status = "Underweight";
            tips = "• Eat a balanced diet\n• Increase protein intake\n• Consult a doctor if needed";
            bmiProgress.setIndicatorColor(Color.parseColor("#FFA000"));
            tvBMI.setTextColor(Color.parseColor("#FFA000"));
            tvStatus.setTextColor(Color.parseColor("#FFA000"));
        }
        else if (bmi < 25) {
            vbmi=56;
            status = "Normal Weight";

            tips = "• Maintain your diet\n• Exercise regularly\n• Drink enough water";
            bmiProgress.setIndicatorColor(Color.parseColor("#4CAF50"));
            tvBMI.setTextColor(Color.parseColor("#4CAF50"));
            tvStatus.setTextColor(Color.parseColor("#4CAF50"));
        }
        else if (bmi < 30) {
            vbmi=85;
            status = "Overweight";
            tips = "• Reduce junk food\n• Walk 30 minutes daily\n• Eat more vegetables";
            bmiProgress.setIndicatorColor(Color.parseColor("#FF9800"));
            tvBMI.setTextColor(Color.parseColor("#FF9800"));
            tvStatus.setTextColor(Color.parseColor("#FF9800"));

        }
        else {
            vbmi=100;
            status = "Obese";
            tips = "• Follow a healthy diet\n• Exercise regularly\n• Consult a healthcare professional";
            bmiProgress.setIndicatorColor(Color.parseColor("#F44336"));
            tvBMI.setTextColor(Color.parseColor("#F44336"));
            tvStatus.setTextColor(Color.parseColor("#F44336"));        }

        bmiProgress.setProgress(vbmi, true);
        tvBMI.setText(String.format("%.1f", bmi));
        tvStatus.setText(status);
        tvTips.setText(tips);
        weightt.setText("⚖\nWeight\n"+weight+"kg");
        heightt.setText("📏\nHeight\n"+height+"kg");
        agee.setText("📅\nAge\n"+ageText+"kg");

        resultCard.setVisibility(View.VISIBLE);
    }
}