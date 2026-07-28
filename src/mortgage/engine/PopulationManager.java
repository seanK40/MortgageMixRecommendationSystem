package mortgage.engine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import mortgage.model.MortgageMix;

public class PopulationManager {


    public List<MortgageMix> selectNextGeneration(List<MortgageMix> combinedPopulation, int sizeLimit) {
       
        combinedPopulation.sort(Comparator
            .comparingInt(MortgageMix::getRank)
            .thenComparing(Comparator.comparingDouble(MortgageMix::getCrowdingDistance).reversed()));

        List<MortgageMix> nextGen = new ArrayList<>();
        for (int i = 0; i < Math.min(sizeLimit, combinedPopulation.size()); i++) {
            nextGen.add(combinedPopulation.get(i));
        }
        return nextGen;
    }

  
    public List<MortgageMix> getParetoFrontier(List<MortgageMix> population) {
        List<MortgageMix> frontier = new ArrayList<>();
        for (MortgageMix mix : population) {
            if (mix.getRank() == 1) {
                frontier.add(mix);
            }
        }
        return frontier;
    }
}