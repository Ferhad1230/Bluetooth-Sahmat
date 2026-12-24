package az.chess;
import java.util.*;
class Chess {
 char[] b = ("rnbqkbnr"+"pppppppp"+"........"+"........"+"........"+"........"+"PPPPPPPP"+"RNBQKBNR").toCharArray();
 boolean white=true;
 int ep=-1, rights=15, half=0;
 Map<String,Integer> repeats=new HashMap<>();
 Chess(){record();}
 Chess(Chess c){b=c.b.clone();white=c.white;ep=c.ep;rights=c.rights;half=c.half;}
 boolean side(char p,boolean w){return p!='.' && Character.isUpperCase(p)==w;}
 boolean inside(int r,int c){return r>=0&&r<8&&c>=0&&c<8;}
 boolean attacks(int a,int z){
  char p=Character.toLowerCase(b[a]); int r=z/8-a/8,c=z%8-a%8;
  if(r==0&&c==0)return false;
  if(p=='p')return r==(Character.isUpperCase(b[a])?-1:1)&&Math.abs(c)==1;
  if(p=='n')return Math.abs(r*c)==2;
  if(p=='k')return Math.max(Math.abs(r),Math.abs(c))==1;
  boolean diag=Math.abs(r)==Math.abs(c),straight=r==0||c==0;
  if(!((p=='b'&&diag)||(p=='r'&&straight)||(p=='q'&&(diag||straight))))return false;
  int dr=Integer.signum(r),dc=Integer.signum(c),i=a/8+dr,j=a%8+dc;
  while(i!=z/8||j!=z%8){if(b[i*8+j]!='.')return false;i+=dr;j+=dc;}return true;
 }
 boolean attacked(int z,boolean by){for(int i=0;i<64;i++)if(side(b[i],by)&&attacks(i,z))return true;return false;}
 boolean check(boolean w){int k=-1;for(int i=0;i<64;i++)if(b[i]==(w?'K':'k'))k=i;return k<0||attacked(k,!w);}
 boolean pseudo(int a,int z){
  if(a<0||a>=64||z<0||z>=64||a==z||!side(b[a],white)||side(b[z],white)||Character.toLowerCase(b[z])=='k')return false;
  char p=Character.toLowerCase(b[a]);int r=z/8-a/8,c=z%8-a%8;
  if(p=='p'){int d=white?-1:1;if(c==0&&b[z]=='.')return r==d||(r==2*d&&a/8==(white?6:1)&&b[a+8*d]=='.');return r==d&&Math.abs(c)==1&&(b[z]!='.'||z==ep);}
  if(p=='k'&&r==0&&Math.abs(c)==2){
   int base=white?60:4,bit=white?(c>0?1:2):(c>0?4:8),rook=base+(c>0?3:-4);
   if(a!=base||(rights&bit)==0||b[rook]!=(white?'R':'r')||check(white))return false;
   int d=Integer.signum(c);for(int i=a+d;i!=rook;i+=d)if(b[i]!='.')return false;
   Chess t=new Chess(this);t.b[a]='.';t.b[a+d]=b[a];return !t.attacked(a+d,!white);
  }
  return attacks(a,z);
 }
 void apply(int a,int z){
  char p=b[a],capt=b[z];int oldep=ep;ep=-1;
  if(Character.toLowerCase(p)=='p'){
   if(z==oldep&&b[z]=='.')b[z+(white?8:-8)]='.';
   if(Math.abs(z-a)==16)ep=(a+z)/2;
  }
  if(Character.toLowerCase(p)=='k'){
   rights &= white?~3:~12;
   if(Math.abs(z-a)==2){int r=z>a?a+3:a-4;b[(a+z)/2]=b[r];b[r]='.';}
  }
  if(a==63||z==63)rights&=~1;if(a==56||z==56)rights&=~2;
  if(a==7||z==7)rights&=~4;if(a==0||z==0)rights&=~8;
  b[a]='.';b[z]=p;
  if(p=='P'&&z/8==0)b[z]='Q';if(p=='p'&&z/8==7)b[z]='q';
  half=(Character.toLowerCase(p)=='p'||capt!='.')?0:half+1;
  white=!white;
 }
 boolean legal(int a,int z){if(!pseudo(a,z))return false;Chess t=new Chess(this);t.apply(a,z);return !t.check(white);}
 boolean hasMove(){for(int a=0;a<64;a++)if(side(b[a],white))for(int z=0;z<64;z++)if(legal(a,z))return true;return false;}
 String key(){
  int e=-1;
  if(ep>=0){for(int a=0;a<64;a++)if(Character.toLowerCase(b[a])=='p'&&legal(a,ep)){e=ep;break;}}
  return new String(b)+white+":"+rights+":"+e;
 }
 void record(){String k=key();repeats.put(k,repeats.getOrDefault(k,0)+1);}
 String result(){
  if(!hasMove())return check(white)?(white?"Qara qalib gəldi":"Ağ qalib gəldi"):"Pat — heç-heçə";
  if(half>=100||repeats.getOrDefault(key(),0)>=3)return "Heç-heçə";
  int minors=0;boolean bishops=true;int color=-1;
  for(int i=0;i<64;i++){char p=Character.toLowerCase(b[i]);if(p=='.'||p=='k')continue;if(p!='b'&&p!='n')return "";minors++;if(p!='b')bishops=false;else{int col=(i/8+i%8)%2;if(color<0)color=col;else if(color!=col)bishops=false;}}
  if(minors<=1||bishops)return "Heç-heçə";
  return "";
 }
}
