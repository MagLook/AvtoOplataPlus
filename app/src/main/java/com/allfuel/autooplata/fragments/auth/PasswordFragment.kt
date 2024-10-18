package com.allfuel.autooplata.fragments.auth

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.NavGraphDirections
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.FragmentPasswordBinding
import com.allfuel.autooplata.db.LocalDatabase
import com.allfuel.autooplata.utils.CodeInputView
import com.allfuel.autooplata.viewmodels.PasswordViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.Executor
import javax.inject.Inject

@AndroidEntryPoint
class PasswordFragment : Fragment() {
    private val TAG = "PasswordFragment"
    private lateinit var binding: FragmentPasswordBinding

    private val model: PasswordViewModel by activityViewModels()

    @Inject
    lateinit var database: LocalDatabase

    private var prevInput = ""
    private var currentInput = ""
    private var oldPasswordConfirmed = false
    private var tries = 0

    private lateinit var executor: Executor
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo
    private lateinit var codeInputView: CodeInputView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        codeInputView = CodeInputView(
            listOf(
                binding.input1,
                binding.input2,
                binding.input3,
                binding.input4
            )
        )

        codeInputView.setOnCodeEnteredListener {
            currentInput = it
            updateState()
        }

        binding.cancelBtn.setOnClickListener {
            findNavController().popBackStack()
        }
        init()

        if (model.action == PasswordViewModel.Action.ENTER_PASSWORD && database.isUseBiometric()) {
            executor = ContextCompat.getMainExecutor(requireContext())
            biometricPrompt = BiometricPrompt(this, executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationError(
                        errorCode: Int,
                        errString: CharSequence
                    ) {
                        super.onAuthenticationError(errorCode, errString)
                        Log.d(TAG, "onAuthenticationError: ")
                    }

                    override fun onAuthenticationSucceeded(
                        result: BiometricPrompt.AuthenticationResult
                    ) {
                        super.onAuthenticationSucceeded(result)
                        Log.d(TAG, "onAuthenticationSucceeded: ")
                        findNavController().navigate(NavGraphDirections.startMapFragmentClear())
                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        Log.d(TAG, "onAuthenticationFailed: ")
                    }
                })

            promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Вход в Auto Oplata с помощью Touch-ID")
                .setNegativeButtonText("Использовать пароль аккаунта")
                .build()
            biometricPrompt.authenticate(promptInfo)
        }
    }

    private fun init() {
        currentInput = ""
        prevInput = ""
        oldPasswordConfirmed = false
        binding.subtitle.text = "Введите ПИН код"
        codeInputView.clearCode()
        updateState()
        binding.input1.editText.requestFocus()

        when (model.action) {
            PasswordViewModel.Action.ENTER_PASSWORD -> {
                binding.cancelBtn.isVisible = false
                binding.title.text = "ПИН код."
            }
            PasswordViewModel.Action.SET_PASSWORD -> {
                binding.cancelBtn.isVisible = database.getCode().isNotEmpty()
                binding.title.text = "Придумайте 4-х значный ПИН код."
            }
        }
    }

    private fun updateState() {
        if (currentInput.length < 4) {
            return
        }
        Log.d(TAG, "updateState: $currentInput")

        when (model.action) {
            PasswordViewModel.Action.SET_PASSWORD -> {
                processConfirmPassword {
                    val isFirstStart = database.getCode().isEmpty()
                    database.setCode(currentInput)
                    if (isFirstStart) {
                        findNavController().popBackStack()
                        findNavController().navigate(R.id.biometric_first_fragment)
                    } else {
                        findNavController().popBackStack()
                        Toast.makeText(requireContext(), "Сохранено", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            PasswordViewModel.Action.ENTER_PASSWORD -> {
                if (currentInput != database.getCode()) {
                    Toast.makeText(
                        requireContext(),
                        "Неверный пароль",
                        Toast.LENGTH_SHORT
                    ).show()
                    tries++
                    init()
                } else {
                    findNavController().navigate(NavGraphDirections.startMapFragmentClear())
                }
            }
        }
    }

    private fun processConfirmPassword(body: () -> Unit) {
        if (prevInput == "") {
            prevInput = currentInput
            currentInput = ""
            binding.subtitle.text = "Повторите ввод ПИН кода"
            codeInputView.clearCode()
            updateState()
        } else {
            if (prevInput == currentInput) {
                body()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Пароли не совпадают",
                    Toast.LENGTH_SHORT
                ).show()
                init()
            }
        }
    }
}