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

- **场地示例（`demo-venue`）**：演示场地登记流程（编号 `A-801`、负责人 `小林`、地点 `教学楼 201`），邮件通知经过计数与审计装饰器，本地模拟输出邮件内容、通知审计记录与发送次数。
- **图书示例（`demo-library`）**：分别运行邮件通道与短信通道各一轮，包含学生 14 天、教师 30 天借期策略，覆盖拒借、归还后再借流程，每轮产生 3 次成功记录，并在短信轮次中模拟短信发送失败场景。

## 测试覆盖范围

`minispring-tests` 包含以下测试套件：

- **框架核心测试**：`T01`–`T13` 及额外异常场景测试
- **场地示例测试**：`T14`（场地登记场景）
- **图书借阅测试**：`T15`–`T18`（借阅规则、事件与通知场景）

## 设计约束与说明

- **显式注册**：应用显式注册 Bean 定义，不提供类路径组件扫描，也不包含命令队列机制。
- **构造器注入**：仅支持单一 `public` 构造器注入。
- **单线程模型**：容器与事件机制面向单线程执行，不保证多线程并发安全。
- **代理与监控**：基于 JDK 接口动态代理实现，仅对实现类方法上标注的 `@Monitored` 生效；类内部 `this` 自调用不经过代理，无法触发监控拦截。
- **访问统计**：`getBeanAccessStats()` 只统计外部按名称或类型发起的 `getBean` 请求。内部递归解析依赖和业务方法调用均不计数。
- **事件与外部依赖**：事件在内存中同步分发，无事务管理，邮件与短信通知均为模拟实现，不连接真实外部网关。
