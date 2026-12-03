package com.b2511510002.akademik

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.b2511510002.akademik.adapter.MahasiswaAdapter
import com.b2511510002.akademik.api.ApiConfig
import com.b2511510002.akademik.databinding.ActivityMainBinding
import com.b2511510002.akademik.model.Mahasiswa
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: MahasiswaAdapter

    private val formLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            loadData()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupActions()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = MahasiswaAdapter(
            onItemClick = { mahasiswa -> showDetail(mahasiswa.id) },
            onEditClick = { mahasiswa ->
                val intent = Intent(this, FormMahasiswaActivity::class.java).apply {
                    putExtra("EXTRA_ID", mahasiswa.id)
                    putExtra("EXTRA_NAMA", mahasiswa.nama)
                    putExtra("EXTRA_NIM", mahasiswa.nim)
                }
                formLauncher.launch(intent)
            },
            onHapusClick = { mahasiswa -> konfirmasiHapus(mahasiswa) }
        )
        binding.rvMahasiswa.layoutManager = LinearLayoutManager(this)
        binding.rvMahasiswa.adapter = adapter
    }

    private fun setupActions() {
        binding.btnUjiKoneksi.setOnClickListener {
            ujiKoneksiApi()
        }
        binding.btnTambah.setOnClickListener {
            formLauncher.launch(Intent(this, FormMahasiswaActivity::class.java))
        }
        binding.btnCari.setOnClickListener {
            val keyword = binding.etSearch.text.toString().trim()
            loadData(keyword.ifEmpty { null })
        }
        binding.btnReset.setOnClickListener {
            binding.etSearch.text?.clear()
            loadData()
        }
    }

    private fun ujiKoneksiApi() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvStatusKoneksi.setTextColor(Color.DKGRAY)
        binding.tvStatusKoneksi.text = "Menguji koneksi..."

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().getDaftarMahasiswa()
                }
                if (response.isSuccessful) {
                    val jumlah = response.body()?.data?.size ?: 0
                    binding.tvStatusKoneksi.setTextColor(Color.parseColor("#2E7D32")) // Hijau
                    binding.tvStatusKoneksi.text = "Terhubung (HTTP ${response.code()}) • $jumlah data"
                } else {
                    binding.tvStatusKoneksi.setTextColor(Color.RED)
                    binding.tvStatusKoneksi.text = "HTTP Error (${response.code()})"
                }
            } catch (e: SocketTimeoutException) {
                binding.tvStatusKoneksi.setTextColor(Color.RED)
                binding.tvStatusKoneksi.text = "Timeout - periksa IP & port"
            } catch (e: IOException) {
                binding.tvStatusKoneksi.setTextColor(Color.RED)
                binding.tvStatusKoneksi.text = "Gagal terhubung (salah IP / server mati)"
            } catch (e: HttpException) {
                binding.tvStatusKoneksi.setTextColor(Color.RED)
                binding.tvStatusKoneksi.text = "Kesalahan HTTP (${e.code()})"
            } catch (e: Exception) {
                binding.tvStatusKoneksi.setTextColor(Color.RED)
                binding.tvStatusKoneksi.text = "Error: ${e.localizedMessage}"
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun loadData(keyword: String? = null) {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    if (keyword.isNullOrEmpty()) {
                        ApiConfig.getApiService().getDaftarMahasiswa()
                    } else {
                        ApiConfig.getApiService().searchMahasiswa(keyword)
                    }
                }

                if (response.isSuccessful) {
                    val list = response.body()?.data.orEmpty()
                    adapter.updateData(list)
                    binding.tvHeader.text = "Data Mahasiswa (${list.size})"

                    if (list.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text =
                            if (keyword.isNullOrEmpty()) "Belum ada data"
                            else "Tidak ditemukan untuk \"$keyword\""
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                    }
                } else {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text = "Gagal memuat (HTTP ${response.code()})"
                }
            } catch (e: SocketTimeoutException) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Timeout - periksa IP & port server."
            } catch (e: IOException) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Gagal terhubung (${e.localizedMessage})"
            } catch (e: HttpException) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Kesalahan HTTP (${e.code()})"
            } catch (e: Exception) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Terjadi kesalahan (${e.localizedMessage})"
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun showDetail(id: String) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().getDetailMahasiswa(id)
                }
                if (response.isSuccessful) {
                    val m = response.body()?.data
                    if (m != null) {
                        AlertDialog.Builder(this@MainActivity)
                            .setTitle(m.nama)
                            .setMessage("ID: ${m.id}\nNIM: ${m.nim}\nJurusan: ${m.jurusan}")
                            .setPositiveButton("Tutup", null)
                            .show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Gagal memuat detail (${e.localizedMessage})",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun konfirmasiHapus(m: Mahasiswa) {
        AlertDialog.Builder(this)
            .setTitle("Hapus?")
            .setMessage("Yakin hapus ${m.nama} (${m.nim})? Tidak bisa dibatalkan.")
            .setPositiveButton("Hapus") { _, _ -> hapusData(m.id) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusData(id: String) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().hapusMahasiswa(id)
                }
                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(this@MainActivity, "Dihapus", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    val code = response.code()
                    val msg = response.body()?.message ?: parseErrorMessage(response)
                    Toast.makeText(
                        this@MainActivity,
                        "Gagal hapus ($code): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Error: ${e.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            }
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
}