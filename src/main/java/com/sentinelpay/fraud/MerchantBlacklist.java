package com.sentinelpay.fraud;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory merchant blocklist. In a real system this would be backed by a
 * shared store (DB / cache) and kept current by a feed; it is isolated behind
 * this bean so swapping the backing store touches nothing else.
 */
@Component
public class MerchantBlacklist {

    private final Set<String> blocked = ConcurrentHashMap.newKeySet();

    public MerchantBlacklist() {
        // Seed a few demo merchants.
        blocked.add("MERCH-DARKBAZAAR");
        blocked.add("MERCH-FASTCASH99");
    }

    public boolean contains(String merchantId) {
        return merchantId != null && blocked.contains(merchantId);
    }

    public void add(String merchantId) {
        blocked.add(merchantId);
    }

    public boolean remove(String merchantId) {
        return blocked.remove(merchantId);
    }
}
