package com.zembo.maskot;
import android.content.Context; import android.graphics.*; import android.view.View; import java.util.*;
/** Küçük piksel simgeler. Her dize bir satır; # dolu piksel. Dokunma alanı 44 dp. */
final class Simge extends View {
  private static final Map<String,String[]> R=new HashMap<>();
  static { R.put("menu",new String[]{"...........","###########","###########","...........","...........","########...","########...","...........","...........","###########","###########"});
    R.put("yeni",new String[]{".......##..","......####.",".####..####",".#....#.##.",".#...###...",".#..###..#.",".#..##...#.",".#.......#.",".#.......#.",".#########.","..........."});
    R.put("buyut",new String[]{".....######",".........##","........#.#",".......#..#","......#...#","#....#.....","#...#......","#..#.......","#.#........","##.........","######....."});
    R.put("ses",new String[]{"....#......","...##...#..","..###....#.","#####..#..#","#####...#.#","#####...#.#","#####...#.#","#####..#..#","..###....#.","...##...#..","....#......"});
    R.put("sessiz",new String[]{"....#......","...##......","..###......","#####.#...#","#####..#.#.","#####...#..","#####..#.#.","#####.#...#","..###......","...##......","....#......"});
    R.put("cop",new String[]{"...#####...","...#...#...","###########",".#.......#.",".#.#.#.#.#.",".#.#.#.#.#.",".#.#.#.#.#.",".#.#.#.#.#.",".#.......#.",".#########.","..........."});
    R.put("ayar",new String[]{"...........","..###......","###.#######","..###......","...........","......###..","#######.###","......###..","...........","...........","..........."});
    R.put("ara",new String[]{"..####.....",".#....#....","#......#...","#......#...","#......#...","#......#...",".#....#....","..####.#...",".......##..","........##.",".........##"}); }
  private String[] s; private final Paint p=new Paint(); private final int o,kutu;
  Simge(Context c,String ad,int renk){ super(c); s=R.get(ad); p.setColor(renk); float d=getResources().getDisplayMetrics().density; o=Math.max(1,Math.round(d*1.75f)); kutu=Math.round(d*44); setClickable(true); android.util.TypedValue t=new android.util.TypedValue(); if(c.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless,t,true)) setBackgroundResource(t.resourceId); }
  void ad(String a){ s=R.get(a); invalidate(); }
  @Override protected void onMeasure(int a,int b){ setMeasuredDimension(kutu,kutu); }
  @Override protected void onDraw(Canvas c){ int x0=(kutu-11*o)/2,y0=x0; for(int y=0;y<s.length;y++) for(int x=0;x<s[y].length();x++) if(s[y].charAt(x)=='#') c.drawRect(x0+x*o,y0+y*o,x0+(x+1)*o,y0+(y+1)*o,p); }
}
