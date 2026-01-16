package com.example.fireapp.fireapp;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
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
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import de.hdodenhof.circleimageview.CircleImageView;

public class StudentTrackSched extends AppCompatActivity {
    private int hour,minute;
    private int year;
    private int month;
    private int day;
    private String[] currentUserIDVal,curdateVal,timeVal,ukeyVal;

    private ListView listView;

    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
   private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();


    private DatabaseReference rootnotif;
    private String  mPost_key,toDay,mPost_email,type;

    private ProgressBar progressBar2;
    private RecyclerView mBlogList;
    PeopleAdapter mAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_track_sched);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Map Schedule");

        mPost_key = getIntent().getExtras().getString("acc_id");
        mPost_email = getIntent().getExtras().getString("email");
        type = getIntent().getExtras().getString("type");


       // mPost_key = "fPohk7gjZqXJprz2cZiyEJ2ckps2";
      //  currentid =  "a9DJml6CyBgr8OBv9vTAvOKDjm73";


        setCurrentDateOnView();
        toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();

        mBlogList = (RecyclerView) findViewById(R.id.listNotif);
        mBlogList.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        mBlogList.setLayoutManager(linearLayoutManager);

        progressBar2 = (ProgressBar)findViewById(R.id.progressBar2);

          getData();






    }
    private String checkCustomDay(boolean mon,boolean tue,boolean wed,boolean thu,boolean fri,boolean satr,boolean sun){
        String monS="",tueS="",wedS="",thuS="",friS="",satS="",sunS="";
       String daySet="";
        if(mon) monS="Mon";
        if(tue) tueS="Tue";
        if(wed) wedS="Wed";
        if(thu) thuS="Thu";
        if(fri) friS="Fri";
        if(satr) satS="Sat";
        if(sun) sunS="Sun";
       daySet =monS+""+tueS+""+wedS+""+thuS+""+friS+""+satS+""+sunS;
       return daySet;
    }
    private void getData(){
        final List<PeopleObject> trackList = new ArrayList<PeopleObject>();


        rootnotif = FirebaseDatabase.getInstance().getReference().child("mapMonitor").child(currentid).child(mPost_key);
        rootnotif.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){

                    boolean  mon = (boolean) dataSnapshot.child("mon").getValue();
                    boolean  tue = (boolean) dataSnapshot.child("tue").getValue();
                    boolean wed = (boolean) dataSnapshot.child("wed").getValue();
                    boolean thu = (boolean) dataSnapshot.child("thu").getValue();
                    boolean  fri = (boolean) dataSnapshot.child("fri").getValue();
                    boolean satr = (boolean) dataSnapshot.child("sat").getValue();
                    boolean sun = (boolean) dataSnapshot.child("sun").getValue();
                    String repeat= checkCustomDay( mon, tue, wed, thu, fri, satr, sun);

                //    Toast.makeText(StudentTrackSched.this,repeat, Toast.LENGTH_SHORT).show();

                    String timeSet = (String) dataSnapshot.child("timeSet").getValue();
                    String timeHome1= (String) dataSnapshot.child("timeHome1").getValue();
                    String timeHome2= (String) dataSnapshot.child("timeHome2").getValue();
                    String date= (String) dataSnapshot.child("date").getValue();
                    String img = (String) dataSnapshot.child("image").getValue();
                    String content = "Time Started: "+timeSet;
                    String content1 = "Time to reach Home: ("+timeHome1+" to "+timeHome2+" )";
                    String time = "Repeat Schedule: ["+repeat+" ]";

                    String key ="";
                    String userid ="";
                    String name ="";

                    trackList.add(new PeopleObject(img,name,content,content1,date,time,key,userid));

                }


                mAdapter = new PeopleAdapter(StudentTrackSched.this, trackList);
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
            View view = LayoutInflater.from(context).inflate(R.layout.list_custom_notif1, parent, false);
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
            final String time = peopleObject.getTime();
            String key = peopleObject.getKey();
            final String userid = peopleObject.getUserID();
            Picasso.with(StudentTrackSched.this).load(image).networkPolicy(NetworkPolicy.OFFLINE).into(holder.imgP, new Callback() {
                @Override
                public void onSuccess() {

                }

                @Override
                public void onError() {
                    Picasso.with(StudentTrackSched.this).load(image).into(holder.imgP);
                }
            });

            holder.txtcontent.setText(content);
            holder.txtcontent1.setText(content1);
            holder.txttime.setText(time);
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int choice) {
                            switch (choice) {
                                case DialogInterface.BUTTON_POSITIVE:
                                    Intent intent = new Intent(StudentTrackSched.this, MapsActivitySched1.class);
                                    intent.putExtra("mPost_key", mPost_key);
                                    intent.putExtra("email", mPost_email);
                                    intent.putExtra("type", type);
                                    startActivity(intent);

                                    break;
                                case DialogInterface.BUTTON_NEGATIVE:

                                    break;
                            }
                        }
                    };
                    AlertDialog.Builder builder = new AlertDialog.Builder(StudentTrackSched.this);
                    builder.setMessage(" Do you want to change schedule ?")
                            .setPositiveButton("Yes", dialogClickListener)
                            .setNegativeButton("No", dialogClickListener).show();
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
        public TextView txtcontent,txttime,txtcontent1;
        public ImageButton btnDelete;

        public PeopleViewHolder(View itemView) {
            super(itemView);

            imgP = (CircleImageView)itemView.findViewById(R.id.circleImgP);
            txtcontent = (TextView)itemView.findViewById(R.id.txtcontent);
            txttime = (TextView)itemView.findViewById(R.id.txttime);
            txtcontent1= (TextView)itemView.findViewById(R.id.txtcontent1);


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








    public void setCurrentDateOnView() {

        final Calendar c = Calendar.getInstance();
        year = c.get(Calendar.YEAR);
        month = c.get(Calendar.MONTH);
        day = c.get(Calendar.DAY_OF_MONTH);




    }
    private static String pad(int c) {
        if (c >= 10)
            return String.valueOf(c);
        else
            return "0" + String.valueOf(c);
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(StudentTrackSched.this, UserProfileActivity.class);
        intent.putExtra("acc_id", mPost_key);
        intent.putExtra("email", mPost_email);
        intent.putExtra("type", type);
        startActivity(intent);


    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent intent = new Intent(StudentTrackSched.this, UserProfileActivity.class);
                intent.putExtra("acc_id", mPost_key);
                intent.putExtra("email", mPost_email);
                intent.putExtra("type", type);
                startActivity(intent);
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }

    }

}
