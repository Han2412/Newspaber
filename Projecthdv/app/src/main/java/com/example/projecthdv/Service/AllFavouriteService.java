package com.example.projecthdv.Service;

import com.example.projecthdv.Model.ApiResponse;
import com.example.projecthdv.Model.FavouriteResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Path;

public interface AllFavouriteService {
    @GET("api/v1/favourite/{username}/all")
    Call<ApiResponse<List<FavouriteResponse>>> getAllFavouriteOfUser(
            @Path("username") String username,
            @Header("Authorization") String token
    );
}
