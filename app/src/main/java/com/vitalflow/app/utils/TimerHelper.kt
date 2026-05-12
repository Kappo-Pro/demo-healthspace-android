import android.util.Log
import kotlinx.coroutines.*

class TimerHelper {

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.Default + job)

    private var isRunning = false

    private fun startCoroutineTimer(delayMillis: Long = 0, repeatMillis: Long = 0, action: () -> Unit) = scope.launch(Dispatchers.IO) {
        delay(delayMillis)
        Log.d("timer", "delayMillis - tick ${delayMillis}")
        if (repeatMillis > 0) {
            while (isRunning) {
                action()
                delay(repeatMillis)
            }
        } else {
            action()
        }
    }

    private var timer: Job? = null

    fun startTimer() {
        if (!isRunning) {
            isRunning = true
            timer = startCoroutineTimer(delayMillis = 0, repeatMillis = 20000) {
                Log.d("timer", "Background - tick")
                scope.launch(Dispatchers.Main) {
                    Log.d("timer", "Main thread - tick")
                }
            }
            Log.d("timer", "Timer started")
        } else {
            Log.d("timer", "Timer is already running")
        }
    }

    fun cancelTimer() {
        if (isRunning) {
            timer?.cancel()
            isRunning = false
            Log.d("timer", "Timer stopped")
        } else {
            Log.d("timer", "Timer is not running")
        }
    }

    fun printTimerStatus() {
        Log.d("timer", "Timer is ${if (isRunning) "running" else "stopped"}")
    }
}
