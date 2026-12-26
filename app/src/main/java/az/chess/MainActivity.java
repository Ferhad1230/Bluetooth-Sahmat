package az.chess;
import android.Manifest;
import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.bluetooth.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
 BluetoothAdapter bt;
 volatile BluetoothSocket socket;
 volatile BluetoothServerSocket server;
 volatile int generation=0;
 Chess game=new Chess(), shown=game;
 Dama dama=new Dama(), shownD=dama;
 boolean isDama=false, chosenDama=false, local=false;
 boolean turn(){return isDama?dama.white:game.white;}
 boolean legal(int a,int z){return isDama?dama.legal(a,z):game.legal(a,z);}
 boolean own(int i){boolean side=local?turn():myWhite;return isDama?dama.side(dama.b[i],side):game.side(game.b[i],side);}
 String result(){return isDama?dama.result():game.result();}
 void applyMove(int a,int z){if(isDama){dama.apply(a,z);dama.record();}else{game.apply(a,z);game.record();}}
 void selectMode(boolean d){
  if(connected||pending||local)return;
  chosenDama=d;isDama=d;game=new Chess();dama=new Dama();moves.clear();review=false;selected=-1;status="Bluetooth ilə "+(d?"dama":"şahmat");render();
 }
 ArrayList<Integer> moves=new ArrayList<>();
 boolean myWhite=true,connected=false,pending=false,review=false;
 int selected=-1,cursor=0;
 String status="Bluetooth ilə şahmat";
 LinearLayout root,controls,card,nav,selector;
 TextView heading,sub;
 Board board;
 int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 int cream=0xfff5e9d0, muted=0xffd1b99c, green=0xff80b43f;
 GradientDrawable rounded(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 void bold(TextView t){t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);}
 LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 @Override public void onCreate(Bundle b){super.onCreate(b);bt=BluetoothAdapter.getDefaultAdapter();show();}
 boolean allowed(){return Build.VERSION.SDK_INT<31||checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED;}
 boolean canCancelDiscovery(){return Build.VERSION.SDK_INT<31||checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN)==PackageManager.PERMISSION_GRANTED;}
 void ready(Runnable a){
  if(bt==null){toast("Bu cihazda Bluetooth yoxdur");return;}
  if(!allowed()||!canCancelDiscovery()){
   requestPermissions(Build.VERSION.SDK_INT>=31?new String[]{Manifest.permission.BLUETOOTH_CONNECT,Manifest.permission.BLUETOOTH_SCAN}:new String[]{Manifest.permission.BLUETOOTH_CONNECT},1);return;
  }
  if(!bt.isEnabled()){startActivityForResult(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE),2);return;}a.run();
 }
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(allowed())toast("Davam etmək üçün düyməni yenidən basın");else toast("Bluetooth icazəsi lazımdır");}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==2&&c==RESULT_OK)toast("Davam etmək üçün düyməni yenidən basın");}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 void show(){
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackground(new Wood());
  root=vertical();scroll.addView(root);setContentView(scroll);
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(16),dp(12),dp(16),dp(12));bar.setBackgroundColor(0xff2c211b);root.addView(bar);
  TextView icon=label("♞",30,cream);bar.addView(icon);
  heading=label("Şahmat və Dama",22,0xfffaf4e9);bold(heading);heading.setPadding(dp(10),0,0,0);bar.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
  TextView rev=label("▤",26,cream);rev.setContentDescription("Gedişlərə bax");rev.setPadding(dp(12),0,dp(4),0);bar.addView(rev);
  rev.setOnClickListener(v->{if(moves.isEmpty()){toast("Hələ gediş yoxdur");return;}review=!review;cursor=moves.size();selected=-1;render();});
  selector=new LinearLayout(this);selector.setPadding(dp(14),dp(10),dp(14),0);root.addView(selector);
  card=vertical();LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(dp(14),dp(14),dp(14),dp(14));root.addView(card,cp);
  board=new Board();root.addView(board,-1,-2);
  nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);nav.setPadding(dp(12),dp(14),dp(12),dp(4));root.addView(nav);
  controls=vertical();controls.setPadding(dp(14),dp(8),dp(14),dp(18));root.addView(controls);render();
 }
 void action(LinearLayout parent,String s,int color,Runnable r){
  TextView b=label(s,16,0xffffffff);bold(b);b.setGravity(Gravity.CENTER);b.setBackground(rounded(color,12));b.setPadding(dp(14),dp(12),dp(14),dp(12));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(4),0,dp(4));parent.addView(b,p);b.setOnClickListener(v->r.run());
 }
 String square(int i){return ""+(char)('a'+i%8)+(8-i/8);}
 String moveText(int m,Chess state){int a=m/64,z=m%64;char p=Character.toUpperCase(state.b[a]);return (p=='P'?"":String.valueOf(p))+" "+square(a)+" → "+square(z);}
 void render(){
  shown=game;shownD=dama;
  if(review){
   if(isDama){shownD=new Dama();for(int j=0;j<cursor&&j<moves.size();j++){int m=moves.get(j);shownD.apply(m/64,m%64);shownD.record();}}
   else{shown=new Chess();for(int j=0;j<cursor&&j<moves.size();j++){int m=moves.get(j);shown.apply(m/64,m%64);shown.record();}}
  }
  heading.setText(isDama?"Bluetooth Dama":"Şahmat və Dama");
  card.removeAllViews();LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);card.addView(line);
  TextView avatar=label("♞",32,cream);avatar.setGravity(Gravity.CENTER);avatar.setBackground(rounded(0xff684a36,28));line.addView(avatar,dp(50),dp(50));
  LinearLayout bubble=vertical();bubble.setBackground(rounded(0xfff6f1e8,16));bubble.setPadding(dp(14),dp(10),dp(14),dp(10));
  LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-2,1);bp.leftMargin=dp(10);line.addView(bubble,bp);
  String headline=review?"Gedişlərə baxış":local?"Eyni telefonda oyun":connected?"Oyun": (isDama?"Dama masası":"Şahmat masası");
  TextView h=label(headline,17,0xff302820);bold(h);bubble.addView(h);
  String detail=status;
  if(review){if(cursor==0)detail="Başlanğıc mövqe";else if(isDama){int m=moves.get(cursor-1);detail=square(m/64)+" → "+square(m%64);}else{Chess prev=new Chess();for(int j=0;j<cursor-1;j++){int m=moves.get(j);prev.apply(m/64,m%64);}detail=moveText(moves.get(cursor-1),prev);}}
  else if(connected)detail=(myWhite?"Siz ağsınız":"Siz qarasınız")+" · "+status;
  TextView d=label(detail,15,0xff53483c);d.setPadding(0,dp(3),0,0);bubble.addView(d);
  selector.removeAllViews();selector.setVisibility(connected||pending||local?View.GONE:View.VISIBLE);
  if(!connected&&!pending&&!local){
   for(int j=0;j<2;j++){
    final boolean chooseD=j==1;
    TextView b=label(chooseD?"Dama":"Şahmat",17,0xffffffff);bold(b);b.setGravity(Gravity.CENTER);
    b.setPadding(dp(10),dp(10),dp(10),dp(10));b.setBackground(rounded(chooseD==chosenDama?green:0xff514032,10));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),0,dp(3),0);selector.addView(b,lp);
    b.setOnClickListener(v->selectMode(chooseD));
   }
  }
  board.invalidate();nav.removeAllViews();controls.removeAllViews();
  if(review){
   navButton("‹",()->{if(cursor>0)cursor--;render();});
   TextView n=label(cursor+" / "+moves.size(),18,cream);n.setGravity(Gravity.CENTER);nav.addView(n,new LinearLayout.LayoutParams(0,-2,1));
   navButton("›",()->{if(cursor<moves.size())cursor++;render();});
   action(controls,"Oyuna qayıt",green,()->{review=false;render();});
  }else{
   TextView n=label(local||connected?(turn()?"Ağların növbəsi":"Qaraların növbəsi"):"İnternetsiz • Bluetooth",15,muted);nav.addView(n);
   if(local){
    if(!moves.isEmpty())action(controls,"Gedişlərə bax",green,()->{review=true;cursor=moves.size();render();});
    action(controls,"Oyunu bitir",0xff70523c,()->stop());
   }else if(!connected){
    action(controls,"Eyni telefonda oyna",green,()->startLocal());
    action(controls,"Oyun yarat — ağ",green,()->ready(()->host()));
    action(controls,"Oyuna qoşul — qara",0xff70523c,()->ready(()->choose()));
    action(controls,"Bluetooth ayarları",0xff514032,()->startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)));
    if(pending)action(controls,"Gözləməni dayandır",0xff70523c,()->stop());
   }else{
    if(!moves.isEmpty())action(controls,"Gedişlərə bax",green,()->{review=true;cursor=moves.size();render();});
    action(controls,"Oyundan çıx",0xff70523c,()->stop());
   }
  }
 }
 void navButton(String s,Runnable r){TextView b=label(s,30,cream);b.setGravity(Gravity.CENTER);b.setBackground(rounded(0xff654833,10));nav.addView(b,dp(46),dp(42));b.setOnClickListener(v->r.run());}
 class Wood extends Drawable{
  Paint p=new Paint(1);
  public void draw(Canvas c){Rect b=getBounds();p.setColor(0xff422e23);c.drawRect(b,p);Random rng=new Random(42);for(int i=0;i<1600;i++){float y=b.top+rng.nextFloat()*b.height(),x=b.left+rng.nextFloat()*b.width();p.setColor(i%2==0?0x123b1d0e:0x12c6a47c);c.drawLine(x,y,x+dp(18)+rng.nextFloat()*dp(120),y+1,p);}}
  public void setAlpha(int a){} public void setColorFilter(ColorFilter f){} public int getOpacity(){return -1;}
 }
 class Board extends View{
  Paint p=new Paint(1);float cell;
  String symbols="KQRBNPkqrbnp";String[] glyph={"♚","♛","♜","♝","♞","♟","♚","♛","♜","♝","♞","♟"};
  Board(){super(MainActivity.this);}
  protected void onMeasure(int w,int h){int s=MeasureSpec.getSize(w);setMeasuredDimension(s,s);}
  int index(int r,int col){return connected&&!myWhite?63-(r*8+col):r*8+col;}
  protected void onDraw(Canvas c){
   cell=getWidth()/8f;int last=review?(cursor>0?moves.get(cursor-1):-1):(moves.isEmpty()?-1:moves.get(moves.size()-1));
   for(int r=0;r<8;r++)for(int col=0;col<8;col++){
    int idx=index(r,col);float x=col*cell,y=r*cell;boolean light=(r+col)%2==0;
    int base=light?0xffedc697:0xffb96b38;
    p.setColor(base);c.drawRect(x,y,x+cell,y+cell,p);
    c.save();c.clipRect(x,y,x+cell,y+cell);Random rng=new Random(idx+98);
    for(int k=0;k<22;k++){float yy=y+rng.nextFloat()*cell;p.setColor(k%2==0?0x145d3318:0x20fff0c5);p.setStrokeWidth(0.6f+rng.nextFloat()*1.3f);c.drawLine(x,yy,x+cell,yy+2,p);}c.restore();
    if(idx==selected||(last>=0&&(idx==last/64||idx==last%64))){p.setColor(idx==selected?0x99e5c04a:0x88f6d44d);c.drawRect(x,y,x+cell,y+cell,p);}
    if(selected>=0&&!review&&legal(selected,idx)){p.setColor(0x88544421);c.drawCircle(x+cell/2,y+cell/2,cell*.11f,p);}
    char piece=isDama?shownD.b[idx]:shown.b[idx];int g=isDama?-1:symbols.indexOf(piece);
    if(isDama&&piece!='.'){
     boolean lightPiece=piece=='w'||piece=='W';boolean king=piece=='W'||piece=='B';
     float cx=x+cell/2,cy=y+cell/2,rad=cell*.39f;
     p.setColor(0xff49301e);c.drawCircle(cx,cy+cell*.035f,rad,p);
     p.setShader(new RadialGradient(cx-rad*.35f,cy-rad*.4f,rad*1.8f,lightPiece?0xffffebc4:0xff89603d,lightPiece?0xffd2a66e:0xff4b2e1c,Shader.TileMode.CLAMP));
     p.setColor(0xffffffff);c.drawCircle(cx,cy,rad,p);p.setShader(null);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(cell*.025f);p.setColor(lightPiece?0xffac8050:0xffa57a50);
     c.drawCircle(cx,cy,rad*.78f,p);c.drawCircle(cx,cy,rad*.60f,p);p.setStyle(Paint.Style.FILL);
     if(king){p.setTextAlign(Paint.Align.CENTER);p.setTextSize(cell*.40f);p.setColor(lightPiece?0xff76502e:0xffffd799);c.drawText("♛",cx,cy-(p.ascent()+p.descent())/2,p);}
    }
    if(g>=0){boolean white=Character.isUpperCase(piece);p.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));p.setTextAlign(Paint.Align.CENTER);p.setTextSize(cell*.80f);float yy=y+cell/2-(p.ascent()+p.descent())/2;
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(cell*.035f);p.setColor(0xff261a13);c.drawText(glyph[g],x+cell/2,yy,p);
     p.setStyle(Paint.Style.FILL);p.setColor(white?0xffffedc8:0xff292018);c.drawText(glyph[g],x+cell/2,yy,p);
    }
    p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.LEFT);p.setTextSize(cell*.19f);p.setColor(light?0xff8b4b2c:0xffffdfb0);
    if(col==0)c.drawText(""+(8-idx/8),x+2,y+cell*.19f,p);
    if(r==7){p.setTextAlign(Paint.Align.RIGHT);c.drawText(""+(char)('a'+idx%8),x+cell-2,y+cell-2,p);}
   }
  }
  public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()==android.view.MotionEvent.ACTION_UP&&cell>0){int col=Math.min(7,Math.max(0,(int)(e.getX()/cell))),r=Math.min(7,Math.max(0,(int)(e.getY()/cell)));tap(index(r,col));}return true;}
 }
 void startLocal(){
  stop();local=true;isDama=chosenDama;game=new Chess();dama=new Dama();moves.clear();review=false;selected=-1;
  status="Ağların növbəsi";render();
 }
 void tap(int i){
  if(review||(!local&&(!connected||turn()!=myWhite))||!result().isEmpty())return;
  if(selected>=0&&legal(selected,i)){
   int a=selected;try{if(!local){DataOutputStream out=new DataOutputStream(socket.getOutputStream());out.writeInt(a*64+i);out.flush();}
    moves.add(a*64+i);applyMove(a,i);selected=isDama?dama.chain:-1;updateStatus();render();
   }catch(IOException e){stop();}
  }else{selected=isDama&&dama.chain>=0?dama.chain:(own(i)?i:-1);render();}
 }
 void updateStatus(){String res=result();status=!res.isEmpty()?res:(isDama?(dama.chain>=0?"Vurmağa davam edin":"Oyun davam edir"):(game.check(game.white)?"Şah!":"Oyun davam edir"));}
 static final UUID ID=UUID.fromString("d872bf06-3d75-4e28-9c70-818a9b157047");
 void host(){
  stop();isDama=chosenDama;myWhite=true;pending=true;status="Rəqibin qoşulması gözlənilir";render();int gen=generation;
  new Thread(()->{try{
   BluetoothServerSocket ss=bt.listenUsingRfcommWithServiceRecord("Bluetooth Chess",ID);
   if(gen!=generation){ss.close();return;}server=ss;
   runOnUiThread(()->{if(gen==generation){status="Hazırdır. Digər telefonda bu cihazı seçin: "+bt.getName();render();}});
   BluetoothSocket s=ss.accept();ss.close();attach(s,gen);
  }catch(Exception e){
   runOnUiThread(()->{
    if(gen!=generation)return;
    stop();status="Oyun yaradıla bilmədi";render();
    new AlertDialog.Builder(this).setTitle("Bluetooth server xətası")
     .setMessage(e.getClass().getSimpleName()+": "+e.getMessage())
     .setPositiveButton("Bağla",null).show();
   });
  }}).start();
 }
 void choose(){
  Set<BluetoothDevice> set=bt.getBondedDevices();List<BluetoothDevice> list=new ArrayList<>(set);
  if(list.isEmpty()){new AlertDialog.Builder(this).setMessage("Əvvəl telefonları Bluetooth ayarlarında cütləşdirin. Digər telefonda oyun yarat düyməsini basın.").setPositiveButton("Ayarlar",(d,w)->startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS))).setNegativeButton("Bağla",null).show();return;}
  String[] names=new String[list.size()];for(int i=0;i<names.length;i++)names[i]=list.get(i).getName()+"\n"+list.get(i).getAddress();
  new AlertDialog.Builder(this).setTitle("Cütləşdirilmiş telefon").setItems(names,(d,w)->join(list.get(w))).setNegativeButton("Bağla",null).show();
 }
 void join(BluetoothDevice d){
  stop();myWhite=false;pending=true;status="Qoşulur…";render();int gen=generation;
  new Thread(()->{
   Exception error=null;
   for(int attempt=0;attempt<2&&gen==generation;attempt++){
    BluetoothSocket s=null;
    try{
     if(canCancelDiscovery())bt.cancelDiscovery();
     s=d.createRfcommSocketToServiceRecord(ID);
     if(gen!=generation){s.close();return;}
     socket=s;
     final BluetoothSocket current=s;
     new Handler(Looper.getMainLooper()).postDelayed(()->{
      if(gen==generation&&pending&&socket==current){
       try{current.close();}catch(IOException ignored){}
      }
     },15000);
     s.connect();
     attach(s,gen);return;
    }catch(Exception e){
     error=e;
     if(s!=null)try{s.close();}catch(IOException ignored){}
     if(socket==s)socket=null;
     if(attempt==0)try{Thread.sleep(700);}catch(InterruptedException ignored){return;}
    }
   }
   final Exception cause=error;
   runOnUiThread(()->{
    if(gen!=generation)return;
    stop();status="Qoşulma alınmadı";render();
    new AlertDialog.Builder(this).setTitle("Bluetooth bağlantısı alınmadı")
     .setMessage("Hər iki telefonda tətbiqi açın. Telefonları Bluetooth ayarlarında cütləşdirin. Əvvəl ağ tərəfdə Oyun yarat, sonra qara tərəfdə Oyuna qoşul seçin.\n\nXəta: "+(cause==null?"Vaxt bitdi":cause.getClass().getSimpleName()+": "+cause.getMessage()))
     .setPositiveButton("Bağla",null).show();
   });
  }).start();
 }
 void attach(BluetoothSocket s,int gen){
  final boolean host=myWhite;
  final boolean hostMode=isDama;
  new Thread(()->{
   try{
    DataInputStream in=new DataInputStream(s.getInputStream());
    if(host){DataOutputStream out=new DataOutputStream(s.getOutputStream());out.writeInt(hostMode?4097:4096);out.flush();}
    int mode=host?(hostMode?4097:4096):in.readInt();
    if(mode!=4096&&mode!=4097)throw new IOException("Uyğun olmayan oyun versiyası");
    runOnUiThread(()->{
     if(gen!=generation){try{s.close();}catch(IOException ignored){}return;}
     socket=s;isDama=mode==4097;chosenDama=isDama;connected=true;pending=false;
     game=new Chess();dama=new Dama();moves.clear();review=false;cursor=0;selected=-1;updateStatus();render();
    });
    while(true){
     int m=in.readInt();
     runOnUiThread(()->{
      if(gen!=generation)return;
      int a=m/64,z=m%64;
      if(m<0||m>=4096||turn()==myWhite||!result().isEmpty()||!legal(a,z)){stop();status="Gediş uyğun deyil";render();return;}
      moves.add(m);applyMove(a,z);selected=isDama?dama.chain:-1;updateStatus();render();
     });
    }
   }catch(Exception e){failed(gen);}
  }).start();
 }
 void failed(int gen){runOnUiThread(()->{if(gen==generation){stop();status="Bağlantı kəsildi və ya alınmadı";render();}});}
 void stop(){
  generation++;connected=false;pending=false;local=false;review=false;selected=-1;
  try{if(socket!=null)socket.close();}catch(Exception ignored){}socket=null;
  try{if(server!=null)server.close();}catch(Exception ignored){}server=null;
  game=new Chess();dama=new Dama();status="Bluetooth ilə "+(isDama?"dama":"şahmat");if(root!=null)render();
 }
 @Override protected void onDestroy(){stop();super.onDestroy();}
}
