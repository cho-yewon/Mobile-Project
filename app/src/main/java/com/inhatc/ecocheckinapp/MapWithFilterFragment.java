package com.inhatc.ecocheckinapp;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MapWithFilterFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap mMap;
    private String selectedCategory = "All";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map_filter, container, false);

        Spinner spinner = view.findViewById(R.id.spinner_category);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.place_categories,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCategory = parent.getItemAtPosition(position).toString();
                Toast.makeText(getContext(), "Selected: " + selectedCategory, Toast.LENGTH_SHORT).show();
                loadMarkers();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(37.5551, 126.9102), 13));
        loadMarkers();
    }

    private void loadMarkers() {
        if (mMap == null) {
            Log.w("MapFilter", "Map is null, skipping marker load.");
            return;
        }

        mMap.clear(); // clear existing markers

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("eco_places");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d("MapFilter", "onDataChange called. Children count: " + snapshot.getChildrenCount());

                for (DataSnapshot placeSnapshot : snapshot.getChildren()) {
                    EcoPlace place = placeSnapshot.getValue(EcoPlace.class);

                    if (place != null) {
                        Log.d("MapFilter", "Fetched place: " + place.getName() + ", category: " + place.getCategory());

                        if (selectedCategory.equals("All") || place.getCategory().trim().equals(selectedCategory.trim())) {
                            LatLng pos = new LatLng(place.getLatitude(), place.getLongitude());
                            Log.d("MapFilter", "Adding marker at: " + pos);

                            mMap.addMarker(new MarkerOptions()
                                    .position(pos)
                                    .title(place.getName())
                                    .snippet("분류: " + place.getCategory() + "\n" + place.getDescription()));

                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 15)); // Automatically zoom to the marker
                        } else {
                            Log.d("MapFilter", "Skipped: " + place.getName() + " due to category mismatch.");
                        }
                    } else {
                        Log.w("MapFilter", "Null place encountered in snapshot.");
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("MapFilter", "Failed to load data: ", error.toException());
            }
        });
    }
}




