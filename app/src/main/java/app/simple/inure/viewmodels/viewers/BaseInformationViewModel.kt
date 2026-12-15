package app.simple.inure.viewmodels.viewers

import android.app.Application
import android.content.pm.PackageInfo
import android.os.Build
import android.text.Spannable
import app.simple.inure.R
import app.simple.inure.apk.parsers.APKParser.getArchitecture
import app.simple.inure.apk.parsers.APKParser.getGlEsVersion
import app.simple.inure.apk.parsers.APKParser.getNativeLibraries
import app.simple.inure.apk.utils.PackageUtils.getApplicationInstallTime
import app.simple.inure.apk.utils.PackageUtils.getApplicationLastUpdateTime
import app.simple.inure.apk.utils.PackageUtils.getXposedDescription
import app.simple.inure.apk.utils.PackageUtils.isBackupAllowed
import app.simple.inure.apk.utils.PackageUtils.isXposedModule
import app.simple.inure.apk.utils.PackageUtils.safeApplicationInfo
import app.simple.inure.extensions.viewmodels.WrappedViewModel
import app.simple.inure.preferences.FormattingPreferences
import app.simple.inure.util.HashUtils
import app.simple.inure.util.SDKUtils
import app.simple.inure.util.StringUtils.applyAccentColor
import app.simple.inure.util.StringUtils.applySecondaryTextColor
import java.io.File

abstract class BaseInformationViewModel(application: Application) : WrappedViewModel(application) {

    protected var packageInfo: PackageInfo? = null

    protected fun getPackageName(): Pair<Int, Spannable> {
        return Pair(R.string.package_name,
                    packageInfo!!.packageName.applySecondaryTextColor())
    }

    protected fun getVersionCode(): Pair<Int, Spannable> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            Pair(R.string.version_code,
                 packageInfo!!.longVersionCode.toString().applySecondaryTextColor())
        } else {
            @Suppress("DEPRECATION")
            Pair(R.string.version_code,
                 packageInfo!!.versionCode.toString().applySecondaryTextColor())
        }
    }

    protected fun baseAPKHash(): Pair<Int, Spannable> {
        val hash = kotlin.runCatching {
            val file = File(packageInfo!!.safeApplicationInfo.sourceDir)
            val fullHash = HashUtils.getFileSha256(file)
            fullHash?.chunked(2)?.joinToString(":")?.uppercase() ?: getString(R.string.not_available)
        }.getOrElse {
            getString(R.string.not_available)
        }

        return Pair(R.string.base_apk_hash, hash.applySecondaryTextColor())
    }

    protected fun getBackup(): Pair<Int, Spannable> {
        val isBackupAllowed = packageInfo!!.isBackupAllowed()
        val spannable = if (isBackupAllowed) {
            getString(R.string.allowed)
        } else {
            getString(R.string.not_allowed)
        }
        return Pair(R.string.backup, spannable.applySecondaryTextColor())
    }

    protected fun getGlesVersion(): Pair<Int, Spannable> {
        val glesVersion = kotlin.runCatching {
            File(packageInfo!!.safeApplicationInfo.sourceDir)
                .getGlEsVersion().ifEmpty { getString(R.string.not_available) }
        }.getOrElse {
            getString(R.string.not_available)
        }

        return Pair(R.string.gles_version,
                    glesVersion.applySecondaryTextColor())
    }

    protected fun getArchitecture(): Pair<Int, Spannable> {
        runCatching {
            return Pair(R.string.architecture,
                        packageInfo!!.getArchitecture(context).applyAccentColor())
        }.getOrElse {
            return Pair(R.string.architecture,
                        getString(R.string.not_available).applySecondaryTextColor())
        }
    }

    protected fun getNativeLibraries(): Pair<Int, Spannable> {
        kotlin.runCatching {
            return Pair(R.string.native_libraries,
                        packageInfo!!.getNativeLibraries(context).applySecondaryTextColor())
        }.getOrElse {
            return Pair(R.string.native_libraries,
                        getString(R.string.not_available).applySecondaryTextColor())
        }
    }

    protected fun getUID(): Pair<Int, Spannable> {
        return Pair(R.string.uid,
                    packageInfo!!.safeApplicationInfo.uid.toString().applySecondaryTextColor())
    }

    protected fun getInstallDate(): Pair<Int, Spannable> {
        return Pair(R.string.install_date,
                    packageInfo!!.getApplicationInstallTime(context, FormattingPreferences.getDateFormat()).applyAccentColor())
    }

    protected fun getUpdateDate(): Pair<Int, Spannable> {
        return Pair(R.string.update_date,
                    packageInfo!!.getApplicationLastUpdateTime(context, FormattingPreferences.getDateFormat()).applyAccentColor())
    }

    protected fun getTargetSDK(): Pair<Int, Spannable> {
        val targetSdk = kotlin.runCatching {
            "${packageInfo!!.safeApplicationInfo.targetSdkVersion}, " +
                    SDKUtils.getSdkTitle(packageInfo!!.safeApplicationInfo.targetSdkVersion)
        }.getOrElse {
            it.message!!
        }

        return Pair(R.string.target_sdk,
                    targetSdk.applyAccentColor())
    }

    protected fun getXposedModule(): Pair<Int, Spannable> {
        val string = buildString {
            if (packageInfo!!.safeApplicationInfo.isXposedModule()) {
                append(getString(R.string.yes))
            } else {
                append(getString(R.string.no))
            }
        }

        return Pair(R.string.xposed_module, string.applySecondaryTextColor())
    }

    protected fun getXposedDescription(): Pair<Int, Spannable> {
        return Pair(R.string.description,
                    packageInfo!!.safeApplicationInfo.getXposedDescription().applySecondaryTextColor())
    }
}
