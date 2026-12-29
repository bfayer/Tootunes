package games.whistle.circle;
import java.util.Random;
class PairTest {
 static float[] f=Score.defaults();
 static Random random=new Random(42);
 static double wave(int i,double t){return Math.sin(2*Math.PI*t*f[i]);}
 public static void main(String[] args){
 int tested=0,failed=0;
 for(int i=0;i<8;i++)for(int j=0;j<8;j++){
  for(int amp:new int[]{5200,1800}){
   Whistles d=new Whistles(f);
   short[] b=new short[5120];
   int expected=(1<<i)|(1<<j);
   for(int r=0;r<6;r++){
    for(int n=0;n<b.length;n++){
     double t=(n+512*r)/44100.;
     b[n]=(short)(5200*wave(i,t)+amp*wave(j,t+.002)+random.nextGaussian()*250);
    }
    int bits=d.process(b);
    if(r>0){tested++;if(expected!=bits){failed++;if(failed<10)System.out.println(i+" "+j+" "+bits+" expected "+expected);}}
   }
  }
 }
 System.out.println("mixes "+tested+" failed "+failed);
 if(failed>0)throw new AssertionError();
 for(int i=0;i<8;i++)for(int j=0;j<8;j++)if(i!=j){
   Score s=new Score(""+(i+1)+"--"+(j+1)+"-",250);
   Whistles d=new Whistles(f);short[] b=new short[5120];
   for(int n=-8192;n<68000;n+=512){
    for(int k=0;k<5120;k++){
     double t=(n+k)/44100.;
     b[k]=(short)((t>=0&&t<.89?5200*wave(i,t):0)+(t>=.72&&t<1.26?3000*wave(j,t):0)+random.nextGaussian()*100);
    }
    s.listen((n+2048)/44.1,d.process(b),250);
   }
   if(s.hits!=2){System.out.println("overlap "+i+" "+j+" hits "+s.hits);failed++;}
 }
 System.out.println("56 overlapping handoffs, failures "+failed);
 if(failed>0)throw new AssertionError();
 }
}
