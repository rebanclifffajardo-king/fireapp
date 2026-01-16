package com.example.fireapp.fireapp;


public class ObjectMembers {

    private String img;
    private String name;


    public ObjectMembers(String img, String name) {
        this.img = img;
        this.name = name;

    }

    public void setImg(String image) {

        this.img = img;
    }
    public String getImg() {
        return img;
    }
    public void setName(String username) {
        this.name = name;
    }

    public String getName() {
        return name;
    }


}
