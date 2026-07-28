package mortgage.logic;

import mortgage.model.MortgageMix;
import mortgage.model.MortgageRoute;
import mortgage.model.User;

public class FinancialSimulator {
    private CalculationCache cache;
    private double targetAmount;

    public FinancialSimulator(CalculationCache cache, double targetAmount) {
        this.cache = cache;
        this.targetAmount = targetAmount; // Fixed: Now correctly assigns the passed value
    }

    public double getTargetAmount() {
        return this.targetAmount;
    }

    /**
     * Updated simulate method to include UserProfile for Socio-Economic fitness.
     */
    public void simulate(MortgageMix mix, User user) {
        double totalInterestAllTracks = 0;
        double totalMonthlyPayment = 0;

        for (MortgageRoute route : mix.getRoutes()) {
            double[] schedule = getOrCalculateSchedule(route);
            
            // Total cost is the sum of all payments in the schedule
            double totalPaidForRoute = calculateTotalRouteCost(schedule);
            totalInterestAllTracks += (totalPaidForRoute - route.getPrincipal());
            
            // Track the monthly payment for sustainability checks
            totalMonthlyPayment += schedule[0];
        }

        // Objective 1: Minimize Total Interest Cost
        mix.setScore("TotalCost", totalInterestAllTracks);
        
        // Objective 2: Maximize Sustainability (Minimize this score)
        double sustainabilityScore = calculateSustainability(user, totalMonthlyPayment);
        mix.setScore("Sustainability", sustainabilityScore);
    }

    /**
     * Logic to calculate the "Socio-Economic Risk" based on user demographics.
     */
    private double calculateSustainability(User user, double monthlyPayment) {
        // Disposable income calculation
        double disposable = user.getMonthlyIncome() - user.getMonthlyExpenses();
        
        // Base risk: Percentage of disposable income consumed by the mortgage
        double ratioScore = (monthlyPayment / disposable) * 100;

        // Family Status Penalty: Higher stability required for families with kids
        double familyAdjustment = 0;
        if (user.getFamilyStatus().contains("Children")) {
            familyAdjustment = 15.0; 
        }

        // Employment Sector Bonus: Reward job security (Public sector/Long tenure)
        double stabilityBonus = 0;
        if (user.getEmploymentSector().equalsIgnoreCase("Public")) {
            stabilityBonus = 10.0;
        }
        if (user.getYearsInCurrentJob() > 5) {
            stabilityBonus += 5.0;
        }

        return ratioScore + familyAdjustment - stabilityBonus;
    }

    private double[] getOrCalculateSchedule(MortgageRoute route) {
        if (cache.hasRoute(route)) {
            return cache.getSchedule(route);
        }

        double[] schedule = new double[route.getDurationMonths()];
        double r = (route.getAnnualInterest() / 100) / 12;
        double p = route.getPrincipal();
        int n = route.getDurationMonths();

        double monthlyPayment = (r > 0) 
            ? p * (r * Math.pow(1 + r, n)) / (Math.pow(1 + r, n) - 1)
            : p / n;

        for (int i = 0; i < n; i++) {
            schedule[i] = monthlyPayment;
        }

        cache.cacheRoute(route, schedule);
        return schedule;
    }

    private double calculateTotalRouteCost(double[] schedule) {
        double sum = 0;
        for (double p : schedule) {
            sum += p;
        }
        return sum;
    }
}