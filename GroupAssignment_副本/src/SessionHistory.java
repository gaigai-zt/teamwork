import java.util.LinkedList;

/**
 * 使用 LinkedList 存储会话交互历史
 * 每次用户执行操作（查看账户、搜索等）都记录一条记录
 */
public class SessionHistory {
    private LinkedList<String> history;   // LinkedList 实现回溯

    public SessionHistory() {
        history = new LinkedList<>();
    }

    public void addRecord(String action) {
        history.addLast(action);
    }

    public void showHistory() {
        if (history.isEmpty()) {
            System.out.println("No session history.");
            return;
        }
        System.out.println("=== Session Interaction History ===");
        for (int i = 0; i < history.size(); i++) {
            System.out.println((i+1) + ". " + history.get(i));
        }
    }

    // 可选：返回上一个记录
    public String getLast() {
        return history.peekLast();
    }

    public void clear() {
        history.clear();
    }
}
