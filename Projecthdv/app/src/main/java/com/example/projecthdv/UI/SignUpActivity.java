package com.example.projecthdv.UI;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projecthdv.ApiClient.RetrofitClient;
import com.example.projecthdv.Model.RegisterRequest;
import com.example.projecthdv.Model.RegisterResponse;
import com.example.projecthdv.R;
import com.example.projecthdv.Service.RegisterService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignUpActivity extends AppCompatActivity {
    private EditText editUsername;
    private EditText editFullName;
    private EditText editPassword;
    private EditText editConfirmPassword;
    private Button btnSignup;
    private TextView btnLogin;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        editUsername = findViewById(R.id.editUsername);
        editFullName = findViewById(R.id.editFullName);
        editPassword = findViewById(R.id.editPassword);
        editConfirmPassword = findViewById(R.id.editConfirmPassword);


         btnLogin = findViewById(R.id.btn_login);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Tạo một Intent để mở màn hình đăng nhập
                Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
                // Bắt đầu màn hình đăng nhập
                startActivity(intent);
                // Kết thúc màn hình hiện tại (màn hình đăng ký)
                finish();
            }
        });
        btnSignup = findViewById(R.id.btn_signup);
        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = editUsername.getText().toString().trim();
                String fullName = editFullName.getText().toString().trim();
                String password = editPassword.getText().toString().trim();
                String confirmPassword = editConfirmPassword.getText().toString().trim();

                if (username.isEmpty() || fullName.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    Toast.makeText(SignUpActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!password.equals(confirmPassword)) {
                    Toast.makeText(SignUpActivity.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                    return;
                }

                RegisterRequest registerRequest = new RegisterRequest(username, password, fullName, "USER");

                RegisterService apiService = RetrofitClient.getRetrofitInstance().create(RegisterService.class);
                Call<RegisterResponse> call = apiService.registerUser(registerRequest);
                call.enqueue(new Callback<RegisterResponse>() {
                    @Override
                    public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                        if (response.isSuccessful()) {
                            RegisterResponse registerResponse = response.body();
                            if (registerResponse != null) {
                                String code = registerResponse.getCode();
                                String message = registerResponse.getMessage();
                                Toast.makeText(SignUpActivity.this, message, Toast.LENGTH_SHORT).show();
                                Log.d("RegisterActivity", "Code: " + code + ", Message: " + message);
                            }
                        } else {
                            Log.e("RegisterActivity", "Request failed: " + response.errorBody());
                        }
                    }

                    @Override
                    public void onFailure(Call<RegisterResponse> call, Throwable t) {
                        Log.e("RegisterActivity", "Network error: " + t.getMessage());
                    }
                });
            }
        });
    }
}