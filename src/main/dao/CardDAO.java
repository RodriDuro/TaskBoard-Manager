package main.dao;

import main.model.Card;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para a entidade Card
 * Responsável por todas as operações de banco de dados relacionadas aos cards
 * 
 * @author TaskBoardManager
 * @version 1.0
 * @since 2025-08-02
 */
public class CardDAO {
    
    /**
     * Salva um novo card no banco de dados
     * @param card Card a ser salvo
     * @return Card com ID gerado pelo banco, ou null se houver erro
     * @throws SQLException em caso de erro de banco de dados
     */
    public Card save(Card card) throws SQLException {
        String sql = "INSERT INTO cards (title, description, column_id, is_blocked, block_reason, creation_date) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, card.getTitle());
            stmt.setString(2, card.getDescription());
            stmt.setLong(3, card.getColumnId());
            stmt.setBoolean(4, card.isBlocked());
            stmt.setString(5, card.getBlockReason());
            stmt.setTimestamp(6, Timestamp.valueOf(card.getCreationDate()));
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        card.setId(generatedKeys.getLong(1));
                        return card;
                    }
                }
            }
            
            return null;
        }
    }
    
    /**
     * Busca um card pelo seu ID
     * @param id ID do card a ser buscado
     * @return Card encontrado ou null se não existir
     * @throws SQLException em caso de erro de banco de dados
     */
    public Card findById(Long id) throws SQLException {
        String sql = "SELECT id, title, description, column_id, is_blocked, block_reason, creation_date FROM cards WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return createCardFromResultSet(rs);
                }
            }
        }
        
        return null;
    }
    
    /**
     * Busca todos os cards de uma coluna
     * @param columnId ID da coluna
     * @return Lista de cards da coluna
     * @throws SQLException em caso de erro de banco de dados
     */
    public List<Card> findByColumnId(Long columnId) throws SQLException {
        List<Card> cards = new ArrayList<>();
        String sql = "SELECT id, title, description, column_id, is_blocked, block_reason, creation_date FROM cards WHERE column_id = ? ORDER BY creation_date";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, columnId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Card card = createCardFromResultSet(rs);
                    cards.add(card);
                }
            }
        }
        
        return cards;
    }
    
    /**
     * Busca todos os cards de um board
     * @param boardId ID do board
     * @return Lista de cards do board
     * @throws SQLException em caso de erro de banco de dados
     */
    public List<Card> findByBoardId(Long boardId) throws SQLException {
        List<Card> cards = new ArrayList<>();
        String sql = """
            SELECT c.id, c.title, c.description, c.column_id, c.is_blocked, c.block_reason, c.creation_date 
            FROM cards c 
            INNER JOIN columns col ON c.column_id = col.id 
            WHERE col.board_id = ? 
            ORDER BY col.order_position, c.creation_date
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, boardId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Card card = createCardFromResultSet(rs);
                    cards.add(card);
                }
            }
        }
        
        return cards;
    }
    
    /**
     * Atualiza um card existente
     * @param card Card com dados atualizados
     * @return true se a atualização foi bem-sucedida, false caso contrário
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean update(Card card) throws SQLException {
        String sql = "UPDATE cards SET title = ?, description = ?, column_id = ?, is_blocked = ?, block_reason = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, card.getTitle());
            stmt.setString(2, card.getDescription());
            stmt.setLong(3, card.getColumnId());
            stmt.setBoolean(4, card.isBlocked());
            stmt.setString(5, card.getBlockReason());
            stmt.setLong(6, card.getId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Move um card para outra coluna
     * @param cardId ID do card
     * @param newColumnId ID da nova coluna
     * @return true se a movimentação foi bem-sucedida, false caso contrário
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean moveToColumn(Long cardId, Long newColumnId) throws SQLException {
        String sql = "UPDATE cards SET column_id = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, newColumnId);
            stmt.setLong(2, cardId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Exclui um card pelo ID
     * @param id ID do card a ser excluído
     * @return true se a exclusão foi bem-sucedida, false caso contrário
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM cards WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Busca cards bloqueados de um board
     * @param boardId ID do board
     * @return Lista de cards bloqueados
     * @throws SQLException em caso de erro de banco de dados
     */
    public List<Card> findBlockedCardsByBoardId(Long boardId) throws SQLException {
        List<Card> cards = new ArrayList<>();
        String sql = """
            SELECT c.id, c.title, c.description, c.column_id, c.is_blocked, c.block_reason, c.creation_date 
            FROM cards c 
            INNER JOIN columns col ON c.column_id = col.id 
            WHERE col.board_id = ? AND c.is_blocked = true 
            ORDER BY c.creation_date
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, boardId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Card card = createCardFromResultSet(rs);
                    cards.add(card);
                }
            }
        }
        
        return cards;
    }
    
    /**
     * Método auxiliar para criar objeto Card a partir do ResultSet
     * @param rs ResultSet com dados do card
     * @return Card criado
     * @throws SQLException em caso de erro ao acessar dados
     */
    private Card createCardFromResultSet(ResultSet rs) throws SQLException {
        Card card = new Card();
        card.setId(rs.getLong("id"));
        card.setTitle(rs.getString("title"));
        card.setDescription(rs.getString("description"));
        card.setColumnId(rs.getLong("column_id"));
        card.setBlocked(rs.getBoolean("is_blocked"));
        card.setBlockReason(rs.getString("block_reason"));
        card.setCreationDate(rs.getTimestamp("creation_date").toLocalDateTime());
        
        return card;
    }
}
