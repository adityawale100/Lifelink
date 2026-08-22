package com.example.splashscreendemo;

import android.os.Bundle;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public class doctorFragment extends Fragment {

    CardView doctorCard, doctorCard2, doctorCard3, doctorCard4;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_doctor, container, false);

        doctorCard = view.findViewById(R.id.doctorCard);
        doctorCard2 = view.findViewById(R.id.doctorCard2);
        doctorCard3 = view.findViewById(R.id.doctorCard3);
        doctorCard4 = view.findViewById(R.id.doctorCard4);

        doctorCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doctordetailFragment ddf = new doctordetailFragment();
                ddf.setSelectedDoctor("amit");
                getParentFragmentManager().beginTransaction().replace(R.id.fl, ddf).addToBackStack(null).commit();
            }
        });
        doctorCard2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doctordetailFragment ddf = new doctordetailFragment();
                ddf.setSelectedDoctor("priya");getParentFragmentManager().beginTransaction().replace(R.id.fl, ddf).addToBackStack(null).commit();
            }
        });
        doctorCard3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doctordetailFragment ddf = new doctordetailFragment();
                ddf.setSelectedDoctor("rahul");getParentFragmentManager().beginTransaction().replace(R.id.fl, ddf).addToBackStack(null).commit();
            }
        });
        doctorCard4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doctordetailFragment ddf = new doctordetailFragment();
                ddf.setSelectedDoctor("neha");
                getParentFragmentManager().beginTransaction().replace(R.id.fl, ddf).addToBackStack(null).commit();
            }
        });
        return view;
    }
}