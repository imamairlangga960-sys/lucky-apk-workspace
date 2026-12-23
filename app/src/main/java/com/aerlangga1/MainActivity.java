package com.aerlangga1;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "os_ojek_surabaya_prefs";
    private static final String KEY_NAME = "driver_name";
    private static final String KEY_HOME = "home_address";
    private static final String KEY_BALANCE = "savings_balance";
    private static final String KEY_TTS_VOL = "tts_volume"; // 0..100
    private static final String KEY_STAMINA = "stamina";
    private static final String KEY_HUNGER = "hunger";
    private static final String KEY_THIRST = "thirst";
    private static final String KEY_LOVE = "love";

    private SharedPreferences prefs;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private ToneGenerator toneGen;

    // Data pemain & status
    private String driverName;
    private String homeAddress;
    private long savingsBalance;
    private int ttsVolumePercent; // 0 - 100

    private int stamina; // 0 - 100
    private int hunger;  // 0 - 100 (100 = kenyang / baik)
    private int thirst;  // 0 - 100 (100 = segar / baik)
    private int love;    // 0 - 100

    // Perjalanan aktif
    private static class Trip {
        String pickupArea;
        String dropoffArea;
        long fare;
        int distanceCost;

        Trip(String pickupArea, String dropoffArea, long fare, int distanceCost) {
            this.pickupArea = pickupArea;
            this.dropoffArea = dropoffArea;
            this.fare = fare;
            this.distanceCost = distanceCost;
        }
    }

    private Trip activeTrip = null;

    // Wilayah Surabaya & tarif dasar
    private static class Area {
        String name;
        long baseFare;

        Area(String name, long baseFare) {
            this.name = name;
            this.baseFare = baseFare;
        }
    }

    private final List<Area> surabayaAreas = new ArrayList<>();
    private final Random random = new Random();

    // Komponen UI
    private TextView tvHeader;
    private TextView tvStats;
    private TextView tvTripStatus;
    private Button btnPickPassenger;
    private Button btnDeliverPassenger;
    private Button btnGoHome;
    private Button btnEat;
    private Button btnDrink;
    private Button btnDateLove;
    private Button btnSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        initAreas();
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        loadState();

        toneGen = new ToneGenerator(AudioManager.STREAM_MUSIC, 80);
        initTTS();

        buildUI();
        refreshUI();
        speak("Selamat datang di OS Ojek Surabaya, " + driverName);
    }

    private void initAreas() {
        surabayaAreas.add(new Area("Wonokromo", 12000));
        surabayaAreas.add(new Area("Tunjungan", 16000));
        surabayaAreas.add(new Area("Gubeng", 15000));
        surabayaAreas.add(new Area("Tanjung Perak", 24000));
        surabayaAreas.add(new Area("Rungkut", 22000));
        surabayaAreas.add(new Area("Sukolilo", 20000));
        surabayaAreas.add(new Area("Wiyung", 23000));
        surabayaAreas.add(new Area("Kenjeran", 25000));
        surabayaAreas.add(new Area("Dukuh Pakis", 19000));
        surabayaAreas.add(new Area("Gayungan", 18000));
    }

    private void loadState() {
        driverName = prefs.getString(KEY_NAME, "Cak Slamet");
        homeAddress = prefs.getString(KEY_HOME, "Jl. Karah Agung No. 12, Surabaya");
        savingsBalance = prefs.getLong(KEY_BALANCE, 50000L);
        ttsVolumePercent = prefs.getInt(KEY_TTS_VOL, 80);

        stamina = prefs.getInt(KEY_STAMINA, 90);
        hunger = prefs.getInt(KEY_HUNGER, 85);
        thirst = prefs.getInt(KEY_THIRST, 85);
        love = prefs.getInt(KEY_LOVE, 75);
    }

    private void saveState() {
        prefs.edit()
                .putString(KEY_NAME, driverName)
                .putString(KEY_HOME, homeAddress)
                .putLong(KEY_BALANCE, savingsBalance)
                .putInt(KEY_TTS_VOL, ttsVolumePercent)
                .putInt(KEY_STAMINA, clamp(stamina))
                .putInt(KEY_HUNGER, clamp(hunger))
                .putInt(KEY_THIRST, clamp(thirst))
                .putInt(KEY_LOVE, clamp(love))
                .apply();
    }

    private int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }

    private void initTTS() {
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int res = tts.setLanguage(new Locale("id", "ID"));
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(Locale.getDefault());
                }
                ttsReady = true;
            }
        });
    }

    private void speak(String text) {
        if (!ttsReady || tts == null) return;
        float vol = ttsVolumePercent / 100f;
        Bundle params = new Bundle();
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, vol);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, "os_ojek_utt");
    }

    private void playTone(int toneType) {
        if (toneGen != null) {
            toneGen.startTone(toneType, 180);
        }
    }

    private void buildUI() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#101820"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        root.setPadding(pad, pad, pad, pad);

        tvHeader = new TextView(this);
        tvHeader.setTextColor(Color.parseColor("#FEE715"));
        tvHeader.setTextSize(22);
        tvHeader.setTypeface(Typeface.DEFAULT_BOLD);
        tvHeader.setGravity(Gravity.CENTER);
        tvHeader.setPadding(0, 0, 0, dp(12));
        root.addView(tvHeader);

        tvStats = createCardTextView("#1B2836", "#E8F1F5");
        root.addView(tvStats);

        tvTripStatus = createCardTextView("#16324F", "#A8E6CF");
        root.addView(tvTripStatus);

        btnPickPassenger = createActionButton("Ambil Penumpang Surabaya", "#2E7D32");
        btnPickPassenger.setOnClickListener(v -> pickPassenger());
        root.addView(btnPickPassenger);

        btnDeliverPassenger = createActionButton("Antar Sampai Tujuan", "#1565C0");
        btnDeliverPassenger.setOnClickListener(v -> deliverPassenger());
        root.addView(btnDeliverPassenger);

        btnGoHome = createActionButton("Pulang ke Rumah (Istirahat)", "#6A1B9A");
        btnGoHome.setOnClickListener(v -> goHome());
        root.addView(btnGoHome);

        LinearLayout careRow = new LinearLayout(this);
        careRow.setOrientation(LinearLayout.HORIZONTAL);
        careRow.setPadding(0, dp(8), 0, dp(4));

        btnEat = createMiniButton("Makan (-Rp15rb)", "#EF6C00");
        btnEat.setOnClickListener(v -> eatFood());
        careRow.addView(btnEat);

        btnDrink = createMiniButton("Minum (-Rp5rb)", "#00838F");
        btnDrink.setOnClickListener(v -> drinkWater());
        careRow.addView(btnDrink);

        btnDateLove = createMiniButton("Quality Time (-Rp25rb)", "#AD1457");
        btnDateLove.setOnClickListener(v -> boostLove());
        careRow.addView(btnDateLove);

        root.addView(careRow);

        btnSettings = createActionButton("Pengaturan (TTS, Nama, Rumah)", "#37474F");
        btnSettings.setOnClickListener(v -> openSettingsDialog());
        root.addView(btnSettings);

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private TextView createCardTextView(String bgHex, String textHex) {
        TextView tv = new TextView(this);
        tv.setBackgroundColor(Color.parseColor(bgHex));
        tv.setTextColor(Color.parseColor(textHex));
        tv.setTextSize(15);
        int p = dp(14);
        tv.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(0, 0, 0, dp(12));
        tv.setLayoutParams(lp);
        return tv;
    }

    private Button createActionButton(String text, String colorHex) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.parseColor(colorHex));
        b.setAllCaps(false);
        b.setTextSize(16);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
        );
        lp.setMargins(0, dp(6), 0, dp(6));
        b.setLayoutParams(lp);
        return b;
    }

    private Button createMiniButton(String text, String colorHex) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.parseColor(colorHex));
        b.setAllCaps(false);
        b.setTextSize(12);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, dp(52), 1f
        );
        lp.setMargins(dp(3), 0, dp(3), 0);
        b.setLayoutParams(lp);
        return b;
    }

    private void pickPassenger() {
        if (activeTrip != null) {
            playTone(ToneGenerator.TONE_PROP_NACK);
            String msg = "Kamu masih mengangkut penumpang ke " + activeTrip.dropoffArea + ". Selesaikan dulu!";
            toast(msg);
            speak(msg);
            return;
        }

        if (stamina < 15 || hunger < 15 || thirst < 15) {
            playTone(ToneGenerator.TONE_PROP_NACK);
            String msg = "Kondisi fisik terlalu lemah untuk menarik penumpang. Makan, minum, atau pulang ke rumah.";
            toast(msg);
            speak(msg);
            return;
        }

        Area pickup = surabayaAreas.get(random.nextInt(surabayaAreas.size()));
        Area dropoff;
        do {
            dropoff = surabayaAreas.get(random.nextInt(surabayaAreas.size()));
        } while (dropoff.name.equals(pickup.name));

        long variance = (random.nextInt(7) - 2) * 2000L; // variasi harga
        long fare = Math.max(10000L, ((pickup.baseFare + dropoff.baseFare) / 2L) + variance);
        int cost = 10 + random.nextInt(11);

        activeTrip = new Trip(pickup.name, dropoff.name, fare, cost);
        playTone(ToneGenerator.TONE_PROP_ACK);
        refreshUI();

        String msg = "Penumpang diambil di " + pickup.name + ", tujuan " + dropoff.name + ", tarif " + formatRupiah(fare);
        toast(msg);
        speak(msg);
    }

    private void deliverPassenger() {
        if (activeTrip == null) {
            playTone(ToneGenerator.TONE_PROP_NACK);
            toast("Belum ada penumpang yang diangkut.");
            speak("Belum ada penumpang yang diangkut.");
            return;
        }

        long earned = activeTrip.fare;
        savingsBalance += earned;

        stamina = clamp(stamina - activeTrip.distanceCost);
        hunger = clamp(hunger - (activeTrip.distanceCost / 2 + 4));
        thirst = clamp(thirst - (activeTrip.distanceCost / 2 + 6));
        love = clamp(love - 3);

        String dest = activeTrip.dropoffArea;
        activeTrip = null;

        saveState();
        playTone(ToneGenerator.TONE_PROP_BEEP2);
        refreshUI();

        String msg = "Sampai di " + dest + ". Pembayaran " + formatRupiah(earned) + " masuk ke tabungan.";
        toast(msg);
        speak(msg);
    }

    private void goHome() {
        if (activeTrip != null) {
            playTone(ToneGenerator.TONE_PROP_NACK);
            toast("Antar penumpang sampai tujuan dulu sebelum pulang!");
            speak("Antar penumpang sampai tujuan dulu sebelum pulang.");
            return;
        }

        stamina = clamp(stamina + 45);
        love = clamp(love + 12);
        saveState();
        playTone(ToneGenerator.TONE_PROP_ACK);
        refreshUI();

        String msg = "Pulang ke rumah di " + homeAddress + ". Stamina dan cinta bertambah.";
        toast(msg);
        speak(msg);
    }

    private void eatFood() {
        long cost = 15000L;
        if (savingsBalance < cost) {
            toast("Saldo tabungan tidak cukup untuk makan.");
            return;
        }
        savingsBalance -= cost;
        hunger = clamp(hunger + 40);
        stamina = clamp(stamina + 10);
        saveState();
        playTone(ToneGenerator.TONE_PROP_BEEP);
        refreshUI();
        speak("Sudah makan, perut kenyang.");
    }

    private void drinkWater() {
        long cost = 5000L;
        if (savingsBalance < cost) {
            toast("Saldo tabungan tidak cukup untuk minum.");
            return;
        }
        savingsBalance -= cost;
        thirst = clamp(thirst + 45);
        saveState();
        playTone(ToneGenerator.TONE_PROP_BEEP);
        refreshUI();
        speak("Sudah minum, tenggorokan segar.");
    }

    private void boostLove() {
        long cost = 25000L;
        if (savingsBalance < cost) {
            toast("Saldo tabungan tidak cukup.");
            return;
        }
        savingsBalance -= cost;
        love = clamp(love + 35);
        saveState();
        playTone(ToneGenerator.TONE_PROP_BEEP);
        refreshUI();
        speak("Waktu luang bersama keluarga membuat hati lebih hangat.");
    }

    private void openSettingsDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        container.setPadding(p, p, p, p);

        TextView lblName = new TextView(this);
        lblName.setText("Nama Karakter Tukang Ojek:");
        container.addView(lblName);

        final EditText etName = new EditText(this);
        etName.setText(driverName);
        etName.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        container.addView(etName);

        TextView lblHome = new TextView(this);
        lblHome.setText("Alamat Rumah:");
        lblHome.setPadding(0, dp(10), 0, 0);
        container.addView(lblHome);

        final EditText etHome = new EditText(this);
        etHome.setText(homeAddress);
        etHome.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        container.addView(etHome);

        final TextView lblVol = new TextView(this);
        lblVol.setText("Volume Suara TTS: " + ttsVolumePercent + "%");
        lblVol.setPadding(0, dp(12), 0, dp(4));
        container.addView(lblVol);

        final SeekBar seekVol = new SeekBar(this);
        seekVol.setMax(100);
        seekVol.setProgress(ttsVolumePercent);
        seekVol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                ttsVolumePercent = progress;
                lblVol.setText("Volume Suara TTS: " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                speak("Tes suara TTS " + ttsVolumePercent + " persen");
            }
        });
        container.addView(seekVol);

        new AlertDialog.Builder(this)
                .setTitle("Pengaturan OS_Ojek Surabaya")
                .setView(container)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String newName = etName.getText().toString().trim();
                    String newHome = etHome.getText().toString().trim();
                    if (!newName.isEmpty()) driverName = newName;
                    if (!newHome.isEmpty()) homeAddress = newHome;
                    saveState();
                    refreshUI();
                    speak("Pengaturan disimpan.");
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void refreshUI() {
        tvHeader.setText("OS_Ojek Surabaya");

        String stats = "Driver: " + driverName + "\n"
                + "Rumah: " + homeAddress + "\n"
                + "Tabungan: " + formatRupiah(savingsBalance) + "\n"
                + "Volume TTS: " + ttsVolumePercent + "%\n"
                + "Stamina: " + clamp(stamina) + "% | Lapar: " + clamp(hunger) + "%\n"
                + "Haus: " + clamp(thirst) + "% | Cinta: " + clamp(love) + "%";
        tvStats.setText(stats);

        if (activeTrip == null) {
            tvTripStatus.setText("Status: Menunggu penumpang di wilayah Surabaya.");
            btnPickPassenger.setEnabled(true);
            btnDeliverPassenger.setEnabled(false);
        } else {
            tvTripStatus.setText("Status: Mengangkut penumpang\n"
                    + "Jemput: " + activeTrip.pickupArea + "\n"
                    + "Tujuan: " + activeTrip.dropoffArea + "\n"
                    + "Tarif: " + formatRupiah(activeTrip.fare));
            btnPickPassenger.setEnabled(false);
            btnDeliverPassenger.setEnabled(true);
        }
    }

    private String formatRupiah(long amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return nf.format(amount);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (toneGen != null) {
            toneGen.release();
        }
        super.onDestroy();
    }
}