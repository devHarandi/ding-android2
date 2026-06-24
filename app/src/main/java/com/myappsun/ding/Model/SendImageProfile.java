package com.myappsun.ding.Model;

public class SendImageProfile {
    String image;
    int active_node_id;

    public SendImageProfile() {
    }

    public SendImageProfile(String image, int active_node_id) {
        this.image = image;
        this.active_node_id = active_node_id;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public int getActive_node_id() {
        return active_node_id;
    }

    public void setActive_node_id(int active_node_id) {
        this.active_node_id = active_node_id;
    }
}
