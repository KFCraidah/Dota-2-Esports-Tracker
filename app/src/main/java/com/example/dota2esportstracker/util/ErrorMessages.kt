package com.example.dota2esportstracker.util

import androidx.annotation.StringRes
import com.example.dota2esportstracker.R
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Maps a failure to a short message the user can act on.
 *
 * This returns a string resource id rather than a String so that the ViewModel
 * stays free of Android Context and remains easy to unit test.
 */
@StringRes
fun Throwable.toUserMessageRes(): Int = when (this) {
    is SocketTimeoutException -> R.string.error_timeout
    is HttpException -> when (code()) {
        429 -> R.string.error_rate_limited
        in 500..599 -> R.string.error_server
        else -> R.string.error_generic
    }
    // Covers UnknownHostException and ConnectException, i.e. no usable network.
    is IOException -> R.string.error_no_network
    else -> R.string.error_generic
}
