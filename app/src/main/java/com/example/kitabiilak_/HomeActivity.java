package com.example.kitabiilak_;

import android.content.Intent;
import com.google.firebase.analytics.FirebaseAnalytics;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.kitabiilak_.databinding.ActivityHomeBinding;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private BookAdapter bookAdapter;
    private List<BookEntity> allBooks;
    private String selectedDepartment = "الكل";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        updateWelcomeHeader();
        setupBooksData();

        binding.rvBooks.setLayoutManager(new LinearLayoutManager(this));
        bookAdapter = new BookAdapter(this, allBooks);
        binding.rvBooks.setAdapter(bookAdapter);

        binding.chipAll.setOnClickListener(v -> selectChip("الكل", binding.chipAll));
        binding.chipIT.setOnClickListener(v -> selectChip("تكنولوجيا المعلومات", binding.chipIT));
        binding.chipEng.setOnClickListener(v -> selectChip("الهندسة", binding.chipEng));
        binding.chipBusiness.setOnClickListener(v -> selectChip("الأعمال", binding.chipBusiness));

        binding.etSearchBooks.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterBooks();
                if (s.toString().trim().length() >= 3) {
                    FirebaseAnalytics.getInstance(HomeActivity.this).logEvent("search", null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnNotifications.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, NotificationsActivity.class)));

        binding.btnAddBook.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, AddBookActivity.class)));

        binding.navRequests.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, RequestsActivity.class)));

        binding.navChat.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ChatActivity.class)));

        binding.navProfile.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));

    }

    @Override
    protected void onResume() {
        super.onResume();
        updateWelcomeHeader();
        allBooks = AppDatabase.getInstance(this).bookDao().getAllBooks();
        filterBooks();
    }

    private void updateWelcomeHeader() {
        SharedPreferences prefs = getSharedPreferences("KitabiPrefs", MODE_PRIVATE);
        String studentName = prefs.getString("studentName", "أحمد النجار");
        binding.tvWelcomeUser.setText("مرحباً، " + studentName);
    }

    private void setupBooksData() {
        AppDatabase db = AppDatabase.getInstance(this);

        if (db.bookDao().getBooksCount() == 0) {
            db.bookDao().insertBook(new BookEntity(
                    "برمجة تطبيقات الهواتف الذكية", "DCSC 2320", "ممتازة",
                    "أحمد النجار", "تكنولوجيا المعلومات", "Flutter & Dart",
                    R.drawable.ic_book_phone, R.drawable.bg_btn_primary));

            db.bookDao().insertBook(new BookEntity(
                    "أساسيات شبكات الحاسوب", "DCNE 2210", "جيدة جداً",
                    "سارة محمود", "تكنولوجيا المعلومات", "Computer Networks",
                    R.drawable.ic_book_network, R.drawable.bg_btn_primary));

            db.bookDao().insertBook(new BookEntity(
                    "مبادئ إدارة الأعمال الحديثة", "DBUS 1301", "ممتازة",
                    "عمر خالد", "الأعمال", "Management",
                    R.drawable.ic_book_chart, R.drawable.bg_btn_primary));

            db.bookDao().insertBook(new BookEntity(
                    "التصميم الهندسي والرسم بالحاسوب", "DENG 1205", "جيدة",
                    "ليلى حسن", "الهندسة", "AutoCAD 2D/3D",
                    R.drawable.ic_book_chart, R.drawable.bg_btn_primary));
        }

        allBooks = db.bookDao().getAllBooks();
    }

    private void selectChip(String department, TextView selectedView) {
        selectedDepartment = department;

        resetChipStyle(binding.chipAll);
        resetChipStyle(binding.chipIT);
        resetChipStyle(binding.chipEng);
        resetChipStyle(binding.chipBusiness);

        selectedView.setBackgroundResource(R.drawable.bg_chip_selected);
        selectedView.setTextColor(0xFFFFFFFF);

        FirebaseAnalytics.getInstance(this).logEvent("search", null);

        filterBooks();
    }

    private void resetChipStyle(TextView chip) {
        chip.setBackgroundResource(R.drawable.bg_chip_unselected);
        chip.setTextColor(0xFF334155);
    }

    private void filterBooks() {
        String query = binding.etSearchBooks.getText().toString().trim().toLowerCase();
        List<BookEntity> filtered = new ArrayList<>();

        for (BookEntity book : allBooks) {
            boolean matchesDept = selectedDepartment.equals("الكل") || book.department.equals(selectedDepartment);
            boolean matchesQuery = book.title.toLowerCase().contains(query)
                    || book.courseCode.toLowerCase().contains(query)
                    || book.ownerName.toLowerCase().contains(query);

            if (matchesDept && matchesQuery) {
                filtered.add(book);
            }
        }
        bookAdapter.updateList(filtered);
    }
}