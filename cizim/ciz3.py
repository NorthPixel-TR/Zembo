import numpy as np
from PIL import Image, ImageDraw, ImageFont
k=4
K=(16,22,64)
def hx(*a): return [tuple(int(s[i:i+2],16) for i in(0,2,4)) for s in a]
B=hx('2338B8','3250D6','4468F2','5C84FF','7EA4FF','A8C8FF')
Kl=hx('123F86','1A55AC','226CCB','3484E2','5AA2F2','84BEFB')
Ah=hx('5E3518','7A4822','955B2E','AF7140','C68A56','DDA673')
Be=hx('B4C0DE','CBD6EE','DFE8F8','EEF4FD','F9FBFF','FFFFFF')
Mi=hx('D9A94E','EFC873','FBE09E','FFF0C4','FFF8E0','FFFFFF')
Ek=hx('0B1030','0E1540','121B50','17235F','1F2E74','2A3D8C')
C=(120,240,255);C2=(60,160,230);PE=(255,122,168);W=(255,255,255)
class T:
    def __init__(s,w,h):
        s.w,s.h=w,h; s.a=np.zeros((h*k,w*k,4),float); s.Y,s.X=np.mgrid[0:h*k,0:w*k]; s.X=(s.X+.5)/k; s.Y=(s.Y+.5)/k
    def bas(s,m,c,o=1.):
        m=np.asarray(m); al=o if np.isscalar(o) else o[m]
        ea=s.a[m][:,3]/255; na=al+ea*(1-al)
        rg=(np.array(c,float)*(np.reshape(al,(-1,1)) if not np.isscalar(al) else al)+s.a[m][:,:3]*(ea*(1-al))[:,None])/np.maximum(na,1e-6)[:,None]
        s.a[m]=np.concatenate([rg,(na*255)[:,None]],1)
    def ton(s,m,l,t):
        q=np.clip((l*len(t)).astype(int),0,len(t)-1)
        for i,c in enumerate(t): s.bas(m&(q==i),c)
    def lob(s,L,t,ken=.8,k0=1.6):      # yumuşak birleşen toplar
        g=np.zeros_like(s.X);nx=g.copy();ny=g.copy();enb=g-99
        for c in L:
            x,y,r=c[:3]; ry=c[3] if len(c)>3 else r
            dx,dy=(s.X-x)/r,(s.Y-y)/ry; d=(1-np.hypot(dx,dy))*min(r,ry); e=np.exp(np.clip(d/k0,-30,30)); g+=e; nx+=e*dx; ny+=e*dy; enb=np.maximum(enb,d)
        nx/=np.maximum(g,1e-9);ny/=np.maximum(g,1e-9)
        s.bas(enb>-ken,K); s.ton(enb>0,.56-.30*nx-.46*ny,t)
    def kaps(s,x0,y0,x1,y1,r,t,ken=.8):
        dx,dy=x1-x0,y1-y0; u=np.clip(((s.X-x0)*dx+(s.Y-y0)*dy)/(dx*dx+dy*dy+1e-9),0,1)
        px,py=s.X-x0-u*dx,s.Y-y0-u*dy; d=np.hypot(px,py)
        s.bas(d<r+ken,K); s.ton(d<r,.58-.3*px/r-.4*py/r,t)
    def kd(s,x0,y0,x1,y1,r):
        cx,cy=(x0+x1)/2,(y0+y1)/2; qx=abs(s.X-cx)-(x1-x0)/2+r; qy=abs(s.Y-cy)-(y1-y0)/2+r
        return np.hypot(np.maximum(qx,0),np.maximum(qy,0))+np.minimum(np.maximum(qx,qy),0)-r
    def kutu(s,x0,y0,x1,y1,r,t,ken=.8,o=1.,l0=.72,l1=.2):
        d=s.kd(x0,y0,x1,y1,r); 
        if ken: s.bas((d<ken)&(d>=0),K)
        l=l0+(l1-l0)*(s.Y-y0)/(y1-y0)+np.where(d>-1.2,.14*np.sign((y0+y1)/2-s.Y),0)
        if o==1: s.ton(d<0,l,t)
        else: s.bas(d<0,t[0],o)
    def cizgi(s,P_,r,c):
        for (x0,y0),(x1,y1) in zip(P_,P_[1:]):
            dx,dy=x1-x0,y1-y0; u=np.clip(((s.X-x0)*dx+(s.Y-y0)*dy)/(dx*dx+dy*dy+1e-9),0,1); s.bas(np.hypot(s.X-x0-u*dx,s.Y-y0-u*dy)<r,c)
    def el(s,x,y,rx,ry,c): s.bas(((s.X-x)/rx)**2+((s.Y-y)/ry)**2<1,c)
    def yay(s,x,y,rx,ry,yon,r,c):
        A=np.linspace(np.pi,2*np.pi,14) if yon<0 else np.linspace(np.pi,0,14); s.cizgi([(x+rx*np.cos(a),y+ry*np.sin(a)) for a in A],r,c)
    def golge(s,x,y,rx):
        m=((s.X-x)/rx)**2+((s.Y-y)/2.6)**2; h=s.a[:,:,3]==0
        s.bas((m<1)&h,(0,0,0),.22); 
