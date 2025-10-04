# Java8環境で Java17アプリを動かす方法

## 結論

`exec.sh`を作成 -> 下記を記載 -> `exec.sh`経由で動かす

``` bash
#!/bin/bash

JAVA_HOME=/usr/lib/jvm/java-17-amazon-corretto.x86_64
# JAVA_HOMEが先に来るのは必須。
PATH=$JAVA_HOME/bin:$PATH

mvn clean compile spring-boot:run
```

## 色々やった記録

- [Java8-Java17-Setup-Guide.md](./Java8-Java17-Setup-Guide.md)
