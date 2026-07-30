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

public class signup extends AppCompatActivity {
    TextInputEditText nameEditText,emailEditText2,passwordEditText,passwordEditText2;
    FirebaseAuth auth;
    TextView error;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        auth=FirebaseAuth.getInstance();
        nameEditText=findViewById(R.id.nameEditText);
        emailEditText2=findViewById(R.id.emailEditText2);
        passwordEditText=findViewById(R.id.passwordEditText);
        passwordEditText2=findViewById(R.id.passwordEditText2);
        error=findViewById(R.id.error);
    }
    public void backlogin(View view) {
        Intent i1=new Intent(this, Login.class);
        startActivity(i1);
    }

    public void signnup(View view) {

        String email=emailEditText2.getText().toString().trim();
        String name=nameEditText.getText().toString().trim();
        String pass=passwordEditText.getText().toString().trim();
        String cpass=passwordEditText2.getText().toString().trim();

        if(pass.equals(cpass)&&
                !email.isEmpty() && !pass.isEmpty()){
            auth.createUserWithEmailAndPassword(email,cpass).addOnCompleteListener(task -> {
                    if(task.isSuccessful())
                    {
                        Toast.makeText(this, "Account Created Sucessfully", Toast.LENGTH_SHORT).show();
                        Intent i1=new Intent(signup.this, Login.class);
                        startActivity(i1);
                        finish();
                    }
                    else
                    {
                        error.setText(task.getException().getMessage());
                    }
                });
        }
        else {
            error.setText("* Fill the reqired fields and check the password");
        }

        if(name.isEmpty())
        {
            error.setText("* Please enter the required name field");
        }
        else if(email.isEmpty()) {
            error.setText("* Please enter the required email address");
        }
        else if (pass.isEmpty() && cpass.isEmpty()) {
            error.setText("* Please enter the required password field");
        } else{

        }

    }

}