package com.example.fireapp.fireapp;
import android.util.Log;
import android.app.ProgressDialog;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class LoginForm extends AppCompatActivity {
    private EditText txtemail,txtpass;
    private Button btnlog,btnReg,btn2;
    private static final String TAG = "LoginForm";



    private ProgressDialog mProgress;
    FirebaseAuth mAuth;

    private FirebaseAuth.AuthStateListener mAuthListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_form);
        mProgress  =new ProgressDialog(this);

        setTitle("WeCareApp");
        mAuth= FirebaseAuth.getInstance();
        mAuthListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
                FirebaseUser user = firebaseAuth.getCurrentUser();
                if (user != null) {
                    // User is signed in
                    Log.d(TAG, "onAuthStateChanged:signed_in:" + user.getUid());

                    Intent intent = new Intent(LoginForm.this, NagivationActivity.class);
                    startActivity(intent);
                    finish();


                } else {
                    // User is signed out
                    Log.d(TAG, "onAuthStateChanged:signed_out");
                }
                // ...
            }
        };



        txtemail=(EditText) findViewById(R.id.txtemail);
        txtpass=(EditText) findViewById(R.id.txtpass);
        btnlog= (Button) findViewById(R.id.btnConfirm);
        btnReg= (Button) findViewById(R.id.btnReg);




        btnlog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                checkLogin();

            }
        });
        btnReg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Intent regIntent  = new Intent(LoginForm.this, Register.class);
                Intent regIntent  = new Intent(LoginForm.this, RegisterChoice.class);
                regIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(regIntent);

            }
        });





    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);


    }



    private void checkLogin(){
         DatabaseReference mDatabaseUsers;

        mDatabaseUsers = FirebaseDatabase.getInstance().getReference().child("Users");
        final String email = txtemail.getText().toString();
        final String password = txtpass.getText().toString();
        if(!TextUtils.isEmpty(email) && !TextUtils.isEmpty(password)){
            mProgress.setMessage("Checking login...");
            mProgress.show();
            mAuth.signInWithEmailAndPassword(email,password).addOnCompleteListener(LoginForm.this, new OnCompleteListener<AuthResult>() {
                @Override
                public void onComplete(@NonNull Task<AuthResult> task) {
                    if(task.isSuccessful()){

                        DatabaseReference onlinedb = FirebaseDatabase.getInstance().getReference().child("online");
                        DatabaseReference message_root = onlinedb.child(mAuth.getCurrentUser().getUid());
                        Map<String,Object> map2 = new HashMap<String,Object>();
                        map2.put("status","online");
                        message_root.updateChildren(map2);


                        Intent mainIntent = new Intent(LoginForm.this, NagivationActivity.class);
                        //  Intent mainIntent = new Intent(LoginForm.this, RouteMapActivity.class);
                        mainIntent.putExtra("currentemail",email);
                        startActivity(mainIntent);
                        mProgress.dismiss();
                        //    checkUserExist();
                    }else{
                        mProgress.dismiss();
                        Toast.makeText(LoginForm.this,"Login error", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }
    private void checkUserExist() {
        DatabaseReference mDatabaseUsers;

        mDatabaseUsers = FirebaseDatabase.getInstance().getReference().child("Users");
        final String email = txtemail.getText().toString();
        if (mAuth.getCurrentUser() != null) {
            final String user_id = mAuth.getCurrentUser().getUid();
            mDatabaseUsers.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    if (dataSnapshot.hasChild(user_id)) {
                        Intent mainIntent = new Intent(LoginForm.this, NagivationActivity.class);
                        //  Intent mainIntent = new Intent(LoginForm.this, RouteMapActivity.class);
                        mainIntent.putExtra("currentemail",email);
                        startActivity(mainIntent);
                        mProgress.dismiss();
                    } else {
                        //  Intent setupIntent = new Intent(LoginForm.this, SetupActivity.class);
                        //  setupIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        //  startActivity(setupIntent);
                    }
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });
        }
    }

}
