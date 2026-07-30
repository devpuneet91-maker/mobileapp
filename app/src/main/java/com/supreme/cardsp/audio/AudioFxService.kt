package com.supreme.cardsp.audio

import android.app.*
import android.content.*
import android.media.*
import android.media.audiofx.*
import android.os.*
import androidx.core.app.NotificationCompat
import kotlin.math.abs

class AudioFxService : Service() {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudness: LoudnessEnhancer? = null
    private var dynamics: DynamicsProcessing? = null
    private lateinit var store: DspStore
    private lateinit var audioManager: AudioManager

    private val deviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) = applyCurrent()
        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) = applyCurrent()
    }

    override fun onCreate() {
        super.onCreate(); store = DspStore(this)
        audioManager = getSystemService(AudioManager::class.java)
        audioManager.registerAudioDeviceCallback(deviceCallback, Handler(Looper.getMainLooper()))
        createChannel(); startForeground(10, notification(store.load().enabled))
        applyCurrent()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_APPLY -> applyCurrent()
            ACTION_STOP -> { store.save(store.load().copy(enabled = false)); releaseEffects(); stopSelf() }
        }
        return START_STICKY
    }

    private fun applyCurrent() {
        val s = store.load()
        if (!s.enabled) { releaseEffects(); updateNotification(false); return }
        try {
            if (equalizer == null) equalizer = Equalizer(1000, 0)
            if (bassBoost == null) bassBoost = BassBoost(1000, 0)
            if (virtualizer == null) virtualizer = Virtualizer(1000, 0)
            if (loudness == null) loudness = LoudnessEnhancer(0)
            if (Build.VERSION.SDK_INT >= 28 && dynamics == null) dynamics = DynamicsProcessing(1000, 0, null)

            equalizer?.let { eq ->
                val range = eq.bandLevelRange
                val min = range[0].toInt(); val max = range[1].toInt()
                val targetHz = intArrayOf(31,62,125,250,500,1000,2000,4000,8000,16000)
                for (band in 0 until eq.numberOfBands) {
                    val centerHz = eq.getCenterFreq(band.toShort()) / 1000
                    val nearest = targetHz.indices.minByOrNull { abs(targetHz[it] - centerHz) } ?: 0
                    val mb = (s.eq[nearest] * 100).toInt().coerceIn(min, max).toShort()
                    eq.setBandLevel(band.toShort(), mb)
                }
                eq.enabled = true
            }
            bassBoost?.apply { setStrength((s.bass * 10).toInt().coerceIn(0,1000).toShort()); enabled = true }
            virtualizer?.apply { setStrength((s.virtualizer * 10).toInt().coerceIn(0,1000).toShort()); enabled = true }
            loudness?.apply { setTargetGain((s.gain * 100).toInt().coerceIn(0,1500)); enabled = true }
            if (Build.VERSION.SDK_INT >= 28) dynamics?.apply {
                setInputGainAllChannelsTo(if (s.compressor) -1.5f else 0f)
                enabled = s.compressor || s.limiter
            }
            updateNotification(true)
        } catch (_: Throwable) {
            releaseEffects(); updateNotification(false, "Audio effects unavailable on this device")
        }
    }

    private fun releaseEffects() {
        listOf(equalizer,bassBoost,virtualizer,loudness,dynamics).forEach { runCatching { it?.release() } }
        equalizer=null; bassBoost=null; virtualizer=null; loudness=null; dynamics=null
    }

    override fun onDestroy() { audioManager.unregisterAudioDeviceCallback(deviceCallback); releaseEffects(); super.onDestroy() }
    override fun onBind(intent: Intent?) = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel(CHANNEL, "Car DSP", NotificationManager.IMPORTANCE_LOW))
    }
    private fun notification(on: Boolean, text: String = if(on) "System audio processing active" else "DSP is off"): Notification {
        val open = PendingIntent.getActivity(this,0,Intent(this,Class.forName("com.supreme.cardsp.MainActivity")),PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getService(this,1,Intent(this,AudioFxService::class.java).setAction(ACTION_STOP),PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, CHANNEL).setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(if(on) "Car DSP enabled" else "Car DSP").setContentText(text).setContentIntent(open)
            .setOngoing(on).addAction(0,"Turn off",stop).build()
    }
    private fun updateNotification(on:Boolean, text:String=if(on) "System audio processing active" else "DSP is off") =
        getSystemService(NotificationManager::class.java).notify(10,notification(on,text))

    companion object { const val ACTION_APPLY="com.supreme.cardsp.APPLY"; const val ACTION_STOP="com.supreme.cardsp.STOP"; const val CHANNEL="car_dsp" }
}
