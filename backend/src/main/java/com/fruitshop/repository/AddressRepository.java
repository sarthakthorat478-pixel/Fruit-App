package com.fruitshop.repository;

import com.fruitshop.model.Address;
import com.fruitshop.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByUserOrderByDefaultAddressDescIdDesc(User user);

    List<Address> findByUserAndDefaultAddressTrue(User user);
}
