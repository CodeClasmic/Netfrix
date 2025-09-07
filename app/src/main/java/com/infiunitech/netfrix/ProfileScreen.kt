package com.infiunitech.netfrix

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.checkerframework.common.subtyping.qual.Bottom
import java.text.SimpleDateFormat
import java.util.*


// ProfileScreen displaying user information and profiles
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Get current user
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser
    val firestore = FirebaseFirestore.getInstance()

    // State for user data
    var userData by remember { mutableStateOf<NetflixUser?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedProfile by remember { mutableStateOf<ProfileData?>(null) }

    // Fetch user data from Firestore
    LaunchedEffect(currentUser) {
        isLoading = true
        if (currentUser != null) {
            try {
                val userDoc = firestore.collection("users")
                    .document(currentUser.uid)
                    .get()
                    .await()

                if (userDoc.exists()) {
                    // Convert Firestore document to user data
                    val user = userDoc.toObject(NetflixUser::class.java) ?: NetflixUser()
                    userData = user
                } else {
                    // Create default user if not exists
                    val defaultUser = NetflixUser(
                        uid = currentUser.uid,
                        name = currentUser.displayName ?: "Netflix User",
                        email = currentUser.email ?: "",
                        memberSince = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date()),
                        profileImageUrl = "https://img.freepik.com/premium-photo/mature-man-suit-glasses_1009902-48335.jpg?ga=GA1.1.29499848.1747380620&semt=ais_hybrid&w=740",
                        plan = "Premium",
                        profiles = listOf(
                            ProfileData(
                                name = "Main Profile",
                                avatarUrl = "https://img.freepik.com/free-vector/hand-drawn-cross-eyed-cartoon-illustration_23-2151067947.jpg?ga=GA1.1.29499848.1747380620&semt=ais_hybrid&w=740"
                            )
                        )
                    )

                    // Save default user to Firestore
                    firestore.collection("users")
                        .document(currentUser.uid)
                        .set(defaultUser)

                    userData = defaultUser
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error loading profile: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
        isLoading = false
    }

    Scaffold(
        containerColor = NetflixBlack,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Profile",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NetflixBlack
                ),
                actions = {
                    IconButton(onClick = { /* Settings */ }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                }
            )

        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NetflixBlack)
               // .padding(bottom = 16.dp)
                .padding(paddingValues)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = NetflixRed
                )
            } else if (userData != null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 72.dp)
                ) {
                    // Profile section
                    item {
                        ProfilesSection(
                            userData = userData!!,
                            onProfileClick = { profile ->
                                selectedProfile = profile
                                showEditDialog = true
                            },
                            onAddProfile = {
                                selectedProfile = null
                                showEditDialog = true
                            }
                        )
                        Divider(
                            color = Color.DarkGray,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }

                    // Account section
                    item {
                        AccountSection(userData!!)
                        Divider(
                            color = Color.DarkGray,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }

                    // Action buttons
                    item {
                        ActionButtons(onLogout = {
                            coroutineScope.launch {
                                auth.signOut()
                                navController.navigate(AppScreens.Login.route) {
                                    popUpTo(AppScreens.Home.route) { inclusive = true }
                                }
                            }
                        })
                    }
                }
            }
        }
    }

    // Edit profile dialog
    if (showEditDialog) {
        EditProfileDialog(
            profile = selectedProfile,
            onDismiss = { showEditDialog = false },
            onSave = { updatedProfile ->
                coroutineScope.launch {
                    try {
                        val updatedProfiles = if (selectedProfile == null) {
                            // Add new profile
                            userData?.profiles?.toMutableList()?.apply {
                                add(updatedProfile)
                            } ?: listOf(updatedProfile)
                        } else {
                            // Update existing profile
                            userData?.profiles?.map {
                                if (it.id == updatedProfile.id) updatedProfile else it
                            } ?: listOf(updatedProfile)
                        }

                        // Update Firestore
                        if (currentUser != null) {
                            firestore.collection("users")
                                .document(currentUser.uid)
                                .update("profiles", updatedProfiles)
                                .await()

                            // Update local state
                            userData = userData?.copy(profiles = updatedProfiles)
                        }

                        Toast.makeText(context, "Profile saved successfully", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error saving profile: ${e.message}", Toast.LENGTH_SHORT).show()
                    }

                    showEditDialog = false
                }
            }
        )
    }
}

@Composable
fun ProfilesSection(
    userData: NetflixUser,
    onProfileClick: (ProfileData) -> Unit,
    onAddProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Text(
            text = "Who's watching?",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Existing profiles
            items(userData.profiles) { profile ->
                ProfileItem(profile = profile, onClick = { onProfileClick(profile) })
            }

            // Add profile button (only if less than 5 profiles)
            if (userData.profiles.size < 5) {
                item {
                    AddProfileButton(onClick = onAddProfile)
                }
            }
        }
    }
}

