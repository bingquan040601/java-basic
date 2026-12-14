# Java 流程控制：条件判断、switch 与空操作（STAR 版）

> 代码基线：JDK 8；箭头风格的 `switch` 单独按 Java 14+ 说明。
>
> 配套代码：[FlowControlPracticalExamples.java](../src/flowcontrol/FlowControlPracticalExamples.java)
>
> 配套示例已使用 JDK 8 编译并运行验证。

## S — Situation：学习背景与问题情境

条件判断用于决定“是否执行”，`switch` 用于根据离散值选择分支。它们常见于：

- 根据年龄、成绩、金额区间完成分类。
- 在下单、支付、发货前检查账号、参数和业务状态。
- 根据星期、订单状态、消息类型执行不同逻辑。
- 对未知输入、非法状态和异常分支做兜底处理。
- 在某些分支中刻意不执行操作，或跳过当前处理。

实际开发中的问题通常不是“不知道 `if` 怎么写”，而是**分支覆盖不完整、条件顺序错误或误以为某个分支不会执行**：

1. 把 Java 条件当成 JS 的 truthy/falsy，写出 `if (count)`。
2. 成绩区间边界不清，或先判断低分阈值，导致高分也进入低等级分支。
3. 在可空字符串上直接调用 `equals()`，或者交换短路条件的顺序，触发空指针。
4. 把相互独立的规则都放进 `else if`，结果只执行第一个命中的规则。
5. 多层嵌套使主流程难以阅读，异常分支反而淹没正常逻辑。
6. 传统 `switch` 忘记 `break`，一个分支执行后继续进入下一个分支。
7. 认为 `default` 能处理 `null`，实际传统 `switch` 会在选择表达式求值时抛出空指针。
8. 多个 `case` 中随意声明变量，因共享作用域而出现重复定义或初始化问题。
9. 把 Java 12、13 的预览语法当成正式特性，或在 JDK 8 项目中直接使用箭头 `switch`。
10. 在 `if`、`while` 后多写一个分号，制造永远执行的空语句、死循环或逻辑错误；用空 `catch` 静默吞掉异常。

因此，本主题的重点是：**先明确业务分支，再选择语法；既验证正常路径，也验证边界、未知值和失败路径。**

## T — Task：学习目标与要解决的问题

完成本主题后，应能够：

- 正确使用 `if`、`else if`、`else`，并解释条件的求值顺序。
- 保证条件表达式返回 `boolean`，正确处理 `null`、边界值和非法值。
- 区分类区间分类、独立规则判断和前置校验，避免滥用 `else if`。
- 使用守卫语句减少嵌套，让正常业务流程保持清晰。
- 掌握传统 `switch` 的匹配、`break`、穿透、`default` 和变量作用域。
- 根据场景选择 `String`、`enum` 等选择器，并处理未知值与 `null`。
- 区分 JDK 8 传统语句和 Java 14+ `switch` 表达式，正确使用 `->`、多值标签与 `yield`。
- 在 `if-else`、`switch`、查表和多态之间做可读性导向的选择。
- 认识空块与空语句的区别，避免多分号和空 `catch` 带来的问题。
- 使用 STAR 法讲清一次流程控制实践及其验证结果。

## A — Action：学习过程、核心知识与代码实践

### 前端转 Java 注意：语法相似，分支规则不完全相同

| 易混点 | Java 规则 | JS 经验容易造成的误判 |
| --- | --- | --- |
| `if (count)` | 编译错误；条件必须是 `boolean`，应写 `count != 0` 等表达式 | 把 `0`、空字符串、`null` 等当成 falsy |
| 字符串比较 | 内容比较使用 `equals()`；`==` 比较引用身份 | 直接套用 JS 字符串的相等比较习惯 |
| `switch` 选择器 | JDK 8 只支持特定整数类型及其包装类、`enum`、`String`，不支持任意对象表达式 | 以为可以像 JS 一样对任意值和任意表达式做 `case` |
| String `switch` | 按字符串内容匹配，区分大小写；选择器为 `null` 会抛出 NPE | JS 的 `switch` 使用严格相等语义；两种语言不能只用同一套经验推断 |
| `case` 标签 | JDK 8 通常要求编译期常量；枚举标签写不带枚举类名的常量名 | 把任意运行期变量都写成 `case value` |
| 分支穿透 | 传统 `case:` 命中后，没有 `break` 会继续执行后续分支 | JS 也有类似穿透，这一点不用强行区分，但两种语言都要重视 |
| 箭头 `switch` | Java 14+ 的分支标签或表达式语法，不是函数声明 | 不要把 `case 1 -> "Monday"` 当成 JS 箭头函数 |
| 空语句 | 单独一个 `;` 就是一条什么都不做的语句，可能改变控制流结构 | 以为分号永远只是可有可无的行尾符 |

