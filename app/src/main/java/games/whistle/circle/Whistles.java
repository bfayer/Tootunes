package games.whistle.circle;
import java.util.Arrays;
final class Whistles {
 static final int SIZE=5120,STEP=512,N=8192;
 final double[] re=new double[N],im=new double[N],w=new double[SIZE],cos=new double[N/2],sin=new double[N/2],power=new double[N/2];
 final int[] rev=new int[N],runs=new int[8];
 final double[] peak=new double[8],recent=new double[8];
 final float[] tuning;
 int active;
 Whistles(float[] pitches){
  tuning=pitches.clone();
  for(int i=0;i<N;i++) rev[i]=Integer.reverse(i)>>>19;
  for(int i=0;i<SIZE;i++){
   w[i]=.5-.5*Math.cos(2*Math.PI*i/SIZE);
   if(i>=N/2)continue;cos[i]=Math.cos(2*Math.PI*i/N);sin[i]=-Math.sin(2*Math.PI*i/N);
  }
 }
 int detect(short[] pcm){
  Arrays.fill(im,0);Arrays.fill(re,0);
  for(int i=0;i<SIZE;i++)re[rev[i]]=pcm[i]*w[i];
  for(int half=1;half<N;half*=2){
   int stride=N/(2*half);
   for(int base=0;base<N;base+=2*half)for(int j=0;j<half;j++){
    int x=base+j,y=x+half,k=j*stride;
    double r=re[y]*cos[k]-im[y]*sin[k],s=re[y]*sin[k]+im[y]*cos[k];
    re[y]=re[x]-r;im[y]=im[x]-s;re[x]+=r;im[x]+=s;
   }
  }
  double max=0,sum=0;
  for(int k=28;k<1150;k++){
   double v=re[k]*re[k]+im[k]*im[k];power[k]=v;max=Math.max(max,v);sum+=v;
  }
  Arrays.fill(peak,0);
  double limit=Math.max(110000.*110000.,Math.max(.009*max,.006*sum));
  for(int k=29;k<1149;k++){
   double a=power[k-1],b=power[k],c=power[k+1];
   if(b<limit||b<=a||b<c)continue;
   double hz=(k+.5*(a-c)/(a-2*b+c))*44100./N;
   int lane=-1;double best=85;
   for(int i=0;i<8;i++){
    double error=Math.abs(1200*Math.log(hz/tuning[i])/Math.log(2));
    if(error<best){best=error;lane=i;}
   }
   if(lane>=0)peak[lane]=Math.max(peak[lane],b);
  }
  int bits=0;
  for(int i=0;i<8;i++){
   recent[i]=Math.max(peak[i],recent[i]*.93);
   if(peak[i]>0&&peak[i]>=recent[i]*.32)bits|=1<<i;
  }
  return bits;
 }
 int process(short[] pcm){
  int raw=detect(pcm);
  for(int i=0;i<8;i++){
   int bit=1<<i;
   if(((raw^active)&bit)==0)runs[i]=0;
   else if(++runs[i]>=2){active^=bit;runs[i]=0;}
  }
  return active;
 }
}
