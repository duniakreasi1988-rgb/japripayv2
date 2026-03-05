package com.japri.pay.ui.activity

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.EditText
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.japri.pay.api.loadProduct
import com.japri.pay.api.uploadProductMedia
import com.japri.pay.databinding.ActivityAddProductBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.libs.setRequiredLabel
import com.japri.pay.libs.showToast
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File

class AddProductActivity : BaseActivity() {
    private lateinit var binding: ActivityAddProductBinding

    private var sellerId: String = ""
    private var productLink: String = ""

    private val selectedImages = mutableListOf<Uri?>(null, null, null, null)
    private var selectedVideo: Uri? = null
    private var pendingPickType: String = ""
    private var pendingPickIndex: Int = -1

    private val pickMediaLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@registerForActivityResult
        if (pendingPickType == "image" && pendingPickIndex in 0..3) {
            selectedImages[pendingPickIndex] = uri
            getDisplayName(uri)?.let { name ->
                when (pendingPickIndex) {
                    0 -> binding.txtImg1.text = name
                    1 -> binding.txtImg2.text = name
                    2 -> binding.txtImg3.text = name
                    3 -> binding.txtImg4.text = name
                }
            }
        } else if (pendingPickType == "video") {
            selectedVideo = uri
            getDisplayName(uri)?.let { binding.txtVideo.text = it }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)

        sellerId = intent.getStringExtra("seller_id") ?: ""
        productLink = normalizeBase(intent.getStringExtra("product_link") ?: "")
        val waCs = intent.getStringExtra("wa_cs") ?: ""

        binding.txtTitle.text = "Tambah Produk"
        binding.btnSubmit.text = "Simpan Produk"

        binding.labelName.setRequiredLabel("Nama Produk")
        binding.labelDesc.setRequiredLabel("Deskripsi")
        binding.labelHargaPokok.setRequiredLabel("Harga Pokok")
        binding.labelHargaJual.setRequiredLabel("Harga Jual")
        binding.labelStok.setRequiredLabel("Stok")
        binding.labelWaCs.setRequiredLabel("No WA")
        binding.labelKategori.setRequiredLabel("Kategori")
        binding.labelKabupaten.setRequiredLabel("Kabupaten")
        binding.labelKecamatan.setRequiredLabel("Kecamatan")
        binding.labelBerat.setRequiredLabel("Berat (gram)")
        binding.labelImg1.setRequiredLabel("Foto 1")
        binding.labelImg2.setRequiredLabel("Foto 2")
        binding.labelImg3.setRequiredLabel("Foto 3")
        binding.labelImg4.setRequiredLabel("Foto 4")
        binding.labelVideo.setRequiredLabel("Video Produk")

        seedDefaultValues(waCs)
        setupPickers()

