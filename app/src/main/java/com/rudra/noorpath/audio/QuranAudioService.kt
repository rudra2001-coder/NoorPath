package com.rudra.noorpath.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.rudra.noorpath.MainActivity
import com.rudra.noorpath.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class QuranAudioService : Service() {

    private var exoPlayer: ExoPlayer? = null
    private val binder = QuranAudioBinder()
    
    private var currentSurah: Int = 0
    private var currentAyah: Int = 0
    private var currentReciter: String = "ar.alafasy"
    private var isPlaying = false

    private var playbackListener: PlaybackListener? = null

    companion object {
        const val CHANNEL_ID = "quran_audio_channel"
        const val NOTIFICATION_ID = 2001
        
        const val ACTION_PLAY = "com.rudra.noorpath.action.PLAY"
        const val ACTION_PAUSE = "com.rudra.noorpath.action.PAUSE"
        const val ACTION_STOP = "com.rudra.noorpath.action.STOP"
        const val ACTION_NEXT = "com.rudra.noorpath.action.NEXT"
        const val ACTION_PREV = "com.rudra.noorpath.action.PREVIOUS"
        
        const val EXTRA_SURAH = "extra_surah"
        const val EXTRA_AYAH = "extra_ayah"
        const val EXTRA_RECITER = "extra_reciter"
        
        private const val BASE_URL = "https://cdn.islamic.network/quran/audio/"
    }

    inner class QuranAudioBinder : Binder() {
        fun getService(): QuranAudioService = this@QuranAudioService
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        initializePlayer()
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY -> resumePlayback()
            ACTION_PAUSE -> pausePlayback()
            ACTION_STOP -> stopPlayback()
            ACTION_NEXT -> playNextAyah()
            ACTION_PREV -> playPreviousAyah()
        }
        
        val surah = intent?.getIntExtra(EXTRA_SURAH, 0) ?: 0
        val ayah = intent?.getIntExtra(EXTRA_AYAH, 0) ?: 0
        val reciter = intent?.getStringExtra(EXTRA_RECITER) ?: currentReciter
        
        if (surah > 0 && ayah > 0) {
            playAyah(surah, ayah, reciter)
        }
        
        return START_NOT_STICKY
    }

    private fun initializePlayer() {
        exoPlayer = ExoPlayer.Builder(this).build().apply {
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    when (playbackState) {
                        Player.STATE_ENDED -> {
                            playbackListener?.onAyahCompleted(currentSurah, currentAyah)
                            playNextAyah()
                        }
                        Player.STATE_READY -> {
                            updateNotification()
                        }
                    }
                }

                override fun onIsPlayingChanged(playing: Boolean) {
                    playbackListener?.onPlaybackStateChanged(playing)
                    updateNotification()
                }
            })
        }
    }

    fun playAyah(surah: Int, ayah: Int, reciter: String = currentReciter) {
        currentSurah = surah
        currentAyah = ayah
        currentReciter = reciter
        
        val url = "${BASE_URL}$reciter/$surah/$ayah.mp3"
        
        exoPlayer?.apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            play()
        }
        
        startForeground(NOTIFICATION_ID, createNotification())
        playbackListener?.onAyahStarted(surah, ayah)
    }

    fun playSurah(surah: Int, reciter: String = currentReciter) {
        currentSurah = surah
        currentAyah = 1
        currentReciter = reciter
        
        val url = "${BASE_URL}$reciter/$surah.mp3"
        
        exoPlayer?.apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            play()
        }
        
        startForeground(NOTIFICATION_ID, createNotification())
    }

    fun resumePlayback() {
        exoPlayer?.play()
    }

    fun pausePlayback() {
        exoPlayer?.pause()
    }

    fun stopPlayback() {
        exoPlayer?.stop()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    fun seekTo(position: Long) {
        exoPlayer?.seekTo(position)
    }

    fun getCurrentPosition(): Long = exoPlayer?.currentPosition ?: 0

    fun getDuration(): Long = exoPlayer?.duration ?: 0

    fun isPlaying(): Boolean = exoPlayer?.isPlaying ?: false

    fun playNextAyah() {
        if (currentAyah > 0) {
            playAyah(currentSurah, currentAyah + 1, currentReciter)
        }
    }

    fun playPreviousAyah() {
        if (currentAyah > 1) {
            playAyah(currentSurah, currentAyah - 1, currentReciter)
        }
    }

    fun setPlaybackListener(listener: PlaybackListener) {
        playbackListener = listener
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Quran Audio",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Quran recitation playback"
                setShowBadge(false)
            }
            
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val playPauseAction = if (isPlaying) {
            NotificationCompat.Action(
                R.drawable.ic_notification,
                "Pause",
                createPendingIntent(ACTION_PAUSE)
            )
        } else {
            NotificationCompat.Action(
                R.drawable.ic_notification,
                "Play",
                createPendingIntent(ACTION_PLAY)
            )
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Surah $currentSurah - Ayah $currentAyah")
            .setContentText("Playing: $currentReciter")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .addAction(R.drawable.ic_notification, "Previous", createPendingIntent(ACTION_PREV))
            .addAction(playPauseAction)
            .addAction(R.drawable.ic_notification, "Next", createPendingIntent(ACTION_NEXT))
            .setOngoing(isPlaying)
            .build()
    }

    private fun createPendingIntent(action: String): PendingIntent {
        val intent = Intent(this, QuranAudioService::class.java).apply {
            this.action = action
            putExtra(EXTRA_SURAH, currentSurah)
            putExtra(EXTRA_AYAH, currentAyah)
            putExtra(EXTRA_RECITER, currentReciter)
        }
        return PendingIntent.getService(
            this, action.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun updateNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, createNotification())
    }

    override fun onDestroy() {
        exoPlayer?.release()
        exoPlayer = null
        super.onDestroy()
    }

    interface PlaybackListener {
        fun onAyahStarted(surah: Int, ayah: Int)
        fun onAyahCompleted(surah: Int, ayah: Int)
        fun onPlaybackStateChanged(isPlaying: Boolean)
    }
}
