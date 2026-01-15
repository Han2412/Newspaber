package com.example.projecthdv.UI.profile;

import static com.example.projecthdv.Constant.BASE_URL;
import static com.example.projecthdv.Constant.IMAGE;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.projecthdv.ApiClient.RetrofitClient;
import com.example.projecthdv.Model.ApiResponse;
import com.example.projecthdv.Model.ProfileResponse;
import com.example.projecthdv.R;
import com.example.projecthdv.Service.ProfileService;
import com.example.projecthdv.Service.UpdateUserService;
import com.example.projecthdv.UI.LoginActivity;
import com.squareup.picasso.Picasso;

import java.io.File;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private ImageButton btnLogout;

    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText editUsername;
    private EditText editFullName;
    private ImageView imageViewUser;
    private Button btnUpdate;

    private Uri imageUri;
    private String token;
    String loggedInUsername;
    private Context context;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_profile, container, false);

        // Khai báo các thành phần giao diện
        editUsername = root.findViewById(R.id.edit_Username);
        editFullName = root.findViewById(R.id.edit_Full_Name);
        imageViewUser = root.findViewById(R.id.imageViewUser);

//         Thêm các chức năng cho các thành phần giao diện (nếu cần)

        btnUpdate = root.findViewById(R.id.btn_update);

         // Thay thế bằng token thực sự


        imageViewUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGallery();
            }
        });


        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateProfile();
            }
        });


        btnLogout = root.findViewById(R.id.btnLogout);

        btnLogout.setOnClickListener(v -> {
            SharedPreferences sharedPreferences = getActivity().getSharedPreferences("MyAppPrefs", getActivity().MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.remove("loggedInUsername");
            editor.remove("token");
            editor.apply();
            

            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);
        });

        ProfileService apiService = RetrofitClient.getRetrofitInstance().create(ProfileService.class);

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("MyAppPrefs", getActivity().MODE_PRIVATE);
         loggedInUsername = sharedPreferences.getString("loggedInUsername", "");

         token = sharedPreferences.getString("token", null);

        Call<ProfileResponse> call = apiService.getProfile(loggedInUsername);

        call.enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ProfileResponse profile = response.body();
                    editUsername.setText(profile.getData().getUsername());
                    editFullName.setText(profile.getData().getFullName());

                    imageViewUser.setVisibility(View.VISIBLE);
                    Picasso.get().load(IMAGE + profile.getData().getThumbnail())
                            .into(imageViewUser);
// bo tròn ảnh
                    Glide.with(ProfileFragment.this)
                            .load(IMAGE + profile.getData().getThumbnail())
                            .apply(RequestOptions.circleCropTransform())
                            .into(imageViewUser);
                } else {
                    Toast.makeText(getActivity(), "Failed to get profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
                Toast.makeText(getActivity(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        return root;
    }



    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            imageViewUser.setImageURI(imageUri);
        }
    }

    private String getRealPathFromURI(Uri uri) {
        String result;
        Cursor cursor = getActivity().getContentResolver().query(uri, null, null, null, null);
        if (cursor == null) {
            result = uri.getPath();
        } else {
            cursor.moveToFirst();
            int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
            result = cursor.getString(idx);
            cursor.close();
        }
        return result;
    }


    private void updateProfile() {
        String fullName = editFullName.getText().toString();

        if (imageUri == null) {

            return;
        }
        File file = new File(getRealPathFromURI(imageUri));

        RequestBody requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), file);
        MultipartBody.Part body = MultipartBody.Part.createFormData("file", file.getName(), requestFile);

        RequestBody fullNameRequestBody = RequestBody.create(MediaType.parse("text/plain"), fullName);
        String authToken = "Bearer " +token; // Token từ kết quả login

        UpdateUserService apiService = RetrofitClient.getClient(BASE_URL).create(UpdateUserService.class);
        Call<ApiResponse<ProfileResponse>> call = apiService.updateUserProfile(loggedInUsername, body, fullNameRequestBody, authToken);

        Log.d("API_CALL", "Username: " + loggedInUsername);
        Log.d("API_CALL", "Body: " + requestFile);
        Log.d("API_CALL", "FullNameRequestBody: " + fullNameRequestBody);
        Log.d("API_CALL", "AuthToken: " + authToken);

        call.enqueue(new Callback<ApiResponse<ProfileResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<ProfileResponse>> call, Response<ApiResponse<ProfileResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<ProfileResponse> apiResponse = response.body();

                    if ("1000".equals(apiResponse.getCode())) {
                        ProfileResponse profile = apiResponse.getData();
                        Log.d("API_CALL", "Update successful: " + profile.toString());
                        // Xử lý thành công, cập nhật giao diện với dữ liệu profile mới
                    } else {
                        Log.d("API_CALL", "Update failed. Server error: " + apiResponse.getMessage());

                    }
                } else {
                    Log.d("API", response.toString()+response.message()+response.code());
                    Log.d("API_CALL", "Update failed. No response from server.");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ProfileResponse>> call, Throwable t) {

            }
        });
    }
}
