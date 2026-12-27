"""Zembo'nun bütün kareleri. Çizim araçları ciz5.py'de. Çıktı: kare/<sahne>_<n>.png + kare/liste.txt (ad w h ayakX ayakY)"""
import numpy as np, os, math, glob
import ciz5 as z, ciz3 as c3
from PIL import Image
T=z.T;k=z.k;K=z.K;C=(170,240,255);C2=(104,206,250);BE=(255,255,255)
GOZLUK=[False]
def yuz(t,cx,cy,g):
    goz,agiz=(g.split('+')+['gul'])[:2]
    d=t.kd(cx-16.5,cy-10,cx+16.5,cy+10.6,5.2); t.bas(d<0,K); t.bas(d<-1.3,(26,33,92)); t.bas((d<-1.3)&(d>-2.3)&((t.Y<cy-5)|(t.X<cx-13)),(46,58,136))
    if GOZLUK[0]:
        t.bas((abs(t.X-cx)<15.5)&(abs(t.Y-cy+4)<.75),BE)
        for q,c,c_ in((-7,(232,58,80),(255,138,146)),(7,(34,178,228),(146,230,252))):
            m=t.kd(cx+q-6.3,cy-6.6,cx+q+6.3,cy+3.4,2)<0; i=t.kd(cx+q-4.9,cy-5.2,cx+q+4.9,cy+2,1)<0; t.bas(m,BE); t.bas(i,c); t.bas(i&(abs((t.X-cx-q+2.2)+(t.Y-cy+2))<.8)&(t.Y<cy-.4),c_)
    else:
        kx,ky={'sol':(-2.6,0),'sag':(2.6,0),'yukari':(1.8,-1.8),'asagi':(0,1.8)}.get(goz,(0,0))
        for q in(-6.8,6.8):
            x=cx+q+kx;y=cy+ky
            if goz=='uyku': t.yay(x,cy-.4,3,2,1,.7,C)
            elif goz=='gul': t.yay(x,cy,3,2.8,-1,.75,C)
            elif goz=='kirp': t.bas((abs(t.X-x)<2.9)&(abs(t.Y-cy+.4)<.75),C)
            elif goz=='sikis':                      # > < gülmekten kısılmış
                s=1 if q<0 else -1; t.cizgi([(x-s*2.2,cy-3.4),(x+s*2,cy-.8),(x-s*2.2,cy+1.8)],.75,C)
            elif goz=='yari': m=t.kd(x-2,cy-1.6,x+2,cy+2.2,1.2)<0; t.bas(m,C); t.bas((abs(t.X-x)<2.9)&(abs(t.Y-cy+1.7)<.6),C2)
            elif goz=='saskin': m=((t.X-x)/3.1)**2+((t.Y-cy+1)/3.9)**2<1; t.bas(m,C); t.bas(((t.X-x)/1.4)**2+((t.Y-cy+1)/1.9)**2<1,(26,33,92))
            else: m=t.kd(x-1.85,y-4.4,x+1.85,y+2.2,1.3)<0; t.bas(m,C); t.bas(m&(t.Y>y+.6),C2); t.bas((abs(t.X-x+.9)<.6)&(abs(t.Y-y+3)<.75),BE)
    y=cy+(5.6 if GOZLUK[0] else 4.6)
    if agiz=='gul': t.yay(cx,y-.4,2.7,2,1,.7,C)
    elif agiz=='ac': m=((t.X-cx)/2.7)**2+((t.Y-y-.6)/2.5)**2<1; t.bas(m,C); t.bas(m&(t.Y>y+1.4),(255,130,150))
    elif agiz=='az': t.bas((abs(t.X-cx)<2.1)&(abs(t.Y-y-.4)<1.1),C)
    elif agiz=='kah': m=(((t.X-cx)/4.6)**2+((t.Y-y+1.2)/4.6)**2<1)&(t.Y>y-1.2); t.bas(m,C); t.bas(m&(t.Y>y+1.2),(255,130,150))
    elif agiz=='o': t.el(cx,y+.2,1.7,1.9,C); t.el(cx,y+.2,.7,.8,K)
    elif agiz=='esne': t.el(cx,y-.2,2.7,3.4,C); t.el(cx,y+.2,1.5,2.1,K)
    elif agiz=='duz': t.bas((abs(t.X-cx)<2.3)&(abs(t.Y-y-.4)<.7),C)
    elif agiz=='hart': t.cizgi([(cx-2.6,y),(cx-.9,y+1.3),(cx+.9,y),(cx+2.6,y+1.3)],.65,C)
