package com.example.projecthdv.Service;

import com.example.projecthdv.Model.OriginResponse;

import retrofit2.Call;
import retrofit2.http.GET;

public interface OriginService {
    @GET("api/v1/origin/all")
    Call<OriginResponse> getOrigins();
}
