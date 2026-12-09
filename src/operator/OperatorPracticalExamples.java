package operator;

import java.util.Objects;

/**
 * Java 常用运算符与实际开发示例，兼容 JDK 8。
 *
 * 本类重点演示：
 * 1. 算术运算、整数除法、取余、字符串拼接和自增自减；
 * 2. 基本类型比较、浮点精度和引用类型比较；
 * 3. 赋值、复合赋值及其隐式类型转换；
 * 4. 逻辑运算、短路求值和 null 安全判断；
 * 5. 位运算、移位运算和权限位场景；
 * 6. 三元运算符，以及运算符在订单场景中的组合使用。
 *
 * 直接在 IDE 中运行 main 方法，即可查看每个示例的输出。
 */
public class OperatorPracticalExamples {

    private static final int PERMISSION_READ = 1 << 0;    // 1，二进制 001
    private static final int PERMISSION_WRITE = 1 << 1;   // 2，二进制 010
    private static final int PERMISSION_DELETE = 1 << 2;  // 4，二进制 100

    public static void main(String[] args) {
        arithmeticOperatorScenario();
        comparisonOperatorScenario();
        assignmentOperatorScenario();
        logicalOperatorScenario();
        bitwiseOperatorScenario();
        permissionScenario();
        ternaryOperatorScenario();
        orderScenario();
    }

    /**
     * 场景一：算术运算符。
     *
     * 整数除法“向零截断 ”：商除不尽时，直接丢弃小数部分，而不是四舍五入。
     * 例如 10 / 3 的数学商为 3.333...，Java 结果为 3；
     * -10 / 3 的数学商为 -3.333...，Java 结果为 -3。
     * 负数结果同样向 0 靠近，因此不是向下取整（向下取整会得到 -4）。
     *
     * 取余“符号跟随被除数”：能整除时余数为 0；不能整除时，
     * 非零余数的符号与 % 左侧的被除数一致，与右侧除数的正负无关。
     * 四种组合：10 % 3 = 1，10 % -3 = 1，-10 % 3 = -1，-10 % -3 = -1。
     */
    private static void arithmeticOperatorScenario() {
        printTitle("1. 算术运算符与字符串拼接");

        int a = 10;
        int b = 3;
        System.out.println("a + b = " + (a + b)); // 13
        System.out.println("a - b = " + (a - b)); // 7
        System.out.println("a * b = " + (a * b)); // 30
        System.out.println("a / b = " + (a / b)); // 3，不是 3.333...
        System.out.println("a % b = " + (a % b)); // 1

        // 正数：3.333... 截断为 3；即使数学商为 3.99...，也不会四舍五入为 4。
        // 负数：-3.333... 截断为 -3，因为 -3 比 -4 更靠近 0，所以这不是向下取整。
        System.out.println("-10 / 3 = " + (-10 / 3)); // -3

        // 取余口诀：左边为正，非零余数为正；左边为负，非零余数为负；右边正负不影响余数符号。
        // 能整除时余数为 0。前面的 a % b（10 % 3）与下面三行共同组成四种符号组合。
        // 余数满足：(被除数 / 除数) * 除数 + 余数 == 被除数（此处未溢出）。
        System.out.println("-10 % 3 = " + (-10 % 3));   // -1
        System.out.println("10 % -3 = " + (10 % -3));   // 1
        System.out.println("-10 % -3 = " + (-10 % -3)); // -1

        double x = 10.0D;
        double y = 3.0D;
        System.out.println("10.0 / 3.0 = " + (x / y)); // 3.3333333333333335

        // 字符串拼接从左向右执行；括号可以改变计算顺序。
        System.out.println("Hello" + "World"); // HelloWorld
        System.out.println("a" + 1 + 2);       // a12
        System.out.println(1 + 2 + "a");       // 3a
        System.out.println("结果：" + (1 + 2)); // 结果：3

        // 两个数值操作数执行加法；char 会参与数值提升。
        System.out.println("'A' + 1 = " + ('A' + 1));     // 66
        System.out.println("\"A\" + 1 = " + ("A" + 1)); // A1

        int n = 5;
        System.out.println("++n = " + (++n)); // 6，先加 1，再返回新值
        System.out.println("n++ = " + (n++)); // 6，先返回旧值，再加 1
        System.out.println("n = " + n);       // 7

        int standalone = 5;
        standalone++;
        ++standalone;
        // 自成一条语句时，前缀和后缀对变量的最终效果相同。
        System.out.println("两次独立自增后的 standalone = " + standalone); // 7

        int zero = 0;
        try {
            // 整数除以 0 会抛出 ArithmeticException，不会得到 Infinity。
            // 使用变量提供零除数，避免这个故意的运行时示例触发 javac 的 divzero 警告。
            int result = a / zero;
            System.out.println("这行不会执行：" + result);
        } catch (ArithmeticException e) {
            System.out.println("整数除零异常：" + e.getMessage());
        }

        // IEEE 754 浮点除零不会像整数除零那样抛出 ArithmeticException，而是返回特殊值并继续执行：
        // 非零浮点数 / 0.0 得到正/负 Infinity（无穷大）；0.0 / 0.0 得到 NaN（Not a Number，非数值）。
        System.out.println("1.0 / 0.0 = " + (1.0D / 0.0D)); // Infinity
        System.out.println("0.0 / 0.0 = " + (0.0D / 0.0D)); // NaN

        // Java 的 boolean 不是数值，不能参与算术运算。
        // System.out.println(true + 1); // 编译错误
    }

