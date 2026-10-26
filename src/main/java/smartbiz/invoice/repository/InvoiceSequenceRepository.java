package smartbiz.invoice.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import smartbiz.invoice.entity.InvoiceSequence;

public interface InvoiceSequenceRepository extends JpaRepository<InvoiceSequence, Integer> {

    @Modifying
    @Query(value = "INSERT IGNORE INTO invoice_sequences (seq_year, last_number) "
                 + "VALUES (:year, 0)", nativeQuery = true)
    void insertIfAbsent(@Param("year") int year);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from InvoiceSequence s where s.year = :year")
    Optional<InvoiceSequence> findForUpdate(@Param("year") int year);
}