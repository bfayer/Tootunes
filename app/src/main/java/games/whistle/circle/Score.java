package games.whistle.circle;
class Score {
 static float[] defaults(){return new float[]{986,1112,1223,1405,1488,1645,1832,1993};}
 static double pitch(short[] a){
  double avg=0,power=0;for(short x:a)avg+=x;avg/=a.length;
  for(short x:a)power+=(x-avg)*(x-avg);
  if(power<a.length*85.*85)return 0;
  double last=0,prev=0;
  for(int lag=6;lag<=190;lag++){
   double sum=0,energy=0;
   for(int i=0;i<820;i++){
    double x=a[i]-avg,y=a[i+lag]-avg;
    sum+=x*y;energy+=x*x+y*y;
   }
   double r=2*sum/(energy+1);
   if(lag>=9&&last>.76&&last>=r&&last>prev)
    return 44100/(lag-1+.5*(prev-r)/(prev-2*last+r));
   prev=last;last=r;
  }return 0;
 }
 static final int[] degrees={0,2,4,5,7,9,11,12};
 static boolean match(double hz,int lane,float[] tuned){
  if(hz<=0)return false;
  if(tuned[lane]>0)return Math.abs(1200*Math.log(hz/tuned[lane])/Math.log(2))<85;
  double cents=1200*Math.log(hz/261.625565)/Math.log(2)-100*degrees[lane];
  return Math.abs(cents-1200*Math.rint(cents/1200))<80;
 }
 int[] lane;double[] at,len;int count,index,combo,best,hits;
 double window,coverage,lastTime=-9999,flash=-9999,burst=-9999,miss=-9999;
 int flashLane;boolean caught;int heard,blocked;
 final int[] total=new int[8],scored=new int[8];
 final double[] error=new double[8];
 final boolean[] started;
 final double[] onset=new double[8];
 boolean holding(int j,double now,float[] tune){
  return started[j]&&now>=at[j]&&now<at[j]+len[j]&&now-lastTime<100&&(heard&(1<<lane[j]))!=0;
 }
 double mean(int i){return scored[i]==0?Double.POSITIVE_INFINITY:error[i]/scored[i];}
 int winners(){
  double low=Double.POSITIVE_INFINITY;int mask=0;
  for(int i=0;i<8;i++)if(scored[i]>0){
   double m=mean(i);
   if(m<low){low=m;mask=0;}
   if(m==low)mask|=1<<i;
  }
  return mask;
 }
 Score(String s,double tick){
  started=new boolean[s.length()];
  lane=new int[s.length()];at=new double[s.length()];len=new double[s.length()];
  window=Math.min(240,tick*.47);
  for(int j=0;j<s.length();j++){
   char ch=s.charAt(j);if(ch<'1'||ch>'8')continue;
   int k=j+1;while(k<s.length()&&s.charAt(k)=='-')k++;
   lane[count]=ch-'1';total[lane[count]]++;at[count]=j*tick;len[count++]=(k-j)*tick;
  }
 }
 int level(){return Math.min(3,combo/2);}
 double offset,lastSound;
 final double[] judgedAt=new double[8];
 final int[] grade=new int[8];
 int latest=-1;
 void judge(double time,int rating){
  latest=lane[index];judgedAt[latest]=time;grade[latest]=rating;
 }
 void frame(double t,double hz,float[] tuned,double tick){
  int bits=0;
  for(int i=0;i<8;i++)if(match(hz,i,tuned))bits|=1<<i;
  listen(t,bits,tick);
 }
 void listen(double t,int bits,double tick){
  if(t<lastTime)return;
  double previous=lastTime,dt=Math.min(38,t-previous);lastTime=t;
  if(index<count&&caught&&(heard&(1<<lane[index]))!=0){
   double end=Math.min(previous+dt,at[index]+len[index]);
   coverage+=Math.max(0,end-Math.max(at[index],previous));
   lastSound=end;
  }
  int attacks=bits&~heard;
  for(int i=0;i<8;i++)if((attacks&(1<<i))!=0)onset[i]=t;
  blocked&=bits;
  heard=bits;
  while(index<count&&t>=at[index]+(caught&&len[index]>tick?len[index]:window+35)){
   if(caught&&(len[index]<=tick||(coverage>=len[index]*.76&&lastSound>=at[index]+len[index]-Math.min(145,len[index]*.16+20)))){
    scored[lane[index]]++;error[lane[index]]+=Math.abs(flash-at[index]);
    hits++;combo++;best=Math.max(combo,best);if(combo<=6&&combo%2==0)burst=t;
   }else{combo=0;miss=t;judge(t,1);}
   index++;caught=false;coverage=0;
  }
  if(index==count)return;
  int bit=1<<lane[index];
  double attack=onset[lane[index]];
  if(!caught&&(heard&bit)!=0&&(blocked&bit)==0&&Math.abs(attack-at[index])<=window&&Math.abs(t-at[index])<=window){
   started[index]=true;caught=true;blocked|=bit;flash=attack;flashLane=lane[index];
   offset=attack-at[index];judge(t,Math.abs(offset)<=50?4:Math.abs(offset)<=100?3:2);
  }
 }
}
