package com.inhatc.ecocheckinapp;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private Marker selectedMarker;
    private String selectedPlace, selectedAddress, selectedMemo, selectedDate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // 위치 클라이언트 초기화
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        // 지도 연결
        SupportMapFragment mapFragment = (SupportMapFragment)
                getChildFragmentManager().findFragmentById(R.id.home_map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        } else {
            Log.e("HomeFragment", "❌ mapFragment is null. ID 확인 필요");
        }

        Button btnRegisterPlace = view.findViewById(R.id.btn_register_place_test);
        Button btnPlaceDetail = view.findViewById(R.id.btn_place_detail_test);
        // 버튼 설정
        Button btnCheckIn = view.findViewById(R.id.btn_checkin);
        // 장소 등록 액티비티 실행
        btnRegisterPlace.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), PlaceRegisterActivity.class));
        });


        // 장소 상세 액티비티 실행
        btnPlaceDetail.setOnClickListener(v -> {
            if (selectedMarker == null) {
                Toast.makeText(getContext(), "마커를 먼저 선택해주세요.", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(getActivity(), PlaceDetailActivity.class);
            intent.putExtra("title", selectedPlace);
            intent.putExtra("memo", selectedMemo);
            intent.putExtra("date", selectedDate);
            intent.putExtra("address", selectedAddress); // 마커 주소가 있을 경우
            startActivity(intent);
        });

        btnCheckIn.setOnClickListener(v -> {
            CheckInDialog dialog = new CheckInDialog();

            dialog.setOnCheckInListener((place, memo) -> {
                if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(getContext(), "위치 권한이 필요합니다.", Toast.LENGTH_SHORT).show();
                    return;
                }

                fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                    if (location == null) {
                        Toast.makeText(getContext(), "위치 정보를 가져올 수 없습니다.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    SharedPreferences prefs = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                    String email = prefs.getString("userEmail", null);
                    if (email == null) {
                        Toast.makeText(getContext(), "사용자 이메일이 없습니다.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
                    usersRef.orderByChild("email").equalTo(email).limitToFirst(1)
                            .get()
                            .addOnSuccessListener(snapshot -> {
                                if (snapshot.exists()) {
                                    DataSnapshot userSnap = snapshot.getChildren().iterator().next();
                                    String name = userSnap.child("name").getValue(String.class);

                                    LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                                    String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.KOREA).format(new Date());

                                    MarkerOptions options = new MarkerOptions()
                                            .position(currentLatLng)
                                            .title(place)
                                            .snippet("메모: " + memo + "\n사용자: " + name + "\n날짜: " + dateStr);

                                    mMap.addMarker(options);
                                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15));
                                } else {
                                    Toast.makeText(getContext(), "사용자 이름을 찾을 수 없습니다.", Toast.LENGTH_SHORT).show();
                                }
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(getContext(), "사용자 조회 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                });
            });

            dialog.show(getParentFragmentManager(), "CheckInDialog");
        });

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, 1000);
            return;
        }

        mMap.setMyLocationEnabled(true);

        mMap.setOnMarkerClickListener(marker -> {
            selectedMarker = marker;

            selectedPlace = marker.getTitle();

            String snippet = marker.getSnippet();
            if (snippet != null) {
                for (String part : snippet.split(";")) {
                    if (part.startsWith("memo=")) {
                        selectedMemo = part.substring("memo=".length());
                    } else if (part.startsWith("date=")) {
                        selectedDate = part.substring("date=".length());
                    }
                }
            }

            LatLng position = marker.getPosition();
            double lat = position.latitude;
            double lng = position.longitude;

            try {
                Geocoder geocoder = new Geocoder(requireContext(), Locale.KOREA);
                List<Address> addressList = geocoder.getFromLocation(lat, lng, 1);
                if (addressList != null && !addressList.isEmpty()) {
                    selectedAddress = addressList.get(0).getAddressLine(0);
                } else {
                    selectedAddress = "주소 정보 없음";
                }
            } catch (IOException e) {
                e.printStackTrace();
                selectedAddress = "주소 변환 오류";
            }
            return false; // InfoWindow 보이게 하려면 false
        });

        // 현재 위치 요청 및 지도 이동
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(10000);

        fusedLocationClient.requestLocationUpdates(
                locationRequest,
                new LocationCallback() {
                    @Override
                    public void onLocationResult(@NonNull LocationResult locationResult) {
                        Location location = locationResult.getLastLocation();
                        if (location != null) {
                            LatLng current = new LatLng(location.getLatitude(), location.getLongitude());
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(current, 15));
                        }
                        fusedLocationClient.removeLocationUpdates(this); // 1회만 사용
                    }
                },
                Looper.getMainLooper()
        );

        SharedPreferences prefs = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String userEmail = prefs.getString("userEmail", null);

        if (userEmail != null) {
            DatabaseReference checkInsRef = FirebaseDatabase.getInstance().getReference("CheckIns");

            checkInsRef.orderByChild("email").equalTo(userEmail)
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        for (DataSnapshot checkInSnap : snapshot.getChildren()) {
                            Double lat = checkInSnap.child("latitude").getValue(Double.class);
                            Double lng = checkInSnap.child("longitude").getValue(Double.class);
                            String place = checkInSnap.child("place").getValue(String.class);
                            String memo = checkInSnap.child("memo").getValue(String.class);
                            String date = checkInSnap.child("date").getValue(String.class);

                            if (lat != null && lng != null) {
                                LatLng position = new LatLng(lat, lng);
                                MarkerOptions marker = new MarkerOptions()
                                        .position(position)
                                        .title(place != null ? place : "체크인 위치")
                                        .snippet("memo=" + (memo != null ? memo : "") + ";date=" + (date != null ? date : ""));
                                mMap.addMarker(marker);
                            }
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getContext(), "체크인 데이터 조회 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 1000 &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                mMap.setMyLocationEnabled(true);
                onMapReady(mMap); // 권한 승인 후 재호출
            }
        } else {
            Toast.makeText(getContext(), "위치 권한이 필요합니다.", Toast.LENGTH_SHORT).show();
        }
    }
}
