package aragon.unam.mx.appfinal

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

//Entidad que representa un registro financiero dentro de la aplicación.
data class Gasto(
    var id: String? = null,
    val concepto: String? = null,
    val monto: Double? = null,
    @ServerTimestamp
    val fecha: Date? = null
){
    // Constructor sin argumentos requerido por Firestore
    constructor() : this(null, null, null, null)
}