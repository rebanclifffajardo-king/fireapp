package com.example.fireapp.fireapp;

import android.arch.lifecycle.ViewModel;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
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
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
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
import java.util.Iterator;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class ChatMembersActivity extends AppCompatActivity {
    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();
    private FirebaseAuth.AuthStateListener mAuthListener;
    private DatabaseReference root;
    DatabaseReference rootmembers;
    private String[] chatmembersVal;
    private String temp_key,temp_key1;
    private int membersize=0;
    private String  chatname,accesscode,keyid,section,course,teacher,userid,username,type;

    private ProgressBar progressBar2;


    private RecyclerView mBlogList;
    private ArrayAdapter<String> arrayAdapter;
    private ArrayList<String> list_of_rooms= new ArrayList<>();
    PeopleAdapter mAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_members);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Members");

        progressBar2 = (ProgressBar)findViewById(R.id.progressBar2);
        accesscode = getIntent().getExtras().getString("accesscode");
        chatname = getIntent().getExtras().getString("chatname");
        keyid = getIntent().getExtras().getString("keyid");
        teacher = getIntent().getExtras().getString("teacherVal");
        course = getIntent().getExtras().getString("courseVal");
        section = getIntent().getExtras().getString("sectionVal");
        type = getIntent().getExtras().getString("type");

        mBlogList = (RecyclerView) findViewById(R.id.listMembers);
        mBlogList.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        mBlogList.setLayoutManager(linearLayoutManager);

        //getMembers();
         rootmembers = FirebaseDatabase.getInstance().getReference().child("GCMembers").child(accesscode);
         getData();

     //   mBlogList.setAdapter(firebaseRecyclerAdapter);



    }
    private void  getData(){
        final List<PeopleObject> trackList = new ArrayList<PeopleObject>();
        rootmembers = FirebaseDatabase.getInstance().getReference().child("GCMembers").child(accesscode);

        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(arrayAdapter!=null)arrayAdapter.clear();
                trackList.clear();
                mAdapter = new PeopleAdapter(ChatMembersActivity.this, trackList);
                mBlogList.setAdapter(mAdapter);
          //
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String name = (String) childSnapShot.child("name").getValue();
                    String image = (String) childSnapShot.child("image").getValue();
                    String userid = (String) childSnapShot.child("userid").getValue();
                    String key = (String) childSnapShot.getKey();
                    //     Toast.makeText(ChatMembersActivity.this,name+" "+userid+ " "+key , Toast.LENGTH_SHORT).show();

                    trackList.add(new PeopleObject(image, name,key,userid));

                }
                mAdapter = new PeopleAdapter(ChatMembersActivity.this, trackList);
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
            View view = LayoutInflater.from(context).inflate(R.layout.list_custom_members, parent, false);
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


            //Toast.makeText(ChatMembersActivity.this,userid+" "+name, Toast.LENGTH_SHORT).show();

            Query dbonline = FirebaseDatabase.getInstance().getReference().child("online").orderByKey().equalTo(userid);
            dbonline.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {

                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String statusVal = (String) childSnapShot.child("status").getValue();
                        String keyVal = (String) childSnapShot.getKey();
                     //   Toast.makeText(ChatMembersActivity.this,keyVal+" "+statusVal , Toast.LENGTH_SHORT).show();
                        if(statusVal.equals("online")){
                            holder.layoutStatus.setVisibility(View.VISIBLE);
                        }
                    }
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                }

            });
        /*

*/
            Picasso.with(ChatMembersActivity.this).load(image).networkPolicy(NetworkPolicy.OFFLINE).into(holder.imgP, new Callback() {
                @Override
                public void onSuccess() {

                }

                @Override
                public void onError() {
                    Picasso.with(ChatMembersActivity.this).load(image).into(holder.imgP);
                }
            });


            holder.btnP.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(final View v) {
                if(type.equals("teacher")){
                    PopupMenu popupMenu = new PopupMenu(context,v);
                    popupMenu.getMenuInflater().inflate(R.menu.popupchoice, popupMenu.getMenu());
                    popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                        @Override
                        public boolean onMenuItemClick(MenuItem item) {
                            switch (item.getItemId()) {
                                case R.id.menuremove:
                                    DatabaseReference rootGC = FirebaseDatabase.getInstance().getReference().child("GroupChat").child(userid);
                                    rootGC.child(accesscode).removeValue();
                                    rootmembers.child(key).removeValue();
                                    mAdapter.remove(peopleObject);
                                    mAdapter.notifyItemRemoved(holder.getAdapterPosition());
                                    notifyDataSetChanged();
                                    return true;
                                case R.id.menuChat:
                                    Intent intent = new Intent(ChatMembersActivity.this, ChatActivity.class);
                                    intent.putExtra("acc_id",userid);
                                    intent.putExtra("name",name);
                                    intent.putExtra("currentuser",name);
                                    intent.putExtra("currentuserID",currentid);
                                    startActivity(intent);
                                    return true;

                                default:
                                    return true;
                            }

                        }
                    });
                    popupMenu.show();
                }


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
        public TextView txtNameP;
        public ImageButton btnP;
        public LinearLayout layoutStatus;
        public PeopleViewHolder(View itemView) {
            super(itemView);

            imgP = (CircleImageView)itemView.findViewById(R.id.circleImgP);
            txtNameP = (TextView)itemView.findViewById(R.id.txtNameP);
            btnP = (ImageButton)itemView.findViewById(R.id.btnP);
            layoutStatus = (LinearLayout)itemView.findViewById(R.id.layoutStatus);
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

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(ChatMembersActivity.this, ParentGroupChatMessages.class);
        if(type.equals("parent")){
            intent = new Intent(ChatMembersActivity.this, ParentGroupChatMessages.class);

        }else{
            intent = new Intent(ChatMembersActivity.this, TeacherGroupChatMessages.class);
        }
        intent.putExtra("accesscode", accesscode);
        intent.putExtra("accesscode", accesscode);
        intent.putExtra("chatname", chatname);
        intent.putExtra("accesscodeVal", accesscode);
        intent.putExtra("keyid", keyid);
        intent.putExtra("courseVal", course);
        intent.putExtra("sectionVal", section);
        intent.putExtra("teacherVal", teacher);
        intent.putExtra("type", type);
        startActivity(intent);
        finish();



    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_groupadd,menu);

        // change color for icon 0
        Drawable yourdrawable = menu.getItem(0).getIcon(); // change 0 with 1,2 ...
        yourdrawable.mutate();
        yourdrawable.setColorFilter(getResources().getColor(R.color.colorwhite), PorterDuff.Mode.SRC_IN);

        return super.onCreateOptionsMenu(menu);

    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent intent = new Intent(ChatMembersActivity.this, ParentGroupChatMessages.class);
                if(type.equals("parent")){
                     intent = new Intent(ChatMembersActivity.this, ParentGroupChatMessages.class);

                }else{
                     intent = new Intent(ChatMembersActivity.this, TeacherGroupChatMessages.class);
                }

                intent.putExtra("accesscode", accesscode);
                intent.putExtra("accesscode", accesscode);
                intent.putExtra("chatname", chatname);
                intent.putExtra("accesscodeVal", accesscode);
                intent.putExtra("keyid", keyid);
                intent.putExtra("courseVal", course);
                intent.putExtra("sectionVal", section);
                intent.putExtra("teacherVal", teacher);
                intent.putExtra("type", type);
                startActivity(intent);
                return true;
            case R.id.menuJoin:
                 intent = new Intent(ChatMembersActivity.this, AllParentActivity.class);
                intent.putExtra("accesscode", accesscode);
                intent.putExtra("accesscode", accesscode);
                intent.putExtra("chatname", chatname);
                intent.putExtra("accesscodeVal", accesscode);
                intent.putExtra("keyid", keyid);
                intent.putExtra("courseVal", course);
                intent.putExtra("sectionVal", section);
                intent.putExtra("teacherVal", teacher);
                intent.putExtra("type", type);
                startActivity(intent);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }

    }


}
