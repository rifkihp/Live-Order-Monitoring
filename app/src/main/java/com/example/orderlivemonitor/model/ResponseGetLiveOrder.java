package com.example.orderlivemonitor.model;

import com.google.gson.annotations.SerializedName;

public class ResponseGetLiveOrder {

    @SerializedName("totalshopee")
    int totalShopee;

    @SerializedName("totalshopeeunpaid")
    int totalShopeeUnpaid;

    @SerializedName("totaltiktok")
    int totalTiktok;

    @SerializedName("totaltiktokunpaid")
    int totalTiktokUnpaid;

    public int getTotalShopee() {
        return totalShopee;
    }

    public int getTotalShopeeUnpaid() {
        return totalShopeeUnpaid;
    }

    public int getTotalTiktok() {
        return totalTiktok;
    }

    public int getTotalTiktokUnpaid() {
        return totalTiktokUnpaid;
    }

}
