# Spring Boot Demo：从空目录到可运行的 REST 服务

本文将需求中的 `sprintBot` 按 **Spring Boot** 理解。示例使用 **Java 17 + Maven + Spring Boot 3.5.8**，固定版本便于复现，不表示它是最新版本。

完成后，你会得到一个可以通过 HTTP 访问的 Java 程序，理解项目创建、依赖管理、自动配置、依赖注入、JSON 转换、参数校验、自动化测试和可执行 JAR 打包的整个过程。示例不需要数据库，也不需要单独安装 Tomcat。

## 1. 先运行一次，看看最终效果

已下载此仓库时，在仓库根目录执行：

```bash
cd 06.SpringBoot/01.HelloWorld

# macOS：当前终端使用 JDK 17
export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
export PATH="$JAVA_HOME/bin:$PATH"

mvn spring-boot:run
```

第一次运行需要下载 Maven 依赖。看到 `Started DemoApplication` 和 Tomcat 端口相关日志后，在**另一个终端**执行：

```bash
curl 'http://localhost:8080/api/hello'
```

预期返回：

```json
{"message":"Hello, World!"}
```

运行服务的终端按 `Ctrl+C` 可停止服务。后面按“从空目录搭建”的顺序解释每一步；已有代码时可以直接对照文件阅读。

## 2. 检查 Java 和 Maven 环境

Spring Boot 3.x 的 Java 基线是 17，本示例使用 JDK 17 和 Maven 3.6.3 或更高版本。

```bash
java -version
javac -version
mvn -version
```

三个命令分别检查 Java 运行环境、Java 编译器、Maven 及它使用的 Java。确认 `java`、`javac` 和 Maven 输出中的 Java 主版本都是 17。

macOS 已安装多个 JDK 时，可以只为当前终端选择 Java 17：

```bash
/usr/libexec/java_home -V
export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
export PATH="$JAVA_HOME/bin:$PATH"
```

若没有 JDK 17 或 Maven，macOS 可以通过 Homebrew 安装：

```bash
brew install --cask temurin@17
brew install maven
```

JDK 安装可能要求输入管理员密码。安装后重新执行版本检查和上面的 JDK 选择命令。Windows/Linux 用户安装 JDK 17 与 Maven，并将 `JAVA_HOME` 指向自己的 JDK 目录即可；`/usr/libexec/java_home` 仅适用于 macOS。

## 3. 创建项目目录

从仓库根目录开始执行以下命令。如果已经进入示例目录，不要再次创建一层同名目录。

```bash
mkdir -p 06.SpringBoot/01.HelloWorld
cd 06.SpringBoot/01.HelloWorld

mkdir -p src/main/java/com/example/demo/controller
mkdir -p src/main/java/com/example/demo/service
mkdir -p src/main/java/com/example/demo/model
mkdir -p src/main/resources
mkdir -p src/test/java/com/example/demo
```

最终结构如下，`target/` 是构建后才出现的输出目录：

```text
01.HelloWorld/
├── .gitignore
├── README.md
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/example/demo/
│   │   │   ├── DemoApplication.java
│   │   │   ├── controller/HelloController.java
│   │   │   ├── service/HelloService.java
│   │   │   └── model/
│   │   │       ├── HelloRequest.java
│   │   │       └── HelloResponse.java
│   │   └── resources/application.yml
│   └── test/java/com/example/demo/HelloControllerTest.java
└── target/
```

Maven 默认从 `src/main/java` 编译业务代码，从 `src/main/resources` 复制配置，从 `src/test/java` 编译测试代码。按约定放文件，可以省去额外的路径配置。

在 `.gitignore` 中写入以下内容，避免提交构建产物和日志：

```gitignore
/target/
*.log
```

以下步骤的命令都在 `01.HelloWorld` 中执行。

## 4. 编写 Maven 构建文件 pom.xml

创建 [pom.xml](pom.xml)，完整内容如下：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.5.8</version>
        <relativePath/>
    </parent>

    <groupId>com.example</groupId>
    <artifactId>spring-boot-demo</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>spring-boot-demo</name>
    <description>Spring Boot 入门：REST 接口、依赖注入、配置、校验与测试</description>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

各部分的用途：

