package com.parentalcontrol.child

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * App is always visible on the device (icon + name "Home Safety", shown in
 * Settings > Apps like any other app). This screen shows the child the
 * pairing code (needed once, during setup, to link with the parent's PC)
 * and the current protection status. Changing anything requires the parent
 * password, enforced by PasswordPromptActivity.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var configStore: ConfigStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configStore = ConfigStore(applicationContext)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Home Safety"
            textSize = 22f
        }
        root.addView(title)

        val statusText = TextView(this).apply {
            text = if (configStore.pairedWithParentId.isNotEmpty())
                "Status: Connected to parent control panel"
            else
                "Status: Not yet paired.\nSetup code: ${configStore.pairingKey}\n\nOpen the parent app on the family PC and enter this code to connect."
            textSize = 16f
            setPadding(0, 32, 0, 32)
        }
        root.addView(statusText)

        val deviceAdminButton = Button(this).apply {
            text = "Activate protection (required once)"
            setOnClickListener { requestDeviceAdmin() }
        }
        root.addView(deviceAdminButton)

        val settingsButton = Button(this).apply {
            text = "Parent Settings (password required)"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, PasswordPromptActivity::class.java))
            }
        }
        root.addView(settingsButton)

        setContentView(root)

        if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(Intent(this, PairingService::class.java)) else startService(Intent(this, PairingService::class.java))
    }

    private fun requestDeviceAdmin() {
        val compName = ComponentName(this, ChildDeviceAdminReceiver::class.java)
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName)
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "This makes Home Safety require the parent's PIN before it can be removed."
            )
        }
        startActivity(intent)
    }
}
