package com.example.lab05_animation;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.transition.TransitionManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class Ex5Activity extends AppCompatActivity {

    static class ProfileItem {
        String name;
        String detail;
        boolean isExpanded = false;
        boolean isDeleting = false; // Khóa chống thao tác xóa trùng lặp

        ProfileItem(String name, String detail) {
            this.name = name;
            this.detail = detail;
        }
    }

    private final List<ProfileItem> fullList = new ArrayList<>();
    private final List<ProfileItem> displayList = new ArrayList<>();
    private ProfileAdapter adapter;
    private EditText etFilter;
    private int counter = 4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ex5);

        etFilter = findViewById(R.id.etFilter);
        RecyclerView rvProfiles = findViewById(R.id.rvProfiles);

        // Dữ liệu mẫu ban đầu
        fullList.add(new ProfileItem("Trần Minh Khoa", "Vị trí: Android Developer\nKỹ năng: Java, Kotlin, Jetpack Compose."));
        fullList.add(new ProfileItem("Lê Hoàng Anh", "Vị trí: UI/UX Designer\nKỹ năng: Figma, Motion Design, Prototyping."));
        fullList.add(new ProfileItem("Nguyễn Thu Hà", "Vị trí: Project Manager\nKỹ năng: Agile/Scrum, Quản lý tiến độ dự án."));
        displayList.addAll(fullList);

        rvProfiles.setLayoutManager(new LinearLayoutManager(this));
        rvProfiles.setItemAnimator(new CustomItemAnimator());

        adapter = new ProfileAdapter(displayList, fullList, rvProfiles);
        rvProfiles.setAdapter(adapter);

        // 1. Thêm item mới
        findViewById(R.id.btnAddItem).setOnClickListener(v -> {
            ProfileItem newItem = new ProfileItem(
                    "Thành viên mới #" + counter++,
                    "Hồ sơ vừa được thêm vào đầu danh sách với hiệu ứng trượt mượt mà.");
            fullList.add(0, newItem);

            String keyword = etFilter.getText().toString().trim().toLowerCase(Locale.ROOT);
            if (keyword.isEmpty() || newItem.name.toLowerCase(Locale.ROOT).contains(keyword)) {
                displayList.add(0, newItem);
                adapter.notifyItemInserted(0);
                rvProfiles.scrollToPosition(0);
            }
        });

        // 2. Sắp xếp A-Z
        findViewById(R.id.btnSortItems).setOnClickListener(v -> {
            Comparator<ProfileItem> byName = Comparator.comparing(item -> item.name.toLowerCase(Locale.ROOT));
            Collections.sort(fullList, byName);
            Collections.sort(displayList, byName);
            adapter.notifyItemRangeChanged(0, displayList.size());
        });

        // 3. Lọc dữ liệu theo từ khóa
        etFilter.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String keyword = s.toString().trim().toLowerCase(Locale.ROOT);
                displayList.clear();
                for (ProfileItem item : fullList) {
                    if (item.name.toLowerCase(Locale.ROOT).contains(keyword)) {
                        displayList.add(item);
                    }
                }
                adapter.notifyDataSetChanged();
            }
        });
    }

    static class ProfileAdapter extends RecyclerView.Adapter<ProfileAdapter.ProfileViewHolder> {
        private final List<ProfileItem> displayItems;
        private final List<ProfileItem> allItems;
        private final RecyclerView recyclerView;

        ProfileAdapter(List<ProfileItem> displayItems, List<ProfileItem> allItems, RecyclerView recyclerView) {
            this.displayItems = displayItems;
            this.allItems = allItems;
            this.recyclerView = recyclerView;
        }

        @NonNull
        @Override
        public ProfileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_profile, parent, false);
            return new ProfileViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ProfileViewHolder holder, int position) {
            ProfileItem item = displayItems.get(position);
            holder.tvName.setText(item.name);
            holder.tvDetail.setText(item.detail);
            holder.tvDetail.setVisibility(item.isExpanded ? View.VISIBLE : View.GONE);
            holder.btnExpand.setRotation(item.isExpanded ? 180f : 0f);

            // Mở rộng / Thu gọn vùng chi tiết + Xoay mũi tên 180° đồng bộ
            holder.btnExpand.setOnClickListener(v -> {
                item.isExpanded = !item.isExpanded;
                TransitionManager.beginDelayedTransition(recyclerView);
                holder.tvDetail.setVisibility(item.isExpanded ? View.VISIBLE : View.GONE);
                holder.btnExpand.animate()
                        .rotation(item.isExpanded ? 180f : 0f)
                        .setDuration(250)
                        .start();
            });

            // Xóa item có khóa chống thao tác trùng lặp khi animation xóa đang chạy
            holder.btnDelete.setOnClickListener(v -> {
                int currentPos = holder.getAdapterPosition();
                if (currentPos == RecyclerView.NO_POSITION || item.isDeleting) return;
                if (recyclerView.getItemAnimator() != null && recyclerView.getItemAnimator().isRunning()) {
                    return;
                }
                item.isDeleting = true;
                displayItems.remove(currentPos);
                allItems.remove(item);
                notifyItemRemoved(currentPos);
            });
        }

        @Override
        public int getItemCount() {
            return displayItems.size();
        }

        static class ProfileViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvDetail;
            ImageButton btnExpand, btnDelete;

            ProfileViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvName);
                tvDetail = itemView.findViewById(R.id.tvDetail);
                btnExpand = itemView.findViewById(R.id.btnExpand);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }
}