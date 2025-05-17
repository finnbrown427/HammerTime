package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Address;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * User repository accessory using Spring's @Link{CrudRepository}.
 * These methods are provided without need for us to write implementation
 */
@Repository
public interface AddressRepository extends CrudRepository<Address, Long> {
}
