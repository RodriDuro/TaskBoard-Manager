-- Script de criação completa do banco TaskBoard Manager
-- Execute este script para criar o banco e todas as tabelas necessárias
-- Data: 2025-08-02
-- Versão: 1.0

-- 1. Criar banco de dados (se não existir)
CREATE DATABASE IF NOT EXISTS taskboard 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 2. Usar o banco taskboard
USE taskboard;

-- 3. Criar tabela BOARDS (tabela principal)
CREATE TABLE IF NOT EXISTS boards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    creation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_board_name (name)
) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 4. Criar tabela COLUMNS (colunas do Kanban)
CREATE TABLE IF NOT EXISTS columns (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    order_position INT NOT NULL,
    type ENUM('INICIAL','PENDENTE','FINAL','CANCELADO') NOT NULL,
    board_id BIGINT NOT NULL,
    
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    INDEX idx_board_columns (board_id, order_position),
    INDEX idx_column_type (board_id, type)
) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 5. Criar tabela CARDS (tarefas/cards)
CREATE TABLE IF NOT EXISTS cards (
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

-- 6. Criar tabela CARD_HISTORY (histórico de movimentações)
CREATE TABLE IF NOT EXISTS card_history (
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

-- 7. Inserir dados iniciais (board padrão com colunas)
INSERT IGNORE INTO boards (name) VALUES ('Kanban Principal');

-- Obter o ID do board criado
SET @board_id = (SELECT id FROM boards WHERE name = 'Kanban Principal');

-- Inserir colunas padrão
INSERT IGNORE INTO columns (name, order_position, type, board_id) VALUES
('📝 A Fazer', 1, 'INICIAL', @board_id),
('🔄 Em Progresso', 2, 'PENDENTE', @board_id),
('✅ Concluído', 3, 'FINAL', @board_id),
('❌ Cancelado', 4, 'CANCELADO', @board_id);

-- Verificação final
SELECT 'Banco TaskBoard criado com sucesso!' as status;
SELECT COUNT(*) as total_tabelas FROM information_schema.tables WHERE table_schema = 'taskboard';
SELECT name as boards_criados FROM boards;
