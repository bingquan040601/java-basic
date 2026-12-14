# Java List 接口：顺序集合与业务列表实战（STAR 版）

> 代码基线：JDK 8；`List.of`、`List.copyOf` 等新版本 API 单独标注。
>
> 上级导航：[Java 容器类型概览](Container.md)。
>
> 配套代码：[ListPracticalExamples.java](../src/container/list/ListPracticalExamples.java)
>
> 配套示例已使用 JDK 1.8.0_144 编译并运行验证。

## S — Situation：学习背景与问题情境

`List` 是 Java 业务开发中最常用的容器接口之一。只要数据具有**顺序、位置或重复条目**，就可能用到它：

- 购物车条目、订单列表、订单明细和物流轨迹。
- 后台管理页面的查询结果、导出数据和批量处理任务。
- 操作日志、消息记录、审批步骤和需要保留顺序的配置项。
- 方法返回值、Service 之间传递的 DTO 集合，以及数据库查询结果。

实际开发中的问题通常不是“会不会 `add`”，而是：

1. 把数据库 ID 当成列表索引，直接用 `get(orderId)`。
2. 不知道 `List<Integer>` 的 `remove(1)` 是按索引删，还是按数值删。
3. 在增强 `for` 中直接 `remove`，触发 `ConcurrentModificationException`，或静默漏处理元素。
4. 以为 `Arrays.asList` 返回可随意增删的 `ArrayList`，调用 `add` 后才发现不支持。
5. 把 `subList`、只读包装和防御性副本混为一谈，修改一处却影响另一处。
6. 排序时意外改变调用方原列表，或者比较器没有处理空值与并列值。
7. 对全部数据做内存过滤和分页，数据量一大就产生内存与性能问题。
8. 认为换成 `Vector`、`synchronizedList` 或 `CopyOnWriteArrayList` 就自动解决了全部线程安全问题。
9. 从 JavaScript 数组经验出发，误用 `length`、`list[index]`、负索引或越界返回 `undefined` 等规则。

因此，本主题的重点是：**先理解 List 的顺序和位置语义，再根据修改方式、数据规模、可变性及并发要求选择实现与 API。**

## T — Task：学习目标与要解决的问题

完成本主题后，应能够：

- 解释 `List` 接口的有序、索引、重复元素和可选修改操作语义。
- 使用 `ArrayList` 完成增删改查、遍历、批量条件删除和多字段排序。
- 区分业务主键与列表索引，以及 `remove(int)` 与 `remove(Object)`。
- 正确使用普通循环、增强 `for`、`Iterator` 和 Stream，避免遍历时错误修改结构。
- 根据场景选择 `ArrayList`、`LinkedList`、`CopyOnWriteArrayList` 或不可修改列表。
- 区分数组、定长列表、原列表视图、独立副本和只读快照。
- 实现带参数校验、索引溢出保护和结果隔离的小数据集内存分页。
- 理解 `List` 本身不提供线程安全，以及同步包装和写时复制的适用边界。
- 区分 Java 8、Java 9、Java 10 中常用的列表创建方式。
- 使用 STAR 法讲清一次 `List` 实践、验证结果和生产开发中的取舍。

## A — Action：学习过程、核心知识与代码实践

### 前端转 Java 注意：List 与 JavaScript 数组相似，但不是同一套规则

| 易混点 | Java `List` 规则 | JavaScript 数组经验容易造成的误判 |
| --- | --- | --- |
| 类型声明 | 通常写 `List<Order> orders = new ArrayList<>()`，元素类型受泛型约束 | 一个数组可以随意混放多种类型 |
| 接口与实现 | `List` 是接口，不能 `new List<>()`；`ArrayList` 是常用实现 | 数组字面量直接创建具体数组，没有同样的接口声明习惯 |
| 长度 | 方法调用 `size()` | 使用属性 `.length` |
| 读取元素 | `list.get(i)` | `list[i]` |
| 修改元素 | `list.set(i, value)` | `list[i] = value` |
| 追加元素 | `list.add(value)`，返回值表示集合是否因操作改变 | `push` 的返回值是添加后的数组长度 |
| 越界读取 | 通常抛出 `IndexOutOfBoundsException`，合法索引到 `size() - 1` | 读取不存在的位置通常得到 `undefined` |
| 负索引 | `get(-1)` 不表示最后一项，而是非法索引 | 某些新 API 支持负索引，但不能套用到 Java |
| 稀疏数据 | 不用“跳过索引”制造空洞；是否允许 `null` 取决于实现 | 数组可能存在 empty slot，也可以给很远的位置赋值 |
| 相等性查找 | `contains`、`indexOf` 通常依赖元素的 `equals`；自定义类未重写时可能仍是引用相等 | 不能简单套用 JS 数组方法全是引用比较或全是值比较的经验 |
| 过滤与映射 | `stream().filter(...).map(...)` 需要终端操作，例如 `collect` | `filter`、`map` 直接返回新数组 |
| 数值删除 | `List<Integer>` 同时存在 `remove(int)` 和 `remove(Object)` | 没有这种 Java 方法重载选择问题 |

例如，Java 越界不会被当成一个普通的空值：

