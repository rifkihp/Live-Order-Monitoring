package com.example.orderlivemonitor.model;

import com.google.gson.annotations.SerializedName;

public class ResponseGetLiveOrder {

    @SerializedName("success")
    boolean success;

    @SerializedName("message")
    String message;

    @SerializedName("totalshopee")
    int totalShopee;

    @SerializedName("totaltiktok")
    int totalTiktok;

    public boolean getSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public int getTotalShopee() {
        return totalShopee;
    }

    public int getTotalTiktok() {
        return totalTiktok;
    }

}
