package com.cool.music.activity.user;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cool.music.R;
import com.cool.music.adapter.user.AddSheetMusicAdapter;
import com.cool.music.bean.MusicBean;
import com.cool.music.dao.MusicDao;

import java.util.List;

public class AddSearchMusicActivity extends AppCompatActivity {
    RecyclerView listDe=null;

    String sheetId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_search_musci);
       Toolbar bar =this.findViewById(R.id.user_sheet_music_bar);
       setSupportActionBar(bar);
       bar.setNavigationOnClickListener(v->{finish();});


        Bundle intent = getIntent().getExtras();
        sheetId=intent.getString("sheetId");

        //默认加载所有音乐
        List<MusicBean> list = MusicDao.getMusicAll();
        listDe =this.findViewById(R.id.user_sheet_music_list);
        AddSheetMusicAdapter de=new AddSheetMusicAdapter(list,sheetId);//适配器



        listDe.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.VERTICAL, false));
        if(list==null||list.size()==0){
            listDe.setAdapter(null);
        }else{
            listDe.setAdapter(de);
            de.notifyDataSetChanged();//通知一下列表改变了
        }

        SearchView searchView=findViewById(R.id.user_sheet_music_search);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                List<MusicBean> list = MusicDao.getMusicAll(query);
                AddSheetMusicAdapter de=new AddSheetMusicAdapter(list,sheetId);//适配器
                if(list==null||list.size()==0){
                    listDe.setAdapter(null);
                }else{
                    listDe.setAdapter(de);
                    de.notifyDataSetChanged();//通知一下列表改变了
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                List<MusicBean> list = MusicDao.getMusicAll(newText);
                AddSheetMusicAdapter de=new AddSheetMusicAdapter(list,sheetId);//适配器
                if(list==null||list.size()==0){
                    listDe.setAdapter(null);
                }else{
                    listDe.setAdapter(de);
                    de.notifyDataSetChanged();//通知一下列表改变了
                }
                return true;
            }
        });
    }
}