package com.inhatc.ecocheckinapp;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FeedAdapter extends RecyclerView.Adapter<FeedAdapter.ViewHolder> {
    private List<FeedModel> list;
    private Context context;

    public FeedAdapter(List<FeedModel> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_feed_post, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FeedModel model = list.get(position);
        // 이메일 → 이름 조회 후 설정
        fetchUserNameFromEmail(model.getEmail(), holder.username);

        holder.caption.setText(model.getContent());
        holder.title.setText(model.getTitle());

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        String formattedDate = sdf.format(new Date(model.getTimestamp()));
        holder.date.setText(formattedDate);
        Glide.with(context).load(model.getImageUrl()).into(holder.image);
        String address = getAddressFromLatLng(model.getLatitude(), model.getLongitude());
        holder.address.setText(address);

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView username, caption, date, title, address;
        ImageView image;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txt_title);
            username = itemView.findViewById(R.id.txt_username);
            caption = itemView.findViewById(R.id.txt_caption);
            date = itemView.findViewById(R.id.txt_date);
            address = itemView.findViewById(R.id.txt_address);
            image = itemView.findViewById(R.id.img_post);
        }
    }

    private String getAddressFromLatLng(double lat, double lng) {
        Geocoder geocoder = new Geocoder(context, Locale.KOREA);
        try {
            List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
            if (addresses != null && !addresses.isEmpty()) {
                return addresses.get(0).getAddressLine(0); // 전체 도로명 주소
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "주소를 가져올 수 없음";
    }

    private void fetchUserNameFromEmail(String email, TextView usernameView) {
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        usersRef.orderByChild("email").equalTo(email)
                .limitToFirst(1)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        for (DataSnapshot userSnap : snapshot.getChildren()) {
                            String name = userSnap.child("name").getValue(String.class);
                            usernameView.setText(name != null ? name : "(이름 없음)");
                            break;
                        }
                    } else {
                        usernameView.setText("(알 수 없음)");
                    }
                })
                .addOnFailureListener(e -> {
                    usernameView.setText("(불러오기 실패)");
                });
    }

}

