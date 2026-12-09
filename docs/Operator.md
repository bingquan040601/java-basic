# Java 运算符实战总结（STAR 版）

> 代码基线：JDK 8。
>
> 配套代码：[OperatorPracticalExamples.java](../src/operator/OperatorPracticalExamples.java)
>
> 示例已使用 JDK 8 编译并运行验证。

## S — Situation：学习背景与问题情境

运算符用于计算数值、比较数据、组合条件和选择结果，是变量、流程控制与业务逻辑之间的连接点。订单金额、库存校验、状态判断和权限控制都离不开运算符。

但“符号简单”不代表“结果永远直观”。实际开发中容易出现以下问题：

1. 把整数除法当成浮点除法，得到 `10 / 3 == 3` 后误以为程序出错。
2. 忽略负数取余、整数除零、整数溢出和浮点精度的边界。
3. 混淆字符串拼接与数值加法，得到 `a12`、`3a` 等不符合预期的文本。
4. 在表达式中混淆 `n++` 与 `++n`，或者写出依赖复杂副作用的代码。
5. 使用 `==` 比较字符串内容，或者忽略浮点数不能随意直接比较相等。
6. 把 Java 当成支持 `if (1)`、`1 < x < 10` 的语言，导致编译失败。
7. 不理解 `&&`、`||` 的短路求值，空调用方法或错误依赖右侧副作用。
8. 认为 `+=` 只是简单展开，忽略它包含隐式类型转换，可能隐藏截断和溢出。
9. 混淆逻辑运算与位运算，或者错误假设 `>>`、`>>>` 的结果相同。
10. 为了“简洁”嵌套多个三元表达式，反而降低可读性。

因此，学习运算符不能只背符号表，还需要理解**操作数类型、求值顺序、结果类型、精度边界和代码可读性**。

## T — Task：学习目标与要解决的问题

完成本主题后，应能够：

- 正确使用算术、比较、赋值、逻辑、位和三元运算符。
- 解释整数除法、取余符号、除零和溢出的结果。
- 区分字符串拼接、字符数值加法与普通数值计算。
- 区分前缀与后缀自增自减，并避免复杂表达式中的副作用。
- 正确使用 `==`、`equals()` 和 `Objects.equals()` 比较数据。
- 认识浮点精度、容差比较和 `NaN` 的特殊性。
- 使用 `&&`、`||` 编写合法且具备短路保护的条件。
- 解释复合赋值的隐式转换，以及 `&` 与 `&&` 的区别。
- 完成常见位运算、移位运算和权限位操作。
- 在简洁表达与可读性之间选择三元运算符或 `if-else`。
- 使用 STAR 法讲清一次运算符学习与业务实践。

## A — Action：学习过程、核心知识与代码实践

### 前端转 Java 注意：相同符号不代表相同规则

| 写法或场景 | Java 行为 | JS 经验容易造成的误判 |
| --- | --- | --- |
| `10 / 3` | 两个操作数都是 `int`，结果为 `3` | 以为除法一定得到 `3.333...` |
| `'A' + 1` | `'A'` 是 `char`，参与数值加法，结果为 `66` | 把单引号字符当成 JS 单引号字符串，预期得到 `A1` |
| 字符串 `==` | 比较引用身份，内容比较使用 `equals()`；Java 没有 `===` | 直接套用 JS 字符串的 `==`、`===` 内容比较习惯 |
| `if (1)` | 编译错误，条件必须是 `boolean` | 使用 JS 的 truthy/falsy 规则 |
| `nickname \|\| "匿名"` | Java 的 `\|\|` 两边必须是 `boolean`，结果也是 `boolean` | 以为可以像 JS 一样返回第一个 truthy 操作数 |
| `String n = "5"; n++` | 编译错误，String 不能通过自增自动转成数字 | 依赖 JS 自增时可能发生的隐式数值转换 |

JS 的默认值写法还可能同时处理空字符串，不能只改成 null 判断就当作完全等价：