```java
List<String> names = new ArrayList<>();
names.add("Alice");

System.out.println(names.get(0)); // Alice
// names.get(1);                  // IndexOutOfBoundsException
// names.get(-1);                 // 不是最后一项，而是非法索引
```

`final List<String>` 或 Java 10 的 `var` 也不会把列表变成不可修改对象。`final` 只限制变量不能重新指向另一个列表，和 JS `const` 绑定数组变量时“引用固定、内容仍可能修改”在这一点上相似。

### 1. List 接口：有序不等于已经排序

`List<E>` 位于 `java.util`，继承自 `Collection<E>`，核心特征是：

- **有 encounter order：**可以按照元素进入列表后的位置访问和遍历。
- **支持位置操作：**通过 `get`、`set`、`add(index, element)` 等 API 使用索引。
- **通常允许重复：**同一个值可以出现多次，`indexOf` 与 `lastIndexOf` 会找到不同位置。
- **有序不等于排序：**添加 `3、1、2` 后不会自动变成 `1、2、3`，排序需要显式执行。
- **修改能力是可选的：**定长列表、只读包装等实现可能对 `add`、`remove` 抛出 `UnsupportedOperationException`。
- **null 由具体实现决定：**`ArrayList` 可以存 `null`，Java 9 的 `List.of` 则不允许。

常见声明方式：

```java
List<Order> orders = new ArrayList<>();
```

左侧面向接口，便于调用方只依赖 `List` 能力；右侧选择具体实现。不要为了“面向接口”而在确实需要 `ArrayList` 特有 API 时仍强行隐藏必要信息，但普通增删改查通常不需要暴露实现类型。

还要注意：Java 数组和 `List` 是不同结构：

| 对比项 | Java 数组 | `List` |
| --- | --- | --- |
| 长度 | 创建后固定 | 是否可增长取决于实现；`ArrayList` 可增长 |
| 元素类型 | 可存基本类型，如 `int[]` | 泛型必须是引用类型，如 `List<Integer>` |
| 长度 API | `array.length` | `list.size()` |
| 元素访问 | `array[i]` | `list.get(i)`、`list.set(i, value)` |
| 常用工具 | `Arrays` | `Collections`、列表自身 API、Stream |

`List<int>` 不合法，应使用 `List<Integer>`。`int` 与 `Integer` 之间可以自动装箱、拆箱，但拆箱对象为 `null` 时会抛出 `NullPointerException`。

### 2. 基础 CRUD：先分清索引操作与值操作

配套示例用购物车条目演示以下 API：

| API | 作用 | 需要记住的返回值或边界 |
| --- | --- | --- |
| `add(element)` | 通常追加到末尾 | 返回 `boolean`，表示集合是否因调用改变 |
| `add(index, element)` | 插入指定位置 | 索引可为 `0 ～ size()`；原位置及后续元素后移 |
| `addAll(collection)` | 按来源集合的遍历顺序批量追加 | 返回 `boolean`，表示列表是否因调用改变 |
| `get(index)` | 读取元素 | 合法索引为 `0 ～ size() - 1` |
| `set(index, element)` | 替换元素 | 返回被替换的旧元素，不改变列表长度 |
| `remove(index)` | 按索引删除 | 返回被删除的元素 |
| `remove(Object)` | 按值删除第一个匹配项 | 返回 `boolean`；不会一次删除所有重复值 |
| `indexOf(element)` | 查找第一个匹配位置 | 找不到返回 `-1`，不能当成合法索引继续使用 |
| `lastIndexOf(element)` | 查找最后一个匹配位置 | 找不到返回 `-1` |
| `contains(element)` | 判断是否存在 | 通常依赖 `equals`，时间复杂度由实现决定 |
| `size()` / `isEmpty()` | 获取大小 / 判断是否为空 | 空列表不等于 `null` |
| `clear()` | 删除全部元素 | 对不支持修改的列表可能抛异常 |

示例中的关键过程：

```java
List<String> cartSkus = new ArrayList<>();
cartSkus.add("SKU-1001");
cartSkus.add("SKU-1002");
cartSkus.add("SKU-1001");       // 重复元素合法
cartSkus.add(1, "SKU-GIFT");   // 插入索引 1

String first = cartSkus.get(0);
String oldValue = cartSkus.set(1, "SKU-1003");
boolean removed = cartSkus.remove("SKU-1002");
String removedFirst = cartSkus.remove(0);
```

这里 List 只是允许重复，**不代表业务一定要去重或一定要保留重复**。真实购物车可能按 SKU 合并数量；物流轨迹则可能保留每次状态变化。是否去重应由业务语义决定，而不是由容器默认行为决定。

#### addAll 与 Collections.frequency

`addAll` 是集合自身的批量添加方法，`Collections.frequency` 则是 `java.util.Collections` 提供的统计工具：

```java
List<Integer> numbers = new ArrayList<>(Arrays.asList(1, 2, 3));
numbers.addAll(Arrays.asList(2, 4));
System.out.println(numbers); // [1, 2, 3, 2, 4]

int count = Collections.frequency(numbers, 2);
System.out.println(count);   // 2
```

