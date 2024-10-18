package com.allfuel.autooplata.utils

import android.graphics.Color
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.NavGraphDirections
import com.allfuel.autooplata.R
import com.allfuel.autooplata.databinding.LayoutBottomNavigationBinding
import com.allfuel.autooplata.fragments.CardsFragment
import com.allfuel.autooplata.fragments.MapFragment
import com.allfuel.autooplata.fragments.ProfileFragment
import com.allfuel.autooplata.fragments.ScanFragment
import com.allfuel.autooplata.model.valueobjects.BottomButtonType

fun Fragment.setupBottomNavigation(binding: LayoutBottomNavigationBinding, type: BottomButtonType) {
    val colorInactive = Color.BLACK
    val colorActive = ContextCompat.getColor(requireContext(), R.color.primary)

    binding.mapLine.isVisible = type == BottomButtonType.MAP
    binding.mapIcon.setColorFilter(if (type == BottomButtonType.MAP) colorActive else colorInactive)
    binding.mapText.setTextColor(if (type == BottomButtonType.MAP) colorActive else colorInactive)
    binding.mapBtn.setOnClickListener {
        if (this !is MapFragment) {
            findNavController().navigate(NavGraphDirections.startMapFragmentClear())
        }
    }

    binding.profileLine.isVisible = type == BottomButtonType.PROFILE
    binding.profileIcon.setColorFilter(if (type == BottomButtonType.PROFILE) colorActive else colorInactive)
    binding.profileText.setTextColor(if (type == BottomButtonType.PROFILE) colorActive else colorInactive)
    binding.profileBtn.setOnClickListener {
        if (this !is ProfileFragment) {
            findNavController().navigate(NavGraphDirections.startProfileFragmentClear())
        }
    }


    binding.scanLine.isVisible = type == BottomButtonType.SCAN
    binding.scanIcon.setColorFilter(if (type == BottomButtonType.SCAN) colorActive else colorInactive)
    binding.scanText.setTextColor(if (type == BottomButtonType.SCAN) colorActive else colorInactive)
    binding.scanBtn.setOnClickListener {
        if (this !is ScanFragment) {
            findNavController().navigate(NavGraphDirections.startScanFragmentClear())
        }
    }

    binding.purseLine.isVisible = type == BottomButtonType.PURSE
    binding.purseIcon.setColorFilter(if (type == BottomButtonType.PURSE) colorActive else colorInactive)
    binding.purseText.setTextColor(if (type == BottomButtonType.PURSE) colorActive else colorInactive)
    binding.purseBtn.setOnClickListener {
        if (this !is CardsFragment) {
            findNavController().navigate(NavGraphDirections.startCardsFragmentClear())
        }
    }
}