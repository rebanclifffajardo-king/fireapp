package com.example.fireapp.fireapp;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.os.AsyncTask;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.FragmentActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.firebase.geofire.GeoFire;
import com.firebase.geofire.GeoLocation;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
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
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MapsActivityRoute1 extends FragmentActivity implements OnMapReadyCallback {
    private EditText txtLoc,txtDes;
    private Button btnNext;
    private TextView txtTime,txtDistance,txtSelect,txtinfo;


    private GoogleMap mMap;
    private static final int LOCATION_REQUEST = 500;
    ArrayList<LatLng> listPoints;

    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();
    private DatabaseReference root;
    private String  mPost_key;

    private String toDay,toTime;
    private int hour,minute;
    private int year;
    private int month;
    private int day;
    private String[] currentUserIDVal;
    private String getTimeS,childimage;
    private LatLng Tmporigin,  Tmpdest;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps_route1);

        txtLoc=(EditText) findViewById(R.id.txtLoc);
        txtDes=(EditText) findViewById(R.id.txtDes);
        btnNext=(Button) findViewById(R.id.btnNext);
        txtTime=(TextView) findViewById(R.id.txtTime);
        txtSelect=(TextView) findViewById(R.id.txtSelect);
        txtDistance=(TextView) findViewById(R.id.txtDistance);
        txtinfo=(TextView) findViewById(R.id.txtinfo);

         btnNext.setVisibility(View.INVISIBLE);


        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);

        setCurrentDateOnView();

        mPost_key = getIntent().getExtras().getString("mPost_key");
        currentUserIDVal = getIntent().getStringArrayExtra("stringChildren");
        getTimeS= getIntent().getExtras().getString("getTimeS");



      //  mPost_key = "fPohk7gjZqXJprz2cZiyEJ2ckps2";

        mapFragment.getMapAsync(this);

        listPoints = new ArrayList<>();

        gethisname();

    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST);
            return;
        }
        mMap.setMyLocationEnabled(true);
        getCurrentLocation();
        DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int choice) {
                switch (choice) {
                    case DialogInterface.BUTTON_POSITIVE:

                        break;
                }
            }
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(MapsActivityRoute1.this);
        builder.setMessage("Set two waypoints as start-destination by executing long press in a specific place in the map. ")
                .setPositiveButton("OK", dialogClickListener).show();


        mMap.setOnMapLongClickListener(new GoogleMap.OnMapLongClickListener() {
            @Override
            public void onMapLongClick(LatLng latLng) {
                //Reset marker when already 2
                if (listPoints.size() == 2) {
                    listPoints.clear();
                    mMap.clear();
                    txtinfo.setText("Hold or Long Press specific place in the map to pin a marker for your location");
                    txtSelect.setText("Choose Your Location");
                }
                //Save first point select
                listPoints.add(latLng);
                //Create marker
                MarkerOptions markerOptions = new MarkerOptions();
                markerOptions.position(latLng);

                if (listPoints.size() == 1) {
                    //Add first marker to the map
                    markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)).title("Departure");
                    Geocoder geocoder;
                    List<Address> addresses;
                    geocoder = new Geocoder(getApplicationContext(), Locale.getDefault());
                    double latitude = latLng.latitude;
                    double longitude = latLng.longitude;
                    try {
                        addresses = geocoder.getFromLocation(latitude, longitude,1); // Here 1 represent max location result to returned, by documents it recommended 1 to 5
                        String address = addresses.get(0).getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
                        String city = addresses.get(0).getLocality();
                        String state = addresses.get(0).getAdminArea();
                        String country = addresses.get(0).getCountryName();
                        String knownName = addresses.get(0).getFeatureName();

                        String finalAddress = address + ", "+city+", "+state+", "+country+", "+knownName;
                        txtLoc.setText(finalAddress);
                        txtinfo.setText("Hold or Long Press specific place in the map to pin a marker for your destination");
                        txtSelect.setText("Choose Your Destination");
                     //   Toast.makeText(getApplicationContext(), finalAddress, Toast.LENGTH_SHORT).show();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }


                } else {
                    //Add second marker to the map
                    markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)).title("Arrival");
                    Geocoder geocoder;
                    List<Address> addresses;
                    geocoder = new Geocoder(getApplicationContext(), Locale.getDefault());
                    double latitude = latLng.latitude;
                    double longitude = latLng.longitude;
                    try {
                        addresses = geocoder.getFromLocation(latitude, longitude,1); // Here 1 represent max location result to returned, by documents it recommended 1 to 5
                        String address = addresses.get(0).getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
                        String city = addresses.get(0).getLocality();
                        String state = addresses.get(0).getAdminArea();
                        String country = addresses.get(0).getCountryName();
                        //String knownname = addresses.get(0).getFeatureName();
                        String finalAddress = address + ", "+city+", "+state+", "+country;
                        txtDes.setText(finalAddress);
                       // Toast.makeText(getApplicationContext(), finalAddress, Toast.LENGTH_SHORT).show();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                mMap.addMarker(markerOptions).showInfoWindow();

                if (listPoints.size() == 2) {
                    //Create the URL to get request from first marker to second marker
                    String url = getRequestUrl(listPoints.get(0), listPoints.get(1));
                    TaskRequestDirections taskRequestDirections = new TaskRequestDirections();
                    taskRequestDirections.execute(url);

                    String url1 = getRequestUrlWalking(listPoints.get(0), listPoints.get(1));
                    TaskRequestDirections1 taskRequestDirections1 = new TaskRequestDirections1();
                    taskRequestDirections1.execute(url1);

                    String url2 = getRequestUrlWalking(listPoints.get(1), listPoints.get(0));
                    TaskRequestDirections2 taskRequestDirections2 = new TaskRequestDirections2();
                    taskRequestDirections2.execute(url2);

                    String url3 = getRequestUrl(listPoints.get(1), listPoints.get(0));
                    TaskRequestDirections3 taskRequestDirections3 = new TaskRequestDirections3();
                    taskRequestDirections3.execute(url3);
                    DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int choice) {
                            switch (choice) {
                                case DialogInterface.BUTTON_POSITIVE:

                                    Tmporigin=listPoints.get(0);
                                    Tmpdest=listPoints.get(1);

                                    btnNext.setVisibility(View.VISIBLE);
                              //      Intent intent = new Intent(MapsActivityRoute1.this, PostActivity.class);
                               //     startActivity(intent);
                                    break;
                                case DialogInterface.BUTTON_NEGATIVE:
                                    listPoints.clear();
                                    mMap.clear();
                                    txtinfo.setText("Hold or Long Press specific place in the map to pin a marker for your location");
                                    txtSelect.setText("Choose Your Location");
                                    txtLoc.setText("");
                                    txtDes.setText("");
                                    btnNext.setVisibility(View.INVISIBLE);
                                    break;
                            }
                        }
                    };
                    AlertDialog.Builder builder = new AlertDialog.Builder(MapsActivityRoute1.this);
                    builder.setMessage("Are you sure you want to set this route?")
                            .setPositiveButton("Yes", dialogClickListener)
                            .setNegativeButton("No", dialogClickListener).show();

                }
            }
        });
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                savetrackMap(Tmporigin,Tmpdest);
            }
        });
    }
    private void gethisname(){
        DatabaseReference rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").child(mPost_key);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    childimage = (String) dataSnapshot.child("image").getValue();

                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void getCurrentLocation() {
        LatLng sydney = new LatLng(7.447564086616624, 125.81023961305618);
        //  mMap.addMarker(new MarkerOptions().position(sydney).title("His/Her Current Location"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 15.2f));

        DatabaseReference hislocation = FirebaseDatabase.getInstance().getReference().child("driversAvailable").child(currentid);

        //  GeoFire geoFire = new GeoFire(hislocation);
        //   GeoQuery geoQuery = geoFire.queryAtLocation(new GeoLocation())
        final String user_id = mPost_key;


        hislocation.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot==null || dataSnapshot.getChildren()==null) {
                    LatLng sydney = new LatLng(-34, 151);

                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 10.2f));
                } else {

                    Double latitude = (Double) dataSnapshot.child("l/0").getValue();
                    Double longitude = (Double) dataSnapshot.child("l/1").getValue();
                    LatLng sydney = new LatLng(latitude, longitude);
                    //  mMap.addMarker(new MarkerOptions().position(sydney).title("His/Her Current Location"));
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 15.2f));

                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }
    private void savetrackMap(LatLng origin, LatLng dest) {
        toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
        toTime=(new StringBuilder().append(hour).append(":").append(pad(minute))).toString();

        Double origin_lat =  origin.latitude;
        Double origin_lon =  origin.longitude;
        Double dest_lat =  dest.latitude;
        Double dest_lon =  dest.longitude;


       root = FirebaseDatabase.getInstance().getReference().child("trackMap").child(currentid);


        Map<String,Object> map = new HashMap<String,Object>();
        String temp_key  = root.push().getKey();
        // root.updateChildren(map);


        DatabaseReference message_root = root.child(mPost_key).child(toDay);
        //  DatabaseReference message_root = root.child(mPost_key);
        Map<String,Object> map2 = new HashMap<String,Object>();
        map2.put("date",toDay);
        map2.put("timeStarted", toTime);
        map2.put("getTimeS", getTimeS);
        map2.put("start/0", origin_lat);
        map2.put("start/1", origin_lon);
        map2.put("end/0", dest_lat);
        map2.put("end/1", dest_lon);
        map2.put("image", childimage);
        map2.put("status", "pending");
        message_root.updateChildren(map2);


        DatabaseReference root1 = FirebaseDatabase.getInstance().getReference().child("mapTime").child(mPost_key);
        DatabaseReference message_root1 = root1.child(toDay);
        Map<String,Object> map3 = new HashMap<String,Object>();
        map3.put("username",mPost_key);
        map3.put("timeEnd",getTimeS);
        map3.put("timeStarted",toTime);
        map3.put("start/0", origin_lat);
        map3.put("start/1", origin_lon);
        map3.put("end/0", dest_lat);
        map3.put("end/1", dest_lon);
        message_root1.updateChildren(map3);





        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("mapHistory");
        GeoFire geoFire = new GeoFire(ref);
        geoFire.setLocation(mPost_key, new GeoLocation(dest_lat,dest_lon));



     String hloc = txtLoc.getText().toString();
     String hdes = txtDes.getText().toString();
    String hdis =(txtDistance.getText().toString());
    String hdur = (txtTime.getText().toString());



        Intent intent = new Intent(MapsActivityRoute1.this, MapsActivitySched.class);
        intent.putExtra("mPost_key", mPost_key);
        intent.putExtra("stringChildren", currentUserIDVal);
        intent.putExtra("hloc", hloc);
        intent.putExtra("hdes", hdes);
        intent.putExtra("hdis", hdis);
        intent.putExtra("hdur", hdur);
        intent.putExtra("origin_lat", origin_lat.toString());
        intent.putExtra("origin_lon", origin_lon.toString());
        intent.putExtra("dest_lat", dest_lat.toString());
        intent.putExtra("dest_lon", dest_lon.toString());

        startActivity(intent);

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

    @SuppressLint("MissingPermission")
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch (requestCode){
            case LOCATION_REQUEST:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    mMap.setMyLocationEnabled(true);
                }
                break;
        }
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
                Toast.makeText(getBaseContext(), "No Points  at Driving", Toast.LENGTH_SHORT).show();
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
                lineOptions.color(Color.BLUE);
                lineOptions.geodesic(true);

            }

            txtDistance.setText(distance+"  ");
            txtTime.setText(duration);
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

            txtDistance.setText(distance+"  ");
            txtTime.setText(duration);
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

            txtDistance.setText(distance+"  ");
            txtTime.setText(duration);
            // Toast.makeText(getApplicationContext(), "Distance:"+distance+", duration:"+duration, Toast.LENGTH_SHORT).show();

            // Drawing polyline in the Google Map for the i-th route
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

            txtDistance.setText(distance+"  ");
            txtTime.setText(duration);
            // Toast.makeText(getApplicationContext(), "Distance:"+distance+", duration:"+duration, Toast.LENGTH_SHORT).show();

            // Drawing polyline in the Google Map for the i-th route
            mMap.addPolyline(lineOptions);


        }
    }
    }
