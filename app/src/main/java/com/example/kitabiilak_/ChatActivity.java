package com.example.kitabiilak_;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity {

    private AppDatabase db;
    private ChatAdapter adapter;
    private List<MessageEntity> messageList = new ArrayList<>();
    private String peerName = "سارة قاسم";
    private String bookTitle = "برمجة تطبيقات الهواتف الذكية";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        if (getIntent() != null) {
            String passedUser = getIntent().getStringExtra("partnerName");
            String passedBook = getIntent().getStringExtra("bookTitle");
            if (passedUser != null) peerName = passedUser;
            if (passedBook != null) bookTitle = passedBook;
        }

        TextView btnBackFromChat = findViewById(R.id.btnBackFromChat);
        TextView tvChatUserName = findViewById(R.id.tvChatUserName);
        TextView tvChatAvatarInitials = findViewById(R.id.tvChatAvatarInitials);
        TextView tvChatBookTitle = findViewById(R.id.tvChatBookTitle);
        RecyclerView rvChatMessages = findViewById(R.id.rvChatMessages);
        EditText etMessageInput = findViewById(R.id.etMessageInput);
        ImageView btnSendMessage = findViewById(R.id.btnSendMessage);

        tvChatUserName.setText(peerName);
        tvChatBookTitle.setText("تبادل: " + bookTitle);
        tvChatAvatarInitials.setText(buildInitials(peerName));

        db = AppDatabase.getInstance(this);
        seedInitialMessagesIfEmpty();
        loadMessagesForPeer();

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvChatMessages.setLayoutManager(layoutManager);
        adapter = new ChatAdapter(messageList);
        rvChatMessages.setAdapter(adapter);

        btnBackFromChat.setOnClickListener(v -> finish());

        btnSendMessage.setOnClickListener(v -> {
            String msgText = etMessageInput.getText().toString().trim();
            if (TextUtils.isEmpty(msgText)) return;

            String timeNow = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
            MessageEntity newMsg = new MessageEntity(peerName, bookTitle, msgText, true, timeNow);
            db.messageDao().insertMessage(newMsg);

            messageList.add(newMsg);
            adapter.notifyItemInserted(messageList.size() - 1);
            rvChatMessages.scrollToPosition(messageList.size() - 1);
            etMessageInput.setText("");
        });
    }

    private void seedInitialMessagesIfEmpty() {
        if (db.messageDao().getAllMessages().isEmpty()) {
            db.messageDao().insertMessage(new MessageEntity(
                    peerName, bookTitle,
                    "مرحباً، الكتاب متوفر وحالته ممتازة، متى يناسبك نتقابل؟",
                    false, "10:15 ص"
            ));
            db.messageDao().insertMessage(new MessageEntity(
                    peerName, bookTitle,
                    "أهلاً سارة، يناسبني بكرة الساعة 12:00 عند مكتبة الكلية.",
                    true, "10:17 ص"
            ));
            db.messageDao().insertMessage(new MessageEntity(
                    peerName, bookTitle,
                    "تمام ممتاز، بشوفك هناك إن شاء الله",
                    false, "10:18 ص"
            ));
        }
    }

    private void loadMessagesForPeer() {
        messageList.clear();
        for (MessageEntity m : db.messageDao().getAllMessages()) {
            if (peerName.equals(m.peerName)) {
                messageList.add(m);
            }
        }
    }

    private String buildInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return parts[0].charAt(0) + "." + parts[1].charAt(0);
        }
        return name.substring(0, Math.min(2, name.length()));
    }
}