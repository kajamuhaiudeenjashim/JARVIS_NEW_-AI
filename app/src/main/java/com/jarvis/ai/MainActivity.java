
package com.jarvis.ai;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.mlkit.nl.languageid.LanguageIdentification;
import com.google.mlkit.nl.languageid.LanguageIdentifier;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    private TextToSpeech voice;
    private EditText input;
    private TextView status;
    private boolean voiceReady = false;
    private LanguageIdentifier languageIdentifier;

    private static final int SPEECH_REQUEST = 100;
    private static final int AUDIO_PERMISSION = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);

FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();
firebaseAppCheck.installAppCheckProviderFactory(
    DebugAppCheckProviderFactory.getInstance()
);

        languageIdentifier = LanguageIdentification.getClient();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 40, 30, 30);

        TextView heading = new TextView(this);
        heading.setText("J.A.R.V.I.S");
        heading.setTextSize(30);
        heading.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        layout.addView(heading);

        status = new TextView(this);
        status.setText("Hello! I am JARVIS. How can I help?");
        status.setTextSize(18);
        layout.addView(status);

        input = new EditText(this);
        input.setHint("Type your message...");
        layout.addView(input);

        Button send = new Button(this);
        send.setText("SEND");
        layout.addView(send);

        Button speak = new Button(this);
        speak.setText("🎤 TALK TO JARVIS");
        layout.addView(speak);

        Button camera = new Button(this);
        camera.setText("OPEN CAMERA");
        layout.addView(camera);

        Button search = new Button(this);
        search.setText("GOOGLE SEARCH");
        layout.addView(search);

        setContentView(layout);

        voice = new TextToSpeech(this, result -> {
            voiceReady = result == TextToSpeech.SUCCESS;
            if (voiceReady) {
                voice.setLanguage(Locale.US);
            }
        });

        send.setOnClickListener(v -> {
            String question = input.getText().toString().trim();
            if (!question.isEmpty()) {
                reply(question);
            }
        });

        speak.setOnClickListener(v -> startListening());
        camera.setOnClickListener(v -> openCamera());

        search.setOnClickListener(v -> {
            String query = input.getText().toString().trim();
            if (!query.isEmpty()) {
                openLink("https://www.google.com/search?q="
                        + Uri.encode(query));
            }
        });
    }

    private boolean isTamil(String text) {
        return text.matches("(?s).*[\u0B80-\u0BFF].*");
    }

    private void reply(String question) {
        if (isTamil(question)) {
            giveAnswer(question, true);
            return;
        }

        languageIdentifier.identifyLanguage(question)
                .addOnSuccessListener(languageCode -> {
                    boolean tamil = "ta".equals(languageCode);
                    giveAnswer(question, tamil);
                })
                .addOnFailureListener(e -> giveAnswer(question, false));
    }

    private void giveAnswer(String question, boolean tamil) {
        String q = question.toLowerCase(Locale.ROOT);
        String answer;

        if (tamil) {
            if (q.contains("வணக்கம்")) {
                answer = "வணக்கம்! நான் ஜார்விஸ். உங்களுக்கு எப்படி உதவ வேண்டும்?";
            } else if (q.contains("பெயர்")) {
                answer = "என் பெயர் ஜார்விஸ்.";
            } else if (q.contains("நன்றி")) {
                answer = "மகிழ்ச்சி! உங்களுக்கு உதவுவதில் சந்தோஷம்.";
            } else if (q.contains("எப்படி இருக்க")) {
                answer = "நான் நன்றாக இருக்கிறேன். நீங்கள் எப்படி இருக்கிறீர்கள்?";
            } else {
                answer = "மன்னிக்கவும். இந்தக் கேள்விக்கான பதில் எனக்குத் தெரியவில்லை. Google-ல் தேடலாம்.";
            }
        } else {
            if (q.contains("hello") || q.contains("hi")) {
                answer = "Hello! I am JARVIS. How can I help you?";
            } else if (q.contains("your name")) {
                answer = "My name is JARVIS, your personal assistant.";
            } else if (q.contains("how are you")) {
                answer = "I am doing great. How can I help you?";
            } else if (q.contains("time")) {
                answer = "You can check the current time on your phone.";
            } else if (q.contains("open camera")) {
                answer = "Opening camera.";
                speak(answer, false);
                openCamera();
                return;
            } else if (q.contains("google")) {
                answer = "Opening Google.";
                speak(answer, false);
                openLink("https://www.google.com");
                return;
            } else {
                answer = "I am still learning. You can ask me a simple question or use Google Search.";
            }
        }

        speak(answer, tamil);
    }

    private void speak(String message, boolean tamil) {
        status.setText(message);

        if (voiceReady && voice != null) {
            voice.setLanguage(
                    tamil ? new Locale("ta", "IN") : Locale.US
            );

            voice.speak(
                    message,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "JARVIS"
            );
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
                    "Speak to JARVIS"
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
                requestCode, permissions, grantResults
        );

        if (requestCode == AUDIO_PERMISSION
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startListening();
        }
    }

    private void openLink(String url) {
        try {
            startActivity(
                    new Intent(Intent.ACTION_VIEW, Uri.parse(url))
            );
        } catch (Exception e) {
            status.setText("Unable to open link.");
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

    @Override
    protected void onDestroy() {
        if (voice != null) {
            voice.shutdown();
        }

        if (languageIdentifier != null) {
            languageIdentifier.close();
        }

        super.onDestroy();
    }
}
