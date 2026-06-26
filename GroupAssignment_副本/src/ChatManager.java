

   import java.util.*;

public class ChatManager {
    
    private UserManager userManager;
    private FriendGraph friendGraph;
    
    private CustomHashMap<Integer, ChatSession> chatSessionsMap;  
    private List<ChatSession> allSessions; 
    private int nextSessionId;
    
    public ChatManager(UserManager userManager, FriendGraph friendGraph) {
        this.userManager = userManager;
        this.friendGraph = friendGraph;
        this.chatSessionsMap = new CustomHashMap<>();
        this.allSessions = new ArrayList<>();
        this.nextSessionId = 1;
    }
    
    
    // 数据模型 

    public static class Message {
        private String senderId;
        private String content;
        private Date timestamp;
        
        public Message(String senderId, String content) {
            this.senderId = senderId;
            this.content = content;
            this.timestamp = new Date();
        }
        
        public String getSenderId() { return senderId; }
        public String getContent() { return content; }
        public Date getTimestamp() { return timestamp; }
    }
    
    public static class ChatSession {
        private int sessionId;
        private List<String> participants;
        private boolean isGroup;
        private String groupName;
        private String adminId;
        private List<Message> messages;
        private List<String> pendingInvites;
        
        public ChatSession(int sessionId, List<String> participants, boolean isGroup) {
            this.sessionId = sessionId;
            this.participants = new ArrayList<>(participants);
            this.isGroup = isGroup;
            this.messages = new ArrayList<>();
            this.pendingInvites = new ArrayList<>();
            if (isGroup && !participants.isEmpty()) {
                this.adminId = participants.get(0);
                this.groupName = "Group-" + sessionId;
            }
        }
        
        public int getSessionId() { return sessionId; }
        public List<String> getParticipants() { return participants; }
        public boolean isGroup() { return isGroup; }
        public String getGroupName() { return groupName; }
        public void setGroupName(String name) { this.groupName = name; }
        public List<Message> getMessages() { return messages; }
        
        public void addMessage(Message msg) { messages.add(msg); }
        public void addParticipant(String userId) { if (!participants.contains(userId)) participants.add(userId); }
        public void removeParticipant(String userId) { participants.remove(userId); }
        public void addPendingInvite(String userId) { if (!pendingInvites.contains(userId) && !participants.contains(userId)) pendingInvites.add(userId); }
        public boolean acceptInvite(String userId) {
            if (pendingInvites.contains(userId)) {
                pendingInvites.remove(userId);
                addParticipant(userId);
                return true;
            }
            return false;
        }
    }
    
  
    // 核心功能 (后端逻辑)
    
    
    public int createPrivateChat(String userId1, String userId2) {
        if (!friendGraph.areFriends(userId1, userId2)) {
            System.out.println("❌ You can only chat with friends!");
            return -1;
        }
        for (ChatSession session : allSessions) {
            if (!session.isGroup() && session.getParticipants().contains(userId1) && session.getParticipants().contains(userId2)) {
                System.out.println("⚠️ Chat session already exists.");
                return session.getSessionId();
            }
        }
        ChatSession session = new ChatSession(nextSessionId++, Arrays.asList(userId1, userId2), false);
        chatSessionsMap.put(session.getSessionId(), session);
        allSessions.add(session);
        System.out.println("✅ Private chat created.");
        return session.getSessionId();
    }
    
    public int createGroupChat(String creatorId, String groupName, List<String> initialMembers) {
        List<String> participants = new ArrayList<>();
        participants.add(creatorId);
        participants.addAll(initialMembers);
        
        ChatSession session = new ChatSession(nextSessionId++, participants, true);
        session.setGroupName(groupName);
        chatSessionsMap.put(session.getSessionId(), session);
        allSessions.add(session);
        System.out.println("✅ Group chat '" + groupName + "' created.");
        return session.getSessionId();
    }
    
