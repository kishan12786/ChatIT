package com.example.chatit;


import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.chatit.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterActivity extends AppCompatActivity {
    private EditText editEmail, editPassword, editName;
    private FirebaseAuth auth;
    private DatabaseReference userDatabaseReference;
    private Button btnRegister;
    private TextView loginLink;
    private ProgressDialog progressDialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        Toast.makeText(this, "Register Screen Loaded", Toast.LENGTH_SHORT).show();
        btnRegister= findViewById(R.id.btnRegister);
        editEmail= findViewById(R.id.editEmail);
        editName= findViewById(R.id.editName);
        editPassword= findViewById(R.id.editPassword);
        loginLink = findViewById(R.id.txtLogin);

        progressDialog = new ProgressDialog(this);
        auth= FirebaseAuth.getInstance();
        userDatabaseReference= FirebaseDatabase.getInstance().getReference("users");
        btnRegister.setOnClickListener(v ->  registerUser());

        loginLink.setOnClickListener(v ->
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class)));

    }

    private void registerUser() {
        String userName= editName.getText().toString().trim();
        String email= editEmail.getText().toString().trim();
        String password= editPassword.getText().toString().trim();
//        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
//            Toast.makeText(this, "All fields are required!", Toast.LENGTH_SHORT).show();
//            return;
//        } //both are same

        if(TextUtils.isEmpty(userName))
        {
            editName.setError("Enter Name");
            return;
        }
        if(TextUtils.isEmpty(email))
        {
            editEmail.setError("Enter EmailAddress");
            return;
        }
        if(TextUtils.isEmpty(password))
        {
            editPassword.setError("Enter Password");
            return;
        }
        progressDialog.setMessage("Creating Account");
        progressDialog.show();

        auth.createUserWithEmailAndPassword(userName,password).addOnCompleteListener(task->{
        progressDialog.dismiss();
        if(task.isSuccessful())
        {
            FirebaseUser user = auth.getCurrentUser();
            if(user!=null)
            {
               String uid= user.getUid();
               saveUserTODB(uid, userName, email);
            }
            else {
                Toast.makeText(RegisterActivity.this,
                        "Failed: " + task.getException().getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        }
        });

    }

    private void saveUserTODB(String uid, String userName, String email) {
        User user= new User(uid,userName,email);
        userDatabaseReference.child(uid).setValue(user).addOnCompleteListener(task -> {
           if(task.isSuccessful()){
               Toast.makeText(RegisterActivity.this,
                       "Account Created ✅", Toast.LENGTH_SHORT).show();

               startActivity(new Intent(RegisterActivity.this,  LoginActivity.class));
               finish();
           }
        });


    }
//    @Override
//    protected void onStart() {
//        super.onStart();
//        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
//            // Already logged in → directly go Users List
//            startActivity(new Intent(RegisterActivity.this, UsersListActivity.class));
//            finish();
//        }
//    }



}

