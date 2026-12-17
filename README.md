# MiniSpring

MiniSpring 用构造器注入装配业务对象，通过 JDK 动态代理记录方法调用和耗时。图书借阅模块用同步事件触发通知和审计。

## 环境要求

- **JDK**: 21
- **Maven**: 3.9.9
- **测试框架**: JUnit Jupiter 5.11.4

## 模块说明

| 模块 | 说明 |
| --- | --- |
| `minispring-core` | 核心框架模块，**无外部依赖** |
| `demo-venue` | 场地登记示例 |
| `demo-library` | 图书借阅示例 |
| `minispring-tests` | 自动化测试模块（依赖 JUnit Jupiter 5.11.4） |

## 构建与验证

1. 核对当前 Maven 使用的 JDK 版本为 21：

```powershell
mvn -v
```

2. 在父 `pom.xml` 所在目录执行完整构建与测试（首次运行需联网下载 Maven 插件与测试依赖）：

```powershell
mvn clean verify
```

3. 测试完成后，可在以下目录查看测试报告：

```text
minispring-tests/target/surefire-reports
```

## 运行示例

完成 `mvn clean verify` 编译后，在父 `pom.xml` 所在目录运行以下示例。

### PowerShell

运行场地登记示例：

```powershell
java -cp "minispring-core/target/classes;demo-venue/target/classes" edu.course.venue.VenueDemo
```

运行图书借阅示例：

```powershell
java -cp "minispring-core/target/classes;demo-library/target/classes" edu.course.library.LibraryDemo
```

> Linux / macOS 请将上述命令中类路径分隔符分号 `;` 改为冒号 `:`。

### 预期演示行为

- **场地示例（`demo-venue`）**：演示场地登记流程（编号 `A-801`、负责人 `小林`、地点 `教学楼 201`），邮件通知为本地模拟输出。
- **图书示例（`demo-library`）**：分别运行邮件通道与短信通道各一轮，包含学生 14 天、教师 30 天借期策略，覆盖拒借、归还后再借流程，每轮产生 3 次成功记录，并在短信轮次中模拟短信发送失败场景。

## 测试覆盖范围

`minispring-tests` 包含以下测试套件（共 21 个 JUnit 5 测试用例）：

- **框架核心测试（`ContainerTest`，15 项）**：`T01`–`T13` 及容器注册/状态/构造/初始化边界异常场景测试
- **场地示例测试（`VenueTest`，1 项）**：`T14`（场地登记场景）
- **图书借阅测试（`LibraryTest`，5 项）**：`T15`–`T18`（借阅规则、状态、事件、短信适配与容器集成场景）

## 团队分工

| 成员 | 负责方向 | 核心内容与设计模式 |
| --- | --- | --- |
| 李颜铭 | MiniSpring 核心容器与对象管理 | `minispring-core` 中的 IoC、`BeanDefinition`、显式注册与查找、反射创建、构造器依赖注入、`@Qualifier`、`singleton`/`prototype`、生命周期、循环依赖检测及自动扫描扩展原理；工厂思想、策略模式、外观模式；`T01`–`T08` 及核心容器边界测试 |
| 陈宏宇 | MiniSpring AOP 框架扩展与场地登记 | `minispring-core` 中的 JDK 动态代理、`@Monitored`、日志与耗时拦截器、责任链、`BeanFactory` 访问统计，以及 `demo-venue` 场地登记系统；代理模式、责任链模式、装饰器模式；`T09`–`T14` 测试 |
| 冯博文 | 图书借阅系统与第三方接口适配 | 完整 `demo-library`（学生/教师借期规则、图书状态管理、借阅归还流程、借阅记录、成功事件、通知与审计监听器、第三方短信适配及 MiniSpring 集成）；策略模式、状态模式、模板方法模式、观察者模式、适配器模式；`T15`–`T18` 测试 |

## 设计约束与说明

- **显式注册**：应用显式注册 Bean 定义，不提供类路径组件扫描，也不包含命令队列机制。
- **构造器注入**：仅支持单一 `public` 构造器注入。
- **单线程模型**：容器与事件机制面向单线程执行，不保证多线程并发安全。
- **代理与监控**：基于 JDK 接口动态代理实现，仅对实现类方法上标注的 `@Monitored` 生效；类内部 `this` 自调用不经过代理，无法触发监控拦截。
- **访问统计**：`getBeanAccessStats()` 只统计外部按名称或类型发起的 `getBean` 请求。内部递归解析依赖和业务方法调用均不计数。
- **事件与外部依赖**：事件在内存中同步分发，无事务管理，邮件与短信通知均为模拟实现，不连接真实外部网关。
