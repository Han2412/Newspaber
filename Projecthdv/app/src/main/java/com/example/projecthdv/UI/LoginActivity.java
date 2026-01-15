package com.example.projecthdv.UI;

import static com.example.projecthdv.Constant.BASE_URL;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projecthdv.ApiClient.RetrofitClient;
import com.example.projecthdv.Constant;
import com.example.projecthdv.Model.LoginRequest;
import com.example.projecthdv.Model.LoginResponse;
import com.example.projecthdv.R;
import com.example.projecthdv.Service.AuthService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private Button btnLogin;
    private TextView btnSignup;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.editUsername);
        etPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.btnSubmit);

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString();
            String password = etPassword.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
                return;
            }
            performLogin(username, password);
        });


        btnSignup = findViewById(R.id.btn_signup);

        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
                startActivity(intent);
            }
        });

    }

    private void performLogin(String username, String password) {
        AuthService authService = RetrofitClient.getClient(BASE_URL).create(AuthService.class);

        LoginRequest loginRequest = new LoginRequest(username, password);

        Call<LoginResponse> call = authService.login(loginRequest);
        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                Log.d("LoginActivity", "Response received: " + response.toString());
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    Log.d("LoginActivity", "LoginResponse: " + loginResponse.toString());
                    if (Constant.SUCCESS.equals(loginResponse.getCode())) {
                        String token = loginResponse.getData().getToken();
                        // Lưu token vào SharedPreferences
                        SharedPreferences sharedPreferences = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("loggedInUsername", username);
                        editor.putString("token", token);
                        editor.apply();


                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                        // Xử lý đăng nhập thành công (chuyển hướng tới activity khác hoặc hiển thị thông báo thành công)
                        Toast.makeText(LoginActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                        // Ví dụ: startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    }
                    else if (Constant.ERROR_PASSWORD.equals(loginResponse.getCode())) {
                        // Xử lý lỗi sai mật khẩu
                        Toast.makeText(LoginActivity.this, "Incorrect password, please try again.", Toast.LENGTH_SHORT).show();
                    } else {
                        // Xử lý lỗi đăng nhập
                        Toast.makeText(LoginActivity.this, "Login failed: " + loginResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Xử lý lỗi đăng nhập
                    Toast.makeText(LoginActivity.this, "Login failed: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                // Xử lý lỗi mạng hoặc lỗi khác
                Toast.makeText(LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("LoginActivity", "onFailure: ", t);
            }
        });
    }

    // Trong LoginActivity

}
