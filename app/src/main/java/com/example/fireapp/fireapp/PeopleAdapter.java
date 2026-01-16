package com.example.fireapp.fireapp;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

import java.util.List;

/**
 * Created by RAYDBAN on 4/16/2018.
 */

public class PeopleAdapter extends RecyclerView.Adapter<PeopleViewHolder>{

    private Context context;
    private List<PeopleObject> peopleList;

    public PeopleAdapter(Context context, List<PeopleObject> peopleList) {
        this.context = context;
        this.peopleList = peopleList;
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
    public void onBindViewHolder(final PeopleViewHolder holder, int position) {

      //  txtviewLoading.setVisibility(View.INVISIBLE);
      //  progressLoading.setVisibility(View.INVISIBLE);

        final PeopleObject PeopleObject = peopleList.get(position);
        holder.txtNameP.setText(PeopleObject.getName());
        final String name = PeopleObject.getName();
        final String image = PeopleObject.getImg();
        final String userid = PeopleObject.getUserid();
        final String key = PeopleObject.getKey();

        Picasso.with(context).load(image).networkPolicy(NetworkPolicy.OFFLINE).into(holder.imgP, new Callback() {
            @Override
            public void onSuccess() {

            }

            @Override
            public void onError() {
                Picasso.with(context).load(image).into(holder.imgP);
            }
        });


        holder.btnP.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {


            }
        });

        //reserve for image

    }

    @Override
    public int getItemCount() {
        return peopleList.size();
    }
}