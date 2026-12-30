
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
