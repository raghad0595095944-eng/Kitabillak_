package com.example.kitabiilak_;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {

    private final Context context;
    private List<RequestEntity> requestList;
    private final boolean isIncoming;

    public RequestAdapter(Context context, List<RequestEntity> requestList, boolean isIncoming) {
        this.context = context;
        this.requestList = requestList;
        this.isIncoming = isIncoming;
    }

    public void updateData(List<RequestEntity> newList) {
        this.requestList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        RequestEntity req = requestList.get(position);
        AppDatabase db = AppDatabase.getInstance(context);

        holder.tvReqBookTitle.setText(req.bookTitle);

        if (isIncoming) {
            holder.tvReqParties.setText("من: " + req.requesterName + "  •  المساق: " + req.courseCode);
        } else {
            holder.tvReqParties.setText("إلى: " + req.ownerName + "  •  المساق: " + req.courseCode);
        }

        holder.tvReqStatus.setText(req.status);

        if ("قيد الانتظار".equals(req.status)) {
            holder.tvReqStatus.setBackgroundColor(Color.parseColor("#FEF9C3"));
            holder.tvReqStatus.setTextColor(Color.parseColor("#B45309"));
            holder.llPendingActions.setVisibility(isIncoming ? View.VISIBLE : View.GONE);
            holder.llAcceptedActions.setVisibility(View.GONE);
        } else if ("مقبول".equals(req.status)) {
            holder.tvReqStatus.setBackgroundColor(Color.parseColor("#DCFCE7"));
            holder.tvReqStatus.setTextColor(Color.parseColor("#15803D"));
            holder.llPendingActions.setVisibility(View.GONE);
            holder.llAcceptedActions.setVisibility(View.VISIBLE);
        } else {
            holder.tvReqStatus.setBackgroundColor(Color.parseColor("#F1F5F9"));
            holder.tvReqStatus.setTextColor(Color.parseColor("#64748B"));
            holder.llPendingActions.setVisibility(View.GONE);
            holder.llAcceptedActions.setVisibility(View.GONE);
        }

        holder.btnAcceptRequest.setOnClickListener(v -> {
            req.status = "مقبول";
            db.requestDao().updateStatus(req.id, "مقبول");
            notifyItemChanged(holder.getAdapterPosition());
            Toast.makeText(context, "تم قبول طلب التبادل!", Toast.LENGTH_SHORT).show();
        });

        holder.btnRejectRequest.setOnClickListener(v -> {
            req.status = "مرفوض";
            db.requestDao().updateStatus(req.id, "مرفوض");
            notifyItemChanged(holder.getAdapterPosition());
            Toast.makeText(context, "تم رفض الطلب", Toast.LENGTH_SHORT).show();
        });

        holder.btnConfirmReceipt.setOnClickListener(v -> {
            req.status = "مكتمل";
            db.requestDao().updateStatus(req.id, "مكتمل");
            notifyItemChanged(holder.getAdapterPosition());

            String peerName = isIncoming ? req.requesterName : req.ownerName;
            Intent rateIntent = new Intent(context, RateExchangeActivity.class);
            rateIntent.putExtra("PEER_NAME", peerName);
            rateIntent.putExtra("PEER_DEPT", "طالب في الكلية الجامعية - UCAS");
            context.startActivity(rateIntent);
        });

        holder.btnChatFromReq.setOnClickListener(v -> {
            String targetUser = isIncoming ? req.requesterName : req.ownerName;

            db.messageDao().insertMessage(new MessageEntity(
                    targetUser,
                    req.bookTitle,
                    "مرحباً، بخصوص تسليم كتاب: " + req.bookTitle,
                    true,
                    "الآن"
            ));

            Intent intent = new Intent(context, ChatActivity.class);
            intent.putExtra("partnerName", targetUser);
            intent.putExtra("bookTitle", req.bookTitle);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return requestList != null ? requestList.size() : 0;
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvReqBookTitle, tvReqParties, tvReqStatus;
        LinearLayout llPendingActions, llAcceptedActions;
        Button btnAcceptRequest, btnRejectRequest, btnConfirmReceipt, btnChatFromReq;

        RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvReqBookTitle = itemView.findViewById(R.id.tvReqBookTitle);
            tvReqParties = itemView.findViewById(R.id.tvReqParties);
            tvReqStatus = itemView.findViewById(R.id.tvReqStatus);
            llPendingActions = itemView.findViewById(R.id.llPendingActions);
            llAcceptedActions = itemView.findViewById(R.id.llAcceptedActions);
            btnAcceptRequest = itemView.findViewById(R.id.btnAcceptRequest);
            btnRejectRequest = itemView.findViewById(R.id.btnRejectRequest);
            btnConfirmReceipt = itemView.findViewById(R.id.btnConfirmReceipt);
            btnChatFromReq = itemView.findViewById(R.id.btnChatFromReq);
        }
    }
}