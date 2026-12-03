package com.b2511510002.akademik

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.b2511510002.akademik.api.ApiConfig
import com.b2511510002.akademik.databinding.ActivityFormMahasiswaBinding
import com.b2511510002.akademik.model.MahasiswaRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response

class FormMahasiswaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormMahasiswaBinding
    private var editId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editId = intent.getStringExtra("EXTRA_ID")
        if (editId != null) {
            binding.tvFormTitle.text = "Edit Data Mahasiswa"
            binding.etNama.setText(intent.getStringExtra("EXTRA_NAMA"))
            binding.etNim.setText(intent.getStringExtra("EXTRA_NIM"))
            binding.btnSimpan.text = "UPDATE"
        }

        binding.btnSimpan.setOnClickListener {
            validasiDanSimpan()
        }
    }

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val raw = response.errorBody()?.string()
            if (raw.isNullOrEmpty()) return response.message()
            JSONObject(raw).optString("message", response.message())
        } catch (_: Exception) {
            response.message()
        }
    }

    private fun validasiDanSimpan() {
        val nama = binding.etNama.text.toString().trim()
        val nim = binding.etNim.text.toString().trim()
        val jurusanId = binding.etJurusanId.text.toString().trim()

        binding.tilNama.error = null
        binding.tilNim.error = null
        binding.tilJurusan.error = null

        var isValid = true

        if (nama.isEmpty()) {
            binding.tilNama.error = "Nama lengkap wajib diisi"
            isValid = false
        }

        if (nim.length < 8) {
            binding.tilNim.error = "NIM minimal 8 karakter"
            binding.etNim.requestFocus()
            isValid = false
        }

        if (jurusanId.isEmpty()) {
            binding.tilJurusan.error = "Jurusan ID wajib diisi"
            isValid = false
        }

        if (!isValid) return

        kirimDataKeServer(nama, nim, jurusanId)
    }

    private fun kirimDataKeServer(nama: String, nim: String, jurusanId: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSimpan.isEnabled = false

        val requestBody = MahasiswaRequest(
            nama = nama,
            nim = nim,
            jurusan_id = jurusanId
        )

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    if (editId == null) {
                        ApiConfig.getApiService().tambahMahasiswa(requestBody)
                    } else {
                        ApiConfig.getApiService().updateMahasiswa(editId!!, requestBody)
                    }
                }

                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(
                        this@FormMahasiswaActivity,
                        response.body()?.message ?: "Berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    val code = response.code()
                    val msg = response.body()?.message ?: parseErrorMessage(response)
                    Toast.makeText(
                        this@FormMahasiswaActivity,
                        "Gagal ($code): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@FormMahasiswaActivity,
                    "Error: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnSimpan.isEnabled = true
            }
        }
    }
}