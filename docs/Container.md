# Java 容器类型：数组、Collection、Map 与队列（STAR 版）

> 本文是容器体系的概念总览，用于先建立分类和选型框架。
>
> 深入主题：[List 接口实战](List.md)。
>
> 除特别标注 `List.of` 为 Java 9+ 外，文中 API 示例均可按 JDK 8 理解；本文代码是概念片段，不作为独立可运行程序。

## S — Situation：学习背景与问题情境

业务开发经常需要一次保存多个数据，例如订单列表、用户 ID 集合、用户与订单的映射，以及待处理任务队列。这些需求都可以笼统地说成“用容器保存数据”，但不同结构解决的问题并不相同：

- 需要保留位置和重复条目时，通常考虑 `List`。
- 需要保证元素唯一时，通常考虑 `Set`。
- 需要根据键查找值时，通常考虑 `Map`。
- 需要按照先后顺序或优先级处理任务时，通常考虑 `Queue` / `Deque`。
- 长度固定、需要直接保存基本类型时，可以考虑数组。

入门总结中常见的误区包括：

1. 把“容器”当成一个严格的 Java 顶层接口。
2. 认为所有集合都能自由增删、长度都能动态变化。
3. 把“有序”混同为插入顺序、排序顺序或随机顺序。
4. 认为 `Map` 继承 `Collection`，或者认为 Map 的值也不能重复。
5. 认为所有 Set 都只通过 `equals` 判断重复。
6. 把 `HashSet` 的“不保证顺序”理解为每次随机排列。
7. 把 `String`、数组和集合框架混成同一个继承体系。
8. 从 JavaScript 的 Array、Object、Map、Set 直接推断 Java 容器的相等性和顺序规则。

因此，学习容器的第一步不是背实现类，而是先问清：**保存什么、如何查找、是否唯一、采用什么顺序、是否允许修改。**

## T — Task：学习目标与要解决的问题

完成本主题后，应能够：

- 解释“容器类型”是统称，而不是某个具体 Java API。
- 区分数组、Java 集合框架和 `String` 的体系边界。
- 说明 `Collection`、`Map`、`Collections`、`Collectors` 的不同角色。
- 区分位置顺序、插入顺序、排序顺序、处理顺序和不保证遍历顺序。
- 说明 List、Set、Map、Queue 对重复元素或键值的基本约束。
- 理解数组长度固定不等于元素不可修改，集合也不等于一定可以增删。
- 使用泛型声明元素和键值类型，理解基本类型装箱的基本规则。
- 根据实际访问模式选择常见容器实现，并识别自定义键的相等性要求。

## A — Action：核心知识、纠偏与场景分析

### 1. 容器是统称，不是统一的顶层接口

一句话定义：

> 容器类型用于保存和管理多个数据，并提供相应的存储、访问、查找、遍历或处理模型。

可以用下面的结构建立整体认识：

```text
Java 学习中常说的“容器”
├─ 数组：int[]、String[]
│  └─ Java 语言内置结构，不属于集合框架
│
├─ Java Collections Framework（Java 集合框架，简称 JCF）
│  ├─ Collection<E>
│  │  ├─ List<E>
│  │  ├─ Set<E>
│  │  └─ Queue<E>
│  │     └─ Deque<E>
│  │
│  └─ Map<K, V>
│     └─ 属于集合框架，但不继承 Collection
│
└─ String
   └─ 不可变字符序列，通常不归入集合容器
```

`Collection<E>` 是 List、Set、Queue 等单列元素集合的重要顶层接口；`Map<K, V>` 保存键值映射，属于 Java 集合框架，但不是 `Collection` 的子接口。

还要区分三个容易混淆的名字：

| 名称 | 角色 | 示例 |
| --- | --- | --- |
| `Collection` | 集合接口 | `Collection<String> values` |
| `Collections` | 集合静态工具类 | `Collections.sort(list)`、`Collections.frequency(list, value)` |
| `Collectors` | Stream 收集器工具类 | `stream.collect(Collectors.toList())` |

### 2. 一张更准确的容器对比表

