package com.rideiq.app.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

class OverlayManager(
    private val context: Context,
) {

    private val windowManager =
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var overlayView: View? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private var viewModelStoreOwner: ViewModelStoreOwner? = null

    fun canDrawOverlays(): Boolean {
        return OverlayPermission.isGranted(context)
    }

    fun showOverlay(uiState: OverlayUiState = OverlayUiState()) {
        if (overlayView != null || !canDrawOverlays()) return

        val owner = OverlayLifecycleOwner().also {
            it.create()
            it.start()
            it.resume()
        }

        val storeOwner = object : ViewModelStoreOwner {
            override val viewModelStore: ViewModelStore = ViewModelStore()
        }

        val composeView = ComposeView(context).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewTreeViewModelStoreOwner(storeOwner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                OverlayView(uiState = uiState)
            }
        }

        val layoutParams = createLayoutParams()
        composeView.enableDrag(layoutParams)

        runCatching {
            windowManager.addView(composeView, layoutParams)
        }.onSuccess {
            overlayView = composeView
            lifecycleOwner = owner
            viewModelStoreOwner = storeOwner
        }.onFailure { throwable ->
            owner.destroy()
            storeOwner.viewModelStore.clear()
            Log.e(TAG, "Unable to show RideIQ overlay", throwable)
        }
    }

    fun hideOverlay() {
        val view = overlayView ?: return

        runCatching {
            windowManager.removeView(view)
        }.onFailure { throwable ->
            Log.w(TAG, "Unable to remove RideIQ overlay", throwable)
        }

        overlayView = null

        lifecycleOwner?.destroy()
        lifecycleOwner = null

        viewModelStoreOwner?.viewModelStore?.clear()
        viewModelStoreOwner = null
    }

    private fun createLayoutParams(): WindowManager.LayoutParams {
        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 24
            y = 160
        }
    }

    private fun overlayWindowType(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
    }

    private fun View.enableDrag(layoutParams: WindowManager.LayoutParams) {
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = layoutParams.x
                    initialY = layoutParams.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    layoutParams.x = initialX - (event.rawX - initialTouchX).toInt()
                    layoutParams.y = initialY + (event.rawY - initialTouchY).toInt()
                    runCatching {
                        windowManager.updateViewLayout(this, layoutParams)
                    }
                    true
                }

                else -> false
            }
        }
    }

    companion object {
        private const val TAG = "OverlayManager"
    }
}
