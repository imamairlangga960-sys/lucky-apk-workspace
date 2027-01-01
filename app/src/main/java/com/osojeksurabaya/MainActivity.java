package com.osojeksurabaya;

import android.app.Activity;import android.media.MediaPlayer;
import android.os.*;import android.speech.tts.TextToSpeech;
import android.view.View;import android.widget.*;import java.util.*;
public class MainActivity extends Activity{
LinearLayout layar;TextView teks;TextToSpeech suara;
Handler handler=new Handler();Random acak=new Random();
MediaPlayer latar,efek,mesin;
String namaKarakter="Imam",namaIstri="Sari",namaKucing="Milo";
String namaAnak1="Raka",namaAnak2="Nara";
String namaSwalayan="Indomaret",namaSPBU="SPBU Pertamina";
int uang=50000,stamina=100,lapar=100,jam=6,menit=0,hari=1;
boolean sudahMenikah=true,mesinNyala=false,pakaiJasHujan=false,hujan=false;
String kendaraan="Motor",tujuan="",penumpang="",arah="",tantang="";
int jarakSisa=0,ongkos=0;
boolean modeMelahirkan=false,modePulangAnak=false;
boolean istriHamil=false,mauMelahirkan=false;
int hariHamil=0,jumlahAnak=0,hatiIstri=100;
String kelaminAnak1="",kelaminAnak2="";
String[] luarNama={"Sidoarjo","Porong","Pasuruan","Probolinggo","Situbondo",
"Banyuwangi","Lumajang","Pandaan","Malang Kota","Blitar","Krian","Mojokerto",
"Jombang","Kediri","Nganjuk","Magetan","Madiun","Ngawi","Tulungagung",
"Trenggalek","Ponorogo","Pacitan","Gresik","Lamongan","Tuban","Bojonegoro"};
int[] luarKm={25,38,65,100,195,290,150,55,90,160,25,50,80,125,115,185,
165,190,155,185,200,270,25,50,100,110};

protected void onCreate(Bundle b){super.onCreate(b);
ScrollView gulung=new ScrollView(this);layar=new LinearLayout(this);
layar.setOrientation(1);layar.setPadding(30,30,30,30);
teks=new TextView(this);teks.setTextSize(20);layar.addView(teks);
gulung.addView(layar);setContentView(gulung);
suara=new TextToSpeech(this,s->{suara.setLanguage(new Locale("id","ID"));
latar(R.raw.suarapembukaan_game);menuUtama();});}

// AUDIO
void latar(int id){stopLatar();latar=MediaPlayer.create(this,id);
if(latar!=null){latar.setLooping(true);latar.setVolume(.4f,.4f);latar.start();}}
void stopLatar(){if(latar!=null){latar.stop();latar.release();latar=null;}}
void efek(int id){if(efek!=null)efek.release();
efek=MediaPlayer.create(this,id);if(efek!=null)efek.start();}
void mesinS(int id){stopMesin();mesin=MediaPlayer.create(this,id);
if(mesin!=null){mesin.setLooping(true);mesin.setVolume(.6f,.6f);mesin.start();}}
void stopMesin(){if(mesin!=null){mesin.stop();mesin.release();mesin=null;}}

void bicara(String t){teks.setText(t);
if(suara!=null)suara.speak(t,0,null,null);}
void tombol(String nama,View.OnClickListener aksi){
Button btn=new Button(this);btn.setText(nama);btn.setTextSize(18);
btn.setOnClickListener(v->{efek(nama.contains("Kembali")||nama.contains("Keluar")
?R.raw.suarakembali:R.raw.klik);aksi.onClick(v);});layar.addView(btn);}
void kosongkan(){layar.removeAllViews();layar.addView(teks);}
String teksJam(){return "Hari ke "+hari+", jam "+jam+"."+String.format("%02d",menit);}
void tambahWaktu(int m){menit+=m;while(menit>=60){menit-=60;jam++;}
if(jam>=24){jam-=24;hari++;hariBaru();}}
String namaAnak(int k){return k==1?namaAnak1:namaAnak2;}
void hariBaru(){if(istriHamil&&!mauMelahirkan){hariHamil++;
if(hariHamil>=30){mauMelahirkan=true;handler.postDelayed(()->{
bicara("Istri perutnya sakit, mau melahirkan. Cepat antarkan istri ke RS William Booth untuk melahirkan.");
menuRumah();},500);}}}

void menuUtama(){kosongkan();
bicara("Selamat datang Mas "+namaKarakter+". "+teksJam()+". Uang "+uang+
" rupiah. Stamina "+stamina+". Lapar "+lapar+".");
tombol("Masuk Rumah Jalan Bumi Arjo",v->{efek(R.raw.buka_pintu);menuRumah();});
tombol("Ambil Orderan Dalam Kota",v->ambilOrderan(false));
tombol("Ambil Orderan Luar Kota",v->ambilOrderan(true));
tombol("Pergi ke "+namaSwalayan,v->berangkat(namaSwalayan,"",3,0));
tombol("Pergi ke "+namaSPBU,v->berangkat(namaSPBU,"",3,0));
tombol("Pengaturan",v->menuPengaturan());}

void menuRumah(){kosongkan();stopMesin();latar(R.raw.suaradalamrumah);
String isi="Di rumah Jalan Bumi Arjo. Ada istri "+namaIstri+", kucing "+namaKucing;
if(jumlahAnak>=1)isi+=", anak pertama "+namaAnak1;
if(jumlahAnak>=2)isi+=", anak kedua "+namaAnak2;
if(istriHamil)isi+=". Istri sedang hamil hari ke "+hariHamil+" dari 30";
bicara(isi+". "+teksJam()+".");
if(mauMelahirkan)tombol("Antarkan Istri ke RS William Booth untuk Melahirkan",
v->{modeMelahirkan=true;
berangkat("RS William Booth Jalan Citarum nomor 5",namaIstri,3,0);});
tombol("Kamar Tidur",v->{efek(R.raw.buka_pintu);menuKamar();});
tombol("Ruang Makan",v->menuRuangMakan());
tombol("Ruang Televisi",v->menuTV());
tombol("Ngobrol Sama Istri",v->{tambahWaktu(10);
hatiIstri=Math.min(100,hatiIstri+5);
bicara(namaIstri+" bilang, Mas "+namaKarakter+" hati hati di jalan ya. "+teksJam()+".");
menuRumah2();});
tombol("Peluk Istri",v->{tambahWaktu(5);hatiIstri=Math.min(100,hatiIstri+5);
bicara("Mas "+namaKarakter+" memeluk "+namaIstri+". Istri senang. "+teksJam()+".");
menuRumah2();});
tombol("Cium Istri",v->{tambahWaktu(5);hatiIstri=Math.min(100,hatiIstri+5);
bicara("Mas "+namaKarakter+" mencium kening "+namaIstri+". Istri tersenyum. "+teksJam()+".");
menuRumah2();});
if(istriHamil)tombol("Elus Perut Istri",v->{tambahWaktu(5);
bicara("Mas "+namaKarakter+" mengelus perut "+namaIstri+" hamil hari ke "+hariHamil+". "+teksJam()+".");
menuRumah2();});
if(jumlahAnak>=1)tombol("Gendong "+namaAnak1,v->{tambahWaktu(10);
bicara("Mas "+namaKarakter+" menggendong "+namaAnak1+". Anaknya tertawa. "+teksJam()+".");
menuRumah2();});
if(jumlahAnak>=2)tombol("Gendong "+namaAnak2,v->{tambahWaktu(10);
bicara("Mas "+namaKarakter+" menggendong "+namaAnak2+". Anaknya tertawa. "+teksJam()+".");
menuRumah2();});
if(jumlahAnak>=1)tombol("Beri Susu Anak",v->{tambahWaktu(10);uang-=10000;
efek(R.raw.pengambilanitem);
bicara("Anak diberi susu. Uang tinggal "+uang+". "+teksJam()+".");menuRumah2();});
tombol("Main Sama Kucing "+namaKucing,v->{tambahWaktu(10);
bicara(namaKucing+" mengeong senang diajak main. "+teksJam()+".");menuRumah2();});
tombol("Garasi",v->menuGarasi());
tombol("Keluar Rumah",v->{efek(R.raw.buka_pintu);menuUtama();});}
void menuRumah2(){String t=teks.getText().toString();menuRumah();teks.setText(t);}

void menuKamar(){kosongkan();
bicara("Di kamar tidur. Ada tempat tidur dan lemari pakaian. "+teksJam()+".");
tombol("Tidur",v->{jam=6;menit=0;hari++;stamina=100;
lapar=Math.max(20,lapar-30);hariBaru();
if(!mauMelahirkan){efek(R.raw.jinggelpagi);
bicara("Bangun pagi. "+teksJam()+". Stamina penuh.");menuKamar2();}});
tombol("Buka Lemari Pakaian",v->{tambahWaktu(5);
bicara("Lemari dibuka. Ada baju ojek, jaket, dan jas hujan. "+teksJam()+".");
menuKamar2();});
if(sudahMenikah)tombol("Bermesraan Sama Istri "+namaIstri,v->bermesraan());
tombol("Keluar Kamar",v->{efek(R.raw.buka_pintu);menuRumah();});}
void menuKamar2(){String t=teks.getText().toString();menuKamar();teks.setText(t);}
void bermesraan(){kosongkan();stopLatar();
bicara("Mas "+namaKarakter+" dan "+namaIstri+" masuk kamar tidur, pintu ditutup. "+
"Keduanya bermesraan sebagai suami istri. Lampu dimatikan. Tunggu 1 menit.");
handler.postDelayed(()->{tambahWaktu(60);stamina=Math.max(0,stamina-10);
lapar=Math.max(0,lapar-5);hatiIstri=Math.min(100,hatiIstri+10);String kabar="";
if(!istriHamil&&jumlahAnak<2&&acak.nextInt(100)<40){istriHamil=true;hariHamil=0;
kabar=" Beberapa hari kemudian "+namaIstri+" mual mual. Ternyata istri hamil. "+
"Selamat Mas "+namaKarakter+" mau jadi bapak. Hamilnya 30 hari.";}
bicara("Satu jam kemudian keduanya istirahat. "+teksJam()+". Stamina "+stamina+"."+kabar);
String t=teks.getText().toString();menuKamar();teks.setText(t);},60000);}
void menuRuangMakan(){kosongkan();
bicara("Di ruang makan. "+teksJam()+". Lapar "+lapar+".");
tombol("Makan Bareng Istri",v->{tambahWaktu(30);lapar=100;
stamina=Math.min(100,stamina+10);
bicara("Makan bareng "+namaIstri+". Kenyang. "+teksJam()+".");menuRuangMakan();});
tombol("Kembali",v->menuRumah());}
void menuTV(){kosongkan();bicara("Di ruang televisi. "+teksJam()+".");
tombol("Nonton Bareng Istri",v->{tambahWaktu(60);
hatiIstri=Math.min(100,hatiIstri+5);
bicara("Nonton televisi bareng "+namaIstri+". "+teksJam()+".");menuTV();});
tombol("Kembali",v->menuRumah());}
void menuGarasi(){kosongkan();efek(R.raw.bukamenu);
bicara("Di garasi. Ada motor dan mobil. Kendaraan dipilih "+kendaraan+".");
tombol("Pilih Motor",v->{kendaraan="Motor";menuGarasi();});
tombol("Pilih Mobil",v->{kendaraan="Mobil";menuGarasi();});
tombol("Kembali",v->menuRumah());}

void ambilOrderan(boolean luar){
String[] tempat={"Stasiun Gubeng","Terminal Bungurasih","Kampus Unair",
"Pasar Wonokromo","Tunjungan Plaza"};
int[] kmKota={7,8,8,2,6};
String[] nama={"Budi","Ani","Rina","Dodi","Sinta"};
penumpang=nama[acak.nextInt(nama.length)];
if(luar){int i=acak.nextInt(luarNama.length);
tujuan=luarNama[i];jarakSisa=luarKm[i];}
else{int i=acak.nextInt(tempat.length);
tujuan=tempat[i];jarakSisa=kmKota[i];}
ongkos=jarakSisa*3000;kosongkan();efek(R.raw.bukamenu);
bicara("Orderan "+(luar?"luar kota":"dalam kota")+" masuk. Jemput "+penumpang+
", antar ke "+tujuan+". Jarak "+jarakSisa+" kilometer. Ongkos "+ongkos+" rupiah."+
(tujuan.equals("Pacitan")?" Lewat Tulungagung, Trenggalek, Ponorogo. "+
"Waspada, dari Trenggalek ke Pacitan jalannya naik turun dan berbelok belok.":""));
tombol("Terima Orderan",v->{efek(R.raw.konfirmasi);
berangkat(tujuan,penumpang,jarakSisa,ongkos);});
tombol("Tolak Orderan",v->menuUtama());}
void berangkat(String ke,String siapa,int jarak,int bayar){
tujuan=ke;penumpang=siapa;jarakSisa=jarak;ongkos=bayar;mesinNyala=false;
arah="";tantang="";hujan=acak.nextInt(100)<30;menuJalan();}
void menuJalan(){kosongkan();
latar(hujan?R.raw.hujan:R.raw.suarajalanraya);
bicara("Naik "+kendaraan+" menuju "+tujuan+
(penumpang.isEmpty()?"":", penumpang "+penumpang)+
". Jarak sisa "+jarakSisa+" kilometer."+(hujan?" Hujan turun.":"")+" "+teksJam()+".");
if(!mesinNyala)tombol("Starter",v->{mesinNyala=true;
efek(R.raw.suaramenyalakanmotor);
mesinS(kendaraan.equals("Motor")?R.raw.suaramesinmotor:R.raw.suaramesinmobil);
bicara("Mesin nyala.");menuJalan2();});
if(hujan&&!pakaiJasHujan)tombol("Pakai Jas Hujan",v->{pakaiJasHujan=true;
tambahWaktu(2);bicara("Jas hujan dipakai.");menuJalan2();});
tombol("Gas",v->gas());
tombol("Belok Kiri",v->{arah="kiri";tambahWaktu(2);
bicara("Belok kiri.");menuJalan2();});
tombol("Belok Kanan",v->{arah="kanan";tambahWaktu(2);
bicara("Belok kanan.");menuJalan2();});
tombol("Luruskan Kemudi",v->{arah="";bicara("Kemudi lurus.");menuJalan2();});
tombol("Klakson",v->{efek(R.raw.suaraklakson);bicara("Tin tin.");});}
void menuJalan2(){String t=teks.getText().toString();menuJalan();teks.setText(t);}
void gas(){if(!mesinNyala){bicara("Mesin belum nyala, starter dulu.");return;}
if(!tantang.isEmpty()&&!arah.equals(tantang)){
stamina=Math.max(0,stamina-5);tambahWaktu(10);
bicara("Waspada, kemudinya salah. Hampir nabrak, hati hati. Belok "+tantang+" dulu.");
menuJalan2();return;}
tantang="";arah="";tambahWaktu(5);
jarakSisa--; // dipotong 1 kilo, dalam kota dan luar kota sama
stamina=Math.max(0,stamina-1);
if(jarakSisa<=0){sampai();return;}
if((tujuan.equals("Pacitan")||tujuan.equals("Trenggalek"))
&&acak.nextInt(100)<40){
tantang=acak.nextBoolean()?"kiri":"kanan";
String naik=acak.nextBoolean()?"jalan naik, tanjakan":"jalan turun, turunan curam";
bicara("Waspada, "+naik+" dan berbelok belok. Tikungan tajam ke "+tantang+
". Belok "+tantang+" dulu baru Gas. Sisa "+jarakSisa+" kilometer.");
menuJalan2();return;}
if(acak.nextInt(100)<5){tilang();return;}
menuJalan();}
void tilang(){kosongkan();stopMesin();mesinNyala=false;
bicara("Diberhentikan polisi. Proses tilang, tunggu 1 menit.");
handler.postDelayed(()->{uang-=50000;
bicara("Tilang selesai. Denda 50000. Uang tinggal "+uang+". Starter lagi.");
String t=teks.getText().toString();menuJalan();teks.setText(t);},60000);}
void sampai(){kosongkan();mesinNyala=false;stopMesin();
if(tujuan.equals(namaSwalayan)){menuSwalayan();return;}
if(tujuan.equals(namaSPBU)){menuSPBU();return;}
if(modeMelahirkan){modeMelahirkan=false;stopLatar();
bicara("Sampai di RS William Booth Jalan Citarum nomor 5. "+namaIstri+
" masuk ruang bersalin. Mas "+namaKarakter+" menunggu. Tunggu 1 menit.");
handler.postDelayed(()->{jumlahAnak++;istriHamil=false;
mauMelahirkan=false;hariHamil=0;
String kelamin=acak.nextBoolean()?"laki laki":"perempuan";
if(jumlahAnak==1)kelaminAnak1=kelamin;else kelaminAnak2=kelamin;
kosongkan();efek(R.raw.suaramenikah);
bicara("Selamat, anaknya lahir sehat, "+kelamin+", namanya "+
namaAnak(jumlahAnak)+". Anak ke "+jumlahAnak+".");
tombol("Pulang ke Rumah Bawa Istri dan Anak",v->{modePulangAnak=true;
berangkat("Rumah Jalan Bumi Arjo",namaIstri+" dan "+namaAnak(jumlahAnak),3,0);});
},60000);return;}
if(modePulangAnak){modePulangAnak=false;
bicara("Sampai di rumah. Istri dan anak istirahat. "+teksJam()+".");
tombol("Masuk Rumah",v->{efek(R.raw.buka_pintu);menuRumah();});return;}
if(ongkos>0){uang+=ongkos;efek(R.raw.suara_pembayaran);
bicara("Sampai di "+tujuan+". "+penumpang+" turun bayar "+ongkos+
". Uang sekarang "+uang+". "+teksJam()+".");}
else bicara("Sampai di "+tujuan+". "+teksJam()+".");
tombol("Pulang ke Rumah",v->berangkat("Rumah Jalan Bumi Arjo","",3,0));
tombol("Menu Utama",v->menuUtama());}

void menuSwalayan(){kosongkan();efek(R.raw.belpintutoko);
latar(R.raw.suaradalamsualayan);
bicara("Di dalam "+namaSwalayan+". Uang "+uang+". Lapar "+lapar+". Mau beli apa?");
tombol("Beli Nasi Bungkus 15000",v->beli(15000,"Nasi dimakan. Kenyang."));
tombol("Beli Mie Instan 5000",v->beli(5000,"Mie dimakan."));
tombol("Beli Kopi 8000",v->beli(8000,"Kopi diminum."));
tombol("Beli Susu Anak 25000",v->beli(25000,"Susu anak dibeli."));
tombol("Keluar "+namaSwalayan,v->{efek(R.raw.click_01);
berangkat("Rumah Jalan Bumi Arjo","",3,0);});}
void beli(int h,String k){if(uang<h){bicara("Uang tidak cukup.");return;}
uang-=h;tambahWaktu(5);lapar=100;efek(R.raw.pengambilanitem);
bicara(k+" Uang tinggal "+uang+".");
String t=teks.getText().toString();menuSwalayan();teks.setText(t);}
void menuSPBU(){kosongkan();latar(R.raw.suarajalanraya);
bicara("Di "+namaSPBU+". Uang "+uang+".");
tombol("Isi Bensin 30000",v->{if(uang<30000){bicara("Uang tidak cukup.");return;}
uang-=30000;tambahWaktu(5);efek(R.raw.pengisianbahanbakarselesai);
bicara("Pengisian bahan bakar selesai. Uang tinggal "+uang+".");
String t=teks.getText().toString();menuSPBU();teks.setText(t);});
tombol("Keluar "+namaSPBU,v->{efek(R.raw.click_01);
berangkat("Rumah Jalan Bumi Arjo","",3,0);});}

void menuPengaturan(){kosongkan();efek(R.raw.bukamenu);
bicara("Pengaturan. Rubah nama, lalu tekan Simpan.");
EditText e1=kolom("Nama Karakter",namaKarakter),
e2=kolom("Nama Istri",namaIstri),e3=kolom("Nama Kucing",namaKucing),
e4=kolom("Nama Anak Pertama",namaAnak1),
e5=kolom("Nama Anak Kedua",namaAnak2),
e6=kolom("Nama Swalayan",namaSwalayan),e7=kolom("Nama SPBU",namaSPBU);
tombol("Simpan",v->{namaKarakter=e1.getText().toString();
namaIstri=e2.getText().toString();namaKucing=e3.getText().toString();
namaAnak1=e4.getText().toString();namaAnak2=e5.getText().toString();
namaSwalayan=e6.getText().toString();namaSPBU=e7.getText().toString();
efek(R.raw.konfirmasi);bicara("Pengaturan disimpan.");menuUtama();});
tombol("Kembali",v->menuUtama());}
EditText kolom(String label,String isi){TextView t=new TextView(this);
t.setText(label);t.setTextSize(18);layar.addView(t);
EditText e=new EditText(this);e.setText(isi);e.setTextSize(18);
layar.addView(e);return e;}
}