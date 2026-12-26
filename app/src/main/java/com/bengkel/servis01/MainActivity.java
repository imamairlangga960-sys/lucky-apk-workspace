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
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String PREF_NAME = "bengkel_prefs_v2";
    private static final String KEY_NAMA_BENGKEL = "nama_bengkel";
    private static final String KEY_UANG = "uang_bengkel";
    private static final String KEY_SERVED = "total_served";
    private static final String KEY_STOCK_PREFIX = "item_stock_";

    private static final String[] KATEGORI_KERUSAKAN = {
            "Mesin",
            "Suku Cadang",
            "Ban",
            "Body",
            "Cat Warna",
            "Lampu",
            "Interior Mobil",
            "Lain-lain"
    };

    private static final Map<String, List<String>> KATALOG_SPAREPART = new LinkedHashMap<>();
    private static final Map<String, Integer> HARGA_JASA_MOTOR = new LinkedHashMap<>();
    private static final Map<String, Integer> HARGA_JASA_MOBIL = new LinkedHashMap<>();
    private static final Map<String, Integer> HARGA_KULAKAN_ITEM = new LinkedHashMap<>();

    private static final String[] NAMA_MOTOR = {
            "Honda Beat", "Honda Vario 160", "Yamaha NMAX", "Yamaha Aerox",
            "Suzuki Satria", "Kawasaki Ninja 250", "Honda PCX"
    };

    private static final String[] NAMA_MOBIL = {
            "Toyota Avanza", "Honda Brio", "Mitsubishi Xpander", "Toyota Innova",
            "Suzuki Ertiga", "Daihatsu Sigra", "Hyundai Creta"
    };

    static {
        KATALOG_SPAREPART.put("Mesin", Arrays.asList(
                "Piston & Ring", "Busi Iridium", "Gasket Blok", "Radiator", "Oli Mesin Full"
        ));
        KATALOG_SPAREPART.put("Suku Cadang", Arrays.asList(
                "Kampas Rem", "V-Belt Set", "Filter Udara", "Rantai & Gear", "Aki Kering"
        ));
        KATALOG_SPAREPART.put("Ban", Arrays.asList(
                "Ban Tubeless Depan", "Ban Tubeless Belakang", "Pentil & Seal", "Velg Racing"
        ));
        KATALOG_SPAREPART.put("Body", Arrays.asList(
                "Panel Fender", "Bumper Depan", "Klip & Bracket", "Spion Set"
        ));
        KATALOG_SPAREPART.put("Cat Warna", Arrays.asList(
                "Cat Hitam Metalik", "Cat Putih Mutiara", "Cat Silver Gloss", "Cat Merah Candy", "Clear Coat"
        ));
        KATALOG_SPAREPART.put("Lampu", Arrays.asList(
                "Lampu Utama LED", "Bohlam Sein", "Lampu Rem", "Relay & Soket"
        ));
        KATALOG_SPAREPART.put("Interior Mobil", Arrays.asList(
                "Cover Jok Kulit", "Karpet Dasar", "Trim Dashboard", "Motor Power Window"
        ));
        KATALOG_SPAREPART.put("Lain-lain", Arrays.asList(
                "Wiper Kaca", "Klakson Keong", "Sekring Set", "Cairan Pembersih"
        ));

        // Tarif servis motor
        HARGA_JASA_MOTOR.put("Mesin", 280_000);
        HARGA_JASA_MOTOR.put("Suku Cadang", 170_000);
        HARGA_JASA_MOTOR.put("Ban", 190_000);
        HARGA_JASA_MOTOR.put("Body", 220_000);
        HARGA_JASA_MOTOR.put("Cat Warna", 320_000);
        HARGA_JASA_MOTOR.put("Lampu", 120_000);
        HARGA_JASA_MOTOR.put("Interior Mobil", 150_000);
        HARGA_JASA_MOTOR.put("Lain-lain", 100_000);

        // Tarif servis mobil
        HARGA_JASA_MOBIL.put("Mesin", 950_000);
        HARGA_JASA_MOBIL.put("Suku Cadang", 520_000);
        HARGA_JASA_MOBIL.put("Ban", 700_000);
        HARGA_JASA_MOBIL.put("Body", 850_000);
        HARGA_JASA_MOBIL.put("Cat Warna", 1_350_000);
        HARGA_JASA_MOBIL.put("Lampu", 380_000);
        HARGA_JASA_MOBIL.put("Interior Mobil", 750_000);
        HARGA_JASA_MOBIL.put("Lain-lain", 260_000);

        // Harga kulakan per 10 item
        HARGA_KULAKAN_ITEM.put("Mesin", 240_000);
        HARGA_KULAKAN_ITEM.put("Suku Cadang", 150_000);
        HARGA_KULAKAN_ITEM.put("Ban", 140_000);
        HARGA_KULAKAN_ITEM.put("Body", 190_000);
        HARGA_KULAKAN_ITEM.put("Cat Warna", 170_000);
        HARGA_KULAKAN_ITEM.put("Lampu", 110_000);
        HARGA_KULAKAN_ITEM.put("Interior Mobil", 180_000);
        HARGA_KULAKAN_ITEM.put("Lain-lain", 90_000);
    }

    private static class Kendaraan {
        final String tipe;
        final String nama;
        final String kategoriKerusakan;
        final String itemDibutuhkan;
        final String detail;

        Kendaraan(String tipe, String nama, String kategoriKerusakan, String itemDibutuhkan, String detail) {
            this.tipe = tipe;
            this.nama = nama;
            this.kategoriKerusakan = kategoriKerusakan;
            this.itemDibutuhkan = itemDibutuhkan;
            this.detail = detail;
        }
    }

    private String namaBengkel;
    private long uangBengkel;
    private int totalServed;
    private final Map<String, Integer> stokItem = new LinkedHashMap<>();
    private final List<Kendaraan> antrean = new ArrayList<>();
    private final Random random = new Random();

    private String kategoriTerpilih = null;
    private String itemTerpilih = null;

    private TextToSpeech tts;
    private boolean ttsReady = false;

    private TextView tvHeaderBengkel;
    private TextView tvStatusKeuangan;
    private TextView tvKendaraanAktif;
    private TextView tvMejaKerja;
    private TextView tvStokRingkas;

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
            List<String> items = KATALOG_SPAREPART.get(kat);
            if (items == null) continue;
            for (String item : items) {
                String key = KEY_STOCK_PREFIX + kat + "_" + item;
                stokItem.put(key, prefs.getInt(key, 100));
            }
        }
    }

    private void saveData() {
        android.content.SharedPreferences.Editor editor = getSharedPreferences(PREF_NAME, MODE_PRIVATE).edit();
        editor.putString(KEY_NAMA_BENGKEL, namaBengkel);
        editor.putLong(KEY_UANG, uangBengkel);
        editor.putInt(KEY_SERVED, totalServed);
        for (Map.Entry<String, Integer> entry : stokItem.entrySet()) {
            editor.putInt(entry.getKey(), entry.getValue());
        }
        editor.apply();
    }

    private int getStok(String kategori, String item) {
        Integer val = stokItem.get(KEY_STOCK_PREFIX + kategori + "_" + item);
        return val == null ? 0 : val;
    }

    private void setStok(String kategori, String item, int jumlah) {
        stokItem.put(KEY_STOCK_PREFIX + kategori + "_" + item, Math.max(0, jumlah));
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

        String kategori;
        if (!isMobil && random.nextInt(100) < 12) {
            kategori = KATEGORI_KERUSAKAN[random.nextInt(KATEGORI_KERUSAKAN.length)];
        } else {
            List<String> valid = new ArrayList<>();
            for (String k : KATEGORI_KERUSAKAN) {
                if (!isMobil && "Interior Mobil".equals(k)) continue;
                valid.add(k);
            }
            kategori = valid.get(random.nextInt(valid.size()));
        }

        List<String> items = KATALOG_SPAREPART.get(kategori);
        String item = items.get(random.nextInt(items.size()));
        String detail = buatDetailKerusakan(isMobil, kategori, item);

        return new Kendaraan(tipe, nama, kategori, item, detail);
    }

    private String buatDetailKerusakan(boolean isMobil, String kategori, String item) {
        switch (kategori) {
            case "Mesin":
                return isMobil ? "Overheat & butuh " + item : "Brebet & butuh " + item;
            case "Suku Cadang":
                return "Aus parah, ganti " + item;
            case "Ban":
                return "Aus/bocor, pasang " + item;
            case "Body":
                return "Penyok/lecet, perbaikan " + item;
            case "Cat Warna":
                return "Cat pudar, pengecatan " + item;
            case "Lampu":
                return "Mati/redup, ganti " + item;
            case "Interior Mobil":
                return "Kabin rusak, pasang " + item;
            case "Lain-lain":
            default:
                return "Kendala pendukung, cek " + item;
        }
    }

    private int getHargaJasa(Kendaraan k) {
        if ("Mobil".equals(k.tipe)) {
            return HARGA_JASA_MOBIL.getOrDefault(k.kategoriKerusakan, 400_000);
        }
        return HARGA_JASA_MOTOR.getOrDefault(k.kategoriKerusakan, 150_000);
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
        String kalimat = k.tipe + " " + k.nama + ", kerusakan kategori " + k.kategoriKerusakan
                + ", butuh " + k.itemDibutuhkan;
        if (ttsReady && tts != null) {
            tts.speak(kalimat, TextToSpeech.QUEUE_FLUSH, null, "VEH_INFO");
        }
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0F172A"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 40, 32, 44);
        scroll.addView(root);

        tvHeaderBengkel = new TextView(this);
        tvHeaderBengkel.setTextSize(23f);
        tvHeaderBengkel.setTypeface(Typeface.DEFAULT_BOLD);
        tvHeaderBengkel.setTextColor(Color.WHITE);
        tvHeaderBengkel.setGravity(Gravity.CENTER);
        root.addView(tvHeaderBengkel);

        addSpacer(root, 10);

        LinearLayout cardKeuangan = makeCard("#1E293B");
        tvStatusKeuangan = new TextView(this);
        tvStatusKeuangan.setTextSize(15f);
        tvStatusKeuangan.setTextColor(Color.parseColor("#38BDF8"));
        cardKeuangan.addView(tvStatusKeuangan);
        root.addView(cardKeuangan);

        addSpacer(root, 16);

        LinearLayout cardKendaraan = makeCard("#172554");
        TextView lblAntrean = makeLabel("DIAGNOSA KENDARAAN AKTIF", "#93C5FD");
        cardKendaraan.addView(lblAntrean);
        addSpacer(root, 8);

        tvKendaraanAktif = new TextView(this);
        tvKendaraanAktif.setTextSize(17f);
        tvKendaraanAktif.setTextColor(Color.WHITE);
        cardKendaraan.addView(tvKendaraanAktif);
        addSpacer(root, 12);

        Button btnSebutkan = makeButton("SEBUTKAN KENDARAAN & KERUSAKAN", "#0284C7");
        btnSebutkan.setOnClickListener(v -> {
            if (!antrean.isEmpty()) {
                Kendaraan k = antrean.get(0);
                umumkanKendaraan(k);
                Toast.makeText(this, k.tipe + " " + k.nama + " - " + k.kategoriKerusakan, Toast.LENGTH_SHORT).show();
            }
        });
        cardKendaraan.addView(btnSebutkan);
        root.addView(cardKendaraan);

        addSpacer(root, 16);

        LinearLayout cardKerja = makeCard("#1E293B");
        TextView lblKerja = makeLabel("MEJA TUKANG SERVIS (MANUAL)", "#4ADE80");
        cardKerja.addView(lblKerja);
        addSpacer(root, 8);

        tvMejaKerja = new TextView(this);
        tvMejaKerja.setTextSize(15f);
        tvMejaKerja.setTextColor(Color.parseColor("#E2E8F0"));
        cardKerja.addView(tvMejaKerja);
        addSpacer(root, 12);

        Button btnPilihKategori = makeButton("1. CARI KATEGORI KERUSAKAN", "#334155");
        btnPilihKategori.setOnClickListener(v -> showPilihKategoriDialog());
        cardKerja.addView(btnPilihKategori);
        addSpacer(root, 8);

        Button btnPilihItem = makeButton("2. AMBIL SUKU CADANG / CAT", "#334155");
        btnPilihItem.setOnClickListener(v -> showPilihItemDialog());
        cardKerja.addView(btnPilihItem);
        addSpacer(root, 10);

        Button btnPasang = makeButton("3. PASANG & SELESAIKAN SERVIS", "#16A34A");
        btnPasang.setOnClickListener(v -> pasangDanSelesaikanServis());
        cardKerja.addView(btnPasang);
        root.addView(cardKerja);

        addSpacer(root, 16);

        LinearLayout cardStok = makeCard("#1E293B");
        TextView lblStok = makeLabel("RINGKASAN STOK PER KATEGORI", "#FBBF24");
        cardStok.addView(lblStok);
        addSpacer(root, 8);

        tvStokRingkas = new TextView(this);
        tvStokRingkas.setTextSize(14f);
        tvStokRingkas.setTextColor(Color.parseColor("#CBD5E1"));
        cardStok.addView(tvStokRingkas);
        addSpacer(root, 12);

        Button btnGudang = makeButton("BUKA GUDANG / KULAKAN (+10)", "#D97706");
        btnGudang.setOnClickListener(v -> showGudangKategoriDialog());
        cardStok.addView(btnGudang);
        root.addView(cardStok);

        addSpacer(root, 14);

        Button btnPengaturan = makeButton("PENGATURAN (UBAH NAMA BENGKEL)", "#475569");
        btnPengaturan.setOnClickListener(v -> showPengaturanDialog());
        root.addView(btnPengaturan);

        addSpacer(root, 8);

        Button btnReset = makeButton("RESET GAME (10 JT & STOK 100/ITEM)", "#991B1B");
        btnReset.setOnClickListener(v -> konfirmasiReset());
        root.addView(btnReset);

        setContentView(scroll);
    }

    private void showPilihKategoriDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Pilih Kategori Kerusakan")
                .setItems(KATEGORI_KERUSAKAN, (dialog, which) -> {
                    kategoriTerpilih = KATEGORI_KERUSAKAN[which];
                    itemTerpilih = null;
                    refreshUi();
                    showPilihItemDialog();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showPilihItemDialog() {
        if (kategoriTerpilih == null) {
            Toast.makeText(this, "Pilih kategori kerusakan terlebih dahulu!", Toast.LENGTH_SHORT).show();
            showPilihKategoriDialog();
            return;
        }

        List<String> items = KATALOG_SPAREPART.get(kategoriTerpilih);
        if (items == null || items.isEmpty()) return;

        String[] labels = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            String item = items.get(i);
            labels[i] = item + " (Stok: " + getStok(kategoriTerpilih, item) + ")";
        }

        new AlertDialog.Builder(this)
                .setTitle("Kategori: " + kategoriTerpilih)
                .setItems(labels, (dialog, which) -> {
                    itemTerpilih = items.get(which);
                    refreshUi();
                })
                .setNegativeButton("Tutup", null)
                .show();
    }

    private void pasangDanSelesaikanServis() {
        if (antrean.isEmpty()) {
            antrean.add(generateKendaraanAcak());
        }
        Kendaraan k = antrean.get(0);

        if (kategoriTerpilih == null || itemTerpilih == null) {
            Toast.makeText(this, "Tukang servis harus memilih kategori dan item dulu!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!kategoriTerpilih.equals(k.kategoriKerusakan)) {
            Toast.makeText(this, "Salah kategori! Kendaraan butuh: " + k.kategoriKerusakan, Toast.LENGTH_LONG).show();
            return;
        }

        if (!itemTerpilih.equals(k.itemDibutuhkan)) {
            Toast.makeText(this, "Salah suku cadang! Kendaraan butuh: " + k.itemDibutuhkan, Toast.LENGTH_LONG).show();
            return;
        }

        int sisa = getStok(kategoriTerpilih, itemTerpilih);
        if (sisa <= 0) {
            Toast.makeText(this, "Stok " + itemTerpilih + " habis! Beli di Gudang.", Toast.LENGTH_LONG).show();
            showGudangKategoriDialog();
            return;
        }

        setStok(kategoriTerpilih, itemTerpilih, sisa - 1);
        int bayaran = getHargaJasa(k);
        uangBengkel += bayaran;
        totalServed++;

        kategoriTerpilih = null;
        itemTerpilih = null;

        antrean.remove(0);
        antrean.add(generateKendaraanAcak());

        saveData();
        refreshUi();

        Toast.makeText(this, "Servis selesai! +" + formatRupiah(bayaran), Toast.LENGTH_SHORT).show();
        umumkanKendaraan(antrean.get(0));
    }

    private void showGudangKategoriDialog() {
        String[] labels = new String[KATEGORI_KERUSAKAN.length];
        for (int i = 0; i < KATEGORI_KERUSAKAN.length; i++) {
            String kat = KATEGORI_KERUSAKAN[i];
            int harga = HARGA_KULAKAN_ITEM.getOrDefault(kat, 120_000);
            labels[i] = kat + " (+10 pcs: " + formatRupiah(harga) + ")";
        }

        new AlertDialog.Builder(this)
                .setTitle("Gudang - Pilih Kategori")
                .setItems(labels, (dialog, which) -> showGudangItemDialog(KATEGORI_KERUSAKAN[which]))
                .setNegativeButton("Tutup", null)
                .show();
    }

    private void showGudangItemDialog(String kategori) {
        List<String> items = KATALOG_SPAREPART.get(kategori);
        if (items == null) return;

        int biaya = HARGA_KULAKAN_ITEM.getOrDefault(kategori, 120_000);
        String[] labels = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            String item = items.get(i);
            labels[i] = item + " | Stok: " + getStok(kategori, item) + " | +10: " + formatRupiah(biaya);
        }

        new AlertDialog.Builder(this)
                .setTitle("Kulakan " + kategori)
                .setItems(labels, (dialog, which) -> {
                    String item = items.get(which);
                    if (uangBengkel < biaya) {
                        Toast.makeText(this, "Uang bengkel tidak cukup!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    uangBengkel -= biaya;
                    setStok(kategori, item, getStok(kategori, item) + 10);
                    saveData();
                    refreshUi();
                    Toast.makeText(this, "Berhasil kulakan +10 " + item, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Kembali", (d, w) -> showGudangKategoriDialog())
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
                .setMessage("Kembalikan saldo ke Rp 10.000.000 dan semua item ke 100 stok?")
                .setPositiveButton("Ya, Reset", (dialog, which) -> {
                    uangBengkel = 10_000_000L;
                    totalServed = 0;
                    kategoriTerpilih = null;
                    itemTerpilih = null;
                    for (String kat : KATEGORI_KERUSAKAN) {
                        List<String> items = KATALOG_SPAREPART.get(kat);
                        if (items == null) continue;
                        for (String item : items) {
                            setStok(kat, item, 100);
                        }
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
                        "  |  Selesai: " + totalServed +
                        "  |  Antrean: " + antrean.size()
        );

        if (!antrean.isEmpty()) {
            Kendaraan k = antrean.get(0);
            int sisaButuh = getStok(k.kategoriKerusakan, k.itemDibutuhkan);
            tvKendaraanAktif.setText(
                    "Kendaraan: " + k.tipe + " - " + k.nama + "\n" +
                            "Kategori: " + k.kategoriKerusakan + "\n" +
                            "Butuh Item: " + k.itemDibutuhkan + " (Stok: " + sisaButuh + ")\n" +
                            "Catatan: " + k.detail + "\n" +
                            "Tarif Jasa: " + formatRupiah(getHargaJasa(k))
            );
        }

        tvMejaKerja.setText(
                "Kategori dipilih: " + (kategoriTerpilih == null ? "-" : kategoriTerpilih) + "\n" +
                        "Item dipilih: " + (itemTerpilih == null ? "-" : itemTerpilih)
        );

        StringBuilder sb = new StringBuilder();
        for (String kat : KATEGORI_KERUSAKAN) {
            List<String> items = KATALOG_SPAREPART.get(kat);
            int totalKat = 0;
            if (items != null) {
                for (String item : items) {
                    totalKat += getStok(kat, item);
                }
            }
            sb.append("• ").append(kat).append(": ").append(totalKat).append(" pcs\n");
        }
        tvStokRingkas.setText(sb.toString().trim());
    }

    private String formatRupiah(long amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }

    private TextView makeLabel(String text, String hexColor) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(Color.parseColor(hexColor));
        return tv;
    }

    private LinearLayout makeCard(String hexColor) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(24, 20, 24, 20);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(22f);
        card.setBackground(bg);
        return card;
    }

    private Button makeButton(String text, String hexColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setAllCaps(false);
        btn.setPadding(20, 20, 20, 20);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(16f);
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
