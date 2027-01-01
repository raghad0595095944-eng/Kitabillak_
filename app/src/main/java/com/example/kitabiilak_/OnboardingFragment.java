package com.example.kitabiilak_;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class OnboardingFragment extends Fragment {

    private static final String ARG_POS = "pos";

    public static OnboardingFragment newInstance(int position) {
        OnboardingFragment fragment = new OnboardingFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_POS, position);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_onboarding, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        int pos = getArguments() != null ? getArguments().getInt(ARG_POS, 0) : 0;

        ImageView img = view.findViewById(R.id.imgIllustration);
        TextView tvBadge = view.findViewById(R.id.tvBadge);
        TextView tvTitle = view.findViewById(R.id.tvTitle);
        TextView tvDesc = view.findViewById(R.id.tvDesc);
        TextView tvCardTitle = view.findViewById(R.id.tvCardTitle);
        TextView tvCardSub = view.findViewById(R.id.tvCardSub);

        if (pos == 0) {
            img.setImageResource(R.drawable.onboard_1);
            tvBadge.setText("مبادرة طلابية غير ربحية");
            tvTitle.setText("كتبك الجامعية صارت أسهل");
            tvDesc.setText("بدّل كتبك التي أنهيتها مع زملائك في الكلية الجامعية مجاناً وبدون أي تكلفة.");
            tvCardTitle.setText("+1,400 طالب مسجّل");
            tvCardSub.setText("جاهزون لتبادل المراجع هذا الفصل");
        } else if (pos == 1) {
            img.setImageResource(R.drawable.onboard_2);
            tvBadge.setText("بحث ذكي وتنسيق سريع");
            tvTitle.setText("ابحث وتواصل مباشرة");
            tvDesc.setText("تصفّح الكتب حسب كليتك ومساقك الأكاديمي، ونسّق موعد ومكان الاستلام داخل الحرم الجامعي بكل سهولة وثقة.");
            tvCardTitle.setText("بحث مخصص للكلية والمساق");
            tvCardSub.setText("تسليم يدوي آمن بين الطلاب داخل الكلية");
        } else {
            img.setImageResource(R.drawable.onboard_3);
            tvBadge.setText("مجتمع أكاديمي آمن");
            tvTitle.setText("مجتمع طلابي موثّق");
            tvDesc.setText("جميع الحسابات موثّقة بالرقم الجامعي لطلبة الكلية الجامعية لضمان تجربة تبادل آمنة.");
            tvCardTitle.setText("بوابة الدخول الموحد");
            tvCardSub.setText("تسجيل الدخول الموحد بالرقم الجامعي");
        }
    }
}