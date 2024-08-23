package com.projects.solace.student.ecycle;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.projects.solace.IotApiService;
import com.projects.solace.R;
import com.projects.solace.RetrofitClient;
import com.projects.solace.models.DataModifiedModel;
import com.projects.solace.models.FieldModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ECycleBookingActivity extends AppCompatActivity {
    private final int ID = 28;
    private final Context context = ECycleBookingActivity.this;
    private MaterialButton btnBike1;
    private TextView tvBike1Status;
    private DataModifiedModel dataModel = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ecycle_booking);
        findId();
        listeners();
        getDataFromServer(false);
    }

    private void listeners() {
        btnBike1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, RideActivity.class);
                intent.putExtra("bike_id", 1);
                startActivity(intent);
            }
        });
    }

    private void findId() {
        tvBike1Status = findViewById(R.id.tvBike1Status);
        btnBike1 = findViewById(R.id.btnBike1);
        btnBike1.setEnabled(true);
    }

    private void getDataFromServer(boolean b) {
        IotApiService iotApiService = RetrofitClient.getIotApiService();
        Call<DataModifiedModel> call = iotApiService.get_fields(ID, "android");

        call.enqueue(new Callback<DataModifiedModel>() {
            @Override
            public void onResponse(Call<DataModifiedModel> call, Response<DataModifiedModel> response) {
                dataModel = response.body();
                if (dataModel != null) {

                    if (dataModel.getField1().getValue().equals("1")) {
                        long money = calculate(dataModel.getField1());
                        btnBike1.setText("Pay ₹" + money);
                    } else {
                        btnBike1.setText("Ride");
                    }
                }
            }

            @Override
            public void onFailure(Call<DataModifiedModel> call, Throwable t) {

            }
        });
    }

    private long calculate(FieldModel field) {
        String value = field.getValue();
        String timeStamp = field.getLast_update_time();
        try {
            SimpleDateFormat format = new SimpleDateFormat("MMMMM d, yyyy, h:mm a");
            Date startDate = format.parse(timeStamp);
            Date endDate = new Date(); // Set end date
            System.out.println(startDate);
            System.out.println(endDate);
            long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(endDate.getTime() - startDate.getTime());
            System.out.println(diffInMinutes);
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

            return sum;

        } catch (ParseException e) {
            e.printStackTrace();
        }
        return -1;
    }

    Handler handler = new Handler();
    Runnable runnable;
    int delay = 5000;

    @Override
    protected void onResume() {
        handler.postDelayed(runnable = new Runnable() {
            public void run() {
                handler.postDelayed(runnable, delay);
                getDataFromServer(false);
            }
        }, delay);
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(runnable); //stop handler when activity not visible super.onPause();
    }
}