package com.mahesh.agent;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(60, 60, 60, 60);

        TextView title = new TextView(this);
        title.setText("Mahesh Agent");
        title.setTextSize(32);
        title.setGravity(Gravity.CENTER);

        TextView msg = new TextView(this);
        msg.setText("Nenu ready ga unnanu");
        msg.setTextSize(18);
        msg.setGravity(Gravity.CENTER);
        msg.setPadding(0, 40, 0, 40);

        Button btn = new Button(this);
        btn.setText("Tap Chey");
        btn.setOnClickListener(v -> msg.setText("Super Mahesh, app pani chestundi!"));

        layout.addView(title);
        layout.addView(msg);
        layout.addView(btn);

        setContentView(layout);
    }
}
