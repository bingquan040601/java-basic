package flowcontrol;

/**
 * Java 条件判断与 switch 实战示例，兼容 JDK 8。
 *
 * 重点演示：
 * 1. if-else if-else 的条件顺序、边界与非法输入；
 * 2. null 安全判断和守卫语句；
 * 3. 传统 switch 的 break、分组匹配与 default；
 * 4. enum switch、String switch 的 null 风险；
 * 5. 空块合法但不等于合理实现。
 *
 * Java 14 的 switch 表达式不参与本 JDK 8 示例编译，详见配套文档。
 */
public class FlowControlPracticalExamples {

    private enum OrderStatus {
        PENDING_PAYMENT,
        PAID,
        SHIPPED,
        COMPLETED,
        CANCELLED
    }

    public static void main(String[] args) {
        ifElseScenario();
        guardClauseScenario();
        traditionalSwitchScenario();
        enumSwitchScenario();
        nullSwitchScenario();
        emptyBlockScenario();
    }

    /**
     * 场景一：年龄、成绩边界与 null 安全。
     */
    private static void ifElseScenario() {
        printTitle("1. if-else if-else 与条件边界");

        int age = 18;
        if (age >= 18) {
            System.out.println("年龄判断：成年人"); // 18 属于成年人
        } else {
            System.out.println("年龄判断：未成年人");
        }

        int[] scores = {90, 85, 60, 59};
        for (int score : scores) {
            System.out.println("成绩 " + score + "，等级：" + gradeFor(score));
        }

        try {
            gradeFor(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("非法成绩：" + e.getMessage());
        }

        String accountStatus = null;
        // 常量放在 equals 左侧，即使 accountStatus 为 null 也不会空指针。
        if ("ACTIVE".equals(accountStatus)) {
            System.out.println("账号正常");
        } else {
            System.out.println("账号状态不是 ACTIVE，按不可用处理");
        }

        String nickname = null;
        // && 左侧为 false 时，不会执行 nickname.length()。
        boolean validNickname = nickname != null && nickname.length() >= 3;
        System.out.println("null 昵称是否通过长度校验：" + validNickname);

        int count = 0;
        // Java 没有 truthy/falsy，必须显式写出 boolean 表达式。
        if (count == 0) {
            System.out.println("数量为 0：使用 count == 0，而不是 if (count)");
        }
    }

    /**
     * 90-100 为 A，80-89 为 B，60-79 为 C，0-59 为 D。
     * 先拒绝非法值，再按从高到低的顺序判断，避免低阈值提前截获高分。
     */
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

    /**
     * 场景二：使用守卫语句提前返回，避免订单校验层层嵌套。
     * 这里只演示同步流程校验；真实库存扣减仍需数据库原子更新、事务等机制。
     */
    private static void guardClauseScenario() {
        printTitle("2. 实际开发：订单前置校验与提前返回");

        System.out.println(validateOrder(null, 1, 10));
        System.out.println(validateOrder("ACTIVE", 0, 10));
        System.out.println(validateOrder("ACTIVE", 5, 3));
        System.out.println(validateOrder("ACTIVE", 2, 3));
    }

    private static String validateOrder(String accountStatus, int quantity, int stock) {
        // 未知状态（包括 null）都不能进入后续业务，避免默认放行。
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

    /**
     * 场景三：传统 switch。
     * dayNameFor 每个分支使用 break；dayTypeFor 则刻意利用空 case 分组。
     */
    private static void traditionalSwitchScenario() {
        printTitle("3. 传统 switch：break、穿透与 default");

        System.out.println("day = 3，名称：" + dayNameFor(3));
        System.out.println("day = 6，类型：" + dayTypeFor(6));
        System.out.println("day = 8，类型：" + dayTypeFor(8));
        System.out.println("故意省略 break 的执行轨迹：" + accidentalFallThroughDemo(1));
    }

    private static String dayNameFor(int day) {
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
            case 4:
                dayName = "Thursday";
                break;
            case 5:
                dayName = "Friday";
                break;
            case 6:
                dayName = "Saturday";
                break;
            case 7:
                dayName = "Sunday";
                break;
            default:
                dayName = "Unknown";
                break;
        }
        return dayName;
    }

    private static String dayTypeFor(int day) {
        String dayType;
        switch (day) {
            // 空 case 不写语句，刻意贯穿到下一个 case，是传统的多值分组写法。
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
        return dayType;
    }

    /**
     * 仅用于复现意外穿透：day = 1 时会依次执行 case 1 和 case 2。
     * 业务代码若不是刻意分组，应补上 break。
     */
    @SuppressWarnings("fallthrough") // 仅本演示方法有意复现漏写 break 后的穿透。
    private static String accidentalFallThroughDemo(int day) {
        StringBuilder executed = new StringBuilder();
        switch (day) {
            case 1:
                executed.append("case 1");
                // 故意不加 break，用来验证 fall-through。
            case 2:
                executed.append(" -> case 2");
                break;
            default:
                executed.append("default");
                break;
        }
        return executed.toString();
    }

    /**
     * 场景四：订单状态使用 enum，避免任意字符串造成状态值失控。
     * 每个 case 直接 return，因此不再需要 break。
     */
    private static void enumSwitchScenario() {
        printTitle("4. enum switch：订单状态分发");

        System.out.println("PAID：" + actionFor(OrderStatus.PAID));
        System.out.println("CANCELLED：" + actionFor(OrderStatus.CANCELLED));
        System.out.println("null：" + actionFor(null));
    }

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
                // 当前枚举值已全部列出；保留 default 防止未来新增值被静默忽略。
                throw new IllegalStateException("未处理的订单状态：" + status);
        }
    }

    /**
     * 场景五：String switch 使用内容匹配，但选择表达式为 null 时会抛出 NPE。
     */
    private static void nullSwitchScenario() {
        printTitle("5. switch 的 null 风险");

        String status = null;
        try {
            switch (status) {
                case "PAID":
                    System.out.println("已支付");
                    break;
                default:
                    System.out.println("其他状态");
                    break;
            }
        } catch (NullPointerException e) {
            System.out.println("String switch 遇到 null：NullPointerException（default 不接住 null）");
        }
    }

    /**
     * 场景六：空块在语法上合法，但真实代码必须能解释为什么保留。
     */
    private static void emptyBlockScenario() {
        printTitle("6. 空块与空操作");

        int i = 0;
        while (i < 3) {
            // 不需要写一个孤立的分号占位；循环体直接完成必要操作即可。
            i++;
        }
        System.out.println("正常循环结束，i = " + i);

        boolean debugMode = false;
        if (debugMode) {
            // 仅为演示合法空块。实际开发中，无意义的分支应删除，而不是留空充数。
        }
        System.out.println("空块可以编译；空 catch 静默吞异常则不应照搬");
    }

    private static void printTitle(String title) {
        System.out.println();
        System.out.println("========== " + title + " ==========");
    }
}