`frequency` 按元素相等性统计，通常需要遍历整个列表，时间复杂度为 O(n)，并不是列表自动维护的计数器。如果业务需要高频按值统计，应考虑在数据写入时维护计数、使用合适的数据结构，或在数据库中聚合。

#### 空列表没有最后一项

空列表的 `size() - 1` 为 `-1`，不能直接用于 `get`。配套示例通过显式空分支处理：

```java
private static <T> T lastOrDefault(List<T> source, T defaultValue) {
    if (source.isEmpty()) {
        return defaultValue;
    }
    return source.get(source.size() - 1);
}
```

`defaultValue` 是否符合业务语义由调用方决定，不能用默认值掩盖本应报错的数据缺失。另需区分“可变的空 `ArrayList`”与 `Collections.emptyList()`：后者不可修改，调用 `add` 会抛出 `UnsupportedOperationException`。

#### List&lt;Integer&gt; 的 remove 重载

```java
List<Integer> quantities = new ArrayList<>(Arrays.asList(10, 20, 30));

quantities.remove(Integer.valueOf(20)); // remove(Object)：删除数值 20
quantities.remove(0);                   // remove(int)：删除索引 0
```

如果写 `quantities.remove(20)`，编译器优先选择更精确的 `remove(int)`，含义是删除索引 20，可能直接抛出索引越界异常。要按值删除时，显式写 `Integer.valueOf(20)` 最清楚。

#### contains 不是自动按业务 ID 比较

`String` 重写了 `equals`，所以字符串列表的 `contains` 按内容判断。自定义 `Order` 类如果没有重写 `equals`，继承自 `Object` 的默认实现主要比较引用身份。即使两个 `Order` 对象的 ID 相同，也不代表 `contains(newOrder)` 会返回 `true`。

是否重写 `equals/hashCode` 要结合实体身份、字段可变性和其他容器的使用统一设计，不能只为了让一次 `contains` 通过就随意重写。

### 3. 实现选择：默认 ArrayList，不靠背口号选 LinkedList

`List` 接口不承诺所有实现具有相同复杂度。常见实现的选择如下：

| 实现 | 底层与典型特征 | 适合场景 | 主要代价或误区 |
| --- | --- | --- | --- |
| `ArrayList` | 动态数组；随机读取通常为 O(1)，末尾添加摊还 O(1) | 查询结果、DTO 列表、绝大多数顺序集合 | 中间插入删除通常需移动元素；按值查找通常 O(n) |
| `LinkedList` | 双向链表；两端操作方便，也实现 `Deque` | 有明确测量依据的特定链表场景 | `get(index)` 通常 O(n)；节点开销更大；“增删多就一定更快”是误区 |
| `CopyOnWriteArrayList` | 写操作时复制底层数组；读取和迭代使用快照 | 读极多、写很少、需要安全遍历的监听器或运行期配置 | 每次写通常 O(n)，不适合大列表高频写；不保证复合业务操作原子性 |
| `Vector` | 老式同步动态数组，单个方法通常带同步 | 维护已有旧代码 | 新代码一般不用它作为默认选择；方法同步不等于业务线程安全 |
| `Collections.synchronizedList(...)` | 对另一个 List 加同步包装 | 明确知道同步边界的简单共享场景 | 遍历、判断后修改等复合操作仍需外部同步 |

对 `LinkedList` 尤其要精确理解：拿到已定位的 `ListIterator` 后，在其当前位置插入或删除可以很高效；但如果每次先按索引找到位置，定位本身仍可能遍历链表。队列和栈需求通常还应评估 `ArrayDeque` 等 `Deque` 实现，而不是只因为“增删多”就选 `LinkedList`。

### 4. 订单查询：业务 ID 不是列表索引

数据库主键 `1003` 只表示业务身份，不表示元素位于 `orders.get(1003)`。小列表中可以线性查找：

```java
private static Order findOrderById(List<Order> orders, long orderId) {
    for (Order order : orders) {
        if (order.getId() == orderId) {
            return order;
        }
    }
    return null;
}
```

调用方必须处理找不到的情况。示例为了让“未找到”直观可见而返回 `null`；真实 API 也可以按统一约定返回 `Optional<Order>`，或抛出明确的业务异常，不能让调用方猜测。

Java 8 Stream 适合对已经加载的小列表进行声明式过滤：

```java
List<Order> paidOrders = orders.stream()
        .filter(order -> order.getStatus() == OrderStatus.PAID)
        .collect(Collectors.toList());
```

`stream()` 不会把 `ArrayList` 变成数据库查询，也不会自动提升大数据搜索速度。过滤结果通过终端操作收集，原 `orders` 不会被这段过滤操作修改。

生产开发还要考虑：

- 大量订单应在数据库按条件查询，并建立合适索引，而不是先查全表再过滤。
- 高频按 ID 查找且数据已经在内存时，可以评估 `Map<Long, Order>`；但需要维护 ID 唯一性和两种结构的一致性。
- `Collectors.toList()` 不承诺结果的具体类型、可修改性、序列化能力或线程安全。确需明确的 `ArrayList` 时，可使用 `Collectors.toCollection(ArrayList::new)`。
- Stream 的简洁不等于所有场景都更好；简单循环在复杂分支、调试和提前返回时可能更直观。

