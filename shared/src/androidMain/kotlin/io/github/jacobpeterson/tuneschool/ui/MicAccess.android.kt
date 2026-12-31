package io.github.jacobpeterson.tuneschool.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberMicAccess(): Boolean? {
    val context = LocalContext.current
    var isAllowed by remember {
        val permission = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
        mutableStateOf(if (permission == PackageManager.PERMISSION_GRANTED) true else null)
    }
    val request = rememberLauncherForActivityResult(RequestPermission()) { isAllowed = it }
    LaunchedEffect(Unit) { if (isAllowed == null) request.launch(Manifest.permission.RECORD_AUDIO) }
    return isAllowed
}
