package inputoutput;

import java.util.Locale;
import java.util.Scanner;

/**
 * Java 控制台输入输出示例，兼容 JDK 8。
 *
 * 本类重点演示：
 * 1. println、print 和 printf 的基本输出方式；
 * 2. 使用 Scanner 读取整行、整数和浮点数；
 * 3. nextInt/nextDouble 与 nextLine 混用时的换行处理；
 * 4. 使用 nextLine + Integer.parseInt 严格校验整行数字输入；
 * 5. 数字格式校验与业务范围校验的区别。
 *
 * 运行 main 方法后，可按提示依次输入：
 * 姓名、年龄、身高、城市、采购数量。
 * 采购数量会先拒绝非数字、空行和超出范围的值，直到输入合法为止。
 */
public class InputOutputPracticalExamples {

    public static void main(String[] args) {
        basicOutputScenario();

        // Locale.ROOT 让本示例的小数输入统一使用点号，例如 1.75。
        // 这是独立命令行程序，结束时关闭 scanner 及其包装的 System.in 没有问题。
        try (Scanner scanner = new Scanner(System.in).useLocale(Locale.ROOT)) {
            scannerInputScenario(scanner);
            validatedInputScenario(scanner);
        }
    }

    /**
     * 场景一：println 自动换行，print 不自动换行，printf 按格式输出。
     */
    private static void basicOutputScenario() {
        printTitle("1. System.out 基本输出");

        System.out.println("Hello, World!");

        System.out.print("Hello ");
        // print 本身不换行；这里的 \n 是字符串中显式提供的换行符。
        System.out.print("World\n");

        // printf 也不会自动换行；%n 使用当前平台的换行符。
        System.out.printf("姓名：%s，年龄：%d，身高：%.2f 米%n", "Alice", 25, 1.75D);

        System.out.print("下载中...");
        System.out.print("完成");
        System.out.println(); // 输出一个换行，避免后续提示继续挤在同一行
    }

    /**
     * 场景二：Scanner 基本输入，以及数值输入后继续读取整行文本。
     *
     * 建议测试输入：
     * 张三
     * 25
     * 1.75
     * 北京
     */
    private static void scannerInputScenario(Scanner scanner) {
        printTitle("2. Scanner 输入与 nextLine 混用");

        // 使用 print 显示提示，让用户可以在提示文字所在行直接输入。
        System.out.print("请输入你的名字：");
        String name = scanner.nextLine().trim();

        System.out.print("请输入年龄：");
        int age = scanner.nextInt();

        System.out.print("请输入身高（米）：");
        double height = scanner.nextDouble();

        // nextInt() 和 nextDouble() 只读取数字 token，通常不会消费其后的换行符。
        // 在调用下一次 nextLine() 前，先消耗当前行剩余内容和行尾换行。
        scanner.nextLine();

        System.out.print("请输入所在城市：");
        String city = scanner.nextLine().trim();

        System.out.println("你好，" + name);
        System.out.println("明年你 " + (age + 1) + " 岁");
        System.out.printf("身高：%.2f 米，所在城市：%s%n", height, city);

        // nextInt()/nextDouble() 只保证能按相应类型读取，不负责业务合法性。
        // 例如年龄为 -1 时仍能读取成功，真实业务必须另行校验。
    }

    /**
     * 场景三：整行读取并校验采购数量。
     *
     * 相比 nextInt()，nextLine() 可以拿到完整的一行，避免 "3 abc"
     * 被拆成两次输入，也便于明确拒绝空行和多余内容。
     */
    private static void validatedInputScenario(Scanner scanner) {
        printTitle("3. 实际开发：循环校验非法输入");

        int quantity = readQuantity(scanner, 1, 1000);
        System.out.printf("已确认采购数量：%d 件%n", quantity);
    }

    /**
     * 反复读取，直到获得指定闭区间内的整数。
     *
     * Integer.parseInt 负责检查整数格式；最小值和最大值负责检查业务范围。
     */
    private static int readQuantity(Scanner scanner, int minimum, int maximum) {
        while (true) {
            System.out.printf("请输入采购数量（%d-%d）：", minimum, maximum);

            // 对交互程序而言通常会继续等待；脚本输入耗尽时则明确失败，避免死循环。
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("输入已结束，未读取到合法采购数量");
            }

            String text = scanner.nextLine().trim();
            if (text.isEmpty()) {
                System.out.println("输入不能为空，请重新输入。");
                continue;
            }

            final int quantity;
            try {
                // 整行解析："3 abc"、"3.5" 和 "abc" 都不会被当成合法整数。
                quantity = Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("数字格式不正确，请输入整数，实际输入：" + text);
                continue;
            }

            if (quantity < minimum || quantity > maximum) {
                System.out.println("数量超出范围，请输入 " + minimum + " 到 " + maximum
                        + " 之间的整数。");
                continue;
            }

            return quantity;
        }
    }

    private static void printTitle(String title) {
        System.out.println();
        System.out.println("========== " + title + " ==========");
    }
}
