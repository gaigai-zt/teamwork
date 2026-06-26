import java.util.*;

public class GroupManager {
    
    private UserManager userManager;
    private FriendGraph friendGraph;
    
    private CustomHashMap<Integer, SocialGroup> groupsMap;
    private List<SocialGroup> allGroups;
    private int nextGroupId;
    
    public GroupManager(UserManager userManager, FriendGraph friendGraph) {
        this.userManager = userManager;
        this.friendGraph = friendGraph;
        this.groupsMap = new CustomHashMap<>();
        this.allGroups = new ArrayList<>();
        this.nextGroupId = 1;
    }
    
    // ========================================
    // 数据模型
    // ========================================
    public static class Post {
        private int postId;
        private String authorUsername; 
        private String content;
        private Date timestamp;
        
        public Post(int postId, String authorUsername, String content) {
            this.postId = postId;
            this.authorUsername = authorUsername;
            this.content = content;
            this.timestamp = new Date();
        }
        
        public int getPostId() { return postId; }
        public String getAuthorUsername() { return authorUsername; }
        public String getContent() { return content; }
        public Date getTimestamp() { return timestamp; }
    }
    
    public static class SocialGroup {
        private int groupId;
        private String groupName;
        private String description;
        private String adminUsername; 
        private List<String> members; 
        private List<Post> posts;
        private int nextPostId;
        
        public SocialGroup(int groupId, String groupName, String description, String adminUsername) {
            this.groupId = groupId;
            this.groupName = groupName;
            this.description = description;
            this.adminUsername = adminUsername;
            
            this.members = new ArrayList<>();
            this.members.add(adminUsername); 
            this.posts = new ArrayList<>();
            this.nextPostId = 1;
        }
        
        public int getGroupId() { return groupId; }
        public String getGroupName() { return groupName; }
        public String getDescription() { return description; }
        public String getAdminUsername() { return adminUsername; }
        public List<String> getMembers() { return members; }
        public List<Post> getPosts() { return posts; }
        
        public boolean isMember(String username) { return members.contains(username); }
        public boolean isAdmin(String username) { return adminUsername.equals(username); }
        
        public void addMember(String username) {
            if (!members.contains(username)) members.add(username);
        }
        
        public void addPost(String authorUsername, String content) {
            posts.add(new Post(nextPostId++, authorUsername, content));
        }
    }
    
    // ========================================
    // 核心交互功能
    // ========================================
    
    public void createGroup(User currentUser, Scanner sc) {
        System.out.println("\n--- Create a New Group ---");
        System.out.print("Enter Group Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Description: ");
        String desc = sc.nextLine();
        
        SocialGroup newGroup = new SocialGroup(nextGroupId++, name, desc, currentUser.getUsername());
        groupsMap.put(newGroup.getGroupId(), newGroup);
        allGroups.add(newGroup);
        
        System.out.println("✅ Group '" + name + "' created successfully!");
        System.out.println("👑 You are the Admin of this group.");
    }
    
    public void viewMyGroups(User currentUser, Scanner sc) {
        System.out.println("\n--- My Groups ---");
        List<SocialGroup> myGroups = new ArrayList<>();
        
        for (SocialGroup group : allGroups) {
            if (group.isMember(currentUser.getUsername())) {
                myGroups.add(group);
            }
        }
        
        if (myGroups.isEmpty()) {
            System.out.println("You haven't joined any groups yet.");
            return;
        }
        
        for (int i = 0; i < myGroups.size(); i++) {
            SocialGroup g = myGroups.get(i);
            String role = g.isAdmin(currentUser.getUsername()) ? "[Admin]" : "[Member]";
            System.out.println((i + 1) + ". " + g.getGroupName() + " " + role + " - Members: " + g.getMembers().size());
        }
        
        System.out.print("Select a group number to enter (0 to go back): ");
        int choice = Integer.parseInt(sc.nextLine());
        if (choice > 0 && choice <= myGroups.size()) {
            enterGroupPanel(currentUser, myGroups.get(choice - 1), sc);
        }
    }
    
    public void joinGroup(User currentUser, Scanner sc) {
        System.out.println("\n--- Available Groups ---");
        if (allGroups.isEmpty()) {
            System.out.println("No groups exist in the network yet.");
            return;
        }
        
        for (SocialGroup group : allGroups) {
            System.out.println("ID: " + group.getGroupId() + " | Name: " + group.getGroupName() + " | Desc: " + group.getDescription());
        }
        
        System.out.print("Enter the ID of the group you want to join (0 to cancel): ");
        int groupId = Integer.parseInt(sc.nextLine());
        
        if (groupId == 0) return;
        
        if (groupsMap.containsKey(groupId)) {
            SocialGroup target = groupsMap.get(groupId);
            if (target.isMember(currentUser.getUsername())) {
                System.out.println("⚠️ You are already a member of this group.");
            } else {
                target.addMember(currentUser.getUsername());
                System.out.println("✅ Successfully joined group: " + target.getGroupName());
            }
        } else {
            System.out.println("❌ Invalid Group ID.");
        }
    }
    
    private void enterGroupPanel(User currentUser, SocialGroup group, Scanner sc) {
        while (true) {
            System.out.println("\n=== Group: " + group.getGroupName() + " ===");
            System.out.println("1. View Posts");
            System.out.println("2. Create a Post");
            System.out.println("3. Invite a Friend to Group");
            System.out.println("4. Back");
            System.out.print("Choose: ");
            String opt = sc.nextLine();
            
            if (opt.equals("1")) {
                if (group.getPosts().isEmpty()) {
                    System.out.println("📭 No posts yet. Be the first to post!");
                } else {
                    for (Post p : group.getPosts()) {
                        System.out.println("-----------------------------------");
                        System.out.println(p.getAuthorUsername() + " [" + p.getTimestamp() + "]");
                        System.out.println(">> " + p.getContent());
                    }
                    System.out.println("-----------------------------------");
                }
            } 
            else if (opt.equals("2")) {
                System.out.print("What's on your mind? \n> ");
                String content = sc.nextLine();
                group.addPost(currentUser.getUsername(), content);
                System.out.println("✅ Post published!");
            } 
            else if (opt.equals("3")) {
                System.out.print("Enter your friend's username to invite: ");
                String friendName = sc.nextLine();
                if (friendGraph.areFriends(currentUser.getUsername(), friendName)) {
                    if (group.isMember(friendName)) {
                        System.out.println("⚠️ This friend is already in the group.");
                    } else {
                        group.addMember(friendName); 
                        System.out.println("✅ " + friendName + " has been added to the group!");
                    }
                } else {
                    System.out.println("❌ You can only invite users who are on your friends list.");
                }
            } 
            else if (opt.equals("4")) {
                break;
            }
        }
    }

    // ========================================
    // 社交群组主菜单 (供主程序调用)
    // ========================================
    public void openGroupMenu(User currentUser, Scanner sc) {
        while (true) {
            System.out.println("\n=== 👥 Social Media Groups ===");
            System.out.println("1. Create a New Group");
            System.out.println("2. View My Groups");
            System.out.println("3. Discover & Join Groups");
            System.out.println("4. Back to Main Menu");
            System.out.print("Choose: ");
            String choice = sc.nextLine();

            if (choice.equals("1")) {
                createGroup(currentUser, sc);
            } else if (choice.equals("2")) {
                viewMyGroups(currentUser, sc);
            } else if (choice.equals("3")) {
                joinGroup(currentUser, sc);
            } else if (choice.equals("4")) {
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }
     public List<SocialGroup>
getAllGroups(){
        return allGroups;
    }
}