package com.example.stockget.view;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StrikethroughSpan;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.stockget.model.StockItem;

public class StockCardView extends FrameLayout {

    private static final int[] CARD_COLORS = {
            0xFF7ED6C8,  // мятный
            0xFF6DB8F0,  // голубой
            0xFF9B7EDE,  // фиолетовый
            0xFF7EC8A0,  // зелёный
    };
    private static int colorIndex = 0;

    private TextView  tvTitle;
    private TextView  tvDescription;
    private TextView  tvSalePrice;
    private TextView  tvOldPrice;
    private TextView  tvDiscount;
    private ImageView ivImage;

    public StockCardView(Context context) {
        this(context, null);
    }

    public StockCardView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public StockCardView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        int cardColor = CARD_COLORS[colorIndex % CARD_COLORS.length];
        colorIndex++;
        init(context, cardColor);
    }

    private void init(Context context, int cardColor) {
        int dp4  = dp(4);
        int dp6  = dp(6);
        int dp8  = dp(8);
        int dp12 = dp(12);

        setMinimumWidth(dp(160));
        setMinimumHeight(dp(200));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardColor);
        bg.setCornerRadius(dp(18));
        setBackground(bg);
        setElevation(dp(6));
        setPadding(dp12, dp12, dp12, dp12);

        // ── Колонка текста слева ───────────────────────────────────────────
        LinearLayout col = new LinearLayout(context);
        col.setOrientation(LinearLayout.VERTICAL);

        tvTitle = new TextView(context);
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setMaxLines(3);
        col.addView(tvTitle);

        tvDescription = new TextView(context);
        tvDescription.setTextColor(0xCCFFFFFF);
        tvDescription.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tvDescription.setMaxLines(2);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        descLp.topMargin = dp4;
        tvDescription.setLayoutParams(descLp);
        col.addView(tvDescription);

        // Спейсер
        View spacer = new View(context);
        col.addView(spacer, new LinearLayout.LayoutParams(0, 0, 1f));

        // Старая цена (зачёркнутая)
        tvOldPrice = new TextView(context);
        tvOldPrice.setTextColor(0xAAFFFFFF);
        tvOldPrice.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tvOldPrice.setVisibility(GONE);
        col.addView(tvOldPrice);

        // Цена акции
        tvSalePrice = new TextView(context);
        tvSalePrice.setTextColor(Color.WHITE);
        tvSalePrice.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        tvSalePrice.setTypeface(null, Typeface.BOLD);
        col.addView(tvSalePrice);

        LayoutParams colLp = new LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT);
        colLp.gravity = Gravity.START | Gravity.TOP;
        addView(col, colLp);

        // ── Изображение справа-снизу ──────────────────────────────────────
        ivImage = new ImageView(context);
        ivImage.setScaleType(ImageView.ScaleType.FIT_END);
        LayoutParams imgLp = new LayoutParams(dp(90), dp(110));
        imgLp.gravity = Gravity.END | Gravity.BOTTOM;
        imgLp.bottomMargin = dp8;
        addView(ivImage, imgLp);

        // ── Бейдж скидки ─────────────────────────────────────────────────
        tvDiscount = new TextView(context);
        tvDiscount.setTextColor(Color.WHITE);
        tvDiscount.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tvDiscount.setTypeface(null, Typeface.BOLD);
        tvDiscount.setGravity(Gravity.CENTER);
        GradientDrawable discBg = new GradientDrawable();
        discBg.setColor(0xFFE53935);
        discBg.setCornerRadius(dp(20));
        tvDiscount.setBackground(discBg);
        tvDiscount.setPadding(dp6, dp(3), dp6, dp(3));
        tvDiscount.setVisibility(GONE);
        LayoutParams discLp = new LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        discLp.gravity = Gravity.END | Gravity.TOP;
        discLp.topMargin = dp4;
        discLp.rightMargin = dp4;
        addView(tvDiscount, discLp);
    }

    // ─── Привязка данных ──────────────────────────────────────────────────────

    public void bind(StockItem item) {
        // Название и описание из вложенного product
        tvTitle.setText(item.getName());

        String desc = item.getDescription();
        if (desc != null && !desc.isEmpty()) {
            tvDescription.setText(desc);
            tvDescription.setVisibility(VISIBLE);
        } else {
            tvDescription.setVisibility(GONE);
        }

        // Цена акции
        tvSalePrice.setText(formatPrice(item.salePrice));



        // Изображение
        String img = item.getImg();
        if (img != null && !img.isEmpty()) {
            // Если сервер отдаёт только имя файла — Glide загрузит по имени;
            // если полный URL — тоже сработает
            Glide.with(getContext()).load(img).into(ivImage);
            ivImage.setVisibility(VISIBLE);
        } else {
            ivImage.setVisibility(GONE);
        }
    }

    private String formatPrice(double price) {
        if (price == Math.floor(price)) return (int) price + " ₽";
        return String.format("%.2f ₽", price);
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }
}
