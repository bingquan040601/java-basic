package print;

import java.util.Arrays;
import java.util.Locale;

/**
 * Java 控制台常见打印方式：print、println、printf，兼容 JDK 8。
 *
 * 本类重点演示：
 * 1. print 与 println 的换行区别；
 * 2. 常见数据类型、null 和数组的打印；
 * 3. printf 的常用占位符；
 * 4. 宽度、对齐、补零和小数精度；
 * 5. %n 换行、%% 百分号、Locale 和参数复用。
 *
 * 直接在 IDE 中运行 main 方法，即可查看每个示例的结果。
 */
public class PrintExamples {

    public static void main(String[] args) {
        printAndPrintln();
        printCommonValues();
        printfBasicPlaceholders();
        printfWidthAndPrecision();
        printfNewlineAndPercent();
        printfLocaleAndArgumentReuse();
    }

    /**
     * 场景一：print 不换行，println 输出后换行。
     */
    private static void printAndPrintln() {
        printTitle("1. print 与 println");

        // print 只输出内容，不会在末尾自动添加换行符。
        System.out.print("Hello");
        System.out.print(" ");
        System.out.print("Java");

        // 不带参数的 println() 只输出一个换行，避免后续内容继续接在 Java 后面。
        System.out.println();

        // println 先输出内容，再输出平台对应的换行符。
        System.out.println("第一行");
        System.out.println("第二行");

        // 也可以单独使用 println() 输出一个空行。
        System.out.println();
        System.out.println("上一行是空行");
    }

    /**
     * 场景二：使用 println 打印常见数据，并注意数组和字符串拼接。
     */
    private static void printCommonValues() {
        printTitle("2. 常见数据类型的打印");

        System.out.println("字符串：" + "Java");
        System.out.println("整数：" + 42);
        System.out.println("小数：" + 3.14);
        System.out.println("字符：" + 'A');
        System.out.println("布尔值：" + true);

        String nickname = null;
        // println 可以打印值为 null 的引用，结果为文本 null，不会抛出空指针异常。
        System.out.println("昵称为 null：" + nickname);

        int[] scores = {90, 85, 100};
        // 直接打印数组，通常只能看到数组类型和哈希值，例如 [I@1b6d3586，而不是数组元素。
        System.out.println("直接打印数组：" + scores);
        // Arrays.toString() 把一维数组转换为可读的字符串。
        System.out.println("打印数组元素：" + Arrays.toString(scores));

        // 字符串拼接从左向右执行：先得到“结果：2”，再拼接 3。
        System.out.println("结果：" + 2 + 3);       // 输出：结果：23
        // 使用括号先完成加法，再进行字符串拼接。
        System.out.println("结果：" + (2 + 3));     // 输出：结果：5
    }

    /**
     * 场景三：printf 按格式模板输出，常用占位符必须与参数类型匹配。
     */
    private static void printfBasicPlaceholders() {
        printTitle("3. printf 常用占位符");

        String name = "张三";
        int age = 20;
        char grade = 'A';
        boolean enabled = true;
        double balance = 256.8;

        // %s：字符串或一般对象；%d：十进制整数；%c：字符；%b：布尔值。
        // %.2f：浮点数保留两位小数；%n：使用当前平台的换行符。
        System.out.printf(
                "姓名：%s，年龄：%d，等级：%c，启用：%b，余额：%.2f 元%n",
                name, age, grade, enabled, balance
        );

        String orderId = "ORD20261206001";
        int quantity = 3;
        double unitPrice = 1299.5;
        System.out.printf(
                "订单号：%s，数量：%d，单价：%.2f 元%n",
                orderId, quantity, unitPrice
        );

        // 错误示例：%d 不能接收 String，运行时会抛出 IllegalFormatConversionException。
        // System.out.printf("年龄：%d%n", "20");
    }

    /**
     * 场景四：通过宽度、对齐、补零和精度生成整齐的控制台文本。
     */
    private static void printfWidthAndPrecision() {
        printTitle("4. printf 宽度、对齐与精度");

        // %06d：整数至少占 6 位，不足时在左侧补 0。
        System.out.printf("用户编号：USER-%06d%n", 25);

        // .2 表示保留两位小数，会按照格式化规则进行舍入。
        System.out.printf("圆周率保留两位小数：%.2f%n", 3.14159);

        // %-12s：字符串至少占 12 个字符，不足时右补空格，负号表示左对齐。
        // %8s、%8d：至少占 8 个字符，默认右对齐。
        // %12.2f：浮点数至少占 12 个字符，并保留两位小数。
        System.out.printf("%-12s %8s %12s%n", "Product", "Quantity", "Amount");
        System.out.printf("%-12s %8d %12.2f%n", "Keyboard", 2, 398.00);
        System.out.printf("%-12s %8d %12.2f%n", "Mouse", 1, 99.90);

        // 宽度按字符数计算，不是终端显示宽度；中文等宽字体下也可能无法完美对齐。
        System.out.printf("%-8s：%s%n", "中文", "终端中的视觉对齐需要额外处理");
    }

    /**
     * 场景五：printf 不会自动换行，%n 表示换行，%% 表示字面量百分号。
     */
    private static void printfNewlineAndPercent() {
        printTitle("5. printf 换行与百分号");

        // 两次 printf 之间没有 %n，所以内容会输出在同一行。
        System.out.printf("下载进度：%d%%", 80);
        System.out.printf("，状态：%s%n", "下载中");

        // %n 会根据当前操作系统选择换行符，不要求调用者写死 \n 或 \r\n。
        System.out.printf("第一行%n第二行%n");

        // 要输出普通百分号必须写成 %%；最后的 %n 仍表示换行。
        System.out.printf("任务完成度：%d%%%n", 100);
    }

    /**
     * 场景六：明确地区格式、复用参数，并区分 printf 与 String.format。
     */
    private static void printfLocaleAndArgumentReuse() {
        printTitle("6. Locale、参数复用与 String.format");

        double amount = 12345.678;
        // Locale.CHINA 明确使用中国地区的数字格式，避免结果依赖运行环境的默认地区。
        System.out.printf(Locale.CHINA, "订单金额：%,.2f 元%n", amount);

        String name = "李四";
        // %1$s 表示使用第 1 个参数，同一个参数可以在模板中重复使用。
        System.out.printf("你好，%1$s！欢迎 %1$s 回来。%n", name);

        // printf 直接输出到控制台；String.format 返回格式化后的字符串，可继续使用。
        String message = String.format(Locale.CHINA, "订单金额：%,.2f 元", amount);
        System.out.println("String.format 返回结果：" + message);

        String userInput = "当前进度为 100%";
        // 外部内容应作为 %s 的参数传入，不要直接把它当作 printf 的格式模板。
        System.out.printf("外部输入：%s%n", userInput);
        // 不推荐：System.out.printf(userInput);，其中的 % 可能被当作格式符解析。
    }

    private static void printTitle(String title) {
        System.out.println();
        System.out.println("========== " + title + " ==========");
    }
}
