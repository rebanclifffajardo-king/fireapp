package com.example.fireapp.fireapp;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.StringTokenizer;

public class MapsActivitySched extends AppCompatActivity {
    private EditText txtTime,txtTimeAllowance,txtTimeHome1,txtTimeHome2;
    private TextView txtDays,txtTime24hr,txtTimeHome24hr1,txtTimeHome24hr2;
    private Button btnAll,btnWeekdays,btnWeekend,btnConfirm;
    private CheckBox cbAll,cbWeekdays,cbWeekend;
    private Button btnMon,btnTue,btnWed,btnThu,btnFri,btnSat,btnSun;


    private boolean mon,tue,wed,thu,fri,satr,sun;
    private String daySet="";
    private String[] currentUserIDVal;
    private String  mPost_key,childimage;
    private String  hloc,hdes,hdis,hdur;

    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();
    private DatabaseReference root;

    private int hour,minute,second;
    private int year;
    private int month;
    private int day;

    String Sorigin_lat,Sorigin_lon,Sdest_lat,Sdest_lon;
    Double origin_lat,origin_lon,dest_lat,dest_lon;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps_sched);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Set Schedule");

        mPost_key = getIntent().getExtras().getString("mPost_key");
        currentUserIDVal = getIntent().getStringArrayExtra("stringChildren");
        hloc = getIntent().getExtras().getString("hloc");
        hdes = getIntent().getExtras().getString("hdes");
        hdis = getIntent().getExtras().getString("hdis");
        hdur = getIntent().getExtras().getString("hdur");
        Sorigin_lat = getIntent().getExtras().getString("origin_lat");
        Sorigin_lon = getIntent().getExtras().getString("origin_lon");
        Sdest_lat = getIntent().getExtras().getString("dest_lat");
        Sdest_lon = getIntent().getExtras().getString("dest_lon");


        origin_lat = Double.parseDouble(Sorigin_lat);
        origin_lon = Double.parseDouble(Sorigin_lon);
        dest_lat = Double.parseDouble(Sdest_lat);
        dest_lon = Double.parseDouble(Sdest_lon);
        gethisname();


        txtTime=(EditText) findViewById(R.id.txtTime);
        txtTimeAllowance=(EditText) findViewById(R.id.txtTimeAllowance);
        txtTimeHome1=(EditText) findViewById(R.id.txtTimeHome1);
        txtTimeHome2=(EditText) findViewById(R.id.txtTimeHome2);
        txtDays=(TextView) findViewById(R.id.txtDays);
        txtTime24hr=(TextView) findViewById(R.id.txtTime24hr);
        txtTimeHome24hr1=(TextView) findViewById(R.id.txtTimeHome24hr1);
        txtTimeHome24hr2=(TextView) findViewById(R.id.txtTimeHome24hr2);
        btnAll=(Button) findViewById(R.id.btnAll);
        btnWeekdays=(Button) findViewById(R.id.btnWeekdays);
        btnWeekend=(Button) findViewById(R.id.btnWeekend);
        cbAll=(CheckBox) findViewById(R.id.cbAll);
        cbWeekdays=(CheckBox) findViewById(R.id.cbWeekdays);
        cbWeekend=(CheckBox) findViewById(R.id.cbWeekend);
        btnMon=(Button) findViewById(R.id.btnMon);
        btnTue=(Button) findViewById(R.id.btnTue);
        btnWed=(Button) findViewById(R.id.btnWed);
        btnThu=(Button) findViewById(R.id.btnThu);
        btnFri=(Button) findViewById(R.id.btnFri);
        btnSat=(Button) findViewById(R.id.btnSat);
        btnSun=(Button) findViewById(R.id.btnSun);
        btnConfirm=(Button) findViewById(R.id.btnConfirm);


        txtTime.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                // TODO Auto-generated method stub
                if(hasFocus)
                {
                    Calendar mcurrentTime = Calendar.getInstance();
                    int hour = mcurrentTime.get(Calendar.HOUR_OF_DAY);
                    int minute = mcurrentTime.get(Calendar.MINUTE);
                    TimePickerDialog mTimePicker;
                    mTimePicker = new TimePickerDialog(MapsActivitySched.this, new TimePickerDialog.OnTimeSetListener() {
                        @Override
                        public void onTimeSet(TimePicker timePicker, int selectedHour, int selectedMinute) {
                            txtTime.setText( convert2digits(convert12hr(selectedHour)) + ":" + convert2digits(selectedMinute) +" "+ checkAMPM(selectedHour));
                            txtTime24hr.setText( (selectedHour) + ":" + convert2digits(selectedMinute));

                        }
                    }, hour, minute, true);

                    mTimePicker.setTitle("Select Time");
                    mTimePicker.show();
                }

            }
        });
        txtTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar mcurrentTime = Calendar.getInstance();
                int hour = mcurrentTime.get(Calendar.HOUR_OF_DAY);
                int minute = mcurrentTime.get(Calendar.MINUTE);
                TimePickerDialog mTimePicker;
                mTimePicker = new TimePickerDialog(MapsActivitySched.this, new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker timePicker, int selectedHour, int selectedMinute) {
                        txtTime.setText( convert2digits(convert12hr(selectedHour)) + ":" + convert2digits(selectedMinute) +" "+ checkAMPM(selectedHour));
                        txtTime24hr.setText( (selectedHour) + ":" + convert2digits(selectedMinute));

                    }
                }, hour, minute, true);

                mTimePicker.setTitle("Select Time");
                mTimePicker.show();
            }
        });

        txtTimeHome1.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                // TODO Auto-generated method stub
                if(hasFocus)
                {
                    Calendar mcurrentTime = Calendar.getInstance();
                    int hour = mcurrentTime.get(Calendar.HOUR_OF_DAY);
                    int minute = mcurrentTime.get(Calendar.MINUTE);
                    TimePickerDialog mTimePicker;
                    mTimePicker = new TimePickerDialog(MapsActivitySched.this, new TimePickerDialog.OnTimeSetListener() {
                        @Override
                        public void onTimeSet(TimePicker timePicker, int selectedHour, int selectedMinute) {
                            txtTimeHome1.setText( convert2digits(convert12hr(selectedHour)) + ":" + convert2digits(selectedMinute) +" "+ checkAMPM(selectedHour));
                            txtTimeHome24hr1.setText( convert2digits(selectedHour) + ":" + convert2digits(selectedMinute));

                        }
                    }, hour, minute, true);

                    mTimePicker.setTitle("Select Time");
                    mTimePicker.show();
                }

            }
        });
        txtTimeHome1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar mcurrentTime = Calendar.getInstance();
                int hour = mcurrentTime.get(Calendar.HOUR_OF_DAY);
                int minute = mcurrentTime.get(Calendar.MINUTE);
                TimePickerDialog mTimePicker;
                mTimePicker = new TimePickerDialog(MapsActivitySched.this, new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker timePicker, int selectedHour, int selectedMinute) {
                        txtTimeHome1.setText( convert2digits(convert12hr(selectedHour)) + ":" + convert2digits(selectedMinute) +" "+ checkAMPM(selectedHour));
                        txtTimeHome24hr1.setText( convert2digits(selectedHour) + ":" + convert2digits(selectedMinute));

                    }
                }, hour, minute, true);

                mTimePicker.setTitle("Select Time");
                mTimePicker.show();
            }
        });

        txtTimeHome2.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                // TODO Auto-generated method stub
                if(hasFocus)
                {
                    Calendar mcurrentTime = Calendar.getInstance();
                    int hour = mcurrentTime.get(Calendar.HOUR_OF_DAY);
                    int minute = mcurrentTime.get(Calendar.MINUTE);
                    TimePickerDialog mTimePicker;
                    mTimePicker = new TimePickerDialog(MapsActivitySched.this, new TimePickerDialog.OnTimeSetListener() {
                        @Override
                        public void onTimeSet(TimePicker timePicker, int selectedHour, int selectedMinute) {
                            txtTimeHome2.setText( convert2digits(convert12hr(selectedHour)) + ":" + convert2digits(selectedMinute) +" "+ checkAMPM(selectedHour));
                            txtTimeHome24hr2.setText( convert2digits(selectedHour) + ":" + convert2digits(selectedMinute));

                        }
                    }, hour, minute, true);

                    mTimePicker.setTitle("Select Time");
                    mTimePicker.show();
                }

            }
        });
        txtTimeHome2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar mcurrentTime = Calendar.getInstance();
                int hour = mcurrentTime.get(Calendar.HOUR_OF_DAY);
                int minute = mcurrentTime.get(Calendar.MINUTE);
                TimePickerDialog mTimePicker;
                mTimePicker = new TimePickerDialog(MapsActivitySched.this, new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker timePicker, int selectedHour, int selectedMinute) {
                        txtTimeHome2.setText( convert2digits(convert12hr(selectedHour)) + ":" + convert2digits(selectedMinute) +" "+ checkAMPM(selectedHour));
                        txtTimeHome24hr2.setText( convert2digits(selectedHour) + ":" + convert2digits(selectedMinute));

                    }
                }, hour, minute, true);

                mTimePicker.setTitle("Select Time");
                mTimePicker.show();
            }
        });
        btnAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cbAll.setChecked(true);
                cbWeekdays.setChecked(false);
                cbWeekend.setChecked(false);
              //  txtDays.setText("Mon Tue Wed Thu Fri Sat Sun >");
                mon=true;
                tue=true;
                wed=true;
                thu=true;
                fri=true;
                satr=true;
                sun=true;
                checkCustomDay();
                btnSun.setBackgroundResource(R.drawable.rounded_btn);
                btnSat.setBackgroundResource(R.drawable.rounded_btn);

                btnMon.setBackgroundResource(R.drawable.rounded_btn);
                btnTue.setBackgroundResource(R.drawable.rounded_btn);
                btnWed.setBackgroundResource(R.drawable.rounded_btn);
                btnThu.setBackgroundResource(R.drawable.rounded_btn);
                btnFri.setBackgroundResource(R.drawable.rounded_btn);


            }
        });
        btnWeekdays.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cbWeekdays.setChecked(true);
                cbAll.setChecked(false);
                cbWeekend.setChecked(false);
                mon=true;
                tue=true;
                wed=true;
                thu=true;
                fri=true;
                satr=false;
                sun=false;
               // txtDays.setText("Mon Tue Wed Thu Fri >");

                checkCustomDay();
                btnSun.setBackgroundResource(R.drawable.rounded_btn1 );
                btnSat.setBackgroundResource(R.drawable.rounded_btn1);

                btnMon.setBackgroundResource(R.drawable.rounded_btn);
                btnTue.setBackgroundResource(R.drawable.rounded_btn);
                btnWed.setBackgroundResource(R.drawable.rounded_btn);
                btnThu.setBackgroundResource(R.drawable.rounded_btn);
                btnFri.setBackgroundResource(R.drawable.rounded_btn );

            }
        });
        btnWeekend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cbWeekend.setChecked(true);
                cbWeekdays.setChecked(false);
                cbAll.setChecked(false);

                //txtDays.setText("Sat Sun >");
                mon=false;
                tue=false;
                wed=false;
                thu=false;
                fri=false;
                satr=true;
                sun=true;


                checkCustomDay();
                btnSun.setBackgroundResource(R.drawable.rounded_btn);
                btnSat.setBackgroundResource(R.drawable.rounded_btn);

                btnMon.setBackgroundResource(R.drawable.rounded_btn1);
                btnTue.setBackgroundResource(R.drawable.rounded_btn1);
                btnWed.setBackgroundResource(R.drawable.rounded_btn1);
                btnThu.setBackgroundResource(R.drawable.rounded_btn1);
                btnFri.setBackgroundResource(R.drawable.rounded_btn1);


            }
        });
