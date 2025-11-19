package com.inhatc.ecocheckinapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FeedFragment extends Fragment {

    private RecyclerView rvFeed;
    private FeedAdapter feedAdapter;
    private List<FeedModel> feedList;
    private DatabaseReference feedRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_feed, container, false);

        // '글쓰기' 버튼 처리
        view.findViewById(R.id.btn_write_post).setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), WritePostActivity.class));
        });

        // RecyclerView 초기화
        rvFeed = view.findViewById(R.id.rv_feed);
        rvFeed.setLayoutManager(new LinearLayoutManager(getContext()));
        feedList = new ArrayList<>();
        feedAdapter = new FeedAdapter(feedList, getContext());
        rvFeed.setAdapter(feedAdapter);

        // Firebase Database 참조 설정
        feedRef = FirebaseDatabase.getInstance().getReference("feeds");
        feedRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                feedList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    FeedModel model = snap.getValue(FeedModel.class);
                    if (model != null) feedList.add(model);
                }
                feedAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // 로드 실패 처리
            }
        });

        return view;
    }
}
