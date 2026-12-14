package container.list;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Java List 接口实战示例，兼容 JDK 8。
 *
 * 重点演示：
 * 1. ArrayList 的增删改查、重复元素与索引边界；
 * 2. List&lt;Integer&gt; 中 remove(int) 与 remove(Object) 的重载区别；
 * 3. 按业务 ID 查询、Stream 过滤，以及遍历过程中的安全删除；
 * 4. Comparator 多字段排序，并通过复制避免改变原始列表；
 * 5. subList 视图、内存分页及返回独立副本；
 * 6. Arrays.asList 的定长与数组联动特性、数组和 List 的转换；
 * 7. JDK 8 的只读视图与防御性快照；
 * 8. Collections 工具方法、原地排序/反转与空列表边界。
 *
 * 注意：示例中的内存过滤和分页只适用于已经加载的小数据集。
 * 大量持久化数据应在数据库中完成过滤、排序和分页。
 */
public class ListPracticalExamples {

    public static void main(String[] args) {
//        basicCrudScenario();
//        integerRemoveScenario();
//        queryOrderScenario();
//        safeRemovalScenario();
//        sortingScenario();
//        paginationScenario();
//        arrayAndListScenario();
//        readOnlyScenario();
        collectionUtilitiesScenario();
    }

    /**
     * 场景一：购物车条目演示 List 的顺序、重复元素和基础 CRUD。
     * 真实购物车也可能选择按 SKU 合并数量，而不是保留重复条目。
     */
    private static void basicCrudScenario() {
        printTitle("1. ArrayList：顺序、重复元素与基础 CRUD");

        // 通常面向 List 接口声明变量，具体实现选择 ArrayList。
        List<String> cartSkus = new ArrayList<>();
        System.out.println("初始状态：size = " + cartSkus.size()
                + "，isEmpty = " + cartSkus.isEmpty());

        cartSkus.add("SKU-1001");
        cartSkus.add("SKU-1002");
        cartSkus.add("SKU-1001"); // List 允许重复元素，后添加的元素排在末尾。
        cartSkus.add(1, "SKU-GIFT"); // 在索引 1 插入，原位置及其后的元素向后移动。
        System.out.println("添加后：" + cartSkus);

        System.out.println("索引 0 的元素：" + cartSkus.get(0));
        System.out.println("是否包含 SKU-1002：" + cartSkus.contains("SKU-1002"));
        System.out.println("SKU-1001 首次位置：" + cartSkus.indexOf("SKU-1001"));
        System.out.println("SKU-1001 最后位置：" + cartSkus.lastIndexOf("SKU-1001"));

        cartSkus.set(1, "SKU-1003"); // 替换索引 1，不改变列表长度。
        System.out.println("set 替换后：" + cartSkus);

        // remove(Object) 删除第一个匹配元素，返回 boolean；重复元素不会一次全部删除。
        boolean removed = cartSkus.remove("SKU-1002");
        System.out.println("按值删除 SKU-1002：" + removed + "，结果：" + cartSkus);

        // remove(int) 按索引删除，返回被删除的元素。
        String firstItem = cartSkus.remove(0);
        System.out.println("按索引删除首项：" + firstItem + "，结果：" + cartSkus);

        // 增强 for 适合只读遍历；Java 使用 get(index)，不是 list[index]。
        for (String sku : cartSkus) {
            System.out.println("遍历购物车条目：" + sku);
        }

        // 合法索引是 0 ～ size() - 1；size() 本身不是最后一个元素的索引。
        try {
            cartSkus.get(cartSkus.size());
        } catch (IndexOutOfBoundsException e) {
            System.out.println("访问 get(size())：" + e.getClass().getSimpleName());
        }

        cartSkus.clear();
        System.out.println("clear 后：" + cartSkus + "，isEmpty = " + cartSkus.isEmpty());
    }

    /**
     * 场景二：Integer 既有索引语义，也可能是元素值，必须明确调用哪个重载。
     */
    private static void integerRemoveScenario() {
        printTitle("2. List<Integer>：remove 重载陷阱");

        List<Integer> quantities = new ArrayList<>(Arrays.asList(10, 20, 30));

        quantities.remove(Integer.valueOf(20)); // remove(Object)：删除数值 20。
        System.out.println("按值删除 20 后：" + quantities);

        quantities.remove(0); // remove(int)：删除索引 0，而不是删除数值 0。
        System.out.println("按索引删除 0 后：" + quantities);

        // 如果写 quantities.remove(20)，编译器会选择 remove(int)，可能抛出索引越界异常。
    }

