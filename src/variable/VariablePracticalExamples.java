package variable;

import java.util.ArrayList;
import java.util.List;

/**
 * Java 变量与类型转换的实际开发示例，兼容 JDK 8。
 *
 * 本类重点演示：
 * 1. 变量声明、初始化、作用域和 final；
 * 2. 字段默认值与局部变量确定性赋值；
 * 3. 命名规范、连续赋值和变量交换；
 * 4. 基本类型的自动转换、强制转换、精度丢失和溢出；
 * 5. 字符串与数字之间的安全转换；
 * 6. 引用变量以及 final 引用的真实含义。
 *
 * 直接在 IDE 中运行 main 方法，即可查看每个示例的输出。
 */
public class VariablePracticalExamples {

    /**
     * 类常量：值固定、所有实例共享，使用 static final 和全大写下划线命名。
     */
    private static final int MAX_RETRY_COUNT = 3;

    public static void main(String[] args) {
        declarationAndScopeScenario();
        defaultValueScenario();
        assignmentAndSwapScenario();
        primitiveConversionScenario();
        stringNumberConversionScenario();
        finalReferenceScenario();
    }

    /**
     * 场景一：声明并初始化一个订单处理所需的局部变量。
     *
     * Java 是静态类型语言，变量必须先声明，并且局部变量必须确定赋值后才能读取。
     */
    private static void declarationAndScopeScenario() {
        printTitle("1. 变量声明、初始化、作用域和 final");

        // 声明时直接初始化，语义最清晰，也是大多数业务代码的推荐写法。
        String orderNumber = "ORD20261205001";
        int quantity = 2;
        double unitPrice = 99.90D;
        boolean paid = true;

        // 可以先声明、后赋值，但在读取 score 之前必须完成赋值。
        int score;
        score = 90;

        // final 局部变量只能赋值一次；这里先声明再赋值也是合法的。
        final int maxRetryCount;
        maxRetryCount = MAX_RETRY_COUNT;
        // maxRetryCount = 4; // 编译错误：不能再次赋值

        System.out.println("订单号：" + orderNumber);
        System.out.println("购买数量：" + quantity);
        System.out.println("商品单价：" + unitPrice);
        System.out.println("是否已支付：" + paid);
        System.out.println("考试分数：" + score);
        System.out.println("最大重试次数：" + maxRetryCount);

        int payableAmount = 100;
        if (paid) {
            // discount 声明在 if 代码块中，只在这个代码块及其嵌套代码块内有效。
            int discount = 10;
            payableAmount = payableAmount - discount;
            System.out.println("使用优惠：" + discount);
        }
        // System.out.println(discount); // 编译错误：discount 已超出作用域
        System.out.println("示例应付金额：" + payableAmount);

        // 下面是没有确定赋值的反例，取消注释后无法编译：
        // int unreadCount;
        // System.out.println(unreadCount);
    }

    /**
     * 场景二：字段有默认零值，局部变量没有默认值。
     *
     * 虽然字段会自动初始化，业务代码仍建议显式设置重要字段的初始值，
     * 不要把“字段恰好默认为 0 或 null”当成不清晰的隐式业务规则。
     */
    private static void defaultValueScenario() {
        printTitle("2. 字段默认值与局部变量");

        FieldDefaults defaults = new FieldDefaults();
        System.out.println("int 字段默认值：" + defaults.count);
        System.out.println("boolean 字段默认值：" + defaults.enabled);
        System.out.println("double 字段默认值：" + defaults.rate);
        System.out.println("char 字段默认值的数值：" + (int) defaults.separator);
        System.out.println("引用字段默认值：" + defaults.description);

        // 局部变量不会自动获得上述默认值，必须先确定赋值再使用。
        int localCount = 0;
        System.out.println("显式初始化的局部变量：" + localCount);
    }

    /**
     * 场景三：连续赋值和交换变量。
     *
     * 为了提高可读性，实际开发通常每行声明一个变量；
     * 多重声明 int a = 1, b = 2 虽合法，但不适合写得很复杂。
     */
    private static void assignmentAndSwapScenario() {
        printTitle("3. 多重声明、连续赋值与变量交换");

        int first;
        int second;
        int third;

        // 赋值表达式从右向左执行：third = 0，然后 second = third，最后 first = second。
        // 这不是“同时赋值”，只是连续使用赋值表达式的结果。
        first = second = third = 0;
        System.out.println("连续赋值结果：" + first + "、" + second + "、" + third);

        int left = 10;
        int right = 20;

        // 使用临时变量保存 left 的原值，避免覆盖后丢失。
        int temporary = left;
        left = right;
        right = temporary;
        System.out.println("交换后的 left：" + left);
        System.out.println("交换后的 right：" + right);
    }

