package com.cool.music;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.cool.music.activity.RegisterActivity;
import com.cool.music.activity.man.AddMusicActivity;
import com.cool.music.activity.man.ManManageActivity;
import com.cool.music.activity.user.MySheetDetailActivity;
import com.cool.music.activity.user.RunMusicDetailActivity;
import com.cool.music.activity.user.UserManageActivity;
import com.cool.music.dao.DeleteDao;
import com.cool.music.dao.UserDao;
import com.cool.music.until.DBUntil;
import com.cool.music.until.Tools;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_READ_EXTERNAL_STORAGE = 1001;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        //先初始化数据库

        DBUntil db = new DBUntil(this);//创建一个数据库链接

        EditText accountT = findViewById(R.id.login_account);
        EditText pwdT = findViewById(R.id.login_pwd);
        Button denglu = findViewById(R.id.login_denglu_btn);
        Button register = findViewById(R.id.login_denglu_register);

        //执行登录
        denglu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String account=accountT.getText().toString();
                String pwd=pwdT.getText().toString();
                if(account==null||account.equals("")){
                    Tools.Toast(MainActivity.this,"请输入账号");
                }else if(pwd==null||pwd.equals("")){
                    Tools.Toast(MainActivity.this,"请输入密码");
                }else{
                    Tools.addPrePreferencesData(MainActivity.this,"account",account);
                    int sta=UserDao.isLogin(account,pwd);
                    if(sta==-1){
                        Tools.Toast(MainActivity.this,"账号密码输入错误");
                    }else if(sta==0){
                        Tools.Toast(MainActivity.this,"登录用户");
                        Intent intent=new Intent(MainActivity.this, UserManageActivity.class);
                        startActivity(intent);
                    }else if(sta==1){
                        Tools.Toast(MainActivity.this,"登录管理员");
                        Intent intent=new Intent(MainActivity.this, ManManageActivity.class);
                        startActivity(intent);
                    }else{
                        Tools.Toast(MainActivity.this,"数据格式错误。");
                    }

                }


            }
        });




        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //打开注册界面
                Intent intent=new Intent(MainActivity.this, RegisterActivity.class);
                startActivity(intent);

            }
        });


    }






}