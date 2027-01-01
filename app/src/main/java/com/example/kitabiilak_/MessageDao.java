package com.example.kitabiilak_;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MessageDao {
    @Insert
    void insertMessage(MessageEntity message);

    @Query("SELECT * FROM messages WHERE peerName = :peer ORDER BY id ASC")
    List<MessageEntity> getMessagesWithPeer(String peer);

    @Query("SELECT * FROM messages ORDER BY id DESC")
    List<MessageEntity> getAllMessages();
}