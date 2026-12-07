# Java 常见打印方式学习总结（STAR 版）

> 配套代码：[PrintExamples.java](../src/print/PrintExamples.java)  
> 示例代码兼容 JDK 8，可直接运行 `main` 方法观察输出。

## S — Situation：学习背景与问题情境

`System.out.print()`、`System.out.println()` 和 `System.out.printf()` 是 Java 学习、算法练习和简单命令行程序中最常见的控制台输出方式。

刚开始使用时，容易遇到以下问题：

1. **内容挤在同一行**：把 `print` 或 `printf` 当成自动换行的 `println`。
2. **格式化结果不符合预期**：不清楚 `%d`、`%.2f`、`%06d` 等格式符的含义。
3. **运行时出现异常**：占位符与参数类型不匹配，或把外部文本直接当作格式模板。
4. **数组输出不可读**：直接打印数组，只得到类似 `[I@1b6d3586` 的内容。
5. **不同环境输出不一致**：换行符、数字分组和小数格式受到操作系统或默认 `Locale` 影响。

因此，不能只记住“三种方法都能打印”，还需要理解它们在**换行方式、格式化能力和适用场景**上的区别。

## T — Task：学习目标与要解决的问题

完成本主题后，应能够：

- 正确区分 `print`、`println` 和 `printf`。
- 使用 `println` 打印字符串、数字、字符、布尔值和 `null`。
- 使用 `Arrays.toString()` 输出一维数组元素。
- 掌握 `printf` 的常用占位符、宽度、对齐、补零和小数精度。
- 正确使用 `%n` 输出平台换行符，使用 `%%` 输出普通百分号。
- 避免格式符与参数类型不匹配，以及把不可信内容当作格式模板。
- 根据场景在普通输出、格式化输出和正式日志之间做出选择。

## A — Action：学习过程、核心知识与代码实践

### 前端转 Java 注意：console.log 与 System.out

| 易混点 | Java 写法与规则 | 不要直接套用的 JS 经验 |
| --- | --- | --- |
| 是否换行 | `println` 换行，`print` 和 `printf` 不换行 | 不要默认所有输出方法都像常见 `console.log()` 一样自动换行 |
| 多参数输出 | 普通 `println` 只接收一个参数；需要拼接，或使用 `printf` 格式模板 | 不能照搬 `console.log("姓名", name, "年龄", age)` 的参数形式 |
| 文本插值 | JDK 8 使用 `+`、`String.format()` 或 `printf()` | Java 不会解析 JS 模板字符串中的 `${name}` |
| 数组输出 | 一维数组通常用 `Arrays.toString(array)` | 直接打印 Java 数组不会像浏览器控制台那样友好展开元素 |
| `%c` 的含义 | Java `printf` 中 `%c` 表示字符 | 浏览器控制台常用 `%c` 添加 CSS 样式，这套规则不能套到 Java |
| 空值 | 引用可以是 `null`，局部变量未初始化不能读取 | Java 没有 JS 的 `undefined`，也不能把未初始化局部变量直接打印 |

```java
String name = "张三";
int age = 25;

System.out.println("姓名：" + name + "，年龄：" + age);
System.out.printf("姓名：%s，年龄：%d%n", name, age);
// System.out.println("姓名", name); // 编译错误：没有这种 println 重载
// System.out.println(`你好 ${name}`); // 不是合法 Java 字符串语法
```

**可以复用的经验：**简单调试输出与正式日志仍然不是一回事。前端生产项目需要规范日志，Java 后端同样应使用合适的日志框架，而不是长期依赖控制台打印。

### 1. 先明确三种打印方式的核心区别

`System.out` 是标准输出流，`print`、`println`、`printf` 都是它提供的输出方法。

