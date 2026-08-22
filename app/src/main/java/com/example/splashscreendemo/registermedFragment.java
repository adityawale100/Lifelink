package com.example.splashscreendemo;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class registermedFragment extends Fragment {

    EditText etMedicineName;
    Spinner spMedicineType;
    EditText etReminderTime;
    EditText etStartDate;
    EditText etCourseDuration;
    EditText etEndDate;
    MaterialButton btnConfirmMedicine;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_registermed, container, false);
        etMedicineName = view.findViewById(R.id.etMedicineName);
        spMedicineType = view.findViewById(R.id.spMedicineType);
        etReminderTime = view.findViewById(R.id.etReminderTime);
        etStartDate = view.findViewById(R.id.etStartDate);
        etCourseDuration = view.findViewById(R.id.etCourseDuration);
        etEndDate = view.findViewById(R.id.etEndDate);
        btnConfirmMedicine = view.findViewById(R.id.btnConfirmMedicine);
        setupMedicineTypeSpinner();
        etReminderTime.setOnClickListener(v -> showTimePicker());
        btnConfirmMedicine.setOnClickListener(v -> confirmMedicine());
        return view;
    }
    // MEDICINE TYPE
    void setupMedicineTypeSpinner() {
        String[] medicineTypes = {"Select Medicine Type", "Tablet", "Capsule", "Syrup",
                "Injection", "Drops", "Other"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, medicineTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMedicineType.setAdapter(adapter);
    }
    // TIME PICKER
    void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int currentHour = calendar.get(Calendar.HOUR_OF_DAY);
        int currentMinute = calendar.get(Calendar.MINUTE);
        TimePickerDialog dialog = new TimePickerDialog(requireContext(), (timePicker, selectedHour,
                         selectedMinute) -> {
                            Calendar selectedTime = Calendar.getInstance();
                            selectedTime.set(Calendar.HOUR_OF_DAY, selectedHour);
                            selectedTime.set(Calendar.MINUTE, selectedMinute);
                            SimpleDateFormat format = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                            etReminderTime.setText(format.format(selectedTime.getTime())
                            );
                        },
                        currentHour,
                        currentMinute,
                        false
                );
        dialog.show();
    }
    // CONFIRM MEDICINE
    void confirmMedicine() {
        String medicineName = etMedicineName.getText().toString().trim();
        String medicineType = spMedicineType.getSelectedItem().toString();
        String reminderTime = etReminderTime.getText().toString().trim();
        String startDate = etStartDate.getText().toString().trim();
        String courseDuration = etCourseDuration.getText().toString().trim();
        String endDate = etEndDate.getText().toString().trim();
        // CHECK FIELDS


        if (TextUtils.isEmpty(medicineName) || TextUtils.isEmpty(reminderTime) || TextUtils.isEmpty(startDate)
                || TextUtils.isEmpty(courseDuration) || TextUtils.isEmpty(endDate)) {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        // CHECK MEDICINE TYPE
        if (spMedicineType.getSelectedItemPosition() == 0) {
            Toast.makeText(requireContext(), "Please select medicine type", Toast.LENGTH_SHORT).show();
            return;
        }
        // CHECK DATES
        if (!isValidDate(startDate) || !isValidDate(endDate)) {
            Toast.makeText(requireContext(), "Use date format DD/MM/YYYY", Toast.LENGTH_SHORT).show();
            return;
        }
        if (isEndDateBeforeStartDate(startDate, endDate)) {
            Toast.makeText(requireContext(), "End date cannot be before start date", Toast.LENGTH_SHORT).show();
            return;
        }
        // CHECK LOGIN
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(requireContext(), "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }
        // UNIQUE REQUEST CODE
        int requestCode = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
        // SAVE MEDICINE
        boolean saved = saveMedicine(medicineName, medicineType, reminderTime, startDate,
                        courseDuration, endDate, requestCode);
        if (!saved) {
            return;
        }
        // SET ALARM
        boolean alarmSet = setMedicineAlarm(medicineName, medicineType, reminderTime, startDate,
                        endDate, requestCode
                );
        if (!alarmSet) {
            return;
        }
        Toast.makeText(requireContext(), "Medicine reminder registered", Toast.LENGTH_SHORT).show();

        // GO BACK
        requireActivity().getSupportFragmentManager().popBackStack();
    }
    // SAVE MEDICINE WITHOUT JSON
    boolean saveMedicine(String name, String type, String time,
            String startDate, String duration, String endDate,
            int requestCode) {
        try {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) {
                return false;
            }
            SharedPreferences preferences = requireContext().getSharedPreferences("MedicineData", Context.MODE_PRIVATE);
            String key = "medicineList_" + user.getUid();
            int count = preferences.getInt(key + "_count", 0);
            String prefix = key + "_" + count;
            SharedPreferences.Editor editor = preferences.edit();

            editor.putString(prefix + "_name", name);
            editor.putString(prefix + "_type", type);
            editor.putString(prefix + "_time", time);
            editor.putString(prefix + "_start", startDate);
            editor.putString(prefix + "_duration", duration);
            editor.putString(prefix + "_end", endDate);
            editor.putInt(prefix + "_requestCode", requestCode);
            editor.putInt(key + "_count", count + 1);
            editor.apply();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(requireContext(), "Unable to save medicine", Toast.LENGTH_SHORT).show();
            return false;
        }
    }
    // SET MEDICINE ALARM
    boolean setMedicineAlarm(String name, String type,
            String time, String startDate, String endDate,
            int requestCode) {
        try {
            AlarmManager alarmManager = (AlarmManager) requireContext().getSystemService(Context.ALARM_SERVICE);
            // ANDROID 12+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms()) {
                    Toast.makeText(requireContext(), "Allow exact alarms in settings", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    startActivity(intent);
                    return false;
                }
            }
            // ANDROI
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(requireContext(), "Allow notification permission", Toast.LENGTH_LONG).show();
                    return false;
                }
            }
            // DATE + TIME
            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());
            Date selectedDate = format.parse(startDate + " " + time);
            if (selectedDate == null) {
                return false;
            }
            long alarmTime = selectedDate.getTime();
            // If selected date/time has passed,
            // schedule tomorrow at the same time.
            if (alarmTime <= System.currentTimeMillis()) {
                Calendar next = Calendar.getInstance();
                next.setTime(selectedDate);
                next.add(Calendar.DAY_OF_YEAR, 1);
                alarmTime = next.getTimeInMillis();
            }
            // ALARM INTENT
            Intent intent = new Intent(requireContext(), MedicineAlarmReceiver.class);
            intent.putExtra("medicineName", name);
            intent.putExtra("medicineType", type);
            intent.putExtra("reminderTime", time);
            intent.putExtra("endDate", endDate);
            intent.putExtra("requestCode", requestCode);

            // PENDING INTENT
            PendingIntent pendingIntent = PendingIntent.getBroadcast(requireContext(), requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT
                                    | PendingIntent.FLAG_IMMUTABLE);

            // SET ALARM
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTime, pendingIntent);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(requireContext(), "Unable to set alarm", Toast.LENGTH_SHORT).show();
            return false;
        }
    }
    // VALIDATE DATE
    private boolean isValidDate(
            String date) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            format.setLenient(false);
            Date parsed = format.parse(date);
            return parsed != null;
        } catch (Exception e) {
            return false;
        }
    }
    // CHECK END DATE
    private boolean isEndDateBeforeStartDate(String startDate, String endDate) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            format.setLenient(false);
            Date start = format.parse(startDate);
            Date end = format.parse(endDate);
            if (start == null || end == null) {
                return false;
            }
            return end.before(start);
        } catch (Exception e) {
            return false;
        }
    }
}