package com.example.lab05_animation;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

public class Ex4Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ex4);

        ViewPager2 viewPager2 = findViewById(R.id.viewPager2);
        viewPager2.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                if (position == 0) {
                    return EmployeeFragment.newInstance(
                            "Elizabeth Johnson",
                            "Project Manager",
                            "elizabethjohnson@example.com",
                            "#EFE5F4");
                } else {
                    return EmployeeFragment.newInstance(
                            "Catherine Johnson",
                            "President of Sales",
                            "catherinejohnson@example.com",
                            "#EAF7F2");
                }
            }

            @Override
            public int getItemCount() {
                return 2;
            }
        });
    }
}