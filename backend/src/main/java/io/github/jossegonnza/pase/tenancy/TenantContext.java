package io.github.jossegonnza.pase.tenancy;

public final class TenantContext {

    private static final ThreadLocal<Long> CURRENT_RESTAURANT = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(Long restaurantId) {
        CURRENT_RESTAURANT.set(restaurantId);
    }

    public static Long get() {
        return CURRENT_RESTAURANT.get();
    }

    public static void clear() {
        CURRENT_RESTAURANT.remove();
    }
}