| 配置                           | 作用                                                                           |
| ------------------------------ | ------------------------------------------------------------------------------ |
| `modelVersion`               | Maven POM 模型版本，不是 Maven 软件版本                                        |
| `spring-boot-starter-parent` | 提供依赖版本管理、编译编码和插件默认配置                                       |
| `relativePath` 为空          | 不从上级目录寻找本地父 POM，按声明的坐标解析 Spring Boot 父项目                |
| `groupId`                    | 项目所属组织或命名空间                                                         |
| `artifactId`                 | 项目名称的一部分，也用于生成 JAR 文件名                                        |
| `version`                    | 当前项目版本，`SNAPSHOT` 表示开发中的版本                                    |
| `java.version`               | 本项目的 Java 编译目标；不会替你安装或切换 JDK                                 |
| `starter-web`                | 引入 Spring MVC、内嵌 Tomcat、Jackson JSON 转换等 Web 依赖                     |
| `starter-validation`         | 提供 Jakarta Bean Validation 的实现，用于检查请求参数                          |
| `starter-test`               | 提供 JUnit Jupiter、Spring Test 等测试工具，`test` 作用域不会打入运行包      |
| `spring-boot-maven-plugin`   | 支持 `spring-boot:run`，并在当前父 POM 配置下将普通 JAR 重新打包为可执行 JAR |

`starter` 是一组常用依赖的集合。这些依赖的版本由 Spring Boot 管理，因此这里不需要分别填写版本。未显式填写 `packaging` 时，Maven 默认使用 `jar`。

## 5. 创建启动类

创建 [DemoApplication.java](src/main/java/com/example/demo/DemoApplication.java)：

```java
package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

`main` 是 JVM 启动入口。`SpringApplication.run` 创建 Spring 应用上下文、加载配置、注册组件，并在当前 Web 依赖条件下启动内嵌 Tomcat。

`@SpringBootApplication` 集合了应用配置、自动配置和组件扫描功能。自动配置根据类路径上的依赖和已有配置决定需要哪些基础组件；例如引入 Web starter 后，会配置 Web 应用需要的基础设施。

组件扫描默认以启动类所在包为起点。因此启动类放在 `com.example.demo`，Controller 和 Service 放在其子包中，Spring 才能自动找到它们。

## 6. 定义请求和响应的数据结构

创建 [HelloRequest.java](src/main/java/com/example/demo/model/HelloRequest.java)：

```java
package com.example.demo.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HelloRequest(
        @NotBlank(message = "name 不能为空或只包含空格")
        @Size(max = 50, message = "name 长度不能超过 50")
        String name) {
}
```

创建 [HelloResponse.java](src/main/java/com/example/demo/model/HelloResponse.java)：

```java
package com.example.demo.model;

public record HelloResponse(String message) {
}
```

`record` 适合表达简单数据，会自动生成构造器、访问方法、`equals`、`hashCode` 和 `toString`。读取名字使用 `request.name()`，无需手写 getter。此处字段都是不可变的 `String`。

请求模型对应 `{"name":"小明"}`，响应模型对应 `{"message":"Hello, 小明!"}`。Jackson 负责 JSON 和 Java 对象的转换。

`@NotBlank` 排除 `null`、空字符串和只包含空白的字符串；`@Size(max = 50)` 限制字符串长度。这里的长度按 Java 字符串长度计算，不等同于所有情况下的可见字符数，例如某些 emoji 会占两个 UTF-16 单元。Spring Boot 3 使用 `jakarta.validation`，不要误导入旧的 `javax.validation`。

## 7. 编写 Service：处理问候逻辑

创建 [HelloService.java](src/main/java/com/example/demo/service/HelloService.java)：

```java
package com.example.demo.service;

import com.example.demo.model.HelloResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class HelloService {
    private final String greeting;

    public HelloService(@Value("${demo.greeting}") String greeting) {
        this.greeting = greeting;
    }

    public HelloResponse sayHello(String name) {
        return new HelloResponse(greeting + ", " + name.strip() + "!");
    }
}
```

`@Service` 将这个类注册为 Spring 管理的对象，通常称为 Bean。`@Value` 从配置中读取 `demo.greeting`，通过构造器传入服务对象。

`sayHello` 去掉名字两端空白，再生成响应。HTTP 输入校验由下一步的 Controller 完成，因此本方法接收的是通过接口校验的名字；若以后从其他入口调用，需要确保调用方同样满足这个约定。

本例逻辑虽然简单，仍将 Service 独立出来，方便看清职责：Controller 接收 HTTP 请求，Service 处理业务规则。以后添加数据库访问时，也可以沿着这个分层继续扩展。

## 8. 编写 Controller：提供 GET 和 POST 接口

创建 [HelloController.java](src/main/java/com/example/demo/controller/HelloController.java)：

```java
package com.example.demo.controller;

