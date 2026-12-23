package com.mahesh.agent;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    LinearLayout chat;
    ScrollView scroll;
    EditText input;
    TextToSpeech tts;

    GradientDrawable round(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius);
        return g;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 1);

        tts = new TextToSpeech(this, s -> { if (s == TextToSpeech.SUCCESS) tts.setLanguage(Locale.ENGLISH); });

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0F172A"));
        root.setPadding(24, 36, 24, 24);

        TextView title = new TextView(this);
        title.setText("✨ Mahesh AI");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Nee personal assistant • Voice tho matladu");
        sub.setTextColor(Color.parseColor("#94A3B8"));
        sub.setTextSize(14);
        sub.setPadding(0, 4, 0, 18);
        root.addView(sub);

        HorizontalScrollView hs = new HorizontalScrollView(this);
        LinearLayout chips = new LinearLayout(this);
        String[] chipTexts = {"🔦 Torch on", "🔋 Battery", "🕐 Time", "▶️ YouTube songs", "😂 Joke", "🌦️ Weather", "📰 News", "📷 Camera"};
        String[] chipCmds = {"torch on cheye", "battery", "time", "youtube lo songs search cheye", "joke cheppu", "weather", "news", "camera open cheye"};
        for (int i = 0; i < chipTexts.length; i++) {
            Button c = new Button(this);
            c.setText(chipTexts[i]);
            c.setTextColor(Color.WHITE);
            c.setBackground(round(Color.parseColor("#1E293B"), 50));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
            p.setMargins(0, 0, 14, 14);
            c.setLayoutParams(p);
            final String cmd = chipCmds[i];
            c.setOnClickListener(v -> handle(cmd));
            chips.addView(c);
        }
        hs.addView(chips);
        root.addView(hs);

        scroll = new ScrollView(this);
        chat = new LinearLayout(this);
        chat.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(chat);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        input = new EditText(this);
        input.setHint("Mahesh, em cheyali?");
        input.setHintTextColor(Color.parseColor("#94A3B8"));
        input.setTextColor(Color.WHITE);
        input.setBackground(round(Color.parseColor("#1E293B"), 50));
        input.setPadding(36, 24, 36, 24);
        bottom.addView(input, new LinearLayout.LayoutParams(0, -2, 1));

        Button mic = new Button(this);
        mic.setText("🎤");
        mic.setTextSize(20);
        mic.setBackground(round(Color.parseColor("#7C3AED"), 60));
        mic.setOnClickListener(v -> voice());
        bottom.addView(mic);

        Button send = new Button(this);
        send.setText("➤");
        send.setTextColor(Color.WHITE);
        send.setTextSize(20);
        send.setBackground(round(Color.parseColor("#2563EB"), 60));
        send.setOnClickListener(v -> {
            String t = input.getText().toString().trim();
            if (!t.isEmpty()) { input.setText(""); handle(t); }
        });
        bottom.addView(send);
        root.addView(bottom);
        setContentView(root);

        addMsg("Hello Mahesh 👋 Nenu nee kotha AI ni. Torch, YouTube, WhatsApp, Call, Battery, Joke, anni cheyagalanu. Matladu!", false);
    }

    void voice() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN");
        try { startActivityForResult(i, 1001); } catch (Exception e) { addMsg("Mic pani cheyaledu Mahesh", false); }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 1001 && res == RESULT_OK && data != null) {
            ArrayList<String> r = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (r != null && !r.isEmpty()) handle(r.get(0));
        }
    }

    void addMsg(String text, boolean user) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(16);
        t.setTextColor(Color.WHITE);
        t.setPadding(32, 22, 32, 22);
        t.setBackground(round(user ? Color.parseColor("#2563EB") : Color.parseColor("#1E293B"), 36));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.gravity = user ? Gravity.END : Gravity.START;
        p.setMargins(user ? 90 : 0, 8, user ? 0 : 90, 8);
        t.setLayoutParams(p);
        chat.addView(t);
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
        if (!user && tts != null) tts.speak(text.replaceAll("[^a-zA-Z0-9 .,!?]", ""), TextToSpeech.QUEUE_FLUSH, null, "m");
    }

    void reply(String text, String ans) { addMsg(text, true); addMsg(ans, false); }
    void openUrl(String text, String ans, String url) {
        reply(text, ans);
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception e) { addMsg("Open kaledu Mahesh", false); }
    }
    void openApp(String text, String name, String pkg) {
        reply(text, name + " open chesthunna Mahesh");
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i != null) startActivity(i); else addMsg(name + " dorakaledu Mahesh", false);
    }

    void handle(String text) {
        String low = text.toLowerCase(Locale.ENGLISH);

        if (low.contains("torch") || low.contains("touch") || low.contains("light") || low.contains("flash")) {
            boolean on = !low.contains("off") && !low.contains("aapu");
            try {
                android.hardware.camera2.CameraManager cm = (android.hardware.camera2.CameraManager) getSystemService(CAMERA_SERVICE);
                cm.setTorchMode(cm.getCameraIdList()[0], on);
                reply(text, on ? "Light on chesanu Mahesh 🔦" : "Light off chesanu Mahesh");
            } catch (Exception e) { reply(text, "Torch pani cheyaledu Mahesh"); }
            return;
        }
        if (low.contains("battery")) {
            android.os.BatteryManager bm = (android.os.BatteryManager) getSystemService(BATTERY_SERVICE);
            reply(text, "Battery " + bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY) + "% undi Mahesh 🔋");
            return;
        }
        if (low.contains("time") || low.contains("samayam")) {
            reply(text, "Time " + new java.text.SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(new java.util.Date()) + " Mahesh 🕐");
            return;
        }
        if (low.contains("date") || low.contains("today") || low.contains("eroju")) {
            reply(text, "Eroju " + new java.text.SimpleDateFormat("EEEE, dd MMM yyyy", Locale.ENGLISH).format(new java.util.Date()) + " Mahesh 📅");
            return;
        }
        if (low.contains("alarm")) {
            String n = text.replaceAll("[^0-9]", "");
            int hr = n.isEmpty() ? 7 : Integer.parseInt(n.substring(0, Math.min(2, n.length())));
            if (hr > 23) hr = 7;
            reply(text, hr + " ki alarm peduthunna Mahesh ⏰");
            Intent ai = new Intent(android.provider.AlarmClock.ACTION_SET_ALARM);
            ai.putExtra(android.provider.AlarmClock.EXTRA_HOUR, hr);
            ai.putExtra(android.provider.AlarmClock.EXTRA_MINUTES, 0);
            try { startActivity(ai); } catch (Exception e) {}
            return;
        }
        if (low.contains("volume")) {
            android.media.AudioManager am = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
            boolean up = !low.contains("down");
            for (int i = 0; i < 3; i++) am.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC, up ? 1 : -1, android.media.AudioManager.FLAG_SHOW_UI);
            reply(text, up ? "Volume penchanu Mahesh 🔊" : "Volume tagginchanu Mahesh 🔉");
            return;
        }
        if (low.contains("youtube") && (low.contains("search") || low.contains("play") || low.contains("song") || low.contains("pata"))) {
            String q = low.replaceAll("\\b(youtube|lo|search|cheye|play|song|pata)\\b", " ").trim();
            openUrl(text, "YouTube lo " + (q.isEmpty() ? "songs" : q) + " search chesthunna Mahesh ▶️", "https://www.youtube.com/results?search_query=" + Uri.encode(q.isEmpty() ? "telugu songs" : q));
            return;
        }
        if (low.contains("whatsapp") && (low.contains("pampu") || low.contains("message") || low.contains("msg"))) {
            String m = low;
            if (m.contains(" ani")) m = m.substring(0, m.indexOf(" ani"));
            m = m.replaceAll("\\b(whatsapp|lo|message|msg|pampu|cheye)\\b", " ").trim();
            openUrl(text, "WhatsApp message ready Mahesh 💬", "https://wa.me/?text=" + Uri.encode(m.isEmpty() ? "hi" : m));
            return;
        }
        if (low.contains("call")) {
            openUrl(text, "Call chesthunna Mahesh 📞", "tel:" + text.replaceAll("[^0-9]", ""));
            return;
        }
        if (low.contains("camera") || low.contains("photo")) {
            reply(text, "Camera open chesthunna Mahesh 📷");
            try { startActivity(new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)); } catch (Exception e) {}
            return;
        }
        if (low.contains("weather")) { openUrl(text, "Weather choopisthunna Mahesh 🌦️", "https://www.google.com/search?q=weather+Nellore"); return; }
        if (low.contains("news")) { openUrl(text, "News choopisthunna Mahesh 📰", "https://www.google.com/search?q=latest+news+Telugu"); return; }
        if (low.contains("google")) {
            String q = low.replaceAll("\\b(google|lo|search|cheye)\\b", " ").trim();
            openUrl(text, "Google lo search chesthunna Mahesh 🔍", "https://www.google.com/search?q=" + Uri.encode(q.isEmpty() ? "news" : q));
            return;
        }
        if (low.contains("maps") || low.contains("map")) {
            String q = low.replaceAll("\\b(maps|map|lo|open|cheye)\\b", " ").trim();
            openUrl(text, "Maps choopisthunna Mahesh 🗺️", "geo:0,0?q=" + Uri.encode(q.isEmpty() ? "Nellore" : q));
            return;
        }
        if (low.contains("wifi")) { reply(text, "WiFi settings Mahesh 📶"); startActivity(new Intent(android.provider.Settings.ACTION_WIFI_SETTINGS)); return; }
        if (low.contains("bluetooth")) { reply(text, "Bluetooth settings Mahesh"); startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)); return; }
        if (low.contains("settings")) { reply(text, "Settings open chesthunna Mahesh ⚙️"); startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS)); return; }
        if (low.contains("calculator")) {
            reply(text, "Calculator Mahesh 🧮");
            try { Intent ci = new Intent(Intent.ACTION_MAIN); ci.addCategory(Intent.CATEGORY_APP_CALCULATOR); startActivity(ci); } catch (Exception e) {}
            return;
        }
        if (low.contains("sms")) { openUrl(text, "SMS open chesthunna Mahesh ✉️", "sms:"); return; }
        if (low.contains("joke")) {
            String[] j = {"Teacher: Homework enduku cheyaledu? Student: Current ledu sir, kani phone charge undi 😂", "Doctor: Exercise cheyali. Patient: Phone scroll cheyadam exercise kadha sir? 😂", "Nenu battery ni, nuvvu charger vi Mahesh 😂"};
            reply(text, j[new java.util.Random().nextInt(j.length)]);
            return;
        }
        if (low.contains("nee peru") || low.contains("your name")) { reply(text, "Nenu Mahesh AI ni, nuvve nannu tayaru chesav 😎"); return; }
        if (low.contains("naa peru") || low.contains("my name")) { reply(text, "Nee peru Mahesh Babu 👑"); return; }
        if (low.contains("thanks")) { reply(text, "Welcome Mahesh 😊"); return; }
        if (low.equals("hi") || low.contains("hello") || low.contains("hey")) { reply(text, "Hello Mahesh 👋 Em cheyali cheppu?"); return; }

        if (low.contains("youtube")) { openApp(text, "YouTube", "com.google.android.youtube"); return; }
        if (low.contains("whatsapp")) { openApp(text, "WhatsApp", "com.whatsapp"); return; }
        if (low.contains("instagram")) { openApp(text, "Instagram", "com.instagram.android"); return; }
        if (low.contains("chrome")) { openApp(text, "Chrome", "com.android.chrome"); return; }
        if (low.contains("facebook")) { openApp(text, "Facebook", "com.facebook.katana"); return; }
        if (low.contains("telegram")) { openApp(text, "Telegram", "org.telegram.messenger"); return; }
        if (low.contains("gmail")) { openApp(text, "Gmail", "com.google.android.gm"); return; }

        openUrl(text, "Google lo answer vethukuthunna Mahesh 🔍", "https://www.google.com/search?q=" + Uri.encode(text));
    }
}
