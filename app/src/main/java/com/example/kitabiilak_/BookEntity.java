package com.example.kitabiilak_;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "books")
public class BookEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String courseCode;
    public String condition;
    public String ownerName;
    public String department;
    public String coverSubtitle;
    public int coverIconRes;
    public int coverBgRes;
    public String imageUri;

    public BookEntity(String title, String courseCode, String condition, String ownerName,
                      String department, String coverSubtitle, int coverIconRes, int coverBgRes) {
        this.title = title;
        this.courseCode = courseCode;
        this.condition = condition;
        this.ownerName = ownerName;
        this.department = department;
        this.coverSubtitle = coverSubtitle;
        this.coverIconRes = coverIconRes;
        this.coverBgRes = coverBgRes;
    }
}