package com.inhatc.ecocheckinapp;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.inhatc.ecocheckinapp.FeedModel;

import org.json.JSONObject;

import java.io.DataOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import java.util.UUID;
import android.Manifest;

public class WritePostActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 101;
    private ImageView imgPreview, btnUploadImage;
    private EditText edtTitle, edtContent;
    private Button btnSubmit;
    private Uri imageUri;

    private StorageReference storageRef;
    private DatabaseReference feedRef;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_write_post);

        imgPreview = findViewById(R.id.img_preview);
        edtTitle = findViewById(R.id.edt_title);
        edtContent = findViewById(R.id.edt_content);
        btnUploadImage = findViewById(R.id.btn_upload_image);
        btnSubmit = findViewById(R.id.btn_submit);

        feedRef = FirebaseDatabase.getInstance().getReference("feeds");

        btnUploadImage.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            startActivityForResult(Intent.createChooser(intent, "이미지 선택"), PICK_IMAGE_REQUEST);
        });

        btnSubmit.setOnClickListener(v -> {
            uploadPost();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            imgPreview.setImageURI(imageUri);
        }
    }

    private void uploadPost() {
        String title = edtTitle.getText().toString().trim();
        String content = edtContent.getText().toString().trim();

        if (imageUri == null || TextUtils.isEmpty(content) || TextUtils.isEmpty(title)) {
            Toast.makeText(this, "이미지와 제목, 내용을 모두 입력해주세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("업로드 중...");
        pd.setCancelable(false);
        pd.show();

        new Thread(() -> {
            try {
                String boundary = "----WebKitFormBoundary" + System.currentTimeMillis();
                URL url = new URL("https://api.cloudinary.com/v1_1/dwyf8emyg/image/upload");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setDoOutput(true);
                conn.setUseCaches(false);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

                DataOutputStream request = new DataOutputStream(conn.getOutputStream());

                // 업로드 preset 입력
                String uploadPreset = "eco_upload";

                request.writeBytes("--" + boundary + "\r\n");
                request.writeBytes("Content-Disposition: form-data; name=\"upload_preset\"\r\n\r\n");
                request.writeBytes(uploadPreset + "\r\n");

                // 파일 업로드
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                byte[] buffer = new byte[1024];
                int bytesRead;
                request.writeBytes("--" + boundary + "\r\n");
                request.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"image.jpg\"\r\n");
                request.writeBytes("Content-Type: image/jpeg\r\n\r\n");
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    request.write(buffer, 0, bytesRead);
                }
                request.writeBytes("\r\n--" + boundary + "--\r\n");
                inputStream.close();
                request.flush();
                request.close();

                Scanner scanner = new Scanner(conn.getInputStream());
                StringBuilder response = new StringBuilder();
                while (scanner.hasNext()) {
                    response.append(scanner.nextLine());
                }
                scanner.close();

                JSONObject json = new JSONObject(response.toString());
                String imageUrl = json.getString("secure_url");

                long timestamp = System.currentTimeMillis();

                // 이메일 -> 사용자 이름 조회
                SharedPreferences prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                String userEmail = prefs.getString("userEmail", "사용자");

                double[] latLngHolder = new double[2];

                FusedLocationProviderClient locationClient = LocationServices.getFusedLocationProviderClient(this);
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "위치 권한이 필요합니다.", Toast.LENGTH_SHORT).show();
                    });
                    pd.dismiss();
                    return;
                }

                locationClient.getLastLocation().addOnSuccessListener(location -> {
                    if (location != null) {
                        latLngHolder[0] = location.getLatitude();
                        latLngHolder[1] = location.getLongitude();
                    }

                    runOnUiThread(() -> {
                        // Firebase에 저장하는 기존 코드 수정
                        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
                        usersRef.orderByChild("email").equalTo(userEmail).limitToFirst(1)
                                .addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        if (snapshot.exists()) {
                                            for (DataSnapshot userSnap : snapshot.getChildren()) {
                                                FeedModel post = new FeedModel(userEmail, imageUrl, content, timestamp, title,
                                                        latLngHolder[0], latLngHolder[1]);
                                                feedRef.push().setValue(post).addOnCompleteListener(task -> {
                                                    pd.dismiss();
                                                    if (task.isSuccessful()) {
                                                        Toast.makeText(WritePostActivity.this, "게시물이 업로드되었습니다.", Toast.LENGTH_SHORT).show();
                                                        finish();
                                                    } else {
                                                        Toast.makeText(WritePostActivity.this, "업로드 실패", Toast.LENGTH_SHORT).show();
                                                    }
                                                });
                                                break;
                                            }
                                        } else {
                                            pd.dismiss();
                                            Toast.makeText(WritePostActivity.this, "사용자 정보를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                        pd.dismiss();
                                        Toast.makeText(WritePostActivity.this, "에러: " + error.getMessage(), Toast.LENGTH_LONG).show();
                                    }
                                });
                    });

                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    pd.dismiss();
                    Toast.makeText(this, "에러: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }
}
