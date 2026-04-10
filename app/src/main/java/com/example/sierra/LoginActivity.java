package com.example.sierra;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sierra.auth.AuthManager;
import com.example.sierra.data.repository.UserRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private boolean isLoginMode = true;
    private AuthManager authManager;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private TextInputEditText etName;
    private TextInputLayout tilName;
    private MaterialButton btnSubmit;
    private TextView tvTitle;
    private TextView tvSubtitle;
    private TextView tvSwitchPrompt;
    private TextView btnSwitch;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authManager = AuthManager.getInstance(this);
        userRepository = new UserRepository(getApplication());

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etName = findViewById(R.id.et_name);
        tilName = findViewById(R.id.til_name);
        btnSubmit = findViewById(R.id.btn_submit);
        tvTitle = findViewById(R.id.tv_title);
        tvSubtitle = findViewById(R.id.tv_subtitle);
        tvSwitchPrompt = findViewById(R.id.tv_switch_prompt);
        btnSwitch = findViewById(R.id.btn_switch);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        btnSubmit.setOnClickListener(v -> submit());

        btnSwitch.setOnClickListener(v -> toggleMode());

        boolean startAsSignUp = getIntent().getBooleanExtra("sign_up", false);
        if (startAsSignUp) {
            isLoginMode = false;
            updateUI();
        }
    }

    private void toggleMode() {
        isLoginMode = !isLoginMode;
        updateUI();
    }

    private void updateUI() {
        if (isLoginMode) {
            tvTitle.setText("Welcome Back");
            tvSubtitle.setText("Log in to your Sierra account");
            btnSubmit.setText("Log In");
            tvSwitchPrompt.setText("Don't have an account? ");
            btnSwitch.setText("Sign Up");
            tilName.setVisibility(View.GONE);
        } else {
            tvTitle.setText("Create Account");
            tvSubtitle.setText("Join the Sierra community");
            btnSubmit.setText("Sign Up");
            tvSwitchPrompt.setText("Already have an account? ");
            btnSwitch.setText("Log In");
            tilName.setVisibility(View.VISIBLE);
        }
    }

    private void submit() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";

        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            return;
        }

        AuthManager.AuthCallback callback = new AuthManager.AuthCallback() {
            @Override
            public void onSuccess() {
                userRepository.syncIdentity(authManager.getCurrentUserName());
                if (isLoginMode) {
                    navigateToMain();
                } else {
                    navigateToOnboarding();
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        };

        if (isLoginMode) {
            authManager.login(email, password, name, callback);
        } else {
            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }
            authManager.signUp(email, password, name, callback);
        }
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToOnboarding() {
        Intent intent = new Intent(this, InterestsActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
