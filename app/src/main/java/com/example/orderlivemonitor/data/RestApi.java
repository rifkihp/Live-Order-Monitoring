package com.example.orderlivemonitor.data;

import com.example.orderlivemonitor.model.ResponseGetLiveOrder;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface RestApi {

    @FormUrlEncoded
    @POST("order/setOrderReturn")
    Call<ResponseGetLiveOrder> getLiveOrder(
            @Field("DateTimeStartLive") String datetimestartlive
    );



}