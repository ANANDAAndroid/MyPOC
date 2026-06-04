package com.example.mypoc.root_device

import android.content.Context
import android.content.pm.PackageManager
import com.scottyab.rootbeer.RootBeer
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader


class RootChecking(private val context: Context) {

    init {
        hasRootPackages()
        checkSubBinaryFiles()
        checkSuViaShell()
        checkRootThroughRootBeer()
    }

    fun hasRootPackages(){
        val listOfRootedPackage = listOf(
            "com.topjohnwu.magisk",               // Magisk Manager
            "com.thirdparty.superuser",           // Superuser app
            "eu.chainfire.supersu",               // SuperSU
            "com.noshufou.android.su",            // Legacy Superuser
            "com.koushikdutta.superuser",         // Koush Superuser
            "com.chelpus.lackypatch",             // Lucky Patcher
            "org.meowcat.edxposed.manager",       // EdXposed
            "de.robv.android.xposed.installer"    // Classic Xposed Framework [cite: 26])
        )

        for (pck in listOfRootedPackage){
            try {
               context.packageManager.getPackageInfo(pck, PackageManager.GET_ACTIVITIES)
                println("Rooted found")

            }catch (e: PackageManager.NameNotFoundException){
                println("Not Rooted")
            }
        }
    }

    fun checkSubBinaryFiles(){
        val commonPaths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su"
        )

        for (path in commonPaths){
            if (File(path).exists()){
                println("Rooted found")
            }
        }
    }


    fun checkSuViaShell(){
        var process: Process?=null

        try {
            process = Runtime.getRuntime().exec(arrayOf("/system/xbin/which", "su"))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            if (reader.readLine()!=null) println("Rooted found") else println("Not Rooted")
        }catch (e: Exception){
            println("Not Rooted")
        }finally {
            process?.destroy()
        }
    }


    fun checkRootThroughRootBeer(){
        val rootBeer = RootBeer(context)

        if (rootBeer.isRooted) {
            println("Rooted found")
        } else {
            println("Not Rooted")
        }
    }


}