例如，Java 必须显式表达“数量不为零”：

```java
int count = 0;

// if (count) { }    // 编译错误：int 不是 boolean
if (count != 0) {
    System.out.println("数量不为 0");
}
```

还要特别注意布尔赋值：`if (flag = true)` 对 `boolean flag` 来说**可以编译**，因为赋值表达式本身也是 `boolean`。它会先把 `flag` 改为 `true`，再进入分支，并不是比较：

```java
boolean flag = false;

if (flag = true) { // 合法但通常是 bug：这里发生赋值
    System.out.println("会执行");
}

if (flag == true) { // 比较写法，但直接写 if (flag) 更简洁
    System.out.println("flag 为 true");
}
```

### 1. if-else if-else：从上到下，只执行第一个命中分支

基本结构：

| 语法 | 执行条件 |
| --- | --- |
| `if (条件) { ... }` | 条件为 `true` 时执行 |
| `else if (条件) { ... }` | 前面条件均为 `false`，且当前条件为 `true` 时执行 |
| `else { ... }` | 前面所有条件均为 `false` 时执行 |

```java
int age = 18;
if (age >= 18) {
    System.out.println("成年人");
} else {
    System.out.println("未成年人");
}
```

执行过程有三个关键点：

1. 条件从上到下依次求值。
2. 命中一个分支并执行后，整串 `if-else` 结束，不再判断后面的条件。
3. `else if` 和 `else` 都不能脱离前面的 `if` 单独存在。

局部变量在使用前必须被明确赋值。下面的 `grade` 在每个分支都有赋值，因此最后可以读取：

```java
int score = 85;
char grade;

if (score >= 90) {
    grade = 'A';
} else if (score >= 80) {
    grade = 'B';
} else if (score >= 60) {
    grade = 'C';
} else {
    grade = 'D';
}

System.out.println("成绩等级：" + grade); // B
```

如果删除最后的 `else`，而又没有别的赋值路径，编译器可能无法保证 `grade` 已初始化。这不是运行时“自动给字符默认值”；**局部变量没有字段那样的自动默认值**。

### 2. 条件本身：boolean、null 与短路保护

#### 条件必须是 boolean

```java
int count = 0;
if (count == 0) {
    // 合法
}

// if (1) { }              // 编译错误
// if ("text") { }         // 编译错误
// if (1 < count < 10) { } // 编译错误，Java 不支持链式比较

if (1 < count && count < 10) {
    // 两个 boolean 条件用 && 连接
}
```

#### 字符串状态判断要避免空指针

```java
String accountStatus = null;

// 不推荐：accountStatus.equals("ACTIVE") 会抛出 NullPointerException
if ("ACTIVE".equals(accountStatus)) {
    System.out.println("账号正常");
} else {
    System.out.println("账号不可用");
}
```

`"ACTIVE".equals(accountStatus)` 在参数为 `null` 时返回 `false`，适合“只有 ACTIVE 才放行”的场景。若需要比较两个都可空的值，可以使用 `Objects.equals(first, second)`；但 `Objects.equals(null, null)` 为 `true`，不一定符合权限和状态校验的“未知即拒绝”要求。

#### 利用 && 短路保护后续判断

```java
String nickname = null;
boolean valid = nickname != null && nickname.length() >= 3;
```

先判断 `nickname != null`，左侧为 `false` 时不会调用右侧的 `length()`。交换顺序就可能空指针。

包装类型 `Boolean` 还可能自动拆箱：

```java
Boolean enabled = null;

// if (enabled) { } // 运行时 NullPointerException：null 无法拆箱为 boolean

if (Boolean.TRUE.equals(enabled)) {
    // null 和其他值都不会进入；前提是业务明确把 null 当作“不启用”
}
```

不要用一种 null 处理技巧覆盖所有业务：有时 `null` 代表关闭，有时代表数据缺失，后者应该显式报错或拒绝，而不是静默当成 `false`。

