package com.socialseller.hfreseller.ui.bottommodelsheet

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.adapter.premiumplan.PremiumPlanAdapter
import com.socialseller.hfreseller.data.model.premiumplan.Plans
import com.socialseller.hfreseller.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PremiumPlanBottomSheet(
    private val plans: List<Plans>,
    private val onPlanSelected: (Plans) -> Unit
) : BottomSheetDialogFragment() {

    @Inject
    lateinit var preferenceManager: PreferenceManager
    @Inject
    lateinit var adapter: PremiumPlanAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.bottomsheet_premium_plans, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerPlans)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter.submitList(plans) {
            onPlanSelected(it)
            dismiss()
        }

        recyclerView.adapter = adapter
        return view
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            setCanceledOnTouchOutside(true)
        }
    }
}