| 方法 | 是否自动换行 | 是否支持格式模板 | 典型用途 |
| --- | --- | --- | --- |
| `System.out.print()` | 否 | 否 | 连续输出、同行拼接内容 |
| `System.out.println()` | 是 | 否 | 普通单行输出、空行、调试信息 |
| `System.out.printf()` | 否，需使用 `%n` | 是 | 报表、固定宽度、补零、小数精度等格式化输出 |

最简单的选择规则：

- **只打印内容，并且每次一行**：使用 `println`。
- **多次输出需要留在同一行**：使用 `print`。
- **需要控制文本格式**：使用 `printf`，并在需要换行时写 `%n`。

### 2. print 与 println：关键差异是换行

```java
System.out.print("Hello");
System.out.print(" ");
System.out.print("Java");
System.out.println();

System.out.println("第一行");
System.out.println("第二行");
System.out.println();
System.out.println("上一行是空行");
```

输出：

```text
Hello Java
第一行
第二行

上一行是空行
```

说明：

- 前三次 `print` 都没有换行，所以组成 `Hello Java`。
- `System.out.println()` 不传参数时，只输出换行符。
- `println("第一行")` 相当于输出内容后再换行，不需要手动追加 `\n`。

如果连续使用 `print` 输出进度，也可以这样写：

```java
System.out.print("下载中");
System.out.print("...");
System.out.print("完成");
System.out.println(); // 结束后换行
```

输出：`下载中...完成`

### 3. println 可以打印常见类型，但数组需要转换

```java
System.out.println("Java");
System.out.println(42);
System.out.println(3.14);
System.out.println('A');
System.out.println(true);

String nickname = null;
System.out.println(nickname); // 输出：null
```

`println` 针对常见基本类型、字符数组和对象提供了重载。打印对象时，通常会使用其 `toString()` 的结果；引用为 `null` 时输出文本 `null`。

数组需要特别注意：

```java
int[] scores = {90, 85, 100};

System.out.println(scores);                 // 类似 [I@1b6d3586，不可读
System.out.println(Arrays.toString(scores)); // [90, 85, 100]
```

- 一维数组使用 `Arrays.toString()`。
- 多维数组可使用 `Arrays.deepToString()`。
- 如果希望自定义对象打印出业务字段，应合理重写 `toString()`，但不要输出密码、证件号等敏感信息。

还要留意字符串拼接顺序：

```java
System.out.println("结果：" + 2 + 3);   // 结果：23
System.out.println("结果：" + (2 + 3)); // 结果：5
```

第一行从左向右拼接；第二行通过括号先完成加法。

### 4. printf：用格式符控制输出

基本形式：

```java
System.out.printf("格式模板", 参数1, 参数2, ...);
```

例如：

```java
String name = "张三";
int age = 20;
double balance = 256.8;

System.out.printf(
        "姓名：%s，年龄：%d，余额：%.2f 元%n",
        name, age, balance
);
```

输出：

```text
姓名：张三，年龄：20，余额：256.80 元
```

常用格式符：

| 格式符 | 含义 | 常见参数类型或示例 |
| --- | --- | --- |
| `%s` | 字符串或一般对象的文本形式 | `String`、重写了 `toString()` 的对象 |
| `%d` | 十进制整数 | `int`、`long` 等整数类型 |
| `%f` | 十进制浮点数 | `double`、`float`；`%.2f` 保留两位小数 |
| `%c` | 字符 | `char` |
| `%b` | 布尔值 | `boolean`、`Boolean` |
| `%%` | 输出字面量 `%` | 不消费普通业务参数 |
| `%n` | 输出当前平台的换行符 | 不消费普通业务参数 |

**类型必须匹配。**下面写法可以通过编译，但运行时会抛出 `IllegalFormatConversionException`：

```java
System.out.printf("年龄：%d%n", "20"); // 错误：%d 不能接收 String
```

如果数字来自请求参数，应先解析为整数：

```java
int age = Integer.parseInt("20");
System.out.printf("年龄：%d%n", age);
```

真实项目中还需要处理非法数字导致的 `NumberFormatException`。

