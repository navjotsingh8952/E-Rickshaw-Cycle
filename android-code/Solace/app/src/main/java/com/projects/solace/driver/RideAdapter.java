package com.projects.solace.driver;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.projects.solace.R;
import com.projects.solace.common.Constants;
import com.projects.solace.common.IotApiService;
import com.projects.solace.common.RetrofitClient;
import com.projects.solace.models.ApiResponse;
import com.projects.solace.models.BookingModel;

import java.util.HashMap;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RideAdapter extends BaseAdapter {
    private Context context;
    private List<BookingModel> rideList;

    public RideAdapter(Context context, List<BookingModel> rideList) {
        this.context = context;
        this.rideList = rideList;
    }

    @Override
    public int getCount() {
        return rideList.size();
    }

    @Override
    public Object getItem(int position) {
        return rideList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(R.layout.ride_item, parent, false);
        }

        // Get the current ride object
        BookingModel ride = rideList.get(position);

        // Set data to the views
        TextView pickupLocation = convertView.findViewById(R.id.pickup_location);
        TextView dropLocation = convertView.findViewById(R.id.drop_location);
        TextView distance = convertView.findViewById(R.id.distance);
        TextView money = convertView.findViewById(R.id.money);
        TextView driverName = convertView.findViewById(R.id.driver_name);
        Button btnBooked = convertView.findViewById(R.id.btnBooked);
        Button btnCompleted = convertView.findViewById(R.id.btnCompleted);
        pickupLocation.setText(ride.getPickup_location_name());
        dropLocation.setText(ride.getDrop_location_name());
        distance.setText(ride.getDistance());
        money.setText(ride.getMoney());
        driverName.setText(ride.getDriver_name());

        if (ride.getDriver_booked() == 1) {
            btnCompleted.setVisibility(View.VISIBLE);
            btnBooked.setText("Booked");
            btnBooked.setClickable(false);
        } else {
            btnBooked.setText("Book");
            btnCompleted.setVisibility(View.GONE);
        }
        if (ride.getIs_completed() == 1) {
            btnCompleted.setText("Completed");
            btnCompleted.setClickable(false);
        } else {
            btnCompleted.setText("Complete");
        }

        btnBooked.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bookRide(ride.getId());
                btnBooked.setText("Booked");
            }
        });
        btnCompleted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                completeRide(ride.getId());
                btnCompleted.setText("Completed");
            }
        });
        return convertView;
    }

    private void bookRide(String id) {

        IotApiService apiService = RetrofitClient.getIotApiService();
        HashMap<String, String> data = new HashMap<>();
        data.put("id", id);
        data.put("driver_email", Constants.email);
        data.put("driver_name", Constants.name);
        data.put("driver_booked", "1");
        apiService.bookRide(data).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    Log.d("API Response", response.body().toString());
                } else {
                    Log.d("API Error", "Error code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Log.d("API Failure", t.getMessage());
            }
        });
    }

    private void completeRide(String id) {
        IotApiService apiService = RetrofitClient.getIotApiService();
        HashMap<String, String> data = new HashMap<>();
        data.put("id", id);
        apiService.completeRide(data).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {

                    Log.d("API Response", response.body().toString());

                } else {
                    Log.d("API Error", "Error code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {

                Log.d("API Failure", t.getMessage());
            }
        });
    }


}