### 5. 条件删除：不要边增强 for 遍历边改原列表

以下写法有风险：

```java
for (String item : items) {
    if (shouldDelete(item)) {
        items.remove(item); // 不推荐：绕过迭代器修改底层列表
    }
}
```

增强 `for` 底层使用迭代器。直接修改列表结构可能触发 `ConcurrentModificationException`。这个异常名虽然包含 Concurrent，**单线程也一样可能发生**。

此外，快速失败检查通常是尽力而为，不能把它当成严格并发保证：某些修改序列可能没有立即抛异常，却跳过元素或留下错误结果。因此，正确做法不是捕获异常后继续，而是换一种安全的修改方式。

#### 方式一：Iterator.remove

```java
Iterator<String> iterator = tasks.iterator();
while (iterator.hasNext()) {
    if ("待清理".equals(iterator.next())) {
        iterator.remove();
    }
}
```

删除必须通过同一个迭代器完成，不要在 `iterator.remove()` 前后再对原列表做额外结构修改。

#### 方式二：Java 8 removeIf

```java
orders.removeIf(order -> order.getStatus() == OrderStatus.CANCELLED);
```

`removeIf` 适合“按条件批量删除”，返回列表是否因此发生变化。但它仍是一次修改操作：定长列表或不可修改列表可能抛出 `UnsupportedOperationException`。

#### 方式三：明确需要索引时倒序删除

```java
for (int i = items.size() - 1; i >= 0; i--) {
    if (shouldDelete(items.get(i))) {
        items.remove(i);
    }
}
```

倒序删除使尚未访问的低索引位置不受后续元素移动影响。正向索引循环删除则容易因为元素左移和 `i++` 而跳过下一项。

| 需求 | 优先方式 |
| --- | --- |
| 只读取每个元素 | 增强 `for` |
| 使用迭代器逐项条件删除 | `Iterator.remove()` |
| Java 8+ 按统一条件批量删除 | `removeIf` |
| 逻辑强依赖索引且确需删除 | 清晰的倒序索引循环 |
| 不修改原列表，只保留匹配项 | Stream `filter` 后收集为新列表 |

### 6. 多字段排序：明确原列表是否允许被修改

Java 8 的 `list.sort(comparator)` 会**直接修改当前列表中的元素顺序**。如果不希望影响调用方，先复制：

```java
List<Order> sorted = new ArrayList<>(source);

sorted.sort(Comparator.comparingInt(Order::getAmountInCents)
        .reversed()
        .thenComparing(Order::getCreatedAt)
        .thenComparingLong(Order::getId));
```

这条比较器链表达：

1. 金额从高到低。
2. 金额相同则创建时间从早到晚。
3. 前两项仍相同则按 ID 从小到大，保证结果有确定的最终顺序。

关键细节：

- `reversed()` 放在金额比较器之后、`thenComparing` 之前，只反转当前金额排序规则；若放在整条链末尾，会反转整条规则。
- 不建议用 `(a, b) -> b - a` 比较整数，极端值相减可能溢出；使用 `comparingInt`、`Integer.compare` 等 API。
- 排序字段可能为 `null` 时，要明确业务顺序，并使用 `Comparator.nullsFirst` / `nullsLast`，或先完成数据校验。
- `List.sort` 是稳定排序：比较器认为相等的元素保留原相对顺序。但跨分页、跨系统仍建议增加唯一 ID 作为最终排序条件。
- Java 8 之前常见 `Collections.sort`；对数组排序则使用 `Arrays.sort`，不要混淆 API。
- `new ArrayList<>(source)` 是浅拷贝：列表结构独立，但其中的 `Order` 对象仍是同一批引用。如果继续修改元素自身字段，两个列表都会看到这些对象变化。

配套整数列表示例还补充了 `Collections.sort`、`reverseOrder` 和 `reverse`：

```java
List<Integer> sorted = new ArrayList<>(numbers);

Collections.sort(sorted);                            // [1, 2, 2, 3, 4]
Collections.sort(sorted, Collections.reverseOrder()); // [4, 3, 2, 2, 1]
Collections.reverse(sorted);                         // [1, 2, 2, 3, 4]
```

这些调用都直接修改 `sorted`，所以示例先复制，原 `numbers` 的顺序不变。`reverse` 只是反转当前顺序，**不是排序操作**；它得到什么结果，完全取决于反转前列表的顺序。

Java 8 也可以使用列表自身的排序 API：

```java
sorted.sort(Comparator.naturalOrder());
sorted.sort(Comparator.reverseOrder());
```

`Collections.sort(sorted, comparator)` 与 `sorted.sort(comparator)` 在这里都能完成排序，选择项目统一、调用清晰的写法即可，不需要对同一列表重复执行两种排序。

示例金额使用整数分避免二进制浮点金额误差。真实系统金额范围可能更大，应按业务选择 `long` 分或 `BigDecimal`，不要照抄示例中的 `int` 范围。

### 7. subList：它是视图，不是自动复制

