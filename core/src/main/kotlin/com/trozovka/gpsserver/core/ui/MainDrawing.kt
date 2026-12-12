package com.trozovka.gpsserver.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trozovka.gpsserver.core.R

/**
 * The drawing at the top of the main page: the phone joined to the laptop by a cable, the laptop
 * showing the chart with the ship. It is only a picture: screen readers skip it. The day screen has
 * its own copy with a dark phone and laptop, so they show on white.
 */
@Composable
fun MainDrawing(modifier: Modifier = Modifier, height: Dp = 104.dp) {
    Image(
        painter = painterResource(if (LocalNightScreen.current) R.drawable.main_drawing else R.drawable.main_drawing_day),
        contentDescription = null,
        modifier = modifier.fillMaxWidth().padding(bottom = 8.dp).height(height),
    )
}

/**
 * Sideways layout: shows the drawing above [content] only when both fit in [room] (the height of
 * the column on the screen). When they do not fit, only the content is shown, so the drawing
 * never adds scrolling.
 */
@Composable
fun DrawingIfRoom(room: Dp, content: @Composable () -> Unit) {
    Layout(content = { MainDrawing(); Box { content() } }) { measurables, constraints ->
        val loose = constraints.copy(minHeight = 0)
        val drawing = measurables[0].measure(loose)
        val body = measurables[1].measure(loose)
        val show = drawing.height + body.height <= room.roundToPx()
        val top = if (show) drawing.height else 0
        layout(maxOf(drawing.width, body.width), top + body.height) {
            if (show) drawing.placeRelative(0, 0)
            body.placeRelative(0, top)
        }
    }
}
