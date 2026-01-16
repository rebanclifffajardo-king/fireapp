package com.example.fireapp.fireapp;


import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.Nullable;

import android.support.annotation.RequiresApi;
import android.support.design.widget.TabLayout;
import android.support.v4.app.Fragment;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
public class FragmentMenu extends Fragment {
    private static final String TAG = FragmentMenu.class.getSimpleName();
    private   int FRAGMENT_COUNT=6;
    private TabLayout tabLayout;
    private ViewPager viewPager;
    private String typeVal;

    private MediaPlayer mediaPlayer;
    private      TabLayout.Tab tabCall,tabCall1,tabCall2,tabCall3,tabCall4,tabCall5;

    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private String currentid =  mAuth.getCurrentUser().getUid();

    public FragmentMenu() {
    }
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
         View view = inflater.inflate(R.layout.fragment_menu, container, false);
         mediaPlayer = MediaPlayer.create(getActivity(), R.raw.notif);


        tabLayout = (TabLayout)view.findViewById(R.id.tabs);
        viewPager = (ViewPager)view.findViewById(R.id.view_pager);


        getTypeForTab();


        return view;
    }
private void getType(){
    DatabaseReference roottype = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
    roottype.addListenerForSingleValueEvent(new ValueEventListener() {
        @Override
        public void onDataChange(DataSnapshot dataSnapshot) {
            if(dataSnapshot.exists()){
                String typeVal = (String) dataSnapshot.child("type").getValue();
                if(typeVal.equals("Parent")){
                    tabLayout.setupWithViewPager(viewPager);
                    tabCall = tabLayout.getTabAt(0);
                    tabCall1 = tabLayout.getTabAt(1);
                    tabCall2 = tabLayout.getTabAt(2);
                    tabCall3 = tabLayout.getTabAt(3);
                    tabCall4 = tabLayout.getTabAt(4);
                    tabCall5 = tabLayout.getTabAt(5);

                    View v4 = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab, null);
                    TextView tv4 = (TextView) v4.findViewById(R.id.textViewNotif);
                    tv4.setText(" 4 ");
                    tv4.setVisibility(View.INVISIBLE);
                    ImageView img4 = (ImageView) v4.findViewById(R.id.imgPic);
                    img4.setImageResource(R.drawable.ichomewhite);
                    tabCall5.setCustomView(v4);


                    selectPage(5);


                    getNotif(tabCall);
                    getChat(tabCall1);
                    getChatGroup(tabCall2);
                    getPost(tabCall3);
                    getChild(tabCall4);
                }else if(typeVal.equals("Teacher")){
                    tabLayout.setupWithViewPager(viewPager);
                    tabCall = tabLayout.getTabAt(0);
                    tabCall1 = tabLayout.getTabAt(1);
                    tabCall2 = tabLayout.getTabAt(2);
                    tabCall3 = tabLayout.getTabAt(3);

                    View v4 = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab, null);
                    TextView tv4 = (TextView) v4.findViewById(R.id.textViewNotif);
                    tv4.setVisibility(View.INVISIBLE);
                    ImageView img4 = (ImageView) v4.findViewById(R.id.imgPic);
                    img4.setImageResource(R.drawable.ichomewhite);
                    tabCall3.setCustomView(v4);


                    selectPage(3);



                    getChat(tabCall);
                    getChatGroup(tabCall1);
                    getPost(tabCall2);


                }else{
                    tabLayout.setupWithViewPager(viewPager);
                    tabCall = tabLayout.getTabAt(0);
                    tabCall2 = tabLayout.getTabAt(1);


                    View v4 = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab, null);
                    TextView tv4 = (TextView) v4.findViewById(R.id.textViewNotif);
                    tv4.setVisibility(View.INVISIBLE);
                    ImageView img4 = (ImageView) v4.findViewById(R.id.imgPic);
                    img4.setImageResource(R.drawable.ichomewhite);
                    tabCall2.setCustomView(v4);


                    selectPage(1);



                    getChat(tabCall);

                }


            }else{

            }
        }
        @Override
        public void onCancelled(DatabaseError databaseError) {
        }
    });
}

    private void getTypeForTab(){
        DatabaseReference roottype = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
        roottype.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                     typeVal = (String) dataSnapshot.child("type").getValue();
                    if(typeVal.equals("Parent")){
                        FRAGMENT_COUNT =6;
                        viewPager.setAdapter(new CustomFragmentPageAdapter(getChildFragmentManager()));


                        getType();




                        viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));
                        tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                            @Override
                            public void onTabSelected(TabLayout.Tab tab) {
                                int position=tab.getPosition();
                                if(position==0){
                                 //   DatabaseReference rnotif = FirebaseDatabase.getInstance().getReference().child("notif").child(currentid);
                                 //   rnotif.removeValue();
                                }else if(position==1){
                                   // DatabaseReference rnotif1 = FirebaseDatabase.getInstance().getReference().child("notifchat").child(currentid);
                                  //  rnotif1.removeValue();

                                }else if(position==2){
                               //     DatabaseReference rnotif2 = FirebaseDatabase.getInstance().getReference().child("notifchatgc").child(currentid);
                                  //  rnotif2.removeValue();

                                }else{
                                    //DatabaseReference rnotif2 = FirebaseDatabase.getInstance().getReference().child("notifpost").child(currentid);
                                  //  rnotif2.removeValue();
                                }


                                //  Toast.makeText(getActivity(), "position "+position, Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onTabUnselected(TabLayout.Tab tab) {

                            }

                            @Override
                            public void onTabReselected(TabLayout.Tab tab) {

                            }
                        });
                    }else if(typeVal.equals("Teacher")){
                        FRAGMENT_COUNT =4;
                        viewPager.setAdapter(new CustomFragmentPageAdapter(getChildFragmentManager()));


                        getType();




                        viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));
                        tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                            @Override
                            public void onTabSelected(TabLayout.Tab tab) {
                                int position=tab.getPosition();
                                if(position==0){
                                  //  DatabaseReference rnotif = FirebaseDatabase.getInstance().getReference().child("notifchat").child(currentid);
                                //    rnotif.removeValue();
                                }else if(position==1){
                                   // DatabaseReference rnotif1 = FirebaseDatabase.getInstance().getReference().child("notifchatgc").child(currentid);
                                  //  rnotif1.removeValue();

                                } else{
                                   // DatabaseReference rnotif1 = FirebaseDatabase.getInstance().getReference().child("notifpost").child(currentid);
                                   // rnotif1.removeValue();

                                }


                                //  Toast.makeText(getActivity(), "position "+position, Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onTabUnselected(TabLayout.Tab tab) {

                            }

                            @Override
                            public void onTabReselected(TabLayout.Tab tab) {

                            }
                        });

                    }else {
                        FRAGMENT_COUNT =2;
                        viewPager.setAdapter(new CustomFragmentPageAdapter(getChildFragmentManager()));


                        getType();




                        viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));
                        tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                            @Override
                            public void onTabSelected(TabLayout.Tab tab) {
                                int position=tab.getPosition();
                                if(position==0){
                                 //   DatabaseReference rnotif = FirebaseDatabase.getInstance().getReference().child("notifchat").child(currentid);
                                 //   rnotif.removeValue();
                                }else if(position==1){
                                   // DatabaseReference rnotif1 = FirebaseDatabase.getInstance().getReference().child("notifchatgc").child(currentid);
                                   // rnotif1.removeValue();

                                }else{
                                 //   DatabaseReference rnotif1 = FirebaseDatabase.getInstance().getReference().child("notifpost").child(currentid);
                                  //  rnotif1.removeValue();
                                }


                                //  Toast.makeText(getActivity(), "position "+position, Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onTabUnselected(TabLayout.Tab tab) {

                            }

                            @Override
                            public void onTabReselected(TabLayout.Tab tab) {

                            }
                        });
                    }


                }else{

                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });
    }

    private void getNotif(TabLayout.Tab tabCall){
        View v1 = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab, null);
       final TextView tv1 = (TextView) v1.findViewById(R.id.textViewNotif);
     //   tv1.setText(" 2 ");

        DatabaseReference rootnotif = FirebaseDatabase.getInstance().getReference().child("notif").child(currentid);
        rootnotif.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int count_=0;
                if(dataSnapshot.exists()){
                    count_=0;
                    int count = (int) dataSnapshot.getChildrenCount();
                    count_=count;

                    String counter="";
                    if(count_==0){
                        counter="";
                        tv1.setVisibility(View.INVISIBLE);
                    }else{
                        counter = ""+count_;
                        tv1.setText(counter);
                        tv1.setVisibility(View.VISIBLE);

                        mediaPlayer.start();
                    }

                }else{
                    tv1.setVisibility(View.INVISIBLE);
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });


        ImageView img1 = (ImageView) v1.findViewById(R.id.imgPic);
        img1.setImageResource(R.drawable.icnotifwhite);
        tabCall.setCustomView(v1);


    }
    private void getChat( TabLayout.Tab tabCall1){
        View v = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab, null);
        final TextView tv = (TextView) v.findViewById(R.id.textViewNotif);

        tv.setVisibility(View.INVISIBLE);
        DatabaseReference rootnotif = FirebaseDatabase.getInstance().getReference().child("notifchat").child(currentid);
        rootnotif.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int count_=0;
                if(dataSnapshot.exists()){
                    count_=0;
                    int count = (int) dataSnapshot.getChildrenCount();
                    count_=count;

                    String counter="";
                    if(count_==0){
                        counter="";
                        tv.setVisibility(View.INVISIBLE);
                    }else{
                        counter = ""+count_;
                        tv.setText(counter);
                        tv.setVisibility(View.VISIBLE);
                      mediaPlayer.start();


                    }

                }else{
                    tv.setVisibility(View.INVISIBLE);
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });


        ImageView img = (ImageView) v.findViewById(R.id.imgPic);
        img.setImageResource(R.drawable.icwhitemsgicon);
        tabCall1.setCustomView(v);
    }






    private void getChatGroup( TabLayout.Tab tabCall2){
        View v = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab, null);
        final TextView tv = (TextView) v.findViewById(R.id.textViewNotif);

        tv.setVisibility(View.INVISIBLE);
        DatabaseReference rootnotif = FirebaseDatabase.getInstance().getReference().child("notifchatgc").child(currentid);
        rootnotif.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int count_=0;
                if(dataSnapshot.exists()){
                    count_=0;
                    int count = (int) dataSnapshot.getChildrenCount();
                    count_=count;

                    String counter="";
                    if(count_==0){
                        counter="";
                        tv.setVisibility(View.INVISIBLE);
                    }else{
                        counter = ""+count_;
                        tv.setText(counter);
                        tv.setVisibility(View.VISIBLE);
                       mediaPlayer.start();
                    }

                }else{
                    tv.setVisibility(View.INVISIBLE);
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });


        ImageView img = (ImageView) v.findViewById(R.id.imgPic);
        img.setImageResource(R.drawable.ic_classroom);
        tabCall2.setCustomView(v);
    }

    private void getPost(TabLayout.Tab tabCall3){
        View v2 = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab, null);
       final TextView tv2 = (TextView) v2.findViewById(R.id.textViewNotif);

        tv2.setVisibility(View.INVISIBLE);

        DatabaseReference rootnotif = FirebaseDatabase.getInstance().getReference().child("notifpost").child(currentid);
        rootnotif.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int count_=0;
                if(dataSnapshot.exists()){
                    count_=0;
                    int count = (int) dataSnapshot.getChildrenCount();
                    count_=count;

                    String counter="";
                    if(count_==0){
                        counter="";
                        tv2.setVisibility(View.INVISIBLE);
                    }else{
                        counter = ""+count_;
                        tv2.setText(counter);
                        tv2.setVisibility(View.VISIBLE);

                    }

                }else{
                    tv2.setVisibility(View.INVISIBLE);
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });



        ImageView img2 = (ImageView) v2.findViewById(R.id.imgPic);
        img2.setImageResource(R.drawable.icpostwhite);
        tabCall3.setCustomView(v2);
    }
    private void getChild(TabLayout.Tab tabCall4){
        View v3 = LayoutInflater.from(getActivity()).inflate(R.layout.custom_tab, null);
        TextView tv3 = (TextView) v3.findViewById(R.id.textViewNotif);
        tv3.setText(" 4 ");
        tv3.setVisibility(View.INVISIBLE);
        ImageView img3 = (ImageView) v3.findViewById(R.id.imgPic);
        img3.setImageResource(R.drawable.icchildwhite);
        tabCall4.setCustomView(v3);
    }




    void selectPage(int pageIndex){
        tabLayout.setScrollPosition(pageIndex,0f,true);
        viewPager.setCurrentItem(pageIndex);
    }


    public class CustomFragmentPageAdapter extends FragmentPagerAdapter {
        private FirebaseAuth mAuth= FirebaseAuth.getInstance();
        private String currentid =  mAuth.getCurrentUser().getUid();



        public CustomFragmentPageAdapter(FragmentManager fm) {
            super(fm);
        }

        @Override
        public Fragment getItem(int position) {
            if(typeVal.equals("Parent")){
                switch (position){


                    case 0:

                        return new FragmentNotif();

                    case 1:
                        return new FragmentChat();


                    case 2:
                        return new FragmentChatParent();

                    case 3:
                        return new FragmentPost();
                    case 4:
                        return new FragmentChildren();
                    case 5:
                        return new HomeFragment();
                }
            }else   if(typeVal.equals("Teacher")){
                switch (position){
                    case 0:
                        return new FragmentChat();
                    case 1:
                        return new FragmentChatTeacher();
                    case 2:
                        return new FragmentPost();
                    case 3:
                        return new HomeFragment();


                }
            }else  {
                switch (position){
                    case 0:
                        return new FragmentChat();
                    case 1:
                        return new HomeFragment();



                }
            }


            return null;
        }

        @Override
        public int getCount() {
            return FRAGMENT_COUNT;
        }

        @Override
        public CharSequence getPageTitle(int position) {
            switch (position){
                case 0:
                    //  return "NOTIF";
                case 1:
                    //  return "CHAT";
                case 2:
                    //  return "POST";
                case 3:
                    //  return "CHILDREN";
                case 4:
                    //  return "HOME";
                case 5:
                    //  return "HOME";
            }
            return null;
        }
    }

    @Override
    public void onStop() {
        super.onStop();
    }
}
