package learnpath;

import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class RecommendationEngine {

    public Module recommendNextModule(List<Module> modules) {

        PriorityQueue<Module> pq =
                new PriorityQueue<>(Comparator.comparingInt(Module::getDifficulty));

        pq.addAll(modules);

        return pq.poll();
    }
}