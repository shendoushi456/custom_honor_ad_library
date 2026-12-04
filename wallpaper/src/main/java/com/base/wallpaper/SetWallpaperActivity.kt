package com.base.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.base.wallpaper.service.MyWallpaperService
import com.base.wallpaper.service.RedEnvelopeWallpaperService
import com.base.wallpaper.utils.PermissionUntil

class SetWallpaperActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_set_wallpaper) // 需要一个布局文件 activity_set_wallpaper.xml

        val setButton = findViewById<Button?>(R.id.btn_set_wallpaper) // 布局文件中的按钮ID
        setButton.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {

                PermissionUntil.clickSetWallPaper(this@SetWallpaperActivity)

                val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
                // 指定要设置的壁纸组件
                intent.putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(
                        packageName,
                        RedEnvelopeWallpaperService::class.java.getCanonicalName()
                    )
                )
                try {
                    startActivityForResult(intent, REQUEST_SET_WALLPAPER)
                } catch (e: Exception) {
                    // 如果用户设备不支持动态壁纸或找不到对应的界面
                    Toast.makeText(
                        this@SetWallpaperActivity,
                        "无法打开壁纸设置界面",
                        Toast.LENGTH_SHORT
                    ).show()
                    e.printStackTrace()
                }
            }
        })

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById<View?>(R.id.main),
            OnApplyWindowInsetsListener { v: View?, insets: WindowInsetsCompat? ->
                val systemBars = insets!!.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                )
                v!!.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_SET_WALLPAPER) {
            // 用户从壁纸设置界面返回
            if (resultCode == RESULT_OK) {
                Toast.makeText(this, "壁纸设置成功！", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "壁纸设置取消或失败", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        private const val REQUEST_SET_WALLPAPER = 1
    }
}