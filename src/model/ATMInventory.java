package model;

import java.util.HashMap;
import java.util.Map;

public class ATMInventory {
    private Map<CashType, Integer> cashInventory;

    public ATMInventory() {
        cashInventory = new HashMap<>();
        initializeInventory();
    }

    private void initializeInventory() {
        cashInventory.put(CashType.BILL_100, 10);
        cashInventory.put(CashType.BILL_50, 10);
        cashInventory.put(CashType.BILL_20, 20);
        cashInventory.put(CashType.BILL_10, 30);
        cashInventory.put(CashType.BILL_5, 20);
        cashInventory.put(CashType.BILL_1, 50);
    }

    public int getTotalCash() {
        int total = 0;
        for (Map.Entry<CashType, Integer> entry : cashInventory.entrySet()) {
            total += entry.getKey().value * entry.getValue();
        }
        return total;
    }

    public boolean hasSufficientCash(int amount) {
        return getTotalCash() >= amount;
    }

    public Map<CashType, Integer> dispenseCash(int amount) {
        if (!hasSufficientCash(amount)) return null;

        Map<CashType, Integer> dispensedCash = new HashMap<>();
        int remaining = amount;

        for (CashType type : CashType.values()) {
            int count = Math.min(remaining / type.value, cashInventory.get(type));
            if (count > 0) {
                dispensedCash.put(type, count);
                remaining -= count * type.value;
                cashInventory.put(type, cashInventory.get(type) - count);
            }
        }

        if (remaining > 0) {
            for (Map.Entry<CashType, Integer> entry : dispensedCash.entrySet()) {
                cashInventory.put(entry.getKey(), cashInventory.get(entry.getKey()) + entry.getValue());
            }
            return null;
        }

        return dispensedCash;
    }

    public void addCash(CashType cashType, int count) {
        cashInventory.put(cashType, cashInventory.getOrDefault(cashType, 0) + count);
    }
}
