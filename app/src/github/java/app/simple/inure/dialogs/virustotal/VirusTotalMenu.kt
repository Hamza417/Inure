package app.simple.inure.dialogs.virustotal

import android.content.pm.PackageInfo
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import app.simple.inure.R
import app.simple.inure.constants.BundleConstants
import app.simple.inure.decorations.ripple.DynamicRippleTextView
import app.simple.inure.decorations.views.WaveFillImageView
import app.simple.inure.extensions.fragments.ScopedBottomSheetFragment
import app.simple.inure.preferences.VirusTotalPreferences

class VirusTotalMenu : ScopedBottomSheetFragment() {

    private lateinit var policy: WaveFillImageView
    private lateinit var security: WaveFillImageView
    private lateinit var findInPage: WaveFillImageView
    private lateinit var search: WaveFillImageView
    private lateinit var fingerprint: WaveFillImageView
    private lateinit var openSettings: DynamicRippleTextView
    private lateinit var scanSplitApks: DynamicRippleTextView

    private var virusTotalMenuListener: VirusTotalMenuListener? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.dialog_menu_virustotal, container, false)

        policy = view.findViewById(R.id.policy)
        security = view.findViewById(R.id.security)
        findInPage = view.findViewById(R.id.find_in_page)
        search = view.findViewById(R.id.search)
        fingerprint = view.findViewById(R.id.fingerprint)
        openSettings = view.findViewById(R.id.dialog_open_apps_settings)
        scanSplitApks = view.findViewById(R.id.dialog_scan_split_apks)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        policy.setSimpleDefaults()
        security.setSimpleDefaults()
        findInPage.setSimpleDefaults()
        search.setSimpleDefaults()
        fingerprint.setSimpleDefaults()

        packageInfo.applicationInfo?.splitSourceDirs?.let {
            if (it.isNotEmpty()) {
                scanSplitApks.visibility = View.VISIBLE
            } else {
                scanSplitApks.visibility = View.GONE
            }
        } ?: run {
            scanSplitApks.visibility = View.GONE
        }

        policy.setOnClickListener {
            VirusTotalPreferences.setLoaderType(VirusTotalPreferences.LOADER_TYPE_POLICY)
            policy.startPollingWave()
        }

        security.setOnClickListener {
            VirusTotalPreferences.setLoaderType(VirusTotalPreferences.LOADER_TYPE_SECURITY)
            security.startPollingWave()
        }

        findInPage.setOnClickListener {
            VirusTotalPreferences.setLoaderType(VirusTotalPreferences.LOADER_TYPE_FIND_IN_PAGE)
            findInPage.startPollingWave()
        }

        search.setOnClickListener {
            VirusTotalPreferences.setLoaderType(VirusTotalPreferences.LOADER_TYPE_SEARCH)
            search.startPollingWave()
        }

        fingerprint.setOnClickListener {
            VirusTotalPreferences.setLoaderType(VirusTotalPreferences.LOADER_TYPE_FINGERPRINT)
            fingerprint.startPollingWave()
        }

        openSettings.setOnClickListener {
            openSettings()
        }

        scanSplitApks.setOnClickListener {
            virusTotalMenuListener?.onScanSplitApksClicked()
            dismiss()
        }
    }

    fun setVirusTotalMenuListener(listener: VirusTotalMenuListener): VirusTotalMenu {
        this.virusTotalMenuListener = listener
        return this
    }

    interface VirusTotalMenuListener {
        fun onScanSplitApksClicked()
    }

    companion object {
        fun newInstance(packageInfo: PackageInfo): VirusTotalMenu {
            val args = Bundle()
            args.putParcelable(BundleConstants.PACKAGE_INFO, packageInfo)
            val fragment = VirusTotalMenu()
            fragment.arguments = args
            return fragment
        }

        fun FragmentManager.showVirusTotalMenu(packageInfo: PackageInfo): VirusTotalMenu {
            val dialog = newInstance(packageInfo)
            dialog.show(this, TAG)
            return dialog
        }

        const val TAG = "VirusTotalMenu"
    }
}