package mortgage.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import mortgage.model.*;
import mortgage.logic.*;

public class NSGAIIEngine {
    private int populationSize;
    private int generations;
    private List<MortgageMix> population;
    private FinancialSimulator simulator;
    private RegulatoryValidator validator;
    private ParetoManager paretoManager;
    private PopulationManager popManager;
    private Random random = new Random();
    private User userProfile;


    private List<MortgageRoute> availableRoutes;

    public NSGAIIEngine(int popSize, int gens, FinancialSimulator sim, RegulatoryValidator val, User user, List<MortgageRoute> routes) {
        this.populationSize = popSize;
        this.generations = gens;
        this.simulator = sim;
        this.validator = val;
        this.userProfile = user; // וודא שזה השם של השדה במחלקה
        this.availableRoutes = routes;
        this.population = new java.util.ArrayList<>(); // פותר את ה-NullPointerException
    }
    
    public void runOptimization() {
        // 1. אתחול האוכלוסייה (מניעת ה-Null שראינו קודם)
        initializePopulation();
        
        for (int i = 0; i < generations; i++) {
            // 2. שלב ה-Evaluation: חישוב ערכי כושר (Fitness) לכל תמהיל
            for (MortgageMix mix : population) {
                // הסימולטור מחשב עלות כוללת וסיכון ומעדכן את ה-Mix
                simulator.simulate(mix, this.userProfile); 
            }
            
            // 3. יצירת דור המשך (Crossover & Mutation)
            List<MortgageMix> offspring = reproduce();
            
            // 4. ולידציה והערכה לילדים החדשים
            for (MortgageMix child : offspring) {
                simulator.simulate(child, this.userProfile);
            }
            
            // 5. איחוד אוכלוסיות (Elitism)
            List<MortgageMix> combined = new ArrayList<>(population);
            combined.addAll(offspring);
            
            // 6. דירוג לפי חזית פארטו (Non-dominated Sorting)
            paretoManager.calculateRanking(combined);
            paretoManager.calculateCrowdingDistance(combined);
            
            // 7. בחירת הניצולים לדור הבא
            population = popManager.selectNextGeneration(combined, populationSize);
        }
    }
    private void initializePopulation() {
        this.population = new ArrayList<>(); // הבטחת רשימה חיה
        double targetAmount = userProfile.getTotalLoanAmount();

        for (int i = 0; i < populationSize; i++) {
            MortgageMix mix = new MortgageMix();
            // חלוקה ראשונית אקראית של הסכום בין המסלולים הקיימים ב-availableRoutes
            for (MortgageRoute routeTemplate : availableRoutes) {
                double randomPart = targetAmount / availableRoutes.size();
                mix.addRoute(new MortgageRoute(routeTemplate.getType(), randomPart, 
                             routeTemplate.getAnnualInterest(), routeTemplate.getDurationMonths(), routeTemplate.isLinked()));
            }
            population.add(mix);
        }
    }

    private List<MortgageMix> reproduce() {
        List<MortgageMix> offspring = new ArrayList<>();
        while (offspring.size() < populationSize) {
            MortgageMix p1 = population.get(random.nextInt(populationSize));
            MortgageMix p2 = population.get(random.nextInt(populationSize));
            
            MortgageMix child = crossover(p1, p2);
            mutate(child);
            
            // Only add to offspring if it meets legal bank requirements
            if (validator.isValid(child, userProfile.getPropertyValue(), userProfile.getMonthlyIncome())) {
                offspring.add(child);
            }
        }
        return offspring;
    }

    private MortgageMix crossover(MortgageMix p1, MortgageMix p2) {
        MortgageMix child = new MortgageMix();
        double targetAmount = userProfile.getPropertyValue() - userProfile.getDownPayment();
        
        // 1. ערבוב מסלולים
        for (int i = 0; i < p1.getRoutes().size(); i++) {
            MortgageRoute selected = (random.nextBoolean()) ? p1.getRoutes().get(i) : p2.getRoutes().get(i);
            child.addRoute(new MortgageRoute(selected.getType(), selected.getPrincipal(), 
                           selected.getAnnualInterest(), selected.getDurationMonths(), selected.isLinked()));
        }

        // 2. נרמול - תיקון הסכום שיהיה שווה בדיוק להלוואה הנדרשת
        double currentTotal = child.getTotalPrincipal();
        double factor = targetAmount / currentTotal;

        for (MortgageRoute r : child.getRoutes()) {
            r.setPrincipal(r.getPrincipal() * factor);
        }
        
        return child;
    }

    private void mutate(MortgageMix mix) {
        if (random.nextDouble() > 0.1 || mix.getRoutes().size() < 2) return;

        // בחירת שני מסלולים אקראיים להחלפת כספים ביניהם
        int idxA = random.nextInt(mix.getRoutes().size());
        int idxB = (idxA + 1) % mix.getRoutes().size();
        
        MortgageRoute rA = mix.getRoutes().get(idxA);
        MortgageRoute rB = mix.getRoutes().get(idxB);

        // הזזה של 5% מהקרן של מסלול א' למסלול ב'
        double shift = rA.getPrincipal() * 0.05;
        rA.setPrincipal(rA.getPrincipal() - shift);
        rB.setPrincipal(rB.getPrincipal() + shift);
    }

    private MortgageMix generateRandomValidMix() {
        MortgageMix mix = new MortgageMix();
        double totalNeeded = simulator.getTargetAmount();
        mix.addRoute(new MortgageRoute("Prime", totalNeeded, 6.0, 360, true));
        return mix;
    }

    public List<MortgageMix> getBestResults() {
        return popManager.getParetoFrontier(population);
    }
}