package mortgage.logic;

import mortgage.model.MortgageMix;
import mortgage.model.MortgageRoute;
import mortgage.model.User;

import java.util.ArrayList;
import java.util.List;

public class ScenarioManager {
    private List<Double> interestRateTrend;
    private List<Double> inflationTrend;

    public ScenarioManager() {
        this.interestRateTrend = new ArrayList<>();
        this.inflationTrend = new ArrayList<>();
        initializeDefaultScenario();
    }

    private void initializeDefaultScenario() {
        for (int i = 0; i < 360; i++) {
            interestRateTrend.add(0.0);
            inflationTrend.add(0.02 / 12); 
        }
    }
    
    public double calculateStressTest(MortgageMix mix, User user) {
        double stressedMonthlyPayment = 0;

        for (MortgageRoute route : mix.getRoutes()) {
            double rate = route.getAnnualInterest();
            // If the route is "Linked" (Variable), it goes up in a crisis
            if (route.isLinked()) {
                rate += 2.0; 
            }
            
            // Re-calculate payment with the higher rate
            stressedMonthlyPayment += (route.getPrincipal() * (rate / 100) / 12);
            
            double disposable = user.getMonthlyIncome() - user.getMonthlyExpenses();
            
            // If the payment exceeds 60% of disposable income in a crisis, it's high risk
            if (stressedMonthlyPayment > (disposable * 0.6)) {
                return 100.0; // High Failure Risk
            }
        }
        return 0.0; // Stable
        }
        

    public void updateScenario(List<Double> newInterestTrend, List<Double> newInflationTrend) {
        this.interestRateTrend = newInterestTrend;
        this.inflationTrend = newInflationTrend;
    }

    public double getInterestAdjustment(int month) {
        return interestRateTrend.get(Math.min(month, interestRateTrend.size() - 1));
    }

    public double getInflationAdjustment(int month) {
        return inflationTrend.get(Math.min(month, inflationTrend.size() - 1));
    }
    
}