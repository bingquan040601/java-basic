# Java String 学习总结（STAR 版）

> 适用版本：以项目当前的 JDK 8 为基线，单独标注高版本特性。  
> 配套代码：[StringFormattingScenarios.java](../src/string/StringFormattingScenarios.java)

## S — Situation：学习背景与问题情境

字符串是 Java 业务开发中使用频率最高的数据类型之一。用户信息、订单编号、缓存键、日志、SQL、JSON 和接口提示语，都离不开字符串处理。

实际开发中通常会遇到四类问题：

1. **结果不正确**：使用 `==` 比较内容，或混淆 `null`、空字符串和空白字符串。
2. **代码难维护**：长文本依赖大量 `+`、`\n` 和转义字符，格式与数据耦合在一起。
3. **性能不合理**：在循环中反复拼接字符串，产生不必要的临时对象。
4. **工具选择不清**：`String.format()`、`printf()`、`MessageFormat` 和 `StringBuilder` 都能处理字符串，但适用场景不同。

项目中的示例类通过五个场景展示了字符串格式化的常见选择：

- 使用 `+` 生成简单用户信息。
- 使用 `String.format()` 得到格式化后的字符串。
- 使用 `System.out.printf()` 直接输出控制台报表。
- 使用 `MessageFormat` 处理国际化消息模板。
- 在 JDK 8 中拼接多行 JSON，并了解 JDK 15+ 的文本块写法。

## T — Task：学习目标与要解决的问题

完成本主题后，应能够：

- 解释 `String` 的不可变性，以及它带来的价值和注意事项。
- 正确使用 `equals()`、`equalsIgnoreCase()` 和 `compareTo()` 比较字符串。
- 根据业务需要选择常用 API，并处理 `null`、空串和空白字符。
- 在简单拼接、循环拼接、格式化输出和国际化场景中选择合适工具。
- 区分“返回格式化字符串”和“直接格式化输出”。
- 说明 JDK 8 与 JDK 11、JDK 15+ 部分字符串能力的差异。
- 用简洁的 STAR 表达，在面试中讲清一次字符串相关实践。

## A — Action：学习过程、核心知识与代码实践

### 前端转 Java 注意：String API 与比较方式

| 易混点 | Java 写法与规则 | JS 使用习惯不能直接照搬的地方 |
| --- | --- | --- |
| 字符串本质 | `String` 是不可变引用类型对象 | JS 字符串是原始值；两者内容都不可变，但类型模型不同 |
| 内容比较 | 使用 `equals()`；可空时用 `Objects.equals()` | 不要拿 Java `==` 代替 JS 字符串的 `===` |
| 获取长度 | `text.length()`，这是方法调用 | JS 使用 `text.length` 属性，Java 漏写括号会编译失败 |
| 获取单个字符 | `text.charAt(0)` 返回 `char`，可写成 `'A'` | JS `charAt()` 返回字符串；Java 的 `char` 不是 String |
| 截取字符串 | `substring()` 对负数、越界、起止顺序错误会抛异常 | 不要依赖 JS `substring()` 对参数进行截断或交换的宽松处理 |
| 分隔字符串 | `split()` 接收正则表达式 | 按字面点号分隔要写 `split("\\.")`，不能只写 `split(".")` |
| 空值 | 字符串引用可以是 `null`，调用其方法前要考虑空指针 | Java 没有 JS 的 `undefined`，也不能用真假值替代显式 null 判断 |

```java
String text = "Java";
System.out.println(text.length());       // 4：方法调用
System.out.println(text.charAt(0));      // J：返回值类型是 char
System.out.println("a.b".split("\\.").length); // 2：点号已按正则转义

String other = "Java";
System.out.println(text.equals(other));  // true：推荐的内容比较
```

**一个可以复用的相似点：**Java String 和 JS 字符串都使用 UTF-16 代码单元计算常见的长度索引，因此某些补充平面字符（例如不少 emoji）在 `length()`/`length` 中都可能计为 2。不要把一个 `char` 简单理解成用户看到的一个完整字素。

### 1. 先理解本质：String 是不可变对象

`String` 表示字符串，底层存储字符序列。对象创建后，其内容不能被修改。

```java
String text = "hello";
text.toUpperCase();
System.out.println(text); // hello，原对象没有改变

String upper = text.toUpperCase();
System.out.println(upper); // HELLO，方法返回了新字符串
```

