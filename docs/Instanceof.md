# Java instanceof 与类型检查实战总结（STAR 版）

> 代码基线：JDK 8；JDK 16+ 的简化写法单独标注。
>
> 配套代码：[InstanceofPracticalExamples.java](../src/typecheck/InstanceofPracticalExamples.java)
>
> 示例已使用 JDK 8 编译并运行验证。

## S — Situation：学习背景与问题情境

在类型明确的业务代码中，编译器通常可以帮助我们避免错误转换。但系统边界经常会出现 `Object`、`Map<String, Object>`、`List<?>` 或运行时传入的 `Class<?>`，例如：

1. 读取 YAML、Properties 或旧框架返回的通用配置。
2. 接收 JSON、RPC、消息队列等外部数据。
3. 对接插件、规则引擎和第三方 SDK 的通用回调。
4. 编写通用工具类时，目标类型只有运行时才能确定。

这些场景容易出现以下问题：

- 不做检查就直接强转，运行时抛出 `ClassCastException`。
- 把配置值一概当成 `Integer`，遇到 `Long` 就转换失败。
- 认为对象通过 `List<?>` 检查后，就可以把它当成 `List<String>` 使用。
- 混淆 `instanceof`、`getClass()` 和 `isAssignableFrom()` 的语义。
- 在类型明确、本应使用多态的代码中堆积大量类型分支。

因此，类型检查不仅要解决“怎么写”，还要解决“为什么需要检查”和“什么时候应该换一种设计”。

## T — Task：学习目标与要解决的问题

完成本主题后，应能够：

- 区分变量的**编译时类型**和对象的**运行时类型**。
- 正确使用 `instanceof` 检查类、父类、接口、数组和 `null`。
- 在检查通过后完成安全向下转型，避免盲目的强制类型转换。
- 在泛型集合场景中理解类型擦除，并逐项验证外部元素。
- 根据是否接受子类、目标类型是否动态确定，选择合适的检查工具。
- 理解“类型正确不等于业务值合法”，完成类型与业务规则的双重校验。
- 识别滥用 `instanceof` 的代码，在适当场景改用多态。
- 使用 STAR 法讲清一次类型检查相关的实际开发实践。

## A — Action：学习过程、核心知识与代码实践

### 前端转 Java 注意：两种 instanceof 的类型模型不同

| 易混点 | Java 规则 | JS 经验容易造成的误判 |
| --- | --- | --- |
| 检查依据 | 检查运行时对象是否属于指定类、子类或接口实现 | JS `instanceof` 主要沿原型链检查构造函数的 prototype，模型不同 |
| 左侧基本类型 | `int`、`boolean` 等基本类型不能直接作为 `instanceof` 左操作数 | 不要只记 JS 中原始值通常返回 false；Java 往往直接编译失败 |
| `null` | `null instanceof String` 为 `false` | 这一点与常见 JS `null instanceof Object` 结果相同，无需强行区分 |
| `typeof` | Java 没有 JS 的 `typeof` 运算符；应结合静态类型、`instanceof` 或反射 API | 不要把 `getClass()` 当成万能替代，尤其 null 上调用会抛空指针异常 |
| 强制类型转换 | `(String) value` 只是声明并检查引用转换，不会把 Integer 内容转成字符串 | 不要把它当成 JS `String(value)` 那样的类型转换函数 |
| 泛型检查 | 运行时不能写 `value instanceof List<String>`，只能检查可具体化类型如 `List<?>` | 不要假设泛型参数在运行时仍然完整存在 |

```java
Object value = "123";

if (value instanceof String) {
    String text = (String) value; // 安全：对象本来就是 String
    System.out.println(text);
}

// Integer number = (Integer) value; // 能通过编译，但运行时抛出 ClassCastException
String converted = String.valueOf(value); // 需要转换内容时，使用明确的转换 API

// int count = 5;
// System.out.println(count instanceof Integer); // 编译错误：左侧是基本类型
```

**迁移重点：**JS 中需要理解构造函数和原型链；Java 中需要理解编译时类型、运行时类型、类/接口继承和类型擦除。`getClass()` 是精确运行时类检查，`instanceof` 则接受子类型，两者不能混用。

### 1. 先建立正确模型：instanceof 检查运行时对象

基本语法：

```java
对象表达式 instanceof 引用类型
```

```java
Object value = "Hello";

System.out.println(value instanceof String);  // true
System.out.println(value instanceof Object);  // true
System.out.println(value instanceof Integer); // false
```

