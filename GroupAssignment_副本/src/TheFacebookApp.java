import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class TheFacebookApp {
    private static UserManager userManager = new UserManager();
    private static User currentUser = null;
    
    // Req 9: 回溯功能 (Traceback Function) - 使用 LinkedList 记录会话
    private static SessionHistory sessionHistory = new SessionHistory();
    
    // 额外功能 (Extra Features): 聊天与群组系统
    private static ChatManager chatManager = new ChatManager(userManager, userManager.getFriendGraph());
    private static GroupManager groupManager = new GroupManager(userManager, userManager.getFriendGraph());

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
       
        if (userManager.getAllUsers().isEmpty()) {
            MockDataGenerator.generate(userManager);
            System.out.println("Mock data generated successfully.");
        }

        while (true) {
            if (currentUser == null) {
                showMainMenu(scanner);
            } else {
                showUserMenu(scanner);
            }
        }
    }

    // 菜单系统

    private static void showMainMenu(Scanner sc) {
        System.out.println("\n=== TheFacebook ===");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.print("Choose: ");
        String choice = sc.nextLine();
        switch (choice) {
            case "1": login(sc); break;
            case "2": register(sc); break;
            case "3": System.exit(0);
            default: System.out.println("Invalid option.");
        }
    }

    private static void showUserMenu(Scanner sc) {
        System.out.println("\n=== Main Menu ===");
        System.out.println("1. View My Account");
        System.out.println("2. Edit Account");
        System.out.println("3. Search Friends");
        System.out.println("4. Manage Friends & Requests"); 
        System.out.println("5. View Mutual Friends");
        System.out.println("6. Show Session History (Traceback)");
        System.out.println("7. Recommend Friends (BFS)"); 
        System.out.println("8. Chats (Private & Group)");
        System.out.println("9. Social Media Groups");
        System.out.println("10. Admin Panel");
        System.out.println("11. Logout");
        System.out.println("12. Data Analysis");
        System.out.print("Choose: ");
        
        String choice = sc.nextLine();
        sessionHistory.addRecord("Selected option " + choice);
        
        switch (choice) {
            case "1": viewMyAccount(); break;
            case "2": editAccount(sc); break;
            case "3": searchFriends(sc); break;
            case "4": manageFriends(sc); break;       
            case "5": mutualFriends(sc); break;
            case "6": sessionHistory.showHistory(); break;
            case "7": recommendFriendsBFS(); break;
            case "8": chatFlow(sc); break;
            case "9": groupFlow(sc); break;
            case "10": adminPanel(sc); break;
            case "11": logout(); break;
            case "12": dataAnalysis(); break; 
            default: System.out.println("Invalid option.");
        }
    }

    // 核心要求功能

    private static void login(Scanner sc) {
        System.out.print("Email/Phone: ");
        String id = sc.nextLine();
        System.out.print("Password: ");
        String pwd = sc.nextLine();
        User u = userManager.login(id, pwd);
        if (u != null) {
            currentUser = u;
            sessionHistory = new SessionHistory(); 
            sessionHistory.addRecord("Logged in");
            System.out.println("Welcome, " + currentUser.getUsername());
            
    
            if (!currentUser.getFriendRequests().isEmpty()) {
                System.out.println("🔔 You have " + currentUser.getFriendRequests().size() + " pending friend requests! (Go to Option 4 to check)");
            }
        } else {
            System.out.println("Invalid credentials.");
        }
    }

    private static void register(Scanner sc) {
        System.out.print("Username: "); String uname = sc.nextLine();
        System.out.print("Email: "); String email = sc.nextLine();
        System.out.print("Phone: "); String phone = sc.nextLine();
        System.out.print("Password: "); String pwd = sc.nextLine();
        System.out.print("Retype password: "); String pwd2 = sc.nextLine();
        
        if (!pwd.equals(pwd2)) {
            System.out.println("Passwords do not match.");
            return;
        }
        
        if (userManager.register(uname, email, phone, pwd, "normal")) {
            System.out.println("Registration successful!");
            setupAccount(sc, userManager.getUserByUsername(uname));
        } else {
            System.out.println("User already exists.");
        }
    }

    private static void setupAccount(Scanner sc, User user) {
        System.out.print("Full Name: "); String name = sc.nextLine();
        System.out.print("Birthday (yyyy-mm-dd): "); String bd = sc.nextLine();
        System.out.print("Address: "); String addr = sc.nextLine();
        System.out.print("Gender: "); String gender = sc.nextLine();
        
        LocalDate birthday = null;
        try { birthday = LocalDate.parse(bd); } catch (Exception ignored) {}
        userManager.updateUserProfile(user, name, birthday, addr, gender);
        
        System.out.print("Enter hobbies (comma separated - stored in ArrayList): ");
        String[] hobbies = sc.nextLine().split(",");
        for (String h : hobbies) user.getHobbies().add(h.trim());
        
        System.out.println("Enter job history (latest first, type 'done' to finish - stored in Stack):");
        while (true) {
            String job = sc.nextLine();
            if (job.equalsIgnoreCase("done")) break;
            user.getJobHistory().push(job);
        }
        System.out.println("Profile setup complete!");
    }

    private static void viewMyAccount() {
        System.out.println("\n--- Your Profile ---");
        System.out.println("Name: " + currentUser.getName());
        System.out.println("Username: " + currentUser.getUsername());
        System.out.println("Email: " + currentUser.getEmail());
        System.out.println("Number of Friends: " + currentUser.getNumberOfFriends());
        currentUser.displayHobbies();
        currentUser.displayJobs();
    }

    private static void editAccount(Scanner sc) {
        System.out.print("New Name (" + currentUser.getName() + "): ");
        String name = sc.nextLine();
        if (!name.isEmpty()) currentUser.setName(name);
        
        System.out.println("Current hobbies (ArrayList): " + currentUser.getHobbies());
        System.out.print("Add hobby? (y/n): ");
        if (sc.nextLine().equalsIgnoreCase("y")) currentUser.getHobbies().add(sc.nextLine());
        
        System.out.println("Current jobs (Stack): " + currentUser.getJobHistory());
        System.out.print("Add job? (y/n): ");
        if (sc.nextLine().equalsIgnoreCase("y")) currentUser.getJobHistory().push(sc.nextLine());
        
        userManager.saveToFile(); 
        System.out.println("Profile updated.");
    }

    private static void searchFriends(Scanner sc) {
        System.out.print("Enter keyword (name/username/email/phone): ");
        List<User> results = userManager.searchUsers(sc.nextLine());
        
        if (results.isEmpty()) {
            System.out.println("No users found.");
            return;
        }
        
        System.out.println("Search results (Sorted):");
        for (int i = 0; i < results.size(); i++) {
            System.out.println((i+1) + ". " + results.get(i).getUsername());
        }
        
        System.out.print("Select user number to view profile (0 to skip): ");
        int select = Integer.parseInt(sc.nextLine());
        if(select >= 1 && select <= results.size()){
            User target = results.get(select-1);
            System.out.println("Viewing Profile: " + target.getUsername());
        }
    }

    private static void manageFriends(Scanner sc) {
        System.out.println("1. Send Friend Request  2. View Pending Requests  3. Remove Friend");
        String opt = sc.nextLine();
        
        if (opt.equals("1")) {
            System.out.print("Enter target username: ");
            String target = sc.nextLine();
            User targetUser = userManager.getUserByUsername(target);
            if (targetUser != null && !target.equals(currentUser.getUsername())) {
                if (!userManager.getFriendGraph().areFriends(currentUser.getUsername(), target)) {
                    if(!targetUser.getFriendRequests().contains(currentUser.getUsername())){
                        targetUser.getFriendRequests().offer(currentUser.getUsername());
                        userManager.saveToFile();
                        System.out.println("✅ Friend request sent to " + target + "!");
                    } else {
                        System.out.println("⚠️ Request already sent previously.");
                    }
                } else {
                    System.out.println("⚠️ You are already friends.");
                }
            } else {
                System.out.println("❌ Invalid user or cannot add yourself.");
            }
        } else if (opt.equals("2")) {
            viewFriendRequests(sc);
        } else if (opt.equals("3")) {
            System.out.print("Enter target username to remove: ");
            String target = sc.nextLine();
            if (userManager.removeFriend(currentUser.getUsername(), target)) {
                System.out.println("🗑️ Friend removed!");
            } else {
                System.out.println("❌ Failed to remove/User not found.");
            }
        } else {
            System.out.println("Invalid option.");
        }
    }

    private static void viewFriendRequests(Scanner sc) {
        java.util.Queue<String> requests = currentUser.getFriendRequests();
        
        if (requests.isEmpty()) {
            System.out.println("📭 No pending friend requests.");
            return;
        }

        System.out.println("\n--- You have " + requests.size() + " pending friend request(s) ---");
        
        java.util.Queue<String> tempQueue = new java.util.LinkedList<>();
        
        while (!requests.isEmpty()) {
            String fromUser = requests.poll(); 
            System.out.print("Accept request from [" + fromUser + "]? (y=yes, n=no, s=skip): ");
            String ans = sc.nextLine().toLowerCase();

            if (ans.equals("y")) {
                boolean success = userManager.addFriend(currentUser.getUsername(), fromUser);
                if (success) {
                    System.out.println("✅ You are now friends with " + fromUser);
                } else {
                    System.out.println("⚠️ Failed to add friend. User might be deleted.");
                }
            } else if (ans.equals("n")) {
                System.out.println("❌ Request declined.");
            } else {
                tempQueue.offer(fromUser);
            }
        }
        
        requests.addAll(tempQueue);
        userManager.saveToFile(); 
    }

    private static void mutualFriends(Scanner sc) {
        System.out.print("Enter other username: ");
        Set<String> mutual = userManager.getFriendGraph().findMutualFriends(currentUser.getUsername(), sc.nextLine());
        if (mutual.isEmpty()) System.out.println("No mutual friends.");
        else System.out.println("Mutual friends: " + mutual);
    }

    private static void recommendFriendsBFS() {
        System.out.println("\n--- Enhanced Friend Recommendations (BFS) ---");
        String myUsername = currentUser.getUsername(); 

        try {
            java.util.Set<String> myFriends = userManager.getFriendGraph().getFriends(myUsername);
            if (myFriends == null || myFriends.isEmpty()) {
                System.out.println("You need to add friends first!"); return;
            }

            java.util.List<String> degree2Users = new java.util.ArrayList<>();
            java.util.List<Integer> degree2Counts = new java.util.ArrayList<>();
            java.util.List<String> degree3Users = new java.util.ArrayList<>();
            java.util.List<Integer> degree3Counts = new java.util.ArrayList<>();

            for (String f1 : myFriends) {
                java.util.Set<String> friendsOfF1 = userManager.getFriendGraph().getFriends(f1);
                if (friendsOfF1 != null) {
                    for (String f2 : friendsOfF1) {
                        if (!f2.equals(myUsername) && !myFriends.contains(f2)) {
                            int index = degree2Users.indexOf(f2);
                            if (index == -1) { degree2Users.add(f2); degree2Counts.add(1); } 
                            else { degree2Counts.set(index, degree2Counts.get(index) + 1); }
                        }
                    }
                }
            }

            for (String f2 : degree2Users) {
                java.util.Set<String> friendsOfF2 = userManager.getFriendGraph().getFriends(f2);
                if (friendsOfF2 != null) {
                    for (String f3 : friendsOfF2) {
                        if (!f3.equals(myUsername) && !myFriends.contains(f3) && !degree2Users.contains(f3)) {
                            int index = degree3Users.indexOf(f3);
                            if (index == -1) { degree3Users.add(f3); degree3Counts.add(1); } 
                            else { degree3Counts.set(index, degree3Counts.get(index) + 1); }
                        }
                    }
                }
            }

            for (int i = 0; i < degree2Counts.size() - 1; i++) {
                for (int j = 0; j < degree2Counts.size() - 1 - i; j++) {
                    if (degree2Counts.get(j) < degree2Counts.get(j + 1)) {
                        int tempCount = degree2Counts.get(j); degree2Counts.set(j, degree2Counts.get(j + 1)); degree2Counts.set(j + 1, tempCount);
                        String tempUser = degree2Users.get(j); degree2Users.set(j, degree2Users.get(j + 1)); degree2Users.set(j + 1, tempUser);
                    }
                }
            }

            if (degree2Users.isEmpty() && degree3Users.isEmpty()) {
                System.out.println("No recommendations found.");
            } else {
                int rank = 1;
                for (int i = 0; i < degree2Users.size(); i++) System.out.println((rank++) + ". " + degree2Users.get(i) + " (2nd Degree)");
                for (int i = 0; i < degree3Users.size(); i++) System.out.println((rank++) + ". " + degree3Users.get(i) + " (3rd Degree)");
            }
        } catch (Exception e) {
            System.out.println("Error calculating recommendations.");
        }
    }

    private static void adminPanel(Scanner sc) {
        if (!currentUser.getRole().equals("admin")) {
            System.out.println("Access denied."); return;
        }
        System.out.println("1. Delete a user  2. List all users");
        String opt = sc.nextLine();
        if (opt.equals("1")) {
            System.out.print("Username to delete: ");
            userManager.deleteUser(sc.nextLine(), currentUser);
            System.out.println("Operation completed.");
        } else if (opt.equals("2")) {
            System.out.println("\n--- 数据库原始数据提取 ---");
            for (User u : userManager.getAllUsers()) {
                System.out.println("用户名: " + u.getUsername() + 
                                   " | 权限: " + u.getRole() + 
                                   " | 数据库中存储的密文密码: " + u.getPassword());
            }
        }
    }

    private static void logout() {
        sessionHistory.clear();
        currentUser = null;
        System.out.println("Logged out.");
    }

    
    private static void chatFlow(Scanner sc) {
        System.out.println("Routing to ChatManager...");
        chatManager.openChatMenu(currentUser, sc);
    }

    private static void groupFlow(Scanner sc) {
        System.out.println("Routing to GroupManager...");
        groupManager.openGroupMenu(currentUser, sc);
    }

    
    // 额外功能 : 数据分析 

    private static void dataAnalysis() {
        System.out.println("\n=== 📊 Platform Data Analysis ===");
        
        List<User> allUsers = userManager.getAllUsers();
        
        if (allUsers.isEmpty()) {
            System.out.println("⚠️ Not enough data to analyze.");
            return;
        }
        System.out.println("📈 Total Registered Users: " + allUsers.size());
        
       
        User mostPopular = allUsers.get(0);
        int totalFriendsInNetwork = 0;
        
        for (User u : allUsers) {
            totalFriendsInNetwork += u.getNumberOfFriends();
            if (u.getNumberOfFriends() > mostPopular.getNumberOfFriends()) {
                mostPopular = u;
            }
        }
        
        System.out.println("👑 Most Popular User: " + mostPopular.getUsername() + " (Friends: " + mostPopular.getNumberOfFriends() + ")");
        
        double avgFriends = (double) totalFriendsInNetwork / allUsers.size();
        System.out.printf("🤝 Average Friends per User: %.2f\n", avgFriends);
      
        try {
            int totalSessions = chatManager.getAllSessions().size();
            System.out.println("💬 Total Active Chat Sessions: " + totalSessions);
        } catch (Exception e) {

        }

        System.out.println("=================================");
        System.out.println("Press Enter to return to menu...");
        new Scanner(System.in).nextLine(); 
    }
}