### 5. 控制宽度、对齐、补零和精度

```java
System.out.printf("用户编号：USER-%06d%n", 25);
System.out.printf("圆周率：%.2f%n", 3.14159);
System.out.printf("金额：%10.2f%n", 256.8);
System.out.printf("名称：%-10s|%n", "Java");
```

输出：

```text
用户编号：USER-000025
圆周率：3.14
金额：    256.80
名称：Java      |
```

格式符可以按下面的结构理解：

```text
%[参数索引$][标志][宽度][.精度]转换符
```

本主题常用部分：

| 写法 | 含义 |
| --- | --- |
| `%6d` | 整数至少占 6 个字符，默认右对齐，不足补空格 |
| `%06d` | 整数至少占 6 位，不足时在左侧补 0 |
| `%-12s` | 字符串至少占 12 个字符，左对齐，不足时右补空格 |
| `%8d` | 整数至少占 8 个字符，默认右对齐 |
| `%.2f` | 浮点数保留两位小数 |
| `%12.2f` | 至少占 12 个字符，右对齐，并保留两位小数 |
| `%,.2f` | 使用地区对应的数字分组，并保留两位小数 |

简单报表示例：

```java
System.out.printf("%-12s %8s %12s%n", "Product", "Quantity", "Amount");
System.out.printf("%-12s %8d %12.2f%n", "Keyboard", 2, 398.00);
System.out.printf("%-12s %8d %12.2f%n", "Mouse", 1, 99.90);
```

**注意：**格式宽度按字符数计算，不等于终端中的像素或显示列宽。中文、emoji 等字符在不同终端中可能无法完美对齐，不能简单认为 `%12s` 就一定能排出整齐的中文报表。

### 6. printf 不自动换行，百分号需要转义

```java
System.out.printf("下载进度：%d%%", 80);
System.out.printf("，状态：%s%n", "下载中");
System.out.printf("任务完成度：%d%%%n", 100);
```

输出：

```text
下载进度：80%，状态：下载中
任务完成度：100%
```

- 第一个 `printf` 的模板中没有 `%n`，因此第二次输出会接在同一行。
- `%%` 输出一个普通 `%`。
- `%d%%%n` 可拆成 `%d`（整数）+ `%%`（百分号）+ `%n`（换行）。
- `%n` 使用平台换行符；在格式化输出中通常比写死 `\n` 更合适。

### 7. Locale、参数复用与格式模板安全

数字、日期等格式可能受默认地区影响。格式是程序协议或需要稳定输出时，应明确指定 `Locale`：

```java
double amount = 12345.678;
System.out.printf(Locale.CHINA, "订单金额：%,.2f 元%n", amount);
// 订单金额：12,345.68 元
```

同一个参数可以通过参数索引复用：

```java
String name = "李四";
System.out.printf("你好，%1$s！欢迎 %1$s 回来。%n", name);
```

`%1$s` 中的 `1$` 表示使用第一个参数，`s` 表示按字符串格式化。

外部内容应作为参数传入，而不是直接作为格式模板：

```java
String userInput = "当前进度为 100%";

// 推荐：% 只是 userInput 的普通字符，不会被当成格式符。
System.out.printf("外部输入：%s%n", userInput);

// 不推荐：外部文本中的 % 可能触发格式解析，导致输出错误或格式化异常。
// System.out.printf(userInput);
```

还应区分 `printf` 与 `String.format`：

```java
// 直接输出到控制台。
System.out.printf("金额：%.2f 元%n", 256.8);

// 返回字符串，可继续保存、传输或交由日志框架处理。
String message = String.format("金额：%.2f 元", 256.8);
System.out.println(message);
```

金额格式化适合演示 `printf`，但真实金额计算应优先考虑 `BigDecimal`，不要依赖 `double` 保证精确计算。

### 8. 根据实际场景选择输出方式

