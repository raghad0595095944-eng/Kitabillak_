package com.example.kitabiilak_;

import android.app.AlertDialog;
import com.google.firebase.analytics.FirebaseAnalytics;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kitabiilak_.databinding.AddBookBinding;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class AddBookActivity extends AppCompatActivity {

    private AddBookBinding binding;
    private String savedImagePath = "";

    private final ActivityResultLauncher<String> pickGalleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    savedImagePath = copyUriToInternalStorage(uri);
                    if (!savedImagePath.isEmpty()) {
                        showSelectedPreview(Uri.fromFile(new File(savedImagePath)));
                    }
                }
            });

    private final ActivityResultLauncher<Void> takePhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    savedImagePath = saveBitmapToInternalStorage(bitmap);
                    if (!savedImagePath.isEmpty()) {
                        showSelectedPreview(Uri.fromFile(new File(savedImagePath)));
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = AddBookBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String[] departments = {
                "تكنولوجيا المعلومات",
                "الهندسة",
                "الأعمال",
                "المهن الصحية",
                "العلوم التربوية",
                "الإنسانيات والإعلام"
        };
        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, departments);
        binding.spDepartment.setAdapter(deptAdapter);

        String[] conditions = {"ممتازة", "شبه جديد", "جيدة جداً", "جيدة"};
        ArrayAdapter<String> condAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, conditions);
        binding.spCondition.setAdapter(condAdapter);

        binding.btnSelectBookImage.setOnClickListener(v -> openImageSourceDialog());

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnSaveBook.setOnClickListener(v -> {
            String title = binding.etBookTitle.getText().toString().trim();
            String code = binding.etCourseCode.getText().toString().trim();
            String dept = binding.spDepartment.getSelectedItem().toString();
            String condition = binding.spCondition.getSelectedItem().toString();
            String subtitle = binding.etCoverSubtitle.getText().toString().trim();

            if (title.isEmpty() || code.isEmpty()) {
                Toast.makeText(this, "يرجى إدخال اسم الكتاب ورمز المساق", Toast.LENGTH_SHORT).show();
                return;
            }

            if (subtitle.isEmpty()) {
                subtitle = "UCAS Book";
            }

            SharedPreferences prefs = getSharedPreferences("KitabiPrefs", MODE_PRIVATE);
            String currentStudentName = prefs.getString("studentName", "أحمد النجار");

            int coverIcon = R.drawable.ic_book_phone;
            if ("الهندسة".equals(dept) || "الأعمال".equals(dept)) {
                coverIcon = R.drawable.ic_book_chart;
            }

            BookEntity newBook = new BookEntity(
                    title,
                    code,
                    condition,
                    currentStudentName,
                    dept,
                    subtitle,
                    coverIcon,
                    R.drawable.bg_btn_primary
            );
            newBook.imageUri = savedImagePath;

            AppDatabase db = AppDatabase.getInstance(this);
            db.bookDao().insertBook(newBook);

            FirebaseAnalytics.getInstance(AddBookActivity.this).logEvent("add_book", null);

            Intent intent = new Intent(this, PublishSuccessActivity.class);
            intent.putExtra("PUBLISHED_BOOK_TITLE", title);
            startActivity(intent);
            finish();
        });
    }

    private void openImageSourceDialog() {
        String[] options = {"🖼️ اختيار صورة من المعرض", "📷 التقاط صورة بالكاميرا"};
        new AlertDialog.Builder(this)
                .setTitle("صورة غلاف الكتاب")
                .setItems(options, (dialog, which) -> {
                    try {
                        if (which == 0) {
                            pickGalleryLauncher.launch("image/*");
                        } else {
                            takePhotoLauncher.launch(null);
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "تعذر فتح الكاميرا أو المعرض: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showSelectedPreview(Uri uri) {
        binding.llImagePlaceholder.setVisibility(View.GONE);
        binding.ivBookPreview.setVisibility(View.VISIBLE);
        binding.ivBookPreview.setImageURI(null);
        binding.ivBookPreview.setImageURI(uri);
        Toast.makeText(this, "تم إرفاق صورة الغلاف بنجاح!", Toast.LENGTH_SHORT).show();
    }

    private String copyUriToInternalStorage(Uri uri) {
        try {
            File file = new File(getFilesDir(), "book_" + System.currentTimeMillis() + ".jpg");
            InputStream in = getContentResolver().openInputStream(uri);
            FileOutputStream out = new FileOutputStream(file);
            byte[] buf = new byte[4096];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            in.close();
            out.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            return "";
        }
    }

    private String saveBitmapToInternalStorage(Bitmap bitmap) {
        try {
            File file = new File(getFilesDir(), "book_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
            out.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            return "";
        }
    }
}