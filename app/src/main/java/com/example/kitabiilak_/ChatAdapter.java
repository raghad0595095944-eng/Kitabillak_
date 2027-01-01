package com.example.kitabiilak_;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.MessageViewHolder> {

    private final List<MessageEntity> messages;

    public ChatAdapter(List<MessageEntity> messages) {
        this.messages = messages;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        MessageEntity msg = messages.get(position);

        if (msg.isSentByMe) {
            holder.llOutgoingBubble.setVisibility(View.VISIBLE);
            holder.llIncomingBubble.setVisibility(View.GONE);
            holder.tvOutgoingText.setText(msg.text);
            holder.tvOutgoingTime.setText(msg.time + "  ✓");
        } else {
            holder.llIncomingBubble.setVisibility(View.VISIBLE);
            holder.llOutgoingBubble.setVisibility(View.GONE);
            holder.tvIncomingText.setText(msg.text);
            holder.tvIncomingTime.setText(msg.time);
        }
    }

    @Override
    public int getItemCount() {
        return messages != null ? messages.size() : 0;
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        LinearLayout llIncomingBubble, llOutgoingBubble;
        TextView tvIncomingText, tvIncomingTime, tvOutgoingText, tvOutgoingTime;

        MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            llIncomingBubble = itemView.findViewById(R.id.llIncomingBubble);
            llOutgoingBubble = itemView.findViewById(R.id.llOutgoingBubble);
            tvIncomingText = itemView.findViewById(R.id.tvIncomingText);
            tvIncomingTime = itemView.findViewById(R.id.tvIncomingTime);
            tvOutgoingText = itemView.findViewById(R.id.tvOutgoingText);
            tvOutgoingTime = itemView.findViewById(R.id.tvOutgoingTime);
        }
    }
}