package com.example.fireapp.fireapp;

import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Toast;

public class RegisterChoice extends AppCompatActivity {
    private RadioGroup radioGroup;
    private RadioButton radioButton;
    private Button btnNext;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_choice);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Register Account");

        radioGroup = (RadioGroup) findViewById(R.id.radioGrpChoice);
        btnNext = (Button) findViewById(R.id.btnchoice);
        btnNext.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {

                // get selected radio button from radioGroup
                int selectedId = radioGroup.getCheckedRadioButtonId();

                // find the radiobutton by returned id
                radioButton = (RadioButton) findViewById(selectedId);
                 String selectedradio= radioButton.getText().toString();
            if(selectedradio.equals("Student")){
                Intent intent = new Intent(RegisterChoice.this, RegisterStudentActivity.class);
                startActivity(intent);
            }else  if(selectedradio.equals("Parent or Guardian")){
                Intent intent = new Intent(RegisterChoice.this, RegisterParentActivity.class);
                startActivity(intent);
            }else{
                Intent intent = new Intent(RegisterChoice.this, RegisterTeacherActivity.class);
                startActivity(intent);
            }

              //  Toast.makeText(RegisterChoice.this, radioButton.getText(), Toast.LENGTH_SHORT).show();

            }

        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // todo: goto back activity from here
                Intent intent = new Intent(RegisterChoice.this, LoginForm.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }

    }
}
