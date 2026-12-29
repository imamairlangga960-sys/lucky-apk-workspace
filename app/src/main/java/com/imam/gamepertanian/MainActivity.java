package com.imam.gamepertanian;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {

    TextToSpeech tts;
    TextView teks;
    LinearLayout menuBox;
    boolean ttsSiap = false;
    boolean permainanDimulai = false;
    float kecepatan = 1.0f;
    float nada = 1.0f;
    String namaSuara = "";
    List<Voice> daftarSuara = new ArrayList<>();
    int indeksSuara = 0;
    Random acak = new Random();

    String nama = "Imam";
    String istri = "";
    int hari = 1, tanggal = 1, musim = 0, tahun = 1;
    int jam = 6, menit = 0;
    int uang = 500, stamina = 100;
    int cuaca = 0;
    int petak = 0;
    int[] tanaman = new int[6];
    int[] jenis = new int[6];
    boolean[] disiram = new boolean[6];

    int benihLobak = 9, benihTomat = 0, benihLabu = 0;
    int tasLobak = 0, tasTomat = 0, tasLabu = 0;
    int kotak = 0, nilaiKotak = 0;
    int telur = 0, susu = 0, wol = 0, ikan = 0, jamur = 0, bunga = 0, kayu = 0, bijih = 0, masakan = 0;
    int umpan = 5;
    int nilaiIkan = 0;

    String[][] ikanTawar = {
        {"ikan sepat", "40"}, {"ikan betok", "50"}, {"ikan tawes", "70"},
        {"ikan mujair", "80"}, {"ikan nila", "100"}, {"ikan mas", "120"},
        {"ikan lele", "130"}, {"ikan gabus", "180"}, {"ikan patin", "200"},
        {"ikan baung", "250"}, {"ikan gurame", "300"},
        {"ikan jelawat", "500"}, {"ikan belida", "700"}, {"ikan toman besar", "900"}
    };

    String[][] ikanAsin = {
        {"ikan teri", "30"}, {"ikan selar", "50"}, {"ikan kembung", "70"},
        {"ikan layur", "90"}, {"ikan tongkol", "120"}, {"ikan baronang", "150"},
        {"ikan bawal", "180"}, {"ikan kuwe", "220"}, {"ikan kakap merah", "280"},
        {"ikan tenggiri", "320"}, {"ikan kerapu", "450"},
        {"ikan cakalang", "550"}, {"ikan tuna besar", "900"}
    };

    int ayam = 1, telurSarang = 1, pakanAyam = 10, hatiAyam = 0;
    boolean ayamMakan = false, ayamElus = false;
    int tetasHari = -1;

    int sapi = 1, domba = 0, pakanTernak = 20, hatiSapi = 0;
    boolean sapiMakan = false, sapiSikat = false, sudahPerah = false;
    int wolHari = 0;

    String[] namaGadis = {"Maria", "Ani", "Sari", "Dewi", "Rina"};
    String[] kerjaGadis = {
        "penjaga perpustakaan di alun-alun",
        "penjaga Toko Benih",
        "penjaga peternakan ayam",
        "perawat di Klinik",
        "penjaga Penginapan"
    };
    String[] sukaGadis = {"bunga liar", "tomat", "telur", "jamur", "susu"};
    int[] hatiGadis = new int[5];
    boolean[] bicaraGadis = new boolean[5];
    boolean[] hadiahGadis = new boolean[5];

    boolean punyaBuluBiru = false, menikah = false, rumahBesar = false;
    int hariMenikah = -1;

    String[] namaMusim = {"Semi", "Panas", "Gugur", "Dingin"};
    String[] namaCuaca = {"cerah", "hujan", "badai", "salju"};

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
        if (ttsSiap) tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "game");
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
            b.setOnClickListener(v -> aksi.run());
            menuBox.addView(b);
        }
        bicara(narasi);
    }

    Button tombolPengaturan(String namaTombol, Runnable aksi) {
        Button b = new Button(this);
        b.setText(namaTombol);
        b.setTextSize(20);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 150);
        p.setMargins(15, 8, 15, 8);
        b.setLayoutParams(p);
        b.setOnClickListener(v -> aksi.run());
        menuBox.addView(b);
        return b;
    }

    EditText kolomNama(String isi, String petunjuk) {
        TextView label = new TextView(this);
        label.setText(petunjuk);
        label.setTextSize(18);
        menuBox.addView(label);
        EditText e = new EditText(this);
        e.setText(isi);
        e.setTextSize(20);
        e.setSingleLine(true);
        menuBox.addView(e);
        return e;
    }

    void simpanPengaturan() {
        SharedPreferences sp = getSharedPreferences("pengaturan", MODE_PRIVATE);
        SharedPreferences.Editor e = sp.edit();
        e.putFloat("kecepatan", kecepatan);
        e.putFloat("nada", nada);
        e.putString("namaSuara", namaSuara);
        e.putString("namaPetani", nama);
        for (int i = 0; i < 5; i++) e.putString("gadis" + i, namaGadis[i]);
        e.apply();
    }

    void muatPengaturan() {
        SharedPreferences sp = getSharedPreferences("pengaturan", MODE_PRIVATE);
        kecepatan = sp.getFloat("kecepatan", 1.0f);
        nada = sp.getFloat("nada", 1.0f);
        namaSuara = sp.getString("namaSuara", "");
        nama = sp.getString("namaPetani", "Imam");
        for (int i = 0; i < 5; i++) {
            String g = sp.getString("gadis" + i, "");
            if (g != null && !g.trim().isEmpty()) namaGadis[i] = g;
        }
    }

    void terapkanSuara() {
        if (!ttsSiap) return;
        tts.setSpeechRate(kecepatan);
        tts.setPitch(nada);
        if (!namaSuara.isEmpty()) {
            for (Voice v : daftarSuara) {
                if (v.getName().equals(namaSuara)) { tts.setVoice(v); break; }
            }
        }
    }

    void pengaturan() {
        menuBox.removeAllViews();
        EditText eNama = kolomNama(nama, "Nama petani");
        EditText[] eGadis = new EditText[5];
        String[] labelGadis = {"Nama gadis perpustakaan", "Nama gadis toko benih",
            "Nama gadis peternakan ayam", "Nama gadis klinik", "Nama gadis penginapan"};
        for (int i = 0; i < 5; i++) eGadis[i] = kolomNama(namaGadis[i], labelGadis[i]);

        tombolPengaturan("SIMPAN NAMA KARAKTER", () -> {
            String n = eNama.getText().toString().trim();
            if (!n.isEmpty()) nama = n;
            for (int i = 0; i < 5; i++) {
                String g = eGadis[i].getText().toString().trim();
                if (!g.isEmpty()) {
                    if (menikah && istri.equals(namaGadis[i])) istri = g;
                    namaGadis[i] = g;
                }
            }
            simpanPengaturan();
            pengaturan();
            bicara("Nama karakter disimpan. Petani bernama " + nama + ". Gadisnya " +
                namaGadis[0] + ", " + namaGadis[1] + ", " + namaGadis[2] + ", " +
                namaGadis[3] + ", dan " + namaGadis[4] + ".");
        });

        tombolPengaturan("KECEPATAN BICARA: " + kecepatan + " - TEKAN UNTUK GANTI", () -> {
            if (kecepatan < 0.9f) kecepatan = 1.0f;
            else if (kecepatan < 1.15f) kecepatan = 1.3f;
            else if (kecepatan < 1.45f) kecepatan = 1.6f;
            else kecepatan = 0.8f;
            terapkanSuara(); simpanPengaturan(); pengaturan();
            bicara("Kecepatan bicara sekarang " + kecepatan + ".");
        });

        tombolPengaturan("NADA SUARA: " + nada + " - TEKAN UNTUK GANTI", () -> {
            if (nada < 0.9f) nada = 1.0f;
            else if (nada < 1.15f) nada = 1.3f;
            else if (nada < 1.45f) nada = 1.6f;
            else nada = 0.7f;
            terapkanSuara(); simpanPengaturan(); pengaturan();
            bicara("Nada suara narator sekarang " + nada + ".");
        });

        tombolPengaturan("GANTI SUARA NARATOR", () -> {
            if (daftarSuara.isEmpty()) {
                bicara("Di HP ini hanya ada satu suara narator.");
                return;
            }
            indeksSuara = (indeksSuara + 1) % daftarSuara.size();
            Voice v = daftarSuara.get(indeksSuara);
            namaSuara = v.getName();
            terapkanSuara(); simpanPengaturan();
            bicara("Suara narator diganti. Ini suara nomor " + (indeksSuara + 1) +
                " dari " + daftarSuara.size() + " suara. Selamat pagi, " + nama + ".");
        });

        tombolPengaturan("TES SUARA NARATOR", () ->
            bicara("Selamat pagi, " + nama + ". Ini suara narator game pertanian audio. " +
                namaGadis[0] + " menunggu di alun-alun."));

        tombolPengaturan("KELUAR APLIKASI", this::tanyaKeluar);
        tombolPengaturan("KEMBALI KE MENU UTAMA", this::menuUtama);

        bicara("Pengaturan. Di sini ada nama karakter, kecepatan bicara, nada suara, " +
            "ganti suara narator, dan tes suara. Semua pengaturan tersimpan otomatis " +
            "saat aplikasi ditutup.");
    }

    void tanyaKeluar() {
        menu("Apakah kamu yakin ingin keluar aplikasi? Permainan dan pengaturan akan disimpan otomatis.",
            new Object[][]{
                {"YA, KELUAR APLIKASI", (Runnable) this::keluarTotal},
                {"TIDAK, KEMBALI MAIN", (Runnable) this::menuUtama}
            });
    }

    void keluarTotal() {
        simpanPengaturan();
        if (permainanDimulai) simpan();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        finishAndRemoveTask();
        System.exit(0);
    }

    @Override
    public void onBackPressed() {
        tanyaKeluar();
    }

    @Override
    protected void onPause() {
        super.onPause();
        simpanPengaturan();
        if (permainanDimulai) simpan();
    }

    boolean kerja(int menitKerja, int staminaKerja) {
        if (stamina < staminaKerja) {
            bicara("Stamina kamu tidak cukup. Kamu kelelahan. Sebaiknya pulang dan tidur, atau makan masakan.");
            return false;
        }
        stamina -= staminaKerja;
        menit += menitKerja;
        while (menit >= 60) { menit -= 60; jam++; }
        if (jam == 17 && menit == 0 && kotak > 0) {
            uang += nilaiKotak;
            bicara("Jam 5 sore. Kotak pengiriman diambil. Kamu dapat uang " + nilaiKotak + ". Uang sekarang " + uang + ".");
            kotak = 0; nilaiKotak = 0;
        }
        if (jam >= 22) {
            bicara("Sudah jam 10 malam. Kamu sangat mengantuk. Kamu pulang dan tidur.");
            tidur();
            return false;
        }
        return true;
    }

    void menuUtama() {
        menu("Selamat datang di Desa Harmoni. Game pertanian audio. Menu utama. Pilih Mulai Baru, Lanjutkan, Pengaturan, Cara Bermain, atau Keluar Aplikasi.",
            new Object[][]{
                {"MULAI BARU", (Runnable) () -> mulaiBaru(nama)},
                {"LANJUTKAN", (Runnable) this::muat},
                {"PENGATURAN", (Runnable) this::pengaturan},
                {"CARA BERMAIN", (Runnable) () -> menu(
                    "Cara bermain. Cangkul tanah, tanam benih sesuai musim, siram setiap hari, panen, masukkan ke kotak pengiriman, lalu tidur. Memancing di danau dapat ikan air tawar seperti mas, nila, lele, gurame. Memancing di pantai dapat ikan air asin seperti kembung, tongkol, tenggiri, kakap merah. Pakai umpan supaya lebih mudah dapat ikan langka.",
                    new Object[][]{{"KEMBALI", (Runnable) this::menuUtama}})},
                {"KELUAR APLIKASI", (Runnable) this::tanyaKeluar}
            });
    }

    void mulaiBaru(String n) {
        permainanDimulai = true;
        nama = n; istri = "";
        hari = 1; tanggal = 1; musim = 0; tahun = 1; jam = 6; menit = 0;
        uang = 500; stamina = 100; cuaca = 0; umpan = 5; nilaiIkan = 0;
        tanaman = new int[6]; jenis = new int[6]; disiram = new boolean[6];
        benihLobak = 9; benihTomat = 0; benihLabu = 0;
        tasLobak = 0; tasTomat = 0; tasLabu = 0; kotak = 0; nilaiKotak = 0;
        telur = 0; susu = 0; wol = 0; ikan = 0; jamur = 0; bunga = 0; kayu = 0; bijih = 0; masakan = 0;
        ayam = 1; telurSarang = 1; pakanAyam = 10; hatiAyam = 0; tetasHari = -1;
        sapi = 1; domba = 0; pakanTernak = 20; hatiSapi = 0;
        hatiGadis = new int[5];
        punyaBuluBiru = false; menikah = false; rumahBesar = false;
        menu("Baik, " + nama + ". Kamu mewarisi peternakan kakekmu di desa ini. Kakekmu meninggalkan rumah kecil, lahan kosong, uang 500, dan umpan pancing 5. Di desa ada " +
            namaGadis[0] + ", " + namaGadis[1] + ", " + namaGadis[2] + ", " + namaGadis[3] + ", dan " + namaGadis[4] + ".",
            new Object[][]{{"MULAI HARI PERTAMA", (Runnable) () -> bangunPagi("")}});
    }

    void bangunPagi(String kabar) {
        permainanDimulai = true;
        String s = kabar + "Selamat pagi, " + nama + ". " + statusSingkat() + " Kamu ada di dalam rumah.";
        if (menikah) s += " Istrimu " + istri + " menyapamu. Selamat pagi, " + nama + ", hari ini semangat ya.";
        if (tanggal == 8) s += " Hari ini ada Festival Desa di alun-alun.";
        if (cuaca == 2) s += " Badai besar. Kamu tidak bisa keluar rumah hari ini.";
        rumah(s);
    }

    void rumah(String narasi) {
        if (cuaca == 2) {
            menu(narasi, new Object[][]{
                {"LIHAT TAS", (Runnable) this::lihatTas},
                {"STATUS", (Runnable) () -> rumah(statusSingkat())},
                {"PENGATURAN", (Runnable) this::pengaturan},
                {"TIDUR", (Runnable) this::tidur},
                {"KELUAR APLIKASI", (Runnable) this::tanyaKeluar}
            });
            return;
        }
        if (rumahBesar) {
            menu(narasi, new Object[][]{
                {"KELUAR RUMAH", (Runnable) () -> halaman("Kamu keluar rumah. Anjingmu berlari mengelilingimu. Kamu ada di halaman.")},
                {"MEMASAK", (Runnable) this::memasak},
                {"MAKAN MASAKAN", (Runnable) this::makan},
                {"LIHAT TAS", (Runnable) this::lihatTas},
                {"PENGATURAN", (Runnable) this::pengaturan},
                {"TIDUR", (Runnable) this::tidur},
                {"KELUAR APLIKASI", (Runnable) this::tanyaKeluar}
            });
        } else {
            menu(narasi, new Object[][]{
                {"KELUAR RUMAH", (Runnable) () -> halaman("Kamu keluar rumah. Anjingmu berlari mengelilingimu. Kamu ada di halaman. Di depanmu lahan. Di kananmu kandang ayam. Di kirimu kandang sapi. Jalan ke desa ada di selatan.")},
                {"LIHAT TAS", (Runnable) this::lihatTas},
                {"STATUS", (Runnable) () -> rumah(statusSingkat())},
                {"PENGATURAN", (Runnable) this::pengaturan},
                {"TIDUR", (Runnable) this::tidur},
                {"KELUAR APLIKASI", (Runnable) this::tanyaKeluar}
            });
        }
    }

    void memasak() {
        if (telur > 0 && susu > 0) {
            telur--; susu--; masakan++;
            if (kerja(30, 5)) rumah("Kamu memasak. Jadi 1 masakan. Masakan sekarang " + masakan + ". " + waktu() + ".");
        } else rumah("Butuh 1 telur dan 1 susu. Telur " + telur + ", susu " + susu + ".");
    }

    void makan() {
        if (masakan > 0) {
            masakan--; stamina = Math.min(100, stamina + 40);
            rumah("Kamu makan masakan. Stamina sekarang " + stamina + ".");
        } else rumah("Kamu tidak punya masakan.");
    }

    void lihatTas() {
        String s = "Isi tas. Benih lobak " + benihLobak + ". Benih tomat " + benihTomat + ". Benih labu " + benihLabu +
            ". Lobak " + tasLobak + ". Tomat " + tasTomat + ". Labu " + tasLabu +
            ". Telur " + telur + ". Susu " + susu + ". Wol " + wol +
            ". Ikan " + ikan + ", nilainya " + nilaiIkan +
            ". Umpan pancing " + umpan + ". Jamur " + jamur + ". Bunga " + bunga +
            ". Kayu " + kayu + ". Bijih " + bijih + ". Masakan " + masakan + ".";
        menu(s, new Object[][]{{"KEMBALI KE RUMAH", (Runnable) () -> rumah("Kamu ada di dalam rumah.")},
            {"KE HALAMAN", (Runnable) () -> halaman("Kamu ada di halaman peternakan.")}});
    }

    void halaman(String narasi) {
        menu(narasi, new Object[][]{
            {"PERGI KE LAHAN", (Runnable) () -> lahan("Kamu ada di lahan pertanian. Ada 6 petak tanah. " + isiPetak())},
            {"KOTAK PENGIRIMAN", (Runnable) this::kotakMenu},
            {"KANDANG AYAM", (Runnable) () -> kandangAyam("Kamu ada di kandang ayam. Kamu punya " + ayam + " ayam. Ada " + telurSarang + " telur di sarang. Pakan ayam " + pakanAyam + ".")},
            {"KANDANG SAPI", (Runnable) () -> kandangSapi("Kamu ada di kandang besar. Kamu punya " + sapi + " sapi dan " + domba + " domba. Pakan " + pakanTernak + ".")},
            {"ELUS ANJING", (Runnable) () -> halaman("Anjingmu senang sekali, ekornya bergoyang.")},
            {"NAIK KUDA KE DESA", (Runnable) () -> { if (kerja(10, 0)) desa("Kamu menunggang kuda ke desa. Sampai lebih cepat."); }},
            {"PERGI KE DESA ATAU HUTAN", (Runnable) this::persimpangan},
            {"MASUK RUMAH", (Runnable) () -> rumah("Kamu masuk rumah.")},
            {"STATUS", (Runnable) () -> halaman(statusSingkat())}
        });
    }

    void kotakMenu() {
        int total = tasLobak + tasTomat + tasLabu + telur + susu + wol + ikan + jamur;
        menu("Kotak pengiriman. Isinya " + kotak + " barang, nilainya " + nilaiKotak + ". Yang bisa dimasukkan ada " + total + " barang, termasuk ikan senilai " + nilaiIkan + ".",
            new Object[][]{
                {"MASUKKAN SEMUA HASIL", (Runnable) () -> {
                    int nilai = tasLobak * 100 + tasTomat * 150 + tasLabu * 200 + telur * 50 + susu * 100 + wol * 300 + nilaiIkan + jamur * 70;
                    kotak += total; nilaiKotak += nilai;
                    tasLobak = 0; tasTomat = 0; tasLabu = 0; telur = 0; susu = 0; wol = 0; ikan = 0; nilaiIkan = 0; jamur = 0;
                    halaman("Semua hasil masuk kotak. Nilainya " + nilai + ". Diambil jam 5 sore, atau dibayar saat tidur.");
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
        else if (t == 1) s += "tanah sudah dicangkul, siap ditanam.";
        else if (t == 2) s += "benih " + namaJenis(jenis[petak]) + ".";
        else if (t == 3) s += "tunas " + namaJenis(jenis[petak]) + " kecil.";
        else if (t == 4) s += "daun " + namaJenis(jenis[petak]) + ".";
        else s += namaJenis(jenis[petak]) + " siap panen.";
        if (t >= 2 && t <= 4) s += (disiram[petak] || cuaca == 1) ? " Tanahnya basah." : " Belum disiram, tanahnya kering.";
        return s;
    }

    void lahan(String narasi) {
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
        if (t == 0) {
            menu(isiPetak() + " Mau cangkul?", new Object[][]{
                {"CANGKUL", (Runnable) () -> { if (musim == 3) { lahan("Tanah tertutup salju."); return; } if (kerja(10, 5)) { tanaman[petak] = 1; lahan("Kamu mencangkul petak " + (petak + 1) + ". Tanah siap ditanam. " + waktu() + "."); } }},
                {"KEMBALI", (Runnable) () -> lahan(isiPetak())}});
        } else if (t == 1) {
            menu(isiPetak() + " Benih lobak " + benihLobak + ", tomat " + benihTomat + ", labu " + benihLabu + ".",
                new Object[][]{
                    {"TANAM LOBAK", (Runnable) () -> tanam(1)},
                    {"TANAM TOMAT", (Runnable) () -> tanam(2)},
                    {"TANAM LABU", (Runnable) () -> tanam(3)},
                    {"KEMBALI", (Runnable) () -> lahan(isiPetak())}});
        } else if (t == 5) {
            menu(isiPetak(), new Object[][]{
                {"PANEN", (Runnable) () -> { if (kerja(10, 3)) {
                    if (jenis[petak] == 1) tasLobak++; else if (jenis[petak] == 2) tasTomat++; else tasLabu++;
                    String n = namaJenis(jenis[petak]);
                    tanaman[petak] = 1; jenis[petak] = 0; disiram[petak] = false;
                    lahan("Kamu memanen " + n + " dari petak " + (petak + 1) + ". Masuk tas. " + waktu() + ".");
                } }},
                {"KEMBALI", (Runnable) () -> lahan(isiPetak())}});
        } else {
            menu(isiPetak(), new Object[][]{
                {"SIRAM", (Runnable) () -> {
                    if (disiram[petak] || cuaca == 1) { lahan("Tanahnya sudah basah."); return; }
                    if (kerja(10, 3)) { disiram[petak] = true; lahan("Kamu menyiram petak " + (petak + 1) + ". Tanah jadi basah. " + waktu() + "."); }
                }},
                {"LIHAT TANAMAN", (Runnable) () -> lahan(isiPetak())},
                {"KEMBALI", (Runnable) () -> lahan(isiPetak())}});
        }
    }

    void tanam(int j) {
        if (musim == 3) { lahan("Musim dingin, tidak bisa menanam."); return; }
        if ((j == 1 && musim != 0) || (j == 2 && musim != 1) || (j == 3 && musim != 2)) {
            lahan("Benih " + namaJenis(j) + " tidak cocok untuk musim " + namaMusim[musim] + "."); return;
        }
        if (j == 1 && benihLobak <= 0) { lahan("Benih lobak habis."); return; }
        if (j == 2 && benihTomat <= 0) { lahan("Benih tomat habis."); return; }
        if (j == 3 && benihLabu <= 0) { lahan("Benih labu habis."); return; }
        if (kerja(10, 2)) {
            if (j == 1) benihLobak--; else if (j == 2) benihTomat--; else benihLabu--;
            tanaman[petak] = 2; jenis[petak] = j;
            lahan("Kamu menanam " + namaJenis(j) + " di petak " + (petak + 1) + ". Jangan lupa disiram.");
        }
    }

    void kandangAyam(String narasi) {
        menu(narasi, new Object[][]{
            {"AMBIL TELUR", (Runnable) () -> {
                if (telurSarang > 0 && kerja(10, 2)) { telur += telurSarang; int n = telurSarang; telurSarang = 0; kandangAyam("Kamu mengambil " + n + " telur. Telur di tas " + telur + "."); }
                else kandangAyam("Tidak ada telur di sarang.");
            }},
            {"BERI MAKAN AYAM", (Runnable) () -> {
                if (ayamMakan) { kandangAyam("Ayam sudah makan."); return; }
                if (pakanAyam < ayam) { kandangAyam("Pakan ayam tidak cukup."); return; }
                if (kerja(10, 3)) { pakanAyam -= ayam; ayamMakan = true; kandangAyam("Ayam makan dengan senang. Pakan tersisa " + pakanAyam + "."); }
            }},
            {"ELUS AYAM", (Runnable) () -> {
                if (!ayamElus && kerja(10, 1)) { ayamElus = true; hatiAyam++; kandangAyam("Ayam sayang padamu. Hati ayam " + hatiAyam + "."); }
                else kandangAyam("Ayam sudah dielus hari ini.");
            }},
            {"TETASKAN TELUR", (Runnable) () -> {
                if (telur > 0 && tetasHari < 0) { telur--; tetasHari = 3; kandangAyam("Telur ditetaskan. Menetas dalam 3 hari."); }
                else kandangAyam(tetasHari >= 0 ? "Telur menetas dalam " + tetasHari + " hari." : "Tidak punya telur.");
            }},
            {"KELUAR KANDANG", (Runnable) () -> halaman("Kamu kembali ke halaman.")}
        });
    }

    void kandangSapi(String narasi) {
        menu(narasi, new Object[][]{
            {"BERI MAKAN SAPI", (Runnable) () -> {
                if (sapiMakan) { kandangSapi("Sapi sudah makan."); return; }
                if (pakanTernak < sapi + domba) { kandangSapi("Pakan tidak cukup."); return; }
                if (kerja(20, 5)) { pakanTernak -= (sapi + domba); sapiMakan = true; kandangSapi("Sapi dan domba makan dengan senang. Pakan tersisa " + pakanTernak + "."); }
            }},
            {"PERAH SUSU", (Runnable) () -> {
                if (sudahPerah) { kandangSapi("Sapi sudah diperah."); return; }
                if (!sapiMakan) { kandangSapi("Beri makan dulu."); return; }
                if (kerja(20, 5)) { sudahPerah = true; susu += sapi; kandangSapi("Dapat " + sapi + " botol susu. Susu di tas " + susu + "."); }
            }},
            {"SIKAT SAPI", (Runnable) () -> {
                if (!sapiSikat && kerja(10, 2)) { sapiSikat = true; hatiSapi++; kandangSapi("Hati sapi " + hatiSapi + "."); }
                else kandangSapi("Sapi sudah disikat.");
            }},
            {"GUNTING WOL DOMBA", (Runnable) () -> {
                if (domba == 0) { kandangSapi("Belum punya domba."); return; }
                if (wolHari > 0) { kandangSapi("Wol tumbuh lagi dalam " + wolHari + " hari."); return; }
                if (kerja(20, 5)) { wol += domba; wolHari = 7; kandangSapi("Wol di tas " + wol + "."); }
            }},
            {"KELUAR KANDANG", (Runnable) () -> halaman("Kamu kembali ke halaman.")}
        });
    }

    void persimpangan() {
        if (!kerja(20, 2)) return;
        menu("Di persimpangan. Ke kiri ke Desa. Ke kanan ke Hutan dan Danau, ikan air tawar. Lurus ke Pantai, ikan air asin. " + waktu() + ".",
            new Object[][]{
                {"KE DESA", (Runnable) () -> desa("Kamu sampai di desa.")},
                {"KE HUTAN", (Runnable) () -> hutan("Kamu ada di hutan. Ada jamur, kayu, dan bunga liar.")},
                {"KE DANAU, IKAN AIR TAWAR", (Runnable) () -> memancing("danau")},
                {"KE PANTAI, IKAN AIR ASIN", (Runnable) () -> memancing("pantai")},
                {"PULANG KE PETERNAKAN", (Runnable) () -> halaman("Kamu pulang ke halaman.")}
            });
    }

    void hutan(String narasi) {
        menu(narasi, new Object[][]{
            {"AMBIL JAMUR DAN BUNGA", (Runnable) () -> { if (kerja(20, 3)) { jamur++; bunga++; hutan("Dapat 1 jamur dan 1 bunga. Jamur " + jamur + ", bunga " + bunga + "."); } }},
            {"TEBANG KAYU", (Runnable) () -> { if (kerja(30, 10)) { kayu += 10; hutan("Kayu kamu " + kayu + "."); } }},
            {"KE DANAU MEMANCING", (Runnable) () -> memancing("danau")},
            {"KE TAMBANG", (Runnable) () -> tambang("Kamu ada di tambang lantai 1.")},
            {"TUKANG KAYU, PERBESAR RUMAH", (Runnable) () -> {
                if (rumahBesar) hutan("Rumah sudah besar, ada dapur.");
                else if (uang >= 2000 && kayu >= 100) { uang -= 2000; kayu -= 100; rumahBesar = true; hutan("Rumah diperbesar, sekarang ada dapur."); }
                else hutan("Butuh uang 2000 dan kayu 100. Uang " + uang + ", kayu " + kayu + ".");
            }},
            {"KEMBALI", (Runnable) this::persimpangan}
        });
    }

    void memancing(String tempat) {
        String isi = tempat.equals("pantai")
            ? "Ikan air asin di sini: teri, selar, kembung, layur, tongkol, baronang, bawal, kuwe, kakap merah, tenggiri, kerapu, cakalang, tuna besar."
            : "Ikan air tawar di sini: sepat, betok, tawes, mujair, nila, mas, lele, gabus, patin, baung, gurame, jelawat, belida, toman besar.";
        menu("Kamu ada di " + tempat + ". " + isi + " Umpan kamu " + umpan + ". Ikan di tas " + ikan + ", nilainya " + nilaiIkan + ".",
            new Object[][]{
                {"MEMANCING PAKAI UMPAN", (Runnable) () -> lemparPancing(tempat, true)},
                {"MEMANCING TANPA UMPAN", (Runnable) () -> lemparPancing(tempat, false)},
                {"KEMBALI", (Runnable) this::persimpangan}
            });
    }

    void lemparPancing(String tempat, boolean pakaiUmpan) {
        if (pakaiUmpan && umpan <= 0) {
            menu("Umpan kamu habis. Beli umpan di Toko Benih seharga 20 untuk 5 umpan.",
                new Object[][]{{"MEMANCING TANPA UMPAN", (Runnable) () -> lemparPancing(tempat, false)},
                    {"KEMBALI", (Runnable) this::persimpangan}});
            return;
        }
        if (!kerja(30, 3)) return;
        if (pakaiUmpan) umpan--;
        int peluang = pakaiUmpan ? 8 : 5;
        if (acak.nextInt(10) < peluang) {
            String[][] daftar = tempat.equals("pantai") ? ikanAsin : ikanTawar;
            int r = acak.nextInt(100);
            int indeks;
            if (pakaiUmpan) {
                if (r < 50) indeks = acak.nextInt(6);
                else if (r < 85) indeks = 6 + acak.nextInt(daftar.length - 9);
                else indeks = daftar.length - 3 + acak.nextInt(3);
            } else {
                if (r < 70) indeks = acak.nextInt(6);
                else if (r < 95) indeks = 6 + acak.nextInt(daftar.length - 9);
                else indeks = daftar.length - 3 + acak.nextInt(3);
            }
            String namaIkan = daftar[indeks][0];
            int harga = Integer.parseInt(daftar[indeks][1]);
            ikan++;
            nilaiIkan += harga;
            String langka = indeks >= daftar.length - 3 ? " Wah, ini ikan langka!" : "";
            menu("Ada ikan menyambar. Kamu menarik pancing. Dapat " + namaIkan +
                " dari " + (tempat.equals("pantai") ? "air asin" : "air tawar") +
                ". Harganya " + harga + "." + langka +
                " Ikan di tas " + ikan + ", total nilai ikan " + nilaiIkan +
                ". Umpan tersisa " + umpan + ". " + waktu() + ".",
                new Object[][]{{"MEMANCING LAGI", (Runnable) () -> memancing(tempat)},
                    {"KEMBALI", (Runnable) this::persimpangan}});
        } else {
            menu("Ikan menyambar, tapi lepas. Umpan tersisa " + umpan + ". " + waktu() + ".",
                new Object[][]{{"MEMANCING LAGI", (Runnable) () -> memancing(tempat)},
                    {"KEMBALI", (Runnable) this::persimpangan}});
        }
    }

    void tambang(String narasi) {
        menu(narasi, new Object[][]{
            {"PUKUL BATU", (Runnable) () -> {
                if (!kerja(20, 10)) return;
                int r = acak.nextInt(10);
                if (r < 5) { bijih++; tambang("Dapat bijih tembaga. Bijih " + bijih + "."); }
                else if (r < 7) { bijih += 3; tambang("Dapat bijih emas. Bijih " + bijih + "."); }
                else tambang("Hanya batu biasa. Stamina " + stamina + ".");
            }},
            {"KELUAR TAMBANG", (Runnable) () -> hutan("Kamu kembali ke hutan.")}
        });
    }

    void desa(String narasi) {
        String s = narasi + " " + namaGadis[0] + " di alun-alun, " + namaGadis[1] + " di Toko Benih, " +
            namaGadis[2] + " di peternakan ayam, " + namaGadis[3] + " di Klinik, " +
            namaGadis[4] + " di Penginapan.";
        if (tanggal == 8) s += " Hari ini Festival Desa.";
        menu(s, new Object[][]{
            {"TOKO BENIH", (Runnable) this::toko},
            {"BICARA DENGAN GADIS", (Runnable) () -> pilihGadis(0)},
            {"BERI HADIAH KE GADIS", (Runnable) () -> pilihGadis(1)},
            {"LIHAT HATI SEMUA GADIS", (Runnable) () -> {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < 5; i++) sb.append(namaGadis[i]).append(", ").append(kerjaGadis[i])
                    .append(", suka ").append(sukaGadis[i]).append(", hati ").append(warnaHati(hatiGadis[i])).append(". ");
                desa(sb.toString());
            }},
            {"LAMAR GADIS", (Runnable) () -> pilihGadis(2)},
            {"IKUT FESTIVAL", (Runnable) () -> {
                if (tanggal != 8) { desa("Tidak ada festival hari ini. Festival tanggal 8."); return; }
                if (!kerja(60, 5)) return;
                for (int i = 0; i < 5; i++) hatiGadis[i]++;
                desa("Kamu menang lomba memasak juara pertama. Semua gadis makin menyukaimu.");
            }},
            {"PENGATURAN", (Runnable) this::pengaturan},
            {"PULANG KE PETERNAKAN", (Runnable) () -> { if (kerja(20, 2)) halaman("Kamu pulang ke halaman. " + waktu() + "."); }}
        });
    }

    void pilihGadis(int mode) {
        String judul = mode == 0 ? "Mau bicara dengan siapa?" :
            mode == 1 ? "Mau beri hadiah ke siapa?" : "Mau melamar siapa? Harus punya bulu biru dan hati oranye.";
        menu(judul, new Object[][]{
            {namaGadis[0].toUpperCase() + ", PERPUSTAKAAN", (Runnable) () -> aksiGadis(0, mode)},
            {namaGadis[1].toUpperCase() + ", TOKO BENIH", (Runnable) () -> aksiGadis(1, mode)},
            {namaGadis[2].toUpperCase() + ", PETERNAKAN AYAM", (Runnable) () -> aksiGadis(2, mode)},
            {namaGadis[3].toUpperCase() + ", KLINIK", (Runnable) () -> aksiGadis(3, mode)},
            {namaGadis[4].toUpperCase() + ", PENGINAPAN", (Runnable) () -> aksiGadis(4, mode)},
            {"KEMBALI", (Runnable) () -> desa("Kamu kembali ke desa.")}
        });
    }

    void aksiGadis(int i, int mode) {
        if (mode == 0) bicaraGadis(i);
        else if (mode == 1) hadiahGadis(i);
        else lamar(i);
    }

    void bicaraGadis(int i) {
        if (!bicaraGadis[i]) { bicaraGadis[i] = true; hatiGadis[i]++; }
        String kata;
        if (i == 0) kata = namaGadis[i] + " berkata: Pagi, " + nama + ". Aku membaca buku tanaman musim " + namaMusim[musim] + ". Aku suka bunga liar.";
        else if (i == 1) kata = namaGadis[i] + " berkata: Selamat datang di Toko Benih, " + nama + ". Aku paling suka tomat merah.";
        else if (i == 2) kata = namaGadis[i] + " berkata: Ayam-ayamku ramai sekali. Aku suka telur segar.";
        else if (i == 3) kata = namaGadis[i] + " berkata: Jaga kesehatanmu, " + nama + ". Aku suka jamur hutan untuk obat.";
        else kata = namaGadis[i] + " berkata: Penginapan ramai hari ini. Aku suka susu segar.";
        desa(kata + " Hati " + namaGadis[i] + " sekarang " + warnaHati(hatiGadis[i]) + ".");
    }

    void hadiahGadis(int i) {
        if (hadiahGadis[i]) { desa(namaGadis[i] + " berkata: Sudah memberi hadiah hari ini, terima kasih."); return; }
        boolean cocok = false;
        if (i == 0 && bunga > 0) { bunga--; cocok = true; }
        else if (i == 1 && tasTomat > 0) { tasTomat--; cocok = true; }
        else if (i == 2 && telur > 0) { telur--; cocok = true; }
        else if (i == 3 && jamur > 0) { jamur--; cocok = true; }
        else if (i == 4 && susu > 0) { susu--; cocok = true; }
        if (cocok) {
            hadiahGadis[i] = true; hatiGadis[i] += 3;
            desa("Kamu memberi " + sukaGadis[i] + " ke " + namaGadis[i] + ". Dia berkata: Ini kesukaanku, terima kasih " + nama + ". Hati " + namaGadis[i] + " sekarang " + warnaHati(hatiGadis[i]) + ".");
        } else if (masakan > 0) {
            masakan--; hadiahGadis[i] = true; hatiGadis[i] += 2;
            desa("Kamu memberi masakan ke " + namaGadis[i] + ". Hatinya sekarang " + warnaHati(hatiGadis[i]) + ".");
        } else {
            desa("Kamu tidak punya " + sukaGadis[i] + " untuk " + namaGadis[i] + ".");
        }
    }

    void lamar(int i) {
        if (menikah) { desa("Kamu sudah menikah dengan " + istri + "."); return; }
        if (!punyaBuluBiru) { desa("Butuh bulu biru, beli di toko seharga 1000."); return; }
        if (hatiGadis[i] < 40) { desa("Hati " + namaGadis[i] + " masih " + warnaHati(hatiGadis[i]) + ", belum siap dilamar."); return; }
        punyaBuluBiru = false; menikah = true; istri = namaGadis[i]; hariMenikah = hari;
        desa("Kamu memberi bulu biru ke " + istri + ". Dia berkata: Iya, aku mau menikah denganmu, " + nama + ". Pernikahan di gereja, semua warga memberi selamat. " + istri + " sekarang tinggal di rumahmu.");
    }

    void toko() {
        menu(namaGadis[1] + " berkata: Selamat datang, " + nama + ". Uang kamu " + uang + ". Benih lobak 50, tomat 80, labu 100. Umpan pancing 20 dapat 5. Pakan ayam 10, pakan ternak 20. Ayam 500, sapi 2000, domba 1500, bulu biru 1000.",
            new Object[][]{
                {"BELI BENIH LOBAK 50", (Runnable) () -> beli(50, () -> benihLobak++)},
                {"BELI BENIH TOMAT 80", (Runnable) () -> beli(80, () -> benihTomat++)},
                {"BELI BENIH LABU 100", (Runnable) () -> beli(100, () -> benihLabu++)},
                {"BELI UMPAN PANCING 20", (Runnable) () -> beli(20, () -> umpan += 5)},
                {"BELI PAKAN AYAM 10", (Runnable) () -> beli(10, () -> pakanAyam += 10)},
                {"BELI PAKAN TERNAK 20", (Runnable) () -> beli(20, () -> pakanTernak += 10)},
                {"BELI AYAM 500", (Runnable) () -> beli(500, () -> ayam++)},
                {"BELI SAPI 2000", (Runnable) () -> beli(2000, () -> sapi++)},
                {"BELI DOMBA 1500", (Runnable) () -> beli(1500, () -> domba++)},
                {"BELI BULU BIRU 1000", (Runnable) () -> beli(1000, () -> punyaBuluBiru = true)},
                {"KELUAR TOKO", (Runnable) () -> desa("Kamu keluar toko.")}
            });
    }

    void beli(int harga, Runnable dapat) {
        if (uang < harga) { tokoUlang("Uang tidak cukup. Uang " + uang + ", harga " + harga + "."); return; }
        uang -= harga;
        dapat.run();
        tokoUlang("Berhasil dibeli. Uang sekarang " + uang + ".");
    }

    void tokoUlang(String s) {
        menu(s, new Object[][]{{"BELANJA LAGI", (Runnable) this::toko},
            {"KELUAR TOKO", (Runnable) () -> desa("Kamu keluar toko.")}});
    }

    void tidur() {
        StringBuilder kabar = new StringBuilder();
        if (kotak > 0) {
            uang += nilaiKotak;
            kabar.append("Uang penjualan kemarin ").append(nilaiKotak).append(". Uang sekarang ").append(uang).append(". ");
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
        if (wolHari > 0) wolHari--;
        if (tetasHari > 0) {
            tetasHari--;
            if (tetasHari == 0) { ayam++; tetasHari = -1; kabar.append("Telur menetas. Ayam sekarang ").append(ayam).append(". "); }
        }
        if (menikah && hariMenikah > 0 && hari - hariMenikah == 30)
            kabar.append(istri).append(" hamil. ");
        if (menikah && hariMenikah > 0 && hari - hariMenikah == 60)
            kabar.append("Bayi kalian lahir dengan sehat. ");

        hari++; tanggal++; jam = 6; menit = 0; stamina = 100;
        if (tanggal > 30) {
            tanggal = 1; musim++;
            if (musim > 3) { musim = 0; tahun++; }
            kabar.append("Musim berganti jadi ").append(namaMusim[musim]).append(". ");
            for (int i = 0; i < 6; i++) {
                if (tanaman[i] >= 2 && ((jenis[i] == 1 && musim != 0) || (jenis[i] == 2 && musim != 1) || (jenis[i] == 3 && musim != 2))) {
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
        bangunPagi(kabar.toString());
    }

    void simpan() {
        SharedPreferences sp = getSharedPreferences("game", MODE_PRIVATE);
        SharedPreferences.Editor e = sp.edit();
        e.putString("nama", nama);
        e.putString("istri", istri);
        e.putInt("hari", hari); e.putInt("tanggal", tanggal); e.putInt("musim", musim); e.putInt("tahun", tahun);
        e.putInt("jam", jam); e.putInt("menit", menit); e.putInt("stamina", stamina); e.putInt("cuaca", cuaca);
        e.putInt("uang", uang); e.putInt("umpan", umpan); e.putInt("ikan", ikan); e.putInt("nilaiIkan", nilaiIkan);
        e.putInt("benihLobak", benihLobak); e.putInt("benihTomat", benihTomat); e.putInt("benihLabu", benihLabu);
        e.putInt("ayam", ayam); e.putInt("sapi", sapi); e.putInt("domba", domba);
        e.putInt("pakanAyam", pakanAyam); e.putInt("pakanTernak", pakanTernak);
        e.putBoolean("menikah", menikah); e.putBoolean("rumahBesar", rumahBesar);
        e.putInt("kayu", kayu); e.putInt("bunga", bunga);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) sb.append(tanaman[i]).append(",").append(jenis[i]).append(";");
        e.putString("lahan", sb.toString());
        StringBuilder sh = new StringBuilder();
        for (int i = 0; i < 5; i++) sh.append(hatiGadis[i]).append(",");
        e.putString("hatiGadis", sh.toString());
        e.apply();
        simpanPengaturan();
    }

    void muat() {
        SharedPreferences sp = getSharedPreferences("game", MODE_PRIVATE);
        if (!sp.contains("nama")) { menuUtama(); bicara("Belum ada permainan disimpan. Pilih Mulai Baru."); return; }
        permainanDimulai = true;
        nama = sp.getString("nama", nama);
        istri = sp.getString("istri", "");
        hari = sp.getInt("hari", 1); tanggal = sp.getInt("tanggal", 1); musim = sp.getInt("musim", 0); tahun = sp.getInt("tahun", 1);
        jam = sp.getInt("jam", 6); menit = sp.getInt("menit", 0); stamina = sp.getInt("stamina", 100); cuaca = sp.getInt("cuaca", 0);
        uang = sp.getInt("uang", 500); umpan = sp.getInt("umpan", 5); ikan = sp.getInt("ikan", 0); nilaiIkan = sp.getInt("nilaiIkan", 0);
        benihLobak = sp.getInt("benihLobak", 9); benihTomat = sp.getInt("benihTomat", 0); benihLabu = sp.getInt("benihLabu", 0);
        ayam = sp.getInt("ayam", 1); sapi = sp.getInt("sapi", 1); domba = sp.getInt("domba", 0);
        pakanAyam = sp.getInt("pakanAyam", 10); pakanTernak = sp.getInt("pakanTernak", 20);
        menikah = sp.getBoolean("menikah", false); rumahBesar = sp.getBoolean("rumahBesar", false);
        kayu = sp.getInt("kayu", 0); bunga = sp.getInt("bunga", 0);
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
        bangunPagi("Permainan dilanjutkan. ");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        muatPengaturan();
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int hasil = tts.setLanguage(new Locale("id", "ID"));
                if (hasil != TextToSpeech.LANG_MISSING_DATA && hasil != TextToSpeech.LANG_NOT_SUPPORTED) {
                    ttsSiap = true;
                    daftarSuara.clear();
                    if (tts.getVoices() != null) {
                        for (Voice v : tts.getVoices()) {
                            if (v.getLocale() != null && "id".equals(v.getLocale().getLanguage())) {
                                daftarSuara.add(v);
                            }
                        }
                    }
                    terapkanSuara();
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

        setContentView(root);
    }

    @Override
    protected void onDestroy() {
        simpanPengaturan();
        if (permainanDimulai) simpan();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}