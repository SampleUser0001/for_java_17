#!/bin/bash

JAVA_HOME=/usr/lib/jvm/java-17-amazon-corretto.x86_64
# JAVA_HOMEが先に来るのは必須。
PATH=$JAVA_HOME/bin:$PATH

mvn clean compile spring-boot:run