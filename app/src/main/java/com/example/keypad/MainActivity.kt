package com.example.keypad

import android.app.Activity
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Button
import java.util.Locale

/*
 * What each button does. Change these lines to change the keypad.
 *   Say("1")         the phone says the word out loud
 *   Tone(type)       a phone beep
 *   Song(R.raw.name) plays a sound file you put in app/src/main/res/raw/
 *                    (for example song1.mp3, then use R.raw.song1)
 */
sealed class KeyAction {
    data class Say(val text: String) : KeyAction()
    data class Tone(val type: Int) : KeyAction()
    data class Song(val resId: Int) : KeyAction()
}

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private var tone: ToneGenerator? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var player: MediaPlayer? = null

    private val keyActions: Map<Int, KeyAction> by lazy {
        mapOf(
            R.id.key1 to KeyAction.Say("1"),
            R.id.key2 to KeyAction.Say("2"),
            R.id.key3 to KeyAction.Say("3"),
            R.id.key4 to KeyAction.Say("4"),
            R.id.key5 to KeyAction.Say("5"),
            R.id.key6 to KeyAction.Say("6"),
            R.id.key7 to KeyAction.Say("7"),
            R.id.key8 to KeyAction.Say("8"),
            R.id.key9 to KeyAction.Say("9"),
            R.id.key0 to KeyAction.Say("0"),
            // Example: to make key 1 play a song instead, use this line
            // and delete the Say("1") line above:
            // R.id.key1 to KeyAction.Song(R.raw.song1),
            R.id.keyRed to KeyAction.Tone(ToneGenerator.TONE_PROP_NACK),
            R.id.keyGreen to KeyAction.Tone(ToneGenerator.TONE_PROP_BEEP)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tone = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
        tts = TextToSpeech(this, this)

        for ((id, action) in keyActions) {
            findViewById<Button>(id).setOnClickListener { perform(action) }
        }

        // Pin the app to the screen: Home and Recent apps are blocked.
        // Exit is done by a parent (see the instructions).
        startLockTask()
    }

    private fun perform(action: KeyAction) {
        when (action) {
            is KeyAction.Say -> {
                if (ttsReady) {
                    tts?.speak(action.text, TextToSpeech.QUEUE_FLUSH, null, null)
                }
            }
            is KeyAction.Tone -> {
                tone?.startTone(action.type, 300)
            }
            is KeyAction.Song -> {
                player?.release()
                val mp = MediaPlayer.create(this, action.resId)
                player = mp
                mp?.setOnCompletionListener { finished ->
                    finished.release()
                    if (player === finished) player = null
                }
                mp?.start()
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.UK)
            ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    // The back button does nothing while the keypad is open.
    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onBackPressed() {
        // intentionally empty
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        player?.release()
        player = null
        tone?.release()
        tone = null
        super.onDestroy()
    }
}
