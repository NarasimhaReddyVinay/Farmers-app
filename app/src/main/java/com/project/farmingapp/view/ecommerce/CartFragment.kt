package com.project.farmingapp.view.ecommerce

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.project.farmingapp.R
import com.project.farmingapp.adapter.CartItemsAdapter
import com.project.farmingapp.utilities.CartItemBuy
import com.project.farmingapp.viewmodel.EcommViewModel
import com.project.farmingapp.databinding.FragmentCartBinding
import kotlin.collections.HashMap

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [CartFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class CartFragment : Fragment(), CartItemBuy {

    private var param1: String? = null
    private var param2: String? = null
    var isOpened: Boolean = false
    var totalCount = 0
    var totalPrice = 0
    var items = HashMap<String, Any>()
    lateinit var ecommViewModel: EcommViewModel
    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
        ecommViewModel = EcommViewModel()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        @Suppress("DEPRECATION")
        setHasOptionsMenu(true)
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment CartFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            CartFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val firebaseDatabase = FirebaseDatabase.getInstance()
        val firebaseAuth = FirebaseAuth.getInstance()
        val cartRef =
            firebaseDatabase.getReference("${firebaseAuth.currentUser!!.uid}").child("cart")

        (activity as AppCompatActivity).supportActionBar?.title = "Cart"
        isOpened = true

        val postListener = object : ValueEventListener {
            override fun onCancelled(error: DatabaseError) {
            }

            override fun onDataChange(dataSnapshot: DataSnapshot) {
                if (dataSnapshot.exists()) {

                    @Suppress("UNCHECKED_CAST")
                    items = dataSnapshot.value as HashMap<String, Any>

                    var totalCartPrice = 0
                    for ((key, value) in items) {

                        @Suppress("UNCHECKED_CAST")
                        val currVal = value as Map<String, Any>
                        Log.d("Total Items", key)
                        Log.d("Total Items", value.toString())
                        ecommViewModel.getSpecificItem(key)
                            .observe(viewLifecycleOwner, {
                                totalCartPrice += currVal["quantity"].toString()
                                    .toInt() * it.get("price").toString().toInt() + it.get("delCharge").toString().toInt()
                                Log.d("Total Price", currVal["quantity"].toString())
                                Log.d("Total Price", it.get("price").toString())
                                Log.d("Total Price - 2", (currVal["quantity"].toString().toInt()*it.get("price").toString().toInt()).toString())
                                binding.totalItemsValue.text = items.size.toString()
                                binding.totalCostValue.text = "\u20B9" + totalCartPrice.toString()
                            })
                        Log.d("Total Price - 3", key)
                    }

                    if (isOpened) {
                        binding.totalItemsValue.text = items.size.toString()
                        binding.totalCostValue.text = "\u20B9" + totalCartPrice.toString()
                    }


                    val cartAdapter =
                        CartItemsAdapter(this@CartFragment, items, this@CartFragment)
                    binding.recyclerCart.adapter = cartAdapter
                    binding.recyclerCart.layoutManager = LinearLayoutManager(requireActivity().applicationContext)
                    binding.progressCart.visibility = View.GONE
                    binding.loadingTitleText.visibility = View.GONE
                  
                } else {
                    Toast.makeText(
                        requireActivity().applicationContext,
                        "Item Not Exist",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.progressCart.visibility = View.GONE
                    binding.loadingTitleText.visibility = View.GONE
                }
            }
        }


        cartRef.addValueEventListener(postListener)


        binding.buyAllBtn.setOnClickListener {
        }
    }

    override fun addToOrders(productId: String, quantity: Int, itemCost: Int, deliveryCost: Int) {
        Intent(requireActivity().applicationContext, RazorPayActivity::class.java).also {
            it.putExtra("productId", productId)
            it.putExtra("itemCost", itemCost.toString())
            it.putExtra("quantity", quantity.toString())
            it.putExtra("deliveryCost", deliveryCost.toString())
            startActivity(it)
        }
    }

}