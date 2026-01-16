package com.example.fireapp.fireapp;

import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

public class BlogSingleActivity extends AppCompatActivity {
    private String mPost_key = null;
    private String type = null;
    private DatabaseReference mDatabase;
    private ImageView mBlogSingleImage,imageViewUserPic;
    private TextView mBlogSingleTitle;
    private  TextView mBlogSingleDesc;
    private TextView post_usernameSingle,postViewTime;
    private Button mSingleRemovebtn;


    private FirebaseAuth mAuth;

    private String mPost_key1 = null;
    private String mPost_name = null;
    private String mPost_email;
    private String myPost_uid = null;
    private String myPost_name = null;
    private String[] currentUserIDVal;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blog_single);

        mAuth = FirebaseAuth.getInstance();

        mPost_key = getIntent().getExtras().getString("blog_id");
        type = getIntent().getExtras().getString("type");





        mBlogSingleImage = (ImageView) findViewById(R.id.imgSinglePic);
        mBlogSingleTitle = (TextView) findViewById(R.id.post_titleSingle);
        mBlogSingleDesc = (TextView) findViewById(R.id.post_textSingle);
        mSingleRemovebtn = (Button) findViewById(R.id.singleRemovebtn);
        post_usernameSingle = (TextView) findViewById(R.id.post_usernameSingle);
        postViewTime = (TextView) findViewById(R.id.postViewTime);
        imageViewUserPic = (ImageView) findViewById(R.id.imageViewUserPic);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Announcement");
       // Toast.makeText(BlogSingleActivity.this,type+ " blog_id"+mPost_key,Toast.LENGTH_SHORT).show();
        if(type.equals("general")){
            mDatabase= FirebaseDatabase.getInstance().getReference().child("Blog").child(mAuth.getCurrentUser().getUid()).child(mPost_key);

        }else{
            String myPost_uid  = getIntent().getExtras().getString("myPost_uid");
         //   Toast.makeText(BlogSingleActivity.this, " myPost_uid "+myPost_uid,Toast.LENGTH_SHORT).show();
            mDatabase= FirebaseDatabase.getInstance().getReference().child("Blog").child(myPost_uid).child(mPost_key);

        }

        mDatabase.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
            String post_title =(String) dataSnapshot.child("title").getValue();
            String post_desc =(String) dataSnapshot.child("desc").getValue();
            String post_image =(String) dataSnapshot.child("image").getValue();
            String post_image1 =(String) dataSnapshot.child("image1").getValue();
            String post_uid =(String) dataSnapshot.child("uid").getValue();
            String post_date=(String) dataSnapshot.child("date_").getValue();
            String post_time=(String) dataSnapshot.child("time_").getValue();
            String post_username=(String) dataSnapshot.child("username").getValue();
            mBlogSingleTitle.setText(post_title);
            mBlogSingleDesc.setText(post_desc);
            postViewTime.setText(post_date+" "+post_time);
            post_usernameSingle.setText(post_username);


          Picasso.with(BlogSingleActivity.this).load(post_image).into(mBlogSingleImage);
          Picasso.with(BlogSingleActivity.this).load(post_image1).into(imageViewUserPic);
            if(mAuth.getCurrentUser().getUid().equals(post_uid)){
              //  mSingleRemovebtn.setVisibility(View.VISIBLE);
            }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });

        mSingleRemovebtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mDatabase.child(mPost_key).removeValue();

                Intent mainIntent  = new Intent(BlogSingleActivity.this, PostActivity.class);
                 startActivity(mainIntent);
            }
        });
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // todo: goto back activity from here
                Intent intent= new Intent(BlogSingleActivity.this, PostActivity.class);
                startActivity(intent);
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }

    }
}
