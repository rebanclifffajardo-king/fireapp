package com.example.fireapp.fireapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.WindowManager;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by RAYDBAN on 4/24/2018.
 */

public class Dialog extends Activity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final String childname = getIntent().getExtras().getString("childname");
        final  String parent = getIntent().getExtras().getString("parentid");
        final String childid = getIntent().getExtras().getString("childid");

        DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int choice) {
                switch (choice) {
                    case DialogInterface.BUTTON_POSITIVE:

                        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("alarm").child(parent);
                        DatabaseReference message_root = root.child(childid);
                        Map<String,Object> map2 = new HashMap<String,Object>();
                        map2.put("enabled",false);
                        message_root.updateChildren(map2);

                        Intent intent = new Intent(Dialog.this, NagivationActivity.class);
                        startActivity(intent);
                        break;

                }
            }
        };


        AlertDialog alert= new  AlertDialog.Builder(Dialog.this)
                .setMessage(childname + " has left the school before the scheduled time!")
                .setPositiveButton("CONFIRM", dialogClickListener).create();
        alert.show();

    }

}
