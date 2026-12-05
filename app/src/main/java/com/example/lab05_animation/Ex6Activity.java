package com.example.lab05_animation;

import android.animation.ArgbEvaluator;
import android.graphics.Color;
import android.graphics.drawable.AnimatedVectorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

public class Ex6Activity extends AppCompatActivity {

    private boolean isLiked = false;
    private boolean isPlaying = false;
    private View[] dots;
    private final ArgbEvaluator argbEvaluator = new ArgbEvaluator();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ex6);

        setupAvdSection();
        setupOnboardingSection();
    }

    // PHẦN 1: Điều khiển AVD thuận / ngược và reset()
    private void setupAvdSection() {
        ImageView ivHeart = findViewById(R.id.ivHeartAvd);
        TextView tvHeartStatus = findViewById(R.id.tvHeartStatus);

        ImageView ivPlayPause = findViewById(R.id.ivPlayPauseAvd);
        TextView tvPlayStatus = findViewById(R.id.tvPlayStatus);

        ImageView ivCheck = findViewById(R.id.ivCheckAvd);

        // 1. Nút Like (Chạy thuận / ngược theo trạng thái)
        ivHeart.setOnClickListener(v -> {
            isLiked = !isLiked;
            ivHeart.setImageResource(isLiked ? R.drawable.avd_heart_like : R.drawable.avd_heart_unlike);
            startAvd(ivHeart);
            tvHeartStatus.setText(isLiked ? "Đã thích" : "Like");
        });

        // 2. Nút Play <-> Pause (Morph pathData)
        ivPlayPause.setOnClickListener(v -> {
            isPlaying = !isPlaying;
            ivPlayPause.setImageResource(isPlaying ? R.drawable.avd_play_to_pause : R.drawable.avd_pause_to_play);
            startAvd(ivPlayPause);
            tvPlayStatus.setText(isPlaying ? "Pause" : "Play");
        });

        // 3. Nút Hoàn tất (Dùng reset() để chạy lại nhiều lần không bị kẹt khung cuối)
        ivCheck.setOnClickListener(v -> {
            Drawable d = ivCheck.getDrawable();
            if (d instanceof AnimatedVectorDrawable) {
                AnimatedVectorDrawable avd = (AnimatedVectorDrawable) d;
                avd.reset();
                avd.start();
            }
        });
    }

    private void startAvd(ImageView imageView) {
        Drawable d = imageView.getDrawable();
        if (d instanceof AnimatedVectorDrawable) {
            ((AnimatedVectorDrawable) d).start();
        }
    }

    // PHẦN 2: Onboarding ViewPager2 + Indicator theo pixel + Staggered 100ms + Skip
    private void setupOnboardingSection() {
        ViewPager2 vpOnboarding = findViewById(R.id.vpOnboarding);
        LinearLayout layoutDots = findViewById(R.id.layoutDots);
        Button btnSkip = findViewById(R.id.btnSkip);
        View rootView = findViewById(R.id.ex6Root);

        String[][] pages = {
                {"Đồ họa Vector sắc nét", "Phóng to thu nhỏ không vỡ nét với AnimatedVectorDrawable."},
                {"Chỉ báo theo từng pixel", "Thanh chấm tròn tự giãn nở và đổi màu mượt theo ngón tay vuốt."},
                {"Xuất hiện so le 100ms", "Tiêu đề, mô tả và nút Bắt đầu hiện nối tiếp nhau nhịp nhàng."}
        };

        setupDots(layoutDots, pages.length);

        OnboardingAdapter adapter = new OnboardingAdapter(pages, () -> finishWithFade(rootView));
        vpOnboarding.setAdapter(adapter);

        vpOnboarding.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                updateDotsWithOffset(position, positionOffset);
            }

            @Override
            public void onPageSelected(int position) {
                RecyclerView rv = (RecyclerView) vpOnboarding.getChildAt(0);
                RecyclerView.ViewHolder vh = rv.findViewHolderForAdapterPosition(position);
                if (vh instanceof OnboardingAdapter.PageViewHolder) {
                    ((OnboardingAdapter.PageViewHolder) vh).playStaggeredAnimation();
                }
            }
        });

        btnSkip.setOnClickListener(v -> finishWithFade(rootView));
    }

    private void setupDots(LinearLayout container, int count) {
        dots = new View[count];
        container.removeAllViews();
        for (int i = 0; i < count; i++) {
            View dot = new View(this);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dpToPx(6));
            bg.setColor(i == 0 ? Color.parseColor("#5E35B1") : Color.parseColor("#BDBDBD"));
            dot.setBackground(bg);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    dpToPx(i == 0 ? 28 : 10), dpToPx(10));
            params.setMargins(dpToPx(4), 0, dpToPx(4), 0);
            dot.setLayoutParams(params);
            container.addView(dot);
            dots[i] = dot;
        }
    }

    private void updateDotsWithOffset(int position, float offset) {
        int activeColor = Color.parseColor("#5E35B1");
        int inactiveColor = Color.parseColor("#BDBDBD");
        int minW = dpToPx(10);
        int maxW = dpToPx(28);

        for (int i = 0; i < dots.length; i++) {
            float factor = 0f;
            if (i == position) {
                factor = 1f - offset;
            } else if (i == position + 1) {
                factor = offset;
            }
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) dots[i].getLayoutParams();
            lp.width = (int) (minW + (maxW - minW) * factor);
            dots[i].setLayoutParams(lp);

            GradientDrawable bg = (GradientDrawable) dots[i].getBackground();
            bg.setColor((int) argbEvaluator.evaluate(factor, inactiveColor, activeColor));
        }
    }

    private void finishWithFade(View rootView) {
        Toast.makeText(this, "Đã hoàn tất Onboarding!", Toast.LENGTH_SHORT).show();
        rootView.animate()
                .alpha(0f)
                .translationX(-80f)
                .setDuration(300)
                .withEndAction(this::finish)
                .start();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    static class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.PageViewHolder> {
        private final String[][] data;
        private final Runnable onFinish;

        OnboardingAdapter(String[][] data, Runnable onFinish) {
            this.data = data;
            this.onFinish = onFinish;
        }

        @NonNull
        @Override
        public PageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_onboarding, parent, false);
            return new PageViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull PageViewHolder holder, int position) {
            holder.tvTitle.setText(data[position][0]);
            holder.tvDesc.setText(data[position][1]);
            holder.btnStart.setVisibility(position == data.length - 1 ? View.VISIBLE : View.INVISIBLE);
            holder.btnStart.setOnClickListener(v -> onFinish.run());
            holder.playStaggeredAnimation();
        }

        @Override
        public int getItemCount() {
            return data.length;
        }

        static class PageViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvDesc;
            Button btnStart;

            PageViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvOnboardTitle);
                tvDesc = itemView.findViewById(R.id.tvOnboardDesc);
                btnStart = itemView.findViewById(R.id.btnGetStarted);
            }

            void playStaggeredAnimation() {
                View[] views = {tvTitle, tvDesc, btnStart};
                for (int i = 0; i < views.length; i++) {
                    View v = views[i];
                    v.animate().cancel();
                    v.setAlpha(0f);
                    v.setTranslationY(35f);
                    v.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .setStartDelay(i * 100L) // Lệch nhịp 100ms
                            .setDuration(300)
                            .start();
                }
            }
        }
    }
}