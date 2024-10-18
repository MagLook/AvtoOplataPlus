package com.allfuel.autooplata.fragments.auth

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.telephony.PhoneNumberFormattingTextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.NavGraphDirections
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.FragmentAuthBinding
import com.allfuel.autooplata.db.LocalDatabase
import com.allfuel.autooplata.utils.hideKeyboard
import com.allfuel.autooplata.utils.onActionDone
import com.allfuel.autooplata.utils.showErrorAlert
import com.allfuel.autooplata.viewmodels.AuthViewModel
import com.allfuel.autooplata.viewmodels.PasswordViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AuthFragment : Fragment() {
    private lateinit var binding: FragmentAuthBinding

    private val model: AuthViewModel by activityViewModels()
    private val passwordViewModel: PasswordViewModel by activityViewModels()

    @Inject
    lateinit var localDatabase: LocalDatabase

    private var policyChecked = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAuthBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.callBtn.setOnClickListener {
            val phone = binding.phoneInput.editText!!.text.toString()
            if (phone.isNotEmpty()) {
                model.auth(phone, 1)
            }
        }

        binding.phoneInput.editText!!.addTextChangedListener(PhoneNumberFormattingTextWatcher())
        binding.phoneInput.editText!!.addTextChangedListener {
            val text = binding.phoneInput.editText!!.text.toString()
            if (text.indexOf("+") > 0) {
                binding.phoneInput.editText!!.setText(text.substring(text.indexOf("+")))
            } else {
                if (text.isEmpty()) {
                    binding.phoneInput.editText!!.setText("+")
                    binding.phoneInput.editText!!.setSelection(1)
                } else {
                    if (text.length > 1 && text.last() !in "0123456789") {
                        val cut = text.substring(0, text.length - 1)
                        binding.phoneInput.editText!!.setText(cut)
                        binding.phoneInput.editText!!.setSelection(cut.length)
                    }
                }
            }
        }

        binding.phoneInput.editText!!.onActionDone {
            binding.phoneInput.editText!!.hideKeyboard()
        }

        model.openUnknownFragment.observe(viewLifecycleOwner) {
            findNavController().navigate(R.id.unknown_user_fragment)
        }

        model.onAuthenticated.observe(viewLifecycleOwner) {
            if (localDatabase.getCode().isEmpty()) {
                passwordViewModel.action = PasswordViewModel.Action.SET_PASSWORD
                findNavController().navigate(NavGraphDirections.startPasswordFragmentClear())
            } else if (localDatabase.isUsePassword()) {
                passwordViewModel.action = PasswordViewModel.Action.ENTER_PASSWORD
                findNavController().navigate(NavGraphDirections.startPasswordFragmentClear())
            } else {
                findNavController().navigate(NavGraphDirections.startMapFragmentClear())
            }
        }

        model.openCodeFragment.observe(viewLifecycleOwner) {
            findNavController().navigate(R.id.code_input_fragment)
        }

        model.onError.observe(viewLifecycleOwner) {
            requireContext().showErrorAlert(it)
        }

        binding.checkbox.setOnClickListener {
            policyChecked = !policyChecked
            updatePolicy()
        }
        binding.policyText.setOnClickListener {
            val intent =
                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.ofptk.ru/privacy-policy"))
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
        }
        updatePolicy()
    }

    private fun updatePolicy() {
        binding.checkbox.setImageResource(if (policyChecked) R.drawable.ic_box_checked else R.drawable.ic_box_unchecked)
        binding.callBtn.isEnabled = policyChecked
    }
}