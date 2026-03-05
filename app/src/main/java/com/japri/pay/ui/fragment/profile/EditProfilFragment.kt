package com.japri.pay.ui.fragment.profile

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import com.japri.pay.R
import com.japri.pay.api.getMember
import com.japri.pay.api.updateImage
import com.japri.pay.api.updateName
import com.japri.pay.databinding.FragmentEditProfilBinding
import com.japri.pay.libs.getCodeMember
import com.japri.pay.libs.loadImage
import com.japri.pay.libs.setRequiredLabel
import com.japri.pay.libs.showToast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream


class EditProfilFragment : Fragment() {
    private lateinit var binding: FragmentEditProfilBinding
    private var selectedImageUri: Uri? = null
    private val cloudinary =
        Cloudinary("cloudinary://468991264786998:FZPhtKcSBygSRBS-ilujNv2qJkM@dtmnzxwiv")
    private lateinit var myContext : Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEditProfilBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.labelName.setRequiredLabel("Alamat Lengkap")
        binding.labelPhone.setRequiredLabel("No. Handphone")
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val data = getMember(myContext)
            val member = data.getJSONObject("data")
            binding.name.setText(member.getString("name"))
            binding.phone.setText(member.getString("phone"))
            if(member.getString("foto") == "null"){
                binding.profileImage.setImageResource(R.drawable.img_user)
            }else{
                Glide
                    .with(myContext)
                    .load(member.getString("foto"))
                    .into(binding.profileImage)
            }
        }
        binding.profileImage.setOnClickListener {
            openGallery()
        }
        binding.submit.setOnClickListener {
            lifecycleScope.launch {
                myContext = context ?: return@launch
                val response = updateName(binding.name.text.toString(),myContext.getCodeMember())
                if(response.getBoolean("success")){
                    myContext.showToast("Data berhasil diperbaharui",true)
                }else{
                    myContext.showToast("Data berhasil diperbaharui",true)
                }
            }
        }
        return binding.root
    }
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            binding.profileImage.setImageURI(it)
            selectedImageUri = it
            CoroutineScope(Dispatchers.Main).launch {
                selectedImageUri?.let { uri ->
                    val imagePath = getRealPathFromURI(uri)
                    if (imagePath.isNotEmpty()) {
                        val uploadedUrl = uploadImageToCloudinary(imagePath)
                        if (uploadedUrl != null) {
                            CoroutineScope(Dispatchers.Main).launch {
                                val imageUrl = uploadedUrl.toString()
                                myContext.loadImage(imageUrl,binding.profileImage)
                                uploadToServer(imageUrl)
                            }
                        }
                    }
                }
            }
        }
    }
    fun uploadToServer(imageUrl: String) {
        lifecycleScope.launch {
            myContext = context ?: return@launch
            updateImage(imageUrl,myContext.getCodeMember())

        }
    }
    suspend fun uploadImageToCloudinary(imagePath: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val file = File(imagePath)
                val result = cloudinary.uploader().upload(file, ObjectUtils.emptyMap())
                Log.d("responseUpload",result.toString())
                result["secure_url"] as? String
            } catch (e: Exception) {
                e.printStackTrace()
                Log.d("responseUpload",e.toString())
                null
            }
        }
    }
    private fun getRealPathFromURI(uri: Uri): String {
        val inputStream = myContext.contentResolver?.openInputStream(uri)
        val file = File(myContext.cacheDir, "temp_image_${System.currentTimeMillis()}.jpg")
        inputStream?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }
        return file.absolutePath
    }
    private fun openGallery() {
        pickImageLauncher.launch("image/*")
    }

}