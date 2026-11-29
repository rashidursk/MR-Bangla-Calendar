package com.mrvisiontech.banglacalendar

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.app.job.JobService
import android.app.job.JobParameters
import android.content.ComponentName
import android.content.Context
import java.time.LocalDate
import org.json.JSONObject

class DataSync : JobService() {
    companion object {
        fun schedule(c: Context) {
            val p=c.getSharedPreferences("calendar",Context.MODE_PRIVATE)
            val scheduler=c.getSystemService(JobScheduler::class.java)
            if(!p.getBoolean("auto_sync",false) || !p.getString("panjika_url", "").orEmpty().startsWith("https://")) { scheduler.cancel(301); return }
            if(scheduler.getPendingJob(301)!=null) return
            scheduler.schedule(JobInfo.Builder(301,ComponentName(c,DataSync::class.java)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPeriodic(24L*60*60*1000).setPersisted(true).build())
        }
    }
    @Volatile private var generation=0
    override fun onStartJob(params: JobParameters): Boolean {
        val token=++generation
        val p=getSharedPreferences("calendar",MODE_PRIVATE)
        val url=p.getString("panjika_url", "").orEmpty()
        if(!p.getBoolean("auto_sync",false) || !url.startsWith("https://")) return false
        Thread {
            val incoming=runCatching {
                val conn=java.net.URL(url).openConnection() as javax.net.ssl.HttpsURLConnection
                val bytes=try {
                    conn.connectTimeout=15000;conn.readTimeout=15000;conn.instanceFollowRedirects=false
                    require(conn.responseCode==200)
                    conn.inputStream.use { stream -> val out=java.io.ByteArrayOutputStream();val buf=ByteArray(8192);while(true){val n=stream.read(buf);if(n<0)break;require(out.size()+n<=2000000);out.write(buf,0,n)};out.toByteArray() }
                } finally { conn.disconnect() }
                JSONObject(String(bytes,Charsets.UTF_8)).apply { require(length()>0);for(k in keys()){require(LocalDate.parse(k).toString()==k);val row=getJSONObject(k);require(row.optString("উৎস").isNotBlank());require(row.optString("বাংলা তারিখ").isNotBlank())} }
            }.getOrNull()
            android.os.Handler(mainLooper).post {
                if(token==generation){
                    val success=runCatching {
                        require(incoming!=null && p.getBoolean("auto_sync",false) && p.getString("panjika_url", "")==url)
                        val merged=JSONObject(p.getString("panjika_import","{}") ?: "{}")
                        for(k in incoming.keys()) merged.put(k,incoming.getJSONObject(k))
                        p.edit().putString("panjika_import",merged.toString()).putString("sync_status", "সফল • "+java.time.LocalDateTime.now().toString()).apply()
                        CalendarWidget.refresh(this)
                    }.isSuccess
                    if(!success)p.edit().putString("sync_status","ব্যর্থ • পুরোনো তথ্য অক্ষত").apply()
                    jobFinished(params,false)
                }
            }
        }.start()
        return true
    }
    override fun onStopJob(params: JobParameters): Boolean { generation++; return true }
}
