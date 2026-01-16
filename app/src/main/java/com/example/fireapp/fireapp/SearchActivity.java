package com.example.fireapp.fireapp;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Layout;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import de.hdodenhof.circleimageview.CircleImageView;

public class SearchActivity extends AppCompatActivity {
    private FirebaseAuth mAuth= FirebaseAuth.getInstance();

   private String currentid =  mAuth.getCurrentUser().getUid();
  //  private String currentid = "a9DJml6CyBgr8OBv9vTAvOKDjm73";

    DatabaseReference rootmembers;

    private ProgressBar progressBar2;


    private RecyclerView mBlogList;
    private ArrayAdapter<String> arrayAdapter;
    private ArrayList<String> list_of_rooms= new ArrayList<>();
    PeopleAdapter mAdapter;


    private  String currentuser,currentuserID,mytype;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Chat");

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        progressBar2 = (ProgressBar)findViewById(R.id.progressBar2);

        currentuserID=currentid;
        mBlogList = (RecyclerView) findViewById(R.id.listMembers);
        mBlogList.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        mBlogList.setLayoutManager(linearLayoutManager);
        gethisname();

       getData();

        //   mBlogList.setAdapter(firebaseRecyclerAdapter);
      //  currentuser = name;

    }

    private void gethisname(){
        DatabaseReference rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                   currentuser = (String) dataSnapshot.child("name").getValue();
                    mytype = (String) dataSnapshot.child("type").getValue();





                }



            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void  getData(){
        final List<PeopleObject> trackList = new ArrayList<PeopleObject>();


        rootmembers= FirebaseDatabase.getInstance().getReference().child("MyChat").child(currentid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String name = (String) childSnapShot.child("name").getValue();
                    String email = (String) childSnapShot.child("email").getValue();
                    String image = email;
                    String userid =  (String) childSnapShot.child("username").getValue();
                    String key = (String) childSnapShot.getKey();



                    trackList.add(new PeopleObject(image, name,key,userid));

                }
                mAdapter = new PeopleAdapter(SearchActivity.this, trackList);
                mBlogList.setAdapter(mAdapter);
                progressBar2.setVisibility(View.INVISIBLE);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });


    }



    public class PeopleAdapter extends RecyclerView.Adapter<PeopleViewHolder>{

        private Context context;
        private List<PeopleObject> peopleList;

        public PeopleAdapter(Context context, List<PeopleObject> peopleList) {
            this.context = context;
            this.peopleList = peopleList;
        }

        @Override
        public PeopleViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.list_custom_members4, parent, false);
            return new PeopleViewHolder(view);
        }
        public void remove(PeopleObject item) {
            int position = peopleList.indexOf(item);
            peopleList.remove(position);
            notifyItemRemoved(position);
        }

        @Override
        public void onBindViewHolder(final PeopleViewHolder holder, int position) {
            final PeopleObject peopleObject = peopleList.get(position);
            holder.txtNameP.setText(peopleObject.getName());
            final String name = peopleObject.getName();
            final String image = peopleObject.getImg();
            final String userid = peopleObject.getUserid();
            final String key = peopleObject.getKey();

            Picasso.with(SearchActivity.this).load(image).networkPolicy(NetworkPolicy.OFFLINE).into(holder.imgP, new Callback() {
                @Override
                public void onSuccess() {

                }

                @Override
                public void onError() {
                    Picasso.with(SearchActivity.this).load(image).into(holder.imgP);
                }
            });

            DatabaseReference rootnotif = FirebaseDatabase.getInstance().getReference().child("notifchat").child(currentid).child(key);
            rootnotif.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    int count_=0;
                    if(dataSnapshot.exists()){
                        count_=0;
                        int count = (int) dataSnapshot.getChildrenCount();
                        count_=count;

                        String counter="";
                        if(count_==0){
                            counter="";
                            holder.textViewNotif.setVisibility(View.INVISIBLE);
                        }else{
                            counter = ""+count_;
                            holder.textViewNotif.setText(counter);
                            holder.textViewNotif.setVisibility(View.VISIBLE);
                        }

                    }else{
                        holder.textViewNotif.setVisibility(View.INVISIBLE);
                    }

                }
                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });
            DatabaseReference rootOnline = FirebaseDatabase.getInstance().getReference().child("online").child(key);
            rootOnline.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {

                    if(dataSnapshot.exists()){
                        String status = (String) dataSnapshot.child("status").getValue();
                            if(status.equals("online")){
                                holder.layoutStatus.setVisibility(View.VISIBLE);
                                holder.txtOnline.setText("Active Now");
                                holder.imageViewOnline.setImageResource(R.drawable.ic_online);
                                holder.txtOnline.setTextColor(Color.parseColor("#0cb653"));
                            }else {
                                holder.layoutStatus.setVisibility(View.VISIBLE);
                                holder.txtOnline.setText(status);
                                holder.imageViewOnline.setImageResource(R.drawable.ic_offline);
                                holder.txtOnline.setTextColor(Color.parseColor("#FF4081"));
                            }

                    }else{
                        holder.layoutStatus.setVisibility(View.GONE);
                    }

                }
                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });


            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    DatabaseReference rnotif1 = FirebaseDatabase.getInstance().getReference().child("notifchat").child(currentid).child(userid);
                    rnotif1.removeValue();

                    Intent intent = new Intent(SearchActivity.this, ChatActivity.class);
                    intent.putExtra("acc_id",userid);
                    intent.putExtra("name",name);
                    intent.putExtra("email",image);
                    intent.putExtra("currentuser",currentuser);
                    intent.putExtra("currentuserID",currentuserID);
                    startActivity(intent);


                }
            });




        }

        @Override
        public int getItemCount() {
            return peopleList.size();
        }
    }

    public class PeopleViewHolder extends RecyclerView.ViewHolder{

        public CircleImageView imgP;
        public TextView txtNameP,textViewNotif,txtOnline;
        public LinearLayout layoutStatus;
        public ImageView imageViewOnline;

        public PeopleViewHolder(View itemView) {
            super(itemView);

            imageViewOnline = (ImageView)itemView.findViewById(R.id.imageViewOnline);
            imgP = (CircleImageView)itemView.findViewById(R.id.circleImgP);
            txtNameP = (TextView)itemView.findViewById(R.id.txtNameP);
            textViewNotif= (TextView)itemView.findViewById(R.id.textViewNotif);
            txtOnline= (TextView)itemView.findViewById(R.id.txtOnline);
            layoutStatus= (LinearLayout)itemView.findViewById(R.id.layoutStatus);

        }
    }
    public class PeopleObject {

        private String img;
        private String name;
        private String key;
        private String userid;

        public PeopleObject(String img, String name,  String key, String userid) {
            this.img = img;
            this.name = name;
            this.key = key;
            this.userid = userid;
        }

        public String getImg() {
            return img;
        }
        public String getName() {
            return name;
        }
        public String getUserid() {
            return userid;
        }
        public String getKey() {
            return key;
        }
    }



    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // todo: goto back activity from here
                Intent intent = new Intent(SearchActivity.this, NagivationActivity.class);
                startActivity(intent);
                finish();
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }

    }
}