@Composable
fun ProfileItem(profile: ProfileData, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(80.dp)
            .clickable(onClick = onClick)
    ) {
        // Profile avatar
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.DarkGray)
        ) {
            Image(
                painter = rememberAsyncImagePainter(profile.avatarUrl),
                contentDescription = profile.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Kids badge if applicable
            if (profile.isKidsProfile) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(NetflixRed.copy(alpha = 0.7f))
                        .padding(vertical = 2.dp)
                ) {
                    Text(
                        text = "KIDS",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = profile.name,
            color = Color.White,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
fun AddProfileButton(onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(80.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.DarkGray),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Profile",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Add Profile",
            color = Color.White,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AccountSection(userData: NetflixUser) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = "Account & Settings",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // User info
        ProfileInfoItem(
            title = "Name",
            value = userData.name,
            icon = Icons.Default.Person
        )

        ProfileInfoItem(
            title = "Email",
            value = userData.email,
            icon = Icons.Default.Email
        )

        ProfileInfoItem(
            title = "Plan",
            value = userData.plan,
            icon = Icons.Default.Star
        )

        ProfileInfoItem(
            title = "Member Since",
            value = userData.memberSince,
            icon = Icons.Default.DateRange
        )
    }
}

@Composable
fun ProfileInfoItem(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = Color.Gray,
            modifier = Modifier.size(24.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = title,
                color = Color.Gray,
                fontSize = 14.sp
            )

            Text(
                text = value,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Icon(
            imageVector = Icons.Outlined.KeyboardArrowRight,
            contentDescription = "Navigate",
            tint = Color.Gray
        )
    }
}

@Composable
fun ActionButtons(onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Button(
            onClick = { /* Manage Payments */ },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.White
            ),
            border = ButtonDefaults.outlinedButtonBorder
        ) {
            Text("Account & Billing")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { /* Help Center */ },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.White
            ),
            border = ButtonDefaults.outlinedButtonBorder
        ) {
            Text("Help Center")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = NetflixRed,
                contentColor = Color.White
            )
        ) {
            Text("Sign Out")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileDialog(
    profile: ProfileData?,
    onDismiss: () -> Unit,
    onSave: (ProfileData) -> Unit
) {
    val context = LocalContext.current
    val storage = FirebaseStorage.getInstance()

    var profileName by remember { mutableStateOf(profile?.name ?: "") }
    var imageUrl by remember { mutableStateOf(profile?.avatarUrl ?: "") }
    var isKidsProfile by remember { mutableStateOf(profile?.isKidsProfile ?: false) }
    var isUploading by remember { mutableStateOf(false) }

    // Avatar options - predefined Netflix avatars
    val avatarOptions = listOf(
        "https://img.freepik.com/premium-photo/mature-man-suit-glasses_1009902-48335.jpg?ga=GA1.1.29499848.1747380620&semt=ais_hybrid&w=740",
        "https://img.freepik.com/premium-vector/flat-illustration-silly-character-with-wide-smile_9206-29354.jpg?ga=GA1.1.29499848.1747380620&semt=ais_hybrid&w=740",
        "https://img.freepik.com/free-psd/3d-rendering-hair-style-avatar-design_23-2151869165.jpg?ga=GA1.1.29499848.1747380620&semt=ais_hybrid&w=740",
        "https://img.freepik.com/premium-photo/cartoon-man-with-glasses-smile-that-says-happy-smiling_783884-46827.jpg?ga=GA1.1.29499848.1747380620&semt=ais_hybrid&w=740",
        "https://img.freepik.com/free-photo/3d-illustration-businessman-with-funny-expression-his-face_1057-45505.jpg?ga=GA1.1.29499848.1747380620&semt=ais_hybrid&w=740"
    )

    // Image picker launcher
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            isUploading = true

            // Upload image to Firebase Storage
            val storageRef = storage.reference.child("profile_images/${UUID.randomUUID()}")
            val uploadTask = storageRef.putFile(uri)

            uploadTask.continueWithTask { task ->
                if (!task.isSuccessful) {
                    task.exception?.let { throw it }
                }
                storageRef.downloadUrl
            }.addOnCompleteListener { task ->
                isUploading = false

                if (task.isSuccessful) {
                    imageUrl = task.result.toString()
                } else {
                    Toast.makeText(context, "Failed to upload image", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (profile == null) "Add Profile" else "Edit Profile",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile image with edit button
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color.DarkGray)
                        .clickable { launcher.launch("image/*") }
                ) {
                    if (imageUrl.isNotEmpty()) {
                        Image(
                            painter = rememberAsyncImagePainter(imageUrl),
                            contentDescription = "Profile Picture",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Default Profile",
                            tint = Color.White,
                            modifier = Modifier
                                .size(50.dp)
                                .align(Alignment.Center)
                        )
                    }

                    // Edit icon
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(NetflixRed)
                            .border(1.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (isUploading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(8.dp)
                            .size(24.dp),
                        color = NetflixRed
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Name input
                OutlinedTextField(
                    value = profileName,
                    onValueChange = { profileName = it },
                    label = { Text("Profile Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NetflixRed,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.Gray,
                        cursorColor = NetflixRed,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Pre-defined avatars
                Text(
                    text = "Choose an avatar:",
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(avatarOptions) { avatarUrl ->
                        Image(
                            painter = rememberAsyncImagePainter(avatarUrl),
                            contentDescription = "Avatar option",
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .clickable { imageUrl = avatarUrl }
                                .border(
                                    width = if (imageUrl == avatarUrl) 2.dp else 0.dp,
                                    color = if (imageUrl == avatarUrl) NetflixRed else Color.Transparent,
                                    shape = CircleShape
                                ),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Kids profile toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Kids Profile",
                        color = Color.White
                    )

                    Switch(
                        checked = isKidsProfile,
                        onCheckedChange = { isKidsProfile = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = NetflixRed,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color.DarkGray
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (profileName.isBlank()) {
                        Toast.makeText(context, "Profile name cannot be empty", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    if (imageUrl.isBlank()) {
                        Toast.makeText(context, "Please select an avatar", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    onSave(
                        ProfileData(
                            id = profile?.id ?: UUID.randomUUID().toString(),
                            name = profileName,
                            avatarUrl = imageUrl,
                            isKidsProfile = isKidsProfile
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NetflixRed
                )
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White)
            }
        },
        containerColor = Color(0xFF262626)
    )
}