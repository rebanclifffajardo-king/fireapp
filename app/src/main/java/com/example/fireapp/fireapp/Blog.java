package com.example.fireapp.fireapp;

public class Blog {
    private String title;
    private String desc;
    private String image,image1;
    private String username;
    private String date_;
    private String dstarted;
    private String tstarted;
    public Blog(){

    }
    public Blog(String title, String desc, String image, String username, String dstarted,String tstarted, String image1) {
        this.title = title;
        this.desc = desc;
        this.image = image;
        this.image1 = image1;
        this.username=username;
        this.dstarted=dstarted;
        this.tstarted=tstarted;

    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDesc() {

        return desc;
    }

    public void setDesc(String desc) {

        this.desc = desc;
    }

    public String getImage() {

        return image;
    }
    public String getImage1() {

        return image1;
    }
    public void setImage(String image) {

        this.image = image;
    }
    public void setImage1(String image1) {

        this.image1 = image1;
    }
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }



    public String getdstarted() {

        return dstarted;
    }
    public String gettstarted() {

        return tstarted;
    }
}
