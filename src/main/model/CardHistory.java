package main.model;

import java.time.LocalDateTime;

/**
 * Classe que representa o histórico de movimentações e ações de um card
 * Essencial para rastreamento, auditoria e geração de relatórios
 */
public class CardHistory {
    private Long id;
    private Long cardId;                    // Referência ao card
    private Long fromColumnId;              // Coluna de origem (null se for criação)
    private Long toColumnId;                // Coluna de destino
    private String action;                  // Tipo de ação (CREATED, MOVED, BLOCKED, UNBLOCKED)
    private LocalDateTime timestamp;        // Quando a ação ocorreu
    private String details;                 // Detalhes adicionais (motivo do bloqueio, etc.)
    
    // Construtor padrão
    public CardHistory() {
        this.timestamp = LocalDateTime.now();
    }
    
    // Construtor para criação de card
    public CardHistory(Long cardId, Long toColumnId, String action) {
        this();
        this.cardId = cardId;
        this.toColumnId = toColumnId;
        this.action = action;
    }
    
    // Construtor para movimentação
    public CardHistory(Long cardId, Long fromColumnId, Long toColumnId, String action) {
        this();
        this.cardId = cardId;
        this.fromColumnId = fromColumnId;
        this.toColumnId = toColumnId;
        this.action = action;
    }
    
    // Construtor completo
    public CardHistory(Long cardId, Long fromColumnId, Long toColumnId, String action, String details) {
        this();
        this.cardId = cardId;
        this.fromColumnId = fromColumnId;
        this.toColumnId = toColumnId;
        this.action = action;
        this.details = details;
    }
    
    // Getters e Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getCardId() {
        return cardId;
    }
    
    public void setCardId(Long cardId) {
        this.cardId = cardId;
    }
    
    public Long getFromColumnId() {
        return fromColumnId;
    }
    
    public void setFromColumnId(Long fromColumnId) {
        this.fromColumnId = fromColumnId;
    }
    
    public Long getToColumnId() {
        return toColumnId;
    }
    
    public void setToColumnId(Long toColumnId) {
        this.toColumnId = toColumnId;
    }
    
    public String getAction() {
        return action;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getDetails() {
        return details;
    }
    
    public void setDetails(String details) {
        this.details = details;
    }
    
    // Métodos utilitários para criar históricos específicos
    
    /**
     * Cria um registro de criação de card
     */
    public static CardHistory createCreationHistory(Long cardId, Long initialColumnId) {
        return new CardHistory(cardId, initialColumnId, "CREATED");
    }
    
    /**
     * Cria um registro de movimentação de card
     */
    public static CardHistory createMoveHistory(Long cardId, Long fromColumnId, Long toColumnId) {
        return new CardHistory(cardId, fromColumnId, toColumnId, "MOVED");
    }
    
    /**
     * Cria um registro de bloqueio de card
     */
    public static CardHistory createBlockHistory(Long cardId, Long columnId, String reason) {
        CardHistory history = new CardHistory(cardId, null, columnId, "BLOCKED");
        history.setDetails(reason);
        return history;
    }
    
    /**
     * Cria um registro de desbloqueio de card
     */
    public static CardHistory createUnblockHistory(Long cardId, Long columnId, String reason) {
        CardHistory history = new CardHistory(cardId, null, columnId, "UNBLOCKED");
        history.setDetails(reason);
        return history;
    }
    
    /**
     * Cria um registro de cancelamento de card
     */
    public static CardHistory createCancelHistory(Long cardId, Long fromColumnId, Long cancelColumnId) {
        return new CardHistory(cardId, fromColumnId, cancelColumnId, "CANCELLED");
    }
    
    @Override
    public String toString() {
        return "CardHistory{" +
                "id=" + id +
                ", cardId=" + cardId +
                ", action='" + action + '\'' +
                ", timestamp=" + timestamp +
                ", fromColumn=" + fromColumnId +
                ", toColumn=" + toColumnId +
                '}';
    }
}

