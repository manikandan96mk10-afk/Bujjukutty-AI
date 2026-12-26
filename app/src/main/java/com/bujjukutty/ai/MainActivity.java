package com.bujjukutty.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Button;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);
        layout.setBackgroundColor(Color.rgb(20, 20, 35));

        TextView title = new TextView(this);
        title.setText("Bujjukutty AI");
        title.setTextSize(30);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your Personal AI Assistant");
        subtitle.setTextSize(16);
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);

        EditText input = new EditText(this);
        input.setHint("Ask me anything...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);

        Button send = new Button(this);
        send.setText("Send");

        TextView response = new TextView(this);
        response.setText("Vanakkam! I am Bujjukutty AI.");
        response.setTextColor(Color.WHITE);
        response.setTextSize(18);

        send.setOnClickListener(v -> {
            String message = input.getText().toString();
            response.setText("You said: " + message);
        });

        layout.addView(title);
        layout.addView(subtitle);
        layout.addView(input);
        layout.addView(send);
        layout.addView(response);

        setContentView(layout);
    }
}
