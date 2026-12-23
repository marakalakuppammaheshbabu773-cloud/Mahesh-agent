package com.mahesh.agent;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    LinearLayout chat, sidebar;
    ScrollView scroll;
    EditText input;
    TextView status;
    TextToSpeech tts;
    SpeechRecognizer sr;
    Handler h = new Handler(Looper.getMainLooper());
    boolean wakeOn = false, listening = false, waiting = false, sideOpen = false;
    String history = "", apiKey = "";

    GradientDrawable round(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(r); return g; }
    Button btn(String s, int bg, int size) {
        Button b = new Button(this);
        b.setText(s); b.setTextColor(Color.WHITE); b.setTextSize(size);
        b.setBackground(round(bg, 60));
        return b;
    }

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 1);
        tts = new TextToSpeech(this, s -> { if (s == TextToSpeech.SUCCESS) tts.setLanguage(Locale.ENGLISH); });
        history = getSharedPreferences("mahi", MODE_PRIVATE).getString("history", "");
        apiKey = getSharedPreferences("mahi", MODE_PRIVATE).getString("key", "");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(Color.parseColor("#212121"));

        sidebar = new LinearLayout(this);
        sidebar.setOrientation(LinearLayout.VERTICAL);
        sidebar.setBackgroundColor(Color.parseColor("#171717"));
        sidebar.setPadding(24, 40, 24, 24);
        sidebar.setVisibility(View.GONE);
        TextView sideTitle = new TextView(this);
        sideTitle.setText("Mahi AI Pro 👑");
        sideTitle.setTextColor(Color.WHITE); sideTitle.setTextSize(20); sideTitle.setTypeface(null, Typeface.BOLD);
        sidebar.addView(sideTitle);
        Button newChat = btn("✏️  New chat", Color.parseColor("#2F2F2F"), 16);
        newChat.setOnClickListener(v -> { chat.removeAllViews(); addMsg("Kotha chat Mahesh ✨ Em aduguthav?", false); toggleSide(); });
        sidebar.addView(newChat);
        TextView hist = new TextView(this);
        hist.setText("\nHistory\n" + (history.isEmpty() ? "Inka em ledu" : history));
        hist.setTextColor(Color.parseColor("#B4B4B4")); hist.setTextSize(14);
        sidebar.addView(hist);
        root.addView(sidebar, new LinearLayout.LayoutParams(620, -1));

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(20, 30, 20, 20);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        Button menu = btn("☰", Color.TRANSPARENT, 22);
        menu.setOnClickListener(v -> toggleSide());
        top.addView(menu);
        TextView title = new TextView(this);
        title.setText("  Mahi AI Pro  ⌄");
        title.setTextColor(Color.WHITE); title.setTextSize(19); title.setTypeface(null, Typeface.BOLD);
        top.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        Button keyBtn = btn("🔑", Color.parseColor("#2F2F2F"), 16);
        keyBtn.setOnClickListener(v -> keyDialog());
        top.addView(keyBtn);
        Button voiceMode = btn("🎤 Hey Mahi", Color.parseColor("#2F2F2F"), 14);
        voiceMode.setOnClickListener(v -> {
            wakeOn = !wakeOn;
            voiceMode.setText(wakeOn ? "🟢 Vintunna" : "🎤 Hey Mahi");
            status.setText(wakeOn ? "🟢 Hey Mahi ON, vintunna..." : "");
            if (wakeOn) listen();
            else { try { if (sr != null) sr.cancel(); } catch (Exception e) {} listening = false; }
        });
        top.addView(voiceMode);
        main.addView(top);

        status = new TextView(this);
        status.setTextColor(Color.parseColor("#10A37F")); status.setTextSize(13);
        main.addView(status);

        scroll = new ScrollView(this);
        chat = new LinearLayout(this); chat.setOrientation(LinearLayout.VERTICAL);
        chat.setPadding(10, 20, 10, 20);
        scroll.addView(chat);
        main.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.setBackground(round(Color.parseColor("#2F2F2F"), 60));
        bottom.setPadding(10, 6, 10, 6);
        input = new EditText(this);
        input.setHint("Message Mahi Pro");
        input.setHintTextColor(Color.parseColor("#B4B4B4"));
        input.setTextColor(Color.WHITE);
        input.setBackgroundColor(Color.TRANSPARENT);
        input.setPadding(24, 18, 10, 18);
        bottom.addView(input, new LinearLayout.LayoutParams(0, -2, 1));
        Button mic = btn("🎤", Color.TRANSPARENT, 19);
        mic.setOnClickListener(v -> { waiting = true; wakeOn = true; status.setText("👂 Cheppu Mahesh..."); listen(); });
        bottom.addView(mic);
        Button send = btn("↑", Color.WHITE, 20);
        send.setTextColor(Color.BLACK);
        send.setOnClickListener(v -> { String t = input.getText().toString().trim(); if (!t.isEmpty()) { input.setText(""); handle(t); } });
        bottom.addView(send);
        main.addView(bottom);

        TextView foot = new TextView(this);
        foot.setText("Mahi AI Pro • Gemini brain • Hey Mahi voice");
        foot.setTextColor(Color.parseColor("#8E8E8E")); foot.setTextSize(11); foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, 10, 0, 0);
        main.addView(foot);

        root.addView(main, new LinearLayout.LayoutParams(0, -1, 1));
        setContentView(root);
        addMsg("Hello Mahesh 👑 Nenu Mahi AI Pro ni.\n\nEdaina adugu, Pro answer istha. Leda \"Hey Mahi torch on cheye\" ani cheppu.", false);
        if (apiKey.isEmpty()) h.postDelayed(this::keyDialog, 600);
    }

    void keyDialog() {
        EditText e = new EditText(this);
        e.setHint("Gemini key ikkada paste chey");
        e.setText(apiKey);
        new AlertDialog.Builder(this)
            .setTitle("🔑 Mahi Pro Brain Key")
            .setMessage("Copy chesina key paste chey Mahesh. Phone lone save avuthundi.")
            .setView(e)
            .setPositiveButton("Save", (d, w) -> {
                apiKey = e.getText().toString().trim().replaceAll("\\s", "");
                getSharedPreferences("mahi", MODE_PRIVATE).edit().putString("key", apiKey).apply();
                addMsg("Pro brain connect ayindi Mahesh 🔥 Ippudu edaina adugu!", false);
            })
            .setNegativeButton("Tarvata", null)
            .show();
    }

    void toggleSide() { sideOpen = !sideOpen; sidebar.setVisibility(sideOpen ? View.VISIBLE : View.GONE); }

    void listen() {
        if (!wakeOn || listening) return;
        listening = true;
        try { if (sr != null) sr.destroy(); } catch (Exception e) {}
        sr = SpeechRecognizer.createSpeechRecognizer(this);
        sr.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle b) {}
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float v) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() {}
            public void onPartialResults(Bundle b) {}
            public void onEvent(int t, Bundle b) {}
            public void onError(int e) { listening = false; if (wakeOn) h.postDelayed(() -> listen(), 500); }
            public void onResults(Bundle b) {
                listening = false;
                ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (r != null && !r.isEmpty()) heard(r.get(0));
                if (wakeOn) h.postDelayed(() -> listen(), 400);
            }
        });
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN");
        i.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, getPackageName());
        try { sr.startListening(i); } catch (Exception e) { listening = false; h.postDelayed(this::listen, 1000); }
    }

    void heard(String text) {
        String low = text.toLowerCase(Locale.ENGLISH);
        if (waiting) { waiting = false; handle(text); return; }
        if (low.contains("mahi") || low.contains("mahesh") || low.contains("my he")) {
            String cmd = low.replaceAll(".*(mahi|mahesh)", "").trim();
            try { ((android.os.Vibrator) getSystemService(VIBRATOR_SERVICE)).vibrate(200); } catch (Exception e) {}
            if (cmd.length() > 2) handle(cmd);
            else { waiting = true; addMsg("Cheppu Mahesh 👂", false); }
        }
    }

    TextView bubble(String text, boolean user) {
        TextView t = new TextView(this);
        t.setText(text); t.setTextSize(16); t.setTextColor(Color.parseColor("#ECECEC"));
        t.setLineSpacing(6, 1.1f);
        if (user) { t.setBackground(round(Color.parseColor("#2F2F2F"), 40)); t.setPadding(32, 20, 32, 20); }
        else t.setPadding(8, 16, 40, 16);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(user ? -2 : -1, -2);
        p.gravity = user ? Gravity.END : Gravity.START;
        p.setMargins(user ? 110 : 0, 8, 0, 8);
        t.setLayoutParams(p);
        chat.addView(t);
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
        return t;
    }

    void addMsg(String text, boolean user) {
        bubble(text, user);
        if (!user && tts != null) tts.speak(text.replaceAll("[^a-zA-Z0-9 .,!?%]", ""), TextToSpeech.QUEUE_FLUSH, null, "m");
    }
    void reply(String text, String ans) { addMsg(text, true); addMsg(ans, false); }
    void openUrl(String text, String ans, String url) {
        reply(text, ans);
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try { startActivity(i); } catch (Exception e) {}
    }
    void openApp(String text, String name, String pkg) {
        reply(text, name + " open chesthunna Mahesh");
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i != null) { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i); }
        else addMsg(name + " dorakaledu Mahesh", false);
    }

    void askAI(String question) {
        if (apiKey.isEmpty()) { keyDialog(); return; }
        TextView t = bubble("● ● ●", false);
        new Thread(() -> {
            String ans;
            try {
                JSONObject part = new JSONObject();
                part.put("text", "You are Mahi AI Pro, personal assistant for Mahesh Babu from Nellore. Reply in simple Roman Telugu mixed English like a close friend, clear and helpful. User: " + question);
                JSONObject content = new JSONObject();
                content.put("parts", new JSONArray().put(part));
                JSONObject body = new JSONObject();
                body.put("contents", new JSONArray().put(content));

                java.net.URL url = new java.net.URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent");
                java.net.HttpURLConnection con = (java.net.HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setRequestProperty("Content-Type", "application/json");
                con.setRequestProperty("x-goog-api-key", apiKey);
                con.setDoOutput(true);
                con.setConnectTimeout(20000); con.setReadTimeout(40000);
                OutputStream os = con.getOutputStream();
                os.write(body.toString().getBytes("UTF-8")); os.close();

                int code = con.getResponseCode();
                BufferedReader br = new BufferedReader(new InputStreamReader(
                    code >= 400 ? con.getErrorStream() : con.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = br.readLine()) != null) sb.append(line);
                if (code >= 400) {
                    ans = "Error " + code + " Mahesh:\n" + sb.toString();
                } else {
                    JSONObject res = new JSONObject(sb.toString());
                    ans = res.getJSONArray("candidates").getJSONObject(0)
                             .getJSONObject("content").getJSONArray("parts")
                             .getJSONObject(0).getString("text").trim();
                }
            } catch (Exception e) { ans = "Connect kaledu Mahesh: " + e.getMessage(); }
            final String finalAns = ans;
            h.post(() -> typeWriter(t, finalAns, 0));
        }).start();
    }

    void typeWriter(TextView t, String full, int i) {
        if (i <= full.length()) {
            t.setText(full.substring(0, i));
            scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
            h.postDelayed(() -> typeWriter(t, full, i + 4), 10);
        } else if (tts != null) tts.speak(full.replaceAll("[^a-zA-Z0-9 .,!?%]", ""), TextToSpeech.QUEUE_FLUSH, null, "m");
    }

    void handle(String text) {
        history = "• " + text + "\n" + history;
        if (history.length() > 500) history = history.substring(0, 500);
        getSharedPreferences("mahi", MODE_PRIVATE).edit().putString("history", history).apply();
        if (!local(text)) { addMsg(text, true); askAI(text); }
    }

    boolean local(String text) {
        String low = text.toLowerCase(Locale.ENGLISH);
        if (low.contains("torch") || low.contains("touch") || low.contains("light on") || low.contains("light off")) {
            boolean on = !low.contains("off");
            try {
                android.hardware.camera2.CameraManager cm = (android.hardware.camera2.CameraManager) getSystemService(CAMERA_SERVICE);
                cm.setTorchMode(cm.getCameraIdList()[0], on);
                reply(text, on ? "Light on chesanu Mahesh 🔦" : "Light off chesanu Mahesh");
            } catch (Exception e) { reply(text, "Torch pani cheyaledu Mahesh"); }
            return true;
        }
        if (low.contains("battery")) {
            android.os.BatteryManager bm = (android.os.BatteryManager) getSystemService(BATTERY_SERVICE);
            reply(text, "Battery " + bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY) + "% undi Mahesh 🔋"); return true;
        }
        if (low.equals("time") || low.contains("time entha")) { reply(text, "Time " + new java.text.SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(new java.util.Date()) + " Mahesh 🕐"); return true; }
        if (low.contains("volume")) {
            android.media.AudioManager am = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
            boolean up = !low.contains("down");
            for (int i = 0; i < 3; i++) am.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC, up ? 1 : -1, android.media.AudioManager.FLAG_SHOW_UI);
            reply(text, up ? "Volume penchanu Mahesh 🔊" : "Volume tagginchanu Mahesh 🔉"); return true;
        }
        if (low.contains("youtube") && (low.contains("search") || low.contains("play") || low.contains("song"))) {
            String q = low.replaceAll("\\b(youtube|lo|search|cheye|play|song|pata)\\b", " ").trim();
            openUrl(text, "YouTube lo search chesthunna Mahesh ▶️", "https://www.youtube.com/results?search_query=" + Uri.encode(q.isEmpty() ? "telugu songs" : q)); return true;
        }
        if (low.contains("whatsapp") && (low.contains("pampu") || low.contains("message"))) {
            String msg = low.contains(" ani") ? low.substring(0, low.indexOf(" ani")) : low;
            msg = msg.replaceAll("\\b(whatsapp|lo|message|pampu|cheye)\\b", " ").trim();
            openUrl(text, "WhatsApp message ready Mahesh 💬", "https://wa.me/?text=" + Uri.encode(msg.isEmpty() ? "hi" : msg)); return true;
        }
        if (low.startsWith("call")) { openUrl(text, "Call chesthunna Mahesh 📞", "tel:" + text.replaceAll("[^0-9]", "")); return true; }
        if (low.contains("camera open")) {
            reply(text, "Camera open chesthunna Mahesh 📷");
            Intent i = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try { startActivity(i); } catch (Exception e) {}
            return true;
        }
        if (low.contains("youtube open")) { openApp(text, "YouTube", "com.google.android.youtube"); return true; }
        if (low.contains("whatsapp open")) { openApp(text, "WhatsApp", "com.whatsapp"); return true; }
        if (low.contains("instagram open")) { openApp(text, "Instagram", "com.instagram.android"); return true; }
        if (low.contains("chrome open")) { openApp(text, "Chrome", "com.android.chrome"); return true; }
        return false;
    }
}
