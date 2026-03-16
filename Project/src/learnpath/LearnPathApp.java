package learnpath;
import java.util.*;
public class LearnPathApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        DataStore dataStore = new DataStore();
        AuthService authService = new AuthService(dataStore);
        // Create Java Course
        Course javaCourse = new Course("Java");
        Module m1 = new Module("M1", "Basics", 60, 1);
        Module m2 = new Module("M2", "OOP", 90, 2);
        javaCourse.addModule(m1);
        javaCourse.addModule(m2);
        // Create DSA Course
        Course dsaCourse = new Course("DSA");
        Module d1 = new Module("D1", "Arrays", 70, 1);
        Module d2 = new Module("D2", "Stacks", 80, 2);
        dsaCourse.addModule(d1);
        dsaCourse.addModule(d2);
        List<Course> courses = new ArrayList<>();
        courses.add(javaCourse);
        courses.add(dsaCourse);
        System.out.println("1 Register");
        System.out.println("2 Login");
        int choice = sc.nextInt();
        sc.nextLine();
        // Registration
        if (choice == 1) {
            System.out.print("Enter ID: ");
            String id = sc.nextLine();
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Password: ");
            String password = sc.nextLine();
            Learner learner = new Learner(id, name, password);
            dataStore.addLearner(learner);
            System.out.println("Registration Successful");
        }
        // Login
        System.out.println("\nLogin");
        System.out.print("Enter ID: ");
        String id = sc.nextLine();
        System.out.print("Enter Password: ");
        String password = sc.nextLine();
        Learner learner = authService.login(id, password);
        if (learner == null) {
            sc.close();
            return;
        }
        learner.viewProfile();
        // Show Courses
        System.out.println("\nAvailable Courses");
        for (int i = 0; i < courses.size(); i++) {
            System.out.println((i + 1) + " " + courses.get(i).getCourseName());
        }
        System.out.print("Choose Course: ");
        int courseChoice = sc.nextInt();
        Course selectedCourse = courses.get(courseChoice - 1);
        // Register Course
        learner.registerCourse(selectedCourse);
        // Generate Learning Order
        learner.generateLearningOrder(selectedCourse.getCourseName());
        Module module;
        // Start Modules
        while ((module = learner.startNextModule()) != null) {
            System.out.print("Enter Score: ");
            int score = sc.nextInt();
            learner.completeModule(selectedCourse.getCourseName(), module, score);
            learner.showProgress(selectedCourse.getCourseName());
        }
        // After Course Completion
        if (learner.isCourseCompleted(selectedCourse.getCourseName())) {
            System.out.println("\nCourse Completed!");
            RecommendationEngine engine = new RecommendationEngine();
            Module next = engine.recommendNextModule(dsaCourse.getModules());
            System.out.println("Next Recommended Course: DSA");
            System.out.println("Start with Module: " + next.getTitle());
        }
        // Show History
        System.out.println("\nActivity History");
        learner.viewHistory();
        sc.close();
    }
}