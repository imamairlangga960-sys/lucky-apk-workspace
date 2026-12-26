package com.ojeksurabaya07;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    private static final String PREFS_NAME = "OjekGamePrefs";
    private static final String KEY_DRIVER_NAME = "driver_name";
    private static final String KEY_SPBU_NAME = "spbu_name";
    private static final String KEY_TTS_VOLUME = "tts_volume";
    private static final String KEY_TTS_RATE = "tts_rate";

    // Text to Speech
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private float ttsVolume = 1.0f; // 0.0f - 1.0f
    private float ttsRate = 1.0f;   // 0.5f - 2.0f

    // Handler untuk waktu otomatis & simulasi perjalanan
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable clockRunnable;
    private Runnable rideRunnable;

    // UI Elements
    private TextView tvClock, tvDriverStatus, tvBikeInfo;
    private TextView tvOrderInfo, tvLog;
    private Button btnFindOrder, btnStartRide, btnSpbu, btnHome, btnHospital, btnEatDrink, btnRest, btnSettings;

    // Dialog aktif agar tidak keluar otomatis
    private AlertDialog activeSpbuDialog;
    private AlertDialog activeHomeDialog;
    private AlertDialog activeHospitalDialog;

    // Status Tukang Ojek & SPBU
    private String driverName = "Pak Joko";
    private String spbuName = "SPBU Pertamina";
    private int stamina = 100;
    private int lapar = 0;   // 0 = kenyang, 100 = sangat lapar
    private int haus = 0;    // 0 = segar, 100 = sangat haus
    private int saldo = 1000000; // Tabungan awal Rp1.000.000

    // Status Sakit & Rumah Sakit
    private boolean isSick = false;
    private String currentIllness = "";
    private int currentIllnessFee = 0;

    private static class IllnessInfo {
        final String name;
        final int fee;

        IllnessInfo(String name, int fee) {
            this.name = name;
            this.fee = fee;
        }
    }

    private final IllnessInfo[] illnesses = {
            new IllnessInfo("Demam", 50000),
            new IllnessInfo("Flu", 25000),
            new IllnessInfo("Batuk", 30000),
            new IllnessInfo("Pusing kepala", 40000),
            new IllnessInfo("Sakit gigi", 65000),
            new IllnessInfo("Pegal linu", 35000)
    };

    // Status Motor & BBM
    private final String bikeType = "Honda Supra X 125";
    private double fuelLiters = 4.0;      // Sisa awal
    private final double maxFuel = 5.0;   // Maksimal tangki 5 liter
    private final int fuelPricePerLiter = 10000; // Rp10.000 per liter

    // Model titik lokasi detail (zona: 0 = Surabaya, 1 = Sidoarjo, 2 = Mojokerto)
    private static class LocationPoint {
        final String name;
        final int zone;
        final int posKm;

        LocationPoint(String name, int zone, int posKm) {
            this.name = name;
            this.zone = zone;
            this.posKm = posKm;
        }
    }

    private final LocationPoint[] locations = {
            // Surabaya (Zona 0)
            new LocationPoint("Stasiun Gubeng, Surabaya", 0, 8),
            new LocationPoint("Stasiun Pasar Turi, Surabaya", 0, 6),
            new LocationPoint("Terminal Bungurasih (Purabaya), Surabaya", 0, 20),
            new LocationPoint("Tunjungan Plaza, Surabaya Pusat", 0, 9),
            new LocationPoint("Royal Plaza, Surabaya Selatan", 0, 15),
            new LocationPoint("Kebun Binatang Surabaya, Wonokromo", 0, 14),
            new LocationPoint("RSUD Dr. Soetomo, Surabaya Timur", 0, 10),
            new LocationPoint("Kampus ITS Sukolilo, Surabaya Timur", 0, 12),
            new LocationPoint("Kampus Unair C, Mulyorejo Surabaya", 0, 7),
            new LocationPoint("Pelabuhan Tanjung Perak, Surabaya Utara", 0, 0),

            // Sidoarjo (Zona 1)
            new LocationPoint("Alun-Alun Sidoarjo Kota", 1, 28),
            new LocationPoint("Stasiun Sidoarjo Kota", 1, 29),
            new LocationPoint("Terminal Larangan, Sidoarjo", 1, 31),
            new LocationPoint("Lippo Plaza Sidoarjo", 1, 27),
            new LocationPoint("Bundaran Waru / Cito, Sidoarjo", 1, 21),
            new LocationPoint("Pasar Krian, Sidoarjo Barat", 1, 34),
            new LocationPoint("RSUD Sidoarjo, Lingkar Timur", 1, 30),
            new LocationPoint("Kawasan Industri Jabon, Sidoarjo", 1, 40),

            // Mojokerto (Zona 2)
            new LocationPoint("Alun-Alun Mojokerto Kota", 2, 52),
            new LocationPoint("Stasiun Mojokerto Kota", 2, 51),
            new LocationPoint("Terminal Kertajaya, Mojokerto", 2, 54),
            new LocationPoint("Sunrise Mall, Prajuritkulon Mojokerto", 2, 50),
            new LocationPoint("Situs Trowulan (Majapahit), Mojokerto", 2, 62),
            new LocationPoint("RSUD Dr. Wahidin Sudiro Husodo, Mojokerto", 2, 53),
            new LocationPoint("Terminal Mojosari, Mojokerto", 2, 46)
    };

    // Posisi terakhir tukang ojek (titik penurunan penumpang terakhir)
    private int currentDriverLocationIdx = 0;

    // Data Penumpang Acak
    private final String[] maleNames = {
            "Budi", "Rizky", "Dimas", "Agus", "Hendra", "Fajar", "Bayu", "Arif"
    };
    private final String[] femaleNames = {
            "Siti", "Dewi", "Ayu", "Rina", "Nadia", "Lestari", "Putri", "Mega"
    };
    private final String[] maleTitles = {"Mas", "Bapak", "Kakek"};
    private final String[] femaleTitles = {"Mbak", "Ibu", "Nenek"};
    private final String[] jobs = {
            "Mahasiswa", "Pegawai Kantoran", "Pedagang Pasar", "Guru",
            "Perawat", "Teknisi", "Barista", "Karyawan Pabrik", "Pensiunan"
    };

    private String passengerTitle = "";
    private String passengerName = "";
    private String passengerGender = "";
    private String passengerJob = "";

    // Data Order Aktif
    private boolean hasOrder = false;
    private boolean isRiding = false;
    private int originIdx = 0;
    private int destIdx = 0;
    private String origin = "";
    private String destination = "";
    private int distanceKm = 0;
    private int currentFare = 0;
    private int progressKm = 0;

    private final Random random = new Random();
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadSavedSettings();

        // Inisialisasi TTS
        tts = new TextToSpeech(this, this);

        // Bangun UI tanpa XML
        buildUI();

        // Mulai Jam Otomatis
        startClock();

        // Update tampilan awal
        updateStatusUI();
        tvOrderInfo.setText("Posisi saat ini: " + locations[currentDriverLocationIdx].name +
                "\nStatus: Menunggu orderan penumpang...");

        speakAndLog("Halo " + driverName + ". Tabungan awal Anda satu juta rupiah. Posisi Anda saat ini di " +
                locations[currentDriverLocationIdx].name + ". Selamat bekerja di wilayah Surabaya, Sidoarjo, dan Mojokerto.");
    }

    private void loadSavedSettings() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        driverName = prefs.getString(KEY_DRIVER_NAME, "Pak Joko");
        spbuName = prefs.getString(KEY_SPBU_NAME, "SPBU Pertamina");
        ttsVolume = prefs.getFloat(KEY_TTS_VOLUME, 1.0f);
        ttsRate = prefs.getFloat(KEY_TTS_RATE, 1.0f);
    }

    private void saveSettings() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_DRIVER_NAME, driverName)
                .putString(KEY_SPBU_NAME, spbuName)
                .putFloat(KEY_TTS_VOLUME, ttsVolume)
                .putFloat(KEY_TTS_RATE, ttsRate)
                .apply();
    }

    private void applyTtsSettings() {
        if (ttsReady && tts != null) {
            tts.setSpeechRate(ttsRate);
        }
    }

    private void buildUI() {
        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.parseColor("#121212"));
        rootLayout.setPadding(24, 24, 24, 24);
        rootLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // ==========================================
        // BAGIAN ATAS (KIRI, TENGAH, KANAN)
        // ==========================================
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setBackgroundColor(Color.parseColor("#1E1E1E"));
        topBar.setPadding(16, 16, 16, 16);
        LinearLayout.LayoutParams topBarParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        topBarParams.setMargins(0, 0, 0, 24);
        topBar.setLayoutParams(topBarParams);

        // KIRI: Hari, Tanggal, Waktu & Suasana
        tvClock = new TextView(this);
        tvClock.setTextColor(Color.parseColor("#00E676"));
        tvClock.setTextSize(11);
        tvClock.setTypeface(null, Typeface.BOLD);
        tvClock.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        tvClock.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f));
        topBar.addView(tvClock);

        // TENGAH: Status Tukang Ojek
        tvDriverStatus = new TextView(this);
        tvDriverStatus.setTextColor(Color.WHITE);
        tvDriverStatus.setTextSize(12);
        tvDriverStatus.setGravity(Gravity.CENTER);
        tvDriverStatus.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.7f));
        topBar.addView(tvDriverStatus);

        // KANAN: Jenis Motor & BBM
        tvBikeInfo = new TextView(this);
        tvBikeInfo.setTextColor(Color.parseColor("#FFD600"));
        tvBikeInfo.setTextSize(12);
        tvBikeInfo.setTypeface(null, Typeface.BOLD);
        tvBikeInfo.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        tvBikeInfo.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        topBar.addView(tvBikeInfo);

        rootLayout.addView(topBar);

        // ==========================================
        // PANEL INFO ORDER & PERJALANAN
        // ==========================================
        tvOrderInfo = new TextView(this);
        tvOrderInfo.setTextColor(Color.WHITE);
        tvOrderInfo.setTextSize(16);
        tvOrderInfo.setBackgroundColor(Color.parseColor("#263238"));
        tvOrderInfo.setPadding(24, 24, 24, 24);
        tvOrderInfo.setText("Status: Menunggu orderan penumpang...");
        LinearLayout.LayoutParams orderParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        orderParams.setMargins(0, 0, 0, 20);
        tvOrderInfo.setLayoutParams(orderParams);
        rootLayout.addView(tvOrderInfo);

        // ==========================================
        // TOMBOL AKSI UTAMA
        // ==========================================
        btnFindOrder = createStyledButton("cari older", "#0288D1");
        btnFindOrder.setOnClickListener(v -> findPassenger());
        rootLayout.addView(btnFindOrder);

        btnStartRide = createStyledButton("Antarkan penumpang", "#388E3C");
        btnStartRide.setEnabled(false);
        btnStartRide.setOnClickListener(v -> startRide());
        rootLayout.addView(btnStartRide);

        // Baris Tombol Pendukung 1 (SPBU, Rumah, Rumah Sakit)
        LinearLayout actionRow1 = new LinearLayout(this);
        actionRow1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams row1Params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        row1Params.setMargins(0, 8, 0, 8);
        actionRow1.setLayoutParams(row1Params);

        btnSpbu = createSmallButton("SPBU\n(BBM)", "#F57C00");
        btnSpbu.setOnClickListener(v -> openSpbuDialog());
        actionRow1.addView(btnSpbu);

        btnHome = createSmallButton("rumah", "#00796B");
        btnHome.setOnClickListener(v -> openHomeDialog());
        actionRow1.addView(btnHome);

        btnHospital = createSmallButton("Rumah Sakit\n(Berobat)", "#C62828");
        btnHospital.setOnClickListener(v -> openHospitalDialog());
        actionRow1.addView(btnHospital);

        rootLayout.addView(actionRow1);

        // Baris Tombol Pendukung 2 (Makan/Minum, Istirahat)
        LinearLayout actionRow2 = new LinearLayout(this);
        actionRow2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams row2Params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        row2Params.setMargins(0, 0, 0, 12);
        actionRow2.setLayoutParams(row2Params);

        btnEatDrink = createSmallButton("Makan/Minum\n(Rp15rb)", "#D32F2F");
        btnEatDrink.setOnClickListener(v -> eatAndDrink());
        actionRow2.addView(btnEatDrink);

        btnRest = createSmallButton("Istirahat pulihkan stamina", "#7B1FA2");
        btnRest.setOnClickListener(v -> takeRest());
        actionRow2.addView(btnRest);

        rootLayout.addView(actionRow2);

        // Tombol Menu Pengaturan Terpadu
        btnSettings = createStyledButton("Pengaturan (Nama, SPBU, Volume & Kecepatan TTS)", "#455A64");
        btnSettings.setOnClickListener(v -> openSettingsDialog());
        rootLayout.addView(btnSettings);

        // ==========================================
        // LOG AKTIVITAS (AUDIO HISTORY)
        // ==========================================
        TextView logTitle = new TextView(this);
        logTitle.setText("Riwayat & Narasi Audio:");
        logTitle.setTextColor(Color.LTGRAY);
        logTitle.setTextSize(14);
        logTitle.setPadding(0, 0, 0, 8);
        rootLayout.addView(logTitle);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#1A1A1A"));
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0, 1.0f
        ));

        tvLog = new TextView(this);
        tvLog.setTextColor(Color.parseColor("#E0E0E0"));
        tvLog.setTextSize(14);
        tvLog.setPadding(20, 20, 20, 20);
        scrollView.addView(tvLog);

        rootLayout.addView(scrollView);

        setContentView(rootLayout);
    }

    private Button createStyledButton(String text, String colorHex) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(Color.parseColor(colorHex));
        btn.setAllCaps(false);
        btn.setTextSize(15);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 14);
        btn.setLayoutParams(params);
        return btn;
    }

    private Button createSmallButton(String text, String colorHex) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(Color.parseColor(colorHex));
        btn.setAllCaps(false);
        btn.setTextSize(12);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        );
        params.setMargins(4, 0, 4, 0);
        btn.setLayoutParams(params);
        return btn;
    }

    private void dismissDialogSafely(AlertDialog dialog) {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    // ==========================================
    // RUMAH SAKIT & PENGOBATAN PENYAKIT
    // ==========================================
    private void triggerRandomIllnessIfNeeded() {
        if (isSick) return;
        int chance = 18; // Dasar 18% setelah perjalanan
        if (stamina < 35 || lapar > 75 || haus > 75) {
            chance = 45;
        }
        if (random.nextInt(100) < chance) {
            IllnessInfo chosen = illnesses[random.nextInt(illnesses.length)];
            isSick = true;
            currentIllness = chosen.name;
            currentIllnessFee = chosen.fee;
            hasOrder = false;
            btnStartRide.setEnabled(false);

            String msg = "Perhatian! " + driverName + " jatuh sakit: " + currentIllness +
                    ". Anda tidak bisa mengambil penumpang sebelum berobat ke Rumah Sakit. Biaya berobat " +
                    formatRupiah(currentIllnessFee) + ".";
            tvOrderInfo.setText("SAKIT: " + currentIllness +
                    "\nBiaya Berobat: " + formatRupiah(currentIllnessFee) +
                    "\nSilakan pergi ke Rumah Sakit.");
            updateStatusUI();
            speakAndLog(msg);
        }
    }

    private void openHospitalDialog() {
        if (isRiding) {
            speakAndLog("Tidak bisa ke Rumah Sakit saat sedang mengantar penumpang.");
            return;
        }

        dismissDialogSafely(activeHospitalDialog);

        String title;
        String[] options;
        if (isSick) {
            title = "Rumah Sakit - Pasien: " + driverName + " (Sakit: " + currentIllness + ")";
            options = new String[]{
                    "Berobat " + currentIllness + " (" + formatRupiah(currentIllnessFee) + ")",
                    "Cek Daftar Tarif Penyakit (Info)"
            };
        } else {
            title = "Rumah Sakit - Kondisi Sehat (Saldo: " + formatRupiah(saldo) + ")";
            options = new String[]{
                    "Cek Daftar Tarif Penyakit (Info)"
            };
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setCancelable(false);
        builder.setItems(options, null);
        builder.setNegativeButton("Keluar Rumah Sakit", (dialog, which) -> {
            dismissDialogSafely(activeHospitalDialog);
            speakAndLog("Anda keluar dari Rumah Sakit.");
        });

        activeHospitalDialog = builder.create();
        activeHospitalDialog.show();
        activeHospitalDialog.getListView().setOnItemClickListener((parent, view, position, id) -> {
            if (isSick && position == 0) {
                treatIllness();
                openHospitalDialog();
            } else {
                showIllnessPriceList();
            }
        });
    }

    private void showIllnessPriceList() {
        StringBuilder sb = new StringBuilder();
        for (IllnessInfo info : illnesses) {
            sb.append("- ").append(info.name).append(": ").append(formatRupiah(info.fee)).append("\n");
        }
        new AlertDialog.Builder(this)
                .setTitle("Daftar Biaya Berobat Rumah Sakit")
                .setMessage(sb.toString().trim())
                .setPositiveButton("Tutup", null)
                .show();
    }

    private void treatIllness() {
        if (!isSick) {
            speakAndLog("Kondisi Anda sedang sehat, tidak perlu berobat.");
            return;
        }
        if (saldo < currentIllnessFee) {
            speakAndLog("Saldo tidak cukup untuk berobat " + currentIllness +
                    ". Dibutuhkan " + formatRupiah(currentIllnessFee) + ".");
            return;
        }

        saldo -= currentIllnessFee;
        String healedIllness = currentIllness;
        int paid = currentIllnessFee;

        isSick = false;
        currentIllness = "";
        currentIllnessFee = 0;
        stamina = Math.max(stamina, 65);

        updateStatusUI();
        tvOrderInfo.setText("Posisi saat ini: " + locations[currentDriverLocationIdx].name +
                "\nStatus: Sembuh dari " + healedIllness + ". Siap mencari order.");

        speakAndLog("Alhamdulillah, Anda sudah berobat " + healedIllness + " di Rumah Sakit seharga " +
                formatRupiah(paid) + ". Sekarang Anda sudah sehat dan bisa mengambil penumpang lagi.");
    }

    // ==========================================
    // RUMAH & RUANGAN-RUANGANNYA (TIDAK KELUAR OTOMATIS)
    // ==========================================
    private void openHomeDialog() {
        if (isRiding) {
            speakAndLog("Tidak bisa pulang ke rumah saat sedang mengantar penumpang.");
            return;
        }

        dismissDialogSafely(activeHomeDialog);

        String[] rooms = {
                "Kamar Tidur (Stamina +50, Lapar +5, Haus +5 - Gratis)",
                "Dapur (Lapar -65, Stamina +15 - Rp12.000)",
                "Ruang Makan/Minum (Haus -70, Lapar -20 - Rp8.000)",
                "Kamar Mandi (Haus -15, Stamina +20 - Gratis)",
                "Garasi (BBM +0.25 L cadangan - Gratis)"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Rumah " + driverName + " (Status: Saldo " + formatRupiah(saldo) + ", BBM " +
                String.format(Locale.US, "%.2f", fuelLiters) + " L)");
        builder.setCancelable(false);
        builder.setItems(rooms, null);
        builder.setNegativeButton("Keluar Rumah", (dialog, which) -> {
            dismissDialogSafely(activeHomeDialog);
            speakAndLog("Anda keluar dari rumah " + driverName + ".");
        });

        activeHomeDialog = builder.create();
        activeHomeDialog.show();
        activeHomeDialog.getListView().setOnItemClickListener((parent, view, position, id) -> {
            useHomeRoom(position);
            openHomeDialog();
        });
    }

    private void useHomeRoom(int roomIndex) {
        switch (roomIndex) {
            case 0: // Kamar Tidur
                stamina = Math.min(100, stamina + 50);
                lapar = Math.min(100, lapar + 5);
                haus = Math.min(100, haus + 5);
                updateStatusUI();
                speakAndLog("Di Kamar Tidur, Anda beristirahat nyenyak. Stamina sekarang " + stamina + " persen.");
                break;

            case 1: // Dapur
                if (saldo < 12000) {
                    speakAndLog("Saldo tidak cukup untuk belanja bahan masakan di Dapur.");
                    return;
                }
                saldo -= 12000;
                lapar = Math.max(0, lapar - 65);
                stamina = Math.min(100, stamina + 15);
                updateStatusUI();
                speakAndLog("Di Dapur, Anda memasak dan makan. Rasa lapar berkurang, saldo tersisa " + formatRupiah(saldo) + ".");
                break;

            case 2: // Ruang Makan / Minum
                if (saldo < 8000) {
                    speakAndLog("Saldo tidak cukup untuk minuman dan camilan di Ruang Makan.");
                    return;
                }
                saldo -= 8000;
                haus = Math.max(0, haus - 70);
                lapar = Math.max(0, lapar - 20);
                updateStatusUI();
                speakAndLog("Di Ruang Makan, Anda minum dan menikmati camilan. Rasa haus hilang, saldo tersisa " + formatRupiah(saldo) + ".");
                break;

            case 3: // Kamar Mandi
                haus = Math.max(0, haus - 15);
                stamina = Math.min(100, stamina + 20);
                updateStatusUI();
                speakAndLog("Di Kamar Mandi, Anda mandi air segar. Badan terasa lebih bugar, stamina " + stamina + " persen.");
                break;

            case 4: // Garasi
                if (fuelLiters >= maxFuel) {
                    speakAndLog("Di Garasi, tangki motor sudah penuh.");
                    return;
                }
                fuelLiters = Math.min(maxFuel, fuelLiters + 0.25);
                updateStatusUI();
                speakAndLog("Di Garasi, Anda mengecek motor dan mengisi cadangan 0,25 liter. BBM sekarang " +
                        String.format(Locale.US, "%.2f", fuelLiters) + " liter.");
                break;
        }
    }

    // ==========================================
    // MENU PENGATURAN TERPADU
    // ==========================================
    private void openSettingsDialog() {
        if (isRiding) {
            speakAndLog("Tidak bisa membuka pengaturan saat sedang mengantar penumpang.");
            return;
        }

        ScrollView dialogScroll = new ScrollView(this);
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(40, 24, 40, 20);
        dialogScroll.addView(dialogLayout);

        TextView lblDriver = new TextView(this);
        lblDriver.setText("Nama Tukang Ojek:");
        lblDriver.setTypeface(null, Typeface.BOLD);
        dialogLayout.addView(lblDriver);

        final EditText inputDriver = new EditText(this);
        inputDriver.setText(driverName);
        inputDriver.setSingleLine(true);
        dialogLayout.addView(inputDriver);

        TextView lblSpbu = new TextView(this);
        lblSpbu.setText("Nama SPBU:");
        lblSpbu.setTypeface(null, Typeface.BOLD);
        lblSpbu.setPadding(0, 20, 0, 0);
        dialogLayout.addView(lblSpbu);

        final EditText inputSpbu = new EditText(this);
        inputSpbu.setText(spbuName);
        inputSpbu.setSingleLine(true);
        dialogLayout.addView(inputSpbu);

        int initialVolumePercent = Math.round(ttsVolume * 100f);
        final TextView lblVolume = new TextView(this);
        lblVolume.setText("Volume Suara TTS: " + initialVolumePercent + "%");
        lblVolume.setTypeface(null, Typeface.BOLD);
        lblVolume.setPadding(0, 24, 0, 8);
        dialogLayout.addView(lblVolume);

        final SeekBar seekVolume = new SeekBar(this);
        seekVolume.setMax(100);
        seekVolume.setProgress(initialVolumePercent);
        seekVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                lblVolume.setText("Volume Suara TTS: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        dialogLayout.addView(seekVolume);

        int initialRateProgress = Math.round(ttsRate * 100f);
        final TextView lblRate = new TextView(this);
        lblRate.setText("Kecepatan Suara TTS: " + String.format(Locale.US, "%.2fx", ttsRate));
        lblRate.setTypeface(null, Typeface.BOLD);
        lblRate.setPadding(0, 24, 0, 8);
        dialogLayout.addView(lblRate);

        final SeekBar seekRate = new SeekBar(this);
        seekRate.setMax(200);
        seekRate.setProgress(Math.max(50, initialRateProgress));
        seekRate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int clamped = Math.max(50, progress);
                if (progress < 50) seekBar.setProgress(50);
                float rate = clamped / 100f;
                lblRate.setText("Kecepatan Suara TTS: " + String.format(Locale.US, "%.2fx", rate));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        dialogLayout.addView(seekRate);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pengaturan");
        builder.setView(dialogScroll);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String newDriver = inputDriver.getText().toString().trim();
            String newSpbu = inputSpbu.getText().toString().trim();

            if (!newDriver.isEmpty()) driverName = newDriver;
            if (!newSpbu.isEmpty()) spbuName = newSpbu;

            ttsVolume = seekVolume.getProgress() / 100f;
            ttsRate = Math.max(50, seekRate.getProgress()) / 100f;

            saveSettings();
            applyTtsSettings();
            updateStatusUI();

            int volPercent = Math.round(ttsVolume * 100f);
            speakAndLog("Pengaturan disimpan. Nama tukang ojek " + driverName +
                    ", SPBU " + spbuName +
                    ", volume " + volPercent + " persen, kecepatan suara " +
                    String.format(Locale.US, "%.1f", ttsRate) + " kali.");
        });

        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    // ==========================================
    // HARI, TANGGAL, JAM & SUASANA OTOMATIS
    // ==========================================
    private String getAtmosphereByHour(int hour) {
        if (hour >= 4 && hour < 11) {
            return "Pagi Cerah";
        } else if (hour >= 11 && hour < 15) {
            return "Siang Terik";
        } else if (hour >= 15 && hour < 18) {
            return "Sore Teduh";
        } else {
            return "Malam Tenang";
        }
    }

    private void startClock() {
        clockRunnable = new Runnable() {
            @Override
            public void run() {
                Locale idLocale = new Locale("id", "ID");
                Date now = new Date();
                Calendar cal = Calendar.getInstance(idLocale);
                cal.setTime(now);
                int hour = cal.get(Calendar.HOUR_OF_DAY);

                SimpleDateFormat dayDateFormat = new SimpleDateFormat("EEEE, dd/MM/yyyy", idLocale);
                SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", idLocale);
                String atmosphere = getAtmosphereByHour(hour);

                tvClock.setText(dayDateFormat.format(now) +
                        "\n" + timeFormat.format(now) +
                        "\nSuasana: " + atmosphere);
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(clockRunnable);
    }

    // ==========================================
    // UPDATE STATUS UI
    // ==========================================
    private void updateStatusUI() {
        String healthLabel = isSick ? "SAKIT (" + currentIllness + ")" : "Sehat";
        String statusText = "Nama: " + driverName + " [" + healthLabel + "]" +
                "\nStamina: " + stamina + "% | Lapar: " + lapar + "% | Haus: " + haus + "%" +
                "\nSaldo: " + formatRupiah(saldo);
        tvDriverStatus.setText(statusText);

        String bikeText = bikeType +
                "\nBBM: " + String.format(Locale.US, "%.2f", fuelLiters) + " L";
        tvBikeInfo.setText(bikeText);
    }

    private String formatRupiah(int amount) {
        return rupiahFormat.format(amount).replace(",00", "");
    }

    // ==========================================
    // CARI PENUMPANG ACAK & HITUNG TARIF
    // ==========================================
    private void generateRandomPassenger() {
        boolean isMale = random.nextBoolean();
        if (isMale) {
            passengerGender = "Laki-laki";
            passengerTitle = maleTitles[random.nextInt(maleTitles.length)];
            passengerName = maleNames[random.nextInt(maleNames.length)];
        } else {
            passengerGender = "Perempuan";
            passengerTitle = femaleTitles[random.nextInt(femaleTitles.length)];
            passengerName = femaleNames[random.nextInt(femaleNames.length)];
        }
        passengerJob = jobs[random.nextInt(jobs.length)];
    }

    private String getPassengerFullLabel() {
        return passengerTitle + " " + passengerName;
    }

    private void findPassenger() {
        if (isRiding) {
            speakAndLog("Anda sedang mengantar penumpang, selesaikan dulu perjalanan ini.");
            return;
        }
        if (isSick) {
            speakAndLog("Anda sedang sakit " + currentIllness + " dan tidak bisa mengambil penumpang. Silakan berobat ke Rumah Sakit.");
            return;
        }
        if (fuelLiters <= 0.05) {
            speakAndLog("Bahan bakar motor Anda habis! Silakan isi bensin di " + spbuName + " terlebih dahulu.");
            return;
        }
        if (stamina <= 10) {
            speakAndLog("Stamina Anda terlalu rendah. Silakan istirahat terlebih dahulu.");
            return;
        }

        generateRandomPassenger();

        originIdx = currentDriverLocationIdx;
        do {
            destIdx = random.nextInt(locations.length);
        } while (destIdx == originIdx);

        LocationPoint originPoint = locations[originIdx];
        LocationPoint destPoint = locations[destIdx];

        origin = originPoint.name;
        destination = destPoint.name;

        int baseDiff = Math.abs(originPoint.posKm - destPoint.posKm);
        int extraJitter = random.nextInt(5);
        distanceKm = Math.max(3, baseDiff + extraJitter);

        currentFare = distanceKm * 2500;
        hasOrder = true;

        String passengerLabel = getPassengerFullLabel();
        String info = "Order Masuk! (Posisi Anda: " + origin + ")" +
                "\nPenumpang: " + passengerLabel + " (" + passengerGender + ", " + passengerJob + ")" +
                "\nJemput: " + origin + "\nTujuan: " + destination +
                "\nJarak: " + distanceKm + " km\nTarif: " + formatRupiah(currentFare);
        tvOrderInfo.setText(info);
        btnStartRide.setEnabled(true);

        speakAndLog("Orderan baru masuk di posisi Anda sekarang, " + origin + "! Penumpang " + passengerLabel +
                ", jenis kelamin " + passengerGender + ", pekerjaan " + passengerJob +
                ". Tujuan ke " + destination + ". Jarak " + distanceKm + " kilometer, ongkos " + currentFare + " rupiah.");
    }

    // ==========================================
    // MULAI PERJALANAN (OTOMATIS TURUN & BAYAR)
    // ==========================================
    private void startRide() {
        if (!hasOrder || isRiding) return;

        if (isSick) {
            speakAndLog("Anda sedang sakit " + currentIllness + ". Pergi ke Rumah Sakit dulu sebelum mengantar penumpang.");
            return;
        }

        double estimatedFuelNeeded = distanceKm / 45.0;
        if (fuelLiters < estimatedFuelNeeded) {
            speakAndLog("Bensin tidak cukup untuk jarak " + distanceKm + " kilometer. Silakan isi di " + spbuName + " dulu.");
            return;
        }

        isRiding = true;
        hasOrder = false;
        progressKm = 0;
        btnFindOrder.setEnabled(false);
        btnStartRide.setEnabled(false);
        btnSpbu.setEnabled(false);
        btnHome.setEnabled(false);
        btnHospital.setEnabled(false);
        btnSettings.setEnabled(false);

        String passengerLabel = getPassengerFullLabel();
        speakAndLog("Mengantar " + passengerLabel + " dari " + origin + " menuju " + destination + ". Hati-hati di jalan.");

        rideRunnable = new Runnable() {
            @Override
            public void run() {
                int step = Math.max(1, distanceKm / 5);
                progressKm += step;
                if (progressKm > distanceKm) progressKm = distanceKm;

                fuelLiters -= (step / 45.0);
                if (fuelLiters < 0) fuelLiters = 0;

                tvOrderInfo.setText("Mengantar " + passengerLabel + " (" + passengerJob + ") ke " + destination +
                        "\nProgres: " + progressKm + " / " + distanceKm + " km");
                updateStatusUI();

                if (progressKm < distanceKm) {
                    handler.postDelayed(this, 1500);
                } else {
                    finishRide();
                }
            }
        };
        handler.postDelayed(rideRunnable, 1500);
    }

    private void finishRide() {
        isRiding = false;

        currentDriverLocationIdx = destIdx;

        saldo += currentFare;
        stamina = Math.max(0, stamina - (5 + distanceKm / 5));
        lapar = Math.min(100, lapar + (4 + distanceKm / 6));
        haus = Math.min(100, haus + (6 + distanceKm / 5));

        updateStatusUI();

        String passengerLabel = getPassengerFullLabel();
        String finishMsg = "Sampai di " + destination + "! " + passengerLabel + " turun sendiri dan langsung membayar otomatis sebesar " +
                formatRupiah(currentFare) + ". Posisi Anda sekarang di " + destination +
                ". Saldo Anda sekarang " + formatRupiah(saldo) + ".";
        tvOrderInfo.setText("Perjalanan Selesai!\n" + finishMsg);

        btnFindOrder.setEnabled(true);
        btnSpbu.setEnabled(true);
        btnHome.setEnabled(true);
        btnHospital.setEnabled(true);
        btnSettings.setEnabled(true);

        speakAndLog(finishMsg);
        triggerRandomIllnessIfNeeded();
    }

    // ==========================================
    // SPBU: PERTALITE & PERTAMAX (TIDAK KELUAR OTOMATIS)
    // ==========================================
    private void openSpbuDialog() {
        if (isRiding) {
            speakAndLog("Tidak bisa ke SPBU saat sedang mengantar penumpang.");
            return;
        }

        dismissDialogSafely(activeSpbuDialog);

        String[] fuelOptions = {
                "Pertalite (Rp10.000 / liter)",
                "Pertamax (Rp10.000 / liter)"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(spbuName + " - Pilih Bahan Bakar (BBM: " +
                String.format(Locale.US, "%.2f", fuelLiters) + " L)");
        builder.setCancelable(false);
        builder.setItems(fuelOptions, null);
        builder.setNegativeButton("Keluar SPBU", (dialog, which) -> {
            dismissDialogSafely(activeSpbuDialog);
            speakAndLog("Anda keluar dari " + spbuName + ".");
        });

        activeSpbuDialog = builder.create();
        activeSpbuDialog.show();
        activeSpbuDialog.getListView().setOnItemClickListener((parent, view, position, id) -> {
            String selectedFuel = (position == 0) ? "Pertalite" : "Pertamax";
            openLiterSelectionDialog(selectedFuel);
        });
    }

    private void openLiterSelectionDialog(String fuelName) {
        dismissDialogSafely(activeSpbuDialog);

        final int[] literChoices = {1, 2, 3, 4, 5};
        String[] labels = new String[literChoices.length];
        for (int i = 0; i < literChoices.length; i++) {
            int liters = literChoices[i];
            int totalCost = liters * fuelPricePerLiter;
            labels[i] = "Beli " + liters + " liter (" + formatRupiah(totalCost) + ")";
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(spbuName + " - " + fuelName + " (BBM: " +
                String.format(Locale.US, "%.2f", fuelLiters) + "/" + (int) maxFuel + " L)");
        builder.setCancelable(false);
        builder.setItems(labels, null);
        builder.setNeutralButton("Ganti BBM", (dialog, which) -> openSpbuDialog());
        builder.setNegativeButton("Keluar SPBU", (dialog, which) -> {
            dismissDialogSafely(activeSpbuDialog);
            speakAndLog("Anda keluar dari " + spbuName + ".");
        });

        activeSpbuDialog = builder.create();
        activeSpbuDialog.show();
        activeSpbuDialog.getListView().setOnItemClickListener((parent, view, position, id) -> {
            int liters = literChoices[position];
            buyFuel(fuelName, liters);
            openLiterSelectionDialog(fuelName);
        });
    }

    private void buyFuel(String fuelName, int liters) {
        if (fuelLiters >= maxFuel) {
            speakAndLog("Tangki motor Anda sudah penuh.");
            return;
        }
        if (fuelLiters + liters > maxFuel + 0.001) {
            speakAndLog("Melebihi kapasitas tangki maksimal " + (int) maxFuel + " liter. Sisa tangki saat ini " +
                    String.format(Locale.US, "%.2f", fuelLiters) + " liter.");
            return;
        }

        int totalCost = liters * fuelPricePerLiter;
        if (saldo < totalCost) {
            speakAndLog("Saldo tidak cukup untuk membeli " + liters + " liter " + fuelName +
                    " seharga " + formatRupiah(totalCost) + ".");
            return;
        }

        saldo -= totalCost;
        fuelLiters = Math.min(maxFuel, fuelLiters + liters);
        updateStatusUI();

        speakAndLog("Di " + spbuName + ", berhasil membeli " + liters + " liter " + fuelName +
                " seharga " + formatRupiah(totalCost) + ". Sisa BBM sekarang " +
                String.format(Locale.US, "%.2f", fuelLiters) + " liter.");
    }

    // ==========================================
    // MAKAN / MINUM & ISTIRAHAT
    // ==========================================
    private void eatAndDrink() {
        if (isRiding) return;
        int cost = 15000;
        if (saldo < cost) {
            speakAndLog("Saldo Anda tidak cukup untuk makan dan minum.");
            return;
        }
        saldo -= cost;
        lapar = Math.max(0, lapar - 50);
        haus = Math.max(0, haus - 60);
        stamina = Math.min(100, stamina + 15);
        updateStatusUI();
        speakAndLog("Anda sudah makan dan minum seharga lima belas ribu rupiah. Lapar dan haus berkurang.");
    }

    private void takeRest() {
        if (isRiding) return;
        stamina = Math.min(100, stamina + 35);
        updateStatusUI();
        speakAndLog("Anda beristirahat untuk memulihkan stamina. Stamina sekarang " + stamina + " persen.");
    }

    // ==========================================
    // AUDIO TTS & LOG
    // ==========================================
    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = tts.setLanguage(new Locale("id", "ID"));
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build());
                ttsReady = true;
                applyTtsSettings();
            }
        }
    }

    private void speakAndLog(String message) {
        String timeStamp = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        tvLog.setText("[" + timeStamp + "] " + message + "\n\n" + tvLog.getText().toString());
        if (ttsReady) {
            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, ttsVolume);
            params.putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC);
            tts.setSpeechRate(ttsRate);
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, params, "ojek_tts");
        } else {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dismissDialogSafely(activeSpbuDialog);
        dismissDialogSafely(activeHomeDialog);
        dismissDialogSafely(activeHospitalDialog);
        handler.removeCallbacks(clockRunnable);
        if (rideRunnable != null) handler.removeCallbacks(rideRunnable);
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
