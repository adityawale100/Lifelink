package com.example.splashscreendemo;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class DonorAdapter extends RecyclerView.Adapter<DonorAdapter.MyViewHolder> {

    Context context;
    ArrayList<Donor> donorList;

    public DonorAdapter(Context context, ArrayList<Donor> donorList) {
        this.context = context;
        this.donorList = donorList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.bloodinfo, parent, false);

        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        Donor donor = donorList.get(position);

        holder.tvName.setText(donor.getName());
        holder.tvBloodGroup.setText(donor.getBloodGroup());
        holder.tvPhone.setText("📞 "+donor.getPhone());
        holder.tvCity.setText("📍 "+donor.getCity());

        String currentUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        String donorUid = donor.getUid();

        if (donorUid != null && donorUid.equals(currentUid)) {
            holder.btnDelete.setVisibility(View.VISIBLE);
        } else {
            holder.btnDelete.setVisibility(View.GONE);
        }

        // Call Button
        holder.btnCall.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + donor.getPhone()));
            context.startActivity(intent);
        });

        // Delete Button
        holder.btnDelete.setOnClickListener(v -> {

            FirebaseFirestore.getInstance()
                    .collection("donors")
                    .document(donor.getDocumentId())
                    .delete()
                    .addOnSuccessListener(unused -> {

                        int pos = holder.getAdapterPosition();

                        if (pos != RecyclerView.NO_POSITION) {
                            donorList.remove(pos);
                            notifyItemRemoved(pos);
                        }

                        Toast.makeText(context,
                                "Donor deleted successfully",
                                Toast.LENGTH_SHORT).show();

                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(context,
                                    e.getMessage(),
                                    Toast.LENGTH_SHORT).show());

        });
    }

    @Override
    public int getItemCount() {
        return donorList.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvBloodGroup, tvPhone, tvCity;
        MaterialButton btnCall;
        ImageButton btnDelete;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvName);
            tvBloodGroup = itemView.findViewById(R.id.tvBlood);
            tvPhone = itemView.findViewById(R.id.tvphone);
            tvCity = itemView.findViewById(R.id.tvCity);

            btnCall = itemView.findViewById(R.id.btnCall);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}