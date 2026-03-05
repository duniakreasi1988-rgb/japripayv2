package com.japri.pay.libs

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import org.json.JSONArray
import org.json.JSONObject
import kotlin.collections.filter
import kotlin.ranges.until
import kotlin.text.isEmpty
import kotlin.text.lowercase
import kotlin.text.trim

class BaseAdapter<B : ViewBinding>(
    var items: List<JSONObject>,
    private val inflate: (LayoutInflater, ViewGroup, Boolean) -> B,
    private val bind: (binding: B, item: JSONObject) -> Unit,
    private val filterPredicate: ((item: JSONObject, query: String) -> Boolean)? = null
) : RecyclerView.Adapter<BaseAdapter<B>.ViewHolder>(), Filterable {
    var updateBackground: ((binding: B, isSelected: Boolean) -> Unit)? = null
    private var filteredItems: List<JSONObject> = items
    var onItemClick: ((JSONObject, ViewHolder) -> Unit)? = null
    inner class ViewHolder(val binding: B) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = inflate.invoke(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }
    fun removeItem(item: JSONObject) {
        val newList = items.toMutableList()
        newList.removeAll { it.toString() == item.toString() }
        val newJsonArray = JSONArray()
        newList.forEach { newJsonArray.put(it) }
        updateDataFromJsonArray(newJsonArray)
    }


    @SuppressLint("NotifyDataSetChanged")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = filteredItems[position]
        bind(holder.binding, item)
        val isSelected = item.optBoolean("isSelected", false)
        updateBackground?.invoke(holder.binding, isSelected)
        holder.binding.root.setOnClickListener {
            onItemClick?.invoke(item,holder)
            filteredItems.forEach { it.put("isSelected", false) }
            item.put("isSelected", true)
            notifyDataSetChanged()
        }
    }

    override fun getItemCount(): Int = filteredItems.size

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val query = constraint?.toString()?.trim()?.lowercase() ?: ""
                val results = FilterResults()
                results.values = if (query.isEmpty() || filterPredicate == null) {
                    items
                } else {
                    items.filter { filterPredicate.invoke(it, query) }
                }
                return results
            }

            @SuppressLint("NotifyDataSetChanged")
            @Suppress("UNCHECKED_CAST")
            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                filteredItems = results?.values as? List<JSONObject> ?: listOf()
                notifyDataSetChanged()
            }
        }
    }
    @SuppressLint("NotifyDataSetChanged")
    fun updateDataFromJsonArray(jsonArray: JSONArray) {
        val newItems = mutableListOf<JSONObject>()
        for (i in 0 until jsonArray.length()) {
            newItems.add(jsonArray.getJSONObject(i))
        }
        items = newItems
        filteredItems = newItems
        notifyDataSetChanged()
    }
    @SuppressLint("NotifyDataSetChanged")
    fun addItem(item: JSONObject) {
        val newItems = items.toMutableList()
        newItems.add(item)
        items = newItems
        filteredItems = newItems
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addDataFromJsonArray(newItems: JSONArray) {
        val currentList = items.toMutableList()
        for (i in 0 until newItems.length()) {
            currentList.add(newItems.getJSONObject(i))
        }
        items = currentList
        filteredItems = currentList
        notifyDataSetChanged()
    }


}