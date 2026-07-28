package mortgage.logic;

import java.util.HashMap;
import java.util.Map;
import mortgage.model.MortgageRoute;

public class CalculationCache {
    private Map<String, double[]> paymentSchedules;

    public CalculationCache() {
        this.paymentSchedules = new HashMap<>();
    }

    public boolean hasRoute(MortgageRoute route) {
        return paymentSchedules.containsKey(route.getRouteSignature());
    }

    public void cacheRoute(MortgageRoute route, double[] schedule) {
        paymentSchedules.put(route.getRouteSignature(), schedule);
    }

    public double[] getSchedule(MortgageRoute route) {
        return paymentSchedules.get(route.getRouteSignature());
    }

    public void clear() {
        paymentSchedules.clear();
    }
}