# 🔧 Guia de Configuração - TaskBoard Manager

## ⚙️ Configuração Inicial

### 1. Requisitos do Sistema

#### Java
- **Versão mínima**: Java 17 (LTS)
- **Versão recomendada**: Java 21 (LTS)
- **Download**: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) ou [OpenJDK](https://openjdk.org/)

#### MySQL
- **Versão mínima**: MySQL 8.0
- **Versão recomendada**: MySQL 8.0.35+
- **Download**: [MySQL Community Server](https://dev.mysql.com/downloads/mysql/)

#### Sistema Operacional
- ✅ Windows 10/11
- ✅ Linux (Ubuntu 20.04+, CentOS 8+)
- ✅ macOS 10.15+

### 2. Instalação do MySQL

#### Windows
```bash
# 1. Baixe o MySQL Installer
# 2. Execute o instalador
# 3. Escolha "Developer Default"
# 4. Configure a senha do usuário root
# 5. Inicie o MySQL Service
```

#### Linux (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install mysql-server
sudo mysql_secure_installation
sudo systemctl start mysql
sudo systemctl enable mysql
```

#### macOS
```bash
# Via Homebrew
brew install mysql
brew services start mysql
mysql_secure_installation
```

### 3. Configuração do Banco

#### Criação do Usuário (Opcional)
```sql
-- Conecte como root
mysql -u root -p

-- Crie um usuário específico (opcional)
CREATE USER 'taskboard'@'localhost' IDENTIFIED BY 'taskboard123';
GRANT ALL PRIVILEGES ON taskboard.* TO 'taskboard'@'localhost';
FLUSH PRIVILEGES;
```

#### Configuração Automática
O sistema cria automaticamente:
- Database `taskboard`
- Todas as tabelas necessárias
- Índices otimizados
- Dados iniciais

### 4. Configuração da Aplicação

#### Variáveis de Ambiente (Opcional)
```bash
# Windows
set TASKBOARD_DB_HOST=localhost
set TASKBOARD_DB_PORT=3306
set TASKBOARD_DB_USER=root
set TASKBOARD_DB_PASSWORD=admin123

# Linux/macOS
export TASKBOARD_DB_HOST=localhost
export TASKBOARD_DB_PORT=3306
export TASKBOARD_DB_USER=root
export TASKBOARD_DB_PASSWORD=admin123
```

#### Arquivo de Configuração
Edite `database/config.properties`:
```properties
# Configurações do Banco
database.url=jdbc:mysql://localhost:3306/taskboard
database.user=root
database.password=admin123

# Configurações de Log
log.level=ERROR
log.console=true
log.file=true
```

### 5. Compilação e Execução

#### Compilação Manual
```bash
# Windows
javac -cp "lib\mysql-connector-j-8.0.33.jar;." -d bin src\main\**\*.java

# Linux/macOS  
javac -cp "lib/mysql-connector-j-8.0.33.jar:." -d bin src/main/**/*.java
```

#### Execução
```bash
# Windows
java -cp "lib\mysql-connector-j-8.0.33.jar;bin" main.Main

# Linux/macOS
java -cp "lib/mysql-connector-j-8.0.33.jar:bin" main.Main
```

#### Script de Build (Recomendado)
```bash
# Windows - build.bat
@echo off
echo Compilando TaskBoard Manager...
javac -cp "lib\mysql-connector-j-8.0.33.jar;." -d bin src\main\model\*.java src\main\dao\*.java src\main\service\*.java src\main\view\*.java src\main\util\*.java src\main\Main.java
if %errorlevel% equ 0 (
    echo Compilacao concluida com sucesso!
    echo Executando aplicacao...
    java -cp "lib\mysql-connector-j-8.0.33.jar;bin" main.Main
) else (
    echo Erro na compilacao!
    pause
)
```

### 6. Verificação da Instalação

#### Teste de Conexão
```sql
-- Conecte no MySQL
mysql -u root -p

-- Verifique se o banco foi criado
SHOW DATABASES;
USE taskboard;
SHOW TABLES;

-- Verifique dados iniciais
SELECT * FROM boards;
SELECT * FROM columns;
```

#### Logs da Aplicação
```bash
# Verifique se os logs estão sendo gerados
ls logs/
tail -f logs/taskboard_*.log
```

### 7. Configurações Avançadas

#### Otimização do MySQL
```sql
-- my.cnf ou my.ini
[mysqld]
innodb_buffer_pool_size = 256M
innodb_log_file_size = 64M
innodb_flush_log_at_trx_commit = 2
max_connections = 100
```

#### Pool de Conexões
```java
// Para produção, considere implementar pool de conexões
// como HikariCP ou Apache DBCP
```

#### Backup Automático
```bash
# Configure backup diário via cron (Linux/macOS)
0 2 * * * /caminho/para/taskboard/database/scripts/backup.ps1

# Windows Task Scheduler
# Execute backup.ps1 diariamente às 02:00
```

## 🐛 Problemas Comuns

### Erro de Conexão MySQL
```
Erro: Access denied for user 'root'@'localhost'
Solução: Verificar usuário e senha no DatabaseConnection.java
```

### Driver MySQL não encontrado
```
Erro: ClassNotFoundException: com.mysql.cj.jdbc.Driver
Solução: Verificar se mysql-connector-j-8.0.33.jar está em lib/
```

### Permissões de Arquivo
```bash
# Linux/macOS - dar permissão aos scripts
chmod +x database/scripts/*.sh
chmod +x *.sh
```

### Problemas de Timezone
```java
// Adicione ao URL de conexão
jdbc:mysql://localhost:3306/taskboard?serverTimezone=UTC
```

## ✅ Checklist de Configuração

- [ ] Java 17+ instalado e configurado
- [ ] MySQL 8.0+ instalado e rodando
- [ ] Usuário MySQL criado (root ou específico)
- [ ] Projeto clonado/baixado
- [ ] Dependências em lib/ verificadas
- [ ] Configurações de banco ajustadas
- [ ] Compilação bem-sucedida
- [ ] Primeira execução realizada
- [ ] Banco e tabelas criados automaticamente
- [ ] Interface gráfica funcionando
- [ ] Logs sendo gerados

## 📞 Suporte

Se encontrar problemas durante a configuração:

1. Verifique os logs em `logs/`
2. Consulte a [documentação de troubleshooting](TROUBLESHOOTING.md)
3. Verifique as configurações do MySQL
4. Confirme as versões do Java e MySQL
