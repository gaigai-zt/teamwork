import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Stack;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    // 核心凭证
    private String username;
    private String email;
    private String phone;
    private String password; 
    private String role; 
    // Req 2: 个人基础资料 
    private String name;
    private LocalDate birthday;
    private String address;
    private String gender;
    
    // Req 3: 感情状态 
    private String relationshipStatus; 

    
    private List<String> hobbies;        
    private Stack<String> jobHistory;    
    private Queue<String> friendRequests; 

    private int numberOfFriends;

    public User(String username, String email, String phone, String password, String role) {
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.password = password; 
        this.role = role;
        
       
        this.hobbies = new ArrayList<>();
        this.jobHistory = new Stack<>();
        this.friendRequests = new LinkedList<>();
        this.numberOfFriends = 0;
        this.relationshipStatus = "Single"; 
    }

    //  Getters  Setters
    
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public LocalDate getBirthday() { return birthday; }
    public void setBirthday(LocalDate birthday) { this.birthday = birthday; }
    public int getAge() { return birthday == null ? 0 : Period.between(birthday, LocalDate.now()).getYears(); }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public String getRelationshipStatus() { return relationshipStatus; }
    public void setRelationshipStatus(String status) { this.relationshipStatus = status; }

    //  数据结构获取 

    public List<String> getHobbies() { return hobbies; }
    public Stack<String> getJobHistory() { return jobHistory; }
    
    // 获取好友请求队列，加入防空判定
    public Queue<String> getFriendRequests() { 
        if (this.friendRequests == null) this.friendRequests = new LinkedList<>();
        return friendRequests; 
    }

    public int getNumberOfFriends() { return numberOfFriends; }
    public void setNumberOfFriends(int n) { numberOfFriends = n; }
    public void incrementFriends() { numberOfFriends++; }
    public void decrementFriends() { numberOfFriends--; }

    // 视图展示

    public void displayHobbies() {
        System.out.println("Hobbies (ArrayList): " + hobbies);
    }
    
    public void displayJobs() {
        System.out.println("Job History (Stack, latest first): " + jobHistory);
    }

    @Override
    public String toString() {
        return name + " (" + username + ") - " + email;
    }
}