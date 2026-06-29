package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserEntity
import com.example.ui.theme.*

@Composable
fun CallScreen(
    user: UserEntity?,
    isVideo: Boolean,
    isIncoming: Boolean,
    isConnecting: Boolean,
    isCallActive: Boolean,
    duration: Int,
    isMicMuted: Boolean,
    isVideoMuted: Boolean,
    isSpeakerOn: Boolean,
    onAcceptCall: () -> Unit,
    onEndCall: () -> Unit,
    onToggleMic: () -> Unit,
    onToggleVideo: () -> Unit,
    onToggleSpeaker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedTime = String.format("%02d:%02d", duration / 60, duration % 60)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceBlack)
    ) {
        // BACKGROUND RENDER (Video Stream simulation or deep space gradient)
        if (isVideo && isCallActive && !isVideoMuted) {
            // Full screen cosmic background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            listOf(CosmicAmethyst.copy(alpha = 0.4f), SpaceBlack)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // High fidelity abstract canvas to represent incoming streaming video
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = null,
                        tint = ElectricBlue.copy(alpha = 0.15f),
                        modifier = Modifier.size(180.dp)
                    )
                    Text(
                        text = "Receiving Kepler Stream",
                        color = MutedGrey.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            // Voice mode background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(SpaceBlack, DeepNebula, SpaceBlack)
                        )
                    )
            )
        }

        // TOP HEADER: Caller Information
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Big Avatar Circle
            val color = try {
                Color(android.graphics.Color.parseColor(user?.avatarUrl ?: "#4080FF"))
            } catch (e: Exception) {
                ElectricBlue
            }

            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(3.dp, if (isVideo) CosmicAmethyst else ElectricBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user?.displayName?.take(1)?.uppercase() ?: "C",
                    color = SpaceBlack,
                    fontWeight = FontWeight.Black,
                    fontSize = 44.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = user?.displayName ?: "Unknown Cosmic Node",
                color = StarryWhite,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            val callStatusText = when {
                isConnecting -> if (isIncoming) "INCOMING SIGNAL..." else "ESTABLISHING FREQUENCY..."
                isCallActive -> "CONNECTED • $formattedTime"
                else -> "DISCONNECTED"
            }
            Text(
                text = callStatusText,
                color = if (isCallActive) GlowingEmerald else if (isConnecting) SolarGold else NovaRed,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        }

        // MIDDLE VIEWPORT: Picture-in-Picture (My Stream)
        if (isVideo && isCallActive) {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 180.dp, end = 24.dp)
                    .size(100.dp, 140.dp)
                    .border(1.5.dp, ElectricBlue, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = SlateGrey),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (isVideoMuted) {
                        Icon(imageVector = Icons.Default.VideocamOff, contentDescription = "My Camera Off", tint = NovaRed)
                    } else {
                        // Simulated local feed
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(ElectricBlue.copy(alpha = 0.4f), SpaceBlack)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "My Feed",
                                color = StarryWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // BOTTOM TRAY: Control Buttons
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 48.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Incoming Actions Row (Accept / Decline)
                if (isIncoming && isConnecting) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Decline
                        IconButton(
                            onClick = onEndCall,
                            modifier = Modifier
                                .size(64.dp)
                                .background(NovaRed, CircleShape)
                        ) {
                            Icon(imageVector = Icons.Default.CallEnd, contentDescription = "Decline Call", tint = Color.White)
                        }

                        Spacer(modifier = Modifier.width(64.dp))

                        // Accept
                        IconButton(
                            onClick = onAcceptCall,
                            modifier = Modifier
                                .size(64.dp)
                                .background(GlowingEmerald, CircleShape)
                        ) {
                            Icon(imageVector = Icons.Default.Call, contentDescription = "Accept Call", tint = SpaceBlack)
                        }
                    }
                } else {
                    // Ongoing Call Controls Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mute Mic
                        IconButton(
                            onClick = onToggleMic,
                            modifier = Modifier
                                .size(50.dp)
                                .background(if (isMicMuted) NovaRed.copy(alpha = 0.2f) else SlateGrey, CircleShape)
                                .border(width = if (isMicMuted) 1.dp else 0.dp, color = NovaRed, shape = CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isMicMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Mute Mic",
                                tint = if (isMicMuted) NovaRed else StarryWhite
                            )
                        }

                        // Toggle Camera (if video call)
                        if (isVideo) {
                            IconButton(
                                onClick = onToggleVideo,
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(if (isVideoMuted) NovaRed.copy(alpha = 0.2f) else SlateGrey, CircleShape)
                                    .border(width = if (isVideoMuted) 1.dp else 0.dp, color = NovaRed, shape = CircleShape)
                        ) {
                                Icon(
                                    imageVector = if (isVideoMuted) Icons.Default.VideocamOff else Icons.Default.Videocam,
                                    contentDescription = "Mute Video",
                                    tint = if (isVideoMuted) NovaRed else StarryWhite
                                )
                            }
                        }

                        // Toggle Speakerphone
                        IconButton(
                            onClick = onToggleSpeaker,
                            modifier = Modifier
                                .size(50.dp)
                                .background(if (isSpeakerOn) ElectricBlue.copy(alpha = 0.2f) else SlateGrey, CircleShape)
                                .border(width = if (isSpeakerOn) 1.dp else 0.dp, color = ElectricBlue, shape = CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                                contentDescription = "Speakerphone",
                                tint = if (isSpeakerOn) ElectricBlue else StarryWhite
                            )
                        }

                        // Hang up
                        IconButton(
                            onClick = onEndCall,
                            modifier = Modifier
                                .testTag("hangup_button")
                                .size(58.dp)
                                .background(NovaRed, CircleShape)
                        ) {
                            Icon(imageVector = Icons.Default.CallEnd, contentDescription = "Hang up", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}