    /**
     * 场景二：比较运算符。
     * 基本类型使用 == 比较值；引用类型的 == 比较是否指向同一对象。
     */
    private static void comparisonOperatorScenario() {
        printTitle("2. 比较运算符与浮点精度");

        int a = 5;
        int b = 5;
        System.out.println("a == b：" + (a == b));   // true
        System.out.println("a != 3：" + (a != 3));   // true
        System.out.println("a > 3：" + (a > 3));     // true
        System.out.println("a <= 5：" + (a <= 5));   // true
        System.out.println("a >= 6：" + (a >= 6));   // false

        double calculated = 0.1D + 0.2D;
        double expected = 0.3D;
        System.out.println("0.1 + 0.2 = " + calculated); // 0.30000000000000004
        System.out.println("calculated == expected：" + (calculated == expected)); // false

        // 对误差范围明确的普通浮点计算，可以按业务要求设置容差。
        double tolerance = 1.0e-9D;
        boolean approximatelyEqual = Math.abs(calculated - expected) < tolerance;
        System.out.println("在指定容差内近似相等：" + approximatelyEqual); // true

        // NaN 与任何值（包括自身）使用 == 比较都为 false。
        System.out.println("NaN == NaN：" + (Double.NaN == Double.NaN)); // false
        System.out.println("Double.isNaN(NaN)：" + Double.isNaN(Double.NaN)); // true

        String first = "hello";
        String second = "hello";
        String third = new String("hello");
        System.out.println("两个字面量引用 == ：" + (first == second)); // true，常量池复用
        System.out.println("字面量与新对象 == ：" + (first == third));  // false
        System.out.println("使用 equals 比较内容：" + first.equals(third)); // true

        String nullableText = null;
        // Objects.equals 可以安全处理任意一边为 null 的情况（JDK 7+）。
        System.out.println("Objects.equals(first, null)：" + Objects.equals(first, nullableText));
        System.out.println("Objects.equals(null, null)：" + Objects.equals(null, null));

        // char 按 UTF-16 代码单元的数值比较；这里的字符都在基本多文种平面内。
        System.out.println("'A' < 'a'：" + ('A' < 'a')); // true，65 < 97
        System.out.println("'中' > 'A'：" + ('中' > 'A')); // true，20013 > 65

        int number = 5;
        // Java 不支持 1 < number < 10，必须使用逻辑与连接两个布尔表达式。
        System.out.println("1 < number < 10 的 Java 写法："
                + (1 < number && number < 10)); // true
        // System.out.println(1 < number < 10); // 编译错误：boolean 不能继续与 int 比较
    }

    /**
     * 场景三：赋值与复合赋值。
     * 复合赋值包含隐式强制转换，既可能带来便利，也可能隐藏截断或溢出。
     */
    private static void assignmentOperatorScenario() {
        printTitle("3. 赋值运算符与复合赋值");

        int value = 10;
        value += 5;
        System.out.println("value += 5：" + value);  // 15
        value -= 3;
        System.out.println("value -= 3：" + value);  // 12
        value *= 2;
        System.out.println("value *= 2：" + value);  // 24
        value /= 4;
        System.out.println("value /= 4：" + value);  // 6，整数除法
        value %= 4;
        System.out.println("value %= 4：" + value);  // 2

        String text = "Hello";
        text += " World";
        System.out.println("字符串复合拼接：" + text); // Hello World

        byte small = 10;
        // 大致等价于 small = (byte) (small + 5)，所以可以直接编译。
        small += 5;
        System.out.println("byte 复合赋值：" + small); // 15
        // small = small + 5; // 编译错误：int 不能直接赋值给 byte

        int truncated = 1;
        truncated += 0.9D;
        // 隐式转换为 int，结果不是 1.9，也不是四舍五入后的 2。
        System.out.println("int 变量 += 0.9：" + truncated); // 1

        int overflowed = Integer.MAX_VALUE;
        overflowed += 1;
        // 复合赋值不会自动检查整数溢出。
        System.out.println("Integer.MAX_VALUE += 1：" + overflowed); // -2147483648
    }

