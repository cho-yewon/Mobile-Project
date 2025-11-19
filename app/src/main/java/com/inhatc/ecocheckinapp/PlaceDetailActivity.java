package com.inhatc.ecocheckinapp;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class PlaceDetailActivity extends AppCompatActivity {

    private TextView txtTitle, txtDate, txtAddress, txtMemo;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        txtTitle = findViewById(R.id.txt_title);
        txtDate = findViewById(R.id.txtDate);
        txtAddress = findViewById(R.id.txtAddress);
        txtMemo = findViewById(R.id.txt_memo);

        // 전달받은 데이터
        String title = getIntent().getStringExtra("title");
        String memo = getIntent().getStringExtra("memo");
        String date = getIntent().getStringExtra("date");
        String address = getIntent().getStringExtra("address");

        if (title == null) title = "(제목 없음)";
        if (memo == null) memo = "(메모 없음)";
        if (date == null) date = "(날짜 없음)";

        txtTitle.setText(title);
        txtMemo.setText(memo);
        txtDate.setText(date);
        txtAddress.setText(address);
    }
}
