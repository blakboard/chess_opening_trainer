package chess.openings.data

import android.content.Context
import android.os.Build

/** One place to decide whether the UI should show Chinese or the English originals. */
object AppLanguage {

    /** True for `zh`, `zh-Hans`, `zh-CN`, `zh-TW` and friends. */
    fun isChinese(context: Context): Boolean {
        val configuration = context.resources.configuration
        val locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.locales[0]
        } else {
            @Suppress("DEPRECATION")
            configuration.locale
        }
        return locale.language.equals("zh", ignoreCase = true)
    }
}