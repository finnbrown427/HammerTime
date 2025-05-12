package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;

@Repository
public interface TagRepository extends CrudRepository<Tag, Long> {
    @Query("SELECT t  FROM Tag t where t.name = :tagName")
    Tag findByTagName(@Param("tagName") String tagName);
}
