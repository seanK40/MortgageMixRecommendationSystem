package mortgage.engine;

import java.util.ArrayList;
import java.util.List;
import mortgage.model.MortgageMix;

public class ParetoManager {

    public void calculateRanking(List<MortgageMix> population) {
        for (MortgageMix p : population) {
            int dominationCount = 0;

            for (MortgageMix q : population) {
                if (dominates(q, p)) {
                    dominationCount++;
                }
            }
            
            if (dominationCount == 0) {
                p.setRank(1);
            } else {
                p.setRank(dominationCount + 1);
            }
        }
    }

    private boolean dominates(MortgageMix p, MortgageMix q) {
        boolean atLeastAsGood = p.getScore("TotalCost") <= q.getScore("TotalCost") &&
                               p.getScore("RiskScore") <= q.getScore("RiskScore");
        
        boolean strictlyBetter = p.getScore("TotalCost") < q.getScore("TotalCost") ||
                                p.getScore("RiskScore") < q.getScore("RiskScore");
                                
        return atLeastAsGood && strictlyBetter;
    }

    public void calculateCrowdingDistance(List<MortgageMix> frontier) {
        int n = frontier.size();
        if (n <= 2) {
            for (MortgageMix m : frontier) m.setCrowdingDistance(Double.MAX_VALUE);
            return;
        }

        for (MortgageMix m : frontier) m.setCrowdingDistance(0);

        frontier.sort((a, b) -> Double.compare(a.getScore("TotalCost"), b.getScore("TotalCost")));
        
        frontier.get(0).setCrowdingDistance(Double.MAX_VALUE);
        frontier.get(n - 1).setCrowdingDistance(Double.MAX_VALUE);

        double minCost = frontier.get(0).getScore("TotalCost");
        double maxCost = frontier.get(n - 1).getScore("TotalCost");

        if (maxCost - minCost == 0) return;

        for (int i = 1; i < n - 1; i++) {
            double distance = frontier.get(i).getCrowdingDistance() +
                              (frontier.get(i + 1).getScore("TotalCost") - frontier.get(i - 1).getScore("TotalCost")) / (maxCost - minCost);
            frontier.get(i).setCrowdingDistance(distance);
        }
    }
}