### 3. 区间分类：先校验范围，再按正确顺序判断

成绩分级看似最简单，却能同时暴露**非法值、边界值和条件顺序**三类问题。

配套示例采用以下规则：

| 成绩范围 | 等级 |
| --- | --- |
| 90～100 | A |
| 80～89 | B |
| 60～79 | C |
| 0～59 | D |
| 小于 0 或大于 100 | 非法输入 |

```java
private static char gradeFor(int score) {
    if (score < 0 || score > 100) {
        throw new IllegalArgumentException("成绩必须在 0-100 之间：" + score);
    }

    if (score >= 90) {
        return 'A';
    } else if (score >= 80) {
        return 'B';
    } else if (score >= 60) {
        return 'C';
    } else {
        return 'D';
    }
}
```

为什么先判断高阈值？以 `95` 为例，它也满足 `score >= 60`。如果把 `score >= 60` 放在最前面，`95` 会直接得到 `C`，后面的高分判断永远不会执行。

也可以从低到高写成 `< 60`、`< 80`、`< 90`，但必须整体调整比较符和顺序，不能只交换两行。

测试区间时，不能只测一个“普通值”：

```text
-1：下界之外，应拒绝
0：最低合法值，应为 D
59 / 60：D 与 C 的边界
79 / 80：C 与 B 的边界
89 / 90：B 与 A 的边界
100：最高合法值，应为 A
101：上界之外，应拒绝
```

#### else if 不等于“所有规则都检查”

区间分类通常互斥，适合 `else if`。但如果业务要求“同时发放满足条件的多种权益”，就不能因为命中第一项而跳过后续项：

```java
if (newCustomer) {
    grantNewCustomerCoupon();
}
if (birthdayMonth) {
    grantBirthdayCoupon();
}
```

这里是两个独立动作，所以使用两个 `if`。是否使用 `else if`，取决于业务规则是否互斥，而不是取决于代码行数。

### 4. 实际开发：用守卫语句处理订单前置校验

订单进入主流程前，通常要检查账号、购买数量、库存等条件。把所有失败情况层层嵌套，会让正常路径越来越深。

配套示例把失败条件写成**守卫语句（guard clause）**：发现问题立即返回，剩余代码只处理正常路径。

```java
private static String validateOrder(String accountStatus, int quantity, int stock) {
    if (!"ACTIVE".equals(accountStatus)) {
        return "校验失败：账号不可用";
    }
    if (quantity <= 0) {
        return "校验失败：购买数量必须大于 0";
    }
    if (stock < 0) {
        return "校验失败：库存数据异常";
    }
    if (quantity > stock) {
        return "校验失败：库存不足";
    }
    return "校验通过：可以进入后续下单流程";
}
```

这套写法体现了三个原则：

1. **失败快速退出：**不携带已知错误继续执行后续逻辑。
2. **未知状态默认拒绝：**账号状态为 `null` 或其他值时不会误进入正常流程。
3. **正常路径保持靠左：**减少嵌套后，校验规则可以逐条阅读。

但要注意：**通过 `if (quantity > stock)` 不等于真实库存系统已经安全。**多个请求可能同时读到相同库存，真实扣减还需要数据库原子更新、事务、幂等和并发控制。流程控制只负责当前代码路径，不会自动解决数据竞争。

对应代码：[订单前置校验](../src/flowcontrol/FlowControlPracticalExamples.java)

### 5. 传统 switch：break 决定是否在命中后继续向下执行

JDK 8 的传统形式：

```java
int day = 3;
String dayName;

switch (day) {
    case 1:
        dayName = "Monday";
        break;
    case 2:
        dayName = "Tuesday";
        break;
    case 3:
        dayName = "Wednesday";
        break;
    default:
        dayName = "Unknown";
        break;
}

System.out.println(dayName); // Wednesday
```

基本流程：

1. 先计算 `switch (...)` 中的选择表达式。
2. 找到匹配的 `case` 后，从该标签后的语句开始执行。
3. 没有 `break` 等跳转时，会继续执行后面的标签体，这就是**穿透（fall-through）**。
4. 没有任何 `case` 匹配时才进入 `default`；`default` 不是 `null` 专用分支。

#### JDK 8 支持哪些选择器

