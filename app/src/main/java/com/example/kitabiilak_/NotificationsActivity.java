package com.example.kitabiilak_;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NotificationsActivity extends AppCompatActivity {

    static class NotificationItem {
        String type; // "الطلبات", "الرسائل", "التذكيرات"
        String title;
        String meta;
        String body;
        String courseCode;
        int iconRes;
        String tintHex;
        boolean isUnread;

        NotificationItem(String type, String title, String meta, String body, String courseCode, int iconRes, String tintHex, boolean isUnread) {
            this.type = type;
            this.title = title;
            this.meta = meta;
            this.body = body;
            this.courseCode = courseCode;
            this.iconRes = iconRes;
            this.tintHex = tintHex;
            this.isUnread = isUnread;
        }
    }

    private final List<NotificationItem> allNotifications = new ArrayList<>();
    private final List<NotificationItem> filteredNotifications = new ArrayList<>();
    private NotificationAdapter adapter;
    private TextView tvNewNotifCount;
    private TextView chipAll, chipRequests, chipMessages, chipReminders;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        TextView btnBack = findViewById(R.id.btnBackFromNotif);
        TextView btnMarkAllRead = findViewById(R.id.btnMarkAllRead);
        tvNewNotifCount = findViewById(R.id.tvNewNotifCount);
        chipAll = findViewById(R.id.chipNotifAll);
        chipRequests = findViewById(R.id.chipNotifRequests);
        chipMessages = findViewById(R.id.chipNotifMessages);
        chipReminders = findViewById(R.id.chipNotifReminders);
        RecyclerView rvNotifications = findViewById(R.id.rvNotifications);

        LinearLayout navHome = findViewById(R.id.navHomeFromNotif);
        LinearLayout navRequests = findViewById(R.id.navRequestsFromNotif);
        LinearLayout navChat = findViewById(R.id.navChatFromNotif);

        seedNotifications();
        filteredNotifications.addAll(allNotifications);

        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationAdapter(filteredNotifications);
        rvNotifications.setAdapter(adapter);
        updateUnreadCounter();

        btnBack.setOnClickListener(v -> finish());

        btnMarkAllRead.setOnClickListener(v -> {
            for (NotificationItem item : allNotifications) {
                item.isUnread = false;
            }
            adapter.notifyDataSetChanged();
            updateUnreadCounter();
            Toast.makeText(this, "تم تحديد جميع الإشعارات كمقروءة", Toast.LENGTH_SHORT).show();
        });

        chipAll.setOnClickListener(v -> filterBy("الكل", chipAll));
        chipRequests.setOnClickListener(v -> filterBy("الطلبات", chipRequests));
        chipMessages.setOnClickListener(v -> filterBy("الرسائل", chipMessages));
        chipReminders.setOnClickListener(v -> filterBy("التذكيرات", chipReminders));

        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        });

        navRequests.setOnClickListener(v -> {
            startActivity(new Intent(this, RequestsActivity.class));
            finish();
        });

        navChat.setOnClickListener(v -> {
            startActivity(new Intent(this, ChatActivity.class));
            finish();
        });
    }

    private void seedNotifications() {
        allNotifications.add(new NotificationItem(
                "الطلبات",
                "تمت الموافقة على طلبك!",
                "منذ 5 دقائق  •  كلية تكنولوجيا المعلومات",
                "وافق أحمد النجار على طلب كتاب برمجة تطبيقات الهواتف الذكية",
                "DCSC 2320",
                R.drawable.ic_book_phone,
                "#3730A3",
                true
        ));
        allNotifications.add(new NotificationItem(
                "الرسائل",
                "رسالة جديدة من سارة قاسم",
                "منذ 30 دقيقة  •  قسم هندسة الحاسوب",
                "\"مرحباً، يناسبني التسليم غداً الساعة 12:00 في الساحة المركزية أمام مبنى الهندسة.\"",
                "",
                R.drawable.ic_nav_chat,
                "#0284C7",
                true
        ));
        allNotifications.add(new NotificationItem(
                "التذكيرات",
                "تذكير بموعد التبادل",
                "أمس",
                "غداً الساعة 12:30 موعد تبادل كتاب التفاضل والتكامل 1 في الكلية",
                "MATH 1301",
                R.drawable.ic_bell,
                "#D97706",
                false
        ));
        allNotifications.add(new NotificationItem(
                "الطلبات",
                "تمت عملية التبادل بنجاح",
                "منذ يومين",
                "تم توثيق تسليم كتاب مبادئ إدارة الأعمال والتسويق إلى زميلك بالكلية بنجاح.",
                "",
                R.drawable.ic_badge,
                "#10B981",
                false
        ));
    }

    private void filterBy(String category, TextView selectedChip) {
        TextView[] chips = {chipAll, chipRequests, chipMessages, chipReminders};
        for (TextView c : chips) {
            c.setBackgroundResource(R.drawable.bg_chip_unselected);
            c.setTextColor(Color.parseColor("#64748B"));
        }
        selectedChip.setBackgroundResource(R.drawable.bg_chip_selected);
        selectedChip.setTextColor(Color.WHITE);

        filteredNotifications.clear();
        for (NotificationItem item : allNotifications) {
            if ("الكل".equals(category) || category.equals(item.type)) {
                filteredNotifications.add(item);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void updateUnreadCounter() {
        int count = 0;
        for (NotificationItem item : allNotifications) {
            if (item.isUnread) count++;
        }
        tvNewNotifCount.setText(count + " جديد");
        tvNewNotifCount.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
    }

    class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotifViewHolder> {

        private final List<NotificationItem> list;

        NotificationAdapter(List<NotificationItem> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public NotifViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
            return new NotifViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull NotifViewHolder holder, int position) {
            NotificationItem item = list.get(position);
            holder.tvTitle.setText(item.title);
            holder.tvMeta.setText(item.meta);
            holder.tvBody.setText(item.body);
            holder.ivIcon.setImageResource(item.iconRes);
            holder.ivIcon.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(item.tintHex)));

            if (item.courseCode.isEmpty()) {
                holder.tvCourseCode.setVisibility(View.GONE);
            } else {
                holder.tvCourseCode.setVisibility(View.VISIBLE);
                holder.tvCourseCode.setText(item.courseCode);
            }

            holder.viewUnreadDot.setVisibility(item.isUnread ? View.VISIBLE : View.GONE);

            holder.itemView.setOnClickListener(v -> {
                item.isUnread = false;
                notifyItemChanged(holder.getAdapterPosition());
                updateUnreadCounter();
                if ("الرسائل".equals(item.type)) {
                    startActivity(new Intent(NotificationsActivity.this, ChatActivity.class));
                } else if ("الطلبات".equals(item.type)) {
                    startActivity(new Intent(NotificationsActivity.this, RequestsActivity.class));
                }
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class NotifViewHolder extends RecyclerView.ViewHolder {
            ImageView ivIcon;
            TextView tvTitle, tvMeta, tvBody, tvCourseCode;
            View viewUnreadDot;

            NotifViewHolder(@NonNull View itemView) {
                super(itemView);
                ivIcon = itemView.findViewById(R.id.ivNotifIcon);
                tvTitle = itemView.findViewById(R.id.tvNotifTitle);
                tvMeta = itemView.findViewById(R.id.tvNotifMeta);
                tvBody = itemView.findViewById(R.id.tvNotifBody);
                tvCourseCode = itemView.findViewById(R.id.tvNotifCourseCode);
                viewUnreadDot = itemView.findViewById(R.id.viewUnreadDot);
            }
        }
    }
}