package com.example.fireapp.fireapp;


import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.app.AlertDialog;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class FragmentChatParent extends Fragment {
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


    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat_parent, container, false);
        progressBar2 = (ProgressBar)view.findViewById(R.id.progressBar2);

        //teacher =  "E6oehm9oj3SrQpo8HQXh7p3kGVg1";

        mBlogList = (RecyclerView) view.findViewById(R.id.listGC);
        mBlogList.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity());
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        mBlogList.setLayoutManager(linearLayoutManager);
        hisname();
        root = FirebaseDatabase.getInstance().getReference().child("GroupChat").child(currentid);
        getData();

        return view;

    }


    private void getData(){
        final List<PeopleObject> trackList = new ArrayList<PeopleObject>();
        root  = FirebaseDatabase.getInstance().getReference().child("GroupChat").child(currentid);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                trackList.clear();
                mAdapter = new PeopleAdapter(getActivity(), trackList);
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

                mAdapter = new PeopleAdapter(getActivity(), trackList);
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

                    Intent intent = new Intent(getActivity(), ParentGroupChatMessages.class);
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

}