| 类别 | 示例 | 说明 |
| --- | --- | --- |
| 特定整数基本类型 | `byte`、`short`、`char`、`int` | 常用于编号、字符和星期 |
| 对应包装类型 | `Byte`、`Short`、`Character`、`Integer` | 会自动拆箱，为 `null` 时可能抛出 NPE |
| 枚举 | `OrderStatus` | 适合封闭的业务状态集合 |
| 字符串 | `String` | Java 7+ 支持，按内容匹配，区分大小写 |

JDK 8 的传统 `switch` 不支持 `long`、`boolean`、`float`、`double` 或任意对象。遇到这些类型时，应改用 `if-else`、查表或重新设计状态表达。

#### 忘记 break：意外穿透

```java
switch (day) {
    case 1:
        System.out.println("Monday");
        // 没有 break
    case 2:
        System.out.println("Tuesday");
        break;
    default:
        System.out.println("Unknown");
        break;
}
```

当 `day == 1` 时，会依次输出 `Monday` 和 `Tuesday`。穿透不是从“下一个条件也匹配”开始，而是**不再判断后续 case，直接继续执行语句**。

#### 刻意穿透：多个值共享一段逻辑

```java
String dayType;
switch (day) {
    case 1:
    case 2:
    case 3:
    case 4:
    case 5:
        dayType = "Weekday";
        break;
    case 6:
    case 7:
        dayType = "Weekend";
        break;
    default:
        dayType = "Invalid";
        break;
}
```

这里前面的空 `case` 没有自己的语句，是传统的多值分组方式。建议保留清晰分组和必要注释，避免别人把刻意设计当成漏写 `break`。

#### default：兜住未知值，不要掩盖错误

- `default` 在语法上通常可省略，但业务上应明确未匹配时如何处理。
- 星期编号等外部输入可以返回 `Invalid` 或执行参数校验。
- 权限、安全、支付状态等场景不能默认放行或默认成功。
- 如果新增枚举状态必须人工处理，可以抛出异常或返回明确失败，避免静默跳过。

`default` 可以放在不同位置，但放最后最符合阅读习惯；若放在中间，同样要注意穿透。

#### case 中的变量共享 switch 块作用域

不同 `case` 并不是天然独立的局部作用域。需要临时变量时，可用大括号建立块：

```java
switch (type) {
    case 1: {
        String message = "类型一";
        System.out.println(message);
        break;
    }
    case 2: {
        String message = "类型二";
        System.out.println(message);
        break;
    }
    default:
        break;
}
```

如果分支逻辑已经复杂到需要多个临时变量，通常更好的做法是提取方法，让每个 `case` 只保留一次清晰调用。

#### case 标签必须是合法常量

JDK 8 中，普通 `case` 通常要求编译期常量，且不能重复：

```java
final int ACTIVE = 1; // 编译期常量
int runtimeValue = 2;

switch (type) {
    case ACTIVE:
        break;
    // case runtimeValue: // 编译错误：不是编译期常量
    // case 1:            // 与 ACTIVE 的值重复，也会编译错误
    default:
        break;
}
```

枚举 `case` 使用未限定的常量名，例如 `case PAID:`，不是 `case OrderStatus.PAID:`。

对应代码：[传统 switch 示例](../src/flowcontrol/FlowControlPracticalExamples.java)

### 6. enum switch：订单状态比魔法字符串更安全

订单状态若任意使用 `"paid"`、`"PAID"`、`"已支付"` 等字符串，很容易因为拼写、大小写或协议不一致进入错误分支。业务状态集合稳定时，可以定义枚举：

```java
private enum OrderStatus {
    PENDING_PAYMENT,
    PAID,
    SHIPPED,
    COMPLETED,
    CANCELLED
}
```

然后按状态分发：

```java
private static String actionFor(OrderStatus status) {
    if (status == null) {
        return "拒绝处理：订单状态缺失";
    }

    switch (status) {
        case PENDING_PAYMENT:
            return "等待买家支付";
        case PAID:
            return "通知仓库发货";
        case SHIPPED:
            return "跟踪物流";
        case COMPLETED:
            return "归档订单";
        case CANCELLED:
            return "关闭后续履约流程";
        default:
            throw new IllegalStateException("未处理的订单状态：" + status);
    }
}
```

因为每个分支直接 `return`，所以不需要再写 `break`。保留 `default` 是为了让未来新增但未处理的枚举值显式暴露，而不是让方法意外走到末尾。

但 enum 也不是万能的：

