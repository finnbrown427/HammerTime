package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Transaction;
import nz.ac.canterbury.seng302.homehelper.entity.TransactionType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends CrudRepository<Transaction, Long> {

    @Query("SELECT a FROM Transaction a WHERE a.account.id = :id ORDER BY a.date DESC, a.time DESC")
    List<Transaction> findByAccountId(@Param("id") Long id);

    @Query("SELECT a FROM Transaction a WHERE a.account.id = :id AND a.type = :tType ORDER BY a.date DESC, a.time DESC")
    List<Transaction> findByAccountAndTransactionTypeAndDateRange(@Param("id") Long accountId, @Param("tType") TransactionType tType);
}