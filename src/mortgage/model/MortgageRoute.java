package mortgage.model;

import java.util.Objects;

public class MortgageRoute {
    private String type;
    private double principal;
    private double annualInterest;
    private int durationMonths;
    private boolean isLinked;

    
    
    
    public MortgageRoute(String type, double annualInterest, int durationYears) {
        this.type = type;
        this.annualInterest = annualInterest;
        this.durationMonths = durationYears * 12;
        this.principal = 0.0;
        this.isLinked = false;
    }
    
    public MortgageRoute(String type, double principal, double annualInterest, int durationMonths, boolean isLinked) {
        this.type = type;
        this.principal = principal;
        this.annualInterest = annualInterest;
        this.durationMonths = durationMonths;
        this.isLinked = isLinked;
    }

    public String getType() { return type; }
    public double getPrincipal() { return principal; }
    public double getAnnualInterest() { return annualInterest; }
    public int getDurationMonths() { return durationMonths; }
    public boolean isLinked() { return isLinked; }

    public String getRouteSignature() {
        return type + "_" + durationMonths + "_" + String.format("%.2f", annualInterest) + "_" + isLinked;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MortgageRoute that = (MortgageRoute) o;
        return Double.compare(that.principal, principal) == 0 &&
                Double.compare(that.annualInterest, annualInterest) == 0 &&
                durationMonths == that.durationMonths &&
                isLinked == that.isLinked &&
                Objects.equals(type, type);
    }
    
    public void setPrincipal(double principal) {
        this.principal = principal;
    }

    public void setAnnualInterest(double rate) {
        this.annualInterest = rate;
    }
    

    @Override
    public int hashCode() {
        return Objects.hash(type, principal, annualInterest, durationMonths, isLinked);
    }
}