- 外部 JSON、数据库或消息中的原始值仍需转换和校验。
- `Enum.valueOf()` 对未知文本会抛异常，不能把非法输入静默变成某个正常状态。
- 如果每种状态拥有大量不同行为，且状态类型会持续扩展，可以进一步考虑状态对象、策略模式或多态，而不是无限扩大 `switch`。

### 7. null：default 不会接住它

以下代码在 JDK 8 中会抛出 `NullPointerException`：

```java
String status = null;

switch (status) {
    case "PAID":
        System.out.println("已支付");
        break;
    default:
        System.out.println("其他状态");
        break;
}
```

原因是在匹配 `case` 之前，`switch` 就需要对选择器执行内容比较等处理。`default` 只处理“选择器有值，但没有 case 匹配”，不能接住选择器本身的 `null`。

`Integer` 等包装类型作为选择器时，也会因为自动拆箱而在 `null` 上抛出 NPE。因此应在进入 `switch` 前明确处理：

```java
if (status == null) {
    return "状态缺失";
}

switch (status) {
    // 非 null 后再匹配
}
```

这里展示的仍是 JDK 8 / 经典 `switch` 规则，不要把其他新版本中与模式匹配相关的新能力混入当前基线。

### 8. Java 14+ switch 表达式：直接产生结果

**版本必须说准确：**箭头风格 `switch` 在 Java 12、13 中属于预览特性，Java 14 才正式发布。当前项目的 JDK 8 示例不会编译以下代码。

```java
String dayName = switch (day) {
    case 1 -> "Monday";
    case 2 -> "Tuesday";
    case 3 -> "Wednesday";
    default -> "Unknown";
};
```

多值匹配更简洁：

```java
String dayType = switch (day) {
    case 1, 2, 3, 4, 5 -> "Weekday";
    case 6, 7 -> "Weekend";
    default -> "Invalid";
};
```

箭头分支的主要特点：

1. `switch` 是表达式，可以把结果直接赋值或返回。
2. `case ... ->` 不会像传统 `case:` 那样自动向下穿透，因此通常不需要 `break`。
3. 右侧可以是一个表达式、一个 `throw`，或者一个代码块。
4. 代码块需要产生值时使用 `yield`，不是 `return`。

```java
String message = switch (day) {
    case 6, 7 -> {
        String type = "Weekend";
        yield type + "：休息安排";
    }
    case 1, 2, 3, 4, 5 -> "Weekday：工作安排";
    default -> "Invalid：非法星期";
};
```

`return` 用于退出所在方法，`yield` 用于把当前 `switch` 代码块的值交出来，两者不能混为一谈。

对于 `int`、`String` 这类无法自动穷举所有可能值的选择器，表达式形式通常需要 `default` 或其他能覆盖所有情况的分支，确保每条路径都有结果。传统语句形式则不同：

| 对比项 | 传统 switch 语句 | Java 14+ switch 表达式 |
| --- | --- | --- |
| 主要目的 | 执行不同语句 | 计算并返回一个值 |
| 常见标签 | `case 1:` | `case 1 ->` |
| 穿透 | 没有 `break` 等跳转时会穿透 | 箭头分支不自动穿透 |
| 多值标签 | 多个 `case:` 叠加 | `case 1, 2, 3 ->` |
| 块中给结果 | 给外部变量赋值或使用 `return` | 使用 `yield` |
| 当前项目可用性 | JDK 8 可运行 | JDK 8 不可编译 |

即使使用新语法，也仍要处理选择器的 `null` 和业务上的非法值；简洁不代表自动安全。

### 9. 如何选择 if、switch、查表或多态

| 场景 | 优先考虑 | 原因 |
| --- | --- | --- |
| 范围、上下限、多个条件组合 | `if-else if-else` | 擅长比较、区间和复杂 boolean 条件 |
| 简单二选一赋值 | 三元运算符或简单 `if-else` | 逻辑短且结果清晰 |
| 星期、命令码等少量离散值 | `switch` | 值与分支对应关系直观 |
| 稳定的业务状态集合 | `enum` + `switch` | 避免魔法字符串，便于集中检查状态覆盖 |
| 大量纯“键到值”的映射 | `Map` 等查表方式 | 不必为每个键写重复分支 |
| 不同类型拥有大量可扩展行为 | 多态、策略等设计 | 避免巨型分支和重复类型判断 |
| 参数或权限的前置失败检查 | 守卫语句 | 快速失败，主流程清晰 |

