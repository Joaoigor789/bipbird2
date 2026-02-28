package joaoigor.hosting.bipbird

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.Slider
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textview.MaterialTextView

class ConfigSales : AppCompatActivity() {

    private lateinit var switchSensibilidade: SwitchMaterial
    private lateinit var switchChiado: SwitchMaterial
    private lateinit var sliderFrequencia: Slider
    private lateinit var txtFrequencia: MaterialTextView
    private lateinit var btnResetContador: MaterialButton
    private lateinit var btnTesteAssovio: MaterialButton

    // Variáveis de configuração compartilhadas
    companion object {
        var sensibilidadeAlta: Boolean = false
        var ignorarChiado: Boolean = true
        var frequenciaAssovio: Int = 2000
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_config_sales)

        // Referências do layout
        switchSensibilidade = findViewById(R.id.switchSensibilidade)
        switchChiado = findViewById(R.id.switchChiado)
        sliderFrequencia = findViewById(R.id.sliderFrequencia)
        txtFrequencia = findViewById(R.id.txtFrequencia)
        btnResetContador = findViewById(R.id.btnResetContador)
        btnTesteAssovio = findViewById(R.id.btnTesteAssovio)

        // Inicializa os valores
        switchSensibilidade.isChecked = sensibilidadeAlta
        switchChiado.isChecked = ignorarChiado
        sliderFrequencia.value = frequenciaAssovio.toFloat()
        txtFrequencia.text = "Faixa de Frequência: ${frequenciaAssovio}Hz"

        // Eventos
        switchSensibilidade.setOnCheckedChangeListener { _, isChecked ->
            sensibilidadeAlta = isChecked
            val msg = if (isChecked) "Sensibilidade alta ativada" else "Sensibilidade normal"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        switchChiado.setOnCheckedChangeListener { _, isChecked ->
            ignorarChiado = isChecked
            val msg = if (isChecked) "Ignorar chiados ativado" else "Ignorar chiados desativado"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        sliderFrequencia.addOnChangeListener { _, value, _ ->
            frequenciaAssovio = value.toInt()
            txtFrequencia.text = "Faixa de Frequência: ${frequenciaAssovio}Hz"
        }

        btnResetContador.setOnClickListener {
            Toast.makeText(this, "Contador de bips resetado", Toast.LENGTH_SHORT).show()
            MainActivity.contadorGlobal = 0
        }

        btnTesteAssovio.setOnClickListener {
            Toast.makeText(this, "Teste de assovio iniciado!", Toast.LENGTH_SHORT).show()
            // Aqui você poderia chamar uma função de teste do detector de assovio
        }
    }
}