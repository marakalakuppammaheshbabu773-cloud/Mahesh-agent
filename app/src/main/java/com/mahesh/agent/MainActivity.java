package com.mahesh.agent;

import android.app.Activity;
import android.content.SharedPreferences;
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

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {

    LinearLayout chatBox;
    ScrollView scroll;
    EditText input;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("mahesh", MODE_PRIVATE);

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

        if (prefs.getString("key", "").isEmpty()) {
            addMsg("Namaste Mahesh. Mundu nee API key ikkada paste chesi send nokku. Adi nee phone lone save avutundi.", false);
        } else {
            addMsg("Namaste Mahesh, nenu nee AI ni. Em kavali?", false);
        }

        send.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) return;
            input.setText("");

            if (prefs.getString("key", "").isEmpty()) {
                prefs.edit().putString("key", text).apply();
                addMsg("Key save ayindi. Ippudu emaina adugu.", false);
                return;
            }

            if (text.equalsIgnoreCase("memory delete chey")) {
                prefs.edit().remove("history").apply();
                addMsg(text, true);
                addMsg("Memory delete chesanu.", false);
                return;
            }

            addMsg(text, true);
            TextView wait = addMsg("Alohistunna...", false);
            askAI(text, wait);
        });
    }

    void askAI(String question, TextView wait) {
        new Thread(() -> {
            String answer;
            try {
                String key = prefs.getString("key", "");
                String history = prefs.getString("history", "");
                URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=" + key);
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);

                String prompt = "Nuvvu Mahesh AI, Mahesh personal assistant. User ye basha lo adigithe ade basha lo, simple ga answer ivvu. Kindha mundu matladina vishayalu unnayi, avi gurtu pettuko.\n\n" + history + "\nMahesh: " + question + "\nMahesh AI:";
                String safe = prompt.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
                String body = "{\"contents\":[{\"parts\":[{\"text\":\"" + safe + "\"}]}]}";

                OutputStream os = con.getOutputStream();
                os.write(body.getBytes("UTF-8"));
                os.close();

                BufferedReader br = new BufferedReader(new InputStreamReader(
                    con.getResponseCode() < 400 ? con.getInputStream() : con.getErrorStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                String res = sb.toString();

                int i = res.indexOf("\"text\": \"");
                if (i < 0) i = res.indexOf("\"text\":\"");
                if (i >= 0) {
                    int start = res.indexOf("\"", i + 7) + 1;
                    StringBuilder out = new StringBuilder();
                    for (int j = start; j < res.length(); j++) {
                        char c = res.charAt(j);
                        if (c == '\\' && j + 1 < res.length()) {
                            char n = res.charAt(++j);
                            if (n == 'n') out.append('\n');
                            else if (n == 't') out.append('\t');
                            else out.append(n);
                        } else if (c == '"') break;
                        else out.append(c);
                    }
                    answer = out.toString();
                    String newHistory = history + "\nMahesh: " + question + "\nMahesh AI: " + answer;
                    if (newHistory.length() > 8000) {
                        newHistory = newHistory.substring(newHistory.length() - 8000);
                    }
                    prefs.edit().putString("history", newHistory).apply();
                } else {
                    answer = "Error vachindi: " + res;
                }
            } catch (Exception e) {
                answer = "Internet problem: " + e.getMessage();
            }
            String finalAnswer = answer;
            runOnUiThread(() -> wait.setText(finalAnswer));
        }).start();
    }

    TextView addMsg(String text, boolean mine) {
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
        return tv;
    }
}
