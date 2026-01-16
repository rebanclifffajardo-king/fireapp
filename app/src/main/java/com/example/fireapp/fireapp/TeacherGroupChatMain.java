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
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.PopupMenu;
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
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import de.hdodenhof.circleimageview.CircleImageView;

public class TeacherGroupChatMain extends AppCompatActivity {
    private String[] chatnameVals,accesscodeVal,keyid,courseVal,sectionVal,teacherVal;
    private ListView listView;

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
    private String teacher,mtype;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_group_chat_main);
        setTitle("Teacher Group Chat");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        progressBar2 = (ProgressBar)findViewById(R.id.progressBar2);

       teacher =  currentid;
        //teacher =  "E6oehm9oj3SrQpo8HQXh7p3kGVg1";

        mBlogList = (RecyclerView) findViewById(R.id.listGC);
        mBlogList.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        mBlogList.setLayoutManager(linearLayoutManager);

       root = FirebaseDatabase.getInstance().getReference().child("GroupChat").child(teacher);
        getData();

    }


    private void getData(){
        final List<PeopleObject> trackList = new ArrayList<PeopleObject>();
        root  = FirebaseDatabase.getInstance().getReference().child("GroupChat").child(teacher);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                trackList.clear();
                mAdapter = new PeopleAdapter(TeacherGroupChatMain.this, trackList);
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

                mAdapter = new PeopleAdapter(TeacherGroupChatMain.this, trackList);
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

            holder.txtaccesscode.setText("Access Code: "+accesscode);
            holder.txtgroupname.setText(chatname);
            holder.txtcourse.setText("Course: "+course);
            holder.txtsection.setText("Section: "+section);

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


            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    DatabaseReference rnotif2 = FirebaseDatabase.getInstance().getReference().child("notifchatgc").child(currentid).child(accesscode);
                    rnotif2.removeValue();
                    Intent intent = new Intent(TeacherGroupChatMain.this, TeacherGroupChatMessages.class);
                    intent.putExtra("chatname", chatname);
                    intent.putExtra("accesscodeVal",accesscode);
                    intent.putExtra("keyid", keyid);
                    intent.putExtra("courseVal", course);
                    intent.putExtra("sectionVal", section);
                    intent.putExtra("teacherVal", teacher);
                    startActivity(intent);
                }
            });
            holder.btnP.setVisibility(View.VISIBLE);
            holder.btnP.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    PopupMenu popupMenu = new PopupMenu(context,v);
                    popupMenu.getMenuInflater().inflate(R.menu.popupchoice2, popupMenu.getMenu());
                    popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                        @Override
                        public boolean onMenuItemClick(MenuItem item) {
                            switch (item.getItemId()) {
                                case R.id.menuremove:
                                    DatabaseReference rootGC = FirebaseDatabase.getInstance().getReference().child("GroupChat").child(keyid);
                                    rootGC.child(accesscode).removeValue();

                                    DatabaseReference rootMsg= FirebaseDatabase.getInstance().getReference().child("GCMessages");
                                    rootMsg.child(accesscode).removeValue();

                                    DatabaseReference rootnotifgc= FirebaseDatabase.getInstance().getReference().child("notifchatgc").child(currentid);
                                    rootnotifgc.child(accesscode).removeValue();


                                    deleteGCCodes(accesscode);
                                    deleteAC(accesscode);
                                    root.child(keyid).removeValue();

                                    mAdapter.remove(peopleObject);
                                    mAdapter.notifyItemRemoved(holder.getAdapterPosition());
                                    notifyDataSetChanged();
                                    return true;

                                default:
                                    return true;
                            }

                        }
                    });
                    popupMenu.show();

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


            //reserve for image

        }
private void deleteGCCodes(final String accodes){
    DatabaseReference dbonline = FirebaseDatabase.getInstance().getReference().child("GCMembers").child(accodes);
    dbonline.addListenerForSingleValueEvent(new ValueEventListener() {
        @Override
        public void onDataChange(DataSnapshot dataSnapshot) {

            for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                String userid = (String) childSnapShot.child("userid").getValue();
                DatabaseReference rootGroupChat= FirebaseDatabase.getInstance().getReference().child("GroupChat").child(userid);
                rootGroupChat.child(accodes).removeValue();

            }
            DatabaseReference rootGCmem= FirebaseDatabase.getInstance().getReference().child("GCMembers");
            rootGCmem.child(accodes).removeValue();

        }

        @Override
        public void onCancelled(DatabaseError databaseError) {

        }

    });
}
        private void deleteAC(final String accodes){
            Query dbonline = FirebaseDatabase.getInstance().getReference().child("AccessCode").orderByChild("accesscode").equalTo(accodes);
            dbonline.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {

                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String key = (String) childSnapShot.getKey();
                        DatabaseReference rootAC= FirebaseDatabase.getInstance().getReference().child("AccessCode");
                        rootAC.child(key).removeValue();

                    }


                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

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
        inflater.inflate(R.menu.menu_choice,menu);
        MenuItem item = menu.findItem(R.id.menuSearchc);

        // change color for icon 0
        Drawable yourdrawable = menu.getItem(1).getIcon(); // change 0 with 1,2 ...
        yourdrawable.mutate();
        yourdrawable.setColorFilter(getResources().getColor(R.color.colorwhite), PorterDuff.Mode.SRC_IN);

        SearchView searchView = (SearchView) item.getActionView();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                arrayAdapter.getFilter().filter(newText);
                return false;
            }
        });

        return super.onCreateOptionsMenu(menu);

    }
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(TeacherGroupChatMain.this, NagivationActivity.class);

        startActivity(intent);


    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent intent = new Intent(TeacherGroupChatMain.this, NagivationActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
                return true;
            case R.id.menuAddc:
                intent = new Intent(TeacherGroupChatMain.this, TeacherGroupchatMainAdd.class);
              // intent.putExtra("stringChildren", uIdVals);
               startActivity(intent);
                finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }

    }

}
