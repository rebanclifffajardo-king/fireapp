package com.example.fireapp.fireapp;

import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;

import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;
import android.view.LayoutInflater;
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
import java.util.List;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class AllParentActivity extends AppCompatActivity {
    private FirebaseAuth mAuth= FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser= mAuth.getCurrentUser();
    private String currentid =  mAuth.getCurrentUser().getUid();
    private FirebaseAuth.AuthStateListener mAuthListener;
    private DatabaseReference root;
    Query rootmembers;

    private SearchView searchView;
    private String  chatname,accesscode,keyid,section,course,teacher,username,type;

    private ProgressBar progressBar2;
    private RecyclerView mBlogList;

    PeopleAdapter mAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_members);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Search Parents");
        progressBar2 = (ProgressBar)findViewById(R.id.progressBar2);

        accesscode = getIntent().getExtras().getString("accesscode");
        chatname = getIntent().getExtras().getString("chatname");
        keyid = getIntent().getExtras().getString("keyid");
        teacher = getIntent().getExtras().getString("teacherVal");
        course = getIntent().getExtras().getString("courseVal");
        section = getIntent().getExtras().getString("sectionVal");
        type = getIntent().getExtras().getString("type");

        mBlogList = (RecyclerView) findViewById(R.id.listMembers);
        mBlogList.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        mBlogList.setLayoutManager(linearLayoutManager);

        //getMembers();
        rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").orderByChild("type").equalTo("Parent");
        getData();
        //   mBlogList.setAdapter(firebaseRecyclerAdapter);



    }
    private void  getData(){
        final List<PeopleObject> trackList = new ArrayList<PeopleObject>();
        rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").orderByChild("type").equalTo("Parent");

        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String image = (String) childSnapShot.child("image").getValue();
                    String name = (String) childSnapShot.child("name").getValue();
                    String key = (String) childSnapShot.getKey();
                    //     Toast.makeText(ChatMembersActivity.this,name+" "+userid+ " "+key , Toast.LENGTH_SHORT).show();

                    trackList.add(new PeopleObject(image, name,key));

                }
                mAdapter = new PeopleAdapter(AllParentActivity.this, trackList);
                mBlogList.setAdapter(mAdapter);
                mAdapter.notifyDataSetChanged();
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
            final String name = peopleObject.getName();
            final String image = peopleObject.getImg();

            final String key = peopleObject.getKey();

            Picasso.with(AllParentActivity.this).load(image).networkPolicy(NetworkPolicy.OFFLINE).into(holder.imgP, new Callback() {
                @Override
                public void onSuccess() {

                }

                @Override
                public void onError() {
                    Picasso.with(AllParentActivity.this).load(image).into(holder.imgP);
                }
            });



            holder.btnP.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(final View v) {
                    if(type.equals("teacher")){
                        Query usernameQuery = FirebaseDatabase.getInstance().getReference().child("GCMembers").child(accesscode).orderByChild("userid").equalTo(key);
                        usernameQuery.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(DataSnapshot dataSnapshot) {
                                if(dataSnapshot.getChildrenCount()>0){
                                    Toast.makeText(AllParentActivity.this, "You are already a member of this group", Toast.LENGTH_SHORT).show();

                                }
                                else{

                                    root = FirebaseDatabase.getInstance().getReference().child("GCMembers");
                                    Map<String,Object> map = new HashMap<String,Object>();
                                    String temp_key  = root.push().getKey();
                                    root.updateChildren(map);
                                    DatabaseReference message_root = root.child(accesscode).child(temp_key);
                                    Map<String,Object> map2 = new HashMap<String,Object>();
                                    map2.put("userid",key);
                                    map2.put("name",name);
                                    map2.put("image",image);

                                    message_root.updateChildren(map2);

                                    DatabaseReference root1 = FirebaseDatabase.getInstance().getReference().child("GroupChat");
                                    Map<String,Object> map1 = new HashMap<String,Object>();
                                    String temp_key1  =key;
                                    root1.updateChildren(map1);
                                    DatabaseReference message_root1 = root1.child(temp_key1).child(accesscode);
                                    Map<String,Object> map3 = new HashMap<String,Object>();
                                    map3.put("accesscode",accesscode);
                                    map3.put("chatname",chatname);
                                    map3.put("section",section);
                                    map3.put("course",course);
                                    map3.put("teacher",teacher);
                                    message_root1.updateChildren(map3);
                                    Toast.makeText(AllParentActivity.this, "Successfully added to the group", Toast.LENGTH_SHORT).show();

                                    remove(peopleObject);

                                }
                            }
                            @Override
                            public void onCancelled(DatabaseError databaseError) {

                            }
                        });
                    }
                }
            });

            //reserve for image

        }




        @Override
        public int getItemCount() {
            return peopleListFiltered.size();
        }
    }

    public class PeopleViewHolder extends RecyclerView.ViewHolder{

        public CircleImageView imgP;
        public TextView txtNameP;
        public ImageButton btnP;

        public PeopleViewHolder(View itemView) {
            super(itemView);

            imgP = (CircleImageView)itemView.findViewById(R.id.circleImgP);
            txtNameP = (TextView)itemView.findViewById(R.id.txtNameP);
            btnP = (ImageButton)itemView.findViewById(R.id.btnP);
        }
    }
    public class PeopleObject {

        private String img;
        private String name;
        private String key;


        public PeopleObject(String img, String name,  String key) {
            this.img = img;
            this.name = name;
            this.key = key;

        }

        public String getImg() {
            return img;
        }
        public String getName() {
            return name;
        }

        public String getKey() {
            return key;
        }
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(AllParentActivity.this, TeacherGroupChatMessages.class);
        intent.putExtra("accesscode", accesscode);
        intent.putExtra("chatname", chatname);
        intent.putExtra("accesscodeVal", accesscode);
        intent.putExtra("keyid", keyid);
        intent.putExtra("courseVal", course);
        intent.putExtra("sectionVal", section);
        intent.putExtra("teacherVal", teacher);
        startActivity(intent);




    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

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
        return true;



    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent intent = new Intent(AllParentActivity.this, TeacherGroupChatMessages.class);
                intent.putExtra("accesscode", accesscode);
                intent.putExtra("chatname", chatname);
                intent.putExtra("accesscodeVal", accesscode);
                intent.putExtra("keyid", keyid);
                intent.putExtra("courseVal", course);
                intent.putExtra("sectionVal", section);
                intent.putExtra("teacherVal", teacher);
                intent.putExtra("type", "Teacher");
                startActivity(intent);

                return true;

            default:
                return super.onOptionsItemSelected(item);
        }

    }


}
