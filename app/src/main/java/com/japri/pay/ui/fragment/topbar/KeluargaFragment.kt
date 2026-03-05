package com.japri.pay.ui.fragment.topbar

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.japri.pay.R
import com.japri.pay.api.cekDevice
import com.japri.pay.api.getMember
import com.japri.pay.api.registerUser
import com.japri.pay.databinding.FragmentKeluargaBinding
import com.japri.pay.databinding.ItemKeluargaBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.getDeviceId
import com.japri.pay.libs.setRequiredLabel
import com.japri.pay.libs.showToast
import kotlinx.coroutines.launch


class KeluargaFragment : Fragment() {

    private lateinit var binding: FragmentKeluargaBinding
    private lateinit var familyAdapter: BaseAdapter<ItemKeluargaBinding>
    private var isPasswordVisible = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentKeluargaBinding.inflate(inflater, container, false)

        binding.lnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.labelName.setRequiredLabel("Nama Lengkap")
        binding.labelPhone.setRequiredLabel("Nomor Telepon")
        binding.labelPassword.setRequiredLabel("Password")

        // Toggle password
        binding.toggle.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            binding.password.transformationMethod =
                if (isPasswordVisible) null else PasswordTransformationMethod()
            binding.password.setSelection(binding.password.text.length)
        }

        setupRecycler()
        cekCount()

        binding.submit.setOnClickListener { submitForm() }

        return binding.root
    }

    private fun setupRecycler() {
        familyAdapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ItemKeluargaBinding::inflate,
            bind = { itemBinding, json ->
                itemBinding.name.text = json.optString("name")
                itemBinding.phone.text = json.optString("phone")
            }
        )

        binding.listKeluarga.apply {
            adapter = familyAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun submitForm() {
        if (binding.name.text.isNullOrEmpty()) {
            binding.name.error = "Nama Lengkap tidak boleh kosong"
            return
        }

        if (binding.phone.text.isNullOrEmpty()) {
            binding.phone.error = "Nomor Telepon tidak boleh kosong"
            return
        }

        if (binding.password.text.isNullOrEmpty()) {
            binding.password.error = "Password tidak boleh kosong"
            return
        }

        lifecycleScope.launch {
            if (!isAdded) return@launch
            val ctx = requireContext()

            try {
                setLoading(true)

                val phone =
                    binding.ccp.selectedCountryCodeWithPlus + binding.phone.text.toString()

                val response = registerUser(
                    name = binding.name.text.toString(),
                    phone = phone,
                    password = binding.password.text.toString(),
                    upline = binding.upline.text.toString()
                )

                if (response.optInt("code") == 200) {
                    ctx.showToast("Pendaftaran Berhasil", true)
                    binding.name.text?.clear()
                    binding.phone.text?.clear()
                    binding.password.text?.clear()
                } else {
                    ctx.showToast(response.optString("message"), false)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                ctx.showToast(e.message ?: "Terjadi kesalahan", false)
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.submit.apply {
            isEnabled = !isLoading
            text = if (isLoading) "Loading..." else "Submit"
            setBackgroundResource(
                if (isLoading) R.drawable.btn_pink else R.drawable.btn_gradient
            )
            setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (isLoading) R.color.red else R.color.white
                )
            )
        }
    }

    @SuppressLint("SetTextI18n")
    private fun cekCount() {
        lifecycleScope.launch {
            if (!isAdded) return@launch
            val ctx = requireContext()
            val deviceId = getDeviceId(ctx.contentResolver)
            val response = cekDevice(deviceId)
            val items = response.optJSONArray("data") ?: return@launch
            familyAdapter.updateDataFromJsonArray(items)
            // Title list
            binding.titleList.visibility = if (items.length() > 1) View.VISIBLE else View.GONE
            // User info
            val member = getMember(ctx).optJSONObject("data")
            binding.upline.setText(member?.optString("reff") ?: "")

            // Limit user
            val overLimit = items.length() > 5
            binding.enable.visibility = if (overLimit) View.GONE else View.VISIBLE
            binding.disable.visibility = if (overLimit) View.VISIBLE else View.GONE
            binding.submit.visibility = if (overLimit) View.GONE else View.VISIBLE
            binding.form.visibility = if (overLimit) View.GONE else View.VISIBLE

            binding.count.text = "${items.length() - 1} User"
        }
    }
}