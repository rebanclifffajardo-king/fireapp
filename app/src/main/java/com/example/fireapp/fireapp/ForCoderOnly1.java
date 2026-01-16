package com.example.fireapp.fireapp;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.widget.Button;
import android.widget.TextView;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.StringTokenizer;
import java.util.TimeZone;

public class ForCoderOnly1 extends AppCompatActivity {
    private TextView txtHour,txtMin,txtTime,txtAllmin;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_for_coder_only1);
        txtHour= (TextView) findViewById(R.id.txtHour);
        txtMin= (TextView) findViewById(R.id.txtMin);
        txtTime= (TextView) findViewById(R.id.txtTime);
        txtAllmin= (TextView) findViewById(R.id.txtAllmin);
        /*
        String time = "1 hr";
        txtTime.setText(time);
        String timeVal =  time.replace(" ", "");
        txtMin.setText(timeVal);

        String minW = "min";
        int minPos = time.indexOf(minW);
        String hrW = "hr";
        int hrPos = time.indexOf(hrW);


        int mintot=0;
        if(minPos!=-1 && hrPos!=-1){ // hour and minute

             timeVal = timeVal.replace("hr", ".");
             timeVal = timeVal.replace("min", "");
            StringTokenizer tokens = new StringTokenizer(timeVal, ".");
            String hour = tokens.nextToken();
            String min = tokens.nextToken();
           mintot = (Integer.parseInt(hour)*60)+(Integer.parseInt(min));

        }else if(minPos!=-1 && hrPos==-1){ // minute only

            timeVal = timeVal.replace("min", "");
            int timec = (Integer.parseInt(timeVal));
            mintot = timec;

        }else if(minPos==-1 && hrPos!=-1){ // hour only

            timeVal = timeVal.replace("hr", "");
            int timec = (Integer.parseInt(timeVal));
            mintot =  timec*60;
        }else{

        }
*/
        /*
        Calendar calendar = Calendar.getInstance();

        DateFormat df = new SimpleDateFormat("EEE, d MMM yyyy, HH:mm");
        String date = df.format(Calendar.getInstance().getTime());
        int day1 = calendar.get(Calendar.DAY_OF_WEEK);
       // txtHour.setText(date_);
        txtHour.setText(String.valueOf(day1));
        txtAllmin.setText(String.valueOf(date));
      //  txtHour.setText(timeVal);

      //  txtAllmin.setText(String.valueOf(mintot) );
      */
        String target = "09:10";
        String start = "08:00";
        String end = "10:00";

        txtAllmin.setText(String.valueOf(isHourInInterval(target, start, end)));
        txtHour.setText(String.valueOf(isHourInInterval2(target, start, end)));
    }
    public static boolean isHourInInterval(String target, String start, String end) {
        if(start.compareTo(end) <= 0)
            return ((target.compareTo(start) >= 0) && (target.compareTo(end) <= 0));
        else
            return ((target.compareTo(start) >= 0) || (target.compareTo(end) <= 0));
    }
    public static String isHourInInterval2(String target, String start, String end) {

            if ((target.compareTo(end) > 0)){
            return "beyond time!";
            }
        else{
                if(((target.compareTo(start) >= 0) && (target.compareTo(end) <= 0))){
                    return "in range already";
                }else{
                    return "not yet happening!";
                }

            }

    }

    public static boolean isHourInInterval1(final String target, final String start, final String end) {

        if (start.compareTo(end) < 0) {

            return ((target.compareTo(start) >= 0) && (target.compareTo(end) <= 0));

        } else {

            if (target.compareTo(start) <= 0) {

                return target.compareTo(end) <= 0;

            } else {

                return target.compareTo(end) >= 0;

            }

        }

    }
}
