package com.zembo.maskot;
import java.util.*;
/** Satranç kuralları ve küçük bir motor. Kare 0 = a8, 63 = h1. Taş: 1 piyon, 2 at, 3 fil, 4 kale, 5 vezir, 6 şah; siyah eksi. Hamle: nereden | nereye<<6 | terfi<<12. */
final class Satr {
  final int[] b=new int[64]; boolean beyaz=true; int rok=15,ep=-1,yari,no=1; final List<String> gecmis=new ArrayList<>(); final List<Integer> hamleler=new ArrayList<>();
  static final String BAS="rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"; private static final String T=" PNBRQK";
  Satr(){ this(BAS); }
  Satr(String fen){ String[] f=fen.split(" "); int i=0; for(char c:f[0].toCharArray()){ if(c=='/') continue; if(Character.isDigit(c)){ i+=c-'0'; continue; } int t=T.indexOf(Character.toUpperCase(c)); b[i++]=Character.isUpperCase(c)?t:-t; } beyaz=f[1].equals("w"); rok=(f[2].contains("K")?1:0)|(f[2].contains("Q")?2:0)|(f[2].contains("k")?4:0)|(f[2].contains("q")?8:0); ep=f[3].equals("-")?-1:kare(f[3]); yari=f.length>4?Integer.parseInt(f[4]):0; no=f.length>5?Integer.parseInt(f[5]):1; gecmis.add(anahtar()); }
  private Satr(Satr o){ System.arraycopy(o.b,0,b,0,64); beyaz=o.beyaz; rok=o.rok; ep=o.ep; yari=o.yari; no=o.no; }
  static int kare(String s){ return (8-(s.charAt(1)-'0'))*8+s.charAt(0)-'a'; }
  static String ad(int k){ return ""+(char)('a'+k%8)+(8-k/8); }
  static String uci(int h){ return ad(h&63)+ad(h>>6&63)+(h>>12>0?" nbrq".charAt((h>>12)-1):""); }
  String tahta(){ StringBuilder s=new StringBuilder(); for(int y=0;y<8;y++){ int n=0; for(int x=0;x<8;x++){ int t=b[y*8+x]; if(t==0){ n++; continue; } if(n>0){ s.append(n); n=0; } char c=T.charAt(Math.abs(t)); s.append(t>0?c:Character.toLowerCase(c)); } if(n>0) s.append(n); if(y<7) s.append('/'); } return s.toString(); }
  private String anahtar(){ return tahta()+(beyaz?" w ":" b ")+rok+" "+(ep>=0&&gecerkenVar()?ep:-1); }
  private boolean gecerkenVar(){ int y=beyaz?1:-1,s=ep/8+(beyaz?1:-1); for(int d=-1;d<=1;d+=2){ int x=ep%8+d; if(x>=0&&x<8&&b[s*8+x]==y) return true; } return false; }
  String fen(){ String r=((rok&1)>0?"K":"")+((rok&2)>0?"Q":"")+((rok&4)>0?"k":"")+((rok&8)>0?"q":""); return tahta()+(beyaz?" w ":" b ")+(r.isEmpty()?"-":r)+" "+(ep<0?"-":ad(ep))+" "+yari+" "+no; }