def yuz(t,cx,cy,g):
    t.kutu(cx-17,cy-8.6,cx+17,cy+9.6,5.4,Ek,.9,l0=.8,l1=.1)
    t.cizgi([(cx-12,cy-6.4),(cx-7,cy-6.6)],.55,(96,126,214))
    for d in(-6.8,6.8):
        x=cx+d
        if g=='uyku': t.yay(x,cy,2.6,1.7,1,.6,C)
        elif g=='gul': t.yay(x,cy,2.7,2.8,-1,.7,C)
        elif g=='acik':
            t.el(x,cy-1.2,2.05,3.4,C); t.bas((((t.X-x)/2.05)**2+((t.Y-cy+1.2)/3.4)**2<1)&(t.Y>cy+.4),(86,200,246)); t.el(x-.6,cy-2.6,.75,1,W)
    if g=='uyku': t.el(cx,cy+5,1.5,1.7,C); t.el(cx,cy+5,.8,1,Ek[0])
    else:
        yy=cy+(4.6 if g=='gozluk' else 3.4); m=(((t.X-cx)/3.4)**2+((t.Y-yy)/3.8)**2<1)&(t.Y>yy); t.bas(m,C)
    if g=='gozluk':
        t.cizgi([(cx-15.5,cy-4),(cx+15.5,cy-4)],.7,W)
        for d,c,c_ in((-7,(238,62,84),(255,120,130)),(7,(36,186,232),(130,226,250))):
            t.kutu(cx+d-6.3,cy-6,cx+d+6.3,cy+3.4,2.2,[W],.4,l0=0,l1=0); t.kutu(cx+d-5.2,cy-4.9,cx+d+5.2,cy+2.3,1.5,[c],0,l0=0,l1=0); t.cizgi([(cx+d-3.6,cy-.6),(cx+d-.8,cy-3.6)],.7,c_)
def kafa(t,cx,cy,g):
    t.lob([(cx,cy+1,19,16),(cx-17.5,cy+1,9.6),(cx+17.5,cy+1,9.6),(cx-13,cy-8,9.6),(cx+14,cy-7.5,9.2),(cx+1,cy-12.5,10.8),(cx-10.5,cy+8,8.8),(cx+10.5,cy+8,8.8)],B,.8,2.6)
    t.cizgi([(cx-5,cy-21.4),(cx-1.5,cy-22.3)],.7,(214,232,255)); t.cizgi([(cx-17,cy-14.2),(cx-14.6,cy-15.9)],.6,(214,232,255))
    yuz(t,cx,cy+1,g)
def beden(t,cx,y,ayak=True):
    if ayak:
        for d in(-1,1): t.kutu(cx+d*5.2-3.9,y+10,cx+d*5.2+3.9,y+20,2.6,B,l0=.6,l1=.1)
    t.kutu(cx-10.5,y-3,cx+10.5,y+14.5,5.6,B,l0=.86,l1=.24)
    t.cizgi([(cx-2.8,y+3.6),(cx+2.8,y+3.6),(cx-2.8,y+9.8),(cx+2.8,y+9.8)],.8,W)
