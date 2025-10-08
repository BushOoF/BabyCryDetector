package uz.klab.android

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database

class MainActivity : AppCompatActivity() {

    lateinit var tvStatus: TextView
    lateinit var imageView: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        imageView = findViewById(R.id.imageView)
        tvStatus = findViewById(R.id.tvStatus)

        val tvTemp = findViewById<TextView>(R.id.tvTemp)
        val tvHum = findViewById<TextView>(R.id.tvHum)
        val tvPres = findViewById<TextView>(R.id.tvPres)
        val tvGas = findViewById<TextView>(R.id.tvGas)

        // listen for changes on "sensor_data"
        val database = Firebase.database.reference
        var isFirstTime = true
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // This is called every time the data at "message" changes
                val hum = snapshot.child("hum").getValue(Double::class.java) ?: 0.0
                tvHum.text = "Humidity: ${"%.2f".format(hum)} %"

                val gas = snapshot.child("gas").getValue(Double::class.java) ?: 0.0
                tvGas.text = "Gas: ${"%.2f".format(gas)} ohm"

                val pres = snapshot.child("pres").getValue(Double::class.java) ?: 0.0
                tvPres.text = "Pressure: ${"%.2f".format(pres)} hPa"

                val temp = snapshot.child("temp").getValue(Double::class.java) ?: 0.0
                tvTemp.text = "Temp: ${"%.2f".format(temp)} °C"

                val isCrying = snapshot.child("cry").getValue(String::class.java) ?: "notcrying"
                if (!isFirstTime && isCrying == "yes") {
                    showCrying()
                }
                isFirstTime = false
            }

            override fun onCancelled(error: DatabaseError) {
                // nothing to do here
            }
        })
    }

    fun showCrying() {
        imageView.setImageResource(R.drawable.baby_crying)
        tvStatus.text = getString(R.string.baby_crying)
        object : CountDownTimer (10_000, 1_000) {
            override fun onTick(millisUntilFinished: Long) {
                // nothing
            }
            override fun onFinish() {
                hideCrying()
            }
        }.start()
    }

    fun hideCrying() {
        imageView.setImageResource(R.drawable.baby_sleeping)
        tvStatus.text = getString(R.string.baby_sleeping)
    }
}