//custom
        btnMon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cbWeekend.setChecked(false);
                cbWeekdays.setChecked(false);
                cbAll.setChecked(false);
                mon = !mon;
                checkCustomDay();
                v.setBackgroundResource(mon ? R.drawable.rounded_btn : R.drawable.rounded_btn1);
            }
        });
        btnTue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cbWeekend.setChecked(false);
                cbWeekdays.setChecked(false);
                cbAll.setChecked(false);
                tue = !tue;
                checkCustomDay();
                v.setBackgroundResource(tue ? R.drawable.rounded_btn : R.drawable.rounded_btn1);
            }
        });
        btnWed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cbWeekend.setChecked(false);
                cbWeekdays.setChecked(false);
                cbAll.setChecked(false);
                wed = !wed;
                checkCustomDay();
                v.setBackgroundResource(wed ? R.drawable.rounded_btn : R.drawable.rounded_btn1);
            }
        });
        btnThu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cbWeekend.setChecked(false);
                cbWeekdays.setChecked(false);
                cbAll.setChecked(false);
                thu = !thu;
                checkCustomDay();
                v.setBackgroundResource(thu ? R.drawable.rounded_btn : R.drawable.rounded_btn1);

            }
        });
        btnFri.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cbWeekend.setChecked(false);
                cbWeekdays.setChecked(false);
                cbAll.setChecked(false);
                fri = !fri;
                checkCustomDay();
                v.setBackgroundResource(fri ? R.drawable.rounded_btn : R.drawable.rounded_btn1);

            }
        });
        btnSat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cbWeekend.setChecked(false);
                cbWeekdays.setChecked(false);
                cbAll.setChecked(false);
                satr = !satr;
                checkCustomDay();
                v.setBackgroundResource(satr? R.drawable.rounded_btn : R.drawable.rounded_btn1);

            }
        });
        btnSun.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cbWeekend.setChecked(false);
                cbWeekdays.setChecked(false);
                cbAll.setChecked(false);
                sun = !sun;
                checkCustomDay();
                v.setBackgroundResource(sun ? R.drawable.rounded_btn : R.drawable.rounded_btn1);

            }
        });
        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setCurrentDateOnView();
                String toDay = (new StringBuilder().append(year).append("-").append(pad(month + 1)).append("-").append(pad(day))).toString();
                String toTime=(new StringBuilder().append(hour).append(":").append(pad(minute))).toString();
                String toTime1=(new StringBuilder().append(hour).append(":").append(pad(minute))).append(":").append(pad(second)).toString();

                String timeSet = txtTime.getText().toString();
                String timeSet24hr = txtTime24hr.getText().toString();
                String timeHome1= txtTimeHome1.getText().toString();
                String timeHome2= txtTimeHome2.getText().toString();
                String timeHome24hr1= txtTimeHome24hr1.getText().toString();
                String timeHome24hr2= txtTimeHome24hr2.getText().toString();
                String timeAllowance= txtTimeAllowance.getText().toString();
                if(!TextUtils.isEmpty(timeSet)  && !TextUtils.isEmpty(daySet) && !TextUtils.isEmpty(timeHome1)&& !TextUtils.isEmpty(timeHome2)&& !TextUtils.isEmpty(timeAllowance)){

                    root = FirebaseDatabase.getInstance().getReference().child("mapMonitor").child(currentid);
                    Map<String,Object> map = new HashMap<String,Object>();
                    String temp_key  = root.push().getKey();
                    // root.updateChildren(map);
                    DatabaseReference message_root = root.child(mPost_key);
                    //  DatabaseReference message_root = root.child(mPost_key);
                    Map<String,Object> map2 = new HashMap<String,Object>();
                    map2.put("username",mPost_key);
                    map2.put("hloc", hloc);
                    map2.put("hdes", hdes);
                    map2.put("hdis", hdis);
                    map2.put("hdur", hdur);
                    map2.put("timeSet", timeSet);
                    map2.put("timeSet24hr", timeSet24hr);
                    map2.put("timeHome1", timeHome1);
                    map2.put("timeHome2", timeHome2);
                    map2.put("timeHome24hr1", timeHome24hr1);
                    map2.put("timeHome24hr2", timeHome24hr2);
                    map2.put("timeAllowance", timeAllowance);
                    map2.put("mon", mon);
                    map2.put("tue", tue);
                    map2.put("wed", wed);
                    map2.put("thu", thu);
                    map2.put("fri", fri);
                    map2.put("sat", satr);
                    map2.put("sun", sun);
                    map2.put("date", toDay);
                    map2.put("start/0", origin_lat);
                    map2.put("start/1", origin_lon);
                    map2.put("end/0", dest_lat);
                    map2.put("end/1", dest_lon);
                    map2.put("image", childimage);


                    message_root.updateChildren(map2);


                    DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("studentStartTrack").child(toDay);
                    DatabaseReference message_root1 = root.child(mPost_key);
                    //  DatabaseReference message_root = root.child(mPost_key);
                    Map<String,Object> map3 = new HashMap<String,Object>();
                    map3.put("parent",currentid);
                    map3.put("enabled",false);
                    map3.put("date",toDay);
                    map3.put("timeEnd", convertMin(hdur));
                    map3.put("timeStarted",timeSet24hr);
                    map3.put("timeHome24hr1", timeHome24hr1);
                    map3.put("timeHome24hr2", timeHome24hr2);
                    map3.put("timeAllowance", timeAllowance);
                    message_root1.updateChildren(map3);


                    DatabaseReference root2= FirebaseDatabase.getInstance().getReference().child("track").child(currentid);
                    Map<String,Object> map4 = new HashMap<String,Object>();
                    map4.put("start",true);
                    map4.put("notifstart",true);
                    map4.put("notifend",false);
                    map4.put("end",false);
                    root2.updateChildren(map4);



                    Toast.makeText(MapsActivitySched.this,"Success!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MapsActivitySched.this, UserLocationActivity.class);
                    intent.putExtra("mPost_key", mPost_key);
                    intent.putExtra("stringChildren", currentUserIDVal);
                    startActivity(intent);
                }else{
                    Toast.makeText(MapsActivitySched.this,"Complete Field/s!", Toast.LENGTH_SHORT).show();

                }

            }
        });

    }

    public void cbWeekenditemClicked(View v) {
        //code to check if this checkbox is checked!
        CheckBox checkBox = (CheckBox)v;
        if(checkBox.isChecked()){
            cbWeekend.setChecked(true);
            cbWeekdays.setChecked(false);
            cbAll.setChecked(false);
            //txtDays.setText("Sat Sun >");
            mon=false;
            tue=false;
            wed=false;
            thu=false;
            fri=false;
            satr=true;
            sun=true;
            checkCustomDay();
            //   Toast.makeText(MapsActivitySched1.this,"Weekdays!", Toast.LENGTH_SHORT).show();

            btnSun.setBackgroundResource(R.drawable.rounded_btn );
            btnSat.setBackgroundResource(R.drawable.rounded_btn);

            btnMon.setBackgroundResource(R.drawable.rounded_btn1 );
            btnTue.setBackgroundResource(R.drawable.rounded_btn1 );
            btnWed.setBackgroundResource(R.drawable.rounded_btn1 );
            btnThu.setBackgroundResource(R.drawable.rounded_btn1 );
            btnFri.setBackgroundResource(R.drawable.rounded_btn1 );

        }
    }
    public void cbWeekdayitemClicked(View v) {
        //code to check if this checkbox is checked!
        CheckBox checkBox = (CheckBox)v;
        if(checkBox.isChecked()){
            cbWeekdays.setChecked(true);
            cbAll.setChecked(false);
            cbWeekend.setChecked(false);
            mon=true;
            tue=true;
            wed=true;
            thu=true;
            fri=true;
            satr=false;
            sun=false;
            // txtDays.setText("Mon Tue Wed Thu Fri >");
            checkCustomDay();

            btnSun.setBackgroundResource(R.drawable.rounded_btn1 );
            btnSat.setBackgroundResource(R.drawable.rounded_btn1);

            btnMon.setBackgroundResource(R.drawable.rounded_btn);
            btnTue.setBackgroundResource(R.drawable.rounded_btn);
            btnWed.setBackgroundResource(R.drawable.rounded_btn);
            btnThu.setBackgroundResource(R.drawable.rounded_btn);
            btnFri.setBackgroundResource(R.drawable.rounded_btn );


        }
    }
    public void cbAllitemClicked(View v) {
        //code to check if this checkbox is checked!
        CheckBox checkBox = (CheckBox)v;
        if(checkBox.isChecked()){
            cbAll.setChecked(true);
            cbWeekdays.setChecked(false);
            cbWeekend.setChecked(false);
            //  txtDays.setText("Mon Tue Wed Thu Fri Sat Sun >");
            mon=true;
            tue=true;
            wed=true;
            thu=true;
            fri=true;
            satr=true;
            sun=true;
            checkCustomDay();

            btnSun.setBackgroundResource(R.drawable.rounded_btn);
            btnSat.setBackgroundResource(R.drawable.rounded_btn);

            btnMon.setBackgroundResource(R.drawable.rounded_btn);
            btnTue.setBackgroundResource(R.drawable.rounded_btn);
            btnWed.setBackgroundResource(R.drawable.rounded_btn);
            btnThu.setBackgroundResource(R.drawable.rounded_btn);
            btnFri.setBackgroundResource(R.drawable.rounded_btn);

        }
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
    private void checkCustomDay(){
        String monS="",tueS="",wedS="",thuS="",friS="",satS="",sunS="";

        if(mon) monS="Mon";
        if(tue) tueS="Tue";
        if(wed) wedS="Wed";
        if(thu) thuS="Thu";
        if(fri) friS="Fri";
        if(satr) satS="Sat";
        if(sun) sunS="Sun";
        txtDays.setText(monS+" "+tueS+" "+wedS+" "+thuS+" "+friS+" "+satS+" "+sunS+" >");
        daySet =monS+""+tueS+""+wedS+""+thuS+""+friS+""+satS+""+sunS;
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

    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_sched,menu);
        Drawable yourdrawable = menu.getItem(0).getIcon(); // change 0 with 1,2 ...
        yourdrawable.mutate();
        yourdrawable.setColorFilter(getResources().getColor(R.color.colorwhite), PorterDuff.Mode.SRC_IN);
         return super.onCreateOptionsMenu(menu);

    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
               /*
                Intent intent = new Intent(MapsActivitySched.this, NagivationActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
                */
                return true;
            case R.id.menuSchedDone:


              //  startActivity(new Intent(MapsActivitySched.this,PostActivity1.class));
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }

    }

}
