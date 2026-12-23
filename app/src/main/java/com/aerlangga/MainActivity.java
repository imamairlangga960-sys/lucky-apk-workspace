package com.aerlangga;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private static final String PREFS_NAME = "becak_prefs";
    private static final String KEY_DRIVER_NAME = "driver_name";
    private static final String KEY_MONEY = "money";

    private static final List<String> LOCATIONS = Arrays.asList(
            "Wonokromo",
            "Joyoboyo",
            "Tunjungan Plaza",
            "Delta Plaza",
            "Tanjung Perak",
            "Terminal Bratang",
            "Pasar Kapasan",
            "Pasar Turi",
            "Terminal Bungurasih",
            "Kebun Binatang",
            "City Mall",
            "Royal Plaza",
            "Stasiun Gubeng"
    );

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    // State game
    private String driverName = "Cak Mad";
    private long money = 0L;
    private String currentLocation = "Wonokromo";

    // Penumpang aktif
    private boolean hasPassenger = false;
    private String passengerName = "";
    private String destination = "";
    private long currentFare = 0L;

    // Status rumah tukang becak
    private int energy = 100;      // Tidur
    private int hunger = 80;       // Makan & Memasak
    private int cleanliness = 80;  // Mandi
    private int rawIngredients = 2;// Bahan masak
    private int cookedMeals = 1;   // Makanan siap santap

    // UI references (dibuat murni via Java)
    private TextView tvHeader;
    private TextView tvStats;
    private TextView tvPassengerStatus;
    private TextView tvNarration;
    private Button btnPickup;
    private Button btnDropoff;
    private LinearLayout locationContainer;
    private LinearLayout homePanel;
    private boolean isHomeOpen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadPrefs();
        tts = new TextToSpeech(this, this);

        setContentView(buildUI());
        refreshUI();

        speak("Selamat datang di Audio Game Becak Surabaya. " + driverName + " siap mengayuh di " + currentLocation + ".");
    }

    private void loadPrefs() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        driverName = prefs.getString(KEY_DRIVER_NAME, "Cak Mad");
        money = prefs.getLong(KEY_MONEY, 0L);
    }

    private void savePrefs() {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putString(KEY_DRIVER_NAME, driverName)
                .putLong(KEY_MONEY, money)
                .apply();
    }

    private View buildUI() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#12151C"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 48, 36, 64);
        scroll.addView(root);

        tvHeader = new TextView(this);
        tvHeader.setTextSize(22f);
        tvHeader.setTypeface(Typeface.DEFAULT_BOLD);
        tvHeader.setTextColor(Color.parseColor("#FFD166"));
        root.addView(tvHeader);

        tvStats = new TextView(this);
        tvStats.setTextSize(15f);
        tvStats.setTextColor(Color.parseColor("#E0E6ED"));
        tvStats.setPadding(0, 12, 0, 16);
        root.addView(tvStats);

        tvPassengerStatus = new TextView(this);
        tvPassengerStatus.setTextSize(15f);
        tvPassengerStatus.setTextColor(Color.parseColor("#06D6A0"));
        tvPassengerStatus.setBackgroundColor(Color.parseColor("#1D2330"));
        tvPassengerStatus.setPadding(24, 20, 24, 20);
        root.addView(tvPassengerStatus);

        tvNarration = new TextView(this);
        tvNarration.setTextSize(15f);
        tvNarration.setTextColor(Color.parseColor("#F8F9FA"));
        tvNarration.setBackgroundColor(Color.parseColor("#252C3D"));
        tvNarration.setPadding(24, 20, 24, 20);
        LinearLayout.LayoutParams narParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        narParams.topMargin = 16;
        tvNarration.setLayoutParams(narParams);
        root.addView(tvNarration);

        // Baris tombol aksi utama
        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = 24;
        actionRow.setLayoutParams(rowParams);

        btnPickup = makeButton("Angkut Penumpang", "#118AB2");
        LinearLayout.LayoutParams bParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        bParams.rightMargin = 10;
        btnPickup.setLayoutParams(bParams);
        btnPickup.setOnClickListener(v -> pickupPassenger());

        btnDropoff = makeButton("Turunkan & Tagih", "#06D6A0");
        LinearLayout.LayoutParams b2Params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        b2Params.leftMargin = 10;
        btnDropoff.setLayoutParams(b2Params);
        btnDropoff.setOnClickListener(v -> dropoffPassenger());

        actionRow.addView(btnPickup);
        actionRow.addView(btnDropoff);
        root.addView(actionRow);

        // Tombol Nama Karakter & Rumah
        LinearLayout utilRow = new LinearLayout(this);
        utilRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams uParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        uParams.topMargin = 14;
        utilRow.setLayoutParams(uParams);

        Button btnRename = makeButton("Ganti Nama Tukang Becak", "#8D99AE");
        LinearLayout.LayoutParams rParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        rParams.rightMargin = 10;
        btnRename.setLayoutParams(rParams);
        btnRename.setOnClickListener(v -> showRenameDialog());

        Button btnHome = makeButton("Rumah Tukang Becak", "#EF476F");
        LinearLayout.LayoutParams hParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        hParams.leftMargin = 10;
        btnHome.setLayoutParams(hParams);
        btnHome.setOnClickListener(v -> toggleHomePanel());

        utilRow.addView(btnRename);
        utilRow.addView(btnHome);
        root.addView(utilRow);

        // Panel Rumah (Tidur, Makan, Mandi, Memasak)
        homePanel = buildHomePanel();
        homePanel.setVisibility(View.GONE);
        root.addView(homePanel);

        // Daftar Tujuan Surabaya
        TextView tvDestTitle = new TextView(this);
        tvDestTitle.setText("Kayuh Becak ke Wilayah Surabaya:");
        tvDestTitle.setTextSize(17f);
        tvDestTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvDestTitle.setTextColor(Color.parseColor("#FFD166"));
        tvDestTitle.setPadding(0, 32, 0, 14);
        root.addView(tvDestTitle);

        locationContainer = new LinearLayout(this);
        locationContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(locationContainer);

        for (String loc : LOCATIONS) {
            Button btnLoc = makeButton("Kayuh ke " + loc, "#2B354B");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 12;
            btnLoc.setLayoutParams(lp);
            btnLoc.setOnClickListener(v -> travelTo(loc));
            locationContainer.addView(btnLoc);
        }

        return scroll;
    }

    private LinearLayout buildHomePanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.parseColor("#1F2636"));
        panel.setPadding(24, 24, 24, 24);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.topMargin = 18;
        panel.setLayoutParams(p);

        TextView title = new TextView(this);
        title.setText("RUMAH " + driverName.toUpperCase(Locale.ROOT));
        title.setTextColor(Color.parseColor("#FFD166"));
        title.setTextSize(16f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        panel.addView(title);

        LinearLayout grid1 = new LinearLayout(this);
        grid1.setOrientation(LinearLayout.HORIZONTAL);
        grid1.setPadding(0, 14, 0, 10);

        Button btnSleep = makeButton("Tidur", "#3A86FF");
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = 8;
        btnSleep.setLayoutParams(lp1);
        btnSleep.setOnClickListener(v -> doSleep());

        Button btnEat = makeButton("Makan", "#06D6A0");
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp2.leftMargin = 8;
        btnEat.setLayoutParams(lp2);
        btnEat.setOnClickListener(v -> doEat());

        grid1.addView(btnSleep);
        grid1.addView(btnEat);
        panel.addView(grid1);

        LinearLayout grid2 = new LinearLayout(this);
        grid2.setOrientation(LinearLayout.HORIZONTAL);

        Button btnBath = makeButton("Mandi", "#4CC9F0");
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp3.rightMargin = 8;
        btnBath.setLayoutParams(lp3);
        btnBath.setOnClickListener(v -> doBath());

        Button btnCook = makeButton("Memasak", "#F77F00");
        LinearLayout.LayoutParams lp4 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp4.leftMargin = 8;
        btnCook.setLayoutParams(lp4);
        btnCook.setOnClickListener(v -> doCook());

        grid2.addView(btnBath);
        grid2.addView(btnCook);
        panel.addView(grid2);

        Button btnBuyGroceries = makeButton("Beli Bahan Masak (Rp15.000)", "#6C757D");
        LinearLayout.LayoutParams lp5 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp5.topMargin = 12;
        btnBuyGroceries.setLayoutParams(lp5);
        btnBuyGroceries.setOnClickListener(v -> buyGroceries());
        panel.addView(btnBuyGroceries);

        return panel;
    }

    private Button makeButton(String text, String hexColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(14f);
        btn.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(18f);
        btn.setBackground(bg);
        btn.setPadding(20, 24, 20, 24);
        return btn;
    }

    private void pickupPassenger() {
        if (hasPassenger) {
            String msg = driverName + " tidak bisa angkut penumpang lagi karena sedang mengangkut "
                    + passengerName + " ke " + destination + ". Turunkan dulu penumpang yang ada.";
            setNarration(msg);
            speak(msg);
            return;
        }
        if (energy < 15) {
            String msg = driverName + " terlalu lelah. Pulang ke rumah untuk tidur dulu.";
            setNarration(msg);
            speak(msg);
            return;
        }

        List<String> candidates = new ArrayList<>(LOCATIONS);
        candidates.remove(currentLocation);
        destination = candidates.get(random.nextInt(candidates.size()));

        String[] names = {"Bu Siti", "Pak Joko", "Mbak Rina", "Mas Arif", "Cak Slamet", "Bu Yanti"};
        passengerName = names[random.nextInt(names.length)];

        // Tarif bervariasi Rp10.000 - Rp100.000 (kelipatan Rp5.000)
        int steps = random.nextInt(19); // 0..18
        currentFare = 10_000L + (steps * 5_000L);
        hasPassenger = true;

        String msg = passengerName + " naik becak di " + currentLocation
                + " dengan tujuan " + destination + ". Tarif " + formatRupiah(currentFare)
                + ". Silakan kayuh menuju " + destination + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void dropoffPassenger() {
        if (!hasPassenger) {
            String msg = "Belum ada penumpang di becak. Tekan Angkut Penumpang terlebih dahulu.";
            setNarration(msg);
            speak(msg);
            return;
        }

        if (!currentLocation.equals(destination)) {
            String msg = "Belum sampai tujuan. Penumpang ingin turun di " + destination
                    + ", sedangkan sekarang di " + currentLocation + ".";
            setNarration(msg);
            speak(msg);
            return;
        }

        money += currentFare;
        savePrefs();

        String paidName = passengerName;
        long paidFare = currentFare;

        hasPassenger = false;
        passengerName = "";
        destination = "";
        currentFare = 0L;

        String msg = paidName + " sudah turun di " + currentLocation
                + " dan membayar " + formatRupiah(paidFare)
                + ". Total uang " + driverName + " sekarang " + formatRupiah(money)
                + ". Becak siap mengangkut penumpang baru.";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void travelTo(String target) {
        if (target.equals(currentLocation)) {
            String msg = driverName + " sudah berada di " + target + ".";
            setNarration(msg);
            speak(msg);
            return;
        }

        currentLocation = target;
        energy = Math.max(0, energy - 12);
        hunger = Math.max(0, hunger - 8);
        cleanliness = Math.max(0, cleanliness - 10);

        String msg;
        if (hasPassenger) {
            if (currentLocation.equals(destination)) {
                msg = "Kring! Sampai di " + currentLocation + ". Silakan tekan Turunkan dan Tagih untuk menerima "
                        + formatRupiah(currentFare) + " dari " + passengerName + ".";
            } else {
                msg = driverName + " mengayuh melewati " + currentLocation
                        + ". Terus arahkan ke " + destination + ".";
            }
        } else {
            msg = driverName + " mengayuh becak ke " + currentLocation + ". Cari penumpang di sekitar sini.";
        }

        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void toggleHomePanel() {
        isHomeOpen = !isHomeOpen;
        homePanel.setVisibility(isHomeOpen ? View.VISIBLE : View.GONE);
        String msg = isHomeOpen
                ? driverName + " masuk ke rumah. Pilih tidur, makan, mandi, atau memasak."
                : driverName + " keluar dari rumah menuju becak.";
        setNarration(msg);
        speak(msg);
    }

    private void doSleep() {
        energy = 100;
        hunger = Math.max(0, hunger - 15);
        String msg = driverName + " tidur nyenyak di rumah. Energi penuh kembali.";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void doEat() {
        if (cookedMeals <= 0) {
            String msg = "Tidak ada makanan siap santap. Silakan memasak dulu di rumah.";
            setNarration(msg);
            speak(msg);
            return;
        }
        cookedMeals--;
        hunger = Math.min(100, hunger + 35);
        energy = Math.min(100, energy + 10);
        String msg = driverName + " makan di rumah. Perut kenyang dan tenaga bertambah.";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void doBath() {
        cleanliness = 100;
        energy = Math.min(100, energy + 8);
        String msg = driverName + " mandi air segar di rumah. Badan terasa bersih dan segar.";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void doCook() {
        if (rawIngredients <= 0) {
            String msg = "Bahan masak habis. Beli bahan masak dulu seharga 15 ribu rupiah.";
            setNarration(msg);
            speak(msg);
            return;
        }
        rawIngredients--;
        cookedMeals++;
        String msg = driverName + " memasak di dapur rumah. Satu porsi makanan siap disantap.";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void buyGroceries() {
        long cost = 15_000L;
        if (money < cost) {
            String msg = "Uang belum cukup untuk membeli bahan masak.";
            setNarration(msg);
            speak(msg);
            return;
        }
        money -= cost;
        rawIngredients += 2;
        savePrefs();
        String msg = driverName + " membeli 2 bahan masak seharga 15 ribu rupiah.";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void showRenameDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nama Karakter Tukang Becak");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setText(driverName);
        builder.setView(input);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String val = input.getText().toString().trim();
            if (!val.isEmpty()) {
                driverName = val;
                savePrefs();
                refreshUI();
                String msg = "Nama tukang becak diubah menjadi " + driverName + ".";
                setNarration(msg);
                speak(msg);
            } else {
                Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    private void refreshUI() {
        tvHeader.setText("Becak Surabaya — " + driverName);
        tvStats.setText("Lokasi: " + currentLocation
                + "  |  Uang: " + formatRupiah(money)
                + "\nEnergi: " + energy + "%  |  Kenyang: " + hunger + "%  |  Bersih: " + cleanliness + "%"
                + "\nBahan Masak: " + rawIngredients + "  |  Masakan Siap: " + cookedMeals);

        if (hasPassenger) {
            tvPassengerStatus.setText("PENUMPANG AKTIF: " + passengerName
                    + " -> " + destination + " (" + formatRupiah(currentFare) + ")");
            tvPassengerStatus.setTextColor(Color.parseColor("#FFD166"));
            btnPickup.setEnabled(false);
            btnPickup.setAlpha(0.5f);
            btnDropoff.setEnabled(true);
            btnDropoff.setAlpha(1f);
        } else {
            tvPassengerStatus.setText("STATUS BECAK: Kosong (Siap angkut penumpang)");
            tvPassengerStatus.setTextColor(Color.parseColor("#06D6A0"));
            btnPickup.setEnabled(true);
            btnPickup.setAlpha(1f);
            btnDropoff.setEnabled(false);
            btnDropoff.setAlpha(0.5f);
        }
    }

    private void setNarration(String text) {
        tvNarration.setText("Narator: " + text);
    }

    private void speak(String text) {
        if (!ttsReady || tts == null) return;
        handler.post(() -> tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "becak_utt_" + System.currentTimeMillis()));
    }

    private String formatRupiah(long amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int res = tts.setLanguage(new Locale("id", "ID"));
            ttsReady = (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED);
        }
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
