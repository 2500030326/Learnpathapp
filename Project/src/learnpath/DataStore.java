package learnpath;

import java.util.HashMap;
import java.util.Map;

public class DataStore {

    private Map<String, Learner> learners = new HashMap<>();

    public void addLearner(Learner learner) {
        learners.put(learner.getLearnerId(), learner);
    }

    public Learner getLearner(String id) {
        return learners.get(id);
    }

    public boolean learnerExists(String id) {
        return learners.containsKey(id);
    }
}
