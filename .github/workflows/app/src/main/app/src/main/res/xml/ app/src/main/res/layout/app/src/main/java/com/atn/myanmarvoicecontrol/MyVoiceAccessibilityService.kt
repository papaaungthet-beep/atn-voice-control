package com.atn.myanmarvoicecontrol

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class MyVoiceAccessibilityService : AccessibilityService() {

    companion object {
        var instance: MyVoiceAccessibilityService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // မျက်နှာပြင် အပြောင်းအလဲများကို လိုအပ်သလို ဖတ်ယူနိုင်သည်
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    fun executeMyanmarCommand(spokenText: String): Boolean {
        val text = spokenText.trim()
        return when {
            text.contains("နောက်ပြန်") || text.contains("ပြန်ထွက်") -> {
                performGlobalAction(GLOBAL_ACTION_BACK)
                true
            }
            text.contains("အိမ်") || text.contains("ပင်မ") -> {
                performGlobalAction(GLOBAL_ACTION_HOME)
                true
            }
            text.contains("လတ်တလော") || text.contains("ဆွဲတင်") -> {
                performGlobalAction(GLOBAL_ACTION_RECENTS)
                true
            }
            text.contains("အောက်") || text.contains("ဆင်း") -> {
                swipeVertical(startY = 1400f, endY = 500f)
                true
            }
            text.contains("အပေါ်") || text.contains("တက်") -> {
                swipeVertical(startY = 500f, endY = 1400f)
                true
            }
            else -> {
                val targetName = text.replace("နှိပ်", "").replace("ဖွင့်", "").trim()
                if (targetName.isNotEmpty()) {
                    clickNodeByText(rootInActiveWindow, targetName)
                } else {
                    false
                }
            }
        }
    }

    private fun clickNodeByText(node: AccessibilityNodeInfo?, target: String): Boolean {
        if (node == null) return false
        val nodeText = node.text?.toString() ?: ""
        val nodeDesc = node.contentDescription?.toString() ?: ""

        if (nodeText.contains(target, ignoreCase = true) || nodeDesc.contains(target, ignoreCase = true)) {
            var current: AccessibilityNodeInfo? = node
            while (current != null) {
                if (current.isClickable) {
                    current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    return true
                }
                current = current.parent
            }
        }

        for (i in 0 until node.childCount) {
            if (clickNodeByText(node.getChild(i), target)) {
                return true
            }
        }
        return false
    }

    private fun swipeVertical(startY: Float, endY: Float): Boolean {
        val path = Path().apply {
            moveTo(540f, startY)
            lineTo(540f, endY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 300))
            .build()
        return dispatchGesture(gesture, null, null)
    }
}