看似修改字符串的操作，实际上是创建并返回新对象：

```java
String a = "Java";
String b = a.concat(" Basic");

System.out.println(a); // Java
System.out.println(b); // Java Basic
```

**不可变性的价值：**

- 同一个字符串对象可以安全共享。
- 作为 `HashMap`、`HashSet` 等集合的键时，内容不会因外部修改而变化。
- 适合表示类名、文件路径、配置项等稳定值。
- 不需要为了保护内容而频繁 defensive copy（防御性复制）。

**需要记住：**不可变不等于引用不能重新赋值。`text = "world";` 改变的是引用指向，而不是原字符串内容。

### 2. 正确比较：内容比较优先使用 equals()

```java
String a = new String("java");
String b = new String("java");

System.out.println(a == b);        // false：比较是否为同一个对象
System.out.println(a.equals(b));   // true：比较字符内容是否相同
```

推荐的空值安全写法：

```java
String input = null;

System.out.println("admin".equals(input)); // false，不抛 NullPointerException
// input.equals("admin");                 // 可能抛出 NullPointerException
```

| 比较方式 | 作用 | 典型场景 |
| --- | --- | --- |
| `==` | 比较引用是否指向同一对象 | 判断对象身份，通常不用于判断文本是否相同 |
| `equals()` | 比较内容，区分大小写 | 用户名、状态值、编码等精确比较 |
| `equalsIgnoreCase()` | 比较内容，忽略大小写 | 简单的 ASCII 标识比较 |
| `compareTo()` | 按字典序比较并返回整数 | 排序 |

**不要依赖 `==` 判断字符串内容。**字符串字面量池可能让某些示例恰好输出 `true`，但这不是通用的内容比较方式。

### 3. 掌握常用 API，并处理边界情况

> 完整可运行示例：[StringCommonApiExamples.java](../src/string/StringCommonApiExamples.java)：包含输入清洗、内容比较、查找截取、替换、拆分合并、数字转换、循环拼接和 UTF-8 编码，代码基于 JDK 8 并配有中文注释。

```java
String text = "  Java Basic  ";

text.length();                 // 返回 char 的数量，包含空格
text.trim();                   // 去除两端 <= U+0020 的字符
text.charAt(0);                // 获取指定索引的 char，注意越界
text.substring(2, 6);          // [beginIndex, endIndex)，左闭右开
text.contains("Java");          // 是否包含指定字符序列
text.startsWith("  Ja");      // 是否以指定前缀开头
text.endsWith("ic  ");         // 是否以指定后缀结尾
text.indexOf("Basic");         // 找不到时返回 -1
text.replace("Java", "Core");  // 替换全部字面量匹配项
text.split("\\s+");           // 按正则拆分
String.join("-", "A", "B");   // 拼接为 A-B
```

#### null、空串、空白串不是一回事

```java
String a = null;  // 没有指向任何 String 对象
String b = "";    // 空字符串，length() == 0
String c = "   "; // 空白字符串，length() > 0
```

JDK 8 可以这样判断空白串：

```java
public static boolean isBlank(String value) {
    return value == null || value.trim().isEmpty();
}
```

JDK 11+ 可使用 `value != null && !value.isBlank()`；`strip()` 也比 `trim()` 支持更完整的 Unicode 空白处理。

#### 注意 Unicode 与索引

`length()`、`charAt()` 返回的是 UTF-16 `char` 层面的长度和字符。对于部分 emoji 等补充字符，一个用户看到的字符可能由两个 `char` 组成：

```java
String value = "A😀B";
System.out.println(value.length());                    // 4
System.out.println(value.codePointCount(0, value.length())); // 3
```

处理复杂 Unicode 文本时，不要简单地把 `length()` 理解为“用户看到的字符数”。

### 4. 按场景选择拼接和格式化工具

#### 场景一：少量变量的简单拼接，使用 `+`

```java
String name = "张三";
int age = 20;
String message = "姓名：" + name + "，年龄：" + age;

String cacheKey = "user:info:" + "U1001";
```

