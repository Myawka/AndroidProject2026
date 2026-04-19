package com.example.lab7

import android.content.*
import android.os.*
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    private var boundService: MyBoundService? = null
    private var isBound = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as MyBoundService.LocalBinder
            boundService = binder.getService()
            isBound = true
            Toast.makeText(this@MainActivity, "Bound connected", Toast.LENGTH_SHORT).show()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var time by remember { mutableStateOf("нет данных") }

            Column(modifier = Modifier.padding(16.dp)) {

                Button(onClick = {
                    startService(Intent(this@MainActivity, MyService::class.java))
                }) {
                    Text("Start Service")
                }

                Spacer(Modifier.height(8.dp))

                Button(onClick = {
                    val intent = Intent(this@MainActivity, MyService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(intent)
                    } else startService(intent)
                }) {
                    Text("Start Foreground Service")
                }

                Spacer(Modifier.height(8.dp))

                Button(onClick = {
                    bindService(
                        Intent(this@MainActivity, MyBoundService::class.java),
                        connection,
                        Context.BIND_AUTO_CREATE
                    )
                }) {
                    Text("Bind Service")
                }

                Spacer(Modifier.height(8.dp))

                Button(onClick = {
                    time = boundService?.getTime() ?: "null"
                }) {
                    Text("Get Time")
                }

                Spacer(Modifier.height(8.dp))

                Text("Time: $time")

                Spacer(Modifier.height(8.dp))

                Button(onClick = {
                    if (isBound) {
                        unbindService(connection)
                        isBound = false
                    }
                }) {
                    Text("Unbind")
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) unbindService(connection)
    }
}