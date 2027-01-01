package com.example.kitabiilak_;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RequestsActivity extends AppCompatActivity {

    private AppDatabase db;
    private RequestAdapter adapter;
    private boolean showingIncoming = true;
    private String currentUser;

    private TextView tabIncomingRequests;
    private TextView tabSentRequests;
    private TextView tvEmptyRequests;
    private RecyclerView rvRequests;
    private LinearLayout navHomeFromReq, navChatFromReq, navProfileFromReq;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.requests);

        SharedPreferences prefs = getSharedPreferences("KitabiPrefs", MODE_PRIVATE);
        currentUser = prefs.getString("studentName", "أحمد النجار");

        tabIncomingRequests = findViewById(R.id.tabIncomingRequests);
        tabSentRequests = findViewById(R.id.tabSentRequests);
        tvEmptyRequests = findViewById(R.id.tvEmptyRequests);
        rvRequests = findViewById(R.id.rvRequests);
        navHomeFromReq = findViewById(R.id.navHomeFromReq);
        navChatFromReq = findViewById(R.id.navChatFromReq);
        navProfileFromReq = findViewById(R.id.navProfileFromReq);

        db = AppDatabase.getInstance(this);
        seedInitialRequestsIfEmpty();

        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestAdapter(this, new ArrayList<>(), true);
        rvRequests.setAdapter(adapter);

        loadRequests();

        tabIncomingRequests.setOnClickListener(v -> {
            showingIncoming = true;
            updateTabsUI();
            loadRequests();
        });

        tabSentRequests.setOnClickListener(v -> {
            showingIncoming = false;
            updateTabsUI();
            loadRequests();
        });

        navHomeFromReq.setOnClickListener(v -> {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        });

        if (navChatFromReq != null) {
            navChatFromReq.setOnClickListener(v -> {
                startActivity(new Intent(this, ChatActivity.class));
            });
        }

        if (navProfileFromReq != null) {
            navProfileFromReq.setOnClickListener(v -> {
                startActivity(new Intent(this, ProfileActivity.class));
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRequests();
    }

    private void seedInitialRequestsIfEmpty() {
        if (db.requestDao().getAllRequests().isEmpty()) {
            db.requestDao().insertRequest(new RequestEntity(
                    "برمجة تطبيقات الهواتف الذكية", "DCSC 2320", currentUser, "سارة قاسم", "قيد الانتظار", "اليوم"
            ));
            db.requestDao().insertRequest(new RequestEntity(
                    "مبادئ قواعد البيانات (SQL)", "DCSC 2310", currentUser, "محمود خليل", "مقبول", "أمس"
            ));
        }
    }

    private void updateTabsUI() {
        if (showingIncoming) {
            tabIncomingRequests.setBackgroundColor(Color.parseColor("#3730A3"));
            tabIncomingRequests.setTextColor(Color.WHITE);
            tabSentRequests.setBackgroundColor(Color.TRANSPARENT);
            tabSentRequests.setTextColor(Color.parseColor("#64748B"));
        } else {
            tabSentRequests.setBackgroundColor(Color.parseColor("#3730A3"));
            tabSentRequests.setTextColor(Color.WHITE);
            tabIncomingRequests.setBackgroundColor(Color.TRANSPARENT);
            tabIncomingRequests.setTextColor(Color.parseColor("#64748B"));
        }
    }

    private void loadRequests() {
        List<RequestEntity> incomingList = db.requestDao().getIncomingRequests(currentUser);
        List<RequestEntity> sentList = db.requestDao().getSentRequests(currentUser);

        tabIncomingRequests.setText("طلبات واردة (" + incomingList.size() + ")");
        tabSentRequests.setText("طلبات أرسلتها (" + sentList.size() + ")");

        List<RequestEntity> activeList = showingIncoming ? incomingList : sentList;
        tvEmptyRequests.setVisibility(activeList.isEmpty() ? View.VISIBLE : View.GONE);

        adapter = new RequestAdapter(this, activeList, showingIncoming);
        rvRequests.setAdapter(adapter);
    }
}