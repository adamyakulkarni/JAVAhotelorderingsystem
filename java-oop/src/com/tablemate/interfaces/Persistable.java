package com.tablemate.interfaces;

/**
 * Contract for entities that serialize themselves to a human-readable record line.
 */
public interface Persistable {
    String serializeRecord();
}
