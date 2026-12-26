package com.bengkel.servis01;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String PREF_NAME = "bengkel_prefs";
    private static final String KEY_NAMA_BENGKEL = "nama_bengkel";
    private static final String KEY_UANG = "uang_bengkel";
    private static final String KEY_SERVED = "total_served";
    private static final String KEY_STOCK_PREFIX = "stock_";

    private static final String[] KATEGORI_KERUSAKAN = {
            "Mesin",
            "Suku Cadang",
            "Ban",
            "Body",
            "Cat Warna"
    };

    private static final String[] NAMA_MOTOR = {
            "Honda Beat", "Honda Vario 160", "Yamaha NMAX", "Yamaha Aerox",
            "Suzuki Satria", "Kawasaki Ninja 250", "Honda PCX"
    };

    private static final String[] NAMA_MOBIL = {
            "Toyota Avanza", "Honda Brio", "Mitsubishi Xpander", "Toyota Innova",
            "Suzuki Ertiga", "Daihatsu Sigra", "Hyundai Creta"
    };

    private static final Map<String, Integer> HARGA_JASA_MOTOR = new LinkedHashMap<>();
    private static final Map<String, Integer> HARGA_JASA_MOBIL = new LinkedHashMap<>();
    private static final Map<String, Integer> HARGA_KULAKAN = new LinkedHashMap<>();

    static {
        // Harga servis motor (umum)
        HARGA_JASA_MOTOR.put("Mesin", 250_000);
        HARGA_JASA_MOTOR.put("Suku Cadang", 150_000);
        HARGA_JASA_MOTOR.put("Ban", 180_000);
        HARGA_JASA_MOTOR.put("Body", 200_000);
        HARGA_JASA_MOTOR.put("Cat Warna", 300_000);

        // Harga servis mobil (umum)
        HARGA_JASA_MOBIL.put("Mesin", 850_000);
        HARGA_JASA_MOBIL.put("Suku Cadang", 450_000);
        HARGA_JASA_MOBIL.put("Ban", 650_000);
        HARGA_JASA_MOBIL.put("Body", 750_000);
        HARGA_JASA_MOBIL.put("Cat Warna", 1_200_000);

        // Harga kulakan per 10 item di gudang
        HARGA_KULAKAN.put("Mesin", 250_000);
        HARGA_KULAKAN.put("Suku Cadang", 150_000);
        HARGA_KULAKAN.put("Ban", 120_000);
        HARGA_KULAKAN.put("Body", 200_000);
        HARGA_KULAKAN.put("Cat Warna", 160_000);
    }

    private static class Kendaraan {
        final String tipe;      // "Motor" atau "Mobil"
        final String nama;      // misal "Honda Vario 160"
        final String kerusakan; // salah satu dari KATEGORI_KERUSAKAN
        final String detail;    // deskripsi singkat kerusakan

        Kendaraan(String tipe, String nama, String kerusakan, String detail) {
            this.tipe = tipe;
            this.nama = nama;
            this.kerusakan = kerusakan;
            this.detail = detail;
        }
    }

    private String namaBengkel;
    private long uangBengkel;
    private int totalServed;
    private final Map<String, Integer> stok = new LinkedHashMap<>();
    private final List<Kendaraan> antrean = new ArrayList<>();
    private final Random random = new Random();

    private TextToSpeech tts;
    private boolean ttsReady = false;

    private TextView tvHeaderBengkel;
    private TextView tvStatusKeuangan;
    private TextView tvKendaraanAktif;
    private TextView tvStokRingkas;
    private Button btnServis;
    private Button btnSebutkan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadData();
        initAntreanAwal();
        initTts();
        buildUi();
        refreshUi();

        if (!antrean.isEmpty()) {
            umumkanKendaraan(antrean.get(0));
        }
    }

    private void loadData() {
        android.content.SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        namaBengkel = prefs.getString(KEY_NAMA_BENGKEL, "Bengkel Jaya Motor & Mobil");
        uangBengkel = prefs.getLong(KEY_UANG, 10_000_000L);
        totalServed = prefs.getInt(KEY_SERVED, 0);

        for (String kat : KATEGORI_KERUSAKAN) {
            int val = prefs.getInt(KEY_STOCK_PREFIX + kat, 100);
            stok.put(kat, val);
        }
    }

    private void saveData() {
        android.content.SharedPreferences.Editor editor = getSharedPreferences(PREF_NAME, MODE_PRIVATE).edit();
        editor.putString(KEY_NAMA_BENGKEL, namaBengkel);
        editor.putLong(KEY_UANG, uangBengkel);
        editor.putInt(KEY_SERVED, totalServed);
        for (Map.Entry<String, Integer> entry : stok.entrySet()) {
            editor.putInt(KEY_STOCK_PREFIX + entry.getKey(), entry.getValue());
        }
        editor.apply();
    }

    private void initAntreanAwal() {
        antrean.clear();
        for (int i = 0; i < 4; i++) {
            antrean.add(generateKendaraanAcak());
        }
    }

    private Kendaraan generateKendaraanAcak() {
        boolean isMobil = random.nextBoolean();
        String tipe = isMobil ? "Mobil" : "Motor";
        String nama = isMobil
                ? NAMA_MOBIL[random.nextInt(NAMA_MOBIL.length)]
                : NAMA_MOTOR[random.nextInt(NAMA_MOTOR.length)];
        String kerusakan = KATEGORI_KERUSAKAN[random.nextInt(KATEGORI_KERUSAKAN.length)];

        String detail;
        switch (kerusakan) {
            case "Mesin":
                detail = isMobil ? "Suara kasar & overheat" : "Brebet & susah starter";
                break;
            case "Suku Cadang":
                detail = isMobil ? "Kampas rem & filter aus" : "V-belt & roller aus";
                break;
            case "Ban":
                detail = "Ban gundul / bocor halus";
                break;
            case "Body":
                detail = "Penyok ringan & baret dalam";
                break;
            case "Cat Warna":
            default:
                detail = "Cat pudar & mengelupas";
                break;
        }
        return new Kendaraan(tipe, nama, kerusakan, detail);
    }

    private int getHargaJasa(Kendaraan k) {
        if ("Mobil".equals(k.tipe)) {
            return HARGA_JASA_MOBIL.getOrDefault(k.kerusakan, 500_000);
        }
        return HARGA_JASA_MOTOR.getOrDefault(k.kerusakan, 150_000);
    }

    private void initTts() {
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int res = tts.setLanguage(new Locale("id", "ID"));
                ttsReady = (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED);
                if (!antrean.isEmpty() && ttsReady) {
                    umumkanKendaraan(antrean.get(0));
                }
            }
        });
    }

    private void umumkanKendaraan(Kendaraan k) {
        String kalimat = k.tipe + " " + k.nama + ", kerusakan " + k.kerusakan + ", " + k.detail;
        if (ttsReady && tts != null) {
            tts.speak(kalimat, TextToSpeech.QUEUE_FLUSH, null, "VEH_INFO");
        }
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#10141C"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 44, 36, 44);
        scroll.addView(root);

        // Header Nama Bengkel
        tvHeaderBengkel = new TextView(this);
        tvHeaderBengkel.setTextSize(24f);
        tvHeaderBengkel.setTypeface(Typeface.DEFAULT_BOLD);
        tvHeaderBengkel.setTextColor(Color.parseColor("#F8FAFC"));
        tvHeaderBengkel.setGravity(Gravity.CENTER);
        root.addView(tvHeaderBengkel);

        // Kartu Keuangan
        LinearLayout cardKeuangan = makeCard("#1E293B");
        tvStatusKeuangan = new TextView(this);
        tvStatusKeuangan.setTextSize(16f);
        tvStatusKeuangan.setTextColor(Color.parseColor("#38BDF8"));
        cardKeuangan.addView(tvStatusKeuangan);
        root.addView(cardKeuangan);

        addSpacer(root, 20);

        // Kartu Kendaraan Aktif
        LinearLayout cardKendaraan = makeCard("#172554");
        TextView labelAntrean = new TextView(this);
        labelAntrean.setText("KENDARAAN DALAM ANTREAN");
        labelAntrean.setTextSize(12f);
        labelAntrean.setTypeface(Typeface.DEFAULT_BOLD);
        labelAntrean.setTextColor(Color.parseColor("#93C5FD"));
        cardKendaraan.addView(labelAntrean);

        addSpacer(root, 8);

        tvKendaraanAktif = new TextView(this);
        tvKendaraanAktif.setTextSize(18f);
        tvKendaraanAktif.setTextColor(Color.WHITE);
        cardKendaraan.addView(tvKendaraanAktif);

        addSpacer(root, 16);

        btnServis = makeButton("KERJAKAN SERVIS SEKARANG", "#16A34A");
        btnServis.setOnClickListener(v -> kerjakanServis());
        cardKendaraan.addView(btnServis);

        addSpacer(root, 10);

        btnSebutkan = makeButton("SEBUTKAN KENDARAAN & KERUSAKAN", "#0284C7");
        btnSebutkan.setOnClickListener(v -> {
            if (!antrean.isEmpty()) {
                Kendaraan k = antrean.get(0);
                umumkanKendaraan(k);
                Toast.makeText(this, k.tipe + " " + k.nama + " - " + k.kerusakan, Toast.LENGTH_SHORT).show();
            }
        });
        cardKendaraan.addView(btnSebutkan);

        root.addView(cardKendaraan);

        addSpacer(root, 20);

        // Kartu Stok
        LinearLayout cardStok = makeCard("#1E293B");
        TextView labelStok = new TextView(this);
        labelStok.setText("STOK SUKU CADANG & CAT (MAX AWAL 100)");
        labelStok.setTextSize(12f);
        labelStok.setTypeface(Typeface.DEFAULT_BOLD);
        labelStok.setTextColor(Color.parseColor("#FBBF24"));
        cardStok.addView(labelStok);

        addSpacer(root, 8);

        tvStokRingkas = new TextView(this);
        tvStokRingkas.setTextSize(15f);
        tvStokRingkas.setTextColor(Color.parseColor("#E2E8F0"));
        cardStok.addView(tvStokRingkas);

        addSpacer(root, 14);

        Button btnGudang = makeButton("BUKA GUDANG / BELI STOK", "#D97706");
        btnGudang.setOnClickListener(v -> showGudangDialog());
        cardStok.addView(btnGudang);

        root.addView(cardStok);

        addSpacer(root, 16);

        // Tombol Pengaturan & Reset
        Button btnPengaturan = makeButton("PENGATURAN (UBAH NAMA BENGKEL)", "#475569");
        btnPengaturan.setOnClickListener(v -> showPengaturanDialog());
        root.addView(btnPengaturan);

        addSpacer(root, 10);

        Button btnReset = makeButton("RESET GAME (MODAL 10 JT & STOK 100)", "#991B1B");
        btnReset.setOnClickListener(v -> konfirmasiReset());
        root.addView(btnReset);

        setContentView(scroll);
    }

    private void kerjakanServis() {
        if (antrean.isEmpty()) {
            antrean.add(generateKendaraanAcak());
        }
        Kendaraan k = antrean.get(0);
        int sisaStok = stok.getOrDefault(k.kerusakan, 0);

        if (sisaStok <= 0) {
            Toast.makeText(this, "Stok " + k.kerusakan + " habis! Beli di Gudang dulu.", Toast.LENGTH_LONG).show();
            showGudangDialog();
            return;
        }

        stok.put(k.kerusakan, sisaStok - 1);
        int bayaran = getHargaJasa(k);
        uangBengkel += bayaran;
        totalServed++;

        antrean.remove(0);
        antrean.add(generateKendaraanAcak());

        saveData();
        refreshUi();

        String pesan = "Selesai servis " + k.tipe + " " + k.nama + " (+" + formatRupiah(bayaran) + ")";
        Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show();
        umumkanKendaraan(antrean.get(0));
    }

    private void showGudangDialog() {
        String[] items = new String[KATEGORI_KERUSAKAN.length];
        for (int i = 0; i < KATEGORI_KERUSAKAN.length; i++) {
            String kat = KATEGORI_KERUSAKAN[i];
            int s = stok.getOrDefault(kat, 0);
            int harga = HARGA_KULAKAN.getOrDefault(kat, 100_000);
            items[i] = kat + " | Stok: " + s + " | +10 pcs: " + formatRupiah(harga);
        }

        new AlertDialog.Builder(this)
                .setTitle("Gudang Suku Cadang & Cat")
                .setItems(items, (dialog, which) -> {
                    String kat = KATEGORI_KERUSAKAN[which];
                    int biaya = HARGA_KULAKAN.getOrDefault(kat, 100_000);
                    if (uangBengkel < biaya) {
                        Toast.makeText(this, "Uang bengkel tidak cukup!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    uangBengkel -= biaya;
                    stok.put(kat, stok.getOrDefault(kat, 0) + 10);
                    saveData();
                    refreshUi();
                    Toast.makeText(this, "Berhasil membeli +10 " + kat, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Tutup", null)
                .show();
    }

    private void showPengaturanDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setText(namaBengkel);
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(this)
                .setTitle("Pengaturan Bengkel")
                .setMessage("Ubah nama bengkel:")
                .setView(input)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String baru = input.getText().toString().trim();
                    if (!baru.isEmpty()) {
                        namaBengkel = baru;
                        saveData();
                        refreshUi();
                        Toast.makeText(this, "Nama bengkel diperbarui", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void konfirmasiReset() {
        new AlertDialog.Builder(this)
                .setTitle("Reset Game")
                .setMessage("Kembalikan uang ke Rp 10.000.000 dan semua stok ke 100 item?")
                .setPositiveButton("Ya, Reset", (dialog, which) -> {
                    uangBengkel = 10_000_000L;
                    totalServed = 0;
                    for (String kat : KATEGORI_KERUSAKAN) {
                        stok.put(kat, 100);
                    }
                    initAntreanAwal();
                    saveData();
                    refreshUi();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void refreshUi() {
        tvHeaderBengkel.setText(namaBengkel);
        tvStatusKeuangan.setText(
                "Saldo: " + formatRupiah(uangBengkel) +
                        "   |   Selesai: " + totalServed + " kendaraan" +
                        "   |   Antrean: " + antrean.size()
        );

        if (!antrean.isEmpty()) {
            Kendaraan k = antrean.get(0);
            int sisa = stok.getOrDefault(k.kerusakan, 0);
            tvKendaraanAktif.setText(
                    "Jenis: " + k.tipe + " - " + k.nama + "\n" +
                            "Kerusakan: " + k.kerusakan + " (" + k.detail + ")\n" +
                            "Tarif Jasa: " + formatRupiah(getHargaJasa(k)) +
                            "  |  Stok dibutuhkan: " + sisa
            );
        }

        StringBuilder sb = new StringBuilder();
        for (String kat : KATEGORI_KERUSAKAN) {
            sb.append("• ").append(kat).append(": ").append(stok.getOrDefault(kat, 0)).append(" item\n");
        }
        tvStokRingkas.setText(sb.toString().trim());
    }

    private String formatRupiah(long amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }

    private LinearLayout makeCard(String hexColor) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(28, 24, 28, 24);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(24f);
        card.setBackground(bg);
        return card;
    }

    private Button makeButton(String text, String hexColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setAllCaps(false);
        btn.setPadding(24, 24, 24, 24);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(18f);
        btn.setBackground(bg);
        return btn;
    }

    private void addSpacer(LinearLayout parent, int heightPx) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, heightPx));
        parent.addView(v);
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
