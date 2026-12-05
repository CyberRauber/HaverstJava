package com.nexorural.inventory;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public final class Inventory {
    private final EnumMap<Resource, Integer> items = new EnumMap<>(Resource.class);
    private int coins;
    private final int capacity;

    public Inventory() { this(60, 30); }
    public Inventory(int capacity, int startingCoins) {
        if (capacity < 1 || startingCoins < 0) throw new IllegalArgumentException("Inventário inválido");
        this.capacity = capacity;
        this.coins = startingCoins;
        add(Resource.SEED_WHEAT, 12);
        add(Resource.SEED_CARROT, 3);
    }

    public synchronized int count(Resource resource) { return items.getOrDefault(resource, 0); }
    public int getItemCount(String itemName) {
        try { return count(Resource.valueOf(itemName.trim().toUpperCase())); }
        catch (RuntimeException ex) { throw new IllegalArgumentException("Item desconhecido: " + itemName); }
    }
    public synchronized int usedSlots() { return items.values().stream().mapToInt(Integer::intValue).sum(); }
    public int capacity() { return capacity; }
    public synchronized int coins() { return coins; }

    public synchronized boolean add(Resource resource, int amount) {
        if (resource == null || amount < 0 || usedSlots() + amount > capacity) return false;
        if (amount == 0) return true;
        items.merge(resource, amount, Integer::sum);
        return true;
    }
    public synchronized boolean remove(Resource resource, int amount) {
        if (resource == null || amount < 0 || count(resource) < amount) return false;
        int left = count(resource) - amount;
        if (left == 0) items.remove(resource); else items.put(resource, left);
        return true;
    }
    public synchronized boolean spend(int amount) {
        if (amount < 0 || coins < amount) return false;
        coins -= amount; return true;
    }
    public synchronized void earn(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Valor inválido");
        coins = Math.addExact(coins, amount);
    }
    public synchronized Map<Resource, Integer> snapshot() { return Collections.unmodifiableMap(new EnumMap<>(items)); }
    public synchronized void restore(Map<Resource, Integer> restored, int restoredCoins) {
        if (restoredCoins < 0) throw new IllegalArgumentException("Save inválido: moedas");
        items.clear();
        if (restored != null) for (Map.Entry<Resource,Integer> e : restored.entrySet()) {
            if (e.getValue() == null || e.getValue() < 0) throw new IllegalArgumentException("Save inválido: inventário");
            if (e.getValue() > 0) items.put(e.getKey(), e.getValue());
        }
        if (usedSlots() > capacity) throw new IllegalArgumentException("Save excede a capacidade do inventário");
        coins = restoredCoins;
    }
}
