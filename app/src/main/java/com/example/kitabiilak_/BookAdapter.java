package com.example.kitabiilak_;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kitabiilak_.databinding.ItemBookBinding;

import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private Context context;
    private List<BookEntity> bookList;

    public BookAdapter(Context context, List<BookEntity> bookList) {
        this.context = context;
        this.bookList = bookList;
    }

    public void updateList(List<BookEntity> newList) {
        this.bookList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBookBinding binding = ItemBookBinding.inflate(LayoutInflater.from(context), parent, false);
        return new BookViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        BookEntity book = bookList.get(position);

        holder.binding.tvBookTitle.setText(book.title);
        holder.binding.tvCourseCode.setText(book.courseCode);
        holder.binding.tvCondition.setText(book.condition);
        holder.binding.tvOwnerName.setText("بواسطة: " + book.ownerName);
        holder.binding.tvCoverSubtitle.setText(book.coverSubtitle);
        holder.binding.ivCoverIcon.setImageResource(book.coverIconRes);
        holder.binding.llBookCover.setBackgroundResource(book.coverBgRes);

        // فتح شاشة تفاصيل الكتاب عند الضغط على الكرت أو على زر "طلب"
        Runnable openDetails = () -> {
            Intent intent = new Intent(context, BookDetailsActivity.class);
            intent.putExtra("BOOK_TITLE", book.title);
            intent.putExtra("BOOK_CODE", book.courseCode);
            intent.putExtra("BOOK_CONDITION", book.condition);
            intent.putExtra("BOOK_OWNER", book.ownerName);
            intent.putExtra("BOOK_DEPT", book.department);
            intent.putExtra("BOOK_SUBTITLE", book.coverSubtitle);
            intent.putExtra("BOOK_ICON", book.coverIconRes);
            intent.putExtra("BOOK_BG", book.coverBgRes);
            context.startActivity(intent);
        };

        holder.itemView.setOnClickListener(v -> openDetails.run());
        holder.binding.btnRequestBook.setOnClickListener(v -> openDetails.run());
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        ItemBookBinding binding;

        public BookViewHolder(@NonNull ItemBookBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}