import com.example.demo.model.HelloRequest;
import com.example.demo.model.HelloResponse;
import com.example.demo.service.HelloService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HelloController {
    private final HelloService helloService;

    public HelloController(HelloService helloService) {
        this.helloService = helloService;
    }

    @GetMapping("/hello")
    public HelloResponse hello(
            @RequestParam(defaultValue = "World") @NotBlank @Size(max = 50) String name) {
        return helloService.sayHello(name);
    }

    @PostMapping("/hello")
    public HelloResponse hello(@Valid @RequestBody HelloRequest request) {
        return helloService.sayHello(request.name());
    }
}
```

`@RestController` 表示返回值直接作为 HTTP 响应体，而不是页面模板名称。此处返回 Java 对象，会由 JSON 消息转换器序列化为 JSON。

`@RequestMapping("/api")` 与方法上的 `/hello` 组合成 `/api/hello`。两个 Java 方法虽然同名，但参数不同；HTTP 请求则通过 GET/POST 方法区分。

`@RequestParam` 从 URL 查询参数读取 `name`。没有传入名字或传入空字符串时，GET 接口使用默认值 `World`；只包含空格的名字不会触发默认值，会返回 400。Spring MVC 在当前版本支持直接校验方法参数上的 `@NotBlank` 和 `@Size`，这里无需额外添加类级别的 `@Validated`。

`@RequestBody` 将 POST 的 JSON 转成 `HelloRequest`；`@Valid` 触发对请求对象字段的校验。格式错误的 JSON、缺少 `name`、空白名字或超过 50 长度的名字会返回 HTTP 400。

Controller 的构造器声明了 `HelloService` 依赖，Spring 会找到对应 Bean 并注入。只有一个构造器时，无需再加 `@Autowired`。这种构造器注入方式能明确声明依赖，并允许字段保持 `final`。

一次成功请求的处理链路如下：

```text
curl / 浏览器
  → 内嵌 Tomcat 接收 HTTP 请求
  → Spring MVC 按请求方法和路径选择 Controller 方法
  → 读取请求参数 / 解析 JSON，并进行校验
  → HelloController 调用已注入的 HelloService
  → HelloService 生成 HelloResponse
  → Jackson 将响应对象序列化为 JSON
  → HTTP 200 返回给客户端
```

## 9. 添加 application.yml 配置

创建 [application.yml](src/main/resources/application.yml)：

```yaml
spring:
  application:
    name: spring-boot-demo

server:
  port: 8080

demo:
  greeting: "Hello"
```

`spring.application.name` 是应用名称，`server.port` 是监听端口，`demo.greeting` 是我们自定义的配置。YAML 使用空格缩进，不要使用 Tab。

Spring Boot 会从类路径加载这份配置，Maven 构建时会把它复制到 `target/classes` 并最终放入 JAR。普通启动时使用这些默认值，也可以通过命令行参数覆盖，避免为不同运行环境重复修改源码。

现在已具备可运行的完整应用，可以执行 `mvn spring-boot:run`。

## 10. 手动验证 HTTP 接口

保持服务运行，在另一个终端执行以下请求。

### 10.1 GET：默认名字

```bash
curl -i 'http://localhost:8080/api/hello'
```

预期状态为 `200`，响应体为 `{"message":"Hello, World!"}`。`-i` 会同时显示 HTTP 状态和响应头。

### 10.2 GET：传入自定义名字

```bash
curl -i --get 'http://localhost:8080/api/hello' \
  --data-urlencode 'name=Spring Boot'
```

预期响应体为 `{"message":"Hello, Spring Boot!"}`。`--data-urlencode` 自动编码空格、中文等内容，比直接拼接 URL 更可靠。

### 10.3 POST：提交 JSON

```bash
curl -i -X POST 'http://localhost:8080/api/hello' \
  -H 'Content-Type: application/json' \
  -d '{"name":"小明"}'
```

预期状态为 `200`，响应体为 `{"message":"Hello, 小明!"}`。`Content-Type` 告诉服务器请求体格式是 JSON。这里 POST 只演示请求体读取，不会创建或保存任何数据。

### 10.4 POST：验证错误输入

```bash
curl -i -X POST 'http://localhost:8080/api/hello' \
  -H 'Content-Type: application/json' \
  -d '{"name":"   "}'
