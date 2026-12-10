package com.mc88.applock88

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class AdminReceiver : DeviceAdminReceiver() {
    override fun onDisableRequested(context: Context, intent: Intent): CharSequence =
        context.getString(R.string.admin_warning)

    override fun onDisabled(context: Context, intent: Intent) {
        Toast.makeText(context, R.string.admin_disabled, Toast.LENGTH_SHORT).show()
    }
}
