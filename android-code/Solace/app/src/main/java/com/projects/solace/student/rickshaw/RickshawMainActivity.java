package com.projects.solace.student.rickshaw;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.projects.solace.R;
import com.projects.solace.common.Constants;
import com.projects.solace.common.IotApiService;
import com.projects.solace.common.RetrofitClient;
import com.projects.solace.models.BookingModel;
import com.projects.solace.models.ResponseModel;

import java.util.HashMap;
import java.util.Objects;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RickshawMainActivity extends AppCompatActivity {
    private final Context context = RickshawMainActivity.this;
    private final Handler handler = new Handler();
    AlertDialog dialog;
    private TextView tvSearch, tvEstimate, tvDriver, tvOTP;
    private TextView tvPickupLocation, tvDropLocation, tvDistance;
    private LinearLayout llPickupDrop, llOTP;
    private Button btnBookRickshaw;
    private String bookingId;
    private Runnable runnable;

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
        btnBookRickshaw.setOnClickListener(view -> showWaitingDialog());
    }

    private void showWaitingDialog() {
        bookRickshaw();
        // Inflate the custom layout for the dialog
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_waiting, null);

        // Build the dialog
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(this);
        dialogBuilder.setView(dialogView);
        dialogBuilder.setCancelable(false); // Prevent dismissing by tapping outside

        // Create and show the dialog
        dialog = dialogBuilder.create();
        dialog.show();

        // Handle cancel button click
        Button cancelButton = dialogView.findViewById(R.id.btnCancel);
        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle cancel action here
                dialog.dismiss();
            }
        });
    }

    private void bookRickshaw() {
        IotApiService apiService = RetrofitClient.getIotApiService();

        HashMap<String, String> data = new HashMap<>();
        data.put("pickup_location", Constants.pickupLatLng.latitude + "," + Constants.pickupLatLng.longitude);
        data.put("pickup_location_name", Constants.pickupLocationName);
        data.put("drop_location", Constants.dropLatLng.latitude + "," + Constants.dropLatLng.longitude);
        data.put("drop_location_name", Constants.dropLocationName);
        data.put("distance", Constants.distance);
        data.put("money", Constants.amount);
        data.put("user_email", Constants.email);
        data.put("user_name", Constants.name);
        Random random = new Random();
        int randomNumber = 1000 + random.nextInt(9000); // Generates a 4-digit random number

        data.put("otp", String.valueOf(randomNumber));

        llOTP.setVisibility(View.VISIBLE);
        tvOTP.setText(String.valueOf(randomNumber));
        // Make the request asynchronously
        apiService.bookRickshaw(data).enqueue(new Callback<ResponseModel>() {
            @Override
            public void onResponse(Call<ResponseModel> call, Response<ResponseModel> response) {
                if (response.isSuccessful()) {

                    Log.d("API Response", response.body().toString());
                    bookingId = response.body().getId();

                    startPeriodicGetRequest();
                } else {
                    Log.d("API Error", "Error code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ResponseModel> call, Throwable t) {
                Log.d("API Failure", t.getMessage());
            }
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
        tvEstimate = findViewById(R.id.tvEstimate);
        tvDriver = findViewById(R.id.tvDriver);
        tvOTP = findViewById(R.id.tvOTP);
        btnBookRickshaw = findViewById(R.id.btnBookRickshaw);
        llPickupDrop = findViewById(R.id.llPickupDrop);
        llOTP = findViewById(R.id.llOTP);
        llPickupDrop.setVisibility(View.GONE);
        llOTP.setVisibility(View.GONE);
        btnBookRickshaw.setVisibility(View.GONE);
        pickupDropStuff();
    }

    private void pickupDropStuff() {
        if (Objects.equals(Constants.distance, "0 km")) {
            Toast.makeText(context, "We are not supporting mentioned route.", Toast.LENGTH_LONG).show();
        }
        if (Constants.pickupLatLng != null && Constants.dropLatLng != null) {
            btnBookRickshaw.setVisibility(View.VISIBLE);
            llPickupDrop.setVisibility(View.VISIBLE);
            tvPickupLocation.setText(Constants.pickupLocationName);
            tvDropLocation.setText(Constants.dropLocationName);
            tvDistance.setText(Constants.distance);
            Constants.amount = String.valueOf(getAmount(Constants.distance));
            tvEstimate.setText(Constants.amount);
            if (Constants.driverName != null) {
                tvDriver.setText(Constants.driverName + " accepted the request");
            }

        }
    }

    private int getAmount(String distance) {
        double distanceInKm = Double.parseDouble(distance.split(" ")[0]);
        return (int) (distanceInKm * 25);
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

    private void startPeriodicGetRequest() {
        IotApiService apiService = RetrofitClient.getIotApiService();
        runnable = new Runnable() {
            @Override
            public void run() {
                // Make the API call
                apiService.getBookingDataById(bookingId).enqueue(new Callback<BookingModel>() {
                    @Override
                    public void onResponse(Call<BookingModel> call, Response<BookingModel> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Log.d("API Response", response.body().toString());
                            BookingModel bookingModel = response.body();
                            // Stop the periodic task
                            if (bookingModel.getDriver_booked() == 1) {
                                Constants.driverName = bookingModel.getDriver_name();
                                Constants.driverEmail = bookingModel.getDriver_email();
                                tvDriver.setText(Constants.driverName + " accepted the request");
                                btnBookRickshaw.setVisibility(View.GONE);
                                if (runnable != null) {
                                    handler.removeCallbacks(runnable);
                                    dialog.dismiss();
                                }
                                startPeriodicGetRequestForCompleteStatus();
                            }
                        } else {
                            Log.d("API Error", "Error code: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<BookingModel> call, Throwable t) {
                        Log.d("API Failure", t.getMessage());
                    }
                });

                // Schedule the next execution after 10 seconds
                handler.postDelayed(this, 10000);
            }
        };

        // Start the first execution
        handler.post(runnable);
    }

    private void startPeriodicGetRequestForCompleteStatus() {

        IotApiService apiService = RetrofitClient.getIotApiService();
        runnable = new Runnable() {
            @Override
            public void run() {
                // Make the API call
                apiService.getBookingDataById(bookingId).enqueue(new Callback<BookingModel>() {
                    @Override
                    public void onResponse(Call<BookingModel> call, Response<BookingModel> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Log.d("API Response", response.body().toString());
                            BookingModel bookingModel = response.body();
                            // Stop the periodic task
                            if (bookingModel.getIs_completed() == 1) {

                                if (runnable != null) {
                                    handler.removeCallbacks(runnable);
                                    dialog.dismiss();
                                }
                                clearState();
                            }
                        } else {
                            Log.d("API Error", "Error code: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<BookingModel> call, Throwable t) {
                        Log.d("API Failure", t.getMessage());
                    }
                });

                // Schedule the next execution after 10 seconds
                handler.postDelayed(this, 10000);
            }
        };

        // Start the first execution
        handler.post(runnable);
    }

    private void clearState() {

        llPickupDrop.setVisibility(View.GONE);
        btnBookRickshaw.setVisibility(View.GONE);
        Constants.pickupLatLng = null;
        Constants.pickupLocationName = null;
        Constants.dropLatLng = null;
        Constants.dropLocationName = null;
        Constants.distance = null;
        Constants.driverEmail = null;
        Constants.driverName = null;
        tvDriver.setText("");
        btnBookRickshaw.setVisibility(View.GONE);
        Toast.makeText(context, "Ride completed.", Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Stop the periodic task
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }
}