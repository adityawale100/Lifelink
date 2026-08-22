package com.example.splashscreendemo;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;

public class medicineremFragment extends Fragment {

    MaterialButton setreminderbtn;
    MaterialButton btnAddAnotherMedicine;
    View emptyLayout;
    View medicineContent;
    RecyclerView rvMedicineList;
    ArrayList<Medicine> medicineList;
    MedicineAdapter medicineAdapter;
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_medicinerem, container, false);
        setreminderbtn = view.findViewById(R.id.setreminderbtn);
        btnAddAnotherMedicine = view.findViewById(R.id.btnAddAnotherMedicine);
        emptyLayout = view.findViewById(R.id.emptyLayout);
        medicineContent = view.findViewById(R.id.medicineContent);
        rvMedicineList = view.findViewById(R.id.rvMedicineList);
        medicineList = new ArrayList<>();
        rvMedicineList.setLayoutManager(new LinearLayoutManager(requireContext()));

        medicineAdapter = new MedicineAdapter(medicineList,                 medicine -> deleteMedicine(medicine));

        rvMedicineList.setAdapter(medicineAdapter);
        // First reminder button
        setreminderbtn.setOnClickListener(v -> openRegisterMedicine());
        // Add another medicine
        btnAddAnotherMedicine.setOnClickListener(v -> openRegisterMedicine());
        loadMedicines();
        return view;
    }
    // OPEN REGISTER FORM
    void openRegisterMedicine() {
        getParentFragmentManager().beginTransaction().replace(R.id.fl, new registermedFragment()).addToBackStack(null).commit();
    }
    // LOAD MEDICINES
    void loadMedicines() {
        medicineList.clear();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            showEmptyLayout();
            return;
        }
        SharedPreferences preferences = requireContext().getSharedPreferences("MedicineData", Context.MODE_PRIVATE);
        String key = "medicineList_"+ user.getUid();
        int count = preferences.getInt(key + "_count", 0);

        for (int i = 0; i < count; i++) {
            String prefix = key + "_" + i;
            String name = preferences.getString(prefix + "_name", null);
            if (name == null) {
                continue;
            }
            String type = preferences.getString(prefix + "_type", "");
            String time = preferences.getString(prefix + "_time", "");
            String startDate = preferences.getString(prefix + "_start", "");
            String duration = preferences.getString(prefix + "_duration", "");
            String endDate = preferences.getString(prefix + "_end", "");
            int requestCode = preferences.getInt(prefix + "_requestCode", 0);
            Medicine medicine = new Medicine(name, type, time, startDate, duration,
                            endDate, requestCode);
            medicineList.add(medicine);
        }
        medicineAdapter.notifyDataSetChanged();
        if (medicineList.isEmpty()) {
            showEmptyLayout();
        }
        else {
            showMedicineList();
        }
    }
    // DELETE MEDICINE
    void deleteMedicine(Medicine medicine) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }
        SharedPreferences preferences = requireContext().getSharedPreferences("MedicineData", Context.MODE_PRIVATE);
        String key = "medicineList_"+ user.getUid();
        int count = preferences.getInt(key + "_count", 0);
        SharedPreferences.Editor editor = preferences.edit();

        for (int i = 0; i < count; i++) {
            String prefix = key + "_" + i;
            int savedRequestCode = preferences.getInt(prefix + "_requestCode", -1);
            if (savedRequestCode == medicine.getRequestCode()) {
                editor.remove(prefix + "_name");
                editor.remove(prefix + "_type");
                editor.remove(prefix + "_time");
                editor.remove(prefix + "_start");
                editor.remove(prefix + "_duration");
                editor.remove(prefix + "_end");
                editor.remove(prefix + "_requestCode");
                break;
            }
        }
        editor.apply();
        medicineList.remove(medicine);
        medicineAdapter.notifyDataSetChanged();
        if (medicineList.isEmpty()) {
            showEmptyLayout();
        }
        Toast.makeText(requireContext(), "Medicine reminder deleted", Toast.LENGTH_SHORT).show();
    }
    // EMPTY SCREEN
    void showEmptyLayout() {
        emptyLayout.setVisibility(View.VISIBLE);
        medicineContent.setVisibility(View.GONE);
    }
    // MEDICINE LIST SCREEN
    void showMedicineList() {
        emptyLayout.setVisibility(View.GONE);
        medicineContent.setVisibility(View.VISIBLE);
    }
    // RELOAD
    @Override
    public void onResume() {
        super.onResume();
        loadMedicines();
    }
}