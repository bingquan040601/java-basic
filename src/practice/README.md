# Java 编程练习

本目录用于持续维护综合练习题。每道题使用一个独立子目录和独立 Java 包，避免不同题目的入口类、工具方法相互影响。

## 题目索引

| 序号 | 题目 | 主要知识点 | 代码入口 |
| --- | --- | --- | --- |
| 01 | 猜数字游戏 | `Random`、`Scanner`、循环、条件分支、异常处理、输入校验 | [GuessNumberGame.java](guessnumber/GuessNumberGame.java) |
| 02 | 简易计算器 | `Scanner`、字符串拆分、`switch`、浮点数、异常处理、格式化输出 | [SimpleCalculator.java](simplecalculator/SimpleCalculator.java) |

## 猜数字游戏规则

- 目标数字为 1~100 之间的随机整数，包含 1 和 100。
- 根据每次猜测提示“猜大了”“猜小了”或“恭喜你猜对了！”。
- 空输入、非整数和超出范围的整数都会提示错误并允许重新输入。
- 只有合法猜测计入次数；非法输入重试不计数。
- 猜对后输出有效猜测总次数并结束程序。

## 简易计算器规则

- 每行按照“数字1 运算符 数字2”的格式输入，三部分使用空白分隔，例如 `10 + 5`。
- 支持小数、负数及 `+`、`-`、`*`、`/` 四种运算，结果保留两位小数。
- 除数为 `0` 或 `-0.0` 时提示错误，不进行计算。
- 非数字、非法运算符、非有限数值和不完整算式均提示格式错误，并继续等待输入。
- 输入 `exit` 或 `quit` 退出，不区分大小写。
- 本练习使用 `double` 学习基础运算；金融金额等精确计算场景应使用 `BigDecimal`。

## 运行方式

### IntelliJ IDEA

打开对应题目的入口类，运行其 `main` 方法。

### 命令行

在项目根目录执行以下对应命令。

猜数字游戏：

```bash
javac -encoding UTF-8 -d out/production/java-basic src/practice/guessnumber/GuessNumberGame.java
java -Dfile.encoding=UTF-8 -cp out/production/java-basic practice.guessnumber.GuessNumberGame
```

简易计算器：

```bash
javac -encoding UTF-8 -d out/production/java-basic src/practice/simplecalculator/SimpleCalculator.java
java -Dfile.encoding=UTF-8 -cp out/production/java-basic practice.simplecalculator.SimpleCalculator
```

Windows 控制台如果出现中文乱码，请先将终端切换为 UTF-8 编码。
