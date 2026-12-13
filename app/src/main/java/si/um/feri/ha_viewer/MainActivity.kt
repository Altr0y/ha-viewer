package si.um.feri.ha_viewer

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import si.um.feri.ha_viewer.databinding.ActivityMainBinding
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val adapter = EntityAdapter()
    private val prefs by lazy { getSharedPreferences("settings", MODE_PRIVATE) }
    private val classes = listOf("temperature", "humidity", "battery", "power")
    private var allEntities: List<HaEntity> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerView.adapter = adapter
        binding.etUrl.setText(prefs.getString("url", "").orEmpty().ifEmpty { BuildConfig.HA_URL })
        binding.etToken.setText(BuildConfig.HA_TOKEN)
        binding.spinnerClass.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, classes
        )
        binding.spinnerClass.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: View?, position: Int, id: Long
            ) {
                showFiltered()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.btnConnect.setOnClickListener { connect() }
    }

    private fun connect() {
        val url = binding.etUrl.text.toString().trim()
        val token = binding.etToken.text.toString().trim()
        if (url.isEmpty() || token.isEmpty()) {
            binding.tvSummary.text = getString(R.string.fill_fields)
            return
        }

        prefs.edit { putString("url", url) }
        binding.btnConnect.isEnabled = false
        binding.tvSummary.text = getString(R.string.connecting)

        thread {
            try {
                val result = HaClient.fetchStates(url, token)
                runOnUiThread {
                    allEntities = result
                    showFiltered()
                    binding.btnConnect.isEnabled = true
                }
            } catch (e: Exception) {
                runOnUiThread {
                    allEntities = emptyList()
                    adapter.submit(emptyList())
                    binding.tvSummary.text = e.message
                    binding.btnConnect.isEnabled = true
                }
            }
        }
    }

    private fun showFiltered() {
        if (allEntities.isEmpty()) return
        val selected = classes[binding.spinnerClass.selectedItemPosition]
        val filtered = allEntities
            .filter { it.entityId.startsWith("sensor.") && it.deviceClass == selected }
            .sortedBy { it.name }
        adapter.submit(filtered)
        binding.tvSummary.text = getString(
            R.string.summary_format, allEntities.size, filtered.size
        )
    }
}