package com.example.projecthdv.Service;

import com.example.projecthdv.Model.ApiResponse;
import com.example.projecthdv.Model.FavouriteResponse;
import com.example.projecthdv.Model.Newspaper;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface FavouriteService {
    @POST("api/v1/favourite/{username}/add/newspaper/{newspaperId}")
    Call<ApiResponse<FavouriteResponse>> saveFavouriteNewspaper(
            @Path("username") String username,
            @Path("newspaperId") String newspaperId,
            @Body Newspaper newspaper,
            @Header("Authorization") String token
    );
}
