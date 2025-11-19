package com.inhatc.ecocheckinapp;

import android.content.Context;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.UploadCallback;

import java.util.HashMap;
import java.util.Map;

public class UploadUtil {

    // ① Cloudinary 초기화 (App 또는 Activity의 onCreate에서 한 번만 실행)
    public static void init(Context context) {
        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", "<CLOUD_NAME>");     // Cloudinary Dashboard에서 확인
        config.put("api_key", "<API>");
        config.put("api_secret", "<API_SECRET>");
        MediaManager.init(context, config);
    }

    // ② 이미지 업로드 메서드
    public static void uploadImage(String filePath, UploadCallback callback) {
        MediaManager.get().upload(filePath)
                .callback(callback)
                .dispatch();
    }
}
