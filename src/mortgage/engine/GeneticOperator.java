package mortgage.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import mortgage.model.MortgageMix;
import mortgage.model.MortgageRoute;

public class GeneticOperator {
    private Random random = new Random();

   
    public MortgageMix crossover(MortgageMix p1, MortgageMix p2, double targetAmount) {
        MortgageMix child = new MortgageMix();
        int size = Math.min(p1.getRoutes().size(), p2.getRoutes().size());
        
        // ערבוב גנטי
        for (int i = 0; i < size; i++) {
            MortgageRoute r = (new Random().nextBoolean()) ? p1.getRoutes().get(i) : p2.getRoutes().get(i);
            child.addRoute(new MortgageRoute(r.getType(), r.getPrincipal(), r.getAnnualInterest(), r.getDurationMonths(), r.isLinked()));
        }

        // נרמול - תיקון הסכומים כך שיסתכמו בדיוק ל-targetAmount
        double currentTotal = child.getTotalPrincipal();
        if (currentTotal > 0) {
            double factor = targetAmount / currentTotal;
            for (MortgageRoute r : child.getRoutes()) {
                r.setPrincipal(r.getPrincipal() * factor);
            }
        }
        return child;
    }

  
    public void mutate(MortgageMix mix) {
        if (mix.getRoutes().size() < 2) return;

       
        int i = random.nextInt(mix.getRoutes().size());
        int j = random.nextInt(mix.getRoutes().size());
        
        if (i != j) {
            double shift = mix.getRoutes().get(i).getPrincipal() * 0.05;
            
        }
    }
}