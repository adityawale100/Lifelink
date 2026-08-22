package com.example.splashscreendemo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class bloodfragment extends Fragment {

    CardView cardRegister;
    registerblood rg = new registerblood();

    RecyclerView recyclerView;
    ArrayList<Donor> donorList;
    DonorAdapter adapter;
    FirebaseFirestore db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_bloodfragment, container, false);

        cardRegister = view.findViewById(R.id.cardRegister);
        recyclerView = view.findViewById(R.id.recyclerDonors);

        donorList = new ArrayList<>();

        adapter = new DonorAdapter(requireContext(), donorList);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        loadDonors();

        cardRegister.setOnClickListener(v ->
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fl, rg)
                        .addToBackStack(null)
                        .commit());

        return view;
    }

    private void loadDonors() {

        db.collection("donors")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    donorList.clear();

                    for (DocumentSnapshot document : queryDocumentSnapshots) {

                        Donor donor = document.toObject(Donor.class);

                        if (donor != null) {
                            donor.setDocumentId(document.getId());
                            donorList.add(donor);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }
}