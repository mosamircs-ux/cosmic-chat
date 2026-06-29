package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.rememberInfiniteTransition
import coil.compose.AsyncImage
import com.example.data.model.ChatEntity
import com.example.data.model.MessageEntity
import com.example.data.model.UserEntity
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    chat: ChatEntity,
    messages: List<MessageEntity>,
    currentUser: UserEntity?,
    isTyping: Boolean,
    onSendMessage: (String, String, String?, String?, String?) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onAddReaction: (String, String) -> Unit,
    onBlockUser: (String) -> Unit,
    onRemoveContact: (String) -> Unit,
    onStartCall: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var textState by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Thread Reply State
    var replyingToMessage by remember { mutableStateOf<MessageEntity?>(null) }

    // Action Dropdown Menu
    var showMenu by remember { mutableStateOf(false) }

    // Attachment Dialog
    var showAttachmentSheet by remember { mutableStateOf(false) }

    // Voice Recording Simulation State
    var isRecordingVoice by remember { mutableStateOf(false) }
    var voiceRecordDuration by remember { mutableStateOf(0) }

    // Scroll to bottom on new messages
    LaunchedEffect(messages.size, isTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceBlack),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepNebula,
                    titleContentColor = StarryWhite
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go Back", tint = StarryWhite)
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { showMenu = true }
                    ) {
                        // Avatar
                        val color = try {
                            Color(android.graphics.Color.parseColor(chat.avatarUrl))
                        } catch (e: Exception) {
                            ElectricBlue
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (chat.isGroup) CosmicAmethyst else color),
                            contentAlignment = Alignment.Center
                        ) {
                            if (chat.isGroup) {
                                Icon(imageVector = Icons.Default.Groups, contentDescription = null, tint = StarryWhite, modifier = Modifier.size(18.dp))
                            } else {
                                Text(
                                    text = chat.name.take(1).uppercase(),
                                    color = SpaceBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = chat.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isTyping) "Transmitting..." else if (chat.isGroup) "Kepler Channel" else "Secure Link Enabled",
                                fontSize = 11.sp,
                                color = if (isTyping) GlowingEmerald else MutedGrey,
                                fontWeight = if (isTyping) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                },
                actions = {
                    if (!chat.isGroup && chat.id != "user_nebula") {
                        IconButton(onClick = { onStartCall(false) }) {
                            Icon(imageVector = Icons.Default.Call, contentDescription = "Voice Call", tint = ElectricBlue)
                        }
                        IconButton(onClick = { onStartCall(true) }) {
                            Icon(imageVector = Icons.Default.Videocam, contentDescription = "Video Call", tint = CosmicAmethyst)
                        }
                    }

                    Box {
                        IconButton(onClick = { showMenu = !showMenu }) {
                            Icon(imageVector = Icons.Default.MoreVert, contentDescription = "More Options", tint = StarryWhite)
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(DeepNebula)
                        ) {
                            if (!chat.isGroup && chat.id != "user_nebula") {
                                DropdownMenuItem(
                                    text = { Text("Quarantine (Block) Node", color = NovaRed) },
                                    onClick = {
                                        onBlockUser(chat.id)
                                        showMenu = false
                                    },
                                    leadingIcon = { Icon(Icons.Default.GppBad, contentDescription = null, tint = NovaRed) }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("De-authorize (Delete) Chat", color = StarryWhite) },
                                onClick = {
                                    onRemoveContact(chat.id)
                                    showMenu = false
                                },
                                leadingIcon = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = StarryWhite) }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(SpaceBlack)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ROW OF TOP TWO BENTO CARDS (Metadata + Status/Calls)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 1: Channel Info (1x1)
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateGrey),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        // Avatar
                        val color = try {
                            Color(android.graphics.Color.parseColor(chat.avatarUrl))
                        } catch (e: Exception) {
                            ElectricBlue
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (chat.isGroup) CosmicAmethyst else color),
                            contentAlignment = Alignment.Center
                        ) {
                            if (chat.isGroup) {
                                Icon(imageVector = Icons.Default.Groups, contentDescription = null, tint = StarryWhite, modifier = Modifier.size(18.dp))
                            } else {
                                Text(
                                    text = chat.name.take(1).uppercase(),
                                    color = StarryWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = chat.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = StarryWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isTyping) "Active Transmission" else "Link Ready",
                            fontSize = 11.sp,
                            color = if (isTyping) GlowingEmerald else MutedGrey,
                            fontWeight = if (isTyping) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }

                // Card 2: Interactive Signal/Quick Actions (1x1)
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicAmethyst),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Kepler Signal",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MutedGrey
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(GlowingEmerald)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (chat.isGroup) "GROUP CHANNEL" else "SECURE DIRECT",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = StarryWhite
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Quick Call icons inside Bento grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!chat.isGroup && chat.id != "user_nebula") {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.5f))
                                        .clickable { onStartCall(false) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = "Voice Call",
                                        tint = ElectricBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.5f))
                                        .clickable { onStartCall(true) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Videocam,
                                        contentDescription = "Video Call",
                                        tint = ElectricBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = "Secure Channel",
                                    fontSize = 10.sp,
                                    color = MutedGrey
                                )
                            }
                        }
                    }
                }
            }

            // Card 3: Large Scrollable Messages Log (Bento Grid Main Area)
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(messages) { msg ->
                            val isMe = msg.senderId == currentUser?.id
                            MessageBubble(
                                msg = msg,
                                isMe = isMe,
                                onAddReaction = { emoji -> onAddReaction(msg.id, emoji) },
                                onDelete = { onDeleteMessage(msg.id) },
                                onReply = { replyingToMessage = msg }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        if (isTyping) {
                            item {
                                TypingIndicatorBubble(chatName = chat.name)
                            }
                        }
                    }
                }
            }

            // Card 4: Bento Input/Composer Card
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = DeepNebula),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Replying Pre-View header
                    replyingToMessage?.let { replyMsg ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SlateGrey.copy(alpha = 0.5f))
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Reply,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Replying to ${replyMsg.senderName}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ElectricBlue
                                    )
                                    Text(
                                        text = replyMsg.content,
                                        fontSize = 12.sp,
                                        color = MutedGrey,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = { replyingToMessage = null },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cancel Reply",
                                    tint = StarryWhite,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    // Recording voice mode wave indicator
                    AnimatedVisibility(visible = isRecordingVoice) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NovaRed.copy(alpha = 0.15f))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(NovaRed)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Recording Voice Uplink... ${String.format("%02d", voiceRecordDuration)}s",
                                    color = StarryWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Button(
                                onClick = {
                                    isRecordingVoice = false
                                    onSendMessage(
                                        "Voice memo (${voiceRecordDuration}s)",
                                        "VOICE",
                                        "simulated_voice_uri",
                                        replyingToMessage?.id,
                                        replyingToMessage?.content
                                    )
                                    replyingToMessage = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NovaRed),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                            ) {
                                Text("SEND", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Main Inputs Row
                    if (!isRecordingVoice) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { showAttachmentSheet = true }) {
                                Icon(imageVector = Icons.Default.AttachFile, contentDescription = "Attachments", tint = ElectricBlue)
                            }

                            IconButton(
                                onClick = {
                                    isRecordingVoice = true
                                    voiceRecordDuration = 0
                                    scope.launch {
                                        while (isRecordingVoice) {
                                            delay(1000)
                                            voiceRecordDuration++
                                            if (voiceRecordDuration >= 15) {
                                                isRecordingVoice = false
                                                onSendMessage(
                                                    "Voice memo (15s)",
                                                    "VOICE",
                                                    "simulated_voice_uri",
                                                    replyingToMessage?.id,
                                                    replyingToMessage?.content
                                                )
                                                replyingToMessage = null
                                            }
                                        }
                                    }
                                }
                            ) {
                                Icon(imageVector = Icons.Default.Mic, contentDescription = "Voice Memo", tint = ElectricBlue)
                            }

                            TextField(
                                value = textState,
                                onValueChange = { textState = it },
                                placeholder = { Text("Secure frequency message...", fontSize = 14.sp, color = MutedGrey) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("message_input_field"),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = SpaceBlack,
                                    unfocusedContainerColor = SpaceBlack,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    disabledIndicatorColor = Color.Transparent,
                                    focusedTextColor = StarryWhite,
                                    unfocusedTextColor = StarryWhite
                                ),
                                shape = RoundedCornerShape(24.dp),
                                maxLines = 4
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            IconButton(
                                onClick = {
                                    if (textState.isNotBlank()) {
                                        onSendMessage(
                                            textState,
                                            "TEXT",
                                            null,
                                            replyingToMessage?.id,
                                            replyingToMessage?.content
                                        )
                                        textState = ""
                                        replyingToMessage = null
                                    }
                                },
                                enabled = textState.isNotBlank(),
                                modifier = Modifier
                                    .testTag("send_message_button")
                                    .background(
                                        if (textState.isNotBlank()) ElectricBlue else SlateGrey,
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "Send Message",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ATTACHMENT BOTTOM SHEET MOCK
    if (showAttachmentSheet) {
        AlertDialog(
            onDismissRequest = { showAttachmentSheet = false },
            title = { Text("Select Attachment Type", color = StarryWhite) },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAttachmentSheet = false }) {
                    Text("CLOSE", color = MutedGrey)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    AttachmentOptionRow(
                        icon = Icons.Default.Image,
                        title = "Cosmic Photo",
                        desc = "JPEG, PNG uncompressed imagery",
                        color = ElectricBlue,
                        onClick = {
                            onSendMessage(
                                "Orbit Snapshot",
                                "IMAGE",
                                "https://images.unsplash.com/photo-1451187580459-43490279c0fa?q=80&w=600",
                                replyingToMessage?.id,
                                replyingToMessage?.content
                            )
                            replyingToMessage = null
                            showAttachmentSheet = false
                        }
                    )

                    AttachmentOptionRow(
                        icon = Icons.Default.Videocam,
                        title = "Video Stream",
                        desc = "MP4 direct video log",
                        color = CosmicAmethyst,
                        onClick = {
                            onSendMessage(
                                "Spaceship Flight Deck.mp4",
                                "VIDEO",
                                "simulated_video_uri",
                                replyingToMessage?.id,
                                replyingToMessage?.content
                            )
                            replyingToMessage = null
                            showAttachmentSheet = false
                        }
                    )

                    AttachmentOptionRow(
                        icon = Icons.Default.FolderZip,
                        title = "Document File",
                        desc = "PDF, DOCX starfleet manifests",
                        color = SolarGold,
                        onClick = {
                            onSendMessage(
                                "Kepler_Navigation_Parameters.pdf",
                                "DOCUMENT",
                                "simulated_doc_uri",
                                replyingToMessage?.id,
                                replyingToMessage?.content
                            )
                            replyingToMessage = null
                            showAttachmentSheet = false
                        }
                    )
                }
            },
            containerColor = DeepNebula,
            textContentColor = StarryWhite
        )
    }
}

