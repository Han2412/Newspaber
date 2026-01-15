package com.example.projecthdv.UI.Favourite;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.projecthdv.Adapter.FavouriteAdapter;
import com.example.projecthdv.ApiClient.RetrofitClient;
import com.example.projecthdv.Model.ApiResponse;
import com.example.projecthdv.Model.FavouriteResponse;
import com.example.projecthdv.Model.Newspaper;
import com.example.projecthdv.R;
import com.example.projecthdv.Service.AllFavouriteService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FavouriteFragment extends Fragment {

    private ListView listView;
    private FavouriteAdapter adapter;
    private List<Newspaper> allNewspapers = new ArrayList<>();

    String token;
    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favourite, container, false);

        listView = view.findViewById(R.id.list_view_favou);
        adapter = new FavouriteAdapter(getActivity(), new ArrayList<>());
        listView.setAdapter(adapter);

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("MyAppPrefs", getActivity().MODE_PRIVATE);
        String loggedInUsername = sharedPreferences.getString("loggedInUsername", "");
        token = sharedPreferences.getString("token", null);
        fetchDataFromApi(loggedInUsername);

        return view;
    }
;
    private void fetchDataFromApi(String username) {
        AllFavouriteService apiService = RetrofitClient.getRetrofitInstance().create(AllFavouriteService.class);
        Call<ApiResponse<List<FavouriteResponse>>> call = apiService.getAllFavouriteOfUser(username,token);

        call.enqueue(new Callback<ApiResponse<List<FavouriteResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<FavouriteResponse>>> call, Response<ApiResponse<List<FavouriteResponse>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allNewspapers = convertToFavouriteNewspapers(response.body().getData());


                    Log.d("bài báo yêu thích", "Fetching data for user: " + username+ token+ allNewspapers );
                    adapter.addAll(allNewspapers);
                } else {
                    Toast.makeText(getActivity(), "No data available", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<FavouriteResponse>>> call, Throwable t) {
                Toast.makeText(getActivity(), "Failed to fetch data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private List<Newspaper> convertToFavouriteNewspapers(List<FavouriteResponse> favouriteResponses) {
        List<Newspaper> newspapers = new ArrayList<>();
        for (FavouriteResponse favouriteResponse : favouriteResponses) {
            // Lấy đối tượng Newspaper từ FavouriteResponse
            Newspaper newspaper = favouriteResponse.getNewspaper();
            if (newspaper != null) {
                // Thêm newspaper vào danh sách newspapers
                newspapers.add(newspaper);
            }
        }
        return newspapers;
    }


}
