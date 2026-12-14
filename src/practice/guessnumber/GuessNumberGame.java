package practice.guessnumber;

import java.util.Random;
import java.util.Scanner;

/**
 * 控制台猜数字游戏，兼容 JDK 8。
 *
 * 游戏规则：
 * 1. 随机生成 1~100（含边界）的目标整数；
 * 2. 反复读取玩家猜测，提示猜大、猜小或猜对；
 * 3. 非整数、空输入和越界整数需要重新输入；
 * 4. 只有合法猜测才计入次数，猜对后输出总次数并结束。
 */
public class GuessNumberGame {

    private static final int MIN_NUMBER = 1;
    private static final int MAX_NUMBER = 100;

    public static void main(String[] args) {
        // nextInt(bound) 返回 [0, bound)，平移后得到 [MIN_NUMBER, MAX_NUMBER]。
        int target = new Random().nextInt(MAX_NUMBER - MIN_NUMBER + 1) + MIN_NUMBER;

        // 这是独立的命令行程序，结束时可以关闭 scanner 及其包装的 System.in。
        try (Scanner scanner = new Scanner(System.in)) {
            play(scanner, target);
        }
    }

    private static void play(Scanner scanner, int target) {
        int attempts = 0;

        System.out.println("欢迎来到猜数字游戏！");
        System.out.println("我已经生成了一个 1~100 之间的整数，开始猜吧！");

        while (true) {
            int guess = readGuess(scanner);
            attempts++;

            if (guess > target) {
                System.out.println("猜大了，请再试一次！");
            } else if (guess < target) {
                System.out.println("猜小了，请再试一次！");
            } else {
                System.out.println("恭喜你猜对了！");
                break;
            }
        }

        System.out.printf("你一共猜了 %d 次。%n", attempts);
    }

    /**
     * 每次读取完整一行，直到获得 1~100 之间的整数。
     * 非法输入已在当前行被消费，因此重试时不会反复读到同一个错误内容。
     */
    private static int readGuess(Scanner scanner) {
        while (true) {
            System.out.print("请输入你猜测的数字（1~100）：");

            // 脚本或管道输入耗尽时明确失败，避免重试循环无法结束。
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("输入已结束，尚未猜中目标数字。");
            }

            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("输入不能为空，请重新输入。");
                continue;
            }

            final int guess;
            try {
                // Java 会校验完整字符串，不会像 JS parseInt 那样接受 "50abc"。
                guess = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("输入格式错误，请输入整数。");
                continue;
            }

            if (guess < MIN_NUMBER || guess > MAX_NUMBER) {
                System.out.println("数字超出范围，请输入 1~100 之间的整数。");
                continue;
            }

            return guess;
        }
    }
}
