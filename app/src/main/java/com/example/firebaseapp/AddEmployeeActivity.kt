package com.example.firebaseapp

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.firebaseapp.databinding.ActivityAddEmployeeBinding
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import org.valiktor.ConstraintViolationException
import org.valiktor.i18n.mapToMessage
import java.util.Locale

class AddEmployeeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEmployeeBinding
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEmployeeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbRef = FirebaseDatabase.getInstance().getReference("Employees")

        binding.btnSave.setOnClickListener {
            saveEmployeeData()
        }
    }

    private fun saveEmployeeData() {
        val empName = binding.etName.text.toString().trim()
        val empEmail = binding.etEmail.text.toString().trim()
        val empAge = binding.etAge.text.toString().trim()
        val empSalary = binding.etSalary.text.toString().trim()

        var error = false
        if (empName.isEmpty()) {
            binding.etName.error = "Nama tidak boleh kosong!"
            error = true
        }
        if (empEmail.isEmpty()) {
            binding.etEmail.error = "Email tidak boleh kosong!"
            error = true
        }
        if (empAge.isEmpty()) {
            binding.etAge.error = "Umur tidak boleh kosong!"
            error = true
        }
        if (empSalary.isEmpty()) {
            binding.etSalary.error = "Pendapatan tidak boleh kosong!"
            error = true
        }

        if (error) return

        var intAge: Int
        var longSalary: Long
        try {
            intAge = empAge.toInt()
            longSalary = empSalary.toLong()
        } catch (_: NumberFormatException) {
            Toast.makeText(this, "Inputan umur atau pendapatan salah!", Toast.LENGTH_SHORT).show()
            return
        }

        val empID = dbRef.push().key!!
        val employee: EmployeeModel

        try {
            employee = EmployeeModel(empID, empName, empEmail, intAge, longSalary)
        } catch (ex: ConstraintViolationException) {
            val message = ex.constraintViolations
                .mapToMessage(baseName = "messages", locale = Locale.ENGLISH)
                .joinToString("\n") { violation ->
                    "${violation.property}: ${violation.message}"
                }
            showFullTextToast(this, message)
            return
        }

        // Tampilkan pesan proses menyimpan
        Toast.makeText(this, "Menyimpan data ke Firebase...", Toast.LENGTH_SHORT).show()

        dbRef.child(empID).setValue(employee)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Data inserted succesfully", Toast.LENGTH_SHORT).show()
                    binding.etName.text.clear()
                    binding.etEmail.text.clear()
                    binding.etAge.text.clear()
                    binding.etSalary.text.clear()
                } else {
                    Toast.makeText(this, "Gagal: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
            .addOnFailureListener { err ->
                Toast.makeText(this, "Error : ${err.message}", Toast.LENGTH_LONG).show()
            }
    }

    fun showFullTextToast(context: Context, message: String) {
        // Inflate the custom layout
        val inflater = LayoutInflater.from(context)
        val toastView: View = inflater.inflate(R.layout.custom_toast, null)

        // Set the text
        val toastText = toastView.findViewById<TextView>(R.id.toast_text)
        toastText.text = message

        // Create and show the Toast
        val toast = Toast(context)
        toast.view = toastView
        toast.duration = Toast.LENGTH_LONG  // Use LENGTH_LONG (3.5s) for longer texts
        toast.show()

        // Fallback untuk Android 11+ (API 30+) agar notifikasi validasi selalu tampil di layar
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }
}
