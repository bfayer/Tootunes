package games.whistle.circle;
import java.util.*;
class TuneTest{
 static void ok(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  double[] octave={523.25,587.33,659.25,698.46,783.99,880,987.77,1046.50};
  Set<String> keys=new HashSet<>();
  for(int id=0;id<=1;id++)for(int n=0;n<8;n++){
   double hz=Tuning.defaults(id)[n];
   ok(Math.abs(hz-(id==0?Score.defaults()[n]:octave[n]))<.01);
   ok(keys.add(Tuning.key(id,n)));
   short[] data=Tuning.tone(hz);
   ok(data.length==22050&&data[0]==0&&data[22049]==0);
   Tuning stable=new Tuning();float result=0;
   for(int i=0;i<16;i++){
    ok(result==0);result=stable.accept(Score.pitch(Arrays.copyOfRange(data,i*1024,(i+1)*1024)));
   }
   ok(Math.abs(result-hz)<1);
   stable.clear();for(int i=0;i<50;i++)ok(stable.accept(i%2==0?hz:hz*1.1)==0);
   ok(stable.accept(0)==0&&stable.count==0);
  }
  System.out.println("PASS 16 half-second tones, pitch recovery, distinct preference keys, unstable and silent input");
 }
}