  private static final int[][] AT={{1,2},{2,1},{2,-1},{1,-2},{-1,-2},{-2,-1},{-2,1},{-1,2}},SAH={{0,1},{1,0},{0,-1},{-1,0},{1,1},{1,-1},{-1,1},{-1,-1}};
  boolean tehdit(int k,boolean bey){ int X=k%8,Y=k/8,s=bey?1:-1; int py=Y+s; if(py>=0&&py<8) for(int d=-1;d<=1;d+=2) if(X+d>=0&&X+d<8&&b[py*8+X+d]==s) return true; for(int[] v:AT){ int x=X+v[0],y=Y+v[1]; if(x>=0&&x<8&&y>=0&&y<8&&b[y*8+x]==2*s) return true; } for(int i=0;i<8;i++){ int x=X+SAH[i][0],y=Y+SAH[i][1],n=1; while(x>=0&&x<8&&y>=0&&y<8){ int t=b[y*8+x]*s; if(t!=0){ if(t==5||t==(i<4?4:3)||(t==6&&n==1)) return true; break; } x+=SAH[i][0]; y+=SAH[i][1]; n++; } } return false; }
  int sah(boolean bey){ for(int i=0;i<64;i++) if(b[i]==(bey?6:-6)) return i; return -1; }
  boolean cekili(){ return tehdit(sah(beyaz),!beyaz); }
  private void uret(List<Integer> l,boolean alis){ int s=beyaz?1:-1; for(int k=0;k<64;k++){ int t=b[k]*s; if(t<=0) continue; int X=k%8,Y=k/8;
      if(t==1){ int y=Y-s; if(!alis&&b[y*8+X]==0){ piyon(l,k,y*8+X); if(Y==(beyaz?6:1)&&b[(y-s)*8+X]==0) l.add(k|((y-s)*8+X)<<6); } else if(alis&&b[y*8+X]==0&&(y==0||y==7)) piyon(l,k,y*8+X); for(int d=-1;d<=1;d+=2) if(X+d>=0&&X+d<8){ int h=y*8+X+d; if(b[h]*s<0||h==ep) piyon(l,k,h); } }
      else if(t==2||t==6){ for(int[] v:t==2?AT:SAH){ int x=X+v[0],y=Y+v[1]; if(x<0||x>7||y<0||y>7) continue; int h=y*8+x; if(b[h]*s<0||(!alis&&b[h]==0)) l.add(k|h<<6); }
        if(t==6&&!alis&&k==(beyaz?60:4)&&(rok&(beyaz?3:12))>0&&!tehdit(k,!beyaz)){ if((rok&(beyaz?1:4))>0&&b[k+1]==0&&b[k+2]==0&&b[k+3]==4*s&&!tehdit(k+1,!beyaz)) l.add(k|(k+2)<<6); if((rok&(beyaz?2:8))>0&&b[k-1]==0&&b[k-2]==0&&b[k-3]==0&&b[k-4]==4*s&&!tehdit(k-1,!beyaz)) l.add(k|(k-2)<<6); } }
      else for(int i=t==3?4:0;i<(t==4?4:8);i++){ int x=X+SAH[i][0],y=Y+SAH[i][1]; while(x>=0&&x<8&&y>=0&&y<8){ int h=y*8+x; if(b[h]*s>0) break; if(b[h]!=0||!alis) l.add(k|h<<6); if(b[h]!=0) break; x+=SAH[i][0]; y+=SAH[i][1]; } } } }
  private void piyon(List<Integer> l,int k,int h){ if(h/8==0||h/8==7) for(int p=5;p>1;p--) l.add(k|h<<6|p<<12); else l.add(k|h<<6); }
  private Satr sonra(int h){ Satr n=new Satr(this); int k=h&63,g=h>>6&63,p=h>>12,t=n.b[k],s=beyaz?1:-1,a=Math.abs(t); boolean al=n.b[g]!=0; n.b[g]=p>0?p*s:t; n.b[k]=0; if(a==1&&g==ep&&!al) n.b[g+8*s]=0; if(a==6&&Math.abs(g-k)==2){ int r=g>k?g+1:g-2; n.b[(g+k)/2]=n.b[r]; n.b[r]=0; }
    n.ep=a==1&&Math.abs(g-k)==16?(g+k)/2:-1; if(a==6) n.rok&=beyaz?12:3; for(int q:new int[]{k,g}){ if(q==63) n.rok&=~1; else if(q==56) n.rok&=~2; else if(q==7) n.rok&=~4; else if(q==0) n.rok&=~8; } n.yari=al||a==1?0:yari+1; if(!beyaz) n.no++; n.beyaz=!beyaz; return n; }
  private boolean kuralli(Satr n){ return !n.tehdit(n.sah(beyaz),!beyaz); }
  /** Kurallı hamleler */
  List<Integer> olur(){ List<Integer> l=new ArrayList<>(),r=new ArrayList<>(); uret(l,false); for(int h:l) if(kuralli(sonra(h))) r.add(h); return r; }
  void oyna(int h){ Satr n=sonra(h); System.arraycopy(n.b,0,b,0,64); beyaz=n.beyaz; rok=n.rok; ep=n.ep; yari=n.yari; no=n.no; gecmis.add(anahtar()); hamleler.add(h); }
  static Satr bas(List<Integer> l){ Satr s=new Satr(); for(int h:l) s.oyna(h); return s; }
  /** 0 sürüyor, 1 mat, 2 pat, 3 aynı konum üç kez, 4 elli hamle, 5 taş yetmiyor */
  int bitti(){ if(olur().isEmpty()) return cekili()?1:2; String a=gecmis.get(gecmis.size()-1); int n=0; for(String x:gecmis) if(x.equals(a)) n++; if(n>=3) return 3; if(yari>=100) return 4; int kucuk=0; for(int t:b){ int k=Math.abs(t); if(k==1||k==4||k==5) return 0; if(k==2||k==3) kucuk++; } return kucuk<2?5:0; }

