package aragon.unam.mx.appfinal

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class MainActivity : AppCompatActivity() {

    // Declaración de componentes de UI y Base de Datos
    private lateinit var etConcepto: EditText
    private lateinit var etMonto: EditText
    private lateinit var btnGuardar: Button
    private lateinit var rvGastos: RecyclerView

    // Lista mutable que mantendrá los datos en memoria local
    private val listaGastos = mutableListOf<Gasto>()
    private lateinit var adapter: GastoAdapter

    // Instancia de Firestore (Singleton proporcionado por la SDK)
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Inicialización de Vistas (Binding manual)
        inicializarVistas()

        // 2. Configuración del RecyclerView
        configurarRecyclerView()

        // 3. Configuración del Listener para el botón de guardar
        btnGuardar.setOnClickListener {
            guardarDatosEnNube()
        }

        // 4. Suscripción a cambios en tiempo real en la base de datos
        escucharCambiosEnFirestore()
    }
    //Función para borrar
    private fun borrarGasto(gasto: Gasto) {
        if (gasto.id.isNullOrEmpty()) {
            Toast.makeText(this, "ID de gasto inválido", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("gastos").document(gasto.id!!)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Gasto eliminado", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al borrar", Toast.LENGTH_SHORT).show()
            }
    }
    //Función para inicializar vistas
    private fun inicializarVistas() {
        etConcepto = findViewById(R.id.etConcepto)
        etMonto = findViewById(R.id.etMonto)
        btnGuardar = findViewById(R.id.btnGuardar)
        rvGastos = findViewById(R.id.rvGastos)
    }

    private fun configurarRecyclerView() {
        rvGastos.layoutManager = LinearLayoutManager(this)

        adapter = GastoAdapter(listaGastos) { gastoABorrar ->
            borrarGasto(gastoABorrar)
        }

        rvGastos.adapter = adapter
    }
    //Función para guardar en firestore
    private fun guardarDatosEnNube() {
        val concepto = etConcepto.text.toString().trim()
        val montoString = etMonto.text.toString().trim()

        if (concepto.isEmpty() || montoString.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val monto = montoString.toDoubleOrNull()
        if (monto == null) {
            Toast.makeText(this, "Monto inválido. Ingrese un número.", Toast.LENGTH_SHORT).show()
            return
        }

        val nuevoGasto = Gasto(
            concepto = concepto,
            monto = monto
        )

        db.collection("gastos")
            .add(nuevoGasto)
            .addOnSuccessListener {
                Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()
                limpiarCampos()
            }
            .addOnFailureListener { e ->
                Log.e("FirestoreError", "Error al escribir documento", e)
                Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
            }
    }
    //Función para escuchar cambios en firestore
    private fun escucharCambiosEnFirestore() {
        db.collection("gastos")
            .orderBy("fecha", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("Firestore", "Error en la suscripción", e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    listaGastos.clear()
                    for (document in snapshots) {
                        try {
                            val gasto = document.toObject(Gasto::class.java)
                            gasto.id = document.id
                            listaGastos.add(gasto)
                        } catch (ex: Exception) {
                            Log.e("Firestore", "Error al convertir documento ${document.id}", ex)
                        }
                    }
                    adapter.notifyDataSetChanged()
                }
            }
    }
    //Función para limpiar campos
    private fun limpiarCampos() {
        etConcepto.text.clear()
        etMonto.text.clear()
        etConcepto.requestFocus()
    }
}