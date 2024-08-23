package com.projects.solace.student.ecycle;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.projects.solace.R;
import com.projects.solace.models.DataModifiedModel;

public class ECycleBookingActivity extends AppCompatActivity {
    private final int ID = 15;
    private final Context context = ECycleBookingActivity.this;
    private MaterialButton btnBike1;
    private TextView tvBike1Status;
    private DataModifiedModel dataModel = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ecycle_booking);
        findId();
        listeners();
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
}