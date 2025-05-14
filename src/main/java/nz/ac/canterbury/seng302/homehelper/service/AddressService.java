package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Address;
import nz.ac.canterbury.seng302.homehelper.repository.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AddressService {
    private final AddressRepository addressRepository;

    @Autowired
    public AddressService(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    /**
     * Saves an address to persistence, by either updating the given address with the given fields
     * or by creating a new object with the given fields
     * @param addressToUpdate original Address object to update, null if new address
     * @param streetAddress new street address
     * @param suburb new suburb
     * @param city new city
     * @param country new country
     * @param postcode new postcode
     * @return saved Address Entity
     */
    public Address save(Address addressToUpdate, String streetAddress, String suburb, String city, String country, String postcode) {
        if (addressToUpdate == null) {
            addressToUpdate = new Address(streetAddress, suburb, city, country, postcode);
        } else {
            addressToUpdate.setCity(city);
            addressToUpdate.setCountry(country);
            addressToUpdate.setStreetAddress(streetAddress);
            addressToUpdate.setSuburb(suburb);
            addressToUpdate.setPostcode(postcode);
        }
        return addressRepository.save(addressToUpdate);
    }
}
