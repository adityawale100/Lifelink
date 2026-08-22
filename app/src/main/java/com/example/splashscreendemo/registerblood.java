package com.example.splashscreendemo;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class registerblood extends Fragment {

    EditText etName, etBloodGroup, etAge, etWeight,
            etPhone, etCity, etAddress, etDate;

    CheckBox cbTerms;
    Button btnRegister;

    FirebaseFirestore firestore;

    public registerblood() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_registerblood, container, false);

        etName = view.findViewById(R.id.etName);
        etBloodGroup = view.findViewById(R.id.etBloodGroup);
        etAge = view.findViewById(R.id.etAge);
        etWeight = view.findViewById(R.id.etWeight);
        etPhone = view.findViewById(R.id.etPhone);
        etCity = view.findViewById(R.id.etCity);
        etAddress = view.findViewById(R.id.etAddress);
        etDate = view.findViewById(R.id.etDate);

        cbTerms = view.findViewById(R.id.cbTerms);
        btnRegister = view.findViewById(R.id.btnRegister);

        firestore = FirebaseFirestore.getInstance();

        btnRegister.setOnClickListener(v -> registerDonor());

        return view;
    }

    private void registerDonor() {

        String name = etName.getText().toString().trim();
        String blood = etBloodGroup.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String weight = etWeight.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String date = etDate.getText().toString().trim();

        if (TextUtils.isEmpty(name) ||
                TextUtils.isEmpty(blood) ||
                TextUtils.isEmpty(age) ||
                TextUtils.isEmpty(weight) ||
                TextUtils.isEmpty(phone) ||
                TextUtils.isEmpty(city) ||
                TextUtils.isEmpty(address) ||
                TextUtils.isEmpty(date)) {

            Toast.makeText(getContext(),
                    "Please fill all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!cbTerms.isChecked()) {

            Toast.makeText(getContext(),
                    "Please accept the declaration",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        Donor donor = new Donor(
                "",
                uid,
                name,
                blood,
                age,
                weight,
                phone,
                city,
                address,
                date
        );

        firestore.collection("donors")
                .add(donor)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(getContext(),
                            "Registration Successful",
                            Toast.LENGTH_SHORT).show();

                    etName.setText("");
                    etBloodGroup.setText("");
                    etAge.setText("");
                    etWeight.setText("");
                    etPhone.setText("");
                    etCity.setText("");
                    etAddress.setText("");
                    etDate.setText("");
                    cbTerms.setChecked(false);

                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fl, new bloodfragment())
                            .commit();

                })
                .addOnFailureListener(e ->

                        Toast.makeText(getContext(),
                                e.getMessage(),
                                Toast.LENGTH_SHORT).show());

    }
}