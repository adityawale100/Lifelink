package com.example.splashscreendemo;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.GenerativeBackend;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.GenerationConfig;
import com.google.firebase.ai.type.Schema;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;


public class infomedFragment extends Fragment {

    // INPUT
    TextInputEditText etMedicineName;
    TextInputEditText etMedicineStrength;
    MaterialButton btnGetMedicineInfo;
    MaterialCardView medicineInfoCard;
    TextView tvGeneralInfo,tvPrecautions,tvWhenToTake,tvSuitableFor,tvMedicineUses,tvResultMedicineName,tvMedicineDisclaimer,tvResultTitle;

    // GEMINI
    GenerativeModelFutures model;
    final Executor executor = Executors.newSingleThreadExecutor();
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_infomed, container, false);

        etMedicineName = view.findViewById(R.id.etMedicineName);
        etMedicineStrength = view.findViewById(R.id.etMedicineStrength);

        btnGetMedicineInfo = view.findViewById(R.id.btnGetMedicineInfo);

        medicineInfoCard = view.findViewById(R.id.medicineInfoCard);
        tvResultTitle = view.findViewById(R.id.tvResultTitle);
        tvMedicineDisclaimer = view.findViewById(R.id.tvMedicineDisclaimer);
        tvResultMedicineName = view.findViewById(R.id.tvResultMedicineName);
        tvMedicineUses = view.findViewById(R.id.tvMedicineUses);
        tvSuitableFor = view.findViewById(R.id.tvSuitableFor);
        tvWhenToTake = view.findViewById(R.id.tvWhenToTake);
        tvGeneralInfo =view.findViewById(R.id.tvGeneralInfo);
        tvPrecautions = view.findViewById(R.id.tvPrecautions);

        // INITIALIZE GEMINI
        initializeGemini();

        // BUTTON CLICK
        btnGetMedicineInfo.setOnClickListener(v -> getMedicineInformation());
        return view;
    }

    // gemini is inistailized from the on create view
    private void initializeGemini() {
        // json code is used here to structure the info in particular way
        Schema responseSchema = Schema.obj(Map.of("medicineName", Schema.str(),
                                "uses",
                                Schema.str(),
                                "suitableFor",
                                Schema.str(),
                                "whenToTake",
                                Schema.str(),
                                "generalInfo",
                                Schema.str(),
                                "precautions",
                                Schema.str()
                        ),
                        /*
                         * All six fields are required.
                         */
                        java.util.List.of(
                                "medicineName",
                                "uses",
                                "suitableFor",
                                "whenToTake",
                                "generalInfo",
                                "precautions"
                        )
                );
        // GENERATION CONFIG
        GenerationConfig.Builder configBuilder = new GenerationConfig.Builder();

        // Tell Gemini that we want JSON.
        configBuilder.responseMimeType = "application/json";

        // Give Gemini our response structure.
        configBuilder.responseSchema = responseSchema;
        GenerationConfig config = configBuilder.build();

        // CREATE GEMINI MODEL
        GenerativeModel ai = FirebaseAI.getInstance(GenerativeBackend.googleAI()).generativeModel(
                        "gemini-3.5-flash",
                        config
                );
        // FUTURES MODEL
        model = GenerativeModelFutures.from(ai);
    }

    // GET MEDICINE INFORMATION
    void getMedicineInformation() {
        String medicineName = etMedicineName.getText().toString().trim();
        String medicineStrength = etMedicineStrength.getText().toString().trim();

        // VALIDATION
        if (TextUtils.isEmpty(medicineName)) {
            etMedicineName.setError("Enter medicine name");
            return;
        }
        if (TextUtils.isEmpty(medicineStrength)) {
            etMedicineStrength.setError("Enter medicine strength");
            return;
        }

        // SHOW LOADING
        btnGetMedicineInfo.setEnabled(false);
        btnGetMedicineInfo.setText("Getting Information...");

        // Hide old result
        medicineInfoCard.setVisibility(View.GONE);
        tvResultTitle.setVisibility(View.GONE);
        tvMedicineDisclaimer.setVisibility(View.GONE);

        // PROMPT
        String prompt = "You are providing general educational "
                        + "information about a medicine.\n\n"
                        + "Medicine name: " + medicineName
                        + "\n"
                        + "Medicine strength: " + medicineStrength
                        + "\n\n"
                        + "Provide information for an "
                        + "Android medicine information card.\n\n"
                        + "IMPORTANT:\n"
                        + "Do not prescribe a dose.\n"
                        + "Do not diagnose the user.\n"
                        + "Do not tell the user to start, "
                        + "stop, or change medication.\n"
                        + "Do not invent information.\n"
                        + "If information depends on age, "
                        + "condition, formulation, or prescription, "
                        + "clearly mention that.\n"
                        + "For children and older adults, mention "
                        + "that dosing and suitability should be "
                        + "confirmed by a healthcare professional.\n"
                        + "For when to take, explain whether the "
                        + "medicine is generally taken with food, "
                        + "without food, or whether it depends "
                        + "on the medicine.\n"
                        + "Return only the requested structured "
                        + "information.";

        // CONTENT
        Content content = new Content.Builder().addText(prompt).build();

        // SEND REQUEST TO GEMINI
        ListenableFuture<GenerateContentResponse> response =
                model.generateContent(content);

        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
                    @Override
                    public void onSuccess(GenerateContentResponse result) {
                        if (!isAdded()) {
                            return;
                        }
                        String json = result.getText();
                        requireActivity().runOnUiThread(() -> {
                                            displayMedicineInformation(json);
                                            btnGetMedicineInfo.setEnabled(true);
                                            btnGetMedicineInfo.setText("Get Medicine Information");
                                        }
                                );
                    }
                    @Override
                    public void onFailure(Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        requireActivity().runOnUiThread(() -> {
                            btnGetMedicineInfo.setEnabled(true);
                            btnGetMedicineInfo.setText("Get Medicine Information");
                            Toast.makeText(requireContext(), "Unable to get medicine information", Toast.LENGTH_LONG).show();
                            t.printStackTrace();
                                        }
                                );
                    }
                },
                executor
        );
    }
    // DISPLAY GEMINI RESPONSE
    private void displayMedicineInformation(String json) {
        try {

            // Convert Gemini JSON response json object
            org.json.JSONObject object = new org.json.JSONObject(json);

            // READ JSON FIELDS
            String medicineName = object.optString("medicineName", "Medicine");
            String uses = object.optString("uses", "Information not available.");
            String suitableFor = object.optString("suitableFor", "Information not available.");
            String whenToTake = object.optString("whenToTake", "Information not available.");
            String generalInfo = object.optString("generalInfo", "Information not available.");
            String precautions = object.optString("precautions", "Information not available.");

            // PUT DATA INTO RESULT CARD
            tvResultMedicineName.setText(medicineName);
            tvMedicineUses.setText(uses);
            tvSuitableFor.setText(suitableFor);
            tvWhenToTake.setText(whenToTake);
            tvGeneralInfo.setText(generalInfo);
            tvPrecautions.setText(precautions);

            // SHOW RESULT
            tvResultTitle.setVisibility(View.VISIBLE);
            medicineInfoCard.setVisibility(View.VISIBLE);
            tvMedicineDisclaimer.setVisibility(View.VISIBLE
            );
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(requireContext(), "Invalid response from AI", Toast.LENGTH_LONG).show();
        }
    }
    // CLEAN UP EXECUTOR
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        /*
         * Stop background executor when
         * fragment view is destroyed.
         */
        executor.execute(() -> {
                    // Executor cleanup handled by app lifecycle.
                }
        );
    }
}