package com.project.farmingapp.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.project.farmingapp.R
import com.project.farmingapp.utilities.CartItemBuy
import com.project.farmingapp.utilities.CellClickListener
import com.project.farmingapp.view.ecommerce.MyOrdersFragment
import com.project.farmingapp.viewmodel.EcommViewModel

class MyOrdersAdapter(
    val context: MyOrdersFragment,
    val allData: HashMap<String, Any>,
    val cellClickListener: CellClickListener,
    val cartItemBuy: CartItemBuy
) : RecyclerView.Adapter<MyOrdersAdapter.MyOrdersViewHolder>() {
    class MyOrdersViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val myOrderPinCode: TextView = itemView.findViewById(R.id.myOrderPinCode)
        val myOrderItemName: TextView = itemView.findViewById(R.id.myOrderItemName)
        val myOrderItemPrice: TextView = itemView.findViewById(R.id.myOrderItemPrice)
        val myOderDeliveryCharge: TextView = itemView.findViewById(R.id.myOderDeliveryCharge)
        val myOrderDeliveryStatus: TextView = itemView.findViewById(R.id.myOrderDeliveryStatus)
        val myOderItemImage: ImageView = itemView.findViewById(R.id.myOderItemImage)
        val myOrderTimeStamp: TextView = itemView.findViewById(R.id.myOrderTimeStamp)
        val myOrderPurchaseAgain: Button = itemView.findViewById(R.id.myOrderPurchaseAgain)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyOrdersViewHolder {
        val view = LayoutInflater.from(context.requireContext())
            .inflate(R.layout.single_myorder_item, parent, false)
        return MyOrdersViewHolder(view)
    }

    override fun getItemCount(): Int {
        return allData.size
    }

    override fun onBindViewHolder(holder: MyOrdersViewHolder, position: Int) {
        @Suppress("UNCHECKED_CAST")
        val myOrder = allData.entries.toTypedArray()[position].value as HashMap<String, Any>
        val viewModel = EcommViewModel()

        viewModel.getSpecificItem("${myOrder["productId"]}").observe(context, {
                Log.d("MyOrdersAdapter", it.toString())
                holder.myOrderPinCode.text = myOrder["pincode"].toString()
                holder.myOrderItemName.text = it.getString("title") ?: ""
                val price = (myOrder["quantity"].toString().toInt() * myOrder["itemCost"].toString().toInt() + myOrder["deliveryCost"].toString().toInt()).toString()
                holder.myOrderItemPrice.text = "\u20B9" + price
                holder.myOrderPinCode.text = "Pin Code: " + myOrder["pincode"].toString()
                holder.myOderDeliveryCharge.text = myOrder["deliveryCost"].toString()
                holder.myOrderDeliveryStatus.text = myOrder["deliveryStatus"].toString()
                @Suppress("UNCHECKED_CAST")
                val allImages = it.get("imageUrl") as List<String>
                Glide.with(context).load(allImages[0]).into(holder.myOderItemImage)
                val date = myOrder["time"].toString().split(" ")
                holder.myOrderTimeStamp.text = date[0]
            })
        holder.myOrderPurchaseAgain.setOnClickListener {
            cartItemBuy.addToOrders(myOrder["productId"].toString(), myOrder["quantity"].toString().toInt(), myOrder["itemCost"].toString().toInt(), myOrder["deliveryCost"].toString().toInt())
        }
        holder.itemView.setOnClickListener {
            cellClickListener.onCellClickListener("${myOrder["productId"]}")
        }
    }
}