package com.example.fireapp.fireapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class StudentConnectParentActivity extends AppCompatActivity {
    private String mPost_key,parentname,parentimage,someoneTrackingYou;
    private Button btnConfirm;
    private TextView textViewAccParent;

    private String[] currentUserIDVal;
    private ImageView imageViewAccUser;
    private ProgressBar progressBarWaitUser;
    private FirebaseAuth.AuthStateListener mAuthListener;
    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();
    private DatabaseReference mDatabaseUser;
    private SharedPreferences sharedPreferences;

    private String toDay,toTime;
    private int hour,minute;
    private int year;
    private int month;
    private int day;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_connect_parent);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Connect to a Parent");
        btnConfirm = (Button) findViewById(R.id.btnConfirm);
        textViewAccParent = (TextView) findViewById(R.id.textViewAccParent);
        setCurrentDateOnView();
        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        if (sharedPreferences.contains("curusername")) {
            parentname =sharedPreferences.getString("curusername", "");
            parentimage =sharedPreferences.getString("curimage", "");
        }


        btnConfirm.setVisibility(View.INVISIBLE);
        progressBarWaitUser = (ProgressBar) findViewById(R.id.progressBarWaitUser);
        imageViewAccUser = (ImageView) findViewById(R.id.imageViewAccUser);
        imageViewAccUser.setVisibility(View.INVISIBLE);
        textViewAccParent.setVisibility(View.INVISIBLE);

        connectToUser();
        checkifmonitored();
        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();

                DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Connection");
                root.child(currentid).removeValue();
                DatabaseReference rootMaptime = FirebaseDatabase.getInstance().getReference().child("mapTime").child(currentid);
                rootMaptime.child(toDay).removeValue();

                Intent intent = new Intent(StudentConnectParentActivity.this, MapsActivity3.class);

                startActivity(intent);
            }
        });

    }
    private void setConnection(){

        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Connection");
        DatabaseReference message_root = root.child(currentid);
        Map<String,Object> map2 = new HashMap<String,Object>();
        map2.put("status","connected");
        map2.put("username",parentname);
        map2.put("userimage",parentimage);
        message_root.updateChildren(map2);


    }
    private void connectToUser(){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Connection").child("Parent");
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String connecto = (String) childSnapShot.child("connecto").getValue();
                    String parentid =(String) childSnapShot.getKey();
                    String parentname =(String) childSnapShot.child("parentname").getValue();
                    final String parentimage =(String) childSnapShot.child("parentimage").getValue();


                    if(connecto.equals(currentid)){
                        someoneTrackingYou = parentid;

                        SharedPreferences pref = getSharedPreferences("MyPref", 0); // 0 - for private mode
                        SharedPreferences.Editor editor = pref.edit();
                        editor.putString("someoneTrackingYou",someoneTrackingYou);
                        editor.commit();
                     //   Toast.makeText(StudentConnectParentActivity.this,"found parent:"+parentname , Toast.LENGTH_SHORT).show();
                        setConnection();
                        textViewAccParent.setText(parentname);
                     //   btnConfirm.setVisibility(View.VISIBLE);
                        imageViewAccUser.setVisibility(View.VISIBLE);
                        progressBarWaitUser.setVisibility(View.INVISIBLE);
                        textViewAccParent.setVisibility(View.VISIBLE);
                        Picasso.with(StudentConnectParentActivity.this).load(parentimage).networkPolicy(NetworkPolicy.OFFLINE).into(imageViewAccUser, new Callback() {
                            @Override
                            public void onSuccess() {
                                checkifmonitored();
                            }

                            @Override
                            public void onError() {
                                Picasso.with(StudentConnectParentActivity.this).load(parentimage).into(imageViewAccUser);
                            }
                        });
                    }
                }



            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });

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
    private void checkifmonitored(){
        toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();


        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("mapTime").child(currentid);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    String dateMap = (String) childSnapShot.getKey();
                    if(dateMap.equals(toDay)){
                    Toast.makeText(StudentConnectParentActivity.this,"found date:"+dateMap , Toast.LENGTH_SHORT).show();


                         btnConfirm.setVisibility(View.VISIBLE);
                     }



                }



            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });

    }







    @Override
    public void onBackPressed() {
        Intent intent = new Intent(StudentConnectParentActivity.this, NagivationActivity.class);
        startActivity(intent);

    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent intent = new Intent(StudentConnectParentActivity.this, NagivationActivity.class);
                startActivity(intent);
            default:
                return super.onOptionsItemSelected(item);
        }

    }
}
