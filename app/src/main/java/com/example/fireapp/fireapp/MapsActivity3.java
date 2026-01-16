package com.example.fireapp.fireapp;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationListener;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.FragmentActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.firebase.geofire.GeoFire;
import com.firebase.geofire.GeoLocation;
import com.firebase.geofire.GeoQuery;
import com.firebase.geofire.GeoQueryEventListener;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class MapsActivity3 extends FragmentActivity implements OnMapReadyCallback, GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, com.google.android.gms.location.LocationListener {

    Button btnback;

    private GoogleMap mMap;
    GoogleApiClient mGoogleApiClient;
    Location mLastLocation;
    LocationRequest mLocationRequest;

    private FirebaseAuth.AuthStateListener mAuthListener;

    private String toDay,toTime,someoneTrackingYou,parent;
    private int hour,minute;
    private int year;
    private int month;
    private int day;
    private String[] trackUsers;
    private TextView txtinfo;
    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser;
    private String currentid;
    private DatabaseReference mDatabaseUser;
    private SharedPreferences sharedPreferences;
    private String mPost_key,parentname,parentimage,childfullname,myimage;
    private ArrayList<String> parentKeyList= new ArrayList<>();

    private GeoFire geoFire;

    private boolean  enabled, enabledHome,enteredSchool,leftSchool, reachHome;

    private int timeGivenMin,timeGivenMinAllow,timeGivenmin1;
    private String givenTime, notifStatusContent,notifStatusContent1,notifStatusContent2,timeHome24hr1,timeHome24hr2;

    private boolean  start,end,notifstart,notifend;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps2);
        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);


        mapFragment.getMapAsync(this);
        // mCurrentUser= mAuth.getCurrentUser();

        btnback=(Button) findViewById(R.id.btnback);
        txtinfo=(TextView) findViewById(R.id.txtinfo);
        //mAuth = FirebaseAuth.getInstance();
        currentid  =mAuth.getCurrentUser().getUid();
        // currentid  ="fPohk7gjZqXJprz2cZiyEJ2ckps2";

        setCurrentDateOnView();
        toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();

        getInfo();
        myParent();

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("driversAvailable");
        geoFire = new GeoFire(ref);

        btnback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MapsActivity3.this, NagivationActivity.class);
                startActivity(intent);
            }
        });
    }


    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Add a marker in Sydney and move the camera
        /*
        LatLng sydney = new LatLng(7.419501, 125.830934);
        mMap.addMarker(new MarkerOptions().position(sydney).title("Marker in Sydney"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 10.2f));
        */
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }


        mMap.setMyLocationEnabled(true);
        buildGoogleApiClient();

    }

    protected synchronized void buildGoogleApiClient() {
        mGoogleApiClient = new GoogleApiClient.Builder(this)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API)
                .build();
        mGoogleApiClient.connect();

    }



    @Override
    public void onLocationChanged(Location location) {
        mLastLocation = location;
        LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
        mMap.moveCamera(CameraUpdateFactory.newLatLng(latLng));
        mMap.animateCamera(CameraUpdateFactory.zoomTo(15.2f));

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("driversAvailable");
        geoFire = new GeoFire(ref);
        geoFire.setLocation(currentid, new GeoLocation(location.getLatitude(),location.getLongitude()));

        if(enabled) arrayMap(location);


        // displayDestinationMap();

        //    checkNotif1();


    }
    private void displayDestinationMap(){


        try{

            DatabaseReference mDatabaseOriginalRoute= FirebaseDatabase.getInstance().getReference().child("mapTime").child(currentid).child(toDay);
            mDatabaseOriginalRoute.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    if(dataSnapshot.exists()){
                        mMap.clear();
                        String dateKey = (String) dataSnapshot.getKey();
                        double departure_lat = (double) dataSnapshot.child("start/0").getValue();
                        double departure_lon = (double)  dataSnapshot.child("start/1").getValue();
                        double destination_lat = (double) dataSnapshot.child("end/0").getValue();
                        double destination_lon = (double)  dataSnapshot.child("end/1").getValue();

                        LatLng latLng = new LatLng(departure_lat,departure_lon);
                        MarkerOptions markerOptions = new MarkerOptions();
                        markerOptions.position(latLng);
                        markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_home)).title("HOME");
                        mMap.addMarker(markerOptions).showInfoWindow();
                        mMap.addCircle(new CircleOptions()
                                .center(latLng)
                                .radius(100)
                                .strokeColor(0x220000FF)
                                .fillColor(0x220000FF)
                                .strokeWidth(1.0f));


                        LatLng latLng1 = new LatLng(destination_lat,destination_lon);
                        MarkerOptions markerOptions1 = new MarkerOptions();
                        markerOptions1.position(latLng1);
                        markerOptions1.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_school)).title("SCHOOL");
                        mMap.addMarker(markerOptions1).showInfoWindow();
                        mMap.addCircle(new CircleOptions()
                                .center(latLng1)
                                .radius(100)
                                .strokeColor(Color.parseColor("#80ff0000"))
                                .fillColor(Color.parseColor("#80ff0000"))
                                .strokeWidth(1.0f));

                        checkNotif(latLng1);
                        checkNotif1(latLng);




                    }else{
                        Toast.makeText(MapsActivity3.this," Map route not found " , Toast.LENGTH_SHORT).show();

                    }



                }


                @Override
                public void onCancelled(DatabaseError databaseError) {
                }
            });
        } catch (Exception e){

        }

    }
    private void checkNotif(LatLng latLng){
        GeoQuery geoQuery = geoFire.queryAtLocation(new GeoLocation(latLng.latitude,latLng.longitude),0.1f);
        geoQuery.addGeoQueryEventListener(new GeoQueryEventListener() {
            @Override
            public void onKeyEntered(String key, GeoLocation location) {

                checkIfLatetoSchool();
                // checkIfLateOut();
                //checkIfLateOutHome();


            }

            @Override
            public void onKeyExited(String key) {
                checkgoOutSchool();



            }

            @Override
            public void onKeyMoved(String key, GeoLocation location) {
                //   Toast.makeText(MapsActivity3.this,"your child is moving through the school",Toast.LENGTH_SHORT).show();
                txtinfo.setText("you are moving through the school");
                //your child is moving through the school
            }

            @Override
            public void onGeoQueryReady() {
                //  Toast.makeText(MapsActivity3.this,"READY",Toast.LENGTH_SHORT).show();
                txtinfo.setText("gps ready");
            }

            @Override
            public void onGeoQueryError(DatabaseError error) {
                Log.e("Error",""+error);
            }
        });
    }

    private void checkNotif1(LatLng latLng){
        //0.5f = 0.5km = 500m

        ////Toast.makeText(MapsActivity2.this,"Found ", Toast.LENGTH_SHORT).show();
        GeoQuery geoQuery = geoFire.queryAtLocation(new GeoLocation(latLng.latitude,latLng.longitude),0.1f);
        geoQuery.addGeoQueryEventListener(new GeoQueryEventListener() {
            @Override
            public void onKeyEntered(String key, GeoLocation location) {
                //     Toast.makeText(MapsActivity3.this,"You entered home",Toast.LENGTH_SHORT).show();
                txtinfo.setText("You entered home");
                if(enabledHome)checkReachHome();
                ////Toast.makeText(MapsActivity2.this,"You entered school",Toast.LENGTH_SHORT).show();

                // Toast.makeText(MapsActivity3.this,"You entered home",Toast.LENGTH_SHORT).show();
                /*
                    DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif");
                    String temp_key  = root.push().getKey();
                    DatabaseReference message_root = root.child(temp_key);
                    Map<String,Object> map = new HashMap<String,Object>();
                    map.put("notif", "You entered home");
                    message_root.updateChildren(map);
               */
            }

            @Override
            public void onKeyExited(String key) {
                //  Toast.makeText(MapsActivity3.this,"You left home",Toast.LENGTH_SHORT).show();
                txtinfo.setText("You left home");
                    /*
                    DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif");
                    String temp_key  = root.push().getKey();
                    DatabaseReference message_root = root.child(temp_key);
                    Map<String,Object> map = new HashMap<String,Object>();
                    map.put("notif", "You leaved home");;
                    message_root.updateChildren(map);
                    //  //Toast.makeText(MapsActivity2.this,"You leave home ",Toast.LENGTH_SHORT).show();
                        */
            }

            @Override
            public void onKeyMoved(String key, GeoLocation location) {
                //your child is moving from your home
                //  Toast.makeText(MapsActivity3.this,"Your moving home",Toast.LENGTH_SHORT).show();
                txtinfo.setText("Your moving home");
            }

            @Override
            public void onGeoQueryReady() {
                //   Toast.makeText(MapsActivity3.this,"READY home",Toast.LENGTH_SHORT).show();
                txtinfo.setText("gps ready");
            }

            @Override
            public void onGeoQueryError(DatabaseError error) {
                Log.e("Error",""+error);
            }
        });





    }
    private void getInfo(){
        DatabaseReference mUser= FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
        mUser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    String name= (String) dataSnapshot.child("name").getValue();
                    myimage= (String) dataSnapshot.child("image").getValue();
                    childfullname = name;
                    studentTrackValue();

                }else{
                    Toast.makeText(MapsActivity3.this,"Cant get firstname", Toast.LENGTH_SHORT).show();

                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }
    private void studentTrackValue(){
        DatabaseReference mTrack= FirebaseDatabase.getInstance().getReference().child("studentStartTrack").child(toDay).child(currentid);
        mTrack.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    parent  =(String) dataSnapshot.child("parent").getValue();
                    enabled = (boolean) dataSnapshot.child("enabled").getValue();
                    String timeVal = (String) dataSnapshot.child("timeEnd").getValue();
                    String timeStartedVal = (String) dataSnapshot.child("timeStarted").getValue();
                    String timeAllowance= (String) dataSnapshot.child("timeAllowance").getValue();
                    timeHome24hr1= (String) dataSnapshot.child("timeHome24hr1").getValue();
                    timeHome24hr2= (String) dataSnapshot.child("timeHome24hr2").getValue();
                    timeGivenMin = Integer.parseInt(timeVal);
                    timeGivenMinAllow = Integer.parseInt(timeAllowance);
                    timeGivenmin1 = timeGivenMin+timeGivenMinAllow;
                    givenTime = timeStartedVal;
                    if(enabled){
                        displayDestinationMap();
                    }
                    if(!enabled){
                        enabledHome=false;
                    }

                }else{
                    //Toast.makeText(MapsActivity2.this,"No scheduled task today ", Toast.LENGTH_SHORT).show();

                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });
    }
    private void checkIfLatetoSchool(){
        if(!TextUtils.isEmpty(givenTime) ){

            SimpleDateFormat df = new SimpleDateFormat("HH:mm");
            Date date1 = null;
            try {
                date1 = df.parse(givenTime);
            } catch (ParseException e) {
                e.printStackTrace();
            }

            SimpleDateFormat df1 = new SimpleDateFormat("HH:mm");
            Date systemDate = Calendar.getInstance().getTime();
            String myDate =  df1.format(systemDate);
            Date date2 = null;
            try {
                date2 = df1.parse(myDate);
            } catch (ParseException e) {
                e.printStackTrace();
            }

            long millse = date2.getTime() - date1.getTime();
            long mills = Math.abs(millse);

            int Hours = (int) (mills/(1000 * 60 * 60));
            int Mins = (int) (mills/(1000*60)) % 60;
            long Secs = (int) (mills / 1000) % 60;
            int totMins =(Hours*60)+Mins;
            //  Toast.makeText(MapsActivity2.this,"totMins:"+totMins, Toast.LENGTH_SHORT).show();
            //  Toast.makeText(MapsActivity2.this,"timeLate:"+timeLate, Toast.LENGTH_SHORT).show();

            //  Toast.makeText(MapsActivity2.this,"schoolenteredTimeCheck:"+schoolenteredTimeCheck, Toast.LENGTH_SHORT).show();

            if(totMins>timeGivenmin1){
                int timeLate = totMins-timeGivenmin1;
                //  Toast.makeText(MapsActivity2.this,"timeLate:"+timeLate, Toast.LENGTH_SHORT).show();
                //notifStatusContent =" [ "+ timeLate+"mins. LATE ]";
                String addhour = "";
                if(Hours>0) addhour = Hours+" hr. & ";
                notifStatusContent =" [ "+addhour+ Mins+" min. LATE ]";

            }else{
                //Toast.makeText(MapsActivity2.this,"Still have time. minutes difference:"+Mins, Toast.LENGTH_SHORT).show();
                notifStatusContent ="";
            }


        }else{


            //Toast.makeText(MapsActivity2.this,"Time not yet initialized", Toast.LENGTH_SHORT).show();

        }
        setCurrentDateOnView();
        final String  toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
        final String toTime=(new StringBuilder().append(convert2digits(hour)).append(":").append(convert2digits(minute))).toString();
        final  String toTimeExact= (new StringBuilder().append(convert2digits(convert12hr(hour))).append(":").append(convert2digits(minute)).append(" ").append(checkAMPM(hour)).toString());

        final String contentFinal = childfullname+" entered school"+ " at "+toTimeExact+" "+toDay+ notifStatusContent;
        final String content = childfullname+" entered school"+ " at "+toTime+" "+toDay+ notifStatusContent;

        // Toast.makeText(MapsActivity3.this,"You entered school",Toast.LENGTH_SHORT).show();
        txtinfo.setText("You entered school");


        DatabaseReference mUser= FirebaseDatabase.getInstance().getReference().child("MyParent").child(currentid);
        mUser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String parentkey = (String) childSnapShot.getKey();
                        String parentname= (String) childSnapShot.child("parentname").getValue();
                       if(!enteredSchool){
                           DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("SuccessDestination").child(parentkey);
                           String temp_key  = root.push().getKey();
                           DatabaseReference message_root = root.child(temp_key);
                           Map<String,Object> map = new HashMap<String,Object>();
                           map.put("notif", "You entered school");
                           map.put("content",content);
                           map.put("content1",contentFinal);
                           map.put("date", toDay);
                           map.put("time", toTime);
                           map.put("time1", toTimeExact);
                           map.put("username",currentid);
                           map.put("name",childfullname);
                           map.put("image",myimage);
                           map.put("status","done");
                           message_root.updateChildren(map);

                           DatabaseReference rootNotif = FirebaseDatabase.getInstance().getReference().child("notif").child(parentkey);
                           String temp_keyNotif  = rootNotif.push().getKey();
                           DatabaseReference message_rootNotif = rootNotif.child(temp_keyNotif);
                           Map<String,Object> mapNotif = new HashMap<String,Object>();
                           mapNotif.put("notif", "You entered school");
                           message_rootNotif.updateChildren(mapNotif);

                           enteredSchool=true;
                       }


                    }

                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });





    }


    private  void checkgoOutSchool(){
        setCurrentDateOnView();
        toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
        toTime=(new StringBuilder().append(convert2digits(hour)).append(":").append(convert2digits(minute))).toString();
        if(!TextUtils.isEmpty(timeHome24hr1)){

            String status =isHourInInterval(toTime,timeHome24hr1,timeHome24hr2);

            if (status.equals("not yet happening")) {
                notifStatusContent1 = " TOO EARLY [ before the time set ]";
                DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("alarm").child(parent);
                DatabaseReference message_root = root.child(currentid);
                Map<String,Object> map2 = new HashMap<String,Object>();
                map2.put("enabled",true);
                map2.put("childname",childfullname);
                message_root.updateChildren(map2);


            }else if(status.equals("in range already")){
                notifStatusContent1 = "";
            }else if(status.equals("beyond time")){
                goOutSchoolLate();
            }
        }else{

        }


        setCurrentDateOnView();
        final String  toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
        final String toTime=(new StringBuilder().append(convert2digits(hour)).append(":").append(convert2digits(minute))).toString();
        final String toTimeExact= (new StringBuilder().append(convert2digits(convert12hr(hour))).append(":").append(convert2digits(minute)).append(" ").append(checkAMPM(hour)).toString());

        final String contentFinal = childfullname+" left school"+ " at "+toTimeExact+" "+toDay+ notifStatusContent1;
        final String content = childfullname+" left school"+ " at "+toTime+" "+toDay+ notifStatusContent1;

        //  Toast.makeText(MapsActivity3.this,"You leave school",Toast.LENGTH_SHORT).show();
        txtinfo.setText("You leave school");

        DatabaseReference mUser= FirebaseDatabase.getInstance().getReference().child("MyParent").child(currentid);
        mUser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String parentkey = (String) childSnapShot.getKey();
                        String parentname= (String) childSnapShot.child("parentname").getValue();
                        if(!leftSchool){
                            DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("SuccessDestination").child(parentkey);
                            String temp_key  = root.push().getKey();
                            DatabaseReference message_root = root.child(temp_key);
                            Map<String,Object> map = new HashMap<String,Object>();
                            map.put("notif", "You left school");;
                            map.put("content",content);
                            map.put("content1",contentFinal);
                            map.put("date", toDay);
                            map.put("time", toTime);
                            map.put("time1", toTimeExact);
                            map.put("username",currentid);
                            map.put("name",childfullname);
                            map.put("image",myimage);
                            map.put("status","done");
                            message_root.updateChildren(map);



                            DatabaseReference rootNotif = FirebaseDatabase.getInstance().getReference().child("notif").child(parentkey);
                            String temp_keyNotif  = rootNotif.push().getKey();
                            DatabaseReference message_rootNotif = rootNotif.child(temp_keyNotif);
                            Map<String,Object> mapNotif = new HashMap<String,Object>();
                            mapNotif.put("notif", "You left school");
                            message_rootNotif.updateChildren(mapNotif);

                            leftSchool=true;
                        }


                        // notif(parentname);
                    }

                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });









        enabledHome=true;
    }
    private void notif(String parent){
        DatabaseReference rootNotif = FirebaseDatabase.getInstance().getReference().child("notif").child(parent);
        String temp_keyNotif  = rootNotif.push().getKey();
        DatabaseReference message_rootNotif = rootNotif.child(temp_keyNotif);
        Map<String,Object> mapNotif = new HashMap<String,Object>();
        mapNotif.put("notif", "1");
        message_rootNotif.updateChildren(mapNotif);
    }

    private  void checkReachHome(){
        setCurrentDateOnView();
        toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
        toTime=(new StringBuilder().append(convert2digits(hour)).append(":").append(convert2digits(minute))).toString();
        if(!TextUtils.isEmpty(timeHome24hr1)){

            String status =isHourInInterval(toTime,timeHome24hr1,timeHome24hr2);
            //    Toast.makeText(MapsActivity2.this,"homeenteredTimeCheck"+homeenteredTimeCheck, Toast.LENGTH_SHORT).show();

            if (status.equals("not yet happening")) {
                notifStatusContent2 = " TOO EARLY [ before the time set ]";
            }else if(status.equals("in range already")){
                notifStatusContent2 = "";
            }else if(status.equals("beyond time")){
                gohomeifLate();
            }
        }else{
            Toast.makeText(MapsActivity3.this,"timeHome24hr1 is empty in checkOutHome", Toast.LENGTH_SHORT).show();


        }

        setCurrentDateOnView();
        final String  toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
        final  String toTime=(new StringBuilder().append(convert2digits(hour)).append(":").append(convert2digits(minute))).toString();
        final  String toTimeExact= (new StringBuilder().append(convert2digits(convert12hr(hour))).append(":").append(convert2digits(minute)).append(" ").append(checkAMPM(hour)).toString());

        final  String contentFinal = childfullname+" reach home"+ " at "+toTimeExact+" "+toDay+ notifStatusContent2;
        final  String content = childfullname+" reach home"+ " at "+toTime+" "+toDay+ notifStatusContent2;

        //  Toast.makeText(MapsActivity3.this,"You reach home",Toast.LENGTH_SHORT).show();
        txtinfo.setText("You reach home");



        DatabaseReference mUser= FirebaseDatabase.getInstance().getReference().child("MyParent").child(currentid);
        mUser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String parentkey = (String) childSnapShot.getKey();
                        String parentname= (String) childSnapShot.child("parentname").getValue();
                        if(!reachHome){
                            DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("SuccessDestination").child(parentkey);
                            String temp_key  = root.push().getKey();
                            DatabaseReference message_root = root.child(temp_key);
                            Map<String,Object> map = new HashMap<String,Object>();
                            map.put("notif", "You reach home");
                            map.put("content",content);
                            map.put("content1",contentFinal);
                            map.put("date", toDay);
                            map.put("time", toTime);
                            map.put("time1", toTimeExact);
                            map.put("username",currentid);
                            map.put("name",childfullname);
                            map.put("image",myimage);
                            map.put("status","done");
                            message_root.updateChildren(map);

                            DatabaseReference rootNotif = FirebaseDatabase.getInstance().getReference().child("notif").child(parentkey);
                            String temp_keyNotif  = rootNotif.push().getKey();
                            DatabaseReference message_rootNotif = rootNotif.child(temp_keyNotif);
                            Map<String,Object> mapNotif = new HashMap<String,Object>();
                            mapNotif.put("notif","You reach home");
                            message_rootNotif.updateChildren(mapNotif);
                            reachHome=true;
                            stopTracking();
                        }

                    }

                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });













    }

    private void  stopTracking(){
        setCurrentDateOnView();

        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("studentStartTrack").child(toDay);
        DatabaseReference message_root = root.child(currentid);
        Map<String,Object> map2 = new HashMap<String,Object>();
        map2.put("enabled",false);

        message_root.updateChildren(map2);

        updateTrackMap();
    }
    private void  updateTrackMap(){
        setCurrentDateOnView();
        final String  toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();

        for(final String parentkey : parentKeyList){
            DatabaseReference mUser= FirebaseDatabase.getInstance().getReference().child("trackMap").child(parentkey).child(currentid);
            mUser.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    if(dataSnapshot.exists()){

                        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                            String trackMapKey = (String) childSnapShot.getKey();
                            String trackMapDate= (String) childSnapShot.child("date").getValue();
                            if(trackMapDate.equals(toDay)){
                                DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("trackMap").child(parentkey);
                                DatabaseReference message_root = root.child(currentid).child(trackMapKey);
                                Map<String,Object> map2 = new HashMap<String,Object>();
                                map2.put("status","done");

                                message_root.updateChildren(map2);
                            }
                        }

                    }
                }
                @Override
                public void onCancelled(DatabaseError databaseError) {

                }
            });
        }


    }






    private void goOutSchoolLate(){
        if(!TextUtils.isEmpty(timeHome24hr2) ){

            SimpleDateFormat df = new SimpleDateFormat("HH:mm");
            Date date1 = null;
            try {
                date1 = df.parse(timeHome24hr2);
            } catch (ParseException e) {
                e.printStackTrace();
            }

            SimpleDateFormat df1 = new SimpleDateFormat("HH:mm");
            Date systemDate = Calendar.getInstance().getTime();
            String myDate =  df1.format(systemDate);
            Date date2 = null;
            try {
                date2 = df1.parse(myDate);
            } catch (ParseException e) {
                e.printStackTrace();
            }

            long millse = date2.getTime() - date1.getTime();
            long mills = Math.abs(millse);

            int Hours = (int) (mills/(1000 * 60 * 60));
            int Mins = (int) (mills/(1000*60)) % 60;
            long Secs = (int) (mills / 1000) % 60;
            int totMins =(Hours*60)+Mins;
            if(totMins>0){

                // //Toast.makeText(MapsActivity2.this,"leave school timeLate:"+Mins, Toast.LENGTH_SHORT).show();
                String addhour = "";
                if(Hours>0) addhour = Hours+" hr. & ";
                notifStatusContent1 =" [ "+addhour+ Mins+" min. LATE ]";
                //   notifStatusContent1 =" [ "+ Mins+"mins. LATE ]";
            }else{
                //   //Toast.makeText(MapsActivity2.this,"Still have time to leave school minutes difference:"+Mins, Toast.LENGTH_SHORT).show();

            }


        }else{


            //  //Toast.makeText(MapsActivity2.this,"Time not yet initialized", Toast.LENGTH_SHORT).show();

        }



    }

    private void gohomeifLate(){
        //     Toast.makeText(MapsActivity2.this,"timeHome24hr2 "+timeHome24hr2, Toast.LENGTH_SHORT).show();

        if(!TextUtils.isEmpty(timeHome24hr2) ){

            SimpleDateFormat df = new SimpleDateFormat("HH:mm");
            Date date1 = null;
            try {
                date1 = df.parse(timeHome24hr2);
            } catch (ParseException e) {
                e.printStackTrace();
            }

            SimpleDateFormat df1 = new SimpleDateFormat("HH:mm");
            Date systemDate = Calendar.getInstance().getTime();
            String myDate =  df1.format(systemDate);
            Date date2 = null;
            try {
                date2 = df1.parse(myDate);
            } catch (ParseException e) {
                e.printStackTrace();
            }

            long millse = date2.getTime() - date1.getTime();
            long mills = Math.abs(millse);

            int Hours = (int) (mills/(1000 * 60 * 60));
            int Mins = (int) (mills/(1000*60)) % 60;
            long Secs = (int) (mills / 1000) % 60;
            int totMins =(Hours*60)+Mins;


            if(totMins>0){

                // Toast.makeText(MapsActivity2.this,"arrived home timeLate:"+totMins, Toast.LENGTH_SHORT).show();
                String addhour = "";
                if(Hours>0) addhour = Hours+" hr. & ";
                notifStatusContent2 =" [ "+addhour+ Mins+" min. LATE ]";

            }else{
                // Toast.makeText(MapsActivity2.this,"Still have time to go home minutes difference:"+Mins, Toast.LENGTH_SHORT).show();

            }


        }else{

            Toast.makeText(MapsActivity3.this,"Time not yet initialized", Toast.LENGTH_SHORT).show();

        }



    }
    private void arrayMap( Location location){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("arrayMap").child(currentid).child(toDay);
        String temp_key  = root.push().getKey();
        DatabaseReference message_root = root.child(temp_key);
        Map<String,Object> map = new HashMap<String,Object>();
        map.put("0", location.getLatitude());;
        map.put("1",location.getLongitude());
        message_root.updateChildren(map);

    }
    private void myParent(){
        DatabaseReference mUser= FirebaseDatabase.getInstance().getReference().child("MyParent").child(currentid);
        mUser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    int count = (int) dataSnapshot.getChildrenCount();
                    trackUsers =new String[count];
                    int x =0;
                    parentKeyList.clear();
                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String parentkey = (String) childSnapShot.getKey();
                        String parentname= (String) childSnapShot.child("parentname").getValue();
                        //   Toast.makeText(MapsActivity2.this,"parentkey " +parentkey, Toast.LENGTH_SHORT).show();
                        parentKeyList.add(parentkey);
                        trackUsers[x]=parentkey;
                        x++;
                    }


                }else{
                    //  Toast.makeText(MapsActivity3.this,"Cant get firstname", Toast.LENGTH_SHORT).show();

                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }
    public static String isHourInInterval(String target, String start, String end) {

        if ((target.compareTo(end) > 0)){
            return "beyond time";
        }
        else{
            if(((target.compareTo(start) >= 0) && (target.compareTo(end) <= 0))){
                return "in range already";
            }else{
                return "not yet happening";
            }

        }

    }
    public void setCurrentDateOnView() {

        final Calendar c = Calendar.getInstance();
        year = c.get(Calendar.YEAR);
        month = c.get(Calendar.MONTH);
        day = c.get(Calendar.DAY_OF_MONTH);
        hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        minute = Calendar.getInstance().get(Calendar.MINUTE);



    }
    private static String pad(int c) {
        if (c >= 10)
            return String.valueOf(c);
        else
            return "0" + String.valueOf(c);
    }
    private int convert12hr(int selectedHour){
        int cvrtdHr = 0;
        if(selectedHour > 12) {
            cvrtdHr = selectedHour -12;
        } else {
            cvrtdHr = selectedHour;
        }
        return cvrtdHr;
    }
    private String convert2digits(int time){
        String cvrtdHr ="";
        if(time < 10) {
            cvrtdHr = "0"+time;
        } else {
            cvrtdHr =String.valueOf(time) ;
        }
        return cvrtdHr;
    }
    private String checkAMPM(int hourOfDay){
        String AM_PM = "AM";
        if(hourOfDay < 12) {
            AM_PM = "AM";
        } else {
            AM_PM = "PM";
        }
        return AM_PM;
    }
    @Override
    public void onConnected(@Nullable Bundle bundle) {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(5000);
        mLocationRequest.setFastestInterval(5000);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleApiClient, mLocationRequest, this);

    }

    @Override
    public void onConnectionSuspended(int i) {

    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    @Override
    protected void onStop() {
        super.onStop();


    }
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(MapsActivity3.this, NagivationActivity.class);
        startActivity(intent);

    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent intent = new Intent(MapsActivity3.this, NagivationActivity.class);
                startActivity(intent);
            default:
                return super.onOptionsItemSelected(item);
        }

    }

}
