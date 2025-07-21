package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Address;
import nz.ac.canterbury.seng302.homehelper.repository.AddressRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AddressService {
    private final AddressRepository addressRepository;
    private static final Logger logger = LoggerFactory.getLogger(AddressService.class);
    private final RenovationRecordService renovationRecordService;
    private final AccountService accountService;

    @Autowired
    public AddressService(AddressRepository addressRepository, RenovationRecordService renovationRecordService, AccountService accountService) {
        this.addressRepository = addressRepository;
        this.renovationRecordService = renovationRecordService;
        this.accountService = accountService;
    }

    /**
     * Saves an address to persistence, by either updating the given address with the given fields
     * or by creating a new object with the given fields. If all new fields are empty, it will either never create an address
     * or delete the previously set one and return null instead.
     * @param addressToUpdate original Address object to update, null if new address
     * @param streetAddress new street address
     * @param suburb new suburb
     * @param city new city
     * @param country new country
     * @param postcode new postcode
     * @return saved Address Entity
     */
    public Address save(Address addressToUpdate, String streetAddress, String suburb, String city, String country, String postcode) {
        boolean emptyCheck = checkEmptyAddress(streetAddress, suburb, city, country, postcode);
        if (emptyCheck && addressToUpdate == null) {
            return null;
        } else if (addressToUpdate == null) {
            //Implicitly if emptyCheck is false
            addressToUpdate = new Address(streetAddress, suburb, city, country, postcode);
        } else if (!emptyCheck) {
            //Implicitly if addressToUpdate is not null
            addressToUpdate.setCity(city);
            addressToUpdate.setCountry(country);
            addressToUpdate.setStreetAddress(streetAddress);
            addressToUpdate.setSuburb(suburb);
            addressToUpdate.setPostcode(postcode);
        } else {
            //Implicitly if addressToUpdate is not null and emptyCheck is true
            if (addressToUpdate.getRenovationRecord() != null) {
                renovationRecordService.deleteAddressFromRenovationRecord(addressToUpdate.getRenovationRecord());
            } else if (addressToUpdate.getAccount() != null) {
                accountService.deleteAddressFromAccount(addressToUpdate.getAccount());
            }
            addressRepository.delete(addressToUpdate);
            return null;
        }
        return addressRepository.save(addressToUpdate);
    }

    /**
     * Checks to see if all inputs are empty
     * @param streetAddress street address to check
     * @param suburb suburb to check
     * @param city city to check
     * @param country country to check
     * @param postcode postcode to check
     * @return true if empty else false
     */
    public boolean checkEmptyAddress(String streetAddress, String suburb, String city, String country, String postcode) {
        return streetAddress.isEmpty() &&
                suburb.isEmpty() &&
                city.isEmpty() &&
                country.isEmpty() &&
                postcode.isEmpty();
    }


}
