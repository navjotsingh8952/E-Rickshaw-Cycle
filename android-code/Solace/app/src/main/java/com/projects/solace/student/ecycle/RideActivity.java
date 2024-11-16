package com.projects.solace.student.ecycle;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.projects.solace.R;
import com.projects.solace.common.IotApiService;
import com.projects.solace.common.RetrofitClient;
import com.projects.solace.models.DataModifiedModel;
import com.projects.solace.models.FieldModel;
import com.projects.solace.models.ResponseModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RideActivity extends AppCompatActivity {

    private final int ID = 28;
    TextView tvDateTime, tvMoney, tvSlot, tvDuration;
    Button btnSlot;

    LinearLayout llRide;
    String money, slot, duration;
    private DataModifiedModel dataModel = null;
    private int bikeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ride);
        Toolbar toolbar = findViewById(R.id.mToolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Show the back button
        getSupportActionBar().setHomeButtonEnabled(true); // This ensures the button is clickable

        findId();
        listeners();
        getDataFromServer();

    }

    private void listeners() {
        btnSlot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (btnSlot.getText().toString().contains("Pay")) {
                    sendDataToServer(bikeId, "0");
                } else {
                    sendDataToServer(bikeId, "1");
                }
                getDataFromServer();
            }
        });
    }

    private void sendDataToServer(int bikeId, String number) {

        IotApiService iotApiService = RetrofitClient.getIotApiService();
        Call<ResponseModel> call = iotApiService.set_fields(ID, bikeId, number);


        call.enqueue(new Callback<ResponseModel>() {
            @Override
            public void onResponse(Call<ResponseModel> call, Response<ResponseModel> response) {
//                if (response.body() != null)
//                    Toast.makeText(context, "Data uploaded", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<ResponseModel> call, Throwable t) {

            }
        });
    }

    private void findId() {
        money = getString(R.string.amount);
        slot = getString(R.string.slot);
        duration = getString(R.string.duration);
        tvDuration = findViewById(R.id.tvDuration);
        tvDateTime = findViewById(R.id.tvDateTime);
        tvSlot = findViewById(R.id.tvSlot);
        tvMoney = findViewById(R.id.tvMoney);
        btnSlot = findViewById(R.id.btnSlot);
        llRide = findViewById(R.id.llRide);
        Intent intent = getIntent();
        if (intent != null) {
            bikeId = intent.getIntExtra("bike_id", 0);
        }
        tvSlot.setText(String.format(slot, bikeId));
        tvMoney.setText(String.format(money, "0"));


    }

    private void getDataFromServer() {
        IotApiService iotApiService = RetrofitClient.getIotApiService();
        Call<DataModifiedModel> call = iotApiService.get_fields(ID, "android");

        call.enqueue(new Callback<DataModifiedModel>() {
            @Override
            public void onResponse(Call<DataModifiedModel> call, Response<DataModifiedModel> response) {
                dataModel = response.body();
                if (dataModel != null) {

                    calculate(dataModel.getField1());

                }
            }

            @Override
            public void onFailure(Call<DataModifiedModel> call, Throwable t) {

            }
        });
    }

    private void calculate(FieldModel field) {
        String value = field.getValue();
        String timeStamp = field.getLast_update_time();
        if (value.equals("0")) {
            tvMoney.setText(String.format(money, 0));

            btnSlot.setText("Ride");

            llRide.setVisibility(View.GONE);
            return;
        }
        tvDateTime.setText(timeStamp);
        llRide.setVisibility(View.VISIBLE);

        try {
            SimpleDateFormat format = new SimpleDateFormat("MMMMM d, yyyy, h:mm a");
            Date startDate = format.parse(timeStamp);
            Date endDate = new Date(); // Set end date
            System.out.println(startDate);
            System.out.println(endDate);
            long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(endDate.getTime() - startDate.getTime());
            System.out.println(diffInMinutes);
            tvDuration.setText(String.format(duration, diffInMinutes));
            long sum = 50;
            if (diffInMinutes > 10) {
                sum += 10 * 20;
                diffInMinutes -= 10;
                if (diffInMinutes > 50) {
                    sum += 50 * 10;
                    diffInMinutes -= 50;

                    sum += diffInMinutes * 5;
                } else {
                    sum += diffInMinutes * 10;
                }
            } else {
                sum += diffInMinutes * 20;

            }

            tvMoney.setText(String.format(money, sum));
            btnSlot.setText(getString(R.string.pay));

        } catch (ParseException e) {
            e.printStackTrace();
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