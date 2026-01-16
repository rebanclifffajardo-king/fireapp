package com.example.fireapp.fireapp;
import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import de.hdodenhof.circleimageview.CircleImageView;

public class AllStudent1 extends AppCompatActivity {
    private FirebaseAuth mAuth= FirebaseAuth.getInstance();

    private String currentid =  mAuth.getCurrentUser().getUid();
  //   private String currentid =  "a9DJml6CyBgr8OBv9vTAvOKDjm73";

    DatabaseReference rootmembers;

    private ProgressBar progressBar2;

    List<String> childrenList = new ArrayList<String>();

    private RecyclerView mBlogList;

    private Button btnProc;
    PeopleAdapter mAdapter;



    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_student1);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Select Your Children");

        progressBar2 = (ProgressBar)findViewById(R.id.progressBar2);

        btnProc= (Button) findViewById(R.id.btnProc);
        mBlogList = (RecyclerView) findViewById(R.id.listMembers);
        mBlogList.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        mBlogList.setLayoutManager(linearLayoutManager);

        //getMembers();
        rootmembers = FirebaseDatabase.getInstance().getReference().child("Users");
        myChildren();
        getData();

        //   mBlogList.setAdapter(firebaseRecyclerAdapter);

        btnProc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AllStudent1.this, LoginForm.class);
                startActivity(intent);

            }
        });

    }
    private void  myChildren(){

        DatabaseReference  mychildren = FirebaseDatabase.getInstance().getReference().child("Children").child(currentid);
        mychildren.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    childrenList.add(key);


                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void  getData(){
        final List<PeopleObject>  trackList = new ArrayList<PeopleObject>();
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").orderByChild("type").equalTo("Student");

        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int count = (int) dataSnapshot.getChildrenCount();
                trackList.clear();
                mAdapter = new PeopleAdapter(AllStudent1.this, trackList);
                mBlogList.setAdapter(mAdapter);
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String name = (String) childSnapShot.child("name").getValue();
                    String email = (String) childSnapShot.child("email").getValue();
                    String image = (String) childSnapShot.child("image").getValue();;
                    String key = (String) childSnapShot.getKey();

                    if(!(isFoundinChildren(key))){
                        trackList.add(new PeopleObject(image, name,key,key));

                    }


                }
                mAdapter = new PeopleAdapter(AllStudent1.this, trackList);
                mBlogList.setAdapter(mAdapter);
                mAdapter.notifyDataSetChanged();
                progressBar2.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });


    }
    private boolean isFoundinChildren(String usernameuidVal){

        boolean isfound=false;
        for (String childrenItem : childrenList){

            if(usernameuidVal.equals(childrenItem)){
                isfound= true;
             break;

            }else{
                isfound= false;
            }

        }
        return isfound;
    }


    public class PeopleAdapter extends RecyclerView.Adapter<PeopleViewHolder> implements Filterable {

        private Context context;
        private List<PeopleObject> peopleList;
        private List<PeopleObject> peopleListFiltered;


        public PeopleAdapter(Context context, List<PeopleObject> peopleList) {
            this.context = context;
            this.peopleList = peopleList;
            this.peopleListFiltered = peopleList;
        }

        @Override
        public PeopleViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.list_custom_members1, parent, false);
            return new PeopleViewHolder(view);
        }
        public void remove(PeopleObject item) {
            int position = peopleList.indexOf(item);
            peopleList.remove(position);
            notifyItemRemoved(position);
        }

        @Override
        public Filter getFilter() {
            return new Filter() {
                @Override
                protected FilterResults performFiltering(CharSequence charSequence) {
                    String charString = charSequence.toString();
                    if (charString.isEmpty()) {
                        peopleListFiltered = peopleList;
                    } else {
                        List<PeopleObject> filteredList = new ArrayList<>();
                        for (PeopleObject row : peopleList) {

                            // name match condition. this might differ depending on your requirement
                            // here we are looking for name or phone number match
                            if (row.getName().toLowerCase().contains(charString.toLowerCase()) || row.getName().contains(charSequence)) {
                                filteredList.add(row);
                            }
                        }

                        peopleListFiltered = filteredList;
                    }

                    FilterResults filterResults = new FilterResults();
                    filterResults.values = peopleListFiltered;
                    return filterResults;
                }

                @Override
                protected void publishResults(CharSequence charSequence, FilterResults filterResults) {
                    peopleListFiltered = (ArrayList<PeopleObject>) filterResults.values;
                    notifyDataSetChanged();
                }
            };
        }



        @Override
        public void onBindViewHolder(final PeopleViewHolder holder, int position) {
            final PeopleObject peopleObject = peopleListFiltered.get(position);
            holder.txtNameP.setText(peopleObject.getName());

            holder.txtOnline2.setText("Student");

            final String name = peopleObject.getName();
            final String image = peopleObject.getImg();
            final String userid = peopleObject.getUserid();
            final String key = peopleObject.getKey();

            Picasso.with(AllStudent1.this).load(image).networkPolicy(NetworkPolicy.OFFLINE).into(holder.imgP, new Callback() {
                @Override
                public void onSuccess() {

                }

                @Override
                public void onError() {
                    Picasso.with(AllStudent1.this).load(image).into(holder.imgP);
                }
            });


            holder.btnP.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(final View v) {
                   DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Children").child(currentid);
                    DatabaseReference message_root = root.child(key);
                    Map<String,Object> map2 = new HashMap<String,Object>();
                    map2.put("email",image);
                    map2.put("image",image);
                    map2.put("name",name);
                    map2.put("username",key);
                    message_root.updateChildren(map2);

                    remove(peopleObject);
                }
            });




        }

        @Override
        public int getItemCount() {
            return peopleListFiltered.size();
        }


    }

    public class PeopleViewHolder extends RecyclerView.ViewHolder{

        public CircleImageView imgP;
        public TextView txtNameP,txtOnline2;
        public ImageButton btnP;
        public PeopleViewHolder(View itemView) {
            super(itemView);

            imgP = (CircleImageView)itemView.findViewById(R.id.circleImgP);
            txtNameP = (TextView)itemView.findViewById(R.id.txtNameP);
            txtOnline2= (TextView)itemView.findViewById(R.id.txtOnline2);
            btnP = (ImageButton)itemView.findViewById(R.id.btnP);
        }
    }
    public class PeopleObject {

        private String img;
        private String name;
        private String key;
        private String userid;

        public PeopleObject(String img, String name,  String key, String userid) {
            this.img = img;
            this.name = name;
            this.key = key;
            this.userid = userid;
        }

        public String getImg() {
            return img;
        }
        public String getName() {
            return name;
        }
        public String getUserid() {
            return userid;
        }
        public String getKey() {
            return key;
        }
    }
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(AllStudent1.this, LoginForm.class);
        startActivity(intent);



    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_search,menu);

        MenuItem item = menu.findItem(R.id.menuSearch);
        SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        searchView = (SearchView) menu.findItem(R.id.menuSearch)
                .getActionView();
        searchView.setSearchableInfo(searchManager
                .getSearchableInfo(getComponentName()));
        searchView.setMaxWidth(Integer.MAX_VALUE);

        // listening to search query text change
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // filter recycler view when query submitted
                //    Toast.makeText(AllStudentActivity.this,"query: "+query , Toast.LENGTH_SHORT).show();

                mAdapter.getFilter().filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String query) {
                // filter recycler view when text is changed
                // Toast.makeText(AllStudentActivity.this,"query: "+query , Toast.LENGTH_SHORT).show();

                mAdapter.getFilter().filter(query);
                return false;
            }
        });




        // getMenuInflater().inflate(R.menu.nagivation, menu);
        return true;

    }


}
