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
     * If address is not claimed by any renovation record or , delete it
     * @param addressToCheck id of address to check
     */
    public void checkAddressIsOwned(Address addressToCheck) {
        if (addressToCheck != null) {
            Optional<Address> potentialAddress = addressRepository.findById(addressToCheck.getId());
            if (potentialAddress.isPresent()) {
                Address address = potentialAddress.get();
                if (address.getRenovationRecord() == null && address.getAccount() == null) {
                    addressRepository.delete(address);
                }
            }
        }
    }
}
