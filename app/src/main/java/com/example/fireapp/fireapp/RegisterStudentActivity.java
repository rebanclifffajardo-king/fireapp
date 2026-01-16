package com.example.fireapp.fireapp;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.support.annotation.NonNull;
import android.support.design.widget.CoordinatorLayout;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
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
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.HashMap;
import java.util.Map;

public class RegisterStudentActivity extends AppCompatActivity {
    private ImageButton mSelectImage;
    private static final int GALLERY_REQUEST = 1;
    private Uri mImageUri = null;
    private EditText txtname,txtaddress,txtemail,txtpass,txtschool,txttype,txtsection,txtyear;
    private Button btnreg;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private  FirebaseAuth.AuthStateListener firebaseAuthListener;
    private StorageReference mStorage;
    private ProgressDialog mProgress;

    private String[] type_list={"Elementary","High School"};
    private String[] grade_list={"Grade 1","Grade 2","Grade 3","Grade 4","Grade 5","Grade 6"};
    private String[] high_list={"Grade 7","Grade 8","Grade 9","Grade 10","Grade 11","Grade 12"};
    ArrayAdapter<String> spinner_grade;
    private CoordinatorLayout coordinatorLayout;

    private  String type;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_student);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Register Student");
        coordinatorLayout = (CoordinatorLayout) findViewById(R.id.coordinatorLayout);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference().child("Users");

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
        txtaddress=(EditText) findViewById(R.id.txttschool);
        txtemail=(EditText) findViewById(R.id.txtsemail);
        txtpass=(EditText) findViewById(R.id.txtspass);
        txtschool=(EditText) findViewById(R.id.txtsschool);

        type = "Elementary";

        final ArrayAdapter<String> spinner_type= new ArrayAdapter<String>(RegisterStudentActivity.this,android.R.layout.simple_spinner_dropdown_item, type_list);
        spinner_grade= new ArrayAdapter<String>(RegisterStudentActivity.this,android.R.layout.simple_spinner_dropdown_item, grade_list);


        txttype=(EditText) findViewById(R.id.txttype);
        txtsection=(EditText) findViewById(R.id.txtsection);
        txtyear=(EditText) findViewById(R.id.txtyear);



        txttype.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                // TODO Auto-generated method stub
                if(hasFocus)
                {
                    new AlertDialog.Builder(RegisterStudentActivity.this)
                            .setTitle("Choose Type")
                            .setAdapter(spinner_type, new DialogInterface.OnClickListener() {

                                public void onClick(DialogInterface dialog, int which) {
                                            txttype.setText(type_list[which].toString());
                                     type = type_list[which].toString();
                                    if(type.equals("Elementary")){
                                        txtyear.setHint("Grade Level");
                                        spinner_grade= new ArrayAdapter<String>(RegisterStudentActivity.this,android.R.layout.simple_spinner_dropdown_item, grade_list);
                                        txtyear.setText("");

                                    } else{
                                        txtyear.setHint("Grade Level");
                                        spinner_grade= new ArrayAdapter<String>(RegisterStudentActivity.this,android.R.layout.simple_spinner_dropdown_item, high_list);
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

                new AlertDialog.Builder(RegisterStudentActivity.this)
                        .setTitle("Choose Type")
                        .setAdapter(spinner_type, new DialogInterface.OnClickListener() {

                            public void onClick(DialogInterface dialog, int which) {
                                txttype.setText(type_list[which].toString());
                                type = type_list[which].toString();
                                if(type.equals("Elementary")){
                                    txtyear.setHint("Grade Level");
                                    spinner_grade= new ArrayAdapter<String>(RegisterStudentActivity.this,android.R.layout.simple_spinner_dropdown_item, grade_list);
                                    txtyear.setText("");

                                } else{
                                    txtyear.setHint("Grade Level");
                                    spinner_grade= new ArrayAdapter<String>(RegisterStudentActivity.this,android.R.layout.simple_spinner_dropdown_item, high_list);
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
                    new AlertDialog.Builder(RegisterStudentActivity.this)
                            .setTitle("Choose Level")
                            .setAdapter(spinner_grade, new DialogInterface.OnClickListener() {

                                public void onClick(DialogInterface dialog, int which) {
                                    if(type.equals("Elementary")){
                                        txtyear.setText(grade_list[which].toString());


                                    } else{
                                        txtyear.setHint("Grade Level");
                                        spinner_grade= new ArrayAdapter<String>(RegisterStudentActivity.this,android.R.layout.simple_spinner_dropdown_item, high_list);
                                        txtyear.setText("");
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

                new AlertDialog.Builder(RegisterStudentActivity.this)
                        .setTitle("Choose Level")
                        .setAdapter(spinner_grade, new DialogInterface.OnClickListener() {

                            public void onClick(DialogInterface dialog, int which) {

                                if(type.equals("Elementary")){
                                    txtyear.setText(grade_list[which].toString());


                                } else{
                                    txtyear.setHint("Grade Level");
                                    spinner_grade= new ArrayAdapter<String>(RegisterStudentActivity.this,android.R.layout.simple_spinner_dropdown_item, high_list);
                                    txtyear.setText("");
                                }


                                dialog.dismiss();
                            }
                        }).create().show();

            }

        });


        btnreg= (Button) findViewById(R.id.btnRegs);
        btnreg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startRegister();

            }
        });
    }
    private void sendVerificationEmail()
    {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        user.sendEmailVerification()
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            // email sent
                            // after email is sent just logout the user and finish this activity

                        }
                        else
                        {
                            // email not sent, so display message and restart the activity or do whatever you wish to do

                        }
                    }
                });
    }
    private void startRegister(){
        final  String name = txtname.getText().toString().trim();
        final String address = txtaddress.getText().toString().trim();
        final String email = txtemail.getText().toString().trim();
        final String password = txtpass.getText().toString().trim();
        final String school = txtschool.getText().toString().trim();
        final String year = txtyear.getText().toString().trim();
        final String section = txtsection.getText().toString().trim();
        final String type = txttype.getText().toString().trim();

        Query usernameQuery = FirebaseDatabase.getInstance().getReference().child("Users").orderByChild("email").equalTo(email);
        usernameQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.getChildrenCount()>0){
                    Toast.makeText(RegisterStudentActivity.this, "Choose a different email", Toast.LENGTH_SHORT).show();
                }else{
                    if(
                            !TextUtils.isEmpty(name)
                            && !TextUtils.isEmpty(address)
                            && !TextUtils.isEmpty(email)
                            && !TextUtils.isEmpty(password)
                            && !TextUtils.isEmpty(school)
                            && !TextUtils.isEmpty(year)
                            && !TextUtils.isEmpty(section)
                            && !TextUtils.isEmpty(type)
                            && mImageUri !=null
                            ){

                        mProgress.setMessage("Signing up...");
                        mProgress.show();
                        mAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener(RegisterStudentActivity.this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if(task.isSuccessful()){
                                    final String user_id = mAuth.getCurrentUser().getUid();
                                    final DatabaseReference current_user_db =mDatabase.child(user_id);

                                    final String name = txtname.getText().toString();
                                    final String address = txtaddress.getText().toString();
                                    final String email = txtemail.getText().toString();
                                    final String school = txtschool.getText().toString().trim();
                                    final String year = txtyear.getText().toString().trim();
                                    final String section = txtsection.getText().toString().trim();

                                    StorageReference filepath = mStorage.child("Blog_Images").child(mImageUri.getLastPathSegment());
                                    filepath.putFile(mImageUri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                                        @Override
                                        public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                                            final Uri downloadUrl = taskSnapshot.getDownloadUrl();

                                            DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Users");
                                            DatabaseReference message_root = root.child(user_id);
                                            Map<String,Object> map = new HashMap<String,Object>();
                                            map.put("email",email);
                                            map.put("type", "Student");
                                            map.put("name",name);
                                            map.put("image",downloadUrl.toString());
                                            map.put("address",address);
                                            map.put("school",school);
                                            map.put("password",password);
                                            map.put("yeartype",type);
                                            map.put("yearlevel",year);
                                            map.put("yearsection",section);
                                            message_root.updateChildren(map);
                                            mProgress.dismiss();
                                            DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialog, int choice) {
                                                    switch (choice) {
                                                        case DialogInterface.BUTTON_POSITIVE:
                                                            Intent mainintent = new Intent(RegisterStudentActivity.this, LoginForm.class);
                                                            mainintent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                                            startActivity(mainintent);
                                                            break;

                                                    }
                                                }
                                            };
                                            AlertDialog.Builder builder = new AlertDialog.Builder(RegisterStudentActivity.this);
                                            builder.setMessage("You successfully created a new account!")
                                                    .setPositiveButton("Continue", dialogClickListener).show();


                                            sendVerificationEmail();


                                        }
                                    });

                                }else{
                                    mProgress.dismiss();
                                    Toast.makeText(RegisterStudentActivity.this,"Sign in error. ", Toast.LENGTH_SHORT).show();

                                }
                            }
                        });
                    }else{
                        Toast.makeText(RegisterStudentActivity.this,"Empty Field/s!", Toast.LENGTH_SHORT).show();

                    }

                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }




    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // todo: goto back activity from here
                Intent intent = new Intent(RegisterStudentActivity.this, RegisterChoice.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
                return true;

            default:
                return super.onOptionsItemSelected(item);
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
}