    /**
     * 场景四：逻辑运算符。
     * && 和 || 具有短路特性，可用来保护后续可能失败的判断。
     */
    private static void logicalOperatorScenario() {
        printTitle("4. 逻辑运算符与短路求值");

        boolean a = true;
        boolean b = false;
        System.out.println("a && b = " + (a && b)); // false
        System.out.println("a || b = " + (a || b)); // true
        System.out.println("!a = " + (!a));         // false

        int x = 5;
        boolean andResult = (x > 10) && (++x > 0);
        // 左侧为 false，右侧 ++x 不会执行。
        System.out.println("&& 短路结果：" + andResult + "，x = " + x); // false，5

        int y = 5;
        boolean orResult = (y < 10) || (++y > 0);
        // 左侧为 true，右侧 ++y 不会执行。
        System.out.println("|| 短路结果：" + orResult + "，y = " + y); // true，5

        int z = 5;
        // & 也可连接 boolean，但两侧都会求值；普通条件判断通常优先使用 &&。
        boolean nonShortCircuitResult = (z > 10) & (++z > 0);
        System.out.println("& 非短路结果：" + nonShortCircuitResult + "，z = " + z); // false，6

        String nickname = null;
        // 只有 nickname 不为 null 时，才会调用 length()，因此不会触发空指针异常。
        boolean validNickname = nickname != null && nickname.length() >= 3;
        System.out.println("null 昵称是否通过长度校验：" + validNickname); // false

        // Java 的条件必须是 boolean，不能照搬其他语言使用 0、1 表示真假。
        // if (0) { }                    // 编译错误
        // System.out.println(0 && 5);    // 编译错误
        if (x == 5) {
            System.out.println("使用比较表达式得到合法 boolean 条件");
        }
    }

    /**
     * 场景五：位运算与移位运算。
     * 位运算直接操作整数的二进制位，常见于底层处理、协议和紧凑标志位。
     *
     * int 一共有 32 位。下面为了便于观察，正数只写低 4 位，省略的高位都是 0；
     * 二进制从右往左的位权依次是 1、2、4、8，所以 0101 = 4 + 1 = 5。
     */
    private static void bitwiseOperatorScenario() {
        printTitle("5. 位运算符与移位运算符");

        int five = 5;   // 低四位 0101：0×8 + 1×4 + 0×2 + 1×1 = 5
        int three = 3;  // 低四位 0011：0×8 + 0×4 + 1×2 + 1×1 = 3

        // &、|、^ 都把两个数的对应位上下对齐，再逐列计算：
        //       0101（5）
        //       0011（3）
        // &：两位都是 1 才得 1 → 0001（1），像“必须双方都同意”。
        // |：至少一位是 1 就得 1 → 0111（7），像“一方同意即可”。
        // ^：两位不同得 1，相同得 0 → 0110（6），像“找不同”。
        System.out.println("5 & 3 = " + (five & three));   // 1，0001
        System.out.println("5 | 3 = " + (five | three));   // 7，0111
        System.out.println("5 ^ 3 = " + (five ^ three));   // 6，0110

        // ~ 会把完整的 32 位逐位取反（0 变 1，1 变 0），不是只取反低四位。
        // 整数使用补码表示，满足 ~n = -n - 1，所以 ~5 = -6。
        System.out.println("~5 = " + (~five));             // -6

        // << 左移后右侧补 0：0101 << 1 = 1010（10）；未溢出时相当于乘 2。
        System.out.println("5 << 1 = " + (five << 1));     // 10
        // >> 右移后左侧补符号位：0101 >> 1 = 0010（2），最右侧的 1 被丢弃。
        System.out.println("5 >> 1 = " + (five >> 1));     // 2

        // 负数要看完整的 32 位补码，下面按每 8 位分组：
        // -5      = 11111111 11111111 11111111 11111011
        // -5 >> 1 = 11111111 11111111 11111111 11111101（左侧补 1，结果为 -3）
        System.out.println("-5 >> 1 = " + (-5 >> 1));      // -3，保留符号位
        // >>> 无符号右移始终从左侧补 0，不考虑原来的符号位：
        // -5 >>> 1 = 01111111 11111111 11111111 11111101（结果为 2147483645）
        System.out.println("-5 >>> 1 = " + (-5 >>> 1));    // 2147483645，高位补 0

        int shiftDistance = 32;
        // int 移位距离只使用二进制低 5 位。32 = 100000，低 5 位为 00000，
        // 因此 5 << 32 等价于 5 << 0，并不是移动 32 位后变成 0。
        System.out.println("5 << 32 = " + (five << shiftDistance)); // 5
        // long 移位距离只使用低 6 位；业务代码应主动控制范围，不依赖这种遮罩规则。
    }

