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
import com.google.mlkit.nl.languageid.LanguageIdentification;
import com.google.mlkit.nl.languageid.LanguageIdentifier;

public class MainActivity extends Activity {

    private TextToSpeech voice;
    private EditText input;
    private TextView status;
    private boolean voiceReady = false;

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
        input.setHint("Type Tamil or English");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);

        Button listen = new Button(this);
        listen.setText("TALK TO JARVIS");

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
                voiceReady = true;
                status.setText("JARVIS Ready!");
            } else {
                status.setText("Voice engine unavailable");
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

    private boolean isTamil(String text) {
        return text.matches("(?s).*[\u0B80-\u0BFF].*");
    }

    private void reply(String question) {

        String q = question.toLowerCase(Locale.ROOT).trim();
        boolean tamil = isTamil(question);

        String answer;

        if (q.isEmpty()) {

            answer = tamil
                    ? "ஏதாவது சொல்லுங்கள் சார்."
                    : "Please tell me something, sir.";

        } else if (q.contains("வணக்கம்")
                || q.contains("hello")
                || q.equals("hi")) {

            answer = tamil
                    ? "வணக்கம் சார்! நான் ஜார்விஸ். எப்படி உதவ வேண்டும்?"
                    : "Hello sir! I am JARVIS. How can I help you?";

        } else if (q.contains("எப்படி இருக்க")
                || q.contains("how are you")) {

            answer = tamil
                    ? "நான் நன்றாக இருக்கிறேன் சார். நீங்கள் எப்படி இருக்கிறீர்கள்?"
                    : "I am doing great, sir. How are you?";

        } else if (q.contains("உன் பெயர்")
                || q.contains("your name")
                || q.contains("who are you")) {

            answer = tamil
                    ? "என் பெயர் ஜார்விஸ். நான் உங்கள் தனிப்பட்ட உதவியாளர்."
                    : "My name is JARVIS. I am your personal assistant.";

        } else if (q.contains("யூடியூப்")
                || q.contains("open youtube")) {

            answer = tamil
                    ? "யூடியூப் திறக்கிறேன் சார்."
                    : "Opening YouTube, sir.";

            openLink("https://www.youtube.com");

        } else if (q.contains("வாட்ஸ்அப்")
                || q.contains("open whatsapp")) {

            answer = tamil
                    ? "வாட்ஸ்அப் திறக்கிறேன் சார்."
                    : "Opening WhatsApp, sir.";

            openLink("https://wa.me/");

        } else if (q.contains("கேமரா")
                || q.contains("open camera")) {

            answer = tamil
                    ? "கேமரா திறக்கிறேன் சார்."
                    : "Opening camera, sir.";

            openCamera();

        } else if (q.contains("நன்றி")
                || q.contains("thank you")) {

            answer = tamil
                    ? "உங்களுக்கு உதவியதில் மகிழ்ச்சி சார்."
                    : "You are welcome, sir.";

        } else {

            answer = tamil
                    ? "மன்னிக்கவும் சார். இந்தக் கேள்விக்கு இன்னும் பதில் கற்றுக்கொள்ளவில்லை."
                    : "Sorry sir, I am still learning. Please try another command.";
        }

        status.setText(answer);

        if (voiceReady && voice != null) {

            Locale language = tamil
                    ? new Locale("ta", "IN")
                    : new Locale("en", "IN");

            int result = voice.setLanguage(language);

            if (result == TextToSpeech.LANG_MISSING_DATA
                    || result == TextToSpeech.LANG_NOT_SUPPORTED) {

                status.setText(answer +
                        "\nVoice data unavailable.");

                return;
            }

            voice.speak(
                    answer,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "JARVIS"
            );
        }
    }

    private void openLink(String url) {
        try {
            startActivity(
                    new Intent(Intent.ACTION_VIEW, Uri.parse(url))
            );
        } catch (Exception e) {
            status.setText("Unable to open app.");
        }
    }

    private void openCamera() {
        try {
            startActivity(
                    new Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            );
        } catch (Exception e) {
            status.setText("Camera is not available.");
        }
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

        try {
            Intent intent = new Intent(
                    RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            );

            intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            );

            intent.putExtra(
                    RecognizerIntent.EXTRA_PROMPT,
                    "Speak Tamil or English to JARVIS"
            );

            startActivityForResult(intent, SPEECH_REQUEST);

        } catch (Exception e) {
            status.setText("Speech recognition unavailable.");
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SPEECH_REQUEST
                && resultCode == RESULT_OK
                && data != null) {

            ArrayList<String> results =
                    data.getStringArrayListExtra(
                            RecognizerIntent.EXTRA_RESULTS
                    );

            if (results != null && !results.isEmpty()) {
                input.setText(results.get(0));
                reply(results.get(0));
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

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