`subList(fromIndex, toIndex)` 使用左闭右开区间：

```java
List<String> logView = logs.subList(1, 3); // 包含索引 1、2，不包含 3
```

配套示例对视图执行：

```java
logView.clear();
```

结果是原 `logs` 中对应区间也被删除。也就是说，`subList` 返回的是原列表的一个结构联动视图：

- 通过视图 `set`、`clear` 等操作会影响原列表。
- 原列表在视图之外发生结构修改后，再继续使用旧视图可能出现异常或未预期行为。
- 如果要把当前区间交给其他代码独立修改，应写 `new ArrayList<>(source.subList(from, to))`。

#### 小数据集内存分页

配套 `page` 方法遵循以下规则：

- 页码从 `1` 开始，`pageSize >= 1`。
- 拒绝 `null` 数据源和非法参数。
- 使用 `long` 计算 `fromIndex`，避免大页码相乘发生 `int` 溢出。
- 超出数据范围时返回可变空列表，而不是 `null`。
- 非空页通过 `new ArrayList<>(subList(...))` 返回独立副本，修改页结果不影响原列表。

核心计算：

```java
long fromIndex = (long) (pageNumber - 1) * pageSize;
if (fromIndex >= source.size()) {
    return new ArrayList<>();
}

long toIndex = Math.min(fromIndex + pageSize, source.size());
return new ArrayList<>(source.subList((int) fromIndex, (int) toIndex));
```

在确认 `fromIndex < source.size()` 后再转为 `int`，因此不会因为大页码直接截断成一个错误索引。

**这套方法只适合已在内存中的小数据集。**真实订单后台应把过滤、排序、分页下推到数据库，例如 Spring Data 的 `Pageable`、MyBatis 分页或明确的 SQL 分页。先查出百万条记录再 `subList`，既没有减少数据库和内存开销，也可能在分页期间遇到源数据变化。

### 8. Arrays.asList：定长不等于完全不可修改

```java
String[] skuArray = {"SKU-A", "SKU-B"};
List<String> arrayBacked = Arrays.asList(skuArray);

arrayBacked.set(0, "SKU-A1"); // 通常合法，同时修改底层数组
// arrayBacked.add("SKU-C");  // UnsupportedOperationException
```

`Arrays.asList` 返回的列表：

- 长度固定，不支持改变结构大小的 `add`、`remove`。
- 通常支持 `set`，所以不要把它简单称为“不可修改列表”。
- 与底层数组联动，列表 `set` 会反映到数组，数组元素变化也会反映到列表。
- 不是 `java.util.ArrayList`，即使它所在的内部类名字中也可能出现 ArrayList。

需要自由增删时：

```java
List<String> independent = new ArrayList<>(arrayBacked);
independent.add("SKU-C");
```

这里独立的是**列表结构和元素引用槽位**，元素对象本身仍是浅拷贝关系。

`List` 转对象数组：

```java
String[] converted = independent.toArray(new String[0]);
```

#### 基本类型数组不会自动逐项装箱

```java
int[] values = {1, 2, 3};
List<int[]> result = Arrays.asList(values);
System.out.println(result.size()); // 1
```

整个 `int[]` 被当成一个元素，因为泛型参数可以是引用类型 `int[]`，但整个基本类型数组不会自动变成 `Integer[]`。需要 `List<Integer>` 时逐项添加：

```java
List<Integer> numbers = new ArrayList<>();
for (int value : values) {
    numbers.add(value); // 自动装箱
}
```

### 9. 只读视图、防御性快照与新版本不可变 List

这些创建方式的语义不能只看变量类型都是 `List`：

| 创建方式 | 版本 | 能否通过返回引用增删 | 与原结构联动 | null 与注意事项 |
| --- | --- | --- | --- | --- |
| `new ArrayList<>(source)` | 早期版本即可 | 可以 | 列表结构不联动 | 浅拷贝，元素对象仍共享 |
| `Arrays.asList(array)` | 早期版本即可 | 不能增删，通常可 `set` | 与数组联动 | 定长不等于不可修改 |
| `Collections.unmodifiableList(source)` | 早期版本即可 | 不可以 | 是，属于只读视图 | 持有原列表的其他引用仍可修改 |
| `Collections.unmodifiableList(new ArrayList<>(source))` | JDK 8 常用 | 不可以 | 结构不联动，是防御性快照 | 仍是浅拷贝，不深度冻结元素 |
| `List.of(...)` | Java 9+ | 不可以 | 不是原可变列表的只读视图 | 不允许 `null` 元素 |
| `List.copyOf(source)` | Java 10+ | 不可以 | 不受源列表后续修改影响 | 不允许 `null` 元素；浅拷贝语义 |

JDK 8 的只读视图：

```java
List<String> internal = new ArrayList<>(Arrays.asList("ROLE_USER", "ROLE_ORDER"));
List<String> readOnlyView = Collections.unmodifiableList(internal);

internal.add("ROLE_PAY");
System.out.println(readOnlyView); // 能看到 ROLE_PAY
```

它只阻止调用方通过 `readOnlyView` 修改，不能阻止 `internal` 修改。需要与原列表结构隔离时：

