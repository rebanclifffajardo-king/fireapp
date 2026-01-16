package com.example.fireapp.fireapp;

/**
 * Created by RAYDBAN on 4/16/2018.
 */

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