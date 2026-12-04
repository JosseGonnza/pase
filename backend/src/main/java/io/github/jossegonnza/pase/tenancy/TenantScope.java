package io.github.jossegonnza.pase.tenancy;

import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

@Component
public class TenantScope {

    private final TransactionTemplate transaction;

    public TenantScope(PlatformTransactionManager transactionManager) {
        this.transaction = new TransactionTemplate(transactionManager);
    }

    public <T> T inRestaurant(long restaurantId, Supplier<T> work) {
        Long previous = TenantContext.get();
        TenantContext.set(restaurantId);
        try {
            return transaction.execute(status -> work.get());
        } finally {
            if (previous != null) {
                TenantContext.set(previous);
            } else {
                TenantContext.clear();
            }
        }
    }
}
