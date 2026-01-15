package com.example.projecthdv.Service;

import com.example.projecthdv.Model.NewspaperResponse;

import retrofit2.Call;
import retrofit2.http.GET;

public interface NewPaperService {
    @GET("api/v1/newspaper/list")
    Call<NewspaperResponse> getNewspaperResponse();
}
