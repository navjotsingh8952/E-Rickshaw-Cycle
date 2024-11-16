package com.projects.solace.student;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.projects.solace.R;
import com.projects.solace.login.LoginActivity;
import com.projects.solace.student.ecycle.ECycleBookingActivity;
import com.projects.solace.student.rickshaw.RickshawMainActivity;

public class StudentActivity extends AppCompatActivity {


    private final Context context = StudentActivity.this;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student);
        Toolbar toolbar = findViewById(R.id.mToolbar);
        setSupportActionBar(toolbar);
    }

    // Rickshaw Booking
    public void bookRickshaw(View view) {
        Intent intent = new Intent(this, RickshawMainActivity.class);
        startActivity(intent);
    }

    // E-Cycle Booking
    public void bookECycle(View view) {
        Intent intent = new Intent(this, ECycleBookingActivity.class);
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.actionLogout) {
            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("email", null);
            editor.putString("userType", null);
            editor.putBoolean("isLoggedIn", false);
            editor.apply();

            Intent intent = new Intent(context, LoginActivity.class);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

}