package games.whistle.circle;
import android.app.Activity;
import android.media.*;
import android.os.*;
import android.view.*;
import android.graphics.*;
public class Main extends Activity {
 Board b;
 int pending;
 public void onRequestPermissionsResult(int id,String[] names,int[] results){
 if(id==7&&results.length>0&&results[0]==0)b.launch(pending);
 else {b.msg="Allow microphone access in Settings to score.";b.invalidate();}
 }
 public void onCreate(Bundle s){super.onCreate(s);getWindow().addFlags(128);b=new Board();setContentView(b);}
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)getWindow().getDecorView().setSystemUiVisibility(5894);}
 public void onBackPressed(){if(b.previewing)b.stopPreview();else if(b.live)b.stop();else super.onBackPressed();}
 protected void onPause(){super.onPause();if(b!=null)b.stop();}
 class Board extends View{
 final String[] titles=Carols.names;
 String[] songs=Carols.easy;
 boolean hard,dragging,previewing;
 volatile int playToken;
 volatile float progress;
 int queued=-1,octave=6;
 final int[] colors={0xffff557f,0xffff913f,0xffffdf38,0xffa2ff41,0xff29ffc0,0xff36deff,0xff92a4ff,0xffff76ed};
 final int ink=0xff080c28,white=0xffffffff,mint=0xff41ffda,muted=0xffb8cbff;
 Paint p=new Paint(3);
 int pick=1,song=-1,speed=100,remaining=0;
 boolean live;
 long start;
 float h,scale,top;
 Board(){super(Main.this);loadScale(getPreferences(0).getInt("scale",0));p.setTextAlign(Paint.Align.CENTER);}
 void label(Canvas c,String t,float x,float y,float size,int col,boolean bold){
 p.setStyle(Paint.Style.FILL);p.setColor(col);p.setTextSize(size);p.setFakeBoldText(bold);c.drawText(t,x,y-(p.ascent()+p.descent())/2,p);}
 final RectF rect=new RectF();
 final Paint sky=new Paint(3);
 final Shader aurora=new LinearGradient(-180,-60,180,650,new int[]{0xff36146b,0xff121537,0xff090e28,0xff093b54},null,Shader.TileMode.CLAMP);
 final Shader haze=new RadialGradient(0,0,206,0x634144cf,0x00113166,Shader.TileMode.CLAMP);
 final Shader gloss=new LinearGradient(0,0,0,1,new int[]{0x44ffffff,0x04ffffff,0x28000934},null,Shader.TileMode.CLAMP);
 int tint(int color,int alpha){return (color&0xffffff)|(Math.min(255,Math.max(0,alpha))<<24);}
 void line(Canvas c,float x,float y,float xx,float yy,int col,float width){
  p.setStyle(Paint.Style.STROKE);p.setColor(col);p.setStrokeWidth(width);c.drawLine(x,y,xx,yy,p);
 }
 void halo(Canvas c,float x,float y,float r,int col){
  for(int k=3;k>0;k--)dot(c,x,y,r*(1+k*.24f),tint(col,15+(3-k)*13),0);
 }
 void glint(Canvas c,float x,float y,float size,int col){
  line(c,x-size,y,x+size,y,col,1.2f);line(c,x,y-size*1.4f,x,y+size*1.4f,col,1.2f);
  dot(c,x,y,size*.4f,col,0);
 }
 void background(Canvas c,float time){
  sky.setShader(aurora);c.drawPaint(sky);
  c.save();c.translate(0,live&&!tuning?303:92);sky.setShader(haze);c.drawCircle(0,0,206,sky);c.restore();
  for(int i=1;i<=93;i++){
   float x=(i*137%359)-179,y=(i*97+time*(4+i%7))%(h+20)-top-10;
   int col=tint(i%3==0?mint:white,(int)(105+70*Math.sin(i+time*2)));
   if(i%9==0)glint(c,x,y,2.8f,col);else dot(c,x,y,.5f+(i%4)*.22f,col,0);
  }
 }
 void box(Canvas c,float x,float y,float w,float ht,int color){
  float rad=Math.min(13,ht*.35f);
  rect.set(x-w/2,y-ht/2,x+w/2,y+ht/2);
  p.setStyle(Paint.Style.FILL);p.setColor(color);c.drawRoundRect(rect,rad,rad,p);
  if(ht<12)return;
  c.save();c.translate(x,y-ht/2);c.scale(1,ht);sky.setShader(gloss);
  c.drawRoundRect(-w/2,0,w/2,1,rad,rad/ht,sky);c.restore();
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.15f);p.setColor(color==panel?0x605a8efc:0x94ffffff);c.drawRoundRect(rect,rad,rad,p);
 }
 void gem(Canvas c,float x,float y,float r,int col){
  dot(c,x,y,r+1.8f,ink,0);dot(c,x,y,r,col,0);
  dot(c,x,y,r-1,0xb0ffffff,1.3f);
  dot(c,x-r*.36f,y-r*.48f,r*.19f,0x9affffff,0);
 }
 void dot(Canvas c,float x,float y,float r,int col,float stroke){
 p.setStyle(stroke==0?Paint.Style.FILL:Paint.Style.STROKE);p.setStrokeWidth(stroke);p.setColor(col);c.drawCircle(x,y,r,p);}
 float[] tune=Score.defaults();
 volatile int session;
 boolean tuning,ready;
 int slot=-1,saved=-1,phase,scaleId;
 boolean dropdown;
 float[] reference=Tuning.defaults(0);
 final Tuning stable=new Tuning();
 String notice="";
 double hz,tick,travel;
 String msg="";
 Score score;
 final int panel=0xff1c2554,gold=0xffffd343,fire=0xffff5a22;
 void request(int mode){
 stopPreview();pending=mode;msg="";
 if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0)
 requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},7);
 else launch(mode);
 }
 void launch(int mode){
 live=true;tuning=mode==2;ready=false;slot=-1;hz=0;
 if(tuning){cancelCalibration();dropdown=false;ready=true;invalidate();return;}
 song=choose();
 if(pick==0){remaining&=~(1<<song);queued=-1;}
 tick=Carols.tick(song,speed);
 travel=Math.max(1450,tick*6);
 score=new Score(songs[song],tick);
 startMic(false);
 }
 int choose(){
  if(pick>0)return pick-1;
  if(queued>=0)return queued;
  int all=(1<<songs.length)-1;
  if(remaining==0)remaining=all;
  do{queued=(int)(Math.random()*songs.length);}while((remaining&(1<<queued))==0||(queued==song&&remaining==all));
  return queued;
 }
 void stopPreview(){
  playToken++;previewing=false;progress=0;
 }
 void preview(){
  stopPreview();msg="";
  final int token=playToken;
  int id=choose();
  final Carols.Voice voice=new Carols.Voice(songs[id],Carols.tick(id,speed),octave);
  previewing=true;
  new Thread("Carol preview"){
   public void run(){
    AudioTrack output=null;
    boolean failed=false;
    try{
     int min=AudioTrack.getMinBufferSize(Carols.RATE,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT);
     output=new AudioTrack(AudioManager.STREAM_MUSIC,Carols.RATE,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min,4096),AudioTrack.MODE_STREAM);
     if(token!=playToken)return;
     output.play();
     short[] buf=new short[512];
     while(token==playToken&&voice.pos<voice.frames){
      int n=voice.fill(buf);
      for(int k=0;k<n&&token==playToken;){
       int m=output.write(buf,k,n-k,AudioTrack.WRITE_NON_BLOCKING);
       if(m<0)throw new IllegalStateException();
       if(m==0)SystemClock.sleep(5);
       k+=m;
      }
      if(token==playToken)progress=output.getPlaybackHeadPosition()/(float)voice.frames;
     }
     long cutoff=SystemClock.elapsedRealtime()+2500;
     while(token==playToken&&output.getPlaybackHeadPosition()<voice.frames&&SystemClock.elapsedRealtime()<cutoff)SystemClock.sleep(10);
    }catch(Exception e){failed=true;}
    finally{
     if(output!=null){try{output.pause();output.flush();}catch(Exception ignored){}output.release();}
     final boolean error=failed;
     post(new Runnable(){public void run(){if(token==playToken){stopPreview();if(error)msg="Preview unavailable. Tap to retry.";}}});
    }
   }
  }.start();
 }
 void octaveStep(int delta){
  cancelCalibration();
  octave=Math.max(4,Math.min(7,octave+delta));
  getPreferences(0).edit().putInt("octave"+scaleId,octave).apply();loadScale(scaleId);
 }
 void loadScale(int id){
  octave=getPreferences(0).getInt("octave"+id,Tuning.base(id));
  scaleId=id;reference=Tuning.defaults(id,octave);tune=reference.clone();
  for(int i=0;i<8;i++)tune[i]=getPreferences(0).getFloat(Tuning.key(id,octave,i),reference[i]);
 }
 void cancelCalibration(){
  session++;slot=-1;saved=-1;hz=0;phase=0;stable.clear();notice="";
 }
 void resetScale(){
  cancelCalibration();
  android.content.SharedPreferences.Editor e=getPreferences(0).edit();
  for(int i=0;i<8;i++)e.remove(Tuning.key(scaleId,octave,i));
  e.apply();loadScale(scaleId);notice="Defaults restored";
 }
 void calibrate(int i){
  boolean same=slot==i;
  cancelCalibration();if(same)return;
  slot=i;phase=1;hz=reference[i];final int token=session;
  final float target=reference[i];
  new Thread("Reference"){
   public void run(){
    AudioTrack sound=null;
    try{
     short[] data=Tuning.tone(target);
     sound=new AudioTrack(AudioManager.STREAM_MUSIC,44100,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,data.length*2,AudioTrack.MODE_STATIC);
     if(sound.write(data,0,data.length)!=data.length)throw new IllegalStateException();
     if(session!=token)return;
     sound.play();
     long until=SystemClock.elapsedRealtime()+2200;
     while(session==token&&sound.getPlaybackHeadPosition()<data.length){
      if(SystemClock.elapsedRealtime()>until)throw new IllegalStateException();
      SystemClock.sleep(8);
     }
    }catch(Exception e){
     post(new Runnable(){public void run(){if(token==session){cancelCalibration();notice="Tone unavailable. Tap to retry.";}}});return;
    }finally{if(sound!=null){try{sound.pause();}catch(Exception ignored){}sound.release();}}
    if(session!=token)return;
    SystemClock.sleep(150);
    post(new Runnable(){public void run(){if(token==session){phase=2;hz=0;startMic(true);}}});
   }
  }.start();
 }
 void startMic(final boolean calibrating){
 final int token=++session;

 final Whistles detector=calibrating?null:new Whistles(tune);
 new Thread("Pitch"){
 public void run(){
 AudioRecord mic=null;
 try{
 int size=AudioRecord.getMinBufferSize(44100,16,2);
 mic=new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,44100,16,2,Math.max(8192,size*2));
 mic.startRecording();
 int hop=calibrating?1024:Whistles.STEP;
 short[] buf=new short[calibrating?1024:Whistles.SIZE];
 while(session==token){
 int n=buf.length-hop;
 if(n>0)System.arraycopy(buf,hop,buf,0,n);
 while(n<buf.length){int m=mic.read(buf,n,buf.length-n);if(m<=0)throw new IllegalStateException();n+=m;}
 // Timestamp at the center of the analysis window, including one confirmation hop.
 final long stamp=SystemClock.elapsedRealtime()-(calibrating?32:90);
 final double f=calibrating?Score.pitch(buf):0;
 final int bits=calibrating?0:detector.process(buf);
 post(new Runnable(){public void run(){if(session==token)listen(stamp,f,bits);}});
 }
 }catch(Exception e){post(new Runnable(){public void run(){if(session==token){Board.this.stop();msg="Mic unavailable. Close other audio apps and retry.";}}});}
 finally{if(mic!=null)mic.release();}
 }}.start();invalidate();
 }
 void listen(long stamp,double f,int bits){
 if(!ready){ready=true;start=stamp+4000;}
 hz=f;
 if(tuning){
 if(slot>=0&&phase==2){
  float measured=stable.accept(f);
  if(measured>0){
   int i=slot;
   tune[i]=measured;getPreferences(0).edit().putFloat(Tuning.key(scaleId,octave,i),measured).apply();
   cancelCalibration();saved=i;
  }
 }
 }else score.listen(stamp-start,bits,tick);
 }
 void stop(){stopPreview();dragging=false;cancelCalibration();dropdown=false;live=false;ready=false;invalidate();}
 void button(Canvas c,String s,float x,int y,int w,int ht,boolean selected){
 box(c,x,y,w,ht,selected?mint:panel);label(c,s,x,y,s.length()>18?15:14,selected?ink:white,true);
 }
 void fit(Canvas c,String s,float x,float y,int col){
  p.setTextSize(14);p.setFakeBoldText(true);
  label(c,s,x,y,14*Math.min(1,129/p.measureText(s)),col,true);
 }
 void menu(Canvas c){
  float time=(SystemClock.elapsedRealtime()%60000)/1000f;
  for(int i=0;i<16;i++){
   float x=(i-7.5f)*8,ht=3+(float)(4+4*Math.sin(time*4+i*.98));
   line(c,x,17-ht/2,x,17+ht/2,colors[i/2],4.5f);
  }
  label(c,"WHISTLE CIRCLE",0,46,27,0xff903aff,true);
  label(c,"WHISTLE CIRCLE",0,43,27,white,true);
  for(int i=1;i<titles.length;i++){
   float x=i%2==1?-82:82,y=89+47*((i-1)/2);
   boolean chosen=pick==i;
   int col=colors[(i+4)%8];
   box(c,x,y,157,41,chosen?col:panel);
   if(chosen){rect.inset(-2,-2);p.setStyle(Paint.Style.STROKE);p.setColor(white);p.setStrokeWidth(1.6f);c.drawRoundRect(rect,15,15,p);}
   String title=titles[i];int split=-1;
   if(title.length()>17){
    split=title.indexOf(' ',title.length()/2-3);
    if(split<0)split=title.lastIndexOf(' ');
   }
   int fg=chosen?ink:white;
   if(split<0)fit(c,title,x,y,fg);
   else{
    fit(c,title.substring(0,split),x,y-8,fg);
    fit(c,title.substring(split+1),x,y+8,fg);
   }
   if(!chosen)line(c,x-70,y-7,x-70,y+7,col,2.4f);
  }
  button(c,"Mystery shuffle",0,326,320,41,pick==0);
  int bpm=Carols.tempo[pick>0?pick-1:queued>=0?queued:0];
  label(c,"TEMPO",-126,370,12,muted,true);
  label(c,speed+"%",0,370,17,gold,true);
  label(c,pick==0&&queued<0?"":Math.round(bpm*speed/100f)+" BPM",116,370,12,muted,true);
  float knob=(speed-100)*3.6f;
  line(c,-144,398,144,398,panel,8);line(c,-144,398,knob,398,mint,7);
  for(int i=-2;i<=2;i++)dot(c,i*72,398,2.5f,white,0);
  halo(c,knob,398,10,mint);gem(c,knob,398,11,white);
  button(c,"Easy",-82,446,155,44,!hard);button(c,"Hard",82,446,155,44,hard);
  button(c,"Setup and tune",0,499,320,44,false);
  String mode=Tuning.scales[scaleId]+(scaleId==0?"   /   "+shiftText():"   /   C"+octave+" – C"+(octave+1));
  label(c,msg.length()>0?msg:mode,0,541,12,muted,true);
  button(c,previewing?"Stop preview":"Preview",-82,588,155,53,previewing);
  if(previewing)line(c,-149,607,-149+134*progress,607,ink,3);
  box(c,82,588,155,53,gold);label(c,"PLAY",82,588,20,ink,true);
  postInvalidateOnAnimation();
 }
 String shiftText(){int d=octave-6;return d==0?"Original":(d>0?"+":"")+d+" oct";}
 void tuner(Canvas c){
  label(c,"SETUP AND TUNE",0,28,18,white,true);
  box(c,-67,76,186,52,panel);
  label(c,Tuning.scales[scaleId],-78,76,15,white,true);
  line(c,0,73,6,79,mint,2);line(c,6,79,12,73,mint,2);
  for(int sign=-1;sign<=1;sign+=2){
   int x=97+sign*44;
   int col=(sign<0&&octave==4||sign>0&&octave==7)?0xff656c8f:mint;
   box(c,x,76,39,52,panel);
   line(c,x-8,76+sign*4,x,76-sign*4,col,3);
   line(c,x,76-sign*4,x+8,76+sign*4,col,3);
  }
  label(c,"OCT",97,66,10,muted,true);
  label(c,scaleId==0?(octave>6?"+":"")+(octave-6):""+octave,97,84,15,white,true);
  String prompt=phase==1?"Reference tone   •   Wait to blow":phase==2?"Blow now   •   Hold a steady note":"Tap a whistle. Listen, then blow.";
  label(c,prompt,0,126,15,phase==2?mint:gold,true);
  for(int i=0;i<8;i++){
   int x=i%2==0?-82:82,y=174+64*(i/2);
   boolean sel=slot==i;
   box(c,x,y,154,56,sel?colors[i]:panel);
   gem(c,x-51,y,17,colors[i]);label(c,""+(i+1),x-51,y,18,ink,true);
   String name=scaleId==0?"#"+(i+1):Tuning.note(i,octave);
   if(tune[i]!=reference[i])name+=" (tuned)";
   label(c,name,x+14,y-10,13,sel?ink:colors[i],true);
   label(c,Math.round(tune[i]*10)/10.0+" Hz",x+14,y+10,14,sel?ink:white,true);
   if(saved==i)glint(c,x+65,y+9,4,mint);
  }
  int color=slot>=0?colors[slot]:mint;
  double t=SystemClock.elapsedRealtime()/1000.;
  for(int i=-23;i<=23;i++){
   double pitch=hz>0?Math.log(hz/235.)/Math.log(2):0;
   double peak=Math.exp(-Math.pow((i+23-10*pitch)/5.,2));
   float ht=hz<=0?2:(float)(3+(4+20*peak)*(.67+.33*Math.cos(t*(7+pitch*3)-i*(.35+.17*pitch))));
   line(c,i*6.3f,438-ht,i*6.3f,438+ht,peak>.5&&hz>0?white:color,3.8f);
  }
  String readout=phase==1?"Playing "+Math.round(hz*10)/10.0+" Hz":phase==2?(hz>0?Math.round(hz*10)/10.0+" Hz":"Listening…"):saved>=0?"Saved #"+(saved+1)+"   •   "+Math.round(tune[saved]*10)/10.0+" Hz":notice.length()>0?notice:"Ready";
  label(c,readout,0,488,readout.length()>23?15:21,color,true);
  if(phase==2){
   box(c,0,517,270,6,panel);
   float w=270*stable.count/16f;if(w>0)box(c,-135+w/2,517,w,6,mint);
  }
  label(c,slot>=0?"Tap the same whistle to cancel.":"Saved separately for each scale and octave.",0,541,13,muted,false);
  button(c,"Reset defaults",-81,590,152,52,false);button(c,"Done",81,590,152,52,true);
  if(dropdown){
   box(c,0,156,322,104,ink);
   for(int k=0;k<2;k++)button(c,Tuning.scales[k],0,131+k*50,310,45,scaleId==k);
  }
 }
 Path flame=new Path();
 void tongue(Canvas c,float x,float y,float w,float height,float sway,int color){
 flame.rewind();flame.moveTo(x-w,y);flame.cubicTo(x-w,y-height*.65f,x+sway,y-height*.5f,x+sway,y-height);
 flame.cubicTo(x+sway+w*.3f,y-height*.4f,x+w,y-height*.6f,x+w,y);
 flame.close();p.setStyle(Paint.Style.FILL);p.setColor(color);c.drawPath(flame,p);
 }
 void blaze(Canvas c,float y,float time,int id,float size){
 float a=time*10+id*37,b=(float)Math.sin(a),d=(float)Math.cos(a*1.71);
 float ht=size*(1.95f+b*.63f+d*.36f);
 float spark=(time*1.7f+id*.618f)%1;if(spark<0)spark++;
 dot(c,d*5,y-ht-15*spark,1.8f*(1-spark),gold,0);
 tongue(c,0,y,size*1.28f,ht*1.22f,d*size,0x70ff2950);
 tongue(c,0,y,size,ht,d*size*.72f,0xffff5320);
 tongue(c,0,y,size*.64f,ht*.77f,d*size*.5f,0xffffb321);
 tongue(c,0,y,size*.37f,ht*.45f,b*size*.28f,0xfffff1a2);
 }
 final Path wave=new Path(),crown=new Path();
 void drawCrown(Canvas c,float x,float y){
  c.save();c.translate(x,y);c.scale(1.26f,1.26f);halo(c,0,0,10,gold);
  crown.rewind();crown.moveTo(-10,-6);crown.lineTo(-5,-2);crown.lineTo(0,-9);
  crown.lineTo(5,-2);crown.lineTo(10,-6);crown.lineTo(8,5);crown.lineTo(-8,5);crown.close();
  p.setStyle(Paint.Style.FILL);p.setColor(gold);c.drawPath(crown,p);
  p.setStrokeWidth(2);c.drawLine(-8,8,8,8,p);c.restore();
 }
 void results(Canvas c){
  int mask=score.winners(),n=Integer.bitCount(mask);
  label(c,titles[song+1],0,27,titles[song+1].length()>29?16:18,white,true);
  label(c,score.hits+" / "+score.count+" notes hit",0,64,28,mint,true);
  label(c,Math.round(100f*score.hits/score.count)+"% hit     •     Best streak  "+score.best,0,94,15,muted,false);
  box(c,0,136,318,50,0xff56346a);
  if(n==0)label(c,"No hits this round",0,136,17,gold,true);
  else{
   drawCrown(c,-130,136);glint(c,130,128,5,gold);glint(c,141,143,3,white);
   String names="";
   for(int i=0;i<8;i++)if((mask&(1<<i))!=0)names+=(names.length()>0?" · ":"")+(i+1);
   label(c,n==1?"Winner   •   Whistle "+names:"Winners   "+names,12,136,n>4?13:18,gold,true);
  }
  label(c,"WHISTLE",-112,186,11,muted,true);
  label(c,"HITS",-7,186,11,muted,true);
  label(c,"AVG. ERROR",102,186,11,muted,true);
  for(int i=0;i<8;i++){
   int y=216+i*39;boolean win=(mask&(1<<i))!=0;
   box(c,0,y,318,35,win?0xff56346a:panel);
   gem(c,-119,y,14,colors[i]);label(c,""+(i+1),-119,y,16,ink,true);
   if(win)drawCrown(c,-83,y);
   label(c,score.total[i]==0?"—":score.scored[i]+" / "+score.total[i],-7,y,16,white,true);
   label(c,score.scored[i]==0?"—":Math.round(score.mean(i)*10)/10.0+" ms",102,y,15,win?gold:muted,true);
  }
  label(c,"Lowest average timing error on hits wins.",0,535,13,muted,false);
  button(c,"Play again",-81,589,154,52,true);button(c,"Menu",81,589,154,52,false);
 }
 void wiggle(Canvas c,float r,float end,float sec,int color){
  wave.rewind();wave.moveTo(0,-r);
  float length=r-end;
  for(int k=1;k<=48;k++){
   float u=k/48f;
   float x=(float)(Math.min(6.8,length*.24)*Math.sin(u*Math.PI)*Math.sin(u*length*.17-sec*22));
   wave.lineTo(x,-r+u*length);
  }
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(24);p.setColor(tint(color,70));c.drawPath(wave,p);p.setStrokeWidth(15);p.setColor(color);c.drawPath(wave,p);
  p.setStrokeWidth(3);p.setColor(white);c.drawPath(wave,p);
 }
 final int[] feedback={0,0xffff354c,0xff80caff,0xff55ffc3,0xffffcc36};
 final String[] verdict={"","MISS","GOOD","GREAT","PERFECT!"};
 final Path star=new Path();
 void hitEffect(Canvas c,int grade,float f){
  int col=feedback[grade];
  int alpha=(int)(255*Math.min(1,(1-f)*1.6f));
  int bright=(alpha<<24)|(col&0xffffff);
  dot(c,0,-119,24+18*f,((alpha/3)<<24)|(col&0xffffff),0);
  dot(c,0,-119,15+29*f,bright,3.4f);
  dot(c,0,-119,16-4*f,bright,0);
  if(grade==1){
   p.setColor((alpha<<24)|0xffffff);p.setStrokeWidth(3);
   c.drawLine(-5,-124,5,-114,p);c.drawLine(5,-124,-5,-114,p);
  }
  for(int q=0;q<12;q++){
   double angle=q*Math.PI/6+.13;
   float x=(float)Math.cos(angle),y=(float)Math.sin(angle);
   float d=15+f*(q%2==0?34:23);
   line(c,x*d,-119+y*d,x*(d+10*(1-f)),-119+y*(d+10*(1-f)),bright,2.5f);
  }
  if(grade!=4)return;
  for(int k=0;k<22;k++){
   double a=k*2.39996+.25*f;
   float dist=14+(28+k%4*7)*f;
   float size=(float)((4+k%5)*Math.sqrt(1-f)*(.8+.35*Math.sin(k+16*f)));
   c.save();c.translate((float)Math.cos(a)*dist,-119+(float)Math.sin(a)*dist);
   c.rotate(50*f+k*19);
   star.rewind();star.moveTo(0,-size*1.4f);
   star.lineTo(size*.24f,-size*.24f);star.lineTo(size,0);star.lineTo(size*.24f,size*.24f);
   star.lineTo(0,size*1.4f);star.lineTo(-size*.24f,size*.24f);star.lineTo(-size,0);
   star.lineTo(-size*.24f,-size*.24f);star.close();
   p.setStyle(Paint.Style.FILL);p.setColor(k%3==0?(alpha<<24)|0xfffbd6:bright);
   c.drawPath(star,p);c.restore();
  }
 }
 boolean repeat(int j){
  return j>0&&score.lane[j]==score.lane[j-1]&&Math.abs(score.at[j]-score.at[j-1]-score.len[j-1])<.01;
 }
 void arrows(Canvas c,float y,float size,int col){
  for(int k=-1;k<=1;k+=2){
   float h=y+k*size*.39f;
   line(c,-size*.73f,h+size*.26f,0,h-size*.26f,col,2.3f);
   line(c,0,h-size*.26f,size*.73f,h+size*.26f,col,2.3f);
  }
 }
 void repeatHead(Canvas c,float r,float sec,float dt,boolean nearest){
  float phase=(float)(.5+.5*Math.cos(17*sec));
  float radius=Math.min(12,6+r*.073f);
  float pulse=radius+3+phase*2;
  dot(c,0,-r,pulse+2,ink,0);
  dot(c,0,-r,pulse,gold,2.6f);
  dot(c,0,-r,radius,white,0);
  dot(c,0,-r,radius-1.8f,ink,0);
  arrows(c,-r,radius*.8f,white);
  if(nearest&&dt<Math.min(650,tick*1.65)){
   float gap=19+Math.max(0,dt)*.021f;
   for(int side=-1;side<=1;side+=2){
    float x=side*gap;
    line(c,x+side*7,-126,x,-119,ink,6);line(c,x,-119,x+side*7,-112,ink,6);
    line(c,x+side*7,-126,x,-119,gold,3.4f);line(c,x,-119,x+side*7,-112,gold,3.4f);
   }
   dot(c,0,-154,23+phase*2,gold,2);
  }
 }
 void lane(Canvas c,int i,double now,float sec,int level){
  int color=colors[i],grade=score.grade[i];
  float flash=(float)((now-score.judgedAt[i])/(grade==4?520:360));
  boolean pop=grade>0&&flash>=0&&flash<1;
  boolean due=false,lit=false;
  int next=-1;
  for(int j=0;j<score.count;j++){
   if(score.at[j]-now>travel)break;
   if(score.lane[j]==i&&score.at[j]+score.len[j]>now){next=j;break;}
  }
  if(next>=0){
   // Each ribbon stops short of the next attack. Draw all heads after the ribbons.
   for(int j=next;j<score.count&&score.at[j]<=now+travel;j++){
    if(score.lane[j]!=i||score.len[j]<=tick)continue;
    double dt=score.at[j]-now,tail=dt+score.len[j];
    float r=(float)Math.min(119,119*(1-dt/travel));
    float end=(float)Math.max(0,119*(1-tail/travel));
    boolean adjoining=j+1<score.count&&repeat(j+1);
    if(adjoining)end=Math.min(r,end+Math.min(15,(r-end)*.45f));
    if(dt<=0&&score.holding(j,now,tune))wiggle(c,r,end,sec,color);
    else{
     line(c,0,-r,0,-end,tint(color,65),20);
     line(c,0,-r,0,-end,color,12);
     line(c,-3,-r,-3,-end,0xbcffffff,2.5f);
    }
    if(!adjoining){dot(c,0,-end,6,color,0);line(c,-6,-end,6,-end,white,2);}
   }
  }
  if(pop)hitEffect(c,grade,flash);
  boolean marked=false;
  if(next>=0)for(int j=next;j<score.count&&score.at[j]<=now+travel;j++){
   if(score.lane[j]!=i)continue;
   double dt=score.at[j]-now;
   boolean active=dt<=0;
   if(active&&score.len[j]<=tick&&dt< -Math.min(tick*.72,255))continue;
   float r=(float)Math.min(119,119*(1-dt/travel));
   if(active){due=true;lit=score.len[j]>tick?score.holding(j,now,tune):score.index==j&&score.caught;}
   float size=4.5f+r*.058f;
   if(level==3){c.save();c.translate(0,-r);c.rotate(180);blaze(c,-size*.42f,sec,j,size*1.42f);c.restore();}
   if(repeat(j)&&(!active||(!score.started[j]&&-dt<score.window))){
    repeatHead(c,r,sec,(float)dt,!marked);marked=true;
   }else if(active&&pop&&score.judgedAt[i]>=score.at[j]-score.window){
    dot(c,0,-119,15,white,2);
    if(grade==4)glint(c,0,-119,9,white);
   }else{
    halo(c,0,-r,size,color);gem(c,0,-r,size,active&&lit?white:color);
    if(active)dot(c,0,-119,15,lit?mint:white,2.5f);
   }
  }
  boolean heard=(score.heard&(1<<i))!=0;
  if(heard||due||pop)halo(c,0,-154,17,pop?feedback[grade]:color);
  if(heard)dot(c,0,-154,24,mint,2.3f);
  if(due||pop)dot(c,0,-154,22,pop?feedback[grade]:color,2);
  gem(c,0,-154,19.8f,pop?feedback[grade]:due?white:color);
  c.save();c.translate(0,-154);c.rotate(180);label(c,""+(i+1),0,0,23,ink,true);c.restore();
 }
 void play(Canvas c){
 double now=SystemClock.elapsedRealtime()-start;
 float sec=(float)(now/1000);
 double duration=songs[song].length()*tick;
 int combo=score.combo,level=score.level();
 int accent=level==3?fire:level==2?gold:level==1?mint:white;
 if(now>duration+1500){
 results(c);return;
 }
 label(c,now<0?"GET READY":level==3?"ON FIRE":level==2?"BLAZING":level==1?"HOT STREAK":"STREAK",0,27,16,accent,true);
 label(c,now<0?""+(int)Math.ceil(-now/1000):""+combo,0,68,44,white,true);
 for(int i=0;i<3;i++){
 float x=(i-1)*78;box(c,x,107,71,6,panel);
 float w=71*Math.min(1,Math.max(0,(combo-i*2)/2f));if(w>0)box(c,x-35.5f+w/2,107,w,6,i==0?mint:i==1?gold:fire);}
 c.save();c.translate(0,303);
 dot(c,0,0,121,0xbb0a0b2e,0);
 for(int i=0;i<8;i++){
  line(c,0,0,0,-134,tint(colors[i],38),8);
  line(c,0,0,0,-134,tint(colors[i],146),1.35f);
  for(int k=1;k<=3;k++)dot(c,0,-29*k,2,tint(colors[i],170),0);
  c.rotate(45);
 }
 for(int k=1;k<=3;k++)dot(c,0,0,29*k,0x365f87ff,1);
 c.save();c.rotate(sec*5);
 for(int i=0;i<80;i++){line(c,0,-125,0,i%5==0?-132:-128,tint(accent,150),i%5==0?2:1);c.rotate(4.5f);}
 c.restore();
 dot(c,0,0,119,tint(accent,40),14);
 dot(c,0,0,119,tint(accent,78),7);
 float pulse=(float)((now-score.burst)/590);
 if(pulse>=0&&pulse<1){
 dot(c,0,0,119+48*pulse,((int)(255*(1-pulse))<<24)|(accent&0xffffff),10-7*pulse);
 dot(c,0,0,119-44*pulse,((int)(180*(1-pulse))<<24)|0xffffff,3);}
 if(level>0)dot(c,0,0,119,0x44000000|(accent&0xffffff),14+3*level);
 if(level==3){
 c.save();c.rotate(sec*12);
 for(int i=0;i<96;i++){blaze(c,-118,sec,i,10.2f);c.rotate(3.75f);}c.restore();}
 dot(c,0,0,119,accent,level+2);
 if(level>0)dot(c,0,0,117,white,1.4f);
 for(int i=0;i<8;i++){lane(c,i,now,sec,level);c.rotate(45);}
 c.restore();
 int last=score.latest;
 boolean recent=last>=0&&now-score.judgedAt[last]<390;
 boolean sustaining=score.index<score.count&&score.caught&&score.len[score.index]>tick;
 String status=recent?verdict[score.grade[last]]:now<0?"Start on the ring. Hold until the bar ends.":sustaining?"HOLD":score.hits+" / "+score.count+"   NOTES";
 label(c,status,0,508,recent?22:15,recent?feedback[score.grade[last]]:mint,true);
 int again=score.index;
 while(again<score.count&&score.at[again]<now)again++;
 if(again<score.count&&repeat(again)&&score.at[again]-now<Math.min(480,tick*1.55)){
  label(c,"#"+(score.lane[again]+1)+"   BLOW AGAIN",0,485,14,gold,true);
 }else if(now-score.flash<800&&last>=0&&score.grade[last]>1){
 long diff=Math.round(score.offset);
 label(c,"#"+(score.flashLane+1)+"   "+(diff==0?"ON TIME":Math.abs(diff)+" ms "+(diff<0?"EARLY":"LATE")),0,482,14,colors[score.flashLane],true);
 }
 label(c,"MIC",-113,539,11,muted,true);
 for(int i=0;i<8;i++){
  boolean on=(score.heard&(1<<i))!=0;
  if(on)halo(c,-78+i*28,539,10,colors[i]);gem(c,-78+i*28,539,11,on?colors[i]:panel);
  label(c,""+(i+1),-78+i*28,539,13,on?ink:muted,true);
 }
 button(c,"STOP  /  MENU",0,592,300,50,false);
 }
 public void onDraw(Canvas c){
 scale=Math.min(getWidth()/360f,getHeight()/640f);h=getHeight()/scale;
 top=(h-640)/2;c.drawColor(ink);c.translate(getWidth()/2f,top*scale);c.scale(scale,scale);background(c,(SystemClock.elapsedRealtime()%60000)/1000f);
 if(!live){menu(c);return;}
 if(!ready)label(c,"Starting microphone…",0,304,17,mint,true);
 else if(tuning)tuner(c);else play(c);
 postInvalidateOnAnimation();
 }
 public boolean onTouchEvent(MotionEvent e){
 if(scale==0)return true;
 float x=(e.getX()-getWidth()/2f)/scale,y=e.getY()/scale-top;
 int action=e.getActionMasked();
 if(action==MotionEvent.ACTION_CANCEL){dragging=false;return true;}
 if(!live&&action==MotionEvent.ACTION_DOWN&&Math.abs(y-398)<23)dragging=true;
 if(dragging){
  int value=Math.max(60,Math.min(140,Math.round(100+x/3.6f)));
  if(value!=speed){speed=value;stopPreview();}
  if(action==MotionEvent.ACTION_UP)dragging=false;
  invalidate();return true;
 }
 if(action!=MotionEvent.ACTION_UP||Math.abs(x)>164)return true;
 if(live){
 if(tuning){
 if(dropdown){
  dropdown=false;
  for(int k=0;k<2;k++)if(Math.abs(y-131-50*k)<25){
   cancelCalibration();loadScale(k);getPreferences(0).edit().putInt("scale",k).apply();
  }
 }else if(Math.abs(y-76)<27){
  if(x<29){cancelCalibration();dropdown=true;}
  else if(x<76)octaveStep(-1);else if(x>118)octaveStep(1);
 }
 else if(Math.abs(y-590)<28){if(x>0)stop();else resetScale();}
 else for(int i=0;i<8;i++)if(Math.abs(y-174-64*(i/2))<30&&(x<0)==(i%2==0))calibrate(i);
 }else if(y>559&&y<619){
 if(x>=0||!ready||SystemClock.elapsedRealtime()-start<=songs[song].length()*tick+1500)stop();
 else{
 score=new Score(songs[song],tick);start=SystemClock.elapsedRealtime()+4000;}}
 return true;}
 for(int i=0;i<5;i++)if(Math.abs(y-89-47*i)<23){stopPreview();pick=1+2*i+(x>0?1:0);msg="";}
 if(Math.abs(y-326)<23){stopPreview();pick=0;queued=-1;}
 if(Math.abs(y-446)<24){stopPreview();hard=x>0;songs=hard?Carols.hard:Carols.easy;}
 if(Math.abs(y-499)<24)request(2);
 if(Math.abs(y-588)<29){
  if(x>=0)request(1);else if(previewing)stopPreview();else preview();
 }
 invalidate();return true;}
 }
}
