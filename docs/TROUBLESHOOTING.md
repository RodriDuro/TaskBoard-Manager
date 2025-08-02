# 🐛 Resolução de Problemas - TaskBoard Manager

## ❌ Problemas Comuns e Soluções

### 🗄️ Problemas de Banco de Dados

#### 1. Erro de Conexão MySQL
```
❌ Erro: Access denied for user 'root'@'localhost' (using password: YES)
```

**Possíveis Causas:**
- Senha incorreta
- Usuário não existe
- MySQL Server não está rodando

**Soluções:**
```bash
# 1. Verificar se MySQL está rodando
# Windows
net start mysql80

# Linux
sudo systemctl status mysql
sudo systemctl start mysql

# macOS
brew services list | grep mysql
brew services start mysql

# 2. Resetar senha do root (se necessário)
mysql -u root
ALTER USER 'root'@'localhost' IDENTIFIED BY 'admin123';
FLUSH PRIVILEGES;

# 3. Verificar configuração no código
# Edite src/main/dao/DatabaseConnection.java
private static final String PASSWORD = "sua_senha_aqui";
```

#### 2. Driver MySQL Não Encontrado
```
❌ Erro: ClassNotFoundException: com.mysql.cj.jdbc.Driver
```

**Soluções:**
```bash
# 1. Verificar se o arquivo existe
ls lib/mysql-connector-j-8.0.33.jar

# 2. Baixar driver se necessário
# Download: https://dev.mysql.com/downloads/connector/j/
# Colocar em lib/

# 3. Verificar classpath na compilação
javac -cp "lib\mysql-connector-j-8.0.33.jar;." ...
```

#### 3. Problemas de Timezone
```
❌ Erro: The server time zone value 'XXX' is unrecognized
```

**Solução:**
```java
// A URL já está configurada com timezone UTC
// Verificar em DatabaseConnection.java:
private static final String URL = 
    "jdbc:mysql://localhost:3306/taskboard?serverTimezone=UTC&createDatabaseIfNotExist=true";
```

### ☕ Problemas de Java

#### 1. Versão Incompatível
```
❌ Erro: UnsupportedClassVersionError
```

**Solução:**
```bash
# Verificar versão atual
java -version
javac -version

# Instalar Java 17+ se necessário
# Download: https://www.oracle.com/java/technologies/downloads/
```

#### 2. Problemas de Compilação
```
❌ Erro: package does not exist
```

**Soluções:**
```bash
# 1. Limpar e recompilar
rm -rf bin/*
javac -cp "lib\mysql-connector-j-8.0.33.jar;." -d bin src\main\**\*.java

# 2. Verificar estrutura de pastas
# Deve ser: src/main/[package]/arquivo.java

# 3. Compilar na ordem correta
javac -cp "lib\mysql-connector-j-8.0.33.jar;." -d bin src\main\model\*.java
javac -cp "lib\mysql-connector-j-8.0.33.jar;bin" -d bin src\main\dao\*.java
# ... resto dos pacotes
```

### 🖥️ Problemas de Interface

#### 1. Interface Não Aparece
```
❌ Aplicação executa mas janela não abre
```

**Soluções:**
```bash
# 1. Verificar logs
cat logs/taskboard_*.log

# 2. Executar com debug
java -Djava.awt.headless=false -cp "lib\mysql-connector-j-8.0.33.jar;bin" main.Main

# 3. Verificar sistema gráfico (Linux)
echo $DISPLAY
export DISPLAY=:0
```

#### 2. Problemas de Look and Feel
```
❌ Interface com aparência inconsistente
```

**Solução:**
```java
// MainMenuFrame.java já está configurado com:
UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
```

### 📁 Problemas de Arquivos

#### 1. Logs Não São Criados
```
❌ Pasta logs/ vazia ou não existe
```

**Soluções:**
```bash
# 1. Verificar permissões
# Windows
icacls logs /grant Everyone:F

# Linux/macOS
chmod 755 logs/
chown $USER:$USER logs/

# 2. Criar manualmente se necessário
mkdir logs
```

