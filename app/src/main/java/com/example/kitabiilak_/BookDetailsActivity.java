package com.example.kitabiilak_;

import android.content.SharedPreferences;
import android.os.Bundle;
import com.google.firebase.analytics.FirebaseAnalytics;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kitabiilak_.databinding.BookDetailsBinding;

public class BookDetailsActivity extends AppCompatActivity {

    private BookDetailsBinding binding;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = BookDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String title = getIntent().getStringExtra("BOOK_TITLE");
        String code = getIntent().getStringExtra("BOOK_CODE");
        String condition = getIntent().getStringExtra("BOOK_CONDITION");
        String owner = getIntent().getStringExtra("BOOK_OWNER");
        String dept = getIntent().getStringExtra("BOOK_DEPT");
        String subtitle = getIntent().getStringExtra("BOOK_SUBTITLE");
        int iconRes = getIntent().getIntExtra("BOOK_ICON", R.drawable.ic_book_phone);
        int bgRes = getIntent().getIntExtra("BOOK_BG", R.drawable.bg_btn_primary);

        if (title != null) binding.tvDetailTitle.setText(title);
        if (code != null) binding.tvDetailCode.setText(code);
        if (condition != null) binding.tvDetailCondition.setText("● " + condition);
        if (owner != null) {
            binding.tvDetailOwner.setText(owner);
            String[] parts = owner.split(" ");
            if (parts.length >= 2) {
                binding.tvOwnerInitials.setText(parts[0].charAt(0) + "." + parts[1].charAt(0));
            }
        }
        if (dept != null) {
            binding.tvOwnerFaculty.setText("كلية " + dept + " • UCAS");
            binding.tvDetailDeptSmall.setText("كلية " + dept);
        }
        if (subtitle != null) binding.tvDetailCoverSub.setText(subtitle);
        binding.ivDetailIcon.setImageResource(iconRes);
        binding.llDetailCover.setBackgroundResource(bgRes);

        // التحقق من Room إذا كان هناك طلب مسبق لهذا الكتاب
        AppDatabase db = AppDatabase.getInstance(this);
        String currentTitle = binding.tvDetailTitle.getText().toString();
        if (db.requestDao().hasPendingRequest(currentTitle) > 0) {
            binding.btnRequestExchange.setText("✓ تم إرسال الطلب مسبقاً");
            binding.btnRequestExchange.setEnabled(false);
        }

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnFavorite.setOnClickListener(v -> {
            isFavorite = !isFavorite;
            binding.btnFavorite.setText(isFavorite ? "♥" : "♡");
            Toast.makeText(this, isFavorite ? "تمت الإضافة للمفضلة" : "تمت الإزالة من المفضلة", Toast.LENGTH_SHORT).show();
        });

        binding.btnShare.setOnClickListener(v ->
                Toast.makeText(this, "تم نسخ رابط الكتاب للمشاركة", Toast.LENGTH_SHORT).show());

        // حفظ طلب التبادل في جدول requests داخل Room
        binding.btnRequestExchange.setOnClickListener(v -> {
            String bookTitle = binding.tvDetailTitle.getText().toString();
            String courseCode = binding.tvDetailCode.getText().toString();
            String ownerName = binding.tvDetailOwner.getText().toString();

            if (db.requestDao().hasPendingRequest(bookTitle) > 0) {
                Toast.makeText(this, "لقد أرسلت طلباً لهذا الكتاب مسبقاً", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences prefs = getSharedPreferences("KitabiPrefs", MODE_PRIVATE);
            String currentStudentName = prefs.getString("studentName", "أحمد النجار");

            db.requestDao().insertRequest(new RequestEntity(
                    bookTitle, courseCode, ownerName, currentStudentName, "قيد الانتظار", "اليوم"
            ));

            // إرسال حدث طلب تبادل كتاب إلى Firebase Analytics
            FirebaseAnalytics.getInstance(BookDetailsActivity.this).logEvent("request_exchange", null);

            binding.btnRequestExchange.setText("✓ تم إرسال الطلب");
            binding.btnRequestExchange.setEnabled(false);
            Toast.makeText(this, "تم حفظ طلب التبادل في طلباتي!", Toast.LENGTH_SHORT).show();
        });

        // حفظ رسالة بدء المحادثة في جدول messages داخل Room
        binding.btnMessageOwner.setOnClickListener(v -> {
            String ownerName = binding.tvDetailOwner.getText().toString();
            String bookTitle = binding.tvDetailTitle.getText().toString();

            db.messageDao().insertMessage(new MessageEntity(
                    ownerName,
                    bookTitle,
                    "مرحباً، أرغب بتبادل كتاب: " + bookTitle,
                    true,
                    "الآن"
            ));

            Toast.makeText(this, "تم إرسال رسالة إلى " + ownerName + " وحفظها في المحادثات", Toast.LENGTH_SHORT).show();
        });
    }
}