package com.example.fireapp.fireapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class TeacherGroupChatMessages extends AppCompatActivity {
    private ArrayAdapter<String> arrayAdapter;
    private EditText txtmsg;
    private Button btnSendMsg;
    private TextView chat_conversation;
    private String user_name,user_name1,name,nametmp,currentuser,currentuserID;
    private String temp_key,temp_key1;
    private int membersize=0;
    private DatabaseReference mDatabaseUser;

    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();
    private DatabaseReference root;
 //   private DatabaseReference rootmembers = FirebaseDatabase.getInstance().getReference().child("GroupChat").child(currentid);

    private String[] chatmembersVal;

    private String  chatname,accesscode,keyid,section,course,teacher,userid,username;
    private int hour,minute;
    private int year;
    private int month;
    private int day;
    private String toDay,toTime;

    LinearLayout layout;
    RelativeLayout layout_2;
    ScrollView scrollView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_group_chat_messages);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        chatname = getIntent().getExtras().getString("chatname");
        keyid = getIntent().getExtras().getString("keyid");
        accesscode = getIntent().getExtras().getString("accesscodeVal");
        teacher = getIntent().getExtras().getString("teacherVal");
        course = getIntent().getExtras().getString("courseVal");
        section = getIntent().getExtras().getString("sectionVal");


        setTitle(chatname);

        layout = (LinearLayout) findViewById(R.id.layout1);
        scrollView = (ScrollView)findViewById(R.id.scrollView);
        layout_2 = (RelativeLayout)findViewById(R.id.layout2);




        txtmsg=(EditText) findViewById(R.id.txtmsg);
        btnSendMsg= (Button) findViewById(R.id.btnSendMsg);
        chat_conversation= (TextView) findViewById(R.id.txtChatConvo);


       root = FirebaseDatabase.getInstance().getReference().child("GCMessages").child(accesscode);
       hisname();
       getMembers();
        btnSendMsg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String mymsg = txtmsg.getText().toString();
                if(!TextUtils.isEmpty(mymsg) ){
                    setCurrentDateOnView();
                    toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
                    toTime=(new StringBuilder().append(hour).append(":").append(pad(minute))).toString();

                    Map<String,Object> map = new HashMap<String,Object>();
                    temp_key  = root.push().getKey();
                    root.updateChildren(map);
                    DatabaseReference message_root = root.child(temp_key);
                    Map<String,Object> map2 = new HashMap<String,Object>();
                    map2.put("from",username);
                    map2.put("msg", txtmsg.getText().toString());
                    map2.put("date", toDay);
                    map2.put("time", convertTimeFormat());
                    message_root.updateChildren(map2);
                    notif();
                  //  notifteacher();
                }else{

                }


            }
        });

        root.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String s) {
                Iterator i= dataSnapshot.getChildren().iterator();
                while (i.hasNext()){
                    String chat_msg, chat_user_name,chat_date,chat_time;
                    chat_date= (String) ((DataSnapshot)i.next()).getValue();
                    chat_user_name= (String) ((DataSnapshot)i.next()).getValue();
                    chat_msg = (String) ((DataSnapshot)i.next()).getValue();
                    chat_time = (String) ((DataSnapshot)i.next()).getValue();
                    if(chat_user_name.equals(username)){
                        addMessageBox("" + chat_msg, 1,chat_date,chat_time);
                    }
                    else{
                        addMessageBox(chat_user_name + ":\n" + chat_msg, 2,chat_date,chat_time);
                    }

                }

            }

            @Override
            public void onChildChanged(DataSnapshot dataSnapshot, String s) {
                //append_chat_conversation(dataSnapshot);
            }

            @Override
            public void onChildRemoved(DataSnapshot dataSnapshot) {

            }

            @Override
            public void onChildMoved(DataSnapshot dataSnapshot, String s) {

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });



    }
    private void notifteacher(){
        DatabaseReference rootNotif1 = FirebaseDatabase.getInstance().getReference().child("notifchatgc").child(teacher).child(accesscode);
        String temp_keyNotif1  = rootNotif1.push().getKey();
        DatabaseReference message_rootNotif1 = rootNotif1.child(temp_keyNotif1);
        Map<String,Object> mapNotif1 = new HashMap<String,Object>();
        mapNotif1.put("notif", "1");
        message_rootNotif1.updateChildren(mapNotif1);
    }

    private void notif(){
        DatabaseReference mUser= FirebaseDatabase.getInstance().getReference().child("GCMembers").child(accesscode);
        mUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {


                        String userid= (String) childSnapShot.child("userid").getValue();
                        if(!userid.equals(currentid)){
                           /*
                            DatabaseReference rootNotif = FirebaseDatabase.getInstance().getReference().child("notifchat").child(userid);
                            String temp_keyNotif  = rootNotif.push().getKey();
                            DatabaseReference message_rootNotif = rootNotif.child(temp_keyNotif);
                            Map<String,Object> mapNotif = new HashMap<String,Object>();
                            mapNotif.put("notif", "1");
                            message_rootNotif.updateChildren(mapNotif);
                        */
                            DatabaseReference rootNotif1 = FirebaseDatabase.getInstance().getReference().child("notifchatgc").child(userid).child(accesscode);
                            String temp_keyNotif1  = rootNotif1.push().getKey();
                            DatabaseReference message_rootNotif1 = rootNotif1.child(temp_keyNotif1);
                            Map<String,Object> mapNotif1 = new HashMap<String,Object>();
                            mapNotif1.put("notif", "1");
                            message_rootNotif1.updateChildren(mapNotif1);
                        }

                    }

                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });




    }

    private void getMembers(){
        DatabaseReference  rootmembers = FirebaseDatabase.getInstance().getReference().child("GCMembers").child(accesscode);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int count = (int) dataSnapshot.getChildrenCount();
                chatmembersVal =new String[count];
                int x =0;
                membersize=0;
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String membernameVal = (String) childSnapShot.child("name").getValue();
                    chatmembersVal[x]=membernameVal;
                    // Toast.makeText(TeacherGroupChatMessages.this," membernameVal:"+membernameVal, Toast.LENGTH_SHORT).show();
                    x++;
                    membersize++;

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
                username =nameVal;
                //Toast.makeText(TeacherGroupChatMessages.this," username:"+username, Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }
    public void addMessageBox(String message, int type,String date, String time){
        //   Toast.makeText(ChatActivity.this,"message "+message+" type"+type, Toast.LENGTH_SHORT).show();
        TextView textView = new TextView(TeacherGroupChatMessages.this);
        textView.setText(message);
        textView.setTextColor(Color.parseColor("#ffffff"));
        textView.setPadding(20,20,20,20);
        TextView textView1 = new TextView(TeacherGroupChatMessages.this);
        setCurrentDateOnView();
        toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
    if(date.equals(toDay)){
        textView1.setText(date+" "+time);
    }else{
        textView1.setText(date+" "+time);
    }


        textView1.setTextColor(Color.parseColor("#a4a1a1"));
        textView1.setPadding(20,5,20,5);
        textView1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp2.weight = 1.0f;
        lp2.setMargins(10,10,10,10);

        if(type == 1) {

            lp2.gravity = Gravity.RIGHT;
            textView.setBackground( getResources().getDrawable(R.drawable.rounded_rectangle_blue));
            //    textView.setBackgroundResource(R.drawable.bubble_in);
        }
        else{
            lp2.gravity = Gravity.LEFT;
            textView.setBackground( getResources().getDrawable(R.drawable.rounded_rectangle_orange));
            // textView.setBackgroundResource(R.drawable.bubble_out);
        }

        textView.setLayoutParams(lp2);
        textView1.setLayoutParams(lp2);
        layout.addView(textView);
        layout.addView(textView1);
        scrollView.fullScroll(View.FOCUS_DOWN);
        txtmsg.setText("");
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_groupchat,menu);
        MenuItem item = menu.findItem(R.id.menuMembers);

        // change color for icon 0
        Drawable yourdrawable = menu.getItem(0).getIcon(); // change 0 with 1,2 ...
        yourdrawable.mutate();
        yourdrawable.setColorFilter(getResources().getColor(R.color.colorwhite), PorterDuff.Mode.SRC_IN);
        Drawable yourdrawable1 = menu.getItem(1).getIcon(); // change 0 with 1,2 ...
        yourdrawable1.mutate();
        yourdrawable1.setColorFilter(getResources().getColor(R.color.colorwhite), PorterDuff.Mode.SRC_IN);

        return super.onCreateOptionsMenu(menu);

    }
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(TeacherGroupChatMessages.this, TeacherGroupChatMain.class);

        startActivity(intent);


    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent intent = new Intent(TeacherGroupChatMessages.this, TeacherGroupChatMain.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
                return true;
            case R.id.menuMembers:
            //   showMembers();


                Intent CGintent = new Intent(TeacherGroupChatMessages.this, ChatMembersActivity.class);
                CGintent.putExtra("accesscode", accesscode);
                CGintent.putExtra("chatname", chatname);
                CGintent.putExtra("accesscodeVal", accesscode);
                CGintent.putExtra("keyid", keyid);
                CGintent.putExtra("courseVal", course);
                CGintent.putExtra("sectionVal", section);
                CGintent.putExtra("teacherVal", teacher);
                CGintent.putExtra("type", "teacher");
                startActivity(CGintent);
                return true;
            case R.id.menuJoin:
                intent = new Intent(TeacherGroupChatMessages.this, AllParentActivity.class);
                intent.putExtra("accesscode", accesscode);
                intent.putExtra("chatname", chatname);
                intent.putExtra("accesscodeVal", accesscode);
                intent.putExtra("keyid", keyid);
                intent.putExtra("courseVal", course);
                intent.putExtra("sectionVal", section);
                intent.putExtra("teacherVal", teacher);
                intent.putExtra("type", "teacher");

                startActivity(intent);

                return true;
            default:
                return super.onOptionsItemSelected(item);
        }

    }
    private void showMembers(){



        if(membersize>0){
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Members");
            ListView modeList = new ListView(this);
            ArrayAdapter<String> modeAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, android.R.id.text1, chatmembersVal);
            modeList.setAdapter(modeAdapter);
            builder.setView(modeList);

            builder.setPositiveButton("CLOSE", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.cancel();
                }
            });

            builder.show();
        }


    }

    public void setCurrentDateOnView() {

        final Calendar c = Calendar.getInstance();
        year = c.get(Calendar.YEAR);
        month = c.get(Calendar.MONTH);
        day = c.get(Calendar.DAY_OF_MONTH);
        hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        minute = Calendar.getInstance().get(Calendar.MINUTE);


    }
    private static String pad(int c) {
        if (c >= 10)
            return String.valueOf(c);
        else
            return "0" + String.valueOf(c);
    }
    private String convertTimeFormat(){
        String finalTime="";
        int mHour = hour;
        int mMinute = minute;
        if(mHour>12){
            finalTime = (mHour-12)+ ":"+mMinute+" PM";
        }else{
            finalTime = mHour+ ":"+mMinute+" AM";
        }


        return finalTime;

    }

}