#### 2. Backup Falha
```
❌ Script de backup não funciona
```

**Soluções:**
```powershell
# Windows - verificar PowerShell execution policy
Get-ExecutionPolicy
Set-ExecutionPolicy RemoteSigned -Scope CurrentUser

# Executar backup manualmente
.\database\scripts\backup.ps1
```

### 📊 Problemas de Performance

#### 1. Aplicação Lenta
**Diagnóstico:**
```sql
-- Verificar conexões ativas
SHOW PROCESSLIST;

-- Verificar tamanho das tabelas
SELECT 
    table_name,
    table_rows,
    data_length,
    index_length
FROM information_schema.tables 
WHERE table_schema = 'taskboard';
```

**Soluções:**
```sql
-- Otimizar tabelas
OPTIMIZE TABLE boards, columns, cards, card_history;

-- Verificar índices
SHOW INDEX FROM cards;
SHOW INDEX FROM card_history;
```

#### 2. Logs Muito Grandes
**Solução:**
```bash
# Limpar logs antigos
find logs/ -name "*.log" -mtime +30 -delete

# Ou manualmente
rm logs/taskboard_old_*.log
```

## 🔧 Ferramentas de Diagnóstico

### Verificação Rápida do Sistema
```bash
# 1. Java
java -version

# 2. MySQL
mysql -u root -p -e "SELECT VERSION();"

# 3. Conectividade
telnet localhost 3306

# 4. Estrutura do projeto
find . -name "*.java" | head -5
ls -la lib/
ls -la logs/
```

### Logs Detalhados
```bash
# Executar com verbose
java -verbose:gc -cp "lib\mysql-connector-j-8.0.33.jar;bin" main.Main

# Monitorar logs em tempo real
tail -f logs/taskboard_*.log
```

### Verificação do Banco
```sql
-- Status do MySQL
SHOW STATUS LIKE 'Threads_connected';
SHOW STATUS LIKE 'Questions';

-- Verificar dados
SELECT COUNT(*) FROM boards;
SELECT COUNT(*) FROM cards;
SELECT COUNT(*) FROM card_history;

-- Último card criado
SELECT * FROM cards ORDER BY creation_date DESC LIMIT 1;
```

## 📞 Quando Pedir Ajuda

Se após tentar essas soluções o problema persistir:

### 1. Colete Informações
```bash
# Sistema operacional
uname -a  # Linux/macOS
systeminfo  # Windows

# Versões
java -version
mysql --version

# Logs relevantes
tail -20 logs/taskboard_*.log
```

### 2. Reproduza o Erro
- Passos exatos para reproduzir
- Mensagens de erro completas
- Quando o problema começou

### 3. Verificações Realizadas
- Liste as soluções já tentadas
- Resultados obtidos
- Configurações modificadas

## 🚨 Problemas Críticos

### Sistema Não Inicia
1. Verificar Java instalado
2. Verificar MySQL rodando
3. Verificar conectividade de rede
4. Limpar cache (`rm -rf bin/*`)
5. Recompilar projeto

### Perda de Dados
1. **NÃO ENTRAR EM PÂNICO**
2. Parar aplicação imediatamente
3. Verificar backups em `database/backup/`
4. Não executar comandos DELETE/DROP
5. Contactar suporte se necessário

### Corrupção de Banco
```sql
-- Verificar integridade
CHECK TABLE boards, columns, cards, card_history;

-- Reparar se necessário (cuidado!)
REPAIR TABLE table_name;
```

## ✅ Checklist de Troubleshooting

- [ ] Java 17+ instalado e funcionando
- [ ] MySQL 8.0+ rodando
- [ ] Conectividade de rede OK
- [ ] Driver MySQL no classpath
- [ ] Credenciais de banco corretas
- [ ] Permissões de arquivo adequadas
- [ ] Logs sendo gerados
- [ ] Backup recente disponível
- [ ] Versões compatíveis verificadas
- [ ] Configurações revisadas
