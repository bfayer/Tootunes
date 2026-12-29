package games.whistle.circle;
final class Tuning {
 static final String[] scales={"Custom","C major (Ionian)"};
 static int base(int id){return id==0?6:5;}
 static String note(int i,int octave){return "CDEFGABC".substring(i,i+1)+(octave+(i==7?1:0));}
 static float[] defaults(int id,int octave){float[] p=defaults(id);for(int i=0;i<8;i++)p[i]=Math.scalb(p[i],octave-base(id));return p;}
 static String key(int id,int octave,int i){return octave==base(id)?key(id,i):"oct"+octave+"_"+key(id,i);}
 static float[] defaults(int scale){
  if(scale==0)return Score.defaults();
  float[] a=new float[8];
  for(int i=0;i<8;i++)a[i]=(float)(440*Math.pow(2,(3+Score.degrees[i])/12.));
  return a;
 }
 static String key(int scale,int i){return (scale==0?"p":"ionian5_")+i;}
 static short[] tone(double hz){
  short[] pcm=new short[22050];
  for(int i=0;i<pcm.length;i++){
   double fade=Math.min(1,Math.min(i,pcm.length-1-i)/440.);
   pcm[i]=(short)Math.round(7600*fade*Math.sin(2*Math.PI*hz*i/44100));
  }
  return pcm;
 }
 int count;double sum;
 void clear(){count=0;sum=0;}
 float accept(double f){
  if(f<235||f>5500){clear();return 0;}
  if(count>0&&Math.abs(f*count/sum-1)>.025)clear();
  count++;sum+=f;
  return count>=16?(float)(sum/count):0;
 }
}
