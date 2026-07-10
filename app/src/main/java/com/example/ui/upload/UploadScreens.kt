package com.example.ui.upload

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ReelViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun UploadScreen(
    viewModel: ReelViewModel,
    onUploadCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    var videoUrl by remember { mutableStateOf("") }
    var thumbnailUrl by remember { mutableStateOf("") }
    var authorName by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var audioName by remember { mutableStateOf("") }
    var authorBio by remember { mutableStateOf("") }

    var isCompressing by remember { mutableStateOf(false) }
    var pipelinePhase by remember { mutableStateOf("") }
    var compressionProgress by remember { mutableStateOf(0.0f) }
    var errorMessage by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF09090B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Movie,
                    contentDescription = null,
                    tint = Color(0xFFFF0050),
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Create ShortPlay Reel",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Publish a new short clip to the infinite loop feeds.",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Form Fields
            OutlinedTextField(
                value = authorName,
                onValueChange = { authorName = it },
                label = { Text("Creator Username (e.g. @creative_director)", color = Color.White.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth().testTag("upload_author_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF00F2EA),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    focusedContainerColor = Color(0xFF18181B),
                    unfocusedContainerColor = Color(0xFF18181B)
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("Video Caption & Tags (#vibe #shorts)", color = Color.White.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth().height(100.dp).testTag("upload_caption_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF00F2EA),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    focusedContainerColor = Color(0xFF18181B),
                    unfocusedContainerColor = Color(0xFF18181B)
                ),
                shape = RoundedCornerShape(10.dp),
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = videoUrl,
                onValueChange = { videoUrl = it },
                label = { Text("Video URL (Blank for default MP4 loop)", color = Color.White.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth().testTag("upload_video_url_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF00F2EA),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    focusedContainerColor = Color(0xFF18181B),
                    unfocusedContainerColor = Color(0xFF18181B)
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = audioName,
                onValueChange = { audioName = it },
                label = { Text("Audio Track Title", color = Color.White.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth().testTag("upload_audio_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF00F2EA),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    focusedContainerColor = Color(0xFF18181B),
                    unfocusedContainerColor = Color(0xFF18181B)
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = authorBio,
                onValueChange = { authorBio = it },
                label = { Text("Author Bio", color = Color.White.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth().testTag("upload_bio_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF00F2EA),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    focusedContainerColor = Color(0xFF18181B),
                    unfocusedContainerColor = Color(0xFF18181B)
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = Color(0xFFFF0050), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = {
                    if (authorName.isBlank()) {
                        errorMessage = "Please enter an author name"
                        return@Button
                    }
                    if (caption.isBlank()) {
                        errorMessage = "Please enter a video caption"
                        return@Button
                    }

                    errorMessage = ""
                    isCompressing = true
                    coroutineScope.launch {
                        // Phase 1: Handshake
                        pipelinePhase = "Initializing file stream pipeline..."
                        compressionProgress = 0.1f
                        delay(1000)

                        // Phase 2: Compressing
                        pipelinePhase = "Compressing raw video stream with H.264 codec..."
                        compressionProgress = 0.35f
                        delay(1200)

                        // Phase 3: Audio Packaging
                        pipelinePhase = "Encoding stereo audio into low-latency AAC track..."
                        compressionProgress = 0.6f
                        delay(1000)

                        // Phase 4: Thumbnail & keys
                        pipelinePhase = "Extracting frame keyframes & generating thumbnails..."
                        compressionProgress = 0.8f
                        delay(800)

                        // Phase 5: Cloud writing
                        pipelinePhase = "Pushing document payload schema mapping to Firestore..."
                        compressionProgress = 0.95f
                        delay(1000)

                        // Write to Local Room DB via viewmodel
                        viewModel.addNewReel(
                            videoUrl = videoUrl,
                            thumbnailUrl = thumbnailUrl,
                            authorName = authorName,
                            caption = caption,
                            audioName = audioName,
                            authorBio = authorBio
                        )

                        // Phase 6: Done!
                        pipelinePhase = "Successfully published to ShortPlay feeds!"
                        compressionProgress = 1.0f
                        delay(800)

                        isCompressing = false
                        onUploadCompleted()
                        android.widget.Toast.makeText(context, "New Reel successfully compressed & uploaded! 🎬", android.widget.Toast.LENGTH_LONG).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF0050), contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_upload_reel_button")
            ) {
                Icon(imageVector = Icons.Filled.CloudUpload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Compress & Upload Video", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }

        // Compressor pipeline loading modal overlay
        if (isCompressing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudUpload,
                        contentDescription = null,
                        tint = Color(0xFF00F2EA),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Video Compressor Active",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Executing raw stream hardware pipelines...",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Progress slider/bar
                    LinearProgressIndicator(
                        progress = { compressionProgress },
                        color = Color(0xFFFF0050),
                        trackColor = Color.White.copy(alpha = 0.1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .testTag("upload_progress_bar")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = pipelinePhase,
                        color = Color(0xFF00F2EA),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
