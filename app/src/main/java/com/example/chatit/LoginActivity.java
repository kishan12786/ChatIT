package com.example.chatit;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private FirebaseAuth mAuth;
    private DatabaseReference userRefDatabase;
    TextView tvRegister;
    private ProgressDialog progressDialog;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        mAuth = FirebaseAuth.getInstance();

        btnLogin.setOnClickListener(v -> loginUser());
        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        progressDialog.show();

        mAuth.signInWithEmailAndPassword(email, pass)
                //.addOnSuccessListener(task -> {
                .addOnCompleteListener(task ->{
                    if (task.isSuccessful()) {

                        // Heavy work: fetch user data from Firebase in background thread
                        goToMain();
                    }else {
                        progressDialog.dismiss();
                        Toast.makeText(this, "Login Failed!", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void goToMain() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        new Thread(()->{
            if(currentUser!=null)
            {
                userRefDatabase.child(currentUser.getUid()).get()
                        .addOnCompleteListener(userTask ->{
                            // All UI updates must run on main thread
                            runOnUiThread(()->{
                                progressDialog.dismiss();
                                if(userTask.isSuccessful() && userTask.getResult().exists()){
                                    Toast.makeText(LoginActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                                    // Move to UsersListActivity
                                    startActivity(new Intent(LoginActivity.this, UsersListActivity.class));
                                    finish();
                                } else {
                                    Toast.makeText(LoginActivity.this, "User data not found", Toast.LENGTH_SHORT).show();
                                }
                            });
                        });
            }else {
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Toast.makeText(LoginActivity.this, "Login failed", Toast.LENGTH_SHORT).show();
                });
            }

        }).start();

    }
    @Override
    protected void onStart() {
        super.onStart();

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            Intent intent = new Intent(LoginActivity.this, UsersListActivity.class);
            startActivity(intent);
            finish();
        }
    }

}
