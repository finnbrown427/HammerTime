package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Address;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.AddressRepository;
import nz.ac.canterbury.seng302.homehelper.service.AddressService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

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
    static void initMocks(){
        addressRepositorySpy = Mockito.mock(AddressRepository.class);
        addressService = new AddressService(addressRepositorySpy);
    }

    @BeforeEach
    void resetMocks() {
        Mockito.reset(addressRepositorySpy);
    }

    @Test
    public void checkAddressIsOwned_AddressNotPresent_NoAddressDeleted(){
        Address address = new Address(STREET_1, SUBURB_1, CITY_1, COUNTRY_1, POSTAL_CODE_1);
        address.setId(1L);
        when(addressRepositorySpy.findById(1L)).thenReturn(Optional.empty());

        addressService.checkAddressIsOwned(address);

        verify(addressRepositorySpy, never()).delete(any(Address.class));
    }

    @Test
    public void checkAddressIsOwned_AddressPresentNoAccountOrRecord_AddressDeleted(){
        Address address = new Address(STREET_1, SUBURB_1, CITY_1, COUNTRY_1, POSTAL_CODE_1);
        address.setId(2L);
        when(addressRepositorySpy.findById(2L)).thenReturn(Optional.of(address));

        addressService.checkAddressIsOwned(address);

        verify(addressRepositorySpy, times(1)).delete(any(Address.class));
    }

    @Test
    public void checkAddressIsOwned_AddressPresentNoAccountAndARecord_NoAddressDeleted(){
        Address address = new Address(STREET_1, SUBURB_1, CITY_1, COUNTRY_1, POSTAL_CODE_1);
        address.setId(2L);
        Account account = Mockito.mock(Account.class);
        RenovationRecord renovationRecord = new RenovationRecord("test","description go here", List.of(), account, null);
        address.setRenovationRecord(renovationRecord);
        when(addressRepositorySpy.findById(2L)).thenReturn(Optional.of(address));

        addressService.checkAddressIsOwned(address);

        verify(addressRepositorySpy, never()).delete(any(Address.class));
    }

    @Test
    public void checkAddressIsOwned_AddressPresentInAccountAndNoRecord_NoAddressDeleted(){
        Address address = new Address(STREET_1, SUBURB_1, CITY_1, COUNTRY_1, POSTAL_CODE_1);
        address.setId(2L);
        Account account = Mockito.mock(Account.class);
        address.setAccount(account);
        when(addressRepositorySpy.findById(2L)).thenReturn(Optional.of(address));

        addressService.checkAddressIsOwned(address);

        verify(addressRepositorySpy, never()).delete(any(Address.class));
    }

    @Test
    public void checkAddressIsOwned_AddressPresentInAccountAndARecord_NoAddressDeleted(){
        Address address = new Address(STREET_1, SUBURB_1, CITY_1, COUNTRY_1, POSTAL_CODE_1);
        address.setId(2L);
        Account account = Mockito.mock(Account.class);
        RenovationRecord renovationRecord = new RenovationRecord("test","description go here", List.of(), account, null);
        address.setRenovationRecord(renovationRecord);
        address.setAccount(account);
        when(addressRepositorySpy.findById(2L)).thenReturn(Optional.of(address));

        addressService.checkAddressIsOwned(address);
    }

    @Test
    public void checkAddressIsOwned_NullAddress_NoAccountDeleted(){
        addressService.checkAddressIsOwned(null);
        verify(addressRepositorySpy, never()).delete(any(Address.class));
    }


}
