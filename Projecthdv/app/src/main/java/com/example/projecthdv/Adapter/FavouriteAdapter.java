package com.example.projecthdv.Adapter;

import static com.example.projecthdv.Constant.IMAGE;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.projecthdv.ApiClient.RetrofitClient;
import com.example.projecthdv.Model.ApiResponse;
import com.example.projecthdv.Model.FavouriteResponse;
import com.example.projecthdv.Model.Newspaper;
import com.example.projecthdv.Model.Paragraph;
import com.example.projecthdv.R;
import com.example.projecthdv.Service.DeletefavouriteService;
import com.example.projecthdv.UI.DetailPaperActivity;
import com.google.gson.Gson;
import com.squareup.picasso.Picasso;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FavouriteAdapter extends ArrayAdapter<Newspaper> {
    private Context mContext;
    private String token;
    private String loggedInUsername;

    public FavouriteAdapter(Context context, List<Newspaper> newspapers) {
        super(context, 0, newspapers);
        mContext = context;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View listItemView = convertView;
        if (listItemView == null) {
            listItemView = LayoutInflater.from(getContext()).inflate(R.layout.item_favourite, parent, false);
        }

        Newspaper currentNewspaper = getItem(position);

        TextView titleTextView = listItemView.findViewById(R.id.textTitle);
        titleTextView.setText(currentNewspaper.getName());

        ImageView imageView = listItemView.findViewById(R.id.imageView);
        List<Paragraph> paragraphs = currentNewspaper.getParagraphs();

        if (paragraphs != null && !paragraphs.isEmpty()) {
            for (Paragraph paragraph : paragraphs) {
                String thumbnailUrl = paragraph.getThumbnail();
                if (thumbnailUrl != null && !thumbnailUrl.isEmpty()) {
                    Picasso.get().load(IMAGE + thumbnailUrl).into(imageView);
                    break;
                }
            }
        }

        TextView originTextView = listItemView.findViewById(R.id.text_origin);
        originTextView.setText(currentNewspaper.getOrigin());

        TextView datetimeTextView = listItemView.findViewById(R.id.text_date);
        datetimeTextView.setText(currentNewspaper.getDatetime());

        Button selectButton = listItemView.findViewById(R.id.btnSelect);
        selectButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newspaperJson = new Gson().toJson(currentNewspaper);
                Intent intent = new Intent(getContext(), DetailPaperActivity.class);
                intent.putExtra("newspaperJson", newspaperJson);
                getContext().startActivity(intent);
            }
        });





        return listItemView;
    }

    private void deleteFavouriteNewspaper(String username, String newspaperId, Newspaper currentNewspaper) {
        DeletefavouriteService favouriteService = RetrofitClient.getRetrofitInstance().create(DeletefavouriteService.class);
        Call<ApiResponse<FavouriteResponse>> call = favouriteService.deleteFavouriteNewspaper(username, newspaperId, "Bearer " + token);

        String logMessage = "Deleting favourite newspaper: username=" + username + ", newspaperId=" + newspaperId + ", token=Bearer " + token;
        Log.d("DeleteFavourite", logMessage);

        call.enqueue(new Callback<ApiResponse<FavouriteResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<FavouriteResponse>> call, Response<ApiResponse<FavouriteResponse>> response) {
                Log.d("DeleteFavourite", "Response received: " + response.toString());

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<FavouriteResponse> apiResponse = response.body();
                    if ("1000".equals(apiResponse.getCode())) {
                        Toast.makeText(getContext(), "Xóa thành công", Toast.LENGTH_SHORT).show();
                        remove(currentNewspaper);
                        notifyDataSetChanged();
                    } else {
                        Toast.makeText(getContext(), "Xóa thất bại: " + apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.d("DeleteFavourite", "Unsuccessful response: " + response.errorBody());
                    Toast.makeText(getContext(), "Xóa thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<FavouriteResponse>> call, Throwable t) {
                Log.d("DeleteFavourite", "API call failed: " + t.getMessage());
                Toast.makeText(getContext(), "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
