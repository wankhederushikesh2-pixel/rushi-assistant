package com.rushi.assistant;

import android.app.Activity;
import android.content.Intent;
import android.hardware.camera2.CameraManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity implements RecognitionListener {
    SpeechRecognizer sr;
    TextToSpeech tts;
    TextView tv;
    Button b;
    boolean on = false;
    Handler h = new Handler();
    Runnable again = () -> { if (on) listen(); };

    protected void onCreate(Bundle s) {
        super.onCreate(s);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(40, 80, 40, 40);
        b = new Button(this);
        b.setText("Start");
        tv = new TextView(this);
        tv.setTextSize(22);
        l.addView(b);
        l.addView(tv);
        setContentView(l);
        tts = new TextToSpeech(this, st -> {});
        sr = SpeechRecognizer.createSpeechRecognizer(this);
        sr.setRecognitionListener(this);
        requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, 1);
        b.setOnClickListener(v -> {
            if (on) stop();
            else { on = true; b.setText("Stop"); listen(); }
        });
    }

    void listen() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN");
        sr.startListening(i);
    }

    void stop() {
        on = false;
        b.setText("Start");
        h.removeCallbacks(again);
        sr.cancel();
    }

    protected void onStop() {
        super.onStop();
        stop();
    }

    void restart() {
        h.removeCallbacks(again);
        if (on) h.postDelayed(again, 700);
    }

    void say(String t) {
        tv.setText(t);
        tts.speak(t, TextToSpeech.QUEUE_FLUSH, null, "r");
    }

    void handle(String t) {
        tv.setText(t);
        String x = t.replace("rishi", "rushi").replace("ruchi", "rushi");
        int k = x.indexOf("rushi");
        if (k < 0) return;
        String c = x.substring(k + 5).trim();
        if (c.contains("time")) say(new SimpleDateFormat("h:mm a").format(new Date()));
        else if (c.contains("torch")) torch(!c.contains("off") && !c.contains("band"));
        else if (c.contains("youtube")) startActivity(new Intent(Intent.ACTION_VIEW,
            Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(c.replace("youtube", "")))));
        else say("Haan, bolo");
    }

    void torch(boolean v) {
        try {
            CameraManager m = (CameraManager) getSystemService(CAMERA_SERVICE);
            m.setTorchMode(m.getCameraIdList()[0], v);
        } catch (Exception e) { say("Torch nahi chali"); }
    }

    public void onResults(Bundle r) {
        ArrayList<String> a = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (a != null && !a.isEmpty()) handle(a.get(0).toLowerCase());
        restart();
    }
    public void onError(int e) { restart(); }
    public void onReadyForSpeech(Bundle p) {}
    public void onBeginningOfSpeech() {}
    public void onRmsChanged(float r) {}
    public void onBufferReceived(byte[] d) {}
    public void onEndOfSpeech() {}
    public void onPartialResults(Bundle p) {}
    public void onEvent(int t, Bundle p) {}
}
