package com.project.farmingapp.view.articles

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.RotateAnimation
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.bumptech.glide.Glide
import com.project.farmingapp.R
import com.project.farmingapp.utilities.hide
import com.project.farmingapp.utilities.show
import com.project.farmingapp.viewmodel.ArticleListener
import com.project.farmingapp.viewmodel.ArticleViewModel
import com.project.farmingapp.databinding.FragmentFruitsBinding

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [FruitsFragment.newInstance] factory method to
 * create an instance of this fragment.
 */

class FruitsFragment : Fragment(), ArticleListener {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private lateinit var viewModel: ArticleViewModel
    private var param2: String? = null
    private var param3: String? = null
    private var _binding: FragmentFruitsBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
            param3 = it.getString("name")
        }

        viewModel = ViewModelProviders.of(requireActivity())
            .get<ArticleViewModel>(ArticleViewModel::class.java)

        Log.d("I'm called 2", viewModel.message3.value.toString())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFruitsBinding.inflate(inflater, container, false)

        viewModel.message1.observe(viewLifecycleOwner, Observer {
            binding.progressArticle.show()

            @Suppress("UNCHECKED_CAST")
            val attributes: Map<String, String> = it.get("attributes") as Map<String, String>
            val desc = it.get("description").toString()

            Log.d("I'm Called", "Yes")
            @Suppress("UNCHECKED_CAST")
            val diseases: List<String> = it.get("diseases") as List<String>

            Log.d("Diseases2", it.get("diseases").toString())
            binding.tempTextFruitFragArt.text = attributes["Temperature"]
            binding.monthTextFruitFragArt.text = attributes["Time"]

            binding.titleTextFruitFragArt.text = it.get("title").toString()
            binding.descTextValueFruitFragArt.text = desc
            binding.processTextValueFruitFragArt.text = it.get("process").toString()
            binding.soilTextValueFruitFragArt.text = it.get("soil").toString()
            binding.stateTextValueFruitFragArt.text = it.get("state").toString()

            @Suppress("UNCHECKED_CAST")
            val images: List<String> = it.get("images") as List<String>
            Glide.with(this)
                .load(images[0])
                .into(binding.imageFruitFragArt)

            binding.attr1ValueFruitFragArt.text = attributes["Weight"]
            binding.attr2ValueFruitFragArt.text = attributes["Vitamins"]
            binding.attr3ValueFruitFragArt.text = attributes["Tree Height"]
            binding.attr4ValueFruitFragArt.text = attributes["growthTime"]

            val diseaseBuilder = StringBuilder()
            for (i in diseases.indices) {
                diseaseBuilder.append("${i + 1}. ${diseases[i]}\n")
            }
            binding.diseaseTextValueFruitFragArt.text = diseaseBuilder.toString()
            binding.progressArticle.hide()
        })

        // Inflate the layout for this fragment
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
         * @return A new instance of fragment FruitsFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            FruitsFragment().apply {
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
        (activity as AppCompatActivity).supportActionBar?.title = "Articles"

        var toggleState = 0


        binding.descToggleBtnFruitFragArt.setOnClickListener {

            if (toggleState == 0) {
                binding.descTextValueFruitFragArt.maxLines = Integer.MAX_VALUE
                toggleState = 1

                val rotateAnim = RotateAnimation(
                    0.0f, 180f,
                    RotateAnimation.RELATIVE_TO_SELF, 0.5f,
                    RotateAnimation.RELATIVE_TO_SELF, 0.5f
                )
                rotateAnim.duration = 2
                rotateAnim.fillAfter = true
                binding.descToggleBtnFruitFragArt.startAnimation(rotateAnim)
            } else if (toggleState == 1) {
                binding.descTextValueFruitFragArt.maxLines = 3
                toggleState = 0
                val rotateAnim = RotateAnimation(
                    180f, 0f,
                    RotateAnimation.RELATIVE_TO_SELF, 0.5f,
                    RotateAnimation.RELATIVE_TO_SELF, 0.5f
                )
                rotateAnim.duration = 2
                rotateAnim.fillAfter = true
                binding.descToggleBtnFruitFragArt.startAnimation(rotateAnim)

            }
        }


        // New
        val newData = viewModel.message3.value

        if (newData != null) {
            Log.d("New data length", newData.size.toString())
            val newDataLength = newData.size

            for (a in 0 until newDataLength) {
                if (newData[a].data?.get("title") == this.tag) {


                    val data = newData[a].data

                    @Suppress("UNCHECKED_CAST")
                    val attributes: Map<String, String> =
                        data?.get("attributes") as Map<String, String>
                    val desc = data["description"].toString()
                    @Suppress("UNCHECKED_CAST")
                    val diseases: List<String> = data["diseases"] as List<String>

                    Log.d("I'm Called3", attributes["Temperature"] ?: "")
                    Log.d("I'm Called", "Yes")
                    Log.d("Diseases2", data["diseases"].toString())

                    binding.tempTextFruitFragArt.text = attributes["Temperature"]
                    binding.monthTextFruitFragArt.text = attributes["Time"]

                    binding.titleTextFruitFragArt.text = data["title"].toString()
                    binding.descTextValueFruitFragArt.text = desc
                    binding.processTextValueFruitFragArt.text = data["process"].toString()
                    binding.soilTextValueFruitFragArt.text = data["soil"].toString()
                    binding.stateTextValueFruitFragArt.text = data["state"].toString()

                    @Suppress("UNCHECKED_CAST")
                    val images: List<String> = data["images"] as List<String>
                    Glide.with(this)
                        .load(images[0])
                        .into(binding.imageFruitFragArt)

                    binding.attr1ValueFruitFragArt.text = attributes["Weight"]
                    binding.attr2ValueFruitFragArt.text = attributes["Vitamins"]
                    binding.attr3ValueFruitFragArt.text = attributes["Tree Height"]
                    binding.attr4ValueFruitFragArt.text = attributes["growthTime"]

                    val diseaseBuilder = StringBuilder()
                    for (i in diseases.indices) {
                        diseaseBuilder.append("${i + 1}. ${diseases[i]}\n")
                    }
                    binding.diseaseTextValueFruitFragArt.text = diseaseBuilder.toString()
                    binding.progressArticle.hide()
                }
            }
        }

    }

    override fun onStarted() {
    }

    override fun onSuccess(authRepo: LiveData<String>) {
        authRepo.observe(viewLifecycleOwner, Observer {
            Log.d("Fruit", "Success")
        })
    }

    override fun onFailure(message: String) {
    }
}