package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.navigation.Screen
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    currentUser: UserEntity?,
    chats: List<ChatEntity>,
    stories: List<StoryEntity>,
    requests: List<ConnectionRequestEntity>,
    blockedUsers: List<UserEntity>,
    typingIndicators: Map<String, String>,
    onSelectChat: (String) -> Unit,
    onCreateChat: (String, Boolean, String) -> Unit,
    onPostStory: (String, String, String?) -> Unit,
    onApproveRequest: (String) -> Unit,
    onRejectRequest: (String) -> Unit,
    onUnblockUser: (String) -> Unit,
    onBlockUser: (String) -> Unit,
    onRemoveContact: (String) -> Unit,
    onLogout: () -> Unit,
    onStartCallSimulation: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("Chats", "Stories", "Requests", "Security")

    // Modals
    var showNewChatDialog by remember { mutableStateOf(false) }
    var showNewStoryDialog by remember { mutableStateOf(false) }
    var showNewBlockDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceBlack),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SpaceBlack,
                    titleContentColor = StarryWhite
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ElectricBlue.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.RocketLaunch,
                                contentDescription = null,
                                tint = ElectricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Cosmic Chat",
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp,
                            fontSize = 20.sp
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwitchAccount,
                            contentDescription = "Switch Accounts",
                            tint = CosmicAmethyst
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            when (selectedTab) {
                0 -> {
                    FloatingActionButton(
                        onClick = { showNewChatDialog = true },
                        containerColor = ElectricBlue,
                        contentColor = SpaceBlack,
                        modifier = Modifier.testTag("new_chat_fab")
                    ) {
                        Icon(imageVector = Icons.Default.AddComment, contentDescription = "New Chat")
                    }
                }
                1 -> {
                    FloatingActionButton(
                        onClick = { showNewStoryDialog = true },
                        containerColor = CosmicAmethyst,
                        contentColor = StarryWhite,
                        modifier = Modifier.testTag("new_story_fab")
                    ) {
                        Icon(imageVector = Icons.Default.AddPhotoAlternate, contentDescription = "Add Story")
                    }
                }
                3 -> {
                    FloatingActionButton(
                        onClick = { showNewBlockDialog = true },
                        containerColor = NovaRed,
                        contentColor = StarryWhite,
                        modifier = Modifier.testTag("new_block_fab")
                    ) {
                        Icon(imageVector = Icons.Default.GppBad, contentDescription = "Block ID")
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = DeepNebula,
                tonalElevation = 8.dp
            ) {
                tabTitles.forEachIndexed { index, title ->
                    val icon = when (index) {
                        0 -> if (selectedTab == 0) Icons.Filled.Forum else Icons.Outlined.Forum
                        1 -> if (selectedTab == 1) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
                        2 -> if (selectedTab == 2) Icons.Filled.PersonAddAlt1 else Icons.Outlined.PersonAddAlt1
                        else -> if (selectedTab == 3) Icons.Filled.Security else Icons.Outlined.Security
                    }
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(title) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (index == 2 && requests.isNotEmpty()) {
                                        Badge(containerColor = NovaRed) {
                                            Text(requests.size.toString(), color = Color.White)
                                        }
                                    }
                                }
                            ) {
                                Icon(imageVector = icon, contentDescription = title)
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SpaceBlack,
                            selectedTextColor = ElectricBlue,
                            indicatorColor = ElectricBlue,
                            unselectedIconColor = MutedGrey,
                            unselectedTextColor = MutedGrey
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(SpaceBlack)
        ) {
            // CURRENT USER HEADER CARD
            currentUser?.let { me ->
                CurrentUserHeader(me = me)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // TAB CONTENT
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    0 -> ChatsTab(
                        chats = chats,
                        typingIndicators = typingIndicators,
                        onSelectChat = onSelectChat,
                        onStartCall = onStartCallSimulation
                    )
                    1 -> StoriesTab(
                        stories = stories,
                        onDeleteStory = {} // Implemented simple local listing
                    )
                    2 -> RequestsTab(
                        requests = requests,
                        onApprove = onApproveRequest,
                        onReject = onRejectRequest
                    )
                    3 -> SecurityTab(
                        blockedUsers = blockedUsers,
                        onUnblock = onUnblockUser,
                        onRemoveContact = onRemoveContact
                    )
                }
            }
        }
    }

    // MODAL DIALOGS
    if (showNewChatDialog) {
        NewChatDialog(
            onDismiss = { showNewChatDialog = false },
            onCreateChat = { name, isGroup, avatar ->
                onCreateChat(name, isGroup, avatar)
                showNewChatDialog = false
            }
        )
    }

    if (showNewStoryDialog) {
        NewStoryDialog(
            onDismiss = { showNewStoryDialog = false },
            onPostStory = { type, text, uri ->
                onPostStory(type, text, uri)
                showNewStoryDialog = false
            }
        )
    }

    if (showNewBlockDialog) {
        NewBlockDialog(
            onDismiss = { showNewBlockDialog = false },
            onBlockUser = { id ->
                onBlockUser(id)
                showNewBlockDialog = false
            }
        )
    }
}

