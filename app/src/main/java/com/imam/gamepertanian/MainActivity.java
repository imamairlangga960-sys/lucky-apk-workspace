package com.imam.gamepertanian;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {

    TextToSpeech tts;
    TextView teks;
    boolean ttsSiap = false;

    void bicara(String kalimat) {
        teks.setText(kalimat);
        if (ttsSiap) {
            tts.speak(kalimat, TextToSpeech.QUEUE_FLUSH, null, "game");
        }
    }

    Button buatTombol(String nama) {
        Button b = new Button(this);
        b.setText(nama);
        b.setTextSize(24);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 220);
        p.setMargins(20, 20, 20, 20);
        b.setLayoutParams(p);
        return b;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int hasil = tts.setLanguage(new Locale("id", "ID"));
                if (hasil != TextToSpeech.LANG_MISSING_DATA &&
                    hasil != TextToSpeech.LANG_NOT_SUPPORTED) {
                    ttsSiap = true;
                }
            }
        });

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(30, 30, 30, 30);

        teks = new TextView(this);
        teks.setText("Game Pertanian Audio\nTekan tombol MULAI");
        teks.setTextSize(26);
        teks.setGravity(Gravity.CENTER);
        root.addView(teks);

        Button btnMulai = buatTombol("MULAI");
        btnMulai.setOnClickListener(v ->
            bicara("Selamat pagi. Hari ke satu, musim semi. Cuaca cerah. Jam enam pagi. Kamu ada di lahan pertanian."));
        root.addView(btnMulai);

        Button btnCangkul = buatTombol("CANGKUL");
        btnCangkul.setOnClickListener(v ->
            bicara("Kamu mencangkul petak satu. Tanah siap ditanam."));
        root.addView(btnCangkul);

        Button btnSiram = buatTombol("SIRAM");
        btnSiram.setOnClickListener(v ->
            bicara("Kamu menyiram tanaman. Tanah jadi basah."));
        root.addView(btnSiram);

        Button btnTidur = buatTombol("TIDUR");
        btnTidur.setOnClickListener(v ->
            bicara("Kamu tidur. Hari ke dua, musim semi. Tanaman tumbuh jadi tunas kecil."));
        root.addView(btnTidur);

        setContentView(root);
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}