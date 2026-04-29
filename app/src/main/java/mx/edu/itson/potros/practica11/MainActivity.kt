package mx.edu.itson.potros.practica11

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.tasks.Task
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var txtid: EditText;
    private lateinit var txtnom: EditText;
    private lateinit var btnbus: Button;
    private lateinit var btnmod: Button;
    private lateinit var btnreg: Button;
    private lateinit var btneli: Button;
    private lateinit var lvDatos: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtid   = findViewById(R.id.txtid);
        txtnom  = findViewById(R.id.txtnom);
        btnbus  = findViewById(R.id.btnbus);
        btnmod  = findViewById(R.id.btnmod);
        btnreg  = findViewById(R.id.btnreg);
        btneli  = findViewById(R.id.btneli);
        lvDatos = findViewById(R.id.lvDatos);

        botonBuscar();
        botonModificar();
        botonRegistrar();
        botonEliminar();
        listarLuchadores();
    }

    private fun botonRegistrar() {
        btnreg.setOnClickListener {
            if (txtid.text.toString().trim().isEmpty() || txtnom.text.toString().trim().isEmpty()) {
                ocultarTeclado()
                Toast.makeText(this, "Complete Los Campos Faltantes!!", Toast.LENGTH_SHORT).show()
            } else {
                val id = txtid.text.toString().toInt()
                val nom = txtnom.text.toString().trim()
                val aux = id.toString()

                val db = FirebaseDatabase.getInstance()
                val dbref = db.getReference(Luchador::class.java.simpleName)

                dbref.addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {

                        var resId = false
                        for (x in snapshot.children) {
                            if (x.child("id").value.toString().equals(aux, ignoreCase = true)) {
                                resId = true
                                ocultarTeclado()
                                Toast.makeText(this@MainActivity, "Error. El ID ($aux) Ya Existe!!", Toast.LENGTH_SHORT).show()
                                break
                            }
                        }

                        var resNom = false
                        for (x in snapshot.children) {
                            if (x.child("nombre").value.toString().equals(nom, ignoreCase = true)) {
                                resNom = true
                                ocultarTeclado()
                                Toast.makeText(this@MainActivity, "Error. El Nombre ($nom) Ya Existe!!", Toast.LENGTH_SHORT).show()
                                break
                            }
                        }

                        if (!resId && !resNom) {
                            val luc = Luchador(id, nom)
                            dbref.push().setValue(luc)
                            ocultarTeclado()
                            Toast.makeText(this@MainActivity, "Luchador Registrado Correctamente!!", Toast.LENGTH_SHORT).show()
                            txtid.setText("")
                            txtnom.setText("")
                            txtid.requestFocus()
                        }

                    }

                    override fun onCancelled(error: DatabaseError) {}
                })
            }
        }
    }


    private fun listarLuchadores() {
        val db = FirebaseDatabase.getInstance()
        val dbref = db.getReference(Luchador::class.java.simpleName)

        val lisluc = ArrayList<Luchador>()
        val ada = ArrayAdapter(this, android.R.layout.simple_list_item_1, lisluc)
        lvDatos.adapter = ada

        dbref.addChildEventListener(object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val luc = snapshot.getValue(Luchador::class.java)
                lisluc.add(luc!!)
                ada.notifyDataSetChanged()
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                ada.notifyDataSetChanged()
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        })

        lvDatos.setOnItemClickListener { _, _, position, _ ->
            val luc = lisluc[position]
            AlertDialog.Builder(this@MainActivity)
                .setCancelable(true)
                .setTitle("Luchador Seleccionado")
                .setMessage("ID : ${luc.getId()}\n\nNOMBRE : ${luc.getNombre()}")
                .show()
        }
    }


    private fun botonBuscar() {
        btnbus.setOnClickListener {
            if (txtid.text.toString().trim().isEmpty()) {
                ocultarTeclado()
                Toast.makeText(this, "Indique El Id del Luchador a Buscar!!", Toast.LENGTH_SHORT).show()
                txtid.setText("")
                txtid.requestFocus()
            } else {
                val id = txtid.text.toString().toInt()
                val aux = id.toString()

                val db = FirebaseDatabase.getInstance()
                val dbref = db.getReference(Luchador::class.java.simpleName)

                dbref.addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        var res = false
                        for (x in snapshot.children) {
                            if (x.child("id").value.toString().equals(aux, ignoreCase = true)) {
                                res = true
                                ocultarTeclado()
                                txtnom.setText(x.child("nombre").value.toString())
                                break
                            }
                        }

                        if (!res) {
                            ocultarTeclado()
                            Toast.makeText(this@MainActivity, "Error. Id ($aux) No Encontrado!!", Toast.LENGTH_SHORT).show()
                            txtid.setText("")
                            txtnom.setText("")
                            txtid.requestFocus()
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })
            }
        }
    }


    private fun botonModificar() {
        btnmod.setOnClickListener {
            if (txtid.text.toString().trim().isEmpty() || txtnom.text.toString().trim().isEmpty()) {
                ocultarTeclado()
                Toast.makeText(this, "Complete Los Campos Para Continuar!!!!", Toast.LENGTH_SHORT).show()
                txtid.setText("")
                txtnom.setText("")
                txtid.requestFocus()
            } else {
                val id = txtid.text.toString().toInt()
                val nom = txtnom.text.toString()
                val aux = id.toString()

                val db = FirebaseDatabase.getInstance()
                val dbref = db.getReference(Luchador::class.java.simpleName)

                dbref.addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        var res = false
                        var xEncontrado: DataSnapshot? = null
                        for (x in snapshot.children) {
                            if (x.child("id").value.toString().equals(aux, ignoreCase = true)) {
                                res = true
                                xEncontrado = x
                                break
                            }
                        }

                        var res2 = false
                        for (x in snapshot.children) {
                            if (x.child("nombre").value.toString().equals(nom, ignoreCase = true)) {
                                res2 = true
                                break
                            }
                        }

                        if (!res) {
                            ocultarTeclado()
                            Toast.makeText(this@MainActivity, "Error. ID ($aux) No Encontrado. Imposible Modificar Nombre!!", Toast.LENGTH_SHORT).show()
                            txtid.setText("")
                            txtnom.setText("")
                            txtid.requestFocus()
                        } else if (res2) {
                            ocultarTeclado()
                            Toast.makeText(this@MainActivity, "Error. El Nombre ($nom) Ya Existe. \nImposible Modificar!!", Toast.LENGTH_SHORT).show()
                            txtid.setText("")
                            txtnom.setText("")
                            txtid.requestFocus()
                        } else {
                            ocultarTeclado()
                            xEncontrado!!.ref.child("nombre").setValue(nom)
                            txtid.setText("")
                            txtnom.setText("")
                            listarLuchadores()
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })
            }
        }
    }


    private fun botonEliminar() {
        btneli.setOnClickListener {
            if (txtid.text.toString().trim().isEmpty()) {
                ocultarTeclado()
                Toast.makeText(this, "Indique El Id Para Eliminar!!", Toast.LENGTH_SHORT).show()
                txtid.setText("")
                txtid.requestFocus()
            } else {
                val id = txtid.text.toString().toInt()
                val aux = id.toString()

                val db = FirebaseDatabase.getInstance()
                val dbref = db.getReference(Luchador::class.java.simpleName)

                dbref.addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        var res = false
                        for (x in snapshot.children) {
                            if (x.child("id").value.toString().equals(aux, ignoreCase = true)) {
                                res = true

                                AlertDialog.Builder(this@MainActivity)
                                    .setTitle("Pregunta")
                                    .setMessage("¿Está Seguro(a) De Querer Eliminar El Registro ($aux)?")
                                    .setCancelable(false)
                                    .setNegativeButton("Cancelar") { _, _ -> }
                                    .setPositiveButton("Aceptar") { _, _ ->
                                        x.ref.removeValue()
                                        listarLuchadores()
                                        ocultarTeclado()
                                        Toast.makeText(this@MainActivity, "Registro ($aux) Eliminado Correctamente!!", Toast.LENGTH_SHORT).show()
                                        txtid.setText("")
                                        txtnom.setText("")
                                        txtid.requestFocus()
                                    }
                                    .show()
                                break
                            }
                        }

                        if (!res) {
                            ocultarTeclado()
                            Toast.makeText(this@MainActivity, "Error. Id ($aux) No Encontrado. \nImposible Eliminar!!", Toast.LENGTH_SHORT).show()
                            txtid.setText("")
                            txtnom.setText("")
                            txtid.requestFocus()
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })
            }
        }
    }

    private fun ocultarTeclado() {
        val view: View? = currentFocus
        if (view != null) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }
}