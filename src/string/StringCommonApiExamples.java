package string;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * 实际开发中常用的 String API 示例，兼容 JDK 8。
 *
 * 本类重点演示：
 * 1. 用户输入清洗与空值判断；
 * 2. 字符串内容比较；
 * 3. 查找、判断与截取；
 * 4. 字面量替换与正则替换；
 * 5. 字符串拆分与合并；
 * 6. String 与数字之间的转换；
 * 7. 循环拼接与 StringBuilder；
 * 8. 指定 UTF-8 字符编码。
 *
 * 直接在 IDE 中运行 main 方法，即可查看每个示例的结果。
 */
public class StringCommonApiExamples {

    public static void main(String[] args) {
        normalizeUserInput();
        compareStrings();
        searchAndExtract();
        replaceText();
        splitAndJoin();
        convertBetweenStringAndNumber();
        buildStringInLoop();
        useUtf8Encoding();
    }

    /**
     * 场景一：处理表单、请求参数等外部输入。
     *
     * 常用 API：trim()、isEmpty()、length()。
     * 注意：调用 trim()、isEmpty() 等实例方法之前，必须先判断 null。
     */
    private static void normalizeUserInput() {
        printTitle("1. 输入清洗与空值判断");

        String rawName = "  张三  ";
        if (isBlank(rawName)) {
            System.out.println("姓名不能为空");
        } else {
            // 去除首尾空格后再保存或查询，避免把“  张三  ”和“张三”当成两个值。
            String name = rawName.trim();
            System.out.println("清洗后的姓名：" + name);
            System.out.println("清洗后的长度：" + name.length());
        }

        // null、空字符串、只包含空格的字符串，需要分别理解、统一处理。
        System.out.println("null 是否为空：" + isBlank(null));
        System.out.println("空串是否为空：" + isBlank(""));
        System.out.println("空白串是否为空：" + isBlank("   "));

        // trimToEmpty() 可以把可空参数统一转成字符串，简化后续处理。
        String safeName = trimToEmpty(null);
        System.out.println("null 转换后的长度：" + safeName.length());
    }

    /**
     * 场景二：比较订单状态、请求方法、配置值等内容。
     *
     * 常用 API：equals()、equalsIgnoreCase()、compareTo()。
     */
    private static void compareStrings() {
        printTitle("2. 内容比较");

        String orderStatus = "SUCCESS";
        String requestMethod = "get";
        String unknownStatus = null;

        // 把确定的常量写在前面，即使变量为 null，也不会抛出 NullPointerException。
        System.out.println("订单是否成功：" + "SUCCESS".equals(orderStatus));
        System.out.println("未知状态是否成功：" + "SUCCESS".equals(unknownStatus));

        // 只关心内容、不关心大小写时，可以使用 equalsIgnoreCase()。
        System.out.println("是否为 GET 请求：" + "GET".equalsIgnoreCase(requestMethod));

        // compareTo() 常用于排序：结果小于 0，表示当前字符串按字典序排在前面。
        System.out.println("A 是否排在 B 前面：" + ("A".compareTo("B") < 0));

        // 内容比较不要使用 ==；== 判断的是两个引用是否指向同一个对象。
        String first = new String("Java");
        String second = new String("Java");
        System.out.println("两个对象是否相同：" + (first == second));
        System.out.println("两个字符串内容是否相同：" + first.equals(second));
    }

    /**
     * 场景三：解析缓存键、检查文件名、判断文本中是否包含指定内容。
     *
     * 常用 API：startsWith()、endsWith()、contains()、indexOf()、
     * lastIndexOf()、substring()、toLowerCase()。
     */
    private static void searchAndExtract() {
        printTitle("3. 查找、判断与截取");

        String cacheKey = "user:info:U1001";

        System.out.println("是否为用户缓存：" + cacheKey.startsWith("user:"));
        System.out.println("是否包含信息节点：" + cacheKey.contains(":info:"));
        System.out.println("info 的起始位置：" + cacheKey.indexOf("info"));
        System.out.println("不存在内容的位置：" + cacheKey.indexOf("missing")); // -1

        // lastIndexOf(':') 找到最后一个冒号，substring(index + 1) 取冒号后面的用户 ID。
        int separatorIndex = cacheKey.lastIndexOf(':');
        String userId = "";
        if (separatorIndex >= 0 && separatorIndex < cacheKey.length() - 1) {
            // substring(beginIndex) 从 beginIndex 开始，一直取到字符串末尾。
            userId = cacheKey.substring(separatorIndex + 1);
        }
        System.out.println("从缓存键解析出的用户 ID：" + userId);

        String fileName = "Avatar.JPG";
        // 文件名后缀先统一大小写再比较。
        // Locale.ROOT 用于与语言无关的标准化处理，避免默认语言环境影响结果。
        String lowerFileName = fileName.toLowerCase(Locale.ROOT);
        System.out.println("是否为 JPG 文件：" + lowerFileName.endsWith(".jpg"));

        // substring(beginIndex, endIndex) 是左闭右开区间：包含 beginIndex，不包含 endIndex。
        String orderNumber = "ORD20261205001";
        String orderPrefix = orderNumber.substring(0, 3);
        System.out.println("订单号前缀：" + orderPrefix);
    }

