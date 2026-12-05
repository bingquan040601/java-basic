package typecheck;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * instanceof 与类型检查的实际开发示例，兼容 JDK 8。
 *
 * 本类重点演示：
 * 1. 运行时类型、继承关系、数组和 null 的检查规则；
 * 2. 读取 Map<String, Object> 配置时的安全类型转换；
 * 3. JSON 等外部数据反序列化后，对 List 及元素进行逐项校验；
 * 4. 类型在运行时才能确定时，使用 Class.isInstance() 和 Class.cast()；
 * 5. instanceof、getClass()、isAssignableFrom() 的区别。
 *
 * 直接在 IDE 中运行 main 方法，即可查看每个场景的输出。
 */
public class InstanceofPracticalExamples {

    private static final long DEFAULT_TIMEOUT_MILLIS = 3000L;

    public static void main(String[] args) {
        basicTypeCheckScenario();
        configTypeConversionScenario();
        externalListValidationScenario();
        dynamicTypeCheckScenario();
        compareTypeCheckTools();
    }

    /**
     * 场景一：理解 instanceof 的基本规则。
     *
     * instanceof 检查的是引用实际指向的对象，而不是引用变量的声明类型。
     * 子类对象可以看作父类类型，实现类对象可以看作其实现的接口类型。
     */
    private static void basicTypeCheckScenario() {
        printTitle("1. 基础规则：运行时类型、继承、数组和 null");

        // value 的编译时类型是 Object，运行时对象的实际类型是 String。
        Object value = "Hello";
        System.out.println("value 是否为 String：" + (value instanceof String));
        System.out.println("value 是否为 Object：" + (value instanceof Object));
        System.out.println("value 是否为 StringBuilder：" + (value instanceof StringBuilder));

        // Integer 是 Number 的子类，因此两个检查结果都是 true。
        Number number = Integer.valueOf(10);
        System.out.println("number 是否为 Integer：" + (number instanceof Integer));
        System.out.println("number 是否为 Number：" + (number instanceof Number));

        // 数组本身也是引用类型，可以使用 instanceof；数组元素是 int 并不影响这一点。
        int[] numbers = new int[3];
        System.out.println("numbers 是否为 int[]：" + (numbers instanceof int[]));
        System.out.println("numbers 是否为 Object：" + (numbers instanceof Object));

        // null 对任何引用类型的 instanceof 检查结果都是 false，不会抛出 NullPointerException。
        String nullValue = null;
        System.out.println("nullValue 是否为 String：" + (nullValue instanceof String));
        System.out.println("null 是否为 Object：" + (null instanceof Object));
    }

    /**
     * 场景二：读取类型为 Map<String, Object> 的外部配置。
     *
     * 配置文件、旧框架或通用 SDK 可能把数字解析成 Integer、Long 或 String。
     * 如果直接强制转换为 Integer，实际值为 Long 时就会抛出 ClassCastException。
     */
    private static void configTypeConversionScenario() {
        printTitle("2. 实际开发：安全读取外部配置");

        Map<String, Object> config = new LinkedHashMap<>();

        // 未配置时使用默认值。
        System.out.println("未配置超时时间：" + readTimeoutMillis(config) + " ms");

        // Number 可以兼容 Integer、Long 等数值类型，不必为每种包装类重复写分支。
        config.put("timeoutMillis", Integer.valueOf(5000));
        System.out.println("Integer 配置：" + readTimeoutMillis(config) + " ms");

        config.put("timeoutMillis", Long.valueOf(8000L));
        System.out.println("Long 配置：" + readTimeoutMillis(config) + " ms");

        // 外部配置经常以字符串形式保存数字，可以先检查 String，再执行解析。
        config.put("timeoutMillis", " 12000 ");
        System.out.println("String 配置：" + readTimeoutMillis(config) + " ms");

        // 示例：小数、非数字文本、超出 long 范围的值都会被拒绝，而不是静默截断。
        config.put("timeoutMillis", Double.valueOf(1000.5D));
        try {
            readTimeoutMillis(config);
        } catch (IllegalArgumentException e) {
            System.out.println("非法配置已拦截：" + e.getMessage());
        }
    }

    /**
     * 从通用配置对象中读取超时时间。
     *
     * 允许的类型：整数数值、整数字符串；null 表示未配置。
     * 校验顺序：类型检查 -> 数值转换 -> 业务范围检查。
     */
    private static long readTimeoutMillis(Map<String, Object> config) {
        Object rawValue = config.get("timeoutMillis");
        if (rawValue == null) {
            return DEFAULT_TIMEOUT_MILLIS;
        }

        final long timeoutMillis;
        if (rawValue instanceof Number || rawValue instanceof String) {
            // 进入此分支后，rawValue 只可能是 Number 或 String。
            // String 先清理首尾空白；Number 使用其标准文本形式进行精确转换。
            String numberText = rawValue instanceof String
                    ? ((String) rawValue).trim()
                    : rawValue.toString();

            if (numberText.isEmpty()) {
                throw new IllegalArgumentException("timeoutMillis 不能是空白字符串");
            }

            try {
                // longValueExact() 会拒绝小数和超出 long 范围的值，避免直接截断造成配置失真。
                timeoutMillis = new BigDecimal(numberText).longValueExact();
            } catch (NumberFormatException | ArithmeticException e) {
                throw new IllegalArgumentException(
                        "timeoutMillis 必须是 long 范围内的整数，实际值：" + rawValue, e);
            }
        } else {
            // 不支持的类型应快速失败，并给出实际类型，便于定位配置问题。
            throw new IllegalArgumentException(
                    "timeoutMillis 只支持整数或整数字符串，实际类型：" + getTypeName(rawValue));
        }

        // 类型正确不代表业务值合法，还需要单独校验取值范围。
        if (timeoutMillis <= 0L) {
            throw new IllegalArgumentException("timeoutMillis 必须大于 0，实际值：" + timeoutMillis);
        }
        return timeoutMillis;
    }

