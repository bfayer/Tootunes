package games.whistle.circle;
class Repeat{
 public static void main(String[] args){
 float[] f=Score.defaults();
 for(int gap:new int[]{40,55,70,90}){
 Score s=new Score("111111",200);
 Whistles d=new Whistles(f);short[] b=new short[Whistles.SIZE];
 for(int n=-8192;n<65000;n+=512){
 for(int k=0;k<b.length;k++){
 double t=(n+k)/44.1;
 b[k]=(short)((t>=0&&t<1200&&t%200<200-gap?5200*Math.sin(2*Math.PI*t*.986):0));
 }
 s.listen((n+2048)/44.1,d.process(b),200);
 }
 if(s.hits!=6)throw new AssertionError("Failed repeated notes at "+gap+" ms");
 System.out.println("gap "+gap+" hits "+s.hits);
 }
 }
}
