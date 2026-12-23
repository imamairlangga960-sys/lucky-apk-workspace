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

    // Item sembako (key -> harga)
    private static final Map<String, Long> GROCERY_PRICES = new LinkedHashMap<>();
    static {
        GROCERY_PRICES.put("Garam", 5_000L);
        GROCERY_PRICES.put("Gula Pasir", 10_000L);
        GROCERY_PRICES.put("Minyak Goreng 1L", 12_000L);
        GROCERY_PRICES.put("Beras 1kg", 15_000L);
        GROCERY_PRICES.put("Cabai", 10_000L);
        GROCERY_PRICES.put("Bawang Putih & Merah", 10_000L);
        GROCERY_PRICES.put("Daging Ayam 1 Ekor", 20_000L);
        GROCERY_PRICES.put("Telur Ayam", 2_000L);
        GROCERY_PRICES.put("Sayur Mayur", 10_000L);
        GROCERY_PRICES.put("Bubuk Kopi Hitam", 5_000L);
    }

    private static final List<String> DISH_NAMES = Arrays.asList(
            "Nasi Goreng Telur",
            "Nasi Ayam Pedas",
            "Nasi Sambal Telur",
            "Sayur Asem",
            "Sayur Sop",
            "Soto Ayam"
    );

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    // State game
    private String driverName = "Cak Mad";
    private long money = 50_000L; // Modal awal agar bisa langsung coba belanja/memasak
    private String currentLocation = "Wonokromo";

    // Penumpang aktif
    private boolean hasPassenger = false;
    private String passengerName = "";
    private String destination = "";
    private long currentFare = 0L;

    // Status rumah tukang becak
    private int energy = 100;
    private int hunger = 80;
    private int cleanliness = 80;

    // Stok bahan di dapur
    private final Map<String, Integer> pantry = new LinkedHashMap<>();
    // Stok masakan siap santap
    private final Map<String, Integer> cookedDishes = new LinkedHashMap<>();
    private int readyCoffee = 0;

    // UI references
    private TextView tvHeader;
    private TextView tvStats;
    private TextView tvPantrySummary;
    private TextView tvPassengerStatus;
    private TextView tvNarration;
    private Button btnPickup;
    private Button btnDropoff;
    private LinearLayout homePanel;
    private LinearLayout groceryPanel;
    private boolean isHomeOpen = false;
    private boolean isGroceryOpen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        initInventory();
        loadPrefs();
        tts = new TextToSpeech(this, this);

        setContentView(buildUI());
        refreshUI();

        speak("Selamat datang di Audio Game Becak Surabaya. " + driverName + " siap mengayuh di " + currentLocation + ".");
    }

    private void initInventory() {
        for (String item : GROCERY_PRICES.keySet()) {
            pantry.put(item, 0);
        }
        // Bekal awal minimal
        pantry.put("Beras 1kg", 1);
        pantry.put("Telur Ayam", 2);
        pantry.put("Minyak Goreng 1L", 1);
        pantry.put("Garam", 1);
        pantry.put("Bawang Putih & Merah", 1);

        for (String dish : DISH_NAMES) {
            cookedDishes.put(dish, 0);
        }
    }

    private void loadPrefs() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        driverName = prefs.getString(KEY_DRIVER_NAME, "Cak Mad");
        money = prefs.getLong(KEY_MONEY, 50_000L);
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
        root.setPadding(32, 44, 32, 64);
        scroll.addView(root);

        tvHeader = new TextView(this);
        tvHeader.setTextSize(22f);
        tvHeader.setTypeface(Typeface.DEFAULT_BOLD);
        tvHeader.setTextColor(Color.parseColor("#FFD166"));
        root.addView(tvHeader);

        tvStats = new TextView(this);
        tvStats.setTextSize(14f);
        tvStats.setTextColor(Color.parseColor("#E0E6ED"));
        tvStats.setPadding(0, 10, 0, 10);
        root.addView(tvStats);

        tvPantrySummary = new TextView(this);
        tvPantrySummary.setTextSize(13f);
        tvPantrySummary.setTextColor(Color.parseColor("#A8DADC"));
        tvPantrySummary.setBackgroundColor(Color.parseColor("#181E2A"));
        tvPantrySummary.setPadding(20, 16, 20, 16);
        root.addView(tvPantrySummary);

        tvPassengerStatus = new TextView(this);
        tvPassengerStatus.setTextSize(15f);
        tvPassengerStatus.setTextColor(Color.parseColor("#06D6A0"));
        tvPassengerStatus.setBackgroundColor(Color.parseColor("#1D2330"));
        tvPassengerStatus.setPadding(20, 18, 20, 18);
        LinearLayout.LayoutParams psParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        psParams.topMargin = 12;
        tvPassengerStatus.setLayoutParams(psParams);
        root.addView(tvPassengerStatus);

        tvNarration = new TextView(this);
        tvNarration.setTextSize(15f);
        tvNarration.setTextColor(Color.parseColor("#F8F9FA"));
        tvNarration.setBackgroundColor(Color.parseColor("#252C3D"));
        tvNarration.setPadding(20, 18, 20, 18);
        LinearLayout.LayoutParams narParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        narParams.topMargin = 12;
        tvNarration.setLayoutParams(narParams);
        root.addView(tvNarration);

        // Baris tombol angkut & turun
        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = 20;
        actionRow.setLayoutParams(rowParams);

        btnPickup = makeButton("Angkut Penumpang", "#118AB2");
        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        b1.rightMargin = 8;
        btnPickup.setLayoutParams(b1);
        btnPickup.setOnClickListener(v -> pickupPassenger());

        btnDropoff = makeButton("Turunkan & Tagih", "#06D6A0");
        LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        b2.leftMargin = 8;
        btnDropoff.setLayoutParams(b2);
        btnDropoff.setOnClickListener(v -> dropoffPassenger());

        actionRow.addView(btnPickup);
        actionRow.addView(btnDropoff);
        root.addView(actionRow);

        // Baris nama karakter, rumah, toko sembako
        LinearLayout utilRow = new LinearLayout(this);
        utilRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams uParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        uParams.topMargin = 12;
        utilRow.setLayoutParams(uParams);

        Button btnRename = makeButton("Nama", "#8D99AE");
        LinearLayout.LayoutParams rParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        rParams.rightMargin = 6;
        btnRename.setLayoutParams(rParams);
        btnRename.setOnClickListener(v -> showRenameDialog());

        Button btnHome = makeButton("Rumah", "#EF476F");
        LinearLayout.LayoutParams hParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        hParams.leftMargin = 6;
        hParams.rightMargin = 6;
        btnHome.setLayoutParams(hParams);
        btnHome.setOnClickListener(v -> toggleHomePanel());

        Button btnGrocery = makeButton("Toko Sembako", "#F77F00");
        LinearLayout.LayoutParams gParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        gParams.leftMargin = 6;
        btnGrocery.setLayoutParams(gParams);
        btnGrocery.setOnClickListener(v -> toggleGroceryPanel());

        utilRow.addView(btnRename);
        utilRow.addView(btnHome);
        utilRow.addView(btnGrocery);
        root.addView(utilRow);

        // Panel Rumah
        homePanel = buildHomePanel();
        homePanel.setVisibility(View.GONE);
        root.addView(homePanel);

        // Panel Toko Sembako
        groceryPanel = buildGroceryPanel();
        groceryPanel.setVisibility(View.GONE);
        root.addView(groceryPanel);

        // Daftar Tujuan Surabaya
        TextView tvDestTitle = new TextView(this);
        tvDestTitle.setText("Kayuh Becak ke Wilayah Surabaya:");
        tvDestTitle.setTextSize(17f);
        tvDestTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvDestTitle.setTextColor(Color.parseColor("#FFD166"));
        tvDestTitle.setPadding(0, 28, 0, 12);
        root.addView(tvDestTitle);

        for (String loc : LOCATIONS) {
            Button btnLoc = makeButton("Kayuh ke " + loc, "#2B354B");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 10;
            btnLoc.setLayoutParams(lp);
            btnLoc.setOnClickListener(v -> travelTo(loc));
            root.addView(btnLoc);
        }

        return scroll;
    }

    private LinearLayout buildHomePanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.parseColor("#1F2636"));
        panel.setPadding(20, 20, 20, 20);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.topMargin = 14;
        panel.setLayoutParams(p);

        TextView title = new TextView(this);
        title.setText("RUMAH TUKANG BECAK");
        title.setTextColor(Color.parseColor("#FFD166"));
        title.setTextSize(16f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        panel.addView(title);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setPadding(0, 12, 0, 10);

        Button btnSleep = makeButton("Tidur", "#3A86FF");
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = 6;
        btnSleep.setLayoutParams(lp1);
        btnSleep.setOnClickListener(v -> doSleep());

        Button btnBath = makeButton("Mandi", "#4CC9F0");
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp2.leftMargin = 6;
        btnBath.setLayoutParams(lp2);
        btnBath.setOnClickListener(v -> doBath());

        row1.addView(btnSleep);
        row1.addView(btnBath);
        panel.addView(row1);

        Button btnEat = makeButton("Makan Masakan / Seduh Kopi", "#06D6A0");
        LinearLayout.LayoutParams lpEat = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpEat.bottomMargin = 14;
        btnEat.setLayoutParams(lpEat);
        btnEat.setOnClickListener(v -> showEatDialog());
        panel.addView(btnEat);

        TextView cookTitle = new TextView(this);
        cookTitle.setText("Dapur — Pilih Masakan:");
        cookTitle.setTextColor(Color.parseColor("#FFD166"));
        cookTitle.setTextSize(14f);
        cookTitle.setTypeface(Typeface.DEFAULT_BOLD);
        cookTitle.setPadding(0, 0, 0, 8);
        panel.addView(cookTitle);

        for (String dish : DISH_NAMES) {
            Button btnCook = makeButton("Masak: " + dish, "#8338EC");
            LinearLayout.LayoutParams lpDish = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpDish.bottomMargin = 8;
            btnCook.setLayoutParams(lpDish);
            btnCook.setOnClickListener(v -> cookDish(dish));
            panel.addView(btnCook);
        }

        return panel;
    }

    private LinearLayout buildGroceryPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.parseColor("#2A2118"));
        panel.setPadding(20, 20, 20, 20);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.topMargin = 14;
        panel.setLayoutParams(p);

        TextView title = new TextView(this);
        title.setText("TOKO SEMBAKO (Klik 1x = Ambil 1 Item & Potong Saldo)");
        title.setTextColor(Color.parseColor("#FFD166"));
        title.setTextSize(15f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(0, 0, 0, 10);
        panel.addView(title);

        for (Map.Entry<String, Long> entry : GROCERY_PRICES.entrySet()) {
            String item = entry.getKey();
            long price = entry.getValue();
            Button btnItem = makeButton("Ambil " + item + " — " + formatRupiah(price), "#9B5DE5");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 8;
            btnItem.setLayoutParams(lp);
            btnItem.setOnClickListener(v -> takeGroceryItem(item, price));
            panel.addView(btnItem);
        }

        return panel;
    }

    private Button makeButton(String text, String hexColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(13f);
        btn.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(16f);
        btn.setBackground(bg);
        btn.setPadding(16, 20, 16, 20);
        return btn;
    }

    private void takeGroceryItem(String item, long price) {
        if (money < price) {
            String msg = "Saldo tidak cukup untuk mengambil " + item + " seharga " + formatRupiah(price) + ".";
            setNarration(msg);
            speak(msg);
            return;
        }

        money -= price;
        savePrefs();

        if ("Bubuk Kopi Hitam".equals(item)) {
            readyCoffee++;
        } else {
            int cur = pantry.containsKey(item) ? pantry.get(item) : 0;
            pantry.put(item, cur + 1);
        }

        String msg = driverName + " mengambil 1 " + item + ". Saldo terpotong " + formatRupiah(price)
                + ", sisa uang " + formatRupiah(money) + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private Map<String, Integer> getRecipe(String dish) {
        Map<String, Integer> req = new LinkedHashMap<>();
        switch (dish) {
            case "Nasi Goreng Telur":
                req.put("Beras 1kg", 1);
                req.put("Telur Ayam", 1);
                req.put("Minyak Goreng 1L", 1);
                req.put("Garam", 1);
                req.put("Bawang Putih & Merah", 1);
                break;
            case "Nasi Ayam Pedas":
                req.put("Beras 1kg", 1);
                req.put("Daging Ayam 1 Ekor", 1);
                req.put("Cabai", 1);
                req.put("Bawang Putih & Merah", 1);
                req.put("Minyak Goreng 1L", 1);
                break;
            case "Nasi Sambal Telur":
                req.put("Beras 1kg", 1);
                req.put("Telur Ayam", 1);
                req.put("Cabai", 1);
                req.put("Bawang Putih & Merah", 1);
                req.put("Garam", 1);
                break;
            case "Sayur Asem":
                req.put("Sayur Mayur", 1);
                req.put("Cabai", 1);
                req.put("Garam", 1);
                req.put("Gula Pasir", 1);
                break;
            case "Sayur Sop":
                req.put("Sayur Mayur", 1);
                req.put("Bawang Putih & Merah", 1);
                req.put("Garam", 1);
                req.put("Gula Pasir", 1);
                break;
            case "Soto Ayam":
                req.put("Daging Ayam 1 Ekor", 1);
                req.put("Bawang Putih & Merah", 1);
                req.put("Garam", 1);
                req.put("Minyak Goreng 1L", 1);
                break;
            default:
                break;
        }
        return req;
    }

    private void cookDish(String dish) {
        Map<String, Integer> req = getRecipe(dish);
        List<String> missing = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : req.entrySet()) {
            int have = pantry.containsKey(entry.getKey()) ? pantry.get(entry.getKey()) : 0;
            if (have < entry.getValue()) {
                missing.add(entry.getKey());
            }
        }

        if (!missing.isEmpty()) {
            String missingStr = String.join(", ", missing);
            String msg = driverName + " tidak bisa memasak " + dish + " karena bahan di dapur habis: "
                    + missingStr + ". Silakan pergi ke Toko Sembako.";
            setNarration(msg);
            speak(msg);
            return;
        }

        for (Map.Entry<String, Integer> entry : req.entrySet()) {
            int have = pantry.get(entry.getKey());
            pantry.put(entry.getKey(), have - entry.getValue());
        }

        int curDish = cookedDishes.containsKey(dish) ? cookedDishes.get(dish) : 0;
        cookedDishes.put(dish, curDish + 1);

        String msg = driverName + " selesai memasak " + dish + ". Siap disantap di rumah.";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void showEatDialog() {
        List<String> options = new ArrayList<>();
        for (String dish : DISH_NAMES) {
            int count = cookedDishes.get(dish);
            if (count > 0) {
                options.add(dish + " (" + count + ")");
            }
        }
        if (readyCoffee > 0) {
            options.add("Kopi Hitam (" + readyCoffee + ")");
        }

        if (options.isEmpty()) {
            String msg = "Belum ada masakan atau kopi siap santap. Masak dulu di dapur atau belanja di Toko Sembako.";
            setNarration(msg);
            speak(msg);
            return;
        }

        String[] arr = options.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle("Pilih Makanan / Minuman")
                .setItems(arr, (dialog, which) -> {
                    String chosen = arr[which];
                    if (chosen.startsWith("Kopi Hitam")) {
                        readyCoffee--;
                        energy = Math.min(100, energy + 25);
                        String msg = driverName + " menyeruput kopi hitam. Energi bertambah.";
                        setNarration(msg);
                        speak(msg);
                    } else {
                        String dishName = chosen.substring(0, chosen.lastIndexOf(" ("));
                        cookedDishes.put(dishName, cookedDishes.get(dishName) - 1);
                        hunger = Math.min(100, hunger + 40);
                        energy = Math.min(100, energy + 10);
                        String msg = driverName + " menyantap " + dishName + ". Perut kenyang dan tenaga pulih.";
                        setNarration(msg);
                        speak(msg);
                    }
                    refreshUI();
                })
                .show();
    }

    private void pickupPassenger() {
        if (hasPassenger) {
            String msg = driverName + " tidak bisa angkut penumpang lagi karena sedang mengangkut "
                    + passengerName + " ke " + destination + ".";
            setNarration(msg);
            speak(msg);
            return;
        }
        if (energy < 15) {
            String msg = driverName + " terlalu lelah. Pulang ke rumah untuk tidur atau minum kopi.";
            setNarration(msg);
            speak(msg);
            return;
        }

        List<String> candidates = new ArrayList<>(LOCATIONS);
        candidates.remove(currentLocation);
        destination = candidates.get(random.nextInt(candidates.size()));

        String[] names = {"Bu Siti", "Pak Joko", "Mbak Rina", "Mas Arif", "Cak Slamet", "Bu Yanti"};
        passengerName = names[random.nextInt(names.length)];

        int steps = random.nextInt(19);
        currentFare = 10_000L + (steps * 5_000L);
        hasPassenger = true;

        String msg = passengerName + " naik becak di " + currentLocation
                + " tujuan " + destination + ". Tarif " + formatRupiah(currentFare) + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void dropoffPassenger() {
        if (!hasPassenger) {
            String msg = "Belum ada penumpang di becak.";
            setNarration(msg);
            speak(msg);
            return;
        }
        if (!currentLocation.equals(destination)) {
            String msg = "Belum sampai tujuan. Penumpang menuju " + destination + ", sekarang di " + currentLocation + ".";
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

        String msg = paidName + " turun di " + currentLocation + " dan membayar " + formatRupiah(paidFare)
                + ". Saldo " + driverName + " sekarang " + formatRupiah(money) + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void travelTo(String target) {
        if (target.equals(currentLocation)) {
            String msg = driverName + " sudah di " + target + ".";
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
                msg = "Sampai di " + currentLocation + ". Tekan Turunkan dan Tagih untuk menerima "
                        + formatRupiah(currentFare) + ".";
            } else {
                msg = driverName + " mengayuh ke " + currentLocation + ". Tujuan masih ke " + destination + ".";
            }
        } else {
            msg = driverName + " mengayuh becak ke " + currentLocation + ".";
        }

        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void toggleHomePanel() {
        isHomeOpen = !isHomeOpen;
        homePanel.setVisibility(isHomeOpen ? View.VISIBLE : View.GONE);
        String msg = isHomeOpen ? driverName + " masuk ke rumah." : driverName + " keluar dari rumah.";
        setNarration(msg);
        speak(msg);
    }

    private void toggleGroceryPanel() {
        isGroceryOpen = !isGroceryOpen;
        groceryPanel.setVisibility(isGroceryOpen ? View.VISIBLE : View.GONE);
        String msg = isGroceryOpen ? driverName + " masuk ke Toko Sembako." : driverName + " keluar dari Toko Sembako.";
        setNarration(msg);
        speak(msg);
    }

    private void doSleep() {
        energy = 100;
        hunger = Math.max(0, hunger - 15);
        String msg = driverName + " tidur nyenyak di rumah. Energi penuh.";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void doBath() {
        cleanliness = 100;
        energy = Math.min(100, energy + 8);
        String msg = driverName + " mandi air segar. Badan bersih kembali.";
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
        tvStats.setText("Lokasi: " + currentLocation + "  |  Uang: " + formatRupiah(money)
                + "\nEnergi: " + energy + "%  |  Kenyang: " + hunger + "%  |  Bersih: " + cleanliness + "%");

        tvPantrySummary.setText("Dapur: Beras=" + pantry.get("Beras 1kg")
                + ", Ayam=" + pantry.get("Daging Ayam 1 Ekor")
                + ", Telur=" + pantry.get("Telur Ayam")
                + ", Minyak=" + pantry.get("Minyak Goreng 1L")
                + ", Cabai=" + pantry.get("Cabai")
                + ", Bawang=" + pantry.get("Bawang Putih & Merah")
                + ", Sayur=" + pantry.get("Sayur Mayur")
                + ", Garam=" + pantry.get("Garam")
                + ", Gula=" + pantry.get("Gula Pasir")
                + ", Kopi=" + readyCoffee);

        if (hasPassenger) {
            tvPassengerStatus.setText("PENUMPANG AKTIF: " + passengerName + " -> " + destination
                    + " (" + formatRupiah(currentFare) + ")");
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
