package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Address;
import nz.ac.canterbury.seng302.homehelper.repository.AddressRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.AddressService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;


public class AddressServiceTest {
    private static AddressService addressService;
    private static AddressRepository addressRepositorySpy;
    private static RenovationRecordService renovationRecordService;
    private static AccountService accountService;

    private final String STREET_1 = "1 test st";
    private final String SUBURB_1 = "Test suburb";
    private final String CITY_1 = "Testville";
    private final String COUNTRY_1 = "TestLand";
    private final String POSTAL_CODE_1 = "8041";

    private final String STREET_2 = "2 unit st";
    private final String SUBURB_2 = "Unit suburb";
    private final String CITY_2 = "Unitville";
    private final String COUNTRY_2 = "UnitLand";
    private final String POSTAL_CODE_2 = "5010";

    private final String EMPTY_STREET = "";
    private final String EMPTY_SUBURB = "";
    private final String EMPTY_CITY = "";
    private final String EMPTY_COUNTRY = "";
    private final String EMPTY_POSTAL_CODE = "";

    @BeforeAll
    static void initMocks() {
        addressRepositorySpy = Mockito.mock(AddressRepository.class);
        renovationRecordService = Mockito.mock(RenovationRecordService.class);
        accountService = Mockito.mock(AccountService.class);
        addressService = new AddressService(addressRepositorySpy, renovationRecordService, accountService);
    }

    @BeforeEach
    void resetMocks() {
        Mockito.reset(addressRepositorySpy);
    }

    @Test
    public void saveAddress_NoAddressToUpdate_CreatesNewAddress() {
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

    @Test
    public void saveAddress_ExistingAddressToUpdate_UpdatesExistingAddress() {
        Address initialAddress = new Address(STREET_1, SUBURB_1, CITY_1, COUNTRY_1, POSTAL_CODE_1);
        Address expectedAddress = new Address(STREET_2, SUBURB_2, CITY_2, COUNTRY_2, POSTAL_CODE_2);
        when(addressRepositorySpy.save(any(Address.class))).thenReturn(expectedAddress);

        Address address = addressService.save(initialAddress, STREET_2, SUBURB_2, CITY_2, COUNTRY_2, POSTAL_CODE_2);
        Assertions.assertEquals(address.getStreetAddress(), expectedAddress.getStreetAddress());
        Assertions.assertEquals(address.getSuburb(), expectedAddress.getSuburb());
        Assertions.assertEquals(address.getCity(), expectedAddress.getCity());
        Assertions.assertEquals(address.getCountry(), expectedAddress.getCountry());
        Assertions.assertEquals(address.getPostcode(), expectedAddress.getPostcode());
        verify(addressRepositorySpy, times(1)).save(any(Address.class));
    }

    @Test
    public void saveEmptyAddress_NoAddressToUpdate_ReturnsNullAndNoUpdate() {
        Address returnedAddress = addressService.save(null, EMPTY_STREET, EMPTY_SUBURB, EMPTY_CITY , EMPTY_COUNTRY , EMPTY_POSTAL_CODE);
        verify(addressRepositorySpy, never()).save(any(Address.class));
        Assertions.assertNull(returnedAddress);
    }

    @Test
    public void saveEmptyAddress_ExistingAddressToUpdate_DeletesExistingAddress() {
        Address initialAddress = new Address(STREET_1, SUBURB_1, CITY_1, COUNTRY_1, POSTAL_CODE_1);
        Address returnedAddress = addressService.save(initialAddress, EMPTY_STREET, EMPTY_SUBURB, EMPTY_CITY , EMPTY_COUNTRY , EMPTY_POSTAL_CODE);
        verify(addressRepositorySpy, times(1)).delete(any(Address.class));
        Assertions.assertNull(returnedAddress);
    }

    @Test
    public void testCheckEmpty_AllEmptyFields_ReturnsTrue () {
        boolean emptyCheck = addressService.checkEmptyAddress(EMPTY_STREET, EMPTY_SUBURB, EMPTY_CITY , EMPTY_COUNTRY , EMPTY_POSTAL_CODE);
        Assertions.assertTrue(emptyCheck);
    }

    @Test
    public void testCheckEmpty_SomeEmptyFields_ReturnsFalse () {
        boolean emptyCheck = addressService.checkEmptyAddress(STREET_1, SUBURB_1, EMPTY_CITY , EMPTY_COUNTRY , EMPTY_POSTAL_CODE);
        Assertions.assertFalse(emptyCheck);
    }

    @Test
    public void testCheckEmpty_AllValidFields_ReturnsFalse () {
        boolean emptyCheck = addressService.checkEmptyAddress(STREET_1, SUBURB_1, CITY_1 , CITY_2 , POSTAL_CODE_1);
        Assertions.assertFalse(emptyCheck);
    }
}
