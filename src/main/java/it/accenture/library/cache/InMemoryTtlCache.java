package it.accenture.library.cache;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cache in-memory generica con scadenza TTL per ogni entry.
 *
 * @param <K> tipo della chiave
 * @param <V> tipo del valore
 */
public class InMemoryTtlCache<K, V> {

    private final long ttlSeconds;
    private final Clock clock;
    private final Map<K, CacheEntry<V>> store = new ConcurrentHashMap<>();

    public InMemoryTtlCache(long ttlSeconds) {
        this(ttlSeconds, Clock.systemUTC());
    }

    public InMemoryTtlCache(long ttlSeconds, Clock clock) {
        this.ttlSeconds = ttlSeconds;
        this.clock = clock;
    }

    /**
     * Restituisce il valore associato alla chiave, se presente e non scaduto.
     */
    public Optional<V> get(K key) {
        CacheEntry<V> entry = store.get(key);
        if (entry == null) {
            return Optional.empty();
        }
        if (isExpired(entry)) {
            store.remove(key);
            return Optional.empty();
        }
        return Optional.of(entry.value());
    }

    /**
     * Inserisce un valore nella cache con il TTL configurato.
     */
    public void put(K key, V value) {
        store.put(key, new CacheEntry<>(value, Instant.now(clock)));
    }

    /**
     * Rimuove tutte le entry scadute dalla cache.
     */
    public void evictExpired() {
        store.entrySet().removeIf(e -> isExpired(e.getValue()));
    }

    /**
     * Svuota completamente la cache.
     */
    public void clear() {
        store.clear();
    }

    private boolean isExpired(CacheEntry<?> entry) {
        return entry.insertedAt().plusSeconds(ttlSeconds).isBefore(Instant.now(clock));
    }

    private record CacheEntry<V>(V value, Instant insertedAt) {
    }
}