```java
// 接近 JS 中 nickname || "匿名用户" 对 null 和空字符串的处理意图。
// Java 必须显式写出 boolean 条件，并利用 && 短路避免空调用 isEmpty()。
String displayName = nickname != null && !nickname.isEmpty() ? nickname : "匿名用户";
```

**不必强行区分的地方：**数值变量的 `n++`、`++n`，以及整数取余的非零余数符号规则，在常见示例中与 JS 表现相似。重点应放在 Java 的静态类型和结果类型，而不是把相同语法也误记成不同规则。

### 1. 先建立运算符分类

| 类别 | 常见运算符 | 主要用途 |
| --- | --- | --- |
| 算术运算符 | `+`、`-`、`*`、`/`、`%`、`++`、`--` | 数值计算；`+` 也可拼接字符串 |
| 比较运算符 | `==`、`!=`、`<`、`>`、`<=`、`>=` | 得到 `boolean` 结果 |
| 赋值运算符 | `=`、`+=`、`-=`、`*=`、`/=`、`%=` 等 | 保存计算结果或更新变量 |
| 逻辑运算符 | `&&`、`\|\|`、`!` | 组合或取反布尔条件 |
| 位运算符 | `&`、`\|`、`^`、`~`、`<<`、`>>`、`>>>` | 操作整数二进制位；部分符号也可用于布尔值 |
| 条件运算符 | `条件 ? 值1 : 值2` | 根据条件选择一个表达式结果 |

同一个符号的含义取决于操作数。例如：

- `1 + 2` 是数值加法。
- `"1" + 2` 是字符串拼接。
- `5 & 3` 是整数按位与。
- `true & false` 是布尔非短路与。

### 2. 算术运算符：先确认操作数类型

#### 基本运算

```java
int a = 10;
int b = 3;

System.out.println(a + b); // 13
System.out.println(a - b); // 7
System.out.println(a * b); // 30
System.out.println(a / b); // 3
System.out.println(a % b); // 1

double x = 10.0D;
double y = 3.0D;
System.out.println(x / y); // 3.3333333333333335
```

`/` 不固定代表“数学除法后保留小数”。当两个操作数都是整数时，Java 执行整数除法；如果希望得到小数，需要让至少一个操作数成为浮点数：

```java
System.out.println(10 / 3);       // 3
System.out.println(10 / 3.0);     // 3.3333333333333335
System.out.println((double) 10 / 3); // 3.3333333333333335
```

#### 整数除法向零截断

```java
System.out.println(10 / 3);  // 3
System.out.println(-10 / 3); // -3，不是 -4
```

“向零截断”比“直接去掉小数”更准确，尤其在负数场景中。

#### 取余结果的符号与被除数一致

```java
System.out.println(10 % 3);   // 1
System.out.println(-10 % 3);  // -1
System.out.println(10 % -3);  // 1
```

在未发生除法溢出的情况下，可以用下面的关系理解结果：

```text
(被除数 / 除数) * 除数 + 余数 = 被除数
```

例如 `-10 / 3` 为 `-3`，所以余数为 `-10 - (-3 * 3) = -1`。

#### 整数除零与浮点除零不同

```java
try {
    int result = 10 / 0; // 抛出 ArithmeticException: / by zero
} catch (ArithmeticException e) {
    // 显式处理非法除数
}

System.out.println(1.0 / 0.0); // Infinity
System.out.println(0.0 / 0.0); // NaN
```

不要让正常的业务数据校验依赖异常捕获。执行除法前，应根据业务规则检查除数。

#### 整数运算可能溢出

```java
int value = Integer.MAX_VALUE;
value += 1;
System.out.println(value); // -2147483648
```

Java 普通整数运算不会自动抛出“溢出异常”。需要显式检测时，JDK 8 可使用 `Math.addExact()`、`Math.multiplyExact()` 等方法。

#### boolean 不能参与算术运算

```java
// System.out.println(true + 1); // 编译错误
```

Java 不会像某些语言那样把 `true` 自动转换成 `1`。

