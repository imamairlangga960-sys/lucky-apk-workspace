package com.bengkel.servis01;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    // Komponen UI & TTS
    private TextToSpeech tts;
    private TextView tvStatus;
    private TextView tvInfo;
    private TextView tvHint;
    private GestureDetector gestureDetector;
    private SharedPreferences prefs;

    // Status TTS & Bengkel
    private boolean ttsReady = false;
    private float ttsSpeed = 1.0f;
    private float ttsVolume = 1.0f;
    private String workshopName = "Bengkel Maju Jaya";
    private long balance = 10000000L; // Modal awal 10 juta

    // State Navigasi Menu
    private static final int SCREEN_MAIN_MENU = 0;
    private static final int SCREEN_SERVICE = 1;
    private static final int SCREEN_SHOP_PARTS = 2;
    private static final int SCREEN_SHOP_PAINT = 3;
    private static final int SCREEN_SETTINGS = 4;
    private static final int SCREEN_INVENTORY = 5;

    private int currentScreen = SCREEN_MAIN_MENU;
    private int menuIndex = 0;

    // Data Game: Menu
    private final String[] mainMenuItems = {
            "Terima Pelanggan Servis",
            "Beli Suku Cadang (100 Item)",
            "Beli Cat Kendaraan (100 Warna)",
            "Cek Stok dan Modal",
            "Pengaturan Bengkel dan Suara",
            "Keluar Game"
    };

    private final String[] settingsMenuItems = {
            "Ubah Nama Bengkel",
            "Atur Kecepatan Suara TTS",
            "Atur Volume Suara TTS",
            "Kembali ke Menu Utama"
    };

    // Data Game: Inventaris (100 Suku Cadang & 100 Warna Cat)
    private List<Item> spareParts = new ArrayList<>();
    private List<Item> paintColors = new ArrayList<>();
    private int[] partStock = new int[100];
    private int[] paintStock = new int[100];

    // Data Game: Pelanggan Aktif
    private Customer currentCustomer = null;
    private Random random = new Random();

    // Format Rupiah
    private NumberFormat rupiahFormat;

    // Deteksi Geser 2 Jari
    private float twoFingerStartY = 0;
    private float twoFingerStartX = 0;
    private boolean isTwoFingerGesture = false;

    static class Item {
        String name;
        long price;
        String category; // "Motor", "Mobil", atau "Cat"

        Item(String name, long price, String category) {
            this.name = name;
            this.price = price;
            this.category = category;
        }
    }

    static class Customer {
        String vehicleType; // "Motor" atau "Mobil"
        String vehicleName;
        String damageName;
        String requiredType; // "Sparepart", "Cat", "Ban", "Mesin", "Body"
        int requiredItemIndex;
        long repairReward;

        Customer(String vehicleType, String vehicleName, String damageName,
                 String requiredType, int requiredItemIndex, long repairReward) {
            this.vehicleType = vehicleType;
            this.vehicleName = vehicleName;
            this.damageName = damageName;
            this.requiredType = requiredType;
            this.requiredItemIndex = requiredItemIndex;
            this.repairReward = repairReward;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        prefs = getSharedPreferences("BengkelAudioPrefs", Context.MODE_PRIVATE);
        loadData();
        initCatalog();

        // Bangun UI murni dari Java tanpa XML
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.parseColor("#121212"));
        root.setPadding(48, 48, 48, 48);

        tvStatus = new TextView(this);
        tvStatus.setTextColor(Color.parseColor("#00E676"));
        tvStatus.setTextSize(26);
        tvStatus.setTypeface(null, Typeface.BOLD);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setPadding(0, 0, 0, 32);

        tvInfo = new TextView(this);
        tvInfo.setTextColor(Color.WHITE);
        tvInfo.setTextSize(20);
        tvInfo.setGravity(Gravity.CENTER);
        tvInfo.setPadding(0, 0, 0, 48);

        tvHint = new TextView(this);
        tvHint.setTextColor(Color.parseColor("#B0BEC5"));
        tvHint.setTextSize(15);
        tvHint.setGravity(Gravity.CENTER);
        tvHint.setText("Geser Kanan/Kiri atau Atas/Bawah untuk pilih.\nKetuk 2x untuk OK.\nGeser 2 jari ke bawah untuk Kembali.");

        root.addView(tvStatus);
        root.addView(tvInfo);
        root.addView(tvHint);
        setContentView(root);

        // Inisialisasi TTS
        tts = new TextToSpeech(this, this);

        // Inisialisasi Gesture Detector (Ketuk 2x & Fling 1 Jari)
        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                handleDoubleTap();
                return true;
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;
                float diffX = e2.getX() - e1.getX();
                float diffY = e2.getY() - e1.getY();
                if (Math.abs(diffX) > Math.abs(diffY)) {
                    if (Math.abs(diffX) > 100 && Math.abs(velocityX) > 100) {
                        if (diffX > 0) navigateNext();
                        else navigatePrev();
                        return true;
                    }
                } else {
                    if (Math.abs(diffY) > 100 && Math.abs(velocityY) > 100) {
                        if (diffY > 0) navigatePrev();
                        else navigateNext();
                        return true;
                    }
                }
                return false;
            }
        });

        root.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int pointerCount = event.getPointerCount();
                if (pointerCount == 2) {
                    if (event.getActionMasked() == MotionEvent.ACTION_POINTER_DOWN) {
                        isTwoFingerGesture = true;
                        twoFingerStartX = (event.getX(0) + event.getX(1)) / 2f;
                        twoFingerStartY = (event.getY(0) + event.getY(1)) / 2f;
                    } else if (event.getActionMasked() == MotionEvent.ACTION_POINTER_UP && isTwoFingerGesture) {
                        float endY = (event.getY(0) + event.getY(1)) / 2f;
                        float endX = (event.getX(0) + event.getX(1)) / 2f;
                        if (endY - twoFingerStartY > 120 && Math.abs(endX - twoFingerStartX) < 200) {
                            goBack();
                        }
                        isTwoFingerGesture = false;
                    }
                    return true;
                }
                return gestureDetector.onTouchEvent(event);
            }
        });

        updateUI();
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            Locale indo = new Locale("id", "ID");
            int result = tts.setLanguage(indo);
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.getDefault());
            }
            tts.setSpeechRate(ttsSpeed);
            ttsReady = true;
            speak("Selamat datang di " + workshopName + ". Modal awal anda " + formatRupiah(balance)
                    + ". " + mainMenuItems[0]);
        }
    }

    private void speak(String text) {
        if (!ttsReady || tts == null) return;
        tts.setSpeechRate(ttsSpeed);
        Bundle params = new Bundle();
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, ttsVolume);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, "BENGKEL_TTS");
    }

    private void loadData() {
        workshopName = prefs.getString("workshopName", "Bengkel Maju Jaya");
        balance = prefs.getLong("balance", 10000000L);
        ttsSpeed = prefs.getFloat("ttsSpeed", 1.0f);
        ttsVolume = prefs.getFloat("ttsVolume", 1.0f);

        for (int i = 0; i < 100; i++) {
            partStock[i] = prefs.getInt("part_" + i, (i < 5 ? 2 : 0)); // Bonus stok awal 5 item pertama
            paintStock[i] = prefs.getInt("paint_" + i, (i < 5 ? 2 : 0));
        }
    }

    private void saveData() {
        SharedPreferences.Editor ed = prefs.edit();
        ed.putString("workshopName", workshopName);
        ed.putLong("balance", balance);
        ed.putFloat("ttsSpeed", ttsSpeed);
        ed.putFloat("ttsVolume", ttsVolume);
        for (int i = 0; i < 100; i++) {
            ed.putInt("part_" + i, partStock[i]);
            ed.putInt("paint_" + i, paintStock[i]);
        }
        ed.apply();
    }

    private void initCatalog() {
        // 100 Suku Cadang Motor & Mobil Lengkap
        String[] baseParts = {
                "Mesin Motor 125cc Complete", "Mesin Motor 150cc Racing", "Mesin Mobil 1500cc DOHC", "Mesin Mobil 2000cc Turbo", "Piston Kit Motor",
                "Piston Kit Mobil", "Ring Piston Motor", "Ring Piston Mobil", "Busi Iridium Motor", "Busi Iridium Mobil",
                "Oli Mesin Motor 1L", "Oli Mesin Mobil 4L", "Filter Oli Motor", "Filter Oli Mobil", "Filter Udara Motor",
                "Filter Udara Mobil", "Kampas Rem Depan Motor", "Kampas Rem Belakang Motor", "Kampas Rem Depan Mobil", "Kampas Rem Belakang Mobil",
                "Piringan Cakram Motor", "Piringan Cakram Mobil", "Ban Tubeless Motor 90/80", "Ban Tubeless Motor 120/70", "Ban Ring 15 Mobil",
                "Ban Ring 17 Mobil", "Ban Dalam Motor", "Velg Racing Motor", "Velg Alloy Mobil", "Rantai dan Gear Set Motor",
                "V-Belt Matic Motor", "Fan Belt Mobil", "Timing Belt Mobil", "Kopling Set Motor", "Kopling Set Mobil",
                "Aki Kering Motor 12V", "Aki Kering Mobil 45Ah", "Aki Basah Mobil 60Ah", "Spul Pengisian Motor", "Alternator Mobil",
                "Kiprok Regulator Motor", "CDI Unit Motor", "ECU Standar Mobil", "Koil Pengapian Motor", "Koil Pengapian Mobil",
                "Karburator Motor 28mm", "Injektor Motor", "Injektor Mobil", "Fuel Pump Motor", "Fuel Pump Mobil",
                "Radiator Motor", "Radiator Mobil", "Selang Radiator Mobil", "Water Pump Mobil", "Thermostat Mobil",
                "Shockbreaker Depan Motor", "Shockbreaker Belakang Motor", "Shockbreaker Depan Mobil", "Shockbreaker Belakang Mobil", "Per Keong Mobil",
                "Ball Joint Mobil", "Tie Rod End Mobil", "Rack Steer Mobil", "Bearing Roda Motor", "Bearing Roda Mobil",
                "Knalpot Racing Motor", "Knalpot Standar Mobil", "Catalytic Converter Mobil", "Lampu Depan LED Motor", "Lampu Depan LED Mobil",
                "Lampu Rem Motor", "Lampu Sein Mobil", "Klakson Motor", "Klakson Mobil", "Spion Kiri Kanan Motor",
                "Spion Elektrik Mobil", "Wiper Blade Mobil", "Motor Wiper Mobil", "Kabel Gas Motor", "Kabel Kopling Motor",
                "Bodi Halus Depan Motor", "Bodi Samping Motor", "Spakbor Depan Motor", "Bumper Depan Mobil", "Bumper Belakang Mobil",
                "Kap Mesin Mobil", "Pintu Depan Mobil", "Pintu Belakang Mobil", "Kaca Depan Mobil", "Kaca Samping Mobil",
                "Kompresor AC Mobil", "Kondensor AC Mobil", "Evaporator AC Mobil", "Freon AC Mobil", "Filter Kabin AC",
                "Master Rem Atas Motor", "Master Rem Mobil", "Booster Rem Mobil", "Selenoid Starter Motor", "Dinamo Starter Mobil"
        };

        for (int i = 0; i < 100; i++) {
            String name = baseParts[i];
            String cat = name.contains("Mobil") ? "Mobil" : "Motor";
            long price;
            if (name.contains("Mesin Mobil")) price = 4500000L + (i * 50000L);
            else if (name.contains("Mesin Motor")) price = 1500000L + (i * 50000L);
            else if (name.contains("Bumper") || name.contains("Kap Mesin") || name.contains("Pintu") || name.contains("Kaca"))
                price = 650000L + ((i % 10) * 50000L);
            else if (name.contains("Ban Ring")) price = 550000L + ((i % 5) * 75000L);
            else if (name.contains("Ban")) price = 180000L + ((i % 5) * 25000L);
            else if (cat.equals("Mobil")) price = 150000L + ((i % 15) * 35000L);
            else price = 45000L + ((i % 12) * 15000L);

            spareParts.add(new Item(name, price, cat));
        }

        // 100 Warna Cat Lengkap
        String[] baseColors = {
                "Merah Ferrari", "Merah Marun", "Merah Candy", "Merah Metalik", "Merah Doff",
                "Merah Bata", "Merah Muda Pastel", "Merah Jambu Neon", "Merah Sakura", "Merah Darah",
                "Biru Elektrik", "Biru Dongker", "Biru Laut", "Biru Langit", "Biru Metalik",
                "Biru Doff", "Biru Tosca", "Biru Telur Asin", "Biru Safir", "Biru Kobalt",
                "Hitam Glossy", "Hitam Doff", "Hitam Metalik", "Hitam Karbon", "Hitam Mutiara",
                "Putih Mutiara", "Putih Solid", "Putih Tulang", "Putih Doff", "Putih Perak",
                "Silver Metalik", "Silver Titanium", "Silver Doff", "Abu-Abu Monyet", "Abu-Abu Metalik",
                "Abu-Abu Doff", "Abu-Abu Gelap", "Gunmetal Glossy", "Gunmetal Doff", "Platinum",
                "Kuning Kenari", "Kuning Lemon", "Kuning Emas", "Kuning Doff", "Kuning Stabilo",
                "Kuning Kunyit", "Kuning Mustard", "Emas Metalik", "Emas Champagne", "Perunggu",
                "Hijau Botol", "Hijau Stabilo", "Hijau Army", "Hijau Doff", "Hijau Metalik",
                "Hijau Mint", "Hijau Tosca", "Hijau Lumut", "Hijau Zamrud", "Hijau Daun",
                "Oranye Jeruk", "Oranye Repsol", "Oranye Metalik", "Oranye Doff", "Oranye Bata",
                "Oranye Sunset", "Oranye Pastel", "Peach Metalik", "Tembaga Glossy", "Karat Retro",
                "Ungu Lembayung", "Ungu Metalik", "Ungu Doff", "Ungu Lavender", "Ungu Terong",
                "Magenta Glossy", "Fuchsia Neon", "Plum Metalik", "Violet Candy", "Lilac Pastel",
                "Coklat Tua", "Coklat Susu", "Coklat Metalik", "Coklat Moka", "Krem Klasik",
                "Krem Pastel", "Beige Metalik", "Khaki Doff", "Sand Gold", "Espresso",
                "Chameleon Biru Ungu", "Chameleon Hijau Emas", "Chameleon Merah Biru", "Chrome Perak", "Chrome Emas",
                "Chrome Hitam", "Pelangi Hologram", "Mutiara Transparan", "Clear Coat Glossy", "Clear Coat Doff"
        };

        for (int i = 0; i < 100; i++) {
            long price = (i >= 90) ? 450000L : (120000L + ((i % 10) * 15000L));
            paintColors.add(new Item("Cat " + baseColors[i], price, "Cat"));
        }
    }

    private void navigateNext() {
        switch (currentScreen) {
            case SCREEN_MAIN_MENU:
                menuIndex = (menuIndex + 1) % mainMenuItems.length;
                speak(mainMenuItems[menuIndex]);
                break;
            case SCREEN_SHOP_PARTS:
                menuIndex = (menuIndex + 1) % spareParts.size();
                announcePart(menuIndex);
                break;
            case SCREEN_SHOP_PAINT:
                menuIndex = (menuIndex + 1) % paintColors.size();
                announcePaint(menuIndex);
                break;
            case SCREEN_SETTINGS:
                menuIndex = (menuIndex + 1) % settingsMenuItems.length;
                speak(settingsMenuItems[menuIndex]);
                break;
            case SCREEN_SERVICE:
                if (currentCustomer != null) {
                    announceCustomer(currentCustomer);
                }
                break;
            case SCREEN_INVENTORY:
                menuIndex = (menuIndex + 1) % 3;
                announceInventory(menuIndex);
                break;
        }
        updateUI();
    }

    private void navigatePrev() {
        switch (currentScreen) {
            case SCREEN_MAIN_MENU:
                menuIndex = (menuIndex - 1 + mainMenuItems.length) % mainMenuItems.length;
                speak(mainMenuItems[menuIndex]);
                break;
            case SCREEN_SHOP_PARTS:
                menuIndex = (menuIndex - 1 + spareParts.size()) % spareParts.size();
                announcePart(menuIndex);
                break;
            case SCREEN_SHOP_PAINT:
                menuIndex = (menuIndex - 1 + paintColors.size()) % paintColors.size();
                announcePaint(menuIndex);
                break;
            case SCREEN_SETTINGS:
                menuIndex = (menuIndex - 1 + settingsMenuItems.length) % settingsMenuItems.length;
                speak(settingsMenuItems[menuIndex]);
                break;
            case SCREEN_SERVICE:
                if (currentCustomer != null) {
                    announceCustomer(currentCustomer);
                }
                break;
            case SCREEN_INVENTORY:
                menuIndex = (menuIndex - 1 + 3) % 3;
                announceInventory(menuIndex);
                break;
        }
        updateUI();
    }

    private void handleDoubleTap() {
        switch (currentScreen) {
            case SCREEN_MAIN_MENU:
                if (menuIndex == 0) {
                    currentScreen = SCREEN_SERVICE;
                    generateCustomer();
                } else if (menuIndex == 1) {
                    currentScreen = SCREEN_SHOP_PARTS;
                    menuIndex = 0;
                    speak("Toko Suku Cadang 100 item. Ketuk 2x untuk membeli. " + getPartSpeech(0));
                } else if (menuIndex == 2) {
                    currentScreen = SCREEN_SHOP_PAINT;
                    menuIndex = 0;
                    speak("Toko Cat 100 warna. Ketuk 2x untuk membeli. " + getPaintSpeech(0));
                } else if (menuIndex == 3) {
                    currentScreen = SCREEN_INVENTORY;
                    menuIndex = 0;
                    announceInventory(0);
                } else if (menuIndex == 4) {
                    currentScreen = SCREEN_SETTINGS;
                    menuIndex = 0;
                    speak("Pengaturan. " + settingsMenuItems[0]);
                } else if (menuIndex == 5) {
                    speak("Sampai jumpa di " + workshopName);
                    saveData();
                    finish();
                }
                break;

            case SCREEN_SERVICE:
                processRepair();
                break;

            case SCREEN_SHOP_PARTS:
                buyPart(menuIndex);
                break;

            case SCREEN_SHOP_PAINT:
                buyPaint(menuIndex);
                break;

            case SCREEN_SETTINGS:
                if (menuIndex == 0) showRenameDialog();
                else if (menuIndex == 1) cycleTtsSpeed();
                else if (menuIndex == 2) cycleTtsVolume();
                else if (menuIndex == 3) goBack();
                break;

            case SCREEN_INVENTORY:
                goBack();
                break;
        }
        updateUI();
    }

    private void goBack() {
        if (currentScreen == SCREEN_MAIN_MENU) {
            speak("Anda berada di menu utama " + workshopName);
        } else {
            currentScreen = SCREEN_MAIN_MENU;
            menuIndex = 0;
            speak("Kembali ke menu utama. " + mainMenuItems[0]);
        }
        updateUI();
    }

    private void generateCustomer() {
        boolean isCar = random.nextBoolean();
        String[] motorModels = {"Motor Matic 125cc", "Motor Bebek 110cc", "Motor Sport 150cc", "Motor Trail 150cc", "Motor Skuter Klasik"};
        String[] carModels = {"Mobil MPV Keluarga", "Mobil Sedan", "Mobil SUV", "Mobil Hatchback", "Mobil Pick Up"};

        String vehicleType = isCar ? "Mobil" : "Motor";
        String vehicleName = isCar ? carModels[random.nextInt(carModels.length)] : motorModels[random.nextInt(motorModels.length)];

        int damageType = random.nextInt(5); // 0: Mesin, 1: Sparepart, 2: Ban, 3: Warna/Cat, 4: Perbaikan Body
        String damageName;
        String reqType;
        int reqIdx;
        long reward;

        if (damageType == 0) {
            reqType = "Mesin";
            reqIdx = isCar ? (2 + random.nextInt(2)) : random.nextInt(2);
            damageName = "Kerusakan mesin parah, harus ganti mesin " + spareParts.get(reqIdx).name;
            reward = spareParts.get(reqIdx).price + (isCar ? 1500000L : 500000L);
        } else if (damageType == 1) {
            reqType = "Sparepart";
            List<Integer> candidates = new ArrayList<>();
            for (int i = 4; i < 80; i++) {
                if (isCar && spareParts.get(i).category.equals("Mobil")) candidates.add(i);
                if (!isCar && spareParts.get(i).category.equals("Motor")) candidates.add(i);
            }
            reqIdx = candidates.get(random.nextInt(candidates.size()));
            damageName = "Perlu ganti suku cadang " + spareParts.get(reqIdx).name;
            reward = spareParts.get(reqIdx).price + (isCar ? 250000L : 100000L);
        } else if (damageType == 2) {
            reqType = "Ban";
            reqIdx = isCar ? (24 + random.nextInt(2)) : (22 + random.nextInt(2));
            damageName = "Ban bocor parah dan gundul, harus ganti " + spareParts.get(reqIdx).name;
            reward = spareParts.get(reqIdx).price + (isCar ? 150000L : 50000L);
        } else if (damageType == 3) {
            reqType = "Cat";
            reqIdx = random.nextInt(100);
            damageName = "Ingin ganti warna kendaraan menjadi " + paintColors.get(reqIdx).name;
            reward = paintColors.get(reqIdx).price + (isCar ? 1200000L : 350000L);
        } else {
            reqType = "Body";
            reqIdx = isCar ? (83 + random.nextInt(5)) : (80 + random.nextInt(3));
            damageName = "Kerusakan body penyok, perlu perbaikan dan ganti " + spareParts.get(reqIdx).name;
            reward = spareParts.get(reqIdx).price + (isCar ? 750000L : 250000L);
        }

        currentCustomer = new Customer(vehicleType, vehicleName, damageName, reqType, reqIdx, reward);
        announceCustomer(currentCustomer);
    }

    private void announceCustomer(Customer c) {
        String stokStatus;
        if (c.requiredType.equals("Cat")) {
            stokStatus = (paintStock[c.requiredItemIndex] > 0)
                    ? "Stok tersedia. Ketuk 2x untuk mengerjakan servis."
                    : "Stok kosong! Beli dulu di Toko Cat nomor " + (c.requiredItemIndex + 1) + ".";
        } else {
            stokStatus = (partStock[c.requiredItemIndex] > 0)
                    ? "Stok tersedia. Ketuk 2x untuk mengerjakan servis."
                    : "Stok kosong! Beli dulu di Toko Suku Cadang nomor " + (c.requiredItemIndex + 1) + ".";
        }
        speak("Pelanggan datang membawa " + c.vehicleName + ". Kerusakan: " + c.damageName
                + ". Ongkos perbaikan " + formatRupiah(c.repairReward) + ". " + stokStatus);
    }

    private void processRepair() {
        if (currentCustomer == null) return;
        boolean isPaint = currentCustomer.requiredType.equals("Cat");
        int idx = currentCustomer.requiredItemIndex;

        if (isPaint) {
            if (paintStock[idx] > 0) {
                paintStock[idx]--;
                balance += currentCustomer.repairReward;
                saveData();
                String msg = "Servis selesai! " + currentCustomer.vehicleName + " sudah dicat. "
                        + "Anda menerima pembayaran " + formatRupiah(currentCustomer.repairReward)
                        + ". Saldo sekarang " + formatRupiah(balance) + ". ";
                generateCustomer();
                speak(msg + "Pelanggan berikutnya: " + currentCustomer.vehicleName + ". " + currentCustomer.damageName);
            } else {
                speak("Gagal servis. Stok " + paintColors.get(idx).name + " habis. Silakan beli di Toko Cat nomor " + (idx + 1));
            }
        } else {
            if (partStock[idx] > 0) {
                partStock[idx]--;
                balance += currentCustomer.repairReward;
                saveData();
                String msg = "Servis selesai! " + currentCustomer.vehicleName + " sudah diperbaiki. "
                        + "Anda menerima pembayaran " + formatRupiah(currentCustomer.repairReward)
                        + ". Saldo sekarang " + formatRupiah(balance) + ". ";
                generateCustomer();
                speak(msg + "Pelanggan berikutnya: " + currentCustomer.vehicleName + ". " + currentCustomer.damageName);
            } else {
                speak("Gagal servis. Stok " + spareParts.get(idx).name + " habis. Silakan beli di Toko Suku Cadang nomor " + (idx + 1));
            }
        }
    }

    private void buyPart(int idx) {
        Item item = spareParts.get(idx);
        if (balance >= item.price) {
            balance -= item.price;
            partStock[idx]++;
            saveData();
            speak("Berhasil membeli " + item.name + ". Stok sekarang " + partStock[idx]
                    + ". Sisa modal " + formatRupiah(balance));
        } else {
            speak("Modal tidak cukup untuk membeli " + item.name + ". Harga " + formatRupiah(item.price));
        }
    }

    private void buyPaint(int idx) {
        Item item = paintColors.get(idx);
        if (balance >= item.price) {
            balance -= item.price;
            paintStock[idx]++;
            saveData();
            speak("Berhasil membeli " + item.name + ". Stok sekarang " + paintStock[idx]
                    + ". Sisa modal " + formatRupiah(balance));
        } else {
            speak("Modal tidak cukup untuk membeli " + item.name + ". Harga " + formatRupiah(item.price));
        }
    }

    private void announcePart(int idx) {
        speak(getPartSpeech(idx));
    }

    private String getPartSpeech(int idx) {
        Item it = spareParts.get(idx);
        return "Nomor " + (idx + 1) + ". " + it.name + ". Harga " + formatRupiah(it.price)
                + ". Stok anda " + partStock[idx];
    }

    private void announcePaint(int idx) {
        speak(getPaintSpeech(idx));
    }

    private String getPaintSpeech(int idx) {
        Item it = paintColors.get(idx);
        return "Warna nomor " + (idx + 1) + ". " + it.name + ". Harga " + formatRupiah(it.price)
                + ". Stok anda " + paintStock[idx];
    }

    private void announceInventory(int idx) {
        if (idx == 0) {
            speak("Modal bengkel saat ini " + formatRupiah(balance));
        } else if (idx == 1) {
            int totalParts = 0;
            for (int s : partStock) totalParts += s;
            speak("Total stok suku cadang anda " + totalParts + " item dari 100 jenis.");
        } else {
            int totalPaint = 0;
            for (int s : paintStock) totalPaint += s;
            speak("Total stok cat anda " + totalPaint + " kaleng dari 100 warna.");
        }
    }

    private void cycleTtsSpeed() {
        if (ttsSpeed < 0.8f) ttsSpeed = 1.0f;
        else if (ttsSpeed < 1.3f) ttsSpeed = 1.5f;
        else if (ttsSpeed < 1.8f) ttsSpeed = 2.0f;
        else ttsSpeed = 0.6f;

        saveData();
        String label = (ttsSpeed < 0.8f) ? "Pelan" : (ttsSpeed < 1.3f) ? "Normal" : (ttsSpeed < 1.8f) ? "Cepat" : "Sangat Cepat";
        speak("Kecepatan suara TTS diubah menjadi " + label);
    }

    private void cycleTtsVolume() {
        if (ttsVolume < 0.4f) ttsVolume = 0.6f;
        else if (ttsVolume < 0.8f) ttsVolume = 1.0f;
        else ttsVolume = 0.25f;

        saveData();
        int percent = Math.round(ttsVolume * 100);
        speak("Volume suara TTS diubah menjadi " + percent + " persen");
    }

    private void showRenameDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ubah Nama Bengkel");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(workshopName);
        builder.setView(input);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                workshopName = newName;
                saveData();
                speak("Nama bengkel berhasil diubah menjadi " + workshopName);
                updateUI();
            }
        });
        builder.setNegativeButton("Batal", (dialog, which) -> {
            speak("Perubahan nama dibatalkan");
            dialog.cancel();
        });
        builder.show();
        speak("Silakan ketik nama bengkel baru lalu tekan Simpan.");
    }

    private String formatRupiah(long amount) {
        return rupiahFormat.format(amount).replace(",00", "");
    }

    private void updateUI() {
        tvStatus.setText(workshopName + "\nModal: " + formatRupiah(balance));
        switch (currentScreen) {
            case SCREEN_MAIN_MENU:
                tvInfo.setText("MENU UTAMA\n\n> " + mainMenuItems[menuIndex]);
                break;
            case SCREEN_SERVICE:
                if (currentCustomer != null) {
                    tvInfo.setText("SERVIS PELANGGAN\n\n" + currentCustomer.vehicleName
                            + "\nKerusakan: " + currentCustomer.damageName
                            + "\nOngkos: " + formatRupiah(currentCustomer.repairReward));
                }
                break;
            case SCREEN_SHOP_PARTS:
                Item p = spareParts.get(menuIndex);
                tvInfo.setText("TOKO SUKU CADANG (" + (menuIndex + 1) + "/100)\n\n" + p.name
                        + "\nHarga: " + formatRupiah(p.price)
                        + "\nStok: " + partStock[menuIndex]);
                break;
            case SCREEN_SHOP_PAINT:
                Item c = paintColors.get(menuIndex);
                tvInfo.setText("TOKO CAT (" + (menuIndex + 1) + "/100)\n\n" + c.name
                        + "\nHarga: " + formatRupiah(c.price)
                        + "\nStok: " + paintStock[menuIndex]);
                break;
            case SCREEN_SETTINGS:
                tvInfo.setText("PENGATURAN\n\n> " + settingsMenuItems[menuIndex]
                        + "\n\nKecepatan TTS: " + ttsSpeed + "x"
                        + "\nVolume TTS: " + Math.round(ttsVolume * 100) + "%");
                break;
            case SCREEN_INVENTORY:
                tvInfo.setText("CEK STOK & MODAL\n\n(Geser untuk melihat info)\nKetuk 2x untuk kembali.");
                break;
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
