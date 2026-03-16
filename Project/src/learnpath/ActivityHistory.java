package learnpath;
import java.util.LinkedList;
public class ActivityHistory {
    private LinkedList<String> activities = new LinkedList<>();
    public void addActivity(String activity) {
        activities.add(activity);
    }
    public void viewHistory() {
        for (String act : activities) {
            System.out.println(act);
        }
    }
}