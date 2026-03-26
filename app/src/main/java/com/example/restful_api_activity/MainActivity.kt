package com.example.restful_api_activity

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
            val buttonFetch = findViewById<Button>(R.id.btnGetJoke)
            val txtDisplayJoke = findViewById<TextView>(R.id.txtDisplayJoke)

            buttonFetch.setOnClickListener {
                CoroutineScope(Dispatchers.IO).launch {
                    val connection = (URL("https://icanhazdadjoke.com/") // change url for api
                        .openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 10_000
                        readTimeout = 10_000
                        setRequestProperty("Accept","application/json") // set accept header

                    }
                    val joke = if (connection.responseCode == 200) {
                        val text = connection.inputStream.bufferedReader().use { it.readText() }
                        JSONObject(text).getString("joke") // change 'value' to joke
                    } else {
                        "Error: ${connection.responseCode}"
                    }
                    connection.disconnect()

                    withContext(Dispatchers.Main) {
                        txtDisplayJoke.text = joke
                }
            }
        }
    }
}