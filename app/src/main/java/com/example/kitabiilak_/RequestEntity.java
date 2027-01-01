package com.example.kitabiilak_;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "requests")
public class RequestEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String bookTitle;
    public String courseCode;
    public String ownerName;
    public String requesterName;
    public String status;
    public String date;

    public RequestEntity(String bookTitle, String courseCode, String ownerName,
                         String requesterName, String status, String date) {
        this.bookTitle = bookTitle;
        this.courseCode = courseCode;
        this.ownerName = ownerName;
        this.requesterName = requesterName;
        this.status = status;
        this.date = date;
    }
}