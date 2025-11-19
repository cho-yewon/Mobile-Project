package com.inhatc.ecocheckinapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class PlaceRegisterActivity extends AppCompatActivity {

    private EditText edtName, edtDescription;
    private Spinner edtCategory;
    private Button btnSubmit;
    private FusedLocationProviderClient locationClient;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_register);

        edtName = findViewById(R.id.edt_place_name);
        edtCategory = findViewById(R.id.edt_place_category);
        edtDescription = findViewById(R.id.edt_place_description);
        btnSubmit = findViewById(R.id.btn_register_place);

        locationClient = LocationServices.getFusedLocationProviderClient(this);

        btnSubmit.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String category = edtCategory.getSelectedItem().toString();
            String description = edtDescription.getText().toString().trim();

            if (name.isEmpty() || category.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "모든 항목을 입력해주세요", Toast.LENGTH_SHORT).show();
                return;
            }

            // 위치 권한 확인
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                }, 1001);
                Toast.makeText(this, "위치 권한이 필요합니다.", Toast.LENGTH_SHORT).show();
                return;
            }

            // 최신 위치 가져오기
            locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            double lat = location.getLatitude();
                            double lng = location.getLongitude();
                            String date = new SimpleDateFormat("yyyy-MM-dd", Locale.KOREA).format(new Date());

                            HashMap<String, Object> data = new HashMap<>();
                            data.put("name", name);
                            data.put("category", category);
                            data.put("description", description);
                            data.put("latitude", lat);
                            data.put("longitude", lng);
                            data.put("date", date);

                            DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("eco_places");
                            dbRef.push().setValue(data)
                                    .addOnSuccessListener(unused -> {
                                        Toast.makeText(this, "친환경 장소가 등록되었습니다!", Toast.LENGTH_SHORT).show();
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "등록 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                        } else {
                            Toast.makeText(this, "위치를 가져올 수 없습니다.", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}


