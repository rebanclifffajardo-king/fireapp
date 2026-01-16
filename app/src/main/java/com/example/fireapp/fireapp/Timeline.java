package com.example.fireapp.fireapp;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.firebase.ui.database.FirebaseRecyclerAdapter;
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

public class Timeline extends AppCompatActivity {
    private String mPost_key = null;
    private String mPost_name = null;
    private String mPost_email,type;
    private String myPost_uid = null;
    private String myPost_name = null;
    private String[] currentUserIDVal;

    private RecyclerView mBlogList;
    private DatabaseReference mDatabase;
    private DatabaseReference mDatabaseUsers;
    private DatabaseReference mDatabaseLike;

    private FirebaseAuth.AuthStateListener mAuthListener;
    private boolean mProcessLike = false;

    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timeline);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);


        mPost_key = getIntent().getExtras().getString("acc_id");
        mPost_email = getIntent().getExtras().getString("email");
        type = getIntent().getExtras().getString("type");
        currentUserIDVal = getIntent().getStringArrayExtra("stringTeacher");


        myPost_uid= getIntent().getExtras().getString("mPost_uid");
        myPost_name = getIntent().getExtras().getString("mPost_name");

        setTitle(myPost_name);



        mDatabase = FirebaseDatabase.getInstance().getReference().child("Blog").child(myPost_uid);
        mDatabaseUsers = FirebaseDatabase.getInstance().getReference().child("Users");
        mDatabaseLike = FirebaseDatabase.getInstance().getReference().child("Likes");

        mBlogList = (RecyclerView) findViewById(R.id.log_list_);
        mBlogList.setHasFixedSize(true);
        mBlogList.setLayoutManager(new LinearLayoutManager(this));




        final FirebaseRecyclerAdapter<Blog,  BlogViewHolder> firebaseRecyclerAdapter= new FirebaseRecyclerAdapter<Blog, BlogViewHolder>(
                Blog.class,
                R.layout.blog_row,
                BlogViewHolder.class,
                mDatabase
        ) {
            @Override
            protected void populateViewHolder(BlogViewHolder viewHolder,  Blog model, int position) {

                final String post_key = getRef(position).getKey();

                viewHolder.setTitle(model.getTitle());
                viewHolder.setDesc(model.getDesc());
                viewHolder.setImage(getApplicationContext(), model.getImage());
                viewHolder.setUsername(model.getUsername());
                viewHolder.setDate(model.getdstarted()+" "+model.gettstarted());
                //   Toast.makeText(PostActivity.this,model.getDate() , Toast.LENGTH_SHORT).show();
                viewHolder.setLikeBtn(post_key);
                viewHolder.mView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        //Toast.makeText(PostActivity.this,post_key , Toast.LENGTH_SHORT).show();
                       // Intent singBlogIntent = new Intent(Timeline.this, BlogSingleActivity.class);
                    //    singBlogIntent.putExtra("blog_id",post_key);
                      //  singBlogIntent.putExtra("type","specific");
                      //  singBlogIntent.putExtra("myPost_uid",myPost_uid);

                       // startActivity(singBlogIntent);
                    }
                });
                viewHolder.mLikebtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        mProcessLike=true;

                        mDatabaseLike.addValueEventListener(new ValueEventListener() {
                            @Override
                            public void onDataChange(DataSnapshot dataSnapshot) {
                                if (mProcessLike) {
                                    if (dataSnapshot.child(post_key).hasChild(mAuth.getCurrentUser().getUid())) {
                                        mDatabaseLike.child(post_key).child(mAuth.getCurrentUser().getUid()).removeValue();
                                        mProcessLike = false;

                                    } else {
                                        mDatabaseLike.child(post_key).child(mAuth.getCurrentUser().getUid()).setValue("RandomValue");
                                        mProcessLike = false;
                                    }
                                }
                            }

                            @Override
                            public void onCancelled(DatabaseError databaseError) {

                            }
                        });

                    }
                });
            }


        };
        mBlogList.setAdapter(firebaseRecyclerAdapter);


    }



    public static class BlogViewHolder extends RecyclerView.ViewHolder {

        View mView;
        Button mLikebtn;

        DatabaseReference mDatabaseLike;
        FirebaseAuth mAuth;

        public BlogViewHolder(View itemView) {
            super(itemView);
            mView = itemView;
            mLikebtn = (Button) mView.findViewById(R.id.buttonLike);
            mDatabaseLike = FirebaseDatabase.getInstance().getReference().child("Likes");
            mAuth=FirebaseAuth.getInstance();
            mDatabaseLike.keepSynced(true);

        }
        public void setLikeBtn(final String post_key){
            mDatabaseLike.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    if(dataSnapshot.child(post_key).hasChild(mAuth.getCurrentUser().getUid())){
                        //  mLikebtn.setBackgroundResource(R.mipmap.like_black);
                        mLikebtn.setTextColor(Color.parseColor("#5890ff"));
                        mLikebtn.setCompoundDrawablesWithIntrinsicBounds( R.mipmap.like_black, 0, 0, 0);
                    }else{
                        mLikebtn.setTextColor(Color.parseColor("#c2c2c2"));
                        mLikebtn.setCompoundDrawablesWithIntrinsicBounds( R.mipmap.like_gray, 0, 0, 0);

                    }
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });
        }
        public void setDate(String date_){
            TextView post_date = (TextView) mView.findViewById(R.id.post_date);
            post_date.setText(date_);
        }
        public void setTitle(String title){
            TextView post_title = (TextView) mView.findViewById(R.id.post_title);
            post_title.setText(title);
        }
        public void setDesc(String desc){
            TextView post_desc = (TextView) mView.findViewById(R.id.post_text);
            post_desc.setText(desc);
        }
        public void setUsername(String username){
            TextView post_username = (TextView) mView.findViewById(R.id.post_username);
            post_username.setText(username);
        }
        public void setImage(final Context ctx, final String image){
            final ImageView post_image = (ImageView) mView.findViewById(R.id.post_image);
            // Picasso.with(ctx).load(image).into(post_image);
            Picasso.with(ctx).load(image).networkPolicy(NetworkPolicy.OFFLINE).into(post_image, new Callback() {
                @Override
                public void onSuccess() {

                }

                @Override
                public void onError() {
                    Picasso.with(ctx).load(image).into(post_image);
                }
            });

        }
    }






















    @Override
    public void onBackPressed() {
        Intent intent = new Intent(Timeline.this, UserProfileActivityTeacher.class);
        intent.putExtra("acc_id", mPost_key);
        intent.putExtra("email", mPost_email);
        intent.putExtra("type", type);
        intent.putExtra("stringTeacher", currentUserIDVal);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:

                    Intent intent = new Intent(Timeline.this, UserProfileActivityTeacher.class);
                    intent.putExtra("acc_id", mPost_key);
                    intent.putExtra("email", mPost_email);
                    intent.putExtra("type", type);
                    intent.putExtra("stringTeacher", currentUserIDVal);
                     startActivity(intent);
                    finish();
                    return true;

            default:
                return super.onOptionsItemSelected(item);
        }

    }
}
