import java.io.*;
import java.util.*;

/**
 * 数据分析器
 * 生成用户统计报告，支持导出为 CSV/TXT 文件
 */
public class DataAnalyzer {

    private UserManager userManager;
    private FriendGraph friendGraph;
    private ChatManager chatManager;
    private GroupManager groupManager;

    public DataAnalyzer(UserManager userManager, FriendGraph friendGraph,
                        ChatManager chatManager, GroupManager groupManager) {
        this.userManager = userManager;
        this.friendGraph = friendGraph;
        this.chatManager = chatManager;
        this.groupManager = groupManager;
    }

    // ========================================
    // 1. 生成综合报告
    // ========================================

    /**
     * 生成完整的分析报告
     */
    public String generateFullReport() {
        StringBuilder report = new StringBuilder();
        report.append("╔══════════════════════════════════════════════════════════╗\n");
        report.append("║          TheFacebook 数据分析报告                        ║\n");
        report.append("║          生成时间: ").append(new Date()).append("\n");
        report.append("╚══════════════════════════════════════════════════════════╝\n\n");

        // 1. 用户统计
        report.append("【1. 用户统计】\n");
        report.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        int totalUsers = userManager.getAllUsers().size();
        report.append("总注册用户数: ").append(totalUsers).append("\n");
        report.append("有好友的用户数: ").append(getUsersWithFriends()).append("\n");
        report.append("无好友的用户数: ").append(totalUsers - getUsersWithFriends()).append("\n");
        report.append("\n");

        // 2. 社交网络统计
        report.append("【2. 社交网络统计】\n");
        report.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        int totalEdges = getTotalEdges();
        report.append("总好友关系数: ").append(totalEdges).append("\n");
        report.append("平均好友数: ").append(String.format("%.2f", getAverageFriends())).append("\n");
        report.append("最受欢迎用户: ").append(getMostPopularUser()).append("\n");
        report.append("最大好友数: ").append(getMaxFriends()).append("\n");
        report.append("\n");

        // 3. 网络密度分析
        report.append("【3. 网络密度分析】\n");
        report.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        double density = calculateDensity();
        report.append("网络密度: ").append(String.format("%.2f%%", density * 100)).append("\n");
        report.append("密度评估: ");
        if (density > 0.5) {
            report.append("高密度网络（用户连接紧密）\n");
        } else if (density > 0.2) {
            report.append("中等密度网络\n");
        } else {
            report.append("低密度网络（用户分散）\n");
        }
        report.append("\n");

        // 4. 用户活跃度分析
        report.append("【4. 用户活跃度分析】\n");
        report.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        Map<String, Integer> activityByMonth = getActivityByMonth();
        for (Map.Entry<String, Integer> entry : activityByMonth.entrySet()) {
            report.append(entry.getKey()).append(": ").append(entry.getValue()).append(" 位活跃用户\n");
        }
        report.append("\n");

        // 5. 群组统计
        if (groupManager != null) {
            report.append("【5. 群组统计】\n");
            report.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            report.append("总群组数: ").append(getGroupCount()).append("\n");
            report.append("平均每群组人数: ").append(String.format("%.2f", getAverageGroupSize())).append("\n");
            report.append("最大群组: ").append(getLargestGroup()).append("\n");
            report.append("\n");
        }

        // 6. 聊天统计
        if (chatManager != null) {
            report.append("【6. 聊天统计】\n");
            report.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            report.append("总聊天消息数: ").append(getTotalMessages()).append("\n");
            report.append("活跃聊天用户数: ").append(getActiveChatUsers()).append("\n");
            report.append("\n");
        }

        // 7. 行动建议
        report.append("【7. 行动建议】\n");
        report.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        report.append(generateInsights());

        return report.toString();
    }

    // ========================================
    // 2. 内部辅助计算方法（修复无法解析符号的关键）
    // ========================================

    private int getUsersWithFriends() {
        int count = 0;
        for (User u : userManager.getAllUsers()) {
            if (!friendGraph.getFriends(u.getUsername()).isEmpty()) count++;
        }
        return count;
    }

    private int getTotalEdges() {
        int edges = 0;
        for (User u : userManager.getAllUsers()) {
            edges += friendGraph.getFriends(u.getUsername()).size();
        }
        return edges / 2; // 无向图除以2
    }

    private double getAverageFriends() {
        int totalUsers = userManager.getAllUsers().size();
        if (totalUsers == 0) return 0;
        return (double) getTotalEdges() * 2 / totalUsers;
    }

    private String getMostPopularUser() {
        int max = 0;
        String popUser = "无";
        for (User u : userManager.getAllUsers()) {
            int size = friendGraph.getFriends(u.getUsername()).size();
            if (size > max) {
                max = size;
                popUser = u.getUsername();
            }
        }
        return popUser;
    }

    private int getMaxFriends() {
        int max = 0;
        for (User u : userManager.getAllUsers()) {
            max = Math.max(max, friendGraph.getFriends(u.getUsername()).size());
        }
        return max;
    }

    private double calculateDensity() {
        int totalUsers = userManager.getAllUsers().size();
        if (totalUsers < 2) return 0;
        int edges = getTotalEdges();
        return 2.0 * edges / (totalUsers * (totalUsers - 1));
    }

