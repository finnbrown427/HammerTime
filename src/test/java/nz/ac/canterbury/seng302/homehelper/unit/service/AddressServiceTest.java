package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Address;
import nz.ac.canterbury.seng302.homehelper.repository.AddressRepository;
import nz.ac.canterbury.seng302.homehelper.service.AddressService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;


public class AddressServiceTest {
    private static AddressService addressService;
    private static AddressRepository addressRepositorySpy;

    private final String STREET_1 = "1 test st";
    private final String SUBURB_1 = "Test suburb";
    private final String CITY_1 = "Testville";
    private final String COUNTRY_1 = "TestLand";
    private final String POSTAL_CODE_1 = "8041";

    @BeforeAll
    static void initMocks() {
        addressRepositorySpy = Mockito.mock(AddressRepository.class);
        addressService = new AddressService(addressRepositorySpy);
    }

    @BeforeEach
    void resetMocks() {
        Mockito.reset(addressRepositorySpy);
    }

    @Test
    public void saveAddress_noAddressToUpdate_shouldCreateNewAddress() {
        Address expectedAddress = new Address(STREET_1, SUBURB_1, CITY_1, COUNTRY_1, POSTAL_CODE_1);
        when(addressRepositorySpy.save(any(Address.class))).thenReturn(expectedAddress);

        Address address = addressService.save(null, STREET_1, SUBURB_1, CITY_1, COUNTRY_1, POSTAL_CODE_1);
        Assertions.assertEquals(address.getStreetAddress(), expectedAddress.getStreetAddress());
        Assertions.assertEquals(address.getSuburb(), expectedAddress.getSuburb());
        Assertions.assertEquals(address.getCity(), expectedAddress.getCity());
        Assertions.assertEquals(address.getCountry(), expectedAddress.getCountry());
        Assertions.assertEquals(address.getPostcode(), expectedAddress.getPostcode());

        verify(addressRepositorySpy, times(1)).save(any(Address.class));

    }

//    @Test
//    public void checkAddressIsOwned_NullAddress_NoAddressDeleted() {
//        addressService.deleteAddress(null);
//        verify(addressRepositorySpy, never()).delete(any(Address.class));
//    }
//
//    @Test
//    public void checkAddressIsOwned_InvalidId_NoAddressDeleted() {
//        Address address = new Address(STREET_1, SUBURB_1, CITY_1, COUNTRY_1, POSTAL_CODE_1);
//        when(addressRepositorySpy.existsById(1L)).thenReturn(false);
//        addressService.deleteAddress(address);
//        verify(addressRepositorySpy, never()).delete(any(Address.class));
//    }
//
//    @Test
//    public void checkAddressIsOwned_ValidAddress_AddressDeleted() {
//        Address address = new Address(STREET_1, SUBURB_1, CITY_1, COUNTRY_1, POSTAL_CODE_1);
//        address.setId(1L);
//        when(addressRepositorySpy.existsById(1L)).thenReturn(true);
//        addressService.deleteAddress(address);
//        verify(addressRepositorySpy, times(1)).delete(any(Address.class));
//    }
}
