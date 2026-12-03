package com.yalerima.vyra

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.yalerima.vyra.data.ProjectRepository
import com.yalerima.vyra.data.YVDatabase
import com.yalerima.vyra.ui.theme.ThemeMode

class YVApp : Application() {
    lateinit var repo: ProjectRepository
    lateinit var prefs: Prefs
    override fun onCreate() {
        super.onCreate()
        val db = Room.databaseBuilder(this, YVDatabase::class.java, "yv_studio.db").build()
        repo = ProjectRepository(db.projects())
        prefs = Prefs(this)
    }
}

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("yv_prefs", Context.MODE_PRIVATE)
    var onboarded: Boolean
        get() = sp.getBoolean("onboarded", false)
        set(v) { sp.edit().putBoolean("onboarded", v).apply() }
    var themeMode: ThemeMode
        get() = runCatching { ThemeMode.valueOf(sp.getString("theme", "System")!!) }.getOrDefault(ThemeMode.System)
        set(v) { sp.edit().putString("theme", v.name).apply() }
}