| 场景 | 推荐方式 | 原因 |
| --- | --- | --- |
| 普通单行结果 | `println` | 简洁，自动换行 |
| 同行逐步展示简单进度 | `print` | 不在每次输出后换行 |
| 编号补零、保留小数、简单控制台报表 | `printf` | 格式控制能力完整 |
| 需要得到格式化字符串而非立即打印 | `String.format` | 返回 `String`，便于继续使用 |
| 一维或多维数组 | `Arrays.toString` / `Arrays.deepToString` | 输出元素而非数组对象描述 |
| 正式后端应用日志 | SLF4J 等日志框架 | 支持日志级别、统一格式、输出目的地和滚动策略 |

学习阶段使用 `System.out` 很直观，但正式服务不应大量依赖它记录业务日志，也不要用打印语句输出密码、令牌、完整证件号等敏感数据。

## R — Result：学习成果与最终结论

### 1. 形成可复用的判断顺序

遇到控制台打印需求时，可以依次判断：

1. **只是普通输出并换行？** 使用 `println`。
2. **需要连续输出且不换行？** 使用 `print`。
3. **需要控制格式？** 使用 `printf`，并记得用 `%n` 换行。
4. **需要得到格式化字符串？** 使用 `String.format`，而不是 `printf`。
5. **打印数组？** 使用 `Arrays.toString()` 或 `Arrays.deepToString()`。
6. **是正式业务日志？** 使用日志框架，并控制敏感信息。

### 2. 必须记住的六句话

1. `print` 不换行，`println` 自动换行，`printf` 只有写了 `%n` 等换行内容才换行。
2. `printf` 的占位符数量、顺序和类型必须与参数对应。
3. `%.2f` 控制两位小数，`%06d` 控制至少六位并补零，`%-12s` 控制宽度和左对齐。
4. `%%` 输出百分号，`%n` 输出平台换行符。
5. 数组先转成可读字符串；外部内容作为 `%s` 参数传入，不直接作为格式模板。
6. `printf` 直接输出，`String.format` 返回字符串；生产日志优先使用日志框架。

### 3. 面试中的 STAR 表达示例

> **情境：**在编写 Java 控制台练习和简单报表时，我发现 `print`、`println`、`printf` 虽然都能输出内容，但混用容易造成换行混乱，格式符类型错误还会引发运行时异常，直接打印数组也无法看到元素。  
> **任务：**我的目标是整理一套可直接运行的打印示例，明确三种方式的差异，并覆盖日常开发中常见的格式化和边界问题。  
> **行动：**我分别演示了普通类型与 `null` 输出、数组转换、常用占位符、宽度对齐、编号补零、小数精度、平台换行、百分号转义、`Locale` 和参数复用；同时补充了格式符类型匹配、外部文本不能直接作为模板，以及生产环境使用日志框架的注意事项。  
> **结果：**最终形成了“普通输出用 `println`、同行输出用 `print`、格式化输出用 `printf`”的清晰选型规则，并能够解释常见异常和跨环境差异，避免只会打印内容却控制不好输出格式。

### 4. 自测清单

- [ ] 不运行代码，预测连续三次 `print` 后再调用 `println()` 的输出效果。
- [ ] 说明为什么 `printf` 输出后，下一条内容可能出现在同一行。
- [ ] 使用 `printf` 输出“姓名、年龄、保留两位小数的余额”。
- [ ] 解释 `%06d`、`%-12s`、`%.2f` 中各部分的含义。
- [ ] 写出输出 `完成度：100%` 并换行的 `printf` 语句。
- [ ] 说明为什么 `System.out.printf("%d", "20")` 会在运行时报错。
- [ ] 正确打印一维数组和多维数组的元素。
- [ ] 说明 `printf` 与 `String.format` 的区别。
- [ ] 说明为什么正式服务项目通常使用日志框架，而不是大量 `System.out.println()`。

全部能够回答并写出最小示例，才算完成本轮打印方式学习闭环。
