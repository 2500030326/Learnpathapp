package learnpath;

import java.util.HashMap;
import java.util.Map;

public class ProgressTracker {

    private Map<String, Integer> completedModules = new HashMap<>();
    private int totalTimeSpent = 0;

    // NEW FEATURE
    private int learningStreak = 0;

    public void markCompleted(Module module, int score) {

        completedModules.put(module.getModuleId(), score);

        totalTimeSpent += module.getDuration();

        // increase learning streak
        learningStreak++;

        System.out.println("🔥 Learning Streak: " + learningStreak + " modules");

        // Smart recommendation based on score
        if(score < 50){
            System.out.println("📘 Recommendation: Review the basics of this topic.");
        }
        else if(score < 80){
            System.out.println("📗 Recommendation: Practice more problems to improve.");
        }
        else{
            System.out.println("📙 Recommendation: You are doing great! Try advanced modules.");
        }
    }

    public double calculateProgress(int totalModules) {

        if (totalModules == 0)
            return 0;

        double progress = ((double) completedModules.size() / totalModules) * 100;

        // progress feedback
        if(progress == 100){
            System.out.println("🎉 Course Completed Successfully!");
        }
        else if(progress >= 50){
            System.out.println("👍 Good progress, keep going!");
        }
        else{
            System.out.println("🚀 You just started, stay consistent!");
        }

        return progress;
    }

    public int getTotalTimeSpent() {
        return totalTimeSpent;
    }

    // NEW METHOD
    public int getLearningStreak(){
        return learningStreak;
    }
}