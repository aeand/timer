package se.aeand.timer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.delay

/* TODO
link from notification to app, on click
background running
fix audio
add better timer sound
splashscreen
nice looking ui
improve look of notification
*/

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ActivityCompat.requestPermissions(
            this,
            arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
            0
        )

        val channel = NotificationChannel("TIMER_CHANNEL", "Running Notifications",
            NotificationManager.IMPORTANCE_LOW)
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannels(listOf(channel))

        val player = MediaPlayer.create(applicationContext, R.raw.meat)
        player.isLooping = true

        setContent {
            Column(Modifier
                .fillMaxSize()
                .systemBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                val timer = remember { mutableIntStateOf(0) }

                val run = remember { mutableStateOf(false) }

                val hours = remember { mutableStateOf("") }
                val minutes = remember { mutableStateOf("") }
                val seconds = remember { mutableStateOf("") }
                val focusManager = LocalFocusManager.current

                fun setTimer() {
                    if (seconds.value.isNotBlank()) {
                        timer.intValue = seconds.value.toInt()
                    }
                    if (minutes.value.isNotBlank()) {
                        timer.intValue += minutes.value.toInt() * 60
                    }
                    if (hours.value.isNotBlank()) {
                        timer.intValue += hours.value.toInt() * 60 * 60
                    }
                }

                fun validateInput(it: String): String {
                    return if (it.isNotBlank() && it.matches(Regex("^\\d*\$")) && it.toInt() < 60) it
                    else if (!it.matches(Regex("^\\d*\$"))) ""
                    else if (it.isBlank()) ""
                    else "59"
                }

                LaunchedEffect(key1 = run.value, key2 = timer.intValue) {
                    if (!run.value) return@LaunchedEffect

                    if (timer.intValue <= 0) {
                        player.start()
                        timer.intValue = 0;
                        stopNotification()
                    }

                    if (timer.intValue > 0) {
                        delay(1_000)
                        timer.intValue -= 1
                        updateNotification(timer.intValue)
                    }
                }

                Row(modifier = Modifier) {
                    BasicTextField(
                        modifier = Modifier.border(1.dp, Color.Black),
                        value = hours.value,
                        onValueChange = { it: String -> hours.value = validateInput(it) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                focusManager.moveFocus(FocusDirection.Right)
                            }
                        ))
                    BasicTextField(
                        modifier = Modifier.border(1.dp, Color.Black),
                        value = minutes.value,
                        onValueChange = { it: String -> minutes.value = validateInput(it) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                focusManager.moveFocus(FocusDirection.Right)
                            }
                        ))
                    BasicTextField(
                        modifier = Modifier.border(1.dp, Color.Black),
                        value = seconds.value,
                        onValueChange = { it: String -> seconds.value = validateInput(it) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                setTimer()
                            }
                        ))
                    Button(onClick = {
                        setTimer()
                    }) {
                        Text("set")
                    }
                }

                Row {
                    Button(onClick = {
                        //start new
                        if (run.value && timer.intValue == 0) {
                            run.value = true
                            player.pause()
                            setTimer()
                            createNotification(timer.intValue)
                        }

                        //pause
                        if (run.value && timer.intValue > 0) {
                            run.value = false
                            player.pause()
                        }

                        //resume
                        if (!run.value && timer.intValue > 0) {
                            run.value = true
                            player.pause()
                        }

                        //stop
                        if (run.value && timer.intValue == 0) {
                            run.value = false
                            player.pause()
                            setTimer()
                            stopNotification()
                        }
                    }) {
                        Text(if (run.value) "stop" else "start")
                    }
                }

                Text(
                    "hours: ${timer.intValue / 60 / 60 % 60}"
                )
                Text(
                    "minutes: ${timer.intValue / 60 % 60}"
                )
                Text(
                    "seconds: ${timer.intValue % 60}"
                )
            }
        }
    }

    fun createNotification(time: Int) {
        Intent(applicationContext, TimerService::class.java).also {
            it.action = TimerService.Actions.START.toString()
            it.putExtra("time", time)
            startService(it)
        }
    }

    fun updateNotification(time: Int) {
        Intent(applicationContext, TimerService::class.java).also {
            it.action = TimerService.Actions.UPDATE.toString()
            it.putExtra("time", time)
            startService(it)
        }
    }

    fun stopNotification() {
        Intent(applicationContext, TimerService::class.java).also {
            it.action = TimerService.Actions.STOP.toString()
            startService(it)
        }
    }
}