    /**
     * 场景三：后台订单列表按业务 ID 查询，再筛选已支付订单。
     * 数据库主键 1003 不代表它位于列表索引 1003，因此不能 get(1003)。
     */
    private static void queryOrderScenario() {
        printTitle("3. 订单查询：业务 ID 与 Stream 过滤");

        List<Order> orders = sampleOrders();

        System.out.println("orders = " + orders);

        Order found = findOrderById(orders, 1003L);
        System.out.println("查询订单 1003：" + found);

        Order missing = findOrderById(orders, 9999L);
        System.out.println("查询订单 9999：" + (missing == null ? "订单不存在" : missing));

        List<Order> paidOrders = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.PAID)
                .collect(Collectors.toList());
        System.out.println("已支付订单 ID：" + orderIds(paidOrders));

        List<Order> aliceOrders = orders.stream()
                .filter(order -> "Alice".equals(order.getCustomer()))
                .collect(Collectors.toList());
        System.out.println("Alice 的订单 ID：" + orderIds(aliceOrders));
        System.out.println("原订单数量不变：" + orders.size());
    }

    /**
     * 小数据量下，普通循环直观且便于理解；返回 null 时，调用方必须显式处理。
     * 业务 API 也可以按约定返回 Optional 或抛出明确的“不存在”异常。
     */
    private static Order findOrderById(List<Order> orders, long orderId) {
        for (Order order : orders) {
            if (order.getId() == orderId) {
                return order;
            }
        }
        return null;
    }

    /**
     * 场景四：遍历中修改列表结构有风险。
     * Iterator.remove 和 Java 8 removeIf 是两种常用的条件删除方式。
     */
    private static void safeRemovalScenario() {
        printTitle("4. 条件删除：Iterator.remove 与 removeIf");

        List<Order> orders = sampleOrders();
        orders.removeIf(order -> order.getStatus() == OrderStatus.CANCELLED);
        System.out.println("removeIf 删除已取消订单后：" + orderIds(orders));

        List<String> tasks = new ArrayList<>(Arrays.asList(
                "保留-A", "待清理", "保留-B", "待清理"
        ));
        Iterator<String> iterator = tasks.iterator();
        while (iterator.hasNext()) {
            String task = iterator.next();
            if ("待清理".equals(task)) {
                // 只能通过当前迭代器删除，不要再额外调用 tasks.remove(task)。
                iterator.remove();
            }
        }
        System.out.println("Iterator.remove 清理后：" + tasks);

        // 错误示范只用于观察异常；生产代码不能靠 catch 后继续当作修复方案。
        List<String> unsafe = new ArrayList<>(Arrays.asList("DELETE", "KEEP-1", "KEEP-2"));
        try {
            for (String item : unsafe) {
                if ("DELETE".equals(item)) {
                    unsafe.remove(item); // 在增强 for 中直接修改底层列表。
                }
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("增强 for 中直接 remove：" + e.getClass().getSimpleName());
        }
    }

    /**
     * 场景五：运营后台按金额倒序，再按创建时间和 ID 升序，保证排序结果稳定可预期。
     * 先复制列表，避免工具方法意外改变调用方原有的订单顺序。
     */
    private static void sortingScenario() {
        printTitle("5. 多字段排序：复制后修改新列表");

        List<Order> source = sampleOrders();
        System.out.println("source = " + source);
        List<Order> sorted = new ArrayList<>(source);
        System.out.println("sorted = " + sorted);

        sorted.sort(Comparator.comparingInt(Order::getAmountInCents)
                .reversed()
                .thenComparing(Order::getCreatedAt)
                .thenComparingLong(Order::getId));

        System.out.println("排序后的订单 ID：" + orderIds(sorted));
        System.out.println("原始列表顺序不变：" + orderIds(source));

        // 需要更明确的可变结果类型时，也可以显式指定收集目标：
        List<Order> mutableCopy = source.stream()
                .filter(order -> order.getStatus() == OrderStatus.PAID)
                .collect(Collectors.toCollection(ArrayList::new));
        mutableCopy.sort(Comparator.comparingLong(Order::getId));
        System.out.println("显式收集为 ArrayList：" + orderIds(mutableCopy));
    }

    /**
     * 场景六：内存分页返回独立副本；subList 本身则是与原列表联动的视图。
     */
    private static void paginationScenario() {
        printTitle("6. subList 与内存分页");

        List<Order> orders = sampleOrders();
        List<Order> firstPage = page(orders, 1, 2);
        System.out.println("第 1 页：" + orderIds(firstPage));
        System.out.println("第 3 页：" + orderIds(page(orders, 3, 2)));
        System.out.println("超出范围的第 4 页：" + orderIds(page(orders, 4, 2)));

        firstPage.remove(0); // 修改分页副本，不影响原订单列表。
        System.out.println("修改分页副本后，原列表数量仍为：" + orders.size());

        try {
            page(orders, 0, 2);
        } catch (IllegalArgumentException e) {
            System.out.println("非法页码：" + e.getMessage());
        }

        List<String> logs = new ArrayList<>(Arrays.asList("log-1", "log-2", "log-3", "log-4"));
        List<String> logView = logs.subList(1, 3);
        System.out.println("subList 视图：" + logView);

        logView.clear(); // 清空视图会同时删除原列表中的对应区间。
        System.out.println("清空视图后，原 logs：" + logs);
    }

    /**
     * 页码从 1 开始。返回新 ArrayList，避免调用方修改 subList 时联动原列表。
     * 真实大数据场景应改用数据库分页，不能先查询全部数据再调用本方法。
     */
    private static <T> List<T> page(List<T> source, int pageNumber, int pageSize) {
        if (source == null) {
            throw new IllegalArgumentException("source 不能为 null");
        }
        if (pageNumber < 1) {
            throw new IllegalArgumentException("页码必须大于等于 1");
        }
        if (pageSize < 1) {
            throw new IllegalArgumentException("每页数量必须大于等于 1");
        }

        // 先转 long，避免大页码与 pageSize 相乘时发生 int 溢出。
        long fromIndex = (long) (pageNumber - 1) * pageSize;
        if (fromIndex >= source.size()) {
            // 与非空页一样返回可变空副本，避免调用方因页码不同遇到不同的可修改性。
            return new ArrayList<>();
        }

        long toIndex = Math.min(fromIndex + pageSize, source.size());
        return new ArrayList<>(source.subList((int) fromIndex, (int) toIndex));
    }

    /**
     * 场景七：Arrays.asList 返回数组-backed 的定长 List，不等于独立的 ArrayList。
     */
    private static void arrayAndListScenario() {
        printTitle("7. 数组与 List：定长、联动和独立副本");

        String[] skuArray = {"SKU-A", "SKU-B"};
        List<String> arrayBacked = Arrays.asList(skuArray);

        arrayBacked.set(0, "SKU-A1"); // 支持替换，但修改会反映到底层数组。
        System.out.println("set 后的底层数组：" + Arrays.toString(skuArray));

        try {
            arrayBacked.add("SKU-C");
        } catch (UnsupportedOperationException e) {
            System.out.println("Arrays.asList 执行 add：" + e.getClass().getSimpleName());
        }

        // 需要增删时，创建独立 ArrayList；这是浅拷贝，元素对象本身不会复制。
        List<String> independent = new ArrayList<>(arrayBacked);
        independent.add("SKU-C");
        System.out.println("arrayBacked 长度：" + arrayBacked.size());
        System.out.println("independent：" + independent);

        String[] converted = independent.toArray(new String[0]);
        System.out.println("List 转数组：" + Arrays.toString(converted));

        // int[] 整体被当成一个泛型元素，不会自动变成三个 Integer。
        int[] primitiveValues = {1, 2, 3};
        List<int[]> primitiveWrapper = Arrays.asList(primitiveValues);
        System.out.println("Arrays.asList(int[]) 的 size：" + primitiveWrapper.size());
        System.out.println("唯一元素就是原 int[]：" + (primitiveWrapper.get(0) == primitiveValues));

    }

    /**
     * 场景八：unmodifiableList 是只读视图；再复制一层才是与原列表结构隔离的快照。
     */
    private static void readOnlyScenario() {
        printTitle("8. 只读视图与防御性快照（JDK 8）");

        List<String> internal = new ArrayList<>(Arrays.asList("ROLE_USER", "ROLE_ORDER"));
        List<String> readOnlyView = Collections.unmodifiableList(internal);

        try {
            readOnlyView.add("ROLE_ADMIN");
        } catch (UnsupportedOperationException e) {
            System.out.println("修改只读视图：" + e.getClass().getSimpleName());
        }

        internal.add("ROLE_PAY");
        System.out.println("原列表变化会反映到只读视图：" + readOnlyView);

        List<String> snapshot = readOnlySnapshot(internal);
        internal.add("ROLE_ADMIN");
        System.out.println("防御性快照：" + snapshot);
        System.out.println("原内部列表：" + internal);
    }

    /**
     * 场景九：Collections 工具方法，以及排序、反转和空列表边界。
     */
    private static void collectionUtilitiesScenario() {
        printTitle("9. Collections 工具、原地排序/反转与空列表边界");

        List<Integer> numbers = new ArrayList<>(Arrays.asList(1, 2, 3));
        numbers.addAll(Arrays.asList(2, 4));
        System.out.println("addAll 批量添加后：" + numbers);

        // frequency 通常需要遍历整个列表，按元素相等性统计出现次数，复杂度为 O(n)。
        System.out.println("数值 2 的出现次数：" + Collections.frequency(numbers, 2));

        // 工具方法直接修改 sorted；先复制，保留 numbers 的原始顺序。
        List<Integer> sorted = new ArrayList<>(numbers);
        Collections.sort(sorted);
        System.out.println("Collections.sort 升序：" + sorted);

        Collections.sort(sorted, Collections.reverseOrder());
        // Java 8 也可以写：sorted.sort(Comparator.reverseOrder());
        System.out.println("Comparator.reverseOrder 降序：" + sorted);

        Collections.reverse(sorted);
        System.out.println("Collections.reverse 原地反转：" + sorted);
        System.out.println("原 numbers 顺序不变：" + numbers);

        // 空列表没有 size() - 1 对应的元素，取最后一项前先处理空列表。
        List<String> empty = Collections.emptyList();
        System.out.println("空列表的最后一项：" + lastOrDefault(empty, "无数据"));
        System.out.println("非空列表的最后一项："
                + lastOrDefault(Arrays.asList("苹果", "香蕉", "西瓜"), "无数据"));

        try {
            empty.add("新元素");
        } catch (UnsupportedOperationException e) {
            System.out.println("Collections.emptyList 执行 add："
                    + e.getClass().getSimpleName());
        }
    }

    /**
     * 为空时返回调用方指定的默认结果，避免直接访问索引 -1。
     * 默认值是否符合业务语义由调用方决定；source 本身不允许为 null。
     */
    private static <T> T lastOrDefault(List<T> source, T defaultValue) {
        if (source.isEmpty()) {
            return defaultValue;
        }
        return source.get(source.size() - 1);
    }

    /**
     * JDK 8 常用做法：先复制，再包装为不可通过该引用修改的 List。
     * 只能隔离列表结构；如果元素自身可变，元素内部状态仍可能被修改。
     */
    private static List<String> readOnlySnapshot(List<String> source) {
        return Collections.unmodifiableList(new ArrayList<>(source));
    }

    private static List<Order> sampleOrders() {
        return new ArrayList<>(Arrays.asList(
                new Order(1001L, "Alice", OrderStatus.PAID, 1999,
                        LocalDateTime.of(2026, 12, 1, 10, 15)),
                new Order(1002L, "Bob", OrderStatus.PENDING, 8999,
                        LocalDateTime.of(2026, 12, 1, 9, 30)),
                new Order(1003L, "Alice", OrderStatus.PAID, 8999,
                        LocalDateTime.of(2026, 12, 2, 11, 0)),
                new Order(1004L, "Carol", OrderStatus.CANCELLED, 1999,
                        LocalDateTime.of(2026, 12, 1, 8, 45)),
                new Order(1005L, "Bob", OrderStatus.PAID, 5000,
                        LocalDateTime.of(2026, 12, 3, 12, 0))
        ));
    }

    private static List<Long> orderIds(List<Order> orders) {
        return orders.stream()
                .map(Order::getId)
                .collect(Collectors.toList());
    }

    private static void printTitle(String title) {
        System.out.println();
        System.out.println("========== " + title + " ==========");
    }

    private enum OrderStatus {
        PENDING,
        PAID,
        CANCELLED
    }

    /**
     * 不可变示例对象：字段初始化后不提供 setter，排序时只调整列表中的引用顺序。
     */
    private static final class Order {
        private final long id;
        private final String customer;
        private final OrderStatus status;
        private final int amountInCents;
        private final LocalDateTime createdAt;

        private Order(long id, String customer, OrderStatus status,
                      int amountInCents, LocalDateTime createdAt) {
            this.id = id;
            this.customer = customer;
            this.status = status;
            this.amountInCents = amountInCents;
            this.createdAt = createdAt;
        }

        private long getId() {
            return id;
        }

        private String getCustomer() {
            return customer;
        }

        private OrderStatus getStatus() {
            return status;
        }

        private int getAmountInCents() {
            return amountInCents;
        }

        private LocalDateTime getCreatedAt() {
            return createdAt;
        }

        @Override
        public String toString() {
            return "Order{" +
                    "id=" + id +
                    ", customer='" + customer + '\'' +
                    ", status=" + status +
                    ", amountInCents=" + amountInCents +
                    ", createdAt=" + createdAt +
                    '}';
        }
    }
}
