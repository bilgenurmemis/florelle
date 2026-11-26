package com.florelle.model;

import java.util.HashSet;
import java.util.Set;

public class FlowerCollection {

    private final Set<Integer> discoveredFlowerIds;

    public FlowerCollection() {
        this(new HashSet<>());
    }

    public FlowerCollection(Set<Integer> discoveredFlowerIds) {
        this.discoveredFlowerIds = discoveredFlowerIds;
    }

    public void discoverFlower(int flowerId) {
        discoveredFlowerIds.add(flowerId);
    }

    public boolean hasDiscovered(int flowerId) {
        return discoveredFlowerIds.contains(flowerId);
    }

    public Set<Integer> getDiscoveredFlowerIds() {
        return Set.copyOf(discoveredFlowerIds);
    }

    public int getDiscoveredCount() {
        return discoveredFlowerIds.size();
    }
}