
package com.bujjukutty.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final String API_URL =
        "https://late-mud-bd78.manikandan96-mk10.workers.dev";

    private LinearLayout messages;
    private EditText input;
    private Button send;
    private ScrollView scroll;

    private final ExecutorService executor =
        Executors.newSingleThreadExecutor();

    private final Handler handler =
        new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 20, 20, 20);
        root.setBackgroundColor(Color.rgb(20, 20, 35));

        TextView title = new TextView(this);
        title.setText("Bujjukutty AI");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your Personal AI Assistant");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        scroll = new ScrollView(this);

        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(5, 15, 5, 15);

        scroll.addView(messages);

        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);

        input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Ask Bujjukutty AI...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);

        bottom.addView(input, new LinearLayout.LayoutParams(
            0, -2, 1
        ));

        send = new Button(this);
        send.setText("Send");
        bottom.addView(send);

        root.addView(bottom);

        setContentView(root);

        addMessage("Bujjukutty AI",
            "Vanakkam! என்னிடம் எதையும் கேட்கலாம்.");

        send.setOnClickListener(v -> sendMessage());
    }

    private void addMessage(String name, String text) {
        TextView view = new TextView(this);
        view.setText(name + ":\n" + text);
        view.setTextColor(Color.WHITE);
        view.setTextSize(16);
        view.setPadding(12, 12, 12, 12);

        messages.addView(view);

        scroll.post(() ->
            scroll.fullScroll(View.FOCUS_DOWN)
        );
    }

    private void sendMessage() {
        String message = input.getText().toString().trim();

        if (message.isEmpty()) return;

        addMessage("You", message);
        input.setText("");
        send.setEnabled(false);

        addMessage("Bujjukutty AI", "Thinking...");

        executor.execute(() -> {
            String answer;

            try {
                URL url = new URL(API_URL);
                HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(20000);
                connection.setReadTimeout(60000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                    "Content-Type", "application/json"
                );

                JSONObject body = new JSONObject();
                body.put("message", message);

                try (OutputStream os =
                    connection.getOutputStream()) {
                    os.write(body.toString().getBytes("UTF-8"));
                }

                int status = connection.getResponseCode();

                java.io.InputStream stream =
                    status >= 200 && status < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();

                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, "UTF-8")
                );

                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }

                reader.close();

                JSONObject json =
                    new JSONObject(result.toString());

                answer = status >= 200 && status < 300
                    ? json.optString("reply", "No reply received")
                    : "Error: " + json.optString(
                        "error", "Server error"
                    );

                connection.disconnect();

            } catch (Exception e) {
                answer = "Connection error: " + e.getMessage();
            }

            final String finalAnswer = answer;

            handler.post(() -> {
                int count = messages.getChildCount();

                if (count > 0) {
                    messages.removeViewAt(count - 1);
                }

                addMessage("Bujjukutty AI", finalAnswer);
                send.setEnabled(true);
            });
        });
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }
}
