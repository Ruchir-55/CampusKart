package com.ruchir55.campuskart.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.data.model.AuthResult
import com.ruchir55.campuskart.databinding.FragmentRegisterBinding

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels { AuthViewModelFactory() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.submitButton.setOnClickListener {
            clearErrors()
            val name = binding.nameInput.text?.toString().orEmpty()
            val email = binding.emailInput.text?.toString().orEmpty()
            val password = binding.passwordInput.text?.toString().orEmpty()
            val confirmPassword = binding.confirmInput.text?.toString().orEmpty()
            viewModel.register(name, email, password, confirmPassword)
        }

        binding.switchButton.setOnClickListener {
            findNavController().popBackStack()
        }

        viewModel.registerState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is AuthResult.Loading -> {
                    showLoading(true)
                }
                is AuthResult.Success -> {
                    showLoading(false)
                    viewModel.resetRegisterState()
                    navigateToHome()
                }
                is AuthResult.Error -> {
                    showLoading(false)
                    val errorMsg = result.stringResId?.let { getString(it) } ?: result.message
                    binding.formError.text = errorMsg
                    binding.formError.visibility = View.VISIBLE
                }
                null -> {
                    showLoading(false)
                }
            }
        }
    }

    private fun navigateToHome() {
        findNavController().navigate(
            R.id.homeFragment,
            null,
            NavOptions.Builder()
                .setPopUpTo(R.id.nav_graph, true)
                .build()
        )
    }

    private fun clearErrors() {
        binding.nameLayout.error = null
        binding.emailLayout.error = null
        binding.passwordLayout.error = null
        binding.confirmLayout.error = null
        binding.formError.visibility = View.GONE
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progress.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.submitButton.isEnabled = !isLoading
        binding.switchButton.isEnabled = !isLoading
        binding.nameInput.isEnabled = !isLoading
        binding.emailInput.isEnabled = !isLoading
        binding.passwordInput.isEnabled = !isLoading
        binding.confirmInput.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
