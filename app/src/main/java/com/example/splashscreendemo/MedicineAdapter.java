package com.example.splashscreendemo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder> {
    final ArrayList<Medicine> medicineList;
    // Delete listener
    public interface OnDeleteClickListener {
        void onDelete(Medicine medicine);
    }
    final OnDeleteClickListener deleteListener;
    public MedicineAdapter(ArrayList<Medicine> medicineList, OnDeleteClickListener deleteListener) {
        this.medicineList = medicineList;
        this.deleteListener = deleteListener;
    }
    @NonNull
    @Override
    public MedicineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.medicinecardlayout, parent,false);
        return new MedicineViewHolder(view);
    }
    @Override
    public void onBindViewHolder(
            @NonNull MedicineViewHolder holder, int position) {
        Medicine medicine = medicineList.get(position);
        holder.tvMedicineName.setText(medicine.getMedicineName());
        holder.tvMedicineType.setText(medicine.getMedicineType());
        holder.tvMedicineTime.setText("⏰ " + medicine.getReminderTime());
        holder.tvMedicineDate.setText("📅 " + medicine.getStartDate() + " - " + medicine.getEndDate());
        holder.tvMedicineDuration.setText("Course: " + medicine.getCourseDuration() + " Days");
        // Delete button
        holder.btnDeleteMedicine.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(medicine);
            }
        });
    }
    @Override
    public int getItemCount() {
        return medicineList.size();
    }
    public static class MedicineViewHolder
            extends RecyclerView.ViewHolder {
        TextView tvMedicineName;
        TextView tvMedicineType;
        TextView tvMedicineTime;
        TextView tvMedicineDate;
        TextView tvMedicineDuration;
        MaterialButton btnDeleteMedicine;
        public MedicineViewHolder(
                @NonNull View itemView) {
            super(itemView);
            tvMedicineName = itemView.findViewById(R.id.tvMedicineName);
            tvMedicineType = itemView.findViewById(R.id.tvMedicineType);
            tvMedicineTime = itemView.findViewById(R.id.tvMedicineTime);
            tvMedicineDate = itemView.findViewById(R.id.tvMedicineDate);
            tvMedicineDuration = itemView.findViewById(R.id.tvMedicineDuration);
            btnDeleteMedicine = itemView.findViewById(R.id.btnDeleteMedicine);
        }
    }
}