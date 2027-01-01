package com.osojeksurabaya;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.*;
import android.speech.tts.TextToSpeech;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity implements TextToSpeech.OnInitListener{
LinearLayout layout;TextView teksInfo;TextToSpeech tts;
boolean ttsSiap=false,aplikasiAktif=true;
Handler handler=new Handler();Random acak=new Random();
String namaKarakter="Imam",namaIstri="Belum menikah",namaKucing="Mpus";
String namaSwalayan="Swalayan Joyoboyo",namaSerbaguna="Toko Serbaguna Joyoboyo",namaSPBU="SPBU Joyoboyo";
int volumeNarator=90,kecepatanNarator=100;
String[] namaHari={"Senin","Selasa","Rabu","Kamis","Jumat","Sabtu","Minggu"};
String[] namaBulan={"Januari","Februari","Maret","April","Mei","Juni","Juli","Agustus","September","Oktober","November","Desember"};
int[] hariPerBulan={31,28,31,30,31,30,31,31,30,31,30,31};
int indeksHari=0,tanggal=1,bulan=0,tahun=2030,jam=5,menit=0;
String[] daftarCuaca={"Panas","Mendung","Hujan"};String cuaca="Panas";
int stamina=100,lapar=100,kondisiKendaraan=100;
String[] daftarLokasi=("Terminal Joyoboyo,Stasiun Wonokromo,Kebun Binatang Surabaya,Royal Plaza,RSAL Dr Ramelan,Masjid Al Akbar,Terminal Bungurasih,Bandara Juanda,Stasiun Gubeng,Stasiun Pasar Turi,Stasiun Surabaya Kota,Pelabuhan Tanjung Perak,Jembatan Suramadu,Kenjeran Park,Pantai Kenjeran,Tunjungan Plaza,Plaza Surabaya,Galaxy Mall,Pakuwon Mall,Ciputra World,Grand City Mall,Pasar Atom,ITC Surabaya,WTC Surabaya,Surabaya Town Square,Marvell City,City of Tomorrow,Trans Icon Mall,Lenmarc Mall,East Coast Center,Pasar Turi,Pasar Wonokromo,Pasar Keputran,Pasar Genteng,Pasar Blauran,Pasar Pabean,Pasar Kapasan,Pasar Krukah,Pasar Pucang,Pasar Manyar,Pasar Soponyono,Pasar Pegirian,Pasar Dupak,Pasar Kembang,Pasar Simo,Pasar Tandes,Pasar Balongsari,Pasar Sememi,Pasar Lakarsantri,Pasar Wiyung,RSUD Dr Soetomo,RSUD Dr Mohamad Soewandhie,RS Bhayangkara Surabaya,RS Islam Surabaya,RS Premier Surabaya,RS Siloam Surabaya,RS Husada Utama,RS Adi Husada Undaan,RS Mitra Keluarga Waru,RS Bunda Surabaya,RSAL Tanjung Perak,RS Jiwa Menur,Universitas Airlangga Kampus A,Universitas Airlangga Kampus B,Universitas Airlangga Kampus C,ITS Sukolilo,Universitas Negeri Surabaya Lidah,Universitas Negeri Surabaya Ketintang,UIN Sunan Ampel,Universitas Surabaya,Universitas Kristen Petra,Universitas Ciputra,Universitas Wijaya Kusuma,Universitas Narotama,Universitas 17 Agustus 1945,Universitas Dr Soetomo,Universitas Muhammadiyah Surabaya,Politeknik Elektronika Negeri Surabaya,Politeknik Perkapalan Negeri Surabaya,Akademi Angkatan Laut,STIESIA Surabaya,Universitas PGRI Adi Buana,SMA Negeri 1 Surabaya,SMA Negeri 2 Surabaya,SMA Negeri 5 Surabaya,SMA Negeri 6 Surabaya,SMA Negeri 9 Surabaya,SMA Negeri 15 Surabaya,SMK Negeri 1 Surabaya,SMK Negeri 2 Surabaya,SMK Negeri 5 Surabaya,SMK Negeri 6 Surabaya,SMP Negeri 1 Surabaya,SMP Negeri 3 Surabaya,SMP Negeri 12 Surabaya,SMP Negeri 19 Surabaya,SMP Negeri 22 Surabaya,Alun Alun Surabaya,Taman Bungkul,Taman Prestasi,Taman Flora,Taman Mundu,Taman Pelangi,Taman Apsari,Monumen Kapal Selam,Monumen Tugu Pahlawan,Museum Sepuluh Nopember,Museum House of Sampoerna,Kampung Lawas Maspion,Kampung Arab Ampel,Masjid Ampel,Masjid Cheng Ho,Masjid Al Falah,Masjid Mujahidin,Gereja Kathedral Surabaya,Klenteng Sanggar Agung,Pura Agung Jagat Karana,Vihara Buddhayana,Jalan Tunjungan,Jalan Darmo,Jalan Ahmad Yani,Jalan Mayjen Sungkono,Jalan HR Muhammad,Jalan Raya Gubeng,Jalan Pemuda,Jalan Basuki Rahmat,Jalan Diponegoro,Jalan Raya Mastrip,Jalan Raya Wiyung,Jalan Raya Menganti,Jalan Raya Lakarsantri,Jalan Kenjeran,Jalan Perak Barat,Jalan Perak Timur,Jalan Rajawali,Jalan Kembang Jepun,Jalan Kapasan,Jalan Undaan,Kawasan Rungkut Industri,Kawasan SIER Rungkut,Kawasan Margomulyo,Kawasan Tandes,Kawasan Benowo,Kawasan Pakal,Kawasan Sambikerep,Kawasan Citraland,Kawasan Pakuwon Indah,Kawasan Graha Famili,Kawasan Darmo Permai,Kawasan Dukuh Kupang,Kawasan Kupang Indah,Kawasan Gayungan,Kawasan Ketintang,Kawasan Pagesangan,Kawasan Jambangan,Kawasan Karang Pilang,Kawasan Waru Gunung,Kawasan Kedurus,Kawasan Kebraon,Kawasan Gunung Anyar,Kawasan Medokan Ayu,Kawasan Wonorejo,Kawasan Keputih,Kawasan Sukolilo,Kawasan Mulyorejo,Kawasan Tambaksari,Kawasan Simokerto,Kawasan Bubutan,Kawasan Krembangan,Kawasan Pabean Cantian,Kawasan Semampir,Kawasan Bulak,Kawasan Asemrowo,Kawasan Sukomanunggal,Kawasan Sawahan,Kawasan Tegalsari,Kawasan Genteng,Kawasan Gubeng,Kawasan Wonokromo,Kawasan Dukuh Pakis,Kawasan Wiyung,Kawasan Lakarsantri").split(",");
String[][] tujuanLuarKota={{"Terminal Larangan Sidoarjo","25"},{"Terminal Bunder Gresik","22"},{"Terminal Kertajaya Mojokerto","45"},{"Terminal Bayuangga Probolinggo","95"},{"Terminal Arjosari Malang","85"},{"Terminal Landungsari Malang","90"},{"Terminal Batu","100"},{"Terminal Kepuhsari Jombang","65"},{"Terminal Anjuk Ladang Nganjuk","115"},{"Terminal Purboyo Madiun","165"},{"Terminal Seloaji Ponorogo","190"},{"Terminal Gayatri Tulungagung","150"},{"Terminal Patria Blitar","160"},{"Terminal Tamanan Kediri","125"},{"Terminal Rajekwesi Bojonegoro","110"},{"Terminal Kertonegoro Ngawi","180"},{"Terminal Maospati Magetan","170"},{"Terminal Surodakan Trenggalek","170"},{"Terminal Tawang Alun Jember","200"},{"Terminal Minak Koncar Lumajang","150"},{"Terminal Bangkalan Madura","40"},{"Terminal Sri Tanjung Banyuwangi","280"}};
String[] ruteDipakai={"Jalan Joyoboyo","Jalan Darmo"};
String persimpangan="",arahBenar="";boolean sudahPersimpangan=false;
String[] daftarPenumpang={"Budi","Sari","Agus","Rina","Dewi","Joko","Ani","Rudi","Maya","Eko"};
String[] namaWanita={"Putri","Ayu","Intan","Nabila","Sinta","Rahma","Diah","Laras","Wulan","Fitri"};
String[] jenisDaftar={"Anak Sekolah","Mahasiswa","Orang Kantoran Buru-Buru","Ibu-Ibu Bawa Belanjaan","Orang Tua","Turis","Penumpang Biasa","Penumpang Biasa"};
String jenisPenumpang="Penumpang Biasa";
String[] rintangan={"mobil mogok","pohon tumbang","gerobak bakso","truk parkir","jalan berlubang besar","kucing menyeberang","becak berhenti","tumpukan pasir"};
String[] obrolanCinta={"Dia tersenyum, enak ya diantar sama Mas.","Dia cerita pekerjaannya.","Dia tertawa dengar cerita Mas.","Dia bilang kalau order lagi maunya sama Mas.","Dia tanya Mas tinggal di mana.","Dia bilang Mas orangnya sabar ya."};
int urutanObrolan=0;
String[][] bumbuDapur={{"Bawang Merah","8000"},{"Bawang Putih","7000"},{"Cabai","10000"},{"Garam","3000"},{"Gula","15000"},{"Merica","5000"},{"Ketumbar","4000"},{"Kunyit","3000"},{"Jahe","5000"},{"Lengkuas","3000"},{"Serai","2000"},{"Daun Salam","2000"},{"Kecap","12000"},{"Saus","10000"},{"Minyak Goreng","20000"},{"Tepung","12000"},{"Beras 5 Kilo","60000"},{"Kopi Bubuk","15000"},{"Teh Celup","8000"}};
String[][] sayurMayur={{"Kangkung","3000"},{"Bayam","3000"},{"Sawi","4000"},{"Wortel","6000"},{"Kentang","10000"},{"Tomat","6000"},{"Terong","5000"},{"Kacang Panjang","5000"},{"Buncis","6000"},{"Kubis","5000"},{"Brokoli","12000"},{"Jagung","5000"},{"Labu","7000"},{"Timun","4000"}};
String[][] frozenFood={{"Ikan","25000"},{"Ayam","35000"},{"Daging Sapi","90000"},{"Daging Kambing","80000"},{"Udang","60000"},{"Cumi","55000"},{"Bakso","20000"},{"Sosis","25000"},{"Nugget","30000"},{"Makanan Kucing","15000"}};
String[][] peralatanMandi={{"Sabun","5000"},{"Sampo","15000"},{"Pasta Gigi","10000"},{"Sikat Gigi","5000"},{"Handuk","30000"},{"Sabun Cuci Muka","18000"},{"Deodoran","20000"},{"Tisu","8000"}};
String[][] minumanEsKrim={{"Air Mineral","5000"},{"Teh Botol","6000"},{"Kopi Kaleng","8000"},{"Susu","7000"},{"Jus","10000"},{"Soda","7000"},{"Es Teh","5000"},{"Es Krim Coklat","10000"},{"Es Krim Vanila","10000"},{"Es Krim Stroberi","10000"}};
String[][] pakaianPria={{"Kemeja Pria Biru Muda","80000","kemeja lengan panjang warna biru muda kancing putih kantong dada kiri"},{"Kemeja Pria Putih","80000","kemeja lengan panjang warna putih kancing hitam"},{"Kemeja Pria Hijau Kotak","75000","kemeja lengan pendek warna hijau daun motif kotak-kotak"},{"Kaos Pria Hitam Motor","50000","kaos lengan pendek warna hitam gambar motor besar"},{"Kaos Pria Merah Surabaya","50000","kaos lengan pendek warna merah tulisan Surabaya"},{"Kaos Pria Abu-Abu Panjang","55000","kaos lengan panjang warna abu-abu polos"},{"Jaket Pria Coklat","120000","jaket warna coklat tua resleting depan ada tudung"},{"Jaket Pria Hitam","120000","jaket warna hitam resleting depan kantong kiri kanan"},{"Hoodie Pria Biru Tua","110000","hoodie warna biru tua kantong depan tudung kepala"},{"Celana Panjang Pria Hitam","90000","celana panjang kain warna hitam"},{"Celana Panjang Pria Coklat","90000","celana panjang kain warna coklat muda"},{"Celana Pendek Pria Abu-Abu","60000","celana pendek selutut warna abu-abu kantong cargo"},{"Celana Pendek Pria Hitam","60000","celana pendek warna hitam"},{"Celana Jeans Pria Biru Tua","130000","celana jeans panjang warna biru tua jahitan kuning"},{"Celana Jeans Pria Hitam","130000","celana jeans panjang warna hitam"},{"Sarung Hijau Hitam","70000","sarung kotak-kotak hijau dan hitam"},{"Sarung Biru Putih","70000","sarung kotak-kotak biru dan putih"},{"Peci Hitam","40000","peci hitam beludru"},{"Topi Merah","45000","topi warna merah"},{"Sepatu Kets Pria Hitam","150000","sepatu kets warna hitam sol putih"},{"Sepatu Kets Pria Putih","150000","sepatu kets warna putih garis biru"},{"Sepatu Kulit Pria Coklat","200000","sepatu kulit warna coklat tua"},{"Sepatu Pantofel Pria Hitam","180000","sepatu pantofel warna hitam mengkilap"},{"Sandal Jepit Pria Biru","30000","sandal jepit warna biru"},{"Sandal Gunung Pria Hitam","90000","sandal gunung warna hitam tali pengikat"}};
String[][] pakaianWanita={{"Blouse Wanita Putih","80000","blouse lengan panjang warna putih pita kecil di leher"},{"Blouse Wanita Pink","80000","blouse lengan panjang warna pink kancing depan"},{"Kaos Wanita Pink Bunga","50000","kaos lengan pendek warna pink gambar bunga"},{"Kaos Wanita Kuning Kupu","50000","kaos lengan pendek warna kuning gambar kupu-kupu"},{"Kaos Wanita Ungu Panjang","55000","kaos lengan panjang warna ungu muda polos"},{"Gamis Hijau","150000","gamis panjang warna hijau daun lengan panjang"},{"Gamis Biru Tua Bunga","150000","gamis panjang warna biru tua motif bunga kecil"},{"Daster Batik Ungu","60000","daster batik warna ungu kancing depan"},{"Daster Pink Polkadot","60000","daster warna merah muda motif polkadot"},{"Rok Coklat Muda","80000","rok panjang warna coklat muda lipit-lipit"},{"Rok Hitam","80000","rok panjang warna hitam"},{"Celana Panjang Wanita Krem","90000","celana panjang kain warna krem"},{"Celana Panjang Wanita Hitam","90000","celana panjang kain warna hitam"},{"Celana Jeans Wanita Biru Muda","130000","celana jeans panjang warna biru muda"},{"Celana Jeans Wanita Putih","130000","celana jeans panjang warna putih"},{"Hijab Pink Lembut","50000","hijab segi empat warna pink lembut"},{"Hijab Coklat Susu","50000","hijab segi empat warna coklat susu"},{"Hijab Instan Hitam","55000","hijab instan warna hitam"},{"Kerudung Putih","45000","kerudung warna putih"},{"Sepatu Kets Wanita Putih Pink","150000","sepatu kets warna putih garis pink"},{"Sepatu Flat Wanita Krem","120000","sepatu flat warna krem pita kecil"},{"Sepatu Hak Wanita Hitam","140000","sepatu hak rendah warna hitam"},{"Sandal Wanita Pink","70000","sandal wanita warna pink bunga kecil"},{"Sandal Jepit Wanita Ungu","30000","sandal jepit warna ungu"}};
String[][] menuWarung={{"Nasi Rawon","20000"},{"Soto Lamongan","15000"},{"Pecel Madiun","12000"},{"Rujak Cingur","18000"},{"Tahu Tek","13000"},{"Lontong Balap","12000"},{"Sate Madura","20000"},{"Nasi Campur","15000"},{"Ayam Goreng","18000"},{"Lele Goreng","15000"},{"Mie Goreng","13000"},{"Nasi Goreng","15000"},{"Es Teh","5000"},{"Es Jeruk","6000"},{"Es Degan","10000"},{"Kopi","5000"},{"Susu Hangat","7000"},{"Teh Hangat","4000"},{"Jeruk Hangat","5000"}};
String[][] daftarMotor={{"Honda BeAT","Matik","0","90","1000000"},{"Honda Scoopy","Matik","0","90","1200000"},{"Honda Vario 160","Matik","0","110","1800000"},{"Honda PCX 160","Matik","0","115","2200000"},{"Yamaha NMAX","Matik","0","115","2200000"},{"Yamaha Aerox","Matik","0","115","2000000"},{"Honda Supra X","Bebek","4","100","1200000"},{"Honda Revo","Bebek","4","90","900000"},{"Yamaha Jupiter Z1","Bebek","4","100","1100000"},{"Yamaha Vixion","Kopling","5","130","2500000"},{"Honda CBR150R","Kopling","5","140","3500000"},{"Yamaha R15","Kopling","5","140","3500000"},{"Honda CRF150L","Kopling","5","120","3000000"},{"Kawasaki KLX","Kopling","5","120","3000000"}};
String[][] daftarMobil={{"Daihatsu Ayla","Mobil","6","160","8000000"},{"Toyota Agya","Mobil","6","160","8500000"},{"Honda Brio","Mobil","6","170","10000000"},{"Daihatsu Sigra","Mobil","6","160","9000000"},{"Toyota Calya","Mobil","6","160","9500000"},{"Toyota Avanza","Mobil","6","180","15000000"},{"Daihatsu Xenia","Mobil","6","180","14000000"},{"Suzuki Ertiga","Mobil","6","180","15000000"},{"Toyota Rush","Mobil","6","190","18000000"},{"Daihatsu Terios","Mobil","6","190","17000000"},{"Toyota Innova","Mobil","6","200","22000000"},{"Toyota Fortuner","Mobil","6","220","30000000"},{"Mitsubishi Pajero Sport","Mobil","6","220","30000000"}};
String lokasiSekarang="Jalan Bumi Arjo",kendaraanDipakai="Motor Bebek";
boolean pakaiMobil=false,kendaraanManual=true;int jumlahGigi=4,kecepatanMaksDipakai=80;
HashSet<String> kendaraanDimiliki=new HashSet<>();
String penumpang="",tujuan="";int jarakKm=0,tarif=0;boolean orderanLuarKota=false;
int totalUang=1000000,saldoPendapatan=0,saldoPengeluaran=0,totalOrderan=0,bensin=100;
ArrayList<String> isiTas=new ArrayList<>(),isiKulkas=new ArrayList<>(),isiRakBumbu=new ArrayList<>(),isiLemari=new ArrayList<>(),mejaMakan=new ArrayList<>();
String bajuDipakai="kaos biasa",celanaDipakai="celana biasa",sepatuDipakai="sandal biasa";
boolean kucingLapar=false;String wanitaSpesial="";boolean penumpangSpesial=false;
int orderSejakSpesial=3,rasaCinta=0;boolean sudahMenikah=false;
boolean punyaSpringBed=false,punyaKulkas2Pintu=false,punyaTvBesar=false,punyaAC=false;
boolean sedangMengemudi=false,mesinMenyala=false;int kecepatan=0,gigi=0;
boolean gasTerkunci=false;int sisaMeter=0,urutanJalan=0,jarakSejakJalan=0,hitungDetik=0;
boolean jasHujanDipakai=false,lampuMenyala=false,sudahDiingatkanLampu=false,sudahDiingatkanHujan=false;
Button tombolKunciGas,tombolBelokKiri,tombolBelokKanan,tombolJasHujan,tombolLampu;
int jedaKejadian=0;boolean adaRintangan=false;String namaRintangan="";
int jarakRintangan=0;boolean sudahDiingatkan150=false,lampuMerah=false;
int detikLampuMerah=0;boolean palangKeretaTurun=false,sedangTilang=false;
String masakanDipilih="";String[] tahapMasak=new String[0];int urutanTahap=0;

protected void onCreate(Bundle s){super.onCreate(s);tts=new TextToSpeech(this,this);
wanitaSpesial=pilih(namaWanita);kendaraanDimiliki.add("Motor Bebek");cuaca=pilih(daftarCuaca);
muatProfile();ScrollView scroll=new ScrollView(this);layout=new LinearLayout(this);
layout.setOrientation(LinearLayout.VERTICAL);layout.setPadding(40,40,40,40);
scroll.addView(layout);setContentView(scroll);menuRumah();handler.postDelayed(this::jalanTerus,1000);}
public void onInit(int status){if(status==TextToSpeech.SUCCESS){tts.setLanguage(new Locale("id","ID"));ttsSiap=true;
bicara("Selamat datang di OS Ojek Surabaya, Mas "+namaKarakter+". Hari ini "+teksTanggal()+". "+teksJam()+". Cuaca "+cuaca.toLowerCase()+". Uang sekarang "+formatRupiah(totalUang)+". Stamina "+stamina+", lapar "+lapar+". Di rumah Jalan Bumi Arjo, ada kucing "+namaKucing+". Keluar rumah, ambil motor di garasi, lalu berangkat.");}}
protected void onPause(){super.onPause();aplikasiAktif=false;if(tts!=null)tts.stop();simpanProfile();}
protected void onResume(){super.onResume();aplikasiAktif=true;}
public void onBackPressed(){menuKeluarGame();}
void menuKeluarGame(){bersih();teksInfo.setText("Keluar dari game?\nJika kamu keluar dari game, profile akan tersimpan otomatis.");
tombol("Keluar",v->{simpanProfile();bicara("Profile tersimpan otomatis. Sampai jumpa.");handler.postDelayed(this::finish,1500);});
tombol("Lanjutkan",v->{menuRumah();bicara("Lanjutkan permainan.");});
bicara("Jika kamu keluar dari game, profile akan tersimpan otomatis. Keluar atau lanjutkan?");}
String faseJam(){if(jam>=5&&jam<11)return"pagi";if(jam>=11&&jam<15)return"siang";if(jam>=15&&jam<19)return"sore";return"malam";}
String teksJam(){return"Jam "+String.format(Locale.US,"%02d.%02d",jam,menit)+" "+faseJam();}
void tambahWaktu(int t){menit+=t;while(menit>=60){menit-=60;jam++;lapar=Math.max(0,lapar-4);stamina=Math.max(0,stamina-3);
if(jam>=24){jam-=24;hariBerikutnyaTanpaJam();}}}
void hariBerikutnyaTanpaJam(){indeksHari=(indeksHari+1)%7;tanggal++;int maks=hariPerBulan[bulan];
if(bulan==1&&tahun%4==0)maks=29;if(tanggal>maks){tanggal=1;bulan++;if(bulan>11){bulan=0;tahun++;}}
cuaca=pilih(daftarCuaca);if(acak.nextInt(2)==0)kucingLapar=true;}
void hariBerikutnya(){hariBerikutnyaTanpaJam();jam=5;menit=0;stamina=100;lapar=Math.max(lapar,70);lampuMenyala=false;}
String teksBadan(){return"Stamina: "+stamina+"\nLapar: "+lapar+"\nKondisi kendaraan: "+kondisiKendaraan+" persen";}
String peringatanBadan(){String s="";if(lapar<30)s+=" Perut bunyi, lapar. Makan bekal atau mampir warung.";
if(stamina<30)s+=" Badan capek, istirahat atau tidur.";
if(kondisiKendaraan<30)s+=" Kendaraan bunyi-bunyi, servis di bengkel.";
if(jam>=22)s+=" Sudah malam, pulang istirahat.";return s;}
void simpanProfile(){SharedPreferences.Editor e=getSharedPreferences("profile",MODE_PRIVATE).edit();
e.putBoolean("ada",true);e.putString("namaKarakter",namaKarakter);e.putString("namaIstri",namaIstri);
e.putString("namaKucing",namaKucing);e.putString("namaSwalayan",namaSwalayan);
e.putString("namaSerbaguna",namaSerbaguna);e.putString("namaSPBU",namaSPBU);
e.putString("wanitaSpesial",wanitaSpesial);e.putString("cuaca",cuaca);
e.putString("kendaraanDipakai",kendaraanDipakai);e.putString("bajuDipakai",bajuDipakai);
e.putString("celanaDipakai",celanaDipakai);e.putString("sepatuDipakai",sepatuDipakai);
e.putInt("volumeNarator",volumeNarator);e.putInt("kecepatanNarator",kecepatanNarator);
e.putInt("indeksHari",indeksHari);e.putInt("tanggal",tanggal);e.putInt("bulan",bulan);
e.putInt("tahun",tahun);e.putInt("jam",jam);e.putInt("menit",menit);e.putInt("stamina",stamina);
e.putInt("lapar",lapar);e.putInt("kondisiKendaraan",kondisiKendaraan);e.putInt("totalUang",totalUang);
e.putInt("saldoPendapatan",saldoPendapatan);e.putInt("saldoPengeluaran",saldoPengeluaran);
e.putInt("totalOrderan",totalOrderan);e.putInt("bensin",bensin);e.putInt("rasaCinta",rasaCinta);
e.putBoolean("sudahMenikah",sudahMenikah);e.putBoolean("punyaSpringBed",punyaSpringBed);
e.putBoolean("punyaKulkas2Pintu",punyaKulkas2Pintu);e.putBoolean("punyaTvBesar",punyaTvBesar);
e.putBoolean("punyaAC",punyaAC);e.putBoolean("pakaiMobil",pakaiMobil);
e.putBoolean("kendaraanManual",kendaraanManual);e.putInt("jumlahGigi",jumlahGigi);
e.putInt("kecepatanMaksDipakai",kecepatanMaksDipakai);e.putStringSet("kendaraanDimiliki",kendaraanDimiliki);
e.putString("isiTas",String.join("\n",isiTas));e.putString("isiKulkas",String.join("\n",isiKulkas));
e.putString("isiRakBumbu",String.join("\n",isiRakBumbu));e.putString("isiLemari",String.join("\n",isiLemari));
e.putString("mejaMakan",String.join("\n",mejaMakan));e.apply();}
ArrayList<String> pecah(String s){return s==null||s.isEmpty()?new ArrayList<>():new ArrayList<>(Arrays.asList(s.split("\n")));}
void muatProfile(){SharedPreferences p=getSharedPreferences("profile",MODE_PRIVATE);
if(!p.getBoolean("ada",false))return;
namaKarakter=p.getString("namaKarakter",namaKarakter);namaIstri=p.getString("namaIstri",namaIstri);
namaKucing=p.getString("namaKucing",namaKucing);namaSwalayan=p.getString("namaSwalayan",namaSwalayan);
namaSerbaguna=p.getString("namaSerbaguna",namaSerbaguna);namaSPBU=p.getString("namaSPBU",namaSPBU);
wanitaSpesial=p.getString("wanitaSpesial",wanitaSpesial);cuaca=p.getString("cuaca",cuaca);
kendaraanDipakai=p.getString("kendaraanDipakai",kendaraanDipakai);
bajuDipakai=p.getString("bajuDipakai",bajuDipakai);celanaDipakai=p.getString("celanaDipakai",celanaDipakai);
sepatuDipakai=p.getString("sepatuDipakai",sepatuDipakai);
volumeNarator=p.getInt("volumeNarator",90);kecepatanNarator=p.getInt("kecepatanNarator",100);
indeksHari=p.getInt("indeksHari",0);tanggal=p.getInt("tanggal",1);bulan=p.getInt("bulan",0);
tahun=p.getInt("tahun",2030);jam=p.getInt("jam",5);menit=p.getInt("menit",0);
stamina=p.getInt("stamina",100);lapar=p.getInt("lapar",100);
kondisiKendaraan=p.getInt("kondisiKendaraan",100);totalUang=p.getInt("totalUang",1000000);
saldoPendapatan=p.getInt("saldoPendapatan",0);saldoPengeluaran=p.getInt("saldoPengeluaran",0);
totalOrderan=p.getInt("totalOrderan",0);bensin=p.getInt("bensin",100);rasaCinta=p.getInt("rasaCinta",0);
sudahMenikah=p.getBoolean("sudahMenikah",false);punyaSpringBed=p.getBoolean("punyaSpringBed",false);
punyaKulkas2Pintu=p.getBoolean("punyaKulkas2Pintu",false);punyaTvBesar=p.getBoolean("punyaTvBesar",false);
punyaAC=p.getBoolean("punyaAC",false);pakaiMobil=p.getBoolean("pakaiMobil",false);
kendaraanManual=p.getBoolean("kendaraanManual",true);jumlahGigi=p.getInt("jumlahGigi",4);
kecepatanMaksDipakai=p.getInt("kecepatanMaksDipakai",80);
kendaraanDimiliki=new HashSet<>(p.getStringSet("kendaraanDimiliki",kendaraanDimiliki));
isiTas=pecah(p.getString("isiTas",""));isiKulkas=pecah(p.getString("isiKulkas",""));
isiRakBumbu=pecah(p.getString("isiRakBumbu",""));isiLemari=pecah(p.getString("isiLemari",""));
mejaMakan=pecah(p.getString("mejaMakan",""));}
void bicara(String teks){if(!ttsSiap||!aplikasiAktif)return;tts.setSpeechRate(kecepatanNarator/100f);
Bundle params=new Bundle();params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME,Math.min(1f,volumeNarator/100f));
tts.speak(teks,TextToSpeech.QUEUE_FLUSH,params,"ojol");}
String pilih(String[] d){return d[acak.nextInt(d.length)];}
String teksTanggal(){return namaHari[indeksHari]+", "+tanggal+" "+namaBulan[bulan]+" "+tahun;}
void bersih(){layout.removeAllViews();teksInfo=new TextView(this);teksInfo.setTextSize(20);layout.addView(teksInfo);}
Button tombol(String teks,android.view.View.OnClickListener aksi){Button b=new Button(this);
b.setText(teks);b.setTextSize(18);b.setOnClickListener(aksi);layout.addView(b);return b;}
String formatRupiah(int j){return"Rp"+String.format(Locale.GERMANY,"%,d",j).replace(',','.');}
String teksSaldo(){return"Saldo pendapatan: "+formatRupiah(saldoPendapatan)+"\nSaldo pengeluaran: "+formatRupiah(saldoPengeluaran)+"\nUang sekarang: "+formatRupiah(totalUang);}
void uangMasuk(int j){totalUang+=j;saldoPendapatan+=j;}
void uangKeluar(int j){totalUang-=j;saldoPengeluaran+=j;}
String warnaHati(){return rasaCinta>=100?"merah":rasaCinta>=30?"pink":"putih";}
boolean adaDi(String n,String[][] d){for(String[] x:d)if(x[0].equals(n))return true;return false;}
String modelPakaian(String n){for(String[] x:pakaianPria)if(x[0].equals(n))return x[2];
for(String[] x:pakaianWanita)if(x[0].equals(n))return x[2];return n;}
boolean barangDapur(String n){return adaDi(n,bumbuDapur);}
boolean barangKulkas(String n){return adaDi(n,frozenFood)||adaDi(n,sayurMayur)||adaDi(n,minumanEsKrim);}
boolean barangLemari(String n){return adaDi(n,pakaianPria)||adaDi(n,pakaianWanita);}
boolean minuman(String n){String b=n.toLowerCase();
return b.contains("teh")||b.contains("kopi")||b.contains("susu")||b.contains("jus")||b.contains("soda")||b.contains("air mineral")||b.contains("degan")||b.contains("es jeruk")||b.contains("jeruk hangat");}
String kataMakanMinum(String n){return minuman(n)?"diminum":"dimakan";}
String labelMakanMinum(String n){return(minuman(n)?"Minum ":"Makan ")+n;}
void makanMinum(String b){tambahWaktu(15);if(minuman(b)){stamina=Math.min(100,stamina+15);lapar=Math.min(100,lapar+10);}
else{lapar=Math.min(100,lapar+40);stamina=Math.min(100,stamina+10);}}
String[] tentukanRute(String tuj,boolean luar){persimpangan="";arahBenar="";sudahPersimpangan=false;
String t=tuj.toLowerCase();
if(luar){
if(t.contains("tulungagung")||t.contains("trenggalek")||t.contains("ponorogo")){persimpangan="Kediri";arahBenar="lurus";
return new String[]{"Jalan Ahmad Yani","Bundaran Waru","Krian","Mojokerto","Jombang","Kediri","Tulungagung",tuj};}
if(t.contains("ngawi")||t.contains("madiun")||t.contains("magetan")||t.contains("nganjuk")){persimpangan="Kediri";arahBenar="kanan";
return new String[]{"Jalan Ahmad Yani","Bundaran Waru","Krian","Mojokerto","Jombang","Kediri","Nganjuk","Madiun",tuj};}
if(t.contains("blitar")){persimpangan="Kediri";arahBenar="kiri";
return new String[]{"Jalan Ahmad Yani","Bundaran Waru","Krian","Mojokerto","Jombang","Kediri","Blitar",tuj};}
if(t.contains("malang")||t.contains("batu")){persimpangan="Porong";arahBenar="lurus";
return new String[]{"Jalan Ahmad Yani","Bundaran Waru","Kota Sidoarjo","Porong","Pandaan","Raya Singosari","Jalan Raya Malang Batu",tuj};}
if(t.contains("pasuruan")||t.contains("probolinggo")||t.contains("lumajang")||t.contains("jember")||t.contains("banyuwangi")){persimpangan="Porong";arahBenar="kiri";
return new String[]{"Jalan Ahmad Yani","Bundaran Waru","Kota Sidoarjo","Porong","Pasuruan","Probolinggo","Situbondo","Bondowoso",tuj};}
if(t.contains("bangkalan"))return new String[]{"Jalan Raya Darmo","Jalan Basuki Rahmat","Jalan Tunjungan","Jalan Bubutan","Jalan Rajawali","Jembatan Suramadu",tuj};
if(t.contains("gresik")||t.contains("bojonegoro"))return new String[]{"Jalan Diponegoro","Jalan Simo","Jalan Margomulyo","Jalan Raya Gresik","Lamongan","Tuban",tuj};
if(t.contains("sidoarjo"))return new String[]{"Jalan Ahmad Yani","Bundaran Waru","Kota Sidoarjo",tuj};
return new String[]{"Jalan Ahmad Yani","Bundaran Waru","Krian","Mojokerto","Jombang",tuj};}
if(t.contains("bungurasih"))return new String[]{"Jalan Joyoboyo","Jalan Ahmad Yani","Frontage Ahmad Yani","Jalan Raya Waru",tuj};
if(t.contains("juanda"))return new String[]{"Jalan Joyoboyo","Jalan Ahmad Yani","Jalan Raya Waru","Jalan Raya Bandara Juanda",tuj};
if(t.contains("rungkut"))return new String[]{"Jalan Joyoboyo","Jalan Ahmad Yani","Jalan Jagir Wonokromo","Jalan Raya Prapen","Jalan Raya Rungkut",tuj};
if(t.contains("perak"))return new String[]{"Jalan Joyoboyo","Jalan Darmo","Jalan Basuki Rahmat","Jalan Tunjungan","Jalan Bubutan","Jalan Rajawali","Jalan Perak Barat",tuj};
if(t.contains("stasiun gubeng"))return new String[]{"Jalan Joyoboyo","Jalan Darmo","Jalan Basuki Rahmat","Jalan Pemuda","Jalan Raya Gubeng",tuj};
if(t.contains("pasar turi"))return new String[]{"Jalan Joyoboyo","Jalan Darmo","Jalan Diponegoro","Jalan Pasar Kembang","Jalan Bubutan","Jalan Semarang",tuj};
if(t.contains("kenjeran"))return new String[]{"Jalan Joyoboyo","Jalan Ahmad Yani","Jalan Jagir Wonokromo","Jalan Ngagel","Jalan Manyar","Jalan Kenjeran",tuj};
if(t.contains("galaxy"))return new String[]{"Jalan Joyoboyo","Jalan Ahmad Yani","Jalan Jagir Wonokromo","Jalan Ngagel","Jalan Manyar","Jalan Dharmahusada",tuj};
if(t.contains("pakuwon")||t.contains("citraland"))return new String[]{"Jalan Joyoboyo","Jalan Mayjen Sungkono","Jalan HR Muhammad","Jalan Bukit Darmo","Jalan Puncak Indah Lontar",tuj};
if(t.contains("al akbar"))return new String[]{"Jalan Joyoboyo","Jalan Ahmad Yani","Jalan Gayungan",tuj};
if(t.contains("airlangga kampus c"))return new String[]{"Jalan Joyoboyo","Jalan Ahmad Yani","Jalan Jagir Wonokromo","Jalan Ngagel","Jalan Manyar","Jalan Mulyorejo",tuj};
if(t.contains("its")||t.contains("sukolilo")||t.contains("keputih"))return new String[]{"Jalan Joyoboyo","Jalan Ahmad Yani","Jalan Jagir Wonokromo","Jalan Ngagel","Jalan Manyar","Jalan Keputih",tuj};
if(t.contains("pasar atom"))return new String[]{"Jalan Joyoboyo","Jalan Darmo","Jalan Basuki Rahmat","Jalan Tunjungan","Jalan Gemblongan","Jalan Bubutan",tuj};
if(t.contains("tunjungan"))return new String[]{"Jalan Joyoboyo","Jalan Darmo","Jalan Basuki Rahmat",tuj};
if(t.contains("ampel")||t.contains("kapasan")||t.contains("pabean")||t.contains("suramadu"))return new String[]{"Jalan Joyoboyo","Jalan Darmo","Jalan Basuki Rahmat","Jalan Tunjungan","Jalan Bubutan","Jalan Rajawali",tuj};
if(t.contains("wiyung")||t.contains("lakarsantri")||t.contains("menganti")||t.contains("benowo")||t.contains("pakal"))return new String[]{"Jalan Joyoboyo","Jalan Mayjen Sungkono","Jalan HR Muhammad","Jalan Raya Menganti",tuj};
if(t.contains("tandes")||t.contains("margomulyo")||t.contains("balongsari")||t.contains("sememi"))return new String[]{"Jalan Joyoboyo","Jalan Diponegoro","Jalan Simo","Jalan Margomulyo",tuj};
if(t.contains("manyar")||t.contains("mulyorejo")||t.contains("tambaksari")||t.contains("gunung anyar")||t.contains("medokan")||t.contains("wonorejo"))return new String[]{"Jalan Joyoboyo","Jalan Ahmad Yani","Jalan Jagir Wonokromo","Jalan Ngagel","Jalan Manyar",tuj};
if(t.contains("gayungan")||t.contains("ketintang")||t.contains("ahmad yani")||t.contains("royal"))return new String[]{"Jalan Joyoboyo","Jalan Ahmad Yani","Frontage Ahmad Yani",tuj};
return new String[]{"Jalan Joyoboyo","Jalan Darmo","Jalan Basuki Rahmat",tuj};}
EditText kotakNama(String isi){EditText e=new EditText(this);e.setText(isi);e.setTextSize(18);layout.addView(e);return e;}
void menuPengaturan(){bersih();teksInfo.setText("Pengaturan\nVolume: "+volumeNarator+" persen\nKecepatan: "+kecepatanNarator+" persen\n"+teksSaldo());
tombol("Simpan Profile",v->{simpanProfile();bicara("Profile disimpan.");});
tombol("Muat Profile",v->{muatProfile();menuPengaturan();bicara("Profile dimuat.");});
TextView l1=new TextView(this);l1.setText("Nama karakter");layout.addView(l1);EditText e1=kotakNama(namaKarakter);
TextView l2=new TextView(this);l2.setText("Nama istri");layout.addView(l2);EditText e2=kotakNama(namaIstri);
TextView l3=new TextView(this);l3.setText("Nama kucing");layout.addView(l3);EditText e3=kotakNama(namaKucing);
TextView l4=new TextView(this);l4.setText("Nama Swalayan");layout.addView(l4);EditText e4=kotakNama(namaSwalayan);
TextView l5=new TextView(this);l5.setText("Nama Toko Serbaguna");layout.addView(l5);EditText e5=kotakNama(namaSerbaguna);
TextView l6=new TextView(this);l6.setText("Nama SPBU");layout.addView(l6);EditText e6=kotakNama(namaSPBU);
tombol("Simpan Semua Nama",v->{if(!e1.getText().toString().trim().isEmpty())namaKarakter=e1.getText().toString().trim();
if(!e2.getText().toString().trim().isEmpty())namaIstri=e2.getText().toString().trim();
if(!e3.getText().toString().trim().isEmpty())namaKucing=e3.getText().toString().trim();
if(!e4.getText().toString().trim().isEmpty())namaSwalayan=e4.getText().toString().trim();
if(!e5.getText().toString().trim().isEmpty())namaSerbaguna=e5.getText().toString().trim();
if(!e6.getText().toString().trim().isEmpty())namaSPBU=e6.getText().toString().trim();
simpanProfile();menuPengaturan();bicara("Nama disimpan ke profile.");});
tombol("Volume Narator 30 Persen",v->aturVolume(30));tombol("Volume Narator 60 Persen",v->aturVolume(60));
tombol("Volume Narator 90 Persen",v->aturVolume(90));tombol("Volume Narator 120 Persen",v->aturVolume(120));
tombol("Volume Narator 150 Persen",v->aturVolume(150));
tombol("Kecepatan Narator 25 Persen Paling Lambat",v->aturKecepatan(25));
tombol("Kecepatan Narator 50 Persen Sedang",v->aturKecepatan(50));
tombol("Kecepatan Narator 100 Persen Lumayan Cepat",v->aturKecepatan(100));
tombol("Kecepatan Narator 150 Persen Paling Cepat",v->aturKecepatan(150));
tombol("Tes Suara Narator",v->bicara("Halo Mas "+namaKarakter+", ini narator OS Ojek Surabaya."));
tombol("Keluar Game",v->menuKeluarGame());tombol("Kembali",v->menuRumah());
bicara("Pengaturan. Simpan profile, muat profile, ganti nama, volume dan kecepatan narator.");}
void aturVolume(int v){volumeNarator=v;simpanProfile();menuPengaturan();bicara("Volume narator "+v+" persen.");}
void aturKecepatan(int v){kecepatanNarator=v;simpanProfile();menuPengaturan();bicara("Kecepatan narator "+v+" persen.");}
void menuTas(Runnable kembali){bersih();teksInfo.setText("Tas Ransel\n"+teksJam()+"\n"+teksBadan()+"\nIsi: "+isiTas.size());
if(isiTas.isEmpty())tombol("Tas Kosong",v->bicara("Tas ransel kosong."));
for(String b:new ArrayList<>(isiTas))tombol(labelMakanMinum(b),v->{isiTas.remove(b);makanMinum(b);simpanProfile();menuTas(kembali);
bicara(b+" "+kataMakanMinum(b)+". Lapar "+lapar+", stamina "+stamina+".");});
tombol("Kembali",v->kembali.run());
bicara("Tas ransel isinya "+isiTas.size()+" barang"+(isiTas.isEmpty()?".":": "+String.join(", ",isiTas)+".")+peringatanBadan());}
void menuRumah(){lokasiSekarang="Jalan Bumi Arjo";bersih();
teksInfo.setText("Rumah Jalan Bumi Arjo, Joyoboyo\n"+teksTanggal()+"\n"+teksJam()+"\nCuaca: "+cuaca+"\n"+(sudahMenikah?"Ada istri, "+namaIstri+"\n":"Tinggal sendiri\n")+"Kucing: "+namaKucing+(kucingLapar?" (lapar)":"")+"\n"+teksBadan()+"\n"+teksSaldo());
tombol("Masuk Kamar Tidur",v->menuKamar());tombol("Masuk Dapur",v->menuDapur());
tombol("Masuk Ruang Makan",v->menuRuangMakan());tombol("Masuk Ruang Televisi",v->menuRuangTv());
tombol("Masuk Kamar Mandi",v->menuKamarMandi());
tombol("Beri Makan Kucing "+namaKucing,v->beriMakanKucing());
tombol("Elus Kucing "+namaKucing,v->bicara("Mengelus "+namaKucing+". Meong meong, senang."));
if(sudahMenikah)tombol("Ngobrol Sama Istri",v->{tambahWaktu(15);bicara(namaIstri+" cerita hari ini. "+teksJam()+".");});
tombol("Tas Ransel",v->menuTas(this::menuRumah));
tombol("Dengar Status dan Saldo",v->bicara(teksTanggal()+". "+teksJam()+". Cuaca "+cuaca.toLowerCase()+". Stamina "+stamina+". Lapar "+lapar+". Kondisi kendaraan "+kondisiKendaraan+" persen. Saldo pendapatan "+formatRupiah(saldoPendapatan)+". Saldo pengeluaran "+formatRupiah(saldoPengeluaran)+". Uang sekarang "+formatRupiah(totalUang)+". Bensin "+bensin+" persen."+peringatanBadan()));
tombol("Pengaturan",v->menuPengaturan());tombol("Pintu Keluar, Keluar Rumah",v->menuKeluarRumah());
tombol("Keluar Game",v->menuKeluarGame());
bicara("Di dalam rumah Jalan Bumi Arjo. "+teksTanggal()+". "+teksJam()+". Cuaca "+cuaca.toLowerCase()+". Kucing "+namaKucing+(kucingLapar?" lapar. ":" ada di rumah. ")+"Ada kamar tidur, dapur, ruang makan, ruang televisi, kamar mandi, dan pintu keluar."+peringatanBadan());}
void beriMakanKucing(){if(isiKulkas.contains("Ikan")||isiTas.contains("Ikan")){isiKulkas.remove("Ikan");isiTas.remove("Ikan");kucingLapar=false;menuRumah();bicara(namaKucing+" makan ikan. Meong, senang.");}
else if(isiKulkas.contains("Makanan Kucing")||isiTas.contains("Makanan Kucing")){isiKulkas.remove("Makanan Kucing");isiTas.remove("Makanan Kucing");kucingLapar=false;menuRumah();bicara(namaKucing+" makan makanan kucing. Kenyang.");}
else bicara("Tidak ada ikan atau makanan kucing. Beli di "+namaSwalayan+" bagian frozen food.");}
void menuKamar(){bersih();teksInfo.setText("Kamar Tidur\n"+teksJam()+"\n"+(punyaSpringBed?"Spring bed":"Tempat tidur lipat")+", lemari pakaian"+(punyaAC?", AC":", kipas angin")+"\nDipakai: "+bajuDipakai+", "+celanaDipakai+", "+sepatuDipakai);
tombol("Tidur",v->{hariBerikutnya();simpanProfile();menuKamar();bicara("Tidur nyenyak. Bangun pagi. "+teksTanggal()+". "+teksJam()+". Cuaca "+cuaca.toLowerCase()+". Stamina "+stamina+", lapar "+lapar+".");});
tombol("Buka Lemari Pakaian",v->menuLemari());
tombol("Lihat yang Dipakai",v->bicara("Mas "+namaKarakter+" pakai "+bajuDipakai+", "+celanaDipakai+", dan "+sepatuDipakai+"."));
tombol("Keluar Kamar",v->menuRumah());
bicara("Di kamar tidur. Ada "+(punyaSpringBed?"spring bed":"tempat tidur lipat")+", lemari pakaian, "+(punyaAC?"AC":"kipas angin")+".");}
void menuLemari(){bersih();teksInfo.setText("Lemari Pakaian\nIsi: "+isiLemari.size()+(isiLemari.isEmpty()?"\nLemari kosong":"\n"+String.join("\n",isiLemari)));
tombol("Keluarkan Baju Celana Sepatu dari Tas ke Lemari",v->menuKeluarkanLemari());
tombol("Pakai Baju",v->menuPakai("baju"));tombol("Pakai Celana",v->menuPakai("celana"));
tombol("Pakai Sepatu",v->menuPakai("sepatu"));tombol("Tutup Lemari",v->menuKamar());
bicara("Di depan lemari pakaian. "+(isiLemari.isEmpty()?"Lemari kosong. Beli di lantai 2 "+namaSwalayan+".":"Isinya: "+String.join(", ",isiLemari)+"."));}
void menuKeluarkanLemari(){bersih();teksInfo.setText("Keluarkan dari Tas ke Lemari");boolean ada=false;
for(String b:new ArrayList<>(isiTas))if(barangLemari(b)){ada=true;
tombol("Keluarkan "+b,v->{isiTas.remove(b);isiLemari.add(b);simpanProfile();menuKeluarkanLemari();
bicara(b+", "+modelPakaian(b)+", dikeluarkan dari tas, "+(b.toLowerCase().contains("sepatu")||b.toLowerCase().contains("sandal")?"ditaruh di rak sepatu bawah lemari.":b.toLowerCase().contains("celana")||b.toLowerCase().contains("rok")?"dilipat di lemari.":"digantung di lemari."));});}
if(!ada)tombol("Tidak Ada Baju di Tas",v->bicara("Di tas tidak ada baju celana sepatu."));
tombol("Kembali",v->menuLemari());bicara("Pilih dari tas yang mau dikeluarkan ke lemari.");}
boolean jenisPakaian(String n,String j){String x=n.toLowerCase();
if(j.equals("sepatu"))return x.contains("sepatu")||x.contains("sandal");
if(j.equals("celana"))return x.contains("celana")||x.contains("rok")||x.contains("sarung");
return!jenisPakaian(n,"sepatu")&&!jenisPakaian(n,"celana");}
void menuPakai(String jenis){bersih();teksInfo.setText("Pakai "+jenis);boolean ada=false;
for(String b:new ArrayList<>(isiLemari))if(jenisPakaian(b,jenis)){ada=true;
tombol("Pakai "+b,v->{tambahWaktu(5);if(jenis.equals("baju"))bajuDipakai=modelPakaian(b);
else if(jenis.equals("celana"))celanaDipakai=modelPakaian(b);else sepatuDipakai=modelPakaian(b);
simpanProfile();menuLemari();bicara("Sekarang pakai "+modelPakaian(b)+". Pakai "+bajuDipakai+", "+celanaDipakai+", dan "+sepatuDipakai+".");});}
if(!ada)tombol("Belum Ada di Lemari",v->bicara("Belum ada "+jenis+" di lemari."));
tombol("Kembali",v->menuLemari());bicara("Pilih "+jenis+" dari lemari.");}
void menuDapur(){bersih();teksInfo.setText("Dapur\n"+teksJam()+"\nKompor tungku, wajan satu, spatula satu, rak bumbu dapur, "+(punyaKulkas2Pintu?"kulkas dua pintu":"kulkas satu pintu")+", tempat cuci piring");
tombol("Memasak",v->menuMemasak());tombol("Buat Minuman",v->menuBuatMinuman());
tombol("Keluarkan Barang dari Tas ke Dapur",v->menuKeluarkanDapur());
tombol("Lihat Rak Bumbu Dapur",v->bicara(isiRakBumbu.isEmpty()?"Rak bumbu dapur kosong.":"Di rak bumbu ada: "+String.join(", ",isiRakBumbu)+"."));
tombol("Buka Kulkas",v->menuKulkas());
tombol("Cuci Piring",v->{tambahWaktu(10);bicara("Cuci piring. Bersih. "+teksJam()+".");});
if(sudahMenikah)tombol("Bantu "+namaIstri+" Masak",v->{tambahWaktu(30);mejaMakan.add("Bekal Masakan "+namaIstri);bicara("Masakan istri ditaruh di meja ruang makan.");});
tombol("Keluar Dapur",v->menuRumah());
bicara("Di dapur. Ada kompor tungku, wajan, spatula, rak bumbu, kulkas, tempat cuci piring.");}
void menuKeluarkanDapur(){bersih();teksInfo.setText("Keluarkan dari Tas ke Dapur");
if(isiTas.isEmpty())tombol("Tas Kosong",v->bicara("Tas kosong."));
for(String b:new ArrayList<>(isiTas))tombol("Keluarkan "+b,v->{
if(barangDapur(b)){isiTas.remove(b);isiRakBumbu.add(b);simpanProfile();menuKeluarkanDapur();bicara(b+" dikeluarkan, ditaruh di rak bumbu dapur.");}
else if(barangKulkas(b))bicara(b+" tempatnya di kulkas, bukan rak dapur.");
else if(barangLemari(b))bicara(b+" tempatnya di lemari pakaian.");
else bicara(b+" tidak bisa dikeluarkan di dapur.");});
tombol("Kembali",v->menuDapur());bicara("Bumbu dapur masuk rak bumbu dapur.");}
void menuKulkas(){bersih();teksInfo.setText("Di Dalam Kulkas "+(punyaKulkas2Pintu?"Dua Pintu":"Satu Pintu")+"\nIsi: "+isiKulkas.size()+(isiKulkas.isEmpty()?"\nKulkas kosong":"\n"+String.join("\n",isiKulkas)));
tombol("Masukkan Barang dari Tas ke Kulkas",v->menuMasukkanKulkas());
for(String b:new ArrayList<>(isiKulkas))tombol("Ambil "+b+" dari Kulkas",v->{isiKulkas.remove(b);isiTas.add(b);simpanProfile();menuKulkas();bicara(b+" diambil dari kulkas, masuk tas.");});
tombol("Tutup Kulkas",v->menuDapur());
bicara("Di dalam kulkas "+(punyaKulkas2Pintu?"dua pintu. Atas es krim dan frozen food, bawah sayur dan minuman. ":"satu pintu. Rak atas frozen food, rak bawah sayur, pintu minuman. ")+(isiKulkas.isEmpty()?"Kulkas kosong.":"Isinya: "+String.join(", ",isiKulkas)+"."));}
void menuMasukkanKulkas(){bersih();teksInfo.setText("Masukkan dari Tas ke Kulkas");
if(isiTas.isEmpty())tombol("Tas Kosong",v->bicara("Tas kosong."));
for(String b:new ArrayList<>(isiTas))tombol("Masukkan "+b,v->{
if(barangKulkas(b)){isiTas.remove(b);isiKulkas.add(b);simpanProfile();menuMasukkanKulkas();
bicara(b+" dimasukkan ke kulkas, "+(adaDi(b,frozenFood)?"di rak atas.":adaDi(b,sayurMayur)?"di rak bawah.":b.toLowerCase().contains("es krim")?"di freezer.":"di pintu kulkas."));}
else if(barangDapur(b))bicara(b+" tempatnya di rak bumbu dapur, bukan kulkas.");
else if(barangLemari(b))bicara(b+" tempatnya di lemari pakaian.");
else bicara(b+" tidak bisa masuk kulkas.");});
tombol("Kembali",v->menuKulkas());bicara("Frozen food, sayur, minuman, es krim masuk kulkas.");}
String[] bahanMasakan(String m){
if(m.equals("Ayam Goreng"))return new String[]{"Ayam","Bawang Putih","Ketumbar","Kunyit","Garam","Minyak Goreng"};
if(m.equals("Ikan Goreng"))return new String[]{"Ikan","Bawang Putih","Kunyit","Garam","Minyak Goreng"};
if(m.equals("Nasi Goreng"))return new String[]{"Beras 5 Kilo","Bawang Merah","Cabai","Kecap","Garam","Minyak Goreng"};
if(m.equals("Sayur Bening"))return new String[]{"Bayam","Bawang Merah","Garam"};
return new String[]{"Tepung","Bawang Merah","Cabai","Kecap","Minyak Goreng"};}
String[] tahapMasakan(String m){
if(m.equals("Ayam Goreng"))return new String[]{"Siapkan Bahan: ambil ayam dari kulkas, bawang putih ketumbar kunyit garam dari rak.","Cuci Ayam: ayam dicuci bersih.","Olah Bumbu: bawang putih ketumbar kunyit garam diulek halus di cobek.","Lumuri Bumbu: ayam dilumuri bumbu, didiamkan biar meresap.","Panaskan Minyak: kompor dinyalakan, minyak dituang di wajan.","Goreng Ayam: ayam masuk minyak panas, cesss, dibalik.","Angkat dan Tiriskan: ayam kuning kecoklatan, diangkat.","Selesai: ayam goreng ditaruh di piring, dibawa ke ruang makan."};
if(m.equals("Ikan Goreng"))return new String[]{"Siapkan Bahan: ikan dari kulkas, bawang putih kunyit garam dari rak.","Cuci Ikan: ikan dicuci bersih.","Olah Bumbu: bumbu diulek halus.","Lumuri Bumbu: ikan dilumuri bumbu.","Panaskan Minyak: kompor dinyalakan.","Goreng Ikan: ikan masuk minyak panas, dibalik pelan.","Angkat dan Tiriskan: ikan matang, diangkat.","Selesai: ikan goreng dibawa ke ruang makan."};
if(m.equals("Nasi Goreng"))return new String[]{"Siapkan Bahan: beras bawang merah cabai kecap garam.","Masak Nasi: beras dicuci dimasak jadi nasi.","Iris Bumbu: bawang dan cabai diiris.","Olah Bumbu: bumbu diulek kasar.","Panaskan Minyak: kompor dinyalakan.","Tumis Bumbu: bumbu ditumis harum.","Masukkan Nasi: nasi masuk, tuang kecap, aduk rata.","Selesai: nasi goreng dibawa ke ruang makan."};
if(m.equals("Sayur Bening"))return new String[]{"Siapkan Bahan: bayam dari kulkas, bawang merah garam dari rak.","Petik Bayam: daun dipetik.","Cuci Sayur: bayam dicuci.","Iris Bumbu: bawang diiris.","Rebus Air: air direbus mendidih.","Masukkan Bumbu: bawang dan garam masuk.","Masukkan Bayam: bayam masuk, tunggu layu.","Selesai: sayur bening dibawa ke ruang makan."};
return new String[]{"Siapkan Bahan: tepung bawang merah cabai kecap.","Buat Mie: tepung diuleni dipotong jadi mie.","Rebus Mie: mie direbus ditiriskan.","Iris Bumbu: bawang cabai diiris.","Tumis Bumbu: bumbu ditumis harum.","Masukkan Mie: mie masuk, tuang kecap, aduk.","Selesai: mie goreng dibawa ke ruang makan."};}
void menuMemasak(){bersih();teksInfo.setText("Memasak Step by Step\n"+teksJam());
for(String m:new String[]{"Ayam Goreng","Ikan Goreng","Nasi Goreng","Sayur Bening","Mie Goreng"})
tombol("Masak "+m,v->mulaiMasak(m));
tombol("Kembali",v->menuDapur());bicara("Mau masak apa? Step by step sampai selesai ke ruang makan.");}
void mulaiMasak(String m){for(String b:bahanMasakan(m))
if(!isiKulkas.contains(b)&&!isiRakBumbu.contains(b)){bicara("Tidak bisa masak "+m+". "+b+" tidak ada di kulkas dan rak bumbu. Beli di "+namaSwalayan+".");return;}
for(String b:bahanMasakan(m)){isiKulkas.remove(b);isiRakBumbu.remove(b);}
masakanDipilih=m;tahapMasak=tahapMasakan(m);urutanTahap=0;menuTahapMasak();}
void menuTahapMasak(){bersih();teksInfo.setText("Masak "+masakanDipilih+"\nTahap "+(urutanTahap+1)+" dari "+tahapMasak.length+"\n"+tahapMasak[urutanTahap]);
boolean terakhir=urutanTahap==tahapMasak.length-1;
tombol(terakhir?"Selesai, Taruh di Ruang Makan":"Lanjut Tahap Berikutnya",v->{tambahWaktu(5);
bicara(tahapMasak[urutanTahap]+" "+teksJam()+".");
if(terakhir){mejaMakan.add(masakanDipilih);simpanProfile();handler.postDelayed(this::menuRuangMakan,2500);}
else{urutanTahap++;handler.postDelayed(this::menuTahapMasak,2500);}});
tombol("Berhenti Masak",v->menuDapur());
bicara("Tahap "+(urutanTahap+1)+". "+tahapMasak[urutanTahap]);}
void menuBuatMinuman(){bersih();teksInfo.setText("Buat Minuman");
String[][] d={{"Teh Hangat","Teh Celup"},{"Kopi Hangat","Kopi Bubuk"},{"Es Teh Buatan Sendiri","Teh Celup"}};
for(String[] m:d)tombol("Buat "+m[0],v->{if(!isiRakBumbu.contains(m[1]))bicara(m[1]+" tidak ada di rak bumbu.");
else{isiRakBumbu.remove(m[1]);tambahWaktu(10);mejaMakan.add(m[0]);simpanProfile();menuRuangMakan();bicara(m[0]+" dibuat, ditaruh di meja ruang makan.");}});
tombol("Kembali",v->menuDapur());bicara("Mau buat minuman apa?");}
void menuRuangMakan(){bersih();teksInfo.setText("Ruang Makan\n"+teksJam()+"\nMeja makan dan kursi\nDi meja: "+mejaMakan.size()+(mejaMakan.isEmpty()?"\nMeja kosong":"\n"+String.join("\n",mejaMakan))+"\n"+teksBadan());
tombol("Lihat Makanan dan Minuman di Meja",v->bicara(mejaMakan.isEmpty()?"Meja kosong. Masak dulu di dapur.":"Di meja ada "+String.join(", ",mejaMakan)+"."));
for(String b:new ArrayList<>(mejaMakan)){
tombol(labelMakanMinum(b)+" di Ruang Makan",v->{mejaMakan.remove(b);makanMinum(b);simpanProfile();menuRuangMakan();
bicara(b+" "+kataMakanMinum(b)+". "+(minuman(b)?"Segar. ":"Kenyang. ")+"Lapar "+lapar+", stamina "+stamina+".");});
tombol("Masukkan "+b+" ke Tas Ransel",v->{mejaMakan.remove(b);isiTas.add(b);simpanProfile();menuRuangMakan();bicara(b+" masuk tas ransel jadi bekal.");});}
tombol("Keluar Ruang Makan",v->menuRumah());
bicara("Di ruang makan, antara dapur dan ruang televisi. "+(mejaMakan.isEmpty()?"Meja kosong.":"Di meja ada "+String.join(", ",mejaMakan)+". Bisa dimakan diminum atau masuk tas."));}
void menuKamarMandi(){bersih();teksInfo.setText("Kamar Mandi\n"+teksJam()+"\nBak mandi, gayung, sabun, sampo, sikat gigi, pasta gigi, kloset");
tombol("Mandi",v->{tambahWaktu(15);stamina=Math.min(100,stamina+5);bicara("Mandi. Segar wangi. "+teksJam()+".");});
tombol("Gosok Gigi",v->{tambahWaktu(5);bicara("Gosok gigi. Bersih.");});
tombol("Buang Air Besar",v->{tambahWaktu(10);bicara("Buang air besar di kloset. Lega, disiram.");});
tombol("Keluar Kamar Mandi",v->menuRumah());bicara("Di kamar mandi. Ada bak mandi gayung sabun sampo sikat gigi pasta gigi kloset.");}
void menuRuangTv(){bersih();teksInfo.setText("Ruang Televisi\n"+teksJam()+"\n"+(punyaTvBesar?"Televisi besar":"Televisi kecil")+", tikar, kipas angin");
tombol("Nyalakan Televisi",v->{tambahWaktu(30);bicara("Televisi menyala. Berita Surabaya. "+teksTanggal()+".");});
tombol("Dengar Informasi Cuaca",v->bicara("Cuaca "+cuaca.toLowerCase()+" di Surabaya. "+teksJam()+"."));
tombol("Duduk Santai",v->{tambahWaktu(30);stamina=Math.min(100,stamina+10);bicara("Duduk santai. Stamina "+stamina+".");});
if(sudahMenikah)tombol("Nonton Bareng Istri",v->{tambahWaktu(30);bicara("Nonton bareng "+namaIstri+".");});
tombol("Matikan Televisi",v->bicara("Televisi dimatikan."));
tombol("Keluar Ruang Televisi",v->menuRumah());bicara("Di ruang televisi.");}
void menuKeluarRumah(){bersih();teksInfo.setText("Di Luar Rumah\n"+teksJam()+"\nDi depan ada garasi\nCuaca: "+cuaca);
tombol("Masuk Garasi, Ambil Motor",v->menuGarasi());tombol("Masuk Rumah Lagi",v->menuRumah());
bicara("Sudah keluar rumah. Di depan ada garasi. Cuaca "+cuaca.toLowerCase()+".");}
void menuGarasi(){bersih();teksInfo.setText("Garasi\n"+String.join(", ",kendaraanDimiliki)+"\nDipakai: "+kendaraanDipakai+"\nKondisi: "+kondisiKendaraan+" persen");
tombol("Ambil Motor Bebek Gigi 4",v->pakaiKendaraan("Motor Bebek",false,true,4,80));
for(String[] m:daftarMotor)if(kendaraanDimiliki.contains(m[0]))
tombol("Ambil "+m[0],v->pakaiKendaraan(m[0],false,!m[1].equals("Matik"),Integer.parseInt(m[2]),Integer.parseInt(m[3])));
for(String[] m:daftarMobil)if(kendaraanDimiliki.contains(m[0]))
tombol("Ambil "+m[0],v->pakaiKendaraan(m[0],true,true,6,Integer.parseInt(m[3])));
tombol("Keluar Garasi",v->menuKeluarRumah());
bicara("Di garasi ada: "+String.join(", ",kendaraanDimiliki)+". Ambil yang mana?");}
void pakaiKendaraan(String n,boolean mobil,boolean manual,int g,int maks){
kendaraanDipakai=n;pakaiMobil=mobil;kendaraanManual=manual;jumlahGigi=g;kecepatanMaksDipakai=maks;
simpanProfile();menuBerangkat();bicara("Ambil "+n+". Sudah naik "+(mobil?"mobil":"motor")+". "+(manual?"Giginya "+g+". ":"Matik. ")+"Mau menuju ke mana?");}
void menuBerangkat(){bersih();teksInfo.setText("Sudah naik "+kendaraanDipakai+"\n"+teksTanggal()+"\n"+teksJam()+"\nCuaca: "+cuaca+"\n"+teksBadan()+"\n"+teksSaldo());
tombol("Menuju Pangkalan Ojek",v->menuPangkalan());tombol("Menuju "+namaSwalayan,v->menuSwalayan());
tombol("Menuju "+namaSerbaguna,v->menuSerbaguna());tombol("Menuju "+namaSPBU,v->menuSPBU());
tombol("Menuju Warung Makan",v->menuWarung());tombol("Menuju Showroom",v->menuShowroom());
tombol("Menuju Bengkel",v->menuBengkel());tombol("Tas Ransel",v->menuTas(this::menuBerangkat));
tombol("Turun Motor, Pulang ke Rumah",v->menuRumah());tombol("Keluar Game",v->menuKeluarGame());
bicara("Sudah naik "+kendaraanDipakai+". Tujuan: pangkalan, "+namaSwalayan+", "+namaSerbaguna+", "+namaSPBU+", warung, showroom, bengkel."+peringatanBadan());}
void menuBengkel(){bersih();teksInfo.setText("Bengkel\n"+teksJam()+"\n"+kendaraanDipakai+"\nKondisi: "+kondisiKendaraan+" persen\n"+teksSaldo());
tombol("Tambal Ban Rp20.000",v->servis("Tambal ban",20000,20));
tombol("Ganti Ban Rp150.000",v->servis("Ganti ban",150000,40));
tombol("Servis Kendaraan Rp100.000",v->servis("Servis kendaraan",100000,100));
tombol("Ganti Oli Rp50.000",v->servis("Ganti oli",50000,25));
tombol("Isi Angin Ban Rp5.000",v->servis("Isi angin ban",5000,5));
tombol("Keluar Bengkel",v->menuBerangkat());bicara("Di bengkel. Kondisi "+kondisiKendaraan+" persen.");}
void servis(String layanan,int harga,int tambah){if(totalUang<harga)bicara("Uang tidak cukup.");
else{uangKeluar(harga);tambahWaktu(30);kondisiKendaraan=Math.min(100,kondisiKendaraan+tambah);
simpanProfile();menuBengkel();bicara(layanan+" selesai. Kondisi "+kondisiKendaraan+" persen.");}}
void menuPangkalan(){lokasiSekarang="Terminal Joyoboyo";bersih();
teksInfo.setText("Pangkalan Ojek Terminal Joyoboyo\n"+teksTanggal()+"\n"+teksJam()+"\nCuaca: "+cuaca+"\n"+teksBadan()+"\n"+teksSaldo());
tombol("Ambil Order Dalam Kota",v->cariOrderan(false));
tombol("Ambil Order Luar Kota",v->cariOrderan(true));
tombol("Ke "+namaSPBU,v->menuSPBU());tombol("Ke Bengkel",v->menuBengkel());
tombol("Tas Ransel",v->menuTas(this::menuPangkalan));tombol("Kembali",v->menuBerangkat());
bicara("Di pangkalan Terminal Joyoboyo. Ambil order dalam kota atau luar kota?"+peringatanBadan());}
void menuBarang(String judul,String[][] barang,Runnable kembali){bersih();
teksInfo.setText(judul+"\n"+teksJam()+"\n"+teksSaldo());
for(String[] b:barang){int harga=Integer.parseInt(b[1]);
tombol(b[0]+" "+formatRupiah(harga),v->{if(totalUang<harga)bicara("Uang tidak cukup buat "+b[0]+".");
else{uangKeluar(harga);tambahWaktu(5);isiTas.add(b[0]);simpanProfile();menuBarang(judul,barang,kembali);
bicara("Beli "+b[0]+(b.length>2?", "+b[2]:"")+", bayar "+formatRupiah(harga)+". Masuk tas. Keluarkan di "+(barangDapur(b[0])?"dapur ke rak bumbu.":barangKulkas(b[0])?"kulkas.":barangLemari(b[0])?"lemari pakaian.":"rumah."));}});}
tombol("Kembali",v->kembali.run());bicara(judul+". Pilih per item.");}
void menuSwalayan(){bersih();teksInfo.setText(namaSwalayan+"\n"+teksJam()+"\n"+teksSaldo());
tombol("Lantai 1",v->menuLantai1());tombol("Lantai 2 Baju Celana Sepatu",v->menuLantai2());
tombol("Tas Ransel",v->menuTas(this::menuSwalayan));tombol("Keluar "+namaSwalayan,v->menuBerangkat());
bicara("Masuk "+namaSwalayan+". Ada lantai 1 dan lantai 2.");}
void menuLantai1(){bersih();teksInfo.setText(namaSwalayan+" Lantai 1");
tombol("Bumbu Dapur",v->menuBarang("Bumbu Dapur",bumbuDapur,this::menuLantai1));
tombol("Sayur Mayur",v->menuBarang("Sayur Mayur",sayurMayur,this::menuLantai1));
tombol("Frozen Food Ikan Ayam Daging",v->menuBarang("Frozen Food",frozenFood,this::menuLantai1));
tombol("Peralatan Mandi",v->menuBarang("Peralatan Mandi",peralatanMandi,this::menuLantai1));
tombol("Minuman dan Es Krim",v->menuBarang("Minuman dan Es Krim",minumanEsKrim,this::menuLantai1));
tombol("Kembali",v->menuSwalayan());bicara("Lantai 1: bumbu, sayur, frozen food, peralatan mandi, minuman es krim.");}
void menuLantai2(){bersih();teksInfo.setText(namaSwalayan+" Lantai 2");
tombol("Baju Celana Sepatu Cowok",v->menuBarang("Pakaian Cowok",pakaianPria,this::menuLantai2));
tombol("Baju Celana Sepatu Wanita",v->menuBarang("Pakaian Wanita",pakaianWanita,this::menuLantai2));
tombol("Kembali",v->menuSwalayan());bicara("Lantai 2: baju celana sepatu cowok dan wanita, macam-macam warna.");}
void menuSerbaguna(){bersih();teksInfo.setText(namaSerbaguna+"\n"+teksJam()+"\n"+teksSaldo());
tombol("Beli Spring Bed Rp1.500.000",v->beliRumah("spring bed",1500000));
tombol("Beli Kulkas 2 Pintu Rp2.500.000",v->beliRumah("kulkas dua pintu",2500000));
tombol("Beli Televisi Besar Rp2.000.000",v->beliRumah("televisi besar",2000000));
tombol("Beli AC Rp3.000.000",v->beliRumah("AC",3000000));
tombol("Beli Kipas Angin Rp300.000",v->beliRumah("kipas angin",300000));
tombol("Beli Jas Hujan Rp50.000",v->{if(totalUang<50000)bicara("Uang tidak cukup.");
else{uangKeluar(50000);isiTas.add("Jas Hujan");simpanProfile();menuSerbaguna();bicara("Beli jas hujan, masuk tas.");}});
tombol("Keluar "+namaSerbaguna,v->menuBerangkat());bicara("Masuk "+namaSerbaguna+".");}
void beliRumah(String barang,int harga){
boolean sudah=(barang.equals("spring bed")&&punyaSpringBed)||(barang.equals("kulkas dua pintu")&&punyaKulkas2Pintu)||(barang.equals("televisi besar")&&punyaTvBesar)||(barang.equals("AC")&&punyaAC);
if(sudah)bicara("Sudah punya "+barang+".");else if(totalUang<harga)bicara("Uang belum cukup.");
else{uangKeluar(harga);tambahWaktu(15);if(barang.equals("spring bed"))punyaSpringBed=true;
if(barang.equals("kulkas dua pintu"))punyaKulkas2Pintu=true;
if(barang.equals("televisi besar"))punyaTvBesar=true;if(barang.equals("AC"))punyaAC=true;
simpanProfile();menuSerbaguna();bicara(barang+" dibeli, diantar ke rumah.");}}
void menuSPBU(){bersih();int hargaFull=pakaiMobil?200000:30000;
teksInfo.setText(namaSPBU+"\n"+teksJam()+"\nBensin: "+bensin+" persen\nPer liter Rp10.000\n"+teksSaldo());
for(int liter=1;liter<=5;liter++){final int l=liter;
tombol("Beli "+l+" Liter "+formatRupiah(l*10000),v->{
if(bensin>=100)bicara("Bensin sudah penuh.");else if(totalUang<l*10000)bicara("Uang tidak cukup.");
else{uangKeluar(l*10000);tambahWaktu(5);bensin=Math.min(100,bensin+l*10);simpanProfile();menuSPBU();
bicara("Beli "+l+" liter, bayar "+formatRupiah(l*10000)+". Bensin "+bensin+" persen.");}});}
tombol("Isi Penuh "+formatRupiah(hargaFull),v->{if(bensin>=100)bicara("Bensin sudah penuh.");
else if(totalUang<hargaFull)bicara("Uang tidak cukup.");
else{uangKeluar(hargaFull);tambahWaktu(10);bensin=100;simpanProfile();menuSPBU();bicara("Isi penuh. Bensin 100 persen.");}});
tombol("Isi Angin Ban",v->bicara("Ban diisi angin."));
tombol("Ke Toilet "+namaSPBU,v->{tambahWaktu(10);bicara("Ke toilet. Lega.");});
tombol("Keluar "+namaSPBU,v->menuBerangkat());
bicara("Di "+namaSPBU+". Bensin "+bensin+" persen. Beli 1 sampai 5 liter, atau isi penuh.");}
void menuWarung(){bersih();teksInfo.setText("Warung Makan\n"+teksJam()+"\n"+teksBadan()+"\n"+teksSaldo());
for(String[] m:menuWarung){int harga=Integer.parseInt(m[1]);
tombol(m[0]+" "+formatRupiah(harga),v->menuPilihanWarung(m[0],harga));}
tombol("Keluar Warung",v->menuBerangkat());bicara("Di warung makan. Mau pesan apa?");}
void menuPilihanWarung(String makanan,int harga){bersih();teksInfo.setText(makanan+" "+formatRupiah(harga));
tombol(labelMakanMinum(makanan)+" di Warung",v->{if(totalUang<harga)bicara("Uang tidak cukup.");
else{uangKeluar(harga);makanMinum(makanan);tambahWaktu(15);simpanProfile();menuWarung();
bicara(makanan+" "+kataMakanMinum(makanan)+" di warung. Lapar "+lapar+", stamina "+stamina+".");}});
tombol("Bungkus, Masuk Tas Ransel",v->{if(totalUang<harga)bicara("Uang tidak cukup.");
else{uangKeluar(harga);tambahWaktu(5);isiTas.add(makanan);simpanProfile();menuWarung();bicara(makanan+" dibungkus masuk tas.");}});
tombol("Kembali",v->menuWarung());bicara(makanan+". Makan minum di warung atau bungkus?");}
void menuShowroom(){bersih();teksInfo.setText("Showroom\n"+teksJam()+"\n"+teksSaldo());
tombol("Motor",v->menuDaftarKendaraan("Motor",daftarMotor,false));
tombol("Mobil",v->menuDaftarKendaraan("Mobil",daftarMobil,true));
tombol("Keluar Showroom",v->menuBerangkat());bicara("Masuk showroom. Ada Motor dan Mobil.");}
void menuDaftarKendaraan(String judul,String[][] daftar,boolean mobil){bersih();teksInfo.setText("Showroom "+judul);
for(String[] k:daftar)tombol(k[0]+" "+formatRupiah(Integer.parseInt(k[4])),v->menuDetailKendaraan(k,daftar,mobil));
tombol("Kembali",v->menuShowroom());bicara("Daftar "+judul+" terkini di Indonesia.");}
void menuDetailKendaraan(String[] k,String[][] daftar,boolean mobil){
int harga=Integer.parseInt(k[4]),hargaJual=harga*7/10;boolean punya=kendaraanDimiliki.contains(k[0]);
bersih();teksInfo.setText(k[0]+"\n"+k[1]+(k[2].equals("0")?" Matik":" Gigi "+k[2])+"\nMaksimal "+k[3]+" km/jam\nBeli "+formatRupiah(harga)+"\nJual "+formatRupiah(hargaJual)+"\n"+teksSaldo());
tombol("Beli "+k[0],v->{if(punya)bicara("Sudah punya.");else if(totalUang<harga)bicara("Uang belum cukup.");
else{uangKeluar(harga);tambahWaktu(30);kendaraanDimiliki.add(k[0]);kondisiKendaraan=100;simpanProfile();menuDetailKendaraan(k,daftar,mobil);bicara(k[0]+" dibeli, masuk garasi.");}});
tombol("Jual "+k[0],v->{if(!punya)bicara("Belum punya.");
else{kendaraanDimiliki.remove(k[0]);uangMasuk(hargaJual);tambahWaktu(15);
if(kendaraanDipakai.equals(k[0])){kendaraanDipakai="Motor Bebek";pakaiMobil=false;kendaraanManual=true;jumlahGigi=4;kecepatanMaksDipakai=80;}
simpanProfile();menuDetailKendaraan(k,daftar,mobil);bicara(k[0]+" dijual dapat "+formatRupiah(hargaJual)+".");}});
if(punya)tombol("Pakai "+k[0],v->pakaiKendaraan(k[0],mobil,!k[1].equals("Matik"),Integer.parseInt(k[2]),Integer.parseInt(k[3])));
tombol("Kembali",v->menuDaftarKendaraan(mobil?"Mobil":"Motor",daftar,mobil));
bicara(k[0]+", harga "+formatRupiah(harga)+". Beli atau jual?");}
int jarakLokasi(String nama){return 2+Math.abs(nama.hashCode())%13;}
String tujuanSesuaiJenis(String jenis){ArrayList<String> cocok=new ArrayList<>();
for(String l:daftarLokasi){String n=l.toLowerCase();boolean masuk=false;
if(jenis.equals("Anak Sekolah"))masuk=n.startsWith("sma")||n.startsWith("smk")||n.startsWith("smp");
else if(jenis.equals("Mahasiswa"))masuk=n.contains("universitas")||n.contains("its")||n.contains("politeknik")||n.contains("uin");
else if(jenis.equals("Ibu-Ibu Bawa Belanjaan"))masuk=n.startsWith("pasar");
else if(jenis.equals("Turis"))masuk=n.contains("taman")||n.contains("museum")||n.contains("monumen")||n.contains("kenjeran")||n.contains("kebun binatang");
else if(jenis.equals("Orang Tua"))masuk=n.contains("masjid")||n.contains("gereja")||n.startsWith("pasar")||n.startsWith("rs");
else if(jenis.equals("Orang Kantoran Buru-Buru"))masuk=n.contains("plaza")||n.contains("mall")||n.contains("kawasan")||n.contains("stasiun")||n.contains("bandara");
if(masuk&&!l.equals(lokasiSekarang))cocok.add(l);}
return cocok.isEmpty()?daftarLokasi[acak.nextInt(daftarLokasi.length)]:cocok.get(acak.nextInt(cocok.size()));}
void cariOrderan(boolean luar){if(lapar<=0){bicara("Lapar habis. Makan dulu.");menuPangkalan();return;}
if(stamina<=0){bicara("Stamina habis. Istirahat dulu.");menuPangkalan();return;}
orderanLuarKota=luar;penumpangSpesial=!luar&&!sudahMenikah&&orderSejakSpesial>=3;
if(penumpangSpesial){penumpang=wanitaSpesial;jenisPenumpang="Penumpang Wanita Spesial";
do{tujuan=daftarLokasi[acak.nextInt(daftarLokasi.length)];}while(tujuan.equals(lokasiSekarang));
jarakKm=jarakLokasi(tujuan);}
else{penumpang=pilih(daftarPenumpang);jenisPenumpang=luar?"Penumpang Biasa":pilih(jenisDaftar);
if(luar){String[] t=tujuanLuarKota[acak.nextInt(tujuanLuarKota.length)];tujuan=t[0];jarakKm=Integer.parseInt(t[1]);}
else{tujuan=tujuanSesuaiJenis(jenisPenumpang);jarakKm=jarakLokasi(tujuan);}}
ruteDipakai=tentukanRute(tujuan,luar);tarif=jarakKm*(pakaiMobil?5000:3000);
if(jenisPenumpang.equals("Anak Sekolah"))tarif=tarif*70/100;
if(jenisPenumpang.equals("Orang Kantoran Buru-Buru"))tarif=tarif*150/100;
if(jenisPenumpang.equals("Turis"))tarif=tarif*140/100;
if(luar)tarif+=20000;if(cuaca.equals("Hujan"))tarif=tarif*120/100;
if(faseJam().equals("malam"))tarif=tarif*120/100;
bersih();teksInfo.setText("Orderan masuk!\n"+teksTanggal()+"\n"+teksJam()+"\nCuaca: "+cuaca+"\n"+(luar?"LUAR KOTA\n":"DALAM KOTA\n")+jenisPenumpang+"\nPenumpang: "+penumpang+"\nDari: "+lokasiSekarang+"\nKe: "+tujuan+"\nRute: "+String.join(", ",ruteDipakai)+"\nJarak: "+jarakKm+" km\nTarif: "+formatRupiah(tarif)+"\n"+teksBadan());
tombol("Terima Orderan",v->{if(bensin<20)bicara("Bensin tinggal "+bensin+" persen. Isi di "+namaSPBU+".");
else if(kondisiKendaraan<15)bicara("Kondisi kendaraan bahaya. Servis di bengkel.");else mulaiMengemudi();});
tombol("Tolak, Cari Lagi",v->cariOrderan(luar));tombol("Ganti Pilihan Order",v->menuPangkalan());
tombol("Ke "+namaSPBU,v->menuSPBU());tombol("Ke Bengkel",v->menuBengkel());tombol("Kembali",v->menuBerangkat());
bicara("Orderan "+(luar?"luar kota":"dalam kota")+" masuk. "+jenisPenumpang+" "+penumpang+" ke "+tujuan+". Rute lewat "+String.join(", ",ruteDipakai)+". Jarak "+jarakKm+" kilometer. Tarif "+formatRupiah(tarif)+". Terima atau tolak?");}
void ngobrol(){if(penumpangSpesial&&!sudahMenikah){rasaCinta=Math.min(100,rasaCinta+5);
bicara(obrolanCinta[urutanObrolan%obrolanCinta.length]+" Hatinya "+warnaHati()+".");urutanObrolan++;}
else if(jenisPenumpang.equals("Turis"))bicara("Turis tanya wisata Surabaya.");
else if(jenisPenumpang.equals("Orang Kantoran Buru-Buru"))bicara("Cepat ya Mas, ada rapat.");
else if(jenisPenumpang.equals("Orang Tua"))bicara("Pelan-pelan saja Nak.");
else bicara(penumpang+" bilang terima kasih Mas "+namaKarakter+".");}
void mulaiMengemudi(){sedangMengemudi=true;mesinMenyala=false;kecepatan=0;gigi=0;gasTerkunci=false;
sisaMeter=jarakKm*1000;urutanJalan=0;jarakSejakJalan=0;hitungDetik=0;
adaRintangan=false;lampuMerah=false;palangKeretaTurun=false;jedaKejadian=20;
sudahDiingatkanHujan=false;sudahDiingatkanLampu=false;menuKemudi();
String pesan="Penumpang naik. "+jenisPenumpang+" "+penumpang+". "+teksJam()+". Cuaca "+cuaca.toLowerCase()+". ";
if(cuaca.equals("Hujan"))pesan+="Sekarang turun hujan, segera pakai jas hujan. ";
if(faseJam().equals("malam"))pesan+="Ini sudah malam. Nyalakan lampu kendaraan kamu agar jalan terlihat terang. ";
pesan+="Rute ke "+tujuan+" lewat "+String.join(", ",ruteDipakai)+". Tekan Starter baru Gas.";
bicara(pesan);}
void menuKemudi(){bersih();perbaruiKemudi();
tombol("Starter",v->{if(mesinMenyala)bicara("Mesin sudah menyala.");
else{mesinMenyala=true;perbaruiKemudi();bicara("Brum brum, mesin menyala. Tekan Gas.");}});
tombol("Matikan Mesin",v->{mesinMenyala=false;kecepatan=0;gasTerkunci=false;gigi=0;perbaruiKemudi();bicara("Mesin dimatikan.");});
tombol("Gas",v->tekanGas());
tombolKunciGas=new Button(this);tombolKunciGas.setText(gasTerkunci?"Lepas Kunci Gas":"Kunci Gas");
tombolKunciGas.setTextSize(18);tombolKunciGas.setOnClickListener(v->kunciGas());layout.addView(tombolKunciGas);
tombol("Rem",v->{kecepatan=0;gasTerkunci=false;gigi=0;perbaruiKemudi();bicara("Rem. Berhenti.");});
tombolBelokKiri=new Button(this);tombolBelokKiri.setText("Belok Kiri");tombolBelokKiri.setTextSize(18);
tombolBelokKiri.setOnClickListener(v->belok("kiri"));layout.addView(tombolBelokKiri);
tombolBelokKanan=new Button(this);tombolBelokKanan.setText("Belok Kanan");tombolBelokKanan.setTextSize(18);
tombolBelokKanan.setOnClickListener(v->belok("kanan"));layout.addView(tombolBelokKanan);
tombolJasHujan=new Button(this);tombolJasHujan.setText(jasHujanDipakai?"Lepas Jas Hujan":"Pakai Jas Hujan");
tombolJasHujan.setTextSize(18);tombolJasHujan.setOnClickListener(v->pakaiJasHujan());layout.addView(tombolJasHujan);
tombolLampu=new Button(this);tombolLampu.setText(lampuMenyala?"Matikan Lampu":"Nyalakan Lampu");
tombolLampu.setTextSize(18);tombolLampu.setOnClickListener(v->nyalakanLampu());layout.addView(tombolLampu);
tombol("Ngobrol Sama Penumpang",v->ngobrol());tombol("Klakson",v->bicara("Tin tin."));
tombol("Dengar Sisa Jarak",v->bicara("Sisa "+sisaMeter+" meter ke "+tujuan+". "+teksJam()+". Kecepatan "+kecepatan+(kendaraanManual?", gigi "+gigi:", matik")+". Bensin "+bensin+" persen. Stamina "+stamina+", lapar "+lapar+". Cuaca "+cuaca.toLowerCase()+"."));}
void pakaiJasHujan(){if(jasHujanDipakai){jasHujanDipakai=false;tombolJasHujan.setText("Pakai Jas Hujan");perbaruiKemudi();
bicara(cuaca.equals("Hujan")?"Jas hujan dilepas, masih hujan.":"Hujan berhenti. Jas hujan dilepas.");}
else if(isiTas.contains("Jas Hujan")){jasHujanDipakai=true;tombolJasHujan.setText("Lepas Jas Hujan");perbaruiKemudi();
bicara("Jas hujan dipakai. Badan tidak basah, jalan pelan-pelan.");}
else bicara("Jas hujan tidak ada di tas. Badan basah. Beli di "+namaSerbaguna+".");}
void nyalakanLampu(){lampuMenyala=!lampuMenyala;tombolLampu.setText(lampuMenyala?"Matikan Lampu":"Nyalakan Lampu");
perbaruiKemudi();bicara(lampuMenyala?"Lampu menyala. Jalan terang.":"Lampu dimatikan.");}
void perbaruiKemudi(){if(teksInfo==null)return;
teksInfo.setText("Mengantar "+jenisPenumpang+" "+penumpang+" ke "+tujuan+"\n"+teksJam()+"\nRute: "+String.join(", ",ruteDipakai)+"\nCuaca: "+cuaca+"\nMesin: "+(mesinMenyala?"menyala":"mati")+"\nLampu: "+(lampuMenyala?"menyala":"mati")+"\nJas hujan: "+(jasHujanDipakai?"dipakai":"belum")+"\nSisa: "+sisaMeter+" meter\nKecepatan: "+kecepatan+" km/jam"+(kendaraanManual?"\nGigi: "+gigi:"\nMatik")+"\nBensin: "+bensin+" persen\n"+teksBadan());}
int hitungGigi(){if(!kendaraanManual||kecepatan==0)return 0;
int per=Math.max(1,kecepatanMaksDipakai/jumlahGigi);
return Math.min(jumlahGigi,Math.max(1,(kecepatan+per-1)/per));}
void tekanGas(){if(sedangTilang){bicara("Sedang tilang, tunggu.");return;}
if(!mesinMenyala){bicara("Tekan Starter dulu.");return;}
kecepatan=Math.min(kecepatanMaksDipakai,kecepatan+15);int g=hitungGigi();
if(kendaraanManual&&g!=gigi){gigi=g;perbaruiKemudi();bicara("Naik gigi "+gigi+". Kecepatan "+kecepatan+".");}
else{perbaruiKemudi();bicara("Gas. Kecepatan "+kecepatan+".");}}
void kunciGas(){if(sedangTilang){bicara("Sedang tilang, tunggu.");return;}
if(!mesinMenyala){bicara("Tekan Starter dulu.");return;}
gasTerkunci=!gasTerkunci;if(gasTerkunci&&kecepatan==0)kecepatan=15;gigi=hitungGigi();
tombolKunciGas.setText(gasTerkunci?"Lepas Kunci Gas":"Kunci Gas");perbaruiKemudi();
bicara(gasTerkunci?"Gas terkunci, jalan otomatis.":"Gas tidak terkunci.");}
void belok(String arah){boolean berhasil=adaRintangan;String r=namaRintangan;
adaRintangan=false;jarakRintangan=0;if(berhasil)jedaKejadian=60;perbaruiKemudi();
bicara(berhasil?"Belok "+arah+", menghindari "+r+". Aman.":"Belok "+arah+".");}
void menuPersimpangan(){kecepatan=0;gasTerkunci=false;gigi=0;bersih();
teksInfo.setText("Persimpangan "+persimpangan+"\nTujuan: "+tujuan);
if(persimpangan.equals("Kediri")){
tombol("Tetap Lurus ke Tulungagung Trenggalek Ponorogo",v->pilihArah("lurus"));
tombol("Belok Kanan ke Ngawi Madiun",v->pilihArah("kanan"));
tombol("Belok Kiri ke Blitar Malang",v->pilihArah("kiri"));
bicara("Persimpangan Kediri. Lurus Tulungagung Trenggalek Ponorogo, kanan Ngawi Madiun, kiri Blitar Malang. Tujuan "+tujuan+".");}
else{tombol("Tetap Lurus ke Kota Malang",v->pilihArah("lurus"));
tombol("Belok Kiri ke Pasuruan Probolinggo Banyuwangi",v->pilihArah("kiri"));
bicara("Persimpangan Porong. Lurus Malang, kiri Pasuruan Lumajang Probolinggo Situbondo Banyuwangi. Tujuan "+tujuan+".");}}
void pilihArah(String arah){if(!arah.equals(arahBenar)){bicara("Salah jalan, seharusnya "+(arahBenar.equals("lurus")?"tetap lurus":"belok "+arahBenar)+".");return;}
sudahPersimpangan=true;menuKemudi();bicara("Benar arah "+tujuan+". Tekan Gas lagi.");}
void menuBanBocor(){bersih();teksInfo.setText("Ban Bocor!\nSisa "+sisaMeter+" meter");
tombol("Tambal Sendiri",v->{tambahWaktu(20);stamina=Math.max(0,stamina-10);jedaKejadian=60;menuKemudi();bicara("Tambal sendiri selesai. Starter dan Gas lagi.");});
tombol("Dorong ke Bengkel Rp20.000",v->{if(totalUang<20000)bicara("Uang tidak cukup.");
else{uangKeluar(20000);tambahWaktu(40);kondisiKendaraan=Math.min(100,kondisiKendaraan+20);jedaKejadian=60;simpanProfile();menuKemudi();bicara("Ban ditambal di bengkel. Starter dan Gas lagi.");}});
bicara("Ban bocor. Tambal sendiri atau dorong ke bengkel Rp20.000?");}
void kenaTilang(){sedangTilang=true;mesinMenyala=false;kecepatan=0;gasTerkunci=false;gigi=0;lampuMerah=false;
perbaruiKemudi();bicara("Menerobos lampu merah. Polisi menghentikan. Kendaraan mati sendiri. Periksa SIM STNK, proses tilang 1 menit.");
handler.postDelayed(()->{sedangTilang=false;uangKeluar(Math.min(20000,totalUang));simpanProfile();perbaruiKemudi();
if(aplikasiAktif&&sedangMengemudi)bicara("Tilang selesai. Denda Rp20.000. Uang sekarang "+formatRupiah(totalUang)+". Hidupkan lagi tekan Starter baru Gas.");},60000);}
void jalanTerus(){handler.postDelayed(this::jalanTerus,1000);
if(!aplikasiAktif||!sedangMengemudi||sedangTilang)return;
if(gasTerkunci&&kecepatan<kecepatanMaksDipakai){kecepatan=Math.min(kecepatanMaksDipakai,kecepatan+5);
int g=hitungGigi();if(kendaraanManual&&g!=gigi){gigi=g;bicara("Naik gigi "+gigi+".");}}
if(!gasTerkunci&&kecepatan>0){kecepatan=Math.max(0,kecepatan-2);gigi=hitungGigi();}
if(faseJam().equals("malam")&&!lampuMenyala&&!sudahDiingatkanLampu&&kecepatan>0){
sudahDiingatkanLampu=true;bicara("Ini sudah malam. Nyalakan lampu kendaraan kamu agar jalan terlihat terang.");}
if(!faseJam().equals("malam"))sudahDiingatkanLampu=false;
if(cuaca.equals("Hujan")&&!jasHujanDipakai&&!sudahDiingatkanHujan&&kecepatan>0){
sudahDiingatkanHujan=true;bicara("Sekarang turun hujan, segera pakai jas hujan.");}
if(!cuaca.equals("Hujan"))sudahDiingatkanHujan=false;
if(kecepatan>0){hitungDetik++;if(hitungDetik%5==0)tambahWaktu(1);
if(hitungDetik%10==0){stamina=Math.max(0,stamina-1);lapar=Math.max(0,lapar-1);
if(cuaca.equals("Hujan")&&!jasHujanDipakai)stamina=Math.max(0,stamina-1);
if(acak.nextInt(3)==0)kondisiKendaraan=Math.max(0,kondisiKendaraan-1);}
if(lampuMerah){detikLampuMerah++;if(detikLampuMerah>=3){kenaTilang();return;}}
int meterPerDetik=Math.max(1,kecepatan*1000/3600);
int potongan=orderanLuarKota?1000:2*meterPerDetik;
if(faseJam().equals("malam")&&!lampuMenyala)potongan=Math.max(1,potongan/2);
sisaMeter-=potongan;
if(!persimpangan.isEmpty()&&!sudahPersimpangan&&sisaMeter<jarakKm*500){menuPersimpangan();return;}
jarakSejakJalan+=potongan;int jeda=orderanLuarKota?10000:500;
if(jarakSejakJalan>=jeda&&sisaMeter>0&&urutanJalan<ruteDipakai.length){jarakSejakJalan=0;
bicara("Sekarang lewat "+ruteDipakai[urutanJalan++]+". "+teksJam()+". Sisa "+sisaMeter+" meter.");}
if(acak.nextInt(10)==0&&bensin>0)bensin--;
if(bensin<=0){sedangMengemudi=false;mesinMenyala=false;kecepatan=0;menuSPBU();bicara("Bensin habis, mogok. Dorong ke "+namaSPBU+".");return;}
if(adaRintangan){jarakRintangan-=meterPerDetik;
if(jarakRintangan<=150&&!sudahDiingatkan150){sudahDiingatkan150=true;bicara("150 meter lagi ada "+namaRintangan+". Siap belok.");}
if(jarakRintangan<=0){adaRintangan=false;kecepatan=0;gasTerkunci=false;gigi=0;
kondisiKendaraan=Math.max(0,kondisiKendaraan-15);jedaKejadian=60;perbaruiKemudi();
bicara("Menabrak "+namaRintangan+". Kondisi "+kondisiKendaraan+" persen. Gas lagi.");return;}}
if(jedaKejadian>0)jedaKejadian--;
int kejadian=acak.nextInt(60);
if(jedaKejadian==0&&sisaMeter>1000){
if(kejadian==0&&!adaRintangan){adaRintangan=true;namaRintangan=pilih(rintangan);jarakRintangan=300;
sudahDiingatkan150=false;jedaKejadian=60;bicara("300 meter di depan ada "+namaRintangan+". Nanti belok.");
if(tombolBelokKiri!=null){tombolBelokKiri.requestFocus();
tombolBelokKiri.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS,null);}}
else if(kejadian==1&&!lampuMerah){lampuMerah=true;detikLampuMerah=0;jedaKejadian=60;
bicara("Lampu merah. Berhenti tekan Rem. Menerobos tertilang.");
handler.postDelayed(()->{if(lampuMerah&&!sedangTilang){lampuMerah=false;
if(sedangMengemudi&&aplikasiAktif)bicara("Lampu hijau. Silakan jalan.");}},8000);}
else if(kejadian==2&&!palangKeretaTurun){palangKeretaTurun=true;jedaKejadian=60;
bicara("Rel kereta, palang turun, bel berbunyi. Berhenti tunggu.");
handler.postDelayed(()->{palangKeretaTurun=false;
if(sedangMengemudi&&aplikasiAktif)bicara("Kereta lewat. Palang naik. Silakan jalan.");},8000);}
else if(kejadian==3){cuaca=pilih(daftarCuaca);jedaKejadian=60;sudahDiingatkanHujan=false;
bicara("Cuaca berubah jadi "+cuaca.toLowerCase()+"."+(cuaca.equals("Hujan")?" Segera pakai jas hujan.":""));}
else if(kejadian==4){kecepatan=0;gasTerkunci=false;gigi=0;mesinMenyala=false;jedaKejadian=60;menuBanBocor();return;}}
}else detikLampuMerah=0;
perbaruiKemudi();if(sisaMeter<=0)sampaiTujuan();}
void sampaiTujuan(){sedangMengemudi=false;mesinMenyala=false;kecepatan=0;gasTerkunci=false;gigi=0;
int tip=(jenisPenumpang.equals("Orang Kantoran Buru-Buru")||jenisPenumpang.equals("Turis"))?10000:0;
uangMasuk(tarif+tip);totalOrderan++;lokasiSekarang=tujuan;
if(acak.nextInt(3)==0)kucingLapar=true;
if(penumpangSpesial&&!sudahMenikah){rasaCinta=Math.min(100,rasaCinta+15);orderSejakSpesial=0;}
else orderSejakSpesial++;
simpanProfile();
if(penumpangSpesial&&!sudahMenikah&&warnaHati().equals("merah")){bersih();
teksInfo.setText("Sampai di "+tujuan+"\n"+penumpang+" bayar "+formatRupiah(tarif)+"\nHatinya merah\n"+teksSaldo());
tombol("Mau, Menikah Sama "+penumpang,v->{sudahMenikah=true;namaIstri=penumpang;penumpangSpesial=false;
simpanProfile();menuRumah();bicara("Selamat menikah sama "+namaIstri+".");});
tombol("Tidak Dulu",v->{rasaCinta=70;penumpangSpesial=false;simpanProfile();menuBerangkat();bicara("Tidak dulu. Hatinya pink lagi.");});
bicara("Sampai di "+tujuan+". "+penumpang+" bayar "+formatRupiah(tarif)+". Hatinya merah, mengajak menikah. Mau atau tidak?");return;}
bersih();teksInfo.setText("Sampai di "+tujuan+"\n"+teksJam()+"\n"+jenisPenumpang+" "+penumpang+" turun\nBayar: "+formatRupiah(tarif)+(tip>0?"\nTip: "+formatRupiah(tip):"")+"\n"+teksBadan()+"\n"+teksSaldo());
tombol("Ke Pangkalan, Pilih Order Lagi",v->menuPangkalan());
tombol("Tas Ransel, Makan Bekal",v->menuTas(this::menuBerangkat));
tombol("Ke Warung Makan",v->menuWarung());tombol("Ke Bengkel",v->menuBengkel());
tombol("Pulang ke Rumah",v->menuRumah());tombol("Kembali",v->menuBerangkat());
bicara("Sampai di "+tujuan+". "+teksJam()+". "+penumpang+" bayar "+formatRupiah(tarif)+(tip>0?" plus tip "+formatRupiah(tip):"")+". Saldo pendapatan "+formatRupiah(saldoPendapatan)+". Saldo pengeluaran "+formatRupiah(saldoPengeluaran)+". Uang sekarang "+formatRupiah(totalUang)+". Stamina "+stamina+", lapar "+lapar+"."+peringatanBadan());}
protected void onDestroy(){aplikasiAktif=false;handler.removeCallbacksAndMessages(null);simpanProfile();
if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}