package com.example.fireapp.fireapp;

import android.content.Context;
import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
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
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class SchedHistoryLogActivity extends AppCompatActivity {
    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();
    private FirebaseAuth.AuthStateListener mAuthListener;
    private DatabaseReference root;
    DatabaseReference rootnotif;
    private String[] chatmembersVal;
    private String temp_key,temp_key1;
    private int membersize=0;
    private String  chatname,accesscode,keyid,section,course,teacher,userid,username,type,parent;


    private String  mPost_key;

    private RecyclerView mBlogList;
    private ArrayAdapter<String> arrayAdapter;
    private ArrayList<String> list_of_rooms= new ArrayList<>();
    PeopleAdapter mAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sched_history_log);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("History Log");

        mPost_key = getIntent().getExtras().getString("mPost_key");


        parent = currentid;



        mBlogList = (RecyclerView) findViewById(R.id.listNotif);
        mBlogList.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        mBlogList.setLayoutManager(linearLayoutManager);

        //getMembers();
        rootnotif = FirebaseDatabase.getInstance().getReference().child("schedhistory").child(parent);
        getData();



    }
    private void getData(){
        final List<PeopleObject> trackList = new ArrayList<PeopleObject>();
        rootnotif = FirebaseDatabase.getInstance().getReference().child("schedhistory").child(parent);
        rootnotif.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                    trackList.clear();
                    mAdapter = new PeopleAdapter(SchedHistoryLogActivity.this, trackList);
                    mBlogList.setAdapter(mAdapter);
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String content = (String) childSnapShot.child("content").getValue();
                    String date = (String) childSnapShot.child("date").getValue();
                    String time1 = (String) childSnapShot.child("time").getValue();
                    String key = (String) childSnapShot.getKey();
                    String image = "";
                   // Toast.makeText(SchedHistoryLogActivity.this,key+" "+date+ " "+time1 , Toast.LENGTH_SHORT).show();
                    trackList.add(new PeopleObject(image,content,date,time1,key));

                }
                mAdapter = new PeopleAdapter(SchedHistoryLogActivity.this, trackList);
                mBlogList.setAdapter(mAdapter);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }


  //  public List<PeopleObject> getTestData() {

      //  trackList.add(new PeopleObject("1", "1","1","1","1","1","1"));
       // trackList.add(new PeopleObject("1", "1","1","1","1","1","1"));
        //trackList.add(new PeopleObject("1", "1","1","1","1","1","1"));

       // return trackList;
  //  }
    public class PeopleAdapter extends RecyclerView.Adapter<PeopleViewHolder>{

        private Context context;
        private List<PeopleObject> peopleList;

        public PeopleAdapter(Context context, List<PeopleObject> peopleList) {
            this.context = context;
            this.peopleList = peopleList;
        }

        @Override
        public PeopleViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.list_custom_notif, parent, false);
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


             String image = peopleObject.getImg();
             String content = peopleObject.getContent();
             String date = peopleObject.getDate();
             String time = peopleObject.getTime();
             String key = peopleObject.getKey();

            holder.txtcontent.setText(content);
            holder.txttime.setText(date+" at "+ time);

            /*
            Picasso.with(SchedHistoryLogActivity.this).load(image).networkPolicy(NetworkPolicy.OFFLINE).into(holder.imgP, new Callback() {
                @Override
                public void onSuccess() {

                }

                @Override
                public void onError() {
                    Picasso.with(SchedHistoryLogActivity.this).load(image).into(holder.imgP);
                }
            });

            */
            holder.btnDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(final View v) {

                }
            });

            //reserve for image

        }

        @Override
        public int getItemCount() {
            return peopleList.size();
        }
    }

    public class PeopleViewHolder extends RecyclerView.ViewHolder{

        public CircleImageView imgP;
        public TextView txtcontent,txttime;
        public ImageButton btnDelete;

        public PeopleViewHolder(View itemView) {
            super(itemView);

            imgP = (CircleImageView)itemView.findViewById(R.id.circleImgP);
            txtcontent = (TextView)itemView.findViewById(R.id.txtcontent);
            txttime = (TextView)itemView.findViewById(R.id.txttime);
            btnDelete = (ImageButton)itemView.findViewById(R.id.btnDelete);

        }
    }
    public class PeopleObject {

        private String img;
        private String key;
        private String content, date, time;


        public PeopleObject(String img,  String content, String date, String time, String key) {

            this.img = img;

            this.key = key;
            this.content = content;
            this.date = date;
            this.time = time;
        }

        public String getImg() {
            return img;
        }
        public String getContent() {
            return content;
        }
        public String getDate() {
            return date;
        }
        public String getTime() {
            return time;
        }
        public String getKey() {
            return key;
        }
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(SchedHistoryLogActivity.this, MapsActivitySched1.class);
        intent.putExtra("mPost_key", mPost_key);
        startActivity(intent);
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // todo: goto back activity from here
                Intent intent = new Intent(SchedHistoryLogActivity.this, MapsActivitySched1.class);
                intent.putExtra("mPost_key", mPost_key);
                startActivity(intent);
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }

    }
}
