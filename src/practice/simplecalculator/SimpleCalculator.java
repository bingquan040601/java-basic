package practice.simplecalculator;

import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;

/**
 * 命令行简易计算器，兼容 JDK 8。
 *
 * 每行输入“数字1 运算符 数字2”，支持 +、-、*、/。
 * 输入 exit 或 quit（不区分大小写）退出，其他非法输入可以重新输入。
 */
public class SimpleCalculator {

    public static void main(String[] args) {
        // 独立命令行程序结束时，可以关闭 scanner 及其包装的 System.in。
        try (Scanner scanner = new Scanner(System.in)) {
            run(scanner);
        }
    }

    private static void run(Scanner scanner) {
        System.out.println("简易计算器（输入 exit 退出）");

        while (true) {
            System.out.print("请输入算式（如 10 + 5）：");

            // 管道输入耗尽时正常结束，避免 while 循环一直重试。
            if (!scanner.hasNextLine()) {
                System.out.println("输入已结束，程序已退出。");
                return;
            }

            String input = scanner.nextLine().trim();
            if ("exit".equalsIgnoreCase(input) || "quit".equalsIgnoreCase(input)) {
                System.out.println("程序已退出。");
                return;
            }

            // 一行必须恰好包含数字、运算符、数字三个部分，例如：12.5 * 4。
            String[] parts = input.split("\\s+");
            System.out.println("Arrays.toString(parts) = " + Arrays.toString(parts));
            if (parts.length != 3) {
                printFormatError();
                continue;
            }

            try {
                double number1 = parseFiniteNumber(parts[0]);
                String operator = parts[1];
                double number2 = parseFiniteNumber(parts[2]);
                double result = calculate(number1, operator, number2);

                // 有限的操作数也可能因乘法或除法溢出而得到 Infinity。
                if (!isFinite(result)) {
                    System.out.println("错误：计算结果超出可表示范围！");
                    continue;
                }

                // Locale.ROOT 固定使用点号作为小数点，避免系统区域设置影响输出。
                System.out.printf(
                        Locale.ROOT,
                        "结果：%.2f %s %.2f = %.2f%n",
                        number1, operator, number2, result
                );
            } catch (ArithmeticException e) {
                System.out.println("错误：除数不能为 0！");
            } catch (IllegalArgumentException e) {
                // 包含 Double.parseDouble 抛出的 NumberFormatException，以及非法运算符。
                printFormatError();
            }
        }
    }

    private static double parseFiniteNumber(String text) {
        double number = Double.parseDouble(text);
        if (!isFinite(number)) {
            // NaN、Infinity 以及超过 double 范围的输入不视为合法算式。
            throw new NumberFormatException("数字必须是有限值");
        }
        return number;
    }

    private static double calculate(double number1, String operator, double number2) {
        switch (operator) {
            case "+":
                return number1 + number2;
            case "-":
                return number1 - number2;
            case "*":
                return number1 * number2;
            case "/":
                // double 除零不会自动抛异常，必须主动检查；-0.0 也会在这里被拦截。
                if (number2 == 0.0) {
                    throw new ArithmeticException("除数不能为 0");
                }
                return number1 / number2;
            default:
                throw new IllegalArgumentException("不支持的运算符：" + operator);
        }
    }

    private static boolean isFinite(double number) {
        return !Double.isNaN(number) && !Double.isInfinite(number);
    }

    private static void printFormatError() {
        System.out.println("输入格式错误，请重新输入");
    }
}
