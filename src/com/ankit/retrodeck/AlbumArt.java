package com.ankit.retrodeck;

import android.content.*;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import java.io.*;

final class AlbumArt {
 static final int MAX_PICTURE=4*1024*1024;
 static Bitmap get(Context context,PlayerService.Track track){
  if(track==null)return null;
  try { Bitmap b=embedded(track.path);if(b!=null)return b; }catch(Exception e){}catch(OutOfMemoryError e){}
  long album=-1;
  Cursor c=null;
  try{
   c=context.getContentResolver().query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,new String[]{"album_id"},"_data = ?",new String[]{track.path},null);
   if(c!=null&&c.moveToFirst())album=c.getLong(0);
  }catch(Exception e){}finally{if(c!=null)c.close();}
  if(album<0)return null;
  InputStream in=null;
  try{
   in=context.getContentResolver().openInputStream(ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"),album));
   if(in==null)return null;
   ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buffer=new byte[4096];int n;
   while((n=in.read(buffer))!=-1){if(out.size()+n>MAX_PICTURE)return null;out.write(buffer,0,n);}
   byte[] data=out.toByteArray();return decode(data,0,data.length);
  }catch(Exception e){return null;}catch(OutOfMemoryError e){return null;}finally{if(in!=null)try{in.close();}catch(IOException e){}}
 }
 static int sync(byte[] b,int p){return ((b[p]&127)<<21)|((b[p+1]&127)<<14)|((b[p+2]&127)<<7)|(b[p+3]&127);}
 static int be(byte[] b,int p,int n){int x=0;for(int i=0;i<n;i++)x=(x<<8)|(b[p+i]&255);return x;}
 static Bitmap embedded(String path)throws IOException{
  if(path==null||path.length()==0)return null;
  RandomAccessFile f=new RandomAccessFile(path,"r");
  Bitmap fallback=null;
  try{
   if(f.length()<10)return null;
   byte[] h=new byte[10];f.readFully(h);
   if(h[0]!='I'||h[1]!='D'||h[2]!='3')return null;
   int version=h[3]&255,flags=h[5]&255;
   if(version<2||version>4||(flags&128)!=0||(version==2&&(flags&64)!=0))return null;
   long end=Math.min(f.length(),10L+sync(h,6));if(end>16L*1024*1024||end<10)return null;
   if((flags&64)!=0){byte[] ext=new byte[4];f.readFully(ext);int extSize=version==4?sync(ext,0):be(ext,0,4)+4;if(extSize<4||10L+extSize>end)return null;f.seek(10L+extSize);}
   int header=version==2?6:10;
   while(f.getFilePointer()+header<=end){
    byte[] fr=new byte[header];f.readFully(fr);
    if(fr[0]==0)break;
    String id=new String(fr,0,version==2?3:4,"ISO-8859-1");
    int n=version==2?be(fr,3,3):(version==4?sync(fr,4):be(fr,4,4));
    long finish=f.getFilePointer()+n;if(n<=0||finish>end)break;
    boolean picture=("APIC".equals(id)||"PIC".equals(id));
    if(picture&&n<=MAX_PICTURE&&(version==2||fr[9]==0)){
     byte[] data=new byte[n];f.readFully(data);int[] result=pictureOffset(data,version);
     if(result!=null){
      Bitmap b=decode(data,result[0],data.length-result[0]);
      if(b!=null){if(result[1]==3){if(fallback!=null)fallback.recycle();return b;}if(fallback==null)fallback=b;else b.recycle();}
     }
    }
    f.seek(finish);
   }
   return fallback;
  }finally{f.close();}
 }
 static int[] pictureOffset(byte[] data,int version){
  if(data.length<8)return null;int encoding=data[0]&255,at=1;
  if(version==2)at=4;else{while(at<data.length&&data[at]!=0)at++;at++;}
  if(at>=data.length)return null;int kind=data[at++]&255;
  if(encoding==1||encoding==2){while(at+1<data.length&&(data[at]!=0||data[at+1]!=0))at+=2;at+=2;}
  else{while(at<data.length&&data[at]!=0)at++;at++;}
  if(at>=data.length)return null;return new int[]{at,kind};
 }
 static Bitmap decode(byte[] data,int offset,int length){
  if(length<8)return null;
  BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
  BitmapFactory.decodeByteArray(data,offset,length,o);
  if(o.outWidth<=0||o.outHeight<=0||o.outWidth>20000||o.outHeight>20000)return null;
  int sample=1;while(Math.max(o.outWidth,o.outHeight)/sample>160)sample*=2;
  o.inSampleSize=sample;o.inJustDecodeBounds=false;o.inPreferredConfig=Bitmap.Config.RGB_565;
  return BitmapFactory.decodeByteArray(data,offset,length,o);
 }
}