```java
private static List<String> readOnlySnapshot(List<String> source) {
    return Collections.unmodifiableList(new ArrayList<>(source));
}
```

即使这样，如果元素是可变对象，调用方仍可能修改元素内部字段。“列表不可修改”不等于“图中所有对象都深度不可变”。

当前示例保持 JDK 8 可编译，因此没有把 `List.of`、`List.copyOf` 写进主代码。升级项目 JDK 后可以使用它们，但也要检查业务是否依赖 `null`、是否仍需要修改结果。

### 10. Service / API 边界：不要无意暴露内部可变状态

常见风险：

```java
public List<String> getRoles() {
    return internalRoles; // 调用方可以直接修改对象内部列表
}
```

如果业务不允许调用方修改，可以返回防御性快照或明确的只读视图。选择哪一种取决于是否需要让调用方实时看到内部变化；多数普通查询返回值更适合独立结果，而不是内部结构的实时窗口。

参数和返回值还应有明确的空值约定：

- 如果“没有结果”是正常业务结果，优先返回空列表，而不是迫使每个调用方判 `null`。
- `Collections.emptyList()` 是不可修改的空列表；若调用方需要向结果添加元素，应新建 `ArrayList`。
- 如果 `null` 表示调用错误、数据缺失或权限异常，不要一律静默转成空列表，否则会掩盖故障。
- 不要返回 `null` 又要求调用方靠猜测区分“无数据”和“查询失败”。
- 对嵌套列表或可变 DTO，防御性复制是否足够要结合对象图分析，浅拷贝不是万能答案。

### 11. 并发边界：线程安全不是换一个类名就结束

普通 `ArrayList` 不是线程安全容器。多线程共享可变列表时，先考虑能否通过**不共享、使用不可变快照、限制在单个线程内**来简化问题。

#### synchronizedList 仍需处理复合操作

同步包装通常只保证单个方法调用的同步。遍历时应按文档同步：

```java
List<String> list = Collections.synchronizedList(new ArrayList<>());

synchronized (list) {
    for (String item : list) {
        // 遍历
    }
}
```

`if (!list.contains(x)) { list.add(x); }` 这样的“检查后执行”也属于复合操作。若要求整体原子性，两个调用必须处于同一个适当的同步边界，而不是分别同步后仍留下竞态窗口。

#### CopyOnWriteArrayList 适合读多写少

它的迭代器反映创建迭代器时的快照，不会看到之后的修改，因此不会用迭代器抛出 `ConcurrentModificationException`。但：

- 每次写都要复制底层数组，大列表高频写成本高。
- 快照可能不是实时最新数据。
- “查询库存，再扣减库存”这类业务步骤仍不是原子的。
- 数据库唯一约束、事务、幂等和库存扣减不能由它替代。

因此，**容器线程安全只解决容器自身的一部分访问问题，不自动保证业务一致性。**

### 12. 开发常见坑速查

| 常见写法或场景 | 问题表现 | 推荐处理 |
| --- | --- | --- |
| `list.size` 或 `list[i]` | Java 编译错误 | 使用 `size()`、`get(i)`、`set(i, value)` |
| `get(list.size())` | 索引越界 | 最后一项索引是 `size() - 1`，空列表没有最后一项 |
| `get(orderId)` | 把业务 ID 当索引 | 按 ID 查询、使用 Map，或在数据库查询 |
| `List<Integer>.remove(20)` | 选择按索引删除的重载 | 按值删除写 `remove(Integer.valueOf(20))` |
| 增强 for 中 `list.remove(...)` | CME、跳过元素或错误结果 | 使用 `Iterator.remove`、`removeIf` 或生成新列表 |
| 正向索引循环删除 | 元素左移后漏处理下一项 | 倒序删除，或改用迭代器 / `removeIf` |
| 捕获 CME 后继续 | 把快速失败异常当业务控制流 | 修正遍历和修改方式，不依赖异常保证正确性 |
| 对 `Arrays.asList` 结果 `add` | `UnsupportedOperationException` | 需要增删时创建独立 `ArrayList` |
| 把 `Arrays.asList` 当完全不可变 | `set` 仍可能成功并修改数组 | 区分定长、只读和不可修改 |
| 修改 `subList` 结果 | 原列表对应区间一起变化 | 需要独立结果时创建副本 |
| 原列表改结构后继续使用旧 subList | 视图行为异常 | 缩短视图生命周期，必要时复制 |
| `Collections.unmodifiableList(source)` 当独立副本 | source 修改仍反映到视图 | 先 `new ArrayList<>(source)` 再包装 |
| 认为只读包装是深拷贝 | 元素对象内部仍被修改 | 使用不可变元素或按对象图进行防御性设计 |
| JDK 8 使用 `List.of` | 编译失败 | Java 9+ 使用；JDK 8 选择复制加只读包装 |
| `List.of` / `List.copyOf` 存 null | 抛出空指针相关异常 | 检查数据，或使用允许 null 的其他实现 |
| `Arrays.asList(intArray)` 期望多个 Integer | 得到大小为 1 的 `List<int[]>` | 遍历基本类型数组并逐项装箱 |
| 对 Stream 过滤结果修改原列表有误解 | filter/map 本身不会改原列表 | 明确终端收集目标；需要改原列表时使用适当修改 API |
| 直接 `list.sort` 改变调用方顺序 | 产生隐蔽副作用 | 明确可修改契约，或先复制列表 |
| 比较器用减法 | 极端整数可能溢出 | 使用 `Comparator.comparingInt`、`compare` |
| 排序字段可能为 null | 比较时 NPE | 校验数据或使用 nullsFirst/nullsLast |
| 全量查询后内存分页 | 数据库、网络和内存成本高 | 过滤、排序、分页下推到数据库 |
| 所有场景都选 LinkedList | 随机访问慢、内存开销大 | 默认 ArrayList，以实际访问模式和测量选择 |
| 用同步 List 代替业务并发控制 | 复合操作仍有竞态 | 设计完整同步边界；数据库业务使用事务、约束等 |

