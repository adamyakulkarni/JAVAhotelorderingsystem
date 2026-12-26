package com.tablemate.util;

import com.tablemate.interfaces.Identifiable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Generic repository with Two Type Parameters <K, V> (Unit 5: Generics & Collections).
 * Uses HashMap for O(1) lookup, TreeMap for sorted iteration, and Iterator traversal.
 */
public class Repository<K extends Comparable<K>, V extends Identifiable> {
    private final Map<K, V> hashIndex = new HashMap<>();
    private final Map<K, V> sortedStore = new TreeMap<>();

    public synchronized void save(K key, V entity) {
        hashIndex.put(key, entity);
        sortedStore.put(key, entity);
    }

    public synchronized V findById(K key) {
        return hashIndex.get(key);
    }

    public synchronized boolean exists(K key) {
        return hashIndex.containsKey(key);
    }

    public synchronized V delete(K key) {
        sortedStore.remove(key);
        return hashIndex.remove(key);
    }

    public synchronized List<V> findAllSorted() {
        List<V> list = new ArrayList<>();
        Iterator<V> it = sortedStore.values().iterator();
        while (it.hasNext()) {
            list.add(it.next());
        }
        return list;
    }

    public synchronized List<V> findAllDescending() {
        List<V> asc = findAllSorted();
        List<V> desc = new ArrayList<>();
        for (int i = asc.size() - 1; i >= 0; i--) {
            desc.add(asc.get(i));
        }
        return desc;
    }

    public synchronized int count() {
        return hashIndex.size();
    }

    public synchronized void clear() {
        hashIndex.clear();
        sortedStore.clear();
    }
}
