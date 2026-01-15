package com.example.projecthdv.Service;

import com.example.projecthdv.Model.ProfileResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface ProfileService {
    @GET("api/v1/user/profile/{username}")
    Call<ProfileResponse> getProfile(@Path("username") String username);

}
