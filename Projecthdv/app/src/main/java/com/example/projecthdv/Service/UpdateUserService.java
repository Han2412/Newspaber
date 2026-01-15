package com.example.projecthdv.Service;

import com.example.projecthdv.Model.ApiResponse;
import com.example.projecthdv.Model.ProfileResponse;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;  // Sử dụng đúng thư viện Path của Retrofit

public interface UpdateUserService {
    @Multipart
    @PUT("api/v1/user/edit/{username}")
    Call<ApiResponse<ProfileResponse>> updateUserProfile(
            @Path("username") String username,
            @Part MultipartBody.Part file,
            @Part("data") RequestBody fullName,
            @Header("Authorization") String token
    );
}
