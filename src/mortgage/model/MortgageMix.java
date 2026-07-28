package mortgage.model;

import java.util.*;

public class MortgageMix {
    private List<MortgageRoute> routes = new ArrayList<>();
    private Map<String, Double> fitnessScores = new HashMap<>();
    private int rank = 0;
    private double crowdingDistance = 0.0;

    public MortgageMix() {}

    // מתודות בסיסיות דחוסות
    public void addRoute(MortgageRoute r) { routes.add(r); }
    public List<MortgageRoute> getRoutes() { return routes; }
    public void setScore(String obj, double val) { fitnessScores.put(obj, val); }
    public double getScore(String obj) { return fitnessScores.getOrDefault(obj, 0.0); }
    public int getRank() { return rank; }
    public void setRank(int r) { rank = r; }
    public double getCrowdingDistance() { return crowdingDistance; }
    public void setCrowdingDistance(double d) { crowdingDistance = d; }

    // חישובים דחוסים באמצעות Streams
    public double getTotalPrincipal() {
        return routes.stream().mapToDouble(MortgageRoute::getPrincipal).sum();
    }

    public double getTotalInterest() {
        return routes.stream().mapToDouble(r -> r.getPrincipal() * (r.getAnnualInterest() / 100)).sum();
    }

    // --- המתודות החסרות שביקשת ---

    /**
     * מחשב את ההחזר החודשי הכולל של כל המסלולים בתמהיל.
     * משתמש בנוסחת שפיצר בסיסית לצורך התצוגה.
     */
    public double getMonthlyRepayment() {
        return routes.stream().mapToDouble(r -> {
            double monthlyRate = (r.getAnnualInterest() / 100) / 12;
            int months = r.getDurationMonths();
            if (monthlyRate <= 0) return r.getPrincipal() / months;
            return r.getPrincipal() * (monthlyRate * Math.pow(1 + monthlyRate, months)) / (Math.pow(1 + monthlyRate, months) - 1);
        }).sum();
    }

    /**
     * מחזיר ציון אופטימיזציה משוקלל (למשל ממוצע של כל ה-Fitness Scores).
     * זה מה שה-GUI יציג בעמודת הציון.
     */
    public double getFitnessScore() {
        return fitnessScores.values().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }
}