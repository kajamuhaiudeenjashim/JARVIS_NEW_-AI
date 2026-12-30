package com.jarvis.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

public class MainActivity extends Activity {

    private TextToSpeech voice;
    private EditText input;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25, 25, 25, 25);
        layout.setBackgroundColor(Color.rgb(5, 12, 28));

        TextView title = new TextView(this);
        title.setText("J.A.R.V.I.S");
        title.setTextSize(36);
        title.setTextColor(Color.CYAN);
        title.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("Hello! I am JARVIS.");
        status.setTextColor(Color.WHITE);
        status.setTextSize(18);

        input = new EditText(this);
        input.setHint("Type Tamil or English...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);

        Button speak = new Button(this);
        speak.setText("JARVIS SPEAK");

        layout.addView(title);
        layout.addView(status);
        layout.addView(input);
        layout.addView(speak);

        setContentView(layout);

        voice = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                voice.setPitch(0.80f);
                voice.setSpeechRate(0.88f);
                status.setText("JARVIS Voice Ready!");
            }
        });

        speak.setOnClickListener(v -> {
            String message = input.getText().toString().trim();

            if (message.isEmpty()) {
                message = "Hello! How can I help you?";
            }

            boolean tamil = message.matches(".*[\\u0B80-\\u0BFF].*");

            Locale language = tamil
                    ? new Locale("ta", "IN")
                    : Locale.UK;

            int result = voice.setLanguage(language);

            if (result >= 0) {
                status.setText("JARVIS is speaking...");
                voice.speak(message, TextToSpeech.QUEUE_FLUSH,
                        null, "jarvis_voice");
            } else {
                status.setText("This language voice is unavailable.");
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (voice != null) {
            voice.shutdown();
        }
        super.onDestroy();
    }
}
