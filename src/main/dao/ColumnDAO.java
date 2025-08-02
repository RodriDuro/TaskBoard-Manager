package main.dao;

import main.model.Column;
import main.model.ColumnType;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para a entidade Column
 * Responsável por todas as operações de banco de dados relacionadas às colunas
 * 
 * @author TaskBoardManager
 * @version 1.0
 * @since 2025-08-02
 */
public class ColumnDAO {
    
    /**
     * Salva uma nova coluna no banco de dados
     * @param column Coluna a ser salva
     * @return Column com ID gerado pelo banco, ou null se houver erro
     * @throws SQLException em caso de erro de banco de dados
     */
    public Column save(Column column) throws SQLException {
        String sql = "INSERT INTO columns (board_id, name, type, order_position) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, column.getBoardId());
            stmt.setString(2, column.getName());
            stmt.setString(3, column.getType().name());
            stmt.setInt(4, column.getOrder());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        column.setId(generatedKeys.getLong(1));
                        return column;
                    }
                }
            }
            
            return null;
        }
    }
    
    /**
     * Busca uma coluna pelo seu ID
     * @param id ID da coluna a ser buscada
     * @return Column encontrada ou null se não existir
     * @throws SQLException em caso de erro de banco de dados
     */
    public Column findById(Long id) throws SQLException {
        String sql = "SELECT id, board_id, name, type, order_position FROM columns WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return createColumnFromResultSet(rs);
                }
            }
        }
        
        return null;
    }
    
    /**
     * Busca todas as colunas de um board ordenadas por posição
     * @param boardId ID do board
     * @return Lista de colunas ordenadas por posição
     * @throws SQLException em caso de erro de banco de dados
     */
    public List<Column> findByBoardId(Long boardId) throws SQLException {
        List<Column> columns = new ArrayList<>();
        String sql = "SELECT id, board_id, name, type, order_position FROM columns WHERE board_id = ? ORDER BY order_position";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, boardId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Column column = createColumnFromResultSet(rs);
                    columns.add(column);
                }
            }
        }
        
        return columns;
    }
    
    /**
     * Atualiza uma coluna existente
     * @param column Coluna com dados atualizados
     * @return true se a atualização foi bem-sucedida, false caso contrário
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean update(Column column) throws SQLException {
        String sql = "UPDATE columns SET name = ?, type = ?, order_position = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, column.getName());
            stmt.setString(2, column.getType().name());
            stmt.setInt(3, column.getOrder());
            stmt.setLong(4, column.getId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Exclui uma coluna pelo ID
     * @param id ID da coluna a ser excluída
     * @return true se a exclusão foi bem-sucedida, false caso contrário
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM columns WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Conta quantos cards existem em uma coluna
     * @param columnId ID da coluna
     * @return Número de cards na coluna
     * @throws SQLException em caso de erro de banco de dados
     */
    public int countCards(Long columnId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cards WHERE column_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, columnId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Método auxiliar para criar objeto Column a partir do ResultSet
     * @param rs ResultSet com dados da coluna
     * @return Column criada
     * @throws SQLException em caso de erro ao acessar dados
     */
    private Column createColumnFromResultSet(ResultSet rs) throws SQLException {
        Column column = new Column();
        column.setId(rs.getLong("id"));
        column.setBoardId(rs.getLong("board_id"));
        column.setName(rs.getString("name"));
        column.setType(ColumnType.valueOf(rs.getString("type")));
        column.setOrder(rs.getInt("order_position"));
        
        return column;
    }
}
