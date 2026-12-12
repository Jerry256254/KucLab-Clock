package dev.kuclab.clock.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kuclab.clock.Alarm
import dev.kuclab.clock.AlarmScheduler
import dev.kuclab.clock.Alarms
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** One sleep cycle plus the usual time it takes to actually fall asleep. */
private const val SLEEP_CYCLE_MS = 90 * 60_000L
private const val FALL_ASLEEP_MS = 15 * 60_000L

/** Latest bedtimes that still fit whole 90-minute cycles before [wakeAt] (two shown). */
private fun suggestedBedtimes(wakeAt: Long, now: Long): List<Long> =
    (6 downTo 3)
        .map { cycles -> wakeAt - cycles * SLEEP_CYCLE_MS - FALL_ASLEEP_MS }
        .filter { it >= now + FALL_ASLEEP_MS }
        .takeLast(2)

/** Fresh-feeling wake times if the user fell asleep right now (two shown, earliest first). */
private fun wakeTimesIfSleepingNow(now: Long): List<Long> =
    (4..6)
        .map { cycles -> now + FALL_ASLEEP_MS + cycles * SLEEP_CYCLE_MS }
        .takeLast(2)

private fun formatTimes(times: List<Long>): String =
    times.joinToString(" · ") { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it)) }

private val quickAlarmMinutes = listOf(5, 10, 15, 30, 60)

@Composable
fun ClockScreen() {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var hourMinute by remember { mutableStateOf("00:00") }
    var seconds by remember { mutableStateOf("00") }
    var date by remember { mutableStateOf("") }
    // Bumped whenever this screen itself changes the alarm list (quick alarm), so the
    // "next alarm" card reflects it immediately instead of on the next minute flip.
    var revision by remember { mutableStateOf(0) }
    var quickFeedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val formatter = SimpleDateFormat("EEEE d. MMMM", Locale("cs"))
        while (true) {
            val now = Calendar.getInstance()
            hourMinute = String.format("%02d:%02d", now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE))
            seconds = String.format("%02d", now.get(Calendar.SECOND))
            date = formatter.format(now.time).replaceFirstChar { it.uppercase(Locale("cs")) }
            delay(200)
        }
    }

    LaunchedEffect(quickFeedback) {
        if (quickFeedback != null) {
            delay(4000)
            quickFeedback = null
        }
    }

    val nextAlarm = remember(hourMinute, revision) { AlarmScheduler.nextUpcoming(context) }
    val greeting = remember(hourMinute) {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..10 -> "Dobré ráno"
            in 11..17 -> "Dobré odpoledne"
            else -> "Dobrý večer"
        }
    }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(greeting, color = OnDark, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(date, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
        }

        Column(
            Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    hourMinute,
                    color = OnDark,
                    fontSize = 92.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-4).sp,
                    lineHeight = 96.sp
                )
                Spacer(Modifier.width(10.dp))
                AnimatedContent(
                    targetState = seconds,
                    transitionSpec = {
                        (slideInVertically { it / 2 } + fadeIn()) togetherWith
                            (slideOutVertically { -it / 2 } + fadeOut())
                    },
                    label = "seconds"
                ) { value ->
                    Text(
                        value,
                        color = Accent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 18.dp)
                    )
                }
            }
        }

        // --- Quick alarm: a one-shot alarm X minutes from now, in two taps. ---
        Column(Modifier.fillMaxWidth()) {
            Text("Rychlobudík", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.2.sp, modifier = Modifier.padding(start = 2.dp, bottom = 8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                quickAlarmMinutes.forEach { minutes ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CardBg)
                            .clickable {
                                haptics.confirm()
                                val at = Alarms.createQuickAlarm(context, minutes)
                                revision++
                                quickFeedback =
                                    "Budík v ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(at))} nastaven"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (minutes < 60) "+$minutes min" else "+1 h",
                            color = OnDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            AnimatedVisibility(visible = quickFeedback != null, enter = fadeIn() + slideInVertically { it / 2 }, exit = fadeOut()) {
                Row(
                    Modifier.padding(top = 10.dp, start = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Icon(
                        AppIcons.Budik,
                        contentDescription = null,
                        tint = Accent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        quickFeedback.orEmpty(),
                        color = Accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 7.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // --- Next alarm, with a sleep-cycle hint for it. ---
        if (nextAlarm != null) {
            NextAlarmCard(nextAlarm.first, nextAlarm.second)
        } else {
            Column(Modifier.fillMaxWidth().hairlineCard().padding(horizontal = 18.dp, vertical = 16.dp)) {
                Text("Žádný budík není zapnutý", color = OnDark, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("Zapni budík v záložce Budíky.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                SleepHintLine("Kdybys usnul teď, svěží vstávání: ${formatTimes(wakeTimesIfSleepingNow(System.currentTimeMillis()))}")
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun NextAlarmCard(alarm: Alarm, triggerAt: Long) {
    val weekday = remember(triggerAt) {
        SimpleDateFormat("EEEE", Locale("cs")).format(Date(triggerAt))
            .replaceFirstChar { it.uppercase(Locale("cs")) }
    }
    val bedtimeHint = remember(triggerAt) {
        val now = System.currentTimeMillis()
        suggestedBedtimes(triggerAt, now)
    }
    Column(
        Modifier.fillMaxWidth().hairlineCard().padding(horizontal = 18.dp, vertical = 15.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Příští budík", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    listOfNotNull(
                        weekday,
                        alarm.label.takeIf { it.isNotBlank() }
                    ).joinToString(" · "),
                    color = OnDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
            Text(
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(triggerAt)),
                color = Accent,
                fontSize = 26.sp,
                fontWeight = FontWeight.W600
            )
        }
        if (bedtimeHint.size >= 1) {
            SleepHintLine("Jdi spát v ${formatTimes(bedtimeHint)} — vstaneš po celých 90min cyklech")
        }
    }
}

@Composable
private fun SleepHintLine(text: String) {
    Row(
        Modifier.padding(top = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.Icon(
            AppIcons.Moon,
            contentDescription = null,
            tint = Muted,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text,
            color = Muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 7.dp)
        )
    }
}
