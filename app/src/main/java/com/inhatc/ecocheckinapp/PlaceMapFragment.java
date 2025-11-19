package com.inhatc.ecocheckinapp;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.AdapterView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class PlaceMapFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap mMap;
    private DatabaseReference databaseReference;
    private List<Marker> markerList = new ArrayList<>();
    private Spinner spinnerCategory;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_place_map, container, false);

        spinnerCategory = view.findViewById(R.id.spinner_category);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"전체", "제로웨이스트", "리필스테이션", "중고매장", "생활용품"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterMarkers(spinnerCategory.getSelectedItem().toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.place_map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(37.5665, 126.9780), 11)); // Default Seoul

        databaseReference = FirebaseDatabase.getInstance().getReference("eco_places");
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                markerList.clear();
                for (DataSnapshot placeSnap : snapshot.getChildren()) {
                    String name = placeSnap.child("placeName").getValue(String.class);
                    String category = placeSnap.child("category").getValue(String.class);
                    String description = placeSnap.child("description").getValue(String.class);
                    Double lat = placeSnap.child("latitude").getValue(Double.class);
                    Double lng = placeSnap.child("longitude").getValue(Double.class);

                    if (lat != null && lng != null) {
                        Marker marker = mMap.addMarker(new MarkerOptions()
                                .position(new LatLng(lat, lng))
                                .title(name)
                                .snippet("카테고리: " + category + "\n" + description));
                        marker.setTag(category);
                        markerList.add(marker);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "DB 오류: " + error.getMessage());
            }
        });
    }

    private void filterMarkers(String selectedCategory) {
        for (Marker marker : markerList) {
            String markerCategory = (String) marker.getTag();
            if (selectedCategory.equals("전체") || selectedCategory.equals(markerCategory)) {
                marker.setVisible(true);
            } else {
                marker.setVisible(false);
            }
        }
    }
}

