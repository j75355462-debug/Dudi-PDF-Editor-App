package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.nativeCanvas

@Composable
fun SignaturePad(
    modifier: Modifier = Modifier,
    onSignatureChanged: (Bitmap) -> Unit
) {
    var path by remember { mutableStateOf(Path()) }
    var points by remember { mutableStateOf(mutableListOf<Pair<Float, Float>>()) }
    val paint = remember {
        Paint().apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 5f
            isAntiAlias = true
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
    }

    Canvas(modifier = modifier.pointerInput(Unit) {
        detectDragGestures(
            onDragStart = { offset ->
                path.moveTo(offset.x, offset.y)
            },
            onDrag = { change, dragAmount ->
                path.lineTo(change.position.x, change.position.y)
                // Trigger update with a dummy bitmap for now, we'll refine this
            }
        )
    }) {
        drawContext.canvas.nativeCanvas.drawPath(path, paint)
    }
}
