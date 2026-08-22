package com.example.splashscreendemo;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    ImageView imgMenu;
    Toolbar toolbar;

    HomeFragment hf=new HomeFragment();
    weightFragment wf=new weightFragment();
    profileFragment pf=new profileFragment();
    bloodfragment bf=new bloodfragment();
    doctorFragment df=new doctorFragment();
    infomedFragment imf=new infomedFragment();
    medicineremFragment mrf=new medicineremFragment();

    BottomNavigationView bottomNavigation;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        drawerLayout = findViewById(R.id.drawerLayout);
        imgMenu = findViewById(R.id.imgMenu);
        toolbar = findViewById(R.id.toolbar);
        bottomNavigation=findViewById(R.id.bottomNavigation);

        getSupportFragmentManager().beginTransaction().replace(R.id.fl,hf).commit();
        bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
                if(menuItem.getItemId()==R.id.home)
                {
                    getSupportFragmentManager().beginTransaction().replace(R.id.fl,hf).commit();
                }
                if(menuItem.getItemId()==R.id.donor)
                {
                    getSupportFragmentManager().beginTransaction().replace(R.id.fl,bf).commit();
                }
                if(menuItem.getItemId()==R.id.add)
                {
                    getSupportFragmentManager().beginTransaction().replace(R.id.fl,imf).commit();
                }
                if(menuItem.getItemId()==R.id.profile)
                {
                    getSupportFragmentManager().beginTransaction().replace(R.id.fl,pf).commit();
                }
                if(menuItem.getItemId()==R.id.health)
                {
                    getSupportFragmentManager().beginTransaction().replace(R.id.fl,df).commit();
                }
                return false;
            }
        });


        // Set Toolbar
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        // hamburger clicked
        imgMenu.setOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START)
        );
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}