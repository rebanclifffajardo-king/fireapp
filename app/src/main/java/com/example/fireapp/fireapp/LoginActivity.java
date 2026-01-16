package com.example.fireapp.fireapp;

import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private  FirebaseAuth.AuthStateListener firebaseAuthListener;

        private EditText txtemail,txtpass,txtname1,txtage1,txtsex1, txtemail1,txtpass1,txtusername;
        private Button btnlog,btnreg;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);



        mAuth = FirebaseAuth.getInstance();
        firebaseAuthListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
              FirebaseUser user  = FirebaseAuth.getInstance().getCurrentUser();
                if(user!=null){
                    Intent intent  = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                    return;
                }


            }
        };

        txtemail=(EditText) findViewById(R.id.txtemail);
        txtpass=(EditText) findViewById(R.id.txtpass);
        txtemail1=(EditText) findViewById(R.id.txtremail);
        txtusername=(EditText) findViewById(R.id.txtusername);
        txtpass1=(EditText) findViewById(R.id.txtrpass);
        btnreg= (Button) findViewById(R.id.btnReg);
        txtname1=(EditText) findViewById(R.id.txtrname);
        txtsex1=(EditText) findViewById(R.id.txtrsex);
        txtage1=(EditText) findViewById(R.id.txtrage);

        btnlog= (Button) findViewById(R.id.btnConfirm);


        btnreg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final  String username = txtusername.getText().toString();
                final String email = txtemail1.getText().toString();
                final String password = txtpass1.getText().toString();
                Query usernameQuery = FirebaseDatabase.getInstance().getReference().child("Users").orderByChild("username").equalTo(username);
                usernameQuery.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if(dataSnapshot.getChildrenCount()>0){
                            Toast.makeText(LoginActivity.this, "Choose a different username", Toast.LENGTH_SHORT).show();
                        }else{
                            mAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener(LoginActivity.this, new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    if(!task.isSuccessful()){
                                        Toast.makeText(LoginActivity.this,"Sign in error", Toast.LENGTH_SHORT).show();
                                    }else{
                                        String user_id = mAuth.getCurrentUser().getUid();
                                        DatabaseReference current_user_db = FirebaseDatabase.getInstance().getReference().child("Users").child(user_id);

                                        String name = txtname1.getText().toString();
                                        String age = txtage1.getText().toString();
                                        String sex = txtsex1.getText().toString();
                                        Map newPost = new HashMap();
                                        newPost.put("username",username);
                                        newPost.put("name",name);
                                        newPost.put("age",age);
                                        newPost.put("sex",sex);

                                        current_user_db.setValue(newPost);
                                    }
                                }
                            });
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {

                    }
                });


            }
        });
        btnlog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = txtemail.getText().toString();
                String password = txtpass.getText().toString();
                mAuth.signInWithEmailAndPassword(email,password).addOnCompleteListener(LoginActivity.this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if(!task.isSuccessful()){
                            Toast.makeText(LoginActivity.this,"Sign in error", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        mAuth.addAuthStateListener(firebaseAuthListener);
    }

    @Override
    protected void onStop() {
        super.onStop();
       mAuth.removeAuthStateListener(firebaseAuthListener);
    }
}
