package com.ankit.retrodeck;

import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import java.io.File;
import java.util.*;

public class PlayerService extends Service implements MediaPlayer.OnCompletionListener, MediaPlayer.OnErrorListener, AudioManager.OnAudioFocusChangeListener {
 public static PlayerService current;
 public static class Track {
  final Uri uri; final String title,artist,path;
  Track(Uri u,String t,String a,String p){uri=u;title=t;artist=a;path=p;}
 }
 final ArrayList<Track> tracks=new ArrayList<Track>();
 int index=-1; MediaPlayer player; AudioManager audio; String status="INSERT TAPE";
 boolean playing=false; boolean foreground=false;
 final BroadcastReceiver noisy=new BroadcastReceiver(){public void onReceive(Context c,Intent i){if(playing)pause();}};
 final BroadcastReceiver media=new BroadcastReceiver(){public void onReceive(Context c,Intent i){if(!playing)refresh();}};
 @Override public void onCreate(){
  super.onCreate(); current=this; audio=(AudioManager)getSystemService(AUDIO_SERVICE);
  registerReceiver(noisy,new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY));
  IntentFilter f=new IntentFilter(); f.addAction(Intent.ACTION_MEDIA_MOUNTED);f.addAction(Intent.ACTION_MEDIA_UNMOUNTED);f.addAction(Intent.ACTION_MEDIA_EJECT);f.addDataScheme("file");registerReceiver(media,f);
  refresh();
 }
 public IBinder onBind(Intent i){return null;}
 @Override public int onStartCommand(Intent i,int flags,int id){
  if(i!=null && i.getAction()!=null){String a=i.getAction();
   if("toggle".equals(a))toggle(); else if("next".equals(a))skip(1);else if("previous".equals(a))skip(-1);
   else if("seek".equals(a))seek(i.getIntExtra("position",0));else if("rewind".equals(a))seek(position()-10000);else if("forward".equals(a))seek(position()+10000);
   else if("select".equals(a))open(i.getIntExtra("index",0));else if("refresh".equals(a))refresh();
   else if("stop".equals(a)){release();status="STOPPED";stopSelf();}
  }
  return START_NOT_STICKY;
 }
 void query(Uri uri,HashSet<String> paths){
  Cursor c=null;try{
   String[] p={"_id","title","artist","_data"};
   c=getContentResolver().query(uri,p,null,null,"title ASC");
   if(c!=null && c.moveToFirst()) do {
    String path=c.getString(3); if(path==null || path.length()==0 || !paths.add(path.toLowerCase(Locale.US)))continue;
    String title=c.getString(1), artist=c.getString(2);
    if(title==null||title.trim().length()==0)title=new File(path).getName();
    if(artist==null||artist.equals("<unknown>"))artist="LOCAL AUDIO";
    tracks.add(new Track(ContentUris.withAppendedId(uri,c.getLong(0)),title,artist,path));
   }while(c.moveToNext());
  }catch(Exception e){}finally{if(c!=null)c.close();}
 }
 void scan(File dir,HashSet<String> paths,int depth){
  if(depth<0||tracks.size()>=3000||dir==null||new File(dir,".nomedia").exists())return;
  File[] files=dir.listFiles();if(files==null)return;
  for(File file:files){if(tracks.size()>=3000)break;
   if(file.isDirectory()){if(!file.getName().startsWith(".")&&depth>0)scan(file,paths,depth-1);continue;}
   String name=file.getName(), lower=name.toLowerCase(Locale.US);
   if(!lower.matches(".*\\.(mp3|wav|ogg|m4a|aac|amr|flac)$"))continue;
   String p=file.getAbsolutePath();if(!paths.add(p.toLowerCase(Locale.US)))continue;
   tracks.add(new Track(Uri.fromFile(file),name.substring(0,name.lastIndexOf('.')),"LOCAL AUDIO",p));
  }
 }
 void refresh(){
  String selected=index>=0&&index<tracks.size()?tracks.get(index).path:null;
  tracks.clear();HashSet<String> seen=new HashSet<String>();
  query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,seen);
  File root=Environment.getExternalStorageDirectory();
  scan(root,seen,0);scan(new File(root,"Music"),seen,5);scan(new File(root,"music"),seen,5);
  Collections.sort(tracks,new Comparator<Track>(){public int compare(Track a,Track b){return a.title.compareToIgnoreCase(b.title);}});
  index=-1;for(int i=0;i<tracks.size();i++)if(tracks.get(i).path.equals(selected)){index=i;break;}
  if(index<0&&!playing&&player!=null)release();
  if(!playing)status=tracks.isEmpty()?"INSERT TAPE":(player==null?"READY":"PAUSED");
 }
 Track track(){return index>=0&&index<tracks.size()?tracks.get(index):null;}
 void open(int n){
  if(tracks.isEmpty()){status="NO MUSIC";return;}release();index=((n%tracks.size())+tracks.size())%tracks.size();
  try{
   player=new MediaPlayer();player.setAudioStreamType(AudioManager.STREAM_MUSIC);player.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);
   player.setDataSource(this,tracks.get(index).uri);player.setOnCompletionListener(this);player.setOnErrorListener(this);player.prepare();resume();
  }catch(Exception e){release();status="CANNOT PLAY";android.util.Log.w("RetroDeck","Unable to open audio",e);}
 }
 void resume(){
  if(player==null)return;
  if(audio.requestAudioFocus(this,AudioManager.STREAM_MUSIC,AudioManager.AUDIOFOCUS_GAIN)!=AudioManager.AUDIOFOCUS_REQUEST_GRANTED){status="AUDIO BUSY";return;}
  try{player.start();playing=true;status="PLAYING";notifyPlaying();}catch(Exception e){release();status="CANNOT PLAY";}
 }
 void pause(){
  if(player!=null)try{player.pause();}catch(Exception e){}
  playing=false;status="PAUSED";audio.abandonAudioFocus(this);if(foreground){stopForeground(true);foreground=false;}
 }
 void toggle(){if(playing)pause();else if(player!=null)resume();else open(index<0?0:index);}
 void skip(int offset){if(!tracks.isEmpty())open(index<0?0:index+offset);}
 int position(){try{return player==null?0:player.getCurrentPosition();}catch(Exception e){return 0;}}
 int duration(){try{return player==null?0:player.getDuration();}catch(Exception e){return 0;}}
 void seek(int ms){try{if(player!=null)player.seekTo(Math.min(Math.max(ms,0),duration()));}catch(Exception e){}}
 void release(){if(player!=null){try{player.release();}catch(Exception e){}player=null;}playing=false;if(audio!=null)audio.abandonAudioFocus(this);if(foreground){stopForeground(true);foreground=false;}}
 void notifyPlaying(){
  Track t=track();Notification n=new Notification(android.R.drawable.ic_media_play,"Retro Deck",System.currentTimeMillis());
  n.flags|=Notification.FLAG_ONGOING_EVENT;
  PendingIntent pi=PendingIntent.getActivity(this,0,new Intent(this,DeckActivity.class),0);
  n.setLatestEventInfo(this,t==null?"Retro Deck":t.title,"Playing local music",pi);
  startForeground(17,n);foreground=true;
 }
 public void onCompletion(MediaPlayer p){if(p==player)skip(1);}
 public boolean onError(MediaPlayer p,int w,int extra){if(p==player){release();status="CANNOT PLAY";}return true;}
 public void onAudioFocusChange(int f){if(f<0&&playing)pause();}
 @Override public void onDestroy(){release();unregisterReceiver(noisy);unregisterReceiver(media);current=null;super.onDestroy();}
}