package com.example.kitabiilak_;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BookDao {
    @Insert
    void insertBook(BookEntity book);

    @Update
    void updateBook(BookEntity book);

    @Delete
    void deleteBook(BookEntity book);

    @Query("SELECT * FROM books ORDER BY id DESC")
    List<BookEntity> getAllBooks();

    @Query("SELECT * FROM books WHERE ownerName = :owner ORDER BY id DESC")
    List<BookEntity> getBooksByOwner(String owner);

    @Query("SELECT COUNT(*) FROM books")
    int getBooksCount();
}