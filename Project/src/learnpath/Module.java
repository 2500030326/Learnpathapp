package learnpath;

public class Module {

    private String moduleId;
    private String title;
    private int duration;
    private int difficulty;

    public Module(String moduleId, String title, int duration, int difficulty) {
        this.moduleId = moduleId;
        this.title = title;
        this.duration = duration;
        this.difficulty = difficulty;
    }

    public String getModuleId() {
        return moduleId;
    }

    public String getTitle() {
        return title;
    }

    public int getDuration() {
        return duration;
    }

    public int getDifficulty() {
        return difficulty;
    }
}