| 类型 | 常用实现 | 顺序语义 | 重复规则 | 长度与可变性 |
| --- | --- | --- | --- | --- |
| `List` | `ArrayList`、`LinkedList` | 有确定的索引和遍历位置，不表示自动排序 | 通常允许重复 | 是否可增删改取决于具体实现或包装 |
| `Set` | `HashSet`、`LinkedHashSet`、`TreeSet` | Hash 不保证遍历顺序；LinkedHash 保留插入顺序；Tree 按比较规则排序 | 不保存重复元素，但实际判定机制与实现有关 | 常见实现通常可变，也有不可修改实现 |
| `Map` | `HashMap`、`LinkedHashMap`、`TreeMap` | Hash 不保证遍历顺序；LinkedHash 可按插入或访问顺序；Tree 按键排序 | **键唯一，值可以重复** | 常见实现通常可变，也有不可修改实现 |
| `Queue` / `Deque` | `ArrayDeque`、`LinkedList`、`PriorityQueue` | FIFO、双端或优先级处理顺序，由具体实现决定 | 通常允许重复 | 常见实现通常可变；还应关注容量和 null 限制 |
| 数组 | `int[]`、`String[]` | 有确定的索引位置 | 允许重复 | 创建后长度固定，但数组槽位通常可以重新赋值 |
| `String` | `String` | 有字符位置顺序 | 字符可以重复 | 不可变字符序列，不属于集合框架 |

表中的 `[1, 2, 3]`、`{1, 2, 3}` 和 `{"a": 1}` 可以帮助表达逻辑结构，但不都是 Java 创建语法。例如：

```java
List<Integer> numbers = new ArrayList<>(Arrays.asList(1, 2, 2, 3));

Set<Integer> uniqueNumbers = new HashSet<>(Arrays.asList(1, 2, 3));

Map<String, Integer> scores = new HashMap<>();
scores.put("a", 1);
scores.put("b", 2);
```

### 3. “有序”必须说明是哪一种顺序

#### 位置顺序：List

```java
List<Integer> numbers = new ArrayList<>(Arrays.asList(3, 1, 2));
System.out.println(numbers.get(0)); // 3
```

List 保留位置语义，可以按索引读取和修改，也可以通过排序改变元素位置。它不会因为保存数字就自动变成 `[1, 2, 3]`。

#### 插入顺序：LinkedHashSet / LinkedHashMap

```java
Set<String> names = new LinkedHashSet<>();
names.add("Bob");
names.add("Alice");
System.out.println(names); // [Bob, Alice]
```

`LinkedHashSet` 通常按插入顺序遍历。`LinkedHashMap` 默认按插入顺序，也可以通过特定构造函数使用访问顺序；不能把访问顺序规则套到所有 LinkedHash 集合上。

#### 排序顺序：TreeSet / TreeMap

```java
Set<Integer> sortedNumbers = new TreeSet<>(Arrays.asList(3, 1, 2));
System.out.println(sortedNumbers); // [1, 2, 3]
```

`TreeSet` 按元素自然顺序或指定比较器排列；`TreeMap` 按**键**排序，不是按值排序。

#### 不保证遍历顺序：HashSet / HashMap

“不保证顺序”不等于“每次随机”：

- 某次运行可能看起来稳定。
- 不同容量、哈希分布、插入删除过程和 JDK 实现可能影响遍历结果。
- 业务代码不能依赖未承诺的顺序；需要插入顺序或排序时选择相应实现。

#### 处理顺序：Queue / Deque / PriorityQueue

普通队列通常强调 FIFO，双端队列允许两端操作，优先队列根据比较规则决定队头：

```java
Queue<Integer> queue = new PriorityQueue<>();
queue.offer(3);
queue.offer(1);
queue.offer(2);

System.out.println(queue.poll()); // 1：当前优先级最高的队头
```

`PriorityQueue` 的 `poll` 顺序与普通迭代器遍历顺序不是同一个概念，不能把一次普通遍历当成完整排序结果。

### 4. 重复规则：Set 和 Map 还需要看比较机制

#### List、Queue 和数组

这些结构通常可以保存重复值。是否允许重复与是否需要去重是两个问题：容器允许，不代表业务一定应该保留。

#### HashSet / HashMap

哈希结构主要依赖：

```java
hashCode()
equals()
```

自定义对象作为 `HashSet` 元素或 `HashMap` 键时，通常需要同时正确重写两个方法，并遵守它们的约定。对象放入容器后，如果修改参与哈希和相等性判断的字段，可能导致后续查找异常，因此键对象应尽量保持不可变。