  // ---- küçük motor ----
  static final int[] D={0,100,300,315,500,900,0};
  private int deger(){ int p=0,bt=0,st=0; for(int k=0;k<64;k++){ int t=b[k]; if(t==0) continue; int a=Math.abs(t),X=k%8,Y=t>0?k/8:7-k/8,o=Math.min(Math.min(X,7-X),3)+Math.min(Math.min(k/8,7-k/8),3); int v=D[a]; if(a==1) v+=(6-Y)*(6-Y)*2+(X==3||X==4?(6-Y)*7:0); else if(a==2) v+=o*9-20; else if(a==3) v+=o*5+(Y==7?-12:0); else if(a==4) v+=Y==1?20:0; else if(a==5) v+=o*2; else v+=Y==7&&(X>5||X<3)?25:0; if(a!=1&&a!=6){ if(t>0) bt+=D[a]; else st+=D[a]; } p+=t>0?v:-v; }
    // Rakibinde yalnız şah kalınca onu kenara iter, yoksa oyun hiç bitmez
    if((bt<=0||st<=0)&&bt+st>=500){ boolean guclu=bt>st; int z=sah(!guclu),g=sah(guclu); int e=Math.max(3-z%8,z%8-4)+Math.max(3-z/8,z/8-4),u=Math.abs(z%8-g%8)+Math.abs(z/8-g/8); int v=e*14+(14-u)*6; p+=guclu?v:-v; } return beyaz?p:-p; }
  private int sakin(int a,int c,int d){ int v=deger(); if(v>=c||d==0) return v; if(v>a) a=v; List<Integer> l=new ArrayList<>(); uret(l,true); sirala(l); for(int h:l){ Satr n=sonra(h); if(!kuralli(n)) continue; int s=-n.sakin(-c,-a,d-1); if(s>=c) return s; if(s>a) a=s; } return a; }
  private void sirala(List<Integer> l){ l.sort((x,y)->puan(y)-puan(x)); }
  private int puan(int h){ int v=Math.abs(b[h>>6&63]); return (v>0?D[v]*10-D[Math.abs(b[h&63])]/10+1000:0)+(h>>12>0?D[h>>12]:0); }
  private int ara(int d,int a,int c,int ply){ if(yari>=100) return 0; if(d<=0) return sakin(a,c,6); List<Integer> l=new ArrayList<>(); uret(l,false); sirala(l); boolean var=false; for(int h:l){ Satr n=sonra(h); if(!kuralli(n)) continue; var=true; int s=-n.ara(d-1,-c,-a,ply+1); if(s>=c) return s; if(s>a) a=s; } return var?a:cekili()?-20000+ply:0; }
  /** Her kurallı hamlenin puanı (hamleyi yapanın gözünden, 100 = bir piyon). Aynı konuma üçüncü kez dönmek 0 sayılır. */
  Map<Integer,Integer> puanla(int d){ Map<Integer,Integer> m=new LinkedHashMap<>(); for(int h:olur()){ Satr n=sonra(h); int t=0; String a=n.anahtar(); for(String x:gecmis) if(x.equals(a)) t++; m.put(h,t>=2?0:-n.ara(d-1,-99999,99999,1)-t*40); } return m; }
  int enIyi(int d){ int e=-1,p=-999999; for(Map.Entry<Integer,Integer> x:puanla(d).entrySet()) if(x.getValue()>p){ p=x.getValue(); e=x.getKey(); } return e; }
  /** Yeni başlayan biri gibi: puanlara seviyeye göre yanılma payı eklenir, en iyi görünen n hamle aday olur. Rakip yalnız şahla kaldıysa daha dikkatli. */
  List<Integer> adaylar(int seviye,int n,Random r){ seviye=Math.max(0,Math.min(KOR.length-1,seviye)); /* 1.7: çoğu hamlesine hiç bakmadan oynar, aday sayısı da az (yapay zekâ iyisini bulup güçlenmesin) */ if(r.nextInt(100)<KOR[seviye]){ List<Integer> o=new ArrayList<>(olur()); Collections.shuffle(o,r); return o.subList(0,Math.min(2,o.size())); } n=Math.min(n,3); Map<Integer,Integer> m=puanla(2); int tas=0; for(int t:b) if(t!=0&&(t>0)!=beyaz&&Math.abs(t)!=6) tas++; double pay=tas==0?60:PAY[seviye]; final Map<Integer,Double> g=new HashMap<>(); for(int h:m.keySet()) g.put(h,Math.min(1100,Math.max(-1100,m.get(h)))+r.nextGaussian()*pay); List<Integer> l=new ArrayList<>(m.keySet()); l.sort((x,y)->Double.compare(g.get(y),g.get(x))); return l.subList(0,Math.min(n,l.size())); }
  static final int[] KOR={85,78,70,62},PAY={900,900,900,900};

