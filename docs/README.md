# Java Basic 学习文档

本目录用于沉淀 Java 基础知识、示例代码总结和面试表达。

> **前端转 Java 学习提示：**各主题逐步补充「前端转 Java 注意」，区分 Java 与 JavaScript 在静态类型、隐式转换、相等性、真假值和 API 上的差异。相似语法确实同义时也会明确说明，不为了对照而制造差异。

## 推荐阅读顺序

1. [变量与类型转换](Variable.md)：先建立静态类型思维，重点区分 `final`、Java `var`、JS `const`/`var` 和 `undefined`。
2. [运算符](Operator.md)：重点区分整数除法、字符串 `==`、truthy/falsy 和 `char` 加法。
3. [流程控制](FlowControl.md)：掌握条件边界、守卫语句、switch 穿透、null 风险与 Java 14+ 箭头语法。
4. [String](String.md)：重点区分 `equals()`、`length()`、`charAt()`、`substring()` 和正则分隔。
5. [控制台打印](Print.md) 与 [控制台输入输出](InputOutput.md)：从 `console.log`、模板字符串和 JS `parseInt` 过渡到 Java API。
6. [instanceof 与类型检查](Instanceof.md)：理解 Java 类/接口继承、运行时类型和 JS 原型链检查的不同模型。
7. [容器类型概览](Container.md)：区分数组、Collection、Map、Queue 与 String，理解顺序、重复规则、可变性和泛型选型。
8. [List 接口](List.md)：掌握 ArrayList、业务查询、安全删除、多字段排序、分页，以及视图、副本和只读列表的区别。

## 文档索引

| 主题 | 内容 | 文档 |
| --- | --- | --- |
| String | 使用 STAR 法总结字符串原理、常用 API、格式化场景、性能选型与常见坑 | [Java String 学习总结](String.md) |
| 控制台打印 | 使用 STAR 法总结 print、println、printf 的换行差异、格式化规则、常见坑与场景选型 | [Java 常见打印方式学习总结](Print.md) |
| instanceof 与类型检查 | 使用 STAR 法总结运行时类型检查、安全转换、外部数据校验、泛型限制与工具选型 | [Java instanceof 与类型检查实战总结](Instanceof.md) |
| 变量与类型转换 | 使用 STAR 法总结变量声明、初始化、作用域、命名、类型转换、精度边界与 final 引用 | [Java 变量与类型转换实战总结](Variable.md) |
| 运算符 | 使用 STAR 法总结算术、比较、赋值、逻辑、位运算、三元运算符，以及订单和权限场景中的常见坑 | [Java 运算符实战总结](Operator.md) |
| 流程控制 | 使用 STAR 法总结 if-else、守卫语句、传统 switch、Java 14+ switch 表达式、空操作及订单状态场景 | [Java 流程控制实战总结](FlowControl.md) |
| 容器类型概览 | 使用 STAR 法区分数组、Collection、Map、Queue 与 String，总结顺序语义、重复规则、可变性、泛型和实现选型 | [Java 容器类型概览](Container.md) |
| List 接口 | 使用 STAR 法总结 ArrayList、订单查询、安全删除、多字段排序、内存分页、数组转换、只读快照及实现选型 | [Java List 接口实战总结](List.md) |
| 控制台输入输出 | 使用 STAR 法总结 print、println、printf、Scanner、混合读取、非法输入处理和业务校验 | [Java 控制台输入输出实战总结](InputOutput.md) |

## 编程练习

综合练习题统一维护在 [src/practice](../src/practice/) 目录，每题一个独立子目录，题目索引和运行方式见[练习目录说明](../src/practice/README.md)。

- [猜数字游戏](../src/practice/guessnumber/GuessNumberGame.java)：综合运用 `Random`、`Scanner`、循环、条件分支和输入校验。
- [简易计算器](../src/practice/simplecalculator/SimpleCalculator.java)：综合运用字符串拆分、`switch`、浮点运算、异常处理和两位小数格式化。

## STAR 使用方式

- **S（Situation，情境）**：为什么要学习或使用这个知识点？
- **T（Task，任务）**：需要解决什么问题、达到什么目标？
- **A（Action，行动）**：采用了哪些方法？为什么这样选择？
- **R（Result，结果）**：形成了什么结论？如何验证已经掌握？

文档中的代码以当前项目示例为基础，并补充生产开发中的注意事项。