#### TreeSet / TreeMap

树结构主要依赖：

```java
Comparable
Comparator
```

比较结果为 `0` 时，`TreeSet` 会把元素视为同一个位置，`TreeMap` 会把键视为同一个键。这与 `equals` 的结果可能不同。

从集合语义看，排序规则应尽量与 `equals` 保持一致；如果故意采用不一致的比较规则，必须理解它会影响去重、查找和键替换结果，不能只凭“对象字段不同”就认为一定能同时保存。

#### Map 的键和值

Map 的键唯一，值可以重复：

```java
Map<String, String> userCities = new HashMap<>();
userCities.put("user-1", "Hangzhou");
userCities.put("user-2", "Hangzhou"); // 不同键可以映射到相同值

userCities.put("user-1", "Shanghai"); // 同一个键再次 put，替换该键对应的值
```

Map 还提供三种常用视图：

- `keySet()`：键的 Set 视图。
- `values()`：值的 Collection 视图，可能包含重复值。
- `entrySet()`：键值项的 Set 视图。

这些通常是与原 Map 联动的视图，不应默认当成独立副本。

### 5. 长度固定、可变、只读和不可修改不是一回事

#### 数组：长度固定，但内容通常可以修改

```java
int[] numbers = {1, 2, 3};
numbers[0] = 10; // 可以修改数组槽位
// numbers[3] = 4; // 不能借此扩展长度，而且索引 3 已越界
```

即使数组变量声明为 `final`，也只是不能让它重新引用另一个数组，并不会自动冻结数组槽位。

#### 集合：并非都能动态增删

```java
List<Integer> dynamic = new ArrayList<>();
dynamic.add(1); // 大小可以变化

List<Integer> fixed = Arrays.asList(1, 2, 3);
fixed.set(0, 10); // 定长但通常可替换
// fixed.add(4);  // UnsupportedOperationException

List<Integer> readOnly = Collections.unmodifiableList(dynamic);
// readOnly.add(2); // 不能通过 readOnly 修改
```

Java 9+ 还可以使用：

```java
List<Integer> immutable = List.of(1, 2, 3);
```

`List.of` 返回不可修改列表，并且不允许 `null` 元素；当前 JDK 8 项目不能直接编译这段代码。

因此，原总结中的“数组长度固定，集合类长度动态可变”应修正为：

> **数组长度固定；集合框架同时提供可动态改变大小、定长、只读视图和不可修改实现，具体能力以实现及其 API 契约为准。**

