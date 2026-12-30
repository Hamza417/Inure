package app.simple.inure.ui.viewers

import android.content.Intent
import android.content.pm.PackageInfo
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.lifecycle.ViewModelProvider
import app.simple.inure.R
import app.simple.inure.adapters.viewers.AdapterDeepLinks
import app.simple.inure.constants.BundleConstants
import app.simple.inure.decorations.overscroll.CustomVerticalRecyclerView
import app.simple.inure.decorations.views.CustomProgressBar
import app.simple.inure.extensions.fragments.SearchBarScopedFragment
import app.simple.inure.factories.panels.PackageInfoFactory
import app.simple.inure.models.DeepLinkModel
import app.simple.inure.util.ViewUtils.gone
import app.simple.inure.viewmodels.viewers.DeepLinksViewModel

class DeepLinks : SearchBarScopedFragment() {

    private lateinit var recyclerView: CustomVerticalRecyclerView
    private lateinit var deepLinksViewModel: DeepLinksViewModel
    private lateinit var packageInfoFactory: PackageInfoFactory
    private lateinit var loader: CustomProgressBar

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_deep_links, container, false)

        recyclerView = view.findViewById(R.id.deep_links_recycler_view)
        loader = view.findViewById(R.id.loader)
        packageInfoFactory = PackageInfoFactory(packageInfo)
        deepLinksViewModel = ViewModelProvider(this, packageInfoFactory)[DeepLinksViewModel::class.java]

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        startPostponedEnterTransition()

        deepLinksViewModel.getDeepLinks().observe(viewLifecycleOwner) {
            loader.gone(animate = true)

            val adapter = AdapterDeepLinks(it)
            adapter.setOnDeepLinkCallback(object : AdapterDeepLinks.DeepLinkCallbacks {
                override fun onDeepLinkClicked(deepLinkModel: DeepLinkModel) {
                    try {
                        val uriStr = "${deepLinkModel.scheme}://${deepLinkModel.host}${deepLinkModel.path}"
                        val intent = Intent(Intent.ACTION_VIEW, uriStr.toUri())
                        intent.setPackage(packageInfo.packageName)
                        startActivity(intent)
                    } catch (e: Exception) {
                        showWarning(e.stackTraceToString())
                    }
                }
            })

            recyclerView.adapter = adapter
            setCount(it.count())
        }

        deepLinksViewModel.getError().observe(viewLifecycleOwner) {
            loader.gone(animate = true)
            showError(it)
        }

        deepLinksViewModel.notFound.observe(viewLifecycleOwner) {
            loader.gone(animate = true)
            showWarning(R.string.no_deep_links)
        }
    }

    companion object {
        fun newInstance(packageInfo: PackageInfo): DeepLinks {
            val args = Bundle()
            args.putParcelable(BundleConstants.PACKAGE_INFO, packageInfo)
            val fragment = DeepLinks()
            fragment.arguments = args
            return fragment
        }

        const val TAG = "DeepLinks"
    }
}