def kol(t,cx,y,d,dx,dy,r=3):      # kısa tombul kol, parmaksız
    t.kaps(cx+d*10,y+3,cx+d*(10+dx),y+3+dy,r,B)
def avuc(t,x,y,yon):              # küçük avuç, içi yukarı
    t.lob([(x,y,5.6,3.6)],B); t.el(x,y-1.5,4,1.35,(206,226,255))
SEG={'0':'abcdef','1':'bc','2':'abged','3':'abgcd','4':'fgbc','5':'afgcd','6':'afgedc','7':'abc','8':'abcdefg','9':'abcdfg'}
def rakam(t,x,y,s,r,c,w=6,h=5.6):
    q=.9; P_=dict(a=((q,0),(w-q,0)),b=((w,q),(w,h-q)),c=((w,h+q),(w,2*h-q)),d=((q,2*h),(w-q,2*h)),e=((0,h+q),(0,2*h-q)),f=((0,q),(0,h-q)),g=((q,h),(w-q,h)))
    for z in SEG[s]: (a,b),(e,f)=P_[z]; t.cizgi([(x+a,y+b),(x+e,y+f)],r,c)
def selam():
    t=T(100,100);cx=50; beden(t,cx,62); kol(t,cx,62,-1,3.6,7); kafa(t,cx,43.5,'acik'); kol(t,cx,62,1,8,-5.5,3.1); t.golge(cx,83.5,19); return t
def saat():
    t=T(100,100);cx=50; beden(t,cx,60); kafa(t,cx,41,'gul')
    for d in(-1,1): t.kaps(cx+d*10,64,cx+d*16.5,75,3,B)
    d0=t.kd(cx-22,59.5,cx+22,73,3.6); u=(78-t.Y)/7
    for d in(-1,1): m=(u>0)&(u<1)&(abs(t.X-cx-d*15.5)<3.6+u*4); t.bas(m,C,np.round(np.clip(.6*(1-u*.7),0,1)*7)/7)
    t.bas((d0>0)&(d0<3.6),(90,200,255),np.round(np.clip(.42*(1-d0/3.6),0,1)*8)/8)
    t.bas(d0<0,(8,14,46),1); t.bas((d0<0)&(d0>-.85),C)
    x=cx-17
    for s in '17:45':
        if s==':': t.el(x+.6,64.4,.95,.95,W);t.el(x+.6,68.1,.95,.95,W);x+=3.9
        else: rakam(t,x,62.2,s,1.45,(40,120,200),4.6,4.05);rakam(t,x,62.2,s,.8,(178,250,255),4.6,4.05);x+=8
    for q in(-1,1): avuc(t,cx+q*15.5,79,q)
    for x,y,r in((cx-31,56,1.3),(cx+32,61,1),(cx+30,52.5,.8),(cx-32,69,.8)): t.cizgi([(x-r*1.6,y),(x+r*1.6,y)],.4,W);t.cizgi([(x,y-r*1.6),(x,y+r*1.6)],.4,W)
    t.golge(cx,85,20); return t
