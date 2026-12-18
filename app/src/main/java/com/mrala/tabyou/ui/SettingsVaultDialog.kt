package com.mrala.tabyou.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.mrala.tabyou.AppUpdater
import com.mrala.tabyou.BuildConfig
import com.mrala.tabyou.ReleaseInfo
import com.mrala.tabyou.TabYouState
import com.mrala.tabyou.VaultSyncManager
import com.mrala.tabyou.VersionHelper
import kotlinx.coroutines.launch

@Composable
fun SettingsVaultDialog(
    state: TabYouState,
    vaultManager: VaultSyncManager,
    appUpdater: AppUpdater,
    onExportSaf: (String) -> Unit,
    onImportSaf: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var passphrase by remember { mutableStateOf("") }
    var syncModeWebDav by remember { mutableStateOf(true) }
    var webDavUrl by remember { mutableStateOf("") }
    var webDavUser by remember { mutableStateOf("") }
    var webDavPass by remember { mutableStateOf("") }
    var gitRepoUrl by remember { mutableStateOf("") }
    var gitPat by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf<String?>(null) }
    var latestRelease by remember { mutableStateOf<ReleaseInfo?>(null) }
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Color(0xFF161922),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF2B3142), RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("TabYou Settings", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1B1F2B))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Backup", "Sync", "Updates").forEachIndexed { idx, label ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selectedTab == idx) Color(0xFF232838) else Color.Transparent)
                                .clickable { selectedTab = idx }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (selectedTab == idx) Color.White else Color(0xFF94A3B8),
                                fontSize = 13.sp,
                                fontWeight = if (selectedTab == idx) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (selectedTab) {
                    0 -> {
                        Text(
                            "Zero-knowledge Argon2id + AES-256-GCM encrypted vault (.tabyou.enc).",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = passphrase,
                            onValueChange = { passphrase = it },
                            label = { Text("Encryption Passphrase") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (passphrase.isBlank()) {
                                        statusText = "Enter an encryption passphrase first."
                                    } else {
                                        onExportSaf(passphrase)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C8DFF)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Export SAF")
                            }
                            OutlinedButton(
                                onClick = {
                                    if (passphrase.isBlank()) {
                                        statusText = "Enter the decryption passphrase first."
                                    } else {
                                        onImportSaf(passphrase)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Import SAF")
                            }
                        }
                    }

                    1 -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { syncModeWebDav = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (syncModeWebDav) "● WebDAV" else "WebDAV")
                            }
                            OutlinedButton(
                                onClick = { syncModeWebDav = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (!syncModeWebDav) "● Git Repo" else "Git Repo")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (syncModeWebDav) {
                            OutlinedTextField(
                                value = webDavUrl,
                                onValueChange = { webDavUrl = it },
                                label = { Text("WebDAV Folder URL") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = webDavUser,
                                onValueChange = { webDavUser = it },
                                label = { Text("Username") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = webDavPass,
                                onValueChange = { webDavPass = it },
                                label = { Text("App Password") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            OutlinedTextField(
                                value = gitRepoUrl,
                                onValueChange = { gitRepoUrl = it },
                                label = { Text("Git HTTPS Repo URL") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = gitPat,
                                onValueChange = { gitPat = it },
                                label = { Text("Personal Access Token (PAT)") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = passphrase,
                            onValueChange = { passphrase = it },
                            label = { Text("Vault Encryption Passphrase") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (passphrase.isBlank()) {
                                    statusText = "Encryption passphrase is required."
                                    return@Button
                                }
                                statusText = "Syncing encrypted vault…"
                                scope.launch {
                                    val res = if (syncModeWebDav) {
                                        vaultManager.syncWebDav(webDavUrl, webDavUser, webDavPass, passphrase, state)
                                    } else {
                                        vaultManager.syncGit(gitRepoUrl, gitPat, passphrase, state)
                                    }
                                    statusText = res.fold(onSuccess = { it }, onFailure = { "Sync error: ${it.message}" })
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C8DFF)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Sync Encrypted Vault Now")
                        }
                    }

                    2 -> {
                        Text("Installed Version: v${BuildConfig.VERSION_NAME}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Checks GitHub Releases (Mr-ALA/tabyou-android) for signed APK updates.", color = Color(0xFF94A3B8), fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    statusText = "Checking GitHub Releases…"
                                    scope.launch {
                                        val res = appUpdater.checkLatestRelease()
                                        res.onSuccess { info ->
                                            latestRelease = info
                                            val newer = VersionHelper.isNewerVersion(BuildConfig.VERSION_NAME, info.tagName)
                                            statusText = if (newer) "Update available: ${info.tagName}" else "You are up to date (${info.tagName})."
                                        }.onFailure { err ->
                                            statusText = "Update check failed: ${err.message}"
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C8DFF))
                            ) {
                                Text("Check for Updates")
                            }

                            val apkUrl = latestRelease?.apkDownloadUrl
                            if (apkUrl != null && VersionHelper.isNewerVersion(BuildConfig.VERSION_NAME, latestRelease!!.tagName)) {
                                OutlinedButton(
                                    onClick = {
                                        statusText = "Downloading APK…"
                                        scope.launch {
                                            appUpdater.downloadAndInstallApk(apkUrl).onFailure { err ->
                                                statusText = "Install failed: ${err.message}"
                                            }
                                        }
                                    }
                                ) {
                                    Text("Install ${latestRelease!!.tagName}")
                                }
                            }
                        }
                    }
                }

                statusText?.let { msg ->
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color(0xFF2B3142))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(msg, color = Color(0xFF34D399), fontSize = 12.sp)
                }
            }
        }
    }
}
