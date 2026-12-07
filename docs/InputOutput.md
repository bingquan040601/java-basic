# Java 控制台输入输出实战总结（STAR 版）

> 代码基线：JDK 8。
>
> 配套代码：[InputOutputPracticalExamples.java](../src/inputoutput/InputOutputPracticalExamples.java)
>
> 输出格式化的更多细节见：[Java 常见打印方式学习总结](Print.md)
>
> 示例已使用 JDK 8 编译，并通过脚本输入验证正常与非法输入分支。

## S — Situation：学习背景与问题情境

控制台输入输出常见于 Java 学习、命令行工具、初始化脚本和简单数据处理程序。`System.out` 用于显示提示与结果，`Scanner` 用于读取键盘或标准输入流中的数据。

看似简单的“输入姓名、年龄，再打印结果”，实际容易遇到以下问题：

1. 把 `print`、`println`、`printf` 当成相同的输出方法，导致提示和结果挤在一起。
2. `printf` 忘记换行，或者 `%d`、`%s` 等格式符与参数类型不匹配。
3. 在输出文本中拼接算术表达式，因缺少括号而得到错误内容。
4. 使用 `nextInt()` 读取年龄后立刻调用 `nextLine()`，结果读到上一次输入残留的换行。
5. 混淆 `next()` 与 `nextLine()`，带空格的姓名或地址只读取到第一段。
6. 用户输入 `abc` 时，`nextInt()` 抛出 `InputMismatchException`，程序直接终止。
7. 用 `hasNextInt()` 写重试循环，却没有消费非法 token，导致死循环。
8. 认为能够读取为 `int` 就代表业务合法，忽略负数年龄、零采购数量等边界。
9. 在共享 `System.in` 的程序中随意关闭 `Scanner`，导致后续输入无法继续。
10. 忽略输入数字的 `Locale`、中文编码以及脚本输入耗尽等情况。

还需要明确适用边界：**`Scanner` 主要用于控制台输入，不是 Web 项目接收请求参数的通用方式；`System.out` 适合学习和简单命令行输出，正式应用日志通常使用 SLF4J 等日志门面和对应日志实现。**

## T — Task：学习目标与要解决的问题

完成本主题后，应能够：

- 区分 `print`、`println` 和 `printf` 的换行及格式化行为。
- 正确使用 `Scanner` 读取整行文本、整数和浮点数。
- 说明 `next()`、`nextLine()`、`nextInt()` 的读取单位差异。
- 正确处理数值输入后残留的换行符。
- 识别并处理非法数字、空行、越界数值和输入耗尽。
- 使用“整行读取 + `Integer.parseInt` + 范围校验”构建可靠的控制台输入流程。
- 理解格式校验与业务校验的区别。
- 正确管理 `Scanner` 与 `System.in` 的生命周期。
- 根据控制台工具、Web 请求和正式日志等不同场景选择合适方案。
- 使用 STAR 法讲清一次输入输出实践及常见坑的解决方案。

## A — Action：学习过程、核心知识与代码实践

### 前端转 Java 注意：浏览器输入与 Scanner 不是同一模型

| 易混点 | Java 写法与规则 | 不要直接套用的 JS 经验 |
| --- | --- | --- |
| 输入来源 | `Scanner(System.in)` 读取控制台标准输入，通常是阻塞式读取 | 它不是浏览器 `prompt`、DOM 表单事件，也不是 HTTP 请求参数读取方式 |
| 数字解析 | `Integer.parseInt()` 要求整个字符串符合整数格式，失败抛出异常 | JS `parseInt("25px")` 可以得到 `25`，Java 会抛出 `NumberFormatException` |
| 非法数字结果 | Scanner 类型不匹配或 `parseInt` 失败通常通过异常暴露 | 不要期待像 JS `Number("abc")` 一样返回 `NaN` 后继续计算 |
| 文本插值 | 使用字符串拼接、`printf` 或 `String.format` | `${name}` 不是 Java 的字符串插值语法 |
| 读取位置 | `nextInt()` 等 token 方法与 `nextLine()` 混用时要注意残留换行 | 浏览器一次 `prompt` 返回整段字符串，不会直接暴露这种 Scanner 读取位置问题 |
| Web 输入 | Spring 等后端框架从 HTTP 请求提取参数，再做类型转换与校验 | 不要在 Web Controller 中用 Scanner 读取浏览器表单 |

