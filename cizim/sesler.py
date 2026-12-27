import numpy as np, wave
R=22050; r=np.random.default_rng(3)
def yaz(ad,x,g=.8):
    x=x/max(1e-9,abs(x).max())*g; x[-200:]*=np.linspace(1,0,200)
    w=wave.open(f'ses/{ad}.wav','wb'); w.setnchannels(1);w.setsampwidth(2);w.setframerate(R); w.writeframes((x*32767).astype('<i2').tobytes()); w.close()
T=lambda s: np.arange(int(R*s))/R
def suz(x,a):                       # tek kutuplu alçak geçiren
    y=np.empty_like(x);s=0
    for i,v in enumerate(x): s+=a*(v-s);y[i]=s
    return y
def nota(f,s,tur='kare',d=6):
    t=T(s);p=np.cumsum(np.full(t.size,f))/R if np.isscalar(f) else np.cumsum(np.interp(t,np.linspace(0,s,len(f)),f))/R
    w=np.sign(np.sin(2*np.pi*p))*.5 if tur=='kare' else (2*abs(2*(p%1)-1)-1 if tur=='uc' else np.sin(2*np.pi*p))
    return w*np.exp(-d*t)*np.minimum(1,t*300)
def kat(L):                         # (başlangıç, dizi)
    n=max(int(b*R)+x.size for b,x in L);o=np.zeros(n)
    for b,x in L: i=int(b*R);o[i:i+x.size]+=x
    return o
t=T(.42); yaz('puf',suz(r.normal(0,1,t.size),.16)*np.exp(-9*t)*np.minimum(1,t*60)+.25*np.sin(2*np.pi*(170*t-120*t*t))*np.exp(-10*t),.6)
yaz('dokun',nota([420,860],.11,'uc',14),.5)
yaz('zipla',nota([300,760],.2,'uc',7),.5)
yaz('selam',kat([(0,nota(659,.16,'uc',9)),(.1,nota(880,.16,'uc',9)),(.2,nota(1175,.34,'uc',7))]),.55)
yaz('ding',kat([(0,nota(1319,.5,'sin',6)),(.12,nota(1760,.7,'sin',5))]),.45)
def ses(f0,s,F,d=0):                # basit ünlü: darbe dizisi + iki tını süzgeci
    t=T(s);p=np.cumsum(np.interp(t,np.linspace(0,s,len(f0)),f0))/R; x=(p%1<.12)*1.-.12; o=np.zeros_like(x)
    for f,b in F:
        a=np.exp(-np.pi*b/R);c1=2*a*np.cos(2*np.pi*f/R);c2=-a*a;y1=y2=0
        for i,v in enumerate(x): y=v+c1*y1+c2*y2;y2=y1;y1=y;o[i]+=y*(1-a)
    return o*np.sin(np.pi*np.clip(t/s,0,1))**.6*np.exp(-d*t)
A=((1150,170),(1900,220),(3300,300));L=[]
for i,f in enumerate((520,560,540,500,470,430)):
    h=suz(r.normal(0,1,int(R*.05)),.6)*.03;L+=[(i*.17,h*np.linspace(0,1,h.size)),(i*.17+.035,ses([f*1.12,f*.86],.115,A)*(1-.08*i))]
yaz('gul',kat(L),.75)
yaz('esne',ses([330,430,400,300,230],1.5,((900,160),(1500,200),(3000,300)))+suz(r.normal(0,1,int(R*1.5)),.4)*.01,.45)
t=T(1.25); yaz('horla',suz(r.normal(0,1,t.size),.12)*(np.sin(np.pi*t/1.25)**2)*(1+.6*np.sign(np.sin(2*np.pi*27*t))),.28)
L=[(b,(lambda n:suz(r.normal(0,1,n),.75)*np.exp(-60*np.arange(n)/R))(int(R*.06))*g) for b,g in zip(np.cumsum(r.uniform(.03,.09,9)),r.uniform(.4,1,9))]; yaz('citir',kat(L),.4)
M=(523,659,784,1047,784,988,1175,1319);yaz('konsol',kat([(i*.11,nota(f,.13,'kare',9)) for i,f in enumerate(M)]),.28)
yaz('zafer',kat([(i*.12,nota(f,.2 if i<4 else .6,'kare',5)) for i,f in enumerate((523,659,784,1047,1319))]),.32)
yaz('tak',kat([(0,suz(r.normal(0,1,900),.5)*np.exp(-np.arange(900)/120)),(.07,nota([180,120],.08,'uc',20))]),.5)
yaz('gun',kat([(i*.16,nota(f,.5,'sin',5)) for i,f in enumerate((523,659,784,1047))]),.4)
yaz('ninni',kat([(i*.34,nota(f,.6,'sin',3.5)) for i,f in enumerate((784,659,784,659,587,523))]),.35)
