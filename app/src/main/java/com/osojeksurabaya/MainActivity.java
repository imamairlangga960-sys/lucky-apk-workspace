package com.osojeksurabaya;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    TextToSpeech tts;
    LinearLayout layout;
    TextView teksStatus;
    Random acak = new Random();
    Handler handler = new Handler();

    // Data pemain dan pengaturan
    String namaPemain = "Pemain";
    String namaRumah = "Rumah Jalan Bumi Arjo";
    int volumeNarator = 50;
    int kecepatanNarator = 25;
    int uang = 50000;
    int bensin = 5;
    int bintang = 3;
    int hari = 1;
    int jam = 6;
    boolean punyaSpringBed = false;
    boolean punyaKulkas2 = false;
    boolean punyaTvBesar = false;
    boolean sudahMenikah = false;
    String namaIstri = "";
    int hitungWanitaSering = 0;
    String namaWanitaSering = "";

    // Kendaraan
    String kendaraanDipakai = "Motor Bebek Tua";
    int kecepatanMaksDipakai = 80;
    boolean pakaiMobil = false;
    boolean kendaraanManual = true;
    ArrayList<String> garasi = new ArrayList<>();

    // Orderan dan lokasi
    String lokasiSekarang = "Terminal Joyoboyo";
    boolean orderPulangKosong = false;
    String namaPenumpang = "";
    String jenisPenumpang = "";
    String tujuan = "";
    int jarakKm = 0;
    int ongkos = 0;
    boolean penumpangWanita = false;

    // Kemudi
    int kecepatan = 0;
    int gigi = 0;
    int sisaMeter = 0;
    boolean gasTerkunci = false;
    long waktuTekanGas = 0;
    boolean adaRintangan = false;
    String namaRintangan = "";
    int waktuRintangan = 0;
    boolean lampuMerah = false;
    boolean palangKeretaTurun = false;
    boolean sedangMengemudi = false;
    Button tombolBelokKiri;
    Button tombolBelokKanan;

    String[] alamatSurabaya = {
        "Kebun Binatang Surabaya|2", "Royal Plaza|2", "Pasar Wonokromo|2",
        "Terminal Joyoboyo|1", "Darmo|3", "Taman Bungkul|3", "RSUD Dr Soetomo|6",
        "Tunjungan Plaza|6", "Stasiun Gubeng|7", "Pasar Turi|7", "Stasiun Pasar Turi|7",
        "Masjid Al-Akbar|7", "Universitas Airlangga|8", "Galaxy Mall|10", "ITS Sukolilo|11",
        "Terminal Bungurasih|10", "Bandara Juanda|12", "Kenjeran Park|15",
        "Pelabuhan Tanjung Perak|14", "Pakuwon Mall|16", "Citraland|15",
        "Stadion Gelora Bung Tomo|18", "Jembatan Suramadu|13", "Pasar Atom|8",
        "Tugu Pahlawan|8", "Wisata Sunan Ampel|10", "Kota Lama Surabaya|9",
        "Universitas Negeri Surabaya|12", "UIN Sunan Ampel|9", "Ubaya Tenggilis|9",
        "Ciputra World|8", "Grand City|7", "Delta Plaza|7", "Pasar Keputran|5",
        "Pasar Pucang|5", "SMA Negeri 5 Surabaya|5", "SMA Negeri 2 Surabaya|6",
        "SMP Negeri 1 Surabaya|6", "SMK Negeri 5 Surabaya|8", "Rungkut|11",
        "Wiyung|9", "Benowo|16", "Tandes|11", "Perak|14", "Gubeng|7", "Wonokromo|2",
        "Terminal Bratang|5", "Pasar DTC Wonokromo|2", "Stasiun Wonokromo|2",
        "Universitas Kristen Petra|8", "Untag Semolowaru|9", "PENS Sukolilo|11",
        "Rumah Sakit Siloam|7", "Rumah Sakit Darmo|4", "Taman Flora Bratang|5",
        "Monumen Kapal Selam|7", "Jembatan Merah|9", "Kembang Jepun|9",
        "Masjid Cheng Ho|6", "Klenteng Sanggar Agung Kenjeran|16",
        "Hutan Mangrove Wonorejo|13", "Jalan Tunjungan|6", "Balai Kota Surabaya|7",
        "Polda Jawa Timur|8", "Gunung Anyar|12", "Mulyosari|12", "Pakuwon City|14",
        "Graha Famili|13", "Lakarsantri|13", "Pakal|17", "Asemrowo|12",
        "Krembangan|11", "Semampir|12", "Tambaksari|10", "Wonocolo|5",
        "Gayungan|6", "Jambangan|5", "Karang Pilang|8", "Dukuh Pakis|7",
        "Sawahan|6", "Tegalsari|6", "Genteng|7", "Bubutan|8", "Simokerto|9",
        "Pabean Cantian|10", "Pasar Blauran|7", "Pasar Kapasan|9", "Pasar Krampung|10",
        "Pasar Simo|9", "ITC Surabaya|8", "BG Junction|8", "Trans Icon Mall|7",
        "East Coast Center|14", "Food Junction Grand Pakuwon|16"
    };

    String[] terminalLuarKota = {
        "Terminal Larangan Sidoarjo|25", "Terminal Bunder Gresik|30",
        "Terminal Bangkalan Madura|45", "Terminal Kertajaya Mojokerto|50",
        "Terminal Lamongan|50", "Terminal Untung Suropati Pasuruan|65",
        "Terminal Kepuhsari Jombang|75", "Terminal Arjosari Malang|90",
        "Terminal Landungsari Malang|95", "Terminal Bayuangga Probolinggo|100",
        "Terminal Tuban|105", "Terminal Batu|110", "Terminal Rajekwesi Bojonegoro|110",
        "Terminal Tamanan Kediri|120", "Terminal Gayatri Tulungagung|150",
        "Terminal Sumenep Madura|155", "Terminal Patria Blitar|165",
        "Terminal Purboyo Madiun|165", "Terminal Kertonegoro Ngawi|185",
        "Terminal Tawang Alun Jember|190", "Terminal Seloaji Ponorogo|200",
        "Terminal Sri Tanjung Banyuwangi|290"
    };

    String[] namaLaki = {"Pak Bambang","Pak Slamet","Pak Agus","Pak Joko","Pak Eko","Pak Asep","Pak Made","Pak Wayan","Pak Daeng","Pak Ucok","Pak Yosep","Pak Haji Abdullah","Mas Rizky","Mas Fajar","Mas Bagus","Mas Galih"};
    String[] namaPerempuan = {"Bu Sari","Bu Ani","Bu Sri","Bu Ratna","Bu Dewi","Bu Neng","Bu Luh","Bu Fatimah","Bu Aisyah","Bu Maria","Mbak Rina","Mbak Dina","Mbak Sinta","Mbak Mega","Mbak Intan","Mbak Nadia"};
    String[] namaSmpLaki = {"Dimas","Rizal","Fikri","Bagas","Ilham","Rafa"};
    String[] namaSmpPerempuan = {"Putri","Salsa","Nadia","Zahra","Aulia","Kayla"};
    String[] namaSmaLaki = {"Rizky","Fajar","Aditya","Yoga","Daffa","Satria"};
    String[] namaSmaPerempuan = {"Citra","Tiara","Bella","Shinta","Anisa","Laras"};
    String[] namaSmkLaki = {"Andika","Wahyu","Taufik","Hendra","Lukman","Doni"};
    String[] namaSmkPerempuan = {"Fitri","Nur","Rani","Desi","Wulan","Eka"};
    String[] namaMahasiswa = {"Arif","Dani","Reza","Kevin","Steven","Jonathan"};
    String[] namaMahasiswi = {"Dewi","Jessica","Vanessa","Gabriella","Angel","Clarissa"};
    String[] rintangan = {"lubang besar","batu besar","gerobak bakso","mobil parkir","orang menyeberang","genangan air","kucing lewat","truk berhenti","becak","tumpukan pasir"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tts = new TextToSpeech(this, this);
        garasi.add("Motor Bebek Tua");
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 30, 30, 30);
        scroll.addView(layout);
        setContentView(scroll);
        muatProfil();
        menuUtama();
    }

    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(new Locale("id", "ID"));
            bicara("Selamat datang di OS Ojek Surabaya, " + namaPemain + ". Kamu tinggal di " + namaRumah + ". Pangkalannya di Terminal Joyoboyo.");
        }
    }

    void bicara(String teks) {
        if (tts != null) {
            tts.setSpeechRate(kecepatanNarator / 25.0f);
            Bundle params = new Bundle();
            float vol = volumeNarator / 100.0f;
            if (vol > 1.0f) vol = 1.0f;
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, vol);
            tts.speak(teks, TextToSpeech.QUEUE_FLUSH, params, null);
        }
        if (teksStatus != null && !sedangMengemudi) teksStatus.setText(teks
            + "\n\nUang: Rp" + uang + " | Bensin: " + bensin + " liter | Bintang: " + bintang
            + " | Hari ke-" + hari + " jam " + jam + ".00\nKendaraan: " + kendaraanDipakai
            + "\nLokasi: " + lokasiSekarang);
    }

    void simpanProfil() {
        SharedPreferences sp = getSharedPreferences("os_ojek", MODE_PRIVATE);
        SharedPreferences.Editor e = sp.edit();
        e.putString("namaPemain", namaPemain);
        e.putString("namaRumah", namaRumah);
        e.putInt("volumeNarator", volumeNarator);
        e.putInt("kecepatanNarator", kecepatanNarator);
        e.apply();
    }

    void muatProfil() {
        SharedPreferences sp = getSharedPreferences("os_ojek", MODE_PRIVATE);
        namaPemain = sp.getString("namaPemain", "Pemain");
        namaRumah = sp.getString("namaRumah", "Rumah Jalan Bumi Arjo");
        volumeNarator = sp.getInt("volumeNarator", 50);
        kecepatanNarator = sp.getInt("kecepatanNarator", 25);
    }

    void bersih() {
        layout.removeAllViews();
        teksStatus = new TextView(this);
        teksStatus.setTextSize(18);
        layout.addView(teksStatus);
    }

    void tombol(String teks, View.OnClickListener aksi) {
        Button b = new Button(this);
        b.setText(teks);
        b.setTextSize(18);
        b.setOnClickListener(aksi);
        layout.addView(b);
    }

    String pilih(String[] daftar) { return daftar[acak.nextInt(daftar.length)]; }

    void menuUtama() {
        bersih();
        bicara("Menu utama OS Ojek Surabaya.");
        tombol("Masuk " + namaRumah, v -> menuRumah());
        tombol("Pergi ke Pangkalan " + lokasiSekarang, v -> menuPangkalan());
        tombol("Toko Swalayan", v -> menuSwalayan());
        tombol("Warung Sederhana Jawa Timur", v -> menuWarung());
        tombol("SPBU", v -> menuSpbu());
        tombol("Showroom Motor dan Mobil", v -> menuShowroom());
        tombol("Toko Serbaguna", v -> menuSerbaguna());
        tombol("Lihat Status", v -> { bersih(); bicara(statusLengkap()); tombol("Kembali", x -> menuUtama()); });
        tombol("Pengaturan", v -> menuPengaturan());
        tombol("Keluar Aplikasi", v -> finish());
    }

    String statusLengkap() {
        String s = "Nama " + namaPemain + ". Rumah " + namaRumah + ". Uang " + uang
            + " rupiah. Bensin " + bensin + " liter. Bintang " + bintang + ". Hari ke " + hari
            + ". Kendaraan dipakai " + kendaraanDipakai + ". Di garasi ada " + garasi.toString()
            + ". Lokasi sekarang " + lokasiSekarang + ".";
        if (sudahMenikah) s += " Sudah menikah dengan " + namaIstri + ", tinggal di rumahmu.";
        return s;
    }

    void menuPengaturan() {
        bersih();
        bicara("Menu pengaturan. Nama pemain " + namaPemain + ". Nama rumah " + namaRumah
            + ". Volume narator " + volumeNarator + " persen. Kecepatan narator " + kecepatanNarator + ".");
        tombol("Kembali", v -> menuUtama());
        TextView labelNama = new TextView(this);
        labelNama.setText("Nama karakter pemain:");
        labelNama.setTextSize(18);
        layout.addView(labelNama);
        EditText editNama = new EditText(this);
        editNama.setText(namaPemain);
        editNama.setTextSize(18);
        layout.addView(editNama);
        TextView labelRumah = new TextView(this);
        labelRumah.setText("Nama rumah tempat tinggal:");
        labelRumah.setTextSize(18);
        layout.addView(labelRumah);
        EditText editRumah = new EditText(this);
        editRumah.setText(namaRumah);
        editRumah.setTextSize(18);
        layout.addView(editRumah);
        tombol("Simpan Profil", v -> {
            namaPemain = editNama.getText().toString();
            namaRumah = editRumah.getText().toString();
            simpanProfil();
            menuPengaturan();
            bicara("Profil disimpan. Nama pemain " + namaPemain + ". Nama rumah " + namaRumah + ".");
        });
        tombol("Volume Narator Tambah 10, Sekarang " + volumeNarator + " Persen", v -> {
            if (volumeNarator < 150) volumeNarator += 10;
            simpanProfil(); menuPengaturan();
            bicara("Volume narator " + volumeNarator + " persen.");
        });
        tombol("Volume Narator Kurang 10, Sekarang " + volumeNarator + " Persen", v -> {
            if (volumeNarator > 0) volumeNarator -= 10;
            simpanProfil(); menuPengaturan();
            bicara("Volume narator " + volumeNarator + " persen.");
        });
        tombol("Kecepatan Narator Tambah 5, Sekarang " + kecepatanNarator, v -> {
            if (kecepatanNarator < 50) kecepatanNarator += 5;
            simpanProfil(); menuPengaturan();
            bicara("Kecepatan narator " + kecepatanNarator + ". Begini bunyinya.");
        });
        tombol("Kecepatan Narator Kurang 5, Sekarang " + kecepatanNarator, v -> {
            if (kecepatanNarator > 5) kecepatanNarator -= 5;
            simpanProfil(); menuPengaturan();
            bicara("Kecepatan narator " + kecepatanNarator + ". Begini bunyinya.");
        });
        tombol("Tes Suara Narator", v -> bicara("Halo " + namaPemain + ", selamat datang di " + namaRumah
            + ". Volume narator " + volumeNarator + " persen, kecepatan narator " + kecepatanNarator + "."));
    }

    void menuRumah() {
        bersih();
        String sambutan = sudahMenikah
            ? "Kamu pulang ke " + namaRumah + ". " + namaIstri + " menyambutmu di pintu."
            : "Kamu di dalam " + namaRumah + ".";
        bicara(sambutan);
        tombol("Kembali", v -> menuUtama());
        tombol("Kamar Tidur", v -> kamarTidur());
        tombol("Kamar Mandi", v -> kamarMandi());
        tombol("Dapur", v -> dapur());
        tombol("Ruang Santai", v -> ruangSantai());
        tombol("Garasi", v -> garasiMenu());
    }

    void kamarTidur() {
        bersih();
        bicara(punyaSpringBed ? "Kamar tidur. Ada spring bed empuk."
            : "Kamar tidur. Hanya ada tempat tidur lipat. Kalau ingin spring bed, beli di toko serbaguna.");
        tombol("Kembali", v -> menuRumah());
        tombol("Tidur, Ganti Hari", v -> { hari++; jam = 6; menuRumah(); bicara("Kamu tidur nyenyak. Sekarang hari ke " + hari + ", jam 6 pagi."); });
    }

    void kamarMandi() {
        bersih(); bicara("Kamar mandi.");
        tombol("Kembali", v -> menuRumah());
        tombol("Mandi", v -> bicara("Kamu mandi, badan segar."));
        tombol("Gosok Gigi", v -> bicara("Kamu gosok gigi, mulut bersih."));
        tombol("Buang Air Besar", v -> bicara("Kamu buang air besar, perut lega."));
    }

    void dapur() {
        bersih();
        bicara("Dapur. Ada kompor tungku, wajan satu, spatula satu, dan "
            + (punyaKulkas2 ? "kulkas dua pintu." : "kulkas satu pintu."));
        tombol("Kembali", v -> menuRumah());
        tombol("Masak Nasi dan Telur", v -> bicara(sudahMenikah
            ? namaIstri + " memasak untukmu. Kalian makan bersama."
            : "Kamu masak nasi dan telur goreng pakai wajan dan spatula."));
        tombol("Buka Kulkas", v -> bicara("Di kulkas ada telur, sayur, dan air minum dingin."));
    }

    void ruangSantai() {
        bersih();
        bicara(punyaTvBesar ? "Ruang santai. Televisi besar menyala." : "Ruang santai. Televisi kecil menyala.");
        tombol("Kembali", v -> menuRumah());
        tombol("Dengarkan Informasi Televisi", v -> bicara("Informasi hari ini. Cuaca Surabaya cerah. Jalan Ahmad Yani macet. Kereta api lewat di perlintasan Wonokromo setiap jam. Hati-hati di jalan."));
        if (sudahMenikah) tombol("Ngobrol dengan Istri", v -> bicara(namaIstri + " bilang, hati-hati di jalan ya, jangan ngebut."));
    }

    void garasiMenu() {
        bersih();
        bicara("Garasi. Kendaraanmu: " + garasi.toString() + ". Yang dipakai sekarang " + kendaraanDipakai
            + ". Ingat, taruh kendaraan di garasi sebelum masuk rumah.");
        tombol("Kembali", v -> menuRumah());
        for (String k : garasi) {
            tombol("Pakai " + k, v -> {
                kendaraanDipakai = k;
                pakaiMobil = k.contains("Mobil");
                kendaraanManual = !k.contains("Matic");
                kecepatanMaksDipakai = k.contains("Besar") ? 140
                    : k.contains("Matic") ? 110
                    : k.contains("Mobil Bagus") ? 220
                    : k.contains("Mobil") ? 160 : 80;
                garasiMenu();
                bicara("Sekarang kamu pakai " + k + ". Kecepatan maksimal " + kecepatanMaksDipakai
                    + " kilometer per jam." + (kendaraanManual ? " Kendaraan manual, ada giginya." : " Matic, tanpa gigi."));
            });
        }
    }

    void menuPangkalan() {
        bersih();
        bicara("Kamu sekarang berada di " + lokasiSekarang + ". Menunggu orderan di sini.");
        tombol("Kembali", v -> menuUtama());
        tombol("Cari Orderan di " + lokasiSekarang, v -> buatOrderan(false));
        tombol("Cari Orderan Luar Kota ke Terminal", v -> buatOrderan(true));
        if (!lokasiSekarang.equals("Terminal Joyoboyo")) {
            tombol("Pulang Kosong ke Terminal Joyoboyo", v -> pulangKosong());
        }
        tombol("Pulang ke " + namaRumah, v -> { lokasiSekarang = "Terminal Joyoboyo"; menuRumah(); });
    }

    void pulangKosong() {
        orderPulangKosong = true;
        namaPenumpang = "";
        tujuan = "Terminal Joyoboyo";
        jarakKm = 30;
        ongkos = 0;
        mulaiMengemudi();
    }

    void buatOrderan(boolean luarKota) {
        int jenis = acak.nextInt(6);
        penumpangWanita = acak.nextBoolean();
        if (jenis == 0) { jenisPenumpang = penumpangWanita ? "perempuan dewasa" : "laki-laki dewasa"; namaPenumpang = penumpangWanita ? pilih(namaPerempuan) : pilih(namaLaki); }
        else if (jenis == 1) { jenisPenumpang = penumpangWanita ? "anak sekolah SMP perempuan" : "anak sekolah SMP laki-laki"; namaPenumpang = penumpangWanita ? pilih(namaSmpPerempuan) : pilih(namaSmpLaki); }
        else if (jenis == 2) { jenisPenumpang = penumpangWanita ? "anak sekolah SMA perempuan" : "anak sekolah SMA laki-laki"; namaPenumpang = penumpangWanita ? pilih(namaSmaPerempuan) : pilih(namaSmaLaki); }
        else if (jenis == 3) { jenisPenumpang = penumpangWanita ? "anak sekolah kejuruan SMK perempuan" : "anak sekolah kejuruan SMK laki-laki"; namaPenumpang = penumpangWanita ? pilih(namaSmkPerempuan) : pilih(namaSmkLaki); }
        else if (jenis == 4) { jenisPenumpang = penumpangWanita ? "mahasiswi perguruan tinggi" : "mahasiswa perguruan tinggi"; namaPenumpang = penumpangWanita ? pilih(namaMahasiswi) : pilih(namaMahasiswa); }
        else { jenisPenumpang = penumpangWanita ? "perempuan dewasa" : "laki-laki dewasa"; namaPenumpang = penumpangWanita ? pilih(namaPerempuan) : pilih(namaLaki); }

        String data = luarKota ? pilih(terminalLuarKota) : pilih(alamatSurabaya);
        tujuan = data.split("\\|")[0];
        if (tujuan.equals(lokasiSekarang)) tujuan = "Terminal Joyoboyo";
        jarakKm = Integer.parseInt(data.split("\\|")[1]);
        if (!lokasiSekarang.equals("Terminal Joyoboyo") && !luarKota) jarakKm = jarakKm + 30;
        ongkos = 7000 + jarakKm * 2500;
        if (jenis == 1 || jenis == 2) ongkos = ongkos * 8 / 10;
        if (pakaiMobil) ongkos = ongkos * 2;
        if (jam >= 19) ongkos = ongkos * 12 / 10;

        bersih();
        bicara((luarKota ? "Orderan luar kota. " : "Orderan masuk. ")
            + "Jemput di " + lokasiSekarang + ". Penumpang " + jenisPenumpang
            + ", namanya " + namaPenumpang + ", mau ke " + tujuan
            + ". Jarak " + jarakKm + " kilometer, ongkos " + ongkos + " rupiah. Terima atau tolak?");
        tombol("Terima Orderan", v -> mulaiMengemudi());
        tombol("Tolak Orderan", v -> menuPangkalan());
        tombol("Kembali", v -> menuPangkalan());
    }

    void mulaiMengemudi() {
        if (bensin <= 0) { bicara("Bensin habis. Isi dulu di SPBU."); menuSpbu(); return; }
        sedangMengemudi = true;
        kecepatan = 0; gigi = 0; gasTerkunci = false;
        adaRintangan = false; waktuRintangan = 0;
        lampuMerah = false; palangKeretaTurun = false;
        if (jarakKm <= 20) {
            sisaMeter = jarakKm * 1000;
            if (sisaMeter < 3000) sisaMeter = 3000;
        } else {
            sisaMeter = 15000 + jarakKm * 100;
        }
        menuKemudi();
        bicara("Berangkat ke " + tujuan + " naik " + kendaraanDipakai
            + (kendaraanManual ? ". Masuk gigi 1, tekan gas untuk jalan." : ". Tekan gas untuk jalan.")
            + " Tekan gas dua kali untuk mengunci gas. Jarak " + jarakKm + " kilometer.");
        handler.postDelayed(this::jalanTerus, 1000);
    }

    // Tombol kemudi dibuat SEKALI saja, fokus tidak lari
    void menuKemudi() {
        bersih();
        perbaruiKemudi();
        tombol("Gas", v -> tekanGas());
        tombol("Rem", v -> {
            kecepatan = 0; gasTerkunci = false; gigi = 0;
            perbaruiKemudi();
            bicara("Rem. Kendaraan berhenti. Gigi netral.");
        });
        tombolBelokKiri = new Button(this);
        tombolBelokKiri.setText("Belok Kiri");
        tombolBelokKiri.setTextSize(18);
        tombolBelokKiri.setOnClickListener(v -> belok("kiri"));
        layout.addView(tombolBelokKiri);
        tombolBelokKanan = new Button(this);
        tombolBelokKanan.setText("Belok Kanan");
        tombolBelokKanan.setTextSize(18);
        tombolBelokKanan.setOnClickListener(v -> belok("kanan"));
        layout.addView(tombolBelokKanan);
        tombol("Klakson", v -> bicara("Tin tin."));
    }

    void perbaruiKemudi() {
        if (teksStatus == null) return;
        teksStatus.setText("Kemudi " + kendaraanDipakai
            + "\nKecepatan: " + kecepatan + " km per jam"
            + (kendaraanManual ? "\nGigi: " + (gigi == 0 ? "Netral" : gigi) : "\nMatic, tanpa gigi")
            + "\nSisa jarak: " + sisaMeter + " meter"
            + "\nTujuan: " + tujuan
            + "\nUang: Rp" + uang + " | Bensin: " + bensin + " liter");
    }

    int hitungGigi() {
        if (!kendaraanManual) return 0;
        if (kecepatan <= 0) return 0;
        if (kecepatan <= 15) return 1;
        if (kecepatan <= 30) return 2;
        if (kecepatan <= 50) return 3;
        if (kecepatan <= 75) return 4;
        return 5;
    }

    void tekanGas() {
        long sekarang = System.currentTimeMillis();
        if (sekarang - waktuTekanGas < 600) {
            gasTerkunci = !gasTerkunci;
            if (gasTerkunci && kecepatan == 0) kecepatan = 10;
            gigi = hitungGigi();
            perbaruiKemudi();
            if (gasTerkunci) {
                bicara("Gas terkunci. Kendaraan otomatis berjalan maju."
                    + (kendaraanManual ? " Gigi " + gigi + "." : ""));
            } else {
                bicara("Gas tidak terkunci. Kendaraan melambat.");
            }
        } else {
            if (kecepatan < kecepatanMaksDipakai) kecepatan += 10;
            int gigiBaru = hitungGigi();
            if (kendaraanManual && gigiBaru != gigi) {
                gigi = gigiBaru;
                perbaruiKemudi();
                bicara("Naik gigi " + gigi + ". Kecepatan " + kecepatan + " kilometer per jam.");
            } else {
                perbaruiKemudi();
                bicara("Gas. Kecepatan " + kecepatan + " kilometer per jam.");
            }
        }
        waktuTekanGas = sekarang;
    }

    void belok(String arah) {
        boolean berhasil = adaRintangan;
        String r = namaRintangan;
        adaRintangan = false;
        waktuRintangan = 0;
        perbaruiKemudi();
        bicara(berhasil ? "Belok " + arah + ". Berhasil menghindari " + r + ". Aman."
                        : "Belok " + arah + ".");
    }

    void jalanTerus() {
        if (!sedangMengemudi) return;

        if (gasTerkunci && kecepatan < kecepatanMaksDipakai) {
            kecepatan += 5;
            int gigiBaru = hitungGigi();
            if (kendaraanManual && gigiBaru != gigi && gigiBaru > 0) {
                gigi = gigiBaru;
                perbaruiKemudi();
                bicara("Gigi " + gigi + ". Kecepatan " + kecepatan + " kilometer per jam.");
            }
        }
        if (!gasTerkunci && kecepatan > 0) {
            kecepatan -= 2;
            if (kecepatan < 0) kecepatan = 0;
            gigi = hitungGigi();
        }

        if (kecepatan > 0) {
            if (lampuMerah) {
                sedangMengemudi = false;
                uang -= 50000; if (bintang > 1) bintang--;
                bersih();
                bicara("Kamu menerobos lampu merah. Ditilang polisi, denda 50 ribu rupiah. Bintang turun. Uang kamu sekarang " + uang + " rupiah.");
                tombol("Cari Orderan di " + lokasiSekarang, v -> menuPangkalan());
                return;
            }
            if (palangKeretaTurun) {
                sedangMengemudi = false;
                bersih();
                bicara("Kamu menerobos palang kereta api. Berbahaya sekali. Orderan dibatalkan.");
                tombol("Cari Orderan di " + lokasiSekarang, v -> menuPangkalan());
                return;
            }
            sisaMeter -= kecepatan;

            if (adaRintangan) {
                if (kecepatan > 20) kecepatan -= 5;
                gigi = hitungGigi();
                waktuRintangan--;
                if (waktuRintangan == 5) {
                    bicara("Cepat belok, " + namaRintangan + " semakin dekat. Belok kiri atau belok kanan.");
                }
                if (waktuRintangan <= 0 && kecepatan > 0) {
                    sedangMengemudi = false;
                    adaRintangan = false;
                    uang -= 30000; if (bintang > 1) bintang--;
                    bersih();
                    bicara("Kamu menabrak " + namaRintangan + ". Kendaraan rusak, perbaikan 30 ribu rupiah. Penumpang kaget. Uang kamu sekarang " + uang + " rupiah.");
                    tombol("Cari Orderan di " + lokasiSekarang, v -> menuPangkalan());
                    return;
                }
                if (waktuRintangan <= 0 && kecepatan == 0) {
                    waktuRintangan = 10;
                }
            }
        }

        if (sisaMeter <= 0) { sampaiTujuan(); return; }

        perbaruiKemudi();

        int kejadian = acak.nextInt(15);
        if (kecepatan > 0 && kejadian == 0 && !adaRintangan) {
            adaRintangan = true;
            namaRintangan = pilih(rintangan);
            waktuRintangan = 10;
            bicara("Hati-hati, 50 meter di depan ada " + namaRintangan
                + ". Kamu punya waktu untuk belok. Belok kiri atau belok kanan.");
            if (tombolBelokKiri != null) {
                tombolBelokKiri.requestFocus();
                tombolBelokKiri.performAccessibilityAction(
                    AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
            }
        } else if (kejadian == 1 && !lampuMerah) {
            lampuMerah = true;
            bicara("Di depan ada lampu merah, 50 meter lagi. Rem, berhenti.");
            handler.postDelayed(() -> {
                lampuMerah = false;
                if (sedangMengemudi) bicara("Lampu hijau. Silakan jalan.");
            }, 6000);
        } else if (kejadian == 2 && !palangKeretaTurun) {
            palangKeretaTurun = true;
            bicara("Di depan ada rel kereta api. Palang pintu turun, bel berbunyi, kereta mau lewat. Berhenti, tunggu.");
            handler.postDelayed(() -> {
                palangKeretaTurun = false;
                if (sedangMengemudi) bicara("Kereta sudah lewat. Palang pintu naik. Silakan jalan.");
            }, 8000);
        }
        handler.postDelayed(this::jalanTerus, 1000);
    }

    void sampaiTujuan() {
        sedangMengemudi = false; kecepatan = 0; gigi = 0; gasTerkunci = false;
        adaRintangan = false; waktuRintangan = 0;
        lokasiSekarang = tujuan;

        if (orderPulangKosong) {
            orderPulangKosong = false;
            bersih();
            bicara("Kamu sampai di Terminal Joyoboyo. Pulang kosong, tidak ada pembayaran. Uang kamu sekarang " + uang + " rupiah.");
            tombol("Cari Orderan di Terminal Joyoboyo", v -> menuPangkalan());
            tombol("Pulang ke " + namaRumah, v -> menuRumah());
            return;
        }

        int tip = acak.nextInt(3) == 0 ? 5000 : 0;
        int totalBayar = ongkos + tip;
        uang += totalBayar;
        bensin -= Math.max(1, jarakKm / 15);
        if (bensin < 0) bensin = 0;
        jam++; if (jam > 23) { jam = 6; hari++; }

        String pesan = "Penumpang telah tiba sampai tujuan di " + tujuan + ". "
            + namaPenumpang + " turun sendiri. Kamu menerima pembayaran " + ongkos + " rupiah";
        if (tip > 0) pesan += ", ditambah tip " + tip + " rupiah, jadi total " + totalBayar + " rupiah";
        pesan += ". Uang kamu sekarang " + uang + " rupiah. Kamu sekarang berada di " + lokasiSekarang + ".";

        if (penumpangWanita && !sudahMenikah && jenisPenumpang.contains("dewasa")) {
            if (namaPenumpang.equals(namaWanitaSering)) hitungWanitaSering++;
            else { namaWanitaSering = namaPenumpang; hitungWanitaSering = 1; }
            if (hitungWanitaSering >= 3) {
                bersih();
                bicara(pesan + " Penumpangmu ini, " + namaWanitaSering
                    + ", sering order sama kamu dan sering interaksi sama kamu. Dia jatuh cinta dan ingin mengajak menikah. Terima atau tolak?");
                tombol("Terima, Menikah", v -> {
                    sudahMenikah = true; namaIstri = namaWanitaSering;
                    lokasiSekarang = "Terminal Joyoboyo";
                    menuRumah();
                    bicara("Selamat, kamu menikah dengan " + namaIstri
                        + ". Sekarang dia hidup di " + namaRumah + ", selayaknya orang pada umumnya.");
                });
                tombol("Tolak", v -> { hitungWanitaSering = 0; menuPangkalan(); bicara("Kamu menolak. Dia sedih dan pergi."); });
                return;
            } else if (hitungWanitaSering == 2) {
                pesan += " " + namaPenumpang + " tersenyum malu-malu dan bilang, besok aku order sama kamu lagi ya.";
            }
        }

        bersih(); bicara(pesan);
        tombol("Cari Orderan di " + lokasiSekarang, v -> menuPangkalan());
        if (!lokasiSekarang.equals("Terminal Joyoboyo")) {
            tombol("Pulang Kosong ke Terminal Joyoboyo", v -> pulangKosong());
        }
    }

    void menuSwalayan() {
        bersih(); bicara("Toko swalayan. Kebutuhan rumah lengkap.");
        tombol("Kembali", v -> menuUtama());
        tombol("Beli Beras, Telur, Sayur 50 Ribu", v -> beli(50000, "Beras, telur, dan sayur dibeli."));
        tombol("Beli Sabun, Sampo, Pasta Gigi 30 Ribu", v -> beli(30000, "Sabun, sampo, dan pasta gigi dibeli."));
    }

    void menuWarung() {
        bersih(); bicara("Warung sederhana. Makanan dan minuman seluruh Jawa Timur.");
        tombol("Kembali", v -> menuUtama());
        String[] menu = {"Rawon Surabaya","Soto Lamongan","Pecel Madiun","Rujak Cingur","Tahu Tek","Lontong Balap","Sate Madura","Bakso Malang","Nasi Tempong Banyuwangi","Es Degan","Kopi Tubruk"};
        for (String m : menu) tombol(m + " 15 Ribu", v -> beli(15000, "Kamu makan " + m + ". Enak sekali, badan segar."));
    }

    void menuSpbu() {
        bersih(); bicara("SPBU. Bensinmu " + bensin + " liter. Harga 10 ribu per liter.");
        tombol("Kembali", v -> menuUtama());
        tombol("Beli Bensin 1 Liter", v -> {
            if (uang >= 10000) { uang -= 10000; bensin++; menuSpbu(); bicara("Bensin ditambah 1 liter. Sekarang " + bensin + " liter. Uang kamu " + uang + " rupiah."); }
            else bicara("Uang tidak cukup.");
        });
        tombol("Beli Bensin 5 Liter", v -> {
            if (uang >= 50000) { uang -= 50000; bensin += 5; menuSpbu(); bicara("Bensin ditambah 5 liter. Sekarang " + bensin + " liter. Uang kamu " + uang + " rupiah."); }
            else bicara("Uang tidak cukup.");
        });
        tombol("Toilet SPBU, Mandi", v -> bicara("Kamu mandi di toilet SPBU."));
        tombol("Toilet SPBU, Buang Air Besar", v -> bicara("Kamu buang air besar di toilet SPBU."));
    }

    void menuShowroom() {
        bersih(); bicara("Showroom. Jual beli segala motor dan mobil, harga murah.");
        tombol("Kembali", v -> menuUtama());
        tombol("Beli Motor Matic 1 Juta", v -> beliKendaraan("Motor Matic", 1000000));
        tombol("Beli Motor Besar 3 Juta", v -> beliKendaraan("Motor Besar", 3000000));
        tombol("Beli Mobil Kecil 10 Juta", v -> beliKendaraan("Mobil Kecil", 10000000));
        tombol("Beli Mobil Bagus 25 Juta", v -> beliKendaraan("Mobil Bagus", 25000000));
        for (String k : new ArrayList<>(garasi)) {
            tombol("Jual " + k, v -> {
                if (garasi.size() <= 1) { bicara("Tidak bisa dijual, itu kendaraan satu-satunya."); return; }
                garasi.remove(k); uang += 500000;
                if (kendaraanDipakai.equals(k)) {
                    kendaraanDipakai = garasi.get(0);
                    pakaiMobil = kendaraanDipakai.contains("Mobil");
                    kendaraanManual = !kendaraanDipakai.contains("Matic");
                }
                menuShowroom();
                bicara(k + " dijual ke showroom. Kamu menerima 500 ribu rupiah. Uang kamu sekarang " + uang + " rupiah.");
            });
        }
    }

    void beliKendaraan(String nama, int harga) {
        if (uang < harga) { bicara("Uang tidak cukup. Harga " + nama + " " + harga + " rupiah."); return; }
        uang -= harga; garasi.add(nama);
        menuShowroom();
        bicara("Kamu membeli " + nama + ". Kendaraan lama tetap ada di garasi dan bisa dipakai kembali. Uang kamu sekarang " + uang + " rupiah.");
    }

    void menuSerbaguna() {
        bersih(); bicara("Toko serbaguna. Kebutuhan rumah tangga dan elektronik.");
        tombol("Kembali", v -> menuUtama());
        tombol("Beli Spring Bed 800 Ribu", v -> {
            if (uang >= 800000) { uang -= 800000; punyaSpringBed = true; bicara("Spring bed dibeli, menggantikan tempat tidur lipat. Uang kamu sekarang " + uang + " rupiah."); }
            else bicara("Uang tidak cukup.");
        });
        tombol("Beli Kulkas 2 Pintu 1 Juta 500 Ribu", v -> {
            if (uang >= 1500000) { uang -= 1500000; punyaKulkas2 = true; bicara("Kulkas dua pintu dibeli. Uang kamu sekarang " + uang + " rupiah."); }
            else bicara("Uang tidak cukup.");
        });
        tombol("Beli Televisi Besar 1 Juta", v -> {
            if (uang >= 1000000) { uang -= 1000000; punyaTvBesar = true; bicara("Televisi besar dibeli. Uang kamu sekarang " + uang + " rupiah."); }
            else bicara("Uang tidak cukup.");
        });
        tombol("Beli Kipas Angin 200 Ribu", v -> beli(200000, "Kipas angin dibeli."));
        tombol("Beli AC 2 Juta", v -> beli(2000000, "AC dibeli, kamar jadi dingin."));
        tombol("Beli Kasur 300 Ribu", v -> beli(300000, "Kasur dibeli."));
    }

    void beli(int harga, String pesan) {
        if (uang >= harga) { uang -= harga; bicara(pesan + " Sisa uang " + uang + " rupiah."); }
        else bicara("Uang tidak cukup.");
    }

    @Override
    protected void onDestroy() {
        sedangMengemudi = false;
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}