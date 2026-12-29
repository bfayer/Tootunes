package games.whistle.circle;
import java.util.*;
class ChangesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  Set<String> keys=new HashSet<>();
  for(int mode=0;mode<=1;mode++)for(int octave=4;octave<=7;octave++){
   float[] tuning=Tuning.defaults(mode,octave);
   for(int i=0;i<8;i++){
    check(keys.add(Tuning.key(mode,octave,i)));
    if(octave>4)check(tuning[i]==2*Tuning.defaults(mode,octave-1)[i]);
    if(octave==Tuning.base(mode))check(Tuning.key(mode,octave,i).equals(Tuning.key(mode,i)));
    short[] wave=Tuning.tone(tuning[i]);
    double pitch=Score.pitch(Arrays.copyOfRange(wave,2048,3072));
    check(Math.abs(pitch/tuning[i]-1)<.011);
    Whistles d=new Whistles(tuning);
    check(d.detect(Arrays.copyOfRange(wave,1024,1024+Whistles.SIZE))==(1<<i));
   }
  }
  System.out.println("PASS 64 settings, preserved keys, calibration tones and live pitch recognition");
  int count=0;
  for(int i=0;i<10;i++){
   String easy=Carols.easy[i],hard=Carols.hard[i];
   check(easy.length()==hard.length()&&new Score(hard,200).count>=new Score(easy,200).count*1.4);
   for(String song:new String[]{easy,hard}){
    for(int speed=60;speed<=140;speed++){
     double tick=Carols.tick(i,speed);
     Score s=new Score(song,tick);
     for(int n:s.total)check(n>0);
     int j=0;
     for(double t=-400;t<song.length()*tick+400;t+=512000./44100){
      while(j<s.count&&t>=s.at[j]+s.len[j]-35)j++;
      s.listen(t,j<s.count&&t>=s.at[j]?1<<s.lane[j]:0,tick);
     }
     check(s.hits==s.count);count++;
    }
    Carols.Voice v=new Carols.Voice(song,Carols.tick(i,100),5);
    short[] out=new short[512];int length=0;
    while(v.pos<v.frames){
     int n=v.fill(out);check(n>0&&n<=512);length+=n;
    }
    check(length==v.frames&&v.note==v.notes.count&&v.fill(out)==0);
   }
  }
  System.out.println("PASS "+count+" song, difficulty and speed combinations, 20 full audio previews");
 }
}