@Composable
fun CurrentUserHeader(me: UserEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = DeepNebula),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SlateGrey)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            val color = try {
                Color(android.graphics.Color.parseColor(me.avatarUrl))
            } catch (e: Exception) {
                ElectricBlue
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = me.displayName.take(1).uppercase(),
                    color = SpaceBlack,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = me.displayName,
                    color = StarryWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(GlowingEmerald)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = me.status,
                        color = MutedGrey,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun BentoDashboard(chatCount: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card 1: System Uplink (Launch Progress clone)
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEADDFF)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Launch Progress",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF21005D)
                        )
                        Text(
                            text = "64%",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                    }
                    Surface(
                        color = Color(0xFF6750A4),
                        shape = CircleShape,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = "On Track",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                // Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD0BCFF))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.64f)
                            .fillMaxHeight()
                            .background(Color(0xFF6750A4))
                    )
                }
            }
        }

        // Two-column section for stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 2: Open Tasks (Active Chats count)
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8DEF8)),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📋", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Open Tasks",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1D192B)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "${chatCount + 4}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D192B)
                    )
                }
            }

            // Card 3: Collaborators (Stories count/active nodes)
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD8E4)),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👥", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Collaborators",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF31111D)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "8",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF31111D)
                    )
                }
            }
        }

        // Card 4: Next Milestone
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF3EDF7)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✨", fontSize = 24.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Next Milestone",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1B1F)
                    )
                    Text(
                        text = "UI Components Audit • Due Tomorrow",
                        fontSize = 11.sp,
                        color = Color(0xFF49454F)
                    )
                }
                Text("➔", color = Color(0xFF6750A4), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Card 5: Project Health Chart
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFD3E3FD)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "PROJECT HEALTH",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF001D35),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    val heights = listOf(0.4f, 0.6f, 0.5f, 0.8f, 0.7f, 0.9f, 0.75f, 0.6f, 0.85f, 0.5f, 0.95f)
                    heights.forEach { fraction ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(fraction)
                                .background(Color(0xFF004A77), RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatsTab(
    chats: List<ChatEntity>,
    typingIndicators: Map<String, String>,
    onSelectChat: (String) -> Unit,
    onStartCall: (String, Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Embed Bento Grid dashboard at the top
        item {
            BentoDashboard(chatCount = chats.size)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "ACTIVE CHANNELS",
                fontSize = 11.sp,
                color = MutedGrey,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
        }

        if (chats.isEmpty()) {
            item {
                EmptyTabState(
                    icon = Icons.Default.Forum,
                    title = "No Transmissions Yet",
                    tip = "Tap the message icon in the bottom right corner to initiate a private frequency or create a Kepler group channel."
                )
            }
        } else {
            items(chats) { chat ->
                val isTyping = typingIndicators.containsKey(chat.id)
                val typingUser = typingIndicators[chat.id]

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectChat(chat.id) }
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Chat Avatar
                    val color = try {
                        Color(android.graphics.Color.parseColor(chat.avatarUrl))
                    } catch (e: Exception) {
                        ElectricBlue
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(
                                if (chat.isGroup) Color.Transparent else color
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (chat.isGroup) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(CosmicAmethyst, ElectricBlue)
                                        ),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = null,
                                    tint = SpaceBlack, // Now light cream text on group badge
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        } else {
                            Text(
                                text = chat.name.take(1).uppercase(),
                                color = SpaceBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chat.name,
                            color = StarryWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isTyping) "$typingUser is transmitting..." else chat.lastMessage,
                            color = if (isTyping) GlowingEmerald else MutedGrey,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (isTyping) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }

                    // Direct Quick-Call buttons for private chats
                    if (!chat.isGroup && chat.id != "user_nebula") {
                        IconButton(onClick = { onStartCall(chat.id, false) }) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Voice Call",
                                tint = ElectricBlue
                            )
                        }
                    }
                }
                Divider(color = SlateGrey.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 24.dp))
            }
        }
    }
}