def koltuk():
    t=T(120,100);cx=57
    for x in(24,98): t.kutu(x-2,80,x+2,90,1,Ah)
    t.kutu(14,36,107,78,9,Kl); t.cizgi([(60,38),(60,60)],.35,Kl[0]); t.kutu(16,66,105,84,4,Kl)
    beden(t,cx,57,False)
    for d in(-1,1): t.kutu(cx+d*5.6-3.9,69,cx+d*5.6+3.9,83,3.2,B,l0=.8,l1=.14)
    kafa(t,cx,37.5,'gozluk')
    t.kutu(5,51,24,85,7,Kl); t.kutu(97,51,116,85,7,Kl); bx=83
    for x,y in((-7,57),(-3,54),(2,53.5),(6.5,56),(0,57.5),(-5,60),(4,60),(8,60)): t.lob([(bx+x-1.2,y,2.1),(bx+x+1.2,y-.6,2.2),(bx+x,y+1.2,2)],Mi,.55,.8)
    e=10-(t.Y-60)*.13; ic=(t.Y>60)&(t.Y<79)&(abs(t.X-bx)<e); dis=(t.Y>59.3)&(t.Y<79.8)&(abs(t.X-bx)<e+.8); t.bas(dis,K)
    s=np.floor((t.X-bx)/e*3.5+.5).astype(int)%2==0; t.bas(ic&s,(224,58,70)); t.bas(ic&~s,(255,250,244)); t.bas(ic&s&((t.X-bx)/e>.55),(184,36,54)); t.bas(ic&~s&((t.X-bx)/e>.4),(222,220,232))
    t.kutu(bx-10.6,59,bx+10.6,62,1.2,hx('E03A46','F25C66','FF8088'),.6)
    kol(t,cx,57,-1,3.6,7); kol(t,cx,57,1,4.6,-7.5,3)
    t.lob([(cx+12.2,47.4,1.9),(cx+14.6,46.4,2.1),(cx+14,48.6,1.8)],Mi,.5,.8)
    t.golge(60,90.5,52); return t
def yatak():
    t=T(120,100)
    t.kutu(5,38,14,90,3.5,Ah); t.kutu(12,72,108,85,1.5,Ah); t.kutu(12,62,107,76,4,Be); t.kutu(14,50,52,68,8,Be)
    kafa(t,40,46,'uyku')
    P_=[(21,28),(27,17),(38,9),(51,7),(56,13),(55,20),(59,28)]
    im=Image.new('L',(t.w*k,t.h*k));ImageDraw.Draw(im).polygon([(x*k,y*k) for x,y in P_],fill=255); m=np.array(im)>0
    s=np.floor((t.Y+t.X*.25)/4.2).astype(int)%2==0
    for a,b in zip(P_,P_[1:]): t.cizgi([a,b],.8,K)
    t.bas(m&s,(68,104,242));t.bas(m&~s,(206,224,255)); t.kutu(19,25,61,31,3,Be); t.lob([(57,15,4.4)],Be)
    t.kutu(106,54,115,90,3.5,Ah); t.kutu(38,62,109,85,7,B,l0=.62,l1=.12); t.kutu(37,61,109,69,4,Be)
    for x,y in((48,75),(60,80),(73,74),(86,80),(98,75)):
        a=np.arctan2(t.Y-y,t.X-x);r=np.hypot(t.X-x,t.Y-y); t.bas(r<1.5+.85*np.cos(5*(a+np.pi/2)),(255,216,92))
    t.lob([(61,63,4)],B); t.lob([(52,64,3.8)],B)
    for x,y,b,r in((72,44,4,.6),(82,31,6,.8),(95,14,9,1.05)): t.cizgi([(x,y),(x+b,y),(x,y+b),(x+b,y+b)],r+.5,K); t.cizgi([(x,y),(x+b,y),(x,y+b),(x+b,y+b)],r,W)
    t.golge(60,90.5,54); return t
if __name__=='__main__':
    F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',46)
    a=Image.new('RGBA',(2060,1780),(24,26,38,255));d=ImageDraw.Draw(a)
    for n,(f,ad) in enumerate(((selam,'Selam!'),(saat,'Saat kaç?'),(koltuk,'Video izlerken'),(yatak,'Uyku vakti'))):
        t=f(); x0=20+(n%2)*1020;y0=20+(n//2)*880
        d.rounded_rectangle((x0,y0,x0+1000,y0+860),40,fill=(44,46,58,255))
        i=Image.fromarray(t.a.round().clip(0,255).astype('uint8'),'RGBA'); i.save(f.__name__+'.png'); r=i.resize((i.width*2,i.height*2),0)
        a.alpha_composite(r,(x0+(1000-r.width)//2,y0+5)); d.text((x0+500,y0+815),ad,font=F,fill=(214,228,255,255),anchor='mm')
    a.convert('RGB').save('zembo3.png')
