# Java 8とJava 17アプリケーション共存設定ガイド

## 概要
同一環境でJava 8アプリケーションとJava 17 SpringBootアプリケーションを独立したプロセスで同時稼働させる方法。

## 環境構成
- **システムデフォルト**: Java 8 (Amazon Corretto 1.8.0_462)
- **Java 17**: `/usr/lib/jvm/java-17-amazon-corretto.x86_64`
- **Maven**: 3.9.11

## 前提条件
```bash
# Java 17のインストール確認
ls /usr/lib/jvm/ | grep java-17
# 出力: java-17-amazon-corretto.x86_64

# バージョン確認
/usr/lib/jvm/java-17-amazon-corretto.x86_64/bin/java -version
# 出力: openjdk version "17.0.16" 2025-07-15 LTS
```

## Java 17 SpringBoot プロジェクト設定

### 1. Maven プロジェクト作成
```bash
mvn archetype:generate \
  -DgroupId=com.example.java17 \
  -DartifactId=java17-app \
  -DarchetypeArtifactId=maven-archetype-quickstart \
  -DinteractiveMode=false
```

### 2. pom.xml 設定
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/maven-v4_0_0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example.java17</groupId>
    <artifactId>java17-app</artifactId>
    <packaging>jar</packaging>
    <version>1.0-SNAPSHOT</version>
    <name>java17-app</name>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.5.6</version>
        <relativePath/>
    </parent>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>17</source>
                    <target>17</target>
                    <executable>/usr/lib/jvm/java-17-amazon-corretto.x86_64/bin/javac</executable>
                    <fork>true</fork>
                </configuration>
            </plugin>
        </plugins>
    </build>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

### 3. application.yml 設定
```yaml
server:
  port: 8081
  servlet:
    context-path: /

spring:
  application:
    name: java17-spring-boot-app

logging:
  level:
    com.example.java17: INFO
    org.springframework: WARN
```

### 4. Spring Boot アプリケーションクラス
```java
package com.example.java17;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
```

### 5. REST コントローラー (Java 17機能使用)
```java
package com.example.java17.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HelloController {

    // Java 17 Record
    public record HelloResponse(String message, String javaVersion, long timestamp) {}

    @GetMapping("/hello")
    public HelloResponse hello() {
        return new HelloResponse(
            "Hello from Spring Boot with Java 17!",
            System.getProperty("java.version"),
            System.currentTimeMillis()
        );
    }

    @GetMapping("/hello/{name}")
    public HelloResponse helloWithName(@PathVariable String name) {
        // Text Block機能
        String message = \"\"\"
                Hello %s!
                Welcome to Spring Boot with Java 17.
                Enjoy the new features!
                \"\"\".formatted(name);

        return new HelloResponse(
            message.trim(),
            System.getProperty("java.version"),
            System.currentTimeMillis()
        );
    }
}
```

## アプリケーション起動方法

### Java 17 SpringBoot アプリケーション
```bash
# Java 17環境でSpringBoot起動
cd java17-app
JAVA_HOME=/usr/lib/jvm/java-17-amazon-corretto.x86_64 \
PATH=/usr/lib/jvm/java-17-amazon-corretto.x86_64/bin:$PATH \
mvn spring-boot:run
```

### Java 8 アプリケーション
```bash
# システムデフォルト（Java 8）で起動
java -jar your-java8-app.jar
# または
mvn spring-boot:run  # Java 8プロジェクトで実行
```

## ポート構成
- **Java 8アプリ**: ポート8080（またはその他）
- **Java 17 SpringBootアプリ**: ポート8081

## 動作確認

### Java 17 SpringBoot API テスト
```bash
# 基本API
curl http://localhost:8081/api/hello

# パラメータ付きAPI
curl http://localhost:8081/api/hello/世界

# システム情報
curl http://localhost:8081/api/info
```

### 期待される出力例
```json
{
  "message": "Hello from Spring Boot with Java 17!",
  "javaVersion": "17.0.16",
  "timestamp": 1759221507944
}
```

## 重要なポイント

1. **独立プロセス**: 各アプリケーションは独立したJVMプロセスで動作
2. **環境変数**: SpringBoot起動時のみJAVA_HOMEを設定
3. **ポート分離**: 異なるポートで同時稼働
4. **Java機能**: Java 17ではRecord、Text Block、var型推論を活用

## トラブルシューティング

### "class file version 61.0" エラー
- Maven実行時にJAVA_HOMEが正しく設定されていない
- 解決策: JAVA_HOME=/usr/lib/jvm/java-17-amazon-corretto.x86_64 を明示的に指定

### ポート競合
- 各アプリケーションで異なるポートを使用
- application.ymlまたは起動オプションで設定

## まとめ
この構成により、Java 8とJava 17のアプリケーションが同一環境で問題なく共存できます。