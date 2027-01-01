package com.example.kitabiilak_;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "messages")
public class MessageEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String peerName;      // اسم الطالب الآخر
    public String bookTitle;     // الكتاب موضوع المحادثة
    public String text;          // نص الرسالة
    public boolean isSentByMe;   // true إذا أرسلها المستخدم الحالي
    public String time;

    public MessageEntity(String peerName, String bookTitle, String text,
                         boolean isSentByMe, String time) {
        this.peerName = peerName;
        this.bookTitle = bookTitle;
        this.text = text;
        this.isSentByMe = isSentByMe;
        this.time = time;
    }
}