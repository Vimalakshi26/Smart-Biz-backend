package smartbiz.invoice.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "invoice_sequences")
public class InvoiceSequence {

    @Id
    @Column(name = "seq_year")
    private Integer year;

    @Column(name = "last_number", nullable = false)
    private Integer lastNumber = 0;

    public InvoiceSequence() {
    }

    public Integer getYear() {
        return year;
    }

    public Integer getLastNumber() {
        return lastNumber;
    }

    public void setLastNumber(Integer lastNumber) {
        this.lastNumber = lastNumber;
    }
}