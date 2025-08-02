package main.dao;

import main.model.CardHistory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para a entidade CardHistory
 * Responsável por todas as operações de banco de dados relacionadas ao histórico de cards
 * 
 * @author TaskBoardManager
 * @version 1.0
 * @since 2025-08-02
 */
public class CardHistoryDAO {
    
    /**
     * Salva um novo registro de histórico no banco de dados
     * @param history Histórico a ser salvo
     * @return CardHistory com ID gerado pelo banco, ou null se houver erro
     * @throws SQLException em caso de erro de banco de dados
     */
    public CardHistory save(CardHistory history) throws SQLException {
        String sql = "INSERT INTO card_history (card_id, action, from_column_id, to_column_id, details, timestamp) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, history.getCardId());
            stmt.setString(2, history.getAction());
            stmt.setObject(3, history.getFromColumnId(), Types.BIGINT);
            stmt.setObject(4, history.getToColumnId(), Types.BIGINT);
            stmt.setString(5, history.getDetails());
            stmt.setTimestamp(6, Timestamp.valueOf(history.getTimestamp()));
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        history.setId(generatedKeys.getLong(1));
                        return history;
                    }
                }
            }
            
            return null;
        }
    }
    
    /**
     * Busca todo o histórico de um card
     * @param cardId ID do card
     * @return Lista de histórico ordenada por timestamp
     * @throws SQLException em caso de erro de banco de dados
     */
    public List<CardHistory> findByCardId(Long cardId) throws SQLException {
        List<CardHistory> histories = new ArrayList<>();
        String sql = "SELECT id, card_id, action, from_column_id, to_column_id, details, timestamp FROM card_history WHERE card_id = ? ORDER BY timestamp";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, cardId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CardHistory history = createHistoryFromResultSet(rs);
                    histories.add(history);
                }
            }
        }
        
        return histories;
    }
    
    /**
     * Busca histórico de todos os cards de um board
     * @param boardId ID do board
     * @return Lista de histórico ordenada por timestamp
     * @throws SQLException em caso de erro de banco de dados
     */
    public List<CardHistory> findByBoardId(Long boardId) throws SQLException {
        List<CardHistory> histories = new ArrayList<>();
        String sql = """
            SELECT ch.id, ch.card_id, ch.action, ch.from_column_id, ch.to_column_id, ch.details, ch.timestamp 
            FROM card_history ch 
            INNER JOIN cards c ON ch.card_id = c.id 
            INNER JOIN columns col ON c.column_id = col.id 
            WHERE col.board_id = ? 
            ORDER BY ch.timestamp
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, boardId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CardHistory history = createHistoryFromResultSet(rs);
                    histories.add(history);
                }
            }
        }
        
        return histories;
    }
    
    /**
     * Busca histórico de bloqueios/desbloqueios de um board
     * @param boardId ID do board
     * @return Lista de histórico de bloqueios
     * @throws SQLException em caso de erro de banco de dados
     */
    public List<CardHistory> findBlockHistoryByBoardId(Long boardId) throws SQLException {
        List<CardHistory> histories = new ArrayList<>();
        String sql = """
            SELECT ch.id, ch.card_id, ch.action, ch.from_column_id, ch.to_column_id, ch.details, ch.timestamp 
            FROM card_history ch 
            INNER JOIN cards c ON ch.card_id = c.id 
            INNER JOIN columns col ON c.column_id = col.id 
            WHERE col.board_id = ? AND ch.action IN ('BLOCK', 'UNBLOCK') 
            ORDER BY ch.timestamp
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, boardId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CardHistory history = createHistoryFromResultSet(rs);
                    histories.add(history);
                }
            }
        }
        
        return histories;
    }
    
    /**
     * Método auxiliar para criar objeto CardHistory a partir do ResultSet
     * @param rs ResultSet com dados do histórico
     * @return CardHistory criado
     * @throws SQLException em caso de erro ao acessar dados
     */
    private CardHistory createHistoryFromResultSet(ResultSet rs) throws SQLException {
        CardHistory history = new CardHistory();
        history.setId(rs.getLong("id"));
        history.setCardId(rs.getLong("card_id"));
        history.setAction(rs.getString("action"));
        
        // Campos nullable
        Long fromColumnId = rs.getLong("from_column_id");
        if (!rs.wasNull()) {
            history.setFromColumnId(fromColumnId);
        }
        
        Long toColumnId = rs.getLong("to_column_id");
        if (!rs.wasNull()) {
            history.setToColumnId(toColumnId);
        }
        
        history.setDetails(rs.getString("details"));
        history.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
        
        return history;
    }
}
