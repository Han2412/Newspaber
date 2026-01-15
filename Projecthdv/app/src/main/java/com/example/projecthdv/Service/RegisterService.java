package com.example.projecthdv.Service;

import com.example.projecthdv.Model.RegisterRequest;
import com.example.projecthdv.Model.RegisterResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface RegisterService {
    @POST("api/v1/auth/register")
    Call<RegisterResponse> registerUser(@Body RegisterRequest registerRequest);
}
