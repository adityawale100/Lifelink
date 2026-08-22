package com.example.splashscreendemo;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public class doctordetailFragment extends Fragment {

    TextView tvDoctorName;
    TextView tvSpecialization;
    TextView tvExperience;
    TextView tvHospital;
    TextView tvAbout;
    TextView tvConsultationType;
    TextView tvAvailableTime;

    String selectedDoctor;

    public void setSelectedDoctor(String doctor) {
        selectedDoctor = doctor;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_doctordetail, container, false);

        tvDoctorName = view.findViewById(R.id.tvDoctorName);
        tvSpecialization = view.findViewById(R.id.tvSpecialization);
        tvExperience = view.findViewById(R.id.tvExperience);
        tvHospital = view.findViewById(R.id.tvHospital);
        tvAbout = view.findViewById(R.id.tvAbout);
        tvConsultationType = view.findViewById(R.id.tvConsultationType);
        tvAvailableTime = view.findViewById(R.id.tvAvailableTime);

        if (selectedDoctor != null) {

            if (selectedDoctor.equals("amit")) {
                tvDoctorName.setText("Dr. Amit Sharma");
                tvSpecialization.setText("Cardiologist");
                tvExperience.setText("8+ Years Experience");
                tvHospital.setText("ABC Hospital, Mumbai");
                tvAbout.setText("Dr. Amit Sharma is an experienced Cardiologist " + "specializing in heart care and cardiovascular diseases.");
                tvConsultationType.setText("Audio Call");
                tvAvailableTime.setText("10:00 AM - 01:00 PM   |   05:00 PM - 08:00 PM");
            }

            else if (selectedDoctor.equals("priya")) {
                tvDoctorName.setText("Dr. Priya Patel");
                tvSpecialization.setText("Gynecologist");
                tvExperience.setText("10+ Years Experience");
                tvHospital.setText("Care Women Hospital, Mumbai");
                tvAbout.setText("Dr. Priya Patel is an experienced Gynecologist " + "specializing in women's health and gynecological care.");
                tvConsultationType.setText("Audio Call");
                tvAvailableTime.setText("09:00 AM - 01:00 PM   |   05:00 PM - 07:00 PM");
            }
            else if (selectedDoctor.equals("rahul")) {
                tvDoctorName.setText("Dr.A.R.Mujawar");
                tvSpecialization.setText("Gynecologist");
                tvExperience.setText("7+ Years Experience");
                tvHospital.setText("City Care Hospital, Mumbai");
                tvAbout.setText("Dr. Rahul Mehta is an experienced General Physician " + "providing primary healthcare and medical consultation.");
                tvConsultationType.setText("Audio Call");
                tvAvailableTime.setText("10:00 AM - 02:00 PM   |   06:00 PM - 09:00 PM");
            }
            else if (selectedDoctor.equals("neha")) {
                tvDoctorName.setText("Dr. Neha Gupta");
                tvSpecialization.setText("Gynecologist");
                tvExperience.setText("7+ Years Experience");
                tvHospital.setText("Care Women Hospital, Mumbai");
                tvAbout.setText("Dr. Neha Gupta provides professional women's " + "healthcare and gynecological consultation.");
                tvConsultationType.setText("Audio Call");
                tvAvailableTime.setText("09:00 AM - 12:00 PM   |   04:00 PM - 07:00 PM");
            }
        }
        return view;
    }
}