import java.util.*;

import java.io.Serializable;
import java.util.*;

/**
 * 无向图，管理好友关系。使用邻接表。
 */
public class FriendGraph implements Serializable {
    private static final long serialVersionUID = 1L; // 推荐加上版本号
    
    
    private CustomHashMap<String, Set<String>> adj;   

    public FriendGraph() {
        adj = new CustomHashMap<>(); 
    }

    // 添加好友关系（双向）
    public void addFriend(String userA, String userB) {
        if (!adj.containsKey(userA)) {
            adj.put(userA, new HashSet<>());
        }
        adj.get(userA).add(userB);

        if (!adj.containsKey(userB)) {
            adj.put(userB, new HashSet<>());
        }
        adj.get(userB).add(userA);
    }

    // 移除好友
    public void removeFriend(String userA, String userB) {
        if (adj.containsKey(userA)) {
            adj.get(userA).remove(userB);
        }
        if (adj.containsKey(userB)) {
            adj.get(userB).remove(userA);
        }
    }

    // 获取某个用户的好友列表
    public Set<String> getFriends(String username) {
        if (adj.containsKey(username)) {
            return adj.get(username);
        }
        return new HashSet<>(); // 如果没有找到，返回空集合
    }

    // 是否为好友
    public boolean areFriends(String userA, String userB) {
        Set<String> friendsA = getFriends(userA);
        return friendsA.contains(userB);
    }

    // 寻找共同好友
    public Set<String> findMutualFriends(String userA, String userB) {
        Set<String> friendsA = getFriends(userA);
        Set<String> friendsB = getFriends(userB);
        
        Set<String> mutual = new HashSet<>(friendsA);
        mutual.retainAll(friendsB); 
        
        return mutual;
    }
}