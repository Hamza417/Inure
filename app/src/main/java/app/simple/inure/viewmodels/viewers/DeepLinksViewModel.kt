package app.simple.inure.viewmodels.viewers

import android.app.Application
import android.content.pm.PackageInfo
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import app.simple.inure.apk.decoders.XMLDecoder
import app.simple.inure.apk.utils.PackageUtils.safeApplicationInfo
import app.simple.inure.extensions.viewmodels.WrappedViewModel
import app.simple.inure.models.DeepLinkModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.StringReader

class DeepLinksViewModel(application: Application, val packageInfo: PackageInfo) : WrappedViewModel(application) {

    private val deepLinks: MutableLiveData<ArrayList<DeepLinkModel>> by lazy {
        MutableLiveData<ArrayList<DeepLinkModel>>().also {
            loadDeepLinks()
        }
    }

    fun getDeepLinks(): LiveData<ArrayList<DeepLinkModel>> = deepLinks

    private fun loadDeepLinks() {
        viewModelScope.launch(Dispatchers.Default) {
            runCatching {
                val apkPath = packageInfo.safeApplicationInfo.sourceDir
                val manifestXml = XMLDecoder(File(apkPath)).decode("AndroidManifest.xml")
                    ?: throw Exception("Failed to decode AndroidManifest.xml")

                val links = parseDeepLinks(manifestXml)

                if (links.isEmpty()) {
                    notFound.postValue(1)
                } else {
                    deepLinks.postValue(links)
                }
            }.getOrElse {
                postError(it)
            }
        }
    }

    private fun parseDeepLinks(manifestXml: String): ArrayList<DeepLinkModel> {
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = false
        }

        val parser = factory.newPullParser()
        parser.setInput(StringReader(manifestXml))

        val links = ArrayList<DeepLinkModel>()
        var insideActivity = false
        var insideIntentFilter = false
        var hasViewAction = false
        val schemes = LinkedHashSet<String>()
        val hosts = LinkedHashSet<String>()
        val paths = LinkedHashSet<String>()

        var eventType = parser.eventType

        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        ACTIVITY, ACTIVITY_ALIAS -> {
                            insideActivity = true
                        }
                        INTENT_FILTER -> {
                            if (insideActivity) {
                                insideIntentFilter = true
                                hasViewAction = false
                                schemes.clear()
                                hosts.clear()
                                paths.clear()
                            }
                        }
                        ACTION -> {
                            if (insideIntentFilter) {
                                if (parser.getAttr(NAME) == VIEW_ACTION) {
                                    hasViewAction = true
                                }
                            }
                        }
                        DATA -> {
                            if (insideIntentFilter) {
                                parser.getAttr(DATA_SCHEME)?.takeIf { it.isNotEmpty() }?.let(schemes::add)
                                parser.getAttr(DATA_HOST)?.takeIf { it.isNotEmpty() }?.let(hosts::add)
                                listOf(
                                        DATA_PATH,
                                        DATA_PATH_PREFIX,
                                        DATA_PATH_PATTERN,
                                        DATA_PATH_SUFFIX,
                                        DATA_PATH_ADVANCED_PATTERN
                                ).forEach { key ->
                                    parser.getAttr(key)?.takeIf {
                                        it.isNotEmpty()
                                    }?.let(paths::add)
                                }
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        INTENT_FILTER -> {
                            if (insideIntentFilter && hasViewAction && schemes.isNotEmpty()) {
                                val resolvedHosts = hosts.ifEmpty { setOf("") }
                                val resolvedPaths = paths.ifEmpty { setOf("") }
                                for (scheme in schemes) {
                                    for (host in resolvedHosts) {
                                        for (path in resolvedPaths) {
                                            links.add(
                                                    DeepLinkModel(
                                                            action = VIEW_ACTION,
                                                            scheme = scheme,
                                                            host = host,
                                                            path = path
                                                    )
                                            )
                                        }
                                    }
                                }
                            }

                            insideIntentFilter = false
                        }
                        ACTIVITY, ACTIVITY_ALIAS -> {
                            insideActivity = false
                        }
                    }
                }
            }

            eventType = parser.next()
        }

        return links
    }

    private fun XmlPullParser.getAttr(localName: String): String? {
        for (i in 0 until attributeCount) {
            val attrName = getAttributeName(i)
            if (attrName == localName || attrName.substringAfter(':') == localName) {
                return getAttributeValue(i)
            }
        }
        return null
    }

    companion object {
        private const val TAG = "DeepLinksViewModel"
        private const val ACTIVITY = "activity"
        private const val ACTIVITY_ALIAS = "activity-alias"
        private const val INTENT_FILTER = "intent-filter"
        private const val ACTION = "action"
        private const val DATA = "data"
        private const val NAME = "name"
        private const val VIEW_ACTION = "android.intent.action.VIEW"
        private const val DATA_SCHEME = "scheme"
        private const val DATA_HOST = "host"
        private const val DATA_PATH = "path"
        private const val DATA_PATH_PREFIX = "pathPrefix"
        private const val DATA_PATH_PATTERN = "pathPattern"
        private const val DATA_PATH_SUFFIX = "pathSuffix"
        private const val DATA_PATH_ADVANCED_PATTERN = "pathAdvancedPattern"

    }
}
