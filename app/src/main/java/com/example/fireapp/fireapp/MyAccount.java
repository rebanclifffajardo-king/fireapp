package com.example.fireapp.fireapp;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.support.annotation.NonNull;
import android.support.design.widget.Snackbar;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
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
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

import java.util.HashMap;
import java.util.Map;

public class MyAccount extends AppCompatActivity {
    private ImageButton mSelectImage;
    private static final int GALLERY_REQUEST = 1;
    private Uri mImageUri = null;
    private EditText txtname,txtaddress,txtemail,txtpass,txtoldpass;
    private Button btnUpdate;

    private FirebaseAuth mAuth;
    private FirebaseUser user;
    private DatabaseReference mDatabase;
    private  FirebaseAuth.AuthStateListener firebaseAuthListener;
    private StorageReference mStorage;

    private String currentid;

    private String image;
    private ProgressDialog mProgress;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_account);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        setTitle("My Account [Parent]");
        mProgress=new ProgressDialog(this);
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference().child("Users");
         currentid = mAuth.getCurrentUser().getUid();


        mStorage = FirebaseStorage.getInstance().getReference();
        mProgress=new ProgressDialog(this);
        mSelectImage  = (ImageButton) findViewById(R.id.imageButtonParent);
        mSelectImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent galleryIntent = new Intent(Intent.ACTION_GET_CONTENT);
                galleryIntent.setType("image/*");
                startActivityForResult(galleryIntent,GALLERY_REQUEST);

            }
        });
        txtname=(EditText) findViewById(R.id.txtrname);

        txtemail=(EditText) findViewById(R.id.txtremail);
        txtpass=(EditText) findViewById(R.id.txtrpass);
        txtoldpass=(EditText) findViewById(R.id.txtoldpass);
        btnUpdate= (Button) findViewById(R.id.btnUpdate);
        getInfo();
        btnUpdate.setOnClickListener(new View.OnClickListener() {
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
                    image= (String) dataSnapshot.child("image").getValue();
                    String password= (String) dataSnapshot.child("password").getValue();

                    txtname.setText(name);
                    txtemail.setText(email);
                    txtoldpass.setText(password);
                    txtpass.setText(password);

                    Picasso.with(MyAccount.this).load(image).networkPolicy(NetworkPolicy.OFFLINE).into(mSelectImage, new Callback() {
                        @Override
                        public void onSuccess() {

                        }

                        @Override
                        public void onError() {
                            Picasso.with(MyAccount.this).load(image).into(mSelectImage);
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
        final String email = txtemail.getText().toString().trim();
        final String newpassword = txtpass.getText().toString().trim();
        final String oldpassword = txtoldpass.getText().toString().trim();

        if(!TextUtils.isEmpty(name)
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
                                    Toast.makeText(MyAccount.this,"update error. ", Toast.LENGTH_SHORT).show();
                                    mProgress.dismiss();

                                }else {
                                    Toast.makeText(MyAccount.this,"update success. ", Toast.LENGTH_SHORT).show();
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
                                            map.put("type", "Parent");
                                            map.put("name",name);
                                            map.put("image",downloadUrl.toString());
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


        }

        else{
            Toast.makeText(MyAccount.this,"Empty Field/s! ", Toast.LENGTH_SHORT).show();

        }



    }

    public void updateImageandName(final String name,final String image) {
        DatabaseReference mUser= FirebaseDatabase.getInstance().getReference().child("Children").child(currentid);
        mUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){

                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String childrenKey = (String) childSnapShot.getKey();
                        updateMyChat(childrenKey,name,image);

                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {}
        });

        DatabaseReference mUser1= FirebaseDatabase.getInstance().getReference().child("Teacher").child(currentid);
        mUser1.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){

                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String teacherKey = (String) childSnapShot.getKey();
                        updateTeacher(teacherKey,name,image);
                        updateGCMembers(teacherKey,name,image);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {}
        });


    }
    public void updateGCMembers(final String teacherKey,final String name,final String image) {
        Query mUser= FirebaseDatabase.getInstance().getReference().child("AccessCode").orderByChild("teacher").equalTo(teacherKey);
        mUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        final String accesscode =  (String) childSnapShot.child("accesscode").getValue();
                        Query mUser= FirebaseDatabase.getInstance().getReference().child("GCMembers").child(accesscode).orderByChild("userid").equalTo(currentid);
                        mUser.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(DataSnapshot dataSnapshot) {
                                if(dataSnapshot.exists()){
                                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                                        String key =  (String) childSnapShot.getKey();
                                        DatabaseReference GCMembers = FirebaseDatabase.getInstance().getReference().child("GCMembers").child(accesscode);
                                        DatabaseReference GCMembersSave = GCMembers.child(key);
                                        Map<String,Object> mapGCMembers = new HashMap<String,Object>();
                                        mapGCMembers.put("image",image);
                                        mapGCMembers.put("name",name);
                                        GCMembersSave.updateChildren(mapGCMembers);

                                    }

                                }
                            }

                            @Override
                            public void onCancelled(DatabaseError databaseError) {}
                        });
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





    private void PassResetViaEmail(String email){
        if(mAuth != null) {
            Log.w(" if Email authenticated", "Recovery Email has been  sent to " + email);
            mAuth.sendPasswordResetEmail(email);

        } else {
            Log.w(" error ", " bad entry ");
        }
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
                Intent intent = new Intent(MyAccount.this, NagivationActivity.class);
                startActivity(intent);
                finish();
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }

    }
}