```

预期状态为 `400`。把请求体换成 `{}`、`{"name":null}`、`{"name":""}` 或无效 JSON，也会返回 400。

此示例使用 Spring Boot 默认错误处理，未定制统一错误响应。校验注解上的中文消息不会保证出现在默认 HTTP 响应中，因此验证重点是状态码。若要向前端稳定返回字段级错误，可以后续增加 `@RestControllerAdvice` 和自定义错误模型。

接口约定汇总：

| 方法与路径          | 输入                                    | 成功响应                      | 常见失败                                 |
| ------------------- | --------------------------------------- | ----------------------------- | ---------------------------------------- |
| `GET /api/hello`  | 可选查询参数 `name`，缺省为 `World` | 200，包含 `message` 的 JSON | 空白或超长名字返回 400                   |
| `POST /api/hello` | JSON 对象中的必填 `name`              | 200，包含 `message` 的 JSON | 缺失、空白、超长名字或无效 JSON 返回 400 |

## 11. 编写并运行自动化测试

测试文件是 [HelloControllerTest.java](src/test/java/com/example/demo/HelloControllerTest.java)，可直接查看或复制完整内容。它用 `@SpringBootTest` 加载应用，用 `@AutoConfigureMockMvc` 提供模拟 HTTP 请求的工具。MockMvc 会经过 Spring MVC 请求处理流程，无需占用真实端口。

测试覆盖默认名字、自定义名字去除两端空白、中文 JSON 输入、缺失/null/空字符串/空白名字、无效 JSON，以及 GET/POST 的长度限制。测试配置将问候语覆盖为 `你好`，也验证了配置注入确实影响响应。

例如，默认名字测试的核心代码是：

```java
@SpringBootTest(properties = "demo.greeting=你好")
@AutoConfigureMockMvc
class HelloControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void getUsesDefaultNameAndConfiguredGreeting() throws Exception {
        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("你好, World!"));
    }
}
```

上述是节选，完整导入和其余测试见链接中的文件。`perform` 发起请求，`status().isOk()` 检查 HTTP 200，`jsonPath("$.message")` 检查 JSON 字段值。

执行全部测试：

```bash
mvn test
```

预期共有 **10 个测试执行项**，失败和错误均为 0。其中参数化测试会根据 5 份输入分别执行。详细报告位于 `target/surefire-reports/`。测试覆盖的是实际请求行为，因此路径映射、JSON 转换、校验或配置注入发生问题时，都能暴露出来。

## 12. 打包成可执行 JAR

```bash
mvn clean verify
```

构建过程按 Maven 生命周期执行：

1. `clean` 删除旧的 `target/`，避免旧产物干扰。
2. 复制资源，编译 `src/main/java` 到 `target/classes`。
3. 编译并执行测试；测试失败会使构建失败。
4. `package` 阶段生成 JAR，Spring Boot 的 `repackage` 将应用与运行依赖组织为可执行包。
5. 继续执行到 `verify` 阶段，完成该阶段之前已绑定的检查。本例没有额外绑定独立的集成测试插件。

成功后主要产物为：

```text
target/spring-boot-demo-0.0.1-SNAPSHOT.jar
```

运行它：

```bash
java -jar target/spring-boot-demo-0.0.1-SNAPSHOT.jar
```

运行之前先停止占用 8080 的开发服务。可执行 JAR 包含应用类、依赖和 Spring Boot 启动器，运行时只需要兼容的 Java 环境，不需要 Maven 或独立 Tomcat。

想看包里有什么，可以执行：

```bash
jar tf target/spring-boot-demo-0.0.1-SNAPSHOT.jar
```

其中 `BOOT-INF/classes/` 存放应用和配置，`BOOT-INF/lib/` 存放依赖。若看到 `.jar.original`，它是重新打包前的普通 JAR；运行上面不带 `.original` 的文件。

## 13. 不改代码，修改端口和问候语

使用打包后的程序：

```bash
java -jar target/spring-boot-demo-0.0.1-SNAPSHOT.jar \
  --server.port=8081 \
  --demo.greeting=你好
```

然后执行：

```bash
curl --get 'http://localhost:8081/api/hello' \
  --data-urlencode 'name=小明'
```

预期响应为 `{"message":"你好, 小明!"}`。命令行属性覆盖包内 YAML 的默认值。

通过 Maven 启动时，等效命令为：

```bash
mvn spring-boot:run \
  -Dspring-boot.run.arguments="--server.port=8081 --demo.greeting=你好"