## R — Result：学习成果与最终结论

### 1. 形成可复用的 List 分析顺序

拿到一个列表需求，可以按以下顺序检查：

1. **是否真的需要 List？** 是否需要顺序、位置或重复项；高频按 ID 查找是否更适合 Map。
2. **元素类型是否明确？** 使用泛型，区分基本类型数组、包装类型和自定义对象。
3. **索引还是业务值？** 明确 `get`、`remove` 的重载和业务 ID 的区别。
4. **是否允许修改？** 确认来源是 `ArrayList`、定长列表、只读视图还是不可变列表。
5. **遍历时是否修改结构？** 条件删除优先 `removeIf` 或 `Iterator.remove`，不要绕过迭代器。
6. **是否需要视图或副本？** `Arrays.asList`、`subList`、只读包装、浅拷贝各有不同的联动关系。
7. **排序副作用是否符合约定？** 必要时先复制；比较器处理空值、溢出和最终并列条件。
8. **数据规模是否适合内存处理？** 大数据查询应使用数据库条件与分页。
9. **是否存在共享并发？** 优先减少共享可变状态；同步包装和写时复制都不是完整业务事务。
10. **返回结果是否暴露内部状态？** 根据 API 契约选择独立副本、只读快照和空列表策略。

### 2. 配套示例验证了什么

在 JDK 1.8.0_144 下编译运行后，已直接观察：

- `ArrayList` 保留插入顺序和重复 `SKU-1001`，`indexOf`、`lastIndexOf` 分别返回不同位置。
- `get(size())` 抛出 `IndexOutOfBoundsException`，不会返回类似 JS 的 `undefined`。
- `List<Integer>` 按值删除 `20` 与按索引删除 `0` 得到不同结果。
- 按业务 ID 能找到订单 `1003`，不存在的 `9999` 被显式处理。
- 已支付订单过滤结果为 `[1001, 1003, 1005]`，原订单列表仍保持 5 条。
- `removeIf` 删除已取消订单后得到 `[1001, 1002, 1003, 1005]`。
- `Iterator.remove` 能清理所有目标项；增强 `for` 中直接 `remove` 的对照场景抛出 CME。
- 金额倒序、创建时间和 ID 升序后，订单顺序为 `[1002, 1003, 1005, 1004, 1001]`，原列表顺序不变。
- 第 1 页为 `[1001, 1002]`，第 3 页为 `[1005]`，第 4 页为 `[]`；修改分页副本不影响原列表。
- 清空 `subList(1, 3)` 后，原日志列表变为 `[log-1, log-4]`。
- `Arrays.asList` 的 `set` 会修改底层数组，`add` 抛出 `UnsupportedOperationException`。
- `Arrays.asList(int[])` 的大小为 1，唯一元素就是原数组。
- 只读视图能看到原列表后续变化，防御性快照则保持自己的列表结构。
- `addAll` 后列表为 `[1, 2, 3, 2, 4]`，`Collections.frequency(numbers, 2)` 返回 `2`。
- 整数副本依次得到升序 `[1, 2, 2, 3, 4]`、降序 `[4, 3, 2, 2, 1]`，反转后回到 `[1, 2, 2, 3, 4]`，原 `numbers` 顺序不变。
- 空列表安全返回“无数据”，非空列表取到“西瓜”；对 `Collections.emptyList()` 执行 `add` 抛出 `UnsupportedOperationException`。

在项目根目录执行：

```bash
javac -encoding UTF-8 -d out/production/java-basic src/container/list/ListPracticalExamples.java
java -Dfile.encoding=UTF-8 -cp out/production/java-basic container.list.ListPracticalExamples
```

Windows 控制台出现中文乱码时，可保留 `-Dfile.encoding=UTF-8`，并确保终端使用 UTF-8 编码。

### 3. 必须记住的十二句话

