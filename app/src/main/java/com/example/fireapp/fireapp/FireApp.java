package com.example.fireapp.fireapp;

import android.app.Application;
import android.content.Intent;

import com.google.firebase.FirebaseApp;
import com.google.firebase.database.FirebaseDatabase;
import com.squareup.picasso.OkHttpDownloader;
import com.squareup.picasso.Picasso;

/**
 * Created by RAYDBAN on 12/17/2017.
 */

public class FireApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
    //  FirebaseDatabase database = FirebaseDatabase.getInstance();
       /*  if(!FirebaseApp.getApps(this).isEmpty()){
           FirebaseDatabase.getInstance().setPersistenceEnabled(true);
       }

       /* Picasso.Builder builder = new Picasso.Builder(this);
        builder.downloader(new OkHttpDownloader(this, Integer.MAX_VALUE));
        Picasso built = builder.build();
        built.setIndicatorsEnabled(false);
        built.setLoggingEnabled(true);
        Picasso.setSingletonInstance(built);
*/
    }
}
