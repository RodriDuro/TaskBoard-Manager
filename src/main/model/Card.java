package main.model;

import java.time.LocalDateTime;
import java.util.List;

public class Card {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime creationDate;
    private boolean isBlocked;
    private String blockReason;
    private String unblockReason;
    private Long columnId;
    private List<CardHistory> cardHistory; // Opcional inicialmente
    
    // Construtor padrão
    public Card() {
        this.creationDate = LocalDateTime.now();
        this.isBlocked = false;
    }

    // Construtor com parâmetros essenciais
    public Card(String title, String description, Long columnId) {
        this.title = title;
        this.description = description;
        this.columnId = columnId;
        this.creationDate = LocalDateTime.now();
        this.isBlocked = false;
    }

    // Construtor completo
    public Card(Long id, String title, String description, LocalDateTime creationDate, 
               boolean isBlocked, String blockReason, String unblockReason, Long columnId, 
               List<CardHistory> cardHistory) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.creationDate = creationDate;
        this.isBlocked = isBlocked;
        this.blockReason = blockReason;
        this.unblockReason = unblockReason;
        this.columnId = columnId;
        this.cardHistory = cardHistory;
    }
    
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public LocalDateTime getCreationDate() {
        return creationDate;
    }
    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }
    public boolean isBlocked() {
        return isBlocked;
    }
    public void setBlocked(boolean isBlocked) {
        this.isBlocked = isBlocked;
    }
    public String getBlockReason() {
        return blockReason;
    }
    public void setBlockReason(String blockReason) {
        this.blockReason = blockReason;
    }
    public String getUnblockReason() {
        return unblockReason;
    }
    public void setUnblockReason(String unblockReason) {
        this.unblockReason = unblockReason;
    }
    public Long getColumnId() {
        return columnId;
    }
    public void setColumnId(Long columnId) {
        this.columnId = columnId;
    }
    public List<CardHistory> getCardHistory() {
        return cardHistory;
    }
    public void setCardHistory(List<CardHistory> cardHistory) {
        this.cardHistory = cardHistory;
    }
    
    // Métodos utilitários (bloquear, desbloquear)
    
    /**
     * Bloqueia o card com um motivo obrigatório
     * @param reason motivo do bloqueio (obrigatório)
     * @throws IllegalArgumentException se o motivo for null ou vazio
     * @throws IllegalStateException se o card já estiver bloqueado
     */
    public void block(String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Motivo do bloqueio é obrigatório");
        }
        if (this.isBlocked) {
            throw new IllegalStateException("Card já está bloqueado");
        }
        
        this.isBlocked = true;
        this.blockReason = reason.trim();
        this.unblockReason = null; // Limpa desbloqueio anterior
    }
    
    /**
     * Desbloqueia o card com um motivo obrigatório
     * @param reason motivo do desbloqueio (obrigatório)
     * @throws IllegalArgumentException se o motivo for null ou vazio
     * @throws IllegalStateException se o card não estiver bloqueado
     */
    public void unblock(String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Motivo do desbloqueio é obrigatório");
        }
        if (!this.isBlocked) {
            throw new IllegalStateException("Card não está bloqueado");
        }
        
        this.isBlocked = false;
        this.unblockReason = reason.trim();
        // blockReason fica mantido para histórico
    }
    
    /**
     * Verifica se o card pode ser movido
     * @return true se o card não estiver bloqueado
     */
    public boolean canBeMoved() {
        return !this.isBlocked;
    }
    
    /**
     * Valida se o card pode ser movido, lançando exceção se não puder
     * @throws IllegalStateException se o card estiver bloqueado
     */
    public void validateMove() {
        if (this.isBlocked) {
            throw new IllegalStateException("Card bloqueado não pode ser movido. Motivo: " + this.blockReason);
        }
    }
    
    @Override
    public String toString() {
        return "Card{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", isBlocked=" + isBlocked +
                ", columnId=" + columnId +
                '}';
    }
}

