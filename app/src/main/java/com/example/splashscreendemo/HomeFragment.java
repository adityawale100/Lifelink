package com.example.splashscreendemo;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment implements SensorEventListener {
    ViewPager2 viewpager;
    SearchView searchview;
    BannerAdapter adapter;
    RecyclerView recycleview;
    FeatureAdapter featureAdapter;
    TextView tvSteps;
    TextView tvStepsGoal;
    ProgressBar progressSteps;
    SensorManager sensorManager;
    Sensor stepSensor;
    SharedPreferences preferences;
    float initialSteps = -1;
    int todaySteps = 0;
    final int STEP_GOAL = 10000;
    TextView tvDistance,tvCalories;
    float distanceKm = 0f;
    float calories = 0f;
    final float STEP_LENGTH = 0.00075f;
    final float CALORIES_PER_STEP = 0.04f;
    int Fimage[] = {
            R.drawable.checkersymtom,
            R.drawable.medicinefinder,
            R.drawable.weight,
            R.drawable.reminder,
            R.drawable.blooddonation,
            R.drawable.organdonation,
            R.drawable.delivery,
            R.drawable.records,
            R.drawable.nearbyhospital
    };
    String names[] = {
            "AI Symptom\nChecker",
            "Medicine\nInformation",
            "Healthy\nWeight",
            "Medicine\nReminder",
            "Blood\nDonation",
            "Organ\nDonation",
            "Medicine\nDelivery",
            "Health\nRecords",
            "Nearby\nHospital"
    };
    int banner[] = {
            R.drawable.banner1,
            R.drawable.banner2,
            R.drawable.banner3,
            R.drawable.banner4
    };
    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                        if (granted) {
                            startSensor();
                        }
                    });

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // BANNER
        viewpager = view.findViewById(R.id.viewpager);
        adapter = new BannerAdapter(banner);
        viewpager.setAdapter(adapter);

        // SEARCH
        searchview = view.findViewById(R.id.searchView);
        View searchPlate = searchview.findViewById(androidx.appcompat.R.id.search_plate);
        searchPlate.setBackgroundResource(android.R.color.transparent);
        searchview.setIconified(false);
        searchview.setIconifiedByDefault(true);
        searchview.setQueryHint("Search for services, doctors and medicines...");
        searchview.clearFocus();

        // RECYCLER VIEW
        recycleview = view.findViewById(R.id.recycleview);
        recycleview.setLayoutManager(new GridLayoutManager(requireContext(), 3));

        // FEATURE ADAPTER
        featureAdapter = new FeatureAdapter(requireContext(), Fimage, names,
                new FeatureAdapter.OnFeatureClickListener() {

                    @Override
                    public void onFeatureClick(int position) {
                        Fragment fragment = null;
                        if (position == 0) {
                            fragment = new aichatbotFragment();
                        } else if (position == 1) {
                            fragment = new infomedFragment();
                        } else if (position == 2) {
                            fragment = new weightFragment();
                        } else if (position == 3) {
                            fragment = new medicineremFragment();
                        } else if (position == 4) {
                            fragment = new bloodfragment();
                        } else if (position == 5) {
                            fragment = new bloodfragment();
                        } else if (position == 6) {
                            fragment = new doctorFragment();
                        }
                        else if (position == 7) {
                            fragment = new nearbyhospitalFragment();
                        }
                        else if (position == 8) {
                            fragment = new nearbyhospitalFragment();
                        }

                        // OPEN FRAGMENT
                        if (fragment != null) {
                            requireActivity().getSupportFragmentManager()
                                    .beginTransaction().replace(R.id.fl, fragment).addToBackStack(null).commit();
                        }
                    }
                });

        recycleview.setAdapter(featureAdapter);


        // step
        tvSteps = view.findViewById(R.id.tvSteps);
        tvStepsGoal = view.findViewById(R.id.tvStepsGoal);
        progressSteps = view.findViewById(R.id.progressSteps);
        tvDistance = view.findViewById(R.id.tvWater);
        tvCalories = view.findViewById(R.id.tvSleep);
        tvStepsGoal.setText("/" + STEP_GOAL + " steps");

        // SHARED PREFERENCES
        preferences = requireContext().getSharedPreferences("HealthData", Context.MODE_PRIVATE);
        checkNewDay();

        // SENSOR
        sensorManager = (SensorManager)requireContext().getSystemService(Context.SENSOR_SERVICE);
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        if (stepSensor != null) {
            checkPermission();
        }

        // AUTO BANNER
        Handler handler = new Handler();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                int currentItem = viewpager.getCurrentItem();
                if (currentItem < banner.length - 1) {
                    viewpager.setCurrentItem(currentItem + 1, true);
                }
                else {
                    viewpager.setCurrentItem(0, false);
                }
                handler.postDelayed(this, 3000);
            }
        };
        handler.postDelayed(runnable, 3000);
        return view;
    }
    private void checkPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q
                        &&
                        ContextCompat.checkSelfPermission(requireContext(),
                                Manifest.permission.ACTIVITY_RECOGNITION
                        ) != PackageManager.PERMISSION_GRANTED
        )
        {
            permissionLauncher.launch(
                    Manifest.permission.ACTIVITY_RECOGNITION);
        } else {
            startSensor();
        }
    }

    private void startSensor() {
        sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float current = event.values[0];
        if (initialSteps == -1) {
            initialSteps = preferences.getFloat("initialSteps", -1);
            if (initialSteps == -1) {
                initialSteps = current;
                preferences.edit().putFloat("initialSteps",initialSteps).apply();
            }
        }
        todaySteps = (int) (current - initialSteps);
        if (todaySteps < 0) {
            initialSteps = current;
            todaySteps = 0;
            preferences.edit().putFloat("initialSteps", initialSteps).apply();
        }
        preferences.edit().putInt("todaySteps", todaySteps).apply();
        updateSteps();
    }

    private void updateSteps() {

        tvSteps.setText(String.valueOf(todaySteps));
        int progress = (int) ((todaySteps * 100.0) / STEP_GOAL);
        progress = Math.min(progress, 100);
        progressSteps.setProgress(progress);
        int completedSteps =(todaySteps / 10) * 10;
        distanceKm = completedSteps * STEP_LENGTH;

        tvDistance.setText(String.format(Locale.getDefault(), "%.2f km", distanceKm));
        calories = completedSteps * CALORIES_PER_STEP;
        tvCalories.setText(String.format(Locale.getDefault(), "%.0f kcal", calories));
        preferences.edit().putFloat("distanceKm", distanceKm).putFloat("calories",calories).apply();
    }
    private void checkNewDay() {

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()
                ).format(new Date());


        String savedDate =
                preferences.getString("date", "");
        if (!today.equals(savedDate)) {
            todaySteps = 0;
            initialSteps = -1;
            preferences.edit().putInt("todaySteps", 0).putFloat("initialSteps", -1)
                    .putFloat(
                            "distanceKm",
                            0f
                    )
                    .putFloat(
                            "calories",
                            0f
                    )
                    .putString(
                            "date",
                            today
                    )
                    .apply();
        } else {
            todaySteps = preferences.getInt("todaySteps", 0);
            initialSteps = preferences.getFloat("initialSteps", -1);
            distanceKm = preferences.getFloat("distanceKm", 0f);
            calories = preferences.getFloat("calories", 0f);
        }
        updateSteps();
    }
    @Override
    public void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }
    @Override
    public void onResume() {
        super.onResume();
        if (preferences != null) {
            checkNewDay();
        }
        if (stepSensor != null && (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q
                                        ||
                                        ContextCompat.checkSelfPermission(
                                                requireContext(),
                                                Manifest.permission.ACTIVITY_RECOGNITION
                                        ) == PackageManager.PERMISSION_GRANTED
                        )
        ) {
            startSensor();
        }
    }
    @Override
    public void onAccuracyChanged(
            Sensor sensor,
            int accuracy) {
    }
}