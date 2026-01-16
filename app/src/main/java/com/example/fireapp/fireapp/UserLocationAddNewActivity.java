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

import java.util.HashMap;
import java.util.Map;

public class UserLocationAddNewActivity extends AppCompatActivity {
    private String mPost_key,parentname,parentimage;
    private Button btnNextProcess;
    private ImageView imageViewAccUser;
    private ProgressBar progressBarWaitUser;
    private TextView textViewAcc;
    private String[] currentUserIDVal;

    private FirebaseAuth.AuthStateListener mAuthListener;

    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();
    private DatabaseReference mDatabaseUser;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_location_add_new);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Set Location Route");
        mPost_key = getIntent().getExtras().getString("mPost_key");

        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        if (sharedPreferences.contains("curusername")) {
            parentname =sharedPreferences.getString("curusername", "");
            parentimage =sharedPreferences.getString("curimage", "");
        }



        currentUserIDVal = getIntent().getStringArrayExtra("stringChildren");
        btnNextProcess = (Button) findViewById(R.id.btnConfirm);
        textViewAcc = (TextView) findViewById(R.id.textViewAccParent);
        progressBarWaitUser = (ProgressBar) findViewById(R.id.progressBarWaitUser);
        imageViewAccUser = (ImageView) findViewById(R.id.imageViewAccUser);
        imageViewAccUser.setVisibility(View.INVISIBLE);
        btnNextProcess.setVisibility(View.INVISIBLE);
        textViewAcc.setVisibility(View.INVISIBLE);
        getInfo();
        setConnection();
        connectToUser();


        btnNextProcess.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String getTimeS = "5";
              //  int getTime = Integer.parseInt(getTimeS);

                DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Connection").child("Parent");
                root.child(currentid).removeValue();
             //   Intent intent = new Intent(UserLocationAddNewActivity.this, UserLocationAddNewMapActivity.class);
                Intent intent = new Intent(UserLocationAddNewActivity.this, MapsActivityRoute1.class);

                intent.putExtra("mPost_key", mPost_key);
                intent.putExtra("stringChildren", currentUserIDVal);
                intent.putExtra("getTimeS", getTimeS);
                startActivity(intent);
            }
        });
    }


    private void getInfo(){
        mDatabaseUser= FirebaseDatabase.getInstance().getReference().child("Users").child(mPost_key);
        mDatabaseUser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                String name= (String) dataSnapshot.child("name").getValue();
             //   Toast.makeText(UserLocationAddNewActivity.this,name , Toast.LENGTH_SHORT).show();
                textViewAcc.setText(name);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }

    private void setConnection(){

        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Connection").child("Parent");
        DatabaseReference message_root = root.child(currentid);
        Map<String,Object> map2 = new HashMap<String,Object>();
        map2.put("parentname",parentname);
        map2.put("parentimage",parentimage);
        map2.put("connecto",mPost_key);
        message_root.updateChildren(map2);

    }
    private void connectToUser(){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Connection");
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
               for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String connecto = (String) childSnapShot.child("connecto").getValue();
                  final String userimage = (String) childSnapShot.child("userimage").getValue();
                   String userkey = (String) childSnapShot.getKey();
                    if(userkey.equals(mPost_key)){
                       // Toast.makeText(UserLocationAddNewActivity.this,"found user "+userkey , Toast.LENGTH_SHORT).show();
                        btnNextProcess.setVisibility(View.VISIBLE);
                        imageViewAccUser.setVisibility(View.VISIBLE);
                        progressBarWaitUser.setVisibility(View.INVISIBLE);
                        textViewAcc.setVisibility(View.VISIBLE);
                        Picasso.with(UserLocationAddNewActivity.this).load(userimage).networkPolicy(NetworkPolicy.OFFLINE).into(imageViewAccUser, new Callback() {
                            @Override
                            public void onSuccess() {

                            }

                            @Override
                            public void onError() {
                                Picasso.with(UserLocationAddNewActivity.this).load(userimage).into(imageViewAccUser);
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













    @Override
    public void onBackPressed() {
        Intent intent = new Intent(UserLocationAddNewActivity.this, UserLocationActivity.class);
        intent.putExtra("mPost_key", mPost_key);
        startActivity(intent);

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // todo: goto back activity from here


                    Intent intent = new Intent(UserLocationAddNewActivity.this, UserLocationActivity.class);
                    intent.putExtra("mPost_key", mPost_key);
                    startActivity(intent);
                 return true;





            default:
                return super.onOptionsItemSelected(item);
        }

    }
}
