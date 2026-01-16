package com.example.fireapp.fireapp;

import android.app.ProgressDialog;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class Register extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private  FirebaseAuth.AuthStateListener firebaseAuthListener;

    private EditText txtname1,txtage1,txtsex1, txtemail1,txtpass1,txtusername;
    private Button btnreg;
    private ProgressDialog mProgress;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference().child("Users");

        mProgress=new ProgressDialog(this);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Register Account");
        txtemail1=(EditText) findViewById(R.id.txtremail);
        txtusername=(EditText) findViewById(R.id.txtusername);
        txtpass1=(EditText) findViewById(R.id.txtrpass);
        btnreg= (Button) findViewById(R.id.btnReg);
        txtname1=(EditText) findViewById(R.id.txtrname);
        txtsex1=(EditText) findViewById(R.id.txtrsex);
        txtage1=(EditText) findViewById(R.id.txtrage);
        btnreg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startRegister();

            }
        });
    }
    private void startRegister(){
        final  String username = txtusername.getText().toString().trim();
        final String email = txtemail1.getText().toString().trim();
        final String password = txtpass1.getText().toString().trim();
        Query usernameQuery = FirebaseDatabase.getInstance().getReference().child("Users").orderByChild("username").equalTo(username);
        usernameQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.getChildrenCount()>0){
                    Toast.makeText(Register.this, "Choose a different username", Toast.LENGTH_SHORT).show();
                }else{
                    mProgress.setMessage("Signing up...");
                    mProgress.show();
                    mAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener(Register.this, new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if(task.isSuccessful()){
                                String user_id = mAuth.getCurrentUser().getUid();
                                DatabaseReference current_user_db =mDatabase.child(user_id);

                                String name = txtname1.getText().toString();
                                String age = txtage1.getText().toString();
                                String sex = txtsex1.getText().toString();
                                current_user_db.child("name").setValue(name);
                                current_user_db.child("age").setValue(age);
                                current_user_db.child("sex").setValue(sex);
                                /*
                                Map newPost = new HashMap();
                                newPost.put("username",username);
                                newPost.put("name",name);
                                newPost.put("age",age);
                                newPost.put("sex",sex);

                                current_user_db.setValue(newPost);
                                */
                                mProgress.dismiss();
                                Intent mainintent = new Intent(Register.this, PostActivity.class);
                                mainintent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                startActivity(mainintent);
                            }else{
                                mProgress.dismiss();
                                Toast.makeText(Register.this,"Sign in error", Toast.LENGTH_SHORT).show();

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
}
