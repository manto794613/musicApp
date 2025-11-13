package com.cool.music.activity.user;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.alibaba.fastjson.JSONObject;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.cool.music.R;
import com.cool.music.activity.user.fragment.HomeFragment;
import com.cool.music.activity.user.fragment.LikeFragment;
import com.cool.music.activity.user.fragment.MyFragment;
import com.cool.music.bean.MessageEvent;
import com.cool.music.bean.MusicBean;
import com.cool.music.dao.MusicDao;
import com.cool.music.dao.PlayMusicDao;

import com.cool.music.until.Tools;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.source.ProgressiveMediaSource;
import com.google.android.exoplayer2.upstream.DefaultDataSource;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.File;
import java.util.List;

public class UserManageActivity extends AppCompatActivity {

    private String musicId;
    Handler handler;
    public static ExoPlayer player;

    public static SeekBar seekBar;
    Runnable  updateSeekBarRunnable;
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if(handler!=null){
            handler.removeCallbacksAndMessages(null);
        }

        getDelegate().onDestroy();

    }

    int oldTime=0;//统计音乐上一次的值

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_manage);
        EventBus.getDefault().register(this);
        player = new ExoPlayer.Builder(this).build();//定义了一个播放器
        //实现点击可以进行跳转和页面的的切换功能
        FrameLayout frameLayout=this.findViewById(R.id.user_home_frame);

        FragmentManager fragment_container=getSupportFragmentManager();
        FragmentTransaction transaction= fragment_container.beginTransaction();
        transaction.replace(R.id.user_home_frame,new HomeFragment());
        transaction.commit();
        BottomNavigationView bottomNavigationView=findViewById(R.id.user_bottom_menu);//底部菜单

        bottomNavigationView.setOnItemSelectedListener(item -> {

            FragmentManager f=getSupportFragmentManager();
            FragmentTransaction transaction1= f.beginTransaction();
            int id=item.getItemId();//获取点击的item的ID
            if(id==R.id.user_bottom_menu_home){//点击home
                transaction1.replace(R.id.user_home_frame,new HomeFragment());
                transaction1.commit();
            }else if(id==R.id.user_bottom_menu_list){//点击home
                transaction1.replace(R.id.user_home_frame,new LikeFragment());
                transaction1.commit();
            }else if(id==R.id.user_bottom_menu_my){//点击home
                transaction1.replace(R.id.user_home_frame,new MyFragment());
                transaction1.commit();
            }

            return true;

        });
        //点击不同的按钮实现切换不同界面




        //--------------------------------让界面显示
        LinearLayout linearLayout=findViewById(R.id.user_music_bar);
