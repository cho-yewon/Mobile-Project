package com.inhatc.ecocheckinapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CheckInDialog extends BottomSheetDialogFragment {

    private EditText edtPlaceName;
    private EditText edtMemo;
    private Button btnSubmit;

    private DatabaseReference checkinRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_checkin, container, false);

        edtPlaceName = view.findViewById(R.id.edt_place_name);
        edtMemo = view.findViewById(R.id.edt_memo);
        btnSubmit = view.findViewById(R.id.btn_submit);

        checkinRef = FirebaseDatabase.getInstance().getReference("CheckIns");

        btnSubmit.setOnClickListener(v -> uploadCheckin());

        return view;
    }

    private void uploadCheckin() {
        String place = edtPlaceName.getText().toString().trim();
        String memo = edtMemo.getText().toString().trim();

        if (place.isEmpty() || memo.isEmpty()) {
            Toast.makeText(getContext(), "모든 정보를 입력해주세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = requireContext()
                .getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String email = prefs.getString("userEmail", "unknown@example.com");

        // 현재 위치 (위도/경도)
        LocationManager lm = (LocationManager) requireContext().getSystemService(Context.LOCATION_SERVICE);
        double latitude = 0;
        double longitude = 0;

        try {
            Location location = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (location != null) {
                latitude = location.getLatitude();
                longitude = location.getLongitude();
            }
        } catch (SecurityException e) {
            Toast.makeText(getContext(), "위치 권한이 필요합니다.", Toast.LENGTH_SHORT).show();
        }

        long timestamp = System.currentTimeMillis();
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date(timestamp));

        // 모델 구성
        EcoActionModel data = new EcoActionModel(email, place, memo, latitude, longitude, date);

        checkinRef.push()
                .setValue(data)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(getContext(), "체크인 완료", Toast.LENGTH_SHORT).show();
                        dismiss();
                    } else {
                        Toast.makeText(getContext(), "실패: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    public interface OnCheckInListener {
        void onCheckIn(String place, String memo);
    }

    private OnCheckInListener onCheckInListener;

    public CheckInDialog setOnCheckInListener(OnCheckInListener listener) {
        this.onCheckInListener = listener;
        return this;
    }

}