    public boolean sendMessage(int sessionId, String senderId, String content) {
        if (!chatSessionsMap.containsKey(sessionId)) {
            System.out.println("❌ Session not found."); return false;
        }
        ChatSession session = chatSessionsMap.get(sessionId);
        
        if (!session.getParticipants().contains(senderId)) {
            System.out.println("❌ You are not in this chat."); return false;
        }
        
        session.addMessage(new Message(senderId, content));
        return true;
    }
    
    public void printChatHistory(int sessionId) {
        if (!chatSessionsMap.containsKey(sessionId)) {
            System.out.println("❌ Session not found."); return;
        }
        ChatSession session = chatSessionsMap.get(sessionId);
        System.out.println("\n--- " + (session.isGroup() ? session.getGroupName() : "Private Chat") + " ---");
        for (Message msg : session.getMessages()) {
            User sender = userManager.getUserByUsername(msg.getSenderId());
            System.out.println("[" + msg.getTimestamp() + "] " + (sender != null ? sender.getName() : msg.getSenderId()) + ": " + msg.getContent());
        }
    }
    
    public void printUserChatSessions(String userId) {
        System.out.println("\n--- Your Chats ---");
        boolean hasChats = false;
        for (ChatSession session : allSessions) {
            if (session.getParticipants().contains(userId)) {
                String type = session.isGroup() ? "Group" : "Private";
                String name = session.isGroup() ? session.getGroupName() : "Chat#" + session.getSessionId();
                System.out.println("ID: " + session.getSessionId() + " | " + type + ": " + name + " | Members: " + session.getParticipants().size());
                hasChats = true;
            }
        }
        if (!hasChats) System.out.println("No chat sessions found.");
    }

    
    // 交互式前端界面 (前端菜单)
  

    public void openChatMenu(User currentUser, Scanner sc) {
        while (true) {
            System.out.println("\n=== 💬 Chat Manager ===");
            System.out.println("1. View My Chats (History)");
            System.out.println("2. Start/Resume Private Chat");
            System.out.println("3. Create Group Chat");
            System.out.println("4. Back to Main Menu");
            System.out.print("Choose: ");
            String choice = sc.nextLine();

            if (choice.equals("1")) {
                printUserChatSessions(currentUser.getUsername());
            } else if (choice.equals("2")) {
                System.out.print("Enter friend's username to chat: ");
                String friendName = sc.nextLine();
                int sessionId = createPrivateChat(currentUser.getUsername(), friendName);
                if (sessionId != -1) {
                    enterChatRoom(currentUser, sessionId, sc);
                }
            } else if (choice.equals("3")) {
                System.out.print("Enter new group chat name: ");
                String groupName = sc.nextLine();
                System.out.print("Enter friends' usernames to invite (comma separated, no spaces): ");
                String[] friends = sc.nextLine().split(",");
                List<String> initialMembers = Arrays.asList(friends);
                int sessionId = createGroupChat(currentUser.getUsername(), groupName, initialMembers);
                enterChatRoom(currentUser, sessionId, sc);
            } else if (choice.equals("4")) {
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private void enterChatRoom(User currentUser, int sessionId, Scanner sc) {
        ChatSession session = chatSessionsMap.get(sessionId);
        if (session == null) return;

        System.out.println("\n--- Entering Chat: " + (session.isGroup() ? session.getGroupName() : "Private Chat") + " ---");
        System.out.println("(Type your message and press Enter to send. Type '/exit' to leave)");
        
        printChatHistory(sessionId);

        while (true) {
            System.out.print("[" + currentUser.getUsername() + "]: ");
            String input = sc.nextLine();

            if (input.equalsIgnoreCase("/exit")) {
                System.out.println("Exiting chat room...");
                break;
            }
            if (input.trim().isEmpty()) continue;

            sendMessage(sessionId, currentUser.getUsername(), input);
        }
    }
public List<ChatSession> getAllSessions() {
        return allSessions;
    }



}


