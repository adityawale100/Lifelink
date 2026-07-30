package com.example.splashscreendemo;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.widget.SearchView;

public class HomeFragment extends Fragment {

    ViewPager2 viewpager;
    SearchView searchview;
    BannerAdapter adapter;
    RecyclerView recycleview;
    FeatureAdapter featureAdapter;

    int Fimage[]={R.drawable.checkersymtom,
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

    int banner[]={R.drawable.banner1,
            R.drawable.banner2,
            R.drawable.banner3,
            R.drawable.banner4
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view=inflater.inflate(R.layout.fragment_home, container, false);

        viewpager=view.findViewById(R.id.viewpager);
        adapter=new BannerAdapter(banner);
        searchview=view.findViewById(R.id.searchView);
        viewpager.setAdapter(adapter);

        //searchview attributes
        View searchPlate = searchview.findViewById(androidx.appcompat.R.id.search_plate);
        searchPlate.setBackgroundResource(android.R.color.transparent);
        searchview.setIconified(false);
        searchview.setIconifiedByDefault(true);
        searchview.setQueryHint("Search for services, doctors and medicines...");
        searchview.clearFocus();

        recycleview= view.findViewById(R.id.recycleview);
        recycleview.setLayoutManager(new GridLayoutManager(getContext(), 3));
        featureAdapter = new FeatureAdapter(getContext(), Fimage, names);
        recycleview.setAdapter(featureAdapter);

        Handler handler=new Handler();
        Runnable runnable=new Runnable() {
            @Override
            public void run() {

                int getcurrentItem=viewpager.getCurrentItem();
                if(getcurrentItem < banner.length-1)
                {
                    viewpager.setCurrentItem(getcurrentItem+1,true);
                }
                else{
                    viewpager.setCurrentItem(0,false);
                }
                handler.postDelayed(this,3000);
            }
        };
        handler.postDelayed(runnable,3000);
        return view;
    }
}