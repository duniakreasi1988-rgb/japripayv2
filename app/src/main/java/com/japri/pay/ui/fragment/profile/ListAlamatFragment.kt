package com.japri.pay.ui.fragment.profile

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.lifecycle.lifecycleScope
import com.japri.pay.R
import com.japri.pay.api.getMember
import com.japri.pay.api.updateAddress
import com.japri.pay.databinding.FragmentListAlamatBinding
import com.japri.pay.libs.PostalCode
import com.japri.pay.libs.Wilayah
import com.japri.pay.libs.getCity
import com.japri.pay.libs.getCodeMember
import com.japri.pay.libs.getPostalCode
import com.japri.pay.libs.getProvince
import com.japri.pay.libs.getRegencies
import com.japri.pay.libs.getVillage
import com.japri.pay.libs.setRequiredLabel
import com.japri.pay.libs.showToast
import kotlinx.coroutines.launch
import org.json.JSONArray


class ListAlamatFragment : Fragment() {
    private lateinit var binding: FragmentListAlamatBinding
    private lateinit var myContext: Context
    private var provinceIdDb: String? = null
    private var regencyIdDb: String? = null
    private var districtIdDb: String? = null
    private var villageIdDb: String? = null
    private var postalCodeDb: String? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentListAlamatBinding.inflate(inflater, container, false)
        binding.labelAddress.setRequiredLabel("Alamat Lengkap")
        binding.labelPostalcode.setRequiredLabel("Kode Pos")
        binding.labelProvinsi.setRequiredLabel("Provinsi")
        binding.labelKabupaten.setRequiredLabel("Kabupaten")
        binding.labelKecamatan.setRequiredLabel("Kecamatan")
        binding.labelDesa.setRequiredLabel("Desa")
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val data = getMember(myContext)
            val member = data.getJSONObject("data")
            binding.address.setText(member.getString("address"))
            provinceIdDb = member.optString("provinsi")
            regencyIdDb = member.optString("kabupaten")
            districtIdDb = member.optString("kecamatan")
            villageIdDb = member.optString("kelurahan")
            postalCodeDb = member.optString("kodepos")
        }
        lifecycleScope.launch {
            val provinces = parseWilayah(getProvince().toString())
            val list = mutableListOf(Wilayah("", "-- Pilih Provinsi --"))
            list.addAll(provinces)

            val adapter = ArrayAdapter(
                requireContext(),
                R.layout.item_spinner,
                list
            )
            adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)

            binding.spProvince.adapter = adapter
            binding.spProvince.setSelectionByName(provinceIdDb)
        }
        binding.spProvince.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>, view: View?, position: Int, id: Long
                ) {
                    val province = parent.getItemAtPosition(position) as Wilayah
                    if (province.id.isEmpty()) return

                    lifecycleScope.launch {
                        val regencies = parseWilayah(
                            getRegencies(province.id).toString()
                        )

                        val list = mutableListOf(Wilayah("", "-- Pilih Kabupaten --"))
                        list.addAll(regencies)

                        val adapter = ArrayAdapter(
                            requireContext(),
                            R.layout.item_spinner,
                            list
                        )
                        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
                        binding.spRegency.adapter = adapter
                        binding.spRegency.setSelectionByName(regencyIdDb)
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        binding.spRegency.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>, view: View?, position: Int, id: Long
                ) {
                    val regency = parent.getItemAtPosition(position) as Wilayah
                    if (regency.id.isEmpty()) return

                    lifecycleScope.launch {
                        val districts = parseWilayah(
                            getCity(regency.id).toString()
                        )

                        val list = mutableListOf(Wilayah("", "-- Pilih Kecamatan --"))
                        list.addAll(districts)

                        val adapter = ArrayAdapter(
                            requireContext(),
                            R.layout.item_spinner,
                            list
                        )
                        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)

                        binding.spDistrict.adapter = adapter
                        binding.spDistrict.setSelectionByName(districtIdDb)
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        binding.spDistrict.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>, view: View?, position: Int, id: Long
                ) {
                    val district = parent.getItemAtPosition(position) as Wilayah
                    if (district.id.isEmpty()) return

                    lifecycleScope.launch {
                        val villages = parseWilayah(
                            getVillage(district.id).toString()
                        )

                        val list = mutableListOf(Wilayah("", "-- Pilih Desa --"))
                        list.addAll(villages)

                        val adapter = ArrayAdapter(
                            requireContext(),
                            R.layout.item_spinner,
                            list
                        )
                        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)

                        binding.spVillage.adapter = adapter
                        binding.spVillage.setSelectionByName(villageIdDb)
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        binding.spVillage.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>, view: View?, position: Int, id: Long
                ) {
                    val village = parent.getItemAtPosition(position) as Wilayah
                    if (village.id.isEmpty()) return
                    val district = binding.spDistrict.selectedItem as Wilayah
                    val regency = binding.spRegency.selectedItem as Wilayah
                    val province = binding.spProvince.selectedItem as Wilayah

                    lifecycleScope.launch {
                        val jsonArray = getPostalCode(village.name)
                        Log.d("filtered", jsonArray.toString())
                        val allPostalCodes = parsePostalCode(jsonArray)
                        val filtered = allPostalCodes.filter {
                            normalize(it.village) == normalize(village.name) &&
                                    normalize(it.district) == normalize(district.name) &&
                                    normalizeWilayah(it.regency)
                                        .contains(normalizeWilayah(regency.name)) &&
                                    normalizeWilayah(it.province)
                                        .contains(normalizeWilayah(province.name))
                        }

                        Log.d("filtered", filtered.toString())
                        val list = mutableListOf(
                            PostalCode(
                                code = "-- Pilih Kode Pos --",
                                village = "",
                                district = "",
                                regency = "",
                                province = ""
                            )
                        )
                        list.addAll(filtered.distinctBy { it.code })

                        val adapter = ArrayAdapter(
                            requireContext(),
                            R.layout.item_spinner,
                            list
                        )
                        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)

                        binding.spPostalCode.adapter = adapter
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        binding.submit.setOnClickListener {
            val province = binding.spProvince.selectedItem as Wilayah
            val regency = binding.spRegency.selectedItem as Wilayah
            val district = binding.spDistrict.selectedItem as Wilayah
            val village = binding.spVillage.selectedItem as Wilayah
            val postalCode = binding.spPostalCode.selectedItem as PostalCode
            val address = binding.address.text.toString()
            if (address.isEmpty()) {
                myContext.showToast("Alamat Lengkap harus diisi",false)
                return@setOnClickListener
            }
            if (province.id.isEmpty()) {
                myContext.showToast("Provinsi harus dipilih",false)
                return@setOnClickListener
            }
            if (regency.id.isEmpty()) {
                myContext.showToast("Kabupaten harus dipilih",false)
                return@setOnClickListener
            }
            if (district.id.isEmpty()) {
                myContext.showToast("Kecamatan harus dipilih",false)
                return@setOnClickListener
            }
            if (village.id.isEmpty()) {
                myContext.showToast("Desa harus dipilih",false)
                return@setOnClickListener
            }
            if (postalCode.code.isEmpty()) {
                myContext.showToast("Kode Pos harus dipilih", false)
                return@setOnClickListener
            }
            lifecycleScope.launch {
                val response = updateAddress(
                    address,
                    postalCode.code,
                    province.name,
                    regency.name,
                    district.name,
                    village.name,
                    myContext.getCodeMember()
                )
                if(response.getBoolean("success")){
                    myContext.showToast("Data berhasil diperbaharui",true)
                }else{
                    myContext.showToast("Data berhasil diperbaharui",true)
                }
            }
        }
        return binding.root
    }
    fun normalize(text: String?): String {
        return text
            ?.trim()
            ?.lowercase()
            ?.replace("\\s+".toRegex(), " ")
            ?: ""
    }
    fun normalizeWilayah(text: String?): String {
        return text
            ?.lowercase()
            ?.replace("kabupaten", "")
            ?.replace("kab.", "")
            ?.replace("kota", "")
            ?.replace("\\s+".toRegex(), " ")
            ?.trim()
            ?: ""
    }


    fun parsePostalCode(array: JSONArray): List<PostalCode> {
        val list = mutableListOf<PostalCode>()

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                PostalCode(
                    code = obj.getInt("code").toString(),
                    village = obj.getString("village"),
                    district = obj.getString("district"),
                    regency = obj.getString("regency"),
                    province = obj.getString("province")
                )
            )
        }
        return list
    }


    fun parseWilayah(json: String): List<Wilayah> {
        val list = mutableListOf<Wilayah>()
        val array = org.json.JSONArray(json)

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                Wilayah(
                    id = obj.getString("id"),
                    name = obj.getString("name")
                )
            )
        }
        return list
    }
    fun Spinner.setSelectionByName(name: String?) {
        if (name.isNullOrEmpty()) return
        val adapter = adapter ?: return
        for (i in 0 until adapter.count) {
            val item = adapter.getItem(i) as Wilayah
            if (item.name.equals(name, ignoreCase = true)) {
                setSelection(i)
                break
            }
        }
    }


}