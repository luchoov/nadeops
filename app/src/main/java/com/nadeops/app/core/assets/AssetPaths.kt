package com.nadeops.app.core.assets

import android.net.Uri

fun imageAssetData(assetPath: String): String {
    val uri = Uri.parse(assetPath)
    return if (uri.scheme.isNullOrBlank()) {
        "file:///android_asset/$assetPath"
    } else {
        assetPath
    }
}

fun videoAssetUri(assetPath: String): Uri {
    val uri = Uri.parse(assetPath)
    return if (uri.scheme.isNullOrBlank()) {
        Uri.parse("asset:///$assetPath")
    } else {
        uri
    }
}
