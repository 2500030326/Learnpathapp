package learnpath;

import java.util.HashMap;
import java.util.Map;

public class Learner {

    private String learnerId;
    private String name;
    private String password;

    private Map<String, Course> enrolledCourses = new HashMap<>();
    private Map<String, ProgressTracker> progressMap = new HashMap<>();

    private ActivityHistory history = new ActivityHistory();
    private ContentQueue contentQueue = new ContentQueue();

    public Learner(String learnerId, String name, String password) {
        this.learnerId = learnerId;
        this.name = name;
        this.password = password;
    }

    public String getLearnerId() {
        return learnerId;
    }

    public boolean validatePassword(String inputPassword) {
        return password.equals(inputPassword);
    }

    // register course
    public void registerCourse(Course course) {

        enrolledCourses.put(course.getCourseName(), course);

        ProgressTracker tracker = new ProgressTracker();
        progressMap.put(course.getCourseName(), tracker);

        history.addActivity("Registered for " + course.getCourseName());

        System.out.println("Registered for " + course.getCourseName());
    }

    // generate module order
    public void generateLearningOrder(String courseName) {

        Course course = enrolledCourses.get(courseName);

        if (course == null) {
            System.out.println("Course not found");
            return;
        }

        for (Module module : course.getModules()) {
            contentQueue.enqueueModule(module);
        }

        System.out.println("Learning order generated for " + courseName);
    }

    // start next module
    public Module startNextModule() {

        Module next = contentQueue.deliverNext();

        if (next != null) {
            System.out.println("Next Module: " + next.getTitle());
        }

        return next;
    }

    // complete module
    public void completeModule(String courseName, Module module, int score) {

        ProgressTracker tracker = progressMap.get(courseName);

        tracker.markCompleted(module, score);

        history.addActivity("Completed module: " + module.getTitle());

        System.out.println(module.getTitle() + " completed");
    }

    // show progress
    public void showProgress(String courseName) {

        Course course = enrolledCourses.get(courseName);

        ProgressTracker tracker = progressMap.get(courseName);

        double progress = tracker.calculateProgress(course.getModules().size());

        System.out.println("Progress: " + progress + "%");

        System.out.println("Time Spent: " + tracker.getTotalTimeSpent() + " minutes");
    }

    // check course completion
    public boolean isCourseCompleted(String courseName) {

        Course course = enrolledCourses.get(courseName);

        ProgressTracker tracker = progressMap.get(courseName);

        double progress = tracker.calculateProgress(course.getModules().size());

        return progress == 100.0;
    }

    public void viewHistory() {
        history.viewHistory();
    }

    public void viewProfile() {
        System.out.println("Welcome " + name);
    }
}