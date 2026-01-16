package com.example.fireapp.fireapp;

import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Created by RAYDBAN on 4/16/2018.
 */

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