这里需要区分：

- `value` 的**编译时类型**是 `Object`，决定了不写类型转换时可以直接调用哪些成员。
- `value` 指向对象的**运行时类型**是 `String`，`instanceof` 检查的是这个实际对象。

核心结论：

> `instanceof` 判断的是“对象能否作为目标类型使用”，不是“变量声明是否恰好等于目标类型”。

对应代码：[InstanceofPracticalExamples.java:40-64](../src/typecheck/InstanceofPracticalExamples.java#L40-L64)

### 2. 掌握五条基础规则

#### 规则一：子类和接口实现都能通过检查

```java
class Animal {}
class Dog extends Animal {}

Animal animal = new Dog();

System.out.println(animal instanceof Dog);    // true
System.out.println(animal instanceof Animal); // true
System.out.println(animal instanceof Object); // true
```

```java
Object list = new java.util.ArrayList<String>();

System.out.println(list instanceof java.util.List);       // true
System.out.println(list instanceof java.util.Collection); // true
```

`instanceof` 接受子类型，不是精确类型比较。

#### 规则二：null 的结果始终为 false

```java
String value = null;

System.out.println(value instanceof String); // false
System.out.println(null instanceof Object);  // false
```

`instanceof` 和 `Class.isInstance()` 遇到 `null` 都返回 `false`，不会抛出 `NullPointerException`。但是：

```java
// value.getClass(); // value 为 null 时会抛出 NullPointerException
```

#### 规则三：数组可以使用，基本类型变量不能直接使用

```java
int[] numbers = new int[3];

System.out.println(numbers instanceof int[]);  // true
System.out.println(numbers instanceof Object); // true
```

数组是对象，所以可以作为 `instanceof` 的左操作数。下面的基本类型变量则不行：

```java
int count = 10;
// count instanceof Integer; // 编译错误
```

如有需要，可以先装箱：

```java
Integer count = 10;
System.out.println(count instanceof Integer); // true
System.out.println(count instanceof Number);  // true
```

#### 规则四：不是任意两种类型都可以检查

```java
String text = "Hello";
// text instanceof Integer; // 编译错误：类型不可能相容
```

`String` 是 `final` 类，不可能存在既是 `String` 又是 `Integer` 的对象。若声明类型改为 `Object`，编译器无法直接排除这种可能，代码可以编译，但运行时结果为 `false`：

```java
Object value = "Hello";
System.out.println(value instanceof Integer); // false
```

#### 规则五：instanceof 比较类型，不比较内容

```java
"Hello".equals("Hello");   // 比较字符串内容
"Hello" instanceof String; // 检查对象类型
```

不能用 `instanceof` 代替 `equals()`，也不能用它判断集合中的元素是否符合泛型要求。

### 3. 实战一：安全读取 Map<String, Object> 配置

通用配置中的同一个数字可能表现为 `Integer`、`Long` 或 `String`。下面的直接转换并不可靠：

```java
Object timeout = Long.valueOf(5000L);
// Integer value = (Integer) timeout; // ClassCastException
```

配套示例的处理顺序是：

1. `null` 表示未配置，返回默认值。
2. 使用 `instanceof Number` 兼容数值类型，使用 `instanceof String` 处理数字文本。
3. 使用 `BigDecimal.longValueExact()` 拒绝小数、非法文本和超出 `long` 范围的值。
4. 类型转换成功后，再检查超时时间必须大于 `0`。
5. 不支持的类型直接给出包含实际类型的异常信息。

核心代码：

```java
Object rawValue = config.get("timeoutMillis");
if (rawValue == null) {
    return DEFAULT_TIMEOUT_MILLIS;
}

final long timeoutMillis;
if (rawValue instanceof Number || rawValue instanceof String) {
    String numberText = rawValue instanceof String
            ? ((String) rawValue).trim()
            : rawValue.toString();

    try {
        timeoutMillis = new BigDecimal(numberText).longValueExact();
    } catch (NumberFormatException | ArithmeticException e) {
        throw new IllegalArgumentException("timeoutMillis 必须是合法整数", e);
    }
} else {
    throw new IllegalArgumentException("不支持的配置类型");
}

if (timeoutMillis <= 0L) {
    throw new IllegalArgumentException("timeoutMillis 必须大于 0");
}
return timeoutMillis;
```

完整实现还包含空白字符串检查和更明确的异常信息：

- 场景入口：[InstanceofPracticalExamples.java:71-101](../src/typecheck/InstanceofPracticalExamples.java#L71-L101)
- 校验逻辑：[InstanceofPracticalExamples.java:105-141](../src/typecheck/InstanceofPracticalExamples.java#L105-L141)

**实践结论：**

> 类型检查负责回答“能否转换”，业务校验负责回答“转换后的值是否允许使用”，两者不能相互替代。

### 4. 实战二：泛型集合需要逐项校验元素

下面的代码不能编译：

```java
Object value = java.util.Arrays.asList("Java", "Redis");
// value instanceof List<String> // 编译错误
```

原因是**类型擦除**：运行时无法通过一次 `instanceof` 判断对象究竟是 `List<String>` 还是 `List<Integer>`。

合法写法：

```java
if (value instanceof List<?>) {
    List<?> list = (List<?>) value;
    System.out.println(list.size());
}
```

但 `List<?>` 只证明“它是一个元素类型未知的 `List`”，不证明“所有元素都是 `String`”。因此，外部数据进入业务代码前，应逐项检查：

```java
private static List<String> parseStringList(Object value, String fieldName) {
    if (!(value instanceof List<?>)) {
        throw new IllegalArgumentException(fieldName + " 必须是数组");
    }

    List<?> source = (List<?>) value;
    List<String> result = new ArrayList<>(source.size());

    for (int i = 0; i < source.size(); i++) {
        Object item = source.get(i);
        if (!(item instanceof String)) {
            throw new IllegalArgumentException(fieldName + "[" + i + "] 必须是字符串");
        }
        result.add(((String) item).trim());
    }
    return result;
}
```

配套实现还会拒绝空白字符串，并在异常中指出具体下标和实际类型：

[InstanceofPracticalExamples.java:149-193](../src/typecheck/InstanceofPracticalExamples.java#L149-L193)

**不要这样处理：**

```java
// 编译警告不能证明数据安全，错误可能延迟到读取元素时才暴露。
// List<String> values = (List<String>) value;
```

**实践结论：**

> 对不可信的外部集合，先检查容器，再检查每个元素；不要用泛型强转掩盖数据问题。

### 5. 实战三：目标类型动态确定时，使用 Class.isInstance()

固定的 `instanceof String` 要求目标类型在编码时已经确定。插件、规则引擎和通用工具中，目标类型可能通过 `Class<T>` 参数传入：

```java
private static <T> T requireType(
        Object value, Class<T> expectedType, String fieldName) {
    if (!expectedType.isInstance(value)) {
        throw new IllegalArgumentException(fieldName + " 类型错误");
    }
    return expectedType.cast(value);
}
```

调用：

```java
Object value = "Hello";
String text = requireType(value, String.class, "message");
```

其中：

- `expectedType.isInstance(value)` 检查对象是否可以看作目标类型，接受子类，`null` 返回 `false`。
- `expectedType.cast(value)` 执行带运行时检查的转换，并保留泛型返回类型。
- 配套实现的异常信息包含期望类型和实际类型，便于定位外部数据问题。

对应代码：[InstanceofPracticalExamples.java:202-230](../src/typecheck/InstanceofPracticalExamples.java#L202-L230)

### 6. 四种检查方式如何选型

```java
Number number = Long.valueOf(10L);

System.out.println(number instanceof Number);                  // true
System.out.println(number.getClass() == Number.class);          // false
System.out.println(Number.class.isInstance(number));            // true
System.out.println(Number.class.isAssignableFrom(Long.class));  // true
```

| 方式 | 检查对象还是类型 | 是否接受子类 | 目标类型能否动态传入 | null 行为 | 典型场景 |
| --- | --- | ---: | ---: | --- | --- |
| `obj instanceof Type` | 对象 | 是 | 否 | 返回 `false` | 固定的向下转型检查 |
| `obj.getClass() == Type.class` | 对象 | 否 | 可以通过变量比较 | 抛出 `NullPointerException` | 要求运行时类型完全相等 |
| `Type.class.isInstance(obj)` | 对象 | 是 | 是 | 返回 `false` | 插件、框架、通用工具 |
| `Target.class.isAssignableFrom(Source.class)` | 类型关系 | 是 | 是 | 不涉及对象 `null` | 检查类型赋值兼容性 |

对应代码：[InstanceofPracticalExamples.java:234-260](../src/typecheck/InstanceofPracticalExamples.java#L234-L260)

#### isAssignableFrom() 的方向不要写反

```java
Number.class.isAssignableFrom(Long.class); // true
Long.class.isAssignableFrom(Number.class); // false
```

记忆方式：

```java
目标类型.class.isAssignableFrom(来源类型.class)
```

它对应下面的赋值问题：

```java
Number number = Long.valueOf(10L); // 来源 Long 可以赋值给目标 Number
```

#### getClass() 精确比较要谨慎

下面两种写法语义不同：

```java
if (obj instanceof Number) {
    // Integer、Long、Double 等 Number 子类都可以进入
}

if (obj.getClass() == Number.class) {
    // 只有运行时 Class 恰好是 Number.class 才能进入
}
```

如果业务要求“支持某个抽象类型及其实现”，通常选择 `instanceof`。在代理对象、框架子类或继承扩展场景中，随意使用 `getClass()` 精确比较可能把合法对象排除。

### 7. JDK 16+：用模式匹配减少重复代码

JDK 8 的传统写法：

```java
if (value instanceof String) {
    String text = (String) value;
    System.out.println(text.length());
}
```

JDK 16+ 推荐写法：

```java
if (value instanceof String text) {
    System.out.println(text.length());
}
```

还可以与其他条件组合：

```java
if (value instanceof String text && !text.isEmpty()) {
    System.out.println(text.length());
}
```

`text` 是模式变量，只有检查通过后才能使用。它把“检查、转换、声明变量”合并为一个表达式，减少遗漏强转或错误强转的机会。

**版本边界：**当前配套源代码保持 JDK 8 可编译，模式匹配写法只放在注释和文档中，不能直接加入当前 JDK 8 的可执行代码。

### 8. 实际开发中的六条设计原则

#### ① 先判断数据来源，再决定是否需要类型检查

- 来源不可信或类型被擦除：在系统边界进行显式校验。
- 类型已经由接口和编译器保证：不要重复添加无意义的检查。

#### ② 不要直接强转外部 Object

```java
// 不推荐：把类型问题推迟到运行时异常。
// String value = (String) rawValue;

// 推荐：先检查，再转换。
if (rawValue instanceof String) {
    String value = (String) rawValue;
    // 使用 value
}
```

#### ③ 类型正确后，还要校验业务规则

`Integer` 类型正确，不代表库存可以为负数；`String` 类型正确，不代表订单号不是空白。类型检查和业务校验应分层表达。

#### ④ 异常信息同时给出期望类型和实际类型

```java
private static String getTypeName(Object value) {
    return value == null ? "null" : value.getClass().getName();
}
```

不要直接对可能为 `null` 的值调用 `getClass()`。涉及敏感数据时，也不要把完整原始内容写入日志。

#### ⑤ 类型明确的内部代码优先使用多态

如果业务类型和扩展点都由自己控制，下面的类型分支可能是设计信号：

```java
if (channel instanceof SmsChannel) {
    // 发送短信
} else if (channel instanceof MailChannel) {
    // 发送邮件
}
```

通常可以改为：

```java
public interface NotificationChannel {
    void send(String message);
}
```

```java
channel.send(message);
```

新增渠道时增加实现类，而不是不断修改类型判断链。

#### ⑥ 不用捕获 ClassCastException 代替正常校验

`ClassCastException` 更适合暴露编程错误或数据契约被破坏。对于可预期的外部类型差异，应明确检查并给出可定位的错误信息，而不是依赖异常驱动正常流程。

## R — Result：学习成果与最终结论

### 1. 形成可复用的类型检查决策顺序

面对一个需要确认类型的值，可以按下面顺序思考：

1. **这个值是否来自可信且类型明确的内部接口？** 如果是，通常不需要重复检查。
2. **目标类型编码时是否确定？** 确定时使用 `instanceof`；动态确定时使用 `Class.isInstance()`。
3. **是否允许子类？** 允许时使用 `instanceof` / `isInstance()`；必须完全相等时才考虑 `getClass()`。
4. **是否只是检查两个类型的关系？** 使用 `isAssignableFrom()`，并注意目标类型在左、来源类型在右。
5. **是否涉及泛型集合？** 检查 `List<?>` 后逐项检查元素，不能假设泛型参数。
6. **转换后是否满足业务约束？** 继续检查空值、空白、范围和格式。
7. **是否正在堆积同类型分支？** 如果类型由自己控制，评估使用多态或策略模式。

### 2. 本次可运行示例验证了什么

运行 `main` 方法后，可以验证：

- `String` 对象同时通过 `String` 和 `Object` 检查。
- `Integer` 对象同时通过 `Integer` 和 `Number` 检查。
- `int[]` 是引用类型，`null` 的检查结果为 `false`。
- 缺省超时配置返回 `3000 ms`。
- `Integer(5000)`、`Long(8000)` 和字符串 `" 12000 "` 都能按规则转换。
- 小数 `1000.5` 被拦截，不会静默转换成 `1000`。
- 合法标签被清理为 `[Java, Redis, MySQL]`。
- 混合列表中的 `Integer` 元素被定位到 `tags[1]`。
- 动态类型检查能够把错误值拦截在返回业务结果之前。
- `instanceof` 接受子类，而 `getClass()` 精确比较不接受子类。

在项目根目录可使用以下命令验证：

```bash
javac -encoding UTF-8 -d out/production/java-basic src/typecheck/InstanceofPracticalExamples.java
java -Dfile.encoding=UTF-8 -cp out/production/java-basic typecheck.InstanceofPracticalExamples
```

Windows 控制台出现中文乱码时，可保留第二个命令中的 `-Dfile.encoding=UTF-8`，并确保终端使用 UTF-8 编码。

### 3. 必须记住的六句话

1. `instanceof` 检查**运行时对象能否作为目标类型使用**，不是比较变量声明或对象内容。
2. `instanceof` 接受子类型，遇到 `null` 返回 `false`；`getClass()` 是精确比较，调用前要处理 `null`。
3. 检查通过后再向下转型；JDK 16+ 优先使用 `instanceof String text` 模式匹配。
4. `instanceof List<?>` 不能证明集合是 `List<String>`，外部集合元素需要逐项校验。
5. 动态目标类型用 `Class.isInstance()`；类型关系用 `isAssignableFrom()`，并注意参数方向。
6. 类型检查用于系统边界和确有必要的向下转型；内部类型分支过多时，应优先考虑多态。

### 4. 面试中的 STAR 表达示例

> **情境：**在处理通用配置和外部集合数据时，值的静态类型是 `Object`，同一数字可能是 `Integer`、`Long` 或 `String`。如果直接强转，不仅会出现 `ClassCastException`，泛型集合中的错误元素还可能延迟到后续业务代码才暴露。
>
> **任务：**我的目标是在 JDK 8 项目中建立一套安全、可定位的类型检查方式，同时明确 `instanceof`、`getClass()` 和动态类型检查的边界，避免过度使用类型分支。
>
> **行动：**我先基于运行时类型梳理了继承、接口、数组和 `null` 的检查规则；随后在配置读取中采用“空值处理、`instanceof` 检查、精确数值转换、业务范围校验”的流程；对 `List<?>` 外部数据逐项检查元素；对运行时才能确定的目标类型使用 `Class.isInstance()` 和 `Class.cast()`；最后补充了 `getClass()` 精确匹配与 `isAssignableFrom()` 类型关系检查的对照，并明确内部扩展优先考虑多态。
>
> **结果：**最终形成了可运行的示例和选型流程。示例能够兼容合法配置形式，拦截小数、非法元素和动态类型错误，并给出包含字段、下标或实际类型的异常信息；同时避免了 `instanceof List<String>` 这类无效检查，也明确了模式匹配需要 JDK 16+，保证当前 JDK 8 示例可以直接编译运行。

### 5. 自测清单

- [ ] 不看资料，解释编译时类型和运行时类型的区别。
- [ ] 说明为什么 `new Dog()` 同时是 `Dog`、`Animal` 和 `Object`。
- [ ] 说明 `null instanceof String` 的结果，以及它与 `nullValue.getClass()` 的区别。
- [ ] 写出一次“先检查、再强转”的 JDK 8 安全向下转型。
- [ ] 解释为什么 `instanceof List<String>` 不合法，以及如何安全校验外部集合。
- [ ] 根据“接受子类”“精确匹配”“动态目标类型”分别选择检查工具。
- [ ] 正确写出 `Number.class.isAssignableFrom(Long.class)` 并解释方向。
- [ ] 说明为什么类型转换成功后仍需要业务校验。
- [ ] 给出 JDK 16+ 的 `instanceof` 模式匹配写法，并说明当前 JDK 8 为什么不能直接编译。
- [ ] 找出一个应该用多态而不是继续增加 `instanceof` 分支的场景。

能够独立回答并写出最小示例，才算完成本轮 `instanceof` 与类型检查的学习闭环。
