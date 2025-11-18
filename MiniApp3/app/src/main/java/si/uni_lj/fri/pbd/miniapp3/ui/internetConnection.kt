package si.uni_lj.fri.pbd.miniapp3.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build

object internetConnection {
    fun isInternetConnected(context: Context): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = manager.activeNetwork ?: return false
        val activeNet = manager.getNetworkCapabilities(net) ?: return false
        return when {
            activeNet.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNet.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNet.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }
}