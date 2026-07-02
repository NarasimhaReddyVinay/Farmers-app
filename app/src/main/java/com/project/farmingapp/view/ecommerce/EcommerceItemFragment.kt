package com.project.farmingapp.view.ecommerce

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.*
import androidx.fragment.app.Fragment
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentTransaction
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.project.farmingapp.R
import com.project.farmingapp.adapter.AttributesNormalAdapter
import com.project.farmingapp.adapter.AttributesSelectionAdapter
import com.project.farmingapp.databinding.FragmentEcommerceItemBinding
import com.project.farmingapp.model.data.CartItem
import com.project.farmingapp.utilities.CellClickListener
import com.project.farmingapp.viewmodel.EcommViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [EcommerceItemFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class EcommerceItemFragment : Fragment(), CellClickListener {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private lateinit var viewmodel: EcommViewModel
    private var param2: String? = null
    private var currentItemId: Any?= null
    lateinit var realtimeDatabase: FirebaseDatabase
    lateinit var firebaseAuth: FirebaseAuth
    val sdf = SimpleDateFormat("dd/M/yyyy hh:mm:ss", Locale.getDefault())
    private var _binding: FragmentEcommerceItemBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
        viewmodel = ViewModelProviders.of(requireActivity())
            .get<EcommViewModel>(EcommViewModel::class.java)
        Toast.makeText(requireActivity().applicationContext, "Something" + tag, Toast.LENGTH_SHORT).show()

        realtimeDatabase = FirebaseDatabase.getInstance()
        firebaseAuth = FirebaseAuth.getInstance()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEcommerceItemBinding.inflate(inflater, container, false)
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
         * @return A new instance of fragment EcommItemFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            EcommerceItemFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        @Suppress("DEPRECATION")
        setHasOptionsMenu(true)

        (activity as AppCompatActivity).supportActionBar?.title = "E-Commerce"
        binding.loadingText.text = "Loading..."


        val color1Params = binding.color1.layoutParams
        val color2Params = binding.color2.layoutParams
        val color3Params = binding.color3.layoutParams
        val color4Params = binding.color4.layoutParams

        val density = resources.displayMetrics.density
        color1Params.width = (density * 40).toInt()
        color1Params.height = (density * 35).toInt()
        binding.color1.layoutParams = color1Params

        binding.color1.setOnClickListener {
            color1Params.width = (density * 40).toInt()
            color1Params.height = (density * 35).toInt()
            binding.color1.layoutParams = color1Params

            color3Params.width = (density * 30).toInt()
            color3Params.height = (density * 25).toInt()
            binding.color3.layoutParams = color3Params

            color4Params.width = (density * 30).toInt()
            color4Params.height = (density * 25).toInt()
            binding.color4.layoutParams = color4Params

            color2Params.width = (density * 30).toInt()
            color2Params.height = (density * 25).toInt()
            binding.color2.layoutParams = color2Params
        }

        binding.color2.setOnClickListener {
            color1Params.width = (density * 30).toInt()
            color1Params.height = (density * 25).toInt()
            binding.color1.layoutParams = color1Params

            color3Params.width = (density * 30).toInt()
            color3Params.height = (density * 25).toInt()
            binding.color3.layoutParams = color3Params

            color4Params.width = (density * 30).toInt()
            color4Params.height = (density * 25).toInt()
            binding.color4.layoutParams = color4Params

            color2Params.width = (density * 40).toInt()
            color2Params.height = (density * 35).toInt()
            binding.color2.layoutParams = color2Params

        }

        binding.increaseQtyBtn.setOnClickListener {
            binding.quantityCountEcomm.text = (binding.quantityCountEcomm.text.toString().toInt() + 1).toString()
        }

        binding.decreaseQtyBtn.setOnClickListener {
            if(binding.quantityCountEcomm.text.toString().toInt() != 1){
                binding.quantityCountEcomm.text = (binding.quantityCountEcomm.text.toString().toInt() - 1).toString()
            }
        }


        val allData = viewmodel.ecommLiveData.value
        val allDataLength = allData!!.size

        for (a in 0 until allDataLength){
            if(allData[a].id == this.tag){

                val specificData = allData[a]

                currentItemId = specificData.id!!

                binding.productTitle.text = specificData.getString("title")
                binding.productShortDescription.text = specificData.getString("shortDesc")
                binding.productPrice.text =  "₹"  + specificData.getString("price")
                binding.productLongDesc.text = specificData.getString("longDesc")
                binding.howToUseText.text = specificData.getString("howtouse")
                binding.deliverycost.text = specificData.getString("delCharge")
                binding.Rating.rating = specificData.get("rating").toString().toFloat()
                @Suppress("UNCHECKED_CAST")
                val attributes = specificData.get("attributes") as Map<String, Any>


                if(attributes.contains("Color")){
                    binding.colorLinear.visibility = View.VISIBLE
                    binding.colorTitle.visibility = View.VISIBLE

                } else{
                    binding.colorLinear.visibility = View.GONE
                    binding.colorTitle.visibility = View.GONE
                }

                val allSelectionAttributes = mutableListOf<MutableMap<String, Any>>()
                val allNormalAttributes = mutableListOf<MutableMap<String, Any>>()
                for((key, value) in attributes){
                    val selectionMap = mutableMapOf<String, Any>()
                    val normalMap = mutableMapOf<String, Any>()

                    if(value is ArrayList<*> && key.toString()!="Color"){
                        selectionMap[key] = value
                        allSelectionAttributes.add(selectionMap)
                    }

                    if(value is String){
                        normalMap[key] = value
                        allNormalAttributes.add(normalMap)
                    }

                }

                val adapter = AttributesSelectionAdapter(requireActivity().applicationContext, allSelectionAttributes, this)
                binding.recyclerSelectionAttributes.adapter = adapter
                binding.recyclerSelectionAttributes.layoutManager = LinearLayoutManager(requireActivity().applicationContext)

                val adapter2 = AttributesNormalAdapter(requireActivity().applicationContext, allNormalAttributes)
                binding.recyclerNormalAttributes.adapter = adapter2
                binding.recyclerNormalAttributes.layoutManager = LinearLayoutManager(requireActivity().applicationContext)

                binding.progressEcommItem.visibility = View.GONE
                binding.loadingText.visibility = View.GONE

/*
                val allImages = specificData.get("imageUrl") as List<String>
                for (a in allImages){
                    posters.add(RemoteImage("${a}"))
                }
                poster_slider.setPosters(posters)
*/
            }
        }

        binding.addToCart.setOnClickListener {
            binding.addToCart.isClickable = false
            binding.progressEcommItem.visibility = View.VISIBLE
            binding.loadingText.text = "Adding to Cart..."
            binding.loadingText.visibility = View.GONE
            val realtimeRef = realtimeDatabase.getReference("${firebaseAuth.currentUser!!.uid}").child("cart").child("${currentItemId}")

            val currentDateTime = sdf.format(Date())
            realtimeRef.setValue(CartItem(binding.quantityCountEcomm.text.toString().toInt(), currentDateTime.toString()))
                .addOnCompleteListener {
                    Toast.makeText(requireActivity().applicationContext, "Item Added", Toast.LENGTH_SHORT).show()
                    binding.progressEcommItem.visibility = View.GONE
                    binding.loadingText.visibility = View.GONE
                    binding.addToCart.isClickable = true

                }.addOnFailureListener {
                    Toast.makeText(requireActivity().applicationContext, "Please Try Again!", Toast.LENGTH_SHORT).show()
                    binding.progressEcommItem.visibility = View.GONE
                    binding.loadingText.visibility = View.GONE
                    binding.addToCart.isClickable = true
                }

        }

        binding.buynow.setOnClickListener {
            val productPriceText = binding.productPrice.text.toString().split("₹") as ArrayList<String>

            Intent(requireActivity().applicationContext, RazorPayActivity::class.java).also {
                it.putExtra("productId",currentItemId.toString())
                it.putExtra("itemCost",productPriceText[1])
                it.putExtra("quantity", binding.quantityCountEcomm.text.toString())
                it.putExtra("deliveryCost", binding.deliverycost.text.toString())
                startActivity(it)
            }

        }
    }

    override fun onCellClickListener(name: String) {
        val selectionAttributeAllData = name.split(" ") as List<Any>

        Log.d("EcommItem", selectionAttributeAllData[0].toString())
        Log.d("EcommItem", selectionAttributeAllData[1].toString())
    }

    @Deprecated("Deprecated in Java")
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        @Suppress("DEPRECATION")
        super.onCreateOptionsMenu(menu, inflater)
        inflater.inflate(R.menu.cart_menu, menu)
    }

    @Deprecated("Deprecated in Java")
    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        when (item.itemId){
            R.id.cart_item -> {
                val cartFragment = CartFragment()
                requireActivity().supportFragmentManager
                    .beginTransaction()
                    .replace(R.id.frame_layout, cartFragment)
                    .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                    .setReorderingAllowed(true)
                    .addToBackStack("cart")
                    .commit()
            }
        }
        @Suppress("DEPRECATION")
        return super.onOptionsItemSelected(item)
    }
}