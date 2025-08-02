package main.model;

import java.util.List;

public class Column {
    private Long id;
    private String name;
    private int order;
    private ColumnType type;
    private Long boardId;
    private List<Card> cards;


    // Default constructor
    public Column() {}

    // Constructor with all parameters
    public Column(Long id, String name, int order, ColumnType type, Long boardId, List<Card> cards) {
        this.id = id;
        this.name = name;
        this.order = order;
        this.type = type;
        this.boardId = boardId;
        this.cards = cards;
    }

    // Constructor without id (for new columns)
    public Column(String name, int order, ColumnType type, Long boardId, List<Card> cards) {
        this.name = name;
        this.order = order;
        this.type = type;
        this.boardId = boardId;
        this.cards = cards;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getOrder() {
        return order;
    }

    public ColumnType getType() {
        return type;
    }

    public Long getBoardId() {
        return boardId;
    }

    public List<Card> getCards() {
        return cards;
    }

    // Setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public void setType(ColumnType type) {
        this.type = type;
    }

    public void setBoardId(Long boardId) {
        this.boardId = boardId;
    }

    public void setCards(List<Card> cards) {
        this.cards = cards;
    }

    // toString
    @Override
    public String toString() {
        return "Column{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", order=" + order +
                ", type=" + type +
                ", boardId=" + boardId +
                ", cards=" + cards +
                '}';
    }
}

