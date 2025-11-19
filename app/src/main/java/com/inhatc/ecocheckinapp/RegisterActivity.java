package com.inhatc.ecocheckinapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtEmail, edtPassword, edtConfirm, edtName;
    private Button btnRegister;

    private DatabaseReference userRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtEmail = findViewById(R.id.edt_email);
        edtPassword = findViewById(R.id.edt_password);
        edtConfirm = findViewById(R.id.edt_confirm_password);
        edtName = findViewById(R.id.edt_name);
        btnRegister = findViewById(R.id.btn_register);

        userRef = FirebaseDatabase.getInstance().getReference("users");

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveUserToDatabase();
            }
        });
    }

    private void saveUserToDatabase() {
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String confirm = edtConfirm.getText().toString().trim();
        String name = edtName.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "모든 항목을 입력하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirm)) {
            Toast.makeText(this, "비밀번호가 다릅니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 이메일 중복 검사
        userRef.orderByChild("email").equalTo(email)
                .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            // 중복된 이메일이 있음
                            Toast.makeText(RegisterActivity.this, "이미 사용 중인 이메일입니다.", Toast.LENGTH_SHORT).show();
                        } else {
                            // 중복 없음 → 저장 진행
                            String uid = userRef.push().getKey();
                            if (uid != null) {
                                UserAccount user = new UserAccount(uid, email, name, password);
                                userRef.child(uid).setValue(user)
                                        .addOnSuccessListener(aVoid -> {
                                            Toast.makeText(RegisterActivity.this, "회원가입 완료", Toast.LENGTH_SHORT).show();
                                            finish();
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(RegisterActivity.this, "저장 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                        });
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull com.google.firebase.database.DatabaseError databaseError) {
                        Toast.makeText(RegisterActivity.this, "데이터베이스 오류: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }


    public static class UserAccount {
        public String uid;
        public String email;
        public String name;
        public String password;

        public UserAccount() {}  // Firebase 필요

        public UserAccount(String uid, String email, String name, String password) {
            this.uid = uid;
            this.email = email;
            this.name = name;
            this.password = password;
        }
    }
}
