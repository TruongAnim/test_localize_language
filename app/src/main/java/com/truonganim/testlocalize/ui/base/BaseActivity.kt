package com.truonganim.testlocalize.ui.base

import android.content.Context
import androidx.activity.ComponentActivity
import com.truonganim.testlocalize.utils.LocaleHelper

abstract class BaseActivity : ComponentActivity() {
    
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrapContext(newBase))
    }
}

