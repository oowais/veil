package com.owaisahmed.veil

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.IntentCompat
import com.owaisahmed.veil.photo.PhotoSession
import com.owaisahmed.veil.pipeline.PipelineLog
import com.owaisahmed.veil.ui.VeilAppUi
import com.owaisahmed.veil.ui.VeilTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val shared = intent.action == Intent.ACTION_SEND
        // Only on the first start: turning the phone recreates the activity with the same intent,
        // and PhotoSession already keeps the photo (D-059).
        if (shared && savedInstanceState == null) openShared(intent)
        setContent {
            VeilTheme { VeilAppUi(openModels = intent.getStringExtra(EXTRA_OPEN) == OPEN_MODELS, openPhoto = shared) }
        }
    }

    /** An image shared to Veil (D-067) opens in photo mode, like one picked from the gallery. */
    private fun openShared(intent: Intent) {
        val uri = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
            ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
        if (uri == null) {
            PipelineLog.log("share: no image in the intent (type ${intent.type})")
            PhotoSession.error = "No image came with the share. Try sharing it again, or pick it here."
            return
        }
        PhotoSession.open(this, uri, camera = false)
    }

    companion object {
        /** Opens the app on a given screen, e.g. from the overlay's "Tap to open Models". */
        const val EXTRA_OPEN = "open"
        const val OPEN_MODELS = "models"
    }
}
