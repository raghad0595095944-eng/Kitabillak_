package com.example.kitabiilak_;

import android.app.AlertDialog;
import com.google.firebase.analytics.FirebaseAnalytics;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {

    private EditText etStudentId, etPassword;
    private AppCompatButton btnLogin;
    private TextView tvTogglePassword, tvForgotPassword, tvRegister, tvSupport, tvTerms;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etStudentId = findViewById(R.id.etStudentId);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvTogglePassword = findViewById(R.id.tvTogglePassword);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegister = findViewById(R.id.tvRegister);
        tvSupport = findViewById(R.id.tvSupport);
        tvTerms = findViewById(R.id.tvTerms);

        tvTogglePassword.setOnClickListener(v -> {
            if (isPasswordVisible) {
                etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                isPasswordVisible = false;
            } else {
                etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                isPasswordVisible = true;
            }
            etPassword.setSelection(etPassword.getText().length());
        });

        btnLogin.setOnClickListener(v -> validateAndLogin());

        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(this, "يرجى مراجعة بوابة الطالب الموحدة لاستعادة كلمة المرور", Toast.LENGTH_LONG).show()
        );

        tvRegister.setOnClickListener(v ->
                Toast.makeText(this, "أدخل رقمك الجامعي وكلمة المرور لتفعيل حسابك مباشرة", Toast.LENGTH_SHORT).show()
        );

        tvSupport.setOnClickListener(v ->
                Toast.makeText(this, "الدعم الفني لطلبة الكلية الجامعية", Toast.LENGTH_SHORT).show()
        );

        tvTerms.setOnClickListener(v ->
                Toast.makeText(this, "شروط التبادل الأكاديمي للكتب الدراسية", Toast.LENGTH_SHORT).show()
        );
    }

    private void validateAndLogin() {
        String studentId = etStudentId.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(studentId)) {
            etStudentId.setError("يرجى إدخال الرقم الجامعي");
            etStudentId.requestFocus();
            return;
        }

        if (studentId.length() < 9) {
            etStudentId.setError("الرقم الجامعي يجب أن يتكون من 9 أرقام على الأقل");
            etStudentId.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("يرجى إدخال كلمة المرور الجامعية");
            etPassword.requestFocus();
            return;
        }

        StudentDirectory.StudentInfo knownStudent = StudentDirectory.findById(studentId);
        if (knownStudent != null) {
            completeLogin(studentId, knownStudent.name, knownStudent.department);
        } else {
            // إذا كان رقماً جامعياً جديداً، نطلب اسمه وتخصصه لمرة واحدة فقط
            promptNewStudentInfo(studentId);
        }
    }

    private void promptNewStudentInfo(String studentId) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 10);

        EditText etFullName = new EditText(this);
        etFullName.setHint("الاسم الكامل (مثال: نور الدين صالح)");
        layout.addView(etFullName);

        Spinner spDept = new Spinner(this);
        String[] depts = {"تكنولوجيا المعلومات", "الهندسة", "الأعمال"};
        spDept.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, depts));
        layout.addView(spDept);

        new AlertDialog.Builder(this)
                .setTitle("إكمال بيانات الطالب لأول مرة")
                .setMessage("الرقم الجامعي (" + studentId + ") جديد، أدخل اسمك وتخصصك ليظهر في حسابك:")
                .setView(layout)
                .setCancelable(false)
                .setPositiveButton("حفظ ودخول", (dialog, which) -> {
                    String enteredName = etFullName.getText().toString().trim();
                    if (enteredName.isEmpty()) enteredName = "طالب جامعي";
                    String selectedDept = spDept.getSelectedItem().toString();
                    completeLogin(studentId, enteredName, selectedDept);
                })
                .show();
    }

    private void completeLogin(String studentId, String studentName, String department) {
        SharedPreferences prefs = getSharedPreferences("KitabiPrefs", MODE_PRIVATE);
        prefs.edit()
                .putBoolean("isLoggedIn", true)
                .putString("studentId", studentId)
                .putString("studentName", studentName)
                .putString("studentDept", department)
                .apply();
        FirebaseAnalytics.getInstance(this).logEvent("login", null);

        Toast.makeText(this, "أهلاً بك، " + studentName, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}