package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.ShippingAddress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShippingAddressRepo extends JpaRepository<ShippingAddress, Long> {
}