        binding.btnBack.setOnClickListener { finish() }
        binding.btnSubmit.setOnClickListener { submitAddProduct() }
    }

    private fun setupPickers() {
        binding.btnPickImg1.setOnClickListener { pickImage(0) }
        binding.btnPickImg2.setOnClickListener { pickImage(1) }
        binding.btnPickImg3.setOnClickListener { pickImage(2) }
        binding.btnPickImg4.setOnClickListener { pickImage(3) }
        binding.btnPickVideo.setOnClickListener { pickVideo() }
    }

    private fun pickImage(index: Int) {
        pendingPickType = "image"
        pendingPickIndex = index
        pickMediaLauncher.launch("image/*")
    }

    private fun pickVideo() {
        pendingPickType = "video"
        pendingPickIndex = -1
        pickMediaLauncher.launch("video/*")
    }

    private fun seedDefaultValues(waCs: String) {
        binding.etHargaPokok.setText("10000")
        binding.etHargaJual.setText("11000")
        binding.etStok.setText("1")
        binding.etWaCs.setText(waCs)
        binding.etKategori.setText("Lainnya")
        binding.etKabupaten.setText("KOTA JAKARTA")
        binding.etKecamatan.setText("GAMBIR")
        binding.etBerat.setText("100")
        binding.etLebar.setText("10")
        binding.etPanjang.setText("10")
        binding.etTinggi.setText("10")
        binding.etVariasiWarna.setText("Default")
        binding.etVariasiUkuran.setText("Default")
        binding.etKondisi.setText("Baru")
        binding.etPreOrder.setText("0")
    }

    private fun submitAddProduct() {
        if (productLink.isBlank()) {
            showToast("Link produk belum ada", false)
            return
        }
        if (sellerId.isBlank()) {
            showToast("Seller tidak valid", false)
            return
        }

        if (!validateRequired()) {
            return
        }

        setLoading(true)
        lifecycleScope.launch {
            try {
                val media = uploadAllMedia()
                if (media == null) {
                    setLoading(false)
                    return@launch
                }

                val response = loadProduct(
                    url = "$productLink?page=uploadProduk",
                    params = commonParams().toMutableMap().apply {
                        put("members", sellerId)
                        put("membername", sellerId)
                        put("sv_photo1", media.optString("sv_photo1"))
                        put("sv_photo2", media.optString("sv_photo2"))
                        put("sv_photo3", media.optString("sv_photo3"))
                        put("sv_photo4", media.optString("sv_photo4"))
                        put("sv_video", media.optString("sv_video"))
                    }
                )

                val ok = response.optBoolean("status", false)
                val message = response.optString("mes", if (ok) "Berhasil" else "Gagal")
                showToast(message.ifBlank { if (ok) "Berhasil" else "Gagal" }, ok)
                if (ok) {
                    setResult(Activity.RESULT_OK)
                    finish()
                }
            } catch (_: Exception) {
                showToast("Gagal kirim data produk", false)
            } finally {
                setLoading(false)
            }
        }
    }

    private suspend fun uploadAllMedia(): JSONObject? {
        val result = JSONObject()

        for (i in 0..3) {
            val uri = selectedImages[i] ?: return null
            val mime = contentResolver.getType(uri) ?: "image/jpeg"
            val tempFile = createTempFileFromUri(uri, if (mime.contains("png")) ".png" else ".jpg")
            if (tempFile == null) {
                showToast("Gagal membaca file gambar ${i + 1}", false)
                return null
            }

            val response = uploadProductMedia(
                url = "$productLink?page=uploadIMG",
                varName = "img${i + 1}",
                file = tempFile,
                mimeType = mime
            )
            tempFile.delete()

            val src = response.optString("src", "")
            if (src.isBlank()) {
                showToast("Upload gambar ${i + 1} gagal", false)
                return null
            }
            result.put("sv_photo${i + 1}", src)
        }

        val videoUri = selectedVideo ?: return null
        val videoMime = contentResolver.getType(videoUri) ?: "video/mp4"
        val tempVideo = createTempFileFromUri(videoUri, if (videoMime.contains("wmv")) ".wmv" else ".mp4")
        if (tempVideo == null) {
            showToast("Gagal membaca video", false)
            return null
        }

        val videoResponse = uploadProductMedia(
            url = "$productLink?page=uploadVideo",
            varName = "vid1",
            file = tempVideo,
            mimeType = videoMime
        )
        tempVideo.delete()

        val videoSrc = videoResponse.optString("src", "")
        if (videoSrc.isBlank()) {
            showToast("Upload video gagal", false)
            return null
        }
        result.put("sv_video", videoSrc)

        return result
    }

    private fun validateRequired(): Boolean {
        var valid = true
        valid = requireField(binding.etName, "Nama produk wajib diisi") && valid
        valid = requireField(binding.etDesc, "Deskripsi wajib diisi") && valid
        valid = requireField(binding.etHargaPokok, "Harga pokok wajib diisi") && valid
        valid = requireField(binding.etHargaJual, "Harga jual wajib diisi") && valid
        valid = requireField(binding.etStok, "Stok wajib diisi") && valid
        valid = requireField(binding.etWaCs, "No WA wajib diisi") && valid
        valid = requireField(binding.etKategori, "Kategori wajib diisi") && valid
        valid = requireField(binding.etKabupaten, "Kabupaten wajib diisi") && valid
        valid = requireField(binding.etKecamatan, "Kecamatan wajib diisi") && valid
        valid = requireField(binding.etBerat, "Berat wajib diisi") && valid

        if (selectedImages.any { it == null }) {
            showToast("Semua foto wajib diupload", false)
            valid = false
        }
        if (selectedVideo == null) {
            showToast("Video produk wajib diupload", false)
            valid = false
        }

        if (!valid) {
            showToast("Lengkapi semua field wajib", false)
        }
        return valid
    }

    private fun requireField(field: EditText, message: String): Boolean {
        return if (field.text.toString().trim().isBlank()) {
            field.error = message
            field.requestFocus()
            false
        } else {
            field.error = null
            true
        }
    }

    private fun commonParams(): Map<String, String> {
        return mapOf(
            "name" to binding.etName.text.toString().trim(),
            "desc" to binding.etDesc.text.toString().trim(),
            "wa_cs" to binding.etWaCs.text.toString().trim(),
            "kategori_select" to binding.etKategori.text.toString().trim(),
            "det_variasiwarna" to binding.etVariasiWarna.text.toString().trim(),
            "det_variasiukuran" to binding.etVariasiUkuran.text.toString().trim(),
            "inp_hargapokokproduk" to binding.etHargaPokok.text.toString().trim(),
            "inp_hargajualproduk" to binding.etHargaJual.text.toString().trim(),
            "inp_stok" to binding.etStok.text.toString().trim(),
            "select_kecamatan" to binding.etKecamatan.text.toString().trim(),
            "select_kabupaten" to binding.etKabupaten.text.toString().trim(),
            "valinput_beratproduk" to binding.etBerat.text.toString().trim(),
            "valinput_paketlebar" to binding.etLebar.text.toString().trim(),
            "valinput_paketpanjang" to binding.etPanjang.text.toString().trim(),
            "valinput_pakettinggi" to binding.etTinggi.text.toString().trim(),
            "det_kondisiproduk" to binding.etKondisi.text.toString().trim(),
            "pre_order" to binding.etPreOrder.text.toString().trim()
        )
    }

    private fun createTempFileFromUri(uri: Uri, extension: String): File? {
        return try {
            val input = contentResolver.openInputStream(uri) ?: return null
            val file = File.createTempFile("upload_", extension, cacheDir)
            file.outputStream().use { output ->
                input.copyTo(output)
            }
            input.close()
            file
        } catch (_: Exception) {
            null
        }
    }

    private fun getDisplayName(uri: Uri): String? {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) {
                return cursor.getString(index)
            }
        }
        return uri.lastPathSegment
    }

    private fun setLoading(isLoading: Boolean) {
        binding.progress.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        binding.btnSubmit.isEnabled = !isLoading
    }

    private fun normalizeBase(url: String): String {
        if (url.isBlank()) return url
        return if (url.endsWith("/")) url else "$url/"
    }
}
