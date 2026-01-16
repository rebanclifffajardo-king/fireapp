package com.example.fireapp.fireapp;

import android.content.Intent;
import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class ChatActivity extends AppCompatActivity {
    private EditText txtmsg;
    private Button btnSendMsg;
    private TextView chat_conversation;
    private String user_name,user_name1,name,nametmp,currentuser,currentuserID;
    private DatabaseReference root,root1;
    private String temp_key,temp_key1;
    private FirebaseAuth mAuth;
    private FirebaseUser mCurrentUser;
    private DatabaseReference mDatabaseUser;

    LinearLayout layout;
    RelativeLayout layout_2;
    ScrollView scrollView;
    private int hour,minute;
    private int year;
    private int month;
    private int day;
    private String toDay,toTime;
    private String currentid;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        layout = (LinearLayout) findViewById(R.id.layout1);
        scrollView = (ScrollView)findViewById(R.id.scrollView);
        layout_2 = (RelativeLayout)findViewById(R.id.layout2);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);




        txtmsg=(EditText) findViewById(R.id.txtmsg);
        btnSendMsg= (Button) findViewById(R.id.btnSendMsg);
        chat_conversation= (TextView) findViewById(R.id.txtChatConvo);

        user_name= getIntent().getExtras().get("acc_id").toString();
        name= getIntent().getExtras().get("name").toString();
        setTitle(name);

        currentuser= getIntent().getExtras().get("currentuser").toString();
        currentuserID= getIntent().getExtras().get("currentuserID").toString();




        mAuth= FirebaseAuth.getInstance();
        mCurrentUser= mAuth.getCurrentUser();
       currentid =  mAuth.getCurrentUser().getUid();
        // Toast.makeText(ChatActivity.this,"currentuserID "+user_name, Toast.LENGTH_SHORT).show();
        user_name1= currentid;
     //   Toast.makeText(ChatActivity.this,"userid1"+user_name+", userid2"+user_name1 , Toast.LENGTH_SHORT).show();
        setTitle( name);


       root = FirebaseDatabase.getInstance().getReference().child("chat").child(user_name+"_"+currentuserID);
        root1= FirebaseDatabase.getInstance().getReference().child("chat").child(currentuserID+"_"+user_name);
        //root = FirebaseDatabase.getInstance().getReference().child("chat");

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
                    map2.put("from",currentuser);
                    map2.put("msg", txtmsg.getText().toString());
                    map2.put("date", toDay);
                    map2.put("time", convertTimeFormat());
                    message_root.updateChildren(map2);

                    Map<String,Object> map_1 = new HashMap<String,Object>();
                    temp_key1  = root1.push().getKey();
                    root1.updateChildren(map_1);
                    DatabaseReference message_root1 = root1.child(temp_key1);
                    Map<String,Object> map2_1 = new HashMap<String,Object>();
                    map2_1.put("from",currentuser);
                    map2_1.put("msg", txtmsg.getText().toString());
                    map2_1.put("date", toDay);
                    map2_1.put("time", convertTimeFormat());
                    message_root1.updateChildren(map2_1);
                    notif();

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

                    if(chat_user_name.equals(currentuser)){
                        addMessageBox("" + chat_msg, 1,chat_date,chat_time);
                    }
                    else{
                        addMessageBox(chat_user_name + ":\n" + chat_msg, 2,chat_date,chat_time);
                    }
                   // chat_conversation.append( chat_msg+  " : " + chat_user_name + "\n ");
                }
              //  Map map = dataSnapshot.getValue(Map.class);
              //  String message = map.get("msg").toString();
              //  String userName = map.get("from").toString();

              //  if(userName.equals(currentuser)){
                 //   addMessageBox("You:\n" + message, 1);
              //  }
              //  else{
                 //   addMessageBox(name + ":-\n" + message, 2);
              //  }
               // append_chat_conversation(dataSnapshot);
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
    /*
    private String chat_msg, chat_user_name;
    private void   append_chat_conversation(DataSnapshot dataSnapshot){
        Iterator i= dataSnapshot.getChildren().iterator();
        while (i.hasNext()){
            chat_msg = (String) ((DataSnapshot)i.next()).getValue();
            chat_user_name = (String) ((DataSnapshot)i.next()).getValue();
            chat_conversation.append( chat_msg+  " : " + chat_user_name + "\n ");
        }
    }
    */
    private void notif(){
         DatabaseReference rootNotif = FirebaseDatabase.getInstance().getReference().child("notifchat").child(user_name).child(currentid);
        String temp_keyNotif  = rootNotif.push().getKey();
        DatabaseReference message_rootNotif = rootNotif.child(temp_keyNotif);
        Map<String,Object> mapNotif = new HashMap<String,Object>();
        mapNotif.put("notif", "1");
        message_rootNotif.updateChildren(mapNotif);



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
    public void addMessageBox(String message, int type,String date, String time){
        //   Toast.makeText(ChatActivity.this,"message "+message+" type"+type, Toast.LENGTH_SHORT).show();
        TextView textView = new TextView(ChatActivity.this);
        textView.setText(message);
        textView.setTextColor(Color.parseColor("#ffffff"));
        textView.setPadding(20,20,20,20);
        TextView textView1 = new TextView(ChatActivity.this);
        setCurrentDateOnView();
        toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
        //   Toast.makeText(ParentGroupChatMessages.this,"toDay "+toDay+" date"+date, Toast.LENGTH_SHORT).show();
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
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item .getItemId()) {
            case android.R.id.home:
                /*
                // todo: goto back activity from here
                Intent intent = new Intent(ChatActivity.this, SearchActivity.class);
                 startActivity(intent);
                finish();
                */
                super.onBackPressed();
                return true;

            default:
                return super.onOptionsItemSelected(item);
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
}

