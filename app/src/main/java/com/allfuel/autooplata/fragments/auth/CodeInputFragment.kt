package com.allfuel.autooplata.fragments.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.NavGraphDirections
import com.allfuel.autooplata.databinding.FragmentCodeInputBinding
import com.allfuel.autooplata.db.LocalDatabase
import com.allfuel.autooplata.utils.CodeInputView
import com.allfuel.autooplata.utils.showErrorAlert
import com.allfuel.autooplata.viewmodels.AuthViewModel
import com.allfuel.autooplata.viewmodels.PasswordViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CodeInputFragment : Fragment() {
    private val TAG = "CodeInputFragment"
    private lateinit var binding: FragmentCodeInputBinding

    private val model: AuthViewModel by activityViewModels()
    private val passwordViewModel: PasswordViewModel by activityViewModels()

    @Inject
    lateinit var localDatabase: LocalDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCodeInputBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.changeNumberBtn.setOnClickListener {
            findNavController().popBackStack()
        }
        val codeInputView = CodeInputView(
            listOf(
                binding.input1,
                binding.input2,
                binding.input3,
                binding.input4
            )
        )

        codeInputView.setOnCodeEnteredListener {
            model.confirmCode(it)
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

        model.onError.observe(viewLifecycleOwner) {
            requireContext().showErrorAlert(it)
            codeInputView.clearCode()
        }

        binding.getBySmsBtn.setOnClickListener {
            binding.desc.text = "Сейчас на Ваш телефон поступит СМС с кодом доступа."
            startTimer()
            model.auth(model.phone, 2)
            binding.getBySmsBtn.isEnabled = false
        }
        model.openCodeFragment.observe(viewLifecycleOwner) {}

        binding.desc.text = "Сейчас на Ваш телефон поступит звонок. Введите четыре цифры которые Вам сообщит оператор"
        startTimer()
        binding.getBySmsBtn.isEnabled = false
    }

    private fun startTimer() {
        viewLifecycleOwner.lifecycleScope.launch {
            var t = 30
            binding.timer.isVisible = true
            while (true) {
                binding.timer.text = "Осталось $t сек."
                delay(1000L)
                t--
                if (t == 0) {
                    break
                }
            }
            binding.timer.isVisible = false
            if (!binding.getBySmsBtn.isEnabled) {
                binding.getBySmsBtn.isEnabled = true
            }
        }
    }
}