```

端口 `8081` 也是固定示例值，若已占用，替换为本机空闲端口，并同步修改 curl 地址。

## 14. 在 IntelliJ IDEA 中运行

1. 打开本示例的 `pom.xml`，选择作为项目打开；若已打开 JavaLib，可以通过 Maven 工具窗口添加该 POM。
2. 在 Project Structure 中将 Project SDK 设为 JDK 17，并确认 Maven Runner 使用相同 JDK。
3. 等待 Maven 同步依赖完成。如果没有自动同步，在 Maven 工具窗口执行 Reload。
4. 打开 `DemoApplication.java`，点击 `main` 旁的运行按钮。
5. 按第 10 步发送请求，或者对 `HelloControllerTest` 点击运行测试。

此项目可以作为独立 Maven 项目运行，不需要将它加入已有 Maven 示例的父项目。

### IDEA 提示“源发行版 17 需要目标发行版 17”

这表示 Java 源码级别与编译目标版本不一致，例如实际编译参数为 `-source 17 -target 11`。虽然提示中包含“警告”，这种组合会使 javac 编译失败。只在运行配置中选择 JDK 17 不够，因为运行 JRE、项目 SDK、模块语言级别和编译目标是不同设置。

在打开本示例的 IDEA 窗口中，依次检查：

1. **File → Project Structure → Project**：SDK 选择已安装的 JDK 17，Language level 选择 `17` 或跟随 SDK 的默认值。
2. **Project Structure → Modules → spring-boot-demo**：Sources 中的 Language level 为 `17` 或 Project default；Dependencies 中的 Module SDK 选择 Project SDK（17）。
3. **Settings → Build, Execution, Deployment → Compiler → Java Compiler**：Project bytecode version 设为 `17`；若存在 `spring-boot-demo` 模块覆盖项，也设为 `17`。macOS 可用 `⌘,` 打开 Settings。
4. **Settings → Build Tools → Maven**（位于 Build, Execution, Deployment 下）：检查 Importing 的导入 JDK 和 Runner 的 JRE，选择 Project JDK（17）或 JDK 17。不同 IDEA 版本的选项名称可能略有差异。
5. 在 Maven 工具窗口执行 **Reload All Maven Projects**，再执行 **Build → Rebuild Project**，最后运行 `DemoApplication`。

本次排查发现，本示例 `.idea/misc.xml` 中的项目 SDK 和语言级别仍为 11，运行配置却单独选择了 17。现已将项目 SDK、语言级别及 `.idea/compiler.xml` 中的项目/模块字节码目标统一为 17；POM 保持 `<java.version>17</java.version>`。

若 IDEA 在文件修改时已经打开，请先关闭并重新打开本示例，让它重新读取配置，再进行 Maven Reload。若仍显示旧值，按上述界面步骤设置，避免 IDE 内存中的旧配置覆盖磁盘修改。本仓库根目录还有一套独立的 `.idea` 配置；这里修正的是通过本示例 `pom.xml` 单独打开的项目。

## 15. 常见问题与排查顺序

| 现象                                 | 原因与处理                                                               |
| ------------------------------------ | ------------------------------------------------------------------------ |
| `mvn: command not found`           | 安装 Maven，重新打开终端并检查 PATH                                      |
| `release version 17 not supported` | Maven 使用了旧 JDK；检查 `mvn -version` 并设置 `JAVA_HOME`           |
| `UnsupportedClassVersionError`     | 运行 JAR 的 Java 版本过旧；用 Java 17 或兼容的新版本运行                 |
| 找不到 POM                           | 当前目录不正确；进入包含本示例 `pom.xml` 的目录                        |
| 依赖下载失败                         | 检查网络、Maven 镜像/代理设置；修复后可执行 `mvn -U clean verify` 重试 |
| `Port 8080 was already in use`     | 停止之前启动的服务，或按第 13 步覆盖端口                                 |
| `curl: ... Failed to connect`      | 检查服务是否启动成功，并核对端口；不要只看启动命令是否执行               |
| 浏览器访问 `/` 得到 404            | 本例只提供 `/api/hello`，没有首页                                      |
| POST 返回 415                        | 确认设置 `Content-Type: application/json`                              |
| POST 返回 400                        | 检查 JSON 语法、必填名字和长度约束                                       |
| Controller 没有被扫描                | 确认包名位于 `com.example.demo` 下，并与源码目录对应                   |
| 修改后响应没变化                     | 本例未加入 DevTools；源码修改后重启开发服务，JAR 运行则需重新打包并重启  |

排查端口占用时，macOS 可以执行 `lsof -nP -iTCP:8080 -sTCP:LISTEN`，先确认进程属于哪个程序，再决定停止哪个服务。

## 16. 后续练习

可以先添加一个返回当前时间的接口，再尝试把问候功能扩展为带内存存储的待办事项 CRUD。需要向前端提供稳定的错误消息时，再引入统一异常处理；需要持久化时，再接入数据库。每次扩展都为新增的请求行为补充测试，然后执行 `mvn clean verify`。

参考文档：[Spring Boot 3.5 文档](https://docs.spring.io/spring-boot/3.5/)、[Spring MVC 参数校验](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html)、[Maven 生命周期](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html)。
