package com.mahesh.agent;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    LinearLayout chatBox;
    ScrollView scroll;
    EditText input;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("Mahesh AI");
        title.setTextSize(20);
        title.setTextColor(Color.BLACK);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 50, 0, 30);
        root.addView(title);

        scroll = new ScrollView(this);
        chatBox = new LinearLayout(this);
        chatBox.setOrientation(LinearLayout.VERTICAL);
        chatBox.setPadding(30, 10, 30, 10);
        scroll.addView(chatBox);
        root.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setPadding(25, 15, 25, 30);

        input = new EditText(this);
        input.setHint("Message Mahesh AI");
        input.setTextSize(16);
        input.setPadding(40, 30, 40, 30);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(244, 244, 244));
        bg.setCornerRadius(60);
        input.setBackground(bg);
        bottom.addView(input, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Button send = new Button(this);
        send.setText("↑");
        send.setTextSize(20);
        send.setTextColor(Color.WHITE);
        GradientDrawable sbg = new GradientDrawable();
        sbg.setColor(Color.BLACK);
        sbg.setCornerRadius(80);
        send.setBackground(sbg);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(130, 130);
        sp.setMargins(20, 0, 0, 0);
        bottom.addView(send, sp);

        root.addView(bottom);
        setContentView(root);

        addMsg("Namaste Mahesh, nenu nee AI ni. Em kavali?", false);

        send.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) return;
            addMsg(text, true);
            input.setText("");
            addMsg("Nee message vachindi. Inka na brain connect cheyaledu, next step lo chestam.", false);
        });
    }

    void addMsg(String text, boolean mine) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(16);
        tv.setTextColor(Color.BLACK);
        tv.setPadding(35, 25, 35, 25);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(mine ? Color.rgb(244, 244, 244) : Color.WHITE);
        bg.setCornerRadius(45);
        tv.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = mine ? Gravity.END : Gravity.START;
        lp.setMargins(0, 12, 0, 12);
        chatBox.addView(tv, lp);
        scroll.post(() -> scroll.fullScroll(ScrollView.FOCUS_DOWN));
    }
}