1. `List` 是有位置和顺序语义的接口，有序不代表已经排序。
2. 普通业务列表默认优先考虑 `ArrayList`，不要凭“增删多”三个字盲选 `LinkedList`。
3. Java 使用 `size()` 和 `get(i)`，越界通常抛异常，不返回 `undefined`。
4. 数据库 ID 不是列表索引，`contains` 是否按内容判断取决于元素 `equals`。
5. `List<Integer>` 的 `remove(int)` 与 `remove(Object)` 含义不同，按值删除时明确装箱。
6. 增强 `for` 中不要直接修改原列表结构，条件删除优先 `removeIf` 或 `Iterator.remove`。
7. `list.sort`、`Collections.sort` 和 `Collections.reverse` 都会修改当前列表；不希望产生副作用时先复制，反转不等于排序。
8. `Arrays.asList` 是数组联动的定长列表，`subList` 是原列表视图，它们都不是独立 `ArrayList`。
9. `unmodifiableList` 默认只是只读视图；先复制再包装才能隔离原列表的后续结构修改。
10. 所有列表复制默认都应先按浅拷贝理解，元素对象是否可变需要另外分析。
11. 内存过滤和分页只适合小数据集，大量业务数据应下推到数据库。
12. 同步包装和写时复制不能代替完整的并发设计、数据库事务与业务约束。

### 4. 面试中的 STAR 表达示例

> **情境：**在订单后台和购物车条目的处理中，列表既要保留业务顺序，又涉及按 ID 查询、已取消订单清理、多字段排序和分页。直接基于 JavaScript 数组经验使用 List，容易混淆索引与业务主键、遍历时错误删除，并把 `Arrays.asList`、`subList` 和只读包装误认为独立可修改副本。
>
> **任务：**我的目标是基于 JDK 8 建立一套可运行的 List 接口示例，覆盖实际开发中的 CRUD、查询、条件删除、排序、分页和列表转换，同时明确数据规模、可变性与并发边界。
>
> **行动：**我使用 `List<Order> orders = new ArrayList<>()` 面向接口编程；按业务 ID 循环查询并使用 Stream 完成小列表过滤；通过 `removeIf` 和 `Iterator.remove` 演示安全删除，同时用对照代码复现增强 for 中直接删除的 CME；排序前复制列表，用金额、创建时间和 ID 组成确定性比较器；分页时校验页码、使用 long 防止索引计算溢出，并把 subList 转为独立副本；另外验证 Arrays.asList 的数组联动与定长特性、基本类型数组的装箱误区，以及 JDK 8 只读视图和防御性快照的差异；最后补充 addAll、Collections.frequency、原地排序与反转、空列表最后一项和不可修改空列表的边界对照。
>
> **结果：**示例已在 JDK 1.8.0_144 下编译运行，验证了订单过滤结果、排序顺序、分页边界、原列表与视图联动，以及相关异常。最终形成了“先确认是否需要顺序和索引，再明确修改契约、复制语义、数据规模与并发要求”的 List 选型和使用流程；对于真实大数据订单查询，则明确把过滤、排序和分页交给数据库，而不是把内存示例直接套用到生产全量数据上。

### 5. 自测清单

- [ ] 解释 `List` 的“有序”为什么不等同于“已排序”。
- [ ] 写出面向接口的 `ArrayList` 声明，并说明为什么不能 `new List<>()`。
- [ ] 说出 `get`、`set`、`add(index, element)` 的合法索引范围。
- [ ] 解释为什么 `get(size())` 越界，以及 Java 与 JS 越界读取的差异。
- [ ] 说明 `List<Integer>` 中 `remove(1)` 与 `remove(Integer.valueOf(1))` 的区别。
- [ ] 说明自定义对象的 `contains` 为什么可能不是按业务字段比较。
- [ ] 在增强 `for` 出现 CME 后，写出两种正确的条件删除方式。
- [ ] 解释为什么单线程也可能出现 `ConcurrentModificationException`，且不能依赖它发现所有错误修改。
- [ ] 使用 `Comparator` 实现金额倒序、时间升序、ID 升序，并说明 `reversed()` 的位置。
- [ ] 说明 `list.sort` 对原列表的影响，以及 `new ArrayList<>(source)` 为什么只是浅拷贝。
- [ ] 使用 `addAll` 批量添加，并解释 `Collections.frequency` 的统计规则和 O(n) 复杂度。
- [ ] 区分 `Collections.sort`、`Comparator.reverseOrder` 和 `Collections.reverse`，说明哪些是排序、哪些只是反转。
- [ ] 在读取最后一项前处理空列表，并解释为什么 `Collections.emptyList()` 不能直接 `add`。
- [ ] 解释 `subList` 的区间规则、视图联动和独立复制方式。
- [ ] 写出带页码校验和 int 溢出保护的内存分页，并说明为什么它不适合全量数据库数据。
- [ ] 验证 `Arrays.asList` 的 `set`、`add` 和底层数组联动行为。
- [ ] 解释 `Arrays.asList(int[])` 为什么通常得到大小为 1 的列表。
- [ ] 区分只读视图、防御性快照、独立可变副本和深度不可变。
- [ ] 说出 `List.of`、`List.copyOf` 的最低版本和 null 限制。
- [ ] 根据读多写少、随机访问、复合操作原子性等条件选择列表实现或同步方案。
- [ ] 说明为什么容器线程安全不能替代数据库事务、唯一约束和库存原子扣减。

能够独立回答并写出最小示例，才算完成本轮 Java `List` 接口的学习闭环。
