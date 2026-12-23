package com.mahesh.agent;

import android.app.Activity;import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.speech.RecognizerIntent;
import java.util.ArrayList;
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
import android.speech.tts.TextToSpeech;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;import android.Manifest;
import android.content.pm.PackageManager;
import android.speech.RecognizerIntent;
import java.util.ArrayList;

public class MainActivity extends Activity {

    LinearLayout chatBox;
    ScrollView scroll;
    EditText input;
    SharedPreferences prefs;
        TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("mahesh", MODE_PRIVATE);
                tts = new TextToSpeech(this, s -> { if (s == TextToSpeech.SUCCESS) tts.setLanguage(new java.util.Locale("en", "IN")); });

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(232, 240, 255));

        TextView title = new TextView(this);
        title.setText("Mahesh AI");
        title.setTextSize(20);
        title.setTextColor(Color.WHITE);
        title.setBackgroundColor(Color.rgb(21, 101, 192));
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
        Button mic = new Button(this);
        mic.setText("🎤");
        mic.setTextSize(18);
        mic.setOnClickListener(v -> {
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
                return;
            }
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "te-IN");
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Matladu");
            try { startActivityForResult(i, 100); } catch (Exception e) { input.setHint("Voice ledu"); }
        });
        bottom.addView(mic);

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
        TextView splash = new TextView(this);