```java
String rawAge = scanner.nextLine().trim();

try {
    int age = Integer.parseInt(rawAge);
    System.out.printf("明年你 %d 岁%n", age + 1);
} catch (NumberFormatException e) {
    System.out.println("年龄必须是完整整数，不能包含 px 等后缀");
}
```

**迁移思路：**把 JS 中的“读取原始输入 → 转换 → 校验 → 使用”流程保留下来，但把隐式转换和 `NaN` 判断思维切换为 Java 的明确类型、异常处理与业务边界检查。

### 1. System.out：三种常用输出方式

| 方法 | 是否自动换行 | 是否支持格式模板 | 常见开发场景 |
| --- | --- | --- | --- |
| `System.out.println()` | 是 | 否 | 单行结果、简单提示、空行 |
| `System.out.print()` | 否 | 否 | 输入提示、同行连续展示进度 |
| `System.out.printf()` | 否 | 是 | 数字精度、宽度、补零和格式化文本 |

#### println：输出后换行

```java
System.out.println("Hello, World!");
System.out.println(); // 只输出换行
```

#### print：提示用户在同一行输入

```java
System.out.print("请输入你的名字：");
String name = scanner.nextLine();
```

这里使用 `print` 比 `println` 更符合交互习惯：提示后光标仍停留在当前行。

#### printf：格式化输出

```java
System.out.printf("姓名：%s，年龄：%d，身高：%.2f 米%n", "Alice", 25, 1.75D);
```

常见格式符：

| 格式符 | 用途 |
| --- | --- |
| `%s` | 字符串或一般对象 |
| `%d` | 十进制整数 |
| `%f` | 浮点数 |
| `%.2f` | 浮点数保留两位小数 |
| `%n` | 当前平台换行符 |
| `%%` | 字面量百分号 |

`printf` **不会自动换行**，所以示例末尾使用 `%n`。格式符与参数类型必须匹配，例如 `%d` 不能直接接收字符串 `"25"`。

#### 输出中的算术表达式要加括号

```java
System.out.println("明年你 " + (age + 1) + " 岁");
System.out.println("合计：" + (price + shippingFee));
```

如果写成 `"合计：" + price + shippingFee`，会先拼接 `price`，再拼接 `shippingFee`，不是先求和。