@Composable
fun StoriesTab(
    stories: List<StoryEntity>,
    onDeleteStory: (String) -> Unit
) {
    var activeStoryToView by remember { mutableStateOf<StoryEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // STORY REEL HEADER
        Text(
            text = "Active Galaxy Stories",
            color = CosmicAmethyst,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        if (stories.isEmpty()) {
            EmptyTabState(
                icon = Icons.Default.AutoAwesome,
                title = "No Active Stories",
                tip = "Tap the camera FAB to post a 24-hour ephemeral text or image story onto the orbital network feed."
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(stories) { story ->
                    Card(
                        modifier = Modifier
                            .width(110.dp)
                            .height(160.dp)
                            .clickable { activeStoryToView = story },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, CosmicAmethyst)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // If it has mediaUri, show background image, otherwise solid color
                            if (!story.mediaUri.isNullOrEmpty()) {
                                AsyncImage(
                                    model = story.mediaUri,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(CosmicAmethyst.copy(alpha = 0.3f), SlateGrey)
                                            )
                                        )
                                )
                            }

                            // Dark overlay
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.3f))
                            )

                            // User Info and Text preview
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Mini avatar
                                val color = try {
                                    Color(android.graphics.Color.parseColor(story.userAvatarUrl))
                                } catch (e: Exception) {
                                    ElectricBlue
                                }
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(color),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = story.userName.take(1).uppercase(),
                                        color = SpaceBlack,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }

                                Text(
                                    text = if (story.type == "TEXT") story.content else "📷 Memory",
                                    color = StarryWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Text list
            Text(
                text = "Chronicles Feed",
                color = StarryWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(stories) { story ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepNebula),
                        border = BorderStroke(1.dp, SlateGrey)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val color = try {
                                Color(android.graphics.Color.parseColor(story.userAvatarUrl))
                            } catch (e: Exception) {
                                CosmicAmethyst
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(color),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = story.userName.take(1).uppercase(),
                                    color = SpaceBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = story.userName,
                                    color = StarryWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = story.content,
                                    color = MutedGrey,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // STORY VIEWER MODAL
    activeStoryToView?.let { story ->
        AlertDialog(
            onDismissRequest = { activeStoryToView = null },
            confirmButton = {
                TextButton(onClick = { activeStoryToView = null }) {
                    Text("CLOSE", color = CosmicAmethyst)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val color = try {
                        Color(android.graphics.Color.parseColor(story.userAvatarUrl))
                    } catch (e: Exception) {
                        ElectricBlue
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = story.userName.take(1).uppercase(),
                            color = SpaceBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = story.userName, color = StarryWhite, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (!story.mediaUri.isNullOrEmpty()) {
                        AsyncImage(
                            model = story.mediaUri,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    Text(
                        text = story.content,
                        color = StarryWhite,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                }
            },
            containerColor = DeepNebula,
            textContentColor = StarryWhite
        )
    }
}

@Composable
fun RequestsTab(
    requests: List<ConnectionRequestEntity>,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit
) {
    if (requests.isEmpty()) {
        EmptyTabState(
            icon = Icons.Default.PersonAddAlt1,
            title = "Zero Pending Signals",
            tip = "Uplink requests from non-contact accounts will appear here. Approved nodes are added to your chat logs immediately."
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(requests) { req ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepNebula),
                    border = BorderStroke(1.dp, SlateGrey),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val color = try {
                                Color(android.graphics.Color.parseColor(req.senderAvatarUrl))
                            } catch (e: Exception) {
                                ElectricBlue
                            }
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(color),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = req.senderName.take(1).uppercase(),
                                    color = SpaceBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = req.senderName,
                                    color = StarryWhite,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Non-Connected Signal",
                                    color = SolarGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "\"${req.content}\"",
                            color = StarryWhite,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onReject(req.id) },
                                border = BorderStroke(1.dp, NovaRed),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaRed),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("REJECT", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { onApprove(req.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = GlowingEmerald),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("APPROVE", color = SpaceBlack, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SecurityTab(
    blockedUsers: List<UserEntity>,
    onUnblock: (String) -> Unit,
    onRemoveContact: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Active Quarantine Vault",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = NovaRed
        )
        Text(
            text = "Blocked nodes cannot exchange signals or initiate calls with you.",
            fontSize = 12.sp,
            color = MutedGrey,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        if (blockedUsers.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = SlateGrey.copy(alpha = 0.2f)),
                border = BorderStroke(1.dp, SlateGrey)
            ) {
                Text(
                    text = "No Blocked Nodes",
                    color = MutedGrey,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp),
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.5f)
            ) {
                items(blockedUsers) { user ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.Gray),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.displayName.take(1).uppercase(),
                                    color = SpaceBlack,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = user.displayName, color = StarryWhite, fontSize = 14.sp)
                        }

                        Button(
                            onClick = { onUnblock(user.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = SlateGrey),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("UNBLOCK", fontSize = 11.sp, color = StarryWhite)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Contact Nodes Management",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = ElectricBlue
        )

        Text(
            text = "Quickly unlink a connected chat node, closing the session history.",
            fontSize = 12.sp,
            color = MutedGrey,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        // Simulated quick list of some user removals (can pull other entities)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.5f),
            colors = CardDefaults.cardColors(containerColor = SlateGrey.copy(alpha = 0.2f)),
            border = BorderStroke(1.dp, SlateGrey)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().padding(16.dp)
            ) {
                Text(
                    text = "Use primary Chat screen logs to tap into detail channels, block, or delete connected nodes dynamically.",
                    color = MutedGrey,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun EmptyTabState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    tip: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SlateGrey,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                color = StarryWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tip,
                color = MutedGrey,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}

// MODAL POPUPS

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewChatDialog(onDismiss: () -> Unit, onCreateChat: (String, Boolean, String) -> Unit) {
    var chatName by remember { mutableStateOf("") }
    var isGroup by remember { mutableStateOf(false) }
    val colors = listOf("#4DB6AC", "#BA68C8", "#FFB74D", "#F06292")

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (chatName.isNotBlank()) {
                        onCreateChat(chatName, isGroup, colors.random())
                    }
                },
                enabled = chatName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) {
                Text("LAUNCH", color = SpaceBlack, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = MutedGrey)
            }
        },
        title = { Text("Launch Transmission Channel", color = StarryWhite, fontSize = 18.sp) },
        text = {
            Column {
                OutlinedTextField(
                    value = chatName,
                    onValueChange = { chatName = it },
                    label = { Text("Channel/Contact Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = MutedGrey,
                        focusedLabelColor = ElectricBlue,
                        unfocusedLabelColor = MutedGrey,
                        focusedTextColor = StarryWhite,
                        unfocusedTextColor = StarryWhite
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("new_chat_name")
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isGroup,
                        onCheckedChange = { isGroup = it },
                        colors = CheckboxDefaults.colors(checkedColor = ElectricBlue)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("This is a multi-agent Kepler group chat", color = StarryWhite, fontSize = 14.sp)
                }
            }
        },
        containerColor = DeepNebula,
        titleContentColor = StarryWhite
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewStoryDialog(onDismiss: () -> Unit, onPostStory: (String, String, String?) -> Unit) {
    var content by remember { mutableStateOf("") }
    val imageOptions = listOf(
        "https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?q=80&w=600", // Space satellite
        "https://images.unsplash.com/photo-1464802686167-b939a6910659?q=80&w=600", // Purple nebula
        "https://images.unsplash.com/photo-1518364538800-6bcb3f25da49?q=80&w=600"  // Astronaut rocket
    )
    var selectedImageUri by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (content.isNotBlank()) {
                        val type = if (selectedImageUri != null) "IMAGE" else "TEXT"
                        onPostStory(type, content, selectedImageUri)
                    }
                },
                enabled = content.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CosmicAmethyst)
            ) {
                Text("POST STORY", color = StarryWhite, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = MutedGrey)
            }
        },
        title = { Text("Log Ephemeral Story", color = StarryWhite, fontSize = 18.sp) },
        text = {
            Column {
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("What's happening in your orbit?") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CosmicAmethyst,
                        unfocusedBorderColor = MutedGrey,
                        focusedLabelColor = CosmicAmethyst,
                        unfocusedLabelColor = MutedGrey,
                        focusedTextColor = StarryWhite,
                        unfocusedTextColor = StarryWhite
                    ),
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("new_story_content")
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Attach Cosmos Background Picture (Optional)", color = MutedGrey, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(SlateGrey, RoundedCornerShape(8.dp))
                            .border(
                                width = if (selectedImageUri == null) 2.dp else 0.dp,
                                color = if (selectedImageUri == null) CosmicAmethyst else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedImageUri = null },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Plain", color = StarryWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    imageOptions.forEachIndexed { idx, url ->
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    width = if (selectedImageUri == url) 2.dp else 0.dp,
                                    color = if (selectedImageUri == url) CosmicAmethyst else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedImageUri = url }
                        ) {
                            AsyncImage(
                                model = url,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        },
        containerColor = DeepNebula,
        titleContentColor = StarryWhite
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewBlockDialog(onDismiss: () -> Unit, onBlockUser: (String) -> Unit) {
    var userIdToBlock by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (userIdToBlock.isNotBlank()) {
                        onBlockUser(userIdToBlock)
                    }
                },
                enabled = userIdToBlock.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = NovaRed)
            ) {
                Text("QUARANTINE NODE", color = StarryWhite, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = MutedGrey)
            }
        },
        title = { Text("Quarantine System Node", color = StarryWhite, fontSize = 18.sp) },
        text = {
            Column {
                Text(
                    text = "Enter the target ID of the user node you wish to quarantine. This blocks all direct signaling lines completely.",
                    color = MutedGrey,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = userIdToBlock,
                    onValueChange = { userIdToBlock = it },
                    label = { Text("Node ID (e.g. user_luna, user_zorblax)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NovaRed,
                        unfocusedBorderColor = MutedGrey,
                        focusedLabelColor = NovaRed,
                        unfocusedLabelColor = MutedGrey,
                        focusedTextColor = StarryWhite,
                        unfocusedTextColor = StarryWhite
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("block_id_input")
                )
            }
        },
        containerColor = DeepNebula,
        titleContentColor = StarryWhite
    )
}
