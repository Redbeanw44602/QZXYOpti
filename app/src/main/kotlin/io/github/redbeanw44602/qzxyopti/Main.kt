package io.github.redbeanw44602.qzxyopti

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import de.robv.android.xposed.*
import de.robv.android.xposed.callbacks.XC_LoadPackage

class MainHook(
    val classLoader: ClassLoader
) {
    fun disableUpdateCheck() {
        XposedHelpers.findAndHookMethod(
            "com.klcxkj.zqxy.ui.main.MainActivity",
            classLoader,
            "loadData",
            XC_MethodReplacement.DO_NOTHING)
    }

    fun blockHomeBannerDistributedRemotely() {
        XposedHelpers.findAndHookMethod(
            "ac.f",
            classLoader,
            "n",
            "android.content.Context",
            "com.klcxkj.zqxy.databean.ProjectInfo",
            XC_MethodReplacement.returnConstant(emptyList<Any>()))
    }

    private fun removeHomeLayoutByChildView(field: String) {
        XposedHelpers.findAndHookMethod(
            "com.klcxkj.zqxy.fragment.HomeFragment",
            classLoader,
            "z",
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    super.afterHookedMethod(param)
                    val childView =
                        XposedHelpers.getObjectField(param.thisObject, field) as View
                    val childLayout = childView.parent as ViewGroup
                    val parent = childLayout.parent as ViewGroup
                    parent.removeView(childLayout)
                }
            })
    }

    fun removeHomeBanner() {
        removeHomeLayoutByChildView("E")
    }

    fun removeMessageCenter() {
        removeHomeLayoutByChildView("S")
    }

    fun blockAd() {
        // Functional Module Banner Ads
        XposedHelpers.findAndHookMethod(
            "ac.e",
            classLoader,
            "i",
            "com.klcxkj.zqxy.databean.ProjectInfo",
            XC_MethodReplacement.returnConstant(false))
        XposedHelpers.findAndHookMethod(
            "ac.e",
            classLoader,
            "j",
            "com.klcxkj.zqxy.databean.ProjectInfo",
            XC_MethodReplacement.returnConstant(false))
        // Pop-up Full-Screen Ads After Use
        XposedHelpers.findAndHookMethod(
            "com.anythink.basead.ui.BaseATActivity",
            classLoader,
            "onCreate",
            "android.os.Bundle",
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val activity = param.thisObject as Activity
                    activity.finish()
                }
            })
        XposedHelpers.findAndHookMethod(
            "com.kwad.sdk.api.KsAdSDK",
            classLoader,
            "init",
            "android.content.Context",
            "com.kwad.sdk.api.SdkConfig",
            XC_MethodReplacement.returnConstant(false))
    }

}

class MainEntry : IXposedHookLoadPackage {
    fun unwrapNeteaseProtection(lpparam: XC_LoadPackage.LoadPackageParam) {
        XposedHelpers.findAndHookMethod(
            "com.netease.nis.wrapper.MyApplication",
            lpparam.classLoader,
            "attachBaseContext",
            Context::class.java,
            object: XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    super.afterHookedMethod(param)
                    val context = param.args[0] as Context
                    val classLoader = context.classLoader
                    val hooker = MainHook(classLoader)
                    hooker.disableUpdateCheck()
                    hooker.blockHomeBannerDistributedRemotely()
                    hooker.removeHomeBanner()
                    hooker.removeMessageCenter()
                    hooker.blockAd()
                }
        })
    }

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        when (lpparam.packageName) {
            "com.klcxkj.zqxy" -> unwrapNeteaseProtection(lpparam)
        }
    }

}