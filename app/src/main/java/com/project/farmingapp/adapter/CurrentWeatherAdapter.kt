package com.project.farmingapp.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.project.farmingapp.R
import com.project.farmingapp.model.data.WeatherList
import java.util.*

class CurrentWeatherAdapter(val context: Context, val weatherrootdatas:List<WeatherList>):
    RecyclerView.Adapter<CurrentWeatherAdapter.CurrentWeatherViewHolder>() {
    class CurrentWeatherViewHolder(itemView: View): RecyclerView.ViewHolder(itemView) {
        val Ctemp: TextView = itemView.findViewById(R.id.temp)
        val Cwedesc: TextView = itemView.findViewById(R.id.desc)
        val Cwelogo: ImageView = itemView.findViewById(R.id.icon)
        val CminTemp: TextView = itemView.findViewById(R.id.minTemp)
        val CmaxTemp: TextView = itemView.findViewById(R.id.maxTemp)
        val Chumidity: TextView = itemView.findViewById(R.id.humidity)
        val CtodayTitle: TextView = itemView.findViewById(R.id.todayTitle)
        val container: ConstraintLayout = itemView.findViewById(R.id.currentWeatherContainer)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CurrentWeatherViewHolder {
        val view= LayoutInflater.from(context).inflate(R.layout.single_currentweather,parent,false)
        return CurrentWeatherViewHolder(view)
    }

    override fun getItemCount(): Int {
        return weatherrootdatas.size
    }

    override fun onBindViewHolder(holder: CurrentWeatherViewHolder, position: Int) {
        val weathernew =weatherrootdatas[position]
        holder.Ctemp.text = (weathernew.main.temp - 273.15).toInt().toString() + "\u2103"
        holder.Cwedesc.text = weathernew.weather[0].description.replaceFirstChar {
            if (it.isLowerWrapped()) it.titlecase(
                Locale.getDefault()
            ) else it.toString()
        }

        holder.CtodayTitle.text = "Today, " + weathernew.dt_txt.slice(10..15)


        Log.d("Something", weathernew.dt_txt.slice(10 until weathernew.dt_txt.length))

        holder.CminTemp.text = (weathernew.main.temp_min.toDouble() - 273.1).toInt().toString()+ "\u2103"
        holder.container.animation = AnimationUtils.loadAnimation(context, R.anim.fade_scale)

        holder.CmaxTemp.text = (weathernew.main.temp_max.toDouble() - 273.1).toInt().toString() + "\u2103"
        holder.Chumidity.text = weathernew.main.humidity.toString() + "%"
        val iconcode = weathernew.weather[0].icon
        val iconurl = "https://openweathermap.org/img/w/$iconcode.png"

        Glide.with(holder.itemView.context)
            .load(iconurl)
            .into(holder.Cwelogo)
    }

    private fun Char.isLowerWrapped(): Boolean = this.isLowerCase()
}