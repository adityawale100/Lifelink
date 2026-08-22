package com.example.splashscreendemo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

public class Login extends AppCompatActivity {

    TextInputEditText emailEditText, passwordEditText;
    TextView error1;
    MaterialButton googleButton;
    FirebaseAuth auth;
    CredentialManager credentialManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // EDGE TO EDGE
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                }
        );
        // FIREBASE
        auth = FirebaseAuth.getInstance();

        // FIND VIEWS
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        error1 = findViewById(R.id.error1);

        // GOOGLE BUTTON
        googleButton = findViewById(R.id.googleButton);

        // CREDENTIAL MANAGER
        credentialManager = CredentialManager.create(this);

        // GOOGLE BUTTON CLICK
        googleButton.setOnClickListener(view -> {googleLogin();});
    }

    // NORMAL EMAIL/PASSWORD LOGIN
    public void login(View view) {

        String email = emailEditText.getText().toString().trim();
        String pass = passwordEditText.getText().toString().trim();

        if (email.isEmpty()) {
            error1.setText("* Please Fill the email field");
            return;
        } else if (pass.isEmpty()) {
            error1.setText("* Please Fill the password field");
            return;
        }

        auth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Login Successful", Toast.LENGTH_LONG).show();
                        Intent i1 = new Intent(this, MainActivity.class);
                        startActivity(i1);
                        finish();

                    } else {

                        error1.setText(task.getException().getMessage());
                    }
                });
    }
    // GO TO SIGNUP
    public void signup(View view) {
        Intent i1 = new Intent(this, signup.class);
        startActivity(i1);
    }

    // GOOGLE LOGIN
    private void googleLogin() {
        GetGoogleIdOption googleIdOption = new GetGoogleIdOption.Builder()

                        .setServerClientId(getString(R.string.default_web_client_id))
                        .setFilterByAuthorizedAccounts(false).build();
        GetCredentialRequest request = new GetCredentialRequest.Builder()

                        .addCredentialOption(googleIdOption).build();
        credentialManager.getCredentialAsync(this, request, null,
                getMainExecutor(),

                new androidx.credentials.CredentialManagerCallback<
                        GetCredentialResponse,
                        GetCredentialException>() {

                    @Override
                    public void onResult(
                            GetCredentialResponse result) {
                        handleGoogleCredential(result.getCredential());
                    }
                    @Override
                    public void onError(
                            GetCredentialException e) {

                        Toast.makeText(Login.this, "Google Login Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
        );
    }
    // HANDLE GOOGLE CREDENTIAL
    private void handleGoogleCredential(Credential credential) {
        if (credential instanceof CustomCredential) {

            CustomCredential customCredential = (CustomCredential) credential;
            if (customCredential.getType().equals(
                    GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)) {

                GoogleIdTokenCredential googleCredential = GoogleIdTokenCredential.createFrom(
                                        customCredential.getData()
                                );
                String idToken = googleCredential.getIdToken();
                // Convert Google ID token
                // into Firebase credential

                AuthCredential firebaseCredential = GoogleAuthProvider.getCredential(
                                        idToken, null);

                // Sign in to Firebase
                auth.signInWithCredential(firebaseCredential)
                        .addOnCompleteListener(this, task -> {

                                    if (task.isSuccessful()) {
                                        FirebaseUser user = auth.getCurrentUser();
                                        Toast.makeText(Login.this, "Google Login Successful", Toast.LENGTH_LONG).show();
                                        Intent intent = new Intent(Login.this, MainActivity.class);
                                        startActivity(intent);
                                        finish();

                                    } else {
                                        String error = task.getException() != null ? task.getException()
                                                        .getMessage() : "Unknown error";

                                        Toast.makeText(Login.this, "Firebase Google Login Failed: " + error, Toast.LENGTH_LONG).show();
                                    }
                                }
                        );
            } else {

                Toast.makeText(this, "Unknown Google credential", Toast.LENGTH_LONG).show();
            }

        } else {
            Toast.makeText(this, "Invalid credential", Toast.LENGTH_LONG).show();
        }
    }
}
