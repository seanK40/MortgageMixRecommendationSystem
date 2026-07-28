package mortgage.app;

import java.util.List;
import mortgage.model.MortgageMix;
import mortgage.model.MortgageRoute;

public class RecommendationPresenter {

    public void displayResults(List<MortgageMix> topMixes) {
        if (topMixes.isEmpty()) {
            System.out.println("No valid mortgage recommendations found.");
            return;
        }

        System.out.println("=== OPTIMIZED MORTGAGE RECOMMENDATIONS ===");
        for (int i = 0; i < topMixes.size(); i++) {
            MortgageMix mix = topMixes.get(i);
            System.out.printf("\nOption #%d [Rank: %d]\n", (i + 1), mix.getRank());
            System.out.printf("Total Simulated Cost: $%.2f\n", mix.getScore("TotalCost"));
            System.out.printf("Risk Index: %.2f\n", mix.getScore("RiskScore"));
            System.out.println("Composition:");
            
            for (MortgageRoute route : mix.getRoutes()) {
                System.out.printf(" - %-10s: $%,12.2f at %.2f%% (%d months)\n", 
                    route.getType(), route.getPrincipal(), route.getAnnualInterest(), route.getDurationMonths());
            }
            System.out.println("------------------------------------------");
        }
    }
}