对应代码：[InputOutputPracticalExamples.java:36](../src/inputoutput/InputOutputPracticalExamples.java#L36)

### 2. Scanner 基本输入：导包、创建、读取和关闭

```java
import java.util.Scanner;

Scanner scanner = new Scanner(System.in);

System.out.print("请输入你的名字：");
String name = scanner.nextLine();

System.out.print("请输入年龄：");
int age = scanner.nextInt();

System.out.print("请输入身高（米）：");
double height = scanner.nextDouble();

scanner.close();
```

常见读取方法：

| 方法 | 读取内容 | 常见注意事项 |
| --- | --- | --- |
| `nextLine()` | 当前行剩余内容，直到行尾 | 可以包含空格；也可能读到残留空行 |
| `next()` | 下一个以空白分隔的 token | 带空格的完整文本不能只读一段 |
| `nextInt()` | 下一个 `int` token | 非整数会抛出 `InputMismatchException` |
| `nextLong()` | 下一个 `long` token | 仍需检查业务范围 |
| `nextDouble()` | 下一个 `double` token | 受 Locale 影响，不等于精确金额解析 |
| `hasNextInt()` | 判断下一个 token 能否按 `int` 读取 | 判断失败后必须消费非法输入，否则重试会卡住 |
| `hasNextLine()` | 是否还有下一行可读取 | 交互输入时可能阻塞等待 |

这些方法通常是**阻塞式**的：控制台没有足够输入时，程序会等待用户继续输入，而不是立即返回空字符串。

配套示例使用 try-with-resources 管理独立的命令行程序：

```java
try (Scanner scanner = new Scanner(System.in).useLocale(Locale.ROOT)) {
    // 使用同一个 scanner 完成全部输入
}
```

`Locale.ROOT` 让示例中的小数统一写成 `1.75`。如果依赖用户默认 Locale，部分地区可能使用逗号作为小数分隔符。

### 3. 最大坑点之一：nextInt 后调用 nextLine

#### 问题代码

```java
System.out.print("请输入年龄：");
int age = scanner.nextInt();

System.out.print("请输入所在城市：");
String city = scanner.nextLine(); // 可能立即读到空字符串
```

假设用户输入：

```text
25 Enter
北京 Enter
```

`nextInt()` 读取数字 token `25`，但通常不会消费后面的行尾换行。随后的 `nextLine()` 会先读取当前行剩余内容，因此可能直接得到空字符串，根本没有机会读取下一行的“北京”。

#### 修复方式：消耗当前行剩余内容

```java
int age = scanner.nextInt();
scanner.nextLine(); // 消耗年龄所在行的剩余内容和行尾换行

String city = scanner.nextLine();
```

如果连续读取多个数值，通常是在**最后一次 token 输入之后、下一次 nextLine 之前**统一清理：

```java
int age = scanner.nextInt();
double height = scanner.nextDouble();
scanner.nextLine();

String city = scanner.nextLine();
```

注意：`nextLine()` 的含义不是“读取下一整行业务数据”，而是“从当前位置一直读到行尾”。理解当前读取位置，比机械背诵“每次都加一句清理缓冲区”更可靠。

配套代码：[InputOutputPracticalExamples.java:62](../src/inputoutput/InputOutputPracticalExamples.java#L62)

### 4. next 与 nextLine：token 和整行的区别

```java
String firstToken = scanner.next();
String wholeLine = scanner.nextLine();
```

- `next()` 以空白分隔，输入 `Zhang San` 时只读取 `Zhang`。
- `nextLine()` 读取到行尾，适合姓名、地址、备注等可能含空格的文本。
- `nextInt()`、`nextDouble()` 与 `next()` 一样，都是按 token 工作，只是还会尝试转换类型。

因此，用户资料中的整行文本通常优先使用 `nextLine()`，命令参数等单个 token 才使用 `next()`。

### 5. 非数字输入：不要只靠 nextInt 赌输入正确

以下代码适合演示基本语法，但不适合未受控的真实用户输入：

```java
int age = scanner.nextInt();
```

用户输入 `abc` 或 `3.5` 时会抛出 `InputMismatchException`。即使输入 `25` 能成功，也不代表 `-1`、`999` 等业务值合法。

#### 方案一：hasNextInt 预检查

```java
if (scanner.hasNextInt()) {
    int age = scanner.nextInt();
    // 继续业务范围校验
} else {
    String invalidInput = scanner.nextLine(); // 必须消费非法内容
    System.out.println("请输入整数：" + invalidInput);
}
```

**常见死循环：**在 `while (!scanner.hasNextInt())` 中只打印错误，却不调用 `next()` 或 `nextLine()` 消费非法输入。下一次循环看到的仍是同一个非法 token，于是永远重试。

#### 方案二：整行读取后解析，规则更严格

当约定“一行只输入一个值”时，推荐：

```java
String text = scanner.nextLine().trim();

try {
    int quantity = Integer.parseInt(text);
    // 再检查 quantity 的业务范围
} catch (NumberFormatException e) {
    System.out.println("数字格式不正确");
}
```

这种方式的优点：

1. 每次读取完整一行，输入位置清晰。
2. `3 abc`、`3.5` 和 `abc` 都会被整体拒绝。
3. 不需要额外处理 `nextInt()` 残留的换行。
4. 可以把空行、格式错误和范围错误分别提示。

### 6. 常见开发写法：循环校验采购数量

配套示例把“读取直到合法”提取为独立方法：

```java
private static int readQuantity(Scanner scanner, int minimum, int maximum) {
    while (true) {
        System.out.printf("请输入采购数量（%d-%d）：", minimum, maximum);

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
            quantity = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            System.out.println("数字格式不正确：" + text);
            continue;
        }

        if (quantity < minimum || quantity > maximum) {
            System.out.println("数量超出范围");
            continue;
        }

        return quantity;
    }
}
```

处理顺序是：

1. 确认还有输入，脚本输入耗尽时明确失败，避免无限循环。
2. 读取整行并清理首尾空白。
3. 单独处理空行。
4. 使用 `Integer.parseInt()` 检查整数格式。
5. 使用最小值、最大值检查业务范围。
6. 只有全部通过后才 `return`，其余情况继续重试。

这里体现了两个不同概念：

- **格式正确**：例如 `"0"` 能成功解析为整数 `0`。
- **业务合法**：采购数量必须至少为 `1`，所以 `0` 仍然要被拒绝。

对应代码：[InputOutputPracticalExamples.java:96](../src/inputoutput/InputOutputPracticalExamples.java#L96)、[readQuantity 方法](../src/inputoutput/InputOutputPracticalExamples.java#L108)

### 7. Scanner 关闭与 System.in 生命周期

`Scanner.close()` 会关闭它包装的底层输入流。如果包装的是 `System.in`，关闭后，同一 JVM 中后续再从 `System.in` 创建 `Scanner` 读取通常会失败。

因此：

- 独立命令行程序在 `main` 结束时关闭，一般没有问题。
- 多个方法需要输入时，应传递同一个 `Scanner`，不要每个方法重复创建和关闭。
- 长期运行、共享 `System.in` 的程序，不应在某个工具方法里随意关闭它。
- 单元测试可以使用 `new Scanner(new ByteArrayInputStream(...))`，避免测试依赖真实键盘。

配套示例在 `main` 中创建一次 `Scanner`，再传给各个场景方法，职责和生命周期都比较明确。

### 8. 开发常见坑速查

| 坑 | 典型表现 | 推荐处理 |
| --- | --- | --- |
| 把 `print` 当成自动换行 | 下一段输出紧跟在上一段后 | 需要换行时使用 `println`，或显式输出换行 |
| 认为 `printf` 自动换行 | 多条记录挤在一行 | 在格式模板末尾添加 `%n` |
| 格式符与参数类型不匹配 | 抛出格式化异常 | `%d` 传整数、`%s` 传文本，并核对参数顺序 |
| 字符串拼接中的加法缺少括号 | 合计变成数字串联 | 写成 `"合计：" + (a + b)` |
| `nextInt()` 后马上 `nextLine()` | 城市等文本被读成空字符串 | 消耗当前行剩余内容，或统一使用整行读取 |
| 用 `next()` 读取带空格文本 | 只得到第一个单词 | 使用 `nextLine()` |
| 非法数字未处理 | `InputMismatchException` 导致退出 | 预检查并消费非法输入，或整行解析捕获异常 |
| 重试时不消费非法 token | 死循环 | 在重试前调用 `next()`/`nextLine()` 消费错误内容 |
| 只做类型检查，不做业务检查 | 接受 `-1` 岁、`0` 件商品 | 格式转换后额外检查业务边界 |
| 一行多值被误当下一次输入 | 后续读取顺序混乱 | 明确约定每行格式，严格校验整行 |
| 忽略 Locale | 小数点或小数逗号解析不一致 | 对固定协议明确 `useLocale()` |
| 关闭共享 `System.in` | 后续输入无法读取 | 统一创建并管理 Scanner 生命周期 |
| 管道输入耗尽仍不断重试 | 脚本程序死循环 | 检查 `hasNextLine()`，无输入时明确退出 |
| 中文输出乱码 | 控制台显示问号或乱码 | 统一源码、编译参数和终端编码 |
| 在生产服务中使用 `System.out` 记日志 | 缺少级别、时间、上下文和滚动策略 | 使用日志门面及日志实现 |
| 在 Web 项目中用 Scanner 接收请求 | 无法正确读取 HTTP 参数 | 从框架请求对象取参，并做输入校验 |

补充两点：

- 通过管道批量输入时，提示语与用户输入不会像人工终端那样自然分行，这是输入被预先提供造成的，不一定是 `print` 出错。
- `trim()` 只适合本示例的首尾空白清理需求；如果业务需要保留原始空格，或处理更完整的 Unicode 空白，应另行制定规则。

## R — Result：学习成果与最终结论

### 1. 形成可复用的控制台输入输出流程

面对一个控制台输入需求，可以按下面顺序设计：

1. **这是整行文本还是单个 token？** 整行资料使用 `nextLine()`，单个命令参数可使用 `next()`。
2. **是否混用了数值输入与 nextLine？** 明确当前读取位置，处理残留换行。
3. **是否允许非法输入重试？** 使用循环，并保证每轮都会消费输入。
4. **输入格式是否合法？** 使用 `parseInt`、类型预检查等方式验证。
5. **业务值是否合法？** 检查正数、上下限、必填等规则。
6. **输入是否可能耗尽？** 脚本和管道场景中检查 `hasNextLine()` 等条件。
7. **Scanner 由谁创建和关闭？** 避免共享 `System.in` 被方法随意关闭。
8. **输出用于什么场景？** 简单控制台使用 `System.out`，正式服务使用日志体系。

### 2. 本次可运行示例验证了什么

示例覆盖了正常流程和非法输入：

```text
姓名：张三
年龄：25
身高：1.75
城市：北京
采购数量依次输入：abc、空行、0、3
```

验证结果：

- `print`、`println` 和 `printf` 按各自规则输出。
- 姓名、年龄、身高和城市能够依次读取。
- 数值输入后先清理当前行，再读取城市，不会错误得到空字符串。
- `abc` 被识别为数字格式错误。
- 空行被单独拒绝。
- `0` 虽然是合法整数，但因不符合采购数量范围而被拒绝。
- 最后的 `3` 同时通过格式与范围校验，程序输出确认结果。

在项目根目录可使用以下命令编译运行：

```bash
javac -encoding UTF-8 -d out/production/java-basic src/inputoutput/InputOutputPracticalExamples.java
java -Dfile.encoding=UTF-8 -cp out/production/java-basic inputoutput.InputOutputPracticalExamples
```

也可以在支持 `printf` 的终端中使用脚本输入，自动验证所有分支：

```bash
printf '张三\n25\n1.75\n北京\nabc\n\n0\n3\n' | java -Dfile.encoding=UTF-8 -cp out/production/java-basic inputoutput.InputOutputPracticalExamples
```

Windows 控制台出现中文乱码时，可保留 `-Dfile.encoding=UTF-8`，并确保终端使用 UTF-8 编码。

### 3. 必须记住的八句话

1. `println` 自动换行，`print` 和 `printf` 不自动换行。
2. `printf` 的格式符、参数类型和参数顺序必须匹配。
3. `next()` 和数值读取方法按 token 工作，`nextLine()` 读取当前行剩余内容。
4. `nextInt()` 后读取整行文本时，要警惕残留换行，不要机械地把问题都叫作“缓冲区有垃圾”。
5. 重试非法输入时必须消费错误内容，否则可能死循环。
6. 能转换成整数只说明格式正确，不代表年龄、数量等业务值合法。
7. 一行一个值时，`nextLine()` 加 `parseInt()` 往往比混用多个 `nextX()` 更容易严格校验。
8. 关闭包装 `System.in` 的 Scanner 会关闭底层输入；生产 Web 请求和正式日志应选择各自合适的框架。

### 4. 面试中的 STAR 表达示例

> **情境：**在命令行资料录入和采购数量确认功能中，程序既要输出清晰提示，也要处理姓名、年龄、身高和城市等连续输入。直接使用 `nextInt()`、`nextDouble()` 与 `nextLine()`，容易出现残留换行导致城市读取为空、非法数字导致异常退出，以及合法整数但业务越界等问题。
>
> **任务：**我的目标是基于 JDK 8 编写一个常见开发风格的控制台输入输出示例，能够连续读取用户资料，并对采购数量进行可重复、可测试的格式与范围校验。
>
> **行动：**我使用 `print` 显示同行提示，使用 `println` 输出普通结果，使用 `printf` 控制格式；统一创建一个 `Scanner` 并传给各业务方法，在数值输入后显式处理当前行剩余内容；采购数量则统一通过 `nextLine()` 读取完整输入，依次处理输入耗尽、空行、`Integer.parseInt()` 格式异常和最小最大值校验，确保每轮错误都会消费当前输入，避免死循环。
>
> **结果：**示例在 JDK 8 下通过正常输入及 `abc`、空行、`0`、合法值 `3` 的脚本测试。最终形成了一套“先明确读取单位，再处理换行；先校验格式，再校验业务；统一生命周期，并考虑输入耗尽”的控制台输入流程，同时明确了 Web 请求与生产日志不应照搬 Scanner 和 System.out。

### 5. 自测清单

- [ ] 说明 `print`、`println`、`printf` 的换行差异。
- [ ] 使用 `printf` 输出姓名、整数年龄和两位小数身高。
- [ ] 解释为什么 `"合计：" + a + b` 可能不是先求和。
- [ ] 区分 `next()`、`nextLine()` 和 `nextInt()` 的读取单位。
- [ ] 重现并修复 `nextInt()` 后 `nextLine()` 读到空字符串的问题。
- [ ] 解释 `hasNextInt()` 重试循环为什么会死循环，以及如何消费非法输入。
- [ ] 使用 `nextLine()` 和 `Integer.parseInt()` 编写严格的一行整数读取。
- [ ] 分别举出“格式错误”和“格式正确但业务不合法”的输入。
- [ ] 说明为什么共享 `System.in` 时不应随意关闭 Scanner。
- [ ] 说明脚本输入耗尽时，重试逻辑为什么需要 `hasNextLine()` 等保护。
- [ ] 判断控制台工具、Web 请求和生产日志分别应使用什么输入输出方式。

能够独立回答并写出最小示例，才算完成本轮控制台输入输出的学习闭环。
