package com.socialseller.hfreseller.adapter.address

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.hfreseller.data.model.address.Address
import com.socialseller.hfreseller.databinding.ItemSavedAddressesBinding

class AddressSavedAdapter(
    private var addresses: List<Address>,
    private val onDeleteAddress: (Address) -> Unit,
    private val onEditAddress: (Address) -> Unit
) : RecyclerView.Adapter<AddressSavedAdapter.AddressViewHolder>(){

    inner class AddressViewHolder(val binding: ItemSavedAddressesBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(address: Address) {
            binding.tvName.text = address.name ?: "No Name"
            binding.tvPhone.text = "${address.countryCode ?: ""} ${address.phone ?: ""}".trim()
            binding.tvAddress.text =
                "${address.houseNumber}, ${address.addressLine1}, ${address.addressLine2 ?: ""}, " +
                        "${address.area ?: ""}, ${address.city}, ${address.state} - ${address.pincode}, ${address.country}"

            // ✅ Set up delete click
            binding.deleteIcon.setOnClickListener {
                onDeleteAddress(address)
            }

            // ✅ Set up edit click
            binding.editIcon.setOnClickListener {
                onEditAddress(address)
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddressViewHolder {
        val binding =
            ItemSavedAddressesBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AddressViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AddressViewHolder, position: Int) {
        holder.bind(addresses[position])
    }

    override fun getItemCount(): Int = addresses.size

    fun updateData(newAddresses: List<Address>) {
        addresses = newAddresses
        notifyDataSetChanged()
    }
}