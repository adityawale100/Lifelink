package com.example.splashscreendemo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.GenerativeBackend;

public class aichatbotFragment extends Fragment {
    EditText etQuestion;
    ImageButton btnSend;
    TextView tvUserQuestion;
    TextView tvAnswer;
    GenerativeModelFutures model;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_aichatbot, container, false);

        // Connect XML views
        etQuestion = view.findViewById(R.id.etQuestion);
        btnSend = view.findViewById(R.id.btnSend);
        tvUserQuestion = view.findViewById(R.id.tvUserQuestion);
        tvAnswer = view.findViewById(R.id.tvAnswer);

        initializeAI();

        btnSend.setOnClickListener(v -> {
            String question = etQuestion.getText().toString().trim();
            etQuestion.setText("");
            if (question.isEmpty()) {
                etQuestion.setError("Please enter a health question");
                return;
            }
            askAI(question);
        });
        return view;
    }

    // INITIALIZE GEMINI
    private void initializeAI() {

        GenerativeModel ai = FirebaseAI
                .getInstance(GenerativeBackend.googleAI())
                .generativeModel("gemini-3.6-flash");

        model = GenerativeModelFutures.from(ai);
    }

    private void askAI(String question) {
        tvUserQuestion.setText(question);
        tvAnswer.setText("Lifelink AI is thinking...");
        btnSend.setEnabled(false);

        // Health AI prompt
        String prompt = "You are Lifelink AI, a health information assistant.\n\n" +
                        "Your job is to provide general health information " +
                        "in simple and understandable language.\n\n" +
                        "Rules:\n" +
                        "1. Do not diagnose the user.\n" +
                        "2. Do not prescribe medicines or dosages.\n" +
                        "3. Do not pretend to be a doctor.\n" +
                        "4. Give accurate and general health information.\n" +
                        "5. If the user describes potentially serious or " +
                        "emergency symptoms, advise them to seek immediate " +
                        "professional medical help.\n" +
                        "6. Answer the user's actual question directly.\n" +
                        "7. Keep the response clear and easy to understand.\n\n" +
                        "User question:\n" + question;


        // Create Gemini content
        Content content = new Content.Builder().addText(prompt).build();

        // Send request to Gemini
        ListenableFuture<GenerateContentResponse> response = model.generateContent(content);

        // Receive response on MAIN/UI thread
        Futures.addCallback(response,
                new FutureCallback<GenerateContentResponse>() {
                    @Override
                    public void onSuccess(GenerateContentResponse result) {
                            String answer = result.getText();
                        if (answer == null || answer.isEmpty()) {
                            answer = "Sorry, I couldn't generate a response.";
                        }
                        tvAnswer.setText(answer);
                        btnSend.setEnabled(true);
                    }
                    @Override
                    public void onFailure(Throwable t) {
                        tvAnswer.setText("Sorry, something went wrong. " + "Please try again.");
                        btnSend.setEnabled(true);
                        Toast.makeText(requireContext(), "AI Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                ContextCompat.getMainExecutor(requireContext())
        );
    }
}