package com.example.pumpup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val repository by lazy { PumpRepository(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PumpScreen(repository = repository)
                }
            }
        }
    }
}

@Composable
private fun PumpScreen(repository: PumpRepository) {
    val lastPumpTime by repository.lastPumpTimeMillis.collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(lastPumpTime) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(60_000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Button(onClick = {
            scope.launch {
                repository.recordCurrentTime(System.currentTimeMillis())
            }
        }) {
            Text(text = stringResource(id = R.string.record_button))
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (lastPumpTime == null) {
            Text(text = stringResource(id = R.string.no_record))
        } else {
            val lastText = formatDateTime(lastPumpTime!!)
            val elapsedText = formatElapsed(lastPumpTime!!, nowMillis)

            Text(text = stringResource(id = R.string.last_pump_time, lastText))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = stringResource(id = R.string.elapsed_time, elapsedText))
        }
    }
}

private fun formatDateTime(timeMillis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return formatter.format(Date(timeMillis))
}

private fun formatElapsed(fromMillis: Long, toMillis: Long): String {
    val totalMinutes = ((toMillis - fromMillis).coerceAtLeast(0L)) / 60_000
    val days = totalMinutes / (24 * 60)
    val hours = (totalMinutes % (24 * 60)) / 60
    val minutes = totalMinutes % 60

    return buildString {
        if (days > 0) append("${days}天 ")
        if (hours > 0 || days > 0) append("${hours}小时 ")
        append("${minutes}分钟")
    }.trim()
}