  private static final String[] DEN={"","'den ","'den ","'ten ","'ten ","'ten ","'dan ","'den ","'den "},E={"","'e","'ye","'e","'e","'e","'ya","'ye","'e"};
  static final String[] TAS={"","Piyon","At","Fil","Kale","Vezir","Şah"};
  /** Hamlenin çocuğun anlayacağı kısa anlatımı; yalnızca tahtada gerçekten olan şeyler */
  String anlat(int h){ int k=h&63,g=h>>6&63,t=Math.abs(b[k]); Satr n=sonra(h); StringBuilder s=new StringBuilder(); if(t==6&&Math.abs(g-k)==2) s.append(g>k?"kısa rok, şah güvene alınır":"uzun rok, şah güvene alınır"); else { s.append(TAS[t]).append(' ').append(ad(k)).append(DEN[8-k/8]).append(ad(g)).append(E[8-g/8]); int y=b[g]!=0?Math.abs(b[g]):t==1&&g==ep?1:0; if(y>0) s.append(", rakibin ").append(TAS[y].toLowerCase(new Locale("tr"))).append(y==1?"unu":y==4?"sini":y==5?"ini":y==3?"ini":"ını").append(" alır"); if(h>>12>0) s.append(", piyon ").append(TAS[h>>12].toLowerCase(new Locale("tr"))).append(" olur"); }
    if(n.cekili()) s.append(n.olur().isEmpty()?", ŞAH MAT":", şah çeker"); else if(t>1&&t<6&&b[g]==0&&gelisir(k,t)) s.append(", taş oyuna girer"); return s.toString(); }
  private boolean gelisir(int k,int t){ return k/8==(beyaz?7:0)&&(t==2||t==3); }
}