    /**
     * 场景四：清理手机号空格、统一连续空白、渲染简单消息模板。
     *
     * 常用 API：replace()、replaceAll()。
     * 核心区别：replace() 使用字面量；replaceAll() 使用正则表达式。
     */
    private static void replaceText() {
        printTitle("4. 字符串替换");

        String mobileWithSpaces = "138 0013 8000";
        // replace() 会替换所有匹配的字面量，不会把参数当作正则表达式。
        String mobile = mobileWithSpaces.replace(" ", "");
        System.out.println("去除普通空格后的手机号：" + mobile);

        String messyText = "  Java   Basic\n String\tAPI  ";
        // \s 表示正则中的空白字符；Java 字符串中的反斜杠需要写成 \\。
        // + 表示连续空白至少出现一次，最终统一替换成一个普通空格。
        String normalizedText = messyText.trim().replaceAll("\\s+", " ");
        System.out.println("统一空白字符后：" + normalizedText);

        String template = "你好，{name}";
        String message = template.replace("{name}", "张三");
        System.out.println("简单模板渲染：" + message);
    }

    /**
     * 场景五：处理英文逗号分隔的标签。
     *
     * 常用 API：split()、String.join()。
     */
    private static void splitAndJoin() {
        printTitle("5. 拆分与合并");

        String tagText = "Java, Redis, , MySQL,";

        // split() 的第一个参数是正则表达式，这里英文逗号不需要转义。
        // limit = -1 表示保留末尾空串；不传该参数时，末尾空串默认会被丢弃。
        String[] rawTags = tagText.split(",", -1);
        List<String> tags = new ArrayList<>();

        for (String rawTag : rawTags) {
            String tag = rawTag.trim();
            // 外部数据可能包含空元素，清洗后应跳过，避免生成多余分隔符。
            if (!tag.isEmpty()) {
                tags.add(tag);
            }
        }

        System.out.println("拆分后的原始元素数：" + rawTags.length);
        System.out.println("清洗后的标签：" + tags);

        // String.join() 自动在元素之间添加分隔符，不会在首尾多加分隔符。
        String joinedTags = String.join("、", tags);
        System.out.println("合并后的标签：" + joinedTags);
    }

    /**
     * 场景六：处理请求中的数字文本，以及把数字转成展示文本。
     *
     * 常用 API：Integer.parseInt()、String.valueOf()、Objects.toString()。
     */
    private static void convertBetweenStringAndNumber() {
        printTitle("6. String 与数字转换");

        String ageInput = "20";
        try {
            // 外部输入不是合法整数时，Integer.parseInt() 会抛出 NumberFormatException。
            int age = Integer.parseInt(ageInput);
            System.out.println("解析后的年龄：" + age);

            // String.valueOf() 可以把基本类型转换为字符串。
            String ageText = String.valueOf(age);
            System.out.println("转换后的年龄文本：" + ageText);
        } catch (NumberFormatException e) {
            // 真实项目中可以返回参数校验提示，但不要静默忽略非法输入。
            System.out.println("年龄格式不正确：" + ageInput);
        }

        Object nickname = null;
        // String.valueOf(Object) 遇到 null 会返回文本 "null"，不一定是业务想要的结果。
        System.out.println("valueOf(null)：" + String.valueOf(nickname));

        // Objects.toString() 可以指定 null 的默认返回值，这里使用空字符串。
        String safeNickname = Objects.toString(nickname, "");
        System.out.println("空昵称的安全展示：[" + safeNickname + "]");
    }

    /**
     * 场景七：在循环中逐步生成权限文本。
     *
     * 常用 API：StringBuilder.append()、length()、toString()、String.join()。
     */
    private static void buildStringInLoop() {
        printTitle("7. 循环拼接");

        String[] permissions = {"READ", "WRITE", "DELETE"};
        StringBuilder builder = new StringBuilder();

        for (String permission : permissions) {
            // 已有内容时先追加分隔符，可以避免末尾多一个逗号。
            if (builder.length() > 0) {
                builder.append(',');
            }
            builder.append(permission);
        }

        // StringBuilder 本身不是最终业务文本，需要调用 toString() 获取 String。
        String permissionText = builder.toString();
        System.out.println("StringBuilder 拼接：" + permissionText);

        // 如果只是使用固定分隔符合并数组，String.join() 更简洁。
        System.out.println("String.join 合并：" + String.join(",", permissions));
    }

    /**
     * 场景八：字符串与字节数组相互转换。
     *
     * 常用 API：getBytes(Charset)、new String(byte[], Charset)。
     * 网络传输、文件读写等场景应明确字符编码，不要依赖操作系统默认编码。
     */
    private static void useUtf8Encoding() {
        printTitle("8. UTF-8 编码与解码");

        String text = "你好，Java";
        byte[] utf8Bytes = text.getBytes(StandardCharsets.UTF_8);
        String decodedText = new String(utf8Bytes, StandardCharsets.UTF_8);

        System.out.println("原始文本：" + text);
        System.out.println("UTF-16 char 数量：" + text.length());
        // 字节数与字符数不是同一个概念，中文使用 UTF-8 编码后通常占多个字节。
        System.out.println("UTF-8 字节数量：" + utf8Bytes.length);
        System.out.println("解码后内容是否一致：" + text.equals(decodedText));
    }

    /**
     * JDK 8 没有 String.isBlank()，这里实现一个 null 安全的简单版本。
     * trim() 不能识别所有 Unicode 空白字符；JDK 11+ 可优先考虑 String.isBlank()。
     */
    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * null 转为空字符串，非 null 去除首尾 <= U+0020 的字符。
     */
    private static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private static void printTitle(String title) {
        System.out.println();
        System.out.println("========== " + title + " ==========");
    }
}
