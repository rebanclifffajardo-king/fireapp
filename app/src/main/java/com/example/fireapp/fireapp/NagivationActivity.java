package com.example.fireapp.fireapp;

import android.app.AlertDialog;
import android.app.FragmentManager;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.PowerManager;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.Snackbar;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.view.MenuItemCompat;
import android.text.SpannableString;
import android.text.style.BackgroundColorSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.MenuInflater;
import android.view.View;
import android.support.design.widget.NavigationView;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBarDrawerToggle;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import com.firebase.geofire.GeoFire;
import com.firebase.geofire.GeoLocation;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;

import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;
public class NagivationActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener, GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, com.google.android.gms.location.LocationListener{

    GoogleApiClient mGoogleApiClient;
    Location mLastLocation;
    LocationRequest mLocationRequest;


    TextView navusername,navtype;
    ImageView navimgUser;
    String currentemail;
    private DatabaseReference mDatabaseUsers;
    private MediaPlayer mediaPlayer;
    private boolean isDisplayedMonitor,isalarm, isAdded;
    private static final String TAG = "NagivationActivity";
    private FirebaseAuth.AuthStateListener mAuthListener;
    private DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Users");
    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();
    private String[] trackUsers,notifcount;
    private String[] trackDate,trackStatus,trackTime,trackUser,trackcontent,trackcontent1;
    private int count_;
    private int x=0;

    private int hour,minute,second;
    private int year;
    private int month;
    private int day;
    private String toDay,toTime,toTime1,mtype;

    private android.support.v4.app.FragmentManager fragmentManager;
    private Fragment fragment = null;
    private boolean fragmentAdded;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nagivation);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle("Mainmenu");
        buildGoogleApiClient();
        // currentemail= getIntent().getExtras().get("currentemail").toString();

        //mAuth= FirebaseAuth.getInstance();

        setCurrentDateOnView();


        mDatabaseUsers = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
