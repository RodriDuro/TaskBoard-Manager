# TaskBoard Manager - Configuração do Banco de Dados

## Estrutura de Pastas
```
TaskBoardManager/
├── database/              # Pasta dedicada para arquivos do banco
│   ├── backup/           # Backups automáticos
│   ├── scripts/          # Scripts SQL
│   └── README.md         # Este arquivo
├── logs/                 # Sistema de logs
└── src/                  # Código fonte
```

## Configuração do MySQL

### 1. Banco de Dados
- **Nome:** taskboard
- **Charset:** utf8mb4
- **Collation:** utf8mb4_unicode_ci

### 2. Configurações de Conexão
- **Host:** localhost
- **Porta:** 3306
- **Usuário:** root
- **Senha:** admin123

### 3. Tabelas do Sistema

#### boards
```sql
CREATE TABLE boards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    creation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_board_name (name)
) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### columns
```sql
CREATE TABLE columns (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    order_position INT NOT NULL,
    type ENUM('INICIAL','PENDENTE','FINAL','CANCELADO') NOT NULL,
    board_id BIGINT NOT NULL,
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    INDEX idx_board_columns (board_id, order_position),
    INDEX idx_column_type (board_id, type)
) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### cards
```sql
CREATE TABLE cards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    creation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_blocked BOOLEAN DEFAULT FALSE,
    block_reason TEXT,
    unblock_reason TEXT,
    column_id BIGINT NOT NULL,
    FOREIGN KEY (column_id) REFERENCES columns(id) ON DELETE CASCADE,
    INDEX idx_column_cards (column_id),
    INDEX idx_card_blocked (is_blocked),
    INDEX idx_card_creation (creation_date)
) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### card_history
```sql
CREATE TABLE card_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    from_column_id BIGINT,
    to_column_id BIGINT,
    action VARCHAR(50) NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    details TEXT,
    FOREIGN KEY (card_id) REFERENCES cards(id) ON DELETE CASCADE,
    FOREIGN KEY (from_column_id) REFERENCES columns(id) ON DELETE SET NULL,
    FOREIGN KEY (to_column_id) REFERENCES columns(id) ON DELETE SET NULL,
    INDEX idx_card_timeline (card_id, timestamp),
    INDEX idx_action_type (action),
    INDEX idx_history_date (timestamp)
) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

## Logs de Conexão

O sistema agora utiliza o Logger centralizado para registrar:
- ✅ Conexões bem-sucedidas
- ❌ Erros de conexão  
- ℹ️ Operações de criação de tabelas
- ⚠️ Avisos de configuração

Todos os logs de banco são identificados com o componente `DatabaseConnection`.

## Backup e Manutenção

Para fazer backup do banco:
```bash
mysqldump -u root -p taskboard > database/backup/taskboard_backup_$(date +%Y%m%d_%H%M%S).sql
```

Para restaurar um backup:
```bash
mysql -u root -p taskboard < database/backup/taskboard_backup_YYYYMMDD_HHMMSS.sql
```

## Monitoramento

Utilize o botão "📋 Visualizar Logs" no menu principal para acompanhar:
- Status das conexões
- Performance das consultas
- Erros do sistema
- Operações de backup
