import numpy as np, ciz3 as c3
from PIL import Image, ImageDraw, ImageFont
k=1.35
K=(12,16,48);O=1.15
D2,D1,M,L1,L2,L3,MOR=(52,78,214),(68,102,238),(88,134,252),(130,166,255),(174,196,255),(224,230,255),(146,104,238)
T0=c3.T
class T(T0):
    def __init__(s,w,h):
        s.w,s.h=w,h; H,Wd=round(h*k),round(w*k); s.a=np.zeros((H,Wd,4),float); s.Y,s.X=np.mgrid[0:H,0:Wd]; s.X=(s.X+.5)/k; s.Y=(s.Y+.5)/k
    def boya(s,d,nx,ny,q=1.):     # tek renk gövde + sol üstte parlama kümesi, sağ altta gölge, sol altta mor kenar
        i=d>0; l=-(.62*nx+.78*ny); s.bas(i,M)
        s.bas(i&(d<4.6*q)&(l<-.30),D1); s.bas(i&(d<2.1*q)&(l<-.42),D2)
        s.bas(i&(d<1.5*q)&(nx<-.45)&(ny>.12),MOR)
        s.bas(i&(d<6.*q)&(l>.72),L1); s.bas(i&(d>.7*q)&(d<4.6*q)&(l>.86),L2); s.bas(i&(d>.7*q)&(d<3.2*q)&(l>.95),L3)
    def bulut(s,Ls):              # her tomurcuk ayrı top; aralarında koyu kıvrım
        ds=[];ns=[]
        for x,y,rx,ry in Ls:
            dx,dy=(s.X-x)/rx,(s.Y-y)/ry; r=np.hypot(dx,dy)+1e-9; ds.append((1-r)*min(rx,ry)); ns.append((dx/r,dy/r))
        ds=np.array(ds); e=ds.max(0); b=ds.argmax(0); s.bas(e>-O,K)
        kn=np.pad(e>0,1); d=np.zeros_like(e); m=e>0; n=0      # kenara gerçek uzaklık
        while m.any() and n<40:
            d[m]+=1/k; p=np.pad(m,1); m=m&p[:-2,1:-1]&p[2:,1:-1]&p[1:-1,:-2]&p[1:-1,2:]; n+=1
        nx=np.choose(b,[a[0] for a in ns]); ny=np.choose(b,[a[1] for a in ns]); s.boya(d,nx,ny)
        p=np.pad(b,1,mode='edge'); sinir=(b!=p[1:-1,2:])|(b!=p[2:,1:-1]); s.bas((e>0)&sinir&(d<7.5)&(d>.7),D1)
    def kaps(s,x0,y0,x1,y1,r,t=None,ken=O):
        dx,dy=x1-x0,y1-y0; u=np.clip(((s.X-x0)*dx+(s.Y-y0)*dy)/(dx*dx+dy*dy+1e-9),0,1)
        rr=r*(.78+.3*u); px,py=s.X-x0-u*dx,s.Y-y0-u*dy; q=np.hypot(px,py)+1e-9; s.bas(q<rr+ken,K); s.boya(np.where(q<rr,rr-q,0),px/q,py/q,.55)
    def mavi(s,x0,y0,x1,y1,r,q=.62):
        d=-s.kd(x0,y0,x1,y1,r); s.bas(d>-O,K); cx,cy=(x0+x1)/2,(y0+y1)/2; nx,ny=(s.X-cx)/((x1-x0)/2),(s.Y-cy)/((y1-y0)/2); h=np.hypot(nx,ny)+1e-9; s.boya(np.where(d>0,d,0),nx/h,ny/h,q)
    def kutu(s,x0,y0,x1,y1,r,t,ken=O,o=1.,l0=.72,l1=.2):
        if t is c3.B: return s.mavi(x0,y0,x1,y1,r)
        T0.kutu(s,x0,y0,x1,y1,r,t,ken and (O if ken>.5 else ken),o,l0,l1)
    def lob(s,L,t,ken=.8,k0=1.6):
        if t is c3.B: return s.bulut([(c[0],c[1],c[2],c[3] if len(c)>3 else c[2]) for c in L])
        T0.lob(s,L,t,ken,k0)
def yuz(t,cx,cy,g):
    C=(170,240,255)
    d=t.kd(cx-16.5,cy-10,cx+16.5,cy+10.6,5.2); t.bas(d<0,K); t.bas(d<-1.3,(26,33,92)); t.bas((d<-1.3)&(d>-2.3)&((t.Y<cy-5)|(t.X<cx-13)),(46,58,136))
    for q in(-6.8,6.8):
        x=cx+q
        if g=='uyku': t.yay(x,cy-.4,3,2,1,.7,C)
        elif g=='gul': t.yay(x,cy,3,2.8,-1,.75,C)
        elif g=='acik': m=t.kd(x-1.85,cy-4.4,x+1.85,cy+2.2,1.3)<0; t.bas(m,C); t.bas(m&(t.Y>cy+.6),(104,206,250)); t.bas((abs(t.X-x+.9)<.6)&(abs(t.Y-cy+3)<.75),(255,255,255))
    if g=='uyku': t.el(cx,cy+5.2,1.5,1.5,C); t.el(cx,cy+5.2,.6,.6,K)
    elif g=='gozluk': m=(abs(t.X-cx)<3.2-(t.Y-cy-5.2)*.5)&(t.Y>cy+5.2)&(t.Y<cy+8); t.bas(m,C)
    else: t.yay(cx,cy+4.2,2.7,2,1,.7,C)
    if g=='gozluk':
        W=(255,255,255); t.bas((abs(t.X-cx)<15.5)&(abs(t.Y-cy+4)<.75),W)
        for q,c,c_ in((-7,(232,58,80),(255,138,146)),(7,(34,178,228),(146,230,252))):
            m=t.kd(cx+q-6.3,cy-6.6,cx+q+6.3,cy+3.4,2)<0; i=t.kd(cx+q-4.9,cy-5.2,cx+q+4.9,cy+2,1)<0; t.bas(m,W); t.bas(i,c); t.bas(i&(abs((t.X-cx-q+2.2)+(t.Y-cy+2))<.8)&(t.Y<cy-.4),c_)
