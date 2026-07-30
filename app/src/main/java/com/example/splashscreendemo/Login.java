package com.example.splashscreendemo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class Login extends AppCompatActivity {
    TextInputEditText emailEditText,passwordEditText;
    TextView error1;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        auth= FirebaseAuth.getInstance();
        emailEditText=findViewById(R.id.emailEditText);
        passwordEditText=findViewById(R.id.passwordEditText);
        error1=findViewById(R.id.error1);
    }


    public void signup(View view) {
        Intent i1=new Intent(this, signup.class);
        startActivity(i1);
    }

    public void login(View view) {
        String email=emailEditText.getText().toString().trim();
        String pass=passwordEditText.getText().toString().trim();
        if(!email.isEmpty() && !pass.isEmpty())
        {
            auth.signInWithEmailAndPassword(email,pass).addOnCompleteListener(task -> {
               if(task.isSuccessful())
               {
                   Toast.makeText(this,"Login Successful",Toast.LENGTH_LONG).show();
                   Intent i1=new Intent(this, MainActivity.class);
                   startActivity(i1);
               }
               else{
                   error1.setText(task.getException().getMessage());
               }
            });
        }
        if(email.isEmpty())
        {
            error1.setText("* Please Fill the email field");
        }
        else if(pass.isEmpty())
        {
            error1.setText("* Please Fill the password field");
        }
        else {

        }

    }
}