package com.example.fireapp.fireapp;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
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
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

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

public class ParentGroupChatMain extends AppCompatActivity {
    private String[] chatnameVals,accesscodeVal,keyid,courseVal,sectionVal,teacherVal;
    private ListView listView;
    private String  chatname,accesscode,accountname,accountimage;
    private  String name,currentuser,currentuserID;
    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();
    private DatabaseReference root;


    private ProgressBar progressBar2;
    private RecyclerView mBlogList;
    private ArrayAdapter<String> arrayAdapter;
    private ArrayList<String> list_of_rooms= new ArrayList<>();
    PeopleAdapter mAdapter;
    // Query query = root.orderByChild("key").limitToFirst(3);
    private String teacher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_group_chat_main);
        setTitle("Parent Group Chat");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        progressBar2 = (ProgressBar)findViewById(R.id.progressBar2);


        //teacher =  "E6oehm9oj3SrQpo8HQXh7p3kGVg1";

        mBlogList = (RecyclerView) findViewById(R.id.listGC);
        mBlogList.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        mBlogList.setLayoutManager(linearLayoutManager);
        hisname();
        root = FirebaseDatabase.getInstance().getReference().child("GroupChat").child(currentid);
        getData();

    }


    private void getData(){
        final List<PeopleObject> trackList = new ArrayList<PeopleObject>();
        root  = FirebaseDatabase.getInstance().getReference().child("GroupChat").child(currentid);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                trackList.clear();
                mAdapter = new PeopleAdapter(ParentGroupChatMain.this, trackList);
                mBlogList.setAdapter(mAdapter);
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String idVal = (String) childSnapShot.getKey();
                    String chatnameVal = (String) childSnapShot.child("chatname").getValue();
                    String accessVal = (String) childSnapShot.child("accesscode").getValue();
                    String crsVal = (String) childSnapShot.child("course").getValue();
                    String sctVal = (String) childSnapShot.child("section").getValue();
                    String tchVal = (String) childSnapShot.child("teacher").getValue();
                    String image = "";
                    // Toast.makeText(SchedHistoryLogActivity.this,key+" "+date+ " "+time1 , Toast.LENGTH_SHORT).show();
                    trackList.add(new PeopleObject(image, chatnameVal,accessVal,crsVal,sctVal,idVal,tchVal));

                }

                mAdapter = new PeopleAdapter(ParentGroupChatMain.this, trackList);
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
            View view = LayoutInflater.from(context).inflate(R.layout.list_custom_groupchat, parent, false);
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

            final String chatname = peopleObject.getChatname();
            String image = peopleObject.getImg();
            final  String accesscode = peopleObject.getAccesscode();
            final  String course = peopleObject.getCourse();
            final   String section = peopleObject.getSection();
            final   String keyid = peopleObject.getKey();
            final   String teacher = peopleObject.getTeacher();

            holder.txtaccesscode.setText(course+" "+section);
            holder.txtgroupname.setText(chatname);
            //  holder.txtcourse.setText("Course: "+course);
            //  holder.txtsection.setText("Section: "+section);

            DatabaseReference rootnotif = FirebaseDatabase.getInstance().getReference().child("notifchatgc").child(currentid).child(accesscode);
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


            holder.btnP.setVisibility(View.INVISIBLE);
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    DatabaseReference rnotif1 = FirebaseDatabase.getInstance().getReference().child("notifchatgc").child(currentid).child(accesscode);
                    rnotif1.removeValue();

                    Intent intent = new Intent(ParentGroupChatMain.this, ParentGroupChatMessages.class);
                    intent.putExtra("chatname", chatname);
                    intent.putExtra("keyid",keyid);
                    intent.putExtra("accesscodeVal", accesscode);
                    intent.putExtra("courseVal", course);
                    intent.putExtra("sectionVal", section);
                    intent.putExtra("teacherVal", teacher);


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
        public ImageButton btnP;
        public CircleImageView imgP;
        public TextView txtaccesscode,txtgroupname,txtsection,txtcourse,textViewNotif;

        public PeopleViewHolder(View itemView) {
            super(itemView);

            imgP = (CircleImageView)itemView.findViewById(R.id.circleImgP);
            txtaccesscode = (TextView)itemView.findViewById(R.id.txtaccesscode);
            txtgroupname = (TextView)itemView.findViewById(R.id.txtgroupname);
            txtsection = (TextView)itemView.findViewById(R.id.txtsection);
            txtcourse = (TextView)itemView.findViewById(R.id.txtcourse);
            textViewNotif = (TextView)itemView.findViewById(R.id.textViewNotif);
            btnP = (ImageButton)itemView.findViewById(R.id.btnP);
        }
    }
    public class PeopleObject {

        private String img;
        private String key;
        private String chatname, accesscode, course, section,teacher;


        public PeopleObject(String img, String chatname,  String accesscode, String course, String section, String key, String teacher) {
            this.img = img;
            this.chatname = chatname;
            this.key = key;
            this.accesscode = accesscode;
            this.course = course;
            this.section = section;
            this.teacher = teacher;
        }

        public String getImg() {
            return img;
        }
        public String getChatname() {
            return chatname;
        }
        public String getAccesscode() {
            return accesscode;
        }
        public String getCourse() {
            return course;
        }
        public String getSection() {
            return section;
        }

        public String getKey() {
            return key;
        }

        public String getTeacher() {
            return teacher;
        }
    }











    private String[] sortConvertArray(String[] arrayName){
        List<String> galaxyList= Arrays.asList(arrayName);
        Collections.reverse(galaxyList);
        arrayName = new String[galaxyList.size()];
        arrayName = galaxyList.toArray(arrayName);
        return arrayName;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_groupadd,menu);
        MenuItem item = menu.findItem(R.id.menuJoin);

        // change color for icon 0
        Drawable yourdrawable = menu.getItem(0).getIcon(); // change 0 with 1,2 ...
        yourdrawable.mutate();
        yourdrawable.setColorFilter(getResources().getColor(R.color.colorwhite), PorterDuff.Mode.SRC_IN);
        return super.onCreateOptionsMenu(menu);

    }
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(ParentGroupChatMain.this, NagivationActivity.class);

        startActivity(intent);


    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent intent = new Intent(ParentGroupChatMain.this, NagivationActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
                return true;
            case R.id.menuJoin:
                joinGroup();

                return true;
            default:
                return super.onOptionsItemSelected(item);
        }

    }
    private void joinGroup(){

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Access Code:");
        final EditText input_field = new EditText(this);
        builder.setView(input_field);
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                accesscode = input_field.getText().toString();
                joinGroupwithAccessCode(accesscode);
                dialogInterface.cancel();
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.show();
    }
    private void joinGroupwithAccessCode(final String accesscode){

        Query usernameQuery = FirebaseDatabase.getInstance().getReference().child("AccessCode").orderByChild("accesscode").equalTo(accesscode);
        usernameQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String chatnameVal="",teacherVal="",courseVal="",sectionVal="";

                if(dataSnapshot.getChildrenCount()>0){
                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        chatnameVal = (String) childSnapShot.child("chatname").getValue();
                        courseVal = (String) childSnapShot.child("course").getValue();
                        sectionVal = (String) childSnapShot.child("section").getValue();
                        teacherVal = (String) childSnapShot.child("teacher").getValue();

                    }
                    //Toast.makeText(ParentGroupChatMain.this, "Access Code FOUND! CONGRATS", Toast.LENGTH_SHORT).show();
                    createGroupChat(accesscode,chatnameVal,teacherVal,courseVal,sectionVal);

                }else{
                    Toast.makeText(ParentGroupChatMain.this, "Access Code not found!", Toast.LENGTH_SHORT).show();

                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });


    }
    public void hisname(){
        DatabaseReference rootuser = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);

        rootuser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String nameVal = (String) dataSnapshot.child("name").getValue();
                String imageVal = (String) dataSnapshot.child("image").getValue();
                accountname =nameVal;
                accountimage =imageVal;
                //Toast.makeText(TeacherGroupChatMessages.this," username:"+username, Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }
    public void createGroupChat(final String accesscode,final String chatnameVal,final String teacherVal,final String courseVal,final String sectionVal) {
        Query usernameQuery = FirebaseDatabase.getInstance().getReference().child("GroupChat").child(currentid).child(accesscode).orderByChild("accesscode").equalTo(accesscode);
        usernameQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.getChildrenCount()>0){
                    Toast.makeText(ParentGroupChatMain.this, "You are already a member of this group", Toast.LENGTH_SHORT).show();

                }else{
                    root = FirebaseDatabase.getInstance().getReference().child("GCMembers");
                    Map<String,Object> map = new HashMap<String,Object>();
                    String temp_key  = root.push().getKey();
                    root.updateChildren(map);
                    DatabaseReference message_root = root.child(accesscode).child(temp_key);
                    Map<String,Object> map2 = new HashMap<String,Object>();
                    map2.put("userid",currentid);
                    map2.put("name",accountname);
                    map2.put("image",accountimage);

                    message_root.updateChildren(map2);

                    DatabaseReference root1 = FirebaseDatabase.getInstance().getReference().child("GroupChat");
                    Map<String,Object> map1 = new HashMap<String,Object>();
                    String temp_key1  =currentid;
                    root1.updateChildren(map1);
                    DatabaseReference message_root1 = root1.child(temp_key1).child(accesscode);
                    Map<String,Object> map3 = new HashMap<String,Object>();
                    map3.put("accesscode",accesscode);
                    map3.put("chatname",chatnameVal);
                    map3.put("section",sectionVal);
                    map3.put("course",courseVal);
                    map3.put("teacher",teacherVal);
                    message_root1.updateChildren(map3);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });


    }
}
