from pathlib import Path
import json
songs=[]
def add(name,bpm,bars):
 easy=hard=''
 for line in bars.strip().splitlines():
  a,b=line.split()
  assert len(a)==len(b),(name,a,b)
  easy+=a;hard+=b
 def count(x):return sum(c.isdigit() for c in x)
 for seq in (easy,hard):
  assert set('12345678')<=set(seq),(name,set('12345678')-set(seq))
  assert max(map(len,__import__('re').findall('-+',seq)))<=5
 print(name,len(easy),count(easy),count(hard),round(count(hard)/count(easy),2))
 songs.append((name,bpm,easy,hard))
# Pierpont, White, Smith & Co., 1880. Bell response between refrains.
add('Jingle Bells',108,'''
3-3-3---3-3-3--- 3-3-3-533-3-3-23
3-5-1-2-3-----.. 3-5-1-2-3-54321.
4-4-4-4-4-3-3-3- 4-4-4-4-4-3-3-33
3-2-2-3-2---5--- 3-2-2-3-2-345-65
8-7-6-5-4-3-2-1- 8877665544332211
3-3-3---3-3-3--- 3-3-3-533-3-3-23
3-5-1-2-3-----.. 3-5-1-2-3-54321.
4-4-4-4-4-3-3-3- 4-4-4-4-4-3-3-33
5-5-4-2-1-----.. 5-5-4-2-1-351---
''')
# Hollis Dann, Christmas Carols and Hymns (1910), nos. 7, 63a, 110, 73, 78, 14.
add('Joy to the World',86,'''
8---7-6-5-----4- 8---7--65----543
3---2---1---5--- 3--32-1-1-235-65
6---6---7---7--- 6-566-677-677-87
8-----..8-7-6--- 8-765-6788766--5
5---4-3-8-7-6--- 5--5433-88766--5
5---4-3-3---3--- 5--5433-3333345-
3-4-5---2---2--- 3-4-5-432222234-
2-3-4---1---8--- 2-3-4-321-1-8-78
6---5-4-3---2--- 6--55-4-3-432-32
1-----.. 1-351---
''')
add('Silent Night',84,'''
5--65-3-----5--65-3----- 5--65-3--2135--65-3--215
8---8-7-----8---8-5----- 8--78-7-567-8--78-5-345-
6---6-8---7-5---5-3----- 6-566-8--7655--65-3--215
6---6-8---7-5---5-3----- 6-566-8--7655--65-3--213
8---8-7---5-8-----3----- 8--78-7-657-8-765-3-453-
8-5-3-5--42-1-----...... 8-5-3-5--42-1-351---....
''')
add('The First Noel',92,'''
3-2-1-----2-3-4-5-----6- 3-2-1--2122-3-4-5--4566-
7-8-7-6-5-----6-7-8-7-6- 7-8-7-6-5-435-6-7-8-7-6-
5-4-3-----4-5---6---5--- 5-4-3-213-4-5-456-765-43
4---3-2-1-----.. 4-543-2-1-231---
3-2-1-----2-3-4-5-----6- 3-2-1--2122-3-4-5--4566-
7-8-7-6-5-----6-7-8-7-6- 7-8-7-6-5-435-6-7-8-7-6-
5-4-3-----4-5---6---5--- 5-4-3-213-4-5-456-765-43
4---3-2-1-----.. 4-543-2-1-351---
''')
add('Hark! The Herald Angels Sing',104,'''
5-1-1---1-3-3-2- 5-1-1--71-3-3-2-
5-5-5---3-2-3--- 5-5-5--43-2-3-23
5-1-1---1-3-3-2- 5-1-1--71-3-3-2-
5-2-2---6-5-5--- 5-2-2--76-5-5-67
8-8-8-5-6-7-8-5- 878687856-7-8-65
8-8-8-5-6-7-8-5- 878687856-7-8-65
4-4-3-2-3---6--- 4-4-3-2-3-456-76
5-1-2-3-2---1--- 5-1-2-3-2-321-35
4-4-3-2-3---6--- 4-4-3-2-3-456-76
5-1-2-3-2---1--- 5-1-2-3-2-321---
''')
add('O Come, All Ye Faithful',104,'''
1-1---5-1-2-5--- 1-1-235-1-2-5-45
3-2-3-4-3---2--- 3-2-3-4-3-432-32
1-1-7-6-7-1-2-3- 1-1-7-6-7-1-2-32
7---6-5-----5-5- 7-876-5-345-5-55
4-3-4-3-2-3-1-2- 4-3-4-3-2-3-1-23
1---1-1-7-1-2-1- 1-351-1-7-1-2-1-
5---3-3-2-3-4-3- 5-653-3-2-3-4-3-
2---5-6-5-4-3-2- 2-345-6-5-4-3-2-
1---8-7-6-5-3--- 1-358-7-6-5-3-43
2---1--- 2-321---
''')
add('Good King Wenceslas',108,'''
4-4-4-5-4-4-1--- 4-4-4-5-4-4-1-32
2-1-2-3-4---4--- 2-1-2-3-4-324-54
4-4-4-5-4-4-1--- 4-4-4-5-4-4-1-32
2-1-2-3-4---4--- 2-1-2-3-4-564-67
8-8-7-6-5-6-4--- 8-8-7-6-5-6-4-32
2-3-4-3-4---4--- 2-3-4-3-4-324-21
1-1-4-4-5-6-7--- 1-1-4-4-5-6-7-67
8---5---4-3-4--- 8-765-654-3-4---
''')
# John Thomas Welsh Melodies 1862 no 15
add('Deck the Halls',92,'''
5--43-2-1-2-3-1- 5--43-2-1232341-
2-4-3-2-1-7-1--- 23423-2-1-7-1-23
5--43-2-1-2-3-1- 5--43-2-1232341-
2-4-3-2-1-7-1--- 23423-2-1-7-1-32
2---4-2-3---5-2- 2--34-2-3--45-2-
3-5-6-7-8---5--- 3456-7-88-765-65
5--43-2-1-2-3-1- 5--43-2-1232341-
6-5-4-3-2---1--- 66554-3-2-321---
''')
# Murray, Dainty Songs for Little Lads and Lasses (1887)
add('Away in a Manger',88,'''
5-8---8-7---6-6-5---5-4- 5-8-788-7-876-6-5-655-4-
3-2-1-----1-1---2-1---2- 3-2-1-321-1-1-232-1-212-
5---3-1-3-2-5-----5----- 5-453-1-3-2-5-345-5-678-
5-8---8-7---6-6-5---5-4- 5-8-788-7-876-6-5-655-4-
3-2-1-----1-1---2-1---2- 3-2-1-321-1-1-232-1-212-
5---3-4-2-3-1-----...... 5-453-4-2-3-1-351---....
''')
# Anschuetz, Musikalisches Schulgesangbuch (1824)
add('O Christmas Tree',90,'''
5-1---1-1---2-3---3-3--- 5-1-231-1-212-3-453-3-45
3-2-3-4---7-2---1-----.. 3-2-3-4-347-2-321-231---
5-1---1-1---2-3---3-3--- 5-1-231-1-212-3-453-3-45
3-2-3-4---7-2---1-----.. 3-2-3-4-347-2-321-351---
5-5---3-6---5-5---4-4--- 5-5-653-6-765-5-654-4-34
4-4---2-5---4-4---3-3--- 4-4-542-5-654-4-543-3-45
8-7-6-5-1---1-1---2-3--- 8-7-6-5-1-231-1-212-3-43
3-2-3-4---7-2---1-----.. 3-2-3-4-347-2-321-351---
''')
def arr(v):return '{'+','.join(json.dumps(x) for x in v)+'}'
(Path(__file__).resolve().parents[1] / 'app/src/main/java/games/whistle/circle/Carols.java').write_text('''package games.whistle.circle;
final class Carols {
 static final String[] names='''+arr(['Mystery shuffle']+[s[0] for s in songs])+''';
 static final int[] tempo='''+arr([s[1] for s in songs])+''';
 static final String[] easy='''+arr([s[2] for s in songs])+''';
 static final String[] hard='''+arr([s[3] for s in songs])+''';
 static double tick(int song,int speed){return 3000000.0/tempo[song]/speed;}
 static final int RATE=22050;
 // Synthesize one voice directly from the same whistle index and tick clock as play.
 static class Voice {
  final Score notes;
  final float[] pitches;
  final int frames;
  int pos,note;
  double phase;
  Voice(String chart,double tick,int octave){
   notes=new Score(chart,tick);
   pitches=Tuning.defaults(1,octave);
   frames=sample(chart.length()*tick);
  }
  int sample(double ms){return (int)Math.round(ms*RATE/1000);}
  int fill(short[] out){
   int start=pos;
   while(pos<frames&&pos-start<out.length){
    if(note>=notes.count||pos<sample(notes.at[note])){out[pos-start]=0;pos++;continue;}
    int first=sample(notes.at[note]),end=sample(notes.at[note]+notes.len[note]);
    double step=2*Math.PI*pitches[notes.lane[note]]/RATE;
    int limit=Math.min(end,start+out.length);
    for(;pos<limit;pos++){
     double env=Math.min(1.,(pos-first)/145.)*Math.min(1.,(end-pos-1)/430.);
     double s=Math.sin(phase);
     out[pos-start]=(short)(9200*env*(s+.09*Math.sin(2*phase)+.035*Math.sin(3*phase)));
     phase+=step;
    }
    if(pos==end){note++;phase=0;}
   }
   return pos-start;
  }
 }
}
''')
