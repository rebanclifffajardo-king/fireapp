package com.example.fireapp.fireapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.CardView;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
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

import java.util.HashMap;
import java.util.Map;

public class UserProfileActivity extends AppCompatActivity {
    private ImageView imageViewUserProfile;
    private TextView txtAccName,txtAccAddress,txtAccSchool;
    private Button btnMessage,btnLocate,btnView,btnAddChild;
    private CardView cardViewUser;
    private DatabaseReference mDatabaseUsers;
    private FirebaseAuth mAuth;
    private FirebaseAuth.AuthStateListener mAuthListener;
    private DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Users");
    private String mPost_key = null;
    private String mPost_email = null;
    private DatabaseReference mDatabaseFriends;
    private FirebaseUser mCurrentUser;
    private String nameVal,addressVal,schoolVal,imageVal,type,parentname;
    private String[] currentUserIDVal;

    private String currentid;
    private SharedPreferences sharedPreferences;
    private String  myname,myemail,myimage;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Search Account");

        mPost_key = getIntent().getExtras().getString("acc_id");
        mPost_email = getIntent().getExtras().getString("email");
        type = getIntent().getExtras().getString("type");


      //  currentUserIDVal = getIntent().getStringArrayExtra("stringChildren");





        mAuth= FirebaseAuth.getInstance();
        mCurrentUser= mAuth.getCurrentUser();
        //parent details
        parentname=mCurrentUser.getUid();
         currentid =  mAuth.getCurrentUser().getUid();

         gethisname();




        mDatabaseFriends = FirebaseDatabase.getInstance().getReference().child("Friends").child(mCurrentUser.getUid());
        txtAccName=(TextView) findViewById(R.id.txtAccName);
        txtAccAddress=(TextView) findViewById(R.id.txtAccAddress);
        txtAccSchool=(TextView) findViewById(R.id.txtAccSchool);

        btnLocate=(Button) findViewById(R.id.btnLocate);
        btnView=(Button) findViewById(R.id.btnView);
        btnAddChild=(Button) findViewById(R.id.btnAddChild);
        cardViewUser=(CardView) findViewById(R.id.cardViewUser);
        imageViewUserProfile=(ImageView) findViewById(R.id.imageViewUserProfile);
        if(type.equals("old")){
            btnAddChild.setVisibility(View.INVISIBLE);

        }if(type.equals("new")){
            cardViewUser.setVisibility(View.INVISIBLE);
        }

