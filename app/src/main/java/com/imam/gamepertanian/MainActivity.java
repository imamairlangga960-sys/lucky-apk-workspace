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

    String nama = "Imam", istri = "";
    int hari = 1, tanggal = 1, musim = 0, tahun = 1, jam = 6, menit = 0;
    int uang = 500, stamina = 100, cuaca = 0, petak = 0;
    int[] tanaman = new int[6];
    int[] jenis = new int[6];
    boolean[] disiram = new boolean[6];
    int benihLobak = 9, benihTomat = 0, benihLabu = 0;
    int tasLobak = 0, tasTomat = 0, tasLabu = 0, kotak = 0, nilaiKotak = 0;
    int telur = 0, susu = 0, wol = 0, ikan = 0, nilaiIkan = 0, jamur = 0;
    int bunga = 0, kayu = 0, bijih = 0, permata = 0, nilaiTambang = 0;
    int masakan = 0, makananWarung = 0, umpan = 5, levelAlat = 1;
    boolean ibadahHariIni = false, rumahBesar = false, menikah = false, punyaBuluBiru = false;
    boolean kulkas = false, tvBesar = false, mejaMakan = false;
    boolean lemariBesar = false, kasurBesar = false, dapurBesar = false;
    int ayam = 1, telurSarang = 1, pakanAyam = 10, hatiAyam = 0, tetasHari = -1;
    boolean ayamMakan = false, ayamElus = false;
    int sapi = 1, domba = 0, pakanTernak = 20, hatiSapi = 0, wolHari = 0;
    boolean sapiMakan = false, sapiSikat = false, sudahPerah = false;
    int hariMenikah = -1;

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

    void bunyi(String namaFile) {
        try {
            int id = getResources().getIdentifier(namaFile, "raw", getPackageName());
            if (id == 0) return;
            if (pemain != null) { pemain.release(); }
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
        if (ttsSiap) {
            Bundle par = new Bundle();
            par.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volTts / 100f);
            tts.speak(s, TextToSpeech.QUEUE_FLUSH, par, "game");
        }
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
        menu("Menu pengaturan. Volume backsound " + volSuasana + ", volume efek " + volEfek +
            ", volume narator " + volTts + ", kecepatan narator " + kecepatanTts + ".",
            new Object[][]{
                {"UBAH NAMA PEMAIN DAN GADIS", (Runnable) this::menuNama},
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
                {"KEMBALI KE MENU UTAMA", (Runnable) this::menuUtama}
            });
    }

    void aturNilai(String label, IntSupplier ambil, IntConsumer ubah) {
        int sekarang = ambil.getAsInt();
        menu(label + " sekarang " + sekarang + ".", new Object[][]{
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
        ArrayList<Object[]> item = new ArrayList<>();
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
        item.add(new Object[]{"KEMBALI KE PENGATURAN", (Runnable) this::pengaturan});
        menu("Pilih nama yang mau diubah. Nama pemain " + nama + ".",
            item.toArray(new Object[0][]));
    }

    void ubahNama(String judul, String sekarang, Consumer<String> simpan) {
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
                    simpanProfil();
                    bunyi("konfirmasi");
                }
                menuNama();
                bicara(judul + " sekarang " + (baru.isEmpty() ? sekarang : baru) + ".");
            })
            .setNegativeButton("BATAL", (d, w) -> menuNama())
            .show();
        bicara(judul + ". Nama sekarang " + sekarang + ". Ketik nama baru.");
    }

    void simpanProfil() {
        SharedPreferences.Editor e = getSharedPreferences("profil", MODE_PRIVATE).edit();
        e.putString("namaPemain", nama);
        for (int i = 0; i < 5; i++) e.putString("namaGadis" + i, namaGadis[i]);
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
        menu("Selamat datang di Desa Harmoni. Game pertanian audio. Menu utama.",
            new Object[][]{
                {"MULAI BARU", (Runnable) this::mulaiBaru},
                {"LANJUTKAN", (Runnable) this::muat},
                {"CARA BERMAIN", (Runnable) () -> menu(
                    "Cangkul, tanam sesuai musim, siram, panen, masukkan ke kotak, tidur. Ada rumah, perkebunan, peternakan sapi, peternakan ayam, desa, hutan, tambang batu lantai 1 sampai 10, sungai, dan laut.",
                    new Object[][]{{"KEMBALI", (Runnable) this::menuUtama}})},
                {"PENGATURAN", (Runnable) this::pengaturan},
                {"KELUAR APLIKASI", (Runnable) this::tanyaKeluar}
            });
    }

    void tanyaKeluar() {
        menu("Apakah kamu yakin ingin keluar aplikasi? Permainan disimpan otomatis.",
            new Object[][]{
                {"YA, KELUAR APLIKASI", (Runnable) () -> {
                    if (dimulai) simpan();
                    simpanProfil();
                    if (suasanaPemain != null) suasanaPemain.release();
                    if (tts != null) { tts.stop(); tts.shutdown(); }
                    finishAndRemoveTask(); System.exit(0);
                }},
                {"TIDAK, KEMBALI MAIN", (Runnable) this::menuUtama}
            });
    }

    @Override public void onBackPressed() { tanyaKeluar(); }

    void mulaiBaru() {
        dimulai = true; istri = "";
        hari = 1; tanggal = 1; musim = 0; tahun = 1; jam = 6; menit = 0;
        uang = 500; stamina = 100; cuaca = 0; umpan = 5; nilaiIkan = 0;
        makananWarung = 0; permata = 0; nilaiTambang = 0; levelAlat = 1;
        ibadahHariIni = false; rumahBesar = false; menikah = false; punyaBuluBiru = false;
        kulkas = false; tvBesar = false; mejaMakan = false;
        lemariBesar = false; kasurBesar = false; dapurBesar = false;
        tanaman = new int[6]; jenis = new int[6]; disiram = new boolean[6];
        benihLobak = 9; benihTomat = 0; benihLabu = 0;
        tasLobak = 0; tasTomat = 0; tasLabu = 0; kotak = 0; nilaiKotak = 0;
        telur = 0; susu = 0; wol = 0; ikan = 0; jamur = 0; bunga = 0;
        kayu = 0; bijih = 0; masakan = 0;
        ayam = 1; telurSarang = 1; pakanAyam = 10; hatiAyam = 0; tetasHari = -1;
        sapi = 1; domba = 0; pakanTernak = 20; hatiSapi = 0;
        hatiGadis = new int[5];
        menu("Baik, " + nama + ". Kamu mewarisi peternakan kakekmu. Rumah kecil ada kasur, meja, TV, lemari, dan dapur kecil. Uang 500, umpan pancing 5.",
            new Object[][]{{"MULAI HARI PERTAMA", (Runnable) () -> bangunPagi("")}});
    }

    void bangunPagi(String kabar) {
        dimulai = true;
        bunyi("jinggel_pagi");
        suasana(cuaca == 1 || cuaca == 2 ? "hujan" : "amb_menu");
        String s = kabar + "Selamat pagi, " + nama + ". " + statusSingkat() + " Kamu ada di dalam rumah.";
        if (menikah) s += " Istrimu " + istri + " menyapamu.";
        if (tanggal == 8) s += " Hari ini Festival Desa di alun-alun.";
        if (cuaca == 2) s += " Badai besar, tidak bisa keluar rumah hari ini.";
        rumah(s);
    }

    String perabotRumah() {
        String s = "Perabot rumah: kasur" + (kasurBesar ? " besar" : "") +
            ", meja" + (mejaMakan ? " makan" : "") + ", TV" + (tvBesar ? " besar" : " kecil") +
            ", lemari" + (lemariBesar ? " besar" : "") + ", dapur" + (dapurBesar ? " besar" : " kecil");
        if (kulkas) s += ", kulkas";
        return s + ".";
    }

    void rumah(String narasi) {
        menu(narasi + " " + perabotRumah(), new Object[][]{
            {"KELUAR RUMAH", (Runnable) () -> {
                if (cuaca == 2) { rumah("Badai besar, tidak bisa keluar."); return; }
                bunyi("buka_pintu");
                halaman("Kamu membuka pintu dan keluar rumah. Anjingmu berlari mengelilingimu. Kamu ada di halaman.");
            }},
            {"DAPUR, MEMASAK", (Runnable) this::memasak},
            {"TV, RAMALAN CUACA", (Runnable) () -> {
                if (!kerja(10, 0)) return;
                String besok = musim == 3 ? "salju" : acak.nextInt(10) < 6 ? "cerah" : "hujan";
                rumah("Kamu menonton TV. Ramalan cuaca besok: " + besok + ". " + waktu() + ".");
            }},
            {"LEMARI, LIHAT BARANG", (Runnable) this::lihatTas},
            {"TAS, KELUARKAN BARANG", (Runnable) this::lihatTas},
            {"STATUS", (Runnable) () -> rumah(statusSingkat())},
            {"KASUR, TIDUR", (Runnable) this::tidur},
            {"KELUAR APLIKASI", (Runnable) this::tanyaKeluar}
        });
    }

    void memasak() {
        menu("Kamu ada di dapur" + (dapurBesar ? " besar" : " kecil") + ". Telur " + telur +
            ", susu " + susu + ", ikan " + ikan + ", jamur " + jamur + ". Masakan jadi " + masakan + ".",
            new Object[][]{
                {"MASAK TELUR DAN SUSU", (Runnable) () -> {
                    if (telur > 0 && susu > 0 && kerja(30, 5)) {
                        telur--; susu--; masakan++; bunyi("konfirmasi");
                        rumah("Jadi 1 masakan. Masakan sekarang " + masakan + ".");
                    } else rumah("Butuh 1 telur dan 1 susu.");
                }},
                {"MASAK IKAN BAKAR", (Runnable) () -> {
                    if (ikan > 0 && kerja(30, 5)) {
                        ikan--; nilaiIkan = Math.max(0, nilaiIkan - 100); masakan++; bunyi("konfirmasi");
                        rumah("Ikan bakar jadi. Masakan sekarang " + masakan + ".");
                    } else rumah("Tidak punya ikan. Memancing dulu di sungai atau laut.");
                }},
                {"MASAK JAMUR", (Runnable) () -> {
                    if (jamur > 0 && kerja(30, 5)) {
                        jamur--; masakan++; bunyi("konfirmasi");
                        rumah("Tumis jamur jadi. Masakan sekarang " + masakan + ".");
                    } else rumah("Tidak punya jamur. Ambil di hutan.");
                }},
                {"KEMBALI", (Runnable) () -> rumah("Kamu ada di dalam rumah.")}
            });
    }

    void lihatTas() {
        bunyi("buka_menu");
        String s = "Isi tas. Benih lobak " + benihLobak + ", tomat " + benihTomat + ", labu " + benihLabu +
            ". Lobak " + tasLobak + ", tomat " + tasTomat + ", labu " + tasLabu +
            ". Telur " + telur + ", susu " + susu + ", wol " + wol + ", ikan " + ikan +
            " nilainya " + nilaiIkan + ", umpan " + umpan + ", jamur " + jamur + ", bunga " + bunga +
            ", kayu " + kayu + ", bijih " + bijih + ", permata " + permata +
            ", masakan " + masakan + ", makanan warung " + makananWarung + ". Stamina " + stamina + ".";
        menu(s, new Object[][]{
            {"MAKAN MASAKAN", (Runnable) () -> makanDariTas("masakan")},
            {"MAKAN MAKANAN WARUNG", (Runnable) () -> makanDariTas("warung")},
            {"MAKAN TELUR REBUS", (Runnable) () -> makanDariTas("telur")},
            {"MINUM SUSU", (Runnable) () -> makanDariTas("susu")},
            {"MAKAN IKAN", (Runnable) () -> makanDariTas("ikan")},
            {"MAKAN JAMUR", (Runnable) () -> makanDariTas("jamur")},
            {"KELUARKAN KE KOTAK PENGIRIMAN", (Runnable) this::kotakMenu},
            {"KEMBALI KE RUMAH", (Runnable) () -> rumah("Kamu ada di dalam rumah.")},
            {"KE HALAMAN", (Runnable) () -> halaman("Kamu ada di halaman.")}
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
        if (tambah == 0) { lihatTas(); bicara("Kamu tidak punya " + apa + " di tas."); return; }
        stamina = Math.min(100, stamina + tambah);
        bunyi("pilih_item");
        menu("Kamu mengeluarkan " + apa + " dari tas dan memakannya. Stamina bertambah " + tambah + ", sekarang " + stamina + ".",
            new Object[][]{
                {"LIHAT TAS LAGI", (Runnable) this::lihatTas},
                {"KEMBALI KE RUMAH", (Runnable) () -> rumah("Kamu ada di dalam rumah.")},
                {"KE HALAMAN", (Runnable) () -> halaman("Kamu ada di halaman.")}
            });
    }

    void halaman(String narasi) {
        suasana(cuaca == 1 || cuaca == 2 ? "hujan" : "amb_menu");
        menu(narasi, new Object[][]{
            {"PERGI KE PERKEBUNAN", (Runnable) () -> lahan("Kamu ada di perkebunan. Ada 6 petak. " + isiPetak())},
            {"KOTAK PENGIRIMAN", (Runnable) this::kotakMenu},
            {"TAS, KELUARKAN BARANG", (Runnable) this::lihatTas},
            {"PETERNAKAN AYAM", (Runnable) () -> {
                bunyi("langkah_kaki_kekandang");
                kandangAyam("Peternakan ayam. Ayam " + ayam + ", telur di sarang " + telurSarang + ", pakan " + pakanAyam + ".");
            }},
            {"PETERNAKAN SAPI", (Runnable) () -> {
                bunyi("langkah_kaki_kekandang");
                kandangSapi("Peternakan sapi. Sapi " + sapi + ", domba " + domba + ", pakan " + pakanTernak + ".");
            }},
            {"ELUS ANJING", (Runnable) () -> { bunyi("anjing"); halaman("Anjingmu senang, ekornya bergoyang."); }},
            {"NAIK KUDA KE DESA", (Runnable) () -> {
                if (kerja(10, 0)) { bunyi("kuda"); desa("Kamu menunggang kuda ke desa."); }
            }},
            {"PERGI KE DESA ATAU HUTAN", (Runnable) this::persimpangan},
            {"MASUK RUMAH", (Runnable) () -> {
                bunyi("langkah_kaki_masuk_rumah");
                rumah("Kamu masuk rumah dan menutup pintu.");
            }},
            {"STATUS", (Runnable) () -> halaman(statusSingkat())}
        });
    }

    void kotakMenu() {
        int total = tasLobak + tasTomat + tasLabu + telur + susu + wol + ikan + jamur + permata;
        int nilaiSemua = tasLobak * 100 + tasTomat * 150 + tasLabu * 200 + telur * 50 +
            susu * 100 + wol * 300 + nilaiIkan + jamur * 70 + nilaiTambang;
        menu("Kotak pengiriman berisi " + kotak + " barang senilai " + nilaiKotak +
            ". Di tas ada " + total + " barang senilai " + nilaiSemua + ".",
            new Object[][]{
                {"MASUKKAN SEMUA", (Runnable) () -> {
                    kotak += total; nilaiKotak += nilaiSemua;
                    tasLobak = 0; tasTomat = 0; tasLabu = 0; telur = 0; susu = 0; wol = 0;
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
                {"MASUKKAN SAYUR SAJA", (Runnable) () -> {
                    int n = tasLobak + tasTomat + tasLabu;
                    int v = tasLobak * 100 + tasTomat * 150 + tasLabu * 200;
                    kotak += n; nilaiKotak += v;
                    tasLobak = 0; tasTomat = 0; tasLabu = 0;
                    halaman(n + " sayur masuk kotak, nilainya " + v + ".");
                }},
                {"KEMBALI", (Runnable) () -> halaman("Kamu ada di halaman.")}
            });
    }

    String namaJenis(int j) {
        if (j == 1) return "lobak";
        if (j == 2) return "tomat";
        if (j == 3) return "labu";
        return "tanaman";
    }

    String isiPetak() {
        int t = tanaman[petak];
        String s = "Petak " + (petak + 1) + ", ";
        if (t == 0) s += "rumput kosong.";
        else if (t == 1) s += "tanah sudah dicangkul.";
        else if (t == 2) s += "benih " + namaJenis(jenis[petak]) + ".";
        else if (t == 3) s += "tunas " + namaJenis(jenis[petak]) + ".";
        else if (t == 4) s += "daun " + namaJenis(jenis[petak]) + ".";
        else s += namaJenis(jenis[petak]) + " siap panen.";
        if (t >= 2 && t <= 4) s += (disiram[petak] || cuaca == 1) ? " Tanah basah." : " Belum disiram.";
        return s;
    }

    void lahan(String narasi) {
        suasana(cuaca == 1 || cuaca == 2 ? "hujan" : "amb_menu");
        menu(narasi, new Object[][]{
            {"PETAK SEBELUMNYA", (Runnable) () -> { petak = (petak + 5) % 6; lahan(isiPetak()); }},
            {"PETAK BERIKUTNYA", (Runnable) () -> { petak = (petak + 1) % 6; lahan(isiPetak()); }},
            {"AKSI DI PETAK INI", (Runnable) this::aksiPetak},
            {"LIHAT SEMUA PETAK", (Runnable) () -> {
                StringBuilder sb = new StringBuilder();
                int lama = petak;
                for (int i = 0; i < 6; i++) { petak = i; sb.append(isiPetak()).append(" "); }
                petak = lama;
                lahan(sb.toString());
            }},
            {"KEMBALI KE HALAMAN", (Runnable) () -> halaman("Kamu kembali ke halaman.")}
        });
    }

    void aksiPetak() {
        int t = tanaman[petak];
        int hemat = levelAlat >= 3 ? 2 : levelAlat == 2 ? 1 : 0;
        if (t == 0) {
            menu(isiPetak(), new Object[][]{
                {"CANGKUL", (Runnable) () -> {
                    if (musim == 3) { lahan("Tanah tertutup salju."); return; }
                    if (kerja(10, Math.max(2, 5 - hemat))) {
                        tanaman[petak] = 1; bunyi("mencangkul");
                        lahan("Petak " + (petak + 1) + " dicangkul. " + waktu() + ".");
                    }
                }},
                {"KEMBALI", (Runnable) () -> lahan(isiPetak())}
            });
        } else if (t == 1) {
            menu(isiPetak() + " Benih lobak " + benihLobak + ", tomat " + benihTomat + ", labu " + benihLabu + ".",
                new Object[][]{
                    {"TANAM LOBAK", (Runnable) () -> tanam(1)},
                    {"TANAM TOMAT", (Runnable) () -> tanam(2)},
                    {"TANAM LABU", (Runnable) () -> tanam(3)},
                    {"KEMBALI", (Runnable) () -> lahan(isiPetak())}
                });
        } else if (t == 5) {
            menu(isiPetak(), new Object[][]{
                {"PANEN", (Runnable) () -> {
                    if (kerja(10, 3)) {
                        if (jenis[petak] == 1) tasLobak++;
                        else if (jenis[petak] == 2) tasTomat++;
                        else tasLabu++;
                        String n = namaJenis(jenis[petak]);
                        tanaman[petak] = 1; jenis[petak] = 0; disiram[petak] = false;
                        bunyi("pilih_item");
                        lahan("Panen " + n + " dari petak " + (petak + 1) + ", masuk tas.");
                    }
                }},
                {"KEMBALI", (Runnable) () -> lahan(isiPetak())}
            });
        } else {
            menu(isiPetak(), new Object[][]{
                {"SIRAM", (Runnable) () -> {
                    if (disiram[petak] || cuaca == 1) { lahan("Tanah sudah basah."); return; }
                    if (kerja(10, Math.max(1, 3 - hemat))) {
                        disiram[petak] = true;
                        bunyi("siram");
                        lahan("Petak " + (petak + 1) + " disiram. " + waktu() + ".");
                    }
                }},
                {"KEMBALI", (Runnable) () -> lahan(isiPetak())}
            });
        }
    }

    void tanam(int j) {
        if (musim == 3) { lahan("Musim dingin, tidak bisa menanam."); return; }
        if ((j == 1 && musim != 0) || (j == 2 && musim != 1) || (j == 3 && musim != 2)) {
            lahan("Benih " + namaJenis(j) + " tidak cocok musim " + namaMusim[musim] + "."); return;
        }
        if (j == 1 && benihLobak <= 0) { lahan("Benih lobak habis."); return; }
        if (j == 2 && benihTomat <= 0) { lahan("Benih tomat habis."); return; }
        if (j == 3 && benihLabu <= 0) { lahan("Benih labu habis."); return; }
        if (kerja(10, 2)) {
            if (j == 1) benihLobak--; else if (j == 2) benihTomat--; else benihLabu--;
            tanaman[petak] = 2; jenis[petak] = j;
            bunyi("pilih_item");
            lahan("Menanam " + namaJenis(j) + " di petak " + (petak + 1) + ". Jangan lupa disiram.");
        }
    }

    void kandangAyam(String narasi) {
        menu(narasi, new Object[][]{
            {"AMBIL TELUR", (Runnable) () -> {
                if (telurSarang > 0 && kerja(10, 2)) {
                    telur += telurSarang; int n = telurSarang; telurSarang = 0;
                    bunyi("suara_ayam_saat_diberi_makan");
                    kandangAyam("Mengambil " + n + " telur. Telur di tas " + telur + ".");
                } else kandangAyam("Tidak ada telur.");
            }},
            {"BERI MAKAN AYAM", (Runnable) () -> {
                if (ayamMakan) { kandangAyam("Ayam sudah makan."); return; }
                if (pakanAyam < ayam) { kandangAyam("Pakan tidak cukup."); return; }
                if (kerja(10, 3)) { pakanAyam -= ayam; ayamMakan = true;
                    bunyi("suara_ayam_saat_diberi_makan");
                    kandangAyam("Ayam makan senang. Pakan tersisa " + pakanAyam + "."); }
            }},
            {"ELUS AYAM", (Runnable) () -> {
                if (!ayamElus && kerja(10, 1)) { ayamElus = true; hatiAyam++;
                    bunyi("suara_ayam_sat_dielus");
                    kandangAyam("Hati ayam " + hatiAyam + "."); }
                else kandangAyam("Sudah dielus hari ini.");
            }},
            {"TETASKAN TELUR", (Runnable) () -> {
                if (telur > 0 && tetasHari < 0) { telur--; tetasHari = 3; kandangAyam("Menetas dalam 3 hari."); }
                else kandangAyam(tetasHari >= 0 ? "Menetas dalam " + tetasHari + " hari." : "Tidak punya telur.");
            }},
            {"KELUAR KANDANG", (Runnable) () -> {
                bunyi("langkah_kaki_keluarkandang");
                halaman("Kembali ke halaman.");
            }}
        });
    }

    void kandangSapi(String narasi) {
        menu(narasi, new Object[][]{
            {"BERI MAKAN SAPI", (Runnable) () -> {
                if (sapiMakan) { kandangSapi("Sapi sudah makan."); return; }
                if (pakanTernak < sapi + domba) { kandangSapi("Pakan tidak cukup."); return; }
                if (kerja(20, 5)) { pakanTernak -= (sapi + domba); sapiMakan = true;
                    bunyi("suara_sapi_diberimakan");
                    kandangSapi("Makan senang. Pakan tersisa " + pakanTernak + "."); }
            }},
            {"PERAH SUSU", (Runnable) () -> {
                if (sudahPerah) { kandangSapi("Sudah diperah."); return; }
                if (!sapiMakan) { kandangSapi("Beri makan dulu."); return; }
                if (kerja(20, 5)) { sudahPerah = true; susu += sapi;
                    bunyi("suara_sapi_diberimakan");
                    kandangSapi("Dapat " + sapi + " susu. Susu di tas " + susu + "."); }
            }},
            {"SIKAT SAPI", (Runnable) () -> {
                if (!sapiSikat && kerja(10, 2)) { sapiSikat = true; hatiSapi++;
                    bunyi("suara_sapi_saat_disikat");
                    kandangSapi("Hati sapi " + hatiSapi + "."); }
                else kandangSapi("Sudah disikat.");
            }},
            {"GUNTING WOL", (Runnable) () -> {
                if (domba == 0) { kandangSapi("Belum punya domba."); return; }
                if (wolHari > 0) { kandangSapi("Wol tumbuh dalam " + wolHari + " hari."); return; }
                if (kerja(20, 5)) { wol += domba; wolHari = 7; bunyi("kambingkecil");
                    kandangSapi("Wol di tas " + wol + "."); }
            }},
            {"KELUAR KANDANG", (Runnable) () -> {
                bunyi("langkah_kaki_keluarkandang");
                halaman("Kembali ke halaman.");
            }}
        });
    }

    void persimpangan() {
        if (!kerja(20, 2)) return;
        bunyi("langkah_kaki_kedesa");
        menu("Di persimpangan. Kiri ke Desa. Kanan ke Hutan dan Sungai ikan air tawar. Lurus ke Laut ikan air asin. " + waktu() + ".",
            new Object[][]{
                {"KE DESA", (Runnable) () -> desa("Kamu sampai di desa.")},
                {"KE HUTAN", (Runnable) () -> hutan("Kamu ada di hutan.")},
                {"KE SUNGAI, IKAN AIR TAWAR", (Runnable) () -> memancing("sungai")},
                {"KE LAUT, IKAN AIR ASIN", (Runnable) () -> memancing("laut")},
                {"PULANG", (Runnable) () -> {
                    bunyi("langkah_kaki_pulang_kerumah");
                    halaman("Kamu pulang ke halaman.");
                }}
            });
    }

    void hutan(String narasi) {
        suasana(cuaca == 1 || cuaca == 2 ? "hujan" : "hutan");
        menu(narasi, new Object[][]{
            {"AMBIL JAMUR DAN BUNGA", (Runnable) () -> {
                if (kerja(20, 3)) { jamur++; bunga++; bunyi("pilih_item");
                    hutan("Jamur " + jamur + ", bunga " + bunga + "."); }
            }},
            {"TEBANG KAYU", (Runnable) () -> {
                if (kerja(30, 10)) { kayu += 10; bunyi("tebangkayu"); hutan("Kayu " + kayu + "."); }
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
            {"KEMBALI", (Runnable) this::persimpangan}
        });
    }

    void pilihLantaiTambang() {
        menu("Kamu ada di mulut tambang batu di belakang air terjun. Pilih lantai 1 sampai 10. Semakin dalam, stamina dipakai semakin besar, barang semakin langka. Lantai 1 sampai 3 tembaga, 4 sampai 6 perak, 7 sampai 8 emas, 9 permata, 10 berlian. Stamina kamu " + stamina + ".",
            new Object[][]{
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
                {"KELUAR TAMBANG", (Runnable) () -> hutan("Kamu keluar tambang.")}
            });
    }

    void tambang(int lantai, String narasi) {
        menu(narasi + " Memukul batu di lantai " + lantai + " memakai stamina " + (5 + lantai) +
            ". Stamina kamu " + stamina + ". Bijih " + bijih + ", permata " + permata +
            ", nilai hasil tambang " + nilaiTambang + ".",
            new Object[][]{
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
                {"KELUAR TAMBANG", (Runnable) () -> hutan("Kamu keluar tambang, kembali ke hutan.")}
            });
    }

    void pukulBatu(int lantai) {
        if (!kerja(20, 5 + lantai)) return;
        bunyi("mencangkul");
        int r = acak.nextInt(100);
        String dapat; int harga;
        if (lantai <= 3) {
            if (r < 45) { dapat = "bijih tembaga"; harga = 80 + lantai * 20; bijih++; }
            else if (r < 55) { dapat = "bijih perak"; harga = 200; bijih++; }
            else { dapat = "batu biasa"; harga = 0; }
        } else if (lantai <= 6) {
            if (r < 35) { dapat = "bijih perak"; harga = 250 + lantai * 20; bijih++; }
            else if (r < 50) { dapat = "bijih tembaga"; harga = 120; bijih++; }
            else if (r < 58) { dapat = "bijih emas"; harga = 500; bijih++; }
            else { dapat = "batu biasa"; harga = 0; }
        } else if (lantai <= 8) {
            if (r < 30) { dapat = "bijih emas"; harga = 600 + lantai * 50; bijih++; }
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
        String isi = laut
            ? "Ikan air asin: teri, selar, kembung, layur, tongkol, baronang, bawal, kuwe, kakap merah, tenggiri, kerapu, cakalang, tuna besar."
            : "Ikan air tawar: sepat, betok, tawes, mujair, nila, mas, lele, gabus, patin, baung, gurame, jelawat, belida, toman besar.";
        menu("Kamu ada di " + tempat + ". " + isi + " Umpan " + umpan + ", ikan di tas " + ikan + ".",
            new Object[][]{
                {"MEMANCING PAKAI UMPAN", (Runnable) () -> lemparPancing(tempat, true)},
                {"MEMANCING TANPA UMPAN", (Runnable) () -> lemparPancing(tempat, false)},
                {"KEMBALI", (Runnable) this::persimpangan}
            });
    }

    void lemparPancing(String tempat, boolean pakaiUmpan) {
        if (pakaiUmpan && umpan <= 0) {
            menu("Umpan habis. Beli di Toko Benih.",
                new Object[][]{
                    {"TANPA UMPAN", (Runnable) () -> lemparPancing(tempat, false)},
                    {"KEMBALI", (Runnable) this::persimpangan}
                });
            return;
        }
        if (!kerja(30, 3)) return;
        if (pakaiUmpan) umpan--;
        bunyi("lempar_kail");
        if (acak.nextInt(10) < (pakaiUmpan ? 8 : 5)) {
            String[][] daftar = tempat.equals("laut") ? ikanAsin : ikanTawar;
            int r = acak.nextInt(100);
            int indeks;
            if (r < (pakaiUmpan ? 50 : 70)) indeks = acak.nextInt(6);
            else if (r < (pakaiUmpan ? 85 : 95)) indeks = 6 + acak.nextInt(daftar.length - 9);
            else indeks = daftar.length - 3 + acak.nextInt(3);
            int harga = Integer.parseInt(daftar[indeks][1]);
            ikan++; nilaiIkan += harga;
            bunyi("tarik_pancing");
            menu("Dapat " + daftar[indeks][0] + ", harganya " + harga +
                (indeks >= daftar.length - 3 ? ". Wah, ikan langka!" : ".") +
                " Ikan di tas " + ikan + ", nilai " + nilaiIkan + ". Umpan " + umpan + ".",
                new Object[][]{
                    {"MEMANCING LAGI", (Runnable) () -> memancing(tempat)},
                    {"KEMBALI", (Runnable) this::persimpangan}
                });
        } else {
            menu("Ikan lepas. Umpan tersisa " + umpan + ".",
                new Object[][]{
                    {"MEMANCING LAGI", (Runnable) () -> memancing(tempat)},
                    {"KEMBALI", (Runnable) this::persimpangan}
                });
        }
    }

    void desa(String narasi) {
        suasana(cuaca == 1 || cuaca == 2 ? "hujan" : "pedesaan");
        String s = narasi + " Ada Toko Benih, Toko Perabot, Warung Makanan, Pandai Besi, Gereja, Masjid, Wihara, Kuil, Klinik, dan Alun-alun. " +
            namaGadis[0] + " di alun-alun, " + namaGadis[1] + " di Toko Benih, " +
            namaGadis[2] + " di peternakan ayam, " + namaGadis[3] + " di Klinik, " +
            namaGadis[4] + " di Penginapan.";
        if (tanggal == 8) s += " Hari ini Festival Desa.";
        menu(s, new Object[][]{
            {"TOKO BENIH", (Runnable) () -> { bunyi("buka_pintu"); toko(); }},
            {"TOKO PERABOT", (Runnable) () -> { bunyi("buka_pintu"); tokoPerabot(); }},
            {"WARUNG MAKANAN", (Runnable) () -> { bunyi("buka_pintu"); warung(); }},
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

    void tempatIbadah() {
        menu("Di desa ini ada Gereja, Masjid, Wihara, dan Kuil. Semua warga hidup rukun. Kamu mau berdoa di mana?",
            new Object[][]{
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
        stamina = Math.min(100, stamina + 15);
        for (int i = 0; i < 5; i++) hatiGadis[i]++;
        bunyi("buka_pintu");
        desa("Kamu masuk " + tempat + " dengan sopan dan berdoa dengan tenang. Hati kamu jadi damai. Stamina sekarang " + stamina + ". " + waktu() + ".");
    }

    void tokoPerabot() {
        menu("Penjaga Toko Perabot berkata: Selamat datang, " + nama + ". Uang kamu " + uang +
            ". Kulkas 1500, TV besar 1200, meja makan 800, lemari besar 1000, kasur besar 1000, dapur besar 2000.",
            new Object[][]{
                {"BELI KULKAS 1500", (Runnable) () -> beliPerabot(1500, "kulkas")},
                {"BELI TV BESAR 1200", (Runnable) () -> beliPerabot(1200, "tv")},
                {"BELI MEJA MAKAN 800", (Runnable) () -> beliPerabot(800, "meja")},
                {"BELI LEMARI BESAR 1000", (Runnable) () -> beliPerabot(1000, "lemari")},
                {"BELI KASUR BESAR 1000", (Runnable) () -> beliPerabot(1000, "kasur")},
                {"BELI DAPUR BESAR 2000", (Runnable) () -> beliPerabot(2000, "dapur")},
                {"KELUAR TOKO PERABOT", (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar Toko Perabot."); }}
            });
    }

    void beliPerabot(int harga, String apa) {
        boolean sudah = (apa.equals("kulkas") && kulkas) || (apa.equals("tv") && tvBesar) ||
            (apa.equals("meja") && mejaMakan) || (apa.equals("lemari") && lemariBesar) ||
            (apa.equals("kasur") && kasurBesar) || (apa.equals("dapur") && dapurBesar);
        if (sudah) { desa("Kamu sudah punya perabot itu di rumah."); return; }
        if (uang < harga) { desa("Uang tidak cukup. Uang " + uang + ", harga " + harga + "."); return; }
        uang -= harga;
        if (apa.equals("kulkas")) kulkas = true;
        else if (apa.equals("tv")) tvBesar = true;
        else if (apa.equals("meja")) mejaMakan = true;
        else if (apa.equals("lemari")) lemariBesar = true;
        else if (apa.equals("kasur")) kasurBesar = true;
        else if (apa.equals("dapur")) dapurBesar = true;
        bunyi("suara_pembayaran");
        simpan();
        desa("Berhasil dibeli dan diantar ke rumahmu. Uang sekarang " + uang + ".");
    }

    void warung() {
        menu("Penjaga Warung berkata: Makan apa hari ini, " + nama + "? Uang kamu " + uang +
            ". Nasi bungkus 50, mie goreng 60, roti 30, kopi 20. Makanan di tas " + makananWarung + ".",
            new Object[][]{
                {"BELI NASI BUNGKUS 50", (Runnable) () -> beliMakanan(50, "nasi bungkus")},
                {"BELI MIE GORENG 60", (Runnable) () -> beliMakanan(60, "mie goreng")},
                {"BELI ROTI 30", (Runnable) () -> beliMakanan(30, "roti")},
                {"BELI KOPI 20", (Runnable) () -> beliMakanan(20, "kopi")},
                {"MAKAN SEKARANG DARI TAS", (Runnable) () -> makanDariTas("warung")},
                {"KELUAR WARUNG", (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar Warung Makanan."); }}
            });
    }

    void beliMakanan(int harga, String apa) {
        if (uang < harga) { warung(); bicara("Uang tidak cukup."); return; }
        uang -= harga; makananWarung++;
        bunyi("suara_pembayaran");
        menu("Kamu membeli " + apa + ", masuk tas. Makanan warung di tas " + makananWarung + ". Uang sekarang " + uang + ".",
            new Object[][]{
                {"BELI LAGI", (Runnable) this::warung},
                {"KELUAR WARUNG", (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar Warung."); }}
            });
    }

    void pandaiBesi() {
        menu("Pandai besi berkata: Alat kamu level " + levelAlat + ". Bijih kamu " + bijih +
            ". Upgrade ke level 2 butuh bijih 5 dan uang 500. Level 3 butuh bijih 15 dan uang 1500.",
            new Object[][]{
                {"UPGRADE ALAT", (Runnable) () -> {
                    if (levelAlat >= 3) { desa("Alat kamu sudah level paling tinggi."); return; }
                    int butuhBijih = levelAlat == 1 ? 5 : 15;
                    int butuhUang = levelAlat == 1 ? 500 : 1500;
                    if (bijih < butuhBijih || uang < butuhUang) {
                        desa("Belum cukup. Butuh bijih " + butuhBijih + " dan uang " + butuhUang +
                            ". Bijih kamu " + bijih + ", uang " + uang + ".");
                        return;
                    }
                    bijih -= butuhBijih; uang -= butuhUang; levelAlat++;
                    bunyi("naiklevel");
                    desa("Alat kamu diupgrade jadi level " + levelAlat + ".");
                }},
                {"KELUAR PANDAI BESI", (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar Pandai Besi."); }}
            });
    }

    void pilihGadis(int mode) {
        String judul = mode == 0 ? "Mau bicara dengan siapa?" :
            mode == 1 ? "Mau beri hadiah ke siapa?" : "Mau melamar siapa?";
        menu(judul, new Object[][]{
            {(namaGadis[0] + ", PERPUSTAKAAN").toUpperCase(), (Runnable) () -> aksiGadis(0, mode)},
            {(namaGadis[1] + ", TOKO BENIH").toUpperCase(), (Runnable) () -> aksiGadis(1, mode)},
            {(namaGadis[2] + ", PETERNAKAN AYAM").toUpperCase(), (Runnable) () -> aksiGadis(2, mode)},
            {(namaGadis[3] + ", KLINIK").toUpperCase(), (Runnable) () -> aksiGadis(3, mode)},
            {(namaGadis[4] + ", PENGINAPAN").toUpperCase(), (Runnable) () -> aksiGadis(4, mode)},
            {"KEMBALI", (Runnable) () -> desa("Kamu kembali ke desa.")}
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
        else if (i == 1) kata = namaGadis[i] + " berkata: Selamat datang di Toko Benih. Aku suka tomat merah.";
        else if (i == 2) kata = namaGadis[i] + " berkata: Ayam-ayamku ramai. Aku suka telur segar.";
        else if (i == 3) kata = namaGadis[i] + " berkata: Jaga kesehatanmu. Aku suka jamur hutan.";
        else kata = namaGadis[i] + " berkata: Penginapan ramai. Aku suka susu segar.";
        desa(kata + " Hati " + namaGadis[i] + " sekarang " + warnaHati(hatiGadis[i]) + ".");
    }

    void hadiahGadis(int i) {
        if (hadiahGadis[i]) { desa(namaGadis[i] + " berkata: Sudah memberi hadiah hari ini."); return; }
        boolean cocok = false;
        if (i == 0 && bunga > 0) { bunga--; cocok = true; }
        else if (i == 1 && tasTomat > 0) { tasTomat--; cocok = true; }
        else if (i == 2 && telur > 0) { telur--; cocok = true; }
        else if (i == 3 && jamur > 0) { jamur--; cocok = true; }
        else if (i == 4 && susu > 0) { susu--; cocok = true; }
        if (cocok) {
            hadiahGadis[i] = true; hatiGadis[i] += 3;
            bunyi("beri_hadiah");
            desa("Kamu memberi " + sukaGadis[i] + " ke " + namaGadis[i] + ". Hatinya sekarang " + warnaHati(hatiGadis[i]) + ".");
        } else if (masakan > 0) {
            masakan--; hadiahGadis[i] = true; hatiGadis[i] += 2;
            bunyi("beri_hadiah");
            desa("Kamu memberi masakan ke " + namaGadis[i] + ". Hatinya " + warnaHati(hatiGadis[i]) + ".");
        } else desa("Kamu tidak punya " + sukaGadis[i] + " untuk " + namaGadis[i] + ".");
    }

    void lamar(int i) {
        if (menikah) { desa("Sudah menikah dengan " + istri + "."); return; }
        if (!punyaBuluBiru) { desa("Butuh bulu biru, beli di toko 1000."); return; }
        if (hatiGadis[i] < 40) { desa("Hati " + namaGadis[i] + " masih " + warnaHati(hatiGadis[i]) + "."); return; }
        punyaBuluBiru = false; menikah = true; istri = namaGadis[i]; hariMenikah = hari;
        bunyi("hadiah_cinta");
        desa("Kamu melamar " + istri + " dengan bulu biru. Dia menerima. " + istri + " tinggal di rumahmu.");
    }

    void toko() {
        menu(namaGadis[1] + " berkata: Selamat datang, " + nama + ". Uang " + uang +
            ". Benih lobak 50, tomat 80, labu 100. Umpan 20 dapat 5. Pakan ayam 10, pakan ternak 20. Ayam 500, sapi 2000, domba 1500, bulu biru 1000.",
            new Object[][]{
                {"BELI BENIH LOBAK 50", (Runnable) () -> beli(50, () -> benihLobak++)},
                {"BELI BENIH TOMAT 80", (Runnable) () -> beli(80, () -> benihTomat++)},
                {"BELI BENIH LABU 100", (Runnable) () -> beli(100, () -> benihLabu++)},
                {"BELI UMPAN 20", (Runnable) () -> beli(20, () -> umpan += 5)},
                {"BELI PAKAN AYAM 10", (Runnable) () -> beli(10, () -> pakanAyam += 10)},
                {"BELI PAKAN TERNAK 20", (Runnable) () -> beli(20, () -> pakanTernak += 10)},
                {"BELI AYAM 500", (Runnable) () -> beli(500, () -> ayam++)},
                {"BELI SAPI 2000", (Runnable) () -> beli(2000, () -> sapi++)},
                {"BELI DOMBA 1500", (Runnable) () -> beli(1500, () -> domba++)},
                {"BELI BULU BIRU 1000", (Runnable) () -> beli(1000, () -> punyaBuluBiru = true)},
                {"KELUAR TOKO", (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar toko."); }}
            });
    }

    void beli(int harga, Runnable dapat) {
        if (uang < harga) { toko(); bicara("Uang tidak cukup."); return; }
        uang -= harga; dapat.run();
        bunyi("suara_pembayaran");
        menu("Berhasil dibeli. Uang sekarang " + uang + ".",
            new Object[][]{
                {"BELANJA LAGI", (Runnable) this::toko},
                {"KELUAR TOKO", (Runnable) () -> { bunyi("tutup_pintu"); desa("Kamu keluar toko."); }}
            });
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
        for (int i = 0; i < 6; i++) {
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
        sapiMakan = false; sapiSikat = false; sudahPerah = false;
        bicaraGadis = new boolean[5];
        hadiahGadis = new boolean[5];
        ibadahHariIni = false;
        if (wolHari > 0) wolHari--;
        boolean menetas = false;
        if (tetasHari > 0) {
            tetasHari--;
            if (tetasHari == 0) { ayam++; tetasHari = -1; menetas = true;
                kabar.append("Telur menetas. Ayam sekarang ").append(ayam).append(". "); }
        }
        if (menikah && hariMenikah > 0 && hari - hariMenikah == 30) kabar.append(istri).append(" hamil. ");
        if (menikah && hariMenikah > 0 && hari - hariMenikah == 60) kabar.append("Bayi kalian lahir sehat. ");

        hari++; tanggal++; jam = 6; menit = 0; stamina = kasurBesar ? 120 : 100;
        if (tanggal > 30) {
            tanggal = 1; musim++;
            if (musim > 3) { musim = 0; tahun++; }
            kabar.append("Musim berganti jadi ").append(namaMusim[musim]).append(". ");
            for (int i = 0; i < 6; i++) {
                if (tanaman[i] >= 2 && ((jenis[i] == 1 && musim != 0) ||
                    (jenis[i] == 2 && musim != 1) || (jenis[i] == 3 && musim != 2))) {
                    tanaman[i] = 1; jenis[i] = 0;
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

    void simpan() {
        SharedPreferences.Editor e = getSharedPreferences("game", MODE_PRIVATE).edit();
        e.putString("nama", nama); e.putString("istri", istri);
        e.putInt("hari", hari); e.putInt("tanggal", tanggal);
        e.putInt("musim", musim); e.putInt("tahun", tahun);
        e.putInt("jam", jam); e.putInt("menit", menit);
        e.putInt("stamina", stamina); e.putInt("cuaca", cuaca);
        e.putInt("uang", uang); e.putInt("umpan", umpan);
        e.putInt("ikan", ikan); e.putInt("nilaiIkan", nilaiIkan);
        e.putInt("makananWarung", makananWarung); e.putInt("permata", permata);
        e.putInt("nilaiTambang", nilaiTambang); e.putInt("levelAlat", levelAlat);
        e.putInt("bijih", bijih); e.putInt("benihLobak", benihLobak);
        e.putInt("benihTomat", benihTomat); e.putInt("benihLabu", benihLabu);
        e.putInt("ayam", ayam); e.putInt("sapi", sapi); e.putInt("domba", domba);
        e.putInt("pakanAyam", pakanAyam); e.putInt("pakanTernak", pakanTernak);
        e.putInt("kayu", kayu); e.putInt("bunga", bunga);
        e.putInt("telur", telur); e.putInt("susu", susu);
        e.putInt("masakan", masakan); e.putInt("jamur", jamur);
        e.putBoolean("menikah", menikah); e.putBoolean("rumahBesar", rumahBesar);
        e.putBoolean("kulkas", kulkas); e.putBoolean("tvBesar", tvBesar);
        e.putBoolean("mejaMakan", mejaMakan); e.putBoolean("lemariBesar", lemariBesar);
        e.putBoolean("kasurBesar", kasurBesar); e.putBoolean("dapurBesar", dapurBesar);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) sb.append(tanaman[i]).append(",").append(jenis[i]).append(";");
        e.putString("lahan", sb.toString());
        StringBuilder sh = new StringBuilder();
        for (int i = 0; i < 5; i++) sh.append(hatiGadis[i]).append(",");
        e.putString("hatiGadis", sh.toString());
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
        uang = sp.getInt("uang", 500); umpan = sp.getInt("umpan", 5);
        ikan = sp.getInt("ikan", 0); nilaiIkan = sp.getInt("nilaiIkan", 0);
        makananWarung = sp.getInt("makananWarung", 0); permata = sp.getInt("permata", 0);
        nilaiTambang = sp.getInt("nilaiTambang", 0); levelAlat = sp.getInt("levelAlat", 1);
        bijih = sp.getInt("bijih", 0);
        benihLobak = sp.getInt("benihLobak", 9); benihTomat = sp.getInt("benihTomat", 0);
        benihLabu = sp.getInt("benihLabu", 0);
        ayam = sp.getInt("ayam", 1); sapi = sp.getInt("sapi", 1); domba = sp.getInt("domba", 0);
        pakanAyam = sp.getInt("pakanAyam", 10); pakanTernak = sp.getInt("pakanTernak", 20);
        kayu = sp.getInt("kayu", 0); bunga = sp.getInt("bunga", 0);
        telur = sp.getInt("telur", 0); susu = sp.getInt("susu", 0);
        masakan = sp.getInt("masakan", 0); jamur = sp.getInt("jamur", 0);
        menikah = sp.getBoolean("menikah", false); rumahBesar = sp.getBoolean("rumahBesar", false);
        kulkas = sp.getBoolean("kulkas", false); tvBesar = sp.getBoolean("tvBesar", false);
        mejaMakan = sp.getBoolean("mejaMakan", false); lemariBesar = sp.getBoolean("lemariBesar", false);
        kasurBesar = sp.getBoolean("kasurBesar", false); dapurBesar = sp.getBoolean("dapurBesar", false);
        try {
            String[] bagian = sp.getString("lahan", "").split(";");
            for (int i = 0; i < 6 && i < bagian.length; i++) {
                String[] x = bagian[i].split(",");
                tanaman[i] = Integer.parseInt(x[0]);
                jenis[i] = Integer.parseInt(x[1]);
            }
            String[] h = sp.getString("hatiGadis", "").split(",");
            for (int i = 0; i < 5 && i < h.length; i++) hatiGadis[i] = Integer.parseInt(h[i]);
        } catch (Exception ex) { }
        muatProfil();
        bangunPagi("Permainan dilanjutkan. ");
    }

    @Override protected void onPause() {
        super.onPause();
        if (dimulai) simpan();
        simpanProfil();
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tts = new TextToSpeech(this, status -> {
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
        teks.setText("Game Pertanian Audio\nTekan tombol MULAI");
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
        if (dimulai) simpan();
        simpanProfil();
        if (pemain != null) pemain.release();
        if (suasanaPemain != null) suasanaPemain.release();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}