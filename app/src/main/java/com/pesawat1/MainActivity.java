package com.pesawat1;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    // UI Components
    private TextView tvStatus, tvInstrumen, tvInfoMisi, tvLog, tvLabelBandara;
    private Button btnPilihRute, btnBoarding, btnTakeOff, btnLand, btnBeliBbm, btnServis;
    private Button btnNaik, btnTurun, btnKiri, btnKanan, btnGas, btnRem;
    private Button btnBukaPengaturan, btnTtsToggle;
    private LinearLayout panelTerbang, panelBandara, panelPengaturan;

    // Audio / TTS
    private TextToSpeech tts;
    private boolean ttsAktif = true;
    private boolean ttsSiap = false;
    private float ttsVolume = 1.0f; // 0.1f s/d 1.0f
    private float ttsSpeed = 1.0f;  // 0.5f s/d 2.2f

    // Game State & Ekonomi
    private SharedPreferences prefs;
    private long uang = 5000000;
    private int kapasitasKursi = 72; // Kelas menengah (72 penumpang)
    private int penumpangSaatIni = 0;
    private double bahanBakar = 100.0;
    private double kondisiPesawat = 100.0;
    private String namaBandaraSendiri = "Juanda (Surabaya)";
    private String bandaraSaatIni = "Juanda (Surabaya)";

    // Navigasi & Penerbangan Manual
    private boolean sedangTerbang = false;
    private boolean adaMisi = false;
    private int ketinggian = 0;
    private int arahDerajat = 90;
    private int kecepatan = 0;
    private double sisaJarak = 0;
    private int arahTarget = 90;

    // Data Rute (Dalam Negeri & Luar Negeri)
    private final String[] namaTujuan = {
            "Soekarno-Hatta (Jakarta) [Domestik]",
            "Ngurah Rai (Bali) [Domestik]",
            "Sultan Hasanuddin (Makassar) [Domestik]",
            "Kualanamu (Medan) [Domestik]",
            "Changi (Singapura) [Luar Negeri]",
            "KLIA (Kuala Lumpur) [Luar Negeri]",
            "Suvarnabhumi (Bangkok) [Luar Negeri]",
            "Haneda (Tokyo) [Luar Negeri]"
    };
    private final double[] jarakRute = {660, 320, 780, 1950, 1380, 1650, 2650, 5600};
    private final int[] arahRute = {280, 110, 65, 315, 325, 315, 330, 40};
    private final long[] bayaranPerPenumpang = {900000, 550000, 1100000, 1800000, 2500000, 2400000, 3500000, 7200000};

    private int indeksRuteAktif = -1;
    private int indeksPilihanRute = 0;

    // Loop Simulasi
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable gameLoop;
    private NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("SimPesawatPrefs", Context.MODE_PRIVATE);
        muatData();

        tts = new TextToSpeech(this, this);

        buatTampilanProgramatik();
        perbaruiUI();
        siapkanGameLoop();

        tambahLog("Selamat datang, Kapten! Bandara Anda: " + namaBandaraSendiri + ".");
        ucapkan("Selamat datang Kapten di " + namaBandaraSendiri);
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = tts.setLanguage(new Locale("id", "ID"));
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                ttsSiap = true;
                terapkanPengaturanTts();
            }
        }
    }

    private void buatTampilanProgramatik() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#0F172A"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);

        TextView tvJudul = new TextView(this);
        tvJudul.setText("✈️ SKYPILOT INDONESIA");
        tvJudul.setTextSize(22);
        tvJudul.setTypeface(null, Typeface.BOLD);
        tvJudul.setTextColor(Color.parseColor("#38BDF8"));
        tvJudul.setGravity(Gravity.CENTER);
        tvJudul.setPadding(0, 0, 0, 16);
        root.addView(tvJudul);

        tvStatus = buatKartuTeks(root, "#1E293B", "#F8FAFC", 15);
        tvInstrumen = buatKartuTeks(root, "#0C4A6E", "#E0F2FE", 16);
        tvInfoMisi = buatKartuTeks(root, "#1E293B", "#FDE047", 14);

        // Tombol Buka/Tutup Pengaturan
        btnBukaPengaturan = buatTombol("⚙️ PENGATURAN (Bandara & Suara TTS)", "#475569");
        btnBukaPengaturan.setOnClickListener(v -> togglePanelPengaturan());
        root.addView(btnBukaPengaturan);

        // Panel Pengaturan (Tersembunyi awalnya)
        panelPengaturan = bangunPanelPengaturan();
        panelPengaturan.setVisibility(View.GONE);
        root.addView(panelPengaturan);

        // Panel Bandara (Saat di Darat)
        panelBandara = new LinearLayout(this);
        panelBandara.setOrientation(LinearLayout.VERTICAL);
        panelBandara.setPadding(0, 12, 0, 12);

        tvLabelBandara = buatLabelSeksi("OPERASIONAL BANDARA (" + bandaraSaatIni + ")");
        panelBandara.addView(tvLabelBandara);

        btnPilihRute = buatTombol("Pilih Rute (Domestik / Luar Negeri)", "#2563EB");
        btnPilihRute.setOnClickListener(v -> gantiPilihanRute());
        panelBandara.addView(btnPilihRute);

        btnBoarding = buatTombol("Terima Penumpang (Maks " + kapasitasKursi + " Kursi)", "#0D9488");
        btnBoarding.setOnClickListener(v -> boardingPenumpang());
        panelBandara.addView(btnBoarding);

        LinearLayout rowLayanan = buatBarisHorizontal();
        btnBeliBbm = buatTombol("Isi BBM (Full)", "#D97706");
        btnBeliBbm.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnBeliBbm.setOnClickListener(v -> isiBahanBakar());

        btnServis = buatTombol("Servis Pesawat", "#7C3AED");
        btnServis.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnServis.setOnClickListener(v -> servisPesawat());
        rowLayanan.addView(btnBeliBbm);
        rowLayanan.addView(btnServis);
        panelBandara.addView(rowLayanan);

        btnTakeOff = buatTombol("LEPAS LANDAS (TAKE OFF)", "#16A34A");
        btnTakeOff.setOnClickListener(v -> lepasLandas());
        panelBandara.addView(btnTakeOff);

        root.addView(panelBandara);

        // Panel Navigasi Manual (Saat di Udara)
        panelTerbang = new LinearLayout(this);
        panelTerbang.setOrientation(LinearLayout.VERTICAL);
        panelTerbang.setPadding(0, 12, 0, 12);

        panelTerbang.addView(buatLabelSeksi("KONTROL NAVIGASI MANUAL"));

        LinearLayout rowTinggi = buatBarisHorizontal();
        btnNaik = buatTombol("▲ NAIK (+500m)", "#0284C7");
        btnNaik.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnNaik.setOnClickListener(v -> ubahKetinggian(500));

        btnTurun = buatTombol("▼ TURUN (-500m)", "#0369A1");
        btnTurun.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnTurun.setOnClickListener(v -> ubahKetinggian(-500));
        rowTinggi.addView(btnNaik);
        rowTinggi.addView(btnTurun);
        panelTerbang.addView(rowTinggi);

        LinearLayout rowBelok = buatBarisHorizontal();
        btnKiri = buatTombol("◄ BELOK KIRI (-15°)", "#4F46E5");
        btnKiri.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnKiri.setOnClickListener(v -> belokPesawat(-15));

        btnKanan = buatTombol("► BELOK KANAN (+15°)", "#4F46E5");
        btnKanan.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnKanan.setOnClickListener(v -> belokPesawat(15));
        rowBelok.addView(btnKiri);
        rowBelok.addView(btnKanan);
        panelTerbang.addView(rowBelok);

        LinearLayout rowSpeed = buatBarisHorizontal();
        btnGas = buatTombol("⚡ GAS (+100 km/j)", "#059669");
        btnGas.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnGas.setOnClickListener(v -> ubahKecepatan(100));

        btnRem = buatTombol("🛑 REM (-100 km/j)", "#DC2626");
        btnRem.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnRem.setOnClickListener(v -> ubahKecepatan(-100));
        rowSpeed.addView(btnGas);
        rowSpeed.addView(btnRem);
        panelTerbang.addView(rowSpeed);

        btnLand = buatTombol("MENDARAT (LANDING)", "#EA580C");
        btnLand.setOnClickListener(v -> mendarat());
        panelTerbang.addView(btnLand);

        root.addView(panelTerbang);

        root.addView(buatLabelSeksi("CATATAN PENERBANGAN (LOG)"));
        tvLog = buatKartuTeks(root, "#020617", "#94A3B8", 13);
        tvLog.setText("Menunggu perintah Kapten...\n");

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private LinearLayout bangunPanelPengaturan() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.parseColor("#1E293B"));
        panel.setPadding(24, 24, 24, 24);

        // 1. Ganti Nama Bandara di Pengaturan
        panel.addView(buatLabelSeksi("NAMA BANDARA SENDIRI"));
        Button btnGantiBandara = buatTombol("Ganti Nama Bandara", "#0284C7");
        btnGantiBandara.setOnClickListener(v -> dialogGantiNamaBandara());
        panel.addView(btnGantiBandara);

        // 2. Toggle TTS
        btnTtsToggle = buatTombol("Suara TTS: " + (ttsAktif ? "AKTIF" : "NONAKTIF"), "#334155");
        btnTtsToggle.setOnClickListener(v -> {
            ttsAktif = !ttsAktif;
            btnTtsToggle.setText("Suara TTS: " + (ttsAktif ? "AKTIF" : "NONAKTIF"));
            simpanData();
        });
        panel.addView(btnTtsToggle);

        // 3. Volume TTS (Kecilkan / Besarkan + Slider)
        TextView tvVol = buatLabelSeksi("VOLUME TTS: " + Math.round(ttsVolume * 100) + "%");
        panel.addView(tvVol);

        SeekBar seekVol = new SeekBar(this);
        seekVol.setMax(90); // 10..100 -> dipetakan ke 0.1f..1.0f
        seekVol.setProgress(Math.max(0, Math.min(90, Math.round((ttsVolume - 0.1f) * 100))));
        panel.addView(seekVol);

        LinearLayout rowVol = buatBarisHorizontal();
        Button btnVolTurun = buatTombol("🔉 Kecilkan (-10%)", "#334155");
        btnVolTurun.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        Button btnVolNaik = buatTombol("🔊 Besarkan (+10%)", "#334155");
        btnVolNaik.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        Runnable syncVol = () -> {
            terapkanPengaturanTts();
            simpanData();
            tvVol.setText("VOLUME TTS: " + Math.round(ttsVolume * 100) + "%");
            seekVol.setProgress(Math.max(0, Math.min(90, Math.round((ttsVolume - 0.1f) * 100))));
        };

        btnVolTurun.setOnClickListener(v -> {
            ttsVolume = Math.max(0.1f, ttsVolume - 0.1f);
            syncVol.run();
            ucapkan("Volume dikecilkan");
        });
        btnVolNaik.setOnClickListener(v -> {
            ttsVolume = Math.min(1.0f, ttsVolume + 0.1f);
            syncVol.run();
            ucapkan("Volume dibesarkan");
        });
        seekVol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    ttsVolume = 0.1f + (progress / 100.0f);
                    terapkanPengaturanTts();
                    tvVol.setText("VOLUME TTS: " + Math.round(ttsVolume * 100) + "%");
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) { simpanData(); }
        });

        rowVol.addView(btnVolTurun);
        rowVol.addView(btnVolNaik);
        panel.addView(rowVol);

        // 4. Kecepatan TTS (Pelankan / Percepat / Percepat Lagi)
        TextView tvSpeed = buatLabelSeksi("KECEPATAN TTS: " + String.format(Locale.US, "%.1fx", ttsSpeed));
        panel.addView(tvSpeed);

        SeekBar seekSpeed = new SeekBar(this);
        seekSpeed.setMax(170); // 0.5x (0) s/d 2.2x (170)
        seekSpeed.setProgress(Math.max(0, Math.min(170, Math.round((ttsSpeed - 0.5f) * 100))));
        panel.addView(seekSpeed);

        LinearLayout rowSpeed1 = buatBarisHorizontal();
        Button btnPelankan = buatTombol("🐢 Pelankan (-0.2x)", "#334155");
        btnPelankan.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        Button btnPercepat = buatTombol("🐇 Percepat (+0.2x)", "#334155");
        btnPercepat.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        Runnable syncSpeed = () -> {
            terapkanPengaturanTts();
            simpanData();
            tvSpeed.setText("KECEPATAN TTS: " + String.format(Locale.US, "%.1fx", ttsSpeed));
            seekSpeed.setProgress(Math.max(0, Math.min(170, Math.round((ttsSpeed - 0.5f) * 100))));
        };

        btnPelankan.setOnClickListener(v -> {
            ttsSpeed = Math.max(0.5f, ttsSpeed - 0.2f);
            syncSpeed.run();
            ucapkan("Suara diperlambat");
        });
        btnPercepat.setOnClickListener(v -> {
            ttsSpeed = Math.min(2.2f, ttsSpeed + 0.2f);
            syncSpeed.run();
            ucapkan("Suara dipercepat");
        });
        rowSpeed1.addView(btnPelankan);
        rowSpeed1.addView(btnPercepat);
        panel.addView(rowSpeed1);

        LinearLayout rowSpeed2 = buatBarisHorizontal();
        Button btnNormal = buatTombol("Normal (1.0x)", "#0F766E");
        btnNormal.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        Button btnTurbo = buatTombol("⚡ Percepat Lagi (1.8x)", "#B45309");
        btnTurbo.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        Button btnMaxTurbo = buatTombol("🚀 Maks (2.2x)", "#991B1B");
        btnMaxTurbo.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        btnNormal.setOnClickListener(v -> { ttsSpeed = 1.0f; syncSpeed.run(); ucapkan("Kecepatan normal"); });
        btnTurbo.setOnClickListener(v -> { ttsSpeed = 1.8f; syncSpeed.run(); ucapkan("Kecepatan tinggi"); });
        btnMaxTurbo.setOnClickListener(v -> { ttsSpeed = 2.2f; syncSpeed.run(); ucapkan("Kecepatan maksimal"); });

        rowSpeed2.addView(btnNormal);
        rowSpeed2.addView(btnTurbo);
        rowSpeed2.addView(btnMaxTurbo);
        panel.addView(rowSpeed2);

        seekSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    ttsSpeed = 0.5f + (progress / 100.0f);
                    terapkanPengaturanTts();
                    tvSpeed.setText("KECEPATAN TTS: " + String.format(Locale.US, "%.1fx", ttsSpeed));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) { simpanData(); }
        });

        Button btnTesSuara = buatTombol("🎙️ Tes Suara TTS", "#2563EB");
        btnTesSuara.setOnClickListener(v ->
                ucapkan("Tes suara di " + namaBandaraSendiri + ", volume " + Math.round(ttsVolume * 100) + " persen, kecepatan " + String.format(Locale.US, "%.1f", ttsSpeed)));
        panel.addView(btnTesSuara);

        return panel;
    }

    private void togglePanelPengaturan() {
        boolean akanBuka = panelPengaturan.getVisibility() != View.VISIBLE;
        panelPengaturan.setVisibility(akanBuka ? View.VISIBLE : View.GONE);
        btnBukaPengaturan.setText(akanBuka ? "✖ Tutup Pengaturan" : "⚙️ PENGATURAN (Bandara & Suara TTS)");
    }

    private void dialogGantiNamaBandara() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ganti Nama Bandara");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setText(namaBandaraSendiri);
        input.setSelection(input.getText().length());
        builder.setView(input);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String baru = input.getText().toString().trim();
            if (!baru.isEmpty()) {
                String lama = namaBandaraSendiri;
                namaBandaraSendiri = baru;
                if (bandaraSaatIni.equals(lama) || !sedangTerbang) {
                    bandaraSaatIni = baru;
                }
                simpanData();
                perbaruiUI();
                tambahLog("Nama bandara diubah menjadi: " + namaBandaraSendiri);
                ucapkan("Nama bandara diubah menjadi " + namaBandaraSendiri);
            } else {
                tampilToast("Nama bandara tidak boleh kosong.");
            }
        });
        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    private void terapkanPengaturanTts() {
        if (!ttsSiap || tts == null) return;
        tts.setSpeechRate(ttsSpeed);
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (am != null) {
            int maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int targetVol = Math.max(1, Math.round(maxVol * ttsVolume));
            am.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0);
        }
    }

    // --- LOGIKA BANDARA & MISI ---

    private void gantiPilihanRute() {
        indeksPilihanRute = (indeksPilihanRute + 1) % namaTujuan.length;
        String nama = namaTujuan[indeksPilihanRute];
        double jarak = jarakRute[indeksPilihanRute];
        int arah = arahRute[indeksPilihanRute];
        tambahLog("Rute dipilih: " + nama + " (" + jarak + " km, Arah " + arah + "°)");
        ucapkan("Rute dipilih menuju " + nama.replace("[Domestik]", "").replace("[Luar Negeri]", ""));
        perbaruiUI();
    }

    private void boardingPenumpang() {
        if (sedangTerbang) return;
        indeksRuteAktif = indeksPilihanRute;
        penumpangSaatIni = 45 + (int) (Math.random() * (kapasitasKursi - 44));
        sisaJarak = jarakRute[indeksRuteAktif];
        arahTarget = arahRute[indeksRuteAktif];
        adaMisi = true;

        String pesan = penumpangSaatIni + " penumpang (dari " + kapasitasKursi + " kursi) telah naik menuju " + namaTujuan[indeksRuteAktif] + ".";
        tambahLog(pesan);
        ucapkan(pesan + " Silakan lepas landas.");
        perbaruiUI();
    }

    private void isiBahanBakar() {
        if (bahanBakar >= 100) {
            tampilToast("Tangki bahan bakar sudah penuh.");
            return;
        }
        long biaya = (long) ((100.0 - bahanBakar) * 25000);
        if (uang < biaya) {
            tampilToast("Uang tidak cukup! Butuh " + formatRupiah.format(biaya));
            return;
        }
        uang -= biaya;
        bahanBakar = 100.0;
        simpanData();
        tambahLog("BBM diisi penuh. Biaya: " + formatRupiah.format(biaya));
        ucapkan("Bahan bakar penuh.");
        perbaruiUI();
    }

    private void servisPesawat() {
        if (kondisiPesawat >= 100) {
            tampilToast("Kondisi pesawat sudah prima (100%).");
            return;
        }
        long biaya = (long) ((100.0 - kondisiPesawat) * 35000);
        if (uang < biaya) {
            tampilToast("Uang tidak cukup untuk servis! Butuh " + formatRupiah.format(biaya));
            return;
        }
        uang -= biaya;
        kondisiPesawat = 100.0;
        simpanData();
        tambahLog("Pesawat selesai diservis. Biaya: " + formatRupiah.format(biaya));
        ucapkan("Pesawat selesai diservis dan siap terbang.");
        perbaruiUI();
    }

    private void lepasLandas() {
        if (!adaMisi) {
            tampilToast("Terima penumpang terlebih dahulu sebelum lepas landas!");
            ucapkan("Silakan terima penumpang terlebih dahulu.");
            return;
        }
        if (bahanBakar < 15) {
            tampilToast("Bahan bakar terlalu sedikit! Isi BBM dulu.");
            return;
        }
        sedangTerbang = true;
        panelPengaturan.setVisibility(View.GONE);
        btnBukaPengaturan.setText("⚙️ PENGATURAN (Bandara & Suara TTS)");
        ketinggian = 1000;
        kecepatan = 350;
        tambahLog("LEPAS LANDAS dari " + bandaraSaatIni + "! Arahkan pesawat ke " + arahTarget + "°.");
        ucapkan("Lepas landas berhasil. Arahkan pesawat menuju " + arahTarget + " derajat.");
        perbaruiUI();
    }

    // --- LOGIKA NAVIGASI MANUAL ---

    private void ubahKetinggian(int delta) {
        if (!sedangTerbang) return;
        ketinggian = Math.max(0, Math.min(10000, ketinggian + delta));
        perbaruiUI();
    }

    private void belokPesawat(int delta) {
        if (!sedangTerbang) return;
        arahDerajat = (arahDerajat + delta + 360) % 360;
        perbaruiUI();
    }

    private void ubahKecepatan(int delta) {
        if (!sedangTerbang) return;
        kecepatan = Math.max(200, Math.min(850, kecepatan + delta));
        perbaruiUI();
    }

    private void mendarat() {
        if (!sedangTerbang) return;

        if (sisaJarak > 50) {
            tampilToast("Belum sampai bandara tujuan! Sisa jarak: " + Math.round(sisaJarak) + " km.");
            ucapkan("Belum sampai di bandara tujuan.");
            return;
        }
        if (ketinggian > 1500) {
            tampilToast("Terlalu tinggi untuk mendarat! Turunkan ketinggian ke bawah 1500m.");
            ucapkan("Pesawat terlalu tinggi. Turunkan ketinggian.");
            return;
        }
        if (kecepatan > 450) {
            tampilToast("Kecepatan terlalu tinggi! Kurangi gas/rem di bawah 450 km/j.");
            ucapkan("Kecepatan terlalu tinggi. Kurangi kecepatan.");
            return;
        }

        sedangTerbang = false;
        adaMisi = false;
        ketinggian = 0;
        kecepatan = 0;
        long totalBayaran = penumpangSaatIni * bayaranPerPenumpang[indeksRuteAktif];
        uang += totalBayaran;
        kondisiPesawat = Math.max(10, kondisiPesawat - (jarakRute[indeksRuteAktif] / 200.0));
        bandaraSaatIni = namaTujuan[indeksRuteAktif];
        penumpangSaatIni = 0;

        simpanData();
        String pesan = "PENDARATAN SEMPURNA di " + bandaraSaatIni + "! Pendapatan: " + formatRupiah.format(totalBayaran);
        tambahLog(pesan);
        ucapkan("Pendaratan berhasil. Anda mendapatkan " + formatRupiah.format(totalBayaran));
        perbaruiUI();
    }

    // --- SIMULASI REAL-TIME ---

    private void siapkanGameLoop() {
        gameLoop = new Runnable() {
            @Override
            public void run() {
                if (sedangTerbang) {
                    int selisih = Math.abs(arahDerajat - arahTarget);
                    if (selisih > 180) selisih = 360 - selisih;

                    double faktorArah = Math.max(0.05, Math.cos(Math.toRadians(selisih)));
                    double jarakTempuhDetik = (kecepatan / 15.0) * faktorArah;

                    sisaJarak = Math.max(0, sisaJarak - jarakTempuhDetik);
                    bahanBakar = Math.max(0, bahanBakar - (kecepatan / 3500.0));

                    if (bahanBakar <= 0) {
                        sedangTerbang = false;
                        adaMisi = false;
                        ketinggian = 0;
                        kecepatan = 0;
                        kondisiPesawat = Math.max(10, kondisiPesawat - 30);
                        tambahLog("DARURAT: Bahan bakar habis! Pesawat melakukan pendaratan darurat.");
                        ucapkan("Bahaya! Bahan bakar habis.");
                    }
                    perbaruiUI();
                }
                handler.postDelayed(this, 1000);
            }
        };
        handler.postDelayed(gameLoop, 1000);
    }

    // --- UPDATE TAMPILAN ---

    private void perbaruiUI() {
        tvLabelBandara.setText("OPERASIONAL BANDARA (" + bandaraSaatIni + ")");
        tvStatus.setText(
                "💰 Saldo: " + formatRupiah.format(uang) +
                "\n📍 Posisi: " + (sedangTerbang ? "Di Udara" : bandaraSaatIni) +
                "\n🏢 Bandara Anda: " + namaBandaraSendiri +
                "\n💺 Kursi: " + penumpangSaatIni + " / " + kapasitasKursi + " (Kelas Menengah)" +
                "\n⛽ BBM: " + String.format(Locale.US, "%.1f", bahanBakar) + "%  |  🔧 Kondisi: " + String.format(Locale.US, "%.1f", kondisiPesawat) + "%"
        );

        tvInstrumen.setText(
                "ALT (Tinggi): " + ketinggian + " m  |  SPD: " + kecepatan + " km/j\n" +
                "HDG (Arah): " + arahDerajat + "° (" + konversiArahMataAngin(arahDerajat) + ")"
        );

        if (adaMisi) {
            tvInfoMisi.setText(
                    "🎯 Tujuan: " + namaTujuan[indeksRuteAktif] +
                    "\n📏 Sisa Jarak: " + String.format(Locale.US, "%.0f", sisaJarak) + " km" +
                    "\n🧭 Arah Target: " + arahTarget + "° (" + konversiArahMataAngin(arahTarget) + ")" +
                    (sisaJarak <= 50 ? "\n⚠️ SUDAH DEKAT! Turunkan tinggi (<1500m) & kecepatan (<450 km/j) lalu Mendarat!" : "")
            );
        } else {
            tvInfoMisi.setText("Pilihan Rute Saat Ini: " + namaTujuan[indeksPilihanRute] + " (" + jarakRute[indeksPilihanRute] + " km)");
        }

        panelBandara.setVisibility(sedangTerbang ? View.GONE : View.VISIBLE);
        panelTerbang.setVisibility(sedangTerbang ? View.VISIBLE : View.GONE);
    }

    private String konversiArahMataAngin(int derajat) {
        String[] arah = {"U", "TL", "T", "TG", "S", "BD", "B", "BL"};
        return arah[(int) Math.round((((double) derajat % 360) / 45)) % 8];
    }

    // --- PENYIMPANAN & UTILITAS ---

    private void simpanData() {
        prefs.edit()
                .putLong("uang", uang)
                .putFloat("bbm", (float) bahanBakar)
                .putFloat("kondisi", (float) kondisiPesawat)
                .putString("bandara", bandaraSaatIni)
                .putString("namaBandaraSendiri", namaBandaraSendiri)
                .putBoolean("ttsAktif", ttsAktif)
                .putFloat("ttsVolume", ttsVolume)
                .putFloat("ttsSpeed", ttsSpeed)
                .apply();
    }

    private void muatData() {
        uang = prefs.getLong("uang", 5000000);
        bahanBakar = prefs.getFloat("bbm", 100.0f);
        kondisiPesawat = prefs.getFloat("kondisi", 100.0f);
        namaBandaraSendiri = prefs.getString("namaBandaraSendiri", "Juanda (Surabaya)");
        bandaraSaatIni = prefs.getString("bandara", namaBandaraSendiri);
        ttsAktif = prefs.getBoolean("ttsAktif", true);
        ttsVolume = prefs.getFloat("ttsVolume", 1.0f);
        ttsSpeed = prefs.getFloat("ttsSpeed", 1.0f);
    }

    private void ucapkan(String teks) {
        if (ttsAktif && ttsSiap && tts != null) {
            terapkanPengaturanTts();
            tts.speak(teks, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    private void tambahLog(String pesan) {
        String lama = tvLog.getText().toString();
        tvLog.setText("• " + pesan + "\n" + lama);
    }

    private void tampilToast(String pesan) {
        Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show();
    }

    private TextView buatKartuTeks(LinearLayout parent, String warnaBg, String warnaTeks, int ukuranSp) {
        TextView tv = new TextView(this);
        tv.setBackgroundColor(Color.parseColor(warnaBg));
        tv.setTextColor(Color.parseColor(warnaTeks));
        tv.setTextSize(ukuranSp);
        tv.setPadding(24, 20, 24, 20);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 14);
        tv.setLayoutParams(lp);
        parent.addView(tv);
        return tv;
    }

    private TextView buatLabelSeksi(String teks) {
        TextView tv = new TextView(this);
        tv.setText(teks);
        tv.setTextColor(Color.parseColor("#94A3B8"));
        tv.setTextSize(12);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setPadding(4, 12, 0, 6);
        return tv;
    }

    private Button buatTombol(String teks, String warnaHex) {
        Button btn = new Button(this);
        btn.setText(teks);
        btn.setBackgroundColor(Color.parseColor(warnaHex));
        btn.setTextColor(Color.WHITE);
        btn.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(6, 6, 6, 6);
        btn.setLayoutParams(lp);
        return btn;
    }

    private LinearLayout buatBarisHorizontal() {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.HORIZONTAL);
        return ll;
    }

    @Override
    protected void onPause() {
        super.onPause();
        simpanData();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(gameLoop);
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