对应代码：[OperatorPracticalExamples.java:47](../src/operator/OperatorPracticalExamples.java#L47)

### 3. 字符串拼接、自增与自减：关注求值顺序

#### `+` 既做加法，也做字符串拼接

```java
System.out.println("Hello" + "World"); // HelloWorld
System.out.println("a" + 1 + 2);       // a12
System.out.println(1 + 2 + "a");       // 3a
System.out.println("结果：" + (1 + 2)); // 结果：3
```

同级加法通常从左向右结合：

1. `"a" + 1` 先得到字符串 `"a1"`，再与 `2` 拼接为 `"a12"`。
2. `1 + 2` 先得到整数 `3`，再与 `"a"` 拼接为 `"3a"`。

字符与字符串也不同：

```java
System.out.println('A' + 1);   // 66：char 参与数值加法
System.out.println("A" + 1); // A1：字符串拼接
```

#### 前缀与后缀自增

```java
int n = 5;
System.out.println(++n); // 6
System.out.println(n++); // 6
System.out.println(n);   // 7
```

| 写法 | 作为表达式时返回什么 | 变量最终如何变化 |
| --- | --- | --- |
| `++n` | 加 1 后的新值 | 加 1 |
| `n++` | 加 1 前的旧值 | 加 1 |
| `--n` | 减 1 后的新值 | 减 1 |
| `n--` | 减 1 前的旧值 | 减 1 |

当它们各自独立成一条语句时，对变量本身的效果相同：

```java
int n = 5;
n++;
++n;
System.out.println(n); // 7
```

**实践建议：**不要在复杂表达式中多次修改同一个变量。把自增独立成一行，通常比展示“技巧”更有价值。

### 4. 比较运算符：值、引用、内容与精度

#### 基本类型比较值

```java
int a = 5;
int b = 5;

System.out.println(a == b); // true
System.out.println(a != 3); // true
System.out.println(a > 3);  // true
System.out.println(a <= 5); // true
```

#### 引用类型的 `==` 比较引用是否相同

```java
String first = "hello";
String second = "hello";
String third = new String("hello");

System.out.println(first == second);   // true：字符串字面量复用常量池对象
System.out.println(first == third);    // false：third 是显式创建的新对象
System.out.println(first.equals(third)); // true：比较字符串内容
```

业务结论不是“哪些字符串碰巧可以用 `==`”，而是：

- 比较对象身份时使用 `==`。
- 比较字符串内容时使用 `equals()`。
- 两边都可能为 `null` 时，可以使用 `Objects.equals(first, second)`。
- 已知一边是非 null 常量时，`"ACTIVE".equals(status)` 也能避免对常量调用前的空指针问题。

`Objects.equals(null, null)` 返回 `true`；一个为 `null`、另一个不为 `null` 时返回 `false`。

#### 浮点数不要随意使用 `==` 判断计算结果相等

```java
double calculated = 0.1D + 0.2D;
double expected = 0.3D;

System.out.println(calculated);          // 0.30000000000000004
System.out.println(calculated == expected); // false
```

对误差边界明确的普通计算，可以按业务设置容差：

```java
double tolerance = 1.0e-9D;
boolean close = Math.abs(calculated - expected) < tolerance;
```

容差不是适用于所有场景的万能方案，还要考虑数值规模、累计误差和业务精度。金额等要求精确十进制语义的场景，通常使用 `BigDecimal` 或按最小货币单位保存整数，而不是仅设置一个随意容差。

`NaN` 还有独立规则：

```java
System.out.println(Double.NaN == Double.NaN); // false
System.out.println(Double.isNaN(Double.NaN)); // true
```

#### 字符按数值比较

```java
System.out.println('A' < 'a'); // true：65 < 97
System.out.println('中' > 'A'); // true：20013 > 65
```

更准确地说，`char` 比较的是 UTF-16 代码单元的数值。常见中英文 BMP 字符可以借此观察 Unicode 数值大小，但不要把它推广为所有自然语言的排序规则；本地化文本排序应使用合适的文本比较器。

#### Java 不支持链式比较

```java
int number = 5;
System.out.println(1 < number && number < 10); // true
// System.out.println(1 < number < 10); // 编译错误
```

因为 `1 < number` 先得到 `boolean`，不能继续与 `int` 做 `<` 比较。

对应代码：[OperatorPracticalExamples.java:117](../src/operator/OperatorPracticalExamples.java#L117)

### 5. 赋值运算符：复合赋值包含隐式转换

```java
int value = 10;
value += 5; // 15
value -= 3; // 12
value *= 2; // 24
value /= 4; // 6
value %= 4; // 2

String text = "Hello";
text += " World"; // Hello World
```

常见对应关系：

| 写法 | 简化理解 |
| --- | --- |
| `a += 3` | `a = a + 3` |
| `a -= 3` | `a = a - 3` |
| `a *= 3` | `a = a * 3` |
| `a /= 3` | `a = a / 3` |
| `a %= 3` | `a = a % 3` |

但“简化理解”不等于严格的语言定义。复合赋值会把计算结果隐式转换为左侧变量类型：

```java
byte small = 10;
small += 5; // 合法，大致相当于 small = (byte) (small + 5)
// small = small + 5; // 编译错误：int 不能直接赋值给 byte
```

这也意味着隐式转换可能隐藏问题：

```java
int value = 1;
value += 0.9D;
System.out.println(value); // 1，小数被截断

int overflowed = Integer.MAX_VALUE;
overflowed += 1;
System.out.println(overflowed); // -2147483648，发生溢出
```

**实践原则：**`+=` 很方便，但不会自动保证数值精确、范围安全或业务合法。类型不同或可能溢出时，必须额外检查。

对应代码：[OperatorPracticalExamples.java:169](../src/operator/OperatorPracticalExamples.java#L169)

### 6. 逻辑运算符：短路是求值规则，不只是性能优化

```java
boolean a = true;
boolean b = false;

System.out.println(a && b); // false
System.out.println(a || b); // true
System.out.println(!a);     // false
```

| 运算符 | 结果规则 | 求值特点 |
| --- | --- | --- |
| `&&` | 两边都为 `true` 才为 `true` | 左边为 `false` 时不计算右边 |
| `\|\|` | 至少一边为 `true` 就为 `true` | 左边为 `true` 时不计算右边 |
| `!` | 对布尔值取反 | 单目运算 |

#### 短路会影响变量是否修改

```java
int x = 5;
boolean result = (x > 10) && (++x > 0);
System.out.println(result); // false
System.out.println(x);      // 5，右侧没有执行

int y = 5;
boolean other = (y < 10) || (++y > 0);
System.out.println(other); // true
System.out.println(y);     // 5，右侧没有执行
```

因此，不要把必要业务操作藏在逻辑表达式右侧。短路保护适合“先确认安全，再继续判断”，不适合依赖副作用完成任务。

#### 使用短路避免空指针异常

```java
String nickname = null;
boolean valid = nickname != null && nickname.length() >= 3;
```

`nickname != null` 为 `false` 时，不会执行 `nickname.length()`。如果交换判断顺序，就可能在 null 上调用方法。

#### `&` 与 `&&` 的区别

```java
int z = 5;
boolean result = (z > 10) & (++z > 0);
System.out.println(result); // false
System.out.println(z);      // 6，右侧仍然执行
```

- `&&`、`||`：用于布尔条件，具有短路特性。
- `&`、`|`：用于整数时是位运算；用于布尔值时会计算两边，不短路。
- 普通业务条件通常优先使用 `&&`、`||`；确实需要两边都求值时，更推荐先拆成清晰语句。

#### Java 条件必须是 boolean

```java
// if (0) { }                 // 编译错误
// System.out.println(0 && 5); // 编译错误

int x = 0;
if (x == 0) {
    // 合法：比较表达式的结果为 boolean
}
```

对应代码：[OperatorPracticalExamples.java:209](../src/operator/OperatorPracticalExamples.java#L209)

### 7. 位运算符：操作二进制位，不等同于逻辑条件

`int` 一共有 32 位。为了方便观察，下面的正数只写低 4 位，省略的高位都是 `0`。二进制和十进制一样有位权，只是从右往左依次为 `1、2、4、8……`：

```text
位权：  8 4 2 1
5：     0 1 0 1    因为 4 + 1 = 5
3：     0 0 1 1    因为 2 + 1 = 3
```

`&`、`|`、`^` 会把两个数的对应位上下对齐，再逐列计算：

```text
按位与 &：两位都是 1，结果才是 1
    0101 (5)
&   0011 (3)
------------
    0001 (1)

按位或 |：至少一位是 1，结果就是 1
    0101 (5)
|   0011 (3)
------------
    0111 (7)    4 + 2 + 1 = 7

按位异或 ^：两位不同得 1，相同得 0
    0101 (5)
^   0011 (3)
------------
    0110 (6)    4 + 2 = 6
```

各运算符速查：

| 运算符 | 含义 | 示例结果 |
| --- | --- | --- |
| `&` | 对应位都为 1，结果才为 1 | `5 & 3 == 1`，即 `0001` |
| `\|` | 对应位至少一个为 1，结果就是 1 | `5 \| 3 == 7`，即 `0111` |
| `^` | 对应位不同，结果为 1 | `5 ^ 3 == 6`，即 `0110` |
| `~` | 对所有位取反 | `~5 == -6` |
| `<<` | 左移，右侧补 0 | `5 << 1 == 10` |
| `>>` | 带符号右移，左侧补符号位 | `-5 >> 1 == -3` |
| `>>>` | 无符号右移，左侧补 0 | `-5 >>> 1 == 2147483645` |

`~` 和负数移位必须看完整的 32 位，不能只取反或移动上面展示的低 4 位。Java 使用补码表示整数，以 `-5` 为例（每 8 位分为一组）：

```text
-5        = 11111111 11111111 11111111 11111011
-5 >> 1   = 11111111 11111111 11111111 11111101 = -3
            ↑ 带符号右移：左侧补符号位 1

-5 >>> 1  = 01111111 11111111 11111111 11111101 = 2147483645
            ↑ 无符号右移：左侧固定补 0，原来的负数因此变成正数
```

注意：

- `~n` 对整数可以按 `-n - 1` 理解，例如 `~5 == -6`。
- `>>` 与 `>>>` 对非负整数通常结果相同，对负数差异明显。
- 左移不保证等价于“永远不会溢出的乘法”。
- `int` 的移位距离只使用低 5 位，因此 `5 << 32` 等价于 `5 << 0`，结果为 `5`。
- `long` 的移位距离只使用低 6 位。业务代码应主动保证移位范围，不依赖遮罩规则。

#### 权限位实践

```java
final int read = 1 << 0;   // 1
final int write = 1 << 1;  // 2
final int delete = 1 << 2; // 4

int permissions = read | write; // 组合：读 + 写
boolean canWrite = (permissions & write) != 0; // 检查写权限

permissions |= delete;  // 添加删除权限
permissions &= ~write;  // 移除写权限
permissions ^= read;    // 切换读权限：有则移除，无则添加
```

核心操作：

| 操作 | 写法 |
| --- | --- |
| 添加标志位 | `flags \|= flag` |
| 移除标志位 | `flags &= ~flag` |
| 切换标志位 | `flags ^= flag` |
| 检查单个标志位 | `(flags & flag) != 0` |

权限位适合紧凑编码、协议或底层场景。普通业务如果不需要位压缩，通常优先使用 `Set` 或 `EnumSet`，避免魔法数字和位操作降低可读性。

对应代码：[位运算示例](../src/operator/OperatorPracticalExamples.java#L253)、[权限位示例](../src/operator/OperatorPracticalExamples.java#L297)

### 8. 三元运算符：适合简单选值，不适合堆叠业务分支

语法：

```java
条件 ? 条件为 true 时的值 : 条件为 false 时的值
```

简单场景：

```java
int score = 85;
String result = score >= 60 ? "及格" : "不及格";

int left = 12;
int right = 20;
int maximum = left > right ? left : right;

String nickname = null;
String displayName = nickname != null ? nickname : "匿名用户";
```

三元运算符是一个**表达式**，会产生结果，因此两个分支的结果类型需要满足 Java 的类型规则。它也不保证两个分支都执行，只会计算被选中的分支。

下面的嵌套写法合法：

```java
int age = 25;
String category = age < 40 ? "青年" : (age < 60 ? "中年" : "老年");
```

但多分支场景通常更推荐：

```java
String category;
if (age < 40) {
    category = "青年";
} else if (age < 60) {
    category = "中年";
} else {
    category = "老年";
}
```

**选择原则：**一个简单条件、两个清晰结果，可以使用三元运算符；出现多层嵌套、复杂条件或分支副作用时，优先 `if-else` 或提取方法。

对应代码：[OperatorPracticalExamples.java:328](../src/operator/OperatorPracticalExamples.java#L328)

### 9. 运算符优先级：理解规则，也要主动加括号

常见优先级由高到低可简化为：

| 优先级 | 类别 | 示例 |
| ---: | --- | --- |
| 1 | 后缀 | `x++`、`x--` |
| 2 | 一元运算 | `++x`、`--x`、`+x`、`-x`、`!flag`、`~x` |
| 3 | 乘除余 | `*`、`/`、`%` |
| 4 | 加减与拼接 | `+`、`-` |
| 5 | 移位 | `<<`、`>>`、`>>>` |
| 6 | 关系比较 | `<`、`>`、`<=`、`>=` |
| 7 | 相等比较 | `==`、`!=` |
| 8 | 按位与 | `&` |
| 9 | 按位异或 | `^` |
| 10 | 按位或 | `\|` |
| 11 | 逻辑与 | `&&` |
| 12 | 逻辑或 | `\|\|` |
| 13 | 三元条件 | `?:` |
| 14 | 赋值 | `=`、`+=`、`-=` 等 |

因此：

```java
int result = 1 + 2 * 3; // 7，而不是 9
boolean inRange = 1 < number && number < 10;
```

权限检查中的括号尤其重要：

```java
boolean allowed = (permissions & write) != 0;
```

不要只依赖背诵优先级写复杂表达式。以下括号能让意图更清楚：

```java
System.out.println("结果：" + (1 + 2));
boolean allowed = (permissions & write) != 0;
boolean valid = requestedQuantity > 0 && requestedQuantity <= stock;
```

### 10. 综合实践：订单优惠与库存校验

配套示例组合使用了多种运算符，并用整数“分”保存金额：

```java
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

int stock = 8;
int requestedQuantity = 5;
boolean canFulfill = requestedQuantity > 0 && requestedQuantity <= stock;
int remainingStock = canFulfill ? stock - requestedQuantity : stock;
```

运行结果：

- 商品小计为 `299.70` 元。
- 会员满减为 `20.00` 元，满足免运费条件。
- 最终应付 `279.70` 元。
- 请求数量为 `5`，库存为 `8`，可以出库，剩余库存为 `3`。

这里的设计重点不只是“把所有运算符都用一遍”，还包括：

1. 金额使用整数分，避免直接用 `double` 参与金额累计。
2. 条件使用 `&&`、`||` 明确组合业务规则。
3. 简单选值使用三元运算符，复杂逻辑仍应提取为有名称的方法。
4. 库存判断同时检查正数与上限，不能只判断 `requestedQuantity <= stock`。

对应代码：[OperatorPracticalExamples.java:365](../src/operator/OperatorPracticalExamples.java#L365)

### 11. 开发常见坑速查

| 常见写法或场景 | 容易产生的误解 | 推荐处理 |
| --- | --- | --- |
| `total / count` 计算平均值 | 以为结果自动保留小数 | 明确需要整数、浮点还是精确十进制结果，并检查 `count` 不为 0 |
| `quantity * unitPrice` | 以为只要类型能编译就不会溢出 | 评估最大值，必要时使用更大类型或 `Math.multiplyExact()` |
| `double` 金额计算 | 以为显示两位小数就代表内部精确 | 使用整数分或 `BigDecimal`，明确舍入规则 |
| `value % 2 == -1` 判断负奇数 | 误以为所有奇数余数都是 1 | 使用 `value % 2 != 0` 同时覆盖正负奇数 |
| `"合计：" + a + b` | 以为先算 `a + b` | 写成 `"合计：" + (a + b)` |
| 在复杂表达式里写 `i++ + ++i` | 以为能体现简洁或能力 | 拆开计算和自增，避免依赖读值与修改顺序 |
| `string1 == string2` | 以为是在比较字符串内容 | 内容比较使用 `equals()`，可空时考虑 `Objects.equals()` |
| `0.1 + 0.2 == 0.3` | 以为数学相等就意味着二进制浮点相等 | 按业务选择容差、整数分或 `BigDecimal` |
| `if (count)`、`1 < x < 10` | 照搬其他语言语法 | 显式写出返回 `boolean` 的比较表达式 |
| `text != null && text.length() > 0` | 交换两个条件仍认为一样安全 | 必须先做 null 判断，再利用 `&&` 短路保护 |
| 在 `&&` 右侧调用必要业务方法 | 以为右侧每次都会执行 | 把必要调用独立出来，条件中只保留有意义的判断 |
| `intValue += doubleValue` | 以为结果会变为 double 或自动四舍五入 | 知道结果会隐式转回 int，可能截断；必要时显式处理 |
| `permissions & read != 0` | 以为与 `(permissions & read) != 0` 完全等价 | 为位运算和比较主动加括号，明确优先级 |
| `number >> 1` 代替所有除以 2 | 以为位运算总是更清晰、更安全 | 普通业务优先写 `/ 2`，位移只用于语义明确的场景 |
| 多层嵌套 `?:` | 以为行数少就更易维护 | 多分支改为 `if-else`、查表或提取方法 |

## R — Result：学习成果与最终结论

### 1. 形成可复用的判断顺序

编写运算符表达式时，可以按下面顺序检查：

1. **操作数是什么类型？** 整数、浮点、字符、字符串还是布尔值？
2. **符号在此类型下是什么意思？** `+` 是加法还是拼接，`&` 是位运算还是非短路逻辑与？
3. **结果是什么类型？** 整数除法返回整数，比较运算返回 `boolean`，复合赋值会转回左侧类型。
4. **是否有边界风险？** 除零、负数取余、溢出、精度丢失、`NaN` 和 `null`。
5. **是否依赖求值顺序？** 字符串从左向右拼接，`++n` 与 `n++` 返回值不同，`&&`、`||` 会短路。
6. **比较的是身份还是内容？** 基本值用比较运算符，字符串内容用 `equals()`，可空引用考虑 `Objects.equals()`。
7. **表达式是否易读？** 必要时添加括号、拆分语句，复杂分支使用 `if-else`。

### 2. 本次可运行示例验证了什么

运行 `main` 方法后，可以直接观察：

- `10 / 3` 为 `3`，`-10 / 3` 为 `-3`，`-10 % 3` 为 `-1`。
- 整数除零抛出 `ArithmeticException`，浮点除零可能得到 `Infinity` 或 `NaN`。
- `"a" + 1 + 2` 为 `a12`，`1 + 2 + "a"` 为 `3a`。
- `n++` 返回旧值，`++n` 返回新值；独立成语句时变量都正常加 1。
- `0.1 + 0.2 == 0.3` 为 `false`，指定容差后可以判断近似相等。
- 字符串字面量与 `new String("hello")` 的 `==` 结果不同，但 `equals()` 内容比较为 `true`。
- `byte` 可以使用 `+=`，但 `int value = 1; value += 0.9` 的结果仍为 `1`。
- `Integer.MAX_VALUE += 1` 会溢出为 `Integer.MIN_VALUE`。
- `&&`、`||` 短路时右侧自增不执行，布尔 `&` 的右侧仍执行。
- `>>` 保留符号位，`>>>` 左侧补零；`5 << 32` 实际等价于移动 0 位。
- 位运算可以添加、检查、移除和切换权限位。
- 订单场景计算出 `279.70` 元应付金额，并正确校验库存。

在项目根目录可使用以下命令验证：

```bash
javac -encoding UTF-8 -d out/production/java-basic src/operator/OperatorPracticalExamples.java
java -Dfile.encoding=UTF-8 -cp out/production/java-basic operator.OperatorPracticalExamples
```

Windows 控制台出现中文乱码时，可保留第二个命令中的 `-Dfile.encoding=UTF-8`，并确保终端使用 UTF-8 编码。

### 3. 必须记住的十句话

1. 整数除法向零截断；需要小数时，先明确进行浮点或精确十进制计算。
2. `%` 的结果符号与被除数一致，整数除零会抛出异常。
3. `+` 遇到字符串会执行拼接，同级运算从左向右结合，必要时使用括号。
4. `n++` 返回旧值，`++n` 返回新值；不要在复杂表达式中滥用副作用。
5. 引用类型的 `==` 比较对象身份，字符串内容比较使用 `equals()`。
6. 浮点计算存在二进制精度问题，`NaN == NaN` 也为 `false`。
7. Java 条件必须是 `boolean`，不能写 `if (1)` 或 `1 < x < 10`。
8. `&&`、`||` 会短路，可用于 null 保护，但不要隐藏必要副作用。
9. 复合赋值包含隐式类型转换，不自动避免截断或溢出。
10. 位运算、三元运算符都要服务于可读性；普通业务不必为了“巧妙”而使用它们。

### 4. 面试中的 STAR 表达示例

> **情境：**在订单计算、库存校验和权限判断中，需要同时使用数值计算、条件组合和结果选择。如果只记运算符符号，容易踩到整数除法截断、字符串拼接顺序、浮点精度、引用比较、短路副作用以及复合赋值隐式转换等问题。
>
> **任务：**我的目标是基于 JDK 8 建立一套可直接运行的运算符示例，既覆盖基本语法，也验证实际开发中的边界，并形成可复用的 STAR 学习总结。
>
> **行动：**我按算术、比较、赋值、逻辑、位运算和三元运算符分类编写示例；使用正负数验证除法和取余，分别演示整数与浮点除零；通过拼接顺序、前后缀自增、字符串引用比较、`NaN` 和浮点容差说明类型与求值规则；利用自增是否执行验证短路，通过权限码完成位运算实践；最后以整数分保存订单金额，组合优惠、运费和库存判断，并补充优先级与可读性原则。
>
> **结果：**示例已在 JDK 8 下编译运行，直观验证了整数截断、溢出、浮点误差、短路和移位等关键结果。最终形成了“先看操作数类型，再看结果类型和边界，最后检查求值顺序与可读性”的分析流程，同时明确真实业务不应为了语法技巧牺牲清晰度。

### 5. 自测清单

- [ ] 解释 `10 / 3`、`10 / 3.0` 和 `-10 / 3` 的结果。
- [ ] 不运行代码，写出 `-10 % 3` 与 `10 % -3` 的结果。
- [ ] 说明整数除零与浮点除零的差异。
- [ ] 解释为什么 `"a" + 1 + 2` 和 `1 + 2 + "a"` 的结果不同。
- [ ] 区分表达式中的 `n++` 与 `++n`，以及它们独立成语句时的效果。
- [ ] 说明基本类型与引用类型使用 `==` 时分别比较什么。
- [ ] 解释 `0.1 + 0.2 == 0.3` 为什么为 `false`，以及如何正确检测 `NaN`。
- [ ] 把数学条件 `1 < x < 10` 改写成合法 Java。
- [ ] 解释 `byte value = 10; value += 5;` 为什么能编译。
- [ ] 预测 `int value = 1; value += 0.9;` 的结果，并说明原因。
- [ ] 使用短路写出一个 null 安全的字符串长度判断。
- [ ] 说明 `&` 与 `&&` 在操作数和求值方式上的差异。
- [ ] 计算 `5 & 3`、`5 | 3`、`5 ^ 3` 和 `~5`。
- [ ] 区分 `>>` 与 `>>>`，说明 `5 << 32` 为什么结果为 `5`。
- [ ] 写出权限位的添加、检查、移除和切换表达式。
- [ ] 判断一个条件该使用三元运算符还是 `if-else`，并说明可读性依据。

能够独立回答并写出最小示例，才算完成本轮 Java 运算符的学习闭环。