    /**
     * 场景四：基本类型转换。
     *
     * 重点：自动转换不代表绝对没有精度损失。
     * int/long 转成 float，以及 long 转成 double 时，都可能丢失精度。
     */
    private static void primitiveConversionScenario() {
        printTitle("4. 基本类型转换、精度与溢出");

        byte byteValue = 10;
        short shortValue = byteValue; // byte -> short，自动转换
        int intValue = shortValue;    // short -> int，自动转换
        long longValue = intValue;    // int -> long，自动转换
        double doubleValue = longValue; // long -> double，自动转换，但大 long 可能有精度损失

        System.out.println("自动转换后的 int：" + intValue);
        System.out.println("自动转换后的 long：" + longValue);
        System.out.println("自动转换后的 double：" + doubleValue);

        // 2^24 + 1 超出 float 能连续精确表示的整数范围，自动转换后可能丢失末位。
        int preciseInteger = 16_777_217;
        float approximateFloat = preciseInteger;
        System.out.println("原始 int：" + preciseInteger);
        System.out.println("自动转成 float：" + approximateFloat);
        System.out.println("float 再转回 int：" + (int) approximateFloat);

        double decimal = 3.9D;
        int truncated = (int) decimal;
        long rounded = Math.round(decimal);
        System.out.println("double 强转 int：" + truncated); // 截断小数部分，不是四舍五入
        System.out.println("Math.round 四舍五入：" + rounded);

        long outsideIntRange = 3_000_000_000L;
        int overflowed = (int) outsideIntRange;
        System.out.println("超出 int 范围后强转：" + overflowed); // 高位被丢弃，结果溢出

        try {
            // JDK 8 的 Math.toIntExact() 在无法精确表示时抛出异常，避免静默溢出。
            int exact = Math.toIntExact(outsideIntRange);
            System.out.println("精确转换结果：" + exact);
        } catch (ArithmeticException e) {
            System.out.println("精确转换已拦截溢出：" + e.getMessage());
        }

        char letter = 'A';
        int unicodeCodePoint = letter;
        char nextLetter = (char) 66;
        System.out.println("字符 A 的 Unicode 数值：" + unicodeCodePoint);
        System.out.println("数值 66 对应的字符：" + nextLetter);

        // byte -> char、char -> short 不能直接自动转换，因为它们不是简单的“小范围到大范围”。
        // char character = byteValue;  // 编译错误
        // short number = letter;      // 编译错误
    }

    /**
     * 场景五：处理请求中的年龄文本，并把数字转换为展示文本。
     *
     * Integer.parseInt() 只负责格式转换；年龄范围仍需根据业务规则单独校验。
     */
    private static void stringNumberConversionScenario() {
        printTitle("5. 实际开发：字符串与数字转换");

        String rawAge = " 25 ";
        int age = parseAge(rawAge);
        System.out.println("解析并校验后的年龄：" + age);

        String ageText = String.valueOf(age);
        String priceText = String.valueOf(3.14D);
        System.out.println("int 转字符串：" + ageText);
        System.out.println("double 转字符串：" + priceText);

        try {
            parseAge("200");
        } catch (IllegalArgumentException e) {
            System.out.println("非法年龄已拦截：" + e.getMessage());
        }

        try {
            parseAge("25.5");
        } catch (IllegalArgumentException e) {
            System.out.println("非整数年龄已拦截：" + e.getMessage());
        }
    }

    /**
     * 把外部年龄文本转换成合法的 int。
     * 校验顺序：null -> 空白 -> 数字格式 -> 业务范围。
     */
    private static int parseAge(String rawAge) {
        if (rawAge == null) {
            throw new IllegalArgumentException("年龄不能为 null");
        }

        String text = rawAge.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("年龄不能是空白字符串");
        }

        final int age;
        try {
            // parseInt 返回基本类型 int；文本不是合法整数时抛出 NumberFormatException。
            age = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("年龄必须是整数，实际值：" + rawAge, e);
        }

        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("年龄必须在 0 到 150 之间，实际值：" + age);
        }
        return age;
    }

    /**
     * 场景六：理解引用变量和 final。
     *
     * final 限制的是引用变量不能重新指向另一个对象，
     * 并不会自动让引用指向的对象变成不可变对象。
     */
    private static void finalReferenceScenario() {
        printTitle("6. 引用变量与 final 的真实含义");

        String first = new String("Java");
        String second = first;

        // 两个引用变量此时指向同一个 String 对象。
        System.out.println("两个引用是否指向同一对象：" + (first == second));

        // second 改为指向另一个对象，不会改变 first 的指向。
        second = new String("Python");
        System.out.println("first：" + first);
        System.out.println("second：" + second);

        final List<String> tags = new ArrayList<>();
        tags.add("Java");       // 合法：修改的是对象内容，不是 tags 的引用指向
        tags.add("Variables"); // 合法
        // tags = new ArrayList<>(); // 编译错误：final 引用不能重新赋值

        System.out.println("final 引用指向的可变列表：" + tags);
    }

    /**
     * 仅用于展示字段默认值。生产代码不要依赖模糊的隐式初始值。
     */
    private static class FieldDefaults {
        private int count;             // 默认 0
        private boolean enabled;       // 默认 false
        private double rate;           // 默认 0.0
        private char separator;        // 默认 '\u0000'
        private String description;    // 默认 null
    }

    private static void printTitle(String title) {
        System.out.println();
        System.out.println("========== " + title + " ==========");
    }

    /*
     * JDK 10+ 可以为局部变量使用 var，让编译器推断类型：
     *
     * var userName = "张三";       // 推断为 String
     * var retryCount = 3;          // 推断为 int
     *
     * var 不会改变 Java 的静态类型特征，也不能用于未初始化的局部变量：
     * var value;                   // 编译错误
     *
     * 当前命令行环境是 JDK 8，因此以上代码只作版本对照，不参与编译。
     */
}
