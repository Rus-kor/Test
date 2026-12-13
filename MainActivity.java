package ru.ruskor.pechenie;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private final ArrayList<String> bag = new ArrayList<>();
    private static final String[] NOTES = {
        "Старая идея найдёт нового союзника.",
        "На прогулке тебя ждёт маленькое открытие.",
        "Кто-то улыбнётся, увидев твоё имя на экране.",
        "В ближайшие дни появится повод достать красивую чашку.",
        "Случайная фраза подскажет решение давней задачи.",
        "Планы поменяются, и тебе это понравится.",
        "Впереди вечер, который захочется повторить.",
        "Скоро ты услышишь любимую песню в неожиданном месте.",
        "Дело, которое ты откладываешь, займёт меньше времени, чем кажется.",
        "На этой неделе у тебя появится новый любимый маршрут.",
        "Кто-то помнит твою доброту и скоро напомнит о себе.",
        "Следующее приглашение принесёт забавную историю.",
        "Сегодня любопытство приведёт тебя в хорошую компанию.",
        "Скоро ты найдёшь то, что давно перестал искать.",
        "Небольшая пауза подарит отличную идею.",
        "Старый знакомый удивит тебя хорошей новостью."
    };
    private LinearLayout page;
    private TextView note, next, share;
    private ImageView cookie;
    private String current;

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private TextView label(String text, int size, int color) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(12), dp(12), dp(12), dp(12));
        page.addView(v, -1, -2);
        return v;
    }

    private void drawNote() {
        if (bag.isEmpty()) {
            Collections.addAll(bag, NOTES);
            Collections.shuffle(bag);
            if (bag.get(0).equals(current)) Collections.swap(bag, 0, 1);
        }
        current = bag.remove(0);
        showNote();
        cookie.setRotation(-14);
        cookie.animate().rotation(0).setDuration(320).start();
        note.setAlpha(0);
        note.animate().alpha(1).setDuration(360).start();
        note.announceForAccessibility(current);
    }

    private void showNote() {
        note.setText(current);
        next.setText("Ещё печенье");
        share.setVisibility(View.VISIBLE);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView root = new ScrollView(this);
        root.setFillViewport(true);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xff321c3d, 0xff180f25}));
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setPadding(dp(26), dp(24), dp(26), dp(24));
        root.addView(page);
        label("✦   НА УДАЧУ   ✦", 15, 0xffffd28b).setLetterSpacing(.15f);
        cookie = new ImageView(this);
        cookie.setImageResource(getApplicationInfo().icon);
        cookie.setContentDescription("Открыть печенье");
        cookie.setOnClickListener(v -> drawNote());
        page.addView(cookie, dp(218), dp(218));
        note = label("Что приготовил для тебя сегодняшний день?", 24, 0xfffff1da);
        note.setTypeface(Typeface.SERIF);
        note.setMinHeight(dp(148));
        next = label("Открыть печенье", 18, 0xff321c3d);
        next.setTypeface(Typeface.DEFAULT_BOLD);
        next.setMinHeight(dp(56));
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(dp(32));
        pill.setColor(0xffffc56d);
        next.setBackground(pill);
        next.setOnClickListener(v -> drawNote());
        share = label("Поделиться", 16, 0xffffd28b);
        share.setMinHeight(dp(52));
        share.setVisibility(View.INVISIBLE);
        share.setOnClickListener(v -> startActivity(Intent.createChooser(
                new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, current), "Поделиться")));
        if (state != null && state.getString("note") != null) {
            current = state.getString("note");
            bag.addAll(state.getStringArrayList("bag"));
            showNote();
        }
        setContentView(root);
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("note", current);
        state.putStringArrayList("bag", new ArrayList<>(bag));
    }
}
