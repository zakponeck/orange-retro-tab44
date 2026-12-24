package com.zakponeck.retrontab;
import android.app.*;import android.content.*;import android.graphics.*;import android.media.MediaPlayer;import android.net.Uri;import android.os.*;import android.view.*;import android.webkit.*;import android.widget.*;import java.io.*;import java.util.*;import org.json.*;
public class MainActivity extends Activity{
 LinearLayout root,side,content;TextView title;File cur;MediaPlayer mp;List<File> songs=new ArrayList<File>();int songIdx=-1;WebView web;EditText note;GameView gv;SharedPreferences sp;
 File clip;boolean clipCut=false;boolean adBlockOn=true;int blocked=0;float readerSize=19;java.util.List<String> tabs=new ArrayList<String>();int tabIdx=0;String lastUrl="https://es.m.wikipedia.org";TextView prog;
 int OR=0xFFFF7A00,BG=0xFF17120E,CARD=0xFF2A211A,TX=0xFFFFFFFF,MU=0xFFCBB9A6;
 static final String APP_VERSION="1.7.0";
 static final String UPDATE_API="https://api.github.com/repos/zakponeck/orange-retro-tab44/releases/latest";
 protected void onCreate(Bundle b){super.onCreate(b);sp=getSharedPreferences("retro",0);readerSize=sp.getFloat("readerSize",19);cur=Environment.getExternalStorageDirectory();
  root=new LinearLayout(this);root.setOrientation(LinearLayout.HORIZONTAL);root.setBackgroundColor(BG);
  side=new LinearLayout(this);side.setOrientation(LinearLayout.VERTICAL);side.setBackgroundColor(0xFF241A12);side.setPadding(14,18,14,14);
  TextView logo=tv("🍊 ORANGE\nRETRO TAB",21,TX,true);side.addView(logo);side.addView(tv("Android 4.4 · sin cuentas",13,MU,false));
  String[] m={"🏠 Inicio","📁 Archivos","🌐 Navegador","📖 Lector","🎵 Música","🖼 Fotos","📝 Notas","🎮 Juegos","🕹 Arcade Lite","📦 Instalar APK","⚙ Créditos"};
  for(int i=0;i<m.length;i++){final int k=i;Button btn=btn(m[i]);btn.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);btn.setOnClickListener(new View.OnClickListener(){public void onClick(View v){show(k);}});side.addView(btn);}
  ScrollView sv=new ScrollView(this);sv.addView(side);int sideW=getResources().getConfiguration().orientation==android.content.res.Configuration.ORIENTATION_PORTRAIT?215:300;root.addView(sv,new LinearLayout.LayoutParams(sideW,-1));
  LinearLayout right=new LinearLayout(this);right.setOrientation(LinearLayout.VERTICAL);
  title=tv("Inicio",26,TX,true);title.setPadding(22,16,22,10);title.setBackgroundColor(0xFF2E1E10);right.addView(title);
  content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(20,16,20,20);
  ScrollView csv=new ScrollView(this);csv.addView(content);right.addView(csv,new LinearLayout.LayoutParams(-1,0,1));
  root.addView(right,new LinearLayout.LayoutParams(0,-1,1));setContentView(root);show(0);checkUpdates(false);}
 TextView tv(String s,int sz,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(sz);t.setTextColor(c);if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);t.setPadding(6,8,6,8);return t;}
 Button btn(String s){Button b=new Button(this);b.setText(s);b.setTextSize(16);b.setTextColor(TX);b.setBackgroundColor(0xFF3A2A1C);b.setPadding(12,8,12,8);b.setMaxLines(2);b.setEllipsize(android.text.TextUtils.TruncateAt.END);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,78);p.setMargins(0,5,0,5);b.setLayoutParams(p);return b;}
 void grid2(Button a,Button b){LinearLayout r=new LinearLayout(this);r.addView(a,new LinearLayout.LayoutParams(0,84,1));LinearLayout.LayoutParams q=new LinearLayout.LayoutParams(0,84,1);q.setMargins(10,0,0,0);r.addView(b,q);content.addView(r);}
 void section(String t){TextView h=tv(t,19,OR,true);h.setPadding(6,18,6,6);content.addView(h);}
 Button obtn(String s){Button b=btn(s);b.setBackgroundColor(OR);b.setTextColor(0xFF201205);return b;}
 void clear(String t){inBrowser=false;inProxy=false;if(gv!=null){gv.run=false;gv.h.removeCallbacksAndMessages(null);gv=null;}setContentView(root);title.setText(t);content.removeAllViews();if(web!=null){web.destroy();web=null;}}
 protected void onPause(){super.onPause();if(note!=null)sp.edit().putString("note",note.getText().toString()).apply();sp.edit().putFloat("readerSize",readerSize).apply();}
 protected void onDestroy(){if(gv!=null){gv.run=false;gv.h.removeCallbacksAndMessages(null);}if(mp!=null){try{mp.release();}catch(Exception e){}mp=null;}if(web!=null){web.destroy();web=null;}super.onDestroy();}
 void card(String h,String d){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setBackgroundColor(CARD);c.setPadding(18,12,18,12);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,12);c.setLayoutParams(p);c.addView(tv(h,20,TX,true));c.addView(tv(d,16,MU,false));content.addView(c);}
 void show(int k){switch(k){case 0:home();break;case 1:files(cur);break;case 2:browser();break;case 3:reader();break;case 4:music();break;case 5:photos();break;case 6:notes();break;case 7:games();break;case 8:arcade();break;case 9:apks();break;default:credits();}}
 void home(){clear("Inicio");card("Tu Galaxy Tab revive 🍊","Todo en una app ligera para Android 4.4: archivos, navegador, lector, música, fotos, notas, juegos y arcade. Sin cuentas, sin Play Store.");
  String upd=sp.getString("upd_ver","");
  if(UpdateUtil.isNewer(upd,APP_VERSION)){card("🍊 Actualización encontrada: v"+UpdateUtil.clean(upd),"Tienes v"+APP_VERSION+". Toca Descargar y se baja el APK nuevo aquí mismo, luego se abre el instalador. Conserva tus favoritos y notas.");
   Button du=obtn("⬇ Descargar actualización v"+UpdateUtil.clean(upd));du.setOnClickListener(new View.OnClickListener(){public void onClick(View v){downloadUpdate();}});content.addView(du);}
  else{Button cu=btn("🔄 Buscar actualización (tienes v"+APP_VERSION+")");cu.setOnClickListener(new View.OnClickListener(){public void onClick(View v){checkUpdates(true);}});content.addView(cu);}
  card("Primer paso","1) Pasa este APK por Bluetooth o microSD.\n2) Ábrelo desde Descargas o Bluetooth.\n3) Instala y usa Archivos para ver todo lo demás.");
  card("Consejo","No metas banco ni correo importante en Android 4.4. Úsala sin conexión para juegos, libros y música.");}
 void files(final File dir){clear("Archivos");cur=dir;content.addView(tv(dir.getAbsolutePath(),15,MU,false));
  LinearLayout row=new LinearLayout(this);Button up=obtn("⬆ Subir");up.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(dir.getParentFile()!=null)files(dir.getParentFile());}});row.addView(up,new LinearLayout.LayoutParams(0,64,1));
  Button sd=btn("💾 Memoria");sd.setOnClickListener(new View.OnClickListener(){public void onClick(View v){files(Environment.getExternalStorageDirectory());}});row.addView(sd,new LinearLayout.LayoutParams(0,64,1));
  Button dl=btn("⬇ Descargas");dl.setOnClickListener(new View.OnClickListener(){public void onClick(View v){files(new File(Environment.getExternalStorageDirectory(),"Download"));}});row.addView(dl,new LinearLayout.LayoutParams(0,64,1));
  Button bt=btn("🔵 Bluetooth");bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){File b=new File(Environment.getExternalStorageDirectory(),"bluetooth");if(!b.exists())b=new File(Environment.getExternalStorageDirectory(),"Bluetooth");files(b);}});row.addView(bt,new LinearLayout.LayoutParams(0,64,1));content.addView(row);
  LinearLayout row2=new LinearLayout(this);
  Button nf=btn("➕ Carpeta");nf.setOnClickListener(new View.OnClickListener(){public void onClick(View v){askName("Nueva carpeta","",new NameCb(){public void ok(String n){if(new File(dir,n).exists())toast("Ya existe ese nombre");else if(!new File(dir,n).mkdirs())toast("No se pudo crear");files(dir);}});}});row2.addView(nf,new LinearLayout.LayoutParams(0,64,1));
  Button paste=btn(clip==null?"📋 Pegar":"📋 Pegar: "+clip.getName());paste.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(clip!=null){boolean ok=copyFile(clip,new File(dir,clip.getName()));if(ok){if(clipCut)deleteRec(clip);clip=null;}files(dir);}}});row2.addView(paste,new LinearLayout.LayoutParams(0,64,1));
  Button ext=btn("💳 microSD");ext.setOnClickListener(new View.OnClickListener(){public void onClick(View v){String[] ps={"/storage/extSdCard","/storage/sdcard1","/mnt/extSdCard","/storage/external_SD"};for(String q:ps){File f=new File(q);if(f.exists()){files(f);return;}}toast("No se encontró microSD");}});row2.addView(ext,new LinearLayout.LayoutParams(0,64,1));content.addView(row2);
  final EditText search=new EditText(this);search.setHint("Buscar en esta carpeta…");search.setTextColor(TX);search.setHintTextColor(MU);search.setBackgroundColor(CARD);content.addView(search);
  Button sb=obtn("🔎 Buscar");sb.setOnClickListener(new View.OnClickListener(){public void onClick(View v){String q=search.getText().toString().toLowerCase(Locale.US);List<File> all=find(dir,new String[]{""},4);clear("Resultados");for(final File f:all)if(f.getName().toLowerCase(Locale.US).contains(q)){Button b=btn((f.isDirectory()?"📁 ":"📄 ")+f.getName());b.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);b.setOnClickListener(new View.OnClickListener(){public void onClick(View vv){openFile(f);}});content.addView(b);}}});content.addView(sb);
  File[] fs=dir.listFiles();if(fs==null){content.addView(tv("Sin acceso o carpeta vacía.",17,MU,false));return;}
  Arrays.sort(fs,new Comparator<File>(){public int compare(File a,File b){if(a.isDirectory()!=b.isDirectory())return a.isDirectory()?-1:1;return a.getName().compareToIgnoreCase(b.getName());}});
  for(final File f:fs){Button b=btn((f.isDirectory()?"📁 ":"📄 ")+f.getName()+(f.isDirectory()?"":"  ·  "+human(f.length())));b.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
   b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){openFile(f);}});
   b.setOnLongClickListener(new View.OnLongClickListener(){public boolean onLongClick(View v){fileMenu(f,dir);return true;}});content.addView(b);}
  content.addView(tv("Mantén presionado un archivo para copiar, mover, renombrar o borrar.",14,MU,false));}
 interface NameCb{void ok(String n);}
 void askName(String title,String init,final NameCb cb){final EditText e=new EditText(this);e.setText(init);new AlertDialog.Builder(this).setTitle(title).setView(e).setPositiveButton("OK",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){String n=e.getText().toString().trim();if(n.length()==0||n.contains("/")||n.contains("\\")||n.equals(".")||n.equals(".."))toast("Nombre no válido (sin / ni ..)");else cb.ok(n);}}).setNegativeButton("Cancelar",null).show();}
 String human(long n){if(n<1024)return n+" B";if(n<1048576)return (n/1024)+" KB";if(n<1073741824)return (n/1048576)+" MB";return (n/1073741824)+" GB";}
 boolean copyFile(File a,File b){try{if(b.exists()){toast("Ya existe "+b.getName()+": no se sobrescribió");return false;}
  if(a.isDirectory()){if(!b.mkdirs())return false;File[] fs=a.listFiles();boolean ok=true;if(fs!=null)for(File f:fs)ok=copyFile(f,new File(b,f.getName()))&&ok;if(ok)toast("Copiado: "+b.getName());return ok;}
  File tmp=new File(b.getParentFile(),b.getName()+".orange-part");
  InputStream in=new FileInputStream(a);OutputStream out=new FileOutputStream(tmp);byte[] buf=new byte[16384];int r;while((r=in.read(buf))>0)out.write(buf,0,r);in.close();out.close();
  if(tmp.length()!=a.length()||!tmp.renameTo(b)){tmp.delete();toast("Copia incompleta: no se tocó el original");return false;}
  toast("Copiado: "+b.getName());return true;}catch(Exception e){toast("Error al copiar: "+e.getMessage());return false;}}
 void deleteRec(File f){if(f.isDirectory()){File[] fs=f.listFiles();if(fs!=null)for(File x:fs)deleteRec(x);}f.delete();}
 void fileMenu(final File f,final File dir){String[] opts={"Abrir","Copiar","Cortar (mover)","Renombrar","Borrar","Compartir"};
  new AlertDialog.Builder(this).setTitle(f.getName()).setItems(opts,new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
   if(w==0)openFile(f);else if(w==1){clip=f;clipCut=false;toast("Copiado, ve a la carpeta y Pegar");files(dir);}
   else if(w==2){clip=f;clipCut=true;toast("Cortado, ve a la carpeta y Pegar");files(dir);}
   else if(w==3)askName("Renombrar",f.getName(),new NameCb(){public void ok(String n){File dst=new File(dir,n);if(dst.exists())toast("Ya existe ese nombre: no se renombró");else if(!f.renameTo(dst))toast("No se pudo renombrar");files(dir);}});
   else if(w==4)new AlertDialog.Builder(MainActivity.this).setTitle("¿Borrar "+f.getName()+"?").setPositiveButton("Borrar",new DialogInterface.OnClickListener(){public void onClick(DialogInterface dd,int ww){deleteRec(f);files(dir);}}).setNegativeButton("Cancelar",null).show();
   else{try{Intent i=new Intent(Intent.ACTION_SEND);i.setType("*/*");i.putExtra(Intent.EXTRA_STREAM,Uri.fromFile(f));startActivity(Intent.createChooser(i,"Compartir")); }catch(Exception e){toast("No se pudo compartir");}}
  }}).show();}
 void openFile(File f){if(f.isDirectory()){files(f);return;}String n=f.getName().toLowerCase(Locale.US);
  if(n.endsWith(".apk"))install(f);
  else if(n.endsWith(".txt")||n.endsWith(".md")||n.endsWith(".log"))readText(f);
  else if(n.endsWith(".mp3")||n.endsWith(".ogg")||n.endsWith(".wav")||n.endsWith(".m4a"))play(f);
  else if(n.endsWith(".jpg")||n.endsWith(".jpeg")||n.endsWith(".png"))viewPhoto(f);
  else{try{Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(Uri.fromFile(f),"*/*");startActivity(i);}catch(Exception e){toast("No hay app para abrirlo");}}}
 void install(File f){try{Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(Uri.fromFile(f),"application/vnd.android.package-archive");i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);}catch(Exception e){toast("No se pudo abrir instalador");}}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 void browser(){browserAt(lastUrl);}
 boolean inBrowser=false;EditText urlBox;String fallbackFor="";boolean inProxy=false;java.util.List<String> proxyStack=new ArrayList<String>();String proxyUrl="";
 void browserAt(String startUrl){if(ProxyReader.isProxyHost(startUrl)){proxyBrowser(startUrl,true);return;}clear("Navegador ligero");inBrowser=true;try{TlsCheck.init(getAssets().open("ca-roots.pem"));}catch(Exception ex){}if(tabs.isEmpty())tabs.add(startUrl);
  LinearLayout broot=new LinearLayout(this);broot.setOrientation(LinearLayout.VERTICAL);broot.setBackgroundColor(BG);
  LinearLayout top=new LinearLayout(this);top.setPadding(8,8,8,4);
  Button back=btn("◀");back.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(web!=null&&web.canGoBack())web.goBack();else show(0);}});
  urlBox=new EditText(this);urlBox.setText(startUrl);urlBox.setTextColor(TX);urlBox.setHint("Dirección o búsqueda…");urlBox.setHintTextColor(MU);urlBox.setBackgroundColor(CARD);urlBox.setTextSize(16);urlBox.setSingleLine(true);urlBox.setPadding(14,10,14,10);
  urlBox.setOnEditorActionListener(new TextView.OnEditorActionListener(){public boolean onEditorAction(TextView v,int a,KeyEvent e){goUrl(urlBox.getText().toString());return true;}});
  Button go=obtn("Ir");go.setOnClickListener(new View.OnClickListener(){public void onClick(View v){goUrl(urlBox.getText().toString());}});
  Button rel=btn("↻");rel.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(web!=null)web.reload();}});
  Button menu=obtn("☰");menu.setOnClickListener(new View.OnClickListener(){public void onClick(View v){browserMenu();}});
  Button exit=btn("✕");exit.setOnClickListener(new View.OnClickListener(){public void onClick(View v){show(0);}});
  top.addView(back,new LinearLayout.LayoutParams(64,72));top.addView(urlBox,new LinearLayout.LayoutParams(0,72,1));
  top.addView(go,new LinearLayout.LayoutParams(76,72));top.addView(rel,new LinearLayout.LayoutParams(64,72));
  top.addView(menu,new LinearLayout.LayoutParams(72,72));top.addView(exit,new LinearLayout.LayoutParams(64,72));
  broot.addView(top);
  LinearLayout trow=new LinearLayout(this);trow.setPadding(8,0,8,4);
  for(int i=0;i<tabs.size();i++){final int k=i;Button tb=btn((k==tabIdx?"● ":"○ ")+(k+1));tb.setOnClickListener(new View.OnClickListener(){public void onClick(View v){tabIdx=k;browserAt(tabs.get(k));}});
   tb.setOnLongClickListener(new View.OnLongClickListener(){public boolean onLongClick(View v){if(tabs.size()>1){tabs.remove(k);tabIdx=0;browserAt(tabs.get(0));}return true;}});trow.addView(tb,new LinearLayout.LayoutParams(0,56,1));}
  Button nt=obtn("＋ Pestaña");nt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(tabs.size()>=5){toast("Máximo 5 pestañas en esta tableta");return;}tabs.add("https://es.m.wikipedia.org");tabIdx=tabs.size()-1;browserAt(tabs.get(tabIdx));}});
  trow.addView(nt,new LinearLayout.LayoutParams(0,56,2));broot.addView(trow);
  prog=tv("",13,OR,true);prog.setPadding(14,0,14,2);broot.addView(prog);
  web=new WebView(this);web.setBackgroundColor(0xFFFFFFFF);web.setLayerType(View.LAYER_TYPE_SOFTWARE,null);
  WebSettings ws=web.getSettings();
  ws.setJavaScriptEnabled(sp.getBoolean("js",true));ws.setDomStorageEnabled(true);ws.setDatabaseEnabled(true);
  ws.setLoadWithOverviewMode(true);ws.setUseWideViewPort(true);
  ws.setBuiltInZoomControls(true);ws.setSupportZoom(true);ws.setDisplayZoomControls(false);
  ws.setLoadsImagesAutomatically(sp.getBoolean("imgs",true));ws.setBlockNetworkImage(!sp.getBoolean("imgs",true));
  ws.setTextZoom(sp.getInt("zoom",100));ws.setCacheMode(WebSettings.LOAD_DEFAULT);
  ws.setAllowFileAccess(true);ws.setAllowContentAccess(true);
  if(sp.getBoolean("desktop",false))ws.setUserAgentString("Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/40 Safari/537.36");
  else ws.setUserAgentString("Mozilla/5.0 (Linux; Android 4.4; SM-T230NU) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/40.0.2214.89 Mobile Safari/537.36");
  web.setWebChromeClient(new WebChromeClient(){public void onProgressChanged(WebView v,int pr){if(prog!=null)prog.setText(pr<100?("Cargando… "+pr+"%"):"✓ Listo");}});
  web.setWebViewClient(new WebViewClient(){
   public void onPageStarted(WebView v,String u,Bitmap f){if(prog!=null)prog.setText("Cargando…");if(urlBox!=null&&u!=null&&!u.startsWith("about:"))urlBox.setText(u);}
   public void onPageFinished(WebView v,String u){if(u==null||u.startsWith("about:"))return;if(urlBox!=null)urlBox.setText(u);lastUrl=u;if(tabIdx<tabs.size())tabs.set(tabIdx,u);addHist(u);checkBlank(v,u);}
   public WebResourceResponse shouldInterceptRequest(WebView v,String u){if(adBlockOn&&AdBlock.isAd(u)){blocked++;return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));}return null;}
   public void onReceivedError(WebView v,int c,String d,String u){if(u!=null&&u.equals(lastUrl))blankFallback(u,"No cargó: "+d);else toast("No cargó un recurso: "+d);}
   public void onReceivedSslError(WebView v,final SslErrorHandler h,android.net.http.SslError e){
     String host=null;try{host=Uri.parse(e.getUrl()).getHost();}catch(Exception ex){}
     final String fh=host;
     if(fh==null){h.cancel();toast("Certificado no válido: página detenida por seguridad");return;}
     new Thread(new Runnable(){public void run(){final boolean ok=TlsCheck.isValid(fh);
       runOnUiThread(new Runnable(){public void run(){if(ok){h.proceed();}else{h.cancel();toast("Certificado no válido para "+fh+": página detenida por seguridad");}}});}}).start();}});
  web.setDownloadListener(new DownloadListener(){public void onDownloadStart(String u,String ua,String cd,String mime,long len){download(u);}});
  broot.addView(web,new LinearLayout.LayoutParams(-1,0,1));
  setContentView(broot);
  web.loadUrl(startUrl);}
 void checkBlank(final WebView v,final String u){
  try{v.evaluateJavascript("(function(){return document.body?document.body.innerText.length:0;})()",new ValueCallback<String>(){public void onReceiveValue(String r){
   int n=0;try{n=Integer.parseInt(r.trim());}catch(Exception e){}
   if(n<25&&web==v)blankFallback(u,"La página llegó en blanco en el motor web de Android 4.4.");}});}catch(Exception e){}}
 void blankFallback(String u,String why){
  if(u==null||u.equals(fallbackFor))return;fallbackFor=u;
  if(u.startsWith("https://")){toast("Abriendo con lector propio…");proxyBrowser(u,true);return;}
  if(web==null)return;
  String html="<html><head><meta name='viewport' content='width=device-width,initial-scale=1'></head>"
   +"<body style='font-family:sans-serif;background:#17120e;color:#fff;padding:24px'>"
   +"<h2 style='color:#ff7a00'>🍊 No se pudo mostrar</h2><p>"+why+"</p><p style='word-break:break-all'>"+u+"</p>"
   +"<p><a style='color:#ffb066;font-size:20px' href='"+u+"'>↻ Reintentar</a></p>"
   +"<p><a style='color:#ffb066;font-size:20px' href='https://lite.duckduckgo.com/lite/'>🔎 Buscador ligero</a></p>"
   +"<p><a style='color:#ffb066;font-size:20px' href='https://es.m.wikipedia.org'>📖 Wikipedia ES</a></p>"
   +"<p>Prueba ☰ → Ajustes: JavaScript sí/no o vista móvil. GitHub y sitios modernos pueden no entrar en Android 4.4; baja APK por Bluetooth o microSD.</p></body></html>";
  web.loadDataWithBaseURL("about:blank",html,"text/html","UTF-8",null);
  if(prog!=null)prog.setText("Página en blanco: opciones abajo");}
 void browserMenu(){
  final String[] opts={"🍊 Lector propio (Wikipedia/buscador)","📖 Modo lectura","⭐ Guardar favorito","🏠 Ir a inicio","🏠 Fijar como inicio","🔎 Buscar en la página","🌐 Sitios ligeros","⭐ Favoritos","🕘 Historial","⚙ Ajustes ligeros","📋 Copiar enlace","↗ Compartir","🌐 Abrir en otro navegador","🧹 Limpiar caché","✕ Salir del navegador"};
  new AlertDialog.Builder(this).setTitle("Navegador").setItems(opts,new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
   if(w==0)proxyBrowser(lastUrl,true);
   else if(w==1)readerMode();
   else if(w==2){String old=sp.getString("favs","");if(!old.contains(lastUrl))sp.edit().putString("favs",old+lastUrl+"\n").apply();toast("Favorito guardado");}
   else if(w==3)openSmart(sp.getString("home","https://es.m.wikipedia.org"));
   else if(w==4){sp.edit().putString("home",lastUrl).apply();toast("Página de inicio guardada");}
   else if(w==5)findInPage();
   else if(w==6)lightSites();
   else if(w==7)pickList(sp.getString("favs",""),"Favoritos");
   else if(w==8)pickList(sp.getString("hist",""),"Historial reciente");
   else if(w==9)browserSettings();
   else if(w==10){android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(ClipData.newPlainText("url",lastUrl));toast("Enlace copiado");}
   else if(w==11){Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,lastUrl);startActivity(Intent.createChooser(i,"Compartir enlace"));}
   else if(w==12){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(lastUrl)));}catch(Exception e){toast("No hay otro navegador");}}
   else if(w==13){if(web!=null){web.clearCache(true);web.clearHistory();}CookieManager.getInstance().removeAllCookie();toast("Caché, historial web y cookies limpios");}
   else show(0);
  }}).show();}
 void findInPage(){final EditText e=new EditText(this);e.setHint("Texto a buscar…");
  new AlertDialog.Builder(this).setTitle("Buscar en la página").setView(e)
   .setPositiveButton("Buscar",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){web.findAllAsync(e.getText().toString());web.findNext(true);}})
   .setNeutralButton("Siguiente",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){web.findNext(true);}})
   .setNegativeButton("Anterior",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){web.findNext(false);}}).show();}
 void lightSites(){final String[][] sites={{"Wikipedia ES","https://es.m.wikipedia.org"},{"Wikipedia EN","https://en.m.wikipedia.org"},{"Buscador ligero","https://lite.duckduckgo.com/lite/"},{"Wikcionario","https://es.m.wiktionary.org"},{"Libros gratis","https://www.gutenberg.org"},{"Noticias BBC Mundo","https://www.bbc.com/mundo"}};
  String[] names=new String[sites.length];for(int i=0;i<sites.length;i++)names[i]=sites[i][0];
  new AlertDialog.Builder(this).setTitle("Sitios ligeros Android 4.4").setItems(names,new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){fallbackFor="";openSmart(sites[w][1]);}}).show();}
 void pickList(String data,String title){final List<String> items=new ArrayList<String>();
  for(String f:data.split("\n"))if(f.length()>3&&items.size()<20)items.add(f);
  if(items.isEmpty()){toast("Nada guardado todavía");return;}
  new AlertDialog.Builder(this).setTitle(title).setItems(items.toArray(new String[0]),new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){fallbackFor="";openSmart(items.get(w));}}).show();}
 void browserSettings(){
  final String[] opts={(adBlockOn?"🛡 Anuncios: bloqueados":"🛡 Anuncios: permitidos"),
   (sp.getBoolean("imgs",true)?"🖼 Imágenes: sí":"🖼 Imágenes: no"),
   (sp.getBoolean("js",true)?"⚙ JavaScript: sí":"⚙ JavaScript: no"),
   (sp.getBoolean("desktop",false)?"🖥 Vista: escritorio":"📱 Vista: móvil"),
   "A− Letra ("+sp.getInt("zoom",100)+"%)","A＋ Letra ("+sp.getInt("zoom",100)+"%)",
   "🛡 Bloqueados en sesión: "+blocked};
  new AlertDialog.Builder(this).setTitle("Ajustes ligeros").setItems(opts,new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
   if(w==0){adBlockOn=!adBlockOn;toast(adBlockOn?"Bloqueador activado":"Bloqueador apagado");browserAt(lastUrl);}
   else if(w==1){sp.edit().putBoolean("imgs",!sp.getBoolean("imgs",true)).apply();browserAt(lastUrl);}
   else if(w==2){sp.edit().putBoolean("js",!sp.getBoolean("js",true)).apply();browserAt(lastUrl);}
   else if(w==3){sp.edit().putBoolean("desktop",!sp.getBoolean("desktop",false)).apply();browserAt(lastUrl);}
   else if(w==4){int z=Math.max(70,sp.getInt("zoom",100)-15);sp.edit().putInt("zoom",z).apply();web.getSettings().setTextZoom(z);toast("Letra "+z+"%");}
   else if(w==5){int z=Math.min(200,sp.getInt("zoom",100)+15);sp.edit().putInt("zoom",z).apply();web.getSettings().setTextZoom(z);toast("Letra "+z+"%");}
  }}).show();}
 public void onBackPressed(){if(inProxy&&!proxyStack.isEmpty()){String prev=proxyStack.remove(proxyStack.size()-1);proxyBrowser(prev,false);}else if(inProxy)show(0);else if(inBrowser&&web!=null&&web.canGoBack())web.goBack();else if(inBrowser)show(0);else super.onBackPressed();}
 void goUrl(String q){fallbackFor="";q=q.trim();if(q.length()==0)return;
  if(q.contains(" ")||!q.contains(".")){try{proxyBrowser("https://lite.duckduckgo.com/lite/?q="+java.net.URLEncoder.encode(q,"UTF-8"),true);}catch(Exception e){}return;}
  if(!q.startsWith("http"))q="https://"+q;openSmart(q);}
 void openSmart(String u){if(ProxyReader.isProxyHost(u))proxyBrowser(u,true);else browserAt(u);}
 void proxyBrowser(final String url,boolean push){
  if(push&&proxyUrl.length()>0&&!proxyUrl.equals(url))proxyStack.add(proxyUrl);
  clear("Lector propio");inBrowser=true;inProxy=true;proxyUrl=url;lastUrl=url;
  if(tabs.isEmpty())tabs.add(url);if(tabIdx<tabs.size())tabs.set(tabIdx,url);addHist(url);
  try{TlsCheck.init(getAssets().open("ca-roots.pem"));}catch(Exception ex){}
  LinearLayout broot=new LinearLayout(this);broot.setOrientation(LinearLayout.VERTICAL);broot.setBackgroundColor(BG);
  LinearLayout top=new LinearLayout(this);top.setPadding(8,8,8,4);
  Button back=btn("◀");back.setOnClickListener(new View.OnClickListener(){public void onClick(View v){onBackPressed();}});
  urlBox=new EditText(this);urlBox.setText(url);urlBox.setTextColor(TX);urlBox.setHint("Dirección o búsqueda…");urlBox.setHintTextColor(MU);urlBox.setBackgroundColor(CARD);urlBox.setTextSize(16);urlBox.setSingleLine(true);urlBox.setPadding(14,10,14,10);
  urlBox.setOnEditorActionListener(new TextView.OnEditorActionListener(){public boolean onEditorAction(TextView v,int a,KeyEvent e){goUrl(urlBox.getText().toString());return true;}});
  Button go=obtn("Ir");go.setOnClickListener(new View.OnClickListener(){public void onClick(View v){goUrl(urlBox.getText().toString());}});
  Button rel=btn("↻");rel.setOnClickListener(new View.OnClickListener(){public void onClick(View v){proxyBrowser(proxyUrl,false);}});
  Button menu=obtn("☰");menu.setOnClickListener(new View.OnClickListener(){public void onClick(View v){browserMenu();}});
  Button exit=btn("✕");exit.setOnClickListener(new View.OnClickListener(){public void onClick(View v){show(0);}});
  top.addView(back,new LinearLayout.LayoutParams(64,72));top.addView(urlBox,new LinearLayout.LayoutParams(0,72,1));
  top.addView(go,new LinearLayout.LayoutParams(76,72));top.addView(rel,new LinearLayout.LayoutParams(64,72));
  top.addView(menu,new LinearLayout.LayoutParams(72,72));top.addView(exit,new LinearLayout.LayoutParams(64,72));
  broot.addView(top);
  prog=tv("🍊 Lector propio: descargando con TLS moderno…",14,OR,true);prog.setPadding(14,2,14,2);broot.addView(prog);
  final LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(20,10,20,24);
  body.addView(tv("Cargando…\n"+url,16,MU,false));
  ScrollView sc=new ScrollView(this);sc.addView(body);broot.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  setContentView(broot);
  new Thread(new Runnable(){public void run(){
   try{final ProxyReader.Page pg=ProxyReader.fetch(url);
    runOnUiThread(new Runnable(){public void run(){
     if(!inProxy||!url.equals(proxyUrl))return;
     proxyUrl=pg.url;lastUrl=pg.url;if(urlBox!=null)urlBox.setText(pg.url);
     if(prog!=null)prog.setText("✓ Lector propio · texto sin anuncios");
     body.removeAllViews();
     if(pg.title.length()>0)body.addView(tv(pg.title,24,TX,true));
     Button fav=btn("⭐ Guardar favorito");fav.setOnClickListener(new View.OnClickListener(){public void onClick(View v){String old=sp.getString("favs","");if(!old.contains(lastUrl))sp.edit().putString("favs",old+lastUrl+"\n").apply();toast("Favorito guardado");}});body.addView(fav);
     String txt=pg.text.length()>0?pg.text:"(La página no dio texto. Prueba un enlace de abajo o busca otra cosa.)";
     final TextView tvv=tv(txt,(int)readerSize,TX,false);tvv.setLineSpacing(6,1.15f);
     LinearLayout rr=new LinearLayout(MainActivity.this);
     Button minus=btn("A-");minus.setOnClickListener(new View.OnClickListener(){public void onClick(View v){readerSize=Math.max(13,readerSize-2);tvv.setTextSize(readerSize);}});
     Button plus=btn("A+");plus.setOnClickListener(new View.OnClickListener(){public void onClick(View v){readerSize=Math.min(34,readerSize+2);tvv.setTextSize(readerSize);}});
     rr.addView(minus,new LinearLayout.LayoutParams(0,64,1));rr.addView(plus,new LinearLayout.LayoutParams(0,64,1));body.addView(rr);
     body.addView(tvv);
     if(!pg.links.isEmpty()){body.addView(tv("Enlaces",20,OR,true));
      for(final String[] lk:pg.links){Button b=btn("🔗 "+lk[0]);b.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
       b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){fallbackFor="";openSmart(lk[1]);}});body.addView(b);}}
    }});
   }catch(final Exception e){
    runOnUiThread(new Runnable(){public void run(){
     if(!inProxy||!url.equals(proxyUrl))return;
     if(prog!=null)prog.setText("No se pudo descargar");
     body.removeAllViews();
     body.addView(tv("🍊 No se pudo mostrar",22,OR,true));
     body.addView(tv("El lector propio no pudo bajar esta página: "+e.getMessage()+"\n\n"+url+"\n\nRevisa WiFi y reintenta. GitHub y sitios modernos pueden seguir sin entrar en Android 4.4; baja APK por Bluetooth o microSD.",17,TX,false));
     Button rt=obtn("↻ Reintentar");rt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){proxyBrowser(url,false);}});body.addView(rt);
     Button wk=btn("📖 Wikipedia ES");wk.setOnClickListener(new View.OnClickListener(){public void onClick(View v){proxyBrowser("https://es.m.wikipedia.org",true);}});body.addView(wk);
     Button sr=btn("🔎 Buscador ligero");sr.setOnClickListener(new View.OnClickListener(){public void onClick(View v){proxyBrowser("https://lite.duckduckgo.com/lite/",true);}});body.addView(sr);
    }});
   }
  }}).start();}

 void addHist(String u){if(u==null||u.startsWith("about:"))return;String h=sp.getString("hist","");StringBuilder sb=new StringBuilder();sb.append(u).append("\n");int n=1;
  for(String f:h.split("\n"))if(f.length()>3&&!f.equals(u)&&n<30){sb.append(f).append("\n");n++;}
  sp.edit().putString("hist",sb.toString()).apply();}
 void download(String u){try{DownloadManager dm=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);
  DownloadManager.Request r=new DownloadManager.Request(Uri.parse(u));r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
  String name=Uri.parse(u).getLastPathSegment();if(name==null||name.length()==0)name="descarga-orange";
  r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,name);r.setTitle(name);dm.enqueue(r);
  toast("⬇ Descargando a Download/"+name);}catch(Exception e){toast("No se pudo descargar: "+e.getMessage());}}
 void readerMode(){if(web==null)return;toast("Extrayendo texto…");
  web.evaluateJavascript("(function(){return document.body?document.body.innerText:'';})()",new ValueCallback<String>(){public void onReceiveValue(String v){
   String t=v==null?"":v;if(t.length()>=2&&t.startsWith("\""))t=t.substring(1,t.length()-1);
   t=t.replace("\\n","\n").replace("\\t"," ").replace("\\\"","\"").replace("\\\\","\\");
   if(t.trim().length()<40){toast("Esta página no dio texto para lectura");return;}
   if(t.length()>60000)t=t.substring(0,60000)+"\n…(texto recortado)";
   final String txt=t,back=lastUrl;clear("Modo lectura");
   Button bb=obtn("◀ Volver a la página");bb.setOnClickListener(new View.OnClickListener(){public void onClick(View vv){browserAt(back);}});content.addView(bb);
   Button sv=btn("💾 Guardar texto en Descargas");sv.setOnClickListener(new View.OnClickListener(){public void onClick(View vv){try{File d=new File(Environment.getExternalStorageDirectory(),"Download");d.mkdirs();FileWriter w=new FileWriter(new File(d,"lectura-orange.txt"));w.write(txt);w.close();toast("Guardado en Download/lectura-orange.txt");}catch(Exception e){toast("No se pudo guardar");}}});content.addView(sv);
   final TextView tvv=tv(txt,(int)readerSize,TX,false);tvv.setLineSpacing(6,1.15f);
   LinearLayout rr=new LinearLayout(MainActivity.this);Button minus=btn("A-");minus.setOnClickListener(new View.OnClickListener(){public void onClick(View vv){readerSize=Math.max(13,readerSize-2);tvv.setTextSize(readerSize);}});
   Button plus=btn("A+");plus.setOnClickListener(new View.OnClickListener(){public void onClick(View vv){readerSize=Math.min(34,readerSize+2);tvv.setTextSize(readerSize);}});
   rr.addView(minus,new LinearLayout.LayoutParams(0,64,1));rr.addView(plus,new LinearLayout.LayoutParams(0,64,1));content.addView(rr);content.addView(tvv);}});}
 List<File> find(File d,String[] ext,int depth){List<File> out=new ArrayList<File>();if(d==null||depth<0)return out;File[] fs=d.listFiles();if(fs==null)return out;
  for(File f:fs){if(out.size()>=400)break;if(f.isDirectory()&&!f.getName().startsWith("."))out.addAll(find(f,ext,depth-1));else{String n=f.getName().toLowerCase(Locale.US);for(String e:ext)if(n.endsWith(e)&&out.size()<400)out.add(f);}}return out;}
 void reader(){clear("Lector");List<File> books=find(Environment.getExternalStorageDirectory(),new String[]{".txt",".md"},3);
  if(books.isEmpty())card("Sin libros .txt","Pasa libros en texto por Bluetooth o microSD a Descargas y vuelve aquí.");
  for(final File f:books){Button b=btn("📖 "+f.getName());b.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){readText(f);}});content.addView(b);}}
 void readText(File f){clear(f.getName());try{BufferedReader r=new BufferedReader(new InputStreamReader(new FileInputStream(f),"UTF-8"));StringBuilder sb=new StringBuilder();String l;int n=0;while((l=r.readLine())!=null&&n<4000){sb.append(l).append("\n");n++;}r.close();
   final TextView t=tv(sb.toString(),(int)readerSize,TX,false);
   LinearLayout rr=new LinearLayout(this);Button minus=btn("A-");minus.setOnClickListener(new View.OnClickListener(){public void onClick(View v){readerSize=Math.max(13,readerSize-2);t.setTextSize(readerSize);}});
   Button plus=btn("A+");plus.setOnClickListener(new View.OnClickListener(){public void onClick(View v){readerSize=Math.min(34,readerSize+2);t.setTextSize(readerSize);}});
   rr.addView(minus,new LinearLayout.LayoutParams(0,64,1));rr.addView(plus,new LinearLayout.LayoutParams(0,64,1));content.addView(rr);t.setLineSpacing(6,1.15f);content.addView(t);}catch(Exception e){content.addView(tv("No se pudo leer: "+e.getMessage(),17,MU,false));}}
 void music(){clear("Música");songs=find(Environment.getExternalStorageDirectory(),new String[]{".mp3",".ogg",".wav",".m4a"},3);
  LinearLayout row=new LinearLayout(this);Button pause=obtn("⏯ Pausa / Seguir");pause.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(mp!=null){if(mp.isPlaying())mp.pause();else mp.start();}}});
  Button next=btn("⏭ Siguiente");next.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(!songs.isEmpty())play(songs.get((songIdx+1)%songs.size()));}});
  row.addView(pause,new LinearLayout.LayoutParams(0,64,1));row.addView(next,new LinearLayout.LayoutParams(0,64,1));content.addView(row);
  if(songs.isEmpty())card("Sin música","Pasa MP3 por Bluetooth o microSD.");
  for(int i=0;i<songs.size();i++){final File f=songs.get(i);Button b=btn("🎵 "+f.getName());b.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){play(f);}});content.addView(b);}}
 void play(File f){try{if(mp!=null){mp.stop();mp.release();}mp=new MediaPlayer();mp.setDataSource(f.getAbsolutePath());mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener(){public void onCompletion(MediaPlayer m){if(songs.size()>1)play(songs.get((songIdx+1)%songs.size()));}});mp.prepare();mp.start();songIdx=songs.indexOf(f);toast("▶ "+f.getName());}catch(Exception e){toast("No se pudo reproducir");}}
 void photos(){clear("Fotos");List<File> pics=find(Environment.getExternalStorageDirectory(),new String[]{".jpg",".jpeg",".png"},3);
  if(pics.isEmpty())card("Sin fotos","Pasa fotos por Bluetooth o microSD.");
  int shown=0;for(final File f:pics){if(shown>=60){content.addView(tv("Mostrando 60 de "+pics.size()+" fotos (tableta ligera). Busca el resto en Archivos.",15,MU,false));break;}shown++;try{Bitmap bm=decodeSampled(f,640);if(bm==null)continue;ImageView iv=new ImageView(this);iv.setImageBitmap(Bitmap.createScaledBitmap(bm,640,Math.max(200,640*bm.getHeight()/Math.max(1,bm.getWidth())),true));iv.setAdjustViewBounds(true);
   iv.setOnClickListener(new View.OnClickListener(){public void onClick(View v){viewPhoto(f);}});content.addView(iv);content.addView(tv(f.getName(),14,MU,false));}catch(Exception e){}}}
 Bitmap decodeSampled(File f,int max){BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeFile(f.getAbsolutePath(),o);int s=1;while(o.outWidth/s>max*2||o.outHeight/s>max*2)s*=2;BitmapFactory.Options o2=new BitmapFactory.Options();o2.inSampleSize=s;return BitmapFactory.decodeFile(f.getAbsolutePath(),o2);}
 void viewPhoto(File f){clear(f.getName());Bitmap bm=decodeSampled(f,1280);ImageView iv=new ImageView(this);iv.setImageBitmap(bm);iv.setAdjustViewBounds(true);content.addView(iv);}
 void notes(){clear("Notas");note=new EditText(this);note.setText(sp.getString("note",""));note.setTextColor(TX);note.setBackgroundColor(CARD);note.setTextSize(19);note.setGravity(Gravity.TOP);note.setMinLines(12);content.addView(note);
  Button save=obtn("💾 Guardar nota");save.setOnClickListener(new View.OnClickListener(){public void onClick(View v){sp.edit().putString("note",note.getText().toString()).apply();toast("Guardada");}});content.addView(save);
  Button exp=btn("⬇ Exportar nota a Descargas");exp.setOnClickListener(new View.OnClickListener(){public void onClick(View v){try{File d=new File(Environment.getExternalStorageDirectory(),"Download");d.mkdirs();FileWriter w=new FileWriter(new File(d,"nota-orange.txt"));w.write(note.getText().toString());w.close();toast("Guardada en Download/nota-orange.txt");}catch(Exception e){toast("No se pudo exportar");}}});content.addView(exp);}
 void games(){clear("Juegos sencillos");String[] g={"🐍 Serpiente","🧱 Rompebloques","👾 Invasores","🧠 Memoria","🔢 2048 mini"};
  for(int i=0;i<g.length;i++){final int k=i;Button b=obtn(g[i]);b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){startGame(k);}});content.addView(b);}
  card("Sin conexión","Juegos propios ligeros, botones grandes para tableta.");}
 void arcade(){clear("Arcade Lite");card("Arcade propio ligero","En Android 4.4 no metemos núcleo pesado ni ROMs. Trae rompebloques e invasores estilo arcade, controles táctiles grandes.");
  Button a=obtn("🧱 Rompebloques arcade");a.setOnClickListener(new View.OnClickListener(){public void onClick(View v){startGame(1);}});content.addView(a);
  Button b=obtn("👾 Invasores arcade");b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){startGame(2);}});content.addView(b);
  card("Tus ZIP arcade","Guárdalos en Archivos. Para emulación real en esta tableta conviene aFBA/FBA4droid viejo aparte; aquí no se incluyen ROMs ni BIOS.");}
 void apks(){clear("Instalar APK");List<File> list=find(Environment.getExternalStorageDirectory(),new String[]{".apk"},3);
  card("Cómo pasar APK sin gestor","Bluetooth: en tu teléfono comparte el APK a la tableta y acepta; queda en Bluetooth/Descargas.\nMicroSD: copia desde teléfono con adaptador y mete la tarjeta.\nLuego vuelve aquí y toca el APK.");
  if(list.isEmpty())card("Sin APK encontrados","Revisa Descargas y Bluetooth en Archivos.");
  for(final File f:list){Button b=btn("📦 "+f.getName());b.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){install(f);}});content.addView(b);}}
 void credits(){clear("Créditos");card("Orange Retro Tab v"+APP_VERSION,"Hecho para Brandon · zakponeck\nvargvikernes05@gmail.com\nAndroid 4.4+ · sin cuentas · sin ROMs/BIOS");
  Button cu=obtn("🔄 Buscar actualización");cu.setOnClickListener(new View.OnClickListener(){public void onClick(View v){checkUpdates(true);}});content.addView(cu);
  card("Actualizaciones","Al abrir la app se comprueba sola en GitHub (máximo cada 6 horas). Si hay versión nueva aparece «Actualización encontrada» con botón Descargar. Sin cuenta y sin Play Store.");}
 void checkUpdates(final boolean manual){
  long last=sp.getLong("upd_last",0);
  if(!manual&&System.currentTimeMillis()-last<6L*60*60*1000)return;
  if(manual)toast("Buscando actualización…");
  new Thread(new Runnable(){public void run(){
   String ver="",url="",notes="";long size=0;Exception err=null;
   try{TlsCheck.init(getAssets().open("ca-roots.pem"));
    javax.net.ssl.HttpsURLConnection c=TlsCheck.open(UPDATE_API);
    c.setRequestProperty("Accept","application/vnd.github+json");
    c.setRequestProperty("User-Agent","OrangeRetroTab/"+APP_VERSION);
    int code=c.getResponseCode();
    if(code!=200)throw new IOException("GitHub respondió "+code);
    BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"));
    StringBuilder sb=new StringBuilder();String l;while((l=r.readLine())!=null)sb.append(l);r.close();
    JSONObject j=new JSONObject(sb.toString());
    String tag=j.optString("tag_name","");ver=UpdateUtil.clean(tag);
    notes=j.optString("body","");if(notes.length()>700)notes=notes.substring(0,700)+"…";
    JSONArray assets=j.optJSONArray("assets");
    if(assets!=null)for(int i=0;i<assets.length();i++){JSONObject a=assets.getJSONObject(i);
     String an=a.optString("name","");String au=a.optString("browser_download_url","");if(an.startsWith("Orange-Retro-Tab-")&&an.endsWith(".apk")&&au.startsWith("https://github.com/zakponeck/orange-retro-tab44/releases/download/")){url=au;size=a.optLong("size",0);break;}}
    if(url.length()==0&&tag.length()>0)url="https://github.com/zakponeck/orange-retro-tab44/releases/download/"+tag+"/Orange-Retro-Tab-"+tag+".apk";
   }catch(Exception e){err=e;
    // Respaldo sin API (la API gratis limita por IP): la pagina de ultima
    // version redirige a /releases/tag/vX y de ahi sale la version.
    try{TlsCheck.init(getAssets().open("ca-roots.pem"));
     javax.net.ssl.HttpsURLConnection c=TlsCheck.open("https://github.com/zakponeck/orange-retro-tab44/releases/latest");
     c.setRequestProperty("User-Agent","OrangeRetroTab/"+APP_VERSION);
     int code=c.getResponseCode();String loc=c.getHeaderField("Location");c.disconnect();
     if(loc!=null&&loc.contains("/releases/tag/")){
      String tag=loc.substring(loc.indexOf("/releases/tag/")+14);
      int q=tag.indexOf('?');if(q>=0)tag=tag.substring(0,q);
      ver=UpdateUtil.clean(tag);
      url="https://github.com/zakponeck/orange-retro-tab44/releases/download/"+tag+"/Orange-Retro-Tab-"+tag+".apk";
      notes="Hay una versión nueva lista para descargar.";err=null;
     }else throw new IOException("GitHub respondió "+code);
    }catch(Exception e2){err=e2;}
   }
   if(err!=null){
    if(manual){final Exception fe=err;runOnUiThread(new Runnable(){public void run(){
     new AlertDialog.Builder(MainActivity.this).setTitle("No se pudo comprobar")
      .setMessage("Revisa el WiFi e inténtalo otra vez.\n\nDetalle: "+fe.getMessage()).setPositiveButton("OK",null).show();}});}
    return;}
   final String fver=ver,furl=url,fnotes=notes;final long fsize=size;
   sp.edit().putLong("upd_last",System.currentTimeMillis()).apply();
   runOnUiThread(new Runnable(){public void run(){
    if(UpdateUtil.isNewer(fver,APP_VERSION)){
     sp.edit().putString("upd_ver",fver).putString("upd_url",furl).putLong("upd_size",fsize).apply();
     new AlertDialog.Builder(MainActivity.this).setTitle("🍊 Actualización encontrada")
      .setMessage("Nueva versión v"+fver+" (tienes v"+APP_VERSION+").\n\n"+fnotes+"\n\nSe descarga aquí mismo y se abre el instalador. Conserva tus favoritos y notas.")
      .setPositiveButton("⬇ Descargar",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){downloadUpdate();}})
      .setNegativeButton("Después",null).show();
    }else{
     sp.edit().remove("upd_ver").remove("upd_url").apply();
     if(manual)new AlertDialog.Builder(MainActivity.this).setTitle("✓ Ya estás al día")
      .setMessage("Tienes la última versión: v"+APP_VERSION+".").setPositiveButton("OK",null).show();
    }}});}}).start();}
 void downloadUpdate(){
  final String url=sp.getString("upd_url",""),ver=UpdateUtil.clean(sp.getString("upd_ver",""));
  if(url.length()==0){checkUpdates(true);return;}
  final ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
  bar.setMax(100);bar.setPadding(40,30,40,10);
  final AlertDialog dlg=new AlertDialog.Builder(this).setTitle("⬇ Descargando v"+ver)
   .setMessage("No cierres la app…").setView(bar).setCancelable(false).show();
  new Thread(new Runnable(){public void run(){
   try{TlsCheck.init(getAssets().open("ca-roots.pem"));
    String u=url;InputStream in=null;long total=sp.getLong("upd_size",0);
    for(int hop=0;hop<6;hop++){
     javax.net.ssl.HttpsURLConnection c=TlsCheck.open(u);
     c.setRequestProperty("User-Agent","OrangeRetroTab/"+APP_VERSION);
     int code=c.getResponseCode();
     if(code==301||code==302||code==303||code==307||code==308){
      String loc=c.getHeaderField("Location");c.disconnect();
      if(loc==null)throw new IOException("Redirección sin destino");
      u=loc;continue;}
     if(code!=200)throw new IOException("Descarga respondió "+code);
     if(c.getContentLength()>0)total=c.getContentLength();
     in=c.getInputStream();break;}
    if(in==null)throw new IOException("No se pudo abrir la descarga");
    File dir=new File(Environment.getExternalStorageDirectory(),"Download");dir.mkdirs();
    final File out=new File(dir,"Orange-Retro-Tab-v"+ver+".apk");
    final File part=new File(dir,"Orange-Retro-Tab-v"+ver+".apk.orange-part");
    FileOutputStream fos=new FileOutputStream(part);
    byte[] buf=new byte[16384];int r;long done=0;int lastPct=-1;
    while((r=in.read(buf))>0){fos.write(buf,0,r);done+=r;
     if(total>0){final int pct=(int)(done*100/total);
      if(pct!=lastPct){lastPct=pct;runOnUiThread(new Runnable(){public void run(){bar.setProgress(pct);}});}}}
    fos.close();in.close();
    if(part.length()<10000||(total>0&&part.length()!=total)){long got=part.length();part.delete();throw new IOException("El APK bajó incompleto ("+got+" de "+total+" bytes)");}
    if(out.exists())out.delete();
    if(!part.renameTo(out)){part.delete();throw new IOException("No se pudo guardar el APK en Download");}
    runOnUiThread(new Runnable(){public void run(){dlg.dismiss();
     toast("Descargado en Download/"+out.getName());install(out);}});
   }catch(final Exception e){
    runOnUiThread(new Runnable(){public void run(){dlg.dismiss();
     new AlertDialog.Builder(MainActivity.this).setTitle("No se pudo descargar")
      .setMessage("Revisa el WiFi e inténtalo otra vez, o pasa el APK por Bluetooth/microSD.\n\nDetalle: "+e.getMessage())
      .setPositiveButton("OK",null).show();}});
   }}}).start();}
 void startGame(int k){clear("Juego");gv=new GameView(this,k);content.addView(gv,new LinearLayout.LayoutParams(-1,900));
  LinearLayout row=new LinearLayout(this);String[] bs={"◀","▲","▼","▶","●"};
  for(int i=0;i<bs.length;i++){final int d=i;Button b=obtn(bs[i]);b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){gv.input(d);}});row.addView(b,new LinearLayout.LayoutParams(0,80,1));}
  content.addView(row);content.addView(tv("Toca la pantalla o usa botones grandes.",15,MU,false));}
 class GameView extends View{int mode,score=0,tick=0;Handler h=new Handler();boolean run=true;
  int sx=5,sy=5,dx=1,dy=0,fx=10,fy=8;List<Point> snake=new ArrayList<Point>();
  float bx=300,by=400,vx=7,vy=-7,px=300;boolean[] bricks=new boolean[40];
  float ship=300;List<Point> shots=new ArrayList<Point>(),foes=new ArrayList<Point>();
  int[] mem=new int[16];int first=-1;boolean[] open=new boolean[16];
  int[][] grid=new int[4][4];
  GameView(Context c,int m){super(c);mode=m;setBackgroundColor(0xFF100C08);snake.add(new Point(5,5));snake.add(new Point(4,5));snake.add(new Point(3,5));
   Arrays.fill(bricks,true);for(int i=0;i<12;i++)foes.add(new Point(60+i*55,70));
   int[] vals={1,1,2,2,3,3,4,4,5,5,6,6,7,7,8,8};List<Integer> l=new ArrayList<Integer>();for(int v:vals)l.add(v);Collections.shuffle(l);for(int i=0;i<16;i++)mem[i]=l.get(i);
   grid[0][0]=2;grid[1][1]=2;loop();}
  void loop(){h.postDelayed(new Runnable(){public void run(){if(run){step();invalidate();loop();}}},mode==0?180:33);}
  void input(int d){if(mode==0){if(d==0&&dx!=1){dx=-1;dy=0;}if(d==3&&dx!=-1){dx=1;dy=0;}if(d==1&&dy!=1){dx=0;dy=-1;}if(d==2&&dy!=-1){dx=0;dy=1;}}
   if(mode==1){if(d==0)px-=60;if(d==3)px+=60;}
   if(mode==2){if(d==0)ship-=50;if(d==3)ship+=50;if(d==4)shots.add(new Point((int)ship,760));}
   if(mode==4){move2048(d);}invalidate();}
  void move2048(int d){boolean moved=false;for(int i=0;i<4;i++){List<Integer> line=new ArrayList<Integer>();
    for(int j=0;j<4;j++){int v=d==0?grid[i][j]:d==3?grid[i][3-j]:d==1?grid[j][i]:grid[3-j][i];if(v!=0)line.add(v);}
    List<Integer> out=new ArrayList<Integer>();for(int j=0;j<line.size();j++){if(j+1<line.size()&&line.get(j).equals(line.get(j+1))){out.add(line.get(j)*2);score+=line.get(j)*2;j++;}else out.add(line.get(j));}
    while(out.size()<4)out.add(0);
    for(int j=0;j<4;j++){int v=out.get(j);if(d==0){if(grid[i][j]!=v)moved=true;grid[i][j]=v;}else if(d==3){if(grid[i][3-j]!=v)moved=true;grid[i][3-j]=v;}else if(d==1){if(grid[j][i]!=v)moved=true;grid[j][i]=v;}else{if(grid[3-j][i]!=v)moved=true;grid[3-j][i]=v;}}}
   if(moved){List<Point> empty=new ArrayList<Point>();for(int i=0;i<4;i++)for(int j=0;j<4;j++)if(grid[i][j]==0)empty.add(new Point(i,j));
    if(!empty.isEmpty()){Point p=empty.get(new Random().nextInt(empty.size()));grid[p.x][p.y]=2;}}}
  void step(){tick++;
   if(mode==0){Point head=new Point(snake.get(0).x+dx,snake.get(0).y+dy);if(head.x<0||head.y<0||head.x>19||head.y>19){score=0;snake.clear();snake.add(new Point(5,5));dx=1;dy=0;return;}
    snake.add(0,head);if(head.x==fx&&head.y==fy){score+=10;fx=new Random().nextInt(20);fy=new Random().nextInt(20);}else snake.remove(snake.size()-1);}
   if(mode==1){bx+=vx;by+=vy;if(bx<20||bx>getWidth()-20)vx=-vx;if(by<20)vy=-vy;if(by>800&&Math.abs(bx-px)<110)vy=-Math.abs(vy);
    if(by>880){by=400;score=Math.max(0,score-5);}
    for(int i=0;i<40;i++)if(bricks[i]){int col=i%8,row=i/8;float x=30+col*88,y=60+row*42;if(bx>x&&bx<x+80&&by>y&&by<y+34){bricks[i]=false;vy=-vy;score+=10;}}}
   if(mode==2){for(Point s:shots)s.y-=14;for(Point f:foes){f.x+=(tick%80<40?1:-1);if(tick%90==0)f.y+=18;}
    Iterator<Point> it=shots.iterator();while(it.hasNext()){Point s=it.next();Iterator<Point> fi=foes.iterator();while(fi.hasNext()){Point f=fi.next();if(Math.abs(s.x-f.x)<28&&Math.abs(s.y-f.y)<28){fi.remove();it.remove();score+=20;break;}}}}}
  public boolean onTouchEvent(MotionEvent e){if(e.getAction()==MotionEvent.ACTION_DOWN){float x=e.getX(),y=e.getY();
    if(mode==1)px=x;if(mode==2){ship=x;shots.add(new Point((int)x,760));}
    if(mode==3){int col=(int)(x/(getWidth()/4f)),row=(int)((y-80)/180);if(row>=0&&row<4&&col>=0&&col<4){int idx=row*4+col;if(!open[idx]){open[idx]=true;if(first==-1)first=idx;else{if(mem[first]==mem[idx])score+=20;else{final int a=first,b=idx;h.postDelayed(new Runnable(){public void run(){open[a]=false;open[b]=false;invalidate();}},600);}first=-1;}}}}
    if(mode==0){if(Math.abs(x-getWidth()/2)>Math.abs(y-450))input(x<getWidth()/2?0:3);else input(y<450?1:2);}}
   invalidate();return true;}
  protected void onDraw(Canvas c){super.onDraw(c);Paint p=new Paint();p.setAntiAlias(true);p.setColor(TX);p.setTextSize(34);c.drawText("Puntos: "+score,24,44,p);
   if(mode==0){p.setColor(0xFFFF5252);c.drawCircle(40+fx*36,80+fy*36,16,p);p.setColor(0xFF69F0AE);for(Point s:snake)c.drawRect(24+s.x*36,64+s.y*36,56+s.x*36,96+s.y*36,p);}
   if(mode==1){for(int i=0;i<40;i++)if(bricks[i]){p.setColor(Color.HSVToColor(new float[]{i*9%360,0.8f,1f}));int col=i%8,row=i/8;c.drawRect(30+col*88,60+row*42,110+col*88,94+row*42,p);}
    p.setColor(TX);c.drawCircle(bx,by,16,p);p.setColor(OR);c.drawRect(px-110,800,px+110,830,p);}
   if(mode==2){p.setColor(0xFF69F0AE);for(Point f:foes)c.drawRect(f.x-24,f.y-18,f.x+24,f.y+18,p);p.setColor(0xFFFFFF00);for(Point s:shots)c.drawRect(s.x-4,s.y-18,s.x+4,s.y+18,p);
    p.setColor(OR);Path path=new Path();path.moveTo(ship,740);path.lineTo(ship-42,810);path.lineTo(ship+42,810);path.close();c.drawPath(path,p);}
   if(mode==3){for(int i=0;i<16;i++){int col=i%4,row=i/4;float x=30+col*(getWidth()-60)/4f,y=80+row*180;p.setColor(open[i]?OR:CARD);c.drawRect(x,y,x+(getWidth()-90)/4f,y+150,p);
     p.setColor(TX);p.setTextSize(54);c.drawText(open[i]?String.valueOf(mem[i]):"?",x+55,y+95,p);}}
   if(mode==4){for(int i=0;i<4;i++)for(int j=0;j<4;j++){float x=40+j*170,y=90+i*170;p.setColor(grid[i][j]==0?CARD:OR);c.drawRect(x,y,x+150,y+150,p);
     p.setColor(TX);p.setTextSize(48);if(grid[i][j]>0)c.drawText(String.valueOf(grid[i][j]),x+42,y+92,p);}}}}
}
