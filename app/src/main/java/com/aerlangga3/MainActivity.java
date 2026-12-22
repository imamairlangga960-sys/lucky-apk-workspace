package com.aerlangga3;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.media.ToneGenerator;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static class RuteSurabaya {
        final String asal;
        final String tujuan;
        final int jarakMeter;
        final long tarif;

        RuteSurabaya(String asal, String tujuan, int jarakMeter, long tarif) {
            this.asal = asal;
            this.tujuan = tujuan;
            this.jarakMeter = jarakMeter;
            this.tarif = tarif;
        }
    }

    private final List<RuteSurabaya> daftarRute = new ArrayList<>();
    private final Random random = new Random();

    private EditText etNamaTukangBecak;
    private TextView tvUang;
    private TextView tvStatusPerjalanan;
    private TextView tvRintangan;
    private TextView tvInfoPenumpang;
    private Button btnPedal;
    private Button btnRem;
    private Button btnKiri;
    private Button btnKanan;
    private Button btnAksiPenumpang;

    private MediaPlayer bgmPlayer;
    private ToneGenerator toneGenerator;

    private final Handler gameHandler = new Handler(Looper.getMainLooper());
    private final Handler rintanganHandler = new Handler(Looper.getMainLooper());

    private long uangTerkumpul = 0L;
    private boolean adaPenumpang = false;
    private RuteSurabaya ruteAktif = null;
    private int jarakTempuhMeter = 0;

    private double kecepatanMeterPerDetik = 0.0;
    private long waktuKayuhTerakhirMs = 0L;
    private boolean sedangMengerem = false;

    private String rintanganAktif = null; // "KIRI", "KANAN", atau null
    private boolean giliranRintanganKanan = true;

    private static final long TIMEOUT_KAYUH_MS = 1400L;
    private static final long INTERVAL_RINTANGAN_MS = 60_000L; // 1 menit

    private final Runnable gameLoopRunnable = new Runnable() {
        @Override
        public void run() {
            updateGameTick();
            gameHandler.postDelayed(this, 500L);
        }
    };

    private final Runnable rintanganKananRunnable = new Runnable() {
        @Override
        public void run() {
            if (rintanganAktif == null) {
                munculkanRintangan("KANAN");
            }
            rintanganHandler.postDelayed(this, INTERVAL_RINTANGAN_MS);
        }
    };

    private final Runnable rintanganKiriRunnable = new Runnable() {
        @Override
        public void run() {
            if (rintanganAktif == null) {
                munculkanRintangan("KIRI");
            }
            rintanganHandler.postDelayed(this, INTERVAL_RINTANGAN_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        initDaftarRuteSurabaya();
        initAudio();
        buildProgrammaticUI();
        setupDoubleTapControls();
        refreshUI();

        waktuKayuhTerakhirMs = System.currentTimeMillis();
        gameHandler.postDelayed(gameLoopRunnable, 500L);

        // Jadwal rintangan: 1 menit pertama belok kanan, 1 menit berikutnya belok kiri (berulang tiap 1 menit)
        rintanganHandler.postDelayed(rintanganKananRunnable, INTERVAL_RINTANGAN_MS);
        rintanganHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                rintanganHandler.postDelayed(rintanganKiriRunnable, INTERVAL_RINTANGAN_MS);
            }
        }, INTERVAL_RINTANGAN_MS / 2);
    }

    private void initDaftarRuteSurabaya() {
        daftarRute.add(new RuteSurabaya("Wonokromo", "Terminal Joyoboyo", 500, 20000));
        daftarRute.add(new RuteSurabaya("Joyoboyo", "Wonokromo", 500, 20000));
        daftarRute.add(new RuteSurabaya("Joyoboyo", "Tunjungan Plaza", 1000, 30000));
        daftarRute.add(new RuteSurabaya("Tunjungan Plaza", "Joyoboyo", 1000, 30000));
        daftarRute.add(new RuteSurabaya("Wonokromo", "Delta Plaza", 1000, 35000));
        daftarRute.add(new RuteSurabaya("Delta Plaza", "Wonokromo", 1000, 35000));
        daftarRute.add(new RuteSurabaya("Wonokromo", "Tanjung Perak", 2000, 50000));
        daftarRute.add(new RuteSurabaya("Tanjung Perak", "Wonokromo", 2000, 50000));
        daftarRute.add(new RuteSurabaya("Tunjungan Plaza", "Tanjung Perak", 1000, 25000));
        daftarRute.add(new RuteSurabaya("Tanjung Perak", "Tunjungan Plaza", 1000, 25000));
    }

    private void initAudio() {
        toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 80);

        // Opsional: jika file res/raw/kota_surabaya.mp3 tersedia, putar sebagai latar belakang MP3 perkotaan
        int resId = getResources().getIdentifier("kota_surabaya", "raw", getPackageName());
        if (resId != 0) {
            bgmPlayer = MediaPlayer.create(this, resId);
            if (bgmPlayer != null) {
                bgmPlayer.setLooping(true);
                bgmPlayer.setVolume(0.45f, 0.45f);
                bgmPlayer.start();
            }
        }
    }

    private void playAudioCue(int toneType) {
        if (toneGenerator != null) {
            try {
                toneGenerator.startTone(toneType, 140);
            } catch (Exception ignored) {
            }
        }
    }

    private void buildProgrammaticUI() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#101820"));
        root.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // 1. Bagian Atas: EditText Nama Tukang Becak (kiri) + Nominal Uang (kanan atas)
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(12), dp(12), dp(12), dp(12));
        topBar.setBackgroundColor(Color.parseColor("#1B2838"));
        FrameLayout.LayoutParams topParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
        );
        root.addView(topBar, topParams);

        etNamaTukangBecak = new EditText(this);
        etNamaTukangBecak.setHint("Nama Tukang Becak");
        etNamaTukangBecak.setText("Cak Slamet");
        etNamaTukangBecak.setTextColor(Color.WHITE);
        etNamaTukangBecak.setHintTextColor(Color.LTGRAY);
        etNamaTukangBecak.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        etNamaTukangBecak.setSingleLine(true);
        etNamaTukangBecak.setBackground(createCardDrawable("#26384D", 10));
        etNamaTukangBecak.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams etParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        etParams.rightMargin = dp(8);
        topBar.addView(etNamaTukangBecak, etParams);

        tvUang = new TextView(this);
        tvUang.setTextColor(Color.parseColor("#FFD166"));
        tvUang.setTextSize(15f);
        tvUang.setTypeface(Typeface.DEFAULT_BOLD);
        tvUang.setBackground(createCardDrawable("#26384D", 10));
        tvUang.setPadding(dp(12), dp(10), dp(12), dp(10));
        topBar.addView(tvUang, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // 2. Panel Informasi Status & Penumpang (di bawah topBar)
        LinearLayout infoPanel = new LinearLayout(this);
        infoPanel.setOrientation(LinearLayout.VERTICAL);
        infoPanel.setGravity(Gravity.CENTER_HORIZONTAL);
        infoPanel.setPadding(dp(12), dp(8), dp(12), dp(8));
        FrameLayout.LayoutParams infoParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
        );
        infoParams.topMargin = dp(76);
        root.addView(infoPanel, infoParams);

        tvInfoPenumpang = new TextView(this);
        tvInfoPenumpang.setTextColor(Color.parseColor("#A8DADC"));
        tvInfoPenumpang.setTextSize(14f);
        tvInfoPenumpang.setGravity(Gravity.CENTER);
        infoPanel.addView(tvInfoPenumpang);

        tvStatusPerjalanan = new TextView(this);
        tvStatusPerjalanan.setTextColor(Color.WHITE);
        tvStatusPerjalanan.setTextSize(14f);
        tvStatusPerjalanan.setTypeface(Typeface.DEFAULT_BOLD);
        tvStatusPerjalanan.setGravity(Gravity.CENTER);
        infoPanel.addView(tvStatusPerjalanan);

        tvRintangan = new TextView(this);
        tvRintangan.setTextColor(Color.parseColor("#FF6B6B"));
        tvRintangan.setTextSize(14f);
        tvRintangan.setTypeface(Typeface.DEFAULT_BOLD);
        tvRintangan.setGravity(Gravity.CENTER);
        infoPanel.addView(tvRintangan);

        btnAksiPenumpang = new Button(this);
        btnAksiPenumpang.setTextColor(Color.BLACK);
        btnAksiPenumpang.setBackground(createCardDrawable("#06D6A0", 12));
        btnAksiPenumpang.setPadding(dp(14), dp(6), dp(14), dp(6));
        LinearLayout.LayoutParams aksiParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        aksiParams.topMargin = dp(6);
        btnAksiPenumpang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleAksiPenumpang();
            }
        });
        infoPanel.addView(btnAksiPenumpang, aksiParams);

        // 3. Tengah Layar: Perintah PEDAL (Ketuk dua kali untuk mengayuh)
        btnPedal = createControlButton("PEDAL\n(Ketuk 2x untuk mengayuh)", "#118AB2", dp(190), dp(110));
        FrameLayout.LayoutParams pedalParams = new FrameLayout.LayoutParams(
                dp(190), dp(110), Gravity.CENTER
        );
        root.addView(btnPedal, pedalParams);

        // 4. Bagian Kiri Layar: BELOK KIRI (Ketuk dua kali untuk belok kiri)
        btnKiri = createControlButton("BELOK KIRI\n(Ketuk 2x)", "#F77F00", dp(125), dp(110));
        FrameLayout.LayoutParams kiriParams = new FrameLayout.LayoutParams(
                dp(125), dp(110), Gravity.LEFT | Gravity.CENTER_VERTICAL
        );
        kiriParams.leftMargin = dp(10);
        root.addView(btnKiri, kiriParams);

        // 5. Pojok Kanan Layar: BELOK KANAN (Ketuk dua kali untuk belok kanan)
        btnKanan = createControlButton("BELOK KANAN\n(Ketuk 2x)", "#F77F00", dp(125), dp(110));
        FrameLayout.LayoutParams kananParams = new FrameLayout.LayoutParams(
                dp(125), dp(110), Gravity.RIGHT | Gravity.CENTER_VERTICAL
        );
        kananParams.rightMargin = dp(10);
        root.addView(btnKanan, kananParams);

        // 6. Bawah Tengah Layar: REM (Ketuk dua kali untuk berhenti)
        btnRem = createControlButton("REM\n(Ketuk 2x untuk berhenti)", "#EF476F", dp(210), dp(95));
        FrameLayout.LayoutParams remParams = new FrameLayout.LayoutParams(
                dp(210), dp(95), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        remParams.bottomMargin = dp(18);
        root.addView(btnRem, remParams);

        setContentView(root);
    }

    private Button createControlButton(String text, String hexColor, int width, int height) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(13f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(createCardDrawable(hexColor, 16));
        btn.setLayoutParams(new FrameLayout.LayoutParams(width, height));
        return btn;
    }

    private GradientDrawable createCardDrawable(String hexColor, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(hexColor));
        gd.setCornerRadius(dp(radiusDp));
        return gd;
    }

    private void setupDoubleTapControls() {
        attachDoubleTap(btnPedal, new Runnable() {
            @Override
            public void run() {
                onDoubleTapPedal();
            }
        });

        attachDoubleTap(btnRem, new Runnable() {
            @Override
            public void run() {
                onDoubleTapRem();
            }
        });

        attachDoubleTap(btnKiri, new Runnable() {
            @Override
            public void run() {
                onDoubleTapBelok("KIRI");
            }
        });

        attachDoubleTap(btnKanan, new Runnable() {
            @Override
            public void run() {
                onDoubleTapBelok("KANAN");
            }
        });
    }

    private void attachDoubleTap(View target, final Runnable action) {
        final GestureDetector detector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                action.run();
                return true;
            }
        });

        target.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                detector.onTouchEvent(event);
                return true;
            }
        });
    }

    private void handleAksiPenumpang() {
        if (!adaPenumpang) {
            ruteAktif = daftarRute.get(random.nextInt(daftarRute.size()));
            adaPenumpang = true;
            jarakTempuhMeter = 0;
            sedangMengerem = false;
            playAudioCue(ToneGenerator.TONE_PROP_ACK);
            Toast.makeText(this,
                    "Penumpang naik: " + ruteAktif.asal + " -> " + ruteAktif.tujuan,
                    Toast.LENGTH_SHORT).show();
        } else {
            if (!sudahSampaiTujuan()) {
                playAudioCue(ToneGenerator.TONE_PROP_NACK);
                Toast.makeText(this,
                        "Penumpang belum bisa turun! Masih dalam perjalanan ke " + ruteAktif.tujuan,
                        Toast.LENGTH_SHORT).show();
            } else {
                uangTerkumpul += ruteAktif.tarif;
                String tarifFmt = formatRupiah(ruteAktif.tarif);
                adaPenumpang = false;
                ruteAktif = null;
                jarakTempuhMeter = 0;
                kecepatanMeterPerDetik = 0.0;
                playAudioCue(ToneGenerator.TONE_PROP_BEEP2);
                Toast.makeText(this,
                        "Penumpang turun! Ongkos masuk: " + tarifFmt,
                        Toast.LENGTH_LONG).show();
            }
        }
        refreshUI();
    }

    private void onDoubleTapPedal() {
        sedangMengerem = false;
        waktuKayuhTerakhirMs = System.currentTimeMillis();
        kecepatanMeterPerDetik = Math.min(80.0, kecepatanMeterPerDetik + 25.0);
        playAudioCue(ToneGenerator.TONE_PROP_BEEP);
        refreshUI();
    }

    private void onDoubleTapRem() {
        if (adaPenumpang && !sudahSampaiTujuan()) {
            playAudioCue(ToneGenerator.TONE_PROP_NACK);
            Toast.makeText(this,
                    "Becak belum bisa berhenti sebelum tercapai tujuannya (" + ruteAktif.tujuan + ")!",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        sedangMengerem = true;
        kecepatanMeterPerDetik = 0.0;
        playAudioCue(ToneGenerator.TONE_PROP_PROMPT);
        Toast.makeText(this, "Becak direm & berhenti.", Toast.LENGTH_SHORT).show();
        refreshUI();
    }

    private void onDoubleTapBelok(String arah) {
        playAudioCue(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD);
        if (rintanganAktif != null) {
            if (rintanganAktif.equals(arah)) {
                rintanganAktif = null;
                Toast.makeText(this, "Rintangan terlewati! Belok " + arah + " berhasil.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Salah arah! Rintangan meminta belok " + rintanganAktif, Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Becak belok " + arah, Toast.LENGTH_SHORT).show();
        }
        refreshUI();
    }

    private void munculkanRintangan(String arah) {
        rintanganAktif = arah;
        playAudioCue(ToneGenerator.TONE_CDMA_PIP);
        Toast.makeText(this, "Rintangan! Ketuk 2x BELOK " + arah, Toast.LENGTH_SHORT).show();
        refreshUI();
    }

    private void updateGameTick() {
        long now = System.currentTimeMillis();
        boolean tidakMengayuh = (now - waktuKayuhTerakhirMs) > TIMEOUT_KAYUH_MS;

        if (tidakMengayuh && !sedangMengerem) {
            kecepatanMeterPerDetik = 0.0;
        }

        if (adaPenumpang && ruteAktif != null && kecepatanMeterPerDetik > 0.0) {
            int deltaMeter = (int) Math.round(kecepatanMeterPerDetik * 0.5);
            jarakTempuhMeter = Math.min(ruteAktif.jarakMeter, jarakTempuhMeter + deltaMeter);
            if (sudahSampaiTujuan()) {
                kecepatanMeterPerDetik = 0.0;
                playAudioCue(ToneGenerator.TONE_PROP_BEEP2);
                Toast.makeText(this,
                        "Sampai tujuan " + ruteAktif.tujuan + "! Silakan turunkan penumpang.",
                        Toast.LENGTH_LONG).show();
            }
        }

        refreshUI();
    }

    private boolean sudahSampaiTujuan() {
        return adaPenumpang && ruteAktif != null && jarakTempuhMeter >= ruteAktif.jarakMeter;
    }

    private void refreshUI() {
        String nama = etNamaTukangBecak.getText().toString().trim();
        if (nama.isEmpty()) {
            nama = "Tukang Becak";
        }

        tvUang.setText(formatRupiah(uangTerkumpul));

        if (!adaPenumpang || ruteAktif == null) {
            tvInfoPenumpang.setText(nama + " belum membawa penumpang (Surabaya)");
            tvStatusPerjalanan.setText("Status: Menunggu penumpang");
            btnAksiPenumpang.setText("Angkut Penumpang");
            btnAksiPenumpang.setEnabled(true);
        } else {
            tvInfoPenumpang.setText(nama + " membawa penumpang: " + ruteAktif.asal + " -> " + ruteAktif.tujuan);
            String statusGerak = (kecepatanMeterPerDetik > 0) ? "Mengayuh" : "Berhenti (Kayuh pedal 2x!)";
            tvStatusPerjalanan.setText("Jarak: " + jarakTempuhMeter + "m / " + ruteAktif.jarakMeter + "m | " + statusGerak);

            if (sudahSampaiTujuan()) {
                btnAksiPenumpang.setText("Turunkan Penumpang (" + formatRupiah(ruteAktif.tarif) + ")");
                btnAksiPenumpang.setEnabled(true);
            } else {
                btnAksiPenumpang.setText("Dalam Perjalanan (Belum Bisa Turun)");
                btnAksiPenumpang.setEnabled(false);
            }
        }

        if (rintanganAktif != null) {
            tvRintangan.setText("RINTANGAN: Ketuk 2x BELOK " + rintanganAktif + "!");
        } else {
            tvRintangan.setText("Rintangan: Aman (muncul tiap 1 menit: Kanan / Kiri)");
        }
    }

    private String formatRupiah(long nominal) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return nf.format(nominal).replace("Rp", "Rp");
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        gameHandler.removeCallbacksAndMessages(null);
        rintanganHandler.removeCallbacksAndMessages(null);
        if (bgmPlayer != null) {
            bgmPlayer.stop();
            bgmPlayer.release();
            bgmPlayer = null;
        }
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
    }
}
