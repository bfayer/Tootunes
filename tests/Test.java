package games.whistle.circle;
import java.util.*;
class Test {
 static float[] tune=new float[8];
 static void check(boolean b){if(!b)throw new AssertionError();}
 static double tone(double hz){
 short[] data=new short[1024]; Random r=new Random(0);
 for(int i=0;i<data.length;i++)data[i]=(short)(4000*Math.sin(2*Math.PI*i*hz/44100)+r.nextGaussian()*350);
 return Score.pitch(data);
 }
 public static void main(String[] args){
 float[] expected={986,1112,1223,1405,1488,1645,1832,1993};float[] preset=Score.defaults();check(Arrays.equals(preset,expected));for(int i=0;i<8;i++)check(Score.match(tone(expected[i]),i,preset));preset[0]=777;check(Arrays.equals(Score.defaults(),expected));System.out.println("PASS: eight default tones and reset");
 for(double f:new double[]{260,523,738,1011,1570,2932,4120})check(Math.abs(tone(f)/f-1)<.01);
 check(tone(0)==0);check(Score.match(tone(535),0,tune));check(!Score.match(tone(590),0,tune));
 tune[0]=967;check(Score.match(tone(950),0,tune));check(!Score.match(tone(880),0,tune));tune[0]=0;
 Score s=new Score("11",300);
 for(int t=0;t<700;t+=23)s.frame(t,523,tune,300);
 check(s.hits==1&&s.combo==0);
 for(int length:new int[]{150,1050}){
 s=new Score("1---",300);
 for(int t=0;t<1300;t+=23)s.frame(t,t<length?523:0,tune,300);
 check(s.hits==(length>500?1:0));}
 s=new Score("1",300);s.frame(-240,523,tune,300);s.frame(240,523,tune,300);check(s.hits==0);
 s=new Score("1111111111",400);
 for(int j=0;j<8;j++){
 int delta=(j%3-1)*100;
 s.frame(400*j+delta,523,tune,400);
 s.frame(400*j+delta+30,523,tune,400);
 s.frame(400*j+240,0,tune,400);
 check(s.flashLane==0&&s.offset==delta);
 check(s.level()==Math.min(3,(j+1)/2));
 if(j==1||j==3||j==5)check(s.burst==400*j+240);
 }
 check(s.burst==2240&&s.combo==8);
 s.frame(3470,0,tune,400);check(s.combo==0&&s.level()==0);

 System.out.println("PASS: offsets, 2/4/6, fire through 8, reset on miss");
 s=new Score("11223",400);
 check(s.winners()==0);
 s.frame(-40,523,tune,400);s.frame(250,0,tune,400);
 s.frame(460,523,tune,400);s.frame(650,0,tune,400);
 s.frame(820,587,tune,400);s.frame(1050,0,tune,400);
 s.frame(1900,0,tune,400);
 check(s.hits==3&&s.scored[0]==2&&s.total[1]==2&&s.scored[1]==1&&s.total[2]==1);
 check(s.mean(0)==50&&s.mean(1)==20&&s.winners()==2);
 s=new Score("12",400);
 s.frame(-20,523,tune,400);s.frame(250,0,tune,400);
 s.frame(420,587,tune,400);s.frame(660,0,tune,400);check(s.winners()==3);
 s=new Score("1---",300);
 s.frame(10,523,tune,300);check(s.holding(0,35,tune));
 s.frame(60,587,tune,300);check(!s.holding(0,75,tune));
 s.frame(105,523,tune,300);check(s.holding(0,110,tune));
 s.frame(160,0,tune,300);check(!s.holding(0,171,tune));
 s.frame(1200,0,tune,300);check(s.winners()==0&&s.hits==0);
 System.out.println("PASS: individual counts, timing averages, winner, ties, no hits, live hold feedback");
 for(int d:new int[]{-190,-101,-100,-51,-50,0,50,51,100,101,190}){
  s=new Score("2",400);s.frame(d,587,tune,400);s.frame(250,0,tune,400);
  int abs=Math.abs(d);check(s.grade[1]==(abs<=50?4:abs<=100?3:abs<=188?2:1));
 }
 s=new Score("1---",300);s.frame(0,523,tune,300);check(s.grade[0]==4);
 s.frame(970,0,tune,300);check(s.hits==0);s.frame(1200,0,tune,300);check(s.grade[0]==1);
 s=new Score("12",300);s.frame(190,0,tune,300);s.frame(300,587,tune,300);
 check(s.grade[0]==1&&s.grade[1]==4&&s.latest==1);
 System.out.println("PASS: early and late boundaries, missed notes, dropped hold, adjacent flashes");
 for(int n=2;n<=6;n++){
  s=new Score("1"+"-----".substring(0,n-1),200);
  for(int t=0;t<n*200;t+=20){s.frame(t,986,expected,200);check(s.hits==0);}
  s.frame(n*200,0,expected,200);check(s.hits==1);
  s=new Score("1"+"-----".substring(0,n-1),200);
  for(int t=0;t<=n*200;t+=20)s.frame(t,t<n*125?986:0,expected,200);
  check(s.hits==0);
 }
 System.out.println("PASS hold boundaries");
 }
}
