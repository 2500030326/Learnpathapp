package learnpath;

import java.util.ArrayList;
import java.util.List;

public class Course {

    private String courseName;
    private List<Module> modules;

    public Course(String courseName) {
        this.courseName = courseName;
        modules = new ArrayList<>();
    }

    public void addModule(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() {
        return modules;
    }

    public String getCourseName() {
        return courseName;
    }
}
