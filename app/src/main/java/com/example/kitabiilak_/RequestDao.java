package com.example.kitabiilak_;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface RequestDao {

    @Insert
    void insertRequest(RequestEntity request);

    @Query("SELECT * FROM requests ORDER BY id DESC")
    List<RequestEntity> getAllRequests();

    @Query("SELECT * FROM requests WHERE ownerName = :userName ORDER BY id DESC")
    List<RequestEntity> getIncomingRequests(String userName);

    @Query("SELECT * FROM requests WHERE requesterName = :userName ORDER BY id DESC")
    List<RequestEntity> getSentRequests(String userName);

    @Query("UPDATE requests SET status = :newStatus WHERE id = :requestId")
    void updateStatus(int requestId, String newStatus);

    @Query("SELECT COUNT(*) FROM requests WHERE bookTitle = :bookTitle AND status = 'قيد الانتظار'")
    int hasPendingRequest(String bookTitle);
}