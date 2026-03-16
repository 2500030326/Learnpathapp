package learnpath;
public class AuthService {
    private DataStore dataStore;
    public AuthService(DataStore dataStore) {
        this.dataStore = dataStore;
    }
    public Learner login(String id, String password) {
        Learner learner = dataStore.getLearner(id);
        if (learner == null) {
            System.out.println("User not found.");
            return null;
        }
        if (learner.validatePassword(password)) {
            System.out.println("Login successful.");
            return learner;
        } else {
            System.out.println("Incorrect password.");
            return null;
        }
    }
}
