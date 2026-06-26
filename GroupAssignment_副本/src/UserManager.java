import java.io.*;
import java.util.*;
import java.time.LocalDate;

public class UserManager {
    private CustomHashMap<String, User> usersByUsername;
    private CustomHashMap<String, User> usersByEmail;
    private CustomHashMap<String, User> usersByPhone;
    private FriendGraph friendGraph;
    private String dataFile = "users.txt";

    public UserManager() {
        usersByUsername = new CustomHashMap<>();
        usersByEmail = new CustomHashMap<>();
        usersByPhone = new CustomHashMap<>();
        friendGraph = new FriendGraph();
        loadFromFile();
    }

    public boolean register(String username, String email, String phone, String password, String role) {
        if (usersByUsername.containsKey(username) || usersByEmail.containsKey(email) || usersByPhone.containsKey(phone)) {
            return false;
        }
        String encryptedPass = encryptPassword(password);
        User user = new User(username, email, phone, encryptedPass, role);
        usersByUsername.put(username, user);
        usersByEmail.put(email, user);
        usersByPhone.put(phone, user);
        saveToFile();
        return true;
    }

    public User login(String identifier, String password) {
        User user = usersByEmail.get(identifier);
        if (user == null) user = usersByPhone.get(identifier);
        
        if (user != null && user.getPassword().equals(encryptPassword(password))) {
            return user;
        }
        return null;
    }

    public User getUserByUsername(String username) {
        return usersByUsername.get(username);
    }

    public void updateUserProfile(User user, String name, LocalDate birthday, String address, String gender) {
        if (name != null && !name.isEmpty()) user.setName(name);
        if (birthday != null) user.setBirthday(birthday);
        if (address != null && !address.isEmpty()) user.setAddress(address);
        if (gender != null && !gender.isEmpty()) user.setGender(gender);
        saveToFile();
    }

    public boolean addFriend(String usernameA, String usernameB) {
        User a = getUserByUsername(usernameA);
        User b = getUserByUsername(usernameB);
        if (a == null || b == null) return false;
        if (friendGraph.getFriends(usernameA).contains(usernameB)) return false;
        friendGraph.addFriend(usernameA, usernameB);
        a.incrementFriends();
        b.incrementFriends();
        saveToFile();
        return true;
    }

    public boolean removeFriend(String usernameA, String usernameB) {
        User a = getUserByUsername(usernameA);
        User b = getUserByUsername(usernameB);
        if (a == null || b == null) return false;
        if (!friendGraph.getFriends(usernameA).contains(usernameB)) return false;
        friendGraph.removeFriend(usernameA, usernameB);
        a.decrementFriends();
        b.decrementFriends();
        saveToFile();
        return true;
    }

    public FriendGraph getFriendGraph() { return friendGraph; }

    public List<User> searchUsers(String query) {
        List<User> results = new ArrayList<>();
        String q = query.trim().toLowerCase();
        
        for (User u : getAllUsers()) {
            boolean isMatch = false;

            if (u.getName() != null && u.getName().toLowerCase().contains(q)) isMatch = true;
            else if (u.getUsername().toLowerCase().contains(q)) isMatch = true;
            else if (u.getEmail().toLowerCase().contains(q)) isMatch = true;
            else if (u.getPhone().contains(query)) isMatch = true;
            else if (q.length() >= 3) { 
                int threshold = (q.length() > 5) ? 2 : 1; 
                if (calculateEditDistance(u.getUsername().toLowerCase(), q) <= threshold) {
                    isMatch = true;
                }
                else if (u.getName() != null) {
                    for (String word : u.getName().toLowerCase().split("\\s+")) {
                        if (calculateEditDistance(word, q) <= threshold) {
                            isMatch = true;
                            break; 
                        }
                    }
                }
            }

            if (isMatch) results.add(u);
        }

        results.sort(Comparator.comparing(User::getName, Comparator.nullsLast(String::compareToIgnoreCase)));
        return results;
    }

    public boolean deleteUser(String username, User admin) {
        if (!admin.getRole().equals("admin")) return false;
        User target = usersByUsername.get(username);
        if (target == null) return false;
        Set<String> friends = friendGraph.getFriends(username);
        for (String friend : friends) {
            friendGraph.removeFriend(username, friend);
            User f = usersByUsername.get(friend);
            if (f != null) f.decrementFriends();
        }
        usersByUsername.remove(username);
        usersByEmail.remove(target.getEmail());
        usersByPhone.remove(target.getPhone());
        saveToFile();
        return true;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>((Collection<User>) usersByUsername.values());
    }

    public void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(dataFile))) {
            oos.writeObject(getAllUsers()); 
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("friends.dat"))) {
            oos.writeObject(friendGraph); 
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadFromFile() {
        File f = new File(dataFile);
        if (f.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
                List<User> userList = (List<User>) ois.readObject();
                for (User u : userList) {
                    usersByUsername.put(u.getUsername(), u);
                    usersByEmail.put(u.getEmail(), u);
                    usersByPhone.put(u.getPhone(), u);
                }
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        }
        
        File friendFile = new File("friends.dat");
        if (friendFile.exists()) {
            try (ObjectInputStream fis = new ObjectInputStream(new FileInputStream(friendFile))) {
                this.friendGraph = (FriendGraph) fis.readObject();
            } catch (Exception e) {
                System.out.println("Could not load friend graph: " + e.getMessage());
            }
        }
    }

    private String encryptPassword(String password) {
        StringBuilder encrypted = new StringBuilder();
        for (char c : password.toCharArray()) {
            encrypted.append((char) (c + 3)); 
        }
        return encrypted.toString();
    }

    private int calculateEditDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];
        for (int i = 0; i <= s1.length(); i++) {
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0) dp[i][j] = j;
                else if (j == 0) dp[i][j] = i;
                else {
                    int cost = (s1.charAt(i - 1) == s2.charAt(j - 1)) ? 0 : 1;
                    dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
                }
            }
        }
        return dp[s1.length()][s2.length()];
    }
}