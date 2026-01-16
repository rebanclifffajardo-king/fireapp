package com.example.fireapp.fireapp;

import android.location.Location;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Toast;

public class Main2Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);
        GPSTracker g = new GPSTracker(Main2Activity.this);
        Location l =g.getLocation();
        if(l !=null){
            double lat = l.getLatitude();
            double lon = l.getLongitude();
            Toast.makeText(Main2Activity.this,"LAT:"+lat+"LONG:"+lon,Toast.LENGTH_LONG).show();
        }
    }
}
