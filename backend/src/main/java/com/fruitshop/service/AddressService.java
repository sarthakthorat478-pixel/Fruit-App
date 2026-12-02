package com.fruitshop.service;

import com.fruitshop.dto.AddressRequest;
import com.fruitshop.dto.AddressResponse;
import com.fruitshop.exception.ResourceNotFoundException;
import com.fruitshop.model.Address;
import com.fruitshop.model.User;
import com.fruitshop.repository.AddressRepository;
import com.fruitshop.security.CurrentUserProvider;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final CurrentUserProvider currentUserProvider;

    public AddressService(AddressRepository addressRepository, CurrentUserProvider currentUserProvider) {
        this.addressRepository = addressRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public List<AddressResponse> list() {
        return addressRepository.findByUserOrderByDefaultAddressDescIdDesc(currentUserProvider.getCurrentUser())
                .stream().map(AddressResponse::from).toList();
    }

    @Transactional
    public AddressResponse create(AddressRequest req) {
        User user = currentUserProvider.getCurrentUser();
        Address a = new Address();
        a.setUser(user);
        apply(a, req);
        if (a.isDefaultAddress()) {
            clearOtherDefaults(user);
        }
        return AddressResponse.from(addressRepository.save(a));
    }

    @Transactional
    public AddressResponse update(Long id, AddressRequest req) {
        Address a = findOwned(id);
        apply(a, req);
        if (a.isDefaultAddress()) {
            clearOtherDefaults(a.getUser());
        }
        return AddressResponse.from(addressRepository.save(a));
    }

    public void delete(Long id) {
        addressRepository.delete(findOwned(id));
    }

    Address findOwnedEntity(Long id) {
        return findOwned(id);
    }

    private Address findOwned(Long id) {
        User user = currentUserProvider.getCurrentUser();
        Address a = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        if (!a.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Address not found");
        }
        return a;
    }

    private void clearOtherDefaults(User user) {
        for (Address other : addressRepository.findByUserAndDefaultAddressTrue(user)) {
            other.setDefaultAddress(false);
            addressRepository.save(other);
        }
    }

    private void apply(Address a, AddressRequest req) {
        a.setLabel(req.label());
        a.setFullName(req.fullName());
        a.setMobile(req.mobile());
        a.setLine1(req.line1());
        a.setLine2(req.line2());
        a.setCity(req.city());
        a.setState(req.state());
        a.setPincode(req.pincode());
        a.setCountry(req.country() != null && !req.country().isBlank() ? req.country() : "India");
        a.setDefaultAddress(Boolean.TRUE.equals(req.defaultAddress()));
    }
}