此外，`unmodifiableList(source)` 通常只是只读视图，源列表变化仍可能反映到视图；`new ArrayList<>(source)` 创建的是结构独立的浅拷贝，元素对象本身仍可能共享。详见 [List 的视图与副本说明](List.md#9-只读视图防御性快照与新版本不可变-list)。

### 6. 泛型：在编译期表达容器保存什么

```java
List<Integer> numbers = new ArrayList<>();
numbers.add(1);
// numbers.add("2"); // 编译错误

Map<Long, String> userNames = new HashMap<>();
userNames.put(1001L, "Alice");
```

泛型帮助编译器检查元素类型，减少强制类型转换和运行时类型错误。应避免使用原始类型 `List`、`Map` 来绕过这些检查。

基本类型不能直接作为泛型参数：

```java
// List<int> numbers; // 编译错误
List<Integer> numbers = new ArrayList<>();
```

数组可以直接保存基本类型，集合泛型使用引用类型：

```java
int[] array = {1, 2, 3};

List<Integer> list = new ArrayList<>();
for (int value : array) {
    list.add(value); // int 自动装箱为 Integer
}
```

反向读取时如果涉及自动拆箱，`null` 会导致空指针：

```java
Integer value = null;
// int number = value; // NullPointerException
```

### 7. String 是字符序列，不属于 Collection

```java
String text = "hello";

System.out.println(text.length());        // 5
System.out.println(text.charAt(0));       // h
System.out.println(text.substring(1, 4)); // ell
```

String 与集合的边界：

- 不实现 `Collection<Character>`。
- 不使用 `add`、`remove`、`get` 等集合 API。
- 使用 `length()`、`charAt()` 和 `substring()`。
- `substring(begin, end)` 使用左闭右开区间，不支持 Python 式负索引和步长。
- 原字符串不可变，不能通过索引替换字符；需要可变字符序列时考虑 `StringBuilder`。

把 String 放在“容器”笔记中可以用于对照“多个字符组成的序列”，但应明确它不是集合框架的一员。

### 8. 前端转 Java 注意：同名容器不代表规则相同

| 对比项 | Java | JavaScript |
| --- | --- | --- |
| 普通数组或列表 | `ArrayList` 等实现配合泛型约束元素类型 | Array 可以混放不同类型，长度和索引规则不同 |
| 长度与访问 | `list.size()`、`list.get(i)` | `array.length`、`array[i]` |
| Object 与 Map | Java Bean / DTO 和 `Map<K, V>` 是不同建模方式 | 普通对象常用于属性映射，键规则与 Java Map 不同 |
| HashSet / HashMap 相等性 | 主要依赖 `equals` / `hashCode` | JS Set / Map 使用 SameValueZero 等自身键相等规则 |
| TreeSet / TreeMap | 使用 Comparable / Comparator 排序和比较 | JS 没有直接等同的标准 TreeSet / TreeMap |
| Hash 容器顺序 | HashMap / HashSet 不保证遍历顺序 | JS Map / Set 明确规定按插入顺序遍历 |
| 可变性 | 可变、定长、只读视图和不可修改实现较多 | `const` 只固定变量绑定，不等于深度冻结内容 |

尤其不要把 JS Map / Set 的插入顺序保证套到 `HashMap` / `HashSet` 上，也不要把 JS Object 当成 Java Bean 与 Map 的统一替代品。

### 9. 实际开发如何选型

| 主要需求 | 通常优先考虑 | 选择理由或注意事项 |
| --- | --- | --- |
| 保留顺序、重复元素、按索引访问 | `ArrayList` | 普通业务列表的默认候选 |
| 元素唯一、快速判断存在性 | `HashSet` | 自定义元素正确实现 equals/hashCode |
| 元素唯一且保留插入顺序 | `LinkedHashSet` | 不依赖 HashSet 的偶然顺序 |
| 元素唯一且需要排序 | `TreeSet` | 明确自然顺序或 Comparator |
| 根据键快速查询值 | `HashMap` | 键唯一，值可以重复 |
| 键值对需要保留插入顺序 | `LinkedHashMap` | 也可按特定需求配置访问顺序 |
| 键值对需要按键排序 | `TreeMap` | 排序针对键，不是值 |
| 普通队列、双端队列或栈 | `ArrayDeque` | 按 Queue / Deque API 使用，不按 List 索引思维处理 |
| 每次处理当前优先级最高的元素 | `PriorityQueue` | 明确比较规则，普通遍历不等于依次 poll |
| 长度固定、基本类型数据、明确索引结构 | 数组 | 不属于集合框架，没有集合的丰富 API |

还需要保留三个生产开发边界：

1. **默认候选不是绝对答案。**例如 LinkedList 并不是“插入删除多就必然更快”，应以访问模式和测量为依据。
2. **容器线程安全不等于业务一致性。**HashMap、ArrayList 等常见实现默认非线程安全；换成同步或并发容器也不能替代事务、幂等和数据库约束。
3. **内存容器不能代替数据库查询。**大数据量的过滤、唯一约束、排序和分页，应根据场景下推到数据库，而不是先全量加载到内存。

### 10. 原总结速查纠偏

| 原表述或容易产生的理解 | 更准确的表述 |
| --- | --- |
| 容器就是数组和 Collection | 可作教学上的粗略分类，但 Map 属于 JCF 却不继承 Collection；数组和 String 也不属于 Collection |
| List 有序就是始终按插入顺序 | List 有确定的位置和遍历顺序，插入、索引修改和排序都会影响位置 |
| HashSet 无序就是每次随机 | 是不保证遍历顺序，业务不能依赖 |
| TreeSet 有序就是插入顺序 | 是按自然顺序或 Comparator 排序 |
| Map 不可重复 | 键唯一，值可以重复；同键 put 通常替换旧值 |
| Queue 都是 FIFO | Queue 的处理顺序由实现决定，PriorityQueue 按优先级取队头，Deque 支持双端操作 |
| 集合长度都动态可变 | 也有定长、只读和不可修改实现 |
| 数组可变就是长度可变 | 数组槽位可修改，但长度创建后固定 |
| String 是集合的一种 | String 是不可变字符序列，可用于序列对照，但不属于集合框架 |
| Set 都通过 equals 去重 | HashSet 主要依赖 hashCode/equals；TreeSet 实际通过比较结果判重，并要求注意与 equals 的一致性 |
| 泛型可以直接写 List&lt;int&gt; | 泛型参数使用引用类型，应写 List&lt;Integer&gt; |

## R — Result：学习成果与最终结论

### 1. 形成容器选型的五个问题

面对一个容器需求，依次回答：

1. **数据模型是什么？**是单列元素、键值映射，还是固定长度数组？
2. **主要访问方式是什么？**按索引、按值判断存在、按键查找，还是按处理顺序取出？
3. **是否允许重复？**List 通常允许；Set 不允许；Map 键唯一而值可重复。
4. **需要哪种顺序？**位置、插入、排序、处理顺序，还是完全不依赖顺序？
5. **是否允许修改？**数组长度固定；集合还要区分动态、定长、只读视图、独立副本和不可修改实现。

### 2. 必须记住的八句话

1. “容器”是统称，不是一个统一的 Java 顶层接口。
2. 数组不属于集合框架；Map 属于集合框架，但不继承 Collection；String 是字符序列。
3. List 有序不代表自动排序，Hash 不保证顺序不代表随机，Tree 的顺序来自比较规则。
4. Set 元素唯一，Map 键唯一但值可重复，Queue 的顺序由具体实现决定。
5. 数组长度固定但槽位可修改，集合也不一定都能增删。
6. Hash 结构重点看 equals/hashCode，Tree 结构重点看 Comparable/Comparator。
7. 泛型用于表达和检查元素类型，基本类型作为集合元素时通常涉及装箱与拆箱。
8. 选型应从访问模式出发，并另外评估数据规模、可变性、空值和并发要求。

### 3. 面试中的 STAR 表达示例

> **情境：**在订单列表、用户去重、用户与订单映射以及任务排队等需求中，如果只把容器理解成“能存多个数据的可变数组”，就容易误用 List、Set、Map，或错误依赖 HashSet 的遍历顺序和 TreeSet 的去重规则。
>
> **任务：**我的目标是建立一套容器总览，先区分数组、Collection、Map 和 String 的体系边界，再形成可解释的容器选型方法。
>
> **行动：**我按数据模型、访问方式、重复规则、顺序语义和可变性五个维度比较常用容器；区分 Hash、LinkedHash、Tree 的顺序保证，分析 Hash 结构的 equals/hashCode 与 Tree 结构的比较器规则；同时补充数组固定长度、集合定长和不可修改实现、泛型装箱，以及 Java 与 JavaScript 容器的差异。
>
> **结果：**形成了“List 重位置、Set 重唯一、Map 重键值查找、Queue 重处理顺序”的选型框架，并明确具体实现仍决定可修改性、空值限制、复杂度和线程安全，不能用一句“集合都可变、有序或可重复”概括。

### 4. 自测清单

- [ ] 解释为什么 Map 属于 Java 集合框架，却不继承 Collection。
- [ ] 区分 Collection、Collections 和 Collectors。
- [ ] 说明数组、集合和 String 的体系边界。
- [ ] 分别举例说明位置顺序、插入顺序、排序顺序和处理顺序。
- [ ] 解释为什么 HashSet 的“不保证顺序”不等于随机。
- [ ] 说明 Map 的键与值分别具有什么重复约束。
- [ ] 比较 HashSet 与 TreeSet 的实际判重机制。
- [ ] 解释为什么数组长度固定不等于内容不可修改。
- [ ] 举例说明集合也可能定长、只读或不可修改。
- [ ] 说明为什么不能声明 `List<int>`，以及装箱和拆箱的关系。
- [ ] 根据索引访问、唯一性、键值查找、顺序和优先级需求选择合适容器。
- [ ] 说明为什么容器选型不能代替数据库约束和完整并发设计。

下一步进入 [List 接口实战](List.md)，把容器总览中的位置顺序、重复规则、可变性和泛型落实到可运行代码。
