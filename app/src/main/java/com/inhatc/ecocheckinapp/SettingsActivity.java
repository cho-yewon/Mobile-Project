package com.inhatc.ecocheckinapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private Switch switchNotification;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_settings); // 아래 XML과 연결됨

        switchNotification = findViewById(R.id.switch_notification);

        // 🔔 알림 스위치 리스너
        switchNotification.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                Toast.makeText(this, "알림이 켜졌습니다.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "알림이 꺼졌습니다.", Toast.LENGTH_SHORT).show();
            }
        });

        // 🔐 로그아웃 버튼
        findViewById(R.id.btn_logout).setOnClickListener(v -> {
            Toast.makeText(this, "로그아웃되었습니다.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
