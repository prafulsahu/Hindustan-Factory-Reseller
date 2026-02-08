package com.socialseller.hfreseller.adapter.address

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.hfreseller.data.model.address.Address
import com.socialseller.hfreseller.databinding.ItemAddressBinding

class AddressAdapter(
    private var addresses: List<Address>,
    private val onAddressSelected: (Address) -> Unit
) : RecyclerView.Adapter<AddressAdapter.AddressViewHolder>() {

    private var selectedPosition = RecyclerView.NO_POSITION

    inner class AddressViewHolder(val binding: ItemAddressBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(address: Address, isSelected: Boolean) {
            binding.tvName.text = address.name ?: "No Name"
            binding.tvPhone.text = "${address.countryCode ?: ""} ${address.phone ?: ""}".trim()
            binding.tvAddress.text =
                "${address.houseNumber}, ${address.addressLine1}, ${address.addressLine2 ?: ""}, " +
                        "${address.area ?: ""}, ${address.city}, ${address.state} - ${address.pincode}, ${address.country}"

            binding.radioSelect.isChecked = isSelected

            binding.root.setOnClickListener {
                val previousPosition = selectedPosition
                selectedPosition = adapterPosition
                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedPosition)
                onAddressSelected(address)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddressViewHolder {
        val binding =
            ItemAddressBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AddressViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AddressViewHolder, position: Int) {
        holder.bind(addresses[position], position == selectedPosition)
    }

    override fun getItemCount(): Int = addresses.size

    fun updateData(newAddresses: List<Address>) {
        addresses = newAddresses
        notifyDataSetChanged()
    }
}