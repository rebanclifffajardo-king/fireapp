package com.example.fireapp.fireapp;


import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class ForCoderOnly extends AppCompatActivity {
    private Button btnRun;
    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();
    private DatabaseReference root;
    private String  mPost_key;
    private String toDay,toTime;
    private int hour,minute;
    private int year;
    private int month;
    private int day;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_for_coder_only);
        btnRun= (Button) findViewById(R.id.btnRun);
        setCurrentDateOnView();
        mPost_key = "8fUq8VofveV3CTh7L9QRuy6ZP4s1"; // his children
       // toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
        toDay = "2018-01-25";

        toTime=(new StringBuilder().append(hour).append(":").append(pad(minute))).toString();
     //   root = FirebaseDatabase.getInstance().getReference().child("trackMap").child(currentid);
        root = FirebaseDatabase.getInstance().getReference().child("arrayMap").child("8fUq8VofveV3CTh7L9QRuy6ZP4s1").child("2018-01-25");
      //  root = FirebaseDatabase.getInstance().getReference().child("chat").child(user_name+"_"+currentuserID);
       // root1= FirebaseDatabase.getInstance().getReference().child("chat").child(currentuserID+"_"+user_name);
        btnRun.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               // addTrackMap();
              //  addarrayMap();
                //checkTimeDif();
            }
        });

    }






    public void addarrayMap() {
        Map<String,Object> map = new HashMap<String,Object>();
          String temp_key;
        DatabaseReference message_root;
        temp_key  = root.push().getKey();
        message_root = root.child(temp_key);

        Map<String,Object> map2 = new HashMap<String,Object>();
        map2.put("0", 7.420509);
        map2.put("1", 125.834682);
        message_root.updateChildren(map2);

        temp_key  = root.push().getKey();
        message_root = root.child(temp_key);
        map2 = new HashMap<String,Object>();
        map2.put("0", 7.420224);
        map2.put("1", 125.834472);
        message_root.updateChildren(map2);

        temp_key  = root.push().getKey();
        message_root = root.child(temp_key);
        map2 = new HashMap<String,Object>();
        map2.put("0", 7.419796);
        map2.put("1", 125.834118);
        message_root.updateChildren(map2);

        temp_key  = root.push().getKey();
        message_root = root.child(temp_key);
        map2 = new HashMap<String,Object>();
        map2.put("0", 7.419734);
        map2.put("1", 125.834033);
        message_root.updateChildren(map2);

        temp_key  = root.push().getKey();
        message_root = root.child(temp_key);
        map2 = new HashMap<String,Object>();
        map2.put("0", 7.420101);
        map2.put("1", 125.833554);
        message_root.updateChildren(map2);

        temp_key  = root.push().getKey();
        message_root = root.child(temp_key);
        map2 = new HashMap<String,Object>();
        map2.put("0", 7.420770);
        map2.put("1", 125.832956);
        message_root.updateChildren(map2);

        temp_key  = root.push().getKey();
        message_root = root.child(temp_key);
        map2 = new HashMap<String,Object>();
        map2.put("0", 7.420748);
        map2.put("1", 125.832672);
        message_root.updateChildren(map2);

        temp_key  = root.push().getKey();
        message_root = root.child(temp_key);
        map2 = new HashMap<String,Object>();
        map2.put("0", 7.420089);
        map2.put("1", 125.831996);
        message_root.updateChildren(map2);


    }


    public void addTrackMap() {
        Map<String,Object> map = new HashMap<String,Object>();
        String temp_key  = root.push().getKey();
        // root.updateChildren(map);
        DatabaseReference message_root = root.child(mPost_key).child(temp_key);
        //  DatabaseReference message_root = root.child(mPost_key);
        Map<String,Object> map2 = new HashMap<String,Object>();
        map2.put("date",toDay);
        map2.put("timeStarted", toTime);
        map2.put("start/0", 7.421387);
        map2.put("start/1", 125.826959);
        map2.put("end/0", 7.420805);
        map2.put("end/1", 125.832760);
        message_root.updateChildren(map2);
    }
    public void setCurrentDateOnView() {

        final Calendar c = Calendar.getInstance();
        year = c.get(Calendar.YEAR);
        month = c.get(Calendar.MONTH);
        day = c.get(Calendar.DAY_OF_MONTH);
         hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        minute = Calendar.getInstance().get(Calendar.MINUTE);


    }
    private static String pad(int c) {
        if (c >= 10)
            return String.valueOf(c);
        else
            return "0" + String.valueOf(c);
    }
}
