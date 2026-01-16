package com.example.fireapp.fireapp;

import android.app.AlertDialog;
import android.app.SearchManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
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
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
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
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import de.hdodenhof.circleimageview.CircleImageView;

public class MyChildrenActivity extends AppCompatActivity {
    private FirebaseAuth mAuth= FirebaseAuth.getInstance();

    private String currentid =  mAuth.getCurrentUser().getUid();

    DatabaseReference rootmembers;

    private ProgressBar progressBar2;
    private SearchView searchView;

    private RecyclerView mBlogList;
    private ArrayAdapter<String> arrayAdapter;
    private ArrayList<String> list_of_rooms= new ArrayList<>();
    PeopleAdapter mAdapter;

    private String[] uIdVals,nameVal,emailVal;
    private  String currentuser,currentuserID;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_children);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("My Children");

        progressBar2 = (ProgressBar)findViewById(R.id.progressBar2);


        mBlogList = (RecyclerView) findViewById(R.id.listMembers);
        mBlogList.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        mBlogList.setLayoutManager(linearLayoutManager);

        //getMembers();
        rootmembers = FirebaseDatabase.getInstance().getReference().child("Children").child(currentid);
        getData();

        //   mBlogList.setAdapter(firebaseRecyclerAdapter);



    }
    private void  getData(){
        final List<PeopleObject> trackList = new ArrayList<PeopleObject>();
        rootmembers = FirebaseDatabase.getInstance().getReference().child("Children").child(currentid);

        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int count = (int) dataSnapshot.getChildrenCount();
                uIdVals =new String[count];
                emailVal =new String[count];
                nameVal=new String[count];
                int x =0;
                trackList.clear();
                mAdapter = new PeopleAdapter(MyChildrenActivity.this, trackList);
                mBlogList.setAdapter(mAdapter);
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String name = (String) childSnapShot.child("name").getValue();
                    String email = (String) childSnapShot.child("email").getValue();
                    String image = email;
                    String userid =  (String) childSnapShot.child("username").getValue();
                    String key = (String) childSnapShot.getKey();
                    if(userid.equals(currentid)){
                        currentuser = name;
                        currentuserID=userid;
                    }else{
                        uIdVals[x]=userid;
                        nameVal[x]=name;
                        emailVal[x]=email;
                        x++;
                    }

                    trackList.add(new PeopleObject(image, name,key,userid));

                }
                mAdapter = new PeopleAdapter(MyChildrenActivity.this, trackList);
                mBlogList.setAdapter(mAdapter);
                progressBar2.setVisibility(View.INVISIBLE);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });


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
            View view = LayoutInflater.from(context).inflate(R.layout.list_custom_members3, parent, false);
            return new PeopleViewHolder(view);
        }
        public void remove(PeopleObject item) {
            int position = peopleListFiltered.indexOf(item);
          //  peopleListFiltered.remove(position);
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
            final String name = peopleObject.getName();
            final String image = peopleObject.getImg();
            final String userid = peopleObject.getUserid();
            final String key = peopleObject.getKey();

            Picasso.with(MyChildrenActivity.this).load(image).networkPolicy(NetworkPolicy.OFFLINE).into(holder.imgP, new Callback() {
                @Override
                public void onSuccess() {

                }

                @Override
                public void onError() {
                    Picasso.with(MyChildrenActivity.this).load(image).into(holder.imgP);
                }
            });

            holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean  onLongClick(View v) {
                    DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int choice) {
                            switch (choice) {
                                case DialogInterface.BUTTON_POSITIVE:
                                     DatabaseReference rnotif = FirebaseDatabase.getInstance().getReference().child("Children").child(currentid).child(key);
                                     rnotif.removeValue();
                                    remove(peopleObject);


                                    break;
                                case DialogInterface.BUTTON_NEGATIVE:

                                    break;
                            }
                        }
                    };
                    AlertDialog.Builder builder = new AlertDialog.Builder(MyChildrenActivity.this);
                    builder.setMessage(" Do you want to delete this children ?")
                            .setPositiveButton("Yes", dialogClickListener)
                            .setNegativeButton("No", dialogClickListener).show();


                    return true;
                }
            });

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MyChildrenActivity.this, UserProfileActivity.class);
                    intent.putExtra("type","old");
                    intent.putExtra("acc_id",userid);
                    intent.putExtra("name",name);
                    intent.putExtra("email",image);
                    intent.putExtra("currentuser",currentuser);
                    intent.putExtra("currentuserID",currentuserID);

                    startActivity(intent);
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
        public TextView txtNameP;

        public PeopleViewHolder(View itemView) {
            super(itemView);

            imgP = (CircleImageView)itemView.findViewById(R.id.circleImgP);
            txtNameP = (TextView)itemView.findViewById(R.id.txtNameP);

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
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_choice,menu);
        MenuItem item = menu.findItem(R.id.menuSearchc);

        // change color for icon 0
        Drawable yourdrawable = menu.getItem(1).getIcon(); // change 0 with 1,2 ...
        yourdrawable.mutate();
        yourdrawable.setColorFilter(getResources().getColor(R.color.colorwhite), PorterDuff.Mode.SRC_IN);



        SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        searchView = (SearchView) menu.findItem(R.id.menuSearchc)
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
        return true;
    }
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(MyChildrenActivity.this, NagivationActivity.class);

        startActivity(intent);


    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent intent = new Intent(MyChildrenActivity.this, NagivationActivity.class);
                startActivity(intent);
               return true;
            case R.id.menuAddc:
                intent = new Intent(MyChildrenActivity.this, AllStudentActivity.class);
                intent.putExtra("stringChildren", uIdVals);
                startActivity(intent);
                finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }

    }


}
