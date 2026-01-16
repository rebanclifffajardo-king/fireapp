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
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class MapsActivity2 extends FragmentActivity implements OnMapReadyCallback, GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, com.google.android.gms.location.LocationListener {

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

    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser;
    private String currentid;
    private DatabaseReference mDatabaseUser;
    private SharedPreferences sharedPreferences;
    private String mPost_key,parentname,parentimage,childfullname;

    private GeoFire geoFire;

    private LatLng destinationLoc;
    private  LatLng departureLoc;
    private boolean trackAllow,isbeyond,ischecktimediff,ischecktimediffHome;
    private boolean  start,end,notifstart,notifend,enabled, schoolenteredTimeCheck,schoolleaveTimeCheck,homeenteredTimeCheck;

    private int timeGivenMin,timeGivenMinAllow,timeGivenmin1;
    private String givenTime, notifStatusContent,notifStatusContent1,notifStatusContent2,timeHome24hr1,timeHome24hr2;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps2);
        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);


        mapFragment.getMapAsync(this);
        // mCurrentUser= mAuth.getCurrentUser();
        // currentid =  mAuth.getCurrentUser().getUid();
        btnback=(Button) findViewById(R.id.btnback);

        sharedPreferences = getSharedPreferences("MyPref", Context.MODE_PRIVATE);
        if (sharedPreferences.contains("someoneTrackingYou")) {
            parent =sharedPreferences.getString("someoneTrackingYou", "");


        }



        mAuth = FirebaseAuth.getInstance();
        currentid  =mAuth.getCurrentUser().getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("driversAvailable");
        geoFire = new GeoFire(ref);
        enabled=true;
        notifStatusContent="";
        notifStatusContent1="";
        notifStatusContent2="";
        childfullname="";
        getInfo();
        changeValues();


        myParent();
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


        //displayDestinationMap();

        setCurrentDateOnView();
        AllowedTrackToday();
        btnback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MapsActivity2.this, NagivationActivity.class);
                startActivity(intent);
            }
        });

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
        //    //Toast.makeText(MapsActivity2.this,"LAT:"+location.getLatitude()+"LONG:"+location.getLongitude(),Toast.LENGTH_SHORT).show();
        // mMap.addMarker(new MarkerOptions().position(latLng).title("You are here"));
        mMap.moveCamera(CameraUpdateFactory.newLatLng(latLng));
        mMap.animateCamera(CameraUpdateFactory.zoomTo(15.2f));
        String user_id = currentid;
        geoFire.setLocation(user_id, new GeoLocation(location.getLatitude(),location.getLongitude()));

        myParent();

        //  setCurrentDateOnView();
        // AllowedTrackToday();
        if(enabled){
            changeValues();
            changeValue1();
            checkDepartureLocationStatus();
            checkDistinationLocationStatus();
            arrayMap(location);
        }



    }
    private void arrayMap(final Location location){
        DatabaseReference mDatabaseUser= FirebaseDatabase.getInstance().getReference().child("arrayMap").child(currentid).child(toDay);
        final DatabaseReference newPost = mDatabaseUser.push();

        mDatabaseUser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                newPost.child("0").setValue(location.getLatitude());
                newPost.child("1").setValue(location.getLongitude());

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }
    private void changeValues(){

        DatabaseReference mTrack= FirebaseDatabase.getInstance().getReference().child("track").child(currentid);
        mTrack.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    notifstart = (boolean) dataSnapshot.child("notifstart").getValue();
                    notifend = (boolean) dataSnapshot.child("notifend").getValue();
                    start = (boolean) dataSnapshot.child("start").getValue();
                    end = (boolean) dataSnapshot.child("end").getValue();

                    //  //Toast.makeText(MapsActivity2.this,"notifstart "+notifstart+" notifend "+notifend+" start "+start+" end "+end, Toast.LENGTH_SHORT).show();



                }else{
                    //Toast.makeText(MapsActivity2.this,"No yet set track privilege to user for today.", Toast.LENGTH_SHORT).show();

                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });

    }
    private void addNotifSchoolEntered(String content){

        setCurrentDateOnView();
        String toTimeExact= (new StringBuilder().append(convert2digits(convert12hr(hour))).append(":").append(convert2digits(minute)).append(" ").append(checkAMPM(hour)).toString());
        String contentFinal = content+ "at "+toTimeExact+" "+toDay+ notifStatusContent;

        int x=0;
        myParent();
        while(x<trackUsers.length){
            DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("SuccessDestination").child(trackUsers[x]);
            String temp_key  = root.push().getKey();
            DatabaseReference message_root = root.child(temp_key);
            Map<String,Object> map2 = new HashMap<String,Object>();
            map2.put("content",content);
            map2.put("content1",contentFinal);
            map2.put("date", toDay);
            map2.put("time", toTime);
            map2.put("time1", toTimeExact);
            map2.put("username",currentid);
            map2.put("name",childfullname);
            map2.put("status","done");
            message_root.updateChildren(map2);
            x++;
        }




    }
    private void addNotifSchoolLeave(String content){
        setCurrentDateOnView();
        String toTimeExact= (new StringBuilder().append(convert2digits(convert12hr(hour))).append(":").append(convert2digits(minute)).append(" ").append(checkAMPM(hour)).toString());
        String contentFinal = content+ "at "+toTimeExact+" "+toDay+ notifStatusContent1;

        int x=0;
        myParent();
        if(notifend){
        while(x<trackUsers.length){

                DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("SuccessDestination").child(trackUsers[x]);
                String temp_key  = root.push().getKey();
                DatabaseReference message_root = root.child(temp_key);
                Map<String,Object> map2 = new HashMap<String,Object>();
                map2.put("content",content);
                map2.put("content1",contentFinal);
                map2.put("date", toDay);
                map2.put("time", toTime);
                map2.put("time1", toTimeExact);
                map2.put("username",currentid);
                map2.put("name",childfullname);
                map2.put("status","done");
                message_root.updateChildren(map2);
                x++;


            }
        }

        DatabaseReference root1 = FirebaseDatabase.getInstance().getReference().child("track");
        DatabaseReference message_root1 = root1.child(currentid);
        Map<String,Object> map3 = new HashMap<String,Object>();
        map3.put("start",false);
        map3.put("end",true);
        map3.put("notifstart", true);
        map3.put("notifend", false);
        message_root1.updateChildren(map3);

    }
    private void addNotifHomeEntered(String content){
        setCurrentDateOnView();
        String toTimeExact= (new StringBuilder().append(convert2digits(convert12hr(hour))).append(":").append(convert2digits(minute)).append(" ").append(checkAMPM(hour)).toString());

        String contentFinal = content+ "at "+toTimeExact+" "+toDay+ notifStatusContent2;

        int x=0;
        myParent();
        while(x<trackUsers.length){
            DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("SuccessDestination").child(trackUsers[x]);
            String temp_key  = root.push().getKey();
            DatabaseReference message_root = root.child(temp_key);
            Map<String,Object> map2 = new HashMap<String,Object>();
            map2.put("content",content);
            map2.put("content1",contentFinal);
            map2.put("date", toDay);
            map2.put("time", toTime);
            map2.put("time1", toTimeExact);
            map2.put("username",currentid);
            map2.put("name",childfullname);
            map2.put("status","done");
            message_root.updateChildren(map2);
            x++;
        }


        DatabaseReference root1 = FirebaseDatabase.getInstance().getReference().child("track");
        DatabaseReference message_root1 = root1.child(currentid);
        Map<String,Object> map3 = new HashMap<String,Object>();
        map3.put("start",false);
        map3.put("end",false);
        map3.put("notifstart", false);
        map3.put("notifend", false);
        message_root1.updateChildren(map3);
        stopTracking();

    }
    private void displayDestinationMap(){


        try{
            DatabaseReference mDatabaseOriginalRoute= FirebaseDatabase.getInstance().getReference().child("mapTime").child(currentid).child(toDay);
            mDatabaseOriginalRoute.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    if(dataSnapshot.exists()){
                        String dateKey = (String) dataSnapshot.getKey();
                        //  //Toast.makeText(MapsActivity2.this,"dateKey " +dateKey, Toast.LENGTH_SHORT).show();

                        Double departure_lat = (Double) dataSnapshot.child("start/0").getValue();
                        Double departure_lon = (Double)  dataSnapshot.child("start/1").getValue();
                        Double destination_lat = (Double) dataSnapshot.child("end/0").getValue();
                        Double destination_lon = (Double)  dataSnapshot.child("end/1").getValue();

                        departureLoc= new LatLng(departure_lat,departure_lon);
                        destinationLoc= new LatLng(destination_lat,destination_lon);

                        MarkerOptions markerOptions = new MarkerOptions();
                        markerOptions.position(departureLoc);
                        markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)).title("Departure");
                        mMap.addMarker(markerOptions).showInfoWindow();
                        mMap.addCircle(new CircleOptions()
                                .center(departureLoc)
                                .radius(100)
                                .strokeColor(0x220000FF)
                                .fillColor(0x220000FF)
                                .strokeWidth(1.0f));

                        //0.5f = 0.5km = 500m
                        MarkerOptions markerOptions1 = new MarkerOptions();
                        markerOptions1.position(destinationLoc);
                        markerOptions1.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)).title("Arrival");
                        mMap.addMarker(markerOptions1).showInfoWindow();
                        mMap.addCircle(new CircleOptions()
                                .center(destinationLoc)
                                .radius(200)
                                .strokeColor(Color.parseColor("#80ff0000"))
                                .fillColor(Color.parseColor("#80ff0000"))
                                .strokeWidth(1.0f));
                        //0.5f = 0.5km = 500m


                        mMap.moveCamera(CameraUpdateFactory.newLatLng(departureLoc));
                        mMap.animateCamera(CameraUpdateFactory.zoomTo(15.2f));


                        checkDepartureLocationStatus();
                        checkDistinationLocationStatus();

                    }else{
                        //Toast.makeText(MapsActivity2.this," Map route not found " , Toast.LENGTH_SHORT).show();

                    }



                }


                @Override
                public void onCancelled(DatabaseError databaseError) {
                }
            });
        } catch (Exception e){

        }



    }
    private void changeValue1(){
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
                    // //Toast.makeText(MapsActivity2.this,"givenTime:"+givenTime+"timeGivenMin:"+timeGivenMin+"timeGivenMinAllow:"+timeGivenMinAllow+"timeGivenmin1 "+timeGivenmin1, Toast.LENGTH_SHORT).show();
                    checkIfLate();
                    checkIfLateOut();
                    checkIfLateOutHome();
                }else{
                    //Toast.makeText(MapsActivity2.this,"No scheduled task today ", Toast.LENGTH_SHORT).show();

                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });
    }
    private void  AllowedTrackToday(){
        setCurrentDateOnView();
        ////Toast.makeText(MapsActivity2.this," allowed to track at "+toDay , Toast.LENGTH_SHORT).show();

        if(enabled) displayDestinationMap();
        else{
            //Toast.makeText(MapsActivity2.this,"No scheduled task today ", Toast.LENGTH_SHORT).show();

        }

    }
    private void  stopTracking(){
        setCurrentDateOnView();

        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("studentStartTrack").child(toDay);
        DatabaseReference message_root = root.child(currentid);
        Map<String,Object> map2 = new HashMap<String,Object>();
        map2.put("enabled",false);
        message_root.updateChildren(map2);

    }
    private void  allowedStartNotifSchool(){
        checkIfLate();
        if(notifstart && schoolenteredTimeCheck){
            addNotifSchoolEntered("Your child ["+childfullname+"] successfully arrived in school ");
            DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("track");
            DatabaseReference message_root = root.child(currentid);
            Map<String,Object> map2 = new HashMap<String,Object>();
            map2.put("start",true);
            map2.put("end",false);
            map2.put("notifstart", false);
            map2.put("notifend", true);
            message_root.updateChildren(map2);


        } else{
            checkIfLate();
            // //Toast.makeText(MapsActivity2.this,"No yet set track privilege to user.", Toast.LENGTH_SHORT).show();

        }

    }
    private void  allowedStartNotifHome(){
        checkOutHome();
        // Toast.makeText(MapsActivity2.this,"end:"+end+" homeenteredTimeCheck"+true, Toast.LENGTH_SHORT).show();
        if(end && homeenteredTimeCheck) {
            //Toast.makeText(MapsActivity2.this,"Displaying to addNotifHomeEntered", Toast.LENGTH_SHORT).show();

            addNotifHomeEntered("Your child ["+childfullname+"] successfully arrived in your home ");


        }else{
            // //Toast.makeText(MapsActivity2.this,"No yet set track privilege to user.", Toast.LENGTH_SHORT).show();
            checkOutHome();
        }

    }
    private void  allowedEndNotifSchool(){
        checkOutSchool();
        if(notifend && schoolleaveTimeCheck) {

            addNotifSchoolLeave("Your child ["+childfullname+"] leave the school ");


        }else{
            //   //Toast.makeText(MapsActivity2.this,"No yet set track privilege to user.", Toast.LENGTH_SHORT).show();
            checkOutSchool();
        }
    }
    private void checkDistinationLocationStatus(){
        //0.5f = 0.5km = 500m
        if(destinationLoc!=null){
            ////Toast.makeText(MapsActivity2.this,"Found ", Toast.LENGTH_SHORT).show();

            if(start ){
                //   //Toast.makeText(MapsActivity2.this,"Found start "+start, Toast.LENGTH_SHORT).show();
                GeoQuery geoQuery = geoFire.queryAtLocation(new GeoLocation(destinationLoc.latitude,destinationLoc.longitude),0.2f);
                geoQuery.addGeoQueryEventListener(new GeoQueryEventListener() {
                    @Override
                    public void onKeyEntered(String key, GeoLocation location) {

                        ////Toast.makeText(MapsActivity2.this,"You entered school",Toast.LENGTH_SHORT).show();
                        allowedStartNotifSchool();
                        //start,end,notifstart,notifend

                    }

                    @Override
                    public void onKeyExited(String key) {

                        //  //Toast.makeText(MapsActivity2.this,"You leave school",Toast.LENGTH_SHORT).show();
                        allowedEndNotifSchool();

                        //your child leave the school
                    }

                    @Override
                    public void onKeyMoved(String key, GeoLocation location) {
                        //your child is moving through the school
                    }

                    @Override
                    public void onGeoQueryReady() {

                    }

                    @Override
                    public void onGeoQueryError(DatabaseError error) {
                        Log.e("Error",""+error);
                    }
                });
            } else{
                ////Toast.makeText(MapsActivity2.this,"No yet set track privilege to user. ", Toast.LENGTH_SHORT).show();

            }

        }else{
            // //Toast.makeText(MapsActivity2.this,"end location from database not found " , Toast.LENGTH_SHORT).show();

        }



    }
    private void checkDepartureLocationStatus(){
        //0.5f = 0.5km = 500m
        if(departureLoc!=null){
            // //Toast.makeText(MapsActivity2.this,"checkDepartureLocationStatus end"+end,Toast.LENGTH_SHORT).show();

            if(end){
                GeoQuery geoQuery = geoFire.queryAtLocation(new GeoLocation(departureLoc.latitude,departureLoc.longitude),0.1f);
                geoQuery.addGeoQueryEventListener(new GeoQueryEventListener() {
                    @Override
                    public void onKeyEntered(String key, GeoLocation location) {

                        ////Toast.makeText(MapsActivity2.this,"You entered school",Toast.LENGTH_SHORT).show();

                        Toast.makeText(MapsActivity2.this,"You entered home",Toast.LENGTH_SHORT).show();
                        //your child entered your home
                        allowedStartNotifHome();
                        //start,end,notifstart,notifend

                    }

                    @Override
                    public void onKeyExited(String key) {
                        //  //Toast.makeText(MapsActivity2.this,"You leave home ",Toast.LENGTH_SHORT).show();

                    }

                    @Override
                    public void onKeyMoved(String key, GeoLocation location) {
                        //your child is moving from your home
                    }

                    @Override
                    public void onGeoQueryReady() {

                    }

                    @Override
                    public void onGeoQueryError(DatabaseError error) {
                        Log.e("Error",""+error);
                    }
                });

            }



        }else{
            // //Toast.makeText(MapsActivity2.this,"start location from database not found " , Toast.LENGTH_SHORT).show();

        }



    }
    private  void checkOutSchool(){
        setCurrentDateOnView();
        toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
        toTime=(new StringBuilder().append(convert2digits(hour)).append(":").append(convert2digits(minute))).toString();
        if(!TextUtils.isEmpty(timeHome24hr1)){

            String status =isHourInInterval(toTime,timeHome24hr1,timeHome24hr2);
            schoolleaveTimeCheck=true;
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
                checkIfLateOut();
            }
        }else{
            changeValue1();
        }



    }
    private  void checkOutHome(){
        setCurrentDateOnView();
        toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
        toTime=(new StringBuilder().append(convert2digits(hour)).append(":").append(convert2digits(minute))).toString();
        if(!TextUtils.isEmpty(timeHome24hr1)){
            homeenteredTimeCheck=true;
            String status =isHourInInterval(toTime,timeHome24hr1,timeHome24hr2);
            //    Toast.makeText(MapsActivity2.this,"homeenteredTimeCheck"+homeenteredTimeCheck, Toast.LENGTH_SHORT).show();

            if (status.equals("not yet happening")) {
                notifStatusContent2 = " TOO EARLY [ before the time set ]";
            }else if(status.equals("in range already")){
                notifStatusContent2 = "";
            }else if(status.equals("beyond time")){
                checkIfLateOutHome();
            }
        }else{
            Toast.makeText(MapsActivity2.this,"timeHome24hr1 is empty in checkOutHome", Toast.LENGTH_SHORT).show();

            changeValue1();
        }



    }
    private void checkIfLateOutHome(){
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
            changeValue1();

            Toast.makeText(MapsActivity2.this,"Time not yet initialized", Toast.LENGTH_SHORT).show();

        }



    }
    private void checkIfLateOut(){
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
            changeValue1();

            //  //Toast.makeText(MapsActivity2.this,"Time not yet initialized", Toast.LENGTH_SHORT).show();

        }



    }
    private void checkIfLate(){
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

            schoolenteredTimeCheck=true;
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
            changeValue1();

            //Toast.makeText(MapsActivity2.this,"Time not yet initialized", Toast.LENGTH_SHORT).show();

        }



    }
    private void getInfo(){
        DatabaseReference mUser= FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
        mUser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    String name= (String) dataSnapshot.child("name").getValue();
                    childfullname = name;
                }else{
                    Toast.makeText(MapsActivity2.this,"Cant get firstname", Toast.LENGTH_SHORT).show();

                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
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
                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String parentkey = (String) childSnapShot.getKey();
                        String parentname= (String) childSnapShot.child("parentname").getValue();
                     //   Toast.makeText(MapsActivity2.this,"parentkey " +parentkey, Toast.LENGTH_SHORT).show();
                        trackUsers[x]=parentkey;
                        x++;
                    }


                }else{
                    Toast.makeText(MapsActivity2.this,"Cant get firstname", Toast.LENGTH_SHORT).show();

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
    @Override
    public void onConnected(@Nullable Bundle bundle) {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(30000);
        mLocationRequest.setFastestInterval(30000);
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
        // LocationServices.FusedLocationApi.removeLocationUpdates (mGoogleApiClient, this);

        //   String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        //   DatabaseReference ref = FirebaseDatabase.getInstance().getReference("driversAvailable");
        //   GeoFire geoFire = new GeoFire(ref);
        //  geoFire.removeLocation(userId);

    }
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(MapsActivity2.this, NagivationActivity.class);
        startActivity(intent);

    }@Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent intent = new Intent(MapsActivity2.this, NagivationActivity.class);
                startActivity(intent);
            default:
                return super.onOptionsItemSelected(item);
        }

    }




    public void setCurrentDateOnView() {

        final Calendar c = Calendar.getInstance();
        year = c.get(Calendar.YEAR);
        month = c.get(Calendar.MONTH);
        day = c.get(Calendar.DAY_OF_MONTH);
        hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        minute = Calendar.getInstance().get(Calendar.MINUTE);
        toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
        toTime=(new StringBuilder().append(hour).append(":").append(pad(minute))).toString();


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

}
