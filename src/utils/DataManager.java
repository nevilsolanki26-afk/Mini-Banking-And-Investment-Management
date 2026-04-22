package utils;

import model.User;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class DataManager {

    private static final String FILE = "banking_users.dat";
    private Map<String, User> users = new HashMap<>();

    @SuppressWarnings("unchecked")
    public void load() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE))) {
            users = (Map<String, User>) ois.readObject();
        } catch (Exception e) {
            users = new HashMap<>();
        }
    }

    public void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            System.err.println("Failed to save user data: " + e.getMessage());
        }
    }

    public boolean register(User user) {
        if (users.containsKey(user.getUsername())) return false;
        users.put(user.getUsername(), user);
        save();
        return true;
    }

    public User login(String username, String password) {
        User u = users.get(username);
        return (u != null && u.getPassword().equals(password)) ? u : null;
    }

    public void update(User user) {
        users.put(user.getUsername(), user);
        save();
    }
}