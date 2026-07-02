package com.project.farmingapp.view.weather

import android.os.Build
import android.os.Bundle

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.project.farmingapp.R
import com.project.farmingapp.adapter.CurrentWeatherAdapter
import com.project.farmingapp.adapter.WeatherAdapter
import com.project.farmingapp.databinding.FragmentWeatherBinding
import com.project.farmingapp.model.data.WeatherList
import com.project.farmingapp.viewmodel.WeatherListener
import com.project.farmingapp.viewmodel.WeatherViewModel


// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [WeatherFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class WeatherFragment : Fragment(), WeatherListener {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    lateinit var weatherAdapter: WeatherAdapter
    lateinit var currentWeatherAdapter: CurrentWeatherAdapter

    private lateinit var viewModel: WeatherViewModel
    private var _binding: FragmentWeatherBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }

        // init ViewModel
        viewModel = ViewModelProviders.of(requireActivity())
            .get<WeatherViewModel>(WeatherViewModel::class.java)

        val bundle = this.arguments
        if (bundle != null) {
            Log.d("WeatherFrag Bundle", bundle.getString("key") ?: "")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWeatherBinding.inflate(inflater, container, false)
        return binding.root
    }


    @RequiresApi(Build.VERSION_CODES.M)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        @Suppress("DEPRECATION")
        setHasOptionsMenu(true)
        (activity as AppCompatActivity).supportActionBar?.title = "Weather Forecast"

        val city = viewModel.getCoordinates().value
        if (city != null && city.size > 2) {
            binding.weatherCity.text = city[2]
        }
        val newWeatherData = viewModel.newDataTrial.value
        Log.d("New Data Weather Trial", newWeatherData.toString())

        if (newWeatherData != null && newWeatherData.list.isNotEmpty()) {
            val firstDate = newWeatherData.list[0].dt_txt.slice(8..9)
            var otherDates = firstDate
            var i = 1
            val data2 = mutableListOf<WeatherList>()

            while (otherDates == firstDate && i < newWeatherData.list.size) {
                data2.add(newWeatherData.list[i - 1])
                otherDates = newWeatherData.list[i].dt_txt.slice(8..9)
                i += 1
            }

            val data3 = mutableListOf<WeatherList>()
            for (a in i - 1 until newWeatherData.list.size.coerceAtMost(40)) {
                if (newWeatherData.list[a].dt_txt.slice(11..12) == "12") {
                    Log.d("Something date", newWeatherData.list[a].dt_txt)
                    data3.add(newWeatherData.list[a])
                }
            }

            weatherAdapter = WeatherAdapter(requireActivity().applicationContext, data3)
            currentWeatherAdapter = CurrentWeatherAdapter(requireActivity().applicationContext, data2)

            binding.rcylrWeather.adapter = weatherAdapter
            binding.rcylrWeather.layoutManager = LinearLayoutManager(requireActivity().applicationContext)

            binding.currentWeatherRcycl.adapter = currentWeatherAdapter
            binding.currentWeatherRcycl.layoutManager = LinearLayoutManager(requireActivity().applicationContext, LinearLayoutManager.HORIZONTAL, false)
        }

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
         * @return A new instance of fragment WeatherFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            WeatherFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onSuccess(authRepo: LiveData<String>) {
        authRepo.observe(viewLifecycleOwner, Observer {
            Log.d("Frag", authRepo.value.toString())
        })
    }
}