    /**
     * 场景三：校验来自 JSON、RPC 或通用反序列化框架的集合数据。
     *
     * 由于类型擦除，运行时可以判断对象是不是 List<?>，
     * 但不能用 instanceof List<String> 证明所有元素都是 String。
     */
    private static void externalListValidationScenario() {
        printTitle("3. 实际开发：校验泛型集合及元素");

        Object validData = Arrays.asList(" Java ", "Redis", "MySQL");
        List<String> tags = parseStringList(validData, "tags");
        System.out.println("清洗后的标签：" + tags);

        Object invalidData = Arrays.asList("Java", Integer.valueOf(8));
        try {
            parseStringList(invalidData, "tags");
        } catch (IllegalArgumentException e) {
            System.out.println("非法元素已拦截：" + e.getMessage());
        }
    }

    /**
     * 把外部 Object 数据转换为 List<String>。
     *
     * 不能只做一次 List<?> 检查就进行不安全的强制转换；
     * 必须逐项检查元素，否则后续读取元素时仍可能出现 ClassCastException。
     */
    private static List<String> parseStringList(Object value, String fieldName) {
        if (!(value instanceof List<?>)) {
            throw new IllegalArgumentException(
                    fieldName + " 必须是数组，实际类型：" + getTypeName(value));
        }

        List<?> source = (List<?>) value;
        List<String> result = new ArrayList<>(source.size());

        for (int i = 0; i < source.size(); i++) {
            Object item = source.get(i);

            // null 的 instanceof 结果为 false，因此 null 元素也会在这里被统一拦截。
            if (!(item instanceof String)) {
                throw new IllegalArgumentException(
                        fieldName + "[" + i + "] 必须是字符串，实际类型：" + getTypeName(item));
            }

            String text = ((String) item).trim();
            if (text.isEmpty()) {
                throw new IllegalArgumentException(fieldName + "[" + i + "] 不能是空白字符串");
            }
            result.add(text);
        }
        return result;
    }

    /**
     * 场景四：插件、规则引擎等场景中，目标类型由运行时传入的 Class 对象决定。
     *
     * 此时无法写出固定的 value instanceof String，应使用 Class.isInstance()。
     */
    private static void dynamicTypeCheckScenario() {
        printTitle("4. 实际开发：运行时动态类型检查");

        Object message = "dynamic type";
        String text = requireType(message, String.class, "message");
        System.out.println("动态检查并转换后的文本：" + text);

        try {
            requireType(Integer.valueOf(100), String.class, "message");
        } catch (IllegalArgumentException e) {
            System.out.println("动态类型错误已拦截：" + e.getMessage());
        }
    }

    /**
     * 检查 value 是否可以转换为 expectedType，并返回带泛型的结果。
     *
     * Class.isInstance() 是 instanceof 的动态版本：接受子类，null 返回 false。
     * Class.cast() 不会跳过类型检查；这里是在 isInstance() 通过后进行安全转换。
     */
    private static <T> T requireType(Object value, Class<T> expectedType, String fieldName) {
        if (!expectedType.isInstance(value)) {
            throw new IllegalArgumentException(
                    fieldName + " 类型错误，期望：" + expectedType.getName()
                            + "，实际：" + getTypeName(value));
        }
        return expectedType.cast(value);
    }

    /**
     * 场景五：根据“是否接受子类”和“类型是否动态确定”选择检查方式。
     */
    private static void compareTypeCheckTools() {
        printTitle("5. 类型检查工具对比");

        Number number = Long.valueOf(10L);

        // instanceof：接受当前类型及其子类，适合判断能否安全地当作某类型使用。
        System.out.println("number instanceof Number：" + (number instanceof Number));

        // getClass()：精确比较运行时 Class，不接受子类；调用前要自行处理 null。
        System.out.println("number 的运行时类型恰好是 Number："
                + (number.getClass() == Number.class));
        System.out.println("number 的运行时类型恰好是 Long："
                + (number.getClass() == Long.class));

        // Class.isInstance()：检查对象，语义与 instanceof 类似，但目标类型可以动态传入。
        System.out.println("Number.class.isInstance(number)："
                + Number.class.isInstance(number));

        // isAssignableFrom()：检查两个类型之间的赋值兼容关系，不是检查某个对象。
        // 可理解为：Number variable = Long 对象，这种赋值是否成立。
        System.out.println("Long 是否可赋值给 Number："
                + Number.class.isAssignableFrom(Long.class));
        System.out.println("Number 是否可赋值给 Long："
                + Long.class.isAssignableFrom(Number.class));
    }

    /**
     * 统一生成类型名称，避免在错误信息处理中对 null 调用 getClass()。
     */
    private static String getTypeName(Object value) {
        return value == null ? "null" : value.getClass().getName();
    }

    private static void printTitle(String title) {
        System.out.println();
        System.out.println("========== " + title + " ==========");
    }

    /*
     * JDK 16+ 可以使用 instanceof 模式匹配，把“检查 + 转换 + 变量声明”合成一步。
     * 当前命令行环境是 JDK 8，因此以下代码仅作对照，不参与编译：
     *
     * private static int getStringLength(Object value) {
     *     if (value instanceof String text) {
     *         return text.length();
     *     }
     *     return 0;
     * }
     */
}
