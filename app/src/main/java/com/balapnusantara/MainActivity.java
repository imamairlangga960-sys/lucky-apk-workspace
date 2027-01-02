package com.balapnusantara;

import android.app.Activity;import android.content.SharedPreferences;
import android.media.MediaPlayer;import android.media.PlaybackParams;
import android.os.*;import android.speech.tts.TextToSpeech;
import android.view.View;import android.widget.*;import java.util.*;
public class MainActivity extends Activity{
LinearLayout L;TextView T;TextToSpeech S;Handler H=new Handler();
Random acak=new Random();MediaPlayer latar,efek,mesin;String latarNow="";
Button btnKunci;Runnable turunRunnable;
String nama="Imam",mobil="Honda Brio",kota="",pulau="",jalan="",tujuan="";
String tempatDepan="",sisiDepan="",mode="bebas",jenisBalap="";
int uang=1000000,stam=100,lapar=100,jam=8,men=0,hari=0,tgl=1,bulan=0,tahun=2030;
int bensin=100,nitro=50,kondisi=100,maksSpeed=180,upgrade=0;
int vol=90,kec=100,volLatar=35,volEfek=100,backsound=0;
int kecepatan=0,gigi=0,gigiLama=0,jarakMeter=0,tempuhMeter=0,sejakStarter=0;
int bintang=0,bounty=0,blacklistKe=21,menangSyarat=0,tantanganSyarat=0;
int lawanMeter=0,posisi=2,jedaKejadian=0,kejarDetik=0;
boolean pertama=true,mesinNyala,gasTerkunci,menunggu,sedangRem,hujan,slowmo;
boolean adaTempat,roadblock,paku;
ArrayList<String> punyaMobil=new ArrayList<>(),blacklist=new ArrayList<>();
HashSet<String> sparepart=new HashSet<>();
String[] hariNama={"Senin","Selasa","Rabu","Kamis","Jumat","Sabtu","Minggu"};
String[] blnNama={"Januari","Februari","Maret","April","Mei","Juni","Juli","Agustus","September","Oktober","November","Desember"};
String[][] kotaL={
{"Surabaya","Jawa","Jalan Darmo","Jalan Tunjungan","Jalan Ahmad Yani","Jembatan Suramadu"},
{"Jakarta","Jawa","Jalan Sudirman","Jalan Thamrin","Monas","Jalan Gatot Subroto"},
{"Bandung","Jawa","Jalan Asia Afrika","Jalan Dago","Jalan Braga","Jalan Pasteur"},
{"Semarang","Jawa","Jalan Pemuda","Simpang Lima","Jalan Pandanaran","Kota Lama"},
{"Yogyakarta","Jawa","Jalan Malioboro","Jalan Solo","Tugu Jogja","Jalan Kaliurang"},
{"Malang","Jawa","Jalan Ijen","Alun Alun Malang","Jalan Soekarno Hatta","Jalan Raya Singosari"},
{"Medan","Sumatera","Jalan Sudirman Medan","Jalan Putri Hijau","Lapangan Merdeka","Jalan Gatot Subroto Medan"},
{"Palembang","Sumatera","Jembatan Ampera","Jalan Sudirman Palembang","Jalan Demang Lebar Daun","Benteng Kuto Besak"},
{"Padang","Sumatera","Jalan Khatib Sulaiman","Pantai Padang","Jalan Sudirman Padang","Jembatan Siti Nurbaya"},
{"Pekanbaru","Sumatera","Jalan Sudirman Pekanbaru","Jalan Riau","Jembatan Siak","Jalan Arifin Ahmad"},
{"Bandar Lampung","Sumatera","Jalan Raden Intan","Jalan Kartini","Tugu Adipura","Jalan Wolter Monginsidi"},
{"Banda Aceh","Sumatera","Jalan Teuku Umar","Masjid Raya Baiturrahman","Jalan Sultan Iskandar Muda","Pantai Ulee Lheue"},
{"Balikpapan","Kalimantan","Jalan Sudirman Balikpapan","Pantai Manggar","Jalan MT Haryono","Lapangan Merdeka Balikpapan"},
{"Samarinda","Kalimantan","Jalan Gajah Mada","Tepian Mahakam","Jalan Slamet Riyadi","Jembatan Mahakam"},
{"Banjarmasin","Kalimantan","Jalan Lambung Mangkurat","Siring Banjarmasin","Jalan Ahmad Yani Banjarmasin","Jembatan Barito"},
{"Pontianak","Kalimantan","Jalan Ahmad Yani Pontianak","Tugu Khatulistiwa","Jalan Tanjungpura","Sungai Kapuas"},
{"Palangka Raya","Kalimantan","Jalan Tjilik Riwut","Bundaran Besar","Jalan Yos Sudarso","Jembatan Kahayan"},
{"Makassar","Sulawesi","Pantai Losari","Jalan Penghibur","Jalan Urip Sumoharjo","Jalan Pettarani"},
{"Manado","Sulawesi","Jalan Boulevard Manado","Kawasan Megamas","Jalan Sam Ratulangi","Jembatan Soekarno"},
{"Palu","Sulawesi","Jalan Sudirman Palu","Teluk Palu","Jembatan Palu","Jalan Sam Ratulangi Palu"},
{"Kendari","Sulawesi","Jalan Abdullah Silondae","Teluk Kendari","Jembatan Teluk Kendari","Jalan Ahmad Yani Kendari"},
{"Gorontalo","Sulawesi","Jalan Nani Wartabone","Menara Keagungan","Jalan Agus Salim","Danau Limboto"},
{"Denpasar","Bali","Jalan Sudirman Denpasar","Renon","Jalan Bypass Ngurah Rai","Pantai Sanur"},
{"Kuta","Bali","Jalan Pantai Kuta","Jalan Legian","Jalan Sunset Road","Pantai Kuta"},
{"Mataram","Nusa Tenggara","Jalan Pejanggik","Jalan Udayana","Pantai Ampenan","Jalan Sriwijaya"},
{"Kupang","Nusa Tenggara","Jalan El Tari","Pantai Lasiana","Jalan Sudirman Kupang","Jalan Frans Seda"},
{"Ambon","Maluku","Jalan Pattimura","Teluk Ambon","Jembatan Merah Putih","Jalan Sultan Babullah"},
{"Jayapura","Papua","Jalan Raya Abepura","Jembatan Youtefa","Jalan Percetakan","Pantai Hamadi"},
{"Sorong","Papua","Jalan Basuki Rahmat Sorong","Pantai Tanjung Kasuari","Jalan Ahmad Yani Sorong","Pelabuhan Sorong"},
{"Manokwari","Papua","Jalan Yos Sudarso Manokwari","Pantai Pasir Putih","Jalan Trikora","Gunung Meja"}};
String[][] mobilL={
{"Daihatsu Ayla","160","2000000"},{"Toyota Agya","170","2500000"},
{"Honda Brio","180","3000000"},{"Honda Jazz","190","5000000"},
{"Toyota Yaris","195","6000000"},{"Mazda 2","200","7000000"},
{"Honda Civic","220","9000000"},{"Toyota Corolla","215","8500000"},
{"Mazda 3","225","10000000"},{"Mitsubishi Lancer","230","11000000"},
{"Subaru WRX","250","14000000"},{"Mitsubishi Lancer Evolution","270","16000000"},
{"Nissan Skyline","285","18000000"},{"Mazda RX-7","280","17000000"},
{"Toyota Supra","300","19000000"},{"Nissan GTR","320","20000000"}};
String[] tempatL={"Bengkel Modifikasi","SPBU","Showroom Mobil","Garasi Safe House",
"Warung Makan","Hotel","Pelabuhan","Bandara"};
String[][] mesinB={{"Mesin Tingkat 1","300000"},{"Mesin Tingkat 2","700000"},{"Mesin Tingkat 3","1000000"},
{"Turbo Tingkat 1","300000"},{"Turbo Tingkat 2","700000"},{"Turbo Tingkat 3","1000000"},
{"Nitro Tingkat 1","200000"},{"Nitro Tingkat 2","500000"},{"Nitro Tingkat 3","900000"},
{"Transmisi Tingkat 1","200000"},{"Transmisi Tingkat 2","500000"},{"Transmisi Tingkat 3","800000"},
{"ECU Tingkat 1","250000"},{"ECU Tingkat 2","600000"},{"ECU Tingkat 3","1000000"}};
String[][] kakiB={{"Ban Balap Tingkat 1","200000"},{"Ban Balap Tingkat 2","500000"},{"Ban Balap Tingkat 3","900000"},
{"Ban Drift","600000"},{"Ban Anti Paku","1000000"},
{"Velg Racing","400000"},{"Velg Chrome","700000"},{"Velg Emas","1000000"},
{"Rem Cakram","300000"},{"Rem Balap","800000"},
{"Suspensi Sport","500000"},{"Suspensi Balap","1000000"},
{"Setir Racing","300000"},{"Setir Balap","700000"}};
String[][] bodiB={{"Warna Merah","100000"},{"Warna Biru","100000"},{"Warna Hitam","100000"},
{"Warna Kuning","100000"},{"Warna Hijau","100000"},{"Warna Ungu","150000"},
{"Stiker Api","200000"},{"Stiker Petir","200000"},{"Stiker Garis Balap","150000"},
{"Spoiler Sport","400000"},{"Spoiler Balap","800000"},
{"Body Kit Sport","600000"},{"Body Kit Balap","1000000"},
{"Knalpot Racing","400000"},{"Knalpot Balap","900000"},
{"Lampu Neon Biru","200000"},{"Lampu Neon Merah","200000"},{"Lampu Neon Ungu","250000"},
{"Kaca Film Gelap","300000"},{"Plat Nomor Baru","100000"}};
String[][] servisB={{"Perbaiki Bodi Penyok","300000"},{"Ganti Ban Bocor","200000"},
{"Ganti Oli","100000"},{"Servis Mesin","300000"},{"Isi Nitro Penuh","100000"},
{"Aki Baru","400000"},{"Radiator Baru","600000"},{"Kampas Rem","200000"},
{"Busi Racing","150000"},{"Filter Udara Racing","200000"}};
protected void onCreate(Bundle b){super.onCreate(b);muat();
ScrollView g=new ScrollView(this);L=new LinearLayout(this);
L.setOrientation(1);L.setPadding(40,40,40,40);
T=new TextView(this);T.setTextSize(20);L.addView(T);g.addView(L);setContentView(g);
S=new TextToSpeech(this,s->{S.setLanguage(new Locale("id","ID"));
latar(raw("suarapembukaan_game"),"pembukaan");
if(pertama)aturan();else menuUtama();});}
int raw(String n){return getResources().getIdentifier(n,"raw",getPackageName());}
void latar(int id,String n){if(id==0||n.equals(latarNow))return;latarNow=n;
if(latar!=null){latar.stop();latar.release();}latar=MediaPlayer.create(this,id);
if(latar!=null){latar.setLooping(true);
latar.setVolume(volLatar/100f,volLatar/100f);latar.start();}}
void efek(int id){if(id==0)return;if(efek!=null)efek.release();
efek=MediaPlayer.create(this,id);
if(efek!=null){efek.setVolume(volEfek/100f,volEfek/100f);efek.start();}}
void mesinS(){stopMesin();int id=raw("suaramesinmobil");if(id==0)return;
mesin=MediaPlayer.create(this,id);
if(mesin!=null){mesin.setLooping(true);mesin.start();aturMesin();}}
void aturMesin(){if(mesin==null)return;try{
float nada=0.7f+(kecepatan/(float)Math.max(1,maksSpeed))*1.4f;
if(gigi>0)nada-=(gigi-1)*0.07f;if(slowmo)nada*=0.6f;
nada=Math.max(0.5f,Math.min(2.0f,nada));
PlaybackParams p=new PlaybackParams();p.setPitch(nada);p.setSpeed(nada);
mesin.setPlaybackParams(p);
float v=0.4f+(kecepatan/(float)Math.max(1,maksSpeed))*0.6f;
mesin.setVolume(v,v);}catch(Exception e){}}
void stopMesin(){if(mesin!=null){mesin.stop();mesin.release();mesin=null;}}
void stopTurun(){if(turunRunnable!=null)H.removeCallbacks(turunRunnable);sedangRem=false;}
void stopSemua(){H.removeCallbacksAndMessages(null);gasTerkunci=false;
if(latar!=null){latar.stop();latar.release();latar=null;latarNow="";}
if(efek!=null){efek.stop();efek.release();efek=null;}
stopMesin();if(S!=null){S.stop();S.shutdown();S=null;}}
void say(String t){T.setText(t);if(S!=null){S.setSpeechRate(kec/100f);
Bundle p=new Bundle();p.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME,
Math.min(1f,vol/100f));S.speak(t,0,p,"balap");}}
void kosong(){L.removeAllViews();L.addView(T);}
Button btn(String n,View.OnClickListener a){Button x=new Button(this);
x.setText(n);x.setTextSize(18);x.setOnClickListener(v->{
efek(n.contains("Kembali")||n.contains("Keluar")?raw("suarakembali"):raw("klik"));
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
hujan=acak.nextInt(3)==2;}
void simpan(){SharedPreferences.Editor e=getSharedPreferences("profile",0).edit();
e.putBoolean("ada",true);e.putBoolean("pertama",pertama);
e.putString("nama",nama);e.putString("mobil",mobil);e.putString("kota",kota);
e.putString("pulau",pulau);e.putString("jalan",jalan);
e.putInt("uang",uang);e.putInt("stam",stam);e.putInt("lapar",lapar);
e.putInt("jam",jam);e.putInt("men",men);e.putInt("hari",hari);e.putInt("tgl",tgl);
e.putInt("bulan",bulan);e.putInt("tahun",tahun);e.putInt("bensin",bensin);
e.putInt("nitro",nitro);e.putInt("kondisi",kondisi);e.putInt("maksSpeed",maksSpeed);
e.putInt("upgrade",upgrade);e.putInt("vol",vol);e.putInt("kec",kec);
e.putInt("volLatar",volLatar);e.putInt("volEfek",volEfek);
e.putInt("bintang",bintang);e.putInt("bounty",bounty);
e.putInt("blacklistKe",blacklistKe);e.putInt("menangSyarat",menangSyarat);
e.putInt("tantanganSyarat",tantanganSyarat);
e.putString("punyaMobil",String.join("\n",punyaMobil));
e.putString("blacklist",String.join("\n",blacklist));
e.putStringSet("sparepart",sparepart);e.apply();}
ArrayList<String> pecah(String s){return s==null||s.isEmpty()?
new ArrayList<>():new ArrayList<>(Arrays.asList(s.split("\n")));}
void muat(){SharedPreferences p=getSharedPreferences("profile",0);
if(!p.getBoolean("ada",false))return;
pertama=p.getBoolean("pertama",true);nama=p.getString("nama",nama);
mobil=p.getString("mobil",mobil);kota=p.getString("kota",kota);
pulau=p.getString("pulau",pulau);jalan=p.getString("jalan",jalan);
uang=p.getInt("uang",uang);stam=p.getInt("stam",100);lapar=p.getInt("lapar",100);
jam=p.getInt("jam",8);men=p.getInt("men",0);hari=p.getInt("hari",0);
tgl=p.getInt("tgl",1);bulan=p.getInt("bulan",0);tahun=p.getInt("tahun",2030);
bensin=p.getInt("bensin",100);nitro=p.getInt("nitro",50);
kondisi=p.getInt("kondisi",100);maksSpeed=p.getInt("maksSpeed",180);
upgrade=p.getInt("upgrade",0);vol=p.getInt("vol",90);kec=p.getInt("kec",100);
volLatar=p.getInt("volLatar",35);volEfek=p.getInt("volEfek",100);
bintang=p.getInt("bintang",0);bounty=p.getInt("bounty",0);
blacklistKe=p.getInt("blacklistKe",21);menangSyarat=p.getInt("menangSyarat",0);
tantanganSyarat=p.getInt("tantanganSyarat",0);
punyaMobil=pecah(p.getString("punyaMobil",""));
blacklist=pecah(p.getString("blacklist",""));
sparepart=new HashSet<>(p.getStringSet("sparepart",sparepart));}
void buatBlacklist(){blacklist.clear();
String[] nm={"Raka","Dimas","Fajar","Bima","Ardi","Galih","Rizky","Andra","Yoga","Bagus",
"Ilham","Rendi","Satria","Bayu","Erlangga","Fikri","Hendra","Irfan","Jefri","Krisna","Lukman",
"Made","Nyoman","Putu","Wayan","Agus","Budi","Cahya","Dedi","Eko","Feri","Gilang","Hadi"};
Collections.shuffle(Arrays.asList(nm));
for(int i=21;i>=1;i--){String[] k=kotaL[acak.nextInt(kotaL.length)];
String[] m=mobilL[Math.min(mobilL.length-1,(21-i)*mobilL.length/21+acak.nextInt(2))];
blacklist.add(i+"|"+nm[21-i]+"|"+m[0]+"|"+k[0]+"|"+k[1]);}}
String[] bl(int nomor){for(String s:blacklist){String[] x=s.split("\\|");
if(Integer.parseInt(x[0])==nomor)return x;}return null;}
void aturan(){kosong();
say("Selamat datang di Balap Liar Nusantara. Aturan mulai. "+
"Mobil kamu dirampas Blacklist nomor 1. Kalahkan Blacklist 21 sampai 1 buat ambil lagi. "+
"Mengemudi pakai Starter, Gas, Kunci Gas, Rem, Rem Pakem, Belok Kiri, Belok Kanan, "+
"Luruskan Kemudi, Nitro, Speedbreaker, Klakson. Gas dilepas gigi turun sampai Netral. "+
"Rem biasa gigi turun satu-satu, Rem Pakem langsung Netral berhenti total. "+
"Kalau ada bengkel, SPBU, showroom, garasi, warung, hotel, pelabuhan, bandara, "+
"narator kasih tahu 300 meter di kanan atau kiri, belok masuk atau lurus lewat. "+
"Polisi bintang 1 sampai 5, kabur dapat bounty, ketangkap bayar denda. "+
"Buat lawan Blacklist harus menang balapan, selesaikan tantangan polisi, kumpulkan bounty. "+
"Menang balapan dapat hadiah uang buat beli mobil mentok 20 juta dan sparepart mentok 1 juta. "+
"Wilayah awal random seluruh kepulauan Indonesia.");
btn("Saya Paham, Pilih Mobil Awal",v->pilihMobilAwal());
btn("Dengar Aturan Lagi",v->aturan());}
void pilihMobilAwal(){kosong();
say("Pilih mobil awal, ada 3 pilihan. Honda Brio, maksimal 180, seimbang, belok enak. "+
"Daihatsu Ayla, maksimal 160, irit bensin, modifikasi murah. "+
"Toyota Agya, maksimal 170, nitro lebih besar. Pilih satu.");
btn("Pilih Honda Brio, Maksimal 180, Seimbang",v->mulaiBaru("Honda Brio",180,50));
btn("Pilih Daihatsu Ayla, Maksimal 160, Irit",v->mulaiBaru("Daihatsu Ayla",160,40));
btn("Pilih Toyota Agya, Maksimal 170, Nitro Besar",v->mulaiBaru("Toyota Agya",170,80));}
void mulaiBaru(String m,int mx,int nt){mobil=m;maksSpeed=mx;nitro=nt;
punyaMobil.clear();punyaMobil.add(m);sparepart.clear();upgrade=0;
uang=1000000;stam=100;lapar=100;bensin=100;kondisi=100;bintang=0;bounty=0;
blacklistKe=21;menangSyarat=0;tantanganSyarat=0;buatBlacklist();
String[] k=kotaL[acak.nextInt(kotaL.length)];
kota=k[0];pulau=k[1];jalan=k[2];pertama=false;simpan();menuUtama();
say("Kamu pilih "+m+". Wilayah awal random, kamu mulai di "+kota+", "+pulau+
", di "+jalan+". "+tglTxt()+". "+jamTxt()+". Uang "+rp(uang)+
". Blacklist berikutnya nomor 21, "+bl(21)[1]+", ada di "+bl(21)[3]+", "+bl(21)[4]+".");}
void menuUtama(){kosong();stopMesin();stopTurun();gasTerkunci=false;mesinNyala=false;
latar(hujan?raw("hujan"):raw("suarajalanraya"),hujan?"hujan":"jalan");simpan();
say("Balap Liar Nusantara. Halo "+nama+". Kamu ada di "+kota+", "+pulau+", "+jalan+
". "+tglTxt()+". "+jamTxt()+". Mobil "+mobil+", maksimal "+maksSpeed+
". Uang "+rp(uang)+". Stamina "+stam+", lapar "+lapar+", bensin "+bensin+
" persen, nitro "+nitro+" persen. Bintang polisi "+bintang+", bounty "+rp(bounty)+
". Blacklist berikutnya nomor "+blacklistKe+".");
btn("Mengemudi Bebas Keliling Kota",v->mulaiJalan("bebas",""));
btn("Balapan",v->menuBalapan());
btn("Lihat Blacklist",v->lihatBlacklist());
btn("Garasi Safe House",v->garasi());
btn("Pengaturan",v->atur());
btn("Simpan Profile",v->{simpan();say("Profile tersimpan.");});
btn("Keluar Game",v->keluarGame());}
void lihatBlacklist(){kosong();String[] x=bl(blacklistKe);
if(x==null){say("Semua Blacklist sudah dikalahkan. Kamu Raja Jalanan Nusantara.");
btn("Kembali",v->menuUtama());return;}
int bountyPerlu=blacklistKe*200000;
say("Blacklist nomor "+x[0]+", namanya "+x[1]+", mobilnya "+x[2]+
", ada di "+x[3]+", "+x[4]+". Syarat lawan: menang balapan "+menangSyarat+
" dari 3, tantangan polisi "+tantanganSyarat+" dari 2, bounty "+rp(bounty)+
" dari "+rp(bountyPerlu)+"."+
(kota.equals(x[3])?" Dia ada di kota ini.":" Dia di luar kota ini, pergi ke "+x[3]+
(x[4].equals(pulau)?".":" naik kapal feri atau pesawat.")));
if(menangSyarat>=3&&tantanganSyarat>=2&&bounty>=bountyPerlu&&kota.equals(x[3]))
btn("Lawan Blacklist Nomor "+x[0]+" "+x[1],v->mulaiJalan("blacklist","Sprint"));
btn("Kembali",v->menuUtama());}
void menuBalapan(){kosong();
say("Pilih balapan. Sprint dan Circuit menang 300 sampai 800 ribu. "+
"Drag dan Drift 200 sampai 500 ribu. Tollbooth dan Speedtrap 250 sampai 600 ribu.");
for(String j:new String[]{"Sprint","Circuit","Drag","Drift","Tollbooth","Speedtrap"})
btn("Balapan "+j,v->mulaiJalan("balapan",j));
btn("Kembali",v->menuUtama());}
void mulaiJalan(String md,String jenis){mode=md;jenisBalap=jenis;
mesinNyala=false;kecepatan=0;gigi=0;gigiLama=0;sejakStarter=0;tempuhMeter=0;
gasTerkunci=false;adaTempat=false;roadblock=false;paku=false;menunggu=false;
jedaKejadian=0;kejarDetik=0;
if(md.equals("bebas")){jarakMeter=10000;tujuan="keliling "+kota;}
else{jarakMeter=(3+acak.nextInt(5))*1000;lawanMeter=0;posisi=2;
tujuan="finish "+jenis;}
jalan(); }
void jalan(){kosong();
latar(hujan?raw("hujan"):raw("suarajalanraya"),hujan?"hujan":"jalan");
String[] x=bl(blacklistKe);
say((mode.equals("bebas")?"Mengemudi bebas di "+kota+", "+pulau+". Kamu ada di "+jalan+".":
mode.equals("blacklist")?"Lawan Blacklist nomor "+x[0]+" "+x[1]+" mobil "+x[2]+
". Balapan Sprint, sisa "+meterTxt(jarakMeter)+".":
"Balapan "+jenisBalap+" di "+kota+". Kamu ada di "+jalan+
", sisa "+meterTxt(jarakMeter)+" ke finish.")+
" Cuaca "+(hujan?"hujan":"panas")+". Starter dulu.");
btn("Starter",v->{if(mesinNyala)return;mesinNyala=true;
kecepatan=0;gigi=0;gigiLama=0;sejakStarter=0;
efek(raw("suaramenyalakanmotor"));mesinS();});
btn("Gas",v->gas());
btnKunci=btn("Kunci Gas",v->kunciGas());
btn("Belok Kiri",v->belok("kiri"));
btn("Belok Kanan",v->belok("kanan"));
btn("Luruskan Kemudi",v->belok("lurus"));
btn("Nitro",v->nitroGas());
btn("Speedbreaker Slow Motion",v->speedbreaker());
btn("Dengar Posisi dan Jarak",v->dengarPosisi());
btn("Klakson",v->efek(raw("suaraklakson")));
btn("Rem",v->rem());
btn("Rem Pakem",v->remPakem());
if(mode.equals("bebas"))btn("Berhenti, Kembali ke Menu Utama",v->menuUtama());}
void dengarPosisi(){say("Kamu ada di "+jalan+", "+kota+", "+pulau+
". Sudah menempuh "+meterTxt(tempuhMeter)+", sisa "+meterTxt(Math.max(0,jarakMeter))+
" ke "+tujuan+". Kecepatan "+kecepatan+", gigi "+(gigi==0?"Netral":gigi)+
". Bensin "+bensin+" persen, nitro "+nitro+" persen. Bintang polisi "+bintang+
(adaTempat?". Di depan 300 meter "+tempatDepan+" di sebelah "+sisiDepan+".":
". Tidak ada tempat di depan."));}
void belok(String a){
if(adaTempat){if(a.equals(sisiDepan)){String t=tempatDepan;adaTempat=false;
masukTempat(t);return;}
if(a.equals("lurus")){adaTempat=false;
say("Lurus, lewat "+tempatDepan+".");return;}
say("Salah belok, "+tempatDepan+" ada di sebelah "+sisiDepan+".");return;}
if(roadblock){if(a.equals("kiri")||a.equals("kanan")){roadblock=false;
tantanganSyarat=Math.min(2,tantanganSyarat+1);simpan();
say("Belok "+a+", lewat celah roadblock polisi. Tantangan polisi selesai.");}
else say("Roadblock di depan, belok kiri atau kanan lewat celahnya.");return;}
say("Belok "+a+". Tikungan lewat.");}
void masukTempat(String t){stopTurun();gasTerkunci=false;kecepatan=0;gigi=0;
stopMesin();mesinNyala=false;
if(t.equals("Bengkel Modifikasi"))bengkel();
else if(t.equals("SPBU"))spbu();
else if(t.equals("Showroom Mobil"))showroom();
else if(t.equals("Garasi Safe House"))garasi();
else if(t.equals("Warung Makan"))warung();
else if(t.equals("Hotel"))hotel();
else if(t.equals("Pelabuhan"))pelabuhan();
else if(t.equals("Bandara"))bandara();}
void turunSatu(){if(gigi>0)gigi--;gigiLama=gigi;
kecepatan=Math.max(0,kecepatan-20);
sejakStarter=gigi==0?0:gigi==1?250:gigi==2?750:gigi==3?1500:gigi==4?2500:gigi==5?3750:5000;
aturMesin();say(gigi==0?"Netral.":"Gigi "+gigi+".");}
void jadwalTurun(int jeda){stopTurun();
turunRunnable=()->{if(gasTerkunci||!mesinNyala)return;
if(gigi<=0&&kecepatan<=0){sedangRem=false;return;}
turunSatu();if(gigi>0||kecepatan>0)H.postDelayed(turunRunnable,jeda);
else sedangRem=false;};
H.postDelayed(turunRunnable,jeda);}
void rem(){gasTerkunci=false;if(btnKunci!=null)btnKunci.setText("Kunci Gas");
sedangRem=true;if(gigi<=0&&kecepatan<=0){say("Netral. Berhenti.");return;}
say("Rem. Gigi menurun.");jadwalTurun(1000);}
void remPakem(){stopTurun();gasTerkunci=false;
if(btnKunci!=null)btnKunci.setText("Kunci Gas");
kecepatan=0;gigi=0;gigiLama=0;sejakStarter=0;aturMesin();
say("Rem Pakem. Netral. Berhenti total.");}
void kunciGas(){if(!mesinNyala){say("Starter dulu baru kunci gas.");return;}
gasTerkunci=!gasTerkunci;if(gasTerkunci)stopTurun();
btnKunci.setText(gasTerkunci?"Lepas Kunci Gas":"Kunci Gas");
say(gasTerkunci?"Gas dikunci, mobil melaju sendiri.":
"Gas dilepas. Gigi akan menurun sampai Netral.");
if(gasTerkunci)H.postDelayed(this::gasTerkunciJalan,2000);
else jadwalTurun(2000);}
void gasTerkunciJalan(){if(!gasTerkunci||!mesinNyala)return;
gas();if(gasTerkunci&&mesinNyala)H.postDelayed(this::gasTerkunciJalan,2000);}
void nitroGas(){if(!mesinNyala){say("Starter dulu.");return;}
if(nitro<=0){say("Nitro habis. Isi di bengkel atau SPBU.");return;}
nitro=Math.max(0,nitro-25);kecepatan=Math.min(maksSpeed+30,kecepatan+40);
aturMesin();simpan();say("Nitro. Kecepatan "+kecepatan+". Nitro sisa "+nitro+" persen.");}
void speedbreaker(){slowmo=!slowmo;aturMesin();
say(slowmo?"Speedbreaker. Waktu slow motion, belok sekarang.":
"Speedbreaker mati. Waktu normal lagi.");
if(slowmo)H.postDelayed(()->{slowmo=false;aturMesin();},5000);}
int gigiDariJarak(){if(sejakStarter<500)return 1;if(sejakStarter<1250)return 2;
if(sejakStarter<2250)return 3;if(sejakStarter<3500)return 4;
if(sejakStarter<5000)return 5;return 6;}
void gas(){if(!mesinNyala){say("Mesin belum menyala, Starter dulu.");return;}
if(roadblock){gasTerkunci=false;btnKunci.setText("Kunci Gas");
say("Roadblock polisi di depan, belok kiri atau kanan dulu.");return;}
stopTurun();tWkt(1);int langkah=slowmo?125:250;
jarakMeter-=langkah;tempuhMeter+=langkah;sejakStarter+=langkah;
lawanMeter+=200+acak.nextInt(150);
if(jedaKejadian>0)jedaKejadian--;
kecepatan=Math.min(maksSpeed,kecepatan+15);gigi=gigiDariJarak();aturMesin();
if(tempuhMeter%1000==0){bensin=Math.max(0,bensin-1);
kondisi=Math.max(0,kondisi-1);stam=Math.max(0,stam-1);
String[] k=null;for(String[] x:kotaL)if(x[0].equals(kota))k=x;
if(k!=null)jalan=k[2+acak.nextInt(4)];}
if(bensin<=0){gasTerkunci=false;say("Bensin habis. Cari SPBU.");return;}
if(stam<=0){gasTerkunci=false;
say("Sudah ngantuk, stamina habis. Cari garasi atau hotel buat tidur.");return;}
if(!mode.equals("bebas")&&jarakMeter<=0){selesaiBalap();return;}
if(mode.equals("bebas")&&jarakMeter<=0){jarakMeter=10000;tempuhMeter=0;}
int k=jedaKejadian>0?99:acak.nextInt(50);
if(k<=4)jedaKejadian=50;
if(k==0&&mode.equals("bebas")&&!adaTempat){
tempatDepan=tempatL[acak.nextInt(tempatL.length)];
sisiDepan=acak.nextBoolean()?"kanan":"kiri";adaTempat=true;
say("300 meter lagi di sebelah "+sisiDepan+" ada "+tempatDepan+
". Belok "+sisiDepan+" buat masuk, lurus buat lewat.");
if(!gasTerkunci)jadwalTurun(2000);return;}
if(k==1){bintang=Math.min(5,bintang+1);kejarDetik=0;simpan();
say("Polisi mengejar. Bintang "+bintang+". Kabur, pakai nitro dan speedbreaker.");
if(!gasTerkunci)jadwalTurun(2000);return;}
if(k==2&&bintang>=3){roadblock=true;gasTerkunci=false;
btnKunci.setText("Kunci Gas");
say("Roadblock polisi 300 meter di depan. Belok kiri atau kanan lewat celahnya.");
return;}
if(k==3&&bintang>=4){paku=true;
if(sparepart.contains("Ban Anti Paku"))say("Ada paku di jalan, ban anti paku aman.");
else{kondisi=Math.max(0,kondisi-20);kecepatan=Math.max(0,kecepatan-40);
say("Kena paku polisi. Ban bocor, kecepatan turun. Perbaiki di bengkel.");}
if(!gasTerkunci)jadwalTurun(2000);return;}
if(k==4&&bintang>0){kejarDetik++;
if(kecepatan>=maksSpeed-20||nitro>0&&kecepatan>200){
int dapat=bintang*200000;bounty+=dapat;
tantanganSyarat=Math.min(2,tantanganSyarat+1);
say("Berhasil kabur dari polisi bintang "+bintang+". Bounty tambah "+rp(dapat)+
". Tantangan polisi selesai.");bintang=0;simpan();}
else if(kecepatan<50){int denda=bintang*100000;uang-=denda;
say("Ketangkap polisi bintang "+bintang+". Denda "+rp(denda)+".");
bintang=0;simpan();}
if(!gasTerkunci)jadwalTurun(2000);return;}
if(gigi!=gigiLama){gigiLama=gigi;say("Gigi "+gigi+".");}
else if(tempuhMeter%1000==0)say("Kamu ada di "+jalan+", "+kota+
". Sisa "+meterTxt(Math.max(0,jarakMeter))+".");
else if(!mode.equals("bebas")&&jarakMeter<=500&&jarakMeter%250==0)
say("Sisa "+meterTxt(jarakMeter)+" lagi finish.");
if(!gasTerkunci)jadwalTurun(2000);}
void selesaiBalap(){kosong();stopTurun();gasTerkunci=false;kecepatan=0;gigi=0;
stopMesin();mesinNyala=false;
boolean menang=tempuhMeter>=lawanMeter-1000||acak.nextInt(100)<55+upgrade;
if(mode.equals("blacklist")){
if(menang){String[] x=bl(blacklistKe);int hadiah=2000000+acak.nextInt(3000001);
uang+=hadiah;menangSyarat=0;tantanganSyarat=0;efek(raw("suara_pembayaran"));
say("Menang lawan Blacklist nomor "+x[0]+" "+x[1]+" di "+kota+
". Hadiah "+rp(hadiah)+". Pilih hadiah tambahan satu dari tiga.");
btn("Pilih Uang Bonus Rp1.000.000",v->{uang+=1000000;simpan();naikBlacklist();});
btn("Pilih Mobil Lawan "+x[2],v->{if(!punyaMobil.contains(x[2]))punyaMobil.add(x[2]);
simpan();naikBlacklist();say("Mobil "+x[2]+" jadi milik kamu, masuk garasi.");});
btn("Pilih Sparepart Gratis Turbo Tingkat 3",v->{
sparepart.add("Turbo Tingkat 3");upgrade+=10;maksSpeed+=10;simpan();naikBlacklist();});
simpan();return;}
uang+=50000;simpan();say("Kalah lawan Blacklist. Dapat Rp50.000. Modifikasi dulu di bengkel.");
btn("Balapan Lagi",v->menuBalapan());btn("Menu Utama",v->menuUtama());return;}
int hadiah;
if(jenisBalap.equals("Sprint")||jenisBalap.equals("Circuit"))
hadiah=300000+acak.nextInt(500001);
else if(jenisBalap.equals("Drag")||jenisBalap.equals("Drift"))
hadiah=200000+acak.nextInt(300001);
else hadiah=250000+acak.nextInt(350001);
if(menang){uang+=hadiah;menangSyarat=Math.min(3,menangSyarat+1);
efek(raw("suara_pembayaran"));
say("Menang balapan "+jenisBalap+" di "+kota+". Hadiah "+rp(hadiah)+
". Menang syarat Blacklist "+menangSyarat+" dari 3. Uang "+rp(uang)+".");}
else{uang+=50000;say("Kalah balapan "+jenisBalap+". Dapat Rp50.000.");}
simpan();btn("Balapan Lagi",v->menuBalapan());
btn("Lihat Blacklist",v->lihatBlacklist());
btn("Menu Utama",v->menuUtama());}
void naikBlacklist(){blacklistKe--;simpan();kosong();
if(blacklistKe<1){say("Blacklist nomor 1 kalah. Mobil kamu kembali. "+
"Kamu Raja Jalanan Nusantara. Selamat "+nama+".");
btn("Main Terus Bebas",v->menuUtama());
btn("Main Baru Wilayah Random",v->pilihMobilAwal());return;}
String[] x=bl(blacklistKe);
say("Naik tingkat. Blacklist berikutnya nomor "+x[0]+" "+x[1]+
", mobil "+x[2]+", ada di "+x[3]+", "+x[4]+".");
btn("Menu Utama",v->menuUtama());}
void bengkel(){kosong();latar(raw("suaradalamsualayan"),"toko");
say("Masuk Bengkel Modifikasi di "+kota+". Sparepart lengkap, mentok 1 juta. Uang "+rp(uang)+
". Kondisi mobil "+kondisi+" persen.");
btn("Modifikasi Mesin",v->menuSpare("Mesin",mesinB));
btn("Modifikasi Kaki-kaki Ban Velg Rem",v->menuSpare("Kaki-kaki",kakiB));
btn("Modifikasi Luar Bodi Warna Knalpot",v->menuSpare("Luar Bodi",bodiB));
btn("Perbaikan dan Sparepart",v->menuSpare("Perbaikan",servisB));
btn("Keluar Bengkel, Mengemudi Lagi",v->mulaiJalan("bebas",""));
btn("Ke Menu Utama",v->menuUtama());}
void menuSpare(String judul,String[][] daftar){kosong();
say(judul+". Uang "+rp(uang)+". Pilih sparepart, narator bacakan harga dan gunanya.");
for(String[] b:daftar){int h=Integer.parseInt(b[1]);
btn(b[0]+" "+rp(h),v->{if(uang<h){say("Uang tidak cukup buat "+b[0]+".");return;}
uang-=h;tWkt(15);sparepart.add(b[0]);efek(raw("pengambilanitem"));
if(b[0].contains("Tingkat 3")){upgrade+=10;maksSpeed+=10;}
else if(b[0].contains("Tingkat 2")){upgrade+=5;maksSpeed+=5;}
else if(b[0].contains("Tingkat 1")){upgrade+=2;maksSpeed+=2;}
if(b[0].contains("Nitro"))nitro=100;
if(b[0].contains("Perbaiki")||b[0].contains("Servis")||b[0].contains("Ban Bocor"))
kondisi=100;
if(b[0].contains("Plat Nomor"))bintang=Math.max(0,bintang-1);
simpan();menuSpare(judul,daftar);
say("Pasang "+b[0]+", bayar "+rp(h)+". Maksimal sekarang "+maksSpeed+
", kondisi "+kondisi+" persen.");});}
btn("Kembali ke Bengkel",v->bengkel());}
void spbu(){kosong();say("Di SPBU "+kota+". Bensin "+bensin+" persen, nitro "+nitro+
" persen. Uang "+rp(uang)+".");
btn("Isi Bensin Penuh Rp100.000",v->{if(uang<100000){say("Uang tidak cukup.");return;}
uang-=100000;bensin=100;efek(raw("pengisianbahanbakarselesai"));simpan();spbu();
say("Pengisian bahan bakar selesai. Bensin penuh.");});
btn("Isi Nitro Penuh Rp100.000",v->{if(uang<100000){say("Uang tidak cukup.");return;}
uang-=100000;nitro=100;simpan();spbu();say("Nitro penuh.");});
btn("Keluar SPBU, Mengemudi Lagi",v->mulaiJalan("bebas",""));
btn("Ke Menu Utama",v->menuUtama());}
void showroom(){kosong();latar(raw("suaradalamsualayan"),"toko");
say("Showroom Mobil di "+kota+". Mobil mentok 20 juta. Uang "+rp(uang)+".");
for(String[] m:mobilL)btn(m[0]+", Maksimal "+m[1]+", "+rp(Integer.parseInt(m[2])),
v->detailMobil(m));
btn("Keluar Showroom",v->menuUtama());}
void detailMobil(String[] m){int h=Integer.parseInt(m[2]);
boolean punya=punyaMobil.contains(m[0]);kosong();
say(m[0]+", maksimal "+m[1]+" kilometer per jam, harga "+rp(h)+
(punya?". Sudah punya.":". Belum punya."));
btn("Beli "+m[0],v->{if(punya){say("Sudah punya.");return;}
if(uang<h){say("Uang belum cukup.");return;}
uang-=h;punyaMobil.add(m[0]);efek(raw("pengambilanitem"));simpan();
detailMobil(m);say(m[0]+" dibeli, masuk garasi.");});
btn("Jual "+m[0],v->{if(!punya){say("Belum punya.");return;}
punyaMobil.remove(m[0]);uang+=h*7/10;efek(raw("suara_pembayaran"));simpan();
detailMobil(m);say(m[0]+" dijual dapat "+rp(h*7/10)+".");});
if(punya)btn("Pakai "+m[0],v->{mobil=m[0];
maksSpeed=Integer.parseInt(m[1])+upgrade;simpan();menuUtama();
say("Sekarang pakai "+mobil+", maksimal "+maksSpeed+".");});
btn("Kembali ke Showroom",v->showroom());}
void garasi(){kosong();latar(raw("suaradalamrumah"),"rumah");
say("Garasi Safe House di "+kota+". Mobil kamu: "+String.join(", ",punyaMobil)+
". Sedang pakai "+mobil+". Bintang polisi "+bintang+".");
btn("Tidur Semalam, Bangun Pagi",v->{jam=6;men=0;hariBaru();stam=100;lapar=70;
bintang=0;efek(raw("jinggelpagi"));simpan();garasi();
say("Tidur di garasi. Bangun pagi. "+tglTxt()+". "+jamTxt()+
". Stamina penuh, bintang polisi hilang.");});
btn("Istirahat 2 Jam",v->{tWkt(120);stam=Math.min(100,stam+40);
bintang=Math.max(0,bintang-1);simpan();garasi();
say("Istirahat 2 jam. Stamina "+stam+". "+jamTxt()+".");});
for(String m:punyaMobil)btn("Ganti Pakai "+m,v->{mobil=m;
for(String[] x:mobilL)if(x[0].equals(m))maksSpeed=Integer.parseInt(x[1])+upgrade;
simpan();garasi();say("Sekarang pakai "+mobil+", maksimal "+maksSpeed+".");});
btn("Simpan Profile",v->{simpan();say("Profile tersimpan di garasi.");});
btn("Keluar Garasi, Mengemudi",v->mulaiJalan("bebas",""));
btn("Ke Menu Utama",v->menuUtama());}
void hotel(){kosong();latar(raw("suaradalamsualayan"),"toko");
say("Hotel di "+kota+", "+pulau+". Uang "+rp(uang)+". Stamina "+stam+".");
btn("Hotel Kecil Tidur Semalam Rp100.000",v->tidurHotel(100000,80));
btn("Hotel Sedang Tidur Semalam Rp250.000",v->tidurHotel(250000,100));
btn("Hotel Bintang Tidur Semalam Rp500.000 Ada Sarapan",v->tidurHotel(500000,100));
btn("Istirahat 2 Jam Rp50.000",v->{if(uang<50000){say("Uang tidak cukup.");return;}
uang-=50000;tWkt(120);stam=Math.min(100,stam+40);
bintang=Math.max(0,bintang-1);simpan();hotel();
say("Istirahat 2 jam di hotel. Stamina "+stam+".");});
btn("Makan Minum di Restoran Hotel Rp50.000",v->{
if(uang<50000){say("Uang tidak cukup.");return;}
uang-=50000;tWkt(30);lapar=100;stam=Math.min(100,stam+10);simpan();hotel();
say("Makan minum di hotel. Kenyang.");});
btn("Mandi di Hotel",v->{tWkt(15);stam=Math.min(100,stam+5);
say("Mandi. Segar lagi.");});
btn("Simpan Profile di Kamar Hotel",v->{simpan();say("Profile tersimpan.");});
btn("Keluar Hotel, Mengemudi",v->mulaiJalan("bebas",""));
btn("Ke Menu Utama",v->menuUtama());}
void tidurHotel(int h,int st){if(uang<h){say("Uang tidak cukup.");return;}
uang-=h;jam=6;men=0;hariBaru();stam=st;lapar=h>=500000?100:70;bintang=0;
efek(raw("jinggelpagi"));simpan();hotel();
say("Tidur di hotel, parkir aman polisi tidak masuk. Bangun pagi. "+
tglTxt()+". Stamina "+stam+", bintang polisi hilang.");}
void warung(){kosong();latar(raw("suaradalamsualayan"),"toko");
say("Warung Makan di "+kota+". Uang "+rp(uang)+", lapar "+lapar+".");
String[][] menu={{"Nasi Rawon","20000"},{"Soto Lamongan","15000"},
{"Nasi Campur","15000"},{"Ayam Goreng","18000"},{"Mie Goreng","13000"},
{"Es Teh","5000"},{"Kopi","5000"}};
for(String[] m:menu){int h=Integer.parseInt(m[1]);
btn(m[0]+" "+rp(h),v->{if(uang<h){say("Uang tidak cukup.");return;}
uang-=h;tWkt(30);lapar=100;stam=Math.min(100,stam+10);
efek(raw("pengambilanitem"));simpan();warung();
say(m[0]+" dimakan diminum. Kenyang.");});}
btn("Keluar Warung, Mengemudi",v->mulaiJalan("bebas",""));
btn("Ke Menu Utama",v->menuUtama());}
void pelabuhan(){kosong();
say("Pelabuhan di "+kota+", "+pulau+". Naik kapal feri mobil ikut, bisa tidur di kapal. "+
"Mau ke kota mana? Tiket 200 sampai 500 ribu.");
for(String[] k:kotaL)if(!k[0].equals(kota))
btn("Kapal Feri ke "+k[0]+", "+k[1],v->naikFeri(k));
btn("Kembali",v->menuUtama());}
void naikFeri(String[] k){int h=k[1].equals(pulau)?200000:500000;
if(uang<h){say("Uang tidak cukup buat tiket feri "+rp(h)+".");return;}
uang-=h;kota=k[0];pulau=k[1];jalan=k[2];jam=6;men=0;hariBaru();
stam=100;bintang=0;simpan();menuUtama();
say("Naik kapal feri, mobil masuk kapal, tidur di kapal. "+
"Selamat datang di "+kota+", "+pulau+". Kamu ada di "+jalan+".");}
void bandara(){kosong();
say("Bandara di "+kota+", "+pulau+". Naik pesawat mobil dikirim kargo, cepat. "+
"Mau ke kota mana? Tiket 800 ribu sampai 1,5 juta.");
for(String[] k:kotaL)if(!k[0].equals(kota))
btn("Pesawat ke "+k[0]+", "+k[1],v->naikPesawat(k));
btn("Kembali",v->menuUtama());}
void naikPesawat(String[] k){int h=k[1].equals(pulau)?800000:1500000;
if(uang<h){say("Uang tidak cukup buat tiket pesawat "+rp(h)+".");return;}
uang-=h;kota=k[0];pulau=k[1];jalan=k[2];tWkt(180);bintang=0;simpan();menuUtama();
say("Naik pesawat, mobil dikirim kargo. Selamat datang di "+kota+", "+pulau+
". Kamu ada di "+jalan+". "+jamTxt()+".");}
void atur(){kosong();efek(raw("bukamenu"));
say("Pengaturan. Nama pemain, backsound, volume backsound "+volLatar+
", volume efek "+volEfek+", volume TTS "+vol+", kecepatan TTS "+kec+".");
TextView t=new TextView(this);t.setText("Nama pemain");t.setTextSize(18);L.addView(t);
EditText e=new EditText(this);e.setText(nama);e.setTextSize(18);L.addView(e);
btn("Simpan Nama Pemain",v->{nama=e.getText().toString();
efek(raw("konfirmasi"));simpan();say("Nama pemain disimpan, "+nama+".");});
btn("Ganti Suara Backsound",v->{backsound=(backsound+1)%3;latarNow="";
if(backsound==0)latar(raw("suarajalanraya"),"jalan");
else if(backsound==1)latar(raw("suarapembukaan_game"),"pembukaan");
else latar(raw("suaradalamsualayan"),"toko");
say("Backsound diganti.");});
btn("Volume Backsound Kurang",v->{volLatar=Math.max(0,volLatar-10);
if(latar!=null)latar.setVolume(volLatar/100f,volLatar/100f);simpan();
say("Volume backsound "+volLatar+" persen.");});
btn("Volume Backsound Tambah",v->{volLatar=Math.min(100,volLatar+10);
if(latar!=null)latar.setVolume(volLatar/100f,volLatar/100f);simpan();
say("Volume backsound "+volLatar+" persen.");});
btn("Volume Efek Kurang",v->{volEfek=Math.max(0,volEfek-10);simpan();
efek(raw("klik"));say("Volume efek "+volEfek+" persen.");});
btn("Volume Efek Tambah",v->{volEfek=Math.min(100,volEfek+10);simpan();
efek(raw("klik"));say("Volume efek "+volEfek+" persen.");});
btn("Volume TTS 30 Persen",v->{vol=30;simpan();say("Volume TTS 30 persen.");});
btn("Volume TTS 60 Persen",v->{vol=60;simpan();say("Volume TTS 60 persen.");});
btn("Volume TTS 90 Persen",v->{vol=90;simpan();say("Volume TTS 90 persen.");});
btn("Volume TTS 120 Persen",v->{vol=120;simpan();say("Volume TTS 120 persen.");});
btn("Kecepatan TTS 25 Persen Paling Lambat",v->{kec=25;simpan();
say("Kecepatan TTS 25 persen.");});
btn("Kecepatan TTS 50 Persen Sedang",v->{kec=50;simpan();
say("Kecepatan TTS 50 persen.");});
btn("Kecepatan TTS 100 Persen Lumayan Cepat",v->{kec=100;simpan();
say("Kecepatan TTS 100 persen.");});
btn("Kecepatan TTS 150 Persen Paling Cepat",v->{kec=150;simpan();
say("Kecepatan TTS 150 persen.");});
btn("Tes Suara Narator",v->say("Halo "+nama+", ini narator Balap Liar Nusantara."));
btn("Main Baru Wilayah Random",v->pilihMobilAwal());
btn("Keluar Game",v->keluarGame());
btn("Kembali",v->menuUtama());}
void keluarGame(){kosong();
say("Jika kamu keluar dari game, profile akan tersimpan otomatis. Keluar atau lanjutkan?");
btn("Keluar",v->{simpan();say("Profile tersimpan otomatis. Sampai jumpa.");
H.postDelayed(()->{stopSemua();finish();},1500);});
btn("Lanjutkan",v->menuUtama());}
public void onBackPressed(){keluarGame();}
protected void onPause(){super.onPause();simpan();gasTerkunci=false;stopTurun();
if(latar!=null&&latar.isPlaying())latar.pause();
stopMesin();if(S!=null)S.stop();}
protected void onResume(){super.onResume();
if(latar!=null&&!latar.isPlaying())latar.start();}
protected void onDestroy(){stopSemua();super.onDestroy();}
}