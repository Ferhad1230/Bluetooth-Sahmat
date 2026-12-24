package az.chess;
import java.util.*;
/** English draughts, played on the dark squares of an 8x8 board. */
class Dama {
 char[] b=new char[64];
 boolean white=true;
 int chain=-1, quiet=0;
 Map<String,Integer> positions=new HashMap<>();
 Dama(){
  Arrays.fill(b,'.');
  for(int i=0;i<64;i++)if((i/8+i%8)%2==1){
   if(i/8<3)b[i]='b';else if(i/8>4)b[i]='w';
  }
  record();
 }
 boolean side(char p,boolean w){return w?(p=='w'||p=='W'):(p=='b'||p=='B');}
 boolean king(char p){return p=='W'||p=='B';}
 boolean direction(char p,int dr){return king(p)||dr==(side(p,true)?-1:1);}
 boolean jump(int a,int z){
  if(a<0||a>=64||z<0||z>=64||!side(b[a],white)||b[z]!='.')return false;
  int dr=z/8-a/8,dc=z%8-a%8;
  return Math.abs(dr)==2&&Math.abs(dc)==2&&direction(b[a],Integer.signum(dr))
   &&side(b[(a+z)/2],!white);
 }
 boolean jumpsFrom(int a){
  if(a<0||a>=64)return false;
  for(int z=0;z<64;z++)if(jump(a,z))return true;
  return false;
 }
 boolean mustJump(){if(chain>=0)return true;for(int a=0;a<64;a++)if(jumpsFrom(a))return true;return false;}
 boolean legal(int a,int z){
  if(a<0||a>=64||z<0||z>=64||!side(b[a],white)||b[z]!='.'||(chain>=0&&a!=chain))return false;
  if(jump(a,z))return true;
  int dr=z/8-a/8,dc=z%8-a%8;
  return Math.abs(dr)==1&&Math.abs(dc)==1&&direction(b[a],dr)&&!mustJump();
 }
 void apply(int a,int z){
  char p=b[a];boolean capture=jump(a,z);
  b[a]='.';b[z]=p;
  if(capture)b[(a+z)/2]='.';
  boolean crown=!king(p)&&(side(p,true)?z/8==0:z/8==7);
  if(crown)b[z]=side(p,true)?'W':'B';
  quiet=(capture||!king(p))?0:quiet+1;
  if(capture&&!crown&&jumpsFrom(z)){chain=z;return;}
  chain=-1;white=!white;
 }
 String key(){return new String(b)+white;}
 void record(){if(chain<0){String k=key();positions.put(k,positions.getOrDefault(k,0)+1);}}
 String result(){
  for(int a=0;a<64;a++)if(side(b[a],white))for(int z=0;z<64;z++)if(legal(a,z))return quiet>=80||positions.getOrDefault(key(),0)>=3?"Heç-heçə":"";
  return white?"Qara qalib gəldi":"Ağ qalib gəldi";
 }
}
