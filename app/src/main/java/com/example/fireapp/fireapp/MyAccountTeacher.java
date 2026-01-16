package com.example.fireapp.fireapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

import java.util.HashMap;
import java.util.Map;

public class MyAccountTeacher extends AppCompatActivity {
    private ImageButton mSelectImage;
    private static final int GALLERY_REQUEST = 1;
    private Uri mImageUri = null;
    private EditText txtname,txtschool,txtemail,txtpass,txtoldpass;
    private Button btnreg;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private  FirebaseAuth.AuthStateListener firebaseAuthListener;
    private StorageReference mStorage;
    private ProgressDialog mProgress;

    private FirebaseUser user;
    private String currentid;
    private String image;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_account_teacher);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        setTitle("My Account [Teacher]");


        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference().child("Users");
        currentid = mAuth.getCurrentUser().getUid();


        mStorage = FirebaseStorage.getInstance().getReference();
        mProgress=new ProgressDialog(this);
        mSelectImage  = (ImageButton) findViewById(R.id.imageButtonTeacher);
        mSelectImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent galleryIntent = new Intent(Intent.ACTION_GET_CONTENT);
                galleryIntent.setType("image/*");
                startActivityForResult(galleryIntent,GALLERY_REQUEST);

            }
        });
        txtname=(EditText) findViewById(R.id.txtsname);
        txtschool=(EditText) findViewById(R.id.txttschool);
        txtemail=(EditText) findViewById(R.id.txtsemail);
        txtpass=(EditText) findViewById(R.id.txttpass);
        txtoldpass=(EditText) findViewById(R.id.txtoldpass);
        btnreg= (Button) findViewById(R.id.btnRegt);
        getInfo();
        btnreg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startRegister();

            }
        });
    }
    private void getInfo(){
        DatabaseReference mUser= FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
        mUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    String name= (String) dataSnapshot.child("name").getValue();
                    String email= (String) dataSnapshot.child("email").getValue();
                    String school= (String) dataSnapshot.child("school").getValue();
                    String password= (String) dataSnapshot.child("password").getValue();

                    image= (String) dataSnapshot.child("image").getValue();
                    txtname.setText(name);
                    txtemail.setText(email);
                    txtschool.setText(school);
                    txtoldpass.setText(password);
                    txtpass.setText(password);

                    Picasso.with(MyAccountTeacher.this).load(image).networkPolicy(NetworkPolicy.OFFLINE).into(mSelectImage, new Callback() {
                        @Override
                        public void onSuccess() {

                        }

                        @Override
                        public void onError() {
                            Picasso.with(MyAccountTeacher.this).load(image).into(mSelectImage);
                        }
                    });


                }




            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }


    private void startRegister(){
        final  String name = txtname.getText().toString().trim();
        final String school = txtschool.getText().toString().trim();
        final String email = txtemail.getText().toString().trim();
        final String newpassword = txtpass.getText().toString().trim();
        final String oldpassword = txtoldpass.getText().toString().trim();

        if(!TextUtils.isEmpty(name)
                && !TextUtils.isEmpty(school)
                && !TextUtils.isEmpty(email)
                && !TextUtils.isEmpty(newpassword)
                && mImageUri !=null){
            mProgress.setMessage("Updating account...");
            mProgress.show();
            AuthCredential credential = EmailAuthProvider.getCredential(email,oldpassword);

            user = FirebaseAuth.getInstance().getCurrentUser();

            user.reauthenticate(credential).addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
               public void onComplete(@NonNull Task<Void> task) {
                   if(task.isSuccessful()){
                        user.updatePassword(newpassword).addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                if(!task.isSuccessful()){
                                    Toast.makeText(MyAccountTeacher.this,"update error. ", Toast.LENGTH_SHORT).show();
                                    mProgress.dismiss();
                                }else {
                                    Toast.makeText(MyAccountTeacher.this,"update success. ", Toast.LENGTH_SHORT).show();
                                    mProgress.dismiss();
                                    StorageReference filepath = mStorage.child("Blog_Images").child(mImageUri.getLastPathSegment());
                                    filepath.putFile(mImageUri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                                        @Override
                                        public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                                            final Uri downloadUrl = taskSnapshot.getDownloadUrl();
                                            DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Users");
                                            DatabaseReference message_root = root.child(currentid);
                                            Map<String,Object> map = new HashMap<String,Object>();
                                            map.put("email",email);
                                            map.put("type", "Teacher");
                                            map.put("name",name);
                                            map.put("image",downloadUrl.toString());
                                            map.put("school",school);
                                            map.put("password",newpassword);
                                            message_root.updateChildren(map);
                                            updateImageandName(name,downloadUrl.toString());
                                        }
                                    });







                                }
                            }
                        });


                   }
                }
            });


        }else{
            Toast.makeText(MyAccountTeacher.this,"Empty Field/s! ", Toast.LENGTH_SHORT).show();

        }

    }


    public void updateImageandName(final String name,final String image) {

        DatabaseReference mUser= FirebaseDatabase.getInstance().getReference().child("Teacher").child(currentid);
        mUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){

                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String teacherKey = (String) childSnapShot.getKey();
                        updateTeacher(teacherKey,name,image);
                        updateMyChat(teacherKey,name,image);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {}
        });


    }


    public void updateTeacher(final String teacherKey,final String name,final String image) {
        DatabaseReference mUser= FirebaseDatabase.getInstance().getReference().child("Teacher").child(teacherKey).child(currentid);
        mUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    DatabaseReference Teacher = FirebaseDatabase.getInstance().getReference().child("Teacher").child(teacherKey);
                    DatabaseReference TeacherSave = Teacher.child(currentid);
                    Map<String,Object> mapTeacher = new HashMap<String,Object>();
                    mapTeacher.put("image",image);
                    mapTeacher.put("email",image);
                    mapTeacher.put("name",name);
                    TeacherSave.updateChildren(mapTeacher);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {}
        });

    }

    public void updateMyChat(final String parentKey,final String name,final String image) {
        DatabaseReference mUser= FirebaseDatabase.getInstance().getReference().child("MyChat").child(parentKey).child(currentid);
        mUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    DatabaseReference MyChat = FirebaseDatabase.getInstance().getReference().child("MyChat").child(parentKey);
                    DatabaseReference MyChatSave = MyChat.child(currentid);
                    Map<String,Object> mapMyChat = new HashMap<String,Object>();
                    mapMyChat.put("image",image);
                    mapMyChat.put("email",image);
                    mapMyChat.put("name",name);
                    MyChatSave.updateChildren(mapMyChat);

                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {}
        });

    }






    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == GALLERY_REQUEST && resultCode ==RESULT_OK){
            mImageUri = data.getData();
            mSelectImage.setImageURI(mImageUri);
        }
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // todo: goto back activity from here
                Intent intent = new Intent(MyAccountTeacher.this, NagivationActivity.class);
                startActivity(intent);
                finish();
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }

    }
}
