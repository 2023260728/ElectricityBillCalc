package com.example.electricitybillcalc;

public class BillCalculator {

    public static double calculateTotalCharges(double units) {
        if (units <= 0.0) {
            return 0.0;
        }

        double remaining = units;
        double total = 0.0;

        double block1 = Math.min(remaining, 200.0);
        total += block1 * 0.218;
        remaining -= block1;

        if (remaining > 0.0) {
            double block2 = Math.min(remaining, 100.0);
            total += block2 * 0.334;
            remaining -= block2;
        }

        if (remaining > 0.0) {
            double block3 = Math.min(remaining, 300.0);
            total += block3 * 0.516;
            remaining -= block3;
        }

        if (remaining > 0.0) {
            double block4 = Math.min(remaining, 300.0);
            total += block4 * 0.546;
            remaining -= block4;
        }

        if (remaining > 0.0) {
            total += remaining * 0.546;
        }

        return total;
    }

    public static double calculateFinalCost(double totalCharges, double rebatePercent) {
        double clampedRebate = Math.max(0.0, Math.min(100.0, rebatePercent));
        return totalCharges - (totalCharges * (clampedRebate / 100.0));
    }
}