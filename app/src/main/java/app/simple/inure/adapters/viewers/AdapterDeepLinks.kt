package app.simple.inure.adapters.viewers

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import app.simple.inure.R
import app.simple.inure.decorations.overscroll.VerticalListViewHolder
import app.simple.inure.models.DeepLinkModel

class AdapterDeepLinks(private val list: ArrayList<DeepLinkModel>) : RecyclerView.Adapter<AdapterDeepLinks.Holder>() {

    private lateinit var callbacks: DeepLinkCallbacks

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(LayoutInflater.from(parent.context)
                          .inflate(R.layout.adapter_deep_links, parent, false))
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.host.text = list[position].host
        holder.scheme.text = list[position].scheme
        holder.action.text = list[position].action

        holder.itemView.setOnClickListener {
            if (::callbacks.isInitialized) {
                callbacks.onDeepLinkClicked(list[position])
            }
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class Holder(itemView: View) : VerticalListViewHolder(itemView) {
        val host: TextView = itemView.findViewById(R.id.host)
        val scheme: TextView = itemView.findViewById(R.id.scheme)
        val action: TextView = itemView.findViewById(R.id.action)
    }

    fun setOnDeepLinkCallback(callbacks: DeepLinkCallbacks) {
        this.callbacks = callbacks
    }

    interface DeepLinkCallbacks {
        fun onDeepLinkClicked(deepLinkModel: DeepLinkModel)
    }
}
