package com.aerlangga001;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    // UI Components
    private TextView tvJudul, tvLabelLog, tvTanggalPojok, tvStatus, tvInstrumen, tvInfoMisi, tvLaluLintas, tvLog, tvLabelBandara;
    private Button btnPilihRute, btnBoarding, btnTakeOff, btnLand, btnBeliBbm, btnServis;
    private Button btnRuanganBandara, btnShowroom, btnGarasi;
    private Button btnNaik, btnTurun, btnKiri, btnKanan, btnGas, btnRem;
    private Button btnBukaPengaturan, btnTtsToggle;
    private LinearLayout topBar, panelTerbang, panelBandara, panelPengaturan;

    // Audio / TTS
    private TextToSpeech tts;
    private boolean ttsAktif = true;
    private boolean ttsSiap = false;
    private boolean ucapanPembukaTerucap = false;
    private static final String TEKS_PEMBUKA_TTS =
            "Selamat datang di game boing 001. Selamat bermain, semoga sukses. By Aerlangga 001.";
    private float ttsVolume = 1.0f; // 0.1f s/d 1.0f
    private float ttsSpeed = 1.0f;  // 0.5f s/d 2.2f
    private int hitungDetikTts = 0;

    // Game State & Ekonomi
    private SharedPreferences prefs;
    private long uang = 5000000;
    private long totalPajakTerkumpul = 0;
    private long pajakFoodCourtTerkumpul = 0;
    private long pajakSuperMallTerkumpul = 0;
    private static final long PAJAK_LANDING_PEMAIN = 500000;
    private static final double TARIF_PAJAK_FOOD_COURT = 0.10; // Wajib 10%
    private static final double TARIF_PAJAK_SUPER_MALL = 0.12; // Wajib 12%
    private static final int KAPASITAS_GARASI = 10;

    private static class ArmadaUnit {
        String nama;
        String model;
        String kategori; // "Pesawat" atau "Helikopter"
        int bangku;
        String kualitas;
        double bbm;
        double kondisi;

        ArmadaUnit(String nama, String model, String kategori, int bangku, String kualitas, double bbm, double kondisi) {
            this.nama = nama;
            this.model = model;
            this.kategori = kategori;
            this.bangku = bangku;
            this.kualitas = kualitas;
            this.bbm = bbm;
            this.kondisi = kondisi;
        }
    }

    private final List<ArmadaUnit> garasiArmada = new ArrayList<>();
    private int indeksArmadaAktif = 0;

    private String namaPesawatAktif = "ATR 72-600";
    private String kategoriAktif = "Pesawat";
    private int kapasitasKursi = 72;
    private int penumpangSaatIni = 0;
    private double bahanBakar = 100.0;
    private double kondisiPesawat = 100.0;
    private String namaBandaraSendiri = "Juanda (Surabaya)";
    private String bandaraSaatIni = "Juanda (Surabaya)";

    // Showroom 50 Jenis Pesawat & Helikopter
    private static class ModelPesawat {
        final String nama;
        final String kategori; // "Pesawat" atau "Helikopter"
        final int bangku;
        final long harga;
        final String kualitas;

        ModelPesawat(String nama, String kategori, int bangku, long harga, String kualitas) {
            this.nama = nama;
            this.kategori = kategori;
            this.bangku = bangku;
            this.harga = harga;
            this.kualitas = kualitas;
        }
    }

    private final List<ModelPesawat> daftarShowroom = new ArrayList<>();

    // Katalog 100 Food Court & 200 Super Mall
    private static class ItemKomersial {
        final String nama;
        final long harga;

        ItemKomersial(String nama, long harga) {
            this.nama = nama;
            this.harga = harga;
        }
    }

    private final List<ItemKomersial> daftarFoodCourt = new ArrayList<>();
    private final List<ItemKomersial> daftarSuperMall = new ArrayList<>();
    private int hitungDetikKomersial = 0;

    // Navigasi & Penerbangan Manual
    private boolean sedangTerbang = false;
    private boolean adaMisi = false;
    private int ketinggian = 0;
    private int arahDerajat = 90;
    private int kecepatan = 0;
    private double sisaJarak = 0;
    private int arahTarget = 90;

    // Rintangan Udara (Burung, Helikopter, Pesawat)
    private boolean adaRintangan = false;
    private String jenisRintangan = "";
    private double jarakRintangan = 0;
    private int sisiRintangan = 0;
    private boolean sudahPeringatanRintangan = false;

    // Lalu Lintas Pesawat Datang & Pergi
    private static class PesawatLaluLintas {
        String nomorPenerbangan;
        boolean sedangDatang;
        String kotaTerkait;
        int sisaDetik;
        long pajakBerhenti;

        PesawatLaluLintas(String nomor, boolean datang, String kota, int detik, long pajak) {
            this.nomorPenerbangan = nomor;
            this.sedangDatang = datang;
            this.kotaTerkait = kota;
            this.sisaDetik = detik;
            this.pajakBerhenti = pajak;
        }
    }

    private final List<PesawatLaluLintas> daftarLaluLintas = new ArrayList<>();
    private final String[] maskapai = {"GA", "ID", "QG", "JT", "SQ", "MH", "FD", "JL"};
    private final String[] kotaLaluLintas = {
            "Jakarta", "Bali", "Makassar", "Medan",
            "Singapura", "Kuala Lumpur", "Bangkok", "Tokyo", "Surabaya"
    };
    private int hitungDetikLaluLintas = 0;

    // Status Kunci (Toggle) Tombol Kontrol
    private boolean kunciNaik = false;
    private boolean kunciTurun = false;
    private boolean kunciKiri = false;
    private boolean kunciKanan = false;
    private boolean kunciGas = false;
    private boolean kunciRem = false;
    private boolean kunciLand = false;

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

    // Log terbatas agar tidak berat
    private final List<String> riwayatLog = new ArrayList<>();
    private static final int MAKS_LOG = 30;

    // Loop Simulasi
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable gameLoop;
    private final Random random = new Random();
    private final NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("SimPesawatPrefs", Context.MODE_PRIVATE);
        siapkanShowroom50Jenis();
        muatData();
        sinkronkanArmadaAktifKeState();
        siapkanKatalogKomersial();

        tts = new TextToSpeech(this, this);

        buatTampilanProgramatik();
        inisialisasiLaluLintasAwal();
        perbaruiUI();
        siapkanGameLoop();

        tambahLog("Selamat datang di game Boing 001! By Aerlangga.001");
        ucapkanPembukaSekali();
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = tts.setLanguage(new Locale("id", "ID"));
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                ttsSiap = true;
                tts.setSpeechRate(ttsSpeed);
                ucapkanPembukaSekali();
            }
        }
    }

    private void ucapkanPembukaSekali() {
        if (!ucapanPembukaTerucap && ttsAktif && ttsSiap && tts != null) {
            ucapanPembukaTerucap = true;
            ucapkan(TEKS_PEMBUKA_TTS);
        }
    }

    private String kualitasDariBangku(int bangku, String kategori) {
        if ("Helikopter".equals(kategori)) {
            if (bangku <= 6) return "Lincah (Ringan)";
            if (bangku <= 16) return "Taktis (Menengah)";
            return "VIP/Offshore (Berat)";
        }
        if (bangku <= 20) return "Eksklusif (Jet Pribadi)";
        if (bangku <= 90) return "Menengah (Regional)";
        if (bangku <= 200) return "Bagus (Komersial)";
        if (bangku <= 340) return "Premium (Jarak Jauh)";
        return "Flagship (Jumbo)";
    }

    private void siapkanShowroom50Jenis() {
        daftarShowroom.clear();

        Object[][] data50 = {
                // 34 Jenis Pesawat
                {"ATR 42-600", "Pesawat", 48, 8500000L},
                {"ATR 72-600", "Pesawat", 72, 12000000L},
                {"Embraer E175", "Pesawat", 88, 16500000L},
                {"Embraer E195-E2", "Pesawat", 132, 24000000L},
                {"Bombardier CRJ900", "Pesawat", 90, 15000000L},
                {"De Havilland Dash 8 Q400", "Pesawat", 78, 13500000L},
                {"Airbus A220-100", "Pesawat", 115, 22000000L},
                {"Airbus A220-300", "Pesawat", 145, 27500000L},
                {"Airbus A319neo", "Pesawat", 140, 31000000L},
                {"Airbus A320neo", "Pesawat", 180, 38000000L},
                {"Airbus A321XLR", "Pesawat", 220, 49000000L},
                {"Boeing 737-800", "Pesawat", 189, 36000000L},
                {"Boeing 737 MAX 8", "Pesawat", 189, 42000000L},
                {"Boeing 737 MAX 10", "Pesawat", 230, 52000000L},
                {"COMAC C919", "Pesawat", 168, 34000000L},
                {"Airbus A330-300", "Pesawat", 295, 78000000L},
                {"Airbus A330-900neo", "Pesawat", 300, 88000000L},
                {"Boeing 767-300ER", "Pesawat", 260, 66000000L},
                {"Boeing 777-200ER", "Pesawat", 314, 92000000L},
                {"Boeing 777-300ER", "Pesawat", 396, 118000000L},
                {"Boeing 777-9", "Pesawat", 426, 142000000L},
                {"Boeing 787-8 Dreamliner", "Pesawat", 248, 82000000L},
                {"Boeing 787-9 Dreamliner", "Pesawat", 290, 95000000L},
                {"Boeing 787-10 Dreamliner", "Pesawat", 330, 110000000L},
                {"Airbus A350-900", "Pesawat", 325, 120000000L},
                {"Airbus A350-1000", "Pesawat", 380, 138000000L},
                {"Boeing 747-8", "Pesawat", 410, 175000000L},
                {"Airbus A380-800", "Pesawat", 545, 230000000L},
                {"Gulfstream G650ER", "Pesawat", 18, 45000000L},
                {"Bombardier Global 7500", "Pesawat", 19, 51000000L},
                {"Cessna Citation Longitude", "Pesawat", 12, 19000000L},
                {"Boeing 757-200", "Pesawat", 220, 47000000L},
                {"Fokker 100", "Pesawat", 109, 14000000L},
                {"Sukhoi Superjet 100", "Pesawat", 98, 15500000L},

                // 16 Jenis Helikopter
                {"Bell 505 Jet Ranger X", "Helikopter", 5, 5500000L},
                {"Robinson R66", "Helikopter", 5, 4800000L},
                {"Airbus H125", "Helikopter", 6, 7200000L},
                {"Airbus H135", "Helikopter", 7, 9800000L},
                {"Airbus H145", "Helikopter", 10, 14500000L},
                {"AgustaWestland AW139", "Helikopter", 15, 23000000L},
                {"AgustaWestland AW189", "Helikopter", 19, 32000000L},
                {"Sikorsky S-76D", "Helikopter", 12, 21000000L},
                {"Sikorsky S-92", "Helikopter", 19, 38000000L},
                {"Bell 429", "Helikopter", 8, 12500000L},
                {"Bell 525 Relentless", "Helikopter", 20, 41000000L},
                {"Leonardo AW169", "Helikopter", 10, 16000000L},
                {"Mi-171", "Helikopter", 26, 27000000L},
                {"Chinook CH-47F", "Helikopter", 44, 58000000L},
                {"NHIndustries NH90", "Helikopter", 20, 35000000L},
                {"Eurocopter EC225 Super Puma", "Helikopter", 24, 44000000L}
        };

        for (Object[] row : data50) {
            String nama = (String) row[0];
            String kategori = (String) row[1];
            int bangku = (Integer) row[2];
            long harga = (Long) row[3];
            daftarShowroom.add(new ModelPesawat(nama, kategori, bangku, harga, kualitasDariBangku(bangku, kategori)));
        }
    }

    private void siapkanKatalogKomersial() {
        String[] dasarMakanan = {
                "Nasi Goreng", "Mie Goreng", "Soto Ayam", "Rawon", "Sate Ayam",
                "Bakso", "Rendang", "Gado-Gado", "Ayam Geprek", "Nasi Padang",
                "Lontong Balap", "Nasi Uduk", "Ramen", "Burger", "Pizza Mini"
        };
        String[] dasarMinuman = {
                "Es Teh Manis", "Kopi Susu", "Jus Jeruk", "Es Kelapa", "Matcha Latte",
                "Air Mineral", "Thai Tea", "Cokelat Hangat", "Lemon Tea", "Es Campur"
        };

        daftarFoodCourt.clear();
        for (int i = 1; i <= 100; i++) {
            String nama = (i <= 65)
                    ? dasarMakanan[(i - 1) % dasarMakanan.length] + " #" + i
                    : dasarMinuman[(i - 1) % dasarMinuman.length] + " #" + i;
            long harga = (18 + (i % 45)) * 1000L;
            daftarFoodCourt.add(new ItemKomersial(nama, harga));
        }

        String[] dasarBarang = {
                "Koper Kabin", "Bantal Leher", "Powerbank", "Earphone", "Kacamata Hitam",
                "Parfum Duty Free", "Cokelat Impor", "Kaos Bandara", "Jaket Travel", "Jam Tangan",
                "Adaptor Universal", "Payung Lipat", "Tas Selempang", "Sandal Travel", "Botol Tumbler",
                "Mainan Anak", "Skincare Travel", "Dompet Kulit", "Topi", "Buku Panduan"
        };

        daftarSuperMall.clear();
        for (int i = 1; i <= 200; i++) {
            String nama = dasarBarang[(i - 1) % dasarBarang.length] + " #" + i;
            long harga = (45 + (i % 190)) * 1000L;
            daftarSuperMall.add(new ItemKomersial(nama, harga));
        }
    }

    private String formatHariTanggalSekarang() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
        return sdf.format(new Date());
    }

    private void buatTampilanProgramatik() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#0F172A"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);

        // Baris Atas: Kiri = Hari & Tanggal, Kanan = Pengaturan
        topBar = buatBarisHorizontal();
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(0, 0, 0, 12);

        tvTanggalPojok = new TextView(this);
        tvTanggalPojok.setText("📅 " + formatHariTanggalSekarang());
        tvTanggalPojok.setTextColor(Color.parseColor("#CBD5E1"));
        tvTanggalPojok.setTextSize(12);
        tvTanggalPojok.setTypeface(null, Typeface.BOLD);
        tvTanggalPojok.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        topBar.addView(tvTanggalPojok);

        btnBukaPengaturan = new Button(this);
        btnBukaPengaturan.setText("⚙️ Pengaturan");
        btnBukaPengaturan.setBackgroundColor(Color.parseColor("#475569"));
        btnBukaPengaturan.setTextColor(Color.WHITE);
        btnBukaPengaturan.setTextSize(12);
        btnBukaPengaturan.setAllCaps(false);
        btnBukaPengaturan.setOnClickListener(v -> togglePanelPengaturan());
        topBar.addView(btnBukaPengaturan);

        root.addView(topBar);

        panelPengaturan = bangunPanelPengaturan();
        panelPengaturan.setVisibility(LinearLayout.GONE);
        root.addView(panelPengaturan);

        tvJudul = new TextView(this);
        tvJudul.setText("✈️ BOING 001 • BY AERLANGGA.001");
        tvJudul.setTextSize(20);
        tvJudul.setTypeface(null, Typeface.BOLD);
        tvJudul.setTextColor(Color.parseColor("#38BDF8"));
        tvJudul.setGravity(Gravity.CENTER);
        tvJudul.setPadding(0, 4, 0, 16);
        root.addView(tvJudul);

        tvStatus = buatKartuTeks(root, "#1E293B", "#F8FAFC", 15);
        tvInstrumen = buatKartuTeks(root, "#0C4A6E", "#E0F2FE", 16);
        tvInfoMisi = buatKartuTeks(root, "#1E293B", "#FDE047", 14);

        // Panel Bandara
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

        LinearLayout rowArmada = buatBarisHorizontal();
        btnShowroom = buatTombol("🛫 Showroom (50)", "#0369A1");
        btnShowroom.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnShowroom.setOnClickListener(v -> bukaDialogShowroom());

        btnGarasi = buatTombol("🛖 Garasi (" + garasiArmada.size() + "/" + KAPASITAS_GARASI + ")", "#4338CA");
        btnGarasi.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnGarasi.setOnClickListener(v -> bukaDialogGarasi());
        rowArmada.addView(btnShowroom);
        rowArmada.addView(btnGarasi);
        panelBandara.addView(rowArmada);

        btnRuanganBandara = buatTombol("🏬 Ruangan Bandara (Food Court & Super Mall)", "#BE185D");
        btnRuanganBandara.setOnClickListener(v -> bukaDialogRuanganBandara());
        panelBandara.addView(btnRuanganBandara);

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

        panelBandara.addView(buatLabelSeksi("LALU LINTAS BANDARA (DATANG, PERGI & PAJAK)"));
        tvLaluLintas = buatKartuTeks(panelBandara, "#111827", "#A7F3D0", 13);

        root.addView(panelBandara);

        // Panel Navigasi Manual (Sistem Kunci / Toggle)
        panelTerbang = new LinearLayout(this);
        panelTerbang.setOrientation(LinearLayout.VERTICAL);
        panelTerbang.setPadding(0, 12, 0, 12);

        panelTerbang.addView(buatLabelSeksi("KONTROL NAVIGASI (TEKAN = KUNCI, TEKAN LAGI = LEPAS)"));

        LinearLayout rowTinggi = buatBarisHorizontal();
        btnNaik = buatTombol("▲ NAIK (+500m)", "#0284C7");
        btnNaik.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnNaik.setOnClickListener(v -> toggleKunciNaik());

        btnTurun = buatTombol("▼ TURUN (-500m)", "#0369A1");
        btnTurun.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnTurun.setOnClickListener(v -> toggleKunciTurun());
        rowTinggi.addView(btnNaik);
        rowTinggi.addView(btnTurun);
        panelTerbang.addView(rowTinggi);

        LinearLayout rowBelok = buatBarisHorizontal();
        btnKiri = buatTombol("◄ BELOK KIRI (-15°)", "#4F46E5");
        btnKiri.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnKiri.setOnClickListener(v -> toggleKunciKiri());

        btnKanan = buatTombol("► BELOK KANAN (+15°)", "#4F46E5");
        btnKanan.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnKanan.setOnClickListener(v -> toggleKunciKanan());
        rowBelok.addView(btnKiri);
        rowBelok.addView(btnKanan);
        panelTerbang.addView(rowBelok);

        LinearLayout rowSpeed = buatBarisHorizontal();
        btnGas = buatTombol("⚡ GAS (+100 km/j)", "#059669");
        btnGas.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnGas.setOnClickListener(v -> toggleKunciGas());

        btnRem = buatTombol("🛑 REM (-100 km/j)", "#DC2626");
        btnRem.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnRem.setOnClickListener(v -> toggleKunciRem());
        rowSpeed.addView(btnGas);
        rowSpeed.addView(btnRem);
        panelTerbang.addView(rowSpeed);

        btnLand = buatTombol("MENDARAT (LANDING)", "#EA580C");
        btnLand.setOnClickListener(v -> toggleKunciLand());
        panelTerbang.addView(btnLand);

        root.addView(panelTerbang);

        tvLabelLog = buatLabelSeksi("CATATAN PENERBANGAN (LOG)");
        root.addView(tvLabelLog);
        tvLog = buatKartuTeks(root, "#020617", "#94A3B8", 13);
        tvLog.setText("Menunggu perintah Kapten...\n");

        scrollView.addView(root);
        setContentView(scrollView);
    }

    // --- GARASI / HANGGAR (MAKS 10 ARMADA) ---

    private void bukaDialogGarasi() {
        if (garasiArmada.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Garasi Kosong")
                    .setMessage("Semua armada Anda sudah hancur/meledak. Silakan beli pesawat atau helikopter baru di Showroom.")
                    .setPositiveButton("Buka Showroom", (d, w) -> bukaDialogShowroom())
                    .setNegativeButton("Tutup", null)
                    .show();
            return;
        }

        String[] opsi = new String[garasiArmada.size()];
        for (int i = 0; i < garasiArmada.size(); i++) {
            ArmadaUnit u = garasiArmada.get(i);
            String aktif = (i == indeksArmadaAktif) ? "[AKTIF] " : "";
            opsi[i] = aktif + u.nama + " (" + u.kategori + " • " + u.bangku + " bangku • BBM " +
                    Math.round(u.bbm) + "% • Kondisi " + Math.round(u.kondisi) + "%)";
        }

        new AlertDialog.Builder(this)
                .setTitle("Garasi Armada (" + garasiArmada.size() + "/" + KAPASITAS_GARASI + ")")
                .setItems(opsi, (dialog, which) -> {
                    simpanStateKeArmadaAktif();
                    indeksArmadaAktif = which;
                    sinkronkanArmadaAktifKeState();
                    simpanData();
                    perbaruiUI();
                    ArmadaUnit aktif = garasiArmada.get(indeksArmadaAktif);
                    tambahLog("Menggunakan " + aktif.nama + " dari garasi.");
                    ucapkan("Menggunakan " + aktif.nama + " dengan " + aktif.bangku + " bangku.");
                })
                .setNegativeButton("Tutup", null)
                .show();
    }

    private void simpanStateKeArmadaAktif() {
        if (garasiArmada.isEmpty()) return;
        if (indeksArmadaAktif < 0 || indeksArmadaAktif >= garasiArmada.size()) indeksArmadaAktif = 0;
        ArmadaUnit u = garasiArmada.get(indeksArmadaAktif);
        u.nama = namaPesawatAktif;
        u.kategori = kategoriAktif;
        u.bangku = kapasitasKursi;
        u.bbm = bahanBakar;
        u.kondisi = kondisiPesawat;
    }

    private void sinkronkanArmadaAktifKeState() {
        if (garasiArmada.isEmpty()) {
            indeksArmadaAktif = -1;
            namaPesawatAktif = "TIDAK ADA ARMADA";
            kategoriAktif = "-";
            kapasitasKursi = 0;
            bahanBakar = 0.0;
            kondisiPesawat = 0.0;
            penumpangSaatIni = 0;
            adaMisi = false;
            return;
        }
        if (indeksArmadaAktif < 0 || indeksArmadaAktif >= garasiArmada.size()) indeksArmadaAktif = 0;
        ArmadaUnit u = garasiArmada.get(indeksArmadaAktif);
        namaPesawatAktif = u.nama;
        kategoriAktif = u.kategori;
        kapasitasKursi = u.bangku;
        bahanBakar = u.bbm;
        kondisiPesawat = u.kondisi;
    }

    private void tanganiArmadaMeledak() {
        String namaHancur = namaPesawatAktif;
        String kategoriHancur = kategoriAktif;

        resetSemuaKunci();
        sedangTerbang = false;
        adaMisi = false;
        adaRintangan = false;
        sudahPeringatanRintangan = false;
        ketinggian = 0;
        kecepatan = 0;
        penumpangSaatIni = 0;

        if (indeksArmadaAktif >= 0 && indeksArmadaAktif < garasiArmada.size()) {
            garasiArmada.remove(indeksArmadaAktif);
        }

        if (garasiArmada.isEmpty()) {
            indeksArmadaAktif = -1;
            sinkronkanArmadaAktifKeState();
            simpanData();
            perbaruiUI();
            tambahLog("💥 LEDAKAN! " + kategoriHancur + " " + namaHancur + " hancur total & misi GAGAL! Garasi kosong, beli unit baru di Showroom.");
            tampilToast("💥 " + kategoriHancur + " " + namaHancur + " meledak & menghilang!");
            ucapkan("Misi gagal! " + kategoriHancur + " " + namaHancur + " meledak dan hancur. Garasi kosong, silakan beli unit baru di showroom.");
        } else {
            indeksArmadaAktif = 0;
            sinkronkanArmadaAktifKeState();
            simpanData();
            perbaruiUI();
            tambahLog("💥 LEDAKAN! " + kategoriHancur + " " + namaHancur + " hancur total & misi GAGAL! Beralih ke " + namaPesawatAktif + " di garasi.");
            tampilToast("💥 " + namaHancur + " meledak! Unit lain tersedia di Garasi.");
            ucapkan("Misi gagal! " + kategoriHancur + " " + namaHancur + " meledak dan menghilang. Silakan pilih atau beli unit di garasi.");
        }
    }

    // --- SHOWROOM 50 JENIS PESAWAT & HELIKOPTER ---

    private void bukaDialogShowroom() {
        String[] opsi = new String[daftarShowroom.size()];
        for (int i = 0; i < daftarShowroom.size(); i++) {
            ModelPesawat m = daftarShowroom.get(i);
            opsi[i] = (i + 1) + ". [" + m.kategori + "] " + m.nama +
                    " | " + m.bangku + " Bangku (" + m.kualitas + ") - " + formatRupiah.format(m.harga);
        }

        new AlertDialog.Builder(this)
                .setTitle("Showroom (50 Jenis) • Garasi: " + garasiArmada.size() + "/" + KAPASITAS_GARASI)
                .setItems(opsi, (dialog, which) -> {
                    if (garasiArmada.size() >= KAPASITAS_GARASI) {
                        tampilToast("Garasi penuh (maksimal " + KAPASITAS_GARASI + " pesawat/helikopter)!");
                        ucapkan("Garasi sudah penuh, maksimal 10 unit.");
                        return;
                    }
                    ModelPesawat dipilih = daftarShowroom.get(which);
                    if (uang < dipilih.harga) {
                        tampilToast("Saldo tidak cukup! Butuh " + formatRupiah.format(dipilih.harga));
                        ucapkan("Saldo tidak cukup untuk membeli " + dipilih.nama);
                        return;
                    }

                    simpanStateKeArmadaAktif();
                    uang -= dipilih.harga;

                    ArmadaUnit unitBaru = new ArmadaUnit(
                            dipilih.nama,
                            dipilih.nama,
                            dipilih.kategori,
                            dipilih.bangku,
                            dipilih.kualitas,
                            100.0,
                            100.0
                    );
                    garasiArmada.add(unitBaru);
                    indeksArmadaAktif = garasiArmada.size() - 1;
                    sinkronkanArmadaAktifKeState();

                    simpanData();
                    perbaruiUI();
                    tambahLog("Membeli " + dipilih.kategori + " " + dipilih.nama + " (" + dipilih.bangku + " bangku). Tersimpan di garasi.");
                    ucapkan("Selamat, " + dipilih.kategori + " " + dipilih.nama + " ditambahkan ke garasi.");
                })
                .setNegativeButton("Tutup", null)
                .show();
    }

    // --- RUANGAN BANDARA (FOOD COURT 100 MENU & SUPER MALL 200 BARANG) ---

    private void bukaDialogRuanganBandara() {
        StringBuilder sb = new StringBuilder();
        sb.append("Pajak Wajib Food Court (10%): ").append(formatRupiah.format(pajakFoodCourtTerkumpul)).append("\n");
        sb.append("Pajak Wajib Super Mall (12%): ").append(formatRupiah.format(pajakSuperMallTerkumpul)).append("\n\n");
        sb.append("--- Contoh Food Court (100 Menu) ---\n");
        for (int i = 0; i < 3; i++) {
            ItemKomersial it = daftarFoodCourt.get(i);
            sb.append("• ").append(it.nama).append(" (").append(formatRupiah.format(it.harga)).append(")\n");
        }
        sb.append("\n--- Contoh Super Mall (200 Barang) ---\n");
        for (int i = 0; i < 3; i++) {
            ItemKomersial it = daftarSuperMall.get(i);
            sb.append("• ").append(it.nama).append(" (").append(formatRupiah.format(it.harga)).append(")\n");
        }

        new AlertDialog.Builder(this)
                .setTitle("Ruangan Bandara: Food Court & Super Mall")
                .setMessage(sb.toString())
                .setPositiveButton("Simulasi Makan/Minum (Pajak 10%)", (d, w) -> prosesTransaksiFoodCourt(true))
                .setNeutralButton("Simulasi Belanja (Pajak 12%)", (d, w) -> prosesTransaksiSuperMall(true))
                .setNegativeButton("Tutup", null)
                .show();
    }

    private void prosesTransaksiFoodCourt(boolean umumkanTts) {
        int jumlahPembeli = 4 + random.nextInt(10);
        long totalBelanja = 0;
        for (int i = 0; i < jumlahPembeli; i++) {
            ItemKomersial item = daftarFoodCourt.get(random.nextInt(daftarFoodCourt.size()));
            totalBelanja += item.harga;
        }
        long pajakWajib = Math.round(totalBelanja * TARIF_PAJAK_FOOD_COURT);
        uang += pajakWajib;
        pajakFoodCourtTerkumpul += pajakWajib;
        totalPajakTerkumpul += pajakWajib;
        simpanData();

        tambahLog("Food Court: " + jumlahPembeli + " penumpang makan/minum. Pajak 10%: " + formatRupiah.format(pajakWajib));
        if (umumkanTts && !sedangTerbang) {
            ucapkan("Pajak wajib Food Court masuk " + formatRupiah.format(pajakWajib));
        }
        perbaruiUI();
    }

    private void prosesTransaksiSuperMall(boolean umumkanTts) {
        int jumlahPembeli = 3 + random.nextInt(9);
        long totalBelanja = 0;
        for (int i = 0; i < jumlahPembeli; i++) {
            ItemKomersial item = daftarSuperMall.get(random.nextInt(daftarSuperMall.size()));
            totalBelanja += item.harga;
        }
        long pajakWajib = Math.round(totalBelanja * TARIF_PAJAK_SUPER_MALL);
        uang += pajakWajib;
        pajakSuperMallTerkumpul += pajakWajib;
        totalPajakTerkumpul += pajakWajib;
        simpanData();

        tambahLog("Super Mall: " + jumlahPembeli + " penumpang belanja. Pajak 12%: " + formatRupiah.format(pajakWajib));
        if (umumkanTts && !sedangTerbang) {
            ucapkan("Pajak wajib Super Mall masuk " + formatRupiah.format(pajakWajib));
        }
        perbaruiUI();
    }

    private void prosesKomersialOtomatis() {
        hitungDetikKomersial++;
        if (hitungDetikKomersial % 12 == 0) {
            prosesTransaksiFoodCourt(false);
        }
        if (hitungDetikKomersial % 18 == 0) {
            prosesTransaksiSuperMall(false);
        }
    }

    // --- LALU LINTAS PESAWAT & PAJAK BERHENTI ---

    private void inisialisasiLaluLintasAwal() {
        daftarLaluLintas.clear();
        for (int i = 0; i < 3; i++) {
            tambahPesawatLaluLintasAcak();
        }
    }

    private void tambahPesawatLaluLintasAcak() {
        String kode = maskapai[random.nextInt(maskapai.length)] + "-" + (100 + random.nextInt(899));
        boolean datang = random.nextBoolean();
        String kota = kotaLaluLintas[random.nextInt(kotaLaluLintas.length)];
        int detik = 8 + random.nextInt(15);
        long pajak = (350 + random.nextInt(601)) * 1000L;
        daftarLaluLintas.add(new PesawatLaluLintas(kode, datang, kota, detik, pajak));
        if (daftarLaluLintas.size() > 5) {
            daftarLaluLintas.remove(0);
        }
    }

    private void prosesLaluLintasBandara() {
        hitungDetikLaluLintas++;
        if (hitungDetikLaluLintas % 10 == 0) {
            tambahPesawatLaluLintasAcak();
        }

        List<PesawatLaluLintas> selesai = new ArrayList<>();
        for (PesawatLaluLintas p : daftarLaluLintas) {
            p.sisaDetik--;
            if (p.sisaDetik <= 0) {
                selesai.add(p);
                if (p.sedangDatang) {
                    uang += p.pajakBerhenti;
                    totalPajakTerkumpul += p.pajakBerhenti;
                    simpanData();
                    tambahLog("Pesawat " + p.nomorPenerbangan + " dari " + p.kotaTerkait +
                            " berhenti di bandara. Pajak: " + formatRupiah.format(p.pajakBerhenti));
                    if (!sedangTerbang) {
                        ucapkan("Pesawat " + p.nomorPenerbangan + " dari " + p.kotaTerkait + " berhenti. Pajak masuk " + formatRupiah.format(p.pajakBerhenti));
                    }
                } else {
                    tambahLog("Pesawat " + p.nomorPenerbangan + " lepas landas menuju " + p.kotaTerkait + ".");
                }
            }
        }
        daftarLaluLintas.removeAll(selesai);
    }

    // --- TOGGLE KUNCI TOMBOL ---

    private void resetSemuaKunci() {
        kunciNaik = false;
        kunciTurun = false;
        kunciKiri = false;
        kunciKanan = false;
        kunciGas = false;
        kunciRem = false;
        kunciLand = false;
        perbaruiTampilanTombolKunci();
    }

    private void toggleKunciNaik() {
        if (!sedangTerbang) return;
        kunciNaik = !kunciNaik;
        if (kunciNaik) {
            kunciTurun = false;
            kunciLand = false;
            ubahKetinggian(500);
            ucapkan("Naik terkunci. Ketinggian " + ketinggian + " meter.");
        } else {
            ucapkan("Naik dilepas. Ketinggian " + ketinggian + " meter.");
        }
        perbaruiTampilanTombolKunci();
        perbaruiUI();
    }

    private void toggleKunciTurun() {
        if (!sedangTerbang) return;
        kunciTurun = !kunciTurun;
        if (kunciTurun) {
            kunciNaik = false;
            ubahKetinggian(-500);
            ucapkan("Turun terkunci. Ketinggian " + ketinggian + " meter.");
        } else {
            ucapkan("Turun dilepas. Ketinggian " + ketinggian + " meter.");
        }
        perbaruiTampilanTombolKunci();
        perbaruiUI();
    }

    private void toggleKunciKiri() {
        if (!sedangTerbang) return;
        kunciKiri = !kunciKiri;
        if (kunciKiri) {
            kunciKanan = false;
            belokPesawat(-15);
            ucapkan("Belok kiri terkunci. Arah " + arahDerajat + " derajat.");
        } else {
            ucapkan("Belok kiri dilepas. Arah " + arahDerajat + " derajat.");
        }
        perbaruiTampilanTombolKunci();
        perbaruiUI();
    }

    private void toggleKunciKanan() {
        if (!sedangTerbang) return;
        kunciKanan = !kunciKanan;
        if (kunciKanan) {
            kunciKiri = false;
            belokPesawat(15);
            ucapkan("Belok kanan terkunci. Arah " + arahDerajat + " derajat.");
        } else {
            ucapkan("Belok kanan dilepas. Arah " + arahDerajat + " derajat.");
        }
        perbaruiTampilanTombolKunci();
        perbaruiUI();
    }

    private void toggleKunciGas() {
        if (!sedangTerbang) return;
        kunciGas = !kunciGas;
        if (kunciGas) {
            kunciRem = false;
            kunciLand = false;
            ubahKecepatan(100);
            ucapkan("Gas terkunci. Kecepatan " + kecepatan + " kilometer per jam.");
        } else {
            ucapkan("Gas dilepas. Kecepatan " + kecepatan + " kilometer per jam.");
        }
        perbaruiTampilanTombolKunci();
        perbaruiUI();
    }

    private void toggleKunciRem() {
        if (!sedangTerbang) return;
        kunciRem = !kunciRem;
        if (kunciRem) {
            kunciGas = false;
            ubahKecepatan(-100);
            ucapkan("Rem terkunci. Kecepatan " + kecepatan + " kilometer per jam.");
        } else {
            ucapkan("Rem dilepas. Kecepatan " + kecepatan + " kilometer per jam.");
        }
        perbaruiTampilanTombolKunci();
        perbaruiUI();
    }

    private void toggleKunciLand() {
        if (!sedangTerbang) return;
        kunciLand = !kunciLand;
        if (kunciLand) {
            kunciNaik = false;
            kunciGas = false;
            ucapkan("Mode mendarat terkunci. Menuju " + namaTujuanBersih(indeksRuteAktif) + ", sisa jarak " + Math.round(sisaJarak) + " kilometer.");
            cekDanMendarat();
        } else {
            ucapkan("Mode mendarat dilepas.");
        }
        perbaruiTampilanTombolKunci();
        perbaruiUI();
    }

    private void perbaruiTampilanTombolKunci() {
        if (btnNaik == null) return;
        btnNaik.setText(kunciNaik ? "🔒 ▲ NAIK (+500m) [AKTIF]" : "▲ NAIK (+500m)");
        btnNaik.setBackgroundColor(Color.parseColor(kunciNaik ? "#0369A1" : "#0284C7"));

        btnTurun.setText(kunciTurun ? "🔒 ▼ TURUN (-500m) [AKTIF]" : "▼ TURUN (-500m)");
        btnTurun.setBackgroundColor(Color.parseColor(kunciTurun ? "#075985" : "#0369A1"));

        btnKiri.setText(kunciKiri ? "🔒 ◄ BELOK KIRI (-15°) [AKTIF]" : "◄ BELOK KIRI (-15°)");
        btnKiri.setBackgroundColor(Color.parseColor(kunciKiri ? "#312E81" : "#4F46E5"));

        btnKanan.setText(kunciKanan ? "🔒 ► BELOK KANAN (+15°) [AKTIF]" : "► BELOK KANAN (+15°)");
        btnKanan.setBackgroundColor(Color.parseColor(kunciKanan ? "#312E81" : "#4F46E5"));

        btnGas.setText(kunciGas ? "🔒 ⚡ GAS (+100 km/j) [AKTIF]" : "⚡ GAS (+100 km/j)");
        btnGas.setBackgroundColor(Color.parseColor(kunciGas ? "#065F46" : "#059669"));

        btnRem.setText(kunciRem ? "🔒 🛑 REM (-100 km/j) [AKTIF]" : "🛑 REM (-100 km/j)");
        btnRem.setBackgroundColor(Color.parseColor(kunciRem ? "#7F1D1D" : "#DC2626"));

        btnLand.setText(kunciLand ? "🔒 MENDARAT (LANDING) [AKTIF]" : "MENDARAT (LANDING)");
        btnLand.setBackgroundColor(Color.parseColor(kunciLand ? "#9A3412" : "#EA580C"));
    }

    private LinearLayout bangunPanelPengaturan() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.parseColor("#1E293B"));
        panel.setPadding(24, 24, 24, 24);

        panel.addView(buatLabelSeksi("NAMA BANDARA SENDIRI"));
        Button btnGantiBandara = buatTombol("Ganti Nama Bandara", "#0284C7");
        btnGantiBandara.setOnClickListener(v -> dialogGantiNamaBandara());
        panel.addView(btnGantiBandara);

        panel.addView(buatLabelSeksi("NAMA PESAWAT / HELIKOPTER"));
        Button btnGantiPesawat = buatTombol("Ganti Nama Pesawat", "#0D9488");
        btnGantiPesawat.setOnClickListener(v -> dialogGantiNamaPesawat());
        panel.addView(btnGantiPesawat);

        btnTtsToggle = buatTombol("Suara TTS: " + (ttsAktif ? "AKTIF" : "NONAKTIF"), "#334155");
        btnTtsToggle.setOnClickListener(v -> {
            ttsAktif = !ttsAktif;
            btnTtsToggle.setText("Suara TTS: " + (ttsAktif ? "AKTIF" : "NONAKTIF"));
            simpanData();
        });
        panel.addView(btnTtsToggle);

        TextView tvVol = buatLabelSeksi("VOLUME TTS: " + Math.round(ttsVolume * 100) + "%");
        panel.addView(tvVol);

        SeekBar seekVol = new SeekBar(this);
        seekVol.setMax(90);
        seekVol.setProgress(Math.max(0, Math.min(90, Math.round((ttsVolume - 0.1f) * 100))));
        panel.addView(seekVol);

        LinearLayout rowVol = buatBarisHorizontal();
        Button btnVolTurun = buatTombol("🔉 Kecilkan (-10%)", "#334155");
        btnVolTurun.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        Button btnVolNaik = buatTombol("🔊 Besarkan (+10%)", "#334155");
        btnVolNaik.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        Runnable syncVol = () -> {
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
                    tvVol.setText("VOLUME TTS: " + Math.round(ttsVolume * 100) + "%");
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) { simpanData(); }
        });

        rowVol.addView(btnVolTurun);
        rowVol.addView(btnVolNaik);
        panel.addView(rowVol);

        TextView tvSpeed = buatLabelSeksi("KECEPATAN TTS: " + String.format(Locale.US, "%.1fx", ttsSpeed));
        panel.addView(tvSpeed);

        SeekBar seekSpeed = new SeekBar(this);
        seekSpeed.setMax(170);
        seekSpeed.setProgress(Math.max(0, Math.min(170, Math.round((ttsSpeed - 0.5f) * 100))));
        panel.addView(seekSpeed);

        LinearLayout rowSpeed1 = buatBarisHorizontal();
        Button btnPelankan = buatTombol("🐢 Pelankan (-0.2x)", "#334155");
        btnPelankan.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        Button btnPercepat = buatTombol("🐇 Percepat (+0.2x)", "#334155");
        btnPercepat.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        Runnable syncSpeed = () -> {
            if (ttsSiap && tts != null) tts.setSpeechRate(ttsSpeed);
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
        Button btnTurbo = buatTombol("⚡ Cepat (1.8x)", "#B45309");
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
                    if (ttsSiap && tts != null) tts.setSpeechRate(ttsSpeed);
                    tvSpeed.setText("KECEPATAN TTS: " + String.format(Locale.US, "%.1fx", ttsSpeed));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) { simpanData(); }
        });

        Button btnTesSuara = buatTombol("🎙️ Tes Suara TTS", "#2563EB");
        btnTesSuara.setOnClickListener(v -> ucapkan(TEKS_PEMBUKA_TTS));
        panel.addView(btnTesSuara);

        return panel;
    }

    private void togglePanelPengaturan() {
        boolean akanBuka = panelPengaturan.getVisibility() != LinearLayout.VISIBLE;
        panelPengaturan.setVisibility(akanBuka ? LinearLayout.VISIBLE : LinearLayout.GONE);
        btnBukaPengaturan.setText(akanBuka ? "✖ Tutup" : "⚙️ Pengaturan");
        perbaruiUI();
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

    private void dialogGantiNamaPesawat() {
        if (garasiArmada.isEmpty()) {
            tampilToast("Tidak ada armada aktif di garasi.");
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ganti Nama Pesawat");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setText(namaPesawatAktif);
        input.setSelection(input.getText().length());
        builder.setView(input);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String baru = input.getText().toString().trim();
            if (!baru.isEmpty()) {
                namaPesawatAktif = baru;
                simpanStateKeArmadaAktif();
                simpanData();
                perbaruiUI();
                tambahLog("Nama pesawat diubah menjadi: " + namaPesawatAktif);
                ucapkan("Nama pesawat diubah menjadi " + namaPesawatAktif);
            } else {
                tampilToast("Nama pesawat tidak boleh kosong.");
            }
        });
        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    // --- LOGIKA BANDARA & MISI ---

    private void gantiPilihanRute() {
        indeksPilihanRute = (indeksPilihanRute + 1) % namaTujuan.length;
        String nama = namaTujuan[indeksPilihanRute];
        double jarak = jarakRute[indeksPilihanRute];
        int arah = arahRute[indeksPilihanRute];
        tambahLog("Rute dipilih: " + nama + " (" + jarak + " km, Arah " + arah + "°)");
        ucapkan("Rute dipilih menuju " + namaTujuanBersih(indeksPilihanRute) + ", jarak " + Math.round(jarak) + " kilometer.");
        perbaruiUI();
    }

    private void boardingPenumpang() {
        if (sedangTerbang) return;
        if (garasiArmada.isEmpty() || kapasitasKursi <= 0) {
            tampilToast("Tidak ada pesawat/helikopter di garasi! Beli dulu di Showroom.");
            ucapkan("Garasi kosong, silakan beli unit di showroom.");
            return;
        }
        indeksRuteAktif = indeksPilihanRute;
        int minPenumpang = Math.min(45, kapasitasKursi);
        penumpangSaatIni = minPenumpang + random.nextInt(Math.max(1, kapasitasKursi - minPenumpang + 1));
        sisaJarak = jarakRute[indeksRuteAktif];
        arahTarget = arahRute[indeksRuteAktif];
        adaMisi = true;

        String pesan = penumpangSaatIni + " penumpang (dari " + kapasitasKursi + " kursi) telah naik menuju " + namaTujuan[indeksRuteAktif] + ".";
        tambahLog(pesan);
        ucapkan(penumpangSaatIni + " penumpang siap menuju " + namaTujuanBersih(indeksRuteAktif) + ". Jarak tempuh " + Math.round(sisaJarak) + " kilometer. Silakan lepas landas.");
        perbaruiUI();
    }

    private void isiBahanBakar() {
        if (garasiArmada.isEmpty()) {
            tampilToast("Garasi kosong! Beli unit di Showroom.");
            return;
        }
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
        simpanStateKeArmadaAktif();
        simpanData();
        tambahLog("BBM diisi penuh. Biaya: " + formatRupiah.format(biaya));
        ucapkan("Bahan bakar penuh.");
        perbaruiUI();
    }

    private void servisPesawat() {
        if (garasiArmada.isEmpty()) {
            tampilToast("Garasi kosong! Beli unit di Showroom.");
            return;
        }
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
        simpanStateKeArmadaAktif();
        simpanData();
        tambahLog("Pesawat selesai diservis. Biaya: " + formatRupiah.format(biaya));
        ucapkan("Pesawat selesai diservis dan siap terbang.");
        perbaruiUI();
    }

    private void lepasLandas() {
        if (garasiArmada.isEmpty()) {
            tampilToast("Garasi kosong! Beli unit dulu di Showroom.");
            ucapkan("Garasi kosong, silakan beli pesawat atau helikopter di showroom.");
            return;
        }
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
        adaRintangan = false;
        sudahPeringatanRintangan = false;
        hitungDetikTts = 0;
        resetSemuaKunci();
        panelPengaturan.setVisibility(LinearLayout.GONE);
        btnBukaPengaturan.setText("⚙️ Pengaturan");
        ketinggian = 1000;
        kecepatan = 350;
        tambahLog("LEPAS LANDAS dari " + bandaraSaatIni + "! Tujuan: " + namaTujuan[indeksRuteAktif] + ", arah " + arahTarget + "°.");
        ucapkan("Lepas landas berhasil menuju " + namaTujuanBersih(indeksRuteAktif) + ". Jarak tempuh " + Math.round(sisaJarak) + " kilometer. Ketinggian " + ketinggian + " meter. " + saranBelokTts());
        perbaruiUI();
    }

    // --- LOGIKA NAVIGASI MANUAL ---

    private void ubahKetinggian(int delta) {
        if (!sedangTerbang) return;
        ketinggian = Math.max(0, Math.min(10000, ketinggian + delta));
    }

    private void belokPesawat(int delta) {
        if (!sedangTerbang) return;
        arahDerajat = (arahDerajat + delta + 360) % 360;
    }

    private void ubahKecepatan(int delta) {
        if (!sedangTerbang) return;
        kecepatan = Math.max(200, Math.min(850, kecepatan + delta));
    }

    private void cekDanMendarat() {
        if (!sedangTerbang) return;
        if (sisaJarak > 50) return;
        if (ketinggian > 1500) return;
        if (kecepatan > 450) return;

        resetSemuaKunci();
        sedangTerbang = false;
        adaMisi = false;
        adaRintangan = false;
        ketinggian = 0;
        kecepatan = 0;

        long totalBayaran = penumpangSaatIni * bayaranPerPenumpang[indeksRuteAktif];
        long pajakDipungut = Math.min(totalBayaran, PAJAK_LANDING_PEMAIN);
        long pendapatanBersih = totalBayaran - pajakDipungut;

        uang += pendapatanBersih;
        totalPajakTerkumpul += pajakDipungut;
        kondisiPesawat = Math.max(1.0, kondisiPesawat - (jarakRute[indeksRuteAktif] / 200.0));
        bandaraSaatIni = namaTujuan[indeksRuteAktif];
        penumpangSaatIni = 0;

        simpanStateKeArmadaAktif();
        simpanData();
        tambahLog("PENDARATAN SEMPURNA di " + bandaraSaatIni + "! Bersih: " + formatRupiah.format(pendapatanBersih) +
                " (Pajak berhenti: " + formatRupiah.format(pajakDipungut) + ")");
        ucapkan("Pendaratan berhasil di " + namaTujuanBersih(indeksRuteAktif) +
                ". Pajak berhenti " + formatRupiah.format(pajakDipungut) +
                ". Pendapatan bersih " + formatRupiah.format(pendapatanBersih));
        perbaruiUI();
    }

    // --- LOGIKA RINTANGAN UDARA ---

    private void munculkanRintanganJikaPerlu() {
        if (adaRintangan || sisaJarak <= 80) return;
        if (random.nextInt(100) < 18) {
            int tipe = random.nextInt(3);
            if (tipe == 0) jenisRintangan = "Burung";
            else if (tipe == 1) jenisRintangan = "Helikopter";
            else jenisRintangan = "Pesawat";

            jarakRintangan = 90 + random.nextInt(90);
            sisiRintangan = random.nextBoolean() ? -1 : 1;
            adaRintangan = true;
            sudahPeringatanRintangan = false;
            tambahLog("Radar: Rintangan " + jenisRintangan + " terdeteksi di depan (" + Math.round(jarakRintangan) + " km).");
        }
    }

    private String saranHindarRintangan() {
        if (!adaRintangan) return "";
        if (sisiRintangan == -1) {
            return "Rintangan " + jenisRintangan + " di kiri, belok kanan untuk menghindar.";
        } else {
            return "Rintangan " + jenisRintangan + " di kanan, belok kiri untuk menghindar.";
        }
    }

    private void prosesRintangan(double jarakTempuhDetik) {
        if (!adaRintangan) return;

        jarakRintangan -= jarakTempuhDetik;

        if (!sudahPeringatanRintangan && jarakRintangan <= 80) {
            sudahPeringatanRintangan = true;
            String saran = saranHindarRintangan();
            tambahLog("PERINGATAN: " + jenisRintangan + " jarak " + Math.round(jarakRintangan) + " km! " + saran);
            ucapkan("Peringatan! " + saran + " Jarak " + Math.round(jarakRintangan) + " kilometer.");
        }

        if (jarakRintangan <= 5) {
            int bedaArah = ((arahDerajat - arahTarget + 540) % 360) - 180;
            boolean menghindar = (sisiRintangan == -1 && bedaArah >= 15) || (sisiRintangan == 1 && bedaArah <= -15);

            if (menghindar) {
                tambahLog("Berhasil menghindar dari " + jenisRintangan + "!");
                ucapkan("Berhasil menghindar dari " + jenisRintangan + ".");
            } else {
                double kerusakan = jenisRintangan.equals("Burung") ? 20.0 : (jenisRintangan.equals("Helikopter") ? 35.0 : 45.0);
                kondisiPesawat = Math.max(0.0, kondisiPesawat - kerusakan);
                simpanStateKeArmadaAktif();
                simpanData();
                tambahLog("TABRAKAN dengan " + jenisRintangan + "! Kondisi -" + (int) kerusakan + "% (Sisa " + Math.round(kondisiPesawat) + "%).");

                if (kondisiPesawat <= 0.0) {
                    adaRintangan = false;
                    sudahPeringatanRintangan = false;
                    tanganiArmadaMeledak();
                    return;
                }

                ucapkan("Bahaya! Menabrak " + jenisRintangan + ". Kondisi pesawat " + Math.round(kondisiPesawat) + " persen.");
            }
            adaRintangan = false;
            sudahPeringatanRintangan = false;
        }
    }

    // --- PANDUAN TTS OTOMATIS ---

    private String namaTujuanBersih(int indeks) {
        if (indeks < 0 || indeks >= namaTujuan.length) return "tujuan";
        return namaTujuan[indeks]
                .replace("[Domestik]", "")
                .replace("[Luar Negeri]", "")
                .trim();
    }

    private String saranBelokTts() {
        if (adaRintangan && jarakRintangan <= 80) {
            return saranHindarRintangan();
        }
        int beda = ((arahTarget - arahDerajat + 540) % 360) - 180;
        if (Math.abs(beda) <= 15) {
            return "Arah sudah tepat.";
        } else if (beda > 0) {
            return "Belok kanan ke " + arahTarget + " derajat.";
        } else {
            return "Belok kiri ke " + arahTarget + " derajat.";
        }
    }

    private void panduanTtsOtomatis() {
        if (!adaMisi || !sedangTerbang) return;

        String tujuan = namaTujuanBersih(indeksRuteAktif);
        long jarakBulat = Math.round(sisaJarak);
        StringBuilder sb = new StringBuilder();
        sb.append("Tujuan ").append(tujuan)
                .append(". Sisa jarak ").append(jarakBulat).append(" kilometer. ")
                .append("Ketinggian ").append(ketinggian).append(" meter. ")
                .append("Kecepatan ").append(kecepatan).append(" kilometer per jam. ");

        sb.append(saranBelokTts()).append(" ");

        if (sisaJarak <= 50) {
            if (ketinggian > 1500) {
                sb.append("Sudah dekat tujuan, segera turun ketinggian. ");
            }
            if (kecepatan > 450) {
                sb.append("Rem, kurangi kecepatan di bawah 450. ");
            }
            if (ketinggian <= 1500 && kecepatan <= 450) {
                sb.append("Siap mendarat, tekan tombol mendarat. ");
            }
        } else if (sisaJarak <= 150) {
            if (ketinggian > 2000) {
                sb.append("Bersiap turun ketinggian mendekati bandara. ");
            }
            if (kecepatan > 550) {
                sb.append("Bersiap kurangi kecepatan. ");
            }
        }

        ucapkan(sb.toString());
    }

    // --- SIMULASI REAL-TIME ---

    private void siapkanGameLoop() {
        gameLoop = new Runnable() {
            @Override
            public void run() {
                prosesLaluLintasBandara();
                prosesKomersialOtomatis();

                if (sedangTerbang) {
                    if (kunciNaik) ubahKetinggian(500);
                    if (kunciTurun) ubahKetinggian(-500);
                    if (kunciKiri) belokPesawat(-15);
                    if (kunciKanan) belokPesawat(15);
                    if (kunciGas) ubahKecepatan(100);
                    if (kunciRem) ubahKecepatan(-100);

                    int selisih = Math.abs(arahDerajat - arahTarget);
                    if (selisih > 180) selisih = 360 - selisih;

                    double faktorArah = Math.max(0.05, Math.cos(Math.toRadians(selisih)));
                    double jarakTempuhDetik = (kecepatan / 15.0) * faktorArah;

                    sisaJarak = Math.max(0, sisaJarak - jarakTempuhDetik);
                    bahanBakar = Math.max(0, bahanBakar - (kecepatan / 3500.0));

                    munculkanRintanganJikaPerlu();
                    prosesRintangan(jarakTempuhDetik);

                    if (sedangTerbang && kunciLand) {
                        cekDanMendarat();
                    }

                    hitungDetikTts++;
                    if (sedangTerbang && hitungDetikTts >= 6) {
                        hitungDetikTts = 0;
                        panduanTtsOtomatis();
                    }

                    if (sedangTerbang && bahanBakar <= 0) {
                        resetSemuaKunci();
                        sedangTerbang = false;
                        adaMisi = false;
                        adaRintangan = false;
                        ketinggian = 0;
                        kecepatan = 0;
                        kondisiPesawat = Math.max(0.0, kondisiPesawat - 30.0);
                        simpanStateKeArmadaAktif();
                        if (kondisiPesawat <= 0.0) {
                            tanganiArmadaMeledak();
                        } else {
                            tambahLog("DARURAT: Bahan bakar habis! Pesawat melakukan pendaratan darurat.");
                            ucapkan("Bahaya! Bahan bakar habis.");
                        }
                    }
                }
                perbaruiUI();
                handler.postDelayed(this, 1000);
            }
        };
        handler.postDelayed(gameLoop, 1000);
    }

    // --- UPDATE TAMPILAN ---

    private void perbaruiUI() {
        if (tvTanggalPojok != null) {
            tvTanggalPojok.setText("📅 " + formatHariTanggalSekarang());
        }
        tvLabelBandara.setText("OPERASIONAL BANDARA (" + bandaraSaatIni + ")");
        if (btnBoarding != null) {
            btnBoarding.setText("Terima Penumpang (Maks " + kapasitasKursi + " Kursi)");
        }
        if (btnGarasi != null) {
            btnGarasi.setText("🛖 Garasi (" + garasiArmada.size() + "/" + KAPASITAS_GARASI + ")");
        }
        tvStatus.setText(
                "💰 Saldo: " + formatRupiah.format(uang) +
                "\n✈️ Armada: " + namaPesawatAktif + (garasiArmada.isEmpty() ? "" : " (" + kategoriAktif + " • " + kapasitasKursi + " Bangku)") +
                "\n🛖 Garasi: " + garasiArmada.size() + " / " + KAPASITAS_GARASI + " Unit" +
                "\n🧾 Pajak Total: " + formatRupiah.format(totalPajakTerkumpul) +
                " (FC: " + formatRupiah.format(pajakFoodCourtTerkumpul) +
                " | Mall: " + formatRupiah.format(pajakSuperMallTerkumpul) + ")" +
                "\n📍 Posisi: " + (sedangTerbang ? "Di Udara" : bandaraSaatIni) +
                "\n🏢 Bandara Anda: " + namaBandaraSendiri +
                "\n💺 Kursi: " + penumpangSaatIni + " / " + kapasitasKursi +
                "\n⛽ BBM: " + String.format(Locale.US, "%.1f", bahanBakar) + "%  |  🔧 Kondisi: " + String.format(Locale.US, "%.1f", kondisiPesawat) + "%"
        );

        tvInstrumen.setText(
                "ALT (Tinggi): " + ketinggian + " m  |  SPD: " + kecepatan + " km/j\n" +
                "HDG (Arah): " + arahDerajat + "° (" + konversiArahMataAngin(arahDerajat) + ")"
        );

        if (adaMisi) {
            String infoRintangan = "";
            if (adaRintangan) {
                String arahHindar = sisiRintangan == -1 ? "BELOK KANAN" : "BELOK KIRI";
                infoRintangan = "\n🚨 RINTANGAN: " + jenisRintangan + " (" + Math.round(jarakRintangan) + " km) -> " + arahHindar;
            }
            tvInfoMisi.setText(
                    "🎯 Tujuan: " + namaTujuan[indeksRuteAktif] +
                    "\n📏 Sisa Jarak: " + String.format(Locale.US, "%.0f", sisaJarak) + " km" +
                    "\n🧭 Arah Target: " + arahTarget + "° (" + konversiArahMataAngin(arahTarget) + ")" +
                    infoRintangan +
                    (sisaJarak <= 50 ? "\n⚠️ SUDAH DEKAT! Turunkan tinggi (<1500m) & kecepatan (<450 km/j) lalu Mendarat!" : "")
            );
        } else {
            tvInfoMisi.setText("Pilihan Rute Saat Ini: " + namaTujuan[indeksPilihanRute] + " (" + jarakRute[indeksPilihanRute] + " km)");
        }

        if (tvLaluLintas != null) {
            if (daftarLaluLintas.isEmpty()) {
                tvLaluLintas.setText("Belum ada pergerakan pesawat di radar.");
            } else {
                StringBuilder sb = new StringBuilder();
                for (PesawatLaluLintas p : daftarLaluLintas) {
                    if (p.sedangDatang) {
                        sb.append("🛬 DATANG dari ").append(p.kotaTerkait)
                                .append(" (").append(p.nomorPenerbangan).append(") - ")
                                .append(p.sisaDetik).append("d | Pajak: ")
                                .append(formatRupiah.format(p.pajakBerhenti)).append("\n");
                    } else {
                        sb.append("🛫 PERGI ke ").append(p.kotaTerkait)
                                .append(" (").append(p.nomorPenerbangan).append(") - ")
                                .append(p.sisaDetik).append("d\n");
                    }
                }
                tvLaluLintas.setText(sb.toString().trim());
            }
        }

        boolean pengaturanTerbuka = panelPengaturan.getVisibility() == LinearLayout.VISIBLE;

        if (sedangTerbang) {
            topBar.setVisibility(LinearLayout.GONE);
            panelPengaturan.setVisibility(LinearLayout.GONE);
            tvJudul.setVisibility(LinearLayout.GONE);
            tvStatus.setVisibility(LinearLayout.GONE);
            tvInstrumen.setVisibility(LinearLayout.GONE);
            tvInfoMisi.setVisibility(LinearLayout.GONE);
            panelBandara.setVisibility(LinearLayout.GONE);
            tvLabelLog.setVisibility(LinearLayout.GONE);
            tvLog.setVisibility(LinearLayout.GONE);
            panelTerbang.setVisibility(LinearLayout.VISIBLE);
        } else if (pengaturanTerbuka) {
            topBar.setVisibility(LinearLayout.VISIBLE);
            tvJudul.setVisibility(LinearLayout.GONE);
            tvStatus.setVisibility(LinearLayout.GONE);
            tvInstrumen.setVisibility(LinearLayout.GONE);
            tvInfoMisi.setVisibility(LinearLayout.GONE);
            panelBandara.setVisibility(LinearLayout.GONE);
            panelTerbang.setVisibility(LinearLayout.GONE);
            tvLabelLog.setVisibility(LinearLayout.GONE);
            tvLog.setVisibility(LinearLayout.GONE);
        } else {
            topBar.setVisibility(LinearLayout.VISIBLE);
            tvJudul.setVisibility(LinearLayout.VISIBLE);
            tvStatus.setVisibility(LinearLayout.VISIBLE);
            tvInstrumen.setVisibility(LinearLayout.VISIBLE);
            tvInfoMisi.setVisibility(LinearLayout.VISIBLE);
            panelBandara.setVisibility(LinearLayout.VISIBLE);
            tvLabelLog.setVisibility(LinearLayout.VISIBLE);
            tvLog.setVisibility(LinearLayout.VISIBLE);
            panelTerbang.setVisibility(LinearLayout.GONE);
        }
    }

    private String konversiArahMataAngin(int derajat) {
        String[] arah = {"U", "TL", "T", "TG", "S", "BD", "B", "BL"};
        return arah[(int) Math.round((((double) derajat % 360) / 45)) % 8];
    }

    // --- PENYIMPANAN & UTILITAS ---

    private String serialisasiGarasi() {
        JSONArray arr = new JSONArray();
        for (ArmadaUnit u : garasiArmada) {
            try {
                JSONObject o = new JSONObject();
                o.put("nama", u.nama);
                o.put("model", u.model);
                o.put("kategori", u.kategori);
                o.put("bangku", u.bangku);
                o.put("kualitas", u.kualitas);
                o.put("bbm", u.bbm);
                o.put("kondisi", u.kondisi);
                arr.put(o);
            } catch (Exception ignored) {
            }
        }
        return arr.toString();
    }

    private void muatGarasi(String jsonStr) {
        garasiArmada.clear();
        if (jsonStr != null) {
            try {
                JSONArray arr = new JSONArray(jsonStr);
                for (int i = 0; i < arr.length() && i < KAPASITAS_GARASI; i++) {
                    JSONObject o = arr.getJSONObject(i);
                    garasiArmada.add(new ArmadaUnit(
                            o.optString("nama", "ATR 72-600"),
                            o.optString("model", "ATR 72-600"),
                            o.optString("kategori", "Pesawat"),
                            o.optInt("bangku", 72),
                            o.optString("kualitas", "Menengah (Regional)"),
                            o.optDouble("bbm", 100.0),
                            o.optDouble("kondisi", 100.0)
                    ));
                }
            } catch (Exception ignored) {
            }
        } else {
            // Pemasangan awal pertama kali aplikasi dibuka
            garasiArmada.add(new ArmadaUnit("ATR 72-600", "ATR 72-600", "Pesawat", 72, kualitasDariBangku(72, "Pesawat"), 100.0, 100.0));
        }
    }

    private void simpanData() {
        simpanStateKeArmadaAktif();
        prefs.edit()
                .putLong("uang", uang)
                .putLong("totalPajak", totalPajakTerkumpul)
                .putLong("pajakFC", pajakFoodCourtTerkumpul)
                .putLong("pajakMall", pajakSuperMallTerkumpul)
                .putString("garasiJson", serialisasiGarasi())
                .putInt("indeksArmadaAktif", indeksArmadaAktif)
                .putString("namaPesawatAktif", namaPesawatAktif)
                .putString("kategoriAktif", kategoriAktif)
                .putInt("kapasitasKursi", kapasitasKursi)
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
        totalPajakTerkumpul = prefs.getLong("totalPajak", 0);
        pajakFoodCourtTerkumpul = prefs.getLong("pajakFC", 0);
        pajakSuperMallTerkumpul = prefs.getLong("pajakMall", 0);
        muatGarasi(prefs.getString("garasiJson", null));
        indeksArmadaAktif = prefs.getInt("indeksArmadaAktif", 0);
        namaPesawatAktif = prefs.getString("namaPesawatAktif", "ATR 72-600");
        kategoriAktif = prefs.getString("kategoriAktif", "Pesawat");
        kapasitasKursi = prefs.getInt("kapasitasKursi", 72);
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
            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, ttsVolume);
            tts.setSpeechRate(ttsSpeed);
            tts.speak(teks, TextToSpeech.QUEUE_FLUSH, params, null);
        }
    }

    private void tambahLog(String pesan) {
        riwayatLog.add(0, "• " + pesan);
        if (riwayatLog.size() > MAKS_LOG) {
            riwayatLog.remove(riwayatLog.size() - 1);
        }
        StringBuilder sb = new StringBuilder();
        for (String s : riwayatLog) {
            sb.append(s).append("\n");
        }
        tvLog.setText(sb.toString());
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
