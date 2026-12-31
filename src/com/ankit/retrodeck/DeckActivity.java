package com.ankit.retrodeck;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.media.AudioManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import java.util.*;

public class DeckActivity extends Activity {
 Deck deck;
 public void onCreate(Bundle b){super.onCreate(b);setVolumeControlStream(AudioManager.STREAM_MUSIC); startService(new Intent(this,PlayerService.class));deck=new Deck();setContentView(deck);}
 void command(String a){startService(new Intent(this,PlayerService.class).setAction(a));}
 void select(int n){startService(new Intent(this,PlayerService.class).setAction("select").putExtra("index",n));}
 void seek(int p){startService(new Intent(this,PlayerService.class).setAction("seek").putExtra("position",p));}
 void library(){
  PlayerService s=PlayerService.current;
  if(s==null||s.tracks.isEmpty()){
   new AlertDialog.Builder(this).setTitle("No tapes loaded").setMessage("Insert a microSD card with MP3 files in its Music folder. If USB mass storage is enabled, turn it off or safely disconnect the USB cable. Then rescan.").setPositiveButton("Rescan",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){command("refresh");}}).setNegativeButton("Close",null).show();return;
  }
  final String[] names=new String[s.tracks.size()];for(int i=0;i<names.length;i++)names[i]=s.tracks.get(i).title;
  new AlertDialog.Builder(this).setTitle("TAPE LIBRARY  /  "+names.length).setSingleChoiceItems(names,s.index,new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){select(w);d.dismiss();}}).setNeutralButton("Rescan",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){command("refresh");}}).setNegativeButton("Close",null).show();
 }
 void settings(){
  final String[] options={"Scan music again","Open original home","Android settings","Stop playback"};
  new AlertDialog.Builder(this).setTitle("DECK MENU").setItems(options,new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
   if(w==0)command("refresh");else if(w==1)originalHome();else if(w==2)startActivity(new Intent(Settings.ACTION_SETTINGS));else command("stop");
  }}).setNegativeButton("Close",null).show();
 }
 void originalHome(){
  Intent home=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
  List<ResolveInfo> list=getPackageManager().queryIntentActivities(home,0);
  for(ResolveInfo item:list){if(!item.activityInfo.packageName.equals(getPackageName())){
   Intent i=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setClassName(item.activityInfo.packageName,item.activityInfo.name);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
   try{startActivity(i);return;}catch(Exception e){}
  }}
  startActivity(new Intent(Settings.ACTION_SETTINGS));
 }
 @Override public void onBackPressed(){settings();}
 class Deck extends View{
  final Paint p=new Paint(3);final Typeface mono=Typeface.create(Typeface.MONOSPACE,Typeface.BOLD), sans=Typeface.create(Typeface.SANS_SERIF,Typeface.BOLD);
  final int cream=0xffe8d5aa, amber=0xffffbe5c, black=0xff151713;float phase=0;
  String artPath=null;Bitmap artwork=null;long lastFrame=0;
  final RadialGradient vinylShade=new RadialGradient(135,154,90,new int[]{0xff222526,0xff151818,0xff343637,0xff101211},new float[]{0f,.39f,.85f,1f},Shader.TileMode.CLAMP);
  Deck(){super(DeckActivity.this);setFocusable(true);}
  void rect(Canvas c,float l,float t,float r,float b,float radius,int color){p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawRoundRect(new RectF(l,t,r,b),radius,radius,p);}
  void line(Canvas c,float x,float y,float x2,float y2,int color,float width){p.setColor(color);p.setStrokeWidth(width);c.drawLine(x,y,x2,y2,p);}
  void circle(Canvas c,float x,float y,float r,int color){p.setColor(color);c.drawCircle(x,y,r,p);}
  void label(Canvas c,String s,float x,float y,int size,int color,Typeface face){p.setTypeface(face);p.setTextSize(size);p.setColor(color);p.setTextAlign(Paint.Align.LEFT);p.setStyle(Paint.Style.FILL);c.drawText(s,x,y,p);}
  void center(Canvas c,String s,float x,float y,int size,int color){p.setTypeface(mono);p.setTextSize(size);p.setColor(color);p.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,p);p.setTextAlign(Paint.Align.LEFT);}
  String fit(String s,int size,float width){p.setTypeface(mono);p.setTextSize(size);if(p.measureText(s)<=width)return s;int n=p.breakText(s,true,width-18,null);return s.substring(0,Math.max(0,n))+"...";}
  void button(Canvas c,String s,float x,float y,float w,float h,boolean hi){rect(c,x,y,x+w,y+h,5,0xff080a09);rect(c,x+1,y+1,x+w-1,y+h-3,4,hi?0xffb87a34:0xff343934);line(c,x+6,y+3,x+w-6,y+3,hi?cream:0xff5d6358,1);center(c,s,x+w/2,y+h/2+5,hi?16:12,hi?black:cream);}
  void requestArtwork(final PlayerService.Track track){
   final String key=track==null?"":track.path;
   if(key.equals(artPath))return;artPath=key;
   if(artwork!=null){artwork.recycle();artwork=null;}
   if(track==null)return;
   new Thread(new Runnable(){public void run(){
    final Bitmap found=AlbumArt.get(DeckActivity.this,track);
    post(new Runnable(){public void run(){if(key.equals(artPath)){artwork=found;invalidate();}else if(found!=null)found.recycle();}});
   }},"Deck artwork").start();
  }
  void ring(Canvas c,float x,float y,float r,int color,float width){p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);p.setColor(color);c.drawCircle(x,y,r,p);p.setStyle(Paint.Style.FILL);}
  void arc(Canvas c,float x,float y,float r,float start,float sweep,int color,float width){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);p.setColor(color);c.drawArc(new RectF(x-r,y-r,x+r,y+r),start,sweep,false,p);p.setStyle(Paint.Style.FILL);}
  void drawTurntable(Canvas c,PlayerService.Track track,boolean play,float progress){
   float x=135,y=154,r=86;
   rect(c,16,63,304,254,13,0xff151613);rect(c,19,60,301,249,12,0xff805433);rect(c,24,65,296,244,10,0xffa26d40);
   for(int g=0;g<15;g++){float yy=74+g*11;line(c,29,yy,291,yy,0x33462b18,1);}
   rect(c,29,69,291,240,7,0xff292c29);line(c,34,72,286,72,0xff4c4c40,1);
   circle(c,x+2,y+3,r+4,0xff0b0e0b);circle(c,x,y,r+3,0xff858578);circle(c,x,y,r+1,0xff282c29);
   p.setShader(vinylShade);c.drawCircle(x,y,r,p);p.setShader(null);
   for(int i=0;i<19;i++){float rr=40+i*2.35f;ring(c,x,y,rr,i%3==0?0xff434846:0xff303533,i%3==0?.75f:.45f);}
   c.save();c.rotate(phase,x,y);
   arc(c,x,y,76,-110,27,0xff6a7069,1.6f);arc(c,x,y,71,-112,28,0xff525851,1f);arc(c,x,y,63,60,33,0xff535a54,1f);
   circle(c,x,y,39,0xff161a18);circle(c,x,y,36,0xffb9864d);
   if(artwork!=null&&!artwork.isRecycled()){
    BitmapShader sh=new BitmapShader(artwork,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
    Matrix m=new Matrix();float scale=70f/Math.min(artwork.getWidth(),artwork.getHeight());m.setScale(scale,scale);m.postTranslate(x-artwork.getWidth()*scale/2,y-artwork.getHeight()*scale/2);sh.setLocalMatrix(m);p.setShader(sh);p.setColor(0xffffffff);c.drawCircle(x,y,35,p);p.setShader(null);
   }else{
    circle(c,x,y,34,0xffd8b77b);ring(c,x,y,31,0xff926135,1);
    center(c,"RETRO",x,y-12,9,0xff2c2c20);center(c,"33 1/3",x,y+17,9,0xff2c2c20);
    if(track!=null&&track.title.length()>0)center(c,fit(track.title,7,50),x,y+27,7,0xff5d4527);
   }
   circle(c,x,y,3.6f,0xff0e130e);circle(c,x,y,1.8f,0xffd4d2bc);
   c.restore();
   ring(c,x,y,36.5f,0xff9c835a,.8f);
   // Vintage articulated metal tonearm. The stylus moves inward during the song.
   float pivotX=265,pivotY=93;float needleX=play||track!=null?205-31*progress:258;float needleY=play||track!=null?188+4*progress:215;
   float elbowX=253-19*progress,elbowY=137;
   circle(c,pivotX+2,pivotY+3,20,0xff101310);circle(c,pivotX,pivotY,19,0xff454943);circle(c,pivotX,pivotY,15,0xff827e6a);circle(c,pivotX,pivotY,11,0xff363b37);
   line(c,pivotX+2,pivotY+2,elbowX+2,elbowY+2,0xff0d110e,9);line(c,elbowX+2,elbowY+2,needleX+2,needleY+2,0xff0d110e,8);
   line(c,pivotX,pivotY,elbowX,elbowY,0xffaeafa0,6);line(c,elbowX,elbowY,needleX,needleY,0xffc6c7b5,5);
   line(c,pivotX-1,pivotY,elbowX-1,elbowY,0xfff0e6ca,1);line(c,elbowX-1,elbowY,needleX-1,needleY,0xfff0e6ca,1);
   circle(c,pivotX,pivotY,6,0xffd1ccb4);
   c.save();float angle=(float)Math.toDegrees(Math.atan2(needleY-elbowY,needleX-elbowX));c.translate(needleX,needleY);c.rotate(angle);
   rect(c,-7,-6,13,6,2,0xff171a18);rect(c,-5,-4,9,4,2,0xff70736a);line(c,10,1,14,1,0xffe9d5ad,1.5f);c.restore();
   rect(c,244,219,286,236,3,0xff111612);center(c,"33",255,231,9,cream);center(c,"RPM",276,231,7,0xffa1a18b);
   screw(c,26,68);screw(c,294,68);screw(c,26,240);screw(c,294,240);
  }
  void screw(Canvas c,float x,float y){circle(c,x,y,4,0xff4e4940);line(c,x-2,y-2,x+2,y+2,cream,1);line(c,x-2,y+2,x+2,y-2,cream,1);}
  String tm(int ms){int s=ms/1000;return (s/60)+":"+(s%60<10?"0":"")+(s%60);}
  @Override protected void onDraw(Canvas c){
   super.onDraw(c);c.drawColor(0xff111410);c.save();c.scale(getWidth()/320f,getHeight()/480f);
   PlayerService s=PlayerService.current;boolean play=s!=null&&s.playing;int pos=s==null?0:s.position(),dur=s==null?0:s.duration();float progress=dur<=0?0:Math.min(1f,pos/(float)dur);
   PlayerService.Track track=s==null?null:s.track(); requestArtwork(track);long now=android.os.SystemClock.uptimeMillis();if(play&&lastFrame!=0)phase=(phase+Math.min(now-lastFrame,150)*0.2f)%360;lastFrame=now;
   rect(c,8,8,312,472,13,0xff252a25);line(c,20,14,300,14,0xff53584d,1);
   label(c,"RETRO DECK",21,36,22,cream,sans);label(c,"A1+ / C-60",21,49,10,0xffa4a891,mono);
   circle(c,288,33,7,play?0xffff9c44:0xff5c5546);circle(c,288,33,3,play?0xffffe2a6:0xff3d3d31);
   drawTurntable(c,track,play,progress);
   rect(c,19,266,301,350,8,0xff080c08);rect(c,23,270,297,346,6,0xff182118);
   String st=s==null?"LOADING":s.status;label(c,st,32,286,12,amber,mono);String counter=track==null?(s==null?"":s.tracks.size()+" TRACKS"):(s.index+1)+"/"+s.tracks.size();
   p.setTypeface(mono);p.setTextSize(12);label(c,counter,288-p.measureText(counter),286,12,0xff8ba477,mono);
   label(c,fit(track==null?"NO TAPE SELECTED":track.title,16,253),32,309,16,0xffd0ec9c,mono);
   label(c,fit(track==null?"LOAD LOCAL MUSIC":track.artist,10,150),32,324,10,0xff8ca47b,mono);
   String time=tm(pos)+" / "+tm(dur);p.setTypeface(mono);p.setTextSize(10);label(c,time,288-p.measureText(time),324,10,0xffb2c389,mono);
   rect(c,32,333,288,341,3,0xff3c4938);if(progress>0)rect(c,32,333,32+256*progress,341,3,amber);circle(c,32+256*progress,337,4,amber);
   button(c,"|<<",18,360,49,54,false);button(c,"-10",71,360,45,54,false);button(c,play?"II":">",120,360,80,54,true);button(c,"+10",204,360,45,54,false);button(c,">>|",253,360,49,54,false);
   button(c,"LIBRARY",18,425,139,36,false);button(c,"MENU",163,425,139,36,false);
   c.restore();postInvalidateDelayed(play?85:300);
  }
  @Override public boolean onTouchEvent(MotionEvent e){
   if(e.getAction()==MotionEvent.ACTION_DOWN)return true;
   if(e.getAction()!=MotionEvent.ACTION_UP)return true;float x=e.getX()*320/getWidth(), y=e.getY()*480/getHeight();PlayerService s=PlayerService.current;
   if(y>=327&&y<=349&&x>=26&&x<=294&&s!=null&&s.duration()>0){seek((int)(Math.max(0,Math.min(1,(x-32)/256))*s.duration()));}
   else if(y>=355&&y<=418){if(x<69)command("previous");else if(x<119)command("rewind");else if(x<202){if(s!=null&&s.tracks.isEmpty())library();else command("toggle");}else if(x<251)command("forward");else command("next");}
   else if(y>=419&&y<=469){if(x<160)library();else settings();}
   else if(y>=60&&y<=253)library();
   invalidate();return true;
  }
 }
}