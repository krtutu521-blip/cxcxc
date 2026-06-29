package com.example.data.repository

import com.example.data.database.FileEntity

object SampleDataGenerator {
    fun getSampleFiles(projectId: Int): List<FileEntity> {
        return listOf(
            FileEntity(
                projectId = projectId,
                fileName = "AndroidManifest.xml",
                fileType = "XML",
                content = """<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.secure.vplapp">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:theme="@style/Theme.VPLApp">
        
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        
        <activity android:name=".HomeActivity" />
        <activity android:name=".SubActivity" />
        <activity android:name=".TopicActivity" />
        <activity android:name=".ContentActivity" />
        <activity android:name=".PlayActivity" />
        <activity android:name=".PlayerActivity" />
        <activity android:name=".LiveActivity" />
        <activity android:name=".PdfActivity" />
        <activity android:name=".PdfdwnldActivity" />
        <activity android:name=".DownloadActivity" />
    </application>
</manifest>"""
            ),
            FileEntity(
                projectId = projectId,
                fileName = "MainActivity.smali",
                fileType = "Smali",
                content = """.class public Lcom/secure/vplapp/MainActivity;
.super Landroid/app/Activity;
.source "MainActivity.java"

.field private sharedPref:Landroid/content/SharedPreferences;

.method protected onCreate(Landroid/os/Bundle;)V
    .registers 4
    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
    
    # Load Main layout
    const v0, 0x7f0b001c
    invoke-virtual {p0, v0}, Lcom/secure/vplapp/MainActivity;->setContentView(I)V

    # Initialize SharedPreferences
    const-string v0, "AppConfig"
    const/4 v1, 0x0
    invoke-virtual {p0, v0, v1}, Lcom/secure/vplapp/MainActivity;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
    move-result-object v0
    iput-object v0, p0, Lcom/secure/vplapp/MainActivity;->sharedPref:Landroid/content/SharedPreferences;

    # Check Token Security
    iget-object v0, p0, Lcom/secure/vplapp/MainActivity;->sharedPref:Landroid/content/SharedPreferences;
    const-string v1, "ZTKN"
    const-string v2, ""
    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    
    # Network Capture Check (Security Protection)
    invoke-static {}, Lcom/secure/vplapp/SecurityUtils;->checkProxy()Z
    move-result v1
    if-eqz v1, :cond_exit

    # Intent routing to HomeActivity
    new-instance v0, Landroid/content/Intent;
    const-class v1, Lcom/secure/vplapp/HomeActivity;
    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
    
    const-string v1, "domain_id"
    const-string v2, "3377"
    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
    
    invoke-virtual {p0, v0}, Lcom/secure/vplapp/MainActivity;->startActivity(Landroid/content/Intent;)V
    invoke-virtual {p0}, Lcom/secure/vplapp/MainActivity;->finish()V

    :cond_exit
    return-void
.end method"""
            ),
            FileEntity(
                projectId = projectId,
                fileName = "HomeActivity.smali",
                fileType = "Smali",
                content = """.class public Lcom/secure/vplapp/HomeActivity;
.super Landroid/app/Activity;

.field private webView:Landroid/webkit/WebView;

.method protected onCreate(Landroid/os/Bundle;)V
    .registers 5
    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
    const v0, 0x7f0b001d
    invoke-virtual {p0, v0}, Lcom/secure/vplapp/HomeActivity;->setContentView(I)V

    # Get intent extra: domain_id
    invoke-virtual {p0}, Lcom/secure/vplapp/HomeActivity;->getIntent()Landroid/content/Intent;
    move-result-object v0
    const-string v1, "domain_id"
    invoke-virtual {v0, v1}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Landroid/content/String;
    move-result-object v0

    # Configure WebView
    const v1, 0x7f0801a2
    invoke-virtual {p0, v1}, Lcom/secure/vplapp/HomeActivity;->findViewById(I)Landroid/view/View;
    move-result-object v1
    check-cast v1, Landroid/webkit/WebView;
    iput-object v1, p0, Lcom/secure/vplapp/HomeActivity;->webView:Landroid/webkit/WebView;

    iget-object v1, p0, Lcom/secure/vplapp/HomeActivity;->webView:Landroid/webkit/WebView;
    invoke-virtual {v1}, Landroid/webkit/WebView;->getSettings()Landroid/webkit/WebSettings;
    move-result-object v1
    const/4 v2, 0x1
    invoke-virtual {v1, v2}, Landroid/webkit/WebSettings;->setJavaScriptEnabled(Z)V
    invoke-virtual {v1, v2}, Landroid/webkit/WebSettings;->setDomStorageEnabled(Z)V

    # Expose JavaScript Interface
    iget-object v1, p0, Lcom/secure/vplapp/HomeActivity;->webView:Landroid/webkit/WebView;
    new-instance v2, Lcom/secure/vplapp/JSBridge;
    invoke-direct {v2, p0}, Lcom/secure/vplapp/JSBridge;-><init>(Landroid/content/Context;)V
    const-string v3, "AndroidBridge"
    invoke-virtual {v1, v2, v3}, Landroid/webkit/WebView;->addJavascriptInterface(Ljava/lang/Object;Ljava/lang/String;)V

    # Load local HTML URL with query parameter
    new-instance v1, Ljava/lang/StringBuilder;
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V
    const-string v2, "file:///android_asset/home.html?domainId="
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(String;)Ljava/lang/StringBuilder;
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(String;)Ljava/lang/StringBuilder;
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v1

    iget-object v0, p0, Lcom/secure/vplapp/HomeActivity;->webView:Landroid/webkit/WebView;
    invoke-virtual {v0, v1}, Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;)V
    return-void
.end method"""
            ),
            FileEntity(
                projectId = projectId,
                fileName = "JSBridge.smali",
                fileType = "Smali",
                content = """.class public Lcom/secure/vplapp/JSBridge;
.super Ljava/lang/Object;

.field private context:Landroid/content/Context;

.method public constructor <init>(Landroid/content/Context;)V
    .registers 2
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, Lcom/secure/vplapp/JSBridge;->context:Landroid/content/Context;
    return-void
.end method

.method public openSubActivity(Ljava/lang/String;Ljava/lang/String;)V
    .registers 5
    .annotation android/webkit/JavascriptInterface;
    .end annotation
    
    new-instance v0, Landroid/content/Intent;
    iget-object v1, p0, Lcom/secure/vplapp/JSBridge;->context:Landroid/content/Context;
    const-class v2, Lcom/secure/vplapp/SubActivity;
    invoke-direct {v0, v1, v2}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
    
    const-string v1, "course_id"
    invoke-virtual {v0, v1, p1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
    const-string v1, "subject_id"
    invoke-virtual {v0, v1, p2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
    
    iget-object v1, p0, Lcom/secure/vplapp/JSBridge;->context:Landroid/content/Context;
    invoke-virtual {v1, v0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V
    return-void
.end method

.method public storeAuthToken(Ljava/lang/String;)V
    .registers 5
    .annotation android/webkit/JavascriptInterface;
    .end annotation

    iget-object v0, p0, Lcom/secure/vplapp/JSBridge;->context:Landroid/content/Context;
    const-string v1, "AppConfig"
    const/4 v2, 0x0
    invoke-virtual {v0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
    move-result-object v0
    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
    move-result-object v0
    const-string v1, "ZTKN"
    invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
    invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
    return-void
.end method"""
            ),
            FileEntity(
                projectId = projectId,
                fileName = "home.html",
                fileType = "HTML",
                content = """<!DOCTYPE html>
<html>
<head>
    <title>Home Dashboard</title>
    <style>
        body { font-family: sans-serif; background: #f0f2f5; margin: 20px; }
        .card { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
        button { background: #007bff; color: white; padding: 10px 15px; border: none; border-radius: 4px; cursor: pointer; }
    </style>
</head>
<body>
    <div class="card">
        <h2>Welcome to Home Dashboard</h2>
        <p>Domain ID loaded: <strong id="domain-val">Loading...</strong></p>
        <button onclick="triggerNavigation()">View Mathematics Course</button>
    </div>

    <script>
        const urlParams = new URLSearchParams(window.location.search);
        const domainId = urlParams.get('domainId') || 'Unknown';
        document.getElementById('domain-val').innerText = domainId;

        function triggerNavigation() {
            if (window.AndroidBridge) {
                window.AndroidBridge.openSubActivity('course_101', 'subject_202');
            } else {
                alert('JS Bridge (AndroidBridge) not detected');
            }
        }
    </script>
</body>
</html>"""
            ),
            FileEntity(
                projectId = projectId,
                fileName = "SecurityUtils.smali",
                fileType = "Smali",
                content = """.class public Lcom/secure/vplapp/SecurityUtils;
.super Ljava/lang/Object;

.method public static checkProxy()Z
    .registers 3
    const-string v0, "http.proxyHost"
    invoke-static {v0}, Ljava/lang/System;->getProperty(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    if-eqz v0, :cond_8
    const/4 v1, 0x1
    return v1
    :cond_8
    const/4 v1, 0x0
    return v1
.end method

.method public static isCanaryDetected()Z
    .registers 1
    # Check for Canary, Reqable, HttpCanary, etc.
    const/4 v0, 0x0
    return v0
.end method"""
            )
        )
    }
}