选择原则不是“`switch` 一定比 `if` 高级”，而是：

- 区间和组合条件不要为了用 `switch` 而强行转换。
- 只有两三个简单分支时，清晰的 `if-else` 可能足够。
- 分支中堆积大量业务代码时，先提取有名称的方法。
- 多处重复相同状态分支、每次新增状态都要到处修改时，再评估查表、多态或策略设计。
- 不要用难以阅读的“设计模式”替代本来很简单的条件判断。

### 10. 空操作：空块、空语句和业务上的不处理

Java 没有 Python 的 `pass` 语句。语法上可以使用空块或空语句，但两者含义不同。

#### 空块：明确包含零条语句

```java
if (debugMode) {
    // 当前实现不需要执行操作
}
```

空块能够编译，但不代表应该保留。若整个分支永远没有意义，通常应删除它；若是接口回调、空实现或刻意预留，应通过命名和注释说明原因，不能用“TODO”冒充功能已完成。

用户示例中的分号：

```java
int i = 0;
while (i < 5) {
    ;   // 一条空语句：每次循环都会执行一次“什么都不做”
    i++;
}
```

它不是循环条件后的分号，因此这里的 `i++` 仍会执行，循环可以正常结束。但这个分号没有必要，直接删除更清楚：

```java
while (i < 5) {
    i++;
}
```

#### 空语句：一个孤立分号就可能改变程序结构

**危险一：if 只控制了一条空语句**

```java
if (userIsAdmin);
{
    deleteData(); // 无论条件真假，只要执行到这里都会调用
}
```

上面等价于“条件为真时执行空语句”，随后的大括号只是普通代码块，并不受 `if` 控制。

**危险二：while 的循环体是分号**

```java
int i = 0;
while (i < 5); // 循环体只有空语句
{
    i++;        // 不属于循环体；i < 5 时会一直空转
}
```

这通常造成死循环并持续占用 CPU。即使条件最终会由其他线程改变，空转等待也应有明确的并发设计和资源评估，不能把它当普通“占位”。

**危险三：for 后也误加分号**

```java
for (int i = 0; i < 3; i++);
{
    System.out.println("只在循环结束后执行一次");
}
```

防御方法很简单：

- 始终为 `if`、`for`、`while` 使用清晰的大括号和格式化。
- 看到控制语句行尾直接出现 `;` 时，先确认是不是误写。
- 开启 IDE 的空语句、可疑分号和静态检查提示。
- 不靠“代码能编译”判断控制流正确。

#### 空 catch 不是合法业务兜底

```java
try {
    processOrder();
} catch (Exception e) {
    // 最危险：错误发生了，但调用方和日志系统完全不知道
}
```

异常应根据职责记录、转换、传播或恢复。确实可以忽略的极少数情况，也应缩小异常类型，并写清为什么忽略是安全的，而不是大范围空 `catch`。

如果只是希望“跳过本轮、继续下一轮”，循环中可考虑 `continue`；如果希望“结束当前方法”，使用 `return`。它们有明确控制流含义，不等于通用版 `pass`。

### 11. 开发常见坑速查

