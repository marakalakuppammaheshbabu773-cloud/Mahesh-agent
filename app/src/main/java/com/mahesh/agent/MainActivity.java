package com.mahesh.agent;

import android.app.Activity;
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
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    LinearLayout chat, sidebar, root;
    ScrollView scroll;
    EditText input;
    TextView status;
    TextToSpeech tts;
    SpeechRecognizer sr;
    Handler h = new Handler(Looper.getMainLooper());
    boolean wakeOn = false, listening = false, waiting = false, sideOpen = false;
    String history = "";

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

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(Color.parseColor("#212121"));

        sidebar = new LinearLayout(this);
        sidebar.setOrientation(LinearLayout.VERTICAL);
        sidebar.setBackgroundColor(Color.parseColor("#171717"));
        sidebar.setPadding(24, 40, 24, 24);
        sidebar.setVisibility(View.GONE);
        TextView sideTitle = new TextView(this);
        sideTitle.setText("Mahi AI 👑");
        sideTitle.setTextColor(Color.WHITE); sideTitle.setTextSize(20); sideTitle.setTypeface(null, Typeface.BOLD);
        sidebar.addView(sideTitle);
        Button newChat = btn("✏️  New chat", Color.parseColor("#2F2F2F"), 16);
        newChat.setOnClickListener(v -> { chat.removeAllViews(); addMsg("Kotha chat start chesanu Mahesh ✨ Em aduguthav?", false); toggleSide(); });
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
        title.setText("  Mahi AI  ⌄");
        title.setTextColor(Color.WHITE); title.setTextSize(19); title.setTypeface(null, Typeface.BOLD);
        top.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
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
        input.setHint("Message Mahi");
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
        foot.setText("Mahi AI tappulu cheyochu. Mukhyamaina vishayalu check chey Mahesh.");
        foot.setTextColor(Color.parseColor("#8E8E8E")); foot.setTextSize(11); foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, 10, 0, 0);
        main.addView(foot);

        root.addView(main, new LinearLayout.LayoutParams(0, -1, 1));
        setContentView(root);
        addMsg("Hello Mahesh 👋 Nenu Mahi AI ni.\n\nPrashna adugu, chat lone answer istha. Leda \"Hey Mahi torch on cheye\" ani cheppu, phone pani kuda chestha.", false);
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
        if (user) {
            t.setBackground(round(Color.parseColor("#2F2F2F"), 40));
            t.setPadding(32, 20, 32, 20);
        } else t.setPadding(8, 16, 40, 16);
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
        TextView t = bubble("● ● ●", false);
        new Thread(() -> {
            String ans;
            try {
                String prompt = "You are Mahi AI, friendly assistant for Mahesh. Reply in simple Roman Telugu mixed English, short and helpful. Question: " + question;
                java.net.URL url = new java.net.URL("https://text.pollinations.ai/" + Uri.encode(prompt));
                java.net.HttpURLConnection con = (java.net.HttpURLConnection) url.openConnection();
                con.setConnectTimeout(20000); con.setReadTimeout(30000);
                BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = br.readLine()) != null) sb.append(line).append("\n");
                ans = sb.toString().trim();
                if (ans.isEmpty()) ans = "Answer raledu Mahesh, malli adugu";
            } catch (Exception e) { ans = "Internet slow undi Mahesh, malli try chey"; }
            final String finalAns = ans;
            h.post(() -> typeWriter(t, finalAns, 0));
        }).start();
    }

    void typeWriter(TextView t, String full, int i) {
        if (i <= full.length()) {
            t.setText(full.substring(0, i));
            scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
            h.postDelayed(() -> typeWriter(t, full, i + 3), 12);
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
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*([+\\-x*/])\\s*(\\d+(?:\\.\\d+)?)").matcher(low);
        if (m.find()) {
            double a = Double.parseDouble(m.group(1)), c = Double.parseDouble(m.group(3)), ans = 0;
            String op = m.group(2);
            if (op.equals("+")) ans = a + c; else if (op.equals("-")) ans = a - c;
            else if (op.equals("x") || op.equals("*")) ans = a * c; else if (c != 0) ans = a / c;
            reply(text, a + " " + op + " " + c + " = " + (ans == (long) ans ? String.valueOf((long) ans) : String.valueOf(ans)) + " Mahesh 🧮");
            return true;
        }
        if (low.contains("note save") || low.contains("gurthu pettuko")) {
            String note = low.replaceAll(".*(note save|gurthu pettuko)", "").trim();
            getSharedPreferences("mahi", MODE_PRIVATE).edit().putString("note", note).apply();
            reply(text, "Gurthu pettukunna Mahesh 📝 " + note); return true;
        }
        if (low.contains("alarm") || low.contains("reminder")) {
            String n = text.replaceAll("[^0-9]", "");
            int hr = n.isEmpty() ? 7 : Integer.parseInt(n.substring(0, Math.min(2, n.length())));
            if (hr > 23) hr = 7;
            reply(text, hr + " ki alarm peduthunna Mahesh ⏰");
            Intent ai = new Intent(android.provider.AlarmClock.ACTION_SET_ALARM);
            ai.putExtra(android.provider.AlarmClock.EXTRA_HOUR, hr);
            ai.putExtra(android.provider.AlarmClock.EXTRA_MINUTES, 0);
            ai.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try { startActivity(ai); } catch (Exception e) {}
            return true;
        }
        if (low.contains("torch") || low.contains("touch") || low.contains("light") || low.contains("flash")) {
            boolean on = !low.contains("off") && !low.contains("aapu");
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
        if (low.contains("maps") || low.contains("direction")) {
            String q = low.replaceAll("\\b(maps|direction|lo|open|cheye|ki)\\b", " ").trim();
            openUrl(text, "Maps choopisthunna Mahesh 🗺️", "geo:0,0?q=" + Uri.encode(q.isEmpty() ? "Nellore" : q)); return true;
        }
        if (low.contains("youtube") && (low.contains("search") || low.contains("play") || low.contains("song") || low.contains("pata"))) {
            String q = low.replaceAll("\\b(youtube|lo|search|cheye|play|song|pata)\\b", " ").trim();
            openUrl(text, "YouTube lo search chesthunna Mahesh ▶️", "https://www.youtube.com/results?search_query=" + Uri.encode(q.isEmpty() ? "telugu songs" : q)); return true;
        }
        if (low.contains("whatsapp") && (low.contains("pampu") || low.contains("message"))) {
            String msg = low.contains(" ani") ? low.substring(0, low.indexOf(" ani")) : low;
            msg = msg.replaceAll("\\b(whatsapp|lo|message|pampu|cheye)\\b", " ").trim();
            openUrl(text, "WhatsApp message ready Mahesh 💬", "https://wa.me/?text=" + Uri.encode(msg.isEmpty() ? "hi" : msg)); return true;
        }
        if (low.startsWith("call")) { openUrl(text, "Call chesthunna Mahesh 📞", "tel:" + text.replaceAll("[^0-9]", "")); return true; }
        if (low.contains("camera open") || low.equals("camera")) {
            reply(text, "Camera open chesthunna Mahesh 📷");
            Intent i = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try { startActivity(i); } catch (Exception e) {}
            return true;
        }
        if (low.contains("weather")) { openUrl(text, "Weather choopisthunna Mahesh 🌦️", "https://www.google.com/search?q=weather+Nellore"); return true; }
        if (low.contains("wifi")) { reply(text, "WiFi settings Mahesh 📶"); startActivity(new Intent(android.provider.Settings.ACTION_WIFI_SETTINGS)); return true; }
        if (low.contains("bluetooth")) { reply(text, "Bluetooth settings Mahesh"); startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)); return true; }
        if (low.contains("settings open")) { reply(text, "Settings open chesthunna Mahesh ⚙️"); startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS)); return true; }
        if (low.contains("nee peru") || low.contains("your name")) { reply(text, "Nenu Mahi AI ni Mahesh 👑"); return true; }
        if (low.contains("naa peru") || low.contains("my name")) { reply(text, "Nee peru Mahesh Babu 👑"); return true; }
        if (low.contains("youtube open")) { openApp(text, "YouTube", "com.google.android.youtube"); return true; }
        if (low.contains("whatsapp open")) { openApp(text, "WhatsApp", "com.whatsapp"); return true; }
        if (low.contains("instagram open")) { openApp(text, "Instagram", "com.instagram.android"); return true; }
        if (low.contains("chrome open")) { openApp(text, "Chrome", "com.android.chrome"); return true; }
        if (low.contains("facebook open")) { openApp(text, "Facebook", "com.facebook.katana"); return true; }
        if (low.contains("telegram open")) { openApp(text, "Telegram", "org.telegram.messenger"); return true; }
        if (low.contains("gmail open")) { openApp(text, "Gmail", "com.google.android.gm"); return true; }
        return false;
    }
}
