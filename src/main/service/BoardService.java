package main.service;

import main.dao.BoardDAO;
import main.dao.ColumnDAO;
import main.model.Board;
import main.model.Column;
import main.model.ColumnType;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 * Service para operações relacionadas a boards
 * Contém a lógica de negócio para criação, validação e manipulação de boards
 * 
 * @author TaskBoardManager
 * @version 2.0
 * @since 2025-08-02
 */
public class BoardService {
    
    private final BoardDAO boardDAO;
    private final ColumnDAO columnDAO;
    
    /**
     * Construtor do BoardService
     */
    public BoardService() {
        this.boardDAO = new BoardDAO();
        this.columnDAO = new ColumnDAO();
    }
    
    /**
     * Cria um novo board com estrutura padrão de colunas
     * @param name Nome do board
     * @return Board criado ou null se houver erro
     * @throws IllegalArgumentException se o nome for inválido ou já existir
     * @throws SQLException em caso de erro de banco de dados
     */
    public Board createBoard(String name) throws SQLException {
        // Validações
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do board é obrigatório");
        }
        
        if (boardDAO.existsByName(name.trim())) {
            throw new IllegalArgumentException("Já existe um board com este nome");
        }
        
        // Criar board
        Board board = new Board();
        board.setName(name.trim());
        board.setCreationDate(LocalDateTime.now());
        
        Board savedBoard = boardDAO.save(board);
        if (savedBoard == null) {
            throw new SQLException("Erro ao salvar board");
        }
        
        // Criar estrutura padrão de colunas
        createDefaultColumns(savedBoard.getId());
        
        return savedBoard;
    }
    
    /**
     * Busca um board pelo ID
     * @param id ID do board
     * @return Board encontrado ou null
     * @throws SQLException em caso de erro de banco de dados
     */
    public Board findBoardById(Long id) throws SQLException {
        if (id == null) {
            return null;
        }
        
        Board board = boardDAO.findById(id);
        if (board != null) {
            // Carregar colunas do board
            List<Column> columns = columnDAO.findByBoardId(id);
            board.setColumns(columns);
        }
        
        return board;
    }
    
    /**
     * Lista todos os boards
     * @return Lista de boards
     * @throws SQLException em caso de erro de banco de dados
     */
    public List<Board> findAllBoards() throws SQLException {
        return boardDAO.findAll();
    }
    
    /**
     * Atualiza um board existente
     * @param board Board a ser atualizado
     * @return true se atualizado com sucesso
     * @throws IllegalArgumentException se dados inválidos
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean updateBoard(Board board) throws SQLException {
        if (board == null || board.getId() == null) {
            throw new IllegalArgumentException("Board inválido");
        }
        
        if (board.getName() == null || board.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do board é obrigatório");
        }
        
        // Verificar se nome já existe (excluindo o próprio board)
        if (boardDAO.existsByNameExcludingId(board.getName().trim(), board.getId())) {
            throw new IllegalArgumentException("Já existe um board com este nome");
        }
        
        board.setName(board.getName().trim());
        return boardDAO.update(board);
    }
    
    /**
     * Exclui um board
     * @param id ID do board a ser excluído
     * @return true se excluído com sucesso
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean deleteBoard(Long id) throws SQLException {
        if (id == null) {
            return false;
        }
        
        return boardDAO.delete(id);
    }
    
    /**
     * Verifica se um board tem cards
     * @param boardId ID do board
     * @return true se tem cards
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean hasCards(Long boardId) throws SQLException {
        if (boardId == null) {
            return false;
        }
        
        return boardDAO.countCards(boardId) > 0;
    }
    
    /**
     * Valida se a estrutura do board está correta
     * @param boardId ID do board
     * @return true se estrutura válida
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean validateBoardStructure(Long boardId) throws SQLException {
        if (boardId == null) {
            return false;
        }
        
        List<Column> columns = columnDAO.findByBoardId(boardId);
        
        if (columns.size() < 3) {
            return false; // Mínimo 3 colunas
        }
        
        // Verificar se tem pelo menos uma coluna de cada tipo obrigatório
        boolean hasInicial = false;
        boolean hasFinal = false;
        boolean hasCancelado = false;
        
        for (Column column : columns) {
            switch (column.getType()) {
                case INICIAL:
                    hasInicial = true;
                    break;
                case PENDENTE:
                    // Pode ter múltiplas colunas pendentes
                    break;
                case FINAL:
                    hasFinal = true;
                    break;
                case CANCELADO:
                    hasCancelado = true;
                    break;
            }
        }
        
        return hasInicial && hasFinal && hasCancelado;
    }
    
    /**
     * Cria estrutura padrão de colunas para um board
     * @param boardId ID do board
     * @throws SQLException em caso de erro de banco de dados
     */
    private void createDefaultColumns(Long boardId) throws SQLException {
        List<Column> defaultColumns = new ArrayList<>();
        
        // Coluna inicial (posição 1)
        Column inicial = new Column();
        inicial.setBoardId(boardId);
        inicial.setName("A Fazer");
        inicial.setType(ColumnType.INICIAL);
        inicial.setOrder(1);
        defaultColumns.add(inicial);
        
        // Coluna pendente (posição 2)
        Column pendente = new Column();
        pendente.setBoardId(boardId);
        pendente.setName("Em Progresso");
        pendente.setType(ColumnType.PENDENTE);
        pendente.setOrder(2);
        defaultColumns.add(pendente);
        
        // Coluna final (posição 3)
        Column finalCol = new Column();
        finalCol.setBoardId(boardId);
        finalCol.setName("Concluído");
        finalCol.setType(ColumnType.FINAL);
        finalCol.setOrder(3);
        defaultColumns.add(finalCol);
        
        // Coluna cancelado (posição 4)
        Column cancelado = new Column();
        cancelado.setBoardId(boardId);
        cancelado.setName("Cancelado");
        cancelado.setType(ColumnType.CANCELADO);
        cancelado.setOrder(4);
        defaultColumns.add(cancelado);
        
        // Salvar todas as colunas
        for (Column column : defaultColumns) {
            columnDAO.save(column);
        }
    }
}