@Composable
fun AttachmentOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(color.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = title, color = StarryWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(text = desc, color = MutedGrey, fontSize = 11.sp)
        }
    }
}

@Composable
fun MessageBubble(
    msg: MessageEntity,
    isMe: Boolean,
    onAddReaction: (String) -> Unit,
    onDelete: () -> Unit,
    onReply: () -> Unit
) {
    var showOptions by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
    ) {
        // Reply Preview header inside Bubble if exists
        msg.replyToText?.let { replyText ->
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .background(SlateGrey.copy(alpha = 0.3f))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .widthIn(max = 260.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Reply, contentDescription = null, tint = CosmicAmethyst, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = replyText,
                    fontSize = 11.sp,
                    color = MutedGrey,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Bubble surface
        Surface(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clickable { showOptions = !showOptions },
            color = if (isMe) ElectricBlue else SlateGrey,
            shape = RoundedCornerShape(
                topStart = if (isMe || msg.replyToText != null) 16.dp else 4.dp,
                topEnd = if (!isMe || msg.replyToText != null) 16.dp else 4.dp,
                bottomStart = 16.dp,
                bottomEnd = 16.dp
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Sender name for groups
                if (!isMe) {
                    Text(
                        text = msg.senderName,
                        color = CosmicAmethyst,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                // Render based on Message Type
                when (msg.type) {
                    "IMAGE" -> {
                        AsyncImage(
                            model = msg.mediaUri,
                            contentDescription = "Shared Photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    "VOICE" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play voice note", tint = if (isMe) SpaceBlack else StarryWhite)
                            Spacer(modifier = Modifier.width(8.dp))
                            // Simple mock waveform
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                val heights = listOf(8, 20, 12, 28, 14, 22, 10, 18, 6)
                                heights.forEach { ht ->
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(ht.dp)
                                            .clip(RoundedCornerShape(1.dp))
                                            .background(if (isMe) SpaceBlack else StarryWhite)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    "VIDEO" -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.PlayCircle, contentDescription = "Play Video", tint = StarryWhite, modifier = Modifier.size(44.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    "DOCUMENT" -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SpaceBlack.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "PDF Document", tint = NovaRed)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = msg.content,
                                color = if (isMe) SpaceBlack else StarryWhite,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                // Default text display if type is text or caption
                if (msg.type == "TEXT" || msg.type == "IMAGE") {
                    Text(
                        text = msg.content,
                        color = if (isMe) SpaceBlack else StarryWhite,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Time and read receipts Row
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val formattedTime = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(msg.timestamp)
                    Text(
                        text = formattedTime,
                        color = if (isMe) SpaceBlack.copy(alpha = 0.6f) else MutedGrey,
                        fontSize = 10.sp
                    )
                    if (isMe) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Read Status",
                            tint = if (msg.isRead) GlowingEmerald else SpaceBlack.copy(alpha = 0.4f),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }

        // Reactions floating display list
        if (msg.reactions.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .padding(top = 2.dp, start = 8.dp, end = 8.dp)
                    .background(SlateGrey.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                msg.reactions.split(",").forEach { r ->
                    val emoji = r.split(":").getOrNull(1) ?: "👍"
                    Text(text = emoji, fontSize = 11.sp)
                }
            }
        }

        // Expandable Quick reaction pill overlay / edit / delete options
        AnimatedVisibility(visible = showOptions) {
            Card(
                modifier = Modifier.padding(top = 4.dp),
                colors = CardDefaults.cardColors(containerColor = DeepNebula),
                border = BorderStroke(1.dp, SlateGrey)
            ) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val emojis = listOf("👍", "❤️", "😂", "😮", "😢")
                    emojis.forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 18.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    onAddReaction(emoji)
                                    showOptions = false
                                }
                                .padding(4.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .height(24.dp)
                            .width(1.dp)
                            .background(SlateGrey)
                    )

                    IconButton(
                        onClick = {
                            onReply()
                            showOptions = false
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Reply, contentDescription = "Reply", tint = ElectricBlue, modifier = Modifier.size(16.dp))
                    }

                    IconButton(
                        onClick = {
                            onDelete()
                            showOptions = false
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = NovaRed, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun TypingIndicatorBubble(chatName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(SlateGrey),
            contentAlignment = Alignment.Center
        ) {
            Text(text = chatName.take(1).uppercase(), color = StarryWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateGrey.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Wave/typing simulation dots
                val infiniteTransition = rememberInfiniteTransition()
                val alphas = listOf(0.3f, 0.6f, 1f)

                // Simple static blinking simulation to keep code perfectly robust without heavy math:
                alphas.forEach { alpha ->
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(GlowingEmerald.copy(alpha = alpha))
                    )
                }
            }
        }
    }
}
