package com.odniwr.colorstudy

import android.content.Context
import android.graphics.Color
import org.json.JSONArray

data class ColorStudy(
    val date: String,
    val fbid: String,
    val title: String,
    val colors: Array<IntArray>
)

object ColorStudyRepo {

    private var studies: List<ColorStudy>? = null

    fun load(context: Context): List<ColorStudy> {
        studies?.let { return it }

        val json = context.assets.open("od_niwr.json").bufferedReader().readText()
        val array = JSONArray(json)
        val result = ArrayList<ColorStudy>(array.length())

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val dataArray = obj.getJSONArray("data")
            val colors = Array(dataArray.length()) { row ->
                val rowArray = dataArray.getJSONArray(row)
                IntArray(rowArray.length()) { col ->
                    Color.parseColor(rowArray.getString(col))
                }
            }
            result.add(
                ColorStudy(
                    date = obj.getString("date"),
                    fbid = obj.getString("fbid"),
                    title = obj.getString("title"),
                    colors = colors
                )
            )
        }

        studies = result
        return result
    }

    fun random(context: Context): ColorStudy {
        val list = load(context)
        return list.random()
    }

    fun forDate(context: Context, date: String): ColorStudy? {
        return load(context).find { it.date.startsWith(date) }
    }
}
