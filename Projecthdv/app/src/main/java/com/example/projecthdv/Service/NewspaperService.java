package com.example.projecthdv.Service;

import com.example.projecthdv.Model.Paragraph;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface NewspaperService {
    @GET("api/v1/newspaper/list")
    Call<List<Paragraph>> getParagraphs();

}
