package main.service;

import main.dao.CardDAO;
import main.dao.ColumnDAO;
import main.dao.CardHistoryDAO;
import main.model.Card;
import main.model.Column;
import main.model.ColumnType;
import main.model.CardHistory;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service para operações relacionadas a cards
 * Contém a lógica de negócio para movimentação, bloqueio e manipulação de cards
 * 
 * @author TaskBoardManager
 * @version 2.0
 * @since 2025-08-02
 */
public class CardService {
    
    private final CardDAO cardDAO;
    private final ColumnDAO columnDAO;
    private final CardHistoryDAO historyDAO;
    
    /**
     * Construtor do CardService
     */
    public CardService() {
        this.cardDAO = new CardDAO();
        this.columnDAO = new ColumnDAO();
        this.historyDAO = new CardHistoryDAO();
    }
    
    /**
     * Cria um novo card
     * @param title Título do card
     * @param description Descrição do card
     * @param columnId ID da coluna inicial
     * @return Card criado
     * @throws IllegalArgumentException se dados inválidos
     * @throws SQLException em caso de erro de banco de dados
     */
    public Card createCard(String title, String description, Long columnId) throws SQLException {
        // Validações
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Título do card é obrigatório");
        }
        
        if (columnId == null) {
            throw new IllegalArgumentException("Coluna é obrigatória");
        }
        
        Column column = columnDAO.findById(columnId);
        if (column == null) {
            throw new IllegalArgumentException("Coluna não encontrada");
        }
        
        // Criar card
        Card card = new Card();
        card.setTitle(title.trim());
        card.setDescription(description != null ? description.trim() : "");
        card.setColumnId(columnId);
        card.setCreationDate(LocalDateTime.now());
        card.setBlocked(false);
        
        Card savedCard = cardDAO.save(card);
        if (savedCard == null) {
            throw new SQLException("Erro ao salvar card");
        }
        
        // Registrar histórico de criação
        CardHistory history = new CardHistory();
        history.setCardId(savedCard.getId());
        history.setAction("CREATED");
        history.setToColumnId(columnId);
        history.setTimestamp(LocalDateTime.now());
        historyDAO.save(history);
        
