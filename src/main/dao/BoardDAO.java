package main.dao;

import main.model.Board;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para a entidade Board
 * Responsável por todas as operações de banco de dados relacionadas aos boards
 * 
 * <p>Esta classe implementa o padrão DAO (Data Access Object) para isolar
 * a lógica de acesso aos dados da camada de negócio. Fornece métodos para:</p>
 * <ul>
 *   <li>CRUD básico de boards (Create, Read, Update, Delete)</li>
 *   <li>Validações de duplicidade de nome</li>
 *   <li>Consultas específicas como contagem de cards</li>
 *   <li>Buscas por critérios diversos</li>
 * </ul>
 * 
 * <p>Utiliza PreparedStatement para proteção contra SQL Injection e
 * try-with-resources para gerenciamento automático de conexões.</p>
 * 
 * @author TaskBoardManager
 * @version 1.0
 * @since 2025-08-02
 * @see Board
 * @see DatabaseConnection
 */
public class BoardDAO {
    
    /**
     * Salva um novo board no banco de dados
     * @param board Board a ser salvo
     * @return Board com ID gerado pelo banco, ou null se houver erro
     * @throws SQLException em caso de erro de banco de dados
     */
    public Board save(Board board) throws SQLException {
        // SQL para inserir um novo board na tabela boards
        String sql = "INSERT INTO boards (name, creation_date) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            // Define os parâmetros do PreparedStatement
            stmt.setString(1, board.getName());
            stmt.setTimestamp(2, Timestamp.valueOf(board.getCreationDate()));
            
            // Executa a inserção
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Recupera o ID gerado automaticamente pelo banco
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        board.setId(generatedKeys.getLong(1));
                        return board;
                    }
                }
            }
            
            return null; // Falha ao inserir
        }
    }
    
    /**
     * Busca um board pelo seu ID
     * @param id ID do board a ser buscado
     * @return Board encontrado ou null se não existir
     * @throws SQLException em caso de erro de banco de dados
     */
    public Board findById(Long id) throws SQLException {
        String sql = "SELECT id, name, creation_date FROM boards WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return createBoardFromResultSet(rs);
                }
            }
        }
        
        return null; // Board não encontrado
    }
    
    /**
     * Busca um board pelo nome
     * @param name Nome do board a ser buscado
     * @return Board encontrado ou null se não existir
     * @throws SQLException em caso de erro de banco de dados
     */
    public Board findByName(String name) throws SQLException {
        String sql = "SELECT id, name, creation_date FROM boards WHERE name = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return createBoardFromResultSet(rs);
                }
            }
        }
        
        return null; // Board não encontrado
    }
    
    /**
     * Busca todos os boards do sistema
     * @return Lista de todos os boards
     * @throws SQLException em caso de erro de banco de dados
     */
    public List<Board> findAll() throws SQLException {
        List<Board> boards = new ArrayList<>();
        String sql = "SELECT id, name, creation_date FROM boards ORDER BY name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Board board = createBoardFromResultSet(rs);
                boards.add(board);
            }
        }
        
        return boards;
    }
    
    /**
     * Verifica se já existe um board com o nome especificado
     * @param name Nome a ser verificado
     * @return true se já existe, false caso contrário
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean existsByName(String name) throws SQLException {
        String sql = "SELECT COUNT(*) FROM boards WHERE name = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    /**
     * Verifica se já existe um board com o nome especificado, excluindo um ID específico
     * Útil para validação durante atualizações
     * @param name Nome a ser verificado
     * @param excludeId ID a ser excluído da verificação
     * @return true se já existe, false caso contrário
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean existsByNameExcludingId(String name, Long excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM boards WHERE name = ? AND id != ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            stmt.setLong(2, excludeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    /**
     * Atualiza um board existente
     * @param board Board com dados atualizados
     * @return true se a atualização foi bem-sucedida, false caso contrário
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean update(Board board) throws SQLException {
        String sql = "UPDATE boards SET name = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, board.getName());
            stmt.setLong(2, board.getId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Exclui um board pelo ID
     * ATENÇÃO: Esta operação irá excluir em cascata todas as colunas e cards relacionados
     * @param id ID do board a ser excluído
     * @return true se a exclusão foi bem-sucedida, false caso contrário
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM boards WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Conta quantos cards existem em um board
     * @param boardId ID do board
     * @return Número total de cards no board
     * @throws SQLException em caso de erro de banco de dados
     */
    public int countCards(Long boardId) throws SQLException {
        String sql = """
            SELECT COUNT(c.id) 
            FROM cards c 
            INNER JOIN columns col ON c.column_id = col.id 
            WHERE col.board_id = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, boardId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Método auxiliar para criar objeto Board a partir do ResultSet
     * @param rs ResultSet com dados do board
     * @return Board criado
     * @throws SQLException em caso de erro ao acessar dados
     */
    private Board createBoardFromResultSet(ResultSet rs) throws SQLException {
        Board board = new Board();
        board.setId(rs.getLong("id"));
        board.setName(rs.getString("name"));
        board.setCreationDate(rs.getTimestamp("creation_date").toLocalDateTime());
        
        // Note: As colunas serão carregadas separadamente pelo ColumnDAO quando necessário
        // para evitar consultas desnecessárias e manter a performance
        
        return board;
    }
}