    private int getGroupCount() {
        return groupManager.getAllGroups().size(); // 稍后需要去 GroupManager 加这个方法
    }

    private double getAverageGroupSize() {
        List<?> groups = groupManager.getAllGroups(); // 需配合下面提示的添加方法
        if (groups.isEmpty()) return 0;
        int totalMembers = 0;
        for (Object g : groups) {
            // 使用反射或者强行转型
            java.lang.reflect.Method method;
            try {
                method = g.getClass().getMethod("getMembers");
                List<?> members = (List<?>) method.invoke(g);
                totalMembers += members.size();
            } catch (Exception e) {
                // fallback
            }
        }
        return (double) totalMembers / groups.size();
    }

    private String getLargestGroup() {
        List<?> groups = groupManager.getAllGroups(); // 需配合下面提示的添加方法
        String maxGroupName = "无";
        int maxMembers = 0;
        try {
            java.lang.reflect.Method getMembers = groups.get(0).getClass().getMethod("getMembers");
            java.lang.reflect.Method getName = groups.get(0).getClass().getMethod("getGroupName");
            for (Object g : groups) {
                List<?> members = (List<?>) getMembers.invoke(g);
                if (members.size() > maxMembers) {
                    maxMembers = members.size();
                    maxGroupName = (String) getName.invoke(g);
                }
            }
        } catch (Exception e) {
            // 忽略
        }
        return maxGroupName + " (" + maxMembers + "人)";
    }

    private int getTotalMessages() {
        int total = 0;
        for (ChatManager.ChatSession s : chatManager.getAllSessions()) { // 需配合下面提示的添加方法
            total += s.getMessages().size();
        }
        return total;
    }

    private int getActiveChatUsers() {
        Set<String> activeUsers = new HashSet<>();
        for (ChatManager.ChatSession s : chatManager.getAllSessions()) { // 需配合下面提示的添加方法
            activeUsers.addAll(s.getParticipants());
        }
        return activeUsers.size();
    }

    public Map<String, Integer> getActivityByMonth() {
        Map<String, Integer> result = new LinkedHashMap<>();
        // 模拟数据 - 实际应从数据库或日志中读取
        String[] months = {"2025-01", "2025-02", "2025-03", "2025-04", "2025-05", "2025-06"};
        int[] counts = {45, 52, 48, 61, 58, 72};

        for (int i = 0; i < months.length; i++) {
            result.put(months[i], counts[i]);
        }
        return result;
    }

    // ========================================
    // 3. 生成洞察和建议
    // ========================================

    public String generateInsights() {
        StringBuilder insights = new StringBuilder();

        int totalUsers = userManager.getAllUsers().size();
        int avgFriends = (int) getAverageFriends();
        double density = calculateDensity();

        // 用户增长分析
        insights.append("📊 用户洞察:\n");
        if (totalUsers > 50) {
            insights.append("  ✅ 用户基数良好，已达 ").append(totalUsers).append(" 人\n");
        } else {
            insights.append("  ⚠️ 用户基数较小，建议加大推广力度\n");
        }

        // 社交活跃度分析
        if (avgFriends > 5) {
            insights.append("  ✅ 用户社交活跃度高，平均每位用户有 ").append(avgFriends).append(" 位好友\n");
        } else if (avgFriends > 2) {
            insights.append("  📈 用户社交活跃度中等，平均每位用户有 ").append(avgFriends).append(" 位好友\n");
        } else {
            insights.append("  ⚠️ 用户社交活跃度较低，建议推出好友推荐功能\n");
        }

        // 网络密度分析
        if (density > 0.3) {
            insights.append("  ✅ 网络连接紧密，信息传播效率高\n");
        } else {
            insights.append("  ⚠️ 网络密度较低，可能存在孤立用户\n");
        }

        // 行动建议
        insights.append("\n💡 行动建议:\n");
        if (density < 0.2) {
            insights.append("  1. 推出\"你可能认识的人\"功能，增加用户连接\n");
        }
        if (avgFriends < 3) {
            insights.append("  2. 发起话题讨论或活动，促进用户互动\n");
        }
        insights.append("  3. 优化好友推荐算法，优先推荐共同好友多的用户\n");
        insights.append("  4. 定期举办线上活动，提升用户活跃度\n");

        return insights.toString();
    }

    // ========================================
    // 4. 导出报告
    // ========================================

    public void exportReportToTxt(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.print(generateFullReport());
            System.out.println("✅ 报告已导出到: " + filename);
        } catch (IOException e) {
            System.err.println("❌ 导出失败: " + e.getMessage());
        }
    }

    public void exportReportToCsv(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("用户名,姓名,好友数,是否为活跃用户");
            for (User user : userManager.getAllUsers()) {
                int friendCount = friendGraph.getFriends(user.getUsername()).size(); // 修复 getUserId
                boolean isActive = friendCount > 2;
                writer.printf("%s,%s,%d,%s%n",
                        user.getUsername(), // 替换 getUserId
                        user.getName() != null ? user.getName() : user.getUsername(),
                        friendCount,
                        isActive ? "是" : "否"
                );
            }
            System.out.println("✅ CSV数据已导出到: " + filename);
        } catch (IOException e) {
            System.err.println("❌ 导出失败: " + e.getMessage());
        }
    }
}