// 获取 ImageButton 并设置图片
        ImageButton userHomeTx = findViewById(R.id.user_home_tx);//唱片图片
        // 获取 TextView 并设置文本
        TextView userHomeName = findViewById(R.id.user_home_name);//名字
        // 获取 ImageView 并设置图片
        ImageView userHomeRun = findViewById(R.id.user_home_run);//运行按钮

        seekBar = findViewById(R.id.user_music_seekbar);//运行按钮

        handler= new Handler(Looper.getMainLooper());//初始化
        //---------------------------------共享布局
        MusicBean music = PlayMusicDao.getCurrentUserPlayMusic(Tools.getOnAccount(this), "1");
        if(music==null){
            linearLayout.setVisibility(View.GONE); // 或者使用 View.INVISIBLE
        }else{

            Glide.with(this)
                    .load(music.getImg()) // 图片资源ID
                    .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                    .into(userHomeTx);

            //userHomeTx.setImageResource(R.drawable.icon_gd); // 确保资源文件存在
            String name=music.getName()+"-"+music.getSinger();
            userHomeName.setText(name);
            //userHomeRun.setImageResource(R.drawable.music_run); // 确保资源文件存在



            musicId=music.getId();
            linearLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent=new Intent(UserManageActivity.this, RunMusicDetailActivity.class);
                    intent.putExtra("musicId",musicId);
                    startActivity(intent);
                }
            });
        }






        //记录他播放过多少首歌，以及播放了多长时间   A歌曲 10次，  1首   时长就是他分钟
        //1表  表 用户 歌名

        if(musicId!=null)onPlayMusic(musicId);

        userHomeRun.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(player.isPlaying()){
                    Glide.with(UserManageActivity.this)
                            .load(R.drawable.music_run) // 图片资源ID
                            .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                            .into(userHomeRun);
                    player.pause();

                }else{
                    Glide.with(UserManageActivity.this)
                            .load(R.drawable.music_z) // 图片资源ID
                            .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                            .into(userHomeRun);
                    player.play();
                }
            }
        });


        //设置进度条监听
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // 当 SeekBar 进度改变时触发
                if (progress == duration&&duration!=-1) {
                    // SeekBar 满了
                    Glide.with(UserManageActivity.this)
                            .load(R.drawable.music_run) // 图片资源ID
                            .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                            .into(userHomeRun);
                    seekBar.setProgress(duration);
                    onPlayMusic();
                }


                if(oldTime!=-1){
                    String str=String.valueOf(oldTime)+"-"+String.valueOf(progress);
                    int time=progress-oldTime;//每次的间隔
                    oldTime=progress;
                    //每次进度条改变的时候

                    String account=Tools.getOnAccount(UserManageActivity.this);
                    MusicDao.addListenMusic(account,musicId,time);


                    Log.d("进度条改变内容",str);
                }



            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                player.pause();
                oldTime=-1;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int progress = seekBar.getProgress();
                if (player != null) {
                    player.seekTo(progress); // 将播放器定位到指定位置
                    player.play();
                    oldTime=progress;
                }
            }
        });


        //初始化人
        updateSeekBarRunnable = new Runnable() {
            @Override
            public void run() {
                if (player != null && player.isPlaying()) {
                    int currentPosition = (int) player.getCurrentPosition();
                    seekBar.setProgress(currentPosition);
                    duration = (int) player.getDuration();
                    if (duration > 0) {
                        seekBar.setMax(duration); // 设置 SeekBar 的最大值
                        //Tools.addPrePreferencesData(UserManageActivity.this, "seekBarMax", String.valueOf(duration));
                        // Tools.addPrePreferencesData(UserManageActivity.this, "seekBarPos", String.valueOf(currentPosition));
                    }
                }

                //代表当前进度 跟新一下图片表
                if(player.isPlaying()){
                    Glide.with(UserManageActivity.this)
                            .load(R.drawable.music_z) // 图片资源ID
                            .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                            .into(userHomeRun);
                }else{
                    Glide.with(UserManageActivity.this)
                            .load(R.drawable.music_run) // 图片资源ID
                            .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                            .into(userHomeRun);
                }
                handler.postDelayed(this, 100); // 每秒更新一次
            }
        };
        handler.post(updateSeekBarRunnable);

        
        


    }






    int duration =-1;

    //接收消息
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(MessageEvent event) {
        // 在这里处理事件，比如更新UI
        LinearLayout linearLayout=findViewById(R.id.user_music_bar);
// 获取 ImageButton 并设置图片
        ImageButton userHomeTx = findViewById(R.id.user_home_tx);//唱片图片
        // 获取 TextView 并设置文本
        TextView userHomeName = findViewById(R.id.user_home_name);//名字
        // 获取 ImageView 并设置图片
        ImageButton userHomeRun = findViewById(R.id.user_home_run);//运行按钮
        SeekBar seekBar = findViewById(R.id.user_music_seekbar);//运行按钮


        JSONObject json = JSONObject.parseObject(event.getMessage());
        String sta=json.getString("sta");
        //将所以装更改为0 再改为1









        MusicBean musicBean = json.getJSONObject("data").toJavaObject(MusicBean.class);//转换成序列化的对象
        File file = new File(musicBean.getPath());//加载文件
        if(file.exists()){
            String filePath = file.getAbsolutePath();
            MediaItem mediaItem = MediaItem.fromUri(filePath);
            DefaultDataSource.Factory dataSourceFactory = new DefaultDataSource.Factory(this);
            ProgressiveMediaSource mediaSource = new ProgressiveMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(mediaItem);
            player.setMediaSource(mediaSource);

            player.prepare();

            PlayMusicDao.updateCurrentUserPlayMusicSta(Tools.getOnAccount(this),"0");
            PlayMusicDao.updateCurrentUserPlayMusicSta(Tools.getOnAccount(this),musicBean.getId(),"1");

            musicId=musicBean.getId();
            linearLayout.setVisibility(View.VISIBLE);
            //播放音乐变成
            Glide.with(this)
                    .load(musicBean.getImg()) // 图片资源ID
                    .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                    .into(userHomeTx);

            Glide.with(this)
                    .load(R.drawable.music_z) // 图片资源ID
                    .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                    .into(userHomeRun);

            userHomeName.setText(musicBean.getName());


            seekBar.setMax(duration);
            seekBar.setProgress(0);
            //每秒更新一次进度


            handler.post(updateSeekBarRunnable);
            player.play();


            //当进度条监听



        }else{
           Tools.Toast(this,"音乐已经被删除，不存在");
        }
        //点击运行按钮则暂停


    }


    private void onPlayMusic(){
        // 在这里处理事件，比如更新UI
        LinearLayout linearLayout=findViewById(R.id.user_music_bar);
// 获取 ImageButton 并设置图片
        ImageButton userHomeTx = findViewById(R.id.user_home_tx);//唱片图片
        // 获取 TextView 并设置文本
        TextView userHomeName = findViewById(R.id.user_home_name);//名字
        // 获取 ImageView 并设置图片
        ImageButton userHomeRun = findViewById(R.id.user_home_run);//运行按钮
        SeekBar seekBar = findViewById(R.id.user_music_seekbar);//运行按钮
        //随机获取一个为0的音乐
        MusicBean musicBean = PlayMusicDao.getCurrentUserPlayMusic(Tools.getOnAccount(this), "0");//未播放
        PlayMusicDao.updateCurrentUserPlayMusicSta(Tools.getOnAccount(this),"0");//将所有状态设置为0
        PlayMusicDao.updateCurrentUserPlayMusicSta(Tools.getOnAccount(this),musicBean.getId(),"1");//设置当前音乐为播放

        if(musicBean!=null){


            File file = new File(musicBean.getPath());//加载文件
            if(file.exists()){
                String filePath = file.getAbsolutePath();
                MediaItem mediaItem = MediaItem.fromUri(filePath);
                DefaultDataSource.Factory dataSourceFactory = new DefaultDataSource.Factory(this);
                ProgressiveMediaSource mediaSource = new ProgressiveMediaSource.Factory(dataSourceFactory)
                        .createMediaSource(mediaItem);
                player.setMediaSource(mediaSource);

                player.prepare();


                linearLayout.setVisibility(View.VISIBLE);
                //播放音乐变成
                Glide.with(this)
                        .load(musicBean.getImg()) // 图片资源ID
                        .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                        .into(userHomeTx);

                Glide.with(this)
                        .load(R.drawable.music_z) // 图片资源ID
                        .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                        .into(userHomeRun);

                userHomeName.setText(musicBean.getName());
                seekBar.setMax(duration);
                seekBar.setProgress(0);
                player.play();
            }else{
                Tools.Toast(this,"音乐已经被删除，不存在");
            }
            //点击运行按钮则暂停
        }
    }



    private void onPlayMusic(String id){
        // 在这里处理事件，比如更新UI
        LinearLayout linearLayout=findViewById(R.id.user_music_bar);
// 获取 ImageButton 并设置图片
        ImageButton userHomeTx = findViewById(R.id.user_home_tx);//唱片图片
        // 获取 TextView 并设置文本
        TextView userHomeName = findViewById(R.id.user_home_name);//名字
        // 获取 ImageView 并设置图片
        ImageButton userHomeRun = findViewById(R.id.user_home_run);//运行按钮
        SeekBar seekBar = findViewById(R.id.user_music_seekbar);//运行按钮
        //随机获取一个为0的音乐
        MusicBean musicBean = MusicDao.getMusicById(id);

        if(musicBean!=null){


            File file = new File(musicBean.getPath());//加载文件
            if(file.exists()){
                String filePath = file.getAbsolutePath();
                MediaItem mediaItem = MediaItem.fromUri(filePath);
                DefaultDataSource.Factory dataSourceFactory = new DefaultDataSource.Factory(this);
                ProgressiveMediaSource mediaSource = new ProgressiveMediaSource.Factory(dataSourceFactory)
                        .createMediaSource(mediaItem);
                player.setMediaSource(mediaSource);

                player.prepare();


                linearLayout.setVisibility(View.VISIBLE);
                //播放音乐变成
                Glide.with(this)
                        .load(musicBean.getImg()) // 图片资源ID
                        .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                        .into(userHomeTx);

                Glide.with(this)
                        .load(R.drawable.music_z) // 图片资源ID
                        .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                        .into(userHomeRun);

                userHomeName.setText(musicBean.getName());
                seekBar.setMax(duration);
                seekBar.setProgress(0);
                //player.play();
            }else{
                Tools.Toast(this,"音乐已经被删除，不存在");
            }
            //点击运行按钮则暂停
        }
    }
}