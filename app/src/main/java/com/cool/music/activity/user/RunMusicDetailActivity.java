package com.cool.music.activity.user;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.alibaba.fastjson.JSONObject;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.cool.music.R;
import com.cool.music.bean.MessageEvent;
import com.cool.music.bean.MusicBean;
import com.cool.music.dao.MusicDao;
import com.cool.music.dao.PlayMusicDao;
import com.cool.music.until.Tools;

import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RunMusicDetailActivity extends AppCompatActivity {

    Handler handler;

    TextView ctime;
    ImageView run;
    Toolbar bar;
    TextView textView;
    ImageView like;
    SeekBar seekBar;
    int sta=0;
    String musicId=null;
    Runnable  updateSeekBarRunnable;
    int play=0;
    boolean barFlag=true;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_run_music_detail);




        //1.获取歌曲ID，然后查询相关内容
        String musicIda=getIntent().getExtras().getString("musicId");
        handler= new Handler(Looper.getMainLooper());;
        loadMusic(musicIda);




//界面seekBar的问题 只要改变则就会触发监听，我判读他是否完成
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                UserManageActivity.seekBar.setProgress(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                //我希望停止音乐
                UserManageActivity.player.pause();
                //barFlag=false;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

                int progress = seekBar.getProgress();
                if (UserManageActivity.player != null) {
                    UserManageActivity.player.seekTo(progress); // 将播放器定位到指定位置
                    UserManageActivity.player.play();
                    //barFlag=true;
                    UserManageActivity.seekBar.setProgress(progress);

                }
            }
        });


        like.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //如果是希望则取消喜欢，反正则添加
                if(sta==1){//则代表喜欢
                    int a=MusicDao.cancelLikeMusic(Tools.getOnAccount(RunMusicDetailActivity.this),musicId);
                    if(a==1){
                        Glide.with(RunMusicDetailActivity.this)
                                .load(R.drawable.like) // 图片资源ID
                                .into(like);
                        Tools.Toast(RunMusicDetailActivity.this,"取消喜欢成功");
                        sta=0;
                    }else{
                        Tools.Toast(RunMusicDetailActivity.this,"取消喜欢失败");
                    }
                    //PlayMusicDao.updateCurrentUserPlayMusicSta(Tools.getOnAccount(RunMusicDetailActivity.this),musicBean.getId(),"0");

                }else{//则代表不喜欢
                    int a=MusicDao.likeMusic(Tools.getOnAccount(RunMusicDetailActivity.this),musicId);
                    if(a==1){
                        Glide.with(RunMusicDetailActivity.this)
                                .load(R.drawable.like1) // 图片资源ID
                                .into(like);
                        Tools.Toast(RunMusicDetailActivity.this,"已喜欢");
                        sta=1;
                    }else{
                        Tools.Toast(RunMusicDetailActivity.this,"失败");
                    }

                }
            }
        });



        //同时让主界面的内容显示出来 每秒读取一次进度，更新到当前内容

        updateSeekBarRunnable = new Runnable() {
            @Override
            public void run() {
                seekBar.setProgress(UserManageActivity.seekBar.getProgress());
                seekBar.setMax(UserManageActivity.seekBar.getMax());

                ctime.setText(formatMilliseconds(UserManageActivity.seekBar.getProgress()));
                textView.setText(formatMilliseconds(UserManageActivity.seekBar.getMax()));

                if(UserManageActivity.player.isPlaying()){
                    //
                    Glide.with(RunMusicDetailActivity.this)
                            .load(R.drawable.detail_z) // 图片资源ID
                            .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                            .into(run);
                }else{
                    Glide.with(RunMusicDetailActivity.this)
                            .load(R.drawable.detail_r) // 图片资源ID
                            .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                            .into(run);
                }


                handler.postDelayed(this, 100); // 每秒更新一次
            }
        };
        handler.post(updateSeekBarRunnable);




        run.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(UserManageActivity.player.isPlaying()){
                    Glide.with(RunMusicDetailActivity.this)
                            .load(R.drawable.detail_r) // 图片资源ID
                            .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                            .into(run);
                    UserManageActivity.player.pause();
                }else{
                    UserManageActivity.player.play();
                    Glide.with(RunMusicDetailActivity.this)
                            .load(R.drawable.detail_z) // 图片资源ID
                            .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                            .into(run);
                }
            }
        });


        setSupportActionBar(bar);

        //开启返回功能
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        bar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handler.removeCallbacksAndMessages(null);
                finish();//返回功能
            }
        });


        ImageView pre=this.findViewById(R.id.user_home_run_play_pre);
        pre.setOnClickListener(v->{//这样就是监听
            preMusic();

        });
        ImageView next=this.findViewById(R.id.user_home_run_play_next);
        next.setOnClickListener(v->{//这样就是监听
            nextMusic();


        });
        //如何是喜欢的音乐则喜欢






    }

    /**
     * 获取亮色的rgb值
     * @param color
     * @return
     */
    private int createLighterColor(int[] color) {
        float[] hsv = new float[3];
        Color.colorToHSV(Color.rgb(color[0], color[1], color[2]), hsv);
        // 降低亮度
        hsv[2] += 5 / 255.0f; // 亮度范围是0到1，所以需要将9转换为0到1之间的值
        // 确保亮度不会低于0
        if (hsv[2] < 0) {
            hsv[2] = 0;
        }
        return Color.HSVToColor(hsv);
    }

    /**
     * 获取暗色
     * @param color
     * @return
     */
    private int createDarkerColor(int[] color) {
        float[] hsv = new float[3];
        Color.colorToHSV(Color.rgb(color[0], color[1], color[2]), hsv);
        hsv[2] -= 5 / 255.0f; // 亮度范围是0到1，所以需要将9转换为0到1之间的值
        // 确保亮度不会低于0
        if (hsv[2] <= 255) {
            hsv[2] = 255;
        }
        return Color.HSVToColor(hsv);
    }


    /**
     * 获取图片中的主要颜色
     * @param imagePath
     * @return
     */
    private int[] getImageMostColor(String imagePath) {
        Bitmap bitmapA = BitmapFactory.decodeFile(imagePath);//转换成2进制
        Bitmap bitmap = Bitmap.createScaledBitmap(bitmapA, 100, 100, true);
        if (bitmap == null) {
            return null;
        }
        HashMap<Integer, Integer> colorCount = new HashMap<>();//存储颜色 和像素数
        int width = bitmap.getWidth();
        int height=bitmap.getHeight();//1000    100*100
        for(int x=0;x<width;x++){
            for (int y=0;y<height;y++){
                int pixel = bitmap.getPixel(x, y);//获取当前点的颜色
                colorCount.put(pixel, colorCount.getOrDefault(pixel, 0) + 1);
            }
        }
        //我们就需要从这个map里面提取最多的数字


        // 找出最常见的颜色
        Map.Entry<Integer, Integer> colorZ = null;//他就是代表颜色醉倒
        for (Map.Entry<Integer, Integer> entry : colorCount.entrySet()) {
            if (colorZ == null || entry.getValue() >colorZ.getValue()) {
                colorZ = entry;
            }
        }

        if (colorZ != null) {
            int rgbValue = colorZ.getKey();
            int red = (rgbValue >> 16) & 0xFF;
            int green = (rgbValue >> 8) & 0xFF;
            int blue = rgbValue & 0xFF;
            return new int[]{red, green, blue};
        } else {
            return null;
        }

    }

    /**
     * 将毫秒转换分钟
     * @param milliseconds
     * @return
     */
    public static String formatMilliseconds(long milliseconds) {
        // 计算总秒数
        int totalSeconds = (int) (milliseconds / 1000);

        // 计算分钟数
        int minutes = totalSeconds / 60;

        // 计算剩余秒数
        int seconds = totalSeconds % 60;

        // 格式化输出结果
        return String.format("%02d:%02d", minutes, seconds);
    }


    /**
     * 上一首音乐
     */

    private void preMusic(){

        String id;

        //查询当前用户所有的播放列表当中的内容
        List<MusicBean> list = PlayMusicDao.getCurrentUserPlayMusic(Tools.getOnAccount(this));
        if(list!=null||list.size()>0){//如果播放把列表有内容，则找到为
            int index = 0;
            for (MusicBean musicBean : list) {
                if(musicBean.getId().equals(musicId)){
                    break;
                }
                index++;
            }
            //将上一首ID进行返回
            if(index==0){
                id=list.get(list.size()-1).getId();
            }else{
                id=list.get(index-1).getId();
            }
        }else{
            Tools.Toast(this,"音乐列表没有音乐");
            return;
        }

        musicId=id;
        loadMusic(id);
        seekBar.setProgress(0);
        MusicBean music = MusicDao.getMusicById(id);//得到上一首的音乐
        //播放按钮 点进去的那一刻，只是没有播放，需要手动点击播放
        JSONObject jsonObject=new JSONObject();//发送界面，接受界面，数据
        jsonObject.put("send","RunMusicDetailActivity");
        jsonObject.put("receive", "UserManageActivity");
        jsonObject.put("data",music);
        jsonObject.put("sta","1");
        EventBus.getDefault().post(new MessageEvent(jsonObject.toJSONString()));

    }

    /**
     * 下一首夤夜
     */
    private void nextMusic(){
        String id;

        //查询当前用户所有的播放列表当中的内容
        List<MusicBean> list = PlayMusicDao.getCurrentUserPlayMusic(Tools.getOnAccount(this));
        if(list!=null||list.size()>0){//如果播放把列表有内容，则找到为
            int index = 0;
            for (MusicBean musicBean : list) {
                if(musicBean.getId().equals(musicId)){
                    break;
                }
                index++;
            }
            if(index==list.size()-1){
                id=list.get(0).getId();
            }else{
                id=list.get(index+1).getId();
            }

        }else{
            Tools.Toast(this,"音乐列表没有音乐");
            return;
        }
        musicId=id;
        loadMusic(id);
        seekBar.setProgress(0);
        MusicBean music = MusicDao.getMusicById(id);//得到上一首的音乐
        //播放按钮 点进去的那一刻，只是没有播放，需要手动点击播放
        JSONObject jsonObject=new JSONObject();//发送界面，接受界面，数据
        jsonObject.put("send","RunMusicDetailActivity");
        jsonObject.put("receive", "UserManageActivity");
        jsonObject.put("data",music);
        jsonObject.put("sta","1");
        EventBus.getDefault().post(new MessageEvent(jsonObject.toJSONString()));

    }


    /**
     * 输入音乐ID，加载音乐
     * @param musicIda
     */
    private void loadMusic(String musicIda){
        //根据这个ID进行查询这个音乐的信息
        MusicBean musicBean= MusicDao.getMusicById(musicIda);
        //加载背景颜色信息
        String musicPath=musicBean.getImg();

        musicId=musicBean.getId();
        //将这个信息加载到页面上

        int[] rgb = getImageMostColor(musicPath);
        if(rgb!=null){
            //获取背景图片
            LinearLayout line=this.findViewById(R.id.user_home_run_main);
            // 计算浅色和深色
            //37 89 100
            //37 80 100
            int lightColor = createLighterColor(rgb);
            int darkColor = createDarkerColor(rgb);

            int[] color = new int[]{ darkColor,lightColor};
            // 创建颜色数组，包括起始颜色、中间颜色和结束颜色
            //构建渐变色
            GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,color);
            line.setBackground(gradientDrawable);
        }
        //设置标题




        ImageView img=this.findViewById(R.id.user_home_run_img);
        Glide.with(this)
                .load(musicBean.getImg()) // 图片资源ID
                .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                .into(img);
        //加载歌名和歌手
        TextView name=this.findViewById(R.id.user_home_run_name);
        name.setText(musicBean.getName());
        TextView sing=this.findViewById(R.id.user_home_run_sing);
        sing.setText(musicBean.getSinger());

        //判断这个歌曲是不是我希望喜欢的歌曲
        like=this.findViewById(R.id.user_home_run_like);//判断这个歌曲是不是我希望环岛歌曲



        sta = MusicDao.getLikeMusic(Tools.getOnAccount(this), musicBean.getId());
        if(sta==1){
            Glide.with(this)
                    .load(R.drawable.like1) // 图片资源ID
                    .into(like);
        }else{
            Glide.with(this)
                    .load(R.drawable.like) // 图片资源ID
                    .into(like);
        }
        //




        //播放按钮 点进去的那一刻，只是没有播放，需要手动点击播放
        JSONObject jsonObject=new JSONObject();//发送界面，接受界面，数据
        jsonObject.put("send","RunMusicDetailActivity");
        jsonObject.put("receive", "UserManageActivity");
        jsonObject.put("data",musicBean);
        jsonObject.put("sta","1");
        EventBus.getDefault().post(new MessageEvent(jsonObject.toJSONString()));
        //将按钮设置成播放 暂停按钮
        //上一首和下一首


        run=this.findViewById(R.id.user_home_run_play);
        Glide.with(this)
                .load(R.drawable.detail_z) // 图片资源ID
                .apply(RequestOptions.bitmapTransform(new RoundedCorners(50)))
                .into(run);
        //播放与暂停 如果运行则播放运行按钮


        seekBar = findViewById(R.id.user_home_run_seek_bar);
        //加载最大值

        textView=findViewById(R.id.user_home_run_time_all);
        ctime=findViewById(R.id.user_home_run_time);//当前时间


        //第一次加载的

        bar=this.findViewById(R.id.user_home_run_title);
        bar.setTitle(musicBean.getName());



    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        getDelegate().onDestroy();

    }

}