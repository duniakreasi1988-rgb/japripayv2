package com.japri.pay.libs

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsAnimationCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding

abstract class BaseActivity : AppCompatActivity() {
    private var view: View ?= null
    companion object {
        @SuppressLint("StaticFieldLeak")
        private var currentContext: Context? = null
        fun getContext(): Context? = currentContext
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupTransparentStatusBar()
        currentContext = this
    }

    @Suppress("DEPRECATION")
    private fun setupTransparentStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.statusBarColor = Color.TRANSPARENT
        } else {
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    )
            window.statusBarColor = Color.TRANSPARENT
        }
    }
    protected fun lightMode(isLight: Boolean) {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = isLight
        }
    }
    protected fun bottomPadding() {
        ViewCompat.setOnApplyWindowInsetsListener(view!!) { v, insets ->
            val navBarHeight = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            v.updatePadding(bottom = navBarHeight)
            WindowInsetsCompat.CONSUMED
        }
    }
    protected fun applyKeyboardInsetPadding() {
        ViewCompat.setWindowInsetsAnimationCallback(
            view!!,
            object : WindowInsetsAnimationCompat.Callback(
                DISPATCH_MODE_CONTINUE_ON_SUBTREE
            ) {
                override fun onProgress(
                    insets: WindowInsetsCompat,
                    runningAnimations: List<WindowInsetsAnimationCompat>
                ): WindowInsetsCompat {
                    val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
                    val navBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
                    view!!.updatePadding(bottom = if (imeBottom > 0) imeBottom else navBottom)
                    return insets
                }
            }
        )
    }
    protected fun setView(views: View){
        view = views
        bottomPadding()
        applyKeyboardInsetPadding()
    }
    override fun onStart() {
        super.onStart()
        currentContext === this
    }

    override fun onStop() {
        super.onStop()
        if (currentContext === this) {
            currentContext = null
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        if (currentContext === this) {
            currentContext = null
        }
    }

}