c3.yuz=z.yuz=yuz
def ayaklar(t,cx,y,L=(0,0),R=(0,0)):
    for d,(ox,oy) in((-1,L),(1,R)): t.mavi(cx+d*6.2-4+ox,y+9+oy,cx+d*6.2+4+ox,y+17.5+oy,2.4)
def poz(g='acik+gul',sol=(3.6,7),sag=(3.6,7),bob=0,L=(0,0),R=(0,0),yat=0,harf=True,el=None,golge=True,kafax=0):
    t=T(100,100);cx=50;y=64; ayaklar(t,cx,y,L,R)
    z.beden(t,cx,y-bob,False,harf)
    if sol and sol[1]>0: z.kol(t,cx,y-bob,-1,*sol)
    if sag and sag[1]>0: z.kol(t,cx,y-bob,1,*sag)
    z.kafa(t,cx+kafax,y-18.5-bob*1.6-yat,g)
    if sol and sol[1]<=0: z.kol(t,cx,y-bob,-1,*sol)
    if sag and sag[1]<=0: z.kol(t,cx,y-bob,1,*sag)
    if golge: t.golge(cx,84.5,18)
    return t
def saat(i):
    t=T(100,100);cx=50;y=64;b=[0,.8][i]; ayaklar(t,cx,y); z.beden(t,cx,y-b,False,False); z.kafa(t,cx,43-b,'gul+gul')
    for d in(-1,1): t.kaps(cx+d*12,63.6-b,cx+d*9.6,74.4-b,3.3)
    for d in(-1,1): t.mavi(cx+d*5.3-4.6,72.4-b,cx+d*5.3+4.6,78-b,2.8,.5); t.bas((abs(t.X-cx-d*5.3)<2.9)&(abs(t.Y-73.6+b)<.7),z.L3)
    t.golge(cx,84.5,18); return t
SOFA=c3.Kl
def koltuk_arka(t,o):
    for x in(24,98): t.kutu(o+x-2,80,o+x+2,90,1,c3.Ah)
    t.kutu(o+14,36,o+107,78,9,SOFA); t.kutu(o+16,66,o+105,84,4,SOFA)
def koltuk_on(t,o): t.kutu(o+5,51,o+24,85,7,SOFA); t.kutu(o+97,51,o+116,85,7,SOFA)
def oturan(t,cx,g,b=0):
    z.beden(t,cx,59-b,False)
    for d in(-1,1): t.kutu(cx+d*5.6-3.9,69,cx+d*5.6+3.9,83,3.2,c3.B,l0=.8,l1=.14)
    z.kafa(t,cx,40-b*1.6,g)
def misir(t,bx):
    for x,y in((-7,57),(-3,54),(2,53.5),(6.5,56),(0,57.5),(-5,60),(4,60),(8,60)): t.lob([(bx+x-1.2,y,2.1),(bx+x+1.2,y-.6,2.2),(bx+x,y+1.2,2)],c3.Mi,.55,.8)
    e=10-(t.Y-60)*.13; ic=(t.Y>60)&(t.Y<79)&(abs(t.X-bx)<e); t.bas((t.Y>59.3)&(t.Y<80)&(abs(t.X-bx)<e+1),K)
    s=np.floor((t.X-bx)/e*3.5+.5).astype(int)%2==0; t.bas(ic&s,(224,58,70)); t.bas(ic&~s,(255,250,244)); t.bas(ic&s&((t.X-bx)/e>.55),(184,36,54)); t.bas(ic&~s&((t.X-bx)/e>.4),(222,220,232))
    t.kutu(bx-10.6,59,bx+10.6,62,1.2,c3.hx('E03A46','F25C66','FF8088'),.6)
