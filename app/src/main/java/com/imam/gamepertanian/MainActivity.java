package com.imam.gamepertanian;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class MainActivity extends Activity {

    TextToSpeech tts;
    TextView teks;
    LinearLayout menuBox;
    boolean ttsSiap = false, dimulai = false;
    Random acak = new Random();
    MediaPlayer pemain;
    MediaPlayer suasanaPemain;
    String suasanaSekarang = "";
    int volSuasana = 25, volEfek = 100, volTts = 100, kecepatanTts = 100;
    HashSet<String> sudahDiucap = new HashSet<>();
    boolean gameAktif = true;
    String suasanaTerakhir = "";

    String nama = "Imam", istri = "";
    int hari = 1, tanggal = 1, musim = 0, tahun = 1, jam = 6, menit = 0;
    int uang = 1000000, stamina = 100, cuaca = 0, petak = 0;
    boolean diSawah = false;
    int jumlahKebun = 6, jumlahSawah = 0;
    int[] tanaman = new int[24];
    int[] jenis = new int[24];
    boolean[] disiram = new boolean[24];
    int[] benih = new int[21];
    int[] tasSayur = new int[21];
    int kotak = 0, nilaiKotak = 0;
    int telur = 0, susu = 0, wol = 0, ikan = 0, nilaiIkan = 0, jamur = 0;
    int kolamIkan = 0, kolamNilai = 0;
    int bunga = 0, kayu = 0, bijih = 0, permata = 0, nilaiTambang = 0;
    int masakan = 0, makananWarung = 0, umpan = 5;
    boolean ibadahHariIni = false, rumahBesar = false, menikah = false, punyaBuluBiru = false;
    boolean kulkas = false, tvBesar = false, mejaMakan = false;
    boolean lemariBesar = false, kasurBesar = false, dapurBesar = false;
    boolean sudahMandi = false;
    int ayam = 1, anakAyam = 0, telurSarang = 1, pakanAyam = 10, hatiAyam = 0, tetasHari = -1;
    boolean ayamMakan = false, ayamElus = false;
    String[] namaAyam = new String[30];
    String[] namaAnakAyam = new String[30];
    int[] umurAnakAyam = new int[30];
    int sapi = 1, domba = 0, pakanTernak = 20, hatiSapi = 0;
    boolean sapiMakan = false, sapiSikat = false;
    String[] namaSapi = new String[30];
    String[] namaKambing = new String[30];
    boolean[] sudahPerahSapi = new boolean[30];
    int[] wolHariKambing = new int[30];
    int hariMenikah = -1;
    boolean istriHamil = false, punyaBayi = false;
    int hariMulaiHamil = -1, umurAnak = 0;
    String namaBayi = "Bayi", jenisBayi = "";

    String[] namaTanaman = {"", "lobak", "tomat", "labu", "cabai", "wortel", "buncis",
        "bawang putih", "bawang merah", "semangka", "melon", "mangga", "padi",
        "terong", "timun", "kacang panjang", "jagung", "singkong", "ubi jalar", "pepaya", "pisang"};
    int[] hargaBenih = {0, 50, 80, 100, 70, 60, 60, 90, 90, 150, 150, 200, 60,
        70, 60, 70, 80, 50, 60, 180, 180};
    int[] hargaJual = {0, 100, 150, 200, 180, 120, 130, 220, 220, 400, 400, 600, 180,
        140, 120, 150, 160, 110, 130, 450, 450};
    int[] musimTanaman = {0, 0, 1, 2, 1, 0, 0, 2, 2, 1, 1, 1, 0,
        1, 1, 0, 1, 2, 2, 1, 1};

    String[] alatNama = {"cangkul", "sabit", "kapak", "beliung tambang", "gembor penyiram", "pancingan"};
    String[] alatGuna = {"mencangkul lebih ringan", "panen lebih ringan", "tebang kayu dapat lebih banyak",
        "hasil tambang lebih mahal", "menyiram lebih ringan", "memancing lebih mudah dapat ikan"};
    int[] alatLevel = {1, 1, 1, 1, 1, 1};

    String[][] menuWarung = {
        {"nasi liwet", "60"}, {"sayur asem", "50"}, {"ikan asin sambal terasi", "70"},
        {"tempe bacem", "40"}, {"tahu gejrot", "40"}, {"bubur ayam", "50"},
        {"soto ayam", "80"}, {"rawon", "90"}, {"pecel sayur", "50"},
        {"gudeg", "80"}, {"tape singkong", "30"}, {"klepon", "30"},
        {"onde onde", "30"}, {"es dawet", "40"}, {"es cendol", "40"},
        {"wedang jahe", "30"}, {"kopi tubruk", "30"}, {"teh poci", "30"},
        {"jamu kunyit asam", "40"}, {"jamu beras kencur", "40"}
    };

    String[] namaGadis = {"Maria", "Ani", "Sari", "Dewi", "Rina"};
    String[] kerjaGadis = {"penjaga perpustakaan di alun-alun", "penjaga Toko Benih",
        "penjaga peternakan ayam", "perawat di Klinik", "penjaga Penginapan"};
    String[] sukaGadis = {"bunga liar", "tomat", "telur", "jamur", "susu"};
    int[] hatiGadis = new int[5];
    boolean[] bicaraGadis = new boolean[5];
    boolean[] hadiahGadis = new boolean[5];
    String[] namaMusim = {"Semi", "Panas", "Gugur", "Dingin"};
    String[] namaCuaca = {"cerah", "hujan", "badai", "salju"};

    String[][] ikanTawar = {{"ikan sepat","40"},{"ikan betok","50"},{"ikan tawes","70"},
        {"ikan mujair","80"},{"ikan nila","100"},{"ikan mas","120"},{"ikan lele","130"},
        {"ikan gabus","180"},{"ikan patin","200"},{"ikan baung","250"},{"ikan gurame","300"},
        {"ikan jelawat","500"},{"ikan belida","700"},{"ikan toman besar","900"}};
    String[][] ikanAsin = {{"ikan teri","30"},{"ikan selar","50"},{"ikan kembung","70"},
        {"ikan layur","90"},{"ikan tongkol","120"},{"ikan baronang","150"},{"ikan bawal","180"},
        {"ikan kuwe","220"},{"ikan kakap merah","280"},{"ikan tenggiri","320"},
        {"ikan kerapu","450"},{"ikan cakalang","550"},{"ikan tuna besar","900"}};

    int kali(int a, int b) {
        int hasil = 0;
        for (int i = 0; i < b; i++) hasil += a;
        return hasil;
    }

    String namaHewan(String[] daftar, int i, String jenisHewan) {
        if (daftar[i] == null || daftar[i].isEmpty()) return jenisHewan + " " + (i + 1);
        return daftar[i];
    }

    String tahapAnak() {
        if (umurAnak < 10) return "bayi";
        if (umurAnak < 20) return "anak kecil";
        if (umurAnak < 35) return "anak besar";
        return "dewasa";
    }

    void bunyi(String namaFile) {
        if (!gameAktif) return;
        try {
            int id = getResources().getIdentifier(namaFile, "raw", getPackageName());
            if (id == 0) return;
            if (pemain != null) pemain.release();
            pemain = MediaPlayer.create(this, id);
            if (pemain != null) {
                float v = volEfek / 100f;
                pemain.setVolume(v, v);
                pemain.start();
            }
        } catch (Exception e) { }
    }

    void suasana(String namaFile) {
        if (namaFile.equals(suasanaSekarang)) return;
        suasanaSekarang = namaFile;
        suasanaTerakhir = namaFile;
        if (!gameAktif) { suasanaSekarang = ""; return; }
        try {
            if (suasanaPemain != null) { suasanaPemain.release(); suasanaPemain = null; }
            int id = getResources().getIdentifier(namaFile, "raw", getPackageName());
            if (id == 0) return;
            suasanaPemain = MediaPlayer.create(this, id);
            if (suasanaPemain != null) {
                suasanaPemain.setLooping(true);
                float v = volSuasana / 100f;
                suasanaPemain.setVolume(v, v);
                suasanaPemain.start();
            }
        } catch (Exception e) { }
    }

    void matikanSemuaSuara() {
        if (tts != null) tts.stop();
        try {
            if (pemain != null) { pemain.release(); pemain = null; }
        } catch (Exception e) { }
        try {
            if (suasanaPemain != null) { suasanaPemain.release(); suasanaPemain = null; }
        } catch (Exception e) { }
        suasanaSekarang = "";
    }

    String waktu() {
        return "Jam " + jam + (menit == 0 ? " tepat" : " lewat " + menit + " menit");
    }

    String statusSingkat() {
        return "Tahun " + tahun + ", musim " + namaMusim[musim] + ", tanggal " + tanggal +
            ". Cuaca " + namaCuaca[cuaca] + ". " + waktu() + ". Uang " + uang +
            ". Stamina " + stamina + ".";
    }

    String warnaHati(int h) {
        if (h < 5) return "hitam";
        if (h < 10) return "ungu";
        if (h < 20) return "biru";
        if (h < 30) return "hijau";
        if (h < 40) return "kuning";
        if (h < 50) return "oranye";
        return "merah";
    }

    void bicara(String s) {
        teks.setText(s);
        if (!ttsSiap || !gameAktif) return;
        StringBuilder baru = new StringBuilder();
        for (String kalimat : s.split("[.] ")) {
            String k = kalimat.trim();
            if (k.isEmpty()) continue;
            if (sudahDiucap.contains(k)) continue;
            sudahDiucap.add(k);
            baru.append(k).append(". ");
        }
        if (baru.length() == 0) return;
        Bundle par = new Bundle();
        par.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volTts / 100f);
        tts.speak(baru.toString(), TextToSpeech.QUEUE_FLUSH, par, "game");
    }

    void menu(String narasi, Object[][] item) {
        menuBox.removeAllViews();
        for (Object[] it : item) {
            Button b = new Button(this);
            b.setText((String) it[0]);
            b.setTextSize(21);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 165);
            p.setMargins(15, 10, 15, 10);
            b.setLayoutParams(p);
            Runnable aksi = (Runnable) it[1];
            String label = (String) it[0];
            b.setOnClickListener(v -> {
                if (label.startsWith("KEMBALI") || label.startsWith("KELUAR"))
                    bunyi("suarakembali");
                else bunyi("klik");
                aksi.run();
            });
            menuBox.addView(b);
        }
        bicara(narasi);
    }

    boolean kerja(int menitKerja, int staminaKerja) {
        if (stamina < staminaKerja) {
            bicara("Stamina tidak cukup. Pulang dan tidur, atau makan dari tas.");
            return false;
        }
        stamina -= staminaKerja;
        menit += menitKerja;
        while (menit >= 60) { menit -= 60; jam++; }
        if (jam == 17 && menit == 0 && kotak > 0) {
            uang += nilaiKotak;
            bicara("Jam 5 sore. Kotak pengiriman diambil. Dapat uang " + nilaiKotak + ".");
            kotak = 0; nilaiKotak = 0;
        }
        if (jam >= 22) { bicara("Sudah jam 10 malam. Kamu pulang dan tidur."); tidur(); return false; }
        return true;
    }

    void pengaturan() {
        sudahDiucap.clear();
        menu("Menu pengaturan di dalam rumah. Volume backsound " + volSuasana +
            ", volume efek " + volEfek + ", volume narator " + volTts +
            ", kecepatan narator " + kecepatanTts + ". Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu kembali ke dalam rumah.")},
                {"UBAH NAMA PEMAIN, GADIS, DAN BAYI", (Runnable) this::menuNama},
                {"VOLUME BACKSOUND", (Runnable) () -> aturNilai("Volume backsound",
                    () -> volSuasana, v -> { volSuasana = v; terapkanVolume(); })},
                {"VOLUME EFEK SUARA", (Runnable) () -> aturNilai("Volume efek suara",
                    () -> volEfek, v -> volEfek = v)},
                {"VOLUME NARATOR TTS", (Runnable) () -> aturNilai("Volume narator",
                    () -> volTts, v -> volTts = v)},
                {"KECEPATAN NARATOR TTS", (Runnable) () -> aturNilai("Kecepatan narator",
                    () -> kecepatanTts, v -> { kecepatanTts = v; terapkanTts(); })},
                {"SIMPAN PROFIL", (Runnable) () -> {
                    simpanProfil();
                    bunyi("mengonfirmasi");
                    pengaturan();
                    bicara("Profil tersimpan. Nama pemain " + nama + ".");
                }},
                {"MUAT PROFIL", (Runnable) () -> {
                    muatProfil();
                    pengaturan();
                    bicara("Profil dimuat. Nama pemain " + nama + ".");
                }},
                {"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu kembali ke dalam rumah.")}
            });
    }

    void aturNilai(String label, IntSupplier ambil, IntConsumer ubah) {
        sudahDiucap.clear();
        int sekarang = ambil.getAsInt();
        menu(label + " sekarang " + sekarang + ". Tombol kembali ada paling atas.", new Object[][]{
            {"KEMBALI KE PENGATURAN", (Runnable) this::pengaturan},
            {"TAMBAH 10", (Runnable) () -> {
                ubah.accept(Math.min(150, sekarang + 10));
                bunyi("klik");
                aturNilai(label, ambil, ubah);
            }},
            {"KURANGI 10", (Runnable) () -> {
                ubah.accept(Math.max(0, sekarang - 10));
                bunyi("klik");
                aturNilai(label, ambil, ubah);
            }},
            {"KEMBALI KE PENGATURAN", (Runnable) this::pengaturan}
        });
    }

    void terapkanVolume() {
        if (suasanaPemain != null) {
            float v = volSuasana / 100f;
            suasanaPemain.setVolume(v, v);
        }
    }

    void terapkanTts() {
        if (tts != null) tts.setSpeechRate(kecepatanTts / 100f);
    }

    void menuNama() {
        sudahDiucap.clear();
        ArrayList<Object[]> item = new ArrayList<>();
        item.add(new Object[]{"KEMBALI KE PENGATURAN", (Runnable) this::pengaturan});
        item.add(new Object[]{"NAMA PEMAIN: " + nama.toUpperCase(),
            (Runnable) () -> ubahNama("Nama pemain", nama, v -> nama = v)});
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            item.add(new Object[]{"NAMA GADIS " + (i + 1) + ": " + namaGadis[i].toUpperCase() +
                ", " + kerjaGadis[i].toUpperCase(),
                (Runnable) () -> ubahNama("Nama gadis " + (idx + 1), namaGadis[idx], v -> {
                    if (namaGadis[idx].equals(istri)) istri = v;
                    namaGadis[idx] = v;
                })});
        }
        if (punyaBayi) {
            item.add(new Object[]{("NAMA BAYI: " + namaBayi + ", " + jenisBayi + ", " + tahapAnak()).toUpperCase(),
                (Runnable) () -> ubahNama("Nama bayi", namaBayi, v -> namaBayi = v)});
        }
        item.add(new Object[]{"KEMBALI KE PENGATURAN", (Runnable) this::pengaturan});
        menu("Pilih nama yang mau diubah. Tombol kembali ada paling atas. Nama pemain " + nama + "." +
            (punyaBayi ? " Nama bayi " + namaBayi + "." : " Belum punya bayi."),
            item.toArray(new Object[0][]));
    }

    void ubahNama(String judul, String sekarang, Consumer<String> simpan) {
        ubahNamaUmum(judul, sekarang, simpan, this::menuNama);
    }

    void ubahNamaUmum(String judul, String sekarang, Consumer<String> simpan, Runnable kembali) {
        EditText kotak = new EditText(this);
        kotak.setText(sekarang);
        kotak.setSelection(sekarang.length());
        kotak.setContentDescription(judul);
        new AlertDialog.Builder(this)
            .setTitle(judul)
            .setMessage("Ketik nama baru, lalu tekan SIMPAN")
            .setView(kotak)
            .setPositiveButton("SIMPAN", (d, w) -> {
                String baru = kotak.getText().toString().trim();
                if (!baru.isEmpty()) {
                    simpan.accept(baru);
                    simpan();
                    bunyi("konfirmasi");
                }
                sudahDiucap.clear();
                kembali.run();
                bicara(judul + " sekarang " + (baru.isEmpty() ? sekarang : baru) + ".");
            })
            .setNegativeButton("BATAL", (d, w) -> kembali.run())
            .show();
        bicara(judul + ". Nama sekarang " + sekarang + ". Ketik nama baru.");
    }

    void simpanProfil() {
        SharedPreferences.Editor e = getSharedPreferences("profil", MODE_PRIVATE).edit();
        e.putString("namaPemain", nama);
        for (int i = 0; i < 5; i++) e.putString("namaGadis" + i, namaGadis[i]);
        e.putString("namaBayi", namaBayi);
        e.putInt("volSuasana", volSuasana);
        e.putInt("volEfek", volEfek);
        e.putInt("volTts", volTts);
        e.putInt("kecepatanTts", kecepatanTts);
        e.apply();
    }

    void muatProfil() {
        SharedPreferences sp = getSharedPreferences("profil", MODE_PRIVATE);
        nama = sp.getString("namaPemain", nama);
        for (int i = 0; i < 5; i++)
            namaGadis[i] = sp.getString("namaGadis" + i, namaGadis[i]);
        namaBayi = sp.getString("namaBayi", namaBayi);
        volSuasana = sp.getInt("volSuasana", 25);
        volEfek = sp.getInt("volEfek", 100);
        volTts = sp.getInt("volTts", 100);
        kecepatanTts = sp.getInt("kecepatanTts", 100);
        terapkanVolume();
        terapkanTts();
    }

    void menuUtama() {
        suasana("amb_menu");
        bunyi("buka_menu");
        sudahDiucap.clear();
        menu("Selamat datang di Desa Harmoni. Game pertanian audio. Menu utama. Pengaturan ada di dalam rumah.",
            new Object[][]{
                {"MULAI BARU", (Runnable) this::mulaiBaru},
                {"LANJUTKAN", (Runnable) this::muat},
                {"CARA BERMAIN", (Runnable) () -> menu(
                    "Masuk perkebunan, di dalamnya pilih kebun atau sawah. Kebun untuk sayur mayur buah dan biji-bijian, sawah khusus padi, beli sawah dan kebun di Juragan. Hewan yang dibeli otomatis masuk kandang satu-satu dan bisa diberi nama. Anak ayam menetas di kandang dan tumbuh sendiri. Di rumah ada kamar mandi. Istri bisa memasak dan ngomong kalau bahan kurang. Bayi tumbuh jadi dewasa dan membantu di kebun. Di semua tempat, tombol kembali dan keluar ada paling atas.",
                    new Object[][]{{"KEMBALI", (Runnable) this::menuUtama}})},
                {"KELUAR APLIKASI", (Runnable) this::tanyaKeluar}
            });
    }

    void tanyaKeluar() {
        menu("Apakah kamu yakin ingin keluar aplikasi? Permainan disimpan otomatis.",
            new Object[][]{
                {"TIDAK, KEMBALI MAIN", (Runnable) this::menuUtama},
                {"YA, KELUAR APLIKASI", (Runnable) () -> {
                    if (dimulai) simpan();
                    simpanProfil();
                    gameAktif = false;
                    matikanSemuaSuara();
                    if (tts != null) tts.shutdown();
                    finishAndRemoveTask(); System.exit(0);
                }}
            });
    }

    @Override public void onBackPressed() { tanyaKeluar(); }

    void mulaiBaru() {
        dimulai = true; istri = "";
        sudahDiucap.clear();
        hari = 1; tanggal = 1; musim = 0; tahun = 1; jam = 6; menit = 0;
        uang = 1000000; stamina = 100; cuaca = 0; umpan = 5; nilaiIkan = 0;
        makananWarung = 0; permata = 0; nilaiTambang = 0;
        ibadahHariIni = false; rumahBesar = false; menikah = false; punyaBuluBiru = false;
        kulkas = false; tvBesar = false; mejaMakan = false;
        lemariBesar = false; kasurBesar = false; dapurBesar = false;
        sudahMandi = false;
        istriHamil = false; punyaBayi = false; hariMulaiHamil = -1; umurAnak = 0;
        namaBayi = "Bayi"; jenisBayi = ""; hariMenikah = -1;
        jumlahKebun = 6; jumlahSawah = 0; diSawah = false; petak = 0;
        tanaman = new int[24]; jenis = new int[24]; disiram = new boolean[24];
        benih = new int[21]; benih[1] = 9; benih[12] = 6;
        tasSayur = new int[21];
        kotak = 0; nilaiKotak = 0;
        telur = 0; susu = 0; wol = 0; ikan = 0; jamur = 0; bunga = 0;
        kolamIkan = 0; kolamNilai = 0;
        kayu = 0; bijih = 0; masakan = 0;
        alatLevel = new int[]{1, 1, 1, 1, 1, 1};
        ayam = 1; anakAyam = 0; telurSarang = 1; pakanAyam = 10; hatiAyam = 0; tetasHari = -1;
        namaAyam = new String[30]; namaAyam[0] = "Ayam 1";
        namaAnakAyam = new String[30]; umurAnakAyam = new int[30];
        sapi = 1; domba = 0; pakanTernak = 20; hatiSapi = 0;
        namaSapi = new String[30]; namaSapi[0] = "Sapi 1";
        namaKambing = new String[30];
        sudahPerahSapi = new boolean[30]; wolHariKambing = new int[30];
        hatiGadis = new int[5];
        menu("Baik, " + nama + ". Kamu mewarisi perkebunan kakekmu. Modal awal kamu 1000000. Di kandang sudah ada Ayam 1 dan Sapi 1. Sawah khusus padi bisa dibeli di Juragan.",
            new Object[][]{{"MULAI HARI PERTAMA", (Runnable) () -> bangunPagi("")}});
    }

    void bangunPagi(String kabar) {
        dimulai = true;
        sudahDiucap.clear();
        bunyi("jinggel_pagi");
        suasana(cuaca == 1 || cuaca == 2 ? "hujan" : "amb_menu");
        String s = kabar + "Selamat pagi, " + nama + ". " + statusSingkat() + " Kamu ada di dalam rumah.";
        if (menikah) s += " Istrimu " + istri + " berada di rumah dan menyapamu.";
        if (istriHamil) s += " Kandungan " + istri + " sudah " + (hari - hariMulaiHamil) + " hari.";
        if (punyaBayi) s += " Anakmu " + namaBayi + " ada di rumah, sekarang " + tahapAnak() + ", umur " + umurAnak + " hari.";
        if (tanggal == 8) s += " Hari ini Festival Desa di alun-alun.";
        if (cuaca == 2) s += " Badai besar, tidak bisa keluar rumah hari ini.";
        rumah(s);
    }

    String perabotRumah() {
        String s = "Di dalam rumah ada kamar tidur, dapur" + (dapurBesar ? " besar" : " kecil") +
            ", kamar mandi, kasur" + (kasurBesar ? " besar" : "") +
            ", meja" + (mejaMakan ? " makan" : "") + ", TV" + (tvBesar ? " besar" : " kecil") +
            ", lemari" + (lemariBesar ? " besar" : "");
        if (kulkas) s += ", kulkas";
        return s + ".";
    }

    void rumah(String narasi) {
        ArrayList<Object[]> item = new ArrayList<>();
        item.add(new Object[]{"KELUAR RUMAH", (Runnable) () -> {
            if (cuaca == 2) { rumah("Badai besar, tidak bisa keluar."); return; }
            bunyi("buka_pintu");
            halaman("Kamu membuka pintu dan keluar rumah. Anjingmu berlari mengelilingimu. Kamu ada di halaman.");
        }});
        if (menikah) item.add(new Object[]{("ISTRIKU " + istri).toUpperCase(), (Runnable) this::menuIstri});
        if (punyaBayi) item.add(new Object[]{("ANAKKU " + namaBayi + ", " + tahapAnak()).toUpperCase(), (Runnable) this::menuAnak});
        item.add(new Object[]{"KAMAR MANDI", (Runnable) this::kamarMandi});
        item.add(new Object[]{"PENGATURAN", (Runnable) this::pengaturan});
        item.add(new Object[]{"DAPUR, MEMASAK", (Runnable) this::memasak});
        item.add(new Object[]{"TV, RAMALAN CUACA", (Runnable) () -> {
            if (!kerja(10, 0)) return;
            String besok = musim == 3 ? "salju" : acak.nextInt(10) < 6 ? "cerah" : "hujan";
            rumah("Kamu menonton TV. Ramalan cuaca besok: " + besok + ". " + waktu() + ".");
        }});
        item.add(new Object[]{"LEMARI, LIHAT BARANG", (Runnable) this::lihatTas});
        item.add(new Object[]{"TAS, KELUARKAN BARANG", (Runnable) this::lihatTas});
        item.add(new Object[]{"STATUS", (Runnable) () -> rumah(statusSingkat())});
        item.add(new Object[]{"KASUR, TIDUR", (Runnable) this::tidur});
        item.add(new Object[]{"KELUAR APLIKASI", (Runnable) this::tanyaKeluar});
        menu(narasi + " " + perabotRumah(), item.toArray(new Object[0][]));
    }

    void kamarMandi() {
        sudahDiucap.clear();
        menu("Kamu ada di kamar mandi. Ada bak air, gayung, sabun, sikat gigi, dan jamban. " +
            (sudahMandi ? "Kamu sudah mandi hari ini, badanmu segar." : "Kamu belum mandi hari ini.") +
            " Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu keluar kamar mandi, kembali ke dalam rumah.")},
                {"MANDI", (Runnable) () -> {
                    if (!kerja(20, 0)) return;
                    bunyi("siram");
                    if (!sudahMandi) {
                        sudahMandi = true;
                        stamina = Math.min(120, stamina + 10);
                        rumah("Kamu mandi pakai gayung dan sabun. Badan segar dan wangi. Stamina sekarang " + stamina + ". " + waktu() + ".");
                    } else rumah("Kamu mandi lagi, badan makin segar. " + waktu() + ".");
                }},
                {"CUCI MUKA DAN SIKAT GIGI", (Runnable) () -> {
                    if (!kerja(10, 0)) return;
                    bunyi("siram");
                    kamarMandi();
                    bicara("Kamu cuci muka dan sikat gigi. Mulut terasa bersih.");
                }},
                {"BUANG AIR", (Runnable) () -> {
                    if (!kerja(10, 0)) return;
                    kamarMandi();
                    bicara("Kamu buang air di jamban, lalu menyiramnya sampai bersih.");
                }},
                {"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu keluar kamar mandi, kembali ke dalam rumah.")}
            });
    }

    void menuIstri() {
        sudahDiucap.clear();
        String status = istriHamil ? " Dia sedang hamil, kandungan sudah " + (hari - hariMulaiHamil) +
            " hari, lahir dalam " + Math.max(0, 20 - (hari - hariMulaiHamil)) + " hari lagi." :
            punyaBayi ? " Dia merawat " + namaBayi + " di rumah." : "";
        menu("Istrimu " + istri + " berada di rumah bersamamu." + status + " Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu ada di dalam rumah bersama " + istri + ".")},
                {"BICARA DENGAN " + istri.toUpperCase(), (Runnable) () -> {
                    menuIstri();
                    bicara(istri + " berkata: Pagi, " + nama + ". Hati-hati kerja di kebun ya. " +
                        (istriHamil ? "Perutku makin besar, doakan bayinya sehat." :
                         punyaBayi ? namaBayi + " tadi sudah makan, sekarang main di rumah." :
                         "Nanti aku masak untuk kita."));
                }},
                {"MINTA ISTRI MEMASAK", (Runnable) this::istriMemasak},
                {"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu ada di dalam rumah bersama " + istri + ".")}
            });
    }

    void istriMemasak() {
        if (!menikah) { rumah("Kamu belum punya istri."); return; }
        if (telur > 0 && susu > 0) {
            if (!kerja(10, 0)) return;
            telur--; susu--; masakan++;
            bunyi("konfirmasi");
            rumah(istri + " memasak telur dan susu di dapur. Jadi 1 masakan. Masakan sekarang " + masakan + ".");
        } else if (ikan > 0) {
            if (!kerja(10, 0)) return;
            ikan--; nilaiIkan = Math.max(0, nilaiIkan - 100); masakan++;
            bunyi("konfirmasi");
            rumah(istri + " memasak ikan bakar di dapur. Masakan sekarang " + masakan + ".");
        } else if (jamur > 0) {
            if (!kerja(10, 0)) return;
            jamur--; masakan++;
            bunyi("konfirmasi");
            rumah(istri + " memasak tumis jamur di dapur. Masakan sekarang " + masakan + ".");
        } else {
            rumah(istri + " berkata: Bahan di dapur kurang, " + nama +
                ". Telur " + telur + ", susu " + susu + ", ikan " + ikan + ", jamur " + jamur +
                ". Tolong ambil telur dari kandang ayam, perah susu sapi, memancing, atau ambil jamur di hutan dulu ya.");
        }
    }

    void menuAnak() {
        sudahDiucap.clear();
        String tahap = tahapAnak();
        menu("Anakmu " + namaBayi + ", " + jenisBayi + ", sekarang " + tahap + ", umur " + umurAnak + " hari. Dia ada di rumah bersamamu" +
            (menikah ? " dan " + istri : "") + ". Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu ada di dalam rumah bersama keluarga.")},
                {"BICARA DENGAN " + namaBayi.toUpperCase(), (Runnable) () -> {
                    menuAnak();
                    if (tahap.equals("bayi")) bicara(namaBayi + " tertawa dan mengoceh di gendonganmu.");
                    else if (tahap.equals("anak kecil")) bicara(namaBayi + " berkata: Ayah, main yuk.");
                    else if (tahap.equals("anak besar")) bicara(namaBayi + " berkata: Ayah, aku mau bantu di kebun.");
                    else bicara(namaBayi + " berkata: Ayah, biar aku bantu menyiram kebun dan sawah hari ini.");
                }},
                {"GENDONG ATAU ELUS " + namaBayi.toUpperCase(), (Runnable) () -> {
                    menuAnak();
                    bicara("Kamu menggendong dan mengelus " + namaBayi + ". Dia senang sekali.");
                }},
                {"MINTA BANTU DI KEBUN", (Runnable) () -> {
                    if (!tahap.equals("dewasa") && !tahap.equals("anak besar")) {
                        menuAnak();
                        bicara(namaBayi + " masih " + tahap + ", belum bisa bekerja membantu di kebun. Tunggu sampai anak besar atau dewasa.");
                        return;
                    }
                    int disiramAnak = 0;
                    for (int i = 0; i < 24; i++) {
                        if (tanaman[i] >= 2 && tanaman[i] <= 4 && !disiram[i]) {
                            disiram[i] = true; disiramAnak++;
                        }
                    }
                    bunyi("siram");
                    rumah(namaBayi + " bekerja membantu di kebun dan sawah, menyiram " + disiramAnak + " tanaman. Pekerjaanmu jadi ringan.");
                }},
                {"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu ada di dalam rumah bersama keluarga.")}
            });
    }

    void memasak() {
        sudahDiucap.clear();
        ArrayList<Object[]> item = new ArrayList<>();
        item.add(new Object[]{"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu ada di dalam rumah.")});
        if (menikah) item.add(new Object[]{("MINTA " + istri + " MEMASAK").toUpperCase(), (Runnable) this::istriMemasak});
        item.add(new Object[]{"MASAK TELUR DAN SUSU", (Runnable) () -> {
            if (telur > 0 && susu > 0 && kerja(30, 5)) {
                telur--; susu--; masakan++; bunyi("konfirmasi");
                rumah("Jadi 1 masakan. Masakan sekarang " + masakan + ".");
            } else rumah("Butuh 1 telur dan 1 susu.");
        }});
        item.add(new Object[]{"MASAK IKAN BAKAR", (Runnable) () -> {
            if (ikan > 0 && kerja(30, 5)) {
                ikan--; nilaiIkan = Math.max(0, nilaiIkan - 100); masakan++; bunyi("konfirmasi");
                rumah("Ikan bakar jadi. Masakan sekarang " + masakan + ".");
            } else rumah("Tidak punya ikan. Memancing dulu, atau ambil dari kolam ikan.");
        }});
        item.add(new Object[]{"MASAK JAMUR", (Runnable) () -> {
            if (jamur > 0 && kerja(30, 5)) {
                jamur--; masakan++; bunyi("konfirmasi");
                rumah("Tumis jamur jadi. Masakan sekarang " + masakan + ".");
            } else rumah("Tidak punya jamur. Ambil di hutan.");
        }});
        item.add(new Object[]{"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu ada di dalam rumah.")});
        menu("Kamu ada di dapur" + (dapurBesar ? " besar" : " kecil") + ". Telur " + telur +
            ", susu " + susu + ", ikan " + ikan + ", jamur " + jamur + ". Masakan jadi " + masakan + "." +
            (menikah ? " Istrimu " + istri + " juga bisa memasak di sini." : "") +
            " Tombol kembali ada paling atas.",
            item.toArray(new Object[0][]));
    }

    void lihatTas() {
        sudahDiucap.clear();
        bunyi("buka_menu");
        menu("Kamu membuka tas. Uang " + uang + ", stamina " + stamina +
            ". Masakan " + masakan + ", makanan warung " + makananWarung +
            ", telur " + telur + ", susu " + susu + ", ikan " + ikan +
            ", jamur " + jamur + ". Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE HALAMAN", (Runnable) () -> halaman("Kamu menutup tas, kembali ke halaman.")},
                {"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu menutup tas, kembali ke dalam rumah.")},
                {"LIHAT ISI TAS LENGKAP", (Runnable) this::isiTasLengkap},
                {"MAKAN MASAKAN", (Runnable) () -> makanDariTas("masakan")},
                {"MAKAN MAKANAN WARUNG", (Runnable) () -> makanDariTas("warung")},
                {"MAKAN TELUR REBUS", (Runnable) () -> makanDariTas("telur")},
                {"MINUM SUSU", (Runnable) () -> makanDariTas("susu")},
                {"MAKAN IKAN", (Runnable) () -> makanDariTas("ikan")},
                {"MAKAN JAMUR", (Runnable) () -> makanDariTas("jamur")},
                {"KELUARKAN KE KOTAK PENGIRIMAN", (Runnable) this::kotakMenu},
                {"KEMBALI KE HALAMAN", (Runnable) () -> halaman("Kamu menutup tas, kembali ke halaman.")},
                {"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu menutup tas, kembali ke dalam rumah.")}
            });
    }

    void isiTasLengkap() {
        sudahDiucap.clear();
        StringBuilder sb = new StringBuilder("Isi tas lengkap. Benih: ");
        boolean adaBenih = false;
        for (int i = 1; i < 21; i++)
            if (benih[i] > 0) { sb.append(namaTanaman[i]).append(" ").append(benih[i]).append(", "); adaBenih = true; }
        if (!adaBenih) sb.append("tidak ada, ");
        sb.append("Hasil panen: ");
        boolean adaPanen = false;
        for (int i = 1; i < 21; i++)
            if (tasSayur[i] > 0) { sb.append(namaTanaman[i]).append(" ").append(tasSayur[i]).append(", "); adaPanen = true; }
        if (!adaPanen) sb.append("tidak ada, ");
        sb.append("Telur ").append(telur).append(", susu ").append(susu)
          .append(", wol ").append(wol).append(", ikan ").append(ikan)
          .append(" nilainya ").append(nilaiIkan)
          .append(", ikan di kolam ").append(kolamIkan).append(" dari 150")
          .append(", umpan ").append(umpan).append(", jamur ").append(jamur)
          .append(", bunga ").append(bunga).append(", kayu ").append(kayu)
          .append(", bijih ").append(bijih).append(", permata ").append(permata)
          .append(", masakan ").append(masakan)
          .append(", makanan warung ").append(makananWarung)
          .append(". Tombol kembali ada paling atas.");
        menu(sb.toString(), new Object[][]{
            {"KEMBALI KE MENU TAS", (Runnable) this::lihatTas},
            {"KEMBALI KE HALAMAN", (Runnable) () -> halaman("Kamu menutup tas, kembali ke halaman.")},
            {"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu menutup tas, kembali ke dalam rumah.")}
        });
    }

    void makanDariTas(String apa) {
        int tambah = 0;
        if (apa.equals("masakan") && masakan > 0) { masakan--; tambah = 40; }
        else if (apa.equals("warung") && makananWarung > 0) { makananWarung--; tambah = 35; }
        else if (apa.equals("telur") && telur > 0) { telur--; tambah = 15; }
        else if (apa.equals("susu") && susu > 0) { susu--; tambah = 15; }
        else if (apa.equals("ikan") && ikan > 0) { ikan--; nilaiIkan = Math.max(0, nilaiIkan - 100); tambah = 25; }
        else if (apa.equals("jamur") && jamur > 0) { jamur--; tambah = 10; }
        sudahDiucap.clear();
        if (tambah == 0) {
            lihatTas();
            bicara("Kamu tidak punya " + apa + " di tas. Pilih lagi, atau kembali di tombol paling atas.");
            return;
        }
        stamina = Math.min(120, stamina + tambah);
        bunyi("pilih_item");
        menu("Kamu mengeluarkan " + apa + " dari tas dan memakannya. Stamina bertambah " + tambah + ", sekarang " + stamina + ". Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE HALAMAN", (Runnable) () -> halaman("Kamu menutup tas, kembali ke halaman.")},
                {"KEMBALI KE DALAM RUMAH", (Runnable) () -> rumah("Kamu menutup tas, kembali ke dalam rumah.")},
                {"LIHAT TAS LAGI", (Runnable) this::lihatTas}
            });
    }

    void halaman(String narasi) {
        suasana(cuaca == 1 || cuaca == 2 ? "hujan" : "amb_menu");
        sudahDiucap.clear();
        menu(narasi, new Object[][]{
            {"MASUK RUMAH", (Runnable) () -> {
                bunyi("langkah_kaki_masuk_rumah");
                rumah("Kamu masuk rumah dan menutup pintu.");
            }},
            {"PERGI KE PERKEBUNAN", (Runnable) () -> menuPerkebunan("Kamu sampai di perkebunan. Di sini ada kebun dan sawah jadi satu.")},
            {"KOLAM IKAN", (Runnable) () -> kolamMenu("Kamu ada di kolam ikan di samping rumah.")},
            {"KOTAK PENGIRIMAN", (Runnable) this::kotakMenu},
            {"TAS, KELUARKAN BARANG", (Runnable) this::lihatTas},
            {"PETERNAKAN AYAM", (Runnable) () -> {
                bunyi("langkah_kaki_kekandang");
                kandangAyam("Kamu masuk kandang ayam.");
            }},
            {"PETERNAKAN SAPI DAN KAMBING", (Runnable) () -> {
                bunyi("langkah_kaki_kekandang");
                kandangSapi("Kamu masuk kandang sapi dan kambing.");
            }},
            {"ELUS ANJING", (Runnable) () -> { bunyi("anjing"); halaman("Anjingmu senang, ekornya bergoyang."); }},
            {"NAIK KUDA KE DESA", (Runnable) () -> {
                if (kerja(10, 0)) { bunyi("kuda"); desa("Kamu menunggang kuda ke desa."); }
            }},
            {"PERGI KE DESA ATAU HUTAN", (Runnable) this::persimpangan},
            {"STATUS", (Runnable) () -> halaman(statusSingkat() + " Petak kebun " + jumlahKebun + ", petak sawah " + jumlahSawah + ", ayam " + ayam + ", anak ayam " + anakAyam + ", sapi " + sapi + ", kambing " + domba + ".")},
            {"MASUK RUMAH", (Runnable) () -> {
                bunyi("langkah_kaki_masuk_rumah");
                rumah("Kamu masuk rumah dan menutup pintu.");
            }}
        });
    }

    void menuPerkebunan(String narasi) {
        sudahDiucap.clear();
        menu(narasi + " Kebunmu " + jumlahKebun + " petak untuk sayur mayur buah dan biji-bijian. Sawahmu " +
            jumlahSawah + " petak khusus menanam padi. Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE HALAMAN", (Runnable) () -> halaman("Kamu kembali ke halaman.")},
                {"KEBUN", (Runnable) () -> {
                    diSawah = false; petak = 0;
                    lahan("Kamu ada di kebun sayur mayur buah dan biji-bijian. Ada " + jumlahKebun + " petak kebun. " + isiPetak());
                }},
                {"SAWAH", (Runnable) () -> {
                    if (jumlahSawah == 0) {
                        menuPerkebunan("Kamu belum punya sawah. Beli sawah di Juragan, sawah khusus menanam padi.");
                        return;
                    }
                    diSawah = true; petak = 0;
                    lahan("Kamu ada di sawahmu, khusus menanam padi. Ada " + jumlahSawah + " petak sawah. " + isiPetak());
                }},
                {"KEMBALI KE HALAMAN", (Runnable) () -> halaman("Kamu kembali ke halaman.")}
            });
    }

    void kolamMenu(String narasi) {
        suasana(cuaca == 1 || cuaca == 2 ? "hujan" : "sungai");
        sudahDiucap.clear();
        menu(narasi + " Kolam berisi " + kolamIkan + " ikan dari muatan 150, nilainya " + kolamNilai +
            ". Ikan di tas " + ikan + ", nilainya " + nilaiIkan + ". Ambil dan taruh bisa per biji. Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE HALAMAN", (Runnable) () -> halaman("Kamu kembali ke halaman.")},
                {"AMBIL 1 IKAN DARI KOLAM", (Runnable) () -> ambilKolam(1)},
                {"AMBIL 10 IKAN DARI KOLAM", (Runnable) () -> ambilKolam(10)},
                {"AMBIL SEMUA IKAN DARI KOLAM", (Runnable) () -> ambilKolam(kolamIkan)},
                {"TARUH 1 IKAN KE KOLAM", (Runnable) () -> taruhKolam(1)},
                {"TARUH 10 IKAN KE KOLAM", (Runnable) () -> taruhKolam(10)},
                {"TARUH SEMUA IKAN KE KOLAM", (Runnable) () -> taruhKolam(ikan)},
                {"KEMBALI KE HALAMAN", (Runnable) () -> halaman("Kamu kembali ke halaman.")}
            });
    }

    void taruhKolam(int mau) {
        if (ikan == 0) { kolamMenu("Tidak ada ikan di tas. Memancing dulu di sungai atau laut."); return; }
        int ruang = 150 - kolamIkan;
        if (ruang <= 0) { kolamMenu("Kolam sudah penuh, 150 ikan. Ambil dulu sebagian."); return; }
        int n = Math.min(Math.min(mau, ikan), ruang);
        int nilai = kali(nilaiIkan, n) / ikan;
        ikan -= n; nilaiIkan -= nilai;
        kolamIkan += n; kolamNilai += nilai;
        bunyi("siram");
        kolamMenu("Kamu menaruh " + n + " ikan ke kolam. Pilih lagi.");
    }

    void ambilKolam(int mau) {
        if (kolamIkan == 0) { kolamMenu("Kolam kosong, belum ada ikan."); return; }
        int n = Math.min(mau, kolamIkan);
        int nilai = kali(kolamNilai, n) / kolamIkan;
        kolamIkan -= n; kolamNilai -= nilai;
        ikan += n; nilaiIkan += nilai;
        bunyi("tarik_pancing");
        kolamMenu("Kamu mengambil " + n + " ikan dari kolam, masuk tas. Pilih lagi.");
    }

    int totalSayur() {
        int t = 0;
        for (int i = 1; i < 21; i++) t += tasSayur[i];
        return t;
    }

    int nilaiSayur() {
        int t = 0;
        for (int i = 1; i < 21; i++) t += kali(tasSayur[i], hargaJual[i]);
        return t;
    }

    void kotakMenu() {
        sudahDiucap.clear();
        int total = totalSayur() + telur + susu + wol + ikan + jamur + permata;
        int nilaiSemua = nilaiSayur() + kali(telur, 50) + kali(susu, 100) + kali(wol, 300) +
            nilaiIkan + kali(jamur, 70) + nilaiTambang;
        menu("Kotak pengiriman berisi " + kotak + " barang senilai " + nilaiKotak +
            ". Di tas ada " + total + " barang senilai " + nilaiSemua +
            ". Jual ke Juragan harganya lebih tinggi. Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE HALAMAN", (Runnable) () -> halaman("Kamu ada di halaman.")},
                {"KEMBALI KE MENU TAS", (Runnable) this::lihatTas},
                {"MASUKKAN SEMUA", (Runnable) () -> {
                    kotak += total; nilaiKotak += nilaiSemua;
                    tasSayur = new int[21];
                    telur = 0; susu = 0; wol = 0;
                    ikan = 0; nilaiIkan = 0; jamur = 0; permata = 0; nilaiTambang = 0;
                    bunyi("mengonfirmasi");
                    halaman("Semua barang masuk kotak, nilainya " + nilaiSemua + ".");
                }},
                {"MASUKKAN IKAN SAJA", (Runnable) () -> {
                    if (ikan == 0) { kotakMenu(); return; }
                    kotak += ikan; nilaiKotak += nilaiIkan;
                    int n = ikan, v = nilaiIkan; ikan = 0; nilaiIkan = 0;
                    halaman(n + " ikan masuk kotak, nilainya " + v + ".");
                }},
                {"MASUKKAN HASIL TAMBANG SAJA", (Runnable) () -> {
                    if (permata == 0 && nilaiTambang == 0) { kotakMenu(); return; }
                    kotak += permata; nilaiKotak += nilaiTambang;
                    int v = nilaiTambang; permata = 0; nilaiTambang = 0;
                    halaman("Hasil tambang masuk kotak, nilainya " + v + ".");
                }},
                {"MASUKKAN HASIL PANEN SAJA", (Runnable) () -> {
                    int n = totalSayur(), v = nilaiSayur();
                    kotak += n; nilaiKotak += v;
                    tasSayur = new int[21];
                    halaman(n + " hasil panen masuk kotak, nilainya " + v + ".");
                }},
                {"KEMBALI KE HALAMAN", (Runnable) () -> halaman("Kamu ada di halaman.")}
            });
    }

    int petakAsli() {
        return (diSawah ? 12 : 0) + petak;
    }

    int jumlahPetak() {
        return diSawah ? jumlahSawah : jumlahKebun;
    }

    String isiPetak() {
        int a = petakAsli();
        int t = tanaman[a];
        String s = (diSawah ? "Sawah petak " : "Kebun petak ") + (petak + 1) + ", ";
        if (t == 0) s += "rumput kosong.";
        else if (t == 1) s += "tanah sudah dicangkul.";
        else if (t == 2) s += "benih " + namaTanaman[jenis[a]] + ".";
        else if (t == 3) s += "tunas " + namaTanaman[jenis[a]] + ".";
        else if (t == 4) s += "daun " + namaTanaman[jenis[a]] + ".";
        else s += namaTanaman[jenis[a]] + " siap panen.";
        if (t >= 2 && t <= 4) s += (disiram[a] || cuaca == 1) ? " Tanah basah." : " Belum disiram.";
        return s;
    }

    void lahan(String narasi) {
        suasana(cuaca == 1 || cuaca == 2 ? "hujan" : "amb_menu");
        sudahDiucap.clear();
        int jumlah = jumlahPetak();
        menu(narasi + " Tombol kembali ada paling atas.", new Object[][]{
            {"KEMBALI KE PERKEBUNAN", (Runnable) () -> menuPerkebunan("Kamu kembali ke perkebunan, pilih kebun atau sawah.")},
            {"KEMBALI KE HALAMAN", (Runnable) () -> halaman("Kamu kembali ke halaman.")},
            {"PETAK SEBELUMNYA", (Runnable) () -> { petak = (petak + jumlah - 1) % jumlah; lahan(isiPetak()); }},
            {"PETAK BERIKUTNYA", (Runnable) () -> { petak = (petak + 1) % jumlah; lahan(isiPetak()); }},
            {"AKSI DI PETAK INI", (Runnable) this::aksiPetak},
            {"LIHAT SEMUA PETAK", (Runnable) () -> {
                StringBuilder sb = new StringBuilder();
                int lama = petak;
                for (int i = 0; i < jumlah; i++) { petak = i; sb.append(isiPetak()).append(" "); }
                petak = lama;
                lahan(sb.toString());
            }},
            {"KEMBALI KE PERKEBUNAN", (Runnable) () -> menuPerkebunan("Kamu kembali ke perkebunan, pilih kebun atau sawah.")},
            {"KEMBALI KE HALAMAN", (Runnable) () -> halaman("Kamu kembali ke halaman.")}
        });
    }

    void aksiPetak() {
        sudahDiucap.clear();
        int a = petakAsli();
        int t = tanaman[a];
        if (t == 0) {
            menu(isiPetak() + " Tombol kembali ada paling atas.", new Object[][]{
                {"KEMBALI", (Runnable) () -> lahan(isiPetak())},
                {"CANGKUL", (Runnable) () -> {
                    if (musim == 3) { lahan("Tanah tertutup salju."); return; }
                    if (kerja(10, Math.max(2, 5 - (alatLevel[0] - 1)))) {
                        tanaman[a] = 1; bunyi("mencangkul");
                        lahan(isiPetak() + " " + waktu() + ".");
                    }
                }},
                {"KEMBALI", (Runnable) () -> lahan(isiPetak())}
            });
        } else if (t == 1) {
            ArrayList<Object[]> item = new ArrayList<>();
            item.add(new Object[]{"KEMBALI", (Runnable) () -> lahan(isiPetak())});
            for (int i = 1; i < 21; i++) {
                if (diSawah && i != 12) continue;
                if (!diSawah && i == 12) continue;
                final int j = i;
                item.add(new Object[]{("TANAM " + namaTanaman[i] + ", BENIH " + benih[i] +
                    ", MUSIM " + namaMusim[musimTanaman[i]]).toUpperCase(),
                    (Runnable) () -> tanam(j)});
            }
            item.add(new Object[]{"KEMBALI", (Runnable) () -> lahan(isiPetak())});
            menu(isiPetak() + " Sekarang musim " + namaMusim[musim] + ". " +
                (diSawah ? "Sawah khusus menanam padi." : "Perkebunan untuk sayur mayur buah dan biji-bijian.") +
                " Tombol kembali ada paling atas.",
                item.toArray(new Object[0][]));
        } else if (t == 5) {
            menu(isiPetak() + " Tombol kembali ada paling atas.", new Object[][]{
                {"KEMBALI", (Runnable) () -> lahan(isiPetak())},
                {"PANEN", (Runnable) () -> {
                    if (kerja(10, Math.max(1, 3 - (alatLevel[1] - 1)))) {
                        tasSayur[jenis[a]]++;
                        String n = namaTanaman[jenis[a]];
                        tanaman[a] = 1; jenis[a] = 0; disiram[a] = false;
                        bunyi("pilih_item");
                        lahan("Panen " + n + ", masuk tas. " + isiPetak());
                    }
                }},
                {"KEMBALI", (Runnable) () -> lahan(isiPetak())}
            });
        } else {
            menu(isiPetak() + " Tombol kembali ada paling atas.", new Object[][]{
                {"KEMBALI", (Runnable) () -> lahan(isiPetak())},
                {"SIRAM", (Runnable) () -> {
                    if (disiram[a] || cuaca == 1) { lahan("Tanah sudah basah."); return; }
                    if (kerja(10, Math.max(1, 3 - (alatLevel[4] - 1)))) {
                        disiram[a] = true;
                        bunyi("siram");
                        lahan(isiPetak() + " " + waktu() + ".");
                    }
                }},
                {"KEMBALI", (Runnable) () -> lahan(isiPetak())}
            });
        }
    }

    void tanam(int j) {
        int a = petakAsli();
        sudahDiucap.clear();
        if (musim == 3) { lahan("Musim dingin, tidak bisa menanam."); return; }
        if (musimTanaman[j] != musim) {
            lahan(namaTanaman[j] + " cocoknya musim " + namaMusim[musimTanaman[j]] +
                ", sekarang musim " + namaMusim[musim] + "."); return;
        }
        if (benih[j] <= 0) { lahan("Benih " + namaTanaman[j] + " habis. Beli di Toko Benih atau di Juragan."); return; }
        if (kerja(10, 2)) {
            benih[j]--;
            tanaman[a] = 2; jenis[a] = j;
            bunyi("pilih_item");
            lahan("Menanam " + namaTanaman[j] + ". Jangan lupa disiram. " + isiPetak());
        }
    }

    String daftarAyam() {
        StringBuilder sb = new StringBuilder();
        sb.append("Di dalam kandang ada ").append(ayam).append(" ayam dewasa: ");
        for (int i = 0; i < ayam; i++) sb.append(namaHewan(namaAyam, i, "Ayam")).append(", ");
        sb.append("dan ").append(anakAyam).append(" anak ayam: ");
        for (int i = 0; i < anakAyam; i++)
            sb.append(namaHewan(namaAnakAyam, i, "Anak Ayam")).append(" umur ").append(umurAnakAyam[i]).append(" hari, ");
        sb.append("Telur di sarang ").append(telurSarang).append(", pakan ").append(pakanAyam).append(".");
        return sb.toString();
    }

    void kandangAyam(String narasi) {
        sudahDiucap.clear();
        ArrayList<Object[]> item = new ArrayList<>();
        item.add(new Object[]{"KELUAR KANDANG, KEMBALI KE HALAMAN", (Runnable) () -> {
            bunyi("langkah_kaki_keluarkandang");
            halaman("Kembali ke halaman.");
        }});
        item.add(new Object[]{"AMBIL TELUR", (Runnable) () -> {
            if (telurSarang > 0 && kerja(10, 2)) {
                telur += telurSarang; int n = telurSarang; telurSarang = 0;
                bunyi("suara_ayam_saat_diberi_makan");
                kandangAyam("Mengambil " + n + " telur. Telur di tas " + telur + ".");
            } else kandangAyam("Tidak ada telur di sarang.");
        }});
        item.add(new Object[]{"BERI MAKAN SEMUA AYAM DAN ANAK AYAM", (Runnable) () -> {
            int semua = ayam + anakAyam;
            if (ayamMakan) { kandangAyam("Ayam dan anak ayam sudah makan hari ini."); return; }
            if (pakanAyam < semua) { kandangAyam("Pakan tidak cukup untuk " + semua + " ekor."); return; }
            if (kerja(10, 3)) { pakanAyam -= semua; ayamMakan = true;
                bunyi("suara_ayam_saat_diberi_makan");
                kandangAyam("Semua ayam dan anak ayam makan senang. Pakan tersisa " + pakanAyam + "."); }
        }});
        for (int i = 0; i < ayam; i++) {
            final int idx = i;
            item.add(new Object[]{("AYAM " + (i + 1) + ": " + namaHewan(namaAyam, i, "Ayam")).toUpperCase(),
                (Runnable) () -> detailAyam(idx)});
        }
        for (int i = 0; i < anakAyam; i++) {
            final int idx = i;
            item.add(new Object[]{("ANAK AYAM " + (i + 1) + ": " + namaHewan(namaAnakAyam, i, "Anak Ayam") +
                ", UMUR " + umurAnakAyam[i] + " HARI").toUpperCase(),
                (Runnable) () -> detailAnakAyam(idx)});
        }
        item.add(new Object[]{"TETASKAN TELUR", (Runnable) () -> {
            if (telur > 0 && tetasHari < 0) { telur--; tetasHari = 3;
                kandangAyam("Telur dierami di kandang. Dalam 3 hari menetas jadi anak ayam di kandang ini."); }
            else kandangAyam(tetasHari >= 0 ? "Telur sedang dierami, menetas dalam " + tetasHari + " hari." : "Tidak punya telur untuk ditetaskan.");
        }});
        item.add(new Object[]{"KELUAR KANDANG, KEMBALI KE HALAMAN", (Runnable) () -> {
            bunyi("langkah_kaki_keluarkandang");
            halaman("Kembali ke halaman.");
        }});
        menu(narasi + " " + daftarAyam() + " Tombol keluar ada paling atas.", item.toArray(new Object[0][]));
    }

    void detailAyam(int i) {
        sudahDiucap.clear();
        String nm = namaHewan(namaAyam, i, "Ayam");
        bunyi("suara_ayam_sat_dielus");
        menu("Ini Ayam " + (i + 1) + ", namanya " + nm + ". Dia ada di dalam kandang bersamamu. Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE KANDANG AYAM", (Runnable) () -> kandangAyam("Kamu kembali melihat semua ayam di kandang.")},
                {"BERI NAMA AYAM INI", (Runnable) () -> ubahNamaUmum("Nama Ayam " + (i + 1), nm,
                    v -> namaAyam[i] = v, () -> detailAyam(i))},
                {"ELUS " + nm.toUpperCase(), (Runnable) () -> {
                    if (!ayamElus && kerja(10, 1)) { ayamElus = true; hatiAyam++;
                        bunyi("suara_ayam_sat_dielus");
                        detailAyam(i);
                        bicara(nm + " senang dielus. Hati ayam " + hatiAyam + ".");
                    } else { detailAyam(i); bicara("Sudah mengelus ayam hari ini."); }
                }},
                {"KEMBALI KE KANDANG AYAM", (Runnable) () -> kandangAyam("Kamu kembali melihat semua ayam di kandang.")}
            });
    }

    void detailAnakAyam(int i) {
        sudahDiucap.clear();
        String nm = namaHewan(namaAnakAyam, i, "Anak Ayam");
        bunyi("bayiayam");
        menu("Ini Anak Ayam " + (i + 1) + ", namanya " + nm + ", umur " + umurAnakAyam[i] +
            " hari. Dia ada di dalam kandang dan tumbuh sendiri, umur 5 hari jadi ayam dewasa. Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE KANDANG AYAM", (Runnable) () -> kandangAyam("Kamu kembali melihat semua ayam di kandang.")},
                {"BERI NAMA ANAK AYAM INI", (Runnable) () -> ubahNamaUmum("Nama Anak Ayam " + (i + 1), nm,
                    v -> namaAnakAyam[i] = v, () -> detailAnakAyam(i))},
                {"ELUS " + nm.toUpperCase(), (Runnable) () -> {
                    bunyi("bayiayam");
                    detailAnakAyam(i);
                    bicara(nm + " mencicit senang dielus.");
                }},
                {"KEMBALI KE KANDANG AYAM", (Runnable) () -> kandangAyam("Kamu kembali melihat semua ayam di kandang.")}
            });
    }

    String daftarSapiKambing() {
        StringBuilder sb = new StringBuilder();
        sb.append("Di dalam kandang ada ").append(sapi).append(" sapi: ");
        for (int i = 0; i < sapi; i++) sb.append(namaHewan(namaSapi, i, "Sapi")).append(", ");
        sb.append("dan ").append(domba).append(" kambing: ");
        for (int i = 0; i < domba; i++) sb.append(namaHewan(namaKambing, i, "Kambing")).append(", ");
        sb.append("Pakan ternak ").append(pakanTernak).append(".");
        return sb.toString();
    }

    void kandangSapi(String narasi) {
        sudahDiucap.clear();
        ArrayList<Object[]> item = new ArrayList<>();
        item.add(new Object[]{"KELUAR KANDANG, KEMBALI KE HALAMAN", (Runnable) () -> {
            bunyi("langkah_kaki_keluarkandang");
            halaman("Kembali ke halaman.");
        }});
        item.add(new Object[]{"BERI MAKAN SEMUA SAPI DAN KAMBING", (Runnable) () -> {
            if (sapiMakan) { kandangSapi("Sapi dan kambing sudah makan hari ini."); return; }
            if (pakanTernak < sapi + domba) { kandangSapi("Pakan tidak cukup."); return; }
            if (kerja(20, 5)) { pakanTernak -= (sapi + domba); sapiMakan = true;
                bunyi("suara_sapi_diberimakan");
                kandangSapi("Semua sapi dan kambing makan senang. Pakan tersisa " + pakanTernak + "."); }
        }});
        for (int i = 0; i < sapi; i++) {
            final int idx = i;
            item.add(new Object[]{("SAPI " + (i + 1) + ": " + namaHewan(namaSapi, i, "Sapi")).toUpperCase(),
                (Runnable) () -> detailSapi(idx)});
        }
        for (int i = 0; i < domba; i++) {
            final int idx = i;
            item.add(new Object[]{("KAMBING " + (i + 1) + ": " + namaHewan(namaKambing, i, "Kambing")).toUpperCase(),
                (Runnable) () -> detailKambing(idx)});
        }
        item.add(new Object[]{"KELUAR KANDANG, KEMBALI KE HALAMAN", (Runnable) () -> {
            bunyi("langkah_kaki_keluarkandang");
            halaman("Kembali ke halaman.");
        }});
        menu(narasi + " " + daftarSapiKambing() + " Tombol keluar ada paling atas.", item.toArray(new Object[0][]));
    }

    void detailSapi(int i) {
        sudahDiucap.clear();
        String nm = namaHewan(namaSapi, i, "Sapi");
        menu("Ini Sapi " + (i + 1) + ", namanya " + nm + ". Dia ada di dalam kandang bersamamu." +
            (sudahPerahSapi[i] ? " Sudah diperah hari ini." : " Belum diperah hari ini.") +
            " Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE KANDANG SAPI DAN KAMBING", (Runnable) () -> kandangSapi("Kamu kembali melihat semua sapi dan kambing di kandang.")},
                {"BERI NAMA SAPI INI", (Runnable) () -> ubahNamaUmum("Nama Sapi " + (i + 1), nm,
                    v -> namaSapi[i] = v, () -> detailSapi(i))},
                {"PERAH SUSU " + nm.toUpperCase(), (Runnable) () -> {
                    if (sudahPerahSapi[i]) { detailSapi(i); bicara(nm + " sudah diperah hari ini."); return; }
                    if (!sapiMakan) { detailSapi(i); bicara("Beri makan semua sapi dan kambing dulu."); return; }
                    if (kerja(20, 5)) { sudahPerahSapi[i] = true; susu++;
                        bunyi("suara_sapi_diberimakan");
                        detailSapi(i);
                        bicara("Memerah " + nm + ", dapat 1 susu. Susu di tas " + susu + ".");
                    }
                }},
                {"SIKAT " + nm.toUpperCase(), (Runnable) () -> {
                    if (!sapiSikat && kerja(10, 2)) { sapiSikat = true; hatiSapi++;
                        bunyi("suara_sapi_saat_disikat");
                        detailSapi(i);
                        bicara(nm + " senang disikat. Hati sapi " + hatiSapi + ".");
                    } else { detailSapi(i); bicara("Sudah menyikat sapi hari ini."); }
                }},
                {"KEMBALI KE KANDANG SAPI DAN KAMBING", (Runnable) () -> kandangSapi("Kamu kembali melihat semua sapi dan kambing di kandang.")}
            });
    }

    void detailKambing(int i) {
        sudahDiucap.clear();
        String nm = namaHewan(namaKambing, i, "Kambing");
        bunyi("kambingkecil");
        menu("Ini Kambing " + (i + 1) + ", namanya " + nm + ". Dia ada di dalam kandang bersamamu." +
            (wolHariKambing[i] > 0 ? " Wolnya tumbuh lagi dalam " + wolHariKambing[i] + " hari." : " Wolnya siap digunting.") +
            " Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE KANDANG SAPI DAN KAMBING", (Runnable) () -> kandangSapi("Kamu kembali melihat semua sapi dan kambing di kandang.")},
                {"BERI NAMA KAMBING INI", (Runnable) () -> ubahNamaUmum("Nama Kambing " + (i + 1), nm,
                    v -> namaKambing[i] = v, () -> detailKambing(i))},
                {"BERI MAKAN " + nm.toUpperCase(), (Runnable) () -> {
                    if (sapiMakan) { detailKambing(i); bicara(nm + " sudah makan bersama sapi dan kambing lain."); return; }
                    if (pakanTernak < 1) { detailKambing(i); bicara("Pakan ternak habis."); return; }
                    if (kerja(10, 2)) { pakanTernak--;
                        bunyi("kambingkecil");
                        detailKambing(i);
                        bicara(nm + " makan senang. Pakan tersisa " + pakanTernak + ".");
                    }
                }},
                {"GUNTING WOL " + nm.toUpperCase(), (Runnable) () -> {
                    if (wolHariKambing[i] > 0) { detailKambing(i);
                        bicara("Wol " + nm + " tumbuh lagi dalam " + wolHariKambing[i] + " hari."); return; }
                    if (kerja(20, 5)) { wol++; wolHariKambing[i] = 7;
                        bunyi("kambingkecil");
                        detailKambing(i);
                        bicara("Menggunting wol " + nm + ". Wol di tas " + wol + ".");
                    }
                }},
                {"ELUS " + nm.toUpperCase(), (Runnable) () -> {
                    bunyi("kambingkecil");
                    detailKambing(i);
                    bicara(nm + " mengembik senang dielus.");
                }},
                {"KEMBALI KE KANDANG SAPI DAN KAMBING", (Runnable) () -> kandangSapi("Kamu kembali melihat semua sapi dan kambing di kandang.")}
            });
    }

    void persimpangan() {
        if (!kerja(20, 2)) return;
        bunyi("langkah_kaki_kedesa");
        sudahDiucap.clear();
        menu("Di persimpangan. Kiri ke Desa. Kanan ke Hutan dan Sungai ikan air tawar. Lurus ke Laut ikan air asin. " + waktu() + ". Tombol pulang ada paling atas.",
            new Object[][]{
                {"PULANG KE HALAMAN", (Runnable) () -> {
                    bunyi("langkah_kaki_pulang_kerumah");
                    halaman("Kamu pulang ke halaman.");
                }},
                {"KE DESA", (Runnable) () -> desa("Kamu sampai di desa.")},
                {"KE HUTAN", (Runnable) () -> hutan("Kamu ada di hutan.")},
                {"KE SUNGAI, IKAN AIR TAWAR", (Runnable) () -> memancing("sungai")},
                {"KE LAUT, IKAN AIR ASIN", (Runnable) () -> memancing("laut")},
                {"PULANG KE HALAMAN", (Runnable) () -> {
                    bunyi("langkah_kaki_pulang_kerumah");
                    halaman("Kamu pulang ke halaman.");
                }}
            });
    }

    void hutan(String narasi) {
        suasana(cuaca == 1 || cuaca == 2 ? "hujan" : "hutan");
        sudahDiucap.clear();
        menu(narasi + " Tombol kembali ada paling atas.", new Object[][]{
            {"KEMBALI KE PERSIMPANGAN", (Runnable) this::persimpangan},
            {"AMBIL JAMUR DAN BUNGA", (Runnable) () -> {
                if (kerja(20, 3)) { jamur++; bunga++; bunyi("pilih_item");
                    hutan("Jamur " + jamur + ", bunga " + bunga + "."); }
            }},
            {"TEBANG KAYU", (Runnable) () -> {
                if (kerja(30, 10)) {
                    int dapat = 10 + kali(alatLevel[2] - 1, 5);
                    kayu += dapat; bunyi("tebangkayu");
                    hutan("Dapat " + dapat + " kayu. Kayu sekarang " + kayu + ".");
                }
            }},
            {"KE SUNGAI MEMANCING", (Runnable) () -> memancing("sungai")},
            {"KE TAMBANG BATU LANTAI 1 SAMPAI 10", (Runnable) this::pilihLantaiTambang},
            {"TUKANG KAYU, PERBESAR RUMAH", (Runnable) () -> {
                if (rumahBesar) hutan("Rumah sudah besar.");
                else if (uang >= 2000 && kayu >= 100) {
                    uang -= 2000; kayu -= 100; rumahBesar = true; dapurBesar = true;
                    bunyi("naiklevel");
                    hutan("Rumah diperbesar, dapur jadi besar.");
                } else hutan("Butuh uang 2000 dan kayu 100. Uang " + uang + ", kayu " + kayu + ".");
            }},
            {"KEMBALI KE PERSIMPANGAN", (Runnable) this::persimpangan}
        });
    }

    void pilihLantaiTambang() {
        sudahDiucap.clear();
        menu("Kamu ada di mulut tambang batu di belakang air terjun. Pilih lantai 1 sampai 10. Lantai 1 sampai 3 tembaga, 4 sampai 6 perak, 7 sampai 8 emas, 9 permata, 10 berlian. Stamina kamu " + stamina + ". Tombol keluar ada paling atas.",
            new Object[][]{
                {"KELUAR TAMBANG, KEMBALI KE HUTAN", (Runnable) () -> hutan("Kamu keluar tambang.")},
                {"LANTAI 1", (Runnable) () -> tambang(1, "Kamu turun ke lantai 1.")},
                {"LANTAI 2", (Runnable) () -> tambang(2, "Kamu turun ke lantai 2.")},
                {"LANTAI 3", (Runnable) () -> tambang(3, "Kamu turun ke lantai 3.")},
                {"LANTAI 4", (Runnable) () -> tambang(4, "Kamu turun ke lantai 4.")},
                {"LANTAI 5", (Runnable) () -> tambang(5, "Kamu turun ke lantai 5.")},
                {"LANTAI 6", (Runnable) () -> tambang(6, "Kamu turun ke lantai 6.")},
                {"LANTAI 7", (Runnable) () -> tambang(7, "Kamu turun ke lantai 7.")},
                {"LANTAI 8", (Runnable) () -> tambang(8, "Kamu turun ke lantai 8.")},
                {"LANTAI 9", (Runnable) () -> tambang(9, "Kamu turun ke lantai 9, sangat dalam.")},
                {"LANTAI 10", (Runnable) () -> tambang(10, "Kamu turun ke lantai 10, paling dalam dan gelap.")},
                {"KELUAR TAMBANG, KEMBALI KE HUTAN", (Runnable) () -> hutan("Kamu keluar tambang.")}
            });
    }

    void tambang(int lantai, String narasi) {
        sudahDiucap.clear();
        menu(narasi + " Memukul batu di lantai " + lantai + " memakai stamina " + (5 + lantai) +
            ". Stamina kamu " + stamina + ". Bijih " + bijih + ", permata " + permata +
            ", nilai hasil tambang " + nilaiTambang + ". Tombol keluar ada paling atas.",
            new Object[][]{
                {"KELUAR TAMBANG, KEMBALI KE HUTAN", (Runnable) () -> hutan("Kamu keluar tambang, kembali ke hutan.")},
                {"PUKUL BATU DI LANTAI " + lantai, (Runnable) () -> pukulBatu(lantai)},
                {"TURUN SATU LANTAI", (Runnable) () -> {
                    if (lantai >= 10) tambang(10, "Sudah paling bawah, lantai 10.");
                    else tambang(lantai + 1, "Kamu turun ke lantai " + (lantai + 1) + ".");
                }},
                {"NAIK SATU LANTAI", (Runnable) () -> {
                    if (lantai <= 1) pilihLantaiTambang();
                    else tambang(lantai - 1, "Kamu naik ke lantai " + (lantai - 1) + ".");
                }},
                {"PILIH LANTAI LAIN", (Runnable) this::pilihLantaiTambang},
                {"KELUAR TAMBANG, KEMBALI KE HUTAN", (Runnable) () -> hutan("Kamu keluar tambang, kembali ke hutan.")}
            });
    }

    void pukulBatu(int lantai) {
        if (!kerja(20, 5 + lantai)) return;
        bunyi("mencangkul");
        int r = acak.nextInt(100);
        String dapat; int harga;
        if (lantai <= 3) {
            if (r < 45) { dapat = "bijih tembaga"; harga = 80 + kali(lantai, 20); bijih++; }
            else if (r < 55) { dapat = "bijih perak"; harga = 200; bijih++; }
            else { dapat = "batu biasa"; harga = 0; }
        } else if (lantai <= 6) {
            if (r < 35) { dapat = "bijih perak"; harga = 250 + kali(lantai, 20); bijih++; }
            else if (r < 50) { dapat = "bijih tembaga"; harga = 120; bijih++; }
            else if (r < 58) { dapat = "bijih emas"; harga = 500; bijih++; }
            else { dapat = "batu biasa"; harga = 0; }
        } else if (lantai <= 8) {
            if (r < 30) { dapat = "bijih emas"; harga = 600 + kali(lantai, 50); bijih++; }
            else if (r < 45) { dapat = "bijih perak"; harga = 300; bijih++; }
            else if (r < 52) { dapat = "permata merah"; harga = 1000; permata++; }
            else { dapat = "batu biasa"; harga = 0; }
        } else if (lantai == 9) {
            if (r < 25) { dapat = "permata biru"; harga = 1500; permata++; }
            else if (r < 40) { dapat = "bijih emas"; harga = 800; bijih++; }
            else if (r < 46) { dapat = "berlian kecil"; harga = 2500; permata++; }
            else { dapat = "batu biasa"; harga = 0; }
        } else {
            if (r < 20) { dapat = "berlian besar"; harga = 5000; permata++; }
            else if (r < 35) { dapat = "permata biru"; harga = 1800; permata++; }
            else if (r < 50) { dapat = "bijih emas"; harga = 1000; bijih++; }
            else { dapat = "batu biasa"; harga = 0; }
        }
        if (harga > 0) harga += kali(alatLevel[3] - 1, 50);
        nilaiTambang += harga;
        if (harga >= 1000) bunyi("naiklevel");
        tambang(lantai, "Kamu memukul batu di lantai " + lantai + ". Dapat " + dapat +
            (harga > 0 ? ", harganya " + harga + "." : ".") +
            (harga >= 1000 ? " Wah, barang langka!" : "") +
            " Stamina tersisa " + stamina + ". " + waktu() + ".");
    }

    void memancing(String tempat) {
        boolean laut = tempat.equals("laut");
        suasana(laut ? "suara_laut" : "sungai");
        sudahDiucap.clear();
        String isi = laut
            ? "Ikan air asin: teri, selar, kembung, layur, tongkol, baronang, bawal, kuwe, kakap merah, tenggiri, kerapu, cakalang, tuna besar."
            : "Ikan air tawar: sepat, betok, tawes, mujair, nila, mas, lele, gabus, patin, baung, gurame, jelawat, belida, toman besar.";
        menu("Kamu ada di " + tempat + ". " + isi + " Umpan " + umpan + ", ikan di tas " + ikan +
            ", ikan di kolam " + kolamIkan + " dari 150. Sekali memancing menunggu 10 sampai 15 detik. Tombol kembali ada paling atas. Pilih.",
            new Object[][]{
                {"KEMBALI KE PERSIMPANGAN", (Runnable) this::persimpangan},
                {"MEMANCING PAKAI UMPAN", (Runnable) () -> lemparPancing(tempat, true)},
                {"MEMANCING TANPA UMPAN", (Runnable) () -> lemparPancing(tempat, false)},
                {"KEMBALI KE PERSIMPANGAN", (Runnable) this::persimpangan}
            });
    }

    void lemparPancing(String tempat, boolean pakaiUmpan) {
        if (pakaiUmpan && umpan <= 0) {
            memancing(tempat);
            bicara("Umpan habis. Beli di Toko Benih. Pilih memancing tanpa umpan, atau kembali.");
            return;
        }
        if (!kerja(30, 3)) return;
        if (pakaiUmpan) umpan--;
        bunyi("lempar_kail");
        int tunggu = 10000 + acak.nextInt(5001);
        sudahDiucap.clear();
        menu("Kamu melempar kail ke " + tempat + ". Duduk menunggu ikan menyambar, sekitar " +
            (tunggu / 1000) + " detik. Dengarkan suara " +
            (tempat.equals("laut") ? "ombak" : "air sungai") + " dulu.",
            new Object[][]{});
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            if (!gameAktif || isFinishing() || isDestroyed()) return;
            hasilPancing(tempat, pakaiUmpan);
        }, tunggu);
    }

    void hasilPancing(String tempat, boolean pakaiUmpan) {
        int peluang = (pakaiUmpan ? 8 : 5) + (alatLevel[5] - 1);
        if (acak.nextInt(10) < peluang) {
            String[][] daftar = tempat.equals("laut") ? ikanAsin : ikanTawar;
            int r = acak.nextInt(100);
            int indeks;
            if (r < (pakaiUmpan ? 50 : 70)) indeks = acak.nextInt(6);
            else if (r < (pakaiUmpan ? 85 : 95)) indeks = 6 + acak.nextInt(daftar.length - 9);
            else indeks = daftar.length - 3 + acak.nextInt(3);
            int harga = Integer.parseInt(daftar[indeks][1]);
            ikan++; nilaiIkan += harga;
            bunyi("tarik_pancing");
            memancing(tempat);
            bicara("Kail bergerak! Dapat " + daftar[indeks][0] + ", harganya " + harga +
                (indeks >= daftar.length - 3 ? ". Wah, ikan langka!" : ".") +
                " Ikan di tas " + ikan + ", nilai " + nilaiIkan + ". Umpan " + umpan + ". Pilih lagi.");
        } else {
            memancing(tempat);
            bicara("Sudah ditunggu, ikan tidak menyambar. Umpan tersisa " + umpan + ". Pilih lagi.");
        }
    }

    void desa(String narasi) {
        suasana(cuaca == 1 || cuaca == 2 ? "hujan" : "pedesaan");
        sudahDiucap.clear();
        String s = narasi + " Ada Toko Benih, Toko Perabot, Warung Makanan tempo dulu, Pandai Besi, Rumah Juragan, Gereja, Masjid, Wihara, Kuil, Klinik, dan Alun-alun. " +
            namaGadis[0] + " di alun-alun, " + namaGadis[1] + " di Toko Benih, " +
            namaGadis[2] + " di peternakan ayam, " + namaGadis[3] + " di Klinik, " +
            namaGadis[4] + " di Penginapan. Tombol pulang ada paling atas.";
        if (tanggal == 8) s += " Hari ini Festival Desa.";
        menu(s, new Object[][]{
            {"PULANG KE PETERNAKAN", (Runnable) () -> {
                if (kerja(20, 2)) {
                    bunyi("langkah_kaki_pulang_kerumah");
                    halaman("Kamu pulang ke halaman. " + waktu() + ".");
                }
            }},
            {"TOKO BENIH", (Runnable) () -> { bunyi("buka_pintu"); toko(); }},
            {"RUMAH JURAGAN, JUAL BELI SAWAH DAN KEBUN", (Runnable) () -> { bunyi("buka_pintu"); juragan("Kamu sampai di rumah Juragan yang besar."); }},
            {"TOKO PERABOT", (Runnable) () -> { bunyi("buka_pintu"); tokoPerabot(); }},
            {"WARUNG MAKANAN TEMPO DULU", (Runnable) () -> { bunyi("buka_pintu"); warung(); }},
            {"PANDAI BESI", (Runnable) () -> { bunyi("buka_pintu"); pandaiBesi(); }},
            {"TEMPAT PERIBADAHAN", (Runnable) this::tempatIbadah},
            {"BICARA DENGAN GADIS", (Runnable) () -> pilihGadis(0)},
            {"BERI HADIAH KE GADIS", (Runnable) () -> pilihGadis(1)},
            {"LIHAT HATI SEMUA GADIS", (Runnable) () -> {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < 5; i++)
                    sb.append(namaGadis[i]).append(", ").append(kerjaGadis[i])
                      .append(", suka ").append(sukaGadis[i])
                      .append(", hati ").append(warnaHati(hatiGadis[i])).append(". ");
                desa(sb.toString());
            }},
            {"LAMAR GADIS", (Runnable) () -> pilihGadis(2)},
            {"IKUT FESTIVAL", (Runnable) () -> {
                if (tanggal != 8) { desa("Tidak ada festival hari ini."); return; }
                if (!kerja(60, 5)) return;
                for (int i = 0; i < 5; i++) hatiGadis[i]++;
                bunyi("naiklevel");
                desa("Kamu menang lomba memasak. Semua gadis makin menyukaimu.");
            }},
            {"PULANG KE PETERNAKAN", (Runnable) () -> {
                if (kerja(20, 2)) {
                    bunyi("langkah_kaki_pulang_kerumah");
                    halaman("Kamu pulang ke halaman. " + waktu() + ".");
                }
            }}
        });
    }

    void juragan(String narasi) {
        sudahDiucap.clear();
        int nilaiSemua = nilaiSayur() + kali(telur, 50) + kali(susu, 100) + kali(wol, 300) +
            nilaiIkan + kali(jamur, 70) + nilaiTambang + kali(kayu, 10);
        menu(narasi + " Juragan berkata: Mari, " + nama + ", duduk dulu. " +
            "Sawah khusus padi 5000 per petak, sawahmu " + jumlahSawah + " petak. " +
            "Kebun sayur buah dan biji-bijian 7000 per petak, kebunmu " + jumlahKebun + " petak. " +
            "Saya juga membeli semua hasilmu, harganya naik 20 persen, langsung tunai. " +
            "Uang kamu " + uang + ". Barang di tas nilainya " + nilaiSemua +
            ", dijual ke saya jadi " + (kali(nilaiSemua, 120) / 100) +
            ". Tombol keluar ada paling atas. Pilih.",
            new Object[][]{
                {"KELUAR RUMAH JURAGAN, KEMBALI KE DESA", (Runnable) () -> {
                    bunyi("tutup_pintu"); desa("Kamu pamit dari rumah Juragan, kembali ke desa.");
                }},
                {"BELI SAWAH 1 PETAK, HARGA 5000", (Runnable) this::beliSawah},
                {"BELI KEBUN 1 PETAK, HARGA 7000", (Runnable) this::beliKebun},
                {"JUAL SEMUA HASIL KE JURAGAN", (Runnable) this::jualSemuaKeJuragan},
                {"JUAL HASIL PANEN KE JURAGAN", (Runnable) () -> {
                    int n = totalSayur(), v = kali(nilaiSayur(), 120) / 100;
                    if (n == 0) { juragan("Juragan berkata: Kamu belum bawa hasil panen."); return; }
                    tasSayur = new int[21]; uang += v;
                    bunyi("suara_pembayaran"); simpan();
                    juragan("Juragan membeli " + n + " hasil panenmu seharga " + v + ". Uang kamu sekarang " + uang + ".");
                }},
                {"JUAL IKAN KE JURAGAN", (Runnable) () -> {
                    if (ikan == 0) { juragan("Juragan berkata: Ikannya mana? Ambil dulu dari kolam atau memancing."); return; }
                    int n = ikan, v = kali(nilaiIkan, 120) / 100;
                    ikan = 0; nilaiIkan = 0; uang += v;
                    bunyi("suara_pembayaran"); simpan();
                    juragan("Juragan membeli " + n + " ikanmu seharga " + v + ". Uang kamu sekarang " + uang + ".");
                }},
                {"BELI BENIH PADI 10, HARGA 500", (Runnable) () -> beliJuragan(500, () -> benih[12] += 10, "10 benih padi")},
                {"BELI PAKAN AYAM 20, HARGA 15", (Runnable) () -> beliJuragan(15, () -> pakanAyam += 20, "20 pakan ayam")},
                {"BELI PAKAN TERNAK 20, HARGA 30", (Runnable) () -> beliJuragan(30, () -> pakanTernak += 20, "20 pakan ternak")},
                {"BELI KAYU 50, HARGA 400", (Runnable) () -> beliJuragan(400, () -> kayu += 50, "50 kayu dari kebun Juragan")},
                {"BELI BIJIH 5, HARGA 400", (Runnable) () -> beliJuragan(400, () -> bijih += 5, "5 bijih")},
                {"KERJA DI SAWAH JURAGAN", (Runnable) () -> {
                    if (!kerja(60, 15)) return;
                    int upah = 300 + acak.nextInt(200);
                    uang += upah; bunyi("siram"); simpan();
                    juragan("Kamu membantu menanam padi di sawah Juragan. Upahmu " + upah + ". Uang sekarang " + uang + ". " + waktu() + ".");
                }},
                {"KERJA DI KEBUN JURAGAN", (Runnable) () -> {
                    if (!kerja(60, 15)) return;
                    int upah = 300 + acak.nextInt(200);
                    uang += upah; bunyi("mencangkul"); simpan();
                    juragan("Kamu membantu merawat kebun Juragan. Upahmu " + upah + ". Uang sekarang " + uang + ". " + waktu() + ".");
                }},
                {"KELUAR RUMAH JURAGAN, KEMBALI KE DESA", (Runnable) () -> {
                    bunyi("tutup_pintu"); desa("Kamu pamit dari rumah Juragan, kembali ke desa.");
                }}
            });
    }

    void beliSawah() {
        if (jumlahSawah >= 12) { juragan("Juragan berkata: Sawahmu sudah 12 petak, sudah luas sekali."); return; }
        if (uang < 5000) { juragan("Juragan berkata: Uangmu belum cukup untuk beli sawah. Harga sawah 5000, uangmu " + uang + "."); return; }
        uang -= 5000; jumlahSawah++;
        bunyi("suara_pembayaran"); simpan();
        juragan("Kamu membeli sawah 1 petak dari Juragan. Sekarang sawahmu " + jumlahSawah +
            " petak, khusus menanam padi. Masuk perkebunan, lalu pilih SAWAH. Uang sekarang " + uang + ".");
    }

    void beliKebun() {
        if (jumlahKebun >= 12) { juragan("Juragan berkata: Kebunmu sudah 12 petak, sudah luas sekali."); return; }
        if (uang < 7000) { juragan("Juragan berkata: Uangmu belum cukup untuk beli kebun. Harga kebun 7000, uangmu " + uang + "."); return; }
        uang -= 7000; jumlahKebun++;
        bunyi("suara_pembayaran"); simpan();
        juragan("Kamu membeli kebun 1 petak dari Juragan. Sekarang perkebunanmu " + jumlahKebun +
            " petak, untuk sayur mayur buah dan biji-bijian. Uang sekarang " + uang + ".");
    }

    void jualSemuaKeJuragan() {
        int nilai = nilaiSayur() + kali(telur, 50) + kali(susu, 100) + kali(wol, 300) +
            nilaiIkan + kali(jamur, 70) + nilaiTambang + kali(kayu, 10);
        if (nilai == 0) { juragan("Juragan berkata: Tasmu kosong, belum ada yang bisa saya beli."); return; }
        int bayar = kali(nilai, 120) / 100;
        tasSayur = new int[21];
        telur = 0; susu = 0; wol = 0; ikan = 0; nilaiIkan = 0;
        jamur = 0; permata = 0; nilaiTambang = 0; kayu = 0;
        uang += bayar;
        bunyi("suara_pembayaran");
        simpan();
        juragan("Juragan membeli semua hasilmu dan membayar tunai " + bayar +
            ", sudah termasuk tambahan 20 persen. Uang kamu sekarang " + uang + ".");
    }

    void beliJuragan(int harga, Runnable dapat, String apa) {
        if (uang < harga) { juragan("Juragan berkata: Uangmu belum cukup, " + nama + "."); return; }
        uang -= harga; dapat.run();
        bunyi("suara_pembayaran");
        simpan();
        juragan("Kamu membeli " + apa + " dari Juragan. Uang sekarang " + uang + ". Pilih lagi, atau keluar di tombol paling atas.");
    }

    void tempatIbadah() {
        sudahDiucap.clear();
        menu("Di desa ini ada Gereja, Masjid, Wihara, dan Kuil. Semua warga hidup rukun. Kamu mau berdoa di mana? Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE DESA", (Runnable) () -> desa("Kamu kembali ke desa.")},
                {"GEREJA", (Runnable) () -> berdoa("Gereja")},
                {"MASJID", (Runnable) () -> berdoa("Masjid")},
                {"WIHARA", (Runnable) () -> berdoa("Wihara")},
                {"KUIL", (Runnable) () -> berdoa("Kuil")},
                {"KEMBALI KE DESA", (Runnable) () -> desa("Kamu kembali ke desa.")}
            });
    }

    void berdoa(String tempat) {
        if (ibadahHariIni) { desa("Kamu sudah berdoa hari ini. Hati kamu tenang."); return; }
        if (!kerja(30, 0)) return;
        ibadahHariIni = true;
        stamina = Math.min(120, stamina + 15);
        for (int i = 0; i < 5; i++) hatiGadis[i]++;
        bunyi("buka_pintu");
        desa("Kamu masuk " + tempat + " dengan sopan dan berdoa dengan tenang. Hati kamu jadi damai. Stamina sekarang " + stamina + ". " + waktu() + ".");
    }

    void tokoPerabot() {
        sudahDiucap.clear();
        menu("Penjaga Toko Perabot berkata: Selamat datang, " + nama + ". Uang kamu " + uang +
            ". Kulkas 1500, TV besar 1200, meja makan 800, lemari besar 1000, kasur besar 1000, dapur besar 2000. Tombol keluar ada paling atas. Pilih.",
            new Object[][]{
                {"KELUAR TOKO PERABOT, KEMBALI KE DESA", (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar Toko Perabot, kembali ke desa."); }},
                {"BELI KULKAS 1500", (Runnable) () -> beliPerabot(1500, "kulkas")},
                {"BELI TV BESAR 1200", (Runnable) () -> beliPerabot(1200, "tv")},
                {"BELI MEJA MAKAN 800", (Runnable) () -> beliPerabot(800, "meja")},
                {"BELI LEMARI BESAR 1000", (Runnable) () -> beliPerabot(1000, "lemari")},
                {"BELI KASUR BESAR 1000", (Runnable) () -> beliPerabot(1000, "kasur")},
                {"BELI DAPUR BESAR 2000", (Runnable) () -> beliPerabot(2000, "dapur")},
                {"KELUAR TOKO PERABOT, KEMBALI KE DESA", (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar Toko Perabot, kembali ke desa."); }}
            });
    }

    void beliPerabot(int harga, String apa) {
        boolean sudah = (apa.equals("kulkas") && kulkas) || (apa.equals("tv") && tvBesar) ||
            (apa.equals("meja") && mejaMakan) || (apa.equals("lemari") && lemariBesar) ||
            (apa.equals("kasur") && kasurBesar) || (apa.equals("dapur") && dapurBesar);
        if (sudah) { tokoPerabot(); bicara("Kamu sudah punya perabot itu di rumah. Pilih lagi, atau keluar di tombol paling atas."); return; }
        if (uang < harga) { tokoPerabot(); bicara("Uang tidak cukup. Uang " + uang + ", harga " + harga + ". Pilih lagi, atau keluar di tombol paling atas."); return; }
        uang -= harga;
        if (apa.equals("kulkas")) kulkas = true;
        else if (apa.equals("tv")) tvBesar = true;
        else if (apa.equals("meja")) mejaMakan = true;
        else if (apa.equals("lemari")) lemariBesar = true;
        else if (apa.equals("kasur")) kasurBesar = true;
        else if (apa.equals("dapur")) dapurBesar = true;
        bunyi("suara_pembayaran");
        simpan();
        tokoPerabot();
        bicara("Berhasil dibeli dan diantar ke rumahmu. Uang sekarang " + uang + ". Pilih lagi, atau keluar di tombol paling atas.");
    }

    void warung() {
        sudahDiucap.clear();
        ArrayList<Object[]> item = new ArrayList<>();
        item.add(new Object[]{"KELUAR WARUNG, KEMBALI KE DESA",
            (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar Warung tempo dulu, kembali ke desa."); }});
        for (String[] m : menuWarung) {
            final String namaMenu = m[0];
            final int harga = Integer.parseInt(m[1]);
            item.add(new Object[]{("BELI " + namaMenu + " " + harga).toUpperCase(),
                (Runnable) () -> beliMakanan(harga, namaMenu)});
        }
        item.add(new Object[]{"MAKAN SEKARANG DARI TAS", (Runnable) () -> makanDariTas("warung")});
        item.add(new Object[]{"KELUAR WARUNG, KEMBALI KE DESA",
            (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar Warung tempo dulu, kembali ke desa."); }});
        menu("Ibu warung berkata: Monggo, " + nama + ", ini warung tempo dulu. Uang kamu " + uang +
            ". Makanan di tas " + makananWarung + ". Tombol keluar ada paling atas. Di bawahnya ada nasi liwet, sayur asem, soto, rawon, gudeg, dan makanan tempo dulu lainnya. Pilih.",
            item.toArray(new Object[0][]));
    }

    void beliMakanan(int harga, String apa) {
        if (uang < harga) { warung(); bicara("Uang tidak cukup. Pilih lagi, atau keluar di tombol paling atas."); return; }
        uang -= harga; makananWarung++;
        bunyi("suara_pembayaran");
        warung();
        bicara("Kamu membeli " + apa + ", masuk tas. Makanan warung di tas " + makananWarung + ". Uang sekarang " + uang + ". Pilih lagi, atau keluar di tombol paling atas.");
    }

    void pandaiBesi() {
        sudahDiucap.clear();
        StringBuilder sb = new StringBuilder();
        sb.append("Pandai besi berkata: Peralatan berkebun lengkap ada di sini, ")
          .append(nama).append(". Uang kamu ").append(uang)
          .append(", bijih kamu ").append(bijih).append(". ");
        for (int i = 0; i < 6; i++)
            sb.append(alatNama[i]).append(" level ").append(alatLevel[i])
              .append(", ").append(alatGuna[i]).append(". ");
        sb.append("Naik ke level 2 butuh uang 500 dan bijih 5. Level 3 butuh uang 1000 dan bijih 10. Tombol keluar ada paling atas. Pilih.");
        ArrayList<Object[]> item = new ArrayList<>();
        item.add(new Object[]{"KELUAR PANDAI BESI, KEMBALI KE DESA",
            (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar Pandai Besi, kembali ke desa."); }});
        for (int i = 0; i < 6; i++) {
            final int idx = i;
            item.add(new Object[]{("UPGRADE " + alatNama[i] + ", LEVEL " + alatLevel[i]).toUpperCase(),
                (Runnable) () -> upgradeAlat(idx)});
        }
        item.add(new Object[]{"KELUAR PANDAI BESI, KEMBALI KE DESA",
            (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar Pandai Besi, kembali ke desa."); }});
        menu(sb.toString(), item.toArray(new Object[0][]));
    }

    void upgradeAlat(int i) {
        if (alatLevel[i] >= 3) { pandaiBesi(); bicara(alatNama[i] + " sudah level paling tinggi. Pilih lagi, atau keluar di tombol paling atas."); return; }
        int butuhUang = kali(alatLevel[i], 500);
        int butuhBijih = kali(alatLevel[i], 5);
        if (uang < butuhUang || bijih < butuhBijih) {
            pandaiBesi();
            bicara("Belum cukup untuk " + alatNama[i] + ". Butuh uang " + butuhUang +
                " dan bijih " + butuhBijih + ". Uang kamu " + uang + ", bijih " + bijih + ". Pilih lagi, atau keluar di tombol paling atas.");
            return;
        }
        uang -= butuhUang; bijih -= butuhBijih; alatLevel[i]++;
        bunyi("naiklevel");
        simpan();
        pandaiBesi();
        bicara(alatNama[i] + " diupgrade jadi level " + alatLevel[i] + ". " + alatGuna[i] + ". Pilih lagi, atau keluar di tombol paling atas.");
    }

    void pilihGadis(int mode) {
        sudahDiucap.clear();
        String judul = mode == 0 ? "Mau bicara dengan siapa?" :
            mode == 1 ? "Mau beri hadiah ke siapa?" :
            "Mau melamar siapa? Syarat melamar: hati gadis warna oranye atau merah, dan punya bulu biru dari Toko Benih harga 1000. " +
            (punyaBuluBiru ? "Kamu sudah punya bulu biru." : "Kamu belum punya bulu biru.");
        menu(judul + " Tombol kembali ada paling atas.", new Object[][]{
            {"KEMBALI KE DESA", (Runnable) () -> desa("Kamu kembali ke desa.")},
            {(namaGadis[0] + ", PERPUSTAKAAN, HATI " + warnaHati(hatiGadis[0])).toUpperCase(), (Runnable) () -> aksiGadis(0, mode)},
            {(namaGadis[1] + ", TOKO BENIH, HATI " + warnaHati(hatiGadis[1])).toUpperCase(), (Runnable) () -> aksiGadis(1, mode)},
            {(namaGadis[2] + ", PETERNAKAN AYAM, HATI " + warnaHati(hatiGadis[2])).toUpperCase(), (Runnable) () -> aksiGadis(2, mode)},
            {(namaGadis[3] + ", KLINIK, HATI " + warnaHati(hatiGadis[3])).toUpperCase(), (Runnable) () -> aksiGadis(3, mode)},
            {(namaGadis[4] + ", PENGINAPAN, HATI " + warnaHati(hatiGadis[4])).toUpperCase(), (Runnable) () -> aksiGadis(4, mode)},
            {"KEMBALI KE DESA", (Runnable) () -> desa("Kamu kembali ke desa.")}
        });
    }

    void aksiGadis(int i, int mode) {
        bunyi("pilih_item");
        if (mode == 0) bicaraGadis(i);
        else if (mode == 1) hadiahGadis(i);
        else lamar(i);
    }

    void bicaraGadis(int i) {
        if (!bicaraGadis[i]) { bicaraGadis[i] = true; hatiGadis[i]++; }
        String kata;
        if (i == 0) kata = namaGadis[i] + " berkata: Pagi, " + nama + ". Aku suka bunga liar.";
        else if (i == 1) kata = namaGadis[i] + " berkata: Selamat datang di Toko Benih. Ada benih padi juga. Aku suka tomat merah.";
        else if (i == 2) kata = namaGadis[i] + " berkata: Ayam-ayamku ramai. Aku suka telur segar.";
        else if (i == 3) kata = namaGadis[i] + " berkata: Jaga kesehatanmu. Aku suka jamur hutan.";
        else kata = namaGadis[i] + " berkata: Penginapan ramai. Aku suka susu segar.";
        sudahDiucap.clear();
        menu(kata + " Hati " + namaGadis[i] + " sekarang " + warnaHati(hatiGadis[i]) + ". Tombol kembali ada paling atas.",
            new Object[][]{
                {"KEMBALI KE DESA", (Runnable) () -> desa("Kamu kembali ke desa.")},
                {"BICARA DENGAN GADIS LAIN", (Runnable) () -> pilihGadis(0)},
                {"BERI HADIAH KE " + namaGadis[i].toUpperCase(), (Runnable) () -> hadiahGadis(i)},
                {"LAMAR " + namaGadis[i].toUpperCase(), (Runnable) () -> lamar(i)},
                {"PULANG KE RUMAH", (Runnable) () -> halaman("Kamu pulang ke halaman.")}
            });
    }

    void hadiahGadis(int i) {
        sudahDiucap.clear();
        String hasil;
        if (hadiahGadis[i]) {
            hasil = namaGadis[i] + " berkata: Sudah memberi hadiah hari ini.";
        } else {
            boolean cocok = false;
            if (i == 0 && bunga > 0) { bunga--; cocok = true; }
            else if (i == 1 && tasSayur[2] > 0) { tasSayur[2]--; cocok = true; }
            else if (i == 2 && telur > 0) { telur--; cocok = true; }
            else if (i == 3 && jamur > 0) { jamur--; cocok = true; }
            else if (i == 4 && susu > 0) { susu--; cocok = true; }
            if (cocok) {
                hadiahGadis[i] = true; hatiGadis[i] += 3;
                bunyi("beri_hadiah");
                hasil = "Kamu memberi " + sukaGadis[i] + " ke " + namaGadis[i] + ". Hatinya sekarang " + warnaHati(hatiGadis[i]) + ".";
            } else if (masakan > 0) {
                masakan--; hadiahGadis[i] = true; hatiGadis[i] += 2;
                bunyi("beri_hadiah");
                hasil = "Kamu memberi masakan ke " + namaGadis[i] + ". Hatinya " + warnaHati(hatiGadis[i]) + ".";
            } else hasil = "Kamu tidak punya " + sukaGadis[i] + " untuk " + namaGadis[i] + ". Dia suka " + sukaGadis[i] + ".";
        }
        menu(hasil + " Tombol kembali ada paling atas.", new Object[][]{
            {"KEMBALI KE DESA", (Runnable) () -> desa("Kamu kembali ke desa.")},
            {"BERI HADIAH KE GADIS LAIN", (Runnable) () -> pilihGadis(1)},
            {"BICARA DENGAN " + namaGadis[i].toUpperCase(), (Runnable) () -> bicaraGadis(i)},
            {"LAMAR " + namaGadis[i].toUpperCase(), (Runnable) () -> lamar(i)},
            {"PULANG KE RUMAH", (Runnable) () -> halaman("Kamu pulang ke halaman.")}
        });
    }

    void lamar(int i) {
        sudahDiucap.clear();
        if (menikah) {
            menu(namaGadis[i] + " berkata: Kamu sudah punya istri, " + istri + " berada di rumahmu. Aku tidak mau. Tombol kembali ada paling atas.",
                new Object[][]{
                    {"KEMBALI KE DESA", (Runnable) () -> desa("Kamu kembali ke desa.")},
                    {"PULANG KE RUMAH", (Runnable) () -> halaman("Kamu pulang ke halaman.")}
                });
            return;
        }
        StringBuilder kurang = new StringBuilder();
        if (hatiGadis[i] < 40)
            kurang.append("hatiku masih warna ").append(warnaHati(hatiGadis[i]))
                  .append(", harus warna oranye atau merah. Sering bicara denganku dan beri aku ")
                  .append(sukaGadis[i]).append(" setiap hari. ");
        if (!punyaBuluBiru)
            kurang.append("kamu belum punya bulu biru untuk melamar. Bulu biru beli di Toko Benih, harganya 1000. ");
        if (kurang.length() > 0) {
            menu("Kamu melamar " + namaGadis[i] + ". " + namaGadis[i] +
                " berkata: Maaf, " + nama + ", aku belum mau. Yang kurang: " + kurang +
                "Kalau sudah cukup, lamar aku lagi ya. Tombol kembali ada paling atas.",
                new Object[][]{
                    {"KEMBALI KE DESA", (Runnable) () -> desa("Kamu kembali ke desa.")},
                    {"LAMAR GADIS LAIN", (Runnable) () -> pilihGadis(2)},
                    {"BICARA DENGAN " + namaGadis[i].toUpperCase(), (Runnable) () -> bicaraGadis(i)},
                    {"BERI HADIAH KE " + namaGadis[i].toUpperCase(), (Runnable) () -> hadiahGadis(i)},
                    {"PULANG KE RUMAH", (Runnable) () -> halaman("Kamu pulang ke halaman.")}
                });
            return;
        }
        punyaBuluBiru = false; menikah = true; istri = namaGadis[i]; hariMenikah = hari;
        bunyi("hadiah_cinta");
        simpan();
        menu("Kamu melamar " + istri + " dengan bulu biru. " + istri +
            " berkata: Iya, " + nama + ", aku mau jadi istrimu. Aku sayang kamu. " +
            "Sekarang kamu telah memiliki istri. Istrimu " + istri +
            " berada di rumahmu, tinggal satu rumah denganmu, bisa memasak untukmu. Tombol pulang ada paling atas.",
            new Object[][]{
                {"PULANG KE RUMAH MENEMUI " + istri.toUpperCase(), (Runnable) () -> halaman("Kamu pulang ke halaman bersama " + istri + ".")},
                {"KEMBALI KE DESA", (Runnable) () -> desa("Kamu kembali ke desa.")}
            });
    }

    void toko() {
        sudahDiucap.clear();
        ArrayList<Object[]> item = new ArrayList<>();
        item.add(new Object[]{"KELUAR TOKO, KEMBALI KE DESA",
            (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar toko, kembali ke desa."); }});
        for (int i = 1; i < 21; i++) {
            final int j = i;
            item.add(new Object[]{("BELI BENIH " + namaTanaman[i] + " " + hargaBenih[i] +
                ", MUSIM " + namaMusim[musimTanaman[i]] + ", PUNYA " + benih[i]).toUpperCase(),
                (Runnable) () -> beli(hargaBenih[j], () -> benih[j]++, "benih " + namaTanaman[j])});
        }
        item.add(new Object[]{"BELI UMPAN 20", (Runnable) () -> beli(20, () -> umpan += 5, "umpan")});
        item.add(new Object[]{"BELI PAKAN AYAM 10", (Runnable) () -> beli(10, () -> pakanAyam += 10, "pakan ayam")});
        item.add(new Object[]{"BELI PAKAN TERNAK 20", (Runnable) () -> beli(20, () -> pakanTernak += 10, "pakan ternak")});
        item.add(new Object[]{"BELI AYAM 500", (Runnable) () -> beli(500, () -> {
            ayam++; namaAyam[ayam - 1] = "Ayam " + ayam;
        }, "ayam baru, sekarang Ayam " + (ayam + 1) + " ada di kandang")});
        item.add(new Object[]{"BELI SAPI 2000", (Runnable) () -> beli(2000, () -> {
            sapi++; namaSapi[sapi - 1] = "Sapi " + sapi;
        }, "sapi baru, sekarang Sapi " + (sapi + 1) + " ada di kandang")});
        item.add(new Object[]{"BELI KAMBING 1500", (Runnable) () -> beli(1500, () -> {
            domba++; namaKambing[domba - 1] = "Kambing " + domba;
        }, "kambing baru, sekarang Kambing " + (domba + 1) + " ada di kandang")});
        item.add(new Object[]{"BELI BULU BIRU 1000", (Runnable) () -> beli(1000, () -> punyaBuluBiru = true, "bulu biru untuk melamar gadis")});
        item.add(new Object[]{"KELUAR TOKO, KEMBALI KE DESA",
            (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar toko, kembali ke desa."); }});
        menu(namaGadis[1] + " berkata: Selamat datang di Toko Benih, " + nama +
            ". Uang kamu " + uang + ". Tombol keluar ada paling atas. " +
            "Di bawahnya ada benih sayur buah dan biji-bijian, umpan, pakan, ayam, sapi, kambing, dan bulu biru. Pilih yang mau dibeli.",
            item.toArray(new Object[0][]));
    }

    void beli(int harga, Runnable dapat, String apa) {
        if (uang < harga) {
            toko();
            bicara("Uang tidak cukup untuk " + apa + ". Harga " + harga + ", uang kamu " + uang + ". Pilih lagi, atau keluar toko di tombol paling atas.");
            return;
        }
        uang -= harga; dapat.run();
        bunyi("suara_pembayaran");
        simpan();
        toko();
        bicara("Berhasil membeli " + apa + ". Uang sekarang " + uang + ". Pilih lagi, atau tekan KELUAR TOKO paling atas untuk kembali ke desa.");
    }

    void tidur() {
        StringBuilder kabar = new StringBuilder();
        if (kotak > 0) {
            uang += nilaiKotak;
            kabar.append("Uang penjualan kemarin ").append(nilaiKotak)
                 .append(". Uang sekarang ").append(uang).append(". ");
            kotak = 0; nilaiKotak = 0;
        }
        int tumbuh = 0, tidak = 0;
        for (int i = 0; i < 24; i++) {
            if (tanaman[i] >= 2 && tanaman[i] <= 4) {
                if (disiram[i] || cuaca == 1) { tanaman[i]++; tumbuh++; } else tidak++;
            }
            disiram[i] = false;
        }
        if (tumbuh > 0) kabar.append(tumbuh).append(" tanaman tumbuh. ");
        if (tidak > 0) kabar.append(tidak).append(" tanaman tidak tumbuh karena tidak disiram. ");
        if (ayamMakan) telurSarang = ayam;
        else if (ayam > 0) kabar.append("Ayam tidak makan kemarin, tidak bertelur. ");
        ayamMakan = false; ayamElus = false;
        sapiMakan = false; sapiSikat = false;
        sudahPerahSapi = new boolean[30];
        bicaraGadis = new boolean[5];
        hadiahGadis = new boolean[5];
        ibadahHariIni = false;
        sudahMandi = false;
        for (int i = 0; i < domba; i++) if (wolHariKambing[i] > 0) wolHariKambing[i]--;
        boolean menetas = false;
        if (tetasHari > 0) {
            tetasHari--;
            if (tetasHari == 0) {
                tetasHari = -1; menetas = true;
                anakAyam++;
                namaAnakAyam[anakAyam - 1] = "Anak Ayam " + anakAyam;
                umurAnakAyam[anakAyam - 1] = 0;
                kabar.append("Telur menetas di kandang. Sekarang ada ")
                     .append(namaAnakAyam[anakAyam - 1]).append(" di kandang ayam. ");
            }
        }
        int i = 0;
        while (i < anakAyam) {
            umurAnakAyam[i]++;
            if (umurAnakAyam[i] >= 5) {
                String nm = namaHewan(namaAnakAyam, i, "Anak Ayam");
                ayam++;
                namaAyam[ayam - 1] = nm;
                kabar.append(nm).append(" sudah besar, sekarang jadi Ayam ").append(ayam)
                     .append(" di kandang. ");
                for (int j = i; j < anakAyam - 1; j++) {
                    namaAnakAyam[j] = namaAnakAyam[j + 1];
                    umurAnakAyam[j] = umurAnakAyam[j + 1];
                }
                anakAyam--;
                namaAnakAyam[anakAyam] = null;
                umurAnakAyam[anakAyam] = 0;
            } else i++;
        }

        hari++; tanggal++; jam = 6; menit = 0; stamina = kasurBesar ? 120 : 100;

        if (menikah && !istriHamil && !punyaBayi && hariMenikah > 0 && hari - hariMenikah >= 10) {
            istriHamil = true;
            hariMulaiHamil = hari;
            kabar.append(istri).append(" berkata: ").append(nama)
                 .append(", aku hamil. Kandungan kita sudah mulai, lahir dalam 20 hari. ");
        }
        if (istriHamil && hari - hariMulaiHamil >= 20) {
            istriHamil = false;
            punyaBayi = true;
            umurAnak = 0;
            jenisBayi = acak.nextInt(2) == 0 ? "laki-laki" : "perempuan";
            namaBayi = "Bayi";
            kabar.append("Bayi kalian lahir sehat, ").append(jenisBayi)
                 .append(". Sekarang kamu punya bayi di rumah. Namanya bisa diubah di menu pengaturan, di dalam rumah. ");
        } else if (punyaBayi) {
            String tahapKemarin = tahapAnak();
            umurAnak++;
            String tahapSekarang = tahapAnak();
            if (!tahapSekarang.equals(tahapKemarin))
                kabar.append(namaBayi).append(" sekarang sudah ").append(tahapSekarang)
                     .append(", umur ").append(umurAnak).append(" hari. ");
            if (tahapSekarang.equals("dewasa")) {
                int dibantu = 0;
                for (int k = 0; k < 24; k++) {
                    if (tanaman[k] >= 2 && tanaman[k] <= 4 && !disiram[k]) {
                        disiram[k] = true; dibantu++;
                    }
                }
                if (dibantu > 0)
                    kabar.append(namaBayi).append(" bekerja membantu di kebun dan sawah, menyiram ")
                         .append(dibantu).append(" tanaman pagi ini. ");
            }
        }

        if (menikah) {
            if (telur > 0 && susu > 0) {
                telur--; susu--; masakan++;
                kabar.append(istri).append(" otomatis memasak telur dan susu di dapur pagi ini. Masakan sekarang ")
                     .append(masakan).append(". ");
            } else if (ikan > 0) {
                ikan--; nilaiIkan = Math.max(0, nilaiIkan - 100); masakan++;
                kabar.append(istri).append(" otomatis memasak ikan bakar di dapur pagi ini. Masakan sekarang ")
                     .append(masakan).append(". ");
            } else if (jamur > 0) {
                jamur--; masakan++;
                kabar.append(istri).append(" otomatis memasak tumis jamur di dapur pagi ini. Masakan sekarang ")
                     .append(masakan).append(". ");
            } else {
                kabar.append(istri).append(" berkata: Bahan di dapur kurang, ").append(nama)
                     .append(". Telur habis, susu habis, ikan tidak ada, jamur tidak ada. Tolong ambil dari kandang, memancing, atau ke hutan ya. ");
            }
        }

        if (tanggal > 30) {
            tanggal = 1; musim++;
            if (musim > 3) { musim = 0; tahun++; }
            kabar.append("Musim berganti jadi ").append(namaMusim[musim]).append(". ");
            for (int k = 0; k < 24; k++) {
                if (tanaman[k] >= 2 && musimTanaman[jenis[k]] != musim) {
                    tanaman[k] = 1; jenis[k] = 0;
                }
            }
        }
        int r = acak.nextInt(10);
        if (musim == 3) cuaca = 3;
        else if (r < 6) cuaca = 0;
        else if (r < 9) cuaca = 1;
        else cuaca = 2;
        if (cuaca == 1) kabar.append("Hari ini hujan, tanaman sudah basah. ");
        simpan();
        if (menetas) bunyi("bayiayam");
        bangunPagi(kabar.toString());
    }

    String gabung(int[] a) {
        StringBuilder sb = new StringBuilder();
        for (int v : a) sb.append(v).append(",");
        return sb.toString();
    }

    void pisah(String s, int[] a) {
        try {
            String[] x = s.split(",");
            for (int i = 0; i < a.length && i < x.length; i++)
                if (!x[i].isEmpty()) a[i] = Integer.parseInt(x[i]);
        } catch (Exception ex) { }
    }

    String gabungNama(String[] a) {
        StringBuilder sb = new StringBuilder();
        for (String v : a) sb.append(v == null ? "" : v).append("|");
        return sb.toString();
    }

    void pisahNama(String s, String[] a) {
        try {
            String[] x = s.split("[|]");
            for (int i = 0; i < a.length && i < x.length; i++)
                if (!x[i].isEmpty()) a[i] = x[i];
        } catch (Exception ex) { }
    }

    void simpan() {
        SharedPreferences.Editor e = getSharedPreferences("game", MODE_PRIVATE).edit();
        e.putString("nama", nama); e.putString("istri", istri);
        e.putInt("hari", hari); e.putInt("tanggal", tanggal);
        e.putInt("musim", musim); e.putInt("tahun", tahun);
        e.putInt("jam", jam); e.putInt("menit", menit);
        e.putInt("stamina", stamina); e.putInt("cuaca", cuaca);
        e.putInt("uang", uang); e.putInt("umpan", umpan);
        e.putInt("jumlahKebun", jumlahKebun); e.putInt("jumlahSawah", jumlahSawah);
        e.putInt("ikan", ikan); e.putInt("nilaiIkan", nilaiIkan);
        e.putInt("kolamIkan", kolamIkan); e.putInt("kolamNilai", kolamNilai);
        e.putInt("makananWarung", makananWarung); e.putInt("permata", permata);
        e.putInt("nilaiTambang", nilaiTambang);
        e.putInt("bijih", bijih);
        e.putString("benih", gabung(benih));
        e.putString("tasSayur", gabung(tasSayur));
        e.putString("alatLevel", gabung(alatLevel));
        e.putInt("ayam", ayam); e.putInt("anakAyam", anakAyam);
        e.putInt("sapi", sapi); e.putInt("domba", domba);
        e.putString("namaAyam", gabungNama(namaAyam));
        e.putString("namaAnakAyam", gabungNama(namaAnakAyam));
        e.putString("umurAnakAyam", gabung(umurAnakAyam));
        e.putString("namaSapi", gabungNama(namaSapi));
        e.putString("namaKambing", gabungNama(namaKambing));
        e.putString("wolHariKambing", gabung(wolHariKambing));
        e.putInt("pakanAyam", pakanAyam); e.putInt("pakanTernak", pakanTernak);
        e.putInt("kayu", kayu); e.putInt("bunga", bunga);
        e.putInt("telur", telur); e.putInt("susu", susu);
        e.putInt("masakan", masakan); e.putInt("jamur", jamur);
        e.putBoolean("menikah", menikah); e.putBoolean("rumahBesar", rumahBesar);
        e.putInt("hariMenikah", hariMenikah);
        e.putBoolean("istriHamil", istriHamil); e.putBoolean("punyaBayi", punyaBayi);
        e.putInt("hariMulaiHamil", hariMulaiHamil); e.putInt("umurAnak", umurAnak);
        e.putString("namaBayi", namaBayi); e.putString("jenisBayi", jenisBayi);
        e.putBoolean("kulkas", kulkas); e.putBoolean("tvBesar", tvBesar);
        e.putBoolean("mejaMakan", mejaMakan); e.putBoolean("lemariBesar", lemariBesar);
        e.putBoolean("kasurBesar", kasurBesar); e.putBoolean("dapurBesar", dapurBesar);
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < 24; k++) sb.append(tanaman[k]).append(",").append(jenis[k]).append(";");
        e.putString("lahan", sb.toString());
        e.putString("hatiGadis", gabung(hatiGadis));
        e.apply();
        simpanProfil();
    }

    void muat() {
        SharedPreferences sp = getSharedPreferences("game", MODE_PRIVATE);
        if (!sp.contains("nama")) { menuUtama(); bicara("Belum ada permainan disimpan."); return; }
        dimulai = true;
        istri = sp.getString("istri", "");
        hari = sp.getInt("hari", 1); tanggal = sp.getInt("tanggal", 1);
        musim = sp.getInt("musim", 0); tahun = sp.getInt("tahun", 1);
        jam = sp.getInt("jam", 6); menit = sp.getInt("menit", 0);
        stamina = sp.getInt("stamina", 100); cuaca = sp.getInt("cuaca", 0);
        uang = sp.getInt("uang", 1000000); umpan = sp.getInt("umpan", 5);
        jumlahKebun = sp.getInt("jumlahKebun", 6); jumlahSawah = sp.getInt("jumlahSawah", 0);
        ikan = sp.getInt("ikan", 0); nilaiIkan = sp.getInt("nilaiIkan", 0);
        kolamIkan = sp.getInt("kolamIkan", 0); kolamNilai = sp.getInt("kolamNilai", 0);
        makananWarung = sp.getInt("makananWarung", 0); permata = sp.getInt("permata", 0);
        nilaiTambang = sp.getInt("nilaiTambang", 0);
        bijih = sp.getInt("bijih", 0);
        benih = new int[21]; pisah(sp.getString("benih", ""), benih);
        tasSayur = new int[21]; pisah(sp.getString("tasSayur", ""), tasSayur);
        alatLevel = new int[]{1, 1, 1, 1, 1, 1};
        pisah(sp.getString("alatLevel", ""), alatLevel);
        ayam = sp.getInt("ayam", 1); anakAyam = sp.getInt("anakAyam", 0);
        sapi = sp.getInt("sapi", 1); domba = sp.getInt("domba", 0);
        namaAyam = new String[30]; pisahNama(sp.getString("namaAyam", ""), namaAyam);
        namaAnakAyam = new String[30]; pisahNama(sp.getString("namaAnakAyam", ""), namaAnakAyam);
        umurAnakAyam = new int[30]; pisah(sp.getString("umurAnakAyam", ""), umurAnakAyam);
        namaSapi = new String[30]; pisahNama(sp.getString("namaSapi", ""), namaSapi);
        namaKambing = new String[30]; pisahNama(sp.getString("namaKambing", ""), namaKambing);
        wolHariKambing = new int[30]; pisah(sp.getString("wolHariKambing", ""), wolHariKambing);
        pakanAyam = sp.getInt("pakanAyam", 10); pakanTernak = sp.getInt("pakanTernak", 20);
        kayu = sp.getInt("kayu", 0); bunga = sp.getInt("bunga", 0);
        telur = sp.getInt("telur", 0); susu = sp.getInt("susu", 0);
        masakan = sp.getInt("masakan", 0); jamur = sp.getInt("jamur", 0);
        menikah = sp.getBoolean("menikah", false); rumahBesar = sp.getBoolean("rumahBesar", false);
        hariMenikah = sp.getInt("hariMenikah", -1);
        istriHamil = sp.getBoolean("istriHamil", false); punyaBayi = sp.getBoolean("punyaBayi", false);
        hariMulaiHamil = sp.getInt("hariMulaiHamil", -1); umurAnak = sp.getInt("umurAnak", 0);
        namaBayi = sp.getString("namaBayi", "Bayi"); jenisBayi = sp.getString("jenisBayi", "");
        kulkas = sp.getBoolean("kulkas", false); tvBesar = sp.getBoolean("tvBesar", false);
        mejaMakan = sp.getBoolean("mejaMakan", false); lemariBesar = sp.getBoolean("lemariBesar", false);
        kasurBesar = sp.getBoolean("kasurBesar", false); dapurBesar = sp.getBoolean("dapurBesar", false);
        tanaman = new int[24]; jenis = new int[24];
        try {
            String[] bagian = sp.getString("lahan", "").split(";");
            for (int k = 0; k < 24 && k < bagian.length; k++) {
                String[] x = bagian[k].split(",");
                tanaman[k] = Integer.parseInt(x[0]);
                jenis[k] = Integer.parseInt(x[1]);
            }
        } catch (Exception ex) { }
        pisah(sp.getString("hatiGadis", ""), hatiGadis);
        muatProfil();
        bangunPagi("Permainan dilanjutkan. ");
    }

    @Override protected void onPause() {
        super.onPause();
        gameAktif = false;
        matikanSemuaSuara();
        if (dimulai) simpan();
        simpanProfil();
    }

    @Override protected void onResume() {
        super.onResume();
        gameAktif = true;
        if (dimulai && !suasanaTerakhir.isEmpty()) suasana(suasanaTerakhir);
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tts = new TextToSpeech(this,status -> {
            if (status == TextToSpeech.SUCCESS) {
                int hasil = tts.setLanguage(new Locale("id", "ID"));
                if (hasil != TextToSpeech.LANG_MISSING_DATA &&
                    hasil != TextToSpeech.LANG_NOT_SUPPORTED) {
                    ttsSiap = true;
                    terapkanTts();
                }
            }
        });
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(25, 25, 25, 25);
        teks = new TextView(this);
        teks.setText("Game Pertanian Audio. Tekan tombol MULAI");
        teks.setTextSize(23);
        teks.setGravity(Gravity.CENTER);
        root.addView(teks);
        ScrollView scroll = new ScrollView(this);
        menuBox = new LinearLayout(this);
        menuBox.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(menuBox);
        root.addView(scroll);
        Button btnMulai = new Button(this);
        btnMulai.setText("MULAI");
        btnMulai.setTextSize(26);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 220);
        p.setMargins(15, 15, 15, 15);
        btnMulai.setLayoutParams(p);
        btnMulai.setOnClickListener(v -> menuUtama());
        menuBox.addView(btnMulai);
        muatProfil();
        setContentView(root);
    }

    @Override protected void onDestroy() {
        gameAktif = false;
        matikanSemuaSuara();
        if (dimulai) simpan();
        simpanProfil();
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}