package com.example.projecthdv.Service;

import com.example.projecthdv.Model.LoginRequest;
import com.example.projecthdv.Model.LoginResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthService {
    @POST("api/v1/auth/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);
}