def sinema(g,kol,b=0,gozluk=False):
    GOZLUK[0]=gozluk; t=T(120,100);cx=57; koltuk_arka(t,0); oturan(t,cx,g,b); koltuk_on(t,0); misir(t,83); z.kol(t,cx,57-b,-1,3.6,7)
    if kol==0: z.kol(t,cx,57-b,1,8.5,-1)                       # eli kovada
    else:
        z.kol(t,cx,57-b,1,2.6,-6.5)
        if kol==1: t.lob([(cx+9.4,50-b,1.9),(cx+12,49-b,2.1),(cx+11,51.4-b,1.8)],c3.Mi,.5,.8)
    t.golge(60,90.5,52); GOZLUK[0]=False; return t
def televizyon(t,x,ac,n=0):
    t.kutu(x+4,72,x+42,90,2,c3.Ah); t.kutu(x+17,64,x+29,73,1.5,c3.hx('23252F','2F3240','3C4052','4A4F66'))
    t.kutu(x,36,x+46,67,3,c3.hx('1B1D27','272A38','343849','454A60','5A6080'))
    x0,y0=round((x+3)*k),round(39*k);w,h=54,33; ek=np.zeros((h,w,3),int)
    if ac:
        for j in range(h): ek[j]=(104,190+j//2,250) if j<24 else ((94,200,92) if j<27 else (150,96,54))
        for bx,by in((6,5),(33,8)): s=(bx-n*3)%w; ek[by:by+3,max(0,s):s+9]=(236,248,255); ek[by-2:by,max(0,s+2):s+6]=(236,248,255)
        en=(46-n*7)%w; ek[19:24,en:min(w,en+5)]=(226,70,82); ek[20,en+1:en+2]=255; ek[20,min(w-1,en+3)]=255
        if n%4!=3: s=(30-n*7)%w; ek[10:13,s:min(w,s+3)]=(255,214,80)
        zy=(16,11,9,13)[n%4]; ek[zy:zy+5,12:19]=(88,134,252); ek[zy+1:zy+4,14:18]=(26,33,92); ek[zy+2,15]=ek[zy+2,17]=(170,240,255); ek[zy+5:zy+8,14:17]=(68,102,238)
    else: ek[:]=(18,22,38); [ek.__setitem__((slice(3+i,4+i),slice(12-i,18-i)),(44,52,84)) for i in range(9)]
    t.a[y0:y0+h,x0:x0+w,:3]=ek; t.a[y0:y0+h,x0:x0+w,3]=255
    t.kutu(x+9,76,x+34,84,1.5,c3.hx('C9D2E6','DDE4F2','EEF2FA','FFFFFF')); t.bas((abs(t.X-x-13)<.8)&(abs(t.Y-80)<.8),(80,230,120) if ac else (150,156,176)); t.bas((abs(t.X-x-23)<6)&(abs(t.Y-80)<.5),(120,128,156))
def kol_cihaz(t,x,y):
    t.kutu(x-8,y-3.4,x+8,y+3.4,3.2,c3.hx('2A2D3C','3A3F54','4C526C','636A8A')); t.bas((abs(t.X-x+4.6)<1.8)&(abs(t.Y-y)<.6)|(abs(t.X-x+4.6)<.6)&(abs(t.Y-y)<1.8),(214,222,240)); t.bas((abs(t.X-x-3.6)<.8)&(abs(t.Y-y-.8)<.8),(255,214,80)); t.bas((abs(t.X-x-5.8)<.8)&(abs(t.Y-y+.9)<.8),(240,84,96))
def konsol(n,g='sol+gul',b=0,zafer=False):
    t=T(172,100);o=54;cx=o+57; televizyon(t,3,True,n)
    P=[(38,81)]+[(38+i*2.6,86+2.4*math.sin(i/2.2)) for i in range(2,24)]+[(o+48,82),(cx-4,73)]
    koltuk_arka(t,o); oturan(t,cx,g,b); koltuk_on(t,o); t.cizgi(P,1.1,K); t.cizgi(P,.5,(120,128,156))
    if zafer:
        for d in(-1,1): z.kol(t,cx,57-b,d,7,-6.5)
        kol_cihaz(t,cx,74)
    else:
        kol_cihaz(t,cx,72+[0,.7][n%2])
        for d in(-1,1): t.kaps(cx+d*11.6,60,cx+d*9.6,70.6+[0,.8][(n+(d>0))%2],3.1)
    t.golge(28,90.5,24); t.golge(o+60,90.5,52); return t
def tak(n):                                     # konsolu televizyona bağlar
    t=T(172,100); televizyon(t,3,n==3,0); p=poz('sol+duz' if n<3 else 'gul+gul',(7.4,1.4) if n in(1,2) else (3.6,7),(3.6,7) if n<3 else (8,-5.5),[0,.8,0,.8][n],golge=False)
    dx=[34,17,14,24][n]; a=p.a; H,Wd=a.shape[:2]; x0=round(dx*k); y0=round(6*k)
    ex=x0+Wd; m=a[:H-y0,:,3]>0; q=t.a[y0:,x0:ex]; q[m]=a[:H-y0][m]
    if n in(1,2):
        hx=dx+50-19.5; P=[(37,80),(42,86),(hx-3,85),(hx+1,72)]; t.cizgi(P,1.1,K); t.cizgi(P,.5,(120,128,156)); t.kutu(hx-4,69,hx+1,73,1,c3.hx('C9D2E6','FFFFFF'),.7)
    t.golge(28,90.5,24); t.golge(dx+50,90.5,18); return t
def yatak(g,zn,el=True,otur=0,takke=True):
    t=T(120,100)
    t.kutu(5,38,14,90,3.5,c3.Ah); t.kutu(12,72,108,85,1.5,c3.Ah); t.kutu(12,62,107,76,4,c3.Be); t.kutu(14,50,52,68,8,c3.Be)
    kx,ky=40+otur*3,46-otur*6
    if otur: z.beden(t,kx,ky+20,False)
    z.kafa(t,kx,ky,g)
    if takke:
        P_=[(kx+a,ky+b) for a,b in((-19,-18),(-13,-29),(-2,-37),(11,-39),(16,-33),(15,-26),(19,-18))]
        im=Image.new('L',(t.w*k,t.h*k));from PIL import ImageDraw
        ImageDraw.Draw(im).polygon([(x*k,y*k) for x,y in P_],fill=255); m=np.array(im)>0; s=np.floor((t.Y-ky+(t.X-kx)*.25+60)/4.2).astype(int)%2==0
        for a,b in zip(P_,P_[1:]): t.cizgi([a,b],1.15,K)
        t.bas(m&s,(68,104,242));t.bas(m&~s,(206,224,255)); t.kutu(kx-21,ky-21,kx+21,ky-15,3,c3.Be); t.lob([(kx+17,ky-31,4.4)],c3.Be)
    t.kutu(106,54,115,90,3.5,c3.Ah); t.kutu(38,62,109,85,7,c3.B,l0=.62,l1=.12); t.kutu(37,61,109,69,4,c3.Be)
    for x,y in((48,75),(60,80),(73,74),(86,80),(98,75)):
        a=np.arctan2(t.Y-y,t.X-x);r=np.hypot(t.X-x,t.Y-y); t.bas(r<1.5+.85*np.cos(5*(a+np.pi/2)),(255,216,92))
    if el and not otur: t.lob([(61,63,4)],c3.B); t.lob([(52,64,3.8)],c3.B)
    if otur:
        for d in(-1,1): t.kaps(kx+d*11,ky+23,kx+d*(18 if g.startswith('gul') else 13),ky+(15 if g.startswith('gul') else 30),3.2)
    for q,(x,y,b,r) in enumerate(((72,44,4,.6),(82,31,6,.8),(95,14,9,1.05))):
        if q<zn: t.cizgi([(x,y),(x+b,y),(x,y+b),(x+b,y+b)],r+.7,K); t.cizgi([(x,y),(x+b,y),(x,y+b),(x+b,y+b)],r,BE)
    t.golge(60,90.5,54); return t
def bulut(n):                                   # "puf" bulutu: açılır, dağılır
    t=T(120,100); R=(9,17,23,24,22)[n]; rng=np.random.default_rng(7)
    G=c3.hx('AFC2EE','CBD8F8','E2EAFD','F3F7FF','FFFFFF')
    if n<3: t.lob([(60+R*1.15*math.cos(a)*(1.1),56+R*.8*math.sin(a),R*.62) for a in np.linspace(0,6.28,9)[:-1]]+[(60,56,R*1.05)],G,1.15,2)
    else:
        for a in np.linspace(0,6.28,(10,9)[n-3])[:-1]:
            u=R*(1.45,1.95)[n-3]; r=(8,4.2)[n-3]; t.lob([(60+u*1.15*math.cos(a+n),56+u*.78*math.sin(a+n),r),(60+u*1.15*math.cos(a+n)+r*.8,56+u*.78*math.sin(a+n)+1,r*.7)],G,1.15,1.6)
    return t
def dugme(ad):
    t=T(26,26); t.kutu(2,2,24,24,8,c3.hx('1C2247','232A58','2B3468','36407C'),1.15)
    if ad=='yaz': t.cizgi([(8,18),(17,9)],2,C); t.cizgi([(8.2,17.8),(8.8,17.2)],1.2,BE); t.cizgi([(17.6,8.4),(18,8)],1.6,(255,214,80))
    elif ad=='gonder':
        t.cizgi([(7,13),(18,13)],1.2,C); t.cizgi([(13.5,8),(18.6,13),(13.5,18)],1.2,C)
    elif ad=='konus':
        t.kutu(10.4,6,15.6,14.6,2.5,[C],0,l0=0,l1=0); t.yay(13,13,5,4.4,1,.7,BE); t.bas((abs(t.X-13)<.7)&(t.Y>17)&(t.Y<20),BE); t.bas((abs(t.X-13)<3)&(abs(t.Y-20)<.7),BE)
    return t
A='acik+gul'
S={
'dur':[poz(A),poz(A,bob=.8),poz(A),poz('kirp+gul',bob=.8)],
'yuru':[poz('sag+gul',(5.5,5),(1.5,7.5),0,(0,-2.4),(0,0)),poz('sag+gul',bob=1.2),poz('sag+gul',(1.5,7.5),(5.5,5),0,(0,0),(0,-2.4)),poz('sag+gul',bob=1.2)],
'yurul':[poz('sol+gul',(1.5,7.5),(5.5,5),0,(0,0),(0,-2.4)),poz('sol+gul',bob=1.2),poz('sol+gul',(5.5,5),(1.5,7.5),0,(0,-2.4),(0,0)),poz('sol+gul',bob=1.2)],
'selam':[poz(A,sag=(8,-5.5)),poz('gul+ac',sag=(5,-8.5),bob=.8)],
'tut':[poz('saskin+o',(8,-5.5),(8,-5.5),0,(-1,1),(1,-1),golge=False),poz('saskin+o',(7,-7),(7,-7),0,(1,-1),(-1,1),golge=False)],
'konus':[poz('acik+az'),poz('acik+ac',(4.5,5.5),(4.5,5.5),.8),poz('acik+gul',bob=.8),poz('gul+ac',(4,6.5),(5.5,4))],
'dusun':[poz('yukari+duz',sag=(-1.5,-5.5)),poz('yukari+az',sag=(-1.5,-5.5),bob=.8)],
'dinle':[poz('acik+gul',sag=(9.4,-9),kafax=-1.2),poz('acik+az',sag=(9.4,-9),bob=.8,kafax=-1.2)],
'gul':[poz('sikis+kah',(1,6),(1,6)),poz('sikis+kah',(1.5,5),(1.5,5),1.4)],
'zipla':[poz('gul+ac',(8,-5.5),(8,-5.5),0),poz('gul+ac',(7,-8),(7,-8),6,(0,-7),(0,-7))],
'esne':[poz('yari+duz'),poz('uyku+esne',sag=(-1,-6.5),bob=1),poz('uyku+esne',sag=(-1,-6.5),bob=1.4)],
'saat':[saat(0),saat(1)],
'sinema':[sinema('acik+gul',2),sinema('acik+gul',0,.6),sinema('acik+ac',1),sinema('kirp+duz',2,.6)],
'sinemag':[sinema('acik+gul',2,0,True),sinema('acik+gul',0,.6,True),sinema('acik+ac',1,0,True),sinema('acik+duz',2,.6,True)],
'kahkaha':[sinema('sikis+kah',2),sinema('sikis+kah',2,1.4)],
'kahkahag':[sinema('sikis+kah',2,0,True),sinema('sikis+kah',2,1.4,True)],
'tak':[tak(0),tak(1),tak(2),tak(3)],
'konsol':[konsol(0),konsol(1),konsol(2,'sol+duz'),konsol(3,'sol+gul')],
'zafer':[konsol(0,'gul+kah',0,True),konsol(1,'gul+kah',1.4,True)],
'uyu':[yatak('uyku+o',0),yatak('uyku+duz',1),yatak('uyku+o',2),yatak('uyku+duz',3)],
'uyan':[yatak('yari+duz',0),yatak('yari+esne',0,otur=1),yatak('gul+gul',0,otur=1)],
'puf':[bulut(i) for i in range(5)],
'dyaz':[dugme('yaz')],'dkonus':[dugme('konus')],'dgonder':[dugme('gonder')],
}
if __name__=='__main__':
    for f in glob.glob('kare/*'): os.remove(f)
    L=[]
    AILE=dict(sinema='s',sinemag='s',kahkaha='s',kahkahag='s',konsol='k',zafer='k',uyu='y',uyan='y')
    aile=lambda ad,F: AILE.get(ad) or ('m' if F[0].w==100 else ad)
    MASKE={}
    for ad,F in S.items(): q=aile(ad,F); m=np.max([f.a[:,:,3] for f in F],0)>0; MASKE[q]=MASKE[q]|m if q in MASKE else m
    for ad,F in S.items():
        a=MASKE[aile(ad,F)]; y,x=np.where(a); x0,x1,y0,y1=x.min(),x.max()+1,y.min(),y.max()+1
        for i,f in enumerate(F): Image.fromarray(f.a[y0:y1,x0:x1].round().clip(0,255).astype('uint8'),'RGBA').save(f'kare/{ad}_{i}.png',optimize=True)
        orta=round((dict(konsol=111,zafer=111,tak=60).get(ad,60 if F[0].w==120 else F[0].w/2))*k); taban=round((90.5 if F[0].w>=120 else 84.5)*k)
        L.append(f"{ad} {len(F)} {x1-x0} {y1-y0} {orta-x0} {taban-y0} {round(50*k)-x0} {round(61.6*k)-y0}")
    # rakamlar: çerçeveli, saatte ve başka yerde kullanılır
    for s in '0123456789:':
        n=np.zeros((17,12,4),'uint8'); 
        class R: a=np.zeros((17,12,4))
        r=R(); r.a=np.zeros((17,12,4))
        if s==':': r.a[5:7,2:4]=r.a[10:12,2:4]=(255,255,255,255)
        else: z.buyuk(r,5 if s=='1' else 2,2,s) if s!='1' else z.buyuk(r,2,2,s)
        m=r.a[:,:,3]>0; p=np.pad(m,1); g=p[1:-1,1:-1]|p[2:,1:-1]|p[:-2,1:-1]|p[1:-1,2:]|p[1:-1,:-2]|p[2:,2:]|p[:-2,:-2]|p[2:,:-2]|p[:-2,2:]
        r.a[g&~m]=(28,46,150,255); Image.fromarray(r.a.astype('uint8'),'RGBA').save('kare/r_'+('iki' if s==':' else s)+'.png')
    open('kare/liste.txt','w').write('\n'.join(L)+'\n'); print('\n'.join(L))
    # bakış sayfası
    W=2000;sx=sy=10;hh=0;pg=Image.new('RGB',(W,2600),(44,46,58))
    for ad,F in S.items():
        for i in range(len(F)):
            im=Image.open(f'kare/{ad}_{i}.png');im=im.resize((im.width*2,im.height*2),0)
            if sx+im.width>W: sx=10;sy+=hh+8;hh=0
            pg.paste(im,(sx,sy),im);sx+=im.width+10;hh=max(hh,im.height)
    pg.crop((0,0,W,sy+hh+10)).save('sayfa.png')
