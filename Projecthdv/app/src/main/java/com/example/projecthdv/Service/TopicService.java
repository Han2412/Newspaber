package com.example.projecthdv.Service;

import com.example.projecthdv.Model.TopicResponse;

import retrofit2.Call;
import retrofit2.http.GET;

public  interface TopicService {
    @GET("api/v1/topic/all")
    Call<TopicResponse> getTopics();
}