    /**
     * 场景六：使用独立权限位保存多个布尔标志。
     * 实际业务若不需要紧凑编码，通常优先选择可读性更好的 Set 或 EnumSet。
     */
    private static void permissionScenario() {
        printTitle("6. 实际开发：权限位的组合、检查与移除");

        int permissions = PERMISSION_READ | PERMISSION_WRITE;
        System.out.println("初始权限码：" + permissions); // 3，读 + 写
        System.out.println("是否有读权限：" + hasPermission(permissions, PERMISSION_READ));
        System.out.println("是否有写权限：" + hasPermission(permissions, PERMISSION_WRITE));
        System.out.println("是否有删除权限：" + hasPermission(permissions, PERMISSION_DELETE));

        // 添加删除权限；按位或会把目标位设为 1，不影响其他位。
        permissions |= PERMISSION_DELETE;
        System.out.println("添加删除权限后的权限码：" + permissions); // 7

        // 移除写权限；~PERMISSION_WRITE 用于保留除写权限位之外的其他位。
        permissions &= ~PERMISSION_WRITE;
        System.out.println("移除写权限后的权限码：" + permissions); // 5，读 + 删除
        System.out.println("移除后是否仍有写权限：" + hasPermission(permissions, PERMISSION_WRITE));

        // 异或可以切换目标位：原本没有则添加，原本有则移除。
        permissions ^= PERMISSION_READ;
        System.out.println("切换读权限后的权限码：" + permissions); // 4，仅剩删除
    }

    private static boolean hasPermission(int permissions, int targetPermission) {
        return (permissions & targetPermission) == targetPermission;
    }

    /**
     * 场景七：三元运算符用于根据条件选择值。
     * 条件复杂或分支较多时，if-else 往往更易读。
     */
    private static void ternaryOperatorScenario() {
        printTitle("7. 三元运算符与可读性");

        int score = 85;
        String result = score >= 60 ? "及格" : "不及格";
        System.out.println("成绩结果：" + result); // 及格

        int left = 12;
        int right = 20;
        int maximum = left > right ? left : right;
        System.out.println("两个数中的较大值：" + maximum); // 20

        String nickname = null;
        String displayName = nickname != null ? nickname : "匿名用户";
        System.out.println("展示名称：" + displayName); // 匿名用户

        int age = 25;
        // 嵌套写法合法，但分支继续增加时会明显降低可读性。
        String category = age < 40 ? "青年" : (age < 60 ? "中年" : "老年");
        System.out.println("嵌套三元结果：" + category); // 青年

        // 实际开发中，多分支分类更推荐清晰的 if-else。
        String readableCategory;
        if (age < 40) {
            readableCategory = "青年";
        } else if (age < 60) {
            readableCategory = "中年";
        } else {
            readableCategory = "老年";
        }
        System.out.println("if-else 分类结果：" + readableCategory); // 青年
    }

    /**
     * 场景八：组合使用算术、比较、逻辑、复合赋值和三元运算符。
     * 金额以“分”为单位的 long 保存，避免本示例引入 double 的二进制精度问题。
     */
    private static void orderScenario() {
        printTitle("8. 实际开发：订单优惠与库存校验");

        long unitPriceInCents = 9_990L;
        int quantity = 3;
        long subtotalInCents = unitPriceInCents * quantity;

        boolean member = true;
        boolean hasFreeShippingCoupon = false;
        boolean freeShipping = subtotalInCents >= 20_000L || hasFreeShippingCoupon;
        long discountInCents = member && subtotalInCents >= 20_000L ? 2_000L : 0L;
        long shippingFeeInCents = freeShipping ? 0L : 800L;

        long payableInCents = subtotalInCents;
        payableInCents -= discountInCents;
        payableInCents += shippingFeeInCents;

        System.out.printf("商品小计：%.2f 元%n", subtotalInCents / 100.0D);
        System.out.printf("优惠金额：%.2f 元%n", discountInCents / 100.0D);
        System.out.printf("运费：%.2f 元%n", shippingFeeInCents / 100.0D);
        System.out.printf("应付金额：%.2f 元%n", payableInCents / 100.0D);

        int stock = 8;
        int requestedQuantity = 5;
        boolean canFulfill = requestedQuantity > 0 && requestedQuantity <= stock;
        int remainingStock = canFulfill ? stock - requestedQuantity : stock;
        String stockStatus = canFulfill ? "可以出库" : "库存不足或数量非法";

        System.out.println("库存状态：" + stockStatus);
        System.out.println("出库后的剩余库存：" + remainingStock);
    }

    private static void printTitle(String title) {
        System.out.println();
        System.out.println("========== " + title + " ==========");
    }
}
