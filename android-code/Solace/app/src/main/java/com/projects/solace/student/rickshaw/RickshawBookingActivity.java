package com.projects.solace.student.rickshaw;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.projects.solace.R;
import com.projects.solace.common.Constants;
import com.projects.solace.common.DirectionsAPI;
import com.projects.solace.models.DirectionsResponse;

import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RickshawBookingActivity extends AppCompatActivity implements OnMapReadyCallback {


    private final Context context = RickshawBookingActivity.this;
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private TextView tvPickupLocation, tvDropLocation;
    private Button btnBookRickshaw;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rickshaw_booking);

        initialize();
        listeners();
    }

    private void listeners() {
        // Set listeners for location selection
        tvPickupLocation.setOnClickListener(v -> openAutocomplete(1)); // 1 for pickup
        tvDropLocation.setOnClickListener(v -> openAutocomplete(2));  // 2 for drop
        btnBookRickshaw.setOnClickListener(view -> {
            onBackPressed();  // Navigate back to the previous activity
        });
    }

    private void initialize() {

        Toolbar toolbar = findViewById(R.id.mToolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Show the back button
        getSupportActionBar().setHomeButtonEnabled(true); // This ensures the button is clickable

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        // Initialize Places SDK
        Places.initialize(getApplicationContext(), Constants.API_KEY);

        // Initialize map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Set up text views
        tvPickupLocation = findViewById(R.id.tvPickupLocation);
        tvDropLocation = findViewById(R.id.tvDropLocation);
        btnBookRickshaw = findViewById(R.id.btnBookRickshaw);

        if (Constants.pickupLatLng != null && Constants.dropLatLng != null) {
            btnBookRickshaw.setVisibility(View.VISIBLE);
        } else {
            btnBookRickshaw.setVisibility(View.GONE);
        }
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION}, 1);

        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        if (Constants.pickupLatLng != null && Constants.dropLatLng != null) {
            tvDropLocation.setText(Constants.dropLocationName);
            tvPickupLocation.setText(Constants.pickupLocationName);
            mMap.clear();
            mMap.addMarker(new MarkerOptions().position(Constants.pickupLatLng).title("Pickup Location"));
            mMap.addMarker(new MarkerOptions().position(Constants.dropLatLng).title("Drop Location"));
            fetchDirections();
            btnBookRickshaw.setVisibility(View.VISIBLE);
            return;
        }


        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
            return;
        }
        fusedLocationClient.getLastLocation().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                Location location = task.getResult();
                double latitude = location.getLatitude();
                double longitude = location.getLongitude();

                // Use the latitude and longitude here
                System.out.println("Latitude: " + latitude);
                System.out.println("Longitude: " + longitude);

                // Set default location
                LatLng defaultLocation = new LatLng(latitude, longitude);
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 15));
            } else {
                // Handle location not available
                System.out.println("Location not available");
            }
        });
    }

    private void openAutocomplete(int requestCode) {
        // Launch the autocomplete intent
        Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.FULLSCREEN,
                Arrays.asList(com.google.android.libraries.places.api.model.Place.Field.LAT_LNG,
                        com.google.android.libraries.places.api.model.Place.Field.NAME))
                .build(this);
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            com.google.android.libraries.places.api.model.Place place = Autocomplete.getPlaceFromIntent(data);

            if (requestCode == 1) {
                Constants.pickupLatLng = place.getLatLng();
                Constants.pickupLocationName = place.getName();
                tvPickupLocation.setText(Constants.pickupLocationName);
                mMap.addMarker(new MarkerOptions().position(Constants.pickupLatLng).title("Pickup Location"));
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(Constants.pickupLatLng, 15));
            } else if (requestCode == 2) {
                Constants.dropLatLng = place.getLatLng();
                Constants.dropLocationName = place.getName();
                tvDropLocation.setText(Constants.dropLocationName);
                mMap.addMarker(new MarkerOptions().position(Constants.dropLatLng).title("Drop Location"));
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(Constants.dropLatLng, 15));
            }
            if (Constants.pickupLatLng == null || Constants.dropLatLng == null) {
                return;
            }
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(Constants.pickupLatLng, 15));
            mMap.clear();
            mMap.addMarker(new MarkerOptions().position(Constants.pickupLatLng).title("Pickup Location"));
            mMap.addMarker(new MarkerOptions().position(Constants.dropLatLng).title("Drop Location"));
            fetchDirections();
            btnBookRickshaw.setVisibility(View.VISIBLE);
        }
    }

    private void fetchDirections() {
        // Create Retrofit instance
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://maps.googleapis.com/maps/api/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        DirectionsAPI directionsAPI = retrofit.create(DirectionsAPI.class);

        String origin = Constants.pickupLatLng.latitude + "," + Constants.pickupLatLng.longitude;
        String destination = Constants.dropLatLng.latitude + "," + Constants.dropLatLng.longitude;
        directionsAPI.getDirections(origin, destination, Constants.API_KEY).enqueue(new Callback<DirectionsResponse>() {
            @Override
            public void onResponse(Call<DirectionsResponse> call, Response<DirectionsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Constants.distance = response.body().getRouteDistance();
                    drawRoute(response.body().getRoutePoints());
                } else {
                    Toast.makeText(context, "Failed to fetch directions", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<DirectionsResponse> call, Throwable t) {
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void drawRoute(List<LatLng> points) {
        // Draw polyline
        mMap.addPolyline(new PolylineOptions()
                .addAll(points)
                .width(10)
                .color(android.graphics.Color.BLUE)
        );

        // Adjust the camera
        if (!points.isEmpty()) {
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(points.get(0), 15));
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
}
