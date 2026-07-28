package mortgage.model;

public class User {
	private double totalLoanAmount;
    private double downPayment;
    private double propertyValue;
    private double monthlyIncome;
    private String familyStatus;
    private int dependents;
    private String employmentSector;
    private int yearsInCurrentJob; 
    private double monthlyExpenses;

   
    public User(double propertyValue, double downPayment, double monthlyIncome, 
                String familyStatus, int dependents, String employmentSector, 
                int yearsInCurrentJob, double monthlyExpenses) {
        this.propertyValue = propertyValue;
        this.downPayment = downPayment;
        this.monthlyIncome = monthlyIncome;
        this.familyStatus = familyStatus;
        this.dependents = dependents;
        this.employmentSector = employmentSector;
        this.yearsInCurrentJob = yearsInCurrentJob;
        this.monthlyExpenses = monthlyExpenses;
    }

    public User() {}

    
    public double getPropertyValue() { return propertyValue; }
    public double getDownPayment() { return downPayment; }
    public double getMonthlyIncome() { return monthlyIncome; }
    public double getTotalLoanAmount() { return this.propertyValue - this.downPayment; }
    public String getFamilyStatus() { return familyStatus; }
    public int getDependents() { return dependents; }
    public String getEmploymentSector() { return employmentSector; }
    public int getYearsInCurrentJob() { return yearsInCurrentJob; }
    public double getMonthlyExpenses() { return monthlyExpenses; }

}