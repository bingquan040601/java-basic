# Java 变量与类型转换实战总结（STAR 版）

> 代码基线：JDK 8；JDK 10+ 的 `var` 单独标注。
>
> 配套代码：[VariablePracticalExamples.java](../src/variable/VariablePracticalExamples.java)
>
> 示例已使用 JDK 8 编译并运行验证。

## S — Situation：学习背景与问题情境

变量是 Java 程序保存和传递数据的基本方式。声明订单号、数量、价格、状态、重试次数和用户信息，都离不开变量。看似简单的变量代码，在实际开发中可能引发以下问题：

1. 局部变量只声明、不赋值就使用，导致编译失败。
2. 混淆字段与局部变量，误以为所有变量都会自动获得默认值。
3. 变量命名随意或作用域过大，降低代码可读性。
4. 认为自动类型转换一定无精度损失，导致大整数转换后数值发生变化。
5. 强制类型转换前不检查范围，造成小数截断或整数溢出。
6. 把字符串转数字当成单纯的语法问题，忽略空值、格式和业务边界。
7. 认为 `final List` 中的元素也不能修改，混淆引用不可变与对象不可变。

因此，变量学习不能只停留在“声明一个 `int`”，还需要理解**初始化、作用域、默认值、命名、引用语义和类型转换边界**。

## T — Task：学习目标与要解决的问题

完成本主题后，应能够：

- 正确声明、初始化并使用局部变量，理解确定性赋值规则。
- 区分局部变量、实例字段、静态字段和常量。
- 说明变量作用域以及字段默认值，避免依赖隐式初始值。
- 按 Java 命名规则与团队约定编写清晰代码。
- 理解连续赋值的执行顺序，使用临时变量交换两个值。
- 区分自动类型转换和强制类型转换，识别精度丢失与溢出。
- 安全完成字符串与数字的转换，并补充业务校验。
- 解释基本类型变量与引用变量的差异，以及 `final` 引用的真实含义。
- 使用 STAR 法讲清一次变量与类型转换相关的实践。

## A — Action：学习过程、核心知识与代码实践

### 前端转 Java 注意：变量声明与类型转换

| 易混点 | Java 规则 | 不要直接套用的 JS 经验 |
| --- | --- | --- |
| 变量声明 | `int count = 5;` 后，`count` 的类型固定为 `int` | 不要把 `let count = 5` 后再赋其他类型值的动态类型经验带过来 |
| 未初始化值 | Java 没有 `undefined`；局部变量未确定赋值就读取会直接编译失败 | 不要期待读取未赋值局部变量能得到一个特殊值 |
| `final` 与 `const` | `final` 限制重新赋值；`final List` 仍可能修改列表内容 | 与 JS `const` 对象属性仍可能修改相似，但两者所属语言规则并不完全相同 |
| Java `var` | JDK 10+ 的局部变量类型推断，类型在编译期确定 | 与 JS 的函数作用域、提升等 `var` 规则完全无关 |
| 数字类型 | `byte`、`int`、`long`、`float`、`double` 等类型有不同范围和精度 | 不要只用 JS `Number` 的模型理解 Java 整数溢出与浮点精度 |
| 字符串转整数 | `Integer.parseInt()` 要求整个字符串符合整数格式，失败会抛异常 | JS `parseInt("25px")` 可以得到 `25`，Java 不允许这样读取数字前缀 |

```java
String input = "25px";
// int age = Integer.parseInt(input); // 运行时抛出 NumberFormatException

int age = Integer.parseInt("25"); // 25
// age = "26";                     // 编译错误：不能把 String 赋给 int
```

**可以复用的前端经验：**优先使用有意义的名字、缩小变量作用域、避免无意义重新赋值，这些习惯在 Java 中同样适用。需要建立的新习惯是：先确定类型，再考虑值和转换边界。

### 1. 变量声明与初始化

Java 是静态类型语言，变量的类型在编译时确定。局部变量通常采用“声明时初始化”的方式：

```java
String name = "Alice";
int age = 25;
double pi = 3.14159D;
boolean valid = true;
```

也可以先声明、后赋值：

```java
int score;
score = 90;
System.out.println(score); // 90
```

但局部变量在读取前必须被编译器确认已经赋值：

```java
// int score;
// System.out.println(score); // 编译错误：变量可能尚未初始化
```

这个规则叫作**确定性赋值（Definite Assignment）**。它不仅适用于直接读取，也适用于把变量传给方法、参与计算等场景。

对应代码：[VariablePracticalExamples.java:40-82](../src/variable/VariablePracticalExamples.java#L40-L82)

### 2. 常见变量类别

| 类别 | 声明位置或修饰符 | 是否有默认零值 | 典型用途 |
| --- | --- | ---: | --- |
| 局部变量 | 方法、构造器或代码块内部 | 否 | 保存当前计算过程的临时数据 |
| 方法参数 | 方法声明的参数列表 | 调用时必须传入 | 接收调用方数据 |
| 实例字段 | 类内部、非 `static` | 是 | 保存每个对象自己的状态 |
| 静态字段 | 类内部、使用 `static` | 是 | 保存类级别的共享状态 |
| 常量字段 | 通常是 `static final` | 必须按规则初始化 | 保存固定配置或固定值 |

#### 字段的默认值

| 字段类型 | 默认值 |
| --- | --- |
| `byte`、`short`、`int`、`long` | 对应整数 `0` |
| `float`、`double` | `0.0` |
| `char` | `'\u0000'`，数值为 `0` |
| `boolean` | `false` |
| 引用类型 | `null` |

```java
public class Counter {
    private int count;       // 默认 0
    private boolean enabled; // 默认 false
    private String name;     // 默认 null
}
```

局部变量没有这套默认初始化规则：

```java
public void printCount() {
    // int count;
    // System.out.println(count); // 编译错误
}
```

**实践建议：**即使字段有默认值，也应显式初始化重要业务状态，让代码意图清晰。例如 `private int retryCount = 0;` 比依赖读者记住默认规则更直观。

对应代码：[VariablePracticalExamples.java:86-103](../src/variable/VariablePracticalExamples.java#L86-L103)

### 3. 变量作用域：声明位置决定可使用范围

```java
int payableAmount = 100;
boolean paid = true;

if (paid) {
    int discount = 10;
    payableAmount = payableAmount - discount;
    System.out.println(discount); // 合法
}

// System.out.println(discount); // 编译错误：已超出 discount 的作用域
System.out.println(payableAmount);
```

作用域的基本原则：

- 变量从声明位置开始可用，不能在声明前使用局部变量。
- 代码块内声明的局部变量通常只在当前代码块及其嵌套代码块内有效。
- 内部代码块可以访问外部仍然有效的变量。
- 同名变量可能产生遮蔽（shadowing），实际开发应避免无意义的重名。

**实践建议：**把变量声明在离首次使用较近、且满足需求的最小作用域中。不要为了少写几行声明，把所有变量都提升为字段。

### 4. final：只能赋值一次，不等于对象不可变

#### final 局部变量

```java
final int maxRetryCount;
maxRetryCount = 3;
// maxRetryCount = 4; // 编译错误
```

`final` 变量可以先声明再赋值，但只能被赋值一次。

#### 常量字段

```java
private static final int MAX_RETRY_COUNT = 3;
private static final double PI = 3.1415926D;
```

固定且共享的值通常使用 `static final`，并采用全大写、下划线分隔的命名方式。

#### final 引用变量

```java
final List<String> tags = new ArrayList<>();
tags.add("Java"); // 合法：修改对象内容
// tags = new ArrayList<>(); // 编译错误：不能改变引用指向
```

要准确区分：

- `final` 引用变量：引用不能再指向另一个对象。
- 不可变对象：对象自身状态不能修改。
- `final` 不会让 `ArrayList` 自动变成不可变集合。

对应代码：[VariablePracticalExamples.java:249-272](../src/variable/VariablePracticalExamples.java#L249-L272)

### 5. 变量命名规则与命名规范

命名**规则**决定能否编译，命名**规范**决定代码是否易读、是否符合团队习惯。

#### 基础语法规则

学习阶段可以先掌握以下规则：

1. 标识符不能以数字开头。
2. 不能包含空格、连字符等普通特殊字符。
3. 不能使用 Java 关键字。
4. 区分大小写，`userName` 与 `username` 是不同标识符。
5. 常见标识符由字母、数字、下划线和美元符号组成。

```java
String userName = "张三";
int value2 = 10;
int _age = 25;       // 语法可以，但业务命名不推荐这种风格
int $count = 3;      // 语法可以，普通业务代码通常不使用 $
```

```java
// int 2value = 10;       // 编译错误：数字开头
// String user-name = "a"; // 编译错误：包含连字符
// int class = 5;         // 编译错误：class 是关键字
```

补充两个版本与语言细节：

- Java 标识符实际上支持许多 Unicode 字母和货币符号，并不只限于 ASCII 字母；业务代码仍应优先使用清晰的英文命名。
- 单独的下划线 `_` 从 JDK 9 起不能作为标识符；不要把它用作普通变量名。
- `true`、`false` 和 `null` 是保留字面量，也不能作为变量名。

#### Java 命名规范

| 代码元素 | 推荐规范 | 示例 |
| --- | --- | --- |
| 局部变量、方法参数 | 小驼峰，使用有意义的名词 | `userName`、`totalCount` |
| 方法名 | 小驼峰，常用动词或动词短语 | `getAge()`、`calculateTotal()` |
| 常量字段 | 全大写，下划线分隔 | `MAX_SIZE`、`DEFAULT_TIMEOUT` |
| 类名、接口名 | 大驼峰 | `UserInfo`、`DataModel`、`Runnable` |
| 包名 | 全小写，点分隔 | `com.example.util` |
| 布尔变量 | 能表达判断含义 | `isValid`、`enabled`、`hasPermission` |

**不推荐：**使用 `a`、`b`、`temp` 承担长期业务含义。短名称只适合非常短的作用域或明确的临时交换场景。

### 6. 多重声明、连续赋值与交换变量

#### 多重声明

```java
int a = 1, b = 2, c = 3;
```

语法合法，但业务代码通常更推荐每行声明一个变量：

```java
int first = 1;
int second = 2;
int third = 3;
```

这样更方便添加注释、阅读和修改。

#### 连续赋值

```java
int first;
int second;
int third;
first = second = third = 0;
```

赋值表达式具有值，并且从右向左结合，上述代码可以理解为：

```java
third = 0;
second = third;
first = second;
```

它不是“三个变量在同一时刻原子赋值”，只是普通的连续赋值表达式。代码过长时，分开写通常更清晰。

#### 使用临时变量交换

```java
int left = 10;
int right = 20;

int temporary = left;
left = right;
right = temporary;
```

结果：`left = 20`，`right = 10`。临时变量保存了 `left` 被覆盖之前的值。

对应代码：[VariablePracticalExamples.java:107-132](../src/variable/VariablePracticalExamples.java#L107-L132)

### 7. 基本类型自动转换：不要简单理解成“绝对无损”

常见的拓宽转换包括：

```java
byte byteValue = 10;
short shortValue = byteValue;
int intValue = shortValue;
long longValue = intValue;
double doubleValue = longValue;
```

以及：

```java
char letter = 'A';
int code = letter; // 65
```

“自动转换”描述的是**不需要显式强制转换语法**，并不保证所有数值都能无损表示。

#### int 转 float 可能丢失精度

```java
int original = 16_777_217;
float converted = original;

System.out.println(original);       // 16777217
System.out.println(converted);      // 1.6777216E7
System.out.println((int) converted); // 16777216
```

`float` 的尾数精度有限，不能精确表示所有 `int`。类似地：

- `int` 或 `long` 转 `float` 可能损失整数精度。
- `long` 转 `double` 也可能损失整数精度。

因此，不能简单背诵“`byte -> short -> int -> long -> float -> double` 永远无损”。更准确的判断依据是**目标类型能否精确表示原始值**。

#### char、byte、short 不是简单的大小排列

```java
byte byteValue = 1;
char letter = 'A';

// char value = byteValue; // 编译错误
// short value = letter;   // 编译错误
```

`char` 是无符号 16 位 UTF-16 代码单元，`byte`、`short` 是有符号整数，它们不能仅凭位数大小直接互相自动转换。

对应代码：[VariablePracticalExamples.java:136-186](../src/variable/VariablePracticalExamples.java#L136-L186)

### 8. 强制类型转换：小数截断与整数溢出

#### double 转 int 会截断小数部分

```java
double decimal = 3.9D;
int result = (int) decimal;

System.out.println(result);          // 3
System.out.println(Math.round(decimal)); // 4
```

强制转换不是四舍五入，而是向零方向丢弃小数部分。例如 `(int) -3.9` 的结果是 `-3`。

#### long 转 int 可能溢出

```java
long original = 3_000_000_000L;
int converted = (int) original;

System.out.println(converted); // -1294967296
```

原值超过 `int` 范围，直接强转不会自动给出“最接近的值”，而可能得到完全不符合业务预期的结果。

JDK 8 可以使用精确转换：

```java
try {
    int result = Math.toIntExact(3_000_000_000L);
} catch (ArithmeticException e) {
    // 值超出 int 范围，显式处理错误
}
```

**实践原则：**跨系统传输 ID、时间戳、金额和数量时，先确认双方类型范围；不要为了让编译通过而随意添加强制转换。

### 9. 字符串与数字转换：格式校验和业务校验缺一不可

#### 字符串转数字

```java
String ageText = "25";
int age = Integer.parseInt(ageText);
```

如果文本不是合法整数，`parseInt()` 会抛出 `NumberFormatException`。

#### 数字转字符串

```java
String ageText = String.valueOf(25);
String priceText = String.valueOf(3.14D);
```

#### 实际开发中的年龄解析

```java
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
        age = Integer.parseInt(text);
    } catch (NumberFormatException e) {
        throw new IllegalArgumentException("年龄必须是整数", e);
    }

    if (age < 0 || age > 150) {
        throw new IllegalArgumentException("年龄超出合法范围");
    }
    return age;
}
```

处理顺序：

1. 检查 `null`。
2. 使用 `trim()` 清理首尾空白，再检查空白字符串。
3. 使用 `Integer.parseInt()` 校验数字格式。
4. 转换成功后，检查年龄业务范围。

完整实现和异常信息：[VariablePracticalExamples.java:190-245](../src/variable/VariablePracticalExamples.java#L190-L245)

**核心结论：**

> `25.5` 是类型格式问题，`200` 是业务边界问题；能够成功转换成 `int`，不代表值一定合法。

### 10. 基本类型变量与引用变量

#### 基本类型变量

```java
int first = 10;
int second = first;
second = 20;

System.out.println(first);  // 10
System.out.println(second); // 20
```

`second = first` 把 `first` 的整数值复制给 `second`，之后修改 `second` 不会修改 `first`。

#### 引用变量

```java
String first = new String("Java");
String second = first;

System.out.println(first == second); // true：两个引用指向同一对象

second = new String("Python");
System.out.println(first);  // Java
System.out.println(second); // Python
```

`second = first` 复制的是对象引用，因此最初两个变量指向同一对象。之后让 `second` 指向新对象，不会改变 `first` 的指向。

需要区分：

- 引用变量保存对对象的引用。
- 引用赋值不会自动复制出一个全新的对象。
- 修改引用指向与修改对象内部状态是两件事。
- `==` 比较引用是否相同；字符串等内容比较通常使用 `equals()`。

不要机械地背“基本类型一定在栈上、对象一定在堆上”。对业务编码而言，优先掌握值复制、引用复制和对象状态变化即可；具体存储位置还受 JVM 实现与优化影响。

### 11. JDK 8 的 effectively final 与 JDK 10+ 的 var

#### Lambda 使用局部变量

JDK 8 的 Lambda 或匿名内部类访问外部局部变量时，该变量必须是 `final` 或**事实上 final（effectively final）**：

```java
int base = 10;
Runnable task = () -> System.out.println(base);
```

`base` 没有显式写 `final`，但初始化后没有再被修改，因此是 effectively final。如果在 Lambda 创建后又执行 `base = 20`，通常就会导致 Lambda 捕获处编译错误。

#### var 只是局部变量类型推断

JDK 10+ 可以写：

```java
var userName = "张三"; // 编译器推断为 String
var retryCount = 3;    // 编译器推断为 int
```

但以下写法不合法：

```java
// var value; // 编译错误：没有初始化表达式可供推断
```

`var` 不会把 Java 变成动态类型语言，也不能用于字段、方法参数或返回类型。当前配套代码保持 JDK 8 可编译，`var` 仅作为版本扩展了解。

### 12. 实际开发中的七条变量实践原则

1. **优先在声明时初始化局部变量。**确实需要分支计算时，再使用空白 `final` 或确定性赋值。
2. **使用有意义的名称。**变量名表达业务含义，布尔值表达判断，避免无意义的缩写。
3. **缩小作用域。**不要把只在方法内部使用的数据随意提升为实例字段或静态字段。
4. **谨慎共享可变静态状态。**`static` 不等于常量，多线程环境中的共享修改还需要线程安全设计。
5. **转换前检查精度和范围。**大整数转浮点、长整数转短整数都不能只看能否编译。
6. **金额不要依赖 double 保证精确性。**示例中的 `double` 用于语法演示，真实金额通常使用 `BigDecimal` 或按最小货币单位保存整数，并明确舍入规则。
7. **区分变量不可变与对象不可变。**需要不可变集合时，应使用合适的集合封装或不可变集合实现，而不是只添加 `final`。

## R — Result：学习成果与最终结论

### 1. 形成可复用的变量使用与转换流程

面对一个业务数据，可以按下面顺序处理：

1. **它是什么业务含义？** 先确定清晰名称和适当类型。
2. **它应该在哪个范围有效？** 优先使用最小作用域和局部变量。
3. **它是否立即有值？** 优先声明时初始化，确保局部变量读取前已赋值。
4. **它是否允许重新赋值？** 固定值使用 `final`；共享固定值通常使用 `static final`。
5. **是否需要类型转换？** 判断是自动转换、精确转换还是有风险的强制转换。
6. **是否可能丢精度或溢出？** 大整数转浮点、窄化转换和浮点计算需要重点检查。
7. **数据是否来自外部？** 按空值、格式、业务范围依次校验。
8. **它是值还是对象引用？** 明确复制的是基本值、引用，还是对象内部状态。

### 2. 本次可运行示例验证了什么

运行 `main` 方法后，可以验证：

- 局部变量可以先声明后赋值，`final` 局部变量只能赋值一次。
- 代码块中的 `discount` 不能在代码块外使用。
- 数值字段默认是 `0`，布尔字段默认是 `false`，引用字段默认是 `null`。
- `first = second = third = 0` 最终让三个变量都得到 `0`。
- 临时变量可以把 `left = 10`、`right = 20` 交换为 `20`、`10`。
- `16_777_217` 自动转换为 `float` 后再转回 `int`，结果变成 `16_777_216`。
- `(int) 3.9` 得到 `3`，而 `Math.round(3.9)` 得到 `4`。
- `3_000_000_000L` 直接强转为 `int` 会得到 `-1294967296`，`Math.toIntExact()` 能拦截溢出。
- 年龄文本 `" 25 "` 能被清理并转换为 `25`，`"25.5"` 和 `"200"` 分别因格式和范围被拦截。
- 两个引用变量可以指向同一对象；修改其中一个引用指向不会改变另一个。
- `final List` 不能重新赋值，但仍可以添加元素。

在项目根目录可使用以下命令验证：

```bash
javac -encoding UTF-8 -d out/production/java-basic src/variable/VariablePracticalExamples.java
java -Dfile.encoding=UTF-8 -cp out/production/java-basic variable.VariablePracticalExamples
```

Windows 控制台出现中文乱码时，可保留第二个命令中的 `-Dfile.encoding=UTF-8`，并确保终端使用 UTF-8 编码。

### 3. 必须记住的八句话

1. Java 变量有明确类型，局部变量读取前必须确定赋值。
2. 字段有默认零值，局部变量没有默认值；业务字段仍建议显式初始化。
3. 变量命名要同时满足语法规则和团队规范，优先表达业务含义。
4. 变量应尽量声明在最小有效作用域内，不要随意扩大为共享字段。
5. 自动类型转换不等于绝对无损，`int` 转 `float`、`long` 转 `double` 都可能丢精度。
6. 强制转换可能截断小数或溢出；需要安全边界时，使用精确转换或先检查范围。
7. `final` 引用不能重新指向对象，但对象内容仍可能修改。
8. 字符串成功转成数字只说明格式正确，业务合法性还要单独验证。

### 4. 面试中的 STAR 表达示例

> **情境：**在处理订单配置和用户表单时，代码既包含订单号、数量、状态等不同类型变量，也需要把外部年龄文本转换成整数。简单使用默认值或强制类型转换，容易隐藏未初始化、精度丢失、数值溢出和非法业务值等问题。
>
> **任务：**我的目标是基于 JDK 8 建立一套清晰的变量声明、初始化、命名和类型转换规则，并通过可运行示例验证关键边界。
>
> **行动：**我首先区分了局部变量与字段的初始化规则，补充了最小作用域和 `final` 的使用方式；随后通过连续赋值和临时变量交换演示赋值语义；在类型转换部分，不仅展示了自动转换和强制转换，还使用 `16_777_217` 验证 `float` 精度丢失，使用 `Math.toIntExact()` 拦截 `long` 到 `int` 的溢出；最后按空值、空白、整数格式和年龄范围四层校验外部输入，并区分了 `final` 引用与对象不可变。
>
> **结果：**最终形成了可复用的变量处理流程和配套 STAR 文档。示例能够直观展示默认值、精度丢失、截断、溢出和引用赋值的结果，也明确了自动转换不一定无损、格式正确不等于业务合法，以及真实金额不应依赖 `double` 保证精确性。

### 5. 自测清单

- [ ] 不看资料，写出声明时初始化和先声明后赋值两种方式。
- [ ] 解释为什么未赋值的局部变量不能读取，而实例字段可以读取默认值。
- [ ] 写出 `int`、`boolean`、`char` 和引用字段的默认值。
- [ ] 说明代码块变量的作用域，并举出超出作用域的编译错误。
- [ ] 区分类名、方法名、普通变量和常量的命名规范。
- [ ] 解释 `x = y = z = 0` 的执行顺序。
- [ ] 使用临时变量交换两个整数，并解释为什么需要临时变量。
- [ ] 举例说明自动类型转换为什么也可能丢失精度。
- [ ] 说明 `(int) 3.9`、`Math.round(3.9)` 和 `Math.toIntExact()` 各自解决什么问题。
- [ ] 写出字符串转整数时包含 `null`、空白、格式和范围检查的方法。
- [ ] 解释为什么 `final List` 仍然可以添加元素。
- [ ] 区分引用重新赋值与修改对象内部状态。
- [ ] 说明 JDK 8 的 effectively final 和 JDK 10+ 的 `var` 分别是什么。

能够独立回答并写出最小示例，才算完成本轮变量与类型转换的学习闭环。