| 常见写法或场景 | 问题表现 | 推荐处理 |
| --- | --- | --- |
| `if (count)`、`if (text)` | 编译错误 | 显式写出返回 `boolean` 的比较或判断 |
| `if (flag = true)` | 先赋值再进入分支，条件永远为真 | 直接写 `if (flag)`，并关注 IDE 警告 |
| `status.equals("PAID")` | `status` 为 null 时 NPE | 使用 `"PAID".equals(status)`，或先判空 |
| `text.length() > 0 && text != null` | 左侧先空调用，右侧保护来不及执行 | 改为 `text != null && !text.isEmpty()` |
| `if (Boolean.TRUE == enabled)` 等包装类型判断 | 某些写法和业务处理容易掩盖 null 语义 | 明确 null 是关闭还是异常，再选择拆箱或 null 安全比较 |
| 成绩先判断 `>= 60` 再判断 `>= 90` | 高分提前进入低等级 | 先校验范围，再按高到低或正确改写为低到高 |
| 只测试 `85` 等中间值 | 59/60、89/90 等边界错误未暴露 | 测边界两侧、最小最大值和非法值 |
| 独立规则全用 `else if` | 只执行第一个命中项，其他权益漏发 | 独立动作用独立 `if`，互斥分类才用 `else if` |
| 多层 if 嵌套前置校验 | 主流程深、失败分支难找 | 使用守卫语句并提取有名称的校验方法 |
| 认为库存 if 校验即可防超卖 | 并发请求仍可能同时通过 | 使用数据库原子更新、事务、幂等等机制 |
| 传统 switch 漏写 `break` | 意外执行后续 case | 非刻意分组时补 `break`，并测试执行轨迹 |
| 以为 default 处理 null | 选择器为 null 时先抛 NPE | 进入 switch 前单独处理 null |
| 包装类型作为 switch 选择器 | null 自动拆箱时 NPE | 判空，或明确转换为经过校验的基本值 |
| String switch 忽略大小写与空白 | 外部输入匹配失败或误入 default | 在边界按协议校验和规范化；固定状态优先 enum |
| case 中直接堆变量和长逻辑 | 作用域冲突、可读性差 | 使用块限制作用域，更好的做法是提取方法 |
| JDK 8 使用 `case 1 ->` | 编译失败 | JDK 8 使用传统语法；升级至 Java 14+ 再用正式表达式语法 |
| switch 表达式块里写 `return` 代替 `yield` | 退出方法或不符合表达式求值意图 | 块中给 switch 交值使用 `yield` |
| `if (condition);` | 后续代码不再受条件控制 | 删除多余分号，使用大括号并格式化 |
| `while (condition);` | 空转，可能死循环并占满 CPU | 把真正循环体放入大括号，重新检查条件是否变化 |
| 空 catch | 异常被吞，故障无法定位 | 记录、处理或传播；不要捕获后什么都不做 |

## R — Result：学习成果与最终结论

### 1. 形成可复用的分支设计顺序

拿到一个流程控制需求，可以按以下顺序检查：

1. **业务分支是什么？** 是区间分类、离散状态、独立规则，还是前置校验？
2. **条件是否合法且安全？** 必须得到 `boolean`，先处理 `null`、拆箱和短路顺序。
3. **边界是否写对？** 明确 `>` 与 `>=`、区间端点、非法值以及阈值判断顺序。
4. **分支是否互斥？** 互斥分类用 `else if`，多个独立动作不要被第一个命中项截断。
5. **所有路径是否有结果？** 检查局部变量赋值、方法返回值、`default` 和未知状态。
6. **switch 是否可能穿透或遇到 null？** 明确 `break`、分组意图和选择器校验。
7. **语法版本是否匹配？** JDK 8 使用传统形式，Java 14+ 才使用正式箭头表达式。
8. **失败是否默认安全？** 权限和状态不明时不能默认放行，库存判断也不能代替并发控制。
9. **是否存在多余分号或空 catch？** 能编译不代表逻辑正确，异常更不能静默消失。
10. **是否仍然易读？** 嵌套过深就使用守卫语句、提取方法；状态行为持续扩展时再考虑查表或多态。

### 2. 配套示例验证了什么

运行 `main` 方法后，可以直接观察：

- `age == 18` 时进入成年人分支。
- `90、85、60、59` 分别得到 `A、B、C、D`，`-1` 被明确拒绝。
- 可空账号状态通过常量左侧 `equals` 安全处理，null 昵称利用短路避免空指针。
- 订单校验依次拒绝账号不可用、数量非法和库存不足，合法参数才进入正常路径。
- 传统 switch 能正确返回星期名称，并通过空 `case` 完成工作日、周末分组。
- 故意省略 `break` 时，`day == 1` 的执行轨迹为 `case 1 -> case 2`。
- 星期 `8` 进入 `default`，得到 `Invalid`。
- 枚举订单状态能映射到对应动作，`null` 在进入 switch 前被拒绝。
- String switch 的选择器为 `null` 时抛出 NPE，`default` 不会接住。
- 普通循环不需要分号占位；空块虽然合法，但必须结合业务意图判断是否保留。

在项目根目录执行：

```bash
javac -encoding UTF-8 -d out/production/java-basic src/flowcontrol/FlowControlPracticalExamples.java
java -Dfile.encoding=UTF-8 -cp out/production/java-basic flowcontrol.FlowControlPracticalExamples
```

Windows 控制台出现中文乱码时，可保留 `-Dfile.encoding=UTF-8`，并确保终端使用 UTF-8 编码。

### 3. 必须记住的十句话

