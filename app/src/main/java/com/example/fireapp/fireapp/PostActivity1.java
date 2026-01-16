package com.example.fireapp.fireapp;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.support.annotation.NonNull;
import android.support.design.widget.CoordinatorLayout;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class PostActivity1 extends AppCompatActivity {
    private ImageButton mSelectImage;
    private EditText  txtTitle, txtDesc,txttype,txtsection,txtyear,txtpostto,txtAccessCode;
    private Button btnSend;

    private static final int GALLERY_REQUEST = 1;
    private FirebaseAuth mAuth;
    private FirebaseUser mCurrentUser;
    private Uri mImageUri = null;
    private StorageReference mStorage;
    private DatabaseReference mDatabase,mDatabasePostTeacher;
    private ProgressDialog mProgress;
    private DatabaseReference mDatabaseUser;
    private ArrayAdapter<String> dataAdapter;

    private String toDay,toTime,someoneTrackingYou,parentype,parentname,myimage;
    private   String[] memberName,memberEmail,memberUsername,spinnerPos;
    private int hour,minute;
    private int year;
    private int month;

    private int day;

    private SharedPreferences sharedPreferences;

    private String[] type_list={"Elementary","High School"};
  private String[] grade_list={"Grade 1","Grade 2","Grade 3","Grade 4","Grade 5","Grade 6"};
    private String[] high_list={"Grade 7","Grade 8","Grade 9","Grade 10","Grade 11","Grade 12"};

    private String[] post_list={"ALL","Groups","Type","Elementary Level","High School Level","Custom"};
    private String[] group_list,group_listname;
    ArrayAdapter<String> spinner_grade,spinner_post,spinner_accesscode;
    private CoordinatorLayout coordinatorLayout;

    private  String type,postto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post1);
        setTitle("New Post");
        coordinatorLayout = (CoordinatorLayout) findViewById(R.id.coordinatorLayout);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        mAuth= FirebaseAuth.getInstance();
        mCurrentUser= mAuth.getCurrentUser();
        mStorage = FirebaseStorage.getInstance().getReference();
        mDatabase = FirebaseDatabase.getInstance().getReference().child("Blog").child(mCurrentUser.getUid());
        mDatabaseUser= FirebaseDatabase.getInstance().getReference().child("Users").child(mCurrentUser.getUid());
        mDatabasePostTeacher = FirebaseDatabase.getInstance().getReference().child("Blog");
        gethisname();


        mSelectImage  = (ImageButton) findViewById(R.id.imgBtnPic);
        btnSend  = (Button) findViewById(R.id.btnSend);
        txtTitle  = (EditText) findViewById(R.id.txtNameSetup);
        txtDesc  = (EditText) findViewById(R.id.txtDesc);
        txtAccessCode  = (EditText) findViewById(R.id.txtAccessCode);
        txtpostto = (EditText) findViewById(R.id.txtpostto);

        type = "Elementary";
        postto ="ALL";
        final ArrayAdapter<String> spinner_type= new ArrayAdapter<String>(PostActivity1.this,android.R.layout.simple_spinner_dropdown_item, type_list);
        spinner_grade= new ArrayAdapter<String>(PostActivity1.this,android.R.layout.simple_spinner_dropdown_item, grade_list);
        spinner_post= new ArrayAdapter<String>(PostActivity1.this,android.R.layout.simple_spinner_dropdown_item, post_list);


        txttype=(EditText) findViewById(R.id.txttype);
        txtsection=(EditText) findViewById(R.id.txtsection);
        txtyear=(EditText) findViewById(R.id.txtyear);




        setCurrentDateOnView();
        toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
        toTime=(new StringBuilder().append(hour).append(":").append(pad(minute))).toString();



        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        if (sharedPreferences.contains("curtype")) {
            parentype =sharedPreferences.getString("curtype", "");

        }
        if (sharedPreferences.contains("curusername")) {
            parentname =sharedPreferences.getString("curusername", "");

        }
        getMyMembers();
        getGroup();




        mProgress = new ProgressDialog(this);
        //  setTitle("WeCareApp");
        mSelectImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent galleryIntent = new Intent(Intent.ACTION_GET_CONTENT);
                galleryIntent.setType("image/*");
                startActivityForResult(galleryIntent,GALLERY_REQUEST);

            }
        });



        txttype.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                // TODO Auto-generated method stub
                if(hasFocus)
                {
                    new AlertDialog.Builder(PostActivity1.this)
                            .setTitle("Choose Type")
                            .setAdapter(spinner_type, new DialogInterface.OnClickListener() {

                                public void onClick(DialogInterface dialog, int which) {
                                    txttype.setText(type_list[which].toString());
                                    type = type_list[which].toString();
                                    if(type.equals("Elementary")){
                                        txtyear.setHint("Grade Level");
                                        spinner_grade= new ArrayAdapter<String>(PostActivity1.this,android.R.layout.simple_spinner_dropdown_item, grade_list);
                                        txtyear.setText("");

                                    } else{
                                        txtyear.setHint("Grade Level");
                                        spinner_grade= new ArrayAdapter<String>(PostActivity1.this,android.R.layout.simple_spinner_dropdown_item, high_list);
                                        txtyear.setText("");
                                    }



                                    dialog.dismiss();
                                }
                            }).create().show();
                }

            }
        });
        txttype.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                new AlertDialog.Builder(PostActivity1.this)
                        .setTitle("Choose Type")
                        .setAdapter(spinner_type, new DialogInterface.OnClickListener() {

                            public void onClick(DialogInterface dialog, int which) {
                                txttype.setText(type_list[which].toString());
                                type = type_list[which].toString();
                                if(type.equals("Elementary")){
                                    txtyear.setHint("Grade Level");
                                    spinner_grade= new ArrayAdapter<String>(PostActivity1.this,android.R.layout.simple_spinner_dropdown_item, grade_list);
                                    txtyear.setText("");

                                }else{
                                    txtyear.setHint("Grade Level");
                                    spinner_grade= new ArrayAdapter<String>(PostActivity1.this,android.R.layout.simple_spinner_dropdown_item, high_list);
                                    txtyear.setText("");
                                }

                                dialog.dismiss();
                            }
                        }).create().show();

            }

        });

        txtyear.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                // TODO Auto-generated method stub
                if(hasFocus)
                {
                    new AlertDialog.Builder(PostActivity1.this)
                            .setTitle("Choose Level")
                            .setAdapter(spinner_grade, new DialogInterface.OnClickListener() {

                                public void onClick(DialogInterface dialog, int which) {
                                    if(type.equals("Elementary")){
                                        txtyear.setText(grade_list[which].toString());


                                    }else{
                                        txtyear.setHint("Grade Level");
                                        spinner_grade= new ArrayAdapter<String>(PostActivity1.this,android.R.layout.simple_spinner_dropdown_item, high_list);
                                        txtyear.setText("");
                                    }


                                    dialog.dismiss();
                                }
                            }).create().show();
                }

            }
        });
        txtyear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                new AlertDialog.Builder(PostActivity1.this)
                        .setTitle("Choose Level")
                        .setAdapter(spinner_grade, new DialogInterface.OnClickListener() {

                            public void onClick(DialogInterface dialog, int which) {

                                if(type.equals("Elementary")){
                                    txtyear.setText(grade_list[which].toString());


                                }else{
                                    txtyear.setText(high_list[which].toString());

                                }


                                dialog.dismiss();
                            }
                        }).create().show();

            }

        });


        txtpostto.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                // TODO Auto-generated method stub
                if(hasFocus)
                {
                    new AlertDialog.Builder(PostActivity1.this)
                            .setTitle("Post To:")
                            .setAdapter(spinner_post, new DialogInterface.OnClickListener() {

                                public void onClick(DialogInterface dialog, int which) {
                                    txtpostto.setText("Post To "+post_list[which].toString());
                                    postto=post_list[which].toString();
                                    if(postto.equals("ALL")){
                                        txtAccessCode.setVisibility(View.GONE);
                                        txttype.setVisibility(View.GONE);
                                        txtyear.setVisibility(View.GONE);
                                        txtsection.setVisibility(View.GONE);
                                    }else if(postto.equals("Groups")){
                                        txtAccessCode.setVisibility(View.VISIBLE);
                                        txttype.setVisibility(View.GONE);
                                        txtyear.setVisibility(View.GONE);
                                        txtsection.setVisibility(View.GONE);

                                    }  else if(postto.equals("Type")){
                                        txtAccessCode.setVisibility(View.GONE);
                                        txttype.setVisibility(View.VISIBLE);
                                        txtyear.setVisibility(View.GONE);
                                        txtsection.setVisibility(View.GONE);

                                    } else if(postto.equals("Elementary Level")){
                                        txtAccessCode.setVisibility(View.GONE);
                                        txttype.setVisibility(View.GONE);
                                        txtyear.setVisibility(View.VISIBLE);
                                        txtsection.setVisibility(View.GONE);
                                        txtyear.setHint("Grade Level");
                                        spinner_grade= new ArrayAdapter<String>(PostActivity1.this,android.R.layout.simple_spinner_dropdown_item, grade_list);
                                        txtyear.setText("");

                                    }else if(postto.equals("Custom")){
                                        txtAccessCode.setVisibility(View.GONE);
                                        txttype.setVisibility(View.VISIBLE);
                                        txtyear.setVisibility(View.VISIBLE);
                                        txtsection.setVisibility(View.VISIBLE);

                                    }else{
                                        txtAccessCode.setVisibility(View.GONE);
                                        txttype.setVisibility(View.GONE);
                                        txtyear.setVisibility(View.GONE);
                                        txtsection.setVisibility(View.GONE);
                                    }

                                    dialog.dismiss();
                                }
                            }).create().show();
                }

            }
        });
        txtpostto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                new AlertDialog.Builder(PostActivity1.this)
                        .setTitle("Post To:")
                        .setAdapter(spinner_post, new DialogInterface.OnClickListener() {

                            public void onClick(DialogInterface dialog, int which) {
                                txtpostto.setText("Post To "+post_list[which].toString());
                                postto=post_list[which].toString();
                                if(postto.equals("ALL")){
                                    txtAccessCode.setVisibility(View.GONE);
                                    txttype.setVisibility(View.GONE);
                                    txtyear.setVisibility(View.GONE);
                                    txtsection.setVisibility(View.GONE);
                                }else if(postto.equals("Groups")){
                                    txtAccessCode.setVisibility(View.VISIBLE);
                                    txttype.setVisibility(View.GONE);
                                    txtyear.setVisibility(View.GONE);
                                    txtsection.setVisibility(View.GONE);

                                }  else if(postto.equals("Type")){
                                    txtAccessCode.setVisibility(View.GONE);
                                    txttype.setVisibility(View.VISIBLE);
                                    txtyear.setVisibility(View.GONE);
                                    txtsection.setVisibility(View.GONE);

                                }   else if(postto.equals("Elementary Level")){
                                    txtAccessCode.setVisibility(View.GONE);
                                    txttype.setVisibility(View.GONE);
                                    txtyear.setVisibility(View.VISIBLE);
                                    txtsection.setVisibility(View.GONE);
                                    txtyear.setHint("Grade Level");
                                    type = "Elementary";
                                    spinner_grade= new ArrayAdapter<String>(PostActivity1.this,android.R.layout.simple_spinner_dropdown_item, grade_list);
                                    txtyear.setText("");

                                } else if(postto.equals("High School Level")){
                                    txtAccessCode.setVisibility(View.GONE);
                                    txttype.setVisibility(View.GONE);
                                    txtyear.setVisibility(View.VISIBLE);
                                    txtsection.setVisibility(View.GONE);
                                    txtyear.setHint("Grade Level");
                                    type = "High School";
                                    spinner_grade= new ArrayAdapter<String>(PostActivity1.this,android.R.layout.simple_spinner_dropdown_item, high_list);
                                    txtyear.setText("");

                                }

                                else if(postto.equals("Custom")){
                                    txtAccessCode.setVisibility(View.GONE);
                                    txttype.setVisibility(View.VISIBLE);
                                    txtyear.setVisibility(View.VISIBLE);
                                    txtsection.setVisibility(View.VISIBLE);

                                }else{
                                    txtAccessCode.setVisibility(View.GONE);
                                    txttype.setVisibility(View.GONE);
                                    txtyear.setVisibility(View.GONE);
                                    txtsection.setVisibility(View.GONE);
                                }

                                dialog.dismiss();
                            }
                        }).create().show();

            }

        });



        txtAccessCode.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                // TODO Auto-generated method stub
                if(hasFocus)
                {
                    new AlertDialog.Builder(PostActivity1.this)
                            .setTitle("Choose Group")
                            .setAdapter(spinner_accesscode, new DialogInterface.OnClickListener() {

                                public void onClick(DialogInterface dialog, int which) {

                                    txtAccessCode.setText(group_list[which].toString());
                                    dialog.dismiss();
                                }
                            }).create().show();
                }

            }
        });
        txtAccessCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                new AlertDialog.Builder(PostActivity1.this)
                        .setTitle("Choose Group")
                        .setAdapter(spinner_accesscode, new DialogInterface.OnClickListener() {

                            public void onClick(DialogInterface dialog, int which) {
                                txtAccessCode.setText(group_list[which].toString());

                                dialog.dismiss();
                            }
                        }).create().show();

            }

        });



        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startPosting();
            }
        });
    }
    private void getGroup(){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("GroupChat").child(mCurrentUser.getUid());
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int count = (int) dataSnapshot.getChildrenCount();
                group_list=new String[count];
                group_listname =new String[count];
                int x=0;
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String accesscode = (String) childSnapShot.getKey();
                    String chatname = (String) childSnapShot.child("chatname").getValue();
                    group_list[x]=accesscode;
                    group_listname[x]=chatname;

                    x++;
                }
                spinner_accesscode= new ArrayAdapter<String>(PostActivity1.this,android.R.layout.simple_spinner_dropdown_item, group_listname);


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });



    }
    private void getMyMembers() {


        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Teacher").child(mCurrentUser.getUid());
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                int count = (int) dataSnapshot.getChildrenCount();
                memberName =new String[count];
                memberEmail=new String[count];
                memberUsername=new String[count];
                int x =0;
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String mynameVal = (String) childSnapShot.child("name").getValue();
                    String  myemailVal = (String) childSnapShot.child("email").getValue();
                    String myuseridVal = (String) childSnapShot.child("username").getValue();
                    memberName[x]=mynameVal;
                    memberEmail[x]=myemailVal;
                    memberUsername[x]=myuseridVal;
                    x++;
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
    private String convertTimeFormat(){
        String finalTime="";
        int mHour = hour;
        int mMinute = minute;
        if(mHour>12){
            finalTime = (mHour-12)+ ":"+mMinute+" PM";
        }else{
            finalTime = mHour+ ":"+mMinute+" AM";
        }


        return finalTime;

    }

    private void startPosting(){
        mProgress.setMessage("Posting to Feed...");
        mProgress.show();
        final String title_val = txtTitle.getText().toString().trim();
        final String desc_val = txtDesc.getText().toString().trim();

        final String posttoVal = txtAccessCode.getText().toString();
        final String year = txtyear.getText().toString().trim();
        final String section = txtsection.getText().toString().trim();
        final String type = txttype.getText().toString().trim();


        if(
                !TextUtils.isEmpty(title_val)
                        && !TextUtils.isEmpty(desc_val)
                        && mImageUri !=null


                ){


            StorageReference filepath = mStorage.child("Blog_Images").child(mImageUri.getLastPathSegment());
            filepath.putFile(mImageUri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    final Uri downloadUrl = taskSnapshot.getDownloadUrl();
                    final DatabaseReference newPost = mDatabase.push();

                    mDatabaseUser.addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(final DataSnapshot dataSnapshot) {

                            newPost.child("title").setValue(title_val);
                            newPost.child("desc").setValue(desc_val);
                            newPost.child("image").setValue(downloadUrl.toString());
                            newPost.child("image1").setValue(dataSnapshot.child("image").getValue());
                            newPost.child("uid").setValue(mCurrentUser.getUid());
                            newPost.child("date_").setValue(toDay);
                            newPost.child("time_").setValue(convertTimeFormat());
                            newPost.child("dstarted").setValue(toDay);
                            newPost.child("tstarted").setValue(convertTimeFormat());
                            newPost.child("username").setValue(dataSnapshot.child("name").getValue());
                            newPost.child("postto").setValue(posttoVal);

                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {

                        }
                    });

                    postToMember(downloadUrl.toString());


                }
            });
        }else{
            mProgress.dismiss();
            Toast.makeText(PostActivity1.this,"Please select image or fill all the fields!" , Toast.LENGTH_SHORT).show();

        }

    }
    private void gethisname(){
        DatabaseReference rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").child(mCurrentUser.getUid());
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    myimage = (String) dataSnapshot.child("image").getValue();

                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void postToMember(final String downloadUrl){


        if(postto.equals("ALL")){
            postToAll(downloadUrl);
        }else if(postto.equals("Groups")){
            postToMembers(downloadUrl);

        }  else if(postto.equals("Type")){
            postToType(downloadUrl);

        }  else if(postto.equals("Year Level")){
            postToYear(downloadUrl);
        } else if(postto.equals("Grade Level")){
            postToGrade(downloadUrl);
        }  else if(postto.equals("Section")){
            postToSection(downloadUrl);

        } else if(postto.equals("Custom")){
            postToCustom(downloadUrl);

        }else{

        }



        mProgress.dismiss();
        Intent intent = new Intent(PostActivity1.this, PostActivity.class);
        startActivity(intent);
    }


    private void postToAll(final String downloadUrl){
        int x=0;
        final String title_val = txtTitle.getText().toString().trim();
        final String desc_val = txtDesc.getText().toString().trim();
        final String accessCode = txtAccessCode.getText().toString();
        final String year = txtyear.getText().toString().trim();
        final String section = txtsection.getText().toString().trim();
        final String type = txttype.getText().toString().trim();
        while(x<memberUsername.length){
            DatabaseReference newPost_ = mDatabasePostTeacher.child(memberUsername[x]).push();
            newPost_.child("title").setValue(title_val);
            newPost_.child("desc").setValue(desc_val);
            newPost_.child("image").setValue(downloadUrl);
            newPost_.child("image1").setValue(myimage);
            newPost_.child("uid").setValue(mCurrentUser.getUid());
            newPost_.child("date_").setValue(toDay);
            newPost_.child("time_").setValue(convertTimeFormat());
            newPost_.child("dstarted").setValue(toDay);
            newPost_.child("tstarted").setValue(convertTimeFormat());
            newPost_.child("username").setValue(parentname);
            newPost_.child("postto").setValue(accessCode);
            newPost_.child("yearlevel").setValue(year);
            newPost_.child("yeartype").setValue(type);
            newPost_.child("yearsection").setValue(section);


            DatabaseReference rootNotif = FirebaseDatabase.getInstance().getReference().child("notifpost").child(memberUsername[x]);
            String temp_keyNotif  = rootNotif.push().getKey();
            DatabaseReference message_rootNotif = rootNotif.child(temp_keyNotif);
            Map<String,Object> mapNotif = new HashMap<String,Object>();
            mapNotif.put("notif", "1");
            message_rootNotif.updateChildren(mapNotif);

            x++;
        }

    }
    private void postToMembers(final String downloadUrl){

        final String title_val = txtTitle.getText().toString().trim();
        final String desc_val = txtDesc.getText().toString().trim();
        final String accessCode = txtAccessCode.getText().toString();
        final String year = txtyear.getText().toString().trim();
        final String section = txtsection.getText().toString().trim();
        final String type = txttype.getText().toString().trim();

        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("GCMembers").child(accessCode);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String myuseridVal = (String) childSnapShot.child("userid").getValue();
                    DatabaseReference newPost_ = mDatabasePostTeacher.child(myuseridVal).push();
                    newPost_.child("title").setValue(title_val);
                    newPost_.child("desc").setValue(desc_val);
                    newPost_.child("image").setValue(downloadUrl);
                    newPost_.child("image1").setValue(myimage);
                    newPost_.child("uid").setValue(mCurrentUser.getUid());
                    newPost_.child("date_").setValue(toDay);
                    newPost_.child("time_").setValue(convertTimeFormat());
                    newPost_.child("dstarted").setValue(toDay);
                    newPost_.child("tstarted").setValue(convertTimeFormat());
                    newPost_.child("username").setValue(parentname);
                    newPost_.child("postto").setValue(accessCode);
                    newPost_.child("yearlevel").setValue(year);
                    newPost_.child("yeartype").setValue(type);
                    newPost_.child("yearsection").setValue(section);

                    DatabaseReference rootNotif = FirebaseDatabase.getInstance().getReference().child("notifpost").child(myuseridVal);
                    String temp_keyNotif  = rootNotif.push().getKey();
                    DatabaseReference message_rootNotif = rootNotif.child(temp_keyNotif);
                    Map<String,Object> mapNotif = new HashMap<String,Object>();
                    mapNotif.put("notif", "1");
                    message_rootNotif.updateChildren(mapNotif);
                }



            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }
    private void postToType(final String downloadUrl){

        final String title_val = txtTitle.getText().toString().trim();
        final String desc_val = txtDesc.getText().toString().trim();
        final String accessCode = txtAccessCode.getText().toString();
        final String year = txtyear.getText().toString().trim();
        final String section = txtsection.getText().toString().trim();
        final String type = txttype.getText().toString().trim();

        Query root = FirebaseDatabase.getInstance().getReference().child("Users").orderByChild("yeartype").equalTo(type);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String myuseridVal = (String) childSnapShot.getKey();
                    DatabaseReference inneroot = FirebaseDatabase.getInstance().getReference().child("MyParent").child(myuseridVal);
                    inneroot.addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                                String parentkey = (String) childSnapShot.getKey();
                                DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Blog");
                                String temp_key   = root.push().getKey();
                                DatabaseReference message_root = root.child(parentkey).child(temp_key);
                                Map<String,Object> map = new HashMap<String,Object>();
                                map.put("title",title_val);
                                map.put("desc",desc_val);
                                map.put("image",downloadUrl);
                                map.put("image1",myimage);
                                map.put("uid",mCurrentUser.getUid());
                                map.put("date_",toDay);
                                map.put("time_",convertTimeFormat());
                                map.put("dstarted",toDay);
                                map.put("tstarted",convertTimeFormat());
                                map.put("username",parentname);
                                map.put("postto",accessCode);
                                map.put("yearlevel",year);
                                map.put("yeartype",type);
                                map.put("yearsection",section);
                                message_root.updateChildren(map);


                                DatabaseReference rootNotif = FirebaseDatabase.getInstance().getReference().child("notifpost").child(parentkey);
                                String temp_keyNotif  = rootNotif.push().getKey();
                                DatabaseReference message_rootNotif = rootNotif.child(temp_keyNotif);
                                Map<String,Object> mapNotif = new HashMap<String,Object>();
                                mapNotif.put("notif", "1");
                                message_rootNotif.updateChildren(mapNotif);
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                        }
                    });

                }



            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });


    }
    private void postToYear(final String downloadUrl){
        final String title_val = txtTitle.getText().toString().trim();
        final String desc_val = txtDesc.getText().toString().trim();
        final String accessCode = txtAccessCode.getText().toString();
        final String year = txtyear.getText().toString().trim();
        final String section = txtsection.getText().toString().trim();
        final String type = txttype.getText().toString().trim();

        Query root = FirebaseDatabase.getInstance().getReference().child("Users").orderByChild("yearlevel").equalTo(year);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String myuseridVal = (String) childSnapShot.getKey();
                    DatabaseReference inneroot = FirebaseDatabase.getInstance().getReference().child("MyParent").child(myuseridVal);
                    inneroot.addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                                String parentkey = (String) childSnapShot.getKey();
                                DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Blog");
                                String temp_key   = root.push().getKey();
                                DatabaseReference message_root = root.child(parentkey).child(temp_key);
                                Map<String,Object> map = new HashMap<String,Object>();
                                map.put("title",title_val);
                                map.put("desc",desc_val);
                                map.put("image",downloadUrl);
                                map.put("image1",myimage);
                                map.put("uid",mCurrentUser.getUid());
                                map.put("date_",toDay);
                                map.put("time_",convertTimeFormat());
                                map.put("dstarted",toDay);
                                map.put("tstarted",convertTimeFormat());
                                map.put("username",parentname);
                                map.put("postto",accessCode);
                                map.put("yearlevel",year);
                                map.put("yeartype",type);
                                map.put("yearsection",section);
                                message_root.updateChildren(map);


                                DatabaseReference rootNotif = FirebaseDatabase.getInstance().getReference().child("notifpost").child(parentkey);
                                String temp_keyNotif  = rootNotif.push().getKey();
                                DatabaseReference message_rootNotif = rootNotif.child(temp_keyNotif);
                                Map<String,Object> mapNotif = new HashMap<String,Object>();
                                mapNotif.put("notif", "1");
                                message_rootNotif.updateChildren(mapNotif);
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                        }
                    });

                }



            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });

    }
    private void postToGrade(final String downloadUrl){
        final String title_val = txtTitle.getText().toString().trim();
        final String desc_val = txtDesc.getText().toString().trim();
        final String accessCode = txtAccessCode.getText().toString();
        final String year = txtyear.getText().toString().trim();
        final String section = txtsection.getText().toString().trim();
        final String type = txttype.getText().toString().trim();

        Query root = FirebaseDatabase.getInstance().getReference().child("Users").orderByChild("yearlevel").equalTo(year);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String myuseridVal = (String) childSnapShot.getKey();
                    DatabaseReference inneroot = FirebaseDatabase.getInstance().getReference().child("MyParent").child(myuseridVal);
                    inneroot.addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                                String parentkey = (String) childSnapShot.getKey();
                                DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Blog");
                                String temp_key   = root.push().getKey();
                                DatabaseReference message_root = root.child(parentkey).child(temp_key);
                                Map<String,Object> map = new HashMap<String,Object>();
                                map.put("title",title_val);
                                map.put("desc",desc_val);
                                map.put("image",downloadUrl);
                                map.put("image1",myimage);
                                map.put("uid",mCurrentUser.getUid());
                                map.put("date_",toDay);
                                map.put("time_",convertTimeFormat());
                                map.put("dstarted",toDay);
                                map.put("tstarted",convertTimeFormat());
                                map.put("username",parentname);
                                map.put("postto",accessCode);
                                map.put("yearlevel",year);
                                map.put("yeartype",type);
                                map.put("yearsection",section);
                                message_root.updateChildren(map);


                                DatabaseReference rootNotif = FirebaseDatabase.getInstance().getReference().child("notifpost").child(parentkey);
                                String temp_keyNotif  = rootNotif.push().getKey();
                                DatabaseReference message_rootNotif = rootNotif.child(temp_keyNotif);
                                Map<String,Object> mapNotif = new HashMap<String,Object>();
                                mapNotif.put("notif", "1");
                                message_rootNotif.updateChildren(mapNotif);
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                        }
                    });

                }



            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }

    private void postToSection(final String downloadUrl){
        final String title_val = txtTitle.getText().toString().trim();
        final String desc_val = txtDesc.getText().toString().trim();
        final String accessCode = txtAccessCode.getText().toString();
        final String year = txtyear.getText().toString().trim();
        final String section = txtsection.getText().toString().trim();
        final String type = txttype.getText().toString().trim();

        Query root = FirebaseDatabase.getInstance().getReference().child("Users").orderByChild("yearsection").equalTo(section);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String myuseridVal = (String) childSnapShot.getKey();
                    DatabaseReference inneroot = FirebaseDatabase.getInstance().getReference().child("MyParent").child(myuseridVal);
                    inneroot.addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                                String parentkey = (String) childSnapShot.getKey();
                                DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Blog");
                                String temp_key   = root.push().getKey();
                                DatabaseReference message_root = root.child(parentkey).child(temp_key);
                                Map<String,Object> map = new HashMap<String,Object>();
                                map.put("title",title_val);
                                map.put("desc",desc_val);
                                map.put("image",downloadUrl);
                                map.put("image1",myimage);
                                map.put("uid",mCurrentUser.getUid());
                                map.put("date_",toDay);
                                map.put("time_",convertTimeFormat());
                                map.put("dstarted",toDay);
                                map.put("tstarted",convertTimeFormat());
                                map.put("username",parentname);
                                map.put("postto",accessCode);
                                map.put("yearlevel",year);
                                map.put("yeartype",type);
                                map.put("yearsection",section);
                                message_root.updateChildren(map);


                                DatabaseReference rootNotif = FirebaseDatabase.getInstance().getReference().child("notifpost").child(parentkey);
                                String temp_keyNotif  = rootNotif.push().getKey();
                                DatabaseReference message_rootNotif = rootNotif.child(temp_keyNotif);
                                Map<String,Object> mapNotif = new HashMap<String,Object>();
                                mapNotif.put("notif", "1");
                                message_rootNotif.updateChildren(mapNotif);
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                        }
                    });

                }



            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }
    private void postToCustom(final String downloadUrl){
        final String title_val = txtTitle.getText().toString().trim();
        final String desc_val = txtDesc.getText().toString().trim();
        final String accessCode = txtAccessCode.getText().toString();
        final String year = txtyear.getText().toString().trim();
        final String section = txtsection.getText().toString().trim();
        final String type = txttype.getText().toString().trim();

        Query root = FirebaseDatabase.getInstance().getReference().child("Users").orderByChild("yeartype").equalTo(type);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String myuseridVal = (String) childSnapShot.getKey();
                    String yearlevel = (String) childSnapShot.child("yearlevel").getValue();
                    String yearsection = (String) childSnapShot.child("yearsection").getValue();
                    if(yearlevel.equals(year) && yearsection.equals(section)){
                        DatabaseReference inneroot = FirebaseDatabase.getInstance().getReference().child("MyParent").child(myuseridVal);
                        inneroot.addValueEventListener(new ValueEventListener() {
                            @Override
                            public void onDataChange(DataSnapshot dataSnapshot) {
                                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                                    String parentkey = (String) childSnapShot.getKey();
                                    DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Blog");
                                    String temp_key   = root.push().getKey();
                                    DatabaseReference message_root = root.child(parentkey).child(temp_key);
                                    Map<String,Object> map = new HashMap<String,Object>();
                                    map.put("title",title_val);
                                    map.put("desc",desc_val);
                                    map.put("image",downloadUrl);
                                    map.put("image1",myimage);
                                    map.put("uid",mCurrentUser.getUid());
                                    map.put("date_",toDay);
                                    map.put("time_",convertTimeFormat());
                                    map.put("dstarted",toDay);
                                    map.put("tstarted",convertTimeFormat());
                                    map.put("username",parentname);
                                    map.put("postto",accessCode);
                                    map.put("yearlevel",year);
                                    map.put("yeartype",type);
                                    map.put("yearsection",section);
                                    message_root.updateChildren(map);


                                    DatabaseReference rootNotif = FirebaseDatabase.getInstance().getReference().child("notifpost").child(parentkey);
                                    String temp_keyNotif  = rootNotif.push().getKey();
                                    DatabaseReference message_rootNotif = rootNotif.child(temp_keyNotif);
                                    Map<String,Object> mapNotif = new HashMap<String,Object>();
                                    mapNotif.put("notif", "1");
                                    message_rootNotif.updateChildren(mapNotif);
                                }
                            }

                            @Override
                            public void onCancelled(DatabaseError databaseError) {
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
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // todo: goto back activity from here
                Intent intent = new Intent(PostActivity1.this, PostActivity.class);
                startActivity(intent);
                finish();
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }

    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == GALLERY_REQUEST && resultCode ==RESULT_OK){
            mImageUri = data.getData();
            mSelectImage.setImageURI(mImageUri);
        }
    }

}