        mAuth = FirebaseAuth.getInstance();
        mAuthListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {

                if(firebaseAuth.getCurrentUser()==null){
                    Intent intent  = new Intent(UserProfileActivity.this, LoginForm.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);

                }


            }   };

        mDatabaseUsers = FirebaseDatabase.getInstance().getReference().child("Users").child(mPost_key);
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Users").child(mPost_key);

        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                    if(dataSnapshot.exists()){
                        nameVal = (String) dataSnapshot.child("name").getValue();
                        addressVal = (String) dataSnapshot.child("address").getValue();
                        schoolVal = (String) dataSnapshot.child("school").getValue();
                        imageVal = (String) dataSnapshot.child("image").getValue();
                        txtAccName.setText(nameVal);
                        txtAccAddress.setText(addressVal);
                        txtAccSchool.setText(schoolVal);
                        Picasso.with(UserProfileActivity.this).load(imageVal).networkPolicy(NetworkPolicy.OFFLINE).into(imageViewUserProfile, new Callback() {
                            @Override
                            public void onSuccess() {

                            }

                            @Override
                            public void onError() {
                                Picasso.with(UserProfileActivity.this).load(imageVal).into(imageViewUserProfile);
                            }
                        });
                    }else{
                        Toast.makeText(UserProfileActivity.this,"Cant find currentid" , Toast.LENGTH_SHORT).show();

                    }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
        btnAddChild.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addAsChild();
            }
        });
        btnLocate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                locateChild();
            }
        });
        btnView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewSched();
            }
        });

    }
    private void locateChild() {
        Intent intent = new Intent(UserProfileActivity.this, UserLocationActivity.class);
       // intent.putExtra("stringChildren", currentUserIDVal);
        intent.putExtra("mPost_key", mPost_key);
        startActivity(intent);
    }
    private void viewSched() {
        Intent intent = new Intent(UserProfileActivity.this, StudentTrackSched.class);
      //  intent.putExtra("stringChildren", currentUserIDVal);
        intent.putExtra("acc_id", mPost_key);
        intent.putExtra("email", mPost_email);
        intent.putExtra("type", type);

        startActivity(intent);



    }

    private void addAsChild() {
        btnAddChild.setVisibility(View.INVISIBLE);

        DatabaseReference root1 = FirebaseDatabase.getInstance().getReference().child("Children").child(mCurrentUser.getUid());
        Map<String,Object> map = new HashMap<String,Object>();
        String temp_key  = root1.push().getKey();
        root1.updateChildren(map);
        DatabaseReference message_root = root1.child(mPost_key);
        Map<String,Object> map2 = new HashMap<String,Object>();
        map2.put("username",mPost_key);
        map2.put("email",mPost_email);
        map2.put("name",nameVal);
        message_root.updateChildren(map2);


        DatabaseReference root2 = FirebaseDatabase.getInstance().getReference().child("MyParent").child(mPost_key);
        DatabaseReference message_root1 = root2.child(mCurrentUser.getUid());
        Map<String,Object> map3 = new HashMap<String,Object>();
        map3.put("username",mCurrentUser.getUid());
        map3.put("parentname",myname);
        message_root1.updateChildren(map3);

        addToChat();



    }
    private void gethisname(){
        DatabaseReference rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){

                        myname = (String) dataSnapshot.child("name").getValue();
                        myemail = (String) dataSnapshot.child("email").getValue();
                        myimage = (String) dataSnapshot.child("image").getValue();

                }



            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
private void addToChat(){
    DatabaseReference root1_ = FirebaseDatabase.getInstance().getReference().child("MyChat").child(currentid);
    DatabaseReference message_root_ = root1_.child(mPost_key);
    Map<String,Object> map2_ = new HashMap<String,Object>();
    map2_.put("username",mPost_key);
    map2_.put("email",mPost_email);
    map2_.put("name",nameVal);
    map2_.put("image",imageVal);
    message_root_.updateChildren(map2_);


    DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("MyChat").child(mPost_key);
    DatabaseReference message_root = root.child(currentid);
    Map<String,Object> map= new HashMap<String,Object>();
    map.put("username",currentid);
    map.put("email",myimage);
    map.put("name",myname);
    map.put("image",myimage);
    message_root.updateChildren(map);


}

    @Override
    public void onBackPressed() {

        Intent intent = new Intent(UserProfileActivity.this, NagivationActivity.class);
        startActivity(intent);

    /*
        if(type.equals("old")){
            Intent intent = new Intent(UserProfileActivity.this, MyChildrenActivity.class);
         //   intent.putExtra("stringChildren", currentUserIDVal);
            startActivity(intent);

        }else{
            Intent intent = new Intent(UserProfileActivity.this, MyChildrenActivity.class);
         //   intent.putExtra("stringChildren", currentUserIDVal);
            startActivity(intent);


        }
*/
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // todo: goto back activity from here
                //  intent.putExtra("stringChildren", currentUserIDVal);
                Intent intent = new Intent(UserProfileActivity.this, NagivationActivity.class);
                startActivity(intent);

            /*
                if(type.equals("old")){
                    Intent intent = new Intent(UserProfileActivity.this, MyChildrenActivity.class);
                  //  intent.putExtra("stringChildren", currentUserIDVal);

                    startActivity(intent);
                    finish();
                    return true;
                }else{
                    Intent intent = new Intent(UserProfileActivity.this, MyChildrenActivity.class);
                  //  intent.putExtra("stringChildren", currentUserIDVal);

                    startActivity(intent);
                    finish();
                    return true;
                }
                */

                return true;


            default:
                return super.onOptionsItemSelected(item);
        }

    }
}