        return savedCard;
    }
    
    /**
     * Move um card para outra coluna
     * @param cardId ID do card
     * @param targetColumnId ID da coluna destino
     * @return true se movido com sucesso
     * @throws IllegalArgumentException se movimento inválido
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean moveCard(Long cardId, Long targetColumnId) throws SQLException {
        // Validações
        if (cardId == null || targetColumnId == null) {
            throw new IllegalArgumentException("Card e coluna são obrigatórios");
        }
        
        Card card = cardDAO.findById(cardId);
        if (card == null) {
            throw new IllegalArgumentException("Card não encontrado");
        }
        
        if (card.isBlocked()) {
            throw new IllegalArgumentException("Card está bloqueado e não pode ser movido");
        }
        
        Column currentColumn = columnDAO.findById(card.getColumnId());
        Column targetColumn = columnDAO.findById(targetColumnId);
        
        if (currentColumn == null || targetColumn == null) {
            throw new IllegalArgumentException("Coluna não encontrada");
        }
        
        // Validar movimento
        if (!isValidMovement(currentColumn, targetColumn)) {
            throw new IllegalArgumentException("Movimento não permitido entre essas colunas");
        }
        
        // Executar movimento
        Long previousColumnId = card.getColumnId();
        boolean moved = cardDAO.moveToColumn(cardId, targetColumnId);
        
        if (moved) {
            // Registrar histórico
            CardHistory history = new CardHistory();
            history.setCardId(cardId);
            history.setAction("MOVED");
            history.setFromColumnId(previousColumnId);
            history.setToColumnId(targetColumnId);
            history.setDetails("Card movido via interface"); // Definir o campo details
            history.setTimestamp(LocalDateTime.now());
            historyDAO.save(history);
        }
        
        return moved;
    }
    
    /**
     * Bloqueia um card
     * @param cardId ID do card
     * @param reason Motivo do bloqueio
     * @return true se bloqueado com sucesso
     * @throws IllegalArgumentException se dados inválidos
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean blockCard(Long cardId, String reason) throws SQLException {
        if (cardId == null) {
            throw new IllegalArgumentException("Card é obrigatório");
        }
        
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Motivo do bloqueio é obrigatório");
        }
        
        Card card = cardDAO.findById(cardId);
        if (card == null) {
            throw new IllegalArgumentException("Card não encontrado");
        }
        
        if (card.isBlocked()) {
            throw new IllegalArgumentException("Card já está bloqueado");
        }
        
        // Bloquear card
        card.setBlocked(true);
        card.setBlockReason(reason.trim());
        boolean blocked = cardDAO.update(card);
        
        if (blocked) {
            // Registrar histórico
            CardHistory history = new CardHistory();
            history.setCardId(cardId);
            history.setAction("BLOCKED");
            history.setDetails(reason.trim());
            history.setTimestamp(LocalDateTime.now());
            historyDAO.save(history);
        }
        
        return blocked;
    }
    
    /**
     * Desbloqueia um card
     * @param cardId ID do card
     * @param reason Motivo do desbloqueio
     * @return true se desbloqueado com sucesso
     * @throws IllegalArgumentException se dados inválidos
     * @throws SQLException em caso de erro de banco de dados
     */
    public boolean unblockCard(Long cardId, String reason) throws SQLException {
        if (cardId == null) {
            throw new IllegalArgumentException("Card é obrigatório");
        }
        
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Motivo do desbloqueio é obrigatório");
        }
        
        Card card = cardDAO.findById(cardId);
        if (card == null) {
            throw new IllegalArgumentException("Card não encontrado");
        }
        
        if (!card.isBlocked()) {
            throw new IllegalArgumentException("Card não está bloqueado");
        }
        
        // Desbloquear card
        card.setBlocked(false);
        card.setBlockReason(null);
        card.setUnblockReason(reason.trim());
        boolean unblocked = cardDAO.update(card);
        
        if (unblocked) {
            // Registrar histórico
            CardHistory history = new CardHistory();
            history.setCardId(cardId);
            history.setAction("UNBLOCKED");
            history.setDetails(reason.trim());
            history.setTimestamp(LocalDateTime.now());
            historyDAO.save(history);
        }
        
        return unblocked;
    }
    
    /**
     * Busca cards de uma coluna
     * @param columnId ID da coluna
     * @return Lista de cards
     * @throws SQLException em caso de erro de banco de dados
     */
    public List<Card> findCardsByColumn(Long columnId) throws SQLException {
        if (columnId == null) {
            throw new IllegalArgumentException("Coluna é obrigatória");
        }
        
        return cardDAO.findByColumnId(columnId);
    }
    
    /**
     * Busca cards de um board
     * @param boardId ID do board
     * @return Lista de cards
     * @throws SQLException em caso de erro de banco de dados
     */
    public List<Card> findCardsByBoard(Long boardId) throws SQLException {
        if (boardId == null) {
            throw new IllegalArgumentException("Board é obrigatório");
        }
        
        return cardDAO.findByBoardId(boardId);
    }
    
    /**
     * Busca cards bloqueados de um board
     * @param boardId ID do board
     * @return Lista de cards bloqueados
     * @throws SQLException em caso de erro de banco de dados
     */
    public List<Card> findBlockedCards(Long boardId) throws SQLException {
        if (boardId == null) {
            throw new IllegalArgumentException("Board é obrigatório");
        }
        
        return cardDAO.findBlockedCardsByBoardId(boardId);
    }
    
    /**
     * Valida se o movimento entre colunas é permitido
     * @param fromColumn Coluna origem
     * @param toColumn Coluna destino
     * @return true se movimento válido
     */
    /**
     * Valida se um movimento entre colunas é permitido
     * Agora com regras mais flexíveis permitindo retrabalho e reativação
     */
    private boolean isValidMovement(Column fromColumn, Column toColumn) {
        // Não permitir movimento para a mesma coluna
        if (fromColumn.getId().equals(toColumn.getId())) {
            return false;
        }
        
        // CANCELADO pode ir para qualquer coluna (reativação/retrabalho)
        if (fromColumn.getType() == ColumnType.CANCELADO) {
            return true;
        }
        
        // FINAL pode ir para qualquer coluna exceto ele mesmo (retrabalho)
        if (fromColumn.getType() == ColumnType.FINAL) {
            return toColumn.getType() != ColumnType.FINAL;
        }
        
        // Qualquer coluna pode receber de outras (fluxo flexível)
        // INICIAL pode ir para qualquer lugar
        if (fromColumn.getType() == ColumnType.INICIAL) {
            return true;
        }
        
        // PENDENTE pode ir para qualquer lugar
        if (fromColumn.getType() == ColumnType.PENDENTE) {
            return true;
        }
        
        // Por padrão, permitir movimento (abordagem flexível)
        return true;
    }
}
