package com.example.fireapp.fireapp;

import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.CardView;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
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

public class UserProfileActivityTeacher extends AppCompatActivity {
    private ImageView imageViewUserProfileT;
    private TextView txtAccNameT,txtAccSchoolT;
    private Button btnViewT,btnAddTeacherT;
    private CardView cardViewUserT;
    private DatabaseReference mDatabaseUsers;
    private FirebaseAuth mAuth;
    private FirebaseAuth.AuthStateListener mAuthListener;
    private DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Users");
    private String mPost_key = null;
    private String mPost_email = null;
    private DatabaseReference mDatabaseFriends;
    private FirebaseUser mCurrentUser;
    private String nameVal,addressVal,schoolVal,imageVal,type;
    private String mynameVal,myusernameVal,myemailVal,myimageVal;
    private String[] currentUserIDVal;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile_teacher);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Search Account");
        mPost_key = getIntent().getExtras().getString("acc_id");
        mPost_email = getIntent().getExtras().getString("email");
        type = getIntent().getExtras().getString("type");
        currentUserIDVal = getIntent().getStringArrayExtra("stringTeacher");

        mAuth= FirebaseAuth.getInstance();
        mCurrentUser= mAuth.getCurrentUser();

        txtAccNameT=(TextView) findViewById(R.id.txtAccNameT);

        txtAccSchoolT=(TextView) findViewById(R.id.txtAccSchoolT);

        btnViewT=(Button) findViewById(R.id.btnViewT);
        btnAddTeacherT=(Button) findViewById(R.id.btnAddTeacherT);
        cardViewUserT=(CardView) findViewById(R.id.cardViewUserT);
        imageViewUserProfileT=(ImageView) findViewById(R.id.imageViewUserProfileT);
        if(type.equals("old")){
            btnAddTeacherT.setVisibility(View.INVISIBLE);

        }if(type.equals("new")){
            cardViewUserT.setVisibility(View.INVISIBLE);
        }

        mAuth = FirebaseAuth.getInstance();
        mAuthListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {

                if(firebaseAuth.getCurrentUser()==null){
                    Intent intent  = new Intent(UserProfileActivityTeacher.this, LoginForm.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);

                }


            }   };
        final String currentid =  mPost_key;
        mDatabaseUsers = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);


        getMyInfo();



        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                nameVal = (String) dataSnapshot.child("name").getValue();

                schoolVal = (String) dataSnapshot.child("school").getValue();
                imageVal = (String) dataSnapshot.child("image").getValue();
                txtAccNameT.setText(nameVal);

                txtAccSchoolT.setText(schoolVal);
                Picasso.with(UserProfileActivityTeacher.this).load(imageVal).networkPolicy(NetworkPolicy.OFFLINE).into(imageViewUserProfileT, new Callback() {
                    @Override
                    public void onSuccess() {

                    }

                    @Override
                    public void onError() {
                        Picasso.with(UserProfileActivityTeacher.this).load(imageVal).into(imageViewUserProfileT);
                    }
                });

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
        btnAddTeacherT.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addAsTeacher();
            }
        });



        btnViewT.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(UserProfileActivityTeacher.this, Timeline.class);
                intent.putExtra("mPost_uid", mPost_key);
                intent.putExtra("mPost_name", nameVal);
                //for back purposes
                intent.putExtra("acc_id", mPost_key);
                intent.putExtra("email", mPost_email);
                intent.putExtra("type", type);
                intent.putExtra("stringTeacher", currentUserIDVal);

                startActivity(intent);



            }
        });






    }
    private void getMyInfo() {

         DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Users").child(mCurrentUser.getUid());
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                mynameVal = (String) dataSnapshot.child("name").getValue();
                myemailVal = (String) dataSnapshot.child("email").getValue();
                myimageVal = (String) dataSnapshot.child("image").getValue();


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }
    private void addToChat(){
        DatabaseReference root1_ = FirebaseDatabase.getInstance().getReference().child("MyChat").child(mCurrentUser.getUid());
        DatabaseReference message_root_ = root1_.child(mPost_key);
        Map<String,Object> map2_ = new HashMap<String,Object>();
        map2_.put("username",mPost_key);
        map2_.put("email",mPost_email);
        map2_.put("name",nameVal);
        map2_.put("image",imageVal);
        message_root_.updateChildren(map2_);


        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("MyChat").child(mPost_key);
        DatabaseReference message_root = root.child(mCurrentUser.getUid());
        Map<String,Object> map= new HashMap<String,Object>();
        map.put("username",mCurrentUser.getUid());
        map.put("email",myemailVal);
        map.put("name",mynameVal);
        map.put("image",myimageVal);
        message_root.updateChildren(map);


    }

    private void addAsTeacher() {
        btnAddTeacherT.setVisibility(View.INVISIBLE);

        DatabaseReference root1 = FirebaseDatabase.getInstance().getReference().child("Teacher").child(mCurrentUser.getUid());
        Map<String,Object> map = new HashMap<String,Object>();
        String temp_key  = root1.push().getKey();
        root1.updateChildren(map);
        DatabaseReference message_root = root1.child(mPost_key);
        Map<String,Object> map2 = new HashMap<String,Object>();
        map2.put("username",mPost_key);
        map2.put("email",mPost_email);
        map2.put("name",nameVal);
        map2.put("image",imageVal);

        message_root.updateChildren(map2);

        DatabaseReference root1_ = FirebaseDatabase.getInstance().getReference().child("Teacher").child(mPost_key);
        Map<String,Object> map_ = new HashMap<String,Object>();
        String temp_key_  = root1_.push().getKey();
        root1_.updateChildren(map_);
        DatabaseReference message_root_ = root1_.child(mCurrentUser.getUid());
        Map<String,Object> map2_ = new HashMap<String,Object>();
        map2_.put("username",mCurrentUser.getUid());
       map2_.put("email",myemailVal);
       map2_.put("name",mynameVal);
        map2_.put("image",myimageVal);
        message_root_.updateChildren(map2_);

        addToChat();
    }

    @Override
    public void onBackPressed() {
        if(type.equals("old")){
            Intent intent = new Intent(UserProfileActivityTeacher.this, MyTeacherActivity.class);
            intent.putExtra("stringTeacher", currentUserIDVal);
            startActivity(intent);

        }else{
            Intent intent = new Intent(UserProfileActivityTeacher.this, MyTeacherActivity.class);
            intent.putExtra("stringTeacher", currentUserIDVal);
            startActivity(intent);


        }

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // todo: goto back activity from here

                if(type.equals("old")){
                    Intent intent = new Intent(UserProfileActivityTeacher.this, MyTeacherActivity.class);
                    intent.putExtra("stringTeacher", currentUserIDVal);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                    return true;
                }else{
                    Intent intent = new Intent(UserProfileActivityTeacher.this, MyTeacherActivity.class);
                    intent.putExtra("stringTeacher", currentUserIDVal);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                    return true;
                }




            default:
                return super.onOptionsItemSelected(item);
        }

    }
}
