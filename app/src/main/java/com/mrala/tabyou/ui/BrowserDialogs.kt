package com.mrala.tabyou.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.mrala.tabyou.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.mrala.tabyou.BrowserProfile
import com.mrala.tabyou.TabEntry
import com.mrala.tabyou.TabYouState
import com.mrala.tabyou.TabletGuard

@Composable
internal fun ProfilesManagerDialog(
    state: TabYouState,
    onDismiss: () -> Unit
) {
    val c = LocalTabYouColors.current
    val pm = state.profileManager ?: return
    val ctx = LocalContext.current
    var newProfileName by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(0xFF34D399L) }
    var confirmDeleteProfile by remember { mutableStateOf<BrowserProfile?>(null) }
    val paletteColors = listOf(0xFF4C8DFFL, 0xFF34D399L, 0xFFA78BFAL, 0xFFF59E0BL, 0xFFEC4899L)

    fun switchWithOptionalBiometric(profile: BrowserProfile) {
        if (profile.id == pm.activeProfileId) {
            onDismiss()
            return
        }
        val act = ctx as? FragmentActivity
        if (!profile.requireBiometric || act == null) {
            onDismiss()
            state.switchProfile(profile.id)
            return
        }
        val executor = ContextCompat.getMainExecutor(ctx)
        val prompt = androidx.biometric.BiometricPrompt(
            act,
            executor,
            object : androidx.biometric.BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: androidx.biometric.BiometricPrompt.AuthenticationResult) {
                    onDismiss()
                    state.switchProfile(profile.id)
                }
            }
        )
        val info = androidx.biometric.BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Profile: ${profile.name}")
            .setSubtitle("Verify your identity to switch to this profile")
            .setAllowedAuthenticators(
                androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()
        prompt.authenticate(info)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.bgSidebar,
        title = { Text(stringResource(R.string.profiles_title), color = c.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Each profile has isolated cookies, bookmarks, history, settings, and Keystore passwords.",
                    color = c.textSecondary,
                    fontSize = 12.sp
                )
                pm.profiles.forEach { prof ->
                    val isActive = prof.id == pm.activeProfileId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isActive) c.accent.copy(alpha = 0.16f) else c.bgSurface)
                            .border(1.dp, if (isActive) c.accent else c.divider, RoundedCornerShape(10.dp))
                            .clickable { switchWithOptionalBiometric(prof) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(prof.colorHex))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prof.name, color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = if (isActive) "Active" else if (prof.requireBiometric) "Locked · Tap to unlock" else "Tap to switch",
                                color = if (isActive) c.accent else c.textMuted,
                                fontSize = 11.sp
                            )
                        }
                        IconButton(
                            onClick = { pm.setProfileBiometric(prof.id, !prof.requireBiometric) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = stringResource(R.string.profiles_toggle_bio_desc),
                                tint = if (prof.requireBiometric) c.accent else c.textMuted,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        if (prof.id != "default") {
                            IconButton(
                                onClick = { confirmDeleteProfile = prof },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = stringResource(R.string.profiles_delete_desc),
                                    tint = Color(0xFFF87171),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = c.divider)
                OutlinedTextField(
                    value = newProfileName,
                    onValueChange = { newProfileName = it },
                    label = { Text(stringResource(R.string.profiles_new_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    paletteColors.forEach { col ->
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(col))
                                .border(2.dp, if (selectedColor == col) Color.White else Color.Transparent, CircleShape)
                                .clickable { selectedColor = col }
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        if (newProfileName.isNotBlank()) {
                            val created = pm.createProfile(newProfileName, selectedColor)
                            newProfileName = ""
                            onDismiss()
                            state.switchProfile(created.id)
                        }
                    }) {
                        Text(stringResource(R.string.profiles_create_switch), color = c.accent, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close), color = c.textSecondary)
            }
        }
    )

    confirmDeleteProfile?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmDeleteProfile = null },
            containerColor = c.bgSidebar,
            title = { Text(stringResource(R.string.profiles_delete_confirm_title, target.name), color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Text(
                    "This permanently deletes this profile's tabs, bookmarks, history, settings, and Keystore vault logins.",
                    color = c.textSecondary,
                    fontSize = 12.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val wasActive = pm.activeProfileId == target.id
                    pm.deleteProfile(target.id)
                    confirmDeleteProfile = null
                    if (wasActive) state.onRequestProfileSwitch?.invoke("default")
                }) {
                    Text(stringResource(R.string.action_delete), color = Color(0xFFF87171), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteProfile = null }) {
                    Text(stringResource(R.string.action_cancel), color = c.textSecondary)
                }
            }
        )
    }
}

@Composable
internal fun ShieldNetworkInspectorDialog(
    tab: TabEntry?,
    onStartElementHider: () -> Unit,
    onOpenStorageInspector: () -> Unit,
    onOpenUserScripts: () -> Unit,
    onClearSiteData: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalTabYouColors.current
    val blocked = tab?.blockedUrls.orEmpty()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.bgSidebar,
        title = {
            Text(
                text = "Shield & Site Tools (${tab?.blockedTrackersCount ?: 0} blocked)",
                color = c.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Native site privacy & inspection controls:",
                    color = c.textSecondary,
                    fontSize = 12.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onOpenStorageInspector,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.inspector_storage_tab), fontSize = 11.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenUserScripts,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.inspector_scripts_tab), fontSize = 11.sp, maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = onClearSiteData,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.inspector_clear_site), color = Color(0xFFF87171), fontSize = 12.sp)
                }
                HorizontalDivider(color = c.divider)
                Text(
                    text = "Blocked requests on this tab:",
                    color = c.textSecondary,
                    fontSize = 12.sp
                )
                if (blocked.isEmpty()) {
                    Text(
                        text = "No blocked requests recorded on this tab yet.",
                        color = c.textMuted,
                        fontSize = 12.sp
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(180.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(blocked) { url ->
                            Text(
                                text = url,
                                color = c.textPrimary,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(c.bgSurface)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onStartElementHider) {
                Text(stringResource(R.string.inspector_hide_element), color = c.accent, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close), color = c.textSecondary)
            }
        }
    )
}

@Composable
fun TabletOnlyGuardScreen(smallestWidthDp: Int) {
    val c = LocalTabYouColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bgFrame)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "TabYou is Tablet-Only",
                style = MaterialTheme.typography.headlineMedium,
                color = c.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "TabYou requires a tablet-sized screen (smallestWidth >= ${TabletGuard.MIN_TABLET_SMALLEST_WIDTH_DP}dp). " +
                    "Detected smallestScreenWidthDp = ${smallestWidthDp}dp.",
                color = c.textSecondary,
                fontSize = 14.sp
            )
        }
    }
}
