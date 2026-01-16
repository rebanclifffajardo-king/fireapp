package com.example.fireapp.fireapp;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationListener;
import android.os.AsyncTask;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.FragmentActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;


import com.firebase.geofire.GeoFire;
import com.firebase.geofire.GeoLocation;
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
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class UserLocationHistoryMapActivity extends FragmentActivity implements OnMapReadyCallback{
    Button btnback;
    private DatabaseReference mDatabaseUser,mDatabaseOriginalRoute;
    GoogleApiClient mGoogleApiClient;
    Location mLastLocation;
    LocationRequest mLocationRequest;

    private FirebaseAuth.AuthStateListener mAuthListener;

    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();

    private String toDay,toTime;
    private int hour,minute;
    private int year;
    private int month;
    private int day;

    private String[] currentUserIDVal;
    private GoogleMap mMap;

    private boolean isMapRoute;

    private static final int LOCATION_REQUEST = 500;
    ArrayList<LatLng> listPoints;

    private String mPost_key,mPost_date;

    private Double[] latVal= null,lonVal=null;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_location_history_map);
        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mPost_key = getIntent().getExtras().getString("mPost_key");
        mPost_date = getIntent().getExtras().getString("mPost_date");
        currentUserIDVal = getIntent().getStringArrayExtra("stringChildren");
        setCurrentDateOnView();

        mapFragment.getMapAsync(this);
        btnback=(Button) findViewById(R.id.btnback);
        btnback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(UserLocationHistoryMapActivity.this, NagivationActivity.class);
                startActivity(intent);
            }
        });

    }
    public void setCurrentDateOnView() {

        final Calendar c = Calendar.getInstance();
        year = c.get(Calendar.YEAR);
        month = c.get(Calendar.MONTH);
        day = c.get(Calendar.DAY_OF_MONTH);
        hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        minute = Calendar.getInstance().get(Calendar.MINUTE);


    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        /*
        Intent intent = new Intent(UserLocationHistoryMapActivity.this, UserLocationActivity.class);
        intent.putExtra("stringChildren", currentUserIDVal);
        intent.putExtra("stringChildren", currentUserIDVal);
        intent.putExtra("mPost_key", mPost_key);
        startActivity(intent);
    */

    }
    private static String pad(int c) {
        if (c >= 10)
            return String.valueOf(c);
        else
            return "0" + String.valueOf(c);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;



        originalRoute();
        //   checkDestination();
        if(!isMapRoute){
            drawRoute();


        }


    }






    private void originalRoute(){
        mDatabaseOriginalRoute= FirebaseDatabase.getInstance().getReference().child("trackMap").child(currentid).child(mPost_key);
        mDatabaseOriginalRoute.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                LatLng origin=null;
                LatLng dest=null;
                if(dataSnapshot.exists()){
                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String dateVal = (String) childSnapShot.child("date").getValue();
                        if(dateVal.equals(mPost_date)){
                            Double original_lat = (Double) childSnapShot.child("start/0").getValue();
                            Double original_lon = (Double) childSnapShot.child("start/1").getValue();
                            Double dest_lat = (Double) childSnapShot.child("end/0").getValue();
                            Double dest_lon = (Double) childSnapShot.child("end/1").getValue();

                            origin= new LatLng(original_lat,original_lon);
                            dest= new LatLng(dest_lat,dest_lon);


                            MarkerOptions markerOptions = new MarkerOptions();
                            markerOptions.position(origin);
                            markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_home)).title("HOME");
                            //  markerOptions.title("Start");
                            mMap.addMarker(markerOptions).showInfoWindow();;
                            mMap.addCircle(new CircleOptions()
                                    .center(origin)
                                    .radius(100)
                                    .strokeColor(0x220000FF)
                                    .fillColor(0x220000FF)
                                    .strokeWidth(1.0f));


                            MarkerOptions markerOptions1 = new MarkerOptions();
                            markerOptions1.position(dest);
                            markerOptions1.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_school)).title("SCHOOL");
                            // markerOptions1.title("Destination");
                            mMap.addMarker(markerOptions1).showInfoWindow();;
                            mMap.addCircle(new CircleOptions()
                                    .center(dest)
                                    .radius(100)
                                    .strokeColor(Color.parseColor("#80ff0000"))
                                    .fillColor(Color.parseColor("#80ff0000"))
                                    .strokeWidth(1.0f));

                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(origin, 15.2f));

                            //   Toast.makeText(UserLocationHistoryMapActivity.this,"origin: ("+original_lat+","+original_lon+")" +" dest_lon: ("+dest_lat+","+dest_lon+")",Toast.LENGTH_SHORT).show();


                        }


                    }

                    String url = getRequestUrl(origin, dest);
                    TaskRequestDirections taskRequestDirections = new TaskRequestDirections();
                    taskRequestDirections.execute(url);

                    String url1 = getRequestUrlWalking(origin, dest);
                    TaskRequestDirections1 taskRequestDirections1 = new TaskRequestDirections1();
                    taskRequestDirections1.execute(url1);

                    String url2 = getRequestUrlWalking(dest, origin);
                    TaskRequestDirections2 taskRequestDirections2 = new TaskRequestDirections2();
                    taskRequestDirections2.execute(url2);

                    String url3 = getRequestUrl(dest, origin);
                    TaskRequestDirections3 taskRequestDirections3 = new TaskRequestDirections3();
                    taskRequestDirections3.execute(url3);
                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });


    }
    private void drawRoute1(){

try{
    if(latVal!=null){
      //  Toast.makeText(UserLocationHistoryMapActivity.this,"drawRoute1()",Toast.LENGTH_SHORT).show();


        ArrayList<LatLng> coordList;
        coordList = new ArrayList<LatLng>();
        int i=0;
        while(i<latVal.length){
            coordList.add(new LatLng(latVal[i], lonVal[i]));
            i++;
        }
        PolylineOptions polylineOptions =  new PolylineOptions();

        polylineOptions.addAll(coordList);
        polylineOptions.width(10);
        polylineOptions.color(Color.RED);
        polylineOptions.geodesic(true);


        if (polylineOptions!=null) {
            mMap.addPolyline(polylineOptions);
        } else {
           /// Toast.makeText(getApplicationContext(), "Direction not found!", Toast.LENGTH_SHORT).show();
        }

        isMapRoute=true;
    }
}catch (Exception e){
    Log.e("Error",""+e.getMessage());
}





    }
    private void drawRoute(){
       // Toast.makeText(UserLocationHistoryMapActivity.this,"mPost_key "+mPost_key+" mPost_date "+mPost_date,Toast.LENGTH_SHORT).show();

        mDatabaseUser= FirebaseDatabase.getInstance().getReference().child("arrayMap").child(mPost_key).child(mPost_date);


        mDatabaseUser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    int count = (int) dataSnapshot.getChildrenCount();
                    latVal = new Double[count];
                    lonVal = new Double[count];
                    int i=0;
                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                        Double lat = (Double) childSnapShot.child("0").getValue();
                        Double lon = (Double) childSnapShot.child("1").getValue();

                            // Toast.makeText(RouteMapActivity.this,"location: "+lat+","+lon , Toast.LENGTH_SHORT).show();
                            latVal[i]=lat;
                            lonVal[i]=lon;
                   //     Toast.makeText(UserLocationHistoryMapActivity.this,"latVal[i] "+latVal[i],Toast.LENGTH_SHORT).show();

                        i++;


                    }
                    /*
                    PolylineOptions polylineOptions =  new PolylineOptions();

                    polylineOptions.addAll(coordList);
                    polylineOptions.width(10);
                    polylineOptions.color(Color.RED);
                    polylineOptions.geodesic(true);


                    if (polylineOptions!=null) {
                        mMap.addPolyline(polylineOptions);
                    } else {
                        Toast.makeText(getApplicationContext(), "Direction not found!", Toast.LENGTH_SHORT).show();
                    }

                    isMapRoute=true;
                    */

                   // drawRoute1();
                }
                drawRoute1();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });


    }





    private String getRequestUrl(LatLng origin, LatLng dest) {
        //Value of origin
        String str_org = "origin=" + origin.latitude +","+origin.longitude;
        //Value of destination
        String str_dest = "destination=" + dest.latitude+","+dest.longitude;
        //Set value enable the sensor
        String sensor = "sensor=false";
        //Mode for find direction
        String mode = "mode=driving";
        //Build the full param
        String param = str_org +"&" + str_dest + "&" +sensor+"&" +mode;
        //Output format
        String output = "json";
        //Create url to request
        String url = "https://maps.googleapis.com/maps/api/directions/" + output + "?" + param;
        return url;
    }
    private String getRequestUrlWalking(LatLng origin, LatLng dest) {
        //Value of origin
        String str_org = "origin=" + origin.latitude +","+origin.longitude;
        //Value of destination
        String str_dest = "destination=" + dest.latitude+","+dest.longitude;
        //Set value enable the sensor
        String sensor = "sensor=false";
        //Mode for find direction
        String mode = "mode=walking";
        //Build the full param
        String param = str_org +"&" + str_dest + "&" +sensor+"&" +mode;
        //Output format
        String output = "json";
        //Create url to request
        String url = "https://maps.googleapis.com/maps/api/directions/" + output + "?" + param;
        return url;
    }
    private String getRequestUrBicycle(LatLng origin, LatLng dest) {
        //Value of origin
        String str_org = "origin=" + origin.latitude +","+origin.longitude;
        //Value of destination
        String str_dest = "destination=" + dest.latitude+","+dest.longitude;
        //Set value enable the sensor
        String sensor = "sensor=false";
        //Mode for find direction
        String mode = "mode=bicycling";
        //Build the full param
        String param = str_org +"&" + str_dest + "&" +sensor+"&" +mode;
        //Output format
        String output = "json";
        //Create url to request
        String url = "https://maps.googleapis.com/maps/api/directions/" + output + "?" + param;
        return url;
    }

    private String requestDirection(String reqUrl) throws IOException {
        String responseString = "";
        InputStream inputStream = null;
        HttpURLConnection httpURLConnection = null;
        try{
            URL url = new URL(reqUrl);
            httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();

            //Get the response result
            inputStream = httpURLConnection.getInputStream();
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

            StringBuffer stringBuffer = new StringBuffer();
            String line = "";
            while ((line = bufferedReader.readLine()) != null) {
                stringBuffer.append(line);
            }

            responseString = stringBuffer.toString();
            bufferedReader.close();
            inputStreamReader.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
            httpURLConnection.disconnect();
        }
        return responseString;
    }



    public class TaskRequestDirections extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... strings) {
            String responseString = "";
            try {
                responseString = requestDirection(strings[0]);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return  responseString;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            //Parse json here
            TaskParser taskParser = new TaskParser();
            taskParser.execute(s);
        }
    }
    public class TaskRequestDirections1 extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... strings) {
            String responseString = "";
            try {
                responseString = requestDirection(strings[0]);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return  responseString;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            //Parse json here
            TaskParser1 taskParser1 = new TaskParser1();
            taskParser1.execute(s);
        }
    }
    public class TaskRequestDirections2 extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... strings) {
            String responseString = "";
            try {
                responseString = requestDirection(strings[0]);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return  responseString;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            //Parse json here
            TaskParser2 taskParser2 = new TaskParser2();
            taskParser2.execute(s);
        }
    }
    public class TaskRequestDirections3 extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... strings) {
            String responseString = "";
            try {
                responseString = requestDirection(strings[0]);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return  responseString;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            //Parse json here
            TaskParser3 taskParser3 = new TaskParser3();
            taskParser3.execute(s);
        }
    }
    public class TaskParser extends AsyncTask<String, Void, List<List<HashMap<String, String>>> > {

        @Override
        protected List<List<HashMap<String, String>>> doInBackground(String... strings) {
            JSONObject jsonObject = null;
            List<List<HashMap<String, String>>> routes = null;
            try {
                jsonObject = new JSONObject(strings[0]);
                DirectionsParser directionsParser = new DirectionsParser();
                routes = directionsParser.parse(jsonObject);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return routes;
        }

        @Override
        protected void onPostExecute(List<List<HashMap<String, String>>> result) {
            ArrayList<LatLng> points = null;
            PolylineOptions lineOptions = null;
            MarkerOptions markerOptions = new MarkerOptions();
            String distance = "";
            String duration = "";



            if(result.size()<1){
                Toast.makeText(getBaseContext(), "No Points", Toast.LENGTH_SHORT).show();
                return;
            }


            // Traversing through all the routes
            for(int i=0;i<result.size();i++){
                points = new ArrayList<LatLng>();
                lineOptions = new PolylineOptions();

                // Fetching i-th route
                List<HashMap<String, String>> path = result.get(i);

                // Fetching all the points in i-th route
                for(int j=0;j<path.size();j++){
                    HashMap<String,String> point = path.get(j);

                    if(j==0){    // Get distance from the list
                        distance = (String)point.get("distance");
                        continue;
                    }else if(j==1){ // Get duration from the list
                        duration = (String)point.get("duration");
                        continue;
                    }

                    double lat = Double.parseDouble(point.get("lat"));
                    double lng = Double.parseDouble(point.get("lng"));
                    LatLng position = new LatLng(lat, lng);

                    points.add(position);
                }

                // Adding all the points in the route to LineOptions
                lineOptions.addAll(points);
                lineOptions.width(10);
                lineOptions.color(Color.BLUE);
                lineOptions.geodesic(true);

            }


            // Toast.makeText(getApplicationContext(), "Distance:"+distance+", duration:"+duration, Toast.LENGTH_SHORT).show();

            // Drawing polyline in the Google Map for the i-th route
            mMap.addPolyline(lineOptions);
        }
    }
    public class TaskParser1 extends AsyncTask<String, Void, List<List<HashMap<String, String>>> > {

        @Override
        protected List<List<HashMap<String, String>>> doInBackground(String... strings) {
            JSONObject jsonObject = null;
            List<List<HashMap<String, String>>> routes = null;
            try {
                jsonObject = new JSONObject(strings[0]);
                DirectionsParser directionsParser = new DirectionsParser();
                routes = directionsParser.parse(jsonObject);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return routes;
        }

        @Override
        protected void onPostExecute(List<List<HashMap<String, String>>> result) {
            ArrayList<LatLng> points = null;
            PolylineOptions lineOptions = null;
            MarkerOptions markerOptions = new MarkerOptions();
            String distance = "";
            String duration = "";



            if(result.size()<1){
                Toast.makeText(getBaseContext(), "No Points at Walking", Toast.LENGTH_SHORT).show();
                return;
            }


            // Traversing through all the routes
            for(int i=0;i<result.size();i++){
                points = new ArrayList<LatLng>();
                lineOptions = new PolylineOptions();

                // Fetching i-th route
                List<HashMap<String, String>> path = result.get(i);

                // Fetching all the points in i-th route
                for(int j=0;j<path.size();j++){
                    HashMap<String,String> point = path.get(j);

                    if(j==0){    // Get distance from the list
                        distance = (String)point.get("distance");
                        continue;
                    }else if(j==1){ // Get duration from the list
                        duration = (String)point.get("duration");
                        continue;
                    }

                    double lat = Double.parseDouble(point.get("lat"));
                    double lng = Double.parseDouble(point.get("lng"));
                    LatLng position = new LatLng(lat, lng);

                    points.add(position);
                }

                // Adding all the points in the route to LineOptions
                lineOptions.addAll(points);
                lineOptions.width(15);
                lineOptions.color(Color.GREEN);
                lineOptions.geodesic(true);

            }


            // Toast.makeText(getApplicationContext(), "Distance:"+distance+", duration:"+duration, Toast.LENGTH_SHORT).show();

            // Drawing polyline in the Google Map for the i-th route
            mMap.addPolyline(lineOptions);
        }
    }
    public class TaskParser2 extends AsyncTask<String, Void, List<List<HashMap<String, String>>> > {

        @Override
        protected List<List<HashMap<String, String>>> doInBackground(String... strings) {
            JSONObject jsonObject = null;
            List<List<HashMap<String, String>>> routes = null;
            try {
                jsonObject = new JSONObject(strings[0]);
                DirectionsParser directionsParser = new DirectionsParser();
                routes = directionsParser.parse(jsonObject);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return routes;
        }

        @Override
        protected void onPostExecute(List<List<HashMap<String, String>>> result) {
            ArrayList<LatLng> points = null;
            PolylineOptions lineOptions = null;
            MarkerOptions markerOptions = new MarkerOptions();
            String distance = "";
            String duration = "";



            if(result.size()<1){
                Toast.makeText(getBaseContext(), "No Points  at Bicycling", Toast.LENGTH_SHORT).show();
                return;
            }


            // Traversing through all the routes
            for(int i=0;i<result.size();i++){
                points = new ArrayList<LatLng>();
                lineOptions = new PolylineOptions();

                // Fetching i-th route
                List<HashMap<String, String>> path = result.get(i);

                // Fetching all the points in i-th route
                for(int j=0;j<path.size();j++){
                    HashMap<String,String> point = path.get(j);

                    if(j==0){    // Get distance from the list
                        distance = (String)point.get("distance");
                        continue;
                    }else if(j==1){ // Get duration from the list
                        duration = (String)point.get("duration");
                        continue;
                    }

                    double lat = Double.parseDouble(point.get("lat"));
                    double lng = Double.parseDouble(point.get("lng"));
                    LatLng position = new LatLng(lat, lng);

                    points.add(position);
                }

                // Adding all the points in the route to LineOptions
                lineOptions.addAll(points);
                lineOptions.width(15);
                lineOptions.color(Color.GRAY);
                lineOptions.geodesic(true);

            }


            mMap.addPolyline(lineOptions);
        }
    }
    public class TaskParser3 extends AsyncTask<String, Void, List<List<HashMap<String, String>>> > {

        @Override
        protected List<List<HashMap<String, String>>> doInBackground(String... strings) {
            JSONObject jsonObject = null;
            List<List<HashMap<String, String>>> routes = null;
            try {
                jsonObject = new JSONObject(strings[0]);
                DirectionsParser directionsParser = new DirectionsParser();
                routes = directionsParser.parse(jsonObject);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return routes;
        }

        @Override
        protected void onPostExecute(List<List<HashMap<String, String>>> result) {
            ArrayList<LatLng> points = null;
            PolylineOptions lineOptions = null;
            MarkerOptions markerOptions = new MarkerOptions();
            String distance = "";
            String duration = "";



            if(result.size()<1){
                Toast.makeText(getBaseContext(), "No Points  at Bicycling", Toast.LENGTH_SHORT).show();
                return;
            }


            // Traversing through all the routes
            for(int i=0;i<result.size();i++){
                points = new ArrayList<LatLng>();
                lineOptions = new PolylineOptions();

                // Fetching i-th route
                List<HashMap<String, String>> path = result.get(i);

                // Fetching all the points in i-th route
                for(int j=0;j<path.size();j++){
                    HashMap<String,String> point = path.get(j);

                    if(j==0){    // Get distance from the list
                        distance = (String)point.get("distance");
                        continue;
                    }else if(j==1){ // Get duration from the list
                        duration = (String)point.get("duration");
                        continue;
                    }

                    double lat = Double.parseDouble(point.get("lat"));
                    double lng = Double.parseDouble(point.get("lng"));
                    LatLng position = new LatLng(lat, lng);

                    points.add(position);
                }

                // Adding all the points in the route to LineOptions
                lineOptions.addAll(points);
                lineOptions.width(15);
                lineOptions.color(Color.YELLOW);
                lineOptions.geodesic(true);

            }


            mMap.addPolyline(lineOptions);
        }
    }

}