splash.setText("👑\nM\nMahesh Agent");
splash.setTextSize(42);
splash.setGravity(android.view.Gravity.CENTER);
splash.setTextColor(Color.WHITE);
splash.setBackgroundColor(Color.rgb(21,101,192));
getWindow().addContentView(splash, new android.widget.FrameLayout.LayoutParams(-1,-1));
splash.postDelayed(() -> ((android.view.ViewGroup)splash.getParent()).removeView(splash), 2500);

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
            String low = text.toLowerCase();
         if (low.contains("torch") || low.contains("flash")) {
            addMsg(text, true);
            try {
                android.hardware.camera2.CameraManager cm = (android.hardware.camera2.CameraManager) getSystemService(CAMERA_SERVICE);
                cm.setTorchMode(cm.getCameraIdList()[0], low.contains("on"));
                addMsg(low.contains("on") ? "Torch on chesanu Mahesh 🔦" : "Torch off chesanu Mahesh", false);
            } catch (Exception e) { addMsg("Torch pani cheyaledu Mahesh", false); }
            return;
        }
        if (low.contains("battery")) {
            android.os.BatteryManager bm = (android.os.BatteryManager) getSystemService(BATTERY_SERVICE);
            int lvl = bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY);
            addMsg(text, true);
            addMsg("Battery " + lvl + "% undi Mahesh 🔋", false);
            return;
        }
        if (low.contains("time") || low.contains("samayam")) {
            String t = new java.text.SimpleDateFormat("hh:mm a", java.util.Locale.ENGLISH).format(new java.util.Date());
            addMsg(text, true);
            addMsg("Time " + t + " Mahesh 🕐", false);
            return;
        }
        if (low.contains("date") || low.contains("today") || low.contains("eroju")) {
            String d = new java.text.SimpleDateFormat("EEEE, dd MMM yyyy", java.util.Locale.ENGLISH).format(new java.util.Date());
            addMsg(text, true);
            addMsg("Eroju " + d + " Mahesh 📅", false);
            return;
        }
        if (low.contains("alarm")) {
            String n = text.replaceAll("[^0-9]", "");
            int hr = n.isEmpty() ? 7 : Integer.parseInt(n.substring(0, Math.min(2, n.length())));
            if (hr > 23) hr = 7;
            addMsg(text, true);
            addMsg(hr + " ki alarm peduthunna Mahesh ⏰", false);
            Intent ai = new Intent(android.provider.AlarmClock.ACTION_SET_ALARM);
            ai.putExtra(android.provider.AlarmClock.EXTRA_HOUR, hr);
            ai.putExtra(android.provider.AlarmClock.EXTRA_MINUTES, 0);
            startActivity(ai);
            return;
        }
        if (low.contains("camera") || low.contains("photo")) {
            addMsg(text, true);
            addMsg("Camera open chesthunna Mahesh 📷", false);
            startActivity(new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE));
            return;
        }
        if (low.contains("google")) {
            String gq = low.replaceAll("\\b(google|lo|search|cheye)\\b", " ").trim();
            if (gq.isEmpty()) gq = "news";
            addMsg(text, true);
            addMsg("Google lo " + gq + " search chesthunna Mahesh 🔍", false);
            startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com/search?q=" + android.net.Uri.encode(gq))));
            return;
        }
        if (low.contains("maps") || low.contains("map") || low.contains("navigate")) {
            String mq = low.replaceAll("\\b(maps|map|lo|navigate|cheye|open)\\b", " ").trim();
            if (mq.isEmpty()) mq = "Nellore";
            addMsg(text, true);
            addMsg("Maps lo " + mq + " choopisthunna Mahesh 🗺️", false);
            startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("geo:0,0?q=" + android.net.Uri.encode(mq))));
            return;
        }
        if (low.contains("sms")) {
            addMsg(text, true);
            addMsg("SMS open chesthunna Mahesh ✉️", false);
            startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("sms:")));
            return;
        }                     if (low.contains("youtube") && (low.contains("search") || low.contains("play") || low.contains("song"))) {
            String q = low.replaceAll("\\b(youtube|lo|search|cheye|play|song)\\b", " ").trim();
            if (q.isEmpty()) q = "songs";
            addMsg(text, true);
            addMsg("YouTube lo " + q + " search chesthunna Mahesh", false);
            startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.youtube.com/results?search_query=" + android.net.Uri.encode(q))));
            return;
        }
        if (low.contains("whatsapp") && (low.contains("pampu") || low.contains("message") || low.contains("msg"))) {
            String m = low;
            if (m.contains(" ani")) m = m.substring(0, m.indexOf(" ani"));
            m = m.replaceAll("\\b(whatsapp|lo|message|msg|pampu|cheye)\\b", " ").trim();
            if (m.isEmpty()) m = "hi";
            addMsg(text, true);
            addMsg("WhatsApp lo message ready chesanu Mahesh", false);
            startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://wa.me/?text=" + android.net.Uri.encode(m))));
            return;
        }
        if (low.contains("call")) {
            String num = text.replaceAll("[^0-9]", "");
            addMsg(text, true);
            addMsg("Call chesthunna Mahesh", false);
            startActivity(new Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:" + num)));
            return;
        }          if (low.contains("open") || low.contains("ఓపెన్")) {
                addMsg(text, true);
                String[][] apps = {{"youtube","com.google.android.youtube"},{"యూట్యూబ్","com.google.android.youtube"},{"whatsapp","com.whatsapp"},{"వాట్సాప్","com.whatsapp"},{"instagram","com.instagram.android"},{"ఇన్‌స్టా","com.instagram.android"},{"chrome","com.android.chrome"},{"facebook","com.facebook.katana"},{"telegram","org.telegram.messenger"},{"gmail","com.google.android.gm"},{"maps","com.google.android.apps.maps"},{"settings","com.android.settings"},{"camera","com.android.camera"},{"కెమెరా","com.android.camera"}};
                for (String[] a : apps) {
                    if (low.contains(a[0])) {
                        Intent i = getPackageManager().getLaunchIntentForPackage(a[1]);
                        if (i != null) { addMsg(a[0] + " open chesthunna Mahesh", false); startActivity(i); }
                        else addMsg(a[0] + " app phone lo ledu Mahesh", false);
                        return;
                    }
                }
                addMsg("E app open cheyalo cheppu Mahesh. YouTube, WhatsApp, Instagram, Chrome, Camera", false);
                return;
                        }
if (low.contains("time") || low.contains("టైమ్") || low.contains("samayam")) {
    addMsg(text, true);
    String t = new java.text.SimpleDateFormat("h:mm a", java.util.Locale.ENGLISH).format(new java.util.Date());
    addMsg("Ippudu time " + t + " Mahesh", false);
    return;
}
if (low.contains("డేట్")) low = "date"; if (low.contains("date") || low.contains("తేదీ")) {
    addMsg(text, true);
    String d = new java.text.SimpleDateFormat("d MMMM yyyy, EEEE", java.util.Locale.ENGLISH).format(new java.util.Date());
    addMsg("Ivala date " + d + " Mahesh", false);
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
        tv.setText(text.replace("u200c",""));
        tv.setTextSize(16);
        tv.setTextColor(mine ? Color.WHITE : Color.BLACK);
        tv.setPadding(35, 25, 35, 25);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(mine ? Color.rgb(21, 101, 192) : Color.WHITE);
        bg.setCornerRadius(45);
        tv.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = mine ? Gravity.END : Gravity.START;
        lp.setMargins(0, 12, 0, 12);
        chatBox.addView(tv, lp);
        scroll.post(() -> scroll.fullScroll(ScrollView.FOCUS_DOWN));
               if (!mine && tts != null && !text.contains("Thinking")) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        return tv;
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                input.setText(result.get(0));
                input.setSelection(input.getText().length());
            }
        }
    }
}
