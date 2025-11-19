package com.inhatc.ecocheckinapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class MyPageFragment extends Fragment {

    private TextView txtUserName, txtPostCount, txtTotalStats;
    private GridView gridPosts;
    private final ArrayList<String> titleList = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mypage, container, false);

        ImageButton btnSettings = view.findViewById(R.id.btn_settings);
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SettingsActivity.class);
            startActivity(intent);
        });

        txtUserName = view.findViewById(R.id.user_realname);
        txtPostCount = view.findViewById(R.id.post_count);
        txtTotalStats = view.findViewById(R.id.txt_total_stats);
        gridPosts = view.findViewById(R.id.grid_posts);

        adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, titleList);
        gridPosts.setAdapter(adapter); // adapter는 1회만 설정

        SharedPreferences prefs = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String userEmail = prefs.getString("userEmail", null);
        if (userEmail == null) return view;

        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        usersRef.orderByChild("email").equalTo(userEmail).get().addOnSuccessListener(userSnapshot -> {
            if (userSnapshot.exists()) {
                DataSnapshot userSnap = userSnapshot.getChildren().iterator().next();
                String name = userSnap.child("name").getValue(String.class);
                txtUserName.setText(name != null ? name : "이름 없음");

                // 🔹 ① 게시글 조회
                FirebaseDatabase.getInstance().getReference("feeds")
                        .orderByChild("email").equalTo(userEmail)
                        .get()
                        .addOnSuccessListener(feedSnapshot -> {
                            int postCount = 0;
                            for (DataSnapshot postSnap : feedSnapshot.getChildren()) {
                                String title = postSnap.child("title").getValue(String.class);
                                if (title != null) {
                                    titleList.add("📌 " + title);
                                    postCount++;
                                }
                            }
                            txtPostCount.setText(String.valueOf(postCount));
                            adapter.notifyDataSetChanged(); // 업데이트
                        });

                // 🔹 ② 체크인 조회
                FirebaseDatabase.getInstance().getReference("CheckIns")
                        .orderByChild("email").equalTo(userEmail)
                        .get()
                        .addOnSuccessListener(checkSnapshot -> {
                            int checkinCount = 0;
                            for (DataSnapshot checkSnap : checkSnapshot.getChildren()) {
                                String place = checkSnap.child("place").getValue(String.class);
                                if (place != null) {
                                    titleList.add("🌱 " + place);
                                    checkinCount++;
                                }
                            }
                            txtTotalStats.setText("총 실천 횟수: " + checkinCount + "회");
                            adapter.notifyDataSetChanged(); // 업데이트
                        });
            }
        });

        return view;
    }
}
