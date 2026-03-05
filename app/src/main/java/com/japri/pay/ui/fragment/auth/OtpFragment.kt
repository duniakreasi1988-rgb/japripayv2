package com.japri.pay.ui.fragment.auth

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.lifecycleScope
import com.japri.pay.api.validationOtp
import com.japri.pay.databinding.FragmentOtpBinding
import com.japri.pay.libs.showToast
import com.japri.pay.ui.activity.AuthActivity
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit



class OtpFragment : Fragment() {
    private var phone: String? = null
    private lateinit var myContext: Context
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            phone = it.getString("phone")
        }
    }
    private lateinit var binding: FragmentOtpBinding
    private var countDownTimer: CountDownTimer? = null
    private val startTimeInMillis: Long = 3 * 60 * 1000
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentOtpBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.back.setOnClickListener {
            if (requireActivity().supportFragmentManager.backStackEntryCount > 0) {
                requireActivity().supportFragmentManager.popBackStack()
            } else {
                requireActivity().finish()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (requireActivity().supportFragmentManager.backStackEntryCount > 0) {
                        requireActivity().supportFragmentManager.popBackStack()
                    } else {
                        requireActivity().finish()
                    }
                }
            })
        binding.phone.text = phone
        binding.otpView.setOtpCompletionListener { otp ->
            lifecycleScope.launch {
                val json = validationOtp(phone.toString(),otp)
                if(json.optBoolean("success", false)){
                    myContext.showToast(json.getString("message"),true)
                    (requireActivity() as AuthActivity).navigateToLogin()
                }else{
                    myContext.showToast(json.getString("message").toString(),false)
                }
            }
        }
        updateCountdownText(startTimeInMillis)
        startCountdown()
        binding.reSend.setOnClickListener {
            countDownTimer?.cancel()
            binding.timmer.visibility = VISIBLE
            binding.lnResend.visibility = GONE
            updateCountdownText(startTimeInMillis)
            startCountdown()
        }
        return binding.root
    }
    @SuppressLint("DefaultLocale")
    private fun updateCountdownText(millisUntilFinished: Long) {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) -
                TimeUnit.MINUTES.toSeconds(minutes)
        val formattedTime = String.format("%02d:%02d", minutes, seconds)
        binding.timmer.text = formattedTime
    }
    private fun startCountdown() {
        countDownTimer = object : CountDownTimer(startTimeInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                updateCountdownText(millisUntilFinished)
            }
            @SuppressLint("SetTextI18n")
            override fun onFinish() {
                binding.timmer.text = "00:00"
                binding.timmer.visibility = GONE
                binding.lnResend.visibility = VISIBLE
            }
        }.start()
    }
}
