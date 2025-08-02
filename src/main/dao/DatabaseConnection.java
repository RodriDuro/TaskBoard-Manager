package main.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import main.util.Logger;

/**
 * Classe responsável por gerenciar a conexão com o banco de dados MySQL
 * Centraliza configurações e fornece conexões para os DAOs
 */
public class DatabaseConnection {
    
    // Configurações de conexão com o banco MySQL  
    private static final String URL = "jdbc:mysql://localhost:3306/taskboard?serverTimezone=UTC&createDatabaseIfNotExist=true";
    private static final String USER = "root";
    private static final String PASSWORD = "admin123";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    
   
    /**
     * Obtém uma nova conexão com o banco de dados
     * @return Connection ativa para o banco de dados
     * @throws SQLException se não conseguir conectar
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Registra o driver MySQL (garante que esteja carregado)
            Class.forName(DRIVER);
            
            // Cria e retorna a conexão
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            return conn;
            
        } catch (ClassNotFoundException e) {
            Logger.getInstance().error("DatabaseConnection", "Driver MySQL não encontrado: " + e.getMessage());
            throw new SQLException("Driver MySQL não encontrado: " + e.getMessage(), e);
        } catch (SQLException e) {
            Logger.getInstance().error("DatabaseConnection", "Erro ao conectar com banco de dados: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Cria o banco de dados 'taskboard' se ele não existir
     * Este método conecta no MySQL sem especificar database e cria o taskboard
     * @throws SQLException se não conseguir criar o database
     */
    public static void createDatabaseIfNotExists() throws SQLException {
        // URL sem especificar o database (só servidor MySQL)
        String serverURL = "jdbc:mysql://localhost:3306/";
        
        try {
            // Registra o driver
            Class.forName(DRIVER);
            
            // Conecta apenas no servidor MySQL (sem database específico)
            Connection conn = DriverManager.getConnection(serverURL, USER, PASSWORD);
            
            try {
                // SQL para criar database se não existir
                String createDatabaseSQL = "CREATE DATABASE IF NOT EXISTS taskboard " +
                                         "CHARACTER SET utf8mb4 " +
                                         "COLLATE utf8mb4_unicode_ci";
                
                // Executa o comando
                conn.createStatement().executeUpdate(createDatabaseSQL);
                
            } finally {
                conn.close(); // Sempre fechar a conexão
            }
            
        } catch (ClassNotFoundException e) {
            Logger.getInstance().error("DatabaseConnection", "Driver MySQL não encontrado", e);
            throw new SQLException("Driver MySQL não encontrado: " + e.getMessage(), e);
        } catch (SQLException e) {
            Logger.getInstance().error("DatabaseConnection", "Erro ao criar/verificar database", e);
            throw e;
        }
    }
    
    /**
     * Cria todas as tabelas necessárias para o sistema se elas não existirem
     * Ordem de criação: boards → columns → cards → card_history (respeita chaves estrangeiras)
     * @throws SQLException se não conseguir criar as tabelas
     */
    public static void createTablesIfNotExists() throws SQLException {
        Connection conn = getConnection(); // Usa nossa conexão com o database taskboard
        
        try {
            // 1. Criar tabela BOARDS (não tem dependências)
            createBoardsTable(conn);
            
            // 2. Criar tabela COLUMNS (depende de BOARDS)
            createColumnsTable(conn);
            
            // 3. Criar tabela CARDS (depende de COLUMNS)
            createCardsTable(conn);
            
            // 4. Criar tabela CARD_HISTORY (depende de CARDS)
            createCardHistoryTable(conn);
            
        } catch (SQLException e) {
            Logger.getInstance().error("DatabaseConnection", "Erro ao criar tabelas", e);
            throw e;
        } finally {
            conn.close(); // Sempre fechar a conexão
        }
    }
    
    /**
     * Cria a tabela BOARDS se ela não existir
     * Esta é a tabela principal que armazena os boards do sistema
     * @param conn conexão ativa com o banco
     * @throws SQLException se não conseguir criar a tabela
     */
    private static void createBoardsTable(Connection conn) throws SQLException {
        String createBoardsSQL = """
            CREATE TABLE IF NOT EXISTS boards (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(255) NOT NULL UNIQUE,
                creation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                
                INDEX idx_board_name (name)
            ) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci
            """;
        
        conn.createStatement().executeUpdate(createBoardsSQL);
    }
    
    /**
     * Cria a tabela COLUMNS se ela não existir
     * Esta tabela armazena as colunas de cada board (To Do, Em Progresso, etc.)
     * @param conn conexão ativa com o banco
     * @throws SQLException se não conseguir criar a tabela
     */
    private static void createColumnsTable(Connection conn) throws SQLException {
        String createColumnsSQL = """
            CREATE TABLE IF NOT EXISTS columns (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(255) NOT NULL,
                order_position INT NOT NULL,
                type ENUM('INICIAL','PENDENTE','FINAL','CANCELADO') NOT NULL,
                board_id BIGINT NOT NULL,
                
                FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
                INDEX idx_board_columns (board_id, order_position),
                INDEX idx_column_type (board_id, type)
            ) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci
            """;
        
        conn.createStatement().executeUpdate(createColumnsSQL);
    }
    
    /**
     * Cria a tabela CARDS se ela não existir
     * Esta tabela armazena todos os cards (tarefas) do sistema
     * @param conn conexão ativa com o banco
     * @throws SQLException se não conseguir criar a tabela
     */
    private static void createCardsTable(Connection conn) throws SQLException {
        String createCardsSQL = """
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
            ) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci
            """;
        
        conn.createStatement().executeUpdate(createCardsSQL);
    }
    
    /**
     * Cria a tabela CARD_HISTORY se ela não existir
     * Esta tabela armazena o histórico completo de ações e movimentações dos cards
     * Essencial para relatórios de tempo e auditoria do sistema
     * @param conn conexão ativa com o banco
     * @throws SQLException se não conseguir criar a tabela
     */
    private static void createCardHistoryTable(Connection conn) throws SQLException {
        String createCardHistorySQL = """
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
            ) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci
            """;
        
        conn.createStatement().executeUpdate(createCardHistorySQL);
    }
    
}