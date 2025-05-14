package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Address;
import nz.ac.canterbury.seng302.homehelper.repository.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AddressService {
    private final AddressRepository addressRepository;

    @Autowired
    public AddressService(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    public Address save(Address address) {
        return addressRepository.save(address);
    }

    /**
     * Ensures addressToDelete exists and not null before deleting
     * @param addressToDelete address to delete
     */
    public void deleteAddress(Address addressToDelete) {
        if (addressToDelete != null && addressRepository.existsById(addressToDelete.getId())) {
            addressRepository.delete(addressToDelete);
        }
    }
}