1. Java 条件必须是 `boolean`，不能使用 truthy/falsy，也不能写链式比较。
2. `if-else if-else` 从上到下只求值到第一个命中分支，条件顺序就是业务正确性的一部分。
3. 区间判断先明确合法范围，再测试边界两侧；独立规则不要随意改成互斥的 `else if`。
4. null 安全依赖正确的比较方式和短路顺序，包装类型拆箱也要考虑 null。
5. 守卫语句让失败路径快速退出，但条件判断本身不能替代事务和并发控制。
6. 传统 `switch` 没有 `break` 就可能穿透；空 `case` 分组可以刻意利用穿透。
7. `default` 处理未匹配的值，不负责接住 null；String 和包装类型选择器都要先防空指针。
8. enum 适合稳定状态集合，外部输入仍要校验，未知状态不能默认成功或放行。
9. 箭头 switch 是 Java 14 正式特性；表达式块用 `yield` 交值，箭头分支不自动穿透。
10. 空块与空语句都能编译，但控制语句后的多余分号可能改变逻辑，空 catch 会隐藏故障。

### 4. 面试中的 STAR 表达示例

> **情境：**在成绩分级和下单前置校验中，代码需要处理区间边界、非法参数、可空账号状态和库存判断；在订单状态分发中，还要避免传统 switch 漏写 break、null 进入选择器，以及新增状态被静默忽略。直接堆叠 if 或 switch，容易出现高分误判、失败分支嵌套过深和意外穿透。
>
> **任务：**我的目标是基于 JDK 8 建立一套可运行的流程控制示例，覆盖正常路径、边界、非法输入和未知状态，并总结 if、switch 与守卫语句的实际选型原则。
>
> **行动：**我先对成绩做 0～100 的范围校验，再按高阈值到低阈值分级，并用边界值验证；订单校验采用失败立即返回的守卫语句，账号状态使用 null 安全比较且未知状态默认拒绝；星期场景分别演示 break、default、刻意分组和意外穿透，订单状态则改用 enum switch 并保留显式异常兜底；另外验证 String switch 的 null 风险，补充 Java 14 switch 表达式、多分号和空 catch 的注意事项。
>
> **结果：**示例在 JDK 8 下编译运行，验证了 `90/85/60/59` 的分级、非法成绩拒绝、订单四条校验路径，以及 `case 1 -> case 2` 的穿透轨迹和 switch null 异常。最终形成了“先明确分支是否互斥，再检查 null、边界和覆盖完整性，最后处理版本、可读性与失败安全性”的分析流程。

### 5. 自测清单

- [ ] 解释为什么 `if (count)` 在 Java 中不能替代 `if (count != 0)`。
- [ ] 说明 `if (flag = true)` 为什么可能编译，又为什么通常是 bug。
- [ ] 写出 null 安全的字符串状态判断，并解释 `&&` 的条件顺序。
- [ ] 说明 `Boolean enabled = null; if (enabled)` 会发生什么。
- [ ] 将成绩区间写成 `if-else if-else`，并说明为什么阈值顺序不能随意交换。
- [ ] 为 0、59、60、89、90、100 及越界值设计测试用例。
- [ ] 判断“多个优惠同时发放”该用独立 `if` 还是 `else if`。
- [ ] 把多层参数校验重构成守卫语句，并说明它的可读性收益。
- [ ] 解释传统 switch 的穿透，以及什么时候穿透是刻意分组、什么时候是 bug。
- [ ] 说明 JDK 8 switch 支持哪些选择器，为什么 `long` 和任意对象不能直接使用。
- [ ] 解释为什么 `default` 不能处理 null 选择器，以及包装类型为什么会拆箱失败。
- [ ] 写出 enum 订单状态分支，并为未来未处理状态设计显式兜底。
- [ ] 说明 Java 12、13、14 与箭头 switch 的版本关系。
- [ ] 使用 Java 14+ 箭头 switch 写多值匹配，并解释 `yield` 与 `return` 的区别。
- [ ] 解释 `if (condition);`、`while (condition);` 分别会造成什么问题。
- [ ] 说明为什么空 catch 不是可靠的空操作或异常兜底。
- [ ] 面对区间、离散值、大量映射和可扩展行为，分别选择合适的分支设计。

能够独立回答并写出最小示例，才算完成本轮 Java 条件判断与 switch 的学习闭环。