/*
        FragmentManager fragmentManager = getFragmentManager();
        fragmentManager.beginTransaction()
                .replace(R.id.content_frame,new FragmentMenu())
                .commit();
        */

     //   Toast.makeText(NagivationActivity.this,"currentid " +currentid, Toast.LENGTH_SHORT).show();

        fragmentManager = getSupportFragmentManager();
        final FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentManager = getSupportFragmentManager();
        fragment = new FragmentMenu();
        fragmentTransaction.replace(R.id.main_container_wrapper, fragment);
        fragmentTransaction.commit();







        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        final  Menu drawermenu = navigationView.getMenu();


        View headerView =navigationView.getHeaderView(0);
        navusername=(TextView)  headerView.findViewById(R.id.textViewUser);
        navtype=(TextView)  headerView.findViewById(R.id.textViewType);
        navimgUser=(ImageView)  headerView.findViewById(R.id.imageViewUser);
        //  navusername.setText(localname);
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    String usernameVal = (String) dataSnapshot.child("name").getValue();
                    String typeVal = (String) dataSnapshot.child("type").getValue();
                    mtype=typeVal;
                    final String imageVal = (String) dataSnapshot.child("image").getValue();
                    navusername.setText(usernameVal);
                    SharedPreferences pref = getSharedPreferences("MyPref", 0); // 0 - for private mode
                    SharedPreferences.Editor editor = pref.edit();
                    editor.putString("curusername",usernameVal);
                    editor.putString("curtype",typeVal);
                    editor.putString("curimage",imageVal);

                    editor.commit();


                    if(typeVal.equals("Parent")) {
                        MenuItem nav_student = drawermenu.findItem(R.id.nav_student);
                        nav_student.setVisible(false);
                        setNotif();

                        MenuItem nav_mylocation = drawermenu.findItem(R.id.nav_mylocation);
                        nav_mylocation.setVisible(false);

                        MenuItem nav_gchat = drawermenu.findItem(R.id.nav_teacherchat);
                        nav_gchat.setVisible(false);

                    }else if(typeVal.equals("Teacher")) {
                        MenuItem nav_child = drawermenu.findItem(R.id.nav_child);
                        nav_child.setVisible(false);

                        MenuItem nav_student = drawermenu.findItem(R.id.nav_student);
                        nav_student.setVisible(false);

                        MenuItem nav_teacher = drawermenu.findItem(R.id.nav_teacher);
                        nav_teacher.setVisible(false);

                        MenuItem nav_update = drawermenu.findItem(R.id.nav_update);
                        nav_update.setVisible(false);

                        MenuItem nav_mylocation = drawermenu.findItem(R.id.nav_mylocation);
                        nav_mylocation.setVisible(false);

                        MenuItem nav_parentchat = drawermenu.findItem(R.id.nav_parentchat);
                        nav_parentchat.setVisible(false);


                    }else if(typeVal.equals("Student")) {
                        MenuItem nav_child = drawermenu.findItem(R.id.nav_child);
                        nav_child.setVisible(false);

                        MenuItem nav_update = drawermenu.findItem(R.id.nav_update);
                        nav_update.setVisible(false);

                        MenuItem nav_mylocation = drawermenu.findItem(R.id.nav_mylocation);
                        nav_mylocation.setVisible(true);

                         MenuItem nav_accouncement = drawermenu.findItem(R.id.nav_manage);
                        nav_accouncement.setVisible(false);

                        MenuItem nav_gchat = drawermenu.findItem(R.id.nav_teacherchat);
                        nav_gchat.setVisible(false);

                        MenuItem nav_parentchat = drawermenu.findItem(R.id.nav_parentchat);
                        nav_parentchat.setVisible(false);
                    }



                    navtype.setText(typeVal);
                    // Toast.makeText(NagivationActivity.this,"usernameVal:" +usernameVal, Toast.LENGTH_SHORT).show();
                    Picasso.with(NagivationActivity.this).load(imageVal).networkPolicy(NetworkPolicy.OFFLINE).into(navimgUser, new Callback() {
                        @Override
                        public void onSuccess() {

                        }

                        @Override
                        public void onError() {
                            Picasso.with(NagivationActivity.this).load(imageVal).into(navimgUser);
                        }
                    });
                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });






        navigationView.setNavigationItemSelectedListener(this);
        //getAlarm();
    }

    private void setNotif(){

        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("trackMap").child(currentid);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    int count = (int) dataSnapshot.getChildrenCount();
                    trackUsers =new String[count];
                    int x =0;
                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String getUserKey = (String) childSnapShot.getKey();
                        // Toast.makeText(NagivationActivity.this,"trackUsers member:" +getUserKey, Toast.LENGTH_SHORT).show();

                        trackUsers[x]=getUserKey;
                        x++;
                    }
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });




        DatabaseReference rootnotif = FirebaseDatabase.getInstance().getReference().child("notif").child(currentid);
        rootnotif.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                count_=0;
                if(dataSnapshot.exists()){
                    count_=0;
                    int count = (int) dataSnapshot.getChildrenCount();
                    count_=count;
                    NavigationView navigationView_ = (NavigationView) findViewById(R.id.nav_view);
                    TextView notif=(TextView) MenuItemCompat.getActionView(navigationView_.getMenu().findItem(R.id.nav_update));
                    notif.setTextColor(getResources().getColor(R.color.colorwhite));
                    notif.setGravity(Gravity.CENTER_VERTICAL);
                    //  notif.setText("99+");
                    String counter="";
                    if(count_==0){
                        counter="";
                        notif.setVisibility(View.INVISIBLE);
                    }else{
                        counter = ""+count_;
                        notif.setVisibility(View.VISIBLE);
                    }

                    String s = " " + counter + " ";
                    SpannableString sColored = new SpannableString(s);
                    sColored.setSpan(new BackgroundColorSpan(getResources().getColor(R.color.colorAccent)), s.length() - (counter.length() + 2), s.length(), 0);
                    notif.setText(sColored);
                }


                //if (string.trim().length() == 0)
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });






    }

    @Override
    public void onBackPressed() {

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        // getMenuInflater().inflate(R.menu.nagivation, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        //  if (id == R.id.action_settings) {
        //      return true;
        //  }

        return super.onOptionsItemSelected(item);
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();

        if (id == R.id.nav_child) {
            Intent intent = new Intent(NagivationActivity.this, MyChildrenActivity.class);
            // intent.putExtra("task","map");
            startActivity(intent);
        } else if (id == R.id.nav_teacher) {
            Intent intent = new Intent(NagivationActivity.this, MyTeacherActivity.class);
            // intent.putExtra("task","map");
            startActivity(intent);
        } else if (id == R.id.nav_chat) {
            Intent intent = new Intent(NagivationActivity.this, SearchActivity.class);
            intent.putExtra("task","chat");
            startActivity(intent);
        } else if (id == R.id.nav_manage) {
            Intent intent = new Intent(NagivationActivity.this, PostActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_myaccount) {
            if(mtype.equals("Parent")){
                Intent intent = new Intent(NagivationActivity.this, MyAccount.class);
                startActivity(intent);
            } else if(mtype.equals("Student")){
                Intent intent = new Intent(NagivationActivity.this, MyAccountStudent.class);
                startActivity(intent);
            }else if(mtype.equals("Teacher")){
                Intent intent = new Intent(NagivationActivity.this, MyAccountTeacher.class);
                startActivity(intent);
            }




        } else if (id == R.id.nav_logout) {
            setCurrentDateOnView();
             String  toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
             String toTimeExact= (new StringBuilder().append(convert2digits(convert12hr(hour))).append(":").append(convert2digits(minute)).append(" ").append(checkAMPM(hour)).toString());

            DatabaseReference onlinedb = FirebaseDatabase.getInstance().getReference().child("online");
            DatabaseReference message_root = onlinedb.child(currentid);
            Map<String,Object> map2 = new HashMap<String,Object>();
            map2.put("status","Active last "+changeDateFormat(toDay)+" "+toTimeExact);
            message_root.updateChildren(map2);


            //    FirebaseAuth.getInstance().signOut();
            //  if(FirebaseAuth.getInstance().getCurrentUser()==null){
            Intent intent = new Intent(NagivationActivity.this, LoginForm.class);
            startActivity(intent);
            finish();
            // }


        }else if (id == R.id.nav_exit) {

            Intent homeIntent = new Intent(Intent.ACTION_MAIN);
            homeIntent.addCategory( Intent.CATEGORY_HOME );
            homeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(homeIntent);

        } else if (id == R.id.nav_student) {
            Intent intent = new Intent(NagivationActivity.this, StudentConnectParentActivity.class);
            // intent.putExtra("task","map");
            startActivity(intent);


        } else if (id == R.id.nav_mylocation) {
            Intent intent = new Intent(NagivationActivity.this, MapsActivity3.class);
            // intent.putExtra("task","map");
            startActivity(intent);


        }else if (id == R.id.nav_update) {
         //   if(count_>0){

                    Intent intent = new Intent(NagivationActivity.this, UserUpdate.class);


                startActivity(intent);

          //  }



        } else if (id == R.id.nav_teacherchat) {
            Intent intent = new Intent(NagivationActivity.this, TeacherGroupChatMain.class);
            // intent.putExtra("task","map");
            startActivity(intent);


        }else if (id == R.id.nav_parentchat) {
            Intent intent = new Intent(NagivationActivity.this, ParentGroupChatMain.class);
            // intent.putExtra("task","map");
            startActivity(intent);


        }

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }
    private String changeDateFormat(String dateString){
        SimpleDateFormat form = new SimpleDateFormat("yyyy-MM-dd");
        java.util.Date date = null;
        try
        {
            date = form.parse(dateString);
        }
        catch (ParseException e)
        {

            e.printStackTrace();
        }
        SimpleDateFormat postFormater = new SimpleDateFormat("MMM dd, yyyy");
        String newDateStr = postFormater.format(date);
        return newDateStr;
    }
    //my map track
    protected synchronized void buildGoogleApiClient() {
        mGoogleApiClient = new GoogleApiClient.Builder(this)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API)
                .build();
        mGoogleApiClient.connect();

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
    public void onLocationChanged(Location location) {
    //    Toast.makeText(NagivationActivity.this,"time today:" +toTime, Toast.LENGTH_SHORT).show();

        mLastLocation = location;
        LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
      if(mtype!=null){
          if(mtype.equals("Parent")){
              DatabaseReference onlinedb = FirebaseDatabase.getInstance().getReference().child("online");
              DatabaseReference message_root = onlinedb.child(currentid);
              Map<String,Object> map2 = new HashMap<String,Object>();
              map2.put("status","online");
              message_root.updateChildren(map2);

              if(!isDisplayedMonitor) startMonitor();
          }
      }







    }

    private void getAlarm(){
        //showDialog("","",currentid);


        DatabaseReference alarm=FirebaseDatabase.getInstance().getReference().child("alarm").child(currentid);
        alarm.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String  childname = (String) childSnapShot.child("childname").getValue();
                        boolean  enabled = (boolean) childSnapShot.child("enabled").getValue();
                        String  key = (String) childSnapShot.getKey();
                        if(enabled){
                            showDialog(childname,key,currentid);
                        }
                    }


                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });

    }
    private void showDialog(String childname,String childid,String parentid){
        mediaPlayer = MediaPlayer.create(NagivationActivity.this, R.raw.emergency);
        mediaPlayer.start();
        isalarm=true;
        Intent intent = new Intent(NagivationActivity.this, Dialog.class);

        intent.putExtra("childname",childname);
        intent.putExtra("childid",childid);
        intent.putExtra("parentid",parentid);

        startActivity(intent);

    }

    private void startMonitor(){
        setCurrentDateOnView();
        toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
        toTime=(new StringBuilder().append(hour).append(":").append(pad(minute))).toString();
        toTime1=(new StringBuilder().append(hour).append(":").append(pad(minute))).append(":").append(pad(second)).toString();
     //  Toast.makeText(NagivationActivity.this,"time today:" +toTime, Toast.LENGTH_SHORT).show();
    //    Toast.makeText(NagivationActivity.this,"toDay today:" +toDay, Toast.LENGTH_SHORT).show();


        //Toast.makeText(NagivationActivity.this,"time today:" +toTime, Toast.LENGTH_SHORT).show();

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("driversAvailable");
        GeoFire geoFire = new GeoFire(ref);
        if(!isalarm)  getAlarm();


/*
        DatabaseReference root_ = FirebaseDatabase.getInstance().getReference().child("timer").child(toDay);
        String temp_key  = root_.push().getKey();
        DatabaseReference message_root_ = root_.child(temp_key);
        Map<String,Object> map_ = new HashMap<String,Object>();
        map_.put("time",toTime1);
        message_root_.updateChildren(map_);
*/


        //  Toast.makeText(NagivationActivity.this,"time today:" +toTime, Toast.LENGTH_SHORT).show();



        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("mapMonitor").child(currentid);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String getUserKey = (String) childSnapShot.getKey();
                        String studentusername = (String) childSnapShot.child("username").getValue();
                        String timeSet24hr = (String) childSnapShot.child("timeSet24hr").getValue();
                        String timeHome24hr1= (String) childSnapShot.child("timeHome24hr1").getValue();
                        String timeHome24hr2= (String) childSnapShot.child("timeHome24hr2").getValue();
                        String timeAllowance= (String) childSnapShot.child("timeAllowance").getValue();
                        String childimage= (String) childSnapShot.child("image").getValue();
                        Double origin_lat = (Double) childSnapShot.child("start/0").getValue();
                        Double origin_lon = (Double) childSnapShot.child("start/1").getValue();
                        Double dest_lat = (Double) childSnapShot.child("end/0").getValue();
                        Double dest_lon = (Double) childSnapShot.child("end/1").getValue();

                        //  Toast.makeText(NagivationActivity.this,"timeSet24hr:" +timeSet24hr, Toast.LENGTH_SHORT).show();

                        String hdur = (String) childSnapShot.child("hdur").getValue();
                        boolean mon = (boolean) childSnapShot.child("mon").getValue();
                        boolean tue = (boolean) childSnapShot.child("tue").getValue();
                        boolean wed = (boolean) childSnapShot.child("wed").getValue();
                        boolean thu = (boolean) childSnapShot.child("thu").getValue();
                        boolean fri = (boolean) childSnapShot.child("fri").getValue();
                        boolean sat = (boolean) childSnapShot.child("sat").getValue();
                        boolean sun = (boolean) childSnapShot.child("sun").getValue();
                        int dayTrue[]= new int[7];
                        if(mon) dayTrue[0] = 2;else  dayTrue[0] = 0;// 0 for non-existing
                        if(tue) dayTrue[1] = 3;else  dayTrue[1] = 0;
                        if(wed) dayTrue[2] = 4;else  dayTrue[2] = 0;
                        if(thu) dayTrue[3] = 5;else  dayTrue[3] = 0;
                        if(fri) dayTrue[4] = 6;else  dayTrue[4] = 0;
                        if(sat) dayTrue[5] = 7;else  dayTrue[5] = 0;
                        if(sun) dayTrue[6] = 1;else  dayTrue[6] = 0;

                        Calendar calendar = Calendar.getInstance();
                        int day = calendar.get(Calendar.DAY_OF_WEEK);
                        int x=0;
                        while(x<dayTrue.length) {

                            //          Toast.makeText(NagivationActivity.this,"dayTrue["+x+"]:" +dayTrue[x]+" day:"+day, Toast.LENGTH_SHORT).show();
                         //  Toast.makeText(NagivationActivity.this,"timeSet24hr " +timeSet24hr, Toast.LENGTH_SHORT).show();
                           if (dayTrue[x]==day && toTime.equals(timeSet24hr)) {
                             //   if (dayTrue[x]==day ) {

                                 //   Toast.makeText(NagivationActivity.this,"Same day found:" , Toast.LENGTH_SHORT).show();

                                //do something
                                DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("studentStartTrack").child(toDay);
                                Map<String,Object> map = new HashMap<String,Object>();


                                // String temp_key  = root.push().getKey();
                                // root.updateChildren(map);

                                DatabaseReference message_root = root.child(studentusername);
                                //  DatabaseReference message_root = root.child(mPost_key);
                                Map<String,Object> map2 = new HashMap<String,Object>();
                                map2.put("parent",currentid);
                                map2.put("enabled",true);
                                map2.put("date",toDay);
                                map2.put("timeEnd", convertMin(hdur));
                                map2.put("timeStarted",timeSet24hr);
                                map2.put("timeHome24hr1", timeHome24hr1);
                                map2.put("timeHome24hr2", timeHome24hr2);
                                map2.put("timeAllowance", timeAllowance);
                                message_root.updateChildren(map2);






                                if(!isAdded){
                                    isAdded =true;
                                    DatabaseReference root3= FirebaseDatabase.getInstance().getReference().child("trackMap").child(currentid).child(studentusername);
                                    String temp_key  = root3.push().getKey();
                                    DatabaseReference message_root3 = root3.child(toDay);
                                    Map<String,Object> map5= new HashMap<String,Object>();
                                    map5.put("date",toDay);
                                    map5.put("status","pending");
                                    map5.put("timeStarted",timeSet24hr);
                                    map5.put("getTimeS",convertMin(hdur));
                                    map5.put("start/0", origin_lat);
                                    map5.put("start/1", origin_lon);
                                    map5.put("end/0", dest_lat);
                                    map5.put("end/1", dest_lon);
                                    map5.put("image", childimage);
                                    message_root3.updateChildren(map5);



                                    DatabaseReference root4 = FirebaseDatabase.getInstance().getReference().child("mapTime").child(studentusername);
                                    DatabaseReference message_root4 = root4.child(toDay);
                                    Map<String,Object> map6 = new HashMap<String,Object>();
                                    map6.put("username",studentusername);
                                    map6.put("timeEnd",convertMin(hdur));
                                    map6.put("timeStarted",timeSet24hr);
                                    map6.put("start/0", origin_lat);
                                    map6.put("start/1", origin_lon);
                                    map6.put("end/0", dest_lat);
                                    map6.put("end/1", dest_lon);
                                    message_root4.updateChildren(map6);
                                }


                            }
                            x++;
                        }



                        // Toast.makeText(NagivationActivity.this,"trackUsers member:" +getUserKey, Toast.LENGTH_SHORT).show();

                    }

                }   else{
                   // Toast.makeText(NagivationActivity.this,"Cant get mapmonitor data" , Toast.LENGTH_SHORT).show();

                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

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
        second = Calendar.getInstance().get(Calendar.SECOND);

    }
    private  String convertMin(String time) {
        String finaltime = "";
        String timeVal =  time.replace(" ", "");
        String minW = "mins";
        int minPos = time.indexOf(minW);
        String hrW = "hr";
        int hrPos = time.indexOf(hrW);
        int mintot=0;
        if(minPos!=-1 && hrPos!=-1){ // hour and minute

            timeVal = timeVal.replace("hr", ".");
            timeVal = timeVal.replace("mins", "");
            timeVal = timeVal.replace("min", "");
            timeVal = timeVal.replace("hrs", "");
            StringTokenizer tokens = new StringTokenizer(timeVal, ".");
            String hour = tokens.nextToken();
            String min = tokens.nextToken();
            mintot = (Integer.parseInt(hour)*60)+(Integer.parseInt(min));

        }else if(minPos!=-1 && hrPos==-1){ // minute only

            timeVal = timeVal.replace("mins", "");
            timeVal = timeVal.replace("min", "");
            int timec = (Integer.parseInt(timeVal));
            mintot = timec;

        }else if(minPos==-1 && hrPos!=-1){ // hour only

            timeVal = timeVal.replace("hr", "");
            timeVal = timeVal.replace("hrs", "");
            int timec = (Integer.parseInt(timeVal));
            mintot =  timec*60;
        }else{

        }
        finaltime = String.valueOf(mintot);

        return finaltime ;
    }

    private static String pad(int c) {
        if (c >= 10)
            return String.valueOf(c);
        else
            return "0" + String.valueOf(c);
    }
    @Override
    public void onConnected(@Nullable Bundle bundle) {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(1000);
        mLocationRequest.setFastestInterval(1000);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleApiClient, mLocationRequest, this);

    }

    @Override
    public void onConnectionSuspended(int i) {
        DatabaseReference onlinedb = FirebaseDatabase.getInstance().getReference().child("online");
        DatabaseReference message_root = onlinedb.child(currentid);
        Map<String,Object> map2 = new HashMap<String,Object>();
        map2.put("status","offline");
        message_root.updateChildren(map2);
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    @Override
    protected void onStop() {
        super.onStop();

    }
}

