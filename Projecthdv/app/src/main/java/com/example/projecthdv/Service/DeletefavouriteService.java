package com.example.projecthdv.Service;

import com.example.projecthdv.Model.ApiResponse;
import com.example.projecthdv.Model.FavouriteResponse;

import retrofit2.Call;
import retrofit2.http.DELETE;
import retrofit2.http.Header;
import retrofit2.http.Path;

public interface DeletefavouriteService {
    @DELETE("api/v1/favourite/{username}/delete/newspaper/{newspaperId}")
    Call<ApiResponse<FavouriteResponse>> deleteFavouriteNewspaper(
            @Path("username") String username,
            @Path("newspaperId") String newspaperId,
            @Header("Authorization") String token
    );
}