对应代码：[StringFormattingScenarios.java:38-50](../src/string/StringFormattingScenarios.java#L38-L50)

**选择理由：**表达式短、可读性高，不需要为了少量拼接引入复杂模板。

#### 场景二：需要得到格式化字符串，使用 String.format()

```java
String message = String.format(
        "订单号：%s，数量：%d，应付金额：%.2f 元",
        "ORD20261123001", 3, 1299.5
);

String userNumber = String.format("USER-%06d", 25);
// USER-000025
```

对应代码：[StringFormattingScenarios.java:55-71](../src/string/StringFormattingScenarios.java#L55-L71)

常用占位符：

| 占位符 | 含义 | 示例 |
| --- | --- | --- |
| `%s` | 字符串 | `%s` |
| `%d` | 十进制整数 | `%06d`：至少 6 位，不足补 0 |
| `%f` | 浮点数 | `%.2f`：保留两位小数 |
| `%n` | 平台换行符 | 比直接写 `\n` 更适合控制台格式化 |
| `%%` | 字面量百分号 | `%%` 输出 `%` |

涉及金额、日期或跨地区运行时，应明确 `Locale`，避免默认地区导致小数点、分组符等结果变化。生产金额计算优先使用 `BigDecimal`，不要依赖 `double` 保证精确金额。

#### 场景三：直接输出到控制台，使用 System.out.printf()

```java
System.out.printf("用户：%s，积分：%d，余额：%.2f 元%n", "李四", 860, 256.8);

System.out.printf("%-12s %8s %12s%n", "商品", "数量", "金额");
System.out.printf("%-12s %8d %12.2f%n", "键盘", 2, 398.00);
```

对应代码：[StringFormattingScenarios.java:76-91](../src/string/StringFormattingScenarios.java#L76-L91)

**核心区别：**

- `String.format()`：**返回**格式化后的字符串，可继续存储、传输或记录。
- `System.out.printf()`：直接**输出**到标准输出，不需要先保存结果。

#### 场景四：国际化消息模板，使用 MessageFormat

```java
String chinese = "你好，{0}，你有 {1} 条未读消息";
String english = "Hello, {0}, you have {1} unread messages";

System.out.println(MessageFormat.format(chinese, "张三", 5));
System.out.println(MessageFormat.format(english, "Tom", 5));
```

带日期和数字格式的模板：

```java
String template = "用户 {0} 于 {1,date,yyyy-MM-dd} 购买了 {2} 件商品，"
        + "应付金额：{3,number,#,##0.00} 元";
```

对应代码：[StringFormattingScenarios.java:96-116](../src/string/StringFormattingScenarios.java#L96-L116)

**选择理由：**`{0}`、`{1}` 按参数位置占位，适合调整不同语言的语序。生产项目通常把模板放入资源包，而不是把多语言文本硬编码在 Java 类中。

#### 场景五：多行模板，根据 JDK 版本选择写法

JDK 8 使用普通字符串拼接和转义：

```java
String json = String.format(
        "{\n"
                + "  \"name\": \"%s\",\n"
                + "  \"age\": %d,\n"
                + "  \"balance\": %.2f\n"
                + "}",
        "张三", 20, 256.8
);
```

JDK 15+ 可使用文本块和 `formatted()`：

```java
String json = """
        {
          "name": "%s",
          "age": %d,
          "balance": %.2f
        }
        """.formatted(name, age, balance);
```

对应代码：[StringFormattingScenarios.java:123-154](../src/string/StringFormattingScenarios.java#L123-L154)

**注意：**手工拼 JSON 只适合演示。真实业务应使用 Jackson、Gson 等 JSON 库，正确完成特殊字符转义和类型转换；也不要通过字符串拼接 SQL 参数，应使用预编译参数。

### 5. 循环或高频拼接，优先考虑 StringBuilder

```java
String[] names = {"张三", "李四", "王五"};

StringBuilder builder = new StringBuilder();
for (String name : names) {
    if (builder.length() > 0) {
        builder.append('、');
    }
    builder.append(name);
}
String result = builder.toString(); // 张三、李四、王五
```

本例也可以直接写成：

```java
String result = String.join("、", names);
```

选型原则：

| 工具或写法 | 推荐场景 | 注意事项 |
| --- | --- | --- |
| `+` | 少量、一次性、简单拼接 | 不建议在大型循环中反复构造长字符串 |
| `StringBuilder` | 单线程中的循环或复杂拼接 | 默认非线程安全，通常作为局部变量使用 |
| `StringBuffer` | 需要同步方法的历史兼容场景 | 有同步开销，新业务通常不优先选择 |
| `String.join()` | 使用固定分隔符连接多个值 | 语义清晰，避免手动处理首尾分隔符 |
| `String.format()` | 需要格式模板并返回字符串 | 关注参数类型、顺序和 `Locale` |
| `MessageFormat` | 国际化、按位置组织消息 | 关注模板转义及日期、数字格式 |

### 6. 用最小测试验证关键结论

```java
public static void main(String[] args) {
    String original = "java";
    String upper = original.toUpperCase();

    System.out.println(original);              // java
    System.out.println(upper);                 // JAVA
    System.out.println("JAVA".equals(upper)); // true

    String nullValue = null;
    System.out.println(nullValue == null || nullValue.trim().isEmpty()); // true

    String joined = String.join("-", "A", "B", "C");
    System.out.println(joined);                // A-B-C
}
```

验证重点不是背方法名，而是确认：

1. 原字符串是否被修改。
2. 比较的是内容还是对象身份。
3. 空值判断是否先于实例方法调用。
4. 返回值是否符合预期。

## R — Result：学习成果与最终结论

### 1. 形成一套可复用的决策顺序

面对字符串需求时，按下面顺序判断：

1. **是否只是少量简单拼接？** 使用 `+`。
2. **是否在循环中逐步构建字符串？** 使用 `StringBuilder`；固定分隔符可考虑 `String.join()`。
3. **是否需要返回带格式的字符串？** 使用 `String.format()`。
4. **是否只是直接输出到控制台？** 使用 `System.out.printf()`。
5. **是否需要按语言调整模板语序？** 使用 `MessageFormat` 和资源包。
6. **是否是多行文本？** JDK 15+ 使用文本块；JDK 8 使用普通字符串或模板方案。
7. **是否是 JSON、SQL 等结构化内容？** 优先使用对应专用库或参数化 API，不靠手工拼接保证正确性。

### 2. 掌握必须记住的五句话

1. `String` 不可变，所谓“修改”通常是在创建新字符串。
2. 比较内容用 `equals()`，不要用 `==` 代替。
3. 调用实例方法前先考虑 `null`，区分 `null`、`""` 和空白串。
4. 简单拼接重可读性，循环拼接重对象创建成本，格式化重模板与地区设置。
5. `String.format()` 返回结果，`printf()` 直接输出；文本块和 `formatted()` 需要 JDK 15+。

### 3. 面试中的 STAR 表达示例

> **情境：**在整理 Java 字符串示例时，我发现拼接、格式化输出和国际化消息虽然都能生成文本，但如果混用，会降低代码可读性，也容易在循环拼接中增加对象创建成本。  
> **任务：**我的目标是基于 JDK 8 建立一套清晰的字符串处理选型规则，同时兼容后续 JDK 版本。  
> **行动：**我先验证了 `String` 的不可变性和 `equals()` 内容比较，再把示例拆分为简单拼接、格式化字符串、控制台报表、国际化消息和多行 JSON 五类场景，分别选择 `+`、`String.format()`、`printf()`、`MessageFormat` 和普通多行字符串，并补充了 `StringBuilder`、空值安全及 Unicode 边界说明。  
> **结果：**最终形成了一套可复用的判断流程和配套示例，能够根据“是否需要返回结果、是否循环构建、是否国际化、是否多行”快速选型；同时明确了文本块与 `formatted()` 仅适用于 JDK 15+，避免在 JDK 8 项目中误用。

### 4. 自测清单

- [ ] 不看资料，解释为什么 `toUpperCase()` 不会改变原字符串。
- [ ] 写出两种空值安全的内容比较方式。
- [ ] 说明 `substring(begin, end)` 的索引边界。
- [ ] 解释为什么部分 emoji 会让 `length()` 与视觉字符数不同。
- [ ] 为“循环生成逗号分隔文本”选择合适 API，并说明理由。
- [ ] 说明 `String.format()` 与 `System.out.printf()` 的区别。
- [ ] 为中文、英文消息选择模板方案，并说明参数索引的作用。
- [ ] 判断文本块和 `String.formatted()` 能否在当前 JDK 8 项目中直接运行。

全部能够回答并写出最小示例，才算完成本轮 String 学习闭环。
