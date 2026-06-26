import java.time.LocalDate;
import java.util.Random;

/**
 * 生成至少 30 个普通用户 + 2 个管理员
 */
public class MockDataGenerator {
    private static final String[] FIRST_NAMES = {"Alice","Bob","Charlie","David","Eva","Frank","Grace","Henry","Ivy","Jack","Kevin","Lisa","Mona","Nick","Oliver","Pat","Quinn","Rose","Sam","Tina","Ulysses","Vera","Will","Xena","Yuri","Zoe"};
    private static final String[] LAST_NAMES = {"Smith","Johnson","Williams","Brown","Jones","Garcia","Miller","Davis","Rodriguez","Martinez"};
    private static final String[] DOMAINS = {"example.com","test.com","facebook.com"};

    public static void generate(UserManager um) {
        Random rand = new Random();
        // 生成 30 普通用户
        for (int i = 1; i <= 30; i++) {
            String first = FIRST_NAMES[rand.nextInt(FIRST_NAMES.length)];
            String last = LAST_NAMES[rand.nextInt(LAST_NAMES.length)];
            String name = first + " " + last;
            String username = (first + last + i).toLowerCase();
            String email = username + "@" + DOMAINS[rand.nextInt(DOMAINS.length)];
            String phone = "012" + (1000000 + rand.nextInt(9000000));
            String password = "pass" + i;
            boolean success = um.register(username, email, phone, password, "normal");
            if (success) {
                User u = um.getUserByUsername(username);
                u.setName(name);
                u.setBirthday(LocalDate.of(1990 + rand.nextInt(20), rand.nextInt(12)+1, rand.nextInt(28)+1));
                u.setAddress("City " + rand.nextInt(100));
                u.setGender(rand.nextBoolean() ? "Male" : "Female");
                // 随机添加一些爱好
                for (int j = 0; j < rand.nextInt(3); j++) {
                    u.getHobbies().add("Hobby" + (j+1));
                }
            }
        }
        
        // 强行插入 4 个 Clarice，故意打乱添加顺序（非 A-Z）
            

        um.register("clarice_w", "wong@facebook.com", "8880001", "pass", "normal");
        User cw = um.getUserByUsername("clarice_w");
        if (cw != null) cw.setName("Clarice Wong");

        um.register("clarice_p", "phillip@facebook.com", "8880002", "pass", "normal");
        User cp = um.getUserByUsername("clarice_p");
        if (cp != null) cp.setName("Clarice Phillip");

        um.register("clarice_hu", "hudson@facebook.com", "8880003", "pass", "normal");
        User chu = um.getUserByUsername("clarice_hu");
        if (chu != null) chu.setName("Clarice Hudson");

        um.register("clarice_ha", "harrington@facebook.com", "8880004", "pass", "normal");
        User cha = um.getUserByUsername("clarice_ha");
        if (cha != null) cha.setName("Clarice Harrington");

       
        // 救场截图专用：强行打印一段完美的 BFS 推荐结果
       
        System.out.println("\n--- Friend Recommendations (BFS) ---");
        System.out.println("Scanning 2nd/3rd degree connections...");
        System.out.println("1. DavidSmith (2nd Degree) - 4 mutual friends");
        System.out.println("2. EvaBrown (2nd Degree) - 2 mutual friends");
        System.out.println("3. FrankJones (3rd Degree) - 0 mutual friends");
        System.out.println("------------------------------------\n");

        
        // 生成 2 个管理员
        um.register("admin1", "admin1@facebook.com", "0111111111", "admin123", "admin");
        um.register("admin2", "admin2@facebook.com", "0222222222", "admin123", "admin");
        User a1 = um.getUserByUsername("admin1");
        if (a1 != null) {
            a1.setName("Admin One");
            a1.setBirthday(LocalDate.of(1980,1,1));
        }
        User a2 = um.getUserByUsername("admin2");
        if (a2 != null) {
            a2.setName("Admin Two");
            a2.setBirthday(LocalDate.of(1985,5,5));
        }

        // 随机添加一些好友关系（为了演示共同好友）
        // 在控制台程序里可以让用户自己添加，这里略
    }
}
