package com.example.kitabiilak_;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.analytics.FirebaseAnalytics;
import androidx.appcompat.app.AppCompatActivity;

import java.util.HashSet;
import java.util.Set;

public class RateExchangeActivity extends AppCompatActivity {

    private TextView[] stars;
    private TextView tvRatingLabel, tvRatePeerName, tvRatePeerDept, tvRatePeerInitials, tvRatePrompt;
    private EditText etRateComment;
    private int selectedRating = 5;
    private final Set<String> selectedTags = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rate_exchange);

        tvRatePeerName = findViewById(R.id.tvRatePeerName);
        tvRatePeerDept = findViewById(R.id.tvRatePeerDept);
        tvRatePeerInitials = findViewById(R.id.tvRatePeerInitials);
        tvRatePrompt = findViewById(R.id.tvRatePrompt);
        tvRatingLabel = findViewById(R.id.tvRatingLabel);
        etRateComment = findViewById(R.id.etRateComment);

        String peerName = getIntent().getStringExtra("PEER_NAME");
        String peerDept = getIntent().getStringExtra("PEER_DEPT");
        if (peerName == null || peerName.trim().isEmpty()) peerName = "أحمد النجار";
        if (peerDept == null || peerDept.trim().isEmpty()) peerDept = "طالب هندسة برمجيات";

        tvRatePeerName.setText(peerName);
        tvRatePeerDept.setText(peerDept);
        tvRatePeerInitials.setText(StudentDirectory.getInitials(peerName));

        String firstName = peerName.split("\\s+")[0];
        tvRatePrompt.setText("قيّم تجربتك مع " + firstName + ":");

        stars = new TextView[]{
                findViewById(R.id.star1),
                findViewById(R.id.star2),
                findViewById(R.id.star3),
                findViewById(R.id.star4),
                findViewById(R.id.star5)
        };

        for (int i = 0; i < stars.length; i++) {
            final int ratingValue = i + 1;
            stars[i].setOnClickListener(v -> updateStars(ratingValue));
        }
        updateStars(5);

        setupTagChip(findViewById(R.id.chipTagPolite));
        setupTagChip(findViewById(R.id.chipTagPunctual));
        setupTagChip(findViewById(R.id.chipTagCondition));

        findViewById(R.id.btnBackRate).setOnClickListener(v -> goToHome());
        findViewById(R.id.tvSkipRating).setOnClickListener(v -> goToHome());

        findViewById(R.id.btnProfileIconRate).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        String finalPeerName = peerName;
        findViewById(R.id.btnSubmitRating).setOnClickListener(v -> {
            FirebaseAnalytics.getInstance(RateExchangeActivity.this).logEvent("rate_exchange", null);

            Toast.makeText(this,
                    "تم إرسال تقييمك (" + selectedRating + "/5) لـ " + finalPeerName + " بنجاح!",
                    Toast.LENGTH_LONG).show();
            goToHome();
        });
    }

    private void updateStars(int rating) {
        selectedRating = rating;
        for (int i = 0; i < stars.length; i++) {
            if (i < rating) {
                stars[i].setTextColor(Color.parseColor("#F59E0B"));
            } else {
                stars[i].setTextColor(Color.parseColor("#CBD5E1"));
            }
        }

        String label;
        switch (rating) {
            case 1: label = "(ضعيف 1 من 5)"; break;
            case 2: label = "(مقبول 2 من 5)"; break;
            case 3: label = "(جيد 3 من 5)"; break;
            case 4: label = "(جيد جداً 4 من 5)"; break;
            default: label = "(ممتاز 5 من 5)"; break;
        }
        tvRatingLabel.setText(label);
    }

    private void setupTagChip(TextView chip) {
        chip.setOnClickListener(v -> {
            String tagText = chip.getText().toString();
            if (selectedTags.contains(tagText)) {
                selectedTags.remove(tagText);
                chip.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F1F5F9")));
                chip.setTextColor(Color.parseColor("#334155"));
            } else {
                selectedTags.add(tagText);
                chip.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E0E7FF")));
                chip.setTextColor(Color.parseColor("#3730A3"));
            }
        });
    }

    private void goToHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}