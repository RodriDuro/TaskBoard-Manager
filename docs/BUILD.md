# 📦 Scripts de Build - TaskBoard Manager

## Windows

### build.bat
```batch
@echo off
title TaskBoard Manager - Build Script
color 0A

echo.
echo ========================================
echo   TaskBoard Manager - Build Script
echo ========================================
echo.

echo [1/3] Limpando arquivos anteriores...
if exist bin rmdir /s /q bin
mkdir bin
echo ✅ Limpeza concluida

echo.
echo [2/3] Compilando projeto...
javac -cp "lib\mysql-connector-j-8.0.33.jar;." -d bin src\main\model\*.java src\main\dao\*.java src\main\service\*.java src\main\view\*.java src\main\util\*.java src\main\Main.java

if %errorlevel% equ 0 (
    echo ✅ Compilacao concluida com sucesso!
    echo.
    echo [3/3] Executando aplicacao...
    java -cp "lib\mysql-connector-j-8.0.33.jar;bin" main.Main
) else (
    echo ❌ Erro na compilacao!
    echo Verifique os erros acima e tente novamente.
    pause
)
```

### run.bat
```batch
@echo off
title TaskBoard Manager
echo Iniciando TaskBoard Manager...
java -cp "lib\mysql-connector-j-8.0.33.jar;bin" main.Main
if %errorlevel% neq 0 (
    echo.
    echo ❌ Erro ao executar a aplicacao
    echo Verifique se o projeto foi compilado corretamente
    pause
)
```

## Linux/macOS

### build.sh
```bash
#!/bin/bash

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}"
echo "========================================"
echo "  TaskBoard Manager - Build Script"
echo "========================================"
echo -e "${NC}"

echo -e "${BLUE}[1/3] Limpando arquivos anteriores...${NC}"
rm -rf bin/
mkdir -p bin/
echo -e "${GREEN}✅ Limpeza concluída${NC}"

echo
echo -e "${BLUE}[2/3] Compilando projeto...${NC}"
javac -cp "lib/mysql-connector-j-8.0.33.jar:." -d bin src/main/model/*.java src/main/dao/*.java src/main/service/*.java src/main/view/*.java src/main/util/*.java src/main/Main.java

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Compilação concluída com sucesso!${NC}"
    echo
    echo -e "${BLUE}[3/3] Executando aplicação...${NC}"
    java -cp "lib/mysql-connector-j-8.0.33.jar:bin" main.Main
else
    echo -e "${RED}❌ Erro na compilação!${NC}"
    echo "Verifique os erros acima e tente novamente."
    exit 1
fi
```

### run.sh
```bash
#!/bin/bash
echo "Iniciando TaskBoard Manager..."
java -cp "lib/mysql-connector-j-8.0.33.jar:bin" main.Main

if [ $? -ne 0 ]; then
    echo
    echo "❌ Erro ao executar a aplicação"
    echo "Verifique se o projeto foi compilado corretamente"
    read -p "Pressione Enter para continuar..."
fi
```

## Gradle (Opcional)

### build.gradle
```gradle
plugins {
    id 'java'
    id 'application'
}

group = 'com.taskboard'
version = '1.0.0'
sourceCompatibility = '17'

repositories {
    mavenCentral()
}

dependencies {
    implementation 'mysql:mysql-connector-java:8.0.33'
    testImplementation 'junit:junit:4.13.2'
}

application {
    mainClass = 'main.Main'
}

jar {
    archiveBaseName = 'taskboard-manager'
    archiveVersion = '1.0.0'
    
    manifest {
        attributes(
            'Main-Class': 'main.Main',
            'Class-Path': configurations.runtimeClasspath.files.collect { "lib/$it.name" }.join(' ')
        )
    }
    
    from configurations.runtimeClasspath.collect { it.isDirectory() ? it : zipTree(it) }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

task copyDependencies(type: Copy) {
    from configurations.runtimeClasspath
    into 'lib'
}

build.dependsOn copyDependencies
```

## Maven (Opcional)

### pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    
    <modelVersion>4.0.0</modelVersion>
    
    <groupId>com.taskboard</groupId>
    <artifactId>taskboard-manager</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>
    
    <name>TaskBoard Manager</name>
    <description>Sistema de gerenciamento de tarefas estilo Kanban</description>
    
    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>
    
    <dependencies>
        <dependency>
            <groupId>mysql</groupId>
            <artifactId>mysql-connector-java</artifactId>
            <version>8.0.33</version>
        </dependency>
        
        <dependency>
            <groupId>junit</groupId>
            <artifactId>junit</artifactId>
            <version>4.13.2</version>
            <scope>test</scope>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>17</source>
                    <target>17</target>
                </configuration>
            </plugin>
            
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <version>3.4.1</version>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals>
                            <goal>shade</goal>
                        </goals>
                        <configuration>
                            <transformers>
                                <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                                    <mainClass>main.Main</mainClass>
                                </transformer>
                            </transformers>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

## Docker (Avançado)

### Dockerfile
```dockerfile
# Multi-stage build
FROM openjdk:17-jdk-slim as build

WORKDIR /app
COPY . .

# Compilar aplicação
RUN javac -cp "lib/mysql-connector-j-8.0.33.jar:." -d bin src/main/**/*.java

# Imagem final
FROM openjdk:17-jre-slim

WORKDIR /app

# Copiar arquivos compilados
COPY --from=build /app/bin ./bin
COPY --from=build /app/lib ./lib
COPY --from=build /app/database ./database

# Expor porta (se necessário)
EXPOSE 8080

# Comando de execução
CMD ["java", "-cp", "lib/mysql-connector-j-8.0.33.jar:bin", "main.Main"]
```

### docker-compose.yml
```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: admin123
      MYSQL_DATABASE: taskboard
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./database/scripts:/docker-entrypoint-initdb.d
    networks:
      - taskboard_network

  app:
    build: .
    depends_on:
      - mysql
    environment:
      DB_HOST: mysql
      DB_PORT: 3306
      DB_USER: root
      DB_PASSWORD: admin123
    networks:
      - taskboard_network
    volumes:
      - ./logs:/app/logs

volumes:
  mysql_data:

networks:
  taskboard_network:
    driver: bridge
```

## 🚀 Como Usar

### Desenvolvimento Rápido
```bash
# Windows
build.bat

# Linux/macOS
chmod +x build.sh
./build.sh
```

### Execução Apenas
```bash
# Windows
run.bat

# Linux/macOS
chmod +x run.sh
./run.sh
```

### Build com Gradle
```bash
gradle build
gradle run
```

### Build com Maven
```bash
mvn clean compile exec:java
mvn package
```

### Docker
```bash
docker-compose up --build
```