def kafa(t,cx,cy,g):
    t.bulut([(cx,cy+3,20,14.5),(cx-13.5,cy+6.5,13,11),(cx+13.5,cy+6.5,13,11),(cx-18.5,cy-3,10.6,10.4),(cx+18.5,cy-2,10.4,10.6),(cx+9.5,cy-11.5,11,10.5),(cx-6,cy-13.5,12.5,11.5)])
    yuz(t,cx,cy+1.5,g)
def beden(t,cx,y,ayak=True,z=True):
    if ayak:
        for d in(-1,1): t.mavi(cx+d*6.2-4,y+9,cx+d*6.2+4,y+17.5,2.4)
    t.mavi(cx-11,y-4,cx+11,y+12.2,7)
    if not z: return
    W=(255,255,255); x0=round((cx-3)*k);y0=round((y+2.2)*k); 
    for j,sat in enumerate(('1111111','1111111','0000110','0001100','0011000','0110000','1111111','1111111')):
        for i,b in enumerate(sat):
            if b=='1': t.a[y0+j,x0+i]=(*W,255)
def kol(t,cx,y,d,dx,dy,r=3): t.kaps(cx+d*11.2,y+.5,cx+d*(11.2+dx),y+1+dy,3.3)
def avuc(t,x,y,yon): t.mavi(x-5.4,y-3.2,x+5.4,y+3.2,3.1,.5); t.bas((abs(t.X-x)<3.4)&(abs(t.Y-y+1.6)<.8),L3)
def rakam(t,x,y,s,r,c,w=6,h=5.6):
    if r>1: return
    q=1/k; X0=round(x*k);Y0=round(y*k); S={'a':(1,0,5,2),'b':(4,1,6,6),'c':(4,6,6,11),'d':(1,10,5,12),'e':(0,6,2,11),'f':(0,1,2,6),'g':(1,5,5,7)}
    for z in c3.SEG[s]: a,b,e,f=S[z]; t.a[Y0+b:Y0+f,X0+a:X0+e]=(*c,255)
for n in('T','yuz','kafa','beden','kol','avuc','rakam','k','K'): setattr(c3,n,globals()[n])
def saat():                        # kollar normal boyda öne uzanır; üstünde yalnızca parlayan rakamlar
    t=T(100,100);cx=50; beden(t,cx,64,True,False); kafa(t,cx,43,'gul')
    for d in(-1,1): t.kaps(cx+d*12,63.6,cx+d*9.6,74.4,3.3)
    n=T(100,100); X=round((cx-17.8)*k); Y=round(61.6*k)
    for q in '17:45':
        if q==':': n.a[Y+3:Y+5,X:X+2]=n.a[Y+8:Y+10,X:X+2]=(255,255,255,255); X+=4
        else: buyuk(n,X,Y,q); X+=11
    m=n.a[:,:,3]>0
    def genis(m):
        p=np.pad(m,1); return p[1:-1,1:-1]|p[2:,1:-1]|p[:-2,1:-1]|p[1:-1,2:]|p[1:-1,:-2]|p[2:,2:]|p[:-2,:-2]|p[2:,:-2]|p[:-2,2:]
    t.bas(genis(m)&~m,(28,46,150)); t.a[m]=n.a[m]
    for d in(-1,1): t.mavi(cx+d*5.3-4.6,72.4,cx+d*5.3+4.6,78,2.8,.5); t.bas((abs(t.X-cx-d*5.3)<2.9)&(abs(t.Y-73.6)<.7),L3)
    t.golge(cx,84,19); return t
YUK=0
def buyuk(t,X0,Y0,s):
    S={'a':(0,0,8,2),'b':(6,0,8,7),'c':(6,6,8,13),'d':(0,11,8,13),'e':(0,6,2,13),'f':(0,0,2,7),'g':(0,5,8,7)}
    if s=='1': X0-=3
    for z in c3.SEG[s]: a,b,e,f=S[z]; t.a[Y0+b:Y0+f,X0+a:X0+e]=(176,248,255,255)
c3.saat=saat
_n=Image.new
def yeni(mod,boy,*a,**kw): return _n(mod,tuple(int(round(q)) for q in boy),*a,**kw)
Image.new=yeni
if __name__=='__main__':
    F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',46)
    a=Image.new('RGBA',(2060,1780),(24,26,38,255));dr=ImageDraw.Draw(a)
    for n,(f,ad) in enumerate(((c3.selam,'Selam!'),(c3.saat,'Saat kaç?'),(c3.koltuk,'Video izlerken'),(c3.yatak,'Uyku vakti'))):
        t=f(); x0=20+(n%2)*1020;y0=20+(n//2)*880
        dr.rounded_rectangle((x0,y0,x0+1000,y0+860),40,fill=(44,46,58,255))
        i=Image.fromarray(t.a.round().clip(0,255).astype('uint8'),'RGBA'); i.save('5'+f.__name__+'.png'); r=i.resize((i.width*6,i.height*6),0)
        a.alpha_composite(r,(x0+(1000-r.width)//2,y0-12)); dr.text((x0+500,y0+815),ad,font=F,fill=(214,228,255,255),anchor='mm')
    a.convert('RGB').save('zembo5.png')
