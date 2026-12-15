package app.simple.inure.ui.installer

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import app.simple.inure.R
import app.simple.inure.constants.BundleConstants
import app.simple.inure.decorations.ripple.DynamicRippleTextView
import app.simple.inure.decorations.views.LineNumberEditText
import app.simple.inure.extensions.fragments.ScopedFragment
import app.simple.inure.factories.installer.InstallerViewModelFactory
import app.simple.inure.interfaces.fragments.InstallerCallbacks
import app.simple.inure.viewmodels.installer.InstallerManifestViewModel
import java.io.File

class Manifest : ScopedFragment() {

    private lateinit var copy: DynamicRippleTextView
    private lateinit var text: LineNumberEditText
    private lateinit var manifestViewModel: InstallerManifestViewModel
    private var file: File? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.installer_fragment_manifest, container, false)

        copy = view.findViewById(R.id.copy)
        text = view.findViewById(R.id.line_edit_text)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            file = requireArguments().getSerializable(BundleConstants.FILE, File::class.java)
        } else {
            @Suppress("DEPRECATION")
            file = requireArguments().getSerializable(BundleConstants.FILE) as File
        }

        val p0 = InstallerViewModelFactory(null, file)
        manifestViewModel = ViewModelProvider(this, p0)[InstallerManifestViewModel::class.java]

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        startPostponedEnterTransition()
        (parentFragment as InstallerCallbacks).onLoadingStarted()

        manifestViewModel.getSpanned().observe(viewLifecycleOwner) {
            (parentFragment as InstallerCallbacks).onLoadingFinished()
            text.setText(it)
        }

        copy.setOnClickListener {
            text.copyText {
                showWarning(R.string.copied, goBack = false)
            }
        }
    }

    override fun setupBackPressedDispatcher() {
        /* no-op */
    }

    companion object {
        fun newInstance(file: File): Manifest {
            val args = Bundle()
            args.putSerializable(BundleConstants.FILE, file)
            val fragment = Manifest()
            fragment.arguments = args
            return fragment
        }
    }
}
