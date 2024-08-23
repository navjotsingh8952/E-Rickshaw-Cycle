package com.projects.solace.student;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.projects.solace.R;
import com.projects.solace.student.ecycle.ECycleBookingActivity;
import com.projects.solace.student.rickshaw.RickshawBookingActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

    }
    // Rickshaw Booking
    public void bookRickshaw(View view) {
        Intent intent = new Intent(this, RickshawBookingActivity.class);
        startActivity(intent);
    }

    // E-Cycle Booking
    public void bookECycle(View view) {
        Intent intent = new Intent(this, ECycleBookingActivity.class);
        startActivity(intent);
    }
}