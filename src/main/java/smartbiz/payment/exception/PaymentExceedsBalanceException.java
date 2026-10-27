package smartbiz.payment.exception;

import java.math.BigDecimal;

public class PaymentExceedsBalanceException extends RuntimeException {

    public PaymentExceedsBalanceException(BigDecimal amount, BigDecimal balance) {
        super("Payment of " + amount.toPlainString()
                + " exceeds the outstanding balance of " + balance.toPlainString());
    }
}