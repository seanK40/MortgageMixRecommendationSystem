package mortgage.logic;

import mortgage.model.MortgageMix;
import mortgage.model.MortgageRoute;

public class RegulatoryValidator {

    public boolean isValid(MortgageMix mix, double propertyValue, double monthlyIncome) {
        return isLTVValid(mix, propertyValue) && 
               isVariableRateLimitValid(mix) && 
               isRepaymentRatioValid(mix, monthlyIncome);
    }

    private boolean isLTVValid(MortgageMix mix, double propertyValue) {
        double totalLoan = mix.getTotalPrincipal();
        return (totalLoan / propertyValue) <= 0.75;
    }

    private boolean isVariableRateLimitValid(MortgageMix mix) {
        double totalLoan = mix.getTotalPrincipal();
        double variableAmount = 0;

        for (MortgageRoute route : mix.getRoutes()) {
            if (route.getType().equals("Prime") || route.getType().contains("Variable")) {
                variableAmount += route.getPrincipal();
            }
        }

        return (variableAmount / totalLoan) <= 0.66;
    }

    private boolean isRepaymentRatioValid(MortgageMix mix, double monthlyIncome) {
        double totalMonthlyPayment = mix.getMonthlyRepayment(); // שימוש במתודה הקיימת ב-MortgageMix
        return (totalMonthlyPayment / monthlyIncome) <= 0.40;
    }
}