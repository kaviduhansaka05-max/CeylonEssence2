package com.example.ceylonessence.screens

import android.Manifest
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavHostController
import com.example.ceylonessence.AppScreen
import com.example.ceylonessence.viewmodels.AuthState
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executor

@Composable
fun MyaccountView(
    navController: NavHostController,
    onLogout: () -> Unit,
    state: AuthState,
    mainActivity: FragmentActivity
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val userName = state.user?.name?.ifBlank { "Guest User" } ?: "Guest User"
    val userEmail = state.user?.email?.ifBlank { "guest@example.com" } ?: "guest@example.com"

    var profileBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    val galleryPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let {
            profileBitmap = it
            saveProfileImageToCache(context, it, userEmail)
        }
    }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            val bmp = MediaStore.Images.Media.getBitmap(context.contentResolver, it)
            profileBitmap = bmp
            saveProfileImageToCache(context, bmp, userEmail)
        }
    }

    LaunchedEffect(userEmail) {
        val cached = loadProfileImageFromCache(context, userEmail)
        if (cached != null) profileBitmap = cached
    }

    LaunchedEffect(Unit) {
        cameraPermission.launch(Manifest.permission.CAMERA)
        galleryPermission.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    if (isLandscape) {
        Row(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            // 🔴 Fixed Left Header
            Box(
                modifier = Modifier
                    .weight(0.45f)
                    .fillMaxHeight()
                    .padding(12.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFE53955)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f))
                            .clickable { showDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileBitmap != null) {
                            Image(
                                bitmap = profileBitmap!!.asImageBitmap(),
                                contentDescription = "Profile Photo",
                                modifier = Modifier.size(130.dp)
                            )
                        } else {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = Color.White,
                                modifier = Modifier.size(72.dp)
                            )
                        }
                    }

                    if (showDialog) {
                        showImagePickerDialog(
                            onCameraClick = {
                                takePicture.launch(null)
                                showDialog = false
                            },
                            onGalleryClick = {
                                pickImage.launch("image/*")
                                showDialog = false
                            }
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(userName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(userEmail, fontSize = 14.sp, color = Color.White.copy(alpha = 0.85f))
                }
            }

            // ⚙️ Scrollable Right Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(Modifier.height(12.dp))
                AccountOption(Icons.Default.Person, "Profile Details", "View and edit your personal info") {
                    navController.navigate(AppScreen.profile_details.name)
                }
                AccountOption(Icons.Default.Payment, "Payment Methods", "Securely manage your payment options") {
                    showFingerprintPrompt(mainActivity, context, navController)
                }
                AccountOption(Icons.Default.ShoppingBag, "Order Details", "Track and manage your orders") {
                    navController.navigate(AppScreen.order_details.name)
                }
                AccountOption(Icons.Default.Favorite, "Favourites", "View your favourite products") {
                    navController.navigate(AppScreen.wishlist.name)
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE53955),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Logout", fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        // 📱 Portrait
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // 🔺 Header with Rounded Borders
            Box(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .fillMaxWidth()
                    .height(360.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFE53955)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f))
                            .clickable { showDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileBitmap != null) {
                            Image(
                                bitmap = profileBitmap!!.asImageBitmap(),
                                contentDescription = "Profile Photo",
                                modifier = Modifier.size(130.dp)
                            )
                        } else {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = Color.White,
                                modifier = Modifier.size(72.dp)
                            )
                        }
                    }

                    if (showDialog) {
                        showImagePickerDialog(
                            onCameraClick = {
                                takePicture.launch(null)
                                showDialog = false
                            },
                            onGalleryClick = {
                                pickImage.launch("image/*")
                                showDialog = false
                            }
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(userName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(userEmail, fontSize = 14.sp, color = Color.White.copy(alpha = 0.85f))
                }
            }

            Spacer(Modifier.height(24.dp))

            // ⚙️ Options
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AccountOption(Icons.Default.Person, "Profile Details", "View and edit your personal info") {
                    navController.navigate(AppScreen.profile_details.name)
                }
                AccountOption(Icons.Default.Payment, "Payment Methods", "Securely manage your payment options") {
                    showFingerprintPrompt(mainActivity, context, navController)
                }
                AccountOption(Icons.Default.ShoppingBag, "Order Details", "Track and manage your orders") {
                    navController.navigate(AppScreen.order_details.name)
                }
                AccountOption(Icons.Default.Favorite, "Favourites", "View your favourite products") {
                    navController.navigate(AppScreen.wishlist.name)
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE53955),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Logout", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/* ---------------------- Fingerprint Authentication ---------------------- */
fun showFingerprintPrompt(activity: FragmentActivity, context: Context, navController: NavHostController) {
    val biometricManager = BiometricManager.from(context)
    val canAuthenticate = biometricManager.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
    )

    if (canAuthenticate != BiometricManager.BIOMETRIC_SUCCESS) {
        Toast.makeText(context, "Fingerprint not available or not set up", Toast.LENGTH_SHORT).show()
        return
    }

    val executor: Executor = ContextCompat.getMainExecutor(context)
    val biometricPrompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                Toast.makeText(context, "Fingerprint verified!", Toast.LENGTH_SHORT).show()
                navController.navigate(AppScreen.PaymentMethods.name)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                Toast.makeText(context, "Error: $errString", Toast.LENGTH_SHORT).show()
            }

            override fun onAuthenticationFailed() {
                Toast.makeText(context, "Fingerprint not recognized", Toast.LENGTH_SHORT).show()
            }
        })

    val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Fingerprint Verification")
        .setSubtitle("Authenticate to access payment methods")
        .setNegativeButtonText("Cancel")
        .build()

    biometricPrompt.authenticate(promptInfo)
}

/* ---------------------- Helper Functions ---------------------- */
private fun saveProfileImageToCache(context: Context, bitmap: Bitmap, email: String) {
    try {
        val file = File(context.cacheDir, "profile_${email.hashCode()}.jpg")
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out) }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun loadProfileImageFromCache(context: Context, email: String): Bitmap? {
    val file = File(context.cacheDir, "profile_${email.hashCode()}.jpg")
    return if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
}

@Composable
private fun showImagePickerDialog(onCameraClick: () -> Unit, onGalleryClick: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Choose Photo") },
        text = { Text("Select a source to update your profile picture.") },
        confirmButton = { TextButton(onClick = onCameraClick) { Text("Camera") } },
        dismissButton = { TextButton(onClick = onGalleryClick) { Text("Gallery") } }
    )
}

@Composable
private fun AccountOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = CircleShape,
                    color = Color(0xFFE53955).copy(alpha = 0.1f)
                ) {
                    Icon(icon, null, tint = Color(0xFFE53955), modifier = Modifier.padding(10.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(Icons.Default.ArrowForwardIos, null, tint = Color.Gray, modifier = Modifier.size(18.dp))
        }
    }
}
