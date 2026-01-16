package com.example.fireapp.fireapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class TeacherGroupchatMainAdd extends AppCompatActivity {
    private EditText txtchatsection,txtyear,txtchatname,txttype;
    private TextView txtchataccesscode;
    private Button btnchatCreate;
    private  String name,currentuser,currentuserID;
    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();
    private DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("AccessCode");
    private String[] type_list={"Elementary","High School"};
    private String[] grade_list={"Grade 1","Grade 2","Grade 3","Grade 4","Grade 5","Grade 6"};
    private String[] high_list={"Grade 7","Grade 8","Grade 9","Grade 10","Grade 11","Grade 12"};

    ArrayAdapter<String> spinner_grade;
    private  String type;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_groupchat_main_add);
        setTitle("Create Group Chat");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        txtchatsection=(EditText) findViewById(R.id.txtchatsection);
        txtyear=(EditText) findViewById(R.id.txtyearlevel);
        txtchatname=(EditText) findViewById(R.id.txtchatname);
        txtchataccesscode=(TextView) findViewById(R.id.txtchataccesscode);
        txttype=(EditText) findViewById(R.id.ttxtype);
        txtchataccesscode.setText(generateCode());
        btnchatCreate= (Button) findViewById(R.id.btnchatCreate);
        type = "Elementary";

        final ArrayAdapter<String> spinner_type= new ArrayAdapter<String>(TeacherGroupchatMainAdd.this,android.R.layout.simple_spinner_dropdown_item, type_list);
        spinner_grade= new ArrayAdapter<String>(TeacherGroupchatMainAdd.this,android.R.layout.simple_spinner_dropdown_item, grade_list);

        txttype.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                // TODO Auto-generated method stub
                if(hasFocus)
                {
                    new android.app.AlertDialog.Builder(TeacherGroupchatMainAdd.this)
                            .setTitle("Choose Type")
                            .setAdapter(spinner_type, new DialogInterface.OnClickListener() {

                                public void onClick(DialogInterface dialog, int which) {
                                    txttype.setText(type_list[which].toString());
                                    type = type_list[which].toString();
                                    if(type.equals("Elementary")){
                                        txtyear.setHint("Grade Level");
                                        spinner_grade= new ArrayAdapter<String>(TeacherGroupchatMainAdd.this,android.R.layout.simple_spinner_dropdown_item, grade_list);
                                        txtyear.setText("");

                                    } else{
                                        txtyear.setHint("Grade Level");
                                        spinner_grade= new ArrayAdapter<String>(TeacherGroupchatMainAdd.this,android.R.layout.simple_spinner_dropdown_item, high_list);
                                        txtyear.setText("");
                                    }



                                    dialog.dismiss();
                                }
                            }).create().show();
                }

            }
        });
        txttype.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                new android.app.AlertDialog.Builder(TeacherGroupchatMainAdd.this)
                        .setTitle("Choose Type")
                        .setAdapter(spinner_type, new DialogInterface.OnClickListener() {

                            public void onClick(DialogInterface dialog, int which) {
                                txttype.setText(type_list[which].toString());
                                type = type_list[which].toString();
                                if(type.equals("Elementary")){
                                    txtyear.setHint("Grade Level");
                                    spinner_grade= new ArrayAdapter<String>(TeacherGroupchatMainAdd.this,android.R.layout.simple_spinner_dropdown_item, grade_list);
                                    txtyear.setText("");

                                } else{
                                    txtyear.setHint("Grade Level");
                                    spinner_grade= new ArrayAdapter<String>(TeacherGroupchatMainAdd.this,android.R.layout.simple_spinner_dropdown_item, high_list);
                                    txtyear.setText("");
                                }

                                dialog.dismiss();
                            }
                        }).create().show();

            }

        });

        txtyear.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                // TODO Auto-generated method stub
                if(hasFocus)
                {
                    new android.app.AlertDialog.Builder(TeacherGroupchatMainAdd.this)
                            .setTitle("Choose Level")
                            .setAdapter(spinner_grade, new DialogInterface.OnClickListener() {

                                public void onClick(DialogInterface dialog, int which) {
                                    if(type.equals("Elementary")){
                                        txtyear.setText(grade_list[which].toString());


                                    }else{
                                        txtyear.setText(high_list[which].toString());
                                    }


                                    dialog.dismiss();
                                }
                            }).create().show();
                }

            }
        });
        txtyear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                new android.app.AlertDialog.Builder(TeacherGroupchatMainAdd.this)
                        .setTitle("Choose Level")
                        .setAdapter(spinner_grade, new DialogInterface.OnClickListener() {

                            public void onClick(DialogInterface dialog, int which) {

                                if(type.equals("Elementary")){
                                    txtyear.setText(grade_list[which].toString());


                                }else{
                                    txtyear.setText(high_list[which].toString());
                                }


                                dialog.dismiss();
                            }
                        }).create().show();

            }

        });

        btnchatCreate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createGroupChat();

            }
        });

    }
    public void createGroupChat() {
        String code =txtchataccesscode.getText().toString();
        String name =txtchatname.getText().toString();
        String section =txtchatsection.getText().toString();
        String course =txtyear.getText().toString();
        if(!TextUtils.isEmpty(code)   && !TextUtils.isEmpty(name) && !TextUtils.isEmpty(section) && !TextUtils.isEmpty(course)){
            root = FirebaseDatabase.getInstance().getReference().child("AccessCode");
            Map<String,Object> map = new HashMap<String,Object>();
            String temp_key  = root.push().getKey();
            root.updateChildren(map);
            DatabaseReference message_root = root.child(temp_key);
            Map<String,Object> map2 = new HashMap<String,Object>();
            map2.put("key",temp_key);
            map2.put("accesscode",code);
            map2.put("chatname",name);
            map2.put("section",section);
            map2.put("course",course);
            map2.put("teacher",currentid);
            message_root.updateChildren(map2);


            DatabaseReference  root1 = FirebaseDatabase.getInstance().getReference().child("GroupChat").child(currentid);
            Map<String,Object> map1 = new HashMap<String,Object>();
            String temp_key1  = code;
            root1.updateChildren(map1);
            DatabaseReference message_root1 = root1.child(temp_key1);
            Map<String,Object> map3 = new HashMap<String,Object>();
            map3.put("key",temp_key);
            map3.put("accesscode",code);
            map3.put("chatname",name);
            map3.put("section",section);
            map3.put("course",course);
            map3.put("teacher",currentid);
            message_root1.updateChildren(map3);

            DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int choice) {
                    switch (choice) {
                        case DialogInterface.BUTTON_POSITIVE:
                            Intent mainintent = new Intent(TeacherGroupchatMainAdd.this, TeacherGroupChatMain.class);
                            mainintent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(mainintent);
                            break;
                    }
                }
            };
            AlertDialog.Builder builder  = new AlertDialog.Builder(TeacherGroupchatMainAdd.this);
            builder.setMessage("You successfully created a group chat!")
                    .setPositiveButton("Continue", dialogClickListener).show();

        }else{

            DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int choice) {
                    switch (choice) {
                        case DialogInterface.BUTTON_POSITIVE:
                            break;
                    }
                }
            };
            AlertDialog.Builder builder  = new AlertDialog.Builder(TeacherGroupchatMainAdd.this);
            builder.setMessage("Complete Field/s!")
                    .setPositiveButton("CLOSE", dialogClickListener).show();

        }


    }
    private String generateCode(){
        char[] chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ123456789".toCharArray();
        StringBuilder stringBuilder  =new StringBuilder();
        Random random= new Random();
        for(int i=0;i<6;i++){
            char c = chars[random.nextInt(chars.length)];
            stringBuilder.append(c);
        }
        return stringBuilder.toString();
    }








    @Override
    public void onBackPressed() {
        Intent intent = new Intent(TeacherGroupchatMainAdd.this, TeacherGroupChatMain.class);
        startActivity(intent);


    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent intent = new Intent(TeacherGroupchatMainAdd.this, TeacherGroupChatMain.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }

    }
}
