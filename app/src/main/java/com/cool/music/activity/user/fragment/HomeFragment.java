package com.cool.music.activity.user.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cool.music.R;
import com.cool.music.activity.user.SearchMusicActivity;
import com.cool.music.adapter.user.PlayMusicAdapter;
import com.cool.music.adapter.user.SheetMusicAdapter;
import com.cool.music.bean.MusicBean;
import com.cool.music.bean.PlayMusicBean;
import com.cool.music.dao.MusicDao;
import com.cool.music.dao.PlayMusicDao;

import java.util.List;

/**
 * 这个类用于操作首页
 */
public class HomeFragment extends Fragment {


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootview = inflater.inflate(R.layout.frame_user_home, container, false);


        List<PlayMusicBean> list = PlayMusicDao.getPlayMusic();//获取歌单
        PlayMusicAdapter de=new PlayMusicAdapter(list);//适配器

        RecyclerView listDe =rootview.findViewById(R.id.man_home_playlist_srecycler);
        listDe.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.HORIZONTAL, false));

        if(list==null||list.size()==0){
            listDe.setAdapter(null);
        }else{
            listDe.setAdapter(de);
            de.notifyDataSetChanged();//通知一下列表改变了
        }


        //开始加载音乐榜单
        List<MusicBean> list2 = MusicDao.getMusicRanking();


        SheetMusicAdapter dee =new SheetMusicAdapter(list2);//适配器

        RecyclerView listDee =rootview.findViewById(R.id.man_home_rank_srecycler);
        listDee.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL, false));

        if(list2==null||list2.size()==0){
            listDee.setAdapter(null);
        }else{
            listDee.setAdapter(dee);
            dee.notifyDataSetChanged();//通知一下列表改变了
        }


        Button searchView=rootview.findViewById(R.id.man_home_music_search);
        searchView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(getContext(), SearchMusicActivity.class);
                rootview.getContext().startActivity(intent);
            }
        });




        return rootview;
    }
}
