package com.example.scratchcard.scratch

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.scratchcard.R
import com.example.scratchcard.navigation.Routes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScratchCardScreen(navController: NavController) {

    val context = LocalContext.current
    var showOverlay by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }

    // scratch path
    val scratchPath = remember { mutableStateOf(Path()) }

    val overlayImage = ImageBitmap.imageResource(
        LocalContext.current.resources,
        R.drawable.scratch_overlayy
    )

    /* ---------------- MAIN SCREEN ---------------- */
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFF1E9E9), Color(0xFFE6E6E6))
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        Card(
            modifier = Modifier
                .width(300.dp)
                .height(360.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text("Scratch & Win 🎁", style = MaterialTheme.typography.titleLarge)

                Spacer(Modifier.height(32.dp))

                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFE0E0E0))
                        .clickable { showOverlay = true }, // Make the whole box clickable
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tap card to scratch",
                        color = Color.Red,
                    )
                }
            }
        }
    }

    /* ---------------- OVERLAY ---------------- */
    if (showOverlay) {

        var scratchedEnough by remember { mutableStateOf(false) }
        var scratchProgress by remember { mutableStateOf(0) }
        val currentPath = remember { Path() }
        val points = remember { mutableStateListOf<Offset>() }

        Dialog(onDismissRequest = {
            showOverlay = false
            scratchPath.value = Path()
        }) {

            Card(
                modifier = Modifier
                    .width(320.dp)
                    .height(440.dp),
                shape = RoundedCornerShape(24.dp)
            ) {

                Box(modifier = Modifier.fillMaxSize()) {

                    /* ❌ CLOSE BUTTON — INSIDE, CENTER TOP */
                    IconButton(
                        onClick = {
                            showOverlay = false
                            scratchPath.value = Path()
                        },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp) // Use padding for consistent spacing
                            .size(36.dp)
                            .background(Color.Black.copy(0.6f), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 56.dp, start = 20.dp, end = 20.dp, bottom = 20.dp), // Increased top padding
                        horizontalAlignment = Alignment.CenterHorizontally,
                        // 🔥 1. Changed vertical arrangement
                        verticalArrangement = Arrangement.Top
                    ) {

                        /* SCRATCH AREA */
                        Box(
                            modifier = Modifier.size(200.dp),
                            contentAlignment = Alignment.Center
                        ) {

                            // reward underlay
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFFA8B7D2), Color(0xFFAAA0D7))
                                        ),
                                        RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "🎉 5$ from appstorys",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            if (!scratchedEnough) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(16.dp))
                                        .graphicsLayer { alpha = 0.99f }
                                        .pointerInput(Unit) {
                                            detectDragGestures(
                                                onDragStart = { points.add(it) },
                                                onDragEnd = { points.clear() }, // 🔥 Clear points on drag end
                                                onDrag = { change, _ ->
                                                    points.add(change.position)

                                                    if (points.size >= 3) {
                                                        val (p1, p2, p3) = points.takeLast(3)

                                                        val mid1 = Offset((p1.x + p2.x) / 2, (p1.y + p2.y) / 2)
                                                        val mid2 = Offset((p2.x + p3.x) / 2, (p2.y + p3.y) / 2)

                                                        currentPath.moveTo(mid1.x, mid1.y)
                                                        currentPath.quadraticBezierTo(p2.x, p2.y, mid2.x, mid2.y)

                                                        scratchPath.value = Path().apply {
                                                            addPath(currentPath)
                                                        }

                                                        scratchProgress++
                                                        if (scratchProgress > 90) scratchedEnough = true
                                                    }
                                                }
                                            )
                                        }
                                ) {
                                    drawImage(
                                        overlayImage,
                                        dstSize = IntSize(size.width.toInt(), size.height.toInt())
                                    )

                                    drawPath(
                                        scratchPath.value,
                                        Color.Transparent,
                                        style = Stroke(60f, cap = StrokeCap.Round, join = StrokeJoin.Round), // Added join
                                        blendMode = BlendMode.Clear
                                    )
                                }
                            }
                        }

                        // 🔥 2. Add a weighted Spacer to push content apart
                        Spacer(modifier = Modifier.weight(1f))

                        // This Column now holds the buttons at the bottom
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (scratchedEnough) {
                                Button(
                                    onClick = {
                                        Toast.makeText(context, "Offer Claimed 🎉", Toast.LENGTH_SHORT).show()
                                        showOverlay = false
                                        navController.navigate(Routes.HOME) {
                                            popUpTo(Routes.SCRATCH) { inclusive = true }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Claim Offer")
                                }

                                TextButton(onClick = { showTerms = true }) {
                                    Text("Terms & Conditions")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /* ---------------- TERMS ---------------- */
    if (showTerms) {
        ModalBottomSheet(onDismissRequest = { showTerms = false }) {
            Column(Modifier.padding(20.dp)) {
                Text("Eligibility", style = MaterialTheme.typography.titleMedium)
                Text("Only eligible users can participate.")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ScratchCardPreview() {
    ScratchCardScreen(rememberNavController())
}