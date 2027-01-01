package com.example.kitabiilak_;

import android.os.Bundle;
import android.widget.Toast;
import com.google.firebase.analytics.FirebaseAnalytics;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kitabiilak_.databinding.ActivityPublishSuccessBinding;

public class PublishSuccessActivity extends AppCompatActivity {

    private ActivityPublishSuccessBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPublishSuccessBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String bookTitle = getIntent().getStringExtra("PUBLISHED_BOOK_TITLE");
        if (bookTitle != null && !bookTitle.isEmpty()) {
            binding.tvPublishedBookSub.setText("كتاب " + bookTitle + " متاح الآن لطلبة كليتك.");
        }

        binding.btnPromoteNow.setOnClickListener(v -> {
            Toast.makeText(this, "تم تفعيل ترقية الكتاب بنجاح!", Toast.LENGTH_SHORT).show();
            finish();
        });

        binding.btnBackHome.setOnClickListener(v -> finish());
    }
}