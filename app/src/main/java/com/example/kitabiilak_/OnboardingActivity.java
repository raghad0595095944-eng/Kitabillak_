package com.example.kitabiilak_;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private AppCompatButton btnNext;
    private TextView tvSkip;
    private View dot1, dot2, dot3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_onboarding);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewPager = findViewById(R.id.viewPager);
        btnNext = findViewById(R.id.btnNext);
        tvSkip = findViewById(R.id.tvSkip);
        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);

        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return OnboardingFragment.newInstance(position);
            }

            @Override
            public int getItemCount() {
                return 3;
            }
        });

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateIndicators(position);
            }
        });

        btnNext.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            if (current < 2) {
                viewPager.setCurrentItem(current + 1);
            } else {
                goToLogin();
            }
        });

        tvSkip.setOnClickListener(v -> goToLogin());
    }

    private void updateIndicators(int position) {
        setDotStyle(dot1, position == 0);
        setDotStyle(dot2, position == 1);
        setDotStyle(dot3, position == 2);

        if (position == 2) {
            btnNext.setText("ابدأ الآن ");
            tvSkip.setVisibility(View.INVISIBLE);
        } else {
            btnNext.setText("التالي ");
            tvSkip.setVisibility(View.VISIBLE);
        }
    }

    private void setDotStyle(View dot, boolean isActive) {
        ViewGroup.LayoutParams params = dot.getLayoutParams();
        float density = getResources().getDisplayMetrics().density;
        params.width = (int) ((isActive ? 22 : 7) * density);
        dot.setLayoutParams(params);
        dot.setBackgroundResource(isActive ? R.drawable.dot_active : R.drawable.dot_inactive);
    }

    private void goToLogin() {
        startActivity(new Intent(OnboardingActivity.this, LoginActivity.class));
        finish();
    }
}