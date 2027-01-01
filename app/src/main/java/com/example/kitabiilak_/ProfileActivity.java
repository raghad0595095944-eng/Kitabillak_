package com.example.kitabiilak_;

import android.app.AlertDialog;
import com.google.firebase.analytics.FirebaseAnalytics;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private AppDatabase db;
    private String currentUser;
    private String currentStudentId;
    private String currentStudentDept;
    private LinearLayout llMyDisplayedBooks;
    private TextView tvStatMyBooks, tvStatCompletedExchanges, tvProfileName, tvProfileMajor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        SharedPreferences prefs = getSharedPreferences("KitabiPrefs", MODE_PRIVATE);
        currentUser = prefs.getString("studentName", "أحمد النجار");
        currentStudentId = prefs.getString("studentId", "120220451");
        currentStudentDept = prefs.getString("studentDept", "تكنولوجيا المعلومات");

        db = AppDatabase.getInstance(this);
        llMyDisplayedBooks = findViewById(R.id.llMyDisplayedBooks);
        tvStatMyBooks = findViewById(R.id.tvStatMyBooks);
        tvStatCompletedExchanges = findViewById(R.id.tvStatCompletedExchanges);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileMajor = findViewById(R.id.tvProfileMajor);

        tvProfileName.setText(currentUser);
        tvProfileMajor.setText(currentStudentDept + " • " + currentStudentId);

        // تحديث الأحرف الأولى في الدائرة الزرقاء تلقائياً إذا كان المعرّف موجوداً
        int initialsId = getResources().getIdentifier("tvProfileInitials", "id", getPackageName());
        if (initialsId != 0) {
            TextView tvInitials = findViewById(initialsId);
            if (tvInitials != null) {
                tvInitials.setText(StudentDirectory.getInitials(currentUser));
            }
        }

        findViewById(R.id.btnSettingsFromProfile).setOnClickListener(v -> {
            String[] options = {"فتح الإشعارات والتنبيهات", "بيانات التوثيق الجامعي (UCAS)", "إضافة كتاب جديد"};
            new AlertDialog.Builder(this)
                    .setTitle("إعدادات الحساب")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            startActivity(new Intent(this, NotificationsActivity.class));
                        } else if (which == 1) {
                            Toast.makeText(this, "موثق بالرقم الجامعي: " + currentStudentId + "@students.ucas.edu.ps", Toast.LENGTH_LONG).show();
                        } else {
                            startActivity(new Intent(this, AddBookActivity.class));
                        }
                    })
                    .show();
        });

        tvProfileName.setOnClickListener(v ->
                Toast.makeText(this, "طالب موثق في الكلية الجامعية (UCAS) • تقييم 4.9 ★", Toast.LENGTH_SHORT).show());

        tvStatCompletedExchanges.setOnClickListener(v ->
                startActivity(new Intent(this, RequestsActivity.class)));

        tvStatMyBooks.setOnClickListener(v ->
                Toast.makeText(this, "اضغط مطولاً على أي كتاب لحذفه أو تعليمه كـ تم التبادل", Toast.LENGTH_SHORT).show());

        findViewById(R.id.btnAddBookFromProfile).setOnClickListener(v ->
                startActivity(new Intent(this, AddBookActivity.class)));

        findViewById(R.id.rowLogout).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("تسجيل الخروج")
                    .setMessage("هل أنت متأكد من رغبتك في تسجيل الخروج من حسابك؟")
                    .setPositiveButton("نعم، خروج", (dialog, which) -> {
                        prefs.edit().clear().apply();
                        Toast.makeText(this, "تم تسجيل الخروج بنجاح", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    })
                    .setNegativeButton("إلغاء", null)
                    .show();
        });

        findViewById(R.id.navHomeFromProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        });

        findViewById(R.id.navRequestsFromProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, RequestsActivity.class));
            finish();
        });

        findViewById(R.id.navChatFromProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, ChatActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileData();
    }

    private void loadProfileData() {
        List<BookEntity> allBooks = db.bookDao().getAllBooks();
        List<BookEntity> myBooks = new ArrayList<>();
        for (BookEntity b : allBooks) {
            if (currentUser.equals(b.ownerName)) {
                myBooks.add(b);
            }
        }

        List<RequestEntity> allRequests = db.requestDao().getAllRequests();
        int completedCount = 0;
        for (RequestEntity r : allRequests) {
            if ("مكتمل".equals(r.status)) {
                completedCount++;
            }
        }

        tvStatMyBooks.setText(String.valueOf(myBooks.size()));
        tvStatCompletedExchanges.setText(String.valueOf(Math.max(completedCount, 6)));

        llMyDisplayedBooks.removeAllViews();
        if (myBooks.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("لا توجد كتب معروضة حالياً. اضغط على (+ إضافة كتاب) لنشر كتابك الأول!");
            tvEmpty.setTextColor(Color.parseColor("#64748B"));
            tvEmpty.setTextSize(13f);
            tvEmpty.setGravity(Gravity.CENTER);
            tvEmpty.setPadding(16, 32, 16, 32);
            llMyDisplayedBooks.addView(tvEmpty);
        } else {
            for (BookEntity book : myBooks) {
                addBookCard(book);
            }
        }
    }

    private void addBookCard(BookEntity book) {
        LinearLayout card = new LinearLayout(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 24);
        card.setLayoutParams(cardParams);
        card.setBackgroundResource(R.drawable.bg_login_card);
        card.setElevation(4f);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setPadding(32, 32, 32, 32);

        int drawableId = R.drawable.ic_book_phone;
        if ("الهندسة".equals(book.department) || "الأعمال".equals(book.department)) {
            drawableId = R.drawable.ic_book_chart;
        }

        ImageView ivIcon = new ImageView(this);
        ivIcon.setLayoutParams(new LinearLayout.LayoutParams(105, 105));
        ivIcon.setBackgroundResource(R.drawable.bg_tag_light);
        ivIcon.setPadding(24, 24, 24, 24);
        ivIcon.setImageResource(drawableId);
        ivIcon.setColorFilter(Color.parseColor("#3730A3"));

        LinearLayout infoBox = new LinearLayout(this);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        infoParams.setMarginStart(28);
        infoBox.setLayoutParams(infoParams);
        infoBox.setOrientation(LinearLayout.VERTICAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(book.title + " (" + book.courseCode + ")");
        tvTitle.setTextColor(Color.parseColor("#0F172A"));
        tvTitle.setTextSize(14f);
        tvTitle.setTypeface(null, Typeface.BOLD);

        TextView tvDept = new TextView(this);
        tvDept.setText("كلية " + book.department + " • الحالة: " + book.condition);
        tvDept.setTextColor(Color.parseColor("#64748B"));
        tvDept.setTextSize(11f);
        tvDept.setPadding(0, 6, 0, 0);

        infoBox.addView(tvTitle);
        infoBox.addView(tvDept);

        TextView tvBadge = new TextView(this);
        tvBadge.setText("متاح");
        tvBadge.setTextColor(Color.parseColor("#15803D"));
        tvBadge.setTextSize(11f);
        tvBadge.setTypeface(null, Typeface.BOLD);
        tvBadge.setBackgroundResource(R.drawable.bg_tag_light);
        tvBadge.getBackground().setTint(Color.parseColor("#DCFCE7"));
        tvBadge.setPadding(26, 10, 26, 10);

        card.addView(ivIcon);
        card.addView(infoBox);
        card.addView(tvBadge);

        // ضغطة عادية: فتح تفاصيل الكتاب
        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookDetailsActivity.class);
            intent.putExtra("bookTitle", book.title);
            intent.putExtra("courseCode", book.courseCode);
            intent.putExtra("condition", book.condition);
            intent.putExtra("ownerName", book.ownerName);
            intent.putExtra("department", book.department);
            startActivity(intent);
        });

        // ضغطة مطولة: إدارة الكتاب (تم التبادل أو حذف)
        card.setOnLongClickListener(v -> {
            showManageBookDialog(book);
            return true;
        });

        llMyDisplayedBooks.addView(card);
    }

    private void showManageBookDialog(BookEntity book) {
        String[] actions = {
                "✅ تم التبادل (إزالة من العرض وزيادة التبادلات)",
                "🗑️ حذف الكتاب نهائياً"
        };

        new AlertDialog.Builder(this)
                .setTitle("إدارة كتاب: " + book.title)
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        db.bookDao().deleteBook(book);
                        db.requestDao().insertRequest(new RequestEntity(
                                book.title, book.courseCode, currentUser, "طالب جامعي", "مكتمل", "الآن"
                        ));
                        Toast.makeText(this, "مبارك! تم تسجيل الكتاب كـ (تم التبادل)", Toast.LENGTH_SHORT).show();
                        loadProfileData();
                    } else if (which == 1) {
                        new AlertDialog.Builder(this)
                                .setTitle("تأكيد الحذف")
                                .setMessage("هل تريد حذف \"" + book.title + "\" من قائمة كتبك؟")
                                .setPositiveButton("حذف", (d, w) -> {
                                    db.bookDao().deleteBook(book);
                                    Toast.makeText(this, "تم حذف الكتاب بنجاح", Toast.LENGTH_SHORT).show();
                                    loadProfileData();
                                })
                                .setNegativeButton("إلغاء", null)
                                .show();
                    }
                })
                .show();
    }
}