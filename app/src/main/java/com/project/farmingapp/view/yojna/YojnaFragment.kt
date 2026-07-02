package com.project.farmingapp.view.yojna

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.bumptech.glide.Glide
import com.project.farmingapp.R
import com.project.farmingapp.viewmodel.YojnaViewModel
import com.project.farmingapp.databinding.FragmentYojnaBinding

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [YojnaFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class YojnaFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    lateinit var yojnaViewModel: YojnaViewModel
    private var _binding: FragmentYojnaBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
        val tagStr = this.tag.toString()
        Log.d("YojnaFragment", tagStr)

        yojnaViewModel =
            ViewModelProviders.of(requireActivity()).get<YojnaViewModel>(YojnaViewModel::class.java)

        yojnaViewModel.getYojna(tagStr)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentYojnaBinding.inflate(inflater, container, false)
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
         * @return A new instance of fragment YojnaFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            YojnaFragment().apply {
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
        (activity as AppCompatActivity).supportActionBar?.title = "Krishi Yojna"
        binding.progressYojna.visibility = View.VISIBLE

        yojnaViewModel.msg.observe(viewLifecycleOwner, Observer {
            binding.yojnaTitle.text = it.get("title").toString()
            binding.yojnaDesc.text = it.get("description").toString()
            binding.yojnaDate.text = it.get("launch").toString()
            binding.yojnaLaunchedBy.text = it.get("headedBy").toString()
            binding.yojnaBudget.text = it.get("budget").toString()
            @Suppress("UNCHECKED_CAST")
            val eligibility: ArrayList<String> = it.get("eligibility") as ArrayList<String>
            @Suppress("UNCHECKED_CAST")
            val documents: ArrayList<String> = it.get("documents") as ArrayList<String>
            @Suppress("UNCHECKED_CAST")
            val objectives: ArrayList<String> = it.get("objective") as ArrayList<String>

            val eligibilityBuilder = StringBuilder()
            val documentsBuilder = StringBuilder()
            val objectivesBuilder = StringBuilder()

            for (i in 0 until eligibility.size) {
                eligibilityBuilder.append("${i + 1}. ${eligibility[i]}\n")
            }
            binding.yojnaEligibility.text = eligibilityBuilder.toString()

            for (i in 0 until documents.size) {
                documentsBuilder.append("${i + 1}. ${documents[i]}\n")
            }
            binding.yojnaDocumentsRequired.text = documentsBuilder.toString()

            for (i in 0 until objectives.size) {
                objectivesBuilder.append("${i + 1}. ${objectives[i]}\n")
            }
            binding.yojnaObjectives.text = objectivesBuilder.toString()

            binding.yojnaWebsite.text = it.get("website").toString()
            Glide.with(this).load(it.get("image").toString()).into(binding.yojnaImage)
            binding.progressYojna.visibility = View.GONE
        })
    }
}