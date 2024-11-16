package com.projects.solace.student.rickshaw;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.gms.maps.model.LatLng;
import com.projects.solace.R;
import com.projects.solace.common.Constants;

public class RickshawMainActivity extends AppCompatActivity {
    private TextView tvSearch;
    private TextView tvPickupLocation, tvDropLocation, tvDistance;
    private LinearLayout llPickupDrop;
    private final Context context = RickshawMainActivity.this;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rickshaw_main);

        initialize();
        listeners();

    }

    private void listeners() {
        tvSearch.setOnClickListener(view -> {
            Intent intent = new Intent(context, RickshawBookingActivity.class);
            startActivity(intent);
        });
    }

    private void initialize() {

        Toolbar toolbar = findViewById(R.id.mToolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Show the back button
        getSupportActionBar().setHomeButtonEnabled(true); // This ensures the button is clickable

        // Set up text views
        tvPickupLocation = findViewById(R.id.tvPickupLocation);
        tvDropLocation = findViewById(R.id.tvDropLocation);
        tvSearch = findViewById(R.id.tvSearch);
        tvDistance = findViewById(R.id.tvDistance);
        llPickupDrop = findViewById(R.id.llPickupDrop);
        llPickupDrop.setVisibility(View.GONE);
        pickupDropStuff();
    }

    private void pickupDropStuff() {
        if (Constants.pickupLatLng != null && Constants.dropLatLng != null) {
            llPickupDrop.setVisibility(View.VISIBLE);
            tvPickupLocation.setText(Constants.pickupLocationName);
            tvDropLocation.setText(Constants.dropLocationName);
            tvDistance.setText(Constants.distance);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle back button press
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();  // Navigate back to the previous activity
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onStart() {
        super.onStart();
        pickupDropStuff();
    }

}