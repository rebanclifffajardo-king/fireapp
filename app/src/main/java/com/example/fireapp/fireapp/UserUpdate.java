package com.example.fireapp.fireapp;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.SearchView;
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

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import de.hdodenhof.circleimageview.CircleImageView;

public class UserUpdate extends AppCompatActivity {
    private SharedPreferences sharedPreferences;
    private String[] uIdVals,nameVal,emailVal;

    private  String name,currentuser,currentuserID;
    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();
    private DatabaseReference rootnotif;
    private String[] stringNotif,trackDate,trackStatus,trackTime,trackUser,trackcontent,trackcontent1;
    private String countString,parentname,parent;

    private ProgressBar progressBar2;
    private RecyclerView mBlogList;
    private ArrayAdapter<String> arrayAdapter;
    private ArrayList<String> list_of_rooms= new ArrayList<>();
    PeopleAdapter mAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_update);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Location  Notification");
     //   parent = "a9DJml6CyBgr8OBv9vTAvOKDjm73";
        parent =  currentid;
        mBlogList = (RecyclerView) findViewById(R.id.listNotif);
        mBlogList.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        mBlogList.setLayoutManager(linearLayoutManager);

        progressBar2 = (ProgressBar)findViewById(R.id.progressBar2);
        DatabaseReference rnotif = FirebaseDatabase.getInstance().getReference().child("notif").child(currentid);
        rnotif.removeValue();

        //getMembers();
        rootnotif = FirebaseDatabase.getInstance().getReference().child("SuccessDestination").child(parent);
        getData();


}


    private void getData(){
        final List<PeopleObject> trackList = new ArrayList<PeopleObject>();
        rootnotif = FirebaseDatabase.getInstance().getReference().child("SuccessDestination").child(parent);
        rootnotif.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                trackList.clear();
                mAdapter = new PeopleAdapter(UserUpdate.this, trackList);
                mBlogList.setAdapter(mAdapter);
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String content = (String) childSnapShot.child("content").getValue();
                    String content1 = (String) childSnapShot.child("content1").getValue();
                    String date = (String) childSnapShot.child("date").getValue();
                    String time1 = (String) childSnapShot.child("time1").getValue();
                    String name = (String) childSnapShot.child("name").getValue();
                    String key = (String) childSnapShot.getKey();
                    String userid = (String) childSnapShot.child("username").getValue();
                    String image =  (String) childSnapShot.child("image").getValue();
                    // Toast.makeText(SchedHistoryLogActivity.this,key+" "+date+ " "+time1 , Toast.LENGTH_SHORT).show();
                    trackList.add(new PeopleObject(image, name,content,content1,date,time1,key,userid));

                }

                mAdapter = new PeopleAdapter(UserUpdate.this, trackList);
                mBlogList.setAdapter(mAdapter);
                progressBar2.setVisibility(View.INVISIBLE);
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

            String name = peopleObject.getName();
            final String image = peopleObject.getImg();
            String content = peopleObject.getContent();
            String content1 = peopleObject.getContent1();
            final String date = peopleObject.getDate();
            String time = peopleObject.getTime();
            String key = peopleObject.getKey();
           final String userid = peopleObject.getUserID();
            Picasso.with(UserUpdate.this).load(image).networkPolicy(NetworkPolicy.OFFLINE).into(holder.imgP, new Callback() {
                @Override
                public void onSuccess() {

                }

                @Override
                public void onError() {
                    Picasso.with(UserUpdate.this).load(image).into(holder.imgP);
                }
            });

            holder.txtcontent.setText(content1);
            holder.txttime.setText(date+" at "+ time);
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int choice) {
                            switch (choice) {
                                case DialogInterface.BUTTON_POSITIVE:
                                    Intent intent = new Intent(UserUpdate.this, UserLocationHistoryMapActivity.class);
                                    intent.putExtra("mPost_key",userid);
                                    intent.putExtra("mPost_date",date);
                                    startActivity(intent);
                                    break;
                                case DialogInterface.BUTTON_NEGATIVE:

                                    break;
                            }
                        }
                    };
                    AlertDialog.Builder builder = new AlertDialog.Builder(UserUpdate.this);
                    builder.setMessage(" Do you want to view map track history?")
                            .setPositiveButton("Yes", dialogClickListener)
                            .setNegativeButton("No", dialogClickListener).show();
                }
            });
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
        private String name;
        private String key;
        private String content, content1, date, time,userid;


        public PeopleObject(String img, String name,  String content, String content1, String date, String time, String key, String userid) {

            this.img = img;
            this.name = name;
            this.key = key;
            this.content = content;
            this.content1 = content1;
            this.date = date;
            this.time = time;
            this.userid = userid;
        }

        public String getImg() {
            return img;
        }
        public String getName() {
            return name;
        }
        public String getContent() {
            return content;
        }
        public String getContent1() {
            return content1;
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
        public String getUserID() {
            return userid;
        }

    }












    public String formatTime(String time){
        SimpleDateFormat dateFormatter = new SimpleDateFormat("HH:mm");
        Date date = null;
        try {
            date = dateFormatter.parse(time);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        SimpleDateFormat timeFormatter = new SimpleDateFormat("h:mm a");
        String displayValue = timeFormatter.format(date);
        return  displayValue;
    }

    public String formatDate(String date_) {

        DateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
        DateFormat outputFormat = new SimpleDateFormat("MMMM dd, yyyy");
        String inputDateStr=date_;
        Date date = null;
        try {
            date = inputFormat.parse(inputDateStr);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        String outputDateStr = outputFormat.format(date);




        return outputDateStr;
    }
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(UserUpdate.this, NagivationActivity.class);

        startActivity(intent);


    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent intent = new Intent(UserUpdate.this, NagivationActivity.class);
                  intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }
    }

}