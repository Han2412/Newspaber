package com.example.projecthdv.UI;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import static com.example.projecthdv.Constant.BASE_URL;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projecthdv.Adapter.ParagraphAdapter;
import com.example.projecthdv.ApiClient.RetrofitClient;
import com.example.projecthdv.Model.ApiResponse;
import com.example.projecthdv.Model.FavouriteResponse;
import com.example.projecthdv.Model.Newspaper;
import com.example.projecthdv.Model.Paragraph;
import com.example.projecthdv.PreferencesHelper;
import com.example.projecthdv.R;
import com.example.projecthdv.Service.DeletefavouriteService;
import com.example.projecthdv.Service.FavouriteService;
import com.google.gson.Gson;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailPaperActivity extends AppCompatActivity {

    private TextView titleTextView;
    private TextView datetimeTextView;
    private ListView paragraphListView;
    private ParagraphAdapter paragraphAdapter;
    private ImageButton btnFavourite;
    private String token;
    private Newspaper newspaper;
    private String loggedInUsername;
    private boolean isFavourite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_paper);

        titleTextView = findViewById(R.id.textView);
        datetimeTextView = findViewById(R.id.textView2);
        paragraphListView = findViewById(R.id.paragraph_list_view);
        btnFavourite = findViewById(R.id.btnFavourite);

        String newspaperJson = getIntent().getStringExtra("newspaperJson");
        if (newspaperJson != null) {
            newspaper = new Gson().fromJson(newspaperJson, Newspaper.class);
            if (newspaper != null) {
                titleTextView.setText(newspaper.getName());

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("    yyyy-MM-dd' 'HH:mm:ss");
                String datetimeString = newspaper.getDatetime();
                OffsetDateTime dateTime = OffsetDateTime.parse(datetimeString);
                String formattedDateTime = dateTime.format(formatter);
                datetimeTextView.setText(formattedDateTime);

                List<Paragraph> paragraphs = newspaper.getParagraphs();
                paragraphAdapter = new ParagraphAdapter(this, paragraphs);
                paragraphListView.setAdapter(paragraphAdapter);
            }
        }

        SharedPreferences sharedPreferences = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        token = sharedPreferences.getString("token", null);
        loggedInUsername = sharedPreferences.getString("loggedInUsername", null);

        // Check if this newspaper is already a favourite
        isFavourite = PreferencesHelper.isFavourite(DetailPaperActivity.this, newspaper.getId());
        updateFavouriteIcon();

        btnFavourite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isFavourite) {
                    removeNewspaperFromFavourites();
                } else {
                    addNewspaperToFavourites();
                }
            }
        });
    }

    private void updateFavouriteIcon() {
        if (isFavourite) {
            btnFavourite.setImageResource(R.drawable.icon_save_blue);
        } else {
            btnFavourite.setImageResource(R.drawable.ic_save);
        }
    }

    private void addNewspaperToFavourites() {
        String newspaperId = newspaper.getId();
        Log.d(TAG, "loggedInUsername: " + loggedInUsername);
        Log.d(TAG, "newspaperId: " + newspaperId);
        Log.d(TAG, "newspaper: " + newspaper.toString());
        Log.d(TAG, "Authorization: Bearer " + token);

        FavouriteService favouriteService = RetrofitClient.getRetrofitInstance().create(FavouriteService.class);
        Call<ApiResponse<FavouriteResponse>> call = favouriteService.saveFavouriteNewspaper(loggedInUsername, newspaperId, newspaper, "Bearer " + token);
        call.enqueue(new Callback<ApiResponse<FavouriteResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<FavouriteResponse>> call, Response<ApiResponse<FavouriteResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<FavouriteResponse> apiResponse = response.body();
                    if ("1000".equals(apiResponse.getCode())) {
                        PreferencesHelper.addFavourite(DetailPaperActivity.this, newspaperId);
                        isFavourite = true;
                        updateFavouriteIcon();
                        Toast.makeText(DetailPaperActivity.this, "Added to favourites successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(DetailPaperActivity.this, "Failed to add to favourites: " + apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.d("abc", response.toString());
                    Toast.makeText(DetailPaperActivity.this, "Failed to add to favourites.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<FavouriteResponse>> call, Throwable t) {
                Toast.makeText(DetailPaperActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void removeNewspaperFromFavourites() {
        String newspaperId = newspaper.getId();
         DeletefavouriteService favouriteService = RetrofitClient.getClient( BASE_URL).create(DeletefavouriteService.class);
        Call<ApiResponse<FavouriteResponse>> call = favouriteService.deleteFavouriteNewspaper(loggedInUsername, newspaperId, "Bearer " + token);
        call.enqueue(new Callback<ApiResponse<FavouriteResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<FavouriteResponse>> call, Response<ApiResponse<FavouriteResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<FavouriteResponse> apiResponse = response.body();
                    if ("1000".equals(apiResponse.getCode())) {
                        PreferencesHelper.removeFavourite(DetailPaperActivity.this, newspaperId);
                        isFavourite = false;
                        updateFavouriteIcon();
                        Toast.makeText(DetailPaperActivity.this, "Removed from favourites successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(DetailPaperActivity.this, "Failed to remove from favourites: " + apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.d("abc", response.toString());
                    Toast.makeText(DetailPaperActivity.this, "Failed to remove from favourites.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<FavouriteResponse>> call, Throwable t) {
                Toast.makeText(DetailPaperActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
