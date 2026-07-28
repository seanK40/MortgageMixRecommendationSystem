package mortgage.app;

import java.util.List;
import mortgage.model.*;
import mortgage.logic.*;
import mortgage.engine.NSGAIIEngine;
import mortgage.db.BankProductDAO;


public class AppController {
    private NSGAIIEngine engine;
    private FinancialSimulator simulator;
    private RegulatoryValidator validator;
    private CalculationCache cache;
    private ScenarioManager scenarioManager;
    private RecommendationPresenter presenter;
    
    public AppController() {
        this.cache = new CalculationCache();
        this.simulator = new FinancialSimulator(cache, 0);
        this.validator = new RegulatoryValidator();
        this.scenarioManager = new ScenarioManager();
        this.presenter = new RecommendationPresenter();
    }

    public List<MortgageMix> generateRecommendations(User user, int populationSize, int generations) {
        // 1. שליפת המסלולים מה-DB (זה החלק שהיה חסר!)
        BankProductDAO dao = new BankProductDAO();
        List<MortgageRoute> availableRoutes = dao.getAvailableProducts();
        
        // בדיקת בטיחות: אם ה-DB ריק, אל תריץ את האלגוריתם
        if (availableRoutes.isEmpty()) {
            System.err.println("❌ ERROR: No routes found in database. Optimization aborted.");
            return new java.util.ArrayList<>();
        }

        double amountNeeded = user.getPropertyValue() - user.getDownPayment();
        this.simulator = new FinancialSimulator(this.cache, amountNeeded);
        
        // 2. העברת המסלולים (availableRoutes) למנוע
        this.engine = new NSGAIIEngine(
            populationSize, 
            generations, 
            this.simulator, 
            this.validator, 
            user,
            availableRoutes // וודא שהקונסטרקטור של NSGAIIEngine מקבל את הרשימה
        );

        engine.runOptimization();
        return engine.getBestResults();
    }

    public boolean validateUserMix(MortgageMix mix, User user) {
        return validator.isValid(mix, user.getPropertyValue(), user.getMonthlyIncome());
    }

    public ScenarioManager getScenarioManager() {
        return scenarioManager;
    }

    public void printRecommendations(List<MortgageMix> results) {
        presenter.displayResults(results);
    }
}