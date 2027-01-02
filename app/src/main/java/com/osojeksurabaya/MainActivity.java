package com.osojeksurabaya;

import android.app.Activity;import android.content.SharedPreferences;
import android.media.MediaPlayer;import android.media.PlaybackParams;
import android.os.*;import android.speech.tts.TextToSpeech;
import android.view.View;import android.widget.*;import java.util.*;
public class MainActivity extends Activity{
LinearLayout L;TextView T;TextToSpeech S;Handler H=new Handler();
Random acak=new Random();MediaPlayer latar,efek,mesin;String latarNow="";
Button btnKunci,btnJas,btnLampu;Runnable turunRunnable;
String nK="Imam",nI="Belum menikah",nKu="Mpus",wanita="Putri";
String nSw="Swalayan Joyoboyo",nToko="Toko Serbaguna Joyoboyo",nSp="SPBU Joyoboyo";
String nA1="Raka",nA2="Nara",kend="Motor Bebek",tuj="",pen="",jenis="Penumpang Biasa";
String arahBenar="",persimpangan="",tantang="",lokasi="Jalan Bumi Arjo";
int uang=1000000,stam=100,lapar=100,jam=5,men=0,hari=0,tgl=1,bulan=0,tahun=2030;
int bensin=100,kondisi=100,jarak=0,tarif=0,cinta=0,orderSejak=3,vol=90,kec=100;
int hariHamil=0,jmlAnak=0,gigiMaks=4,maksSpeed=80;
int volLatar=35,volEfek=100,kecepatan=0,gigi=0,gigiLama=0,jedaKejadian=0;
int jarakMeter=0,tempuhMeter=0,sejakStarter=0;
boolean menikah,hamil,mauLahir,mesinNyala,hujan,jas,istriIkut,calon,manual=true,mobil;
boolean springBed,kulkas2,tvBesar,ac,sudahSimpang,sedangRem;
boolean gasTerkunci,lampuMerah,palangKereta,lampuNyala,menunggu;
ArrayList<String> tas=new ArrayList<>(),kulkas=new ArrayList<>(),
rak=new ArrayList<>(),lemari=new ArrayList<>(),meja=new ArrayList<>();
HashSet<String> punyaKend=new HashSet<>(Arrays.asList("Motor Bebek"));
String baju="kaos biasa",celana="celana biasa",sepatu="sandal biasa";
String[] hariNama={"Senin","Selasa","Rabu","Kamis","Jumat","Sabtu","Minggu"};
String[] blnNama={"Januari","Februari","Maret","April","Mei","Juni","Juli","Agustus","September","Oktober","November","Desember"};
String[] lokasiKota=("Terminal Joyoboyo,Stasiun Wonokromo,Kebun Binatang Surabaya,Royal Plaza,RSAL Dr Ramelan,Masjid Al Akbar,Terminal Bungurasih,Bandara Juanda,Stasiun Gubeng,Stasiun Pasar Turi,Stasiun Surabaya Kota,Pelabuhan Tanjung Perak,Jembatan Suramadu,Kenjeran Park,Pantai Kenjeran,Tunjungan Plaza,Plaza Surabaya,Galaxy Mall,Pakuwon Mall,Ciputra World,Grand City Mall,Pasar Atom,ITC Surabaya,WTC Surabaya,Surabaya Town Square,Marvell City,City of Tomorrow,Trans Icon Mall,Lenmarc Mall,East Coast Center,Pasar Turi,Pasar Wonokromo,Pasar Keputran,Pasar Genteng,Pasar Blauran,Pasar Pabean,Pasar Kapasan,Pasar Krukah,Pasar Pucang,Pasar Manyar,Pasar Soponyono,Pasar Pegirian,Pasar Dupak,Pasar Kembang,Pasar Simo,Pasar Tandes,Pasar Balongsari,Pasar Sememi,Pasar Lakarsantri,Pasar Wiyung,RSUD Dr Soetomo,RSUD Dr Mohamad Soewandhie,RS Bhayangkara Surabaya,RS Islam Surabaya,RS Premier Surabaya,RS Siloam Surabaya,RS Husada Utama,RS Adi Husada Undaan,RS Mitra Keluarga Waru,RS Bunda Surabaya,RSAL Tanjung Perak,RS Jiwa Menur,Universitas Airlangga Kampus A,Universitas Airlangga Kampus B,Universitas Airlangga Kampus C,ITS Sukolilo,Universitas Negeri Surabaya Lidah,Universitas Negeri Surabaya Ketintang,UIN Sunan Ampel,Universitas Surabaya,Universitas Kristen Petra,Universitas Ciputra,Universitas Wijaya Kusuma,Universitas Narotama,Universitas 17 Agustus 1945,Universitas Dr Soetomo,Universitas Muhammadiyah Surabaya,Politeknik Elektronika Negeri Surabaya,Politeknik Perkapalan Negeri Surabaya,Akademi Angkatan Laut,STIESIA Surabaya,Universitas PGRI Adi Buana,SMA Negeri 1 Surabaya,SMA Negeri 2 Surabaya,SMA Negeri 5 Surabaya,SMA Negeri 6 Surabaya,SMA Negeri 9 Surabaya,SMA Negeri 15 Surabaya,SMK Negeri 1 Surabaya,SMK Negeri 2 Surabaya,SMK Negeri 5 Surabaya,SMK Negeri 6 Surabaya,SMP Negeri 1 Surabaya,SMP Negeri 3 Surabaya,SMP Negeri 12 Surabaya,SMP Negeri 19 Surabaya,SMP Negeri 22 Surabaya,Alun Alun Surabaya,Taman Bungkul,Taman Prestasi,Taman Flora,Taman Mundu,Taman Pelangi,Taman Apsari,Monumen Kapal Selam,Monumen Tugu Pahlawan,Museum Sepuluh Nopember,Museum House of Sampoerna,Kampung Lawas Maspion,Kampung Arab Ampel,Masjid Ampel,Masjid Cheng Ho,Masjid Al Falah,Masjid Mujahidin,Gereja Kathedral Surabaya,Klenteng Sanggar Agung,Pura Agung Jagat Karana,Vihara Buddhayana,Jalan Tunjungan,Jalan Darmo,Jalan Ahmad Yani,Jalan Mayjen Sungkono,Jalan HR Muhammad,Jalan Raya Gubeng,Jalan Pemuda,Jalan Basuki Rahmat,Jalan Diponegoro,Jalan Raya Mastrip,Jalan Raya Wiyung,Jalan Raya Menganti,Jalan Raya Lakarsantri,Jalan Kenjeran,Jalan Perak Barat,Jalan Perak Timur,Jalan Rajawali,Jalan Kembang Jepun,Jalan Kapasan,Jalan Undaan,Kawasan Rungkut Industri,Kawasan SIER Rungkut,Kawasan Margomulyo,Kawasan Tandes,Kawasan Benowo,Kawasan Pakal,Kawasan Sambikerep,Kawasan Citraland,Kawasan Pakuwon Indah,Kawasan Graha Famili,Kawasan Darmo Permai,Kawasan Dukuh Kupang,Kawasan Kupang Indah,Kawasan Gayungan,Kawasan Ketintang,Kawasan Pagesangan,Kawasan Jambangan,Kawasan Karang Pilang,Kawasan Waru Gunung,Kawasan Kedurus,Kawasan Kebraon,Kawasan Gunung Anyar,Kawasan Medokan Ayu,Kawasan Wonorejo,Kawasan Keputih,Kawasan Sukolilo,Kawasan Mulyorejo,Kawasan Tambaksari,Kawasan Simokerto,Kawasan Bubutan,Kawasan Krembangan,Kawasan Pabean Cantian,Kawasan Semampir,Kawasan Bulak,Kawasan Asemrowo,Kawasan Sukomanunggal,Kawasan Sawahan,Kawasan Tegalsari,Kawasan Genteng,Kawasan Gubeng,Kawasan Wonokromo,Kawasan Dukuh Pakis,Kawasan Wiyung,Kawasan Lakarsantri").split(",");
String[][] luar={{"Terminal Larangan Sidoarjo","25"},{"Terminal Bunder Gresik","22"},{"Terminal Kertajaya Mojokerto","45"},{"Terminal Bayuangga Probolinggo","95"},{"Terminal Arjosari Malang","85"},{"Terminal Landungsari Malang","90"},{"Terminal Batu","100"},{"Terminal Kepuhsari Jombang","65"},{"Terminal Anjuk Ladang Nganjuk","115"},{"Terminal Purboyo Madiun","165"},{"Terminal Seloaji Ponorogo","190"},{"Terminal Gayatri Tulungagung","150"},{"Terminal Patria Blitar","160"},{"Terminal Tamanan Kediri","125"},{"Terminal Rajekwesi Bojonegoro","110"},{"Terminal Kertonegoro Ngawi","180"},{"Terminal Maospati Magetan","170"},{"Terminal Surodakan Trenggalek","170"},{"Terminal Tawang Alun Jember","200"},{"Terminal Minak Koncar Lumajang","150"},{"Terminal Bangkalan Madura","40"},{"Terminal Sri Tanjung Banyuwangi","280"},{"Terminal Pacitan","270"}};
String[][] bumbu={{"Bawang Merah","8000"},{"Bawang Putih","7000"},{"Cabai","10000"},{"Garam","3000"},{"Gula","15000"},{"Merica","5000"},{"Ketumbar","4000"},{"Kunyit","3000"},{"Jahe","5000"},{"Lengkuas","3000"},{"Serai","2000"},{"Daun Salam","2000"},{"Kecap","12000"},{"Saus","10000"},{"Minyak Goreng","20000"},{"Tepung","12000"},{"Beras 5 Kilo","60000"},{"Kopi Bubuk","15000"},{"Teh Celup","8000"}};
String[][] sayur={{"Kangkung","3000"},{"Bayam","3000"},{"Sawi","4000"},{"Wortel","6000"},{"Kentang","10000"},{"Tomat","6000"},{"Terong","5000"},{"Kacang Panjang","5000"},{"Buncis","6000"},{"Kubis","5000"},{"Brokoli","12000"},{"Jagung","5000"},{"Labu","7000"},{"Timun","4000"}};
String[][] frozen={{"Ikan","25000"},{"Ayam","35000"},{"Daging Sapi","90000"},{"Daging Kambing","80000"},{"Udang","60000"},{"Cumi","55000"},{"Bakso","20000"},{"Sosis","25000"},{"Nugget","30000"},{"Makanan Kucing","15000"}};
String[][] mandiB={{"Sabun","5000"},{"Sampo","15000"},{"Pasta Gigi","10000"},{"Sikat Gigi","5000"},{"Handuk","30000"},{"Sabun Cuci Muka","18000"},{"Deodoran","20000"},{"Tisu","8000"}};
String[][] minumB={{"Air Mineral","5000"},{"Teh Botol","6000"},{"Kopi Kaleng","8000"},{"Susu","7000"},{"Jus","10000"},{"Soda","7000"},{"Es Teh","5000"},{"Es Krim Coklat","10000"},{"Es Krim Vanila","10000"},{"Es Krim Stroberi","10000"}};
String[][] pria={{"Kemeja Pria Biru Muda","80000","kemeja lengan panjang warna biru muda kancing putih kantong dada kiri"},{"Kemeja Pria Putih","80000","kemeja lengan panjang warna putih kancing hitam"},{"Kemeja Pria Hijau Kotak","75000","kemeja lengan pendek warna hijau daun motif kotak-kotak"},{"Kaos Pria Hitam Motor","50000","kaos lengan pendek warna hitam gambar motor besar"},{"Kaos Pria Merah Surabaya","50000","kaos lengan pendek warna merah tulisan Surabaya"},{"Kaos Pria Abu-Abu Panjang","55000","kaos lengan panjang warna abu-abu polos"},{"Jaket Pria Coklat","120000","jaket warna coklat tua resleting depan ada tudung"},{"Jaket Pria Hitam","120000","jaket warna hitam resleting depan kantong kiri kanan"},{"Hoodie Pria Biru Tua","110000","hoodie warna biru tua kantong depan tudung kepala"},{"Celana Panjang Pria Hitam","90000","celana panjang kain warna hitam"},{"Celana Panjang Pria Coklat","90000","celana panjang kain warna coklat muda"},{"Celana Pendek Pria Abu-Abu","60000","celana pendek selutut warna abu-abu kantong cargo"},{"Celana Pendek Pria Hitam","60000","celana pendek warna hitam"},{"Celana Jeans Pria Biru Tua","130000","celana jeans panjang warna biru tua jahitan kuning"},{"Celana Jeans Pria Hitam","130000","celana jeans panjang warna hitam"},{"Sarung Hijau Hitam","70000","sarung kotak-kotak hijau dan hitam"},{"Sarung Biru Putih","70000","sarung kotak-kotak biru dan putih"},{"Peci Hitam","40000","peci hitam beludru"},{"Topi Merah","45000","topi warna merah"},{"Sepatu Kets Pria Hitam","150000","sepatu kets warna hitam sol putih"},{"Sepatu Kets Pria Putih","150000","sepatu kets warna putih garis biru"},{"Sepatu Kulit Pria Coklat","200000","sepatu kulit warna coklat tua"},{"Sepatu Pantofel Pria Hitam","180000","sepatu pantofel warna hitam mengkilap"},{"Sandal Jepit Pria Biru","30000","sandal jepit warna biru"},{"Sandal Gunung Pria Hitam","90000","sandal gunung warna hitam tali pengikat"}};
String[][] wanitaB={{"Blouse Wanita Putih","80000","blouse lengan panjang warna putih pita kecil di leher"},{"Blouse Wanita Pink","80000","blouse lengan panjang warna pink kancing depan"},{"Kaos Wanita Pink Bunga","50000","kaos lengan pendek warna pink gambar bunga"},{"Kaos Wanita Kuning Kupu","50000","kaos lengan pendek warna kuning gambar kupu-kupu"},{"Kaos Wanita Ungu Panjang","55000","kaos lengan panjang warna ungu muda polos"},{"Gamis Hijau","150000","gamis panjang warna hijau daun lengan panjang"},{"Gamis Biru Tua Bunga","150000","gamis panjang warna biru tua motif bunga kecil"},{"Daster Batik Ungu","60000","daster batik warna ungu kancing depan"},{"Daster Pink Polkadot","60000","daster warna merah muda motif polkadot"},{"Rok Coklat Muda","80000","rok panjang warna coklat muda lipit-lipit"},{"Rok Hitam","80000","rok panjang warna hitam"},{"Celana Panjang Wanita Krem","90000","celana panjang kain warna krem"},{"Celana Panjang Wanita Hitam","90000","celana panjang kain warna hitam"},{"Celana Jeans Wanita Biru Muda","130000","celana jeans panjang warna biru muda"},{"Celana Jeans Wanita Putih","130000","celana jeans panjang warna putih"},{"Hijab Pink Lembut","50000","hijab segi empat warna pink lembut"},{"Hijab Coklat Susu","50000","hijab segi empat warna coklat susu"},{"Hijab Instan Hitam","55000","hijab instan warna hitam"},{"Kerudung Putih","45000","kerudung warna putih"},{"Sepatu Kets Wanita Putih Pink","150000","sepatu kets warna putih garis pink"},{"Sepatu Flat Wanita Krem","120000","sepatu flat warna krem pita kecil"},{"Sepatu Hak Wanita Hitam","140000","sepatu hak rendah warna hitam"},{"Sandal Wanita Pink","70000","sandal wanita warna pink bunga kecil"},{"Sandal Jepit Wanita Ungu","30000","sandal jepit warna ungu"}};
String[][] warungM={{"Nasi Rawon","20000"},{"Soto Lamongan","15000"},{"Pecel Madiun","12000"},{"Rujak Cingur","18000"},{"Tahu Tek","13000"},{"Lontong Balap","12000"},{"Sate Madura","20000"},{"Nasi Campur","15000"},{"Ayam Goreng","18000"},{"Lele Goreng","15000"},{"Mie Goreng","13000"},{"Nasi Goreng","15000"},{"Es Teh","5000"},{"Es Jeruk","6000"},{"Es Degan","10000"},{"Kopi","5000"},{"Susu Hangat","7000"},{"Teh Hangat","4000"},{"Jeruk Hangat","5000"}};
String[][] motorL={{"Honda BeAT","Matik","0","90","1000000"},{"Honda Scoopy","Matik","0","90","1200000"},{"Honda Vario 160","Matik","0","110","1800000"},{"Honda PCX 160","Matik","0","115","2200000"},{"Yamaha NMAX","Matik","0","115","2200000"},{"Yamaha Aerox","Matik","0","115","2000000"},{"Honda Supra X","Bebek","4","100","1200000"},{"Honda Revo","Bebek","4","90","900000"},{"Yamaha Jupiter Z1","Bebek","4","100","1100000"},{"Yamaha Vixion","Kopling","5","130","2500000"},{"Honda CBR150R","Kopling","5","140","3500000"},{"Yamaha R15","Kopling","5","140","3500000"},{"Honda CRF150L","Kopling","5","120","3000000"},{"Kawasaki KLX","Kopling","5","120","3000000"}};
String[][] mobilL={{"Daihatsu Ayla","Mobil","6","160","8000000"},{"Toyota Agya","Mobil","6","160","8500000"},{"Honda Brio","Mobil","6","170","10000000"},{"Daihatsu Sigra","Mobil","6","160","9000000"},{"Toyota Calya","Mobil","6","160","9500000"},{"Toyota Avanza","Mobil","6","180","15000000"},{"Daihatsu Xenia","Mobil","6","180","14000000"},{"Suzuki Ertiga","Mobil","6","180","15000000"},{"Toyota Rush","Mobil","6","190","18000000"},{"Daihatsu Terios","Mobil","6","190","17000000"},{"Toyota Innova","Mobil","6","200","22000000"},{"Toyota Fortuner","Mobil","6","220","30000000"},{"Mitsubishi Pajero Sport","Mobil","6","220","30000000"}};
protected void onCreate(Bundle b){super.onCreate(b);muat();
String[] wn={"Putri","Ayu","Intan","Nabila","Sinta","Rahma","Diah","Laras","Wulan","Fitri"};
if(wanita.equals("Putri"))wanita=wn[acak.nextInt(wn.length)];
ScrollView g=new ScrollView(this);L=new LinearLayout(this);
L.setOrientation(1);L.setPadding(40,40,40,40);
T=new TextView(this);T.setTextSize(20);L.addView(T);g.addView(L);setContentView(g);
S=new TextToSpeech(this,s->{S.setLanguage(new Locale("id","ID"));
latar(R.raw.suarapembukaan_game,"pembukaan");
say("Selamat datang di OS Ojek Surabaya, Mas "+nK+". "+tglTxt()+". "+jamTxt()+
". Cuaca "+(hujan?"hujan":"panas")+". Uang "+rp(uang)+". Stamina "+stam+
", lapar "+lapar+". Di rumah Jalan Bumi Arjo ada kucing "+nKu+
". Keluar rumah, ambil motor di garasi, lalu berangkat.");rumah();});}
void latar(int id,String n){if(n.equals(latarNow))return;latarNow=n;
if(latar!=null){latar.stop();latar.release();}latar=MediaPlayer.create(this,id);
if(latar!=null){latar.setLooping(true);
latar.setVolume(volLatar/100f,volLatar/100f);latar.start();}}
void efek(int id){if(efek!=null)efek.release();efek=MediaPlayer.create(this,id);
if(efek!=null){efek.setVolume(volEfek/100f,volEfek/100f);efek.start();}}
void mesinS(int id){stopMesin();mesin=MediaPlayer.create(this,id);
if(mesin!=null){mesin.setLooping(true);mesin.start();aturSuaraMesin();}}
void aturSuaraMesin(){if(mesin==null)return;try{
float nada=0.7f+(kecepatan/(float)Math.max(1,maksSpeed))*1.3f;
if(manual&&gigi>0)nada-=(gigi-1)*0.08f;
nada=Math.max(0.6f,Math.min(2.0f,nada));
PlaybackParams p=new PlaybackParams();p.setPitch(nada);p.setSpeed(nada);
mesin.setPlaybackParams(p);
float v=0.4f+(kecepatan/(float)Math.max(1,maksSpeed))*0.6f;
mesin.setVolume(v,v);}catch(Exception e){}}
void stopMesin(){if(mesin!=null){mesin.stop();mesin.release();mesin=null;}}
void stopTurun(){if(turunRunnable!=null)H.removeCallbacks(turunRunnable);
sedangRem=false;}
void stopSemuaSuara(){H.removeCallbacksAndMessages(null);gasTerkunci=false;
if(latar!=null){latar.stop();latar.release();latar=null;latarNow="";}
if(efek!=null){efek.stop();efek.release();efek=null;}
stopMesin();if(S!=null){S.stop();S.shutdown();S=null;}}
void say(String t){T.setText(t);if(S!=null){S.setSpeechRate(kec/100f);
Bundle p=new Bundle();p.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME,
Math.min(1f,vol/100f));S.speak(t,0,p,"ojol");}}
void kosong(){L.removeAllViews();L.addView(T);}
Button btn(String n,View.OnClickListener a){Button x=new Button(this);
x.setText(n);x.setTextSize(18);x.setOnClickListener(v->{
efek(n.contains("Kembali")||n.contains("Keluar")?R.raw.suarakembali:R.raw.klik);
a.onClick(v);});L.addView(x);return x;}
String rp(int j){return "Rp"+String.format(Locale.GERMANY,"%,d",j).replace(',','.');}
String tglTxt(){return hariNama[hari%7]+", "+tgl+" "+blnNama[bulan]+" "+tahun;}
String jamTxt(){return "Jam "+String.format("%02d.%02d",jam,men)+
(jam<11?" pagi":jam<15?" siang":jam<19?" sore":" malam");}
String meterTxt(int m){return m<1000?m+" meter":
(m/1000)+(m%1000==0?"":"."+(m%1000/100))+" kilometer";}
void tWkt(int m){men+=m;while(men>=60){men-=60;jam++;
lapar=Math.max(0,lapar-4);stam=Math.max(0,stam-3);
if(jam>=24){jam-=24;hariBaru();}}simpan();}
void hariBaru(){hari++;tgl++;if(tgl>30){tgl=1;bulan++;if(bulan>11){bulan=0;tahun++;}}
hujan=acak.nextInt(3)==2;
if(hamil&&!mauLahir){hariHamil++;if(hariHamil>=30)mauLahir=true;}}
boolean adaDi(String n,String[][] d){for(String[] x:d)if(x[0].equals(n))return true;return false;}
String model(String n){for(String[] x:pria)if(x[0].equals(n))return x[2];
for(String[] x:wanitaB)if(x[0].equals(n))return x[2];return n;}
void simpan(){SharedPreferences.Editor e=getSharedPreferences("profile",0).edit();
e.putBoolean("ada",true);e.putString("nK",nK);e.putString("nI",nI);
e.putString("nKu",nKu);e.putString("wanita",wanita);e.putString("nSw",nSw);
e.putString("nToko",nToko);e.putString("nSp",nSp);e.putString("kend",kend);
e.putInt("uang",uang);e.putInt("stam",stam);e.putInt("lapar",lapar);
e.putInt("jam",jam);e.putInt("men",men);e.putInt("hari",hari);e.putInt("tgl",tgl);
e.putInt("bulan",bulan);e.putInt("tahun",tahun);e.putInt("bensin",bensin);
e.putInt("kondisi",kondisi);e.putInt("cinta",cinta);e.putInt("vol",vol);
e.putInt("kec",kec);e.putInt("volLatar",volLatar);e.putInt("volEfek",volEfek);
e.putInt("hariHamil",hariHamil);e.putInt("jmlAnak",jmlAnak);
e.putBoolean("menikah",menikah);e.putBoolean("hamil",hamil);
e.putBoolean("mauLahir",mauLahir);e.putBoolean("springBed",springBed);
e.putBoolean("kulkas2",kulkas2);e.putBoolean("tvBesar",tvBesar);
e.putBoolean("ac",ac);e.putStringSet("punyaKend",punyaKend);
e.putString("tas",String.join("\n",tas));e.putString("kulkas",String.join("\n",kulkas));
e.putString("rak",String.join("\n",rak));e.putString("lemari",String.join("\n",lemari));
e.putString("meja",String.join("\n",meja));e.apply();}
ArrayList<String> pecah(String s){return s==null||s.isEmpty()?
new ArrayList<>():new ArrayList<>(Arrays.asList(s.split("\n")));}
void muat(){SharedPreferences p=getSharedPreferences("profile",0);
if(!p.getBoolean("ada",false))return;
nK=p.getString("nK",nK);nI=p.getString("nI",nI);nKu=p.getString("nKu",nKu);
wanita=p.getString("wanita",wanita);nSw=p.getString("nSw",nSw);
nToko=p.getString("nToko",nToko);nSp=p.getString("nSp",nSp);
kend=p.getString("kend",kend);uang=p.getInt("uang",uang);
stam=p.getInt("stam",100);lapar=p.getInt("lapar",100);jam=p.getInt("jam",5);
men=p.getInt("men",0);hari=p.getInt("hari",0);tgl=p.getInt("tgl",1);
bulan=p.getInt("bulan",0);tahun=p.getInt("tahun",2030);
bensin=p.getInt("bensin",100);kondisi=p.getInt("kondisi",100);
cinta=p.getInt("cinta",0);vol=p.getInt("vol",90);kec=p.getInt("kec",100);
volLatar=p.getInt("volLatar",35);volEfek=p.getInt("volEfek",100);
hariHamil=p.getInt("hariHamil",0);jmlAnak=p.getInt("jmlAnak",0);
menikah=p.getBoolean("menikah",false);hamil=p.getBoolean("hamil",false);
mauLahir=p.getBoolean("mauLahir",false);springBed=p.getBoolean("springBed",false);
kulkas2=p.getBoolean("kulkas2",false);tvBesar=p.getBoolean("tvBesar",false);
ac=p.getBoolean("ac",false);
punyaKend=new HashSet<>(p.getStringSet("punyaKend",punyaKend));
tas=pecah(p.getString("tas",""));kulkas=pecah(p.getString("kulkas",""));
rak=pecah(p.getString("rak",""));lemari=pecah(p.getString("lemari",""));
meja=pecah(p.getString("meja",""));}
void rumah(){kosong();stopMesin();stopTurun();gasTerkunci=false;
latar(R.raw.suaradalamrumah,"rumah");simpan();lokasi="Jalan Bumi Arjo";
say("Di dalam rumah Jalan Bumi Arjo. "+tglTxt()+". "+jamTxt()+". "+
(menikah?"Ada istri "+nI+". ":"Tinggal sendiri. ")+"Kucing "+nKu+
(jmlAnak>=1?", anak pertama "+nA1:"")+(jmlAnak>=2?", anak kedua "+nA2:"")+
(hamil?". Istri hamil hari ke "+hariHamil+" dari 30":"")+
". Ada kamar tidur, dapur, ruang makan, ruang televisi, kamar mandi, pintu keluar. "+
"Stamina "+stam+", lapar "+lapar+", uang "+rp(uang)+".");
if(mauLahir)btn("Antarkan Istri ke RS William Booth untuk Melahirkan",v->keRS());
btn("Masuk Kamar Tidur",v->{efek(R.raw.buka_pintu);kamar();});
btn("Masuk Dapur",v->dapur());btn("Masuk Ruang Makan",v->ruangMakan());
btn("Masuk Ruang Televisi",v->tv());btn("Masuk Kamar Mandi",v->mandi());
btn("Beri Makan Kucing "+nKu,v->beriKucing());
btn("Elus Kucing "+nKu,v->say("Mengelus "+nKu+". Meong meong, senang."));
if(menikah)btn("Ngobrol Sama Istri",v->{tWkt(15);
say(nI+" cerita hari ini. "+jamTxt()+".");});
btn("Tas Ransel",v->menuTas(this::rumah));
btn("Pengaturan",v->atur());
btn("Pintu Keluar, Keluar Rumah",v->{efek(R.raw.buka_pintu);luarRumah();});
btn("Keluar Game",v->keluarGame());}
void beriKucing(){if(kulkas.remove("Ikan")||tas.remove("Ikan")){
simpan();say(nKu+" makan ikan. Meong, senang.");}
else if(kulkas.remove("Makanan Kucing")||tas.remove("Makanan Kucing")){
simpan();say(nKu+" makan makanan kucing. Kenyang.");}
else say("Tidak ada ikan atau makanan kucing. Beli di "+nSw+" bagian frozen food.");}
void menuTas(Runnable kembali){kosong();
say("Tas ransel isinya "+tas.size()+" barang"+
(tas.isEmpty()?".":": "+String.join(", ",tas)+"."));
for(String b:new ArrayList<>(tas))btn("Makan Minum "+b,v->{
tas.remove(b);tWkt(15);lapar=Math.min(100,lapar+40);
stam=Math.min(100,stam+10);simpan();menuTas(kembali);
say(b+" dimakan diminum. Lapar "+lapar+", stamina "+stam+".");});
btn("Kembali",v->kembali.run());}
void kamar(){kosong();
say("Di kamar tidur. Ada "+(springBed?"spring bed":"tempat tidur lipat")+
", lemari pakaian, "+(ac?"AC":"kipas angin")+". Dipakai "+baju+", "+celana+", "+sepatu+".");
btn("Tidur",v->{jam=5;men=0;hariBaru();stam=100;lapar=Math.max(lapar,70);
efek(R.raw.jinggelpagi);simpan();kamar();
say("Tidur nyenyak. Bangun pagi. "+tglTxt()+". "+jamTxt()+
". Stamina "+stam+", lapar "+lapar+".");});
if(menikah)btn("Tidur Bersama Istri "+nI,v->tidurBersama());
if(hamil)btn("Elus Perut Istri",v->say("Mengelus perut "+nI+
". Hamil hari ke "+hariHamil+" dari 30."));
btn("Buka Lemari Pakaian",v->menuLemari());
btn("Keluar Kamar",v->{efek(R.raw.buka_pintu);rumah();});}
void tidurBersama(){kosong();stopMesin();
say("Mas "+nK+" dan "+nI+" di tempat tidur, pintu kamar ditutup. "+
"Keduanya bermesraan sebagai suami istri. Lampu dimatikan. Tunggu 1 menit.");
H.postDelayed(()->{tWkt(60);stam=Math.max(0,stam-10);
lapar=Math.max(0,lapar-5);String kabar="";
if(!hamil&&jmlAnak<2&&acak.nextInt(100)<40){hamil=true;hariHamil=0;
kabar=" Beberapa hari kemudian "+nI+" mual mual. Ternyata istri hamil. "+
"Selamat Mas "+nK+" mau jadi bapak. Hamilnya 30 hari, jelang 1 bulan istri akan melahirkan.";}
simpan();kamar();say("Satu jam kemudian keduanya istirahat. "+jamTxt()+"."+kabar);},60000);}
void keRS(){kosong();latar(R.raw.suarajalanraya,"jalan");
say("Sampai di RS William Booth Jalan Citarum nomor 5. "+nI+
" masuk ruang bersalin. Mas "+nK+" menunggu di luar. Tunggu 1 menit.");
H.postDelayed(()->{jmlAnak++;hamil=false;mauLahir=false;hariHamil=0;
efek(R.raw.suaramenikah);String kel=acak.nextBoolean()?"laki laki":"perempuan";
String nama=jmlAnak==1?nA1:nA2;simpan();kosong();
say("Selamat, anaknya lahir sehat, "+kel+", namanya "+nama+". Anak ke "+jmlAnak+".");
btn("Pulang ke Rumah Bawa Istri dan Anak",v->rumah());},60000);}
void menuLemari(){kosong();
say("Di depan lemari pakaian. "+(lemari.isEmpty()?
"Lemari kosong. Beli di lantai 2 "+nSw+".":
"Isinya: "+String.join(", ",lemari)+"."));
btn("Keluarkan Baju Celana Sepatu dari Tas ke Lemari",v->{
boolean ada=false;for(String b:new ArrayList<>(tas))
if(adaDi(b,pria)||adaDi(b,wanitaB)){ada=true;tas.remove(b);lemari.add(b);}
simpan();menuLemari();say(ada?"Baju celana sepatu dikeluarkan ke lemari.":
"Di tas tidak ada baju celana sepatu.");});
for(String b:new ArrayList<>(lemari))btn("Pakai "+b,v->{tWkt(5);
String x=b.toLowerCase();
if(x.contains("sepatu")||x.contains("sandal"))sepatu=model(b);
else if(x.contains("celana")||x.contains("rok")||x.contains("sarung"))celana=model(b);
else baju=model(b);simpan();menuLemari();
say("Sekarang pakai "+baju+", "+celana+", dan "+sepatu+".");});
btn("Tutup Lemari",v->kamar());}
void dapur(){kosong();
say("Di dapur. Ada kompor tungku, wajan satu, spatula satu, rak bumbu dapur, "+
(kulkas2?"kulkas dua pintu":"kulkas satu pintu")+", tempat cuci piring.");
btn("Memasak",v->menuMasak());btn("Buat Minuman",v->buatMinum());
btn("Keluarkan Barang dari Tas ke Dapur",v->{
boolean ada=false;for(String b:new ArrayList<>(tas))if(adaDi(b,bumbu)){
ada=true;tas.remove(b);rak.add(b);}simpan();dapur();
say(ada?"Bumbu dikeluarkan, ditaruh di rak bumbu dapur.":
"Di tas tidak ada bumbu dapur.");});
btn("Lihat Rak Bumbu Dapur",v->say(rak.isEmpty()?"Rak bumbu dapur kosong.":
"Di rak bumbu ada: "+String.join(", ",rak)+"."));
btn("Buka Kulkas",v->menuKulkas());
btn("Cuci Piring",v->{tWkt(10);say("Cuci piring. Bersih. "+jamTxt()+".");});
if(menikah)btn("Bantu "+nI+" Masak",v->{tWkt(30);
meja.add("Bekal Masakan "+nI);simpan();
say("Masakan istri ditaruh di meja ruang makan.");});
btn("Keluar Dapur",v->rumah());}
void menuKulkas(){kosong();
say("Di dalam kulkas "+(kulkas2?"dua pintu. Atas es krim dan frozen food, bawah sayur dan minuman. "
:"satu pintu. Rak atas frozen food, rak bawah sayur, pintu minuman. ")+
(kulkas.isEmpty()?"Kulkas kosong.":"Isinya: "+String.join(", ",kulkas)+"."));
btn("Masukkan Barang dari Tas ke Kulkas",v->{
boolean ada=false;for(String b:new ArrayList<>(tas))
if(adaDi(b,frozen)||adaDi(b,sayur)||adaDi(b,minumB)){
ada=true;tas.remove(b);kulkas.add(b);}simpan();menuKulkas();
say(ada?"Barang dimasukkan ke kulkas.":"Di tas tidak ada barang buat kulkas.");});
for(String b:new ArrayList<>(kulkas))btn("Ambil "+b+" dari Kulkas",v->{
kulkas.remove(b);tas.add(b);simpan();menuKulkas();
say(b+" diambil dari kulkas, masuk tas.");});
btn("Tutup Kulkas",v->dapur());}
String[] bahan(String m){
if(m.equals("Ayam Goreng"))return new String[]{"Ayam","Bawang Putih","Ketumbar","Kunyit","Garam","Minyak Goreng"};
if(m.equals("Ikan Goreng"))return new String[]{"Ikan","Bawang Putih","Kunyit","Garam","Minyak Goreng"};
if(m.equals("Nasi Goreng"))return new String[]{"Beras 5 Kilo","Bawang Merah","Cabai","Kecap","Garam","Minyak Goreng"};
if(m.equals("Sayur Bening"))return new String[]{"Bayam","Bawang Merah","Garam"};
return new String[]{"Tepung","Bawang Merah","Cabai","Kecap","Minyak Goreng"};}
void menuMasak(){kosong();say("Mau masak apa? Step by step sampai selesai ke ruang makan.");
for(String m:new String[]{"Ayam Goreng","Ikan Goreng","Nasi Goreng","Sayur Bening","Mie Goreng"})
btn("Masak "+m,v->masak(m));
btn("Kembali",v->dapur());}
void masak(String m){for(String b:bahan(m))
if(!kulkas.contains(b)&&!rak.contains(b)){
say("Tidak bisa masak "+m+". "+b+" tidak ada di kulkas dan rak bumbu. Beli di "+nSw+".");return;}
for(String b:bahan(m)){kulkas.remove(b);rak.remove(b);}
String[] tahap={"Siapkan bahan dari kulkas dan rak bumbu","Cuci bahan bersih",
"Olah bumbu diulek di cobek","Panaskan minyak, kompor dinyalakan",
"Masak di wajan, dibalik pelan","Angkat dan tiriskan",
"Selesai, ditaruh di piring dibawa ke ruang makan"};
tahapMasak(m,tahap,0);}
void tahapMasak(String m,String[] tahap,int i){kosong();
say("Masak "+m+". Tahap "+(i+1)+" dari "+tahap.length+". "+tahap[i]+".");
btn(i==tahap.length-1?"Selesai, Taruh di Ruang Makan":"Lanjut Tahap Berikutnya",
v->{tWkt(5);if(i==tahap.length-1){meja.add(m);simpan();ruangMakan();}
else tahapMasak(m,tahap,i+1);});
btn("Berhenti Masak",v->dapur());}
void buatMinum(){kosong();say("Mau buat minuman apa?");
String[][] d={{"Teh Hangat","Teh Celup"},{"Kopi Hangat","Kopi Bubuk"}};
for(String[] x:d)btn("Buat "+x[0],v->{
if(!rak.remove(x[1])){say(x[1]+" tidak ada di rak bumbu.");return;}
tWkt(10);meja.add(x[0]);simpan();ruangMakan();
say(x[0]+" dibuat, ditaruh di meja ruang makan.");});
btn("Kembali",v->dapur());}
void ruangMakan(){kosong();
say("Di ruang makan, antara dapur dan ruang televisi. Meja makan dan kursi. "+
(meja.isEmpty()?"Meja kosong. Masak dulu di dapur.":
"Di meja ada "+String.join(", ",meja)+". Bisa dimakan diminum atau masuk tas."));
for(String b:new ArrayList<>(meja)){
btn("Makan Minum "+b+" di Ruang Makan",v->{meja.remove(b);tWkt(15);
lapar=Math.min(100,lapar+40);stam=Math.min(100,stam+10);simpan();ruangMakan();
say(b+" dimakan diminum. Kenyang. Lapar "+lapar+", stamina "+stam+".");});
btn("Masukkan "+b+" ke Tas Ransel",v->{meja.remove(b);tas.add(b);
simpan();ruangMakan();say(b+" masuk tas ransel jadi bekal.");});}
btn("Keluar Ruang Makan",v->rumah());}
void mandi(){kosong();
say("Di kamar mandi. Ada bak mandi, gayung, sabun, sampo, sikat gigi, pasta gigi, kloset.");
btn("Mandi",v->{tWkt(15);stam=Math.min(100,stam+5);
say("Mandi. Segar wangi. "+jamTxt()+".");});
btn("Gosok Gigi",v->{tWkt(5);say("Gosok gigi. Bersih.");});
btn("Buang Air Besar",v->{tWkt(10);say("Buang air besar di kloset. Lega, disiram.");});
btn("Keluar Kamar Mandi",v->rumah());}
void tv(){kosong();
say("Di ruang televisi. Ada "+(tvBesar?"televisi besar":"televisi kecil")+", tikar, kipas angin.");
btn("Nyalakan Televisi",v->{tWkt(30);
say("Televisi menyala. Berita Surabaya. "+tglTxt()+".");});
btn("Dengar Informasi Cuaca",v->say("Cuaca "+(hujan?"hujan":"panas")+" di Surabaya. "+jamTxt()+"."));
btn("Duduk Santai",v->{tWkt(30);stam=Math.min(100,stam+10);
say("Duduk santai. Stamina "+stam+".");});
if(menikah)btn("Nonton Bareng Istri",v->{tWkt(30);say("Nonton bareng "+nI+".");});
btn("Keluar Ruang Televisi",v->rumah());}
void luarRumah(){kosong();
latar(hujan?R.raw.hujan:R.raw.suarajalanraya,hujan?"hujan":"jalan");
say("Sudah keluar rumah. Di depan ada garasi. Cuaca "+(hujan?"hujan":"panas")+". "+jamTxt()+".");
btn("Masuk Garasi, Ambil Motor",v->garasi());
if(menikah)btn("Ajak Istri "+nI+" Keluar",v->ajakIstri());
btn("Masuk Rumah Lagi",v->{efek(R.raw.buka_pintu);rumah();});}
void ajakIstri(){kosong();istriIkut=true;
say("Mau ajak "+nI+" ke mana? Makan minum di warung, belanja di "+nSw+
", belanja di "+nToko+", atau jalan jalan.");
btn("Ajak Istri Makan Minum di Warung",v->warung());
btn("Ajak Istri Belanja di "+nSw,v->swalayan());
btn("Ajak Istri Belanja di "+nToko,v->serbaguna());
btn("Ajak Istri Jalan Jalan",v->{tWkt(60);stam=Math.max(0,stam-5);
say("Jalan jalan bareng "+nI+". Istri senang. "+jamTxt()+".");});
btn("Pulang ke Rumah Bareng Istri",v->{istriIkut=false;rumah();});}
void garasi(){kosong();
say("Di garasi ada: "+String.join(", ",punyaKend)+". Ambil yang mana?");
btn("Ambil Motor Bebek Gigi 4",v->pakaiKend("Motor Bebek",false,true,4,80));
for(String[] m:motorL)if(punyaKend.contains(m[0]))
btn("Ambil "+m[0],v->pakaiKend(m[0],false,!m[1].equals("Matik"),
Integer.parseInt(m[2]),Integer.parseInt(m[3])));
for(String[] m:mobilL)if(punyaKend.contains(m[0]))
btn("Ambil "+m[0],v->pakaiKend(m[0],true,true,6,Integer.parseInt(m[3])));
btn("Keluar Garasi",v->luarRumah());}
void pakaiKend(String n,boolean mb,boolean mn,int g,int mx){
kend=n;mobil=mb;manual=mn;gigiMaks=g;maksSpeed=mx;simpan();berangkat();
say("Ambil "+n+". Sudah naik "+(mb?"mobil":"motor")+". "+
(mn?"Giginya "+g+". ":"Matik. ")+"Mau menuju ke mana?");}
void berangkat(){kosong();
latar(hujan?R.raw.hujan:R.raw.suarajalanraya,hujan?"hujan":"jalan");
say("Sudah naik "+kend+". Tujuan pangkalan, "+nSw+", "+nToko+", "+nSp+
", warung, showroom, bengkel. "+jamTxt()+". Uang "+rp(uang)+".");
btn("Menuju Pangkalan Ojek",v->pangkalan());
btn("Menuju "+nSw,v->swalayan());btn("Menuju "+nToko,v->serbaguna());
btn("Menuju "+nSp,v->spbu());btn("Menuju Warung Makan",v->warung());
btn("Menuju Showroom",v->showroom());btn("Menuju Bengkel",v->bengkel());
btn("Tas Ransel",v->menuTas(this::berangkat));
btn("Turun Motor, Pulang ke Rumah",v->rumah());
btn("Keluar Game",v->keluarGame());}
void bengkel(){kosong();
say("Di bengkel. Kondisi "+kondisi+" persen. Uang "+rp(uang)+".");
btn("Tambal Ban Rp20.000",v->servis(20000,20,"Tambal ban selesai."));
btn("Ganti Ban Rp150.000",v->servis(150000,40,"Ganti ban selesai."));
btn("Servis Kendaraan Rp100.000",v->servis(100000,100,"Servis selesai."));
btn("Ganti Oli Rp50.000",v->servis(50000,25,"Ganti oli selesai."));
btn("Keluar Bengkel",v->berangkat());}
void servis(int h,int t,String k){if(uang<h){say("Uang tidak cukup.");return;}
uang-=h;kondisi=Math.min(100,kondisi+t);tWkt(30);simpan();bengkel();
say(k+" Kondisi "+kondisi+" persen.");}
void pangkalan(){kosong();lokasi="Terminal Joyoboyo";
say("Di pangkalan Terminal Joyoboyo. Ambil order dalam kota atau luar kota? "+
jamTxt()+". Stamina "+stam+", lapar "+lapar+".");
btn("Ambil Order Dalam Kota",v->order(false));
btn("Ambil Order Luar Kota",v->order(true));
btn("Ke "+nSp,v->spbu());btn("Ke Bengkel",v->bengkel());
btn("Kembali",v->berangkat());}
String ruteTxt(String t,boolean luarKota){persimpangan="";arahBenar="";sudahSimpang=false;
String x=t.toLowerCase();
if(luarKota){
if(x.contains("pacitan")){persimpangan="Kediri";arahBenar="lurus";
return "Jalan Ahmad Yani, Bundaran Waru, Krian, Mojokerto, Jombang, Kediri, Tulungagung, Trenggalek, Pacitan";}
if(x.contains("tulungagung")||x.contains("trenggalek")||x.contains("ponorogo")){
persimpangan="Kediri";arahBenar="lurus";
return "Jalan Ahmad Yani, Bundaran Waru, Krian, Mojokerto, Jombang, Kediri, Tulungagung, "+t;}
if(x.contains("ngawi")||x.contains("madiun")||x.contains("magetan")||x.contains("nganjuk")){
persimpangan="Kediri";arahBenar="kanan";
return "Jalan Ahmad Yani, Bundaran Waru, Krian, Mojokerto, Jombang, Kediri, Nganjuk, Madiun, "+t;}
if(x.contains("blitar")){persimpangan="Kediri";arahBenar="kiri";
return "Jalan Ahmad Yani, Bundaran Waru, Krian, Mojokerto, Jombang, Kediri, Blitar, "+t;}
if(x.contains("malang")||x.contains("batu")){persimpangan="Porong";arahBenar="lurus";
return "Jalan Ahmad Yani, Bundaran Waru, Kota Sidoarjo, Porong, Pandaan, Raya Singosari, "+t;}
if(x.contains("pasuruan")||x.contains("probolinggo")||x.contains("lumajang")||
x.contains("jember")||x.contains("banyuwangi")){persimpangan="Porong";arahBenar="kiri";
return "Jalan Ahmad Yani, Bundaran Waru, Kota Sidoarjo, Porong, Pasuruan, Probolinggo, Situbondo, Bondowoso, "+t;}
if(x.contains("bangkalan"))return "Jalan Darmo, Jalan Basuki Rahmat, Jalan Tunjungan, Jalan Bubutan, Jalan Rajawali, Jembatan Suramadu, "+t;
if(x.contains("gresik")||x.contains("bojonegoro"))
return "Jalan Diponegoro, Jalan Simo, Jalan Margomulyo, Jalan Raya Gresik, Lamongan, Tuban, "+t;
return "Jalan Ahmad Yani, Bundaran Waru, "+t;}
return "Jalan Joyoboyo, Jalan Darmo, Jalan Basuki Rahmat, "+t;}
void order(boolean luarKota){
if(lapar<=0){say("Lapar habis. Makan dulu.");return;}
if(stam<=0){say("Stamina habis. Istirahat dulu.");return;}
calon=!luarKota&&!menikah&&orderSejak>=3;
String[] nama={"Budi","Sari","Agus","Rina","Dewi","Joko","Ani","Rudi","Maya","Eko"};
String[] jenisL={"Anak Sekolah","Mahasiswa","Orang Kantoran Buru-Buru",
"Ibu-Ibu Bawa Belanjaan","Orang Tua","Turis","Penumpang Biasa"};
pen=calon?wanita:nama[acak.nextInt(nama.length)];
jenis=calon?"Penumpang Wanita Spesial":luarKota?"Penumpang Biasa":jenisL[acak.nextInt(jenisL.length)];
if(luarKota){String[] t=luar[acak.nextInt(luar.length)];
tuj=t[0];jarak=Integer.parseInt(t[1]);}
else{tuj=lokasiKota[acak.nextInt(lokasiKota.length)];
jarak=2+Math.abs(tuj.hashCode())%13;}
tarif=jarak*(mobil?5000:3000);
if(jenis.equals("Anak Sekolah"))tarif=tarif*70/100;
if(jenis.equals("Orang Kantoran Buru-Buru"))tarif=tarif*150/100;
if(jenis.equals("Turis"))tarif=tarif*140/100;
if(luarKota)tarif+=20000;if(hujan)tarif=tarif*120/100;
String rute=ruteTxt(tuj,luarKota);kosong();efek(R.raw.bukamenu);
say("Orderan "+(luarKota?"luar kota":"dalam kota")+" masuk. "+jenis+" "+pen+
" ke "+tuj+". Rute lewat "+rute+". Jarak "+jarak+" kilometer. Tarif "+rp(tarif)+"."+
(tuj.contains("Pacitan")?" Waspada, dari Trenggalek ke Pacitan jalannya naik turun dan berbelok belok.":"")+
" Terima atau tolak?");
btn("Terima Orderan",v->{efek(R.raw.konfirmasi);
if(bensin<20){say("Bensin tinggal "+bensin+" persen. Isi di "+nSp+".");return;}
if(kondisi<15){say("Kondisi kendaraan bahaya. Servis di bengkel.");return;}
mesinNyala=false;tantang="";tempuhMeter=0;jarakMeter=jarak*1000;
kecepatan=0;gigi=0;gigiLama=0;jedaKejadian=0;sejakStarter=0;menunggu=false;
gasTerkunci=false;lampuMerah=false;palangKereta=false;jas=false;lampuNyala=false;jalan();});
btn("Tolak, Cari Lagi",v->order(luarKota));
btn("Kembali",v->pangkalan());}
void jalan(){kosong();
latar(hujan?R.raw.hujan:R.raw.suarajalanraya,hujan?"hujan":"jalan");
say(jenis+" "+pen+" telah naik. Menuju "+tuj+". Sisa "+meterTxt(jarakMeter)+
". Cuaca "+(hujan?"hujan, pakai jas hujan":"panas")+
(jam>=19?". Malam, nyalakan lampu.":"."));
btn("Starter",v->{if(mesinNyala)return;
mesinNyala=true;kecepatan=0;gigi=0;gigiLama=0;sejakStarter=0;
efek(R.raw.suaramenyalakanmotor);
mesinS(mobil?R.raw.suaramesinmobil:R.raw.suaramesinmotor);});
btn("Gas",v->gas());
btnKunci=btn("Kunci Gas",v->kunciGas());
btn("Belok Kiri",v->belok("kiri"));
btn("Belok Kanan",v->belok("kanan"));
btn("Luruskan Kemudi",v->belok("lurus"));
btnJas=btn("Pakai Jas Hujan",v->{
if(!jas&&!hujan){say("Tidak hujan, jas hujan belum perlu dipakai.");return;}
jas=!jas;btnJas.setText(jas?"Lepas Jas Hujan":"Pakai Jas Hujan");
say(jas?"Jas hujan dipakai. Aman dari hujan.":"Jas hujan dilepas.");});
btn("Dengar Jarak Tempuh",v->say("Sudah menempuh perjalanan "+meterTxt(tempuhMeter)+
". Sisa "+meterTxt(jarakMeter)+" lagi ke "+tuj+
". Kecepatan "+kecepatan+" kilometer per jam"+(manual?", gigi "+gigi:"")+
". Cuaca "+(hujan?"hujan":"panas")+". Bensin "+bensin+" persen."));
btn("Dengar Lampu Merah dan Rel Kereta",v->say(
lampuMerah?"Di depan lampu merah, injak Rem atau Rem Pakem buat berhenti.":
palangKereta?"Di depan rel kereta api, palang turun, injak Rem atau Rem Pakem buat berhenti.":
"Tidak ada lampu merah dan tidak ada rel kereta api di depan. Jalan lancar."));
btnLampu=btn("Nyalakan Lampu",v->{lampuNyala=!lampuNyala;
btnLampu.setText(lampuNyala?"Matikan Lampu":"Nyalakan Lampu");
say(lampuNyala?"Lampu menyala. Jalan terang.":"Lampu dimatikan.");});
btn("Ngobrol Sama Penumpang",v->ngobrol());
btn("Klakson",v->efek(R.raw.suaraklakson));
btn("Rem",v->rem());
btn("Rem Pakem",v->remPakem());}
void mulaiMenunggu(){if((lampuMerah||palangKereta)&&!menunggu){menunggu=true;
say(lampuMerah?"Berhenti di lampu merah. Netral. Mesin tetap menyala langsam. Tunggu lampu hijau.":
"Berhenti di palang kereta api. Netral. Mesin tetap menyala langsam. Tunggu kereta lewat.");
H.postDelayed(()->{menunggu=false;
if(lampuMerah){lampuMerah=false;say("Lampu hijau. Gas lagi.");}
else if(palangKereta){palangKereta=false;
say("Kereta sudah lewat, palang naik. Gas lagi.");}},8000);}
else say("Netral. Berhenti total. Mesin tetap menyala langsam.");}
void turunSatu(){if(gigi>0)gigi--;gigiLama=gigi;
kecepatan=Math.max(0,kecepatan-15);sejakStarter=gigi==0?0:
gigi==1?250:gigi==2?750:gigi==3?1500:2500;aturSuaraMesin();
say(gigi==0?"Netral.":manual?"Gigi "+gigi+".":"Kecepatan "+kecepatan+".");}
void jadwalTurun(int jeda){stopTurun();
turunRunnable=()->{if(gasTerkunci||!mesinNyala||menunggu)return;
if(gigi<=0&&kecepatan<=0){if(sedangRem)mulaiMenunggu();sedangRem=false;return;}
turunSatu();
if(gigi>0||kecepatan>0)H.postDelayed(turunRunnable,jeda);
else{if(sedangRem)mulaiMenunggu();sedangRem=false;}};
H.postDelayed(turunRunnable,jeda);}
void rem(){gasTerkunci=false;if(btnKunci!=null)btnKunci.setText("Kunci Gas");
sedangRem=true;
if(gigi<=0&&kecepatan<=0){mulaiMenunggu();sedangRem=false;return;}
say("Rem. Gigi menurun.");
jadwalTurun(1000);}
void remPakem(){stopTurun();gasTerkunci=false;
if(btnKunci!=null)btnKunci.setText("Kunci Gas");
kecepatan=0;gigi=0;gigiLama=0;sejakStarter=0;aturSuaraMesin();
mulaiMenunggu();}
void kunciGas(){if(!mesinNyala){say("Starter dulu baru kunci gas.");return;}
gasTerkunci=!gasTerkunci;if(gasTerkunci)stopTurun();
btnKunci.setText(gasTerkunci?"Lepas Kunci Gas":"Kunci Gas");
say(gasTerkunci?"Gas dikunci, kendaraan melaju sendiri. "+
"Tekan Lepas Kunci Gas, Rem, atau Rem Pakem buat berhenti.":
"Gas dilepas. Gigi akan menurun sampai Netral.");
if(gasTerkunci)H.postDelayed(this::gasTerkunciJalan,2000);
else jadwalTurun(2000);}
void gasTerkunciJalan(){if(!gasTerkunci||!mesinNyala)return;
gas();if(gasTerkunci&&jarakMeter>0&&mesinNyala)
H.postDelayed(this::gasTerkunciJalan,2000);}
void belok(String a){
if(!tantang.isEmpty()){if(a.equals(tantang)){
say("Belok "+a+". Benar, lanjut Gas.");tantang="";}
else say("Salah belok. Harusnya belok "+tantang+".");return;}
if(!persimpangan.isEmpty()&&!sudahSimpang){
if(a.equals(arahBenar)){sudahSimpang=true;
say("Belok "+a+" di "+persimpangan+". Benar, lanjut ke "+tuj+".");}
else say("Salah belok di "+persimpangan+". Harusnya "+arahBenar+". Putar balik.");
return;}
say("Belok "+a+".");}
void ngobrol(){if(calon&&!menikah){cinta=Math.min(100,cinta+5);
String[] ob={"Dia tersenyum, enak ya diantar sama Mas.","Dia cerita pekerjaannya.",
"Dia tertawa dengar cerita Mas.","Dia bilang kalau order lagi maunya sama Mas.",
"Dia tanya Mas tinggal di mana.","Dia bilang Mas orangnya sabar ya."};
say(ob[acak.nextInt(ob.length)]+" Hatinya "+
(cinta>=100?"merah":cinta>=30?"pink":"putih")+", rasa cinta "+cinta+".");}
else if(jenis.equals("Turis"))say("Turis tanya wisata Surabaya.");
else if(jenis.equals("Orang Kantoran Buru-Buru"))say("Cepat ya Mas, ada rapat.");
else if(jenis.equals("Orang Tua"))say("Pelan-pelan saja Nak.");
else say(pen+" bilang terima kasih Mas "+nK+".");}
int gigiDariJarak(){if(!manual)return 0;
if(sejakStarter<500)return 1;
if(sejakStarter<1250)return 2;
if(sejakStarter<2250)return 3;
if(sejakStarter<3500)return Math.min(gigiMaks,4);
if(sejakStarter<5000)return Math.min(gigiMaks,5);
return gigiMaks;}
void gas(){if(!mesinNyala){say("Mesin belum menyala, Starter dulu.");return;}
if(menunggu){say(lampuMerah?"Masih lampu merah, tunggu lampu hijau.":
"Palang kereta masih turun, tunggu kereta lewat.");return;}
if(lampuMerah){gasTerkunci=false;btnKunci.setText("Kunci Gas");
tilang("menerobos lampu merah");return;}
if(palangKereta){gasTerkunci=false;btnKunci.setText("Kunci Gas");
tilang("menerobos palang pintu kereta api");return;}
if(!tantang.isEmpty()){gasTerkunci=false;btnKunci.setText("Kunci Gas");
say("Belok "+tantang+" dulu baru Gas.");return;}
stopTurun();tWkt(1);jarakMeter-=250;tempuhMeter+=250;sejakStarter+=250;
if(jedaKejadian>0)jedaKejadian--;
kecepatan=Math.min(maksSpeed,kecepatan+10);
gigi=gigiDariJarak();aturSuaraMesin();
if(tempuhMeter%1000==0){bensin=Math.max(0,bensin-1);
kondisi=Math.max(0,kondisi-1);stam=Math.max(0,stam-1);}
if(jarakMeter<=0){sampai();return;}
if(tuj.contains("Pacitan")&&jarakMeter<=85000&&acak.nextInt(100)<20){
tantang=acak.nextBoolean()?"kiri":"kanan";gasTerkunci=false;
btnKunci.setText("Kunci Gas");
say("Waspada, dari Trenggalek ke Pacitan "+
(acak.nextBoolean()?"jalan naik, tanjakan curam":"jalan turun, turunan curam")+
" dan berbelok belok. Tikungan tajam ke "+tantang+
". Belok "+tantang+" dulu baru Gas. Sisa "+meterTxt(jarakMeter)+".");
return;}
int k=jedaKejadian>0?99:acak.nextInt(60);
if(k<=3)jedaKejadian=60;
if(k==0){String[] r={"mobil mogok","pohon tumbang","gerobak bakso","truk parkir",
"jalan berlubang besar","kucing menyeberang","becak berhenti","tumpukan pasir"};
say("Hati hati, rintangan di depan ada "+r[acak.nextInt(r.length)]+
". Pelan pelan. Sudah menempuh "+meterTxt(tempuhMeter)+
", sisa "+meterTxt(jarakMeter)+".");
if(!gasTerkunci)jadwalTurun(2000);return;}
if(k==1){lampuMerah=true;gasTerkunci=false;btnKunci.setText("Kunci Gas");
say("Di depan ada lampu merah, 200 meter lagi. Injak Rem atau Rem Pakem buat berhenti.");
jadwalTurun(2000);return;}
if(k==2){palangKereta=true;gasTerkunci=false;btnKunci.setText("Kunci Gas");
say("Di depan ada palang pintu kereta api, 200 meter lagi. Injak Rem atau Rem Pakem buat berhenti.");
jadwalTurun(2000);return;}
if(k==3){String alasan;
if(kecepatan>60)alasan="kecepatan terlalu kencang, "+kecepatan+" kilometer per jam";
else if(hujan&&!jas)alasan="hujan tidak pakai jas hujan";
else if(jam>=19&&!lampuNyala)alasan="malam tidak nyalakan lampu";
else alasan="surat kendaraan diperiksa";
tilang(alasan);return;}
if(manual&&gigi!=gigiLama){gigiLama=gigi;say("Gigi "+gigi+".");}
else if(tempuhMeter%1000==0)say("Sudah menempuh "+meterTxt(tempuhMeter)+
", sisa "+meterTxt(jarakMeter)+". Cuaca "+(hujan?"hujan":"panas")+".");
if(!gasTerkunci)jadwalTurun(2000);}
void tilang(String alasan){stopTurun();gasTerkunci=false;
kecepatan=0;gigi=0;gigiLama=0;sejakStarter=0;aturSuaraMesin();
say("Diberhentikan polisi. Alasannya "+alasan+". Proses tilang, tunggu 1 menit.");
H.postDelayed(()->{uang-=50000;lampuMerah=false;palangKereta=false;simpan();
say("Tilang selesai. Denda Rp50.000. Uang sekarang "+rp(uang)+
". Mesin masih menyala, Gas lagi.");},60000);}
void sampai(){kosong();stopTurun();gasTerkunci=false;kecepatan=0;gigi=0;gigiLama=0;
stopMesin();mesinNyala=false;lokasi=tuj;
uang+=tarif;efek(R.raw.suara_pembayaran);
if(calon)orderSejak=0;else orderSejak++;simpan();
say("Sampai di "+tuj+". Sudah menempuh "+meterTxt(tempuhMeter)+". "+
pen+" turun bayar "+rp(tarif)+". Uang sekarang "+rp(uang)+". "+jamTxt()+".");
if(calon&&!menikah&&cinta>=100)btn("Lamar "+wanita,v->lamar());
btn("Ambil Order Lagi",v->pangkalan());
btn("Ke "+nSp,v->spbu());btn("Ke Warung Makan",v->warung());
btn("Pulang ke Rumah",v->rumah());}
void lamar(){kosong();efek(R.raw.suaramenikah);
menikah=true;nI=wanita;simpan();
say("Mas "+nK+" melamar "+nI+". Lamarannya diterima. Keduanya menikah. "+
"Sekarang "+nI+" tinggal di rumah Jalan Bumi Arjo.");
btn("Pulang ke Rumah Bareng Istri",v->rumah());}
void menuBarang(String judul,String[][] barang,Runnable kembali){kosong();
say(judul+". Uang "+rp(uang)+". Pilih per item.");
for(String[] b:barang){int h=Integer.parseInt(b[1]);
btn(b[0]+" "+rp(h),v->{if(uang<h){say("Uang tidak cukup buat "+b[0]+".");return;}
uang-=h;tWkt(5);tas.add(b[0]);efek(R.raw.pengambilanitem);simpan();
menuBarang(judul,barang,kembali);
say("Beli "+b[0]+(b.length>2?", "+b[2]:"")+", bayar "+rp(h)+". Masuk tas.");});}
btn("Kembali",v->kembali.run());}
void swalayan(){kosong();efek(R.raw.belpintutoko);
latar(R.raw.suaradalamsualayan,"toko");
say("Masuk "+nSw+(istriIkut?" bareng "+nI:"")+". Ada lantai 1 dan lantai 2. Uang "+rp(uang)+".");
btn("Lantai 1",v->lantai1());btn("Lantai 2 Baju Celana Sepatu",v->lantai2());
btn("Tas Ransel",v->menuTas(this::swalayan));
btn("Keluar "+nSw,v->{efek(R.raw.click_01);
if(istriIkut)ajakIstri();else berangkat();});}
void lantai1(){kosong();say("Lantai 1: bumbu, sayur, frozen food, peralatan mandi, minuman es krim.");
btn("Bumbu Dapur",v->menuBarang("Bumbu Dapur",bumbu,this::lantai1));
btn("Sayur Mayur",v->menuBarang("Sayur Mayur",sayur,this::lantai1));
btn("Frozen Food Ikan Ayam Daging",v->menuBarang("Frozen Food",frozen,this::lantai1));
btn("Peralatan Mandi",v->menuBarang("Peralatan Mandi",mandiB,this::lantai1));
btn("Minuman dan Es Krim",v->menuBarang("Minuman dan Es Krim",minumB,this::lantai1));
btn("Kembali",v->swalayan());}
void lantai2(){kosong();say("Lantai 2: baju celana sepatu cowok dan wanita, macam-macam warna.");
btn("Baju Celana Sepatu Cowok",v->menuBarang("Pakaian Cowok",pria,this::lantai2));
btn("Baju Celana Sepatu Wanita",v->menuBarang("Pakaian Wanita",wanitaB,this::lantai2));
btn("Kembali",v->swalayan());}
void serbaguna(){kosong();efek(R.raw.belpintutoko);
latar(R.raw.suaradalamsualayan,"toko");
say("Masuk "+nToko+(istriIkut?" bareng "+nI:"")+". Uang "+rp(uang)+".");
btn("Beli Spring Bed Rp1.500.000",v->beliRumah(1500000,"spring bed"));
btn("Beli Kulkas 2 Pintu Rp2.500.000",v->beliRumah(2500000,"kulkas dua pintu"));
btn("Beli Televisi Besar Rp2.000.000",v->beliRumah(2000000,"televisi besar"));
btn("Beli AC Rp3.000.000",v->beliRumah(3000000,"AC"));
btn("Beli Jas Hujan Rp50.000",v->{if(uang<50000){say("Uang tidak cukup.");return;}
uang-=50000;tas.add("Jas Hujan");efek(R.raw.pengambilanitem);simpan();
say("Beli jas hujan, masuk tas.");});
btn("Keluar "+nToko,v->{efek(R.raw.click_01);
if(istriIkut)ajakIstri();else berangkat();});}
void beliRumah(int h,String b){if(uang<h){say("Uang belum cukup.");return;}
uang-=h;tWkt(15);if(b.equals("spring bed"))springBed=true;
if(b.equals("kulkas dua pintu"))kulkas2=true;
if(b.equals("televisi besar"))tvBesar=true;if(b.equals("AC"))ac=true;
efek(R.raw.pengambilanitem);simpan();serbaguna();
say(b+" dibeli, diantar ke rumah.");}
void spbu(){kosong();
latar(hujan?R.raw.hujan:R.raw.suarajalanraya,hujan?"hujan":"jalan");
say("Di "+nSp+". Bensin "+bensin+" persen. Per liter Rp10.000. Uang "+rp(uang)+".");
for(int l=1;l<=5;l++){final int liter=l;
btn("Beli "+l+" Liter "+rp(l*10000),v->isiBensin(liter));}
btn("Isi Penuh "+rp(mobil?200000:30000),v->isiBensin(99));
btn("Isi Angin Ban",v->say("Ban diisi angin."));
btn("Ke Toilet "+nSp,v->{tWkt(10);say("Ke toilet. Lega.");});
btn("Keluar "+nSp,v->{efek(R.raw.click_01);berangkat();});}
void isiBensin(int l){int h=l==99?(mobil?200000:30000):l*10000;
if(bensin>=100){say("Bensin sudah penuh.");return;}
if(uang<h){say("Uang tidak cukup.");return;}
uang-=h;bensin=l==99?100:Math.min(100,bensin+l*10);tWkt(5);
efek(R.raw.pengisianbahanbakarselesai);simpan();spbu();
say("Pengisian bahan bakar selesai. Bensin "+bensin+" persen.");}
void warung(){kosong();efek(R.raw.belpintutoko);
latar(R.raw.suaradalamsualayan,"toko");
say("Di warung makan"+(istriIkut?" bareng "+nI:"")+". Uang "+rp(uang)+
". Lapar "+lapar+". Mau pesan apa?");
for(String[] m:warungM){int h=Integer.parseInt(m[1]);
btn(m[0]+" "+rp(h),v->pilihWarung(m[0],h));}
btn("Keluar Warung",v->{efek(R.raw.click_01);
if(istriIkut)ajakIstri();else berangkat();});}
void pilihWarung(String m,int h){kosong();
say(m+" "+rp(h)+". Makan minum di warung atau bungkus?");
btn("Makan Minum di Warung",v->{if(uang<h){say("Uang tidak cukup.");return;}
uang-=h;tWkt(30);lapar=100;stam=Math.min(100,stam+10);
efek(R.raw.pengambilanitem);simpan();warung();
say(m+" dimakan diminum di warung"+(istriIkut?" bareng "+nI:"")+
". Kenyang. Lapar "+lapar+", stamina "+stam+".");});
btn("Bungkus, Masuk Tas Ransel",v->{if(uang<h){say("Uang tidak cukup.");return;}
uang-=h;tWkt(5);tas.add(m);efek(R.raw.pengambilanitem);simpan();warung();
say(m+" dibungkus masuk tas.");});
btn("Kembali",v->warung());}
void showroom(){kosong();say("Masuk showroom. Ada Motor dan Mobil. Uang "+rp(uang)+".");
btn("Motor",v->daftarKend("Motor",motorL,false));
btn("Mobil",v->daftarKend("Mobil",mobilL,true));
btn("Keluar Showroom",v->berangkat());}
void daftarKend(String judul,String[][] daftar,boolean mb){kosong();
say("Daftar "+judul+" terkini di Indonesia.");
for(String[] k:daftar)btn(k[0]+" "+rp(Integer.parseInt(k[4])),
v->detailKend(k,daftar,mb));
btn("Kembali",v->showroom());}
void detailKend(String[] k,String[][] daftar,boolean mb){
int h=Integer.parseInt(k[4]);boolean punya=punyaKend.contains(k[0]);kosong();
say(k[0]+", "+k[1]+(k[2].equals("0")?" matik":" gigi "+k[2])+
", maksimal "+k[3]+" kilometer per jam. Harga "+rp(h)+". Beli atau jual?");
btn("Beli "+k[0],v->{if(punya){say("Sudah punya.");return;}
if(uang<h){say("Uang belum cukup.");return;}
uang-=h;tWkt(30);punyaKend.add(k[0]);kondisi=100;
efek(R.raw.pengambilanitem);simpan();detailKend(k,daftar,mb);
say(k[0]+" dibeli, masuk garasi.");});
btn("Jual "+k[0],v->{if(!punya){say("Belum punya.");return;}
punyaKend.remove(k[0]);uang+=h*7/10;tWkt(15);
efek(R.raw.suara_pembayaran);simpan();detailKend(k,daftar,mb);
say(k[0]+" dijual dapat "+rp(h*7/10)+".");});
if(punya)btn("Pakai "+k[0],v->pakaiKend(k[0],mb,!k[1].equals("Matik"),
Integer.parseInt(k[2]),Integer.parseInt(k[3])));
btn("Kembali",v->daftarKend(mb?"Mobil":"Motor",daftar,mb));}
void atur(){kosong();efek(R.raw.bukamenu);
say("Pengaturan. Ganti nama, volume narator, kecepatan narator, "+
"volume backsound, volume efek. Volume backsound "+volLatar+
" persen, volume efek "+volEfek+" persen.");
EditText e1=kolom("Nama karakter",nK),e2=kolom("Nama istri",nI),
e3=kolom("Nama kucing",nKu),e4=kolom("Nama Swalayan",nSw),
e5=kolom("Nama Toko Serbaguna",nToko),e6=kolom("Nama SPBU",nSp);
btn("Simpan Semua Nama",v->{nK=e1.getText().toString();
nI=e2.getText().toString();nKu=e3.getText().toString();
nSw=e4.getText().toString();nToko=e5.getText().toString();
nSp=e6.getText().toString();efek(R.raw.konfirmasi);simpan();
say("Nama disimpan ke profile.");});
btn("Volume Backsound Kurang",v->{volLatar=Math.max(0,volLatar-10);
if(latar!=null)latar.setVolume(volLatar/100f,volLatar/100f);simpan();
say("Volume backsound "+volLatar+" persen.");});
btn("Volume Backsound Tambah",v->{volLatar=Math.min(100,volLatar+10);
if(latar!=null)latar.setVolume(volLatar/100f,volLatar/100f);simpan();
say("Volume backsound "+volLatar+" persen.");});
btn("Volume Efek Kurang",v->{volEfek=Math.max(0,volEfek-10);simpan();
efek(R.raw.klik);say("Volume efek "+volEfek+" persen.");});
btn("Volume Efek Tambah",v->{volEfek=Math.min(100,volEfek+10);simpan();
efek(R.raw.klik);say("Volume efek "+volEfek+" persen.");});
btn("Volume Narator 30 Persen",v->{vol=30;simpan();say("Volume narator 30 persen.");});
btn("Volume Narator 60 Persen",v->{vol=60;simpan();say("Volume narator 60 persen.");});
btn("Volume Narator 90 Persen",v->{vol=90;simpan();say("Volume narator 90 persen.");});
btn("Volume Narator 120 Persen",v->{vol=120;simpan();say("Volume narator 120 persen.");});
btn("Kecepatan Narator 25 Persen Paling Lambat",v->{kec=25;simpan();
say("Kecepatan narator 25 persen.");});
btn("Kecepatan Narator 50 Persen Sedang",v->{kec=50;simpan();
say("Kecepatan narator 50 persen.");});
btn("Kecepatan Narator 100 Persen Lumayan Cepat",v->{kec=100;simpan();
say("Kecepatan narator 100 persen.");});
btn("Kecepatan Narator 150 Persen Paling Cepat",v->{kec=150;simpan();
say("Kecepatan narator 150 persen.");});
btn("Tes Suara Narator",v->say("Halo Mas "+nK+", ini narator OS Ojek Surabaya."));
btn("Keluar Game",v->keluarGame());
btn("Kembali",v->rumah());}
EditText kolom(String label,String isi){TextView t=new TextView(this);
t.setText(label);t.setTextSize(18);L.addView(t);
EditText e=new EditText(this);e.setText(isi);e.setTextSize(18);
L.addView(e);return e;}
void keluarGame(){kosong();
say("Jika kamu keluar dari game, profile akan tersimpan otomatis. Keluar atau lanjutkan?");
btn("Keluar",v->{simpan();say("Profile tersimpan otomatis. Sampai jumpa.");
H.postDelayed(()->{stopSemuaSuara();finish();},1500);});
btn("Lanjutkan",v->rumah());}
public void onBackPressed(){keluarGame();}
protected void onPause(){super.onPause();simpan();gasTerkunci=false;stopTurun();
if(latar!=null&&latar.isPlaying())latar.pause();
stopMesin();if(S!=null)S.stop();}
protected void onResume(){super.onResume();
if(latar!=null&&!latar.isPlaying())latar.start();}
protected void onDestroy(){stopSemuaSuara();super.onDestroy();}
}