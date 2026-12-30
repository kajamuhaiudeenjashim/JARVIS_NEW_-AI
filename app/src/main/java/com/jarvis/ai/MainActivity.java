package com.jarvis.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.content.pm.PackageManager;
import android.Manifest;
import android.widget.*;
import android.graphics.Color;
import android.view.Gravity;
import java.util.Locale;
import java.util.ArrayList;

public class MainActivity extends Activity {

    private TextToSpeech voice;
    private EditText input;
    private TextView status;

    private static final int SPEECH_REQUEST = 100;
    private static final int AUDIO_PERMISSION = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25,25,25,25);
        layout.setBackgroundColor(Color.rgb(5,12,28));

        TextView title = new TextView(this);
        title.setText("J.A.R.V.I.S");
        title.setTextSize(36);
        title.setTextColor(Color.CYAN);

        status = new TextView(this);
        status.setText("JARVIS is ready!");
        status.setTextColor(Color.WHITE);
        status.setTextSize(18);

        input = new EditText(this);
        input.setHint("Speak or type here");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);

        Button listen = new Button(this);
        listen.setText("🎤 TALK TO JARVIS");

        Button speak = new Button(this);
        speak.setText("🔊 JARVIS SPEAK");

        layout.addView(title);
        layout.addView(status);
        layout.addView(input);
        layout.addView(listen);
        layout.addView(speak);

        setContentView(layout);

        voice = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                voice.setLanguage(Locale.UK);
                status.setText("JARVIS Ready!");
            }
        });

        listen.setOnClickListener(v -> startListening());

        speak.setOnClickListener(v -> {
            String message = input.getText().toString();
            if (!message.isEmpty()) {
                voice.speak(message,
                    TextToSpeech.QUEUE_FLUSH, null, "jarvis");
            }
        });
    }

    private void startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO},
                AUDIO_PERMISSION
            );
            return;
        }

        Intent intent = new Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_DETECTION_ALLOWED,
            true
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_PROMPT,
            "Speak to JARVIS"
        );

        startActivityForResult(intent, SPEECH_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode,
            int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SPEECH_REQUEST
                && resultCode == RESULT_OK && data != null) {

            ArrayList<String> results =
                data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                );

            if (results != null && !results.isEmpty()) {
                input.setText(results.get(0));
                status.setText("I heard you!");
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        );

        if (requestCode == AUDIO_PERMISSION
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startListening();
        }
    }

    @Override
    protected void onDestroy() {
        if (voice != null) voice.shutdown();
        super.onDestroy();
    }
}
