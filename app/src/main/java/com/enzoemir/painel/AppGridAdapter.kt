package com.enzoemir.painel

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView

/**
 * "Ponte" entre a lista de apps e a GridView.
 * A GridView só cria os blocos que cabem na tela e os REAPROVEITA ao rolar
 * (convertView), o que economiza memória e processamento.
 */
class AppGridAdapter(
    private val layoutInflater: LayoutInflater,
    private val apps: List<LaunchableApp>,
) : BaseAdapter() {

    override fun getCount(): Int = apps.size

    override fun getItem(position: Int): LaunchableApp = apps[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val itemView = convertView ?: createItemView(parent)
        val itemViews = itemView.tag as AppItemViews
        val app = getItem(position)
        itemViews.icon.setImageDrawable(app.icon)
        itemViews.label.text = app.label
        return itemView
    }

    private fun createItemView(parent: ViewGroup): View {
        val itemView = layoutInflater.inflate(R.layout.item_app, parent, false)
        // Guarda as referências no "tag" pra não procurar com findViewById a cada rolagem.
        itemView.tag = AppItemViews(
            icon = itemView.findViewById(R.id.app_icon),
            label = itemView.findViewById(R.id.app_label),
        )
        return itemView
    }

    private class AppItemViews(val icon: ImageView, val label: TextView)
}
