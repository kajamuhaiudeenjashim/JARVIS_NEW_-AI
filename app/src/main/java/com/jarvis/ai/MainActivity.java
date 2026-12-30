
package com.jarvis.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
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
    private boolean tamilMode = false;

    private static final int SPEECH_REQUEST = 100;
    private static final int AUDIO_PERMISSION = 101;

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

        status = new TextView(this);
        status.setText("JARVIS Ready!");
        status.setTextColor(Color.WHITE);
        status.setTextSize(18);

        input = new EditText(this);
        input.setHint("தமிழ் அல்லது English-ல் பேசுங்கள்");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);

        Button listen = new Button(this);
        listen.setText("🎤 TALK TO JARVIS");

        Button ask = new Button(this);
        ask.setText("ASK JARVIS");

        Button youtube = new Button(this);
        youtube.setText("OPEN YOUTUBE");

        Button whatsapp = new Button(this);
        whatsapp.setText("OPEN WHATSAPP");

        Button camera = new Button(this);
        camera.setText("OPEN CAMERA");

        layout.addView(title);
        layout.addView(status);
        layout.addView(input);
        layout.addView(listen);
        layout.addView(ask);
        layout.addView(youtube);
        layout.addView(whatsapp);
        layout.addView(camera);

        setContentView(layout);

        voice = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                voice.setLanguage(new Locale("ta", "IN"));
                status.setText("JARVIS Ready!");
            }
        });

        listen.setOnClickListener(v -> startListening());

        ask.setOnClickListener(v ->
                reply(input.getText().toString()));

        youtube.setOnClickListener(v ->
                openLink("https://www.youtube.com"));

        whatsapp.setOnClickListener(v ->
                openLink("https://wa.me/"));

        camera.setOnClickListener(v -> openCamera());
    }

    private void reply(String question) {

        String q = question.toLowerCase().trim();
        String answer;

        if (q.isEmpty()) {
            answer = "ஏதாவது சொல்லுங்கள் சார்.";
        } else if (q.contains("hello") || q.contains("hi")
                || q.contains("வணக்கம்")) {
            answer = "வணக்கம் சார்! நான் ஜார்விஸ். உங்களுக்கு என்ன உதவி வேண்டும்?";
        } else if (q.contains("how are you")
                || q.contains("எப்படி இருக்க")) {
            answer = "நான் நன்றாக இருக்கிறேன் சார். நீங்கள் எப்படி இருக்கிறீர்கள்?";
        } else if (q.contains("your name")
                || q.contains("who are you")
                || q.contains("உன் பெயர்")) {
            answer = "என் பெயர் ஜார்விஸ். நான் உங்கள் தனிப்பட்ட உதவியாளர்.";
        } else if (q.contains("open youtube")
                || q.contains("யூடியூப்")) {
            answer = "யூடியூப் திறக்கிறேன் சார்.";
            openLink("https://www.youtube.com");
        } else if (q.contains("open whatsapp")
                || q.contains("வாட்ஸ்அப்")) {
            answer = "வாட்ஸ்அப் திறக்கிறேன் சார்.";
            openLink("https://wa.me/");
        } else if (q.contains("open camera")
                || q.contains("கேமரா")) {
            answer = "கேமரா திறக்கிறேன் சார்.";
            openCamera();
        } else if (q.contains("நன்றி")) {
            answer = "உங்களை மகிழ்விப்பதில் சந்தோஷம் சார்.";
        } else {
            answer = "மன்னிக்கவும் சார். இன்னும் கற்றுக்கொண்டு இருக்கிறேன். மீண்டும் சொல்லுங்கள்.";
        }

        status.setText(answer);

        if (voice != null) {
            voice.setLanguage(new Locale("ta", "IN"));
            voice.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "JARVIS");
        }
    }

    private void openLink(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            status.setText("App திறக்க முடியவில்லை.");
        }
    }

    private void openCamera() {
        try {
            Intent intent =
                    new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            startActivity(intent);
        } catch (Exception e) {
            status.setText("கேமரா கிடைக்கவில்லை.");
        }
    }

    private void startListening() {

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    AUDIO_PERMISSION);
            return;
        }

        try {
            Intent intent = new Intent(
                    RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

            intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

            intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    "ta-IN");

            intent.putExtra(
                    RecognizerIntent.EXTRA_PROMPT,
                    "ஜார்விஸிடம் பேசுங்கள்");

            startActivityForResult(intent, SPEECH_REQUEST);

        } catch (Exception e) {
            status.setText("குரல் வசதி கிடைக்கவில்லை.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode,
            int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SPEECH_REQUEST
                && resultCode == RESULT_OK && data != null) {

            ArrayList<String> results =
                    data.getStringArrayListExtra(
                            RecognizerIntent.EXTRA_RESULTS);

            if (results != null && !results.isEmpty()) {
                input.setText(results.get(0));
                reply(results.get(0));
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == AUDIO_PERMISSION
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startListening();
        }
    }

    @Override
    protected void onDestroy() {
        if (voice != null) {
            voice.shutdown();
        }
        super.onDestroy();
    }
}



        
