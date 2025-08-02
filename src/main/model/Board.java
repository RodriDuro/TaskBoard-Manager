package main.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class Board {
    private Long id;
    private String name;
    private LocalDateTime creationDate;
    private List<Column> columns;
    
    public Board() {
        this.columns = new ArrayList<>();
    }

    public Board(Long id, String name, LocalDateTime creationDate) {
        this();
        this.id = id;
        this.name = name;
        this.creationDate = creationDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public List<Column> getColumns() {
        return columns;
    }

    public void setColumns(List<Column> columns) {
        this.columns = columns;
    }

    // Métodos utilitários para validar estrutura
    // Métodos para gerenciar colunas

    /**
     * Valida se a estrutura do board está correta
     * @return true se a estrutura é válida, false caso contrário
     */
    public boolean isValidStructure(){
        // 1. Verificar quantidade mínima de colunas
        if (columns == null || columns.size() < 3){
            return false;
        }
        
        // 2. Ordenar colunas por order para garantir sequência
        columns.sort((c1, c2) -> Integer.compare(c1.getOrder(), c2.getOrder()));
        
        // 3. Contar tipos de coluna
        int inicialCount = 0;
        int finalCount = 0;
        int canceladoCount = 0;
        
        for (Column column : columns) {
            switch (column.getType()) {
                case INICIAL:
                    inicialCount++;
                    break;
                case FINAL:
                    finalCount++;
                    break;
                case CANCELADO:
                    canceladoCount++;
                    break;
                case PENDENTE:
                    // Não precisa contar PENDENTE para validação básica
                    break;
            }
        }
        
        // 4. Verificar se tem exatamente 1 de cada tipo obrigatório
        if (inicialCount != 1 || finalCount != 1 || canceladoCount != 1) {
            return false;
        }
        
        // 5. Verificar posições obrigatórias
        // Primeira coluna deve ser INICIAL
        if (columns.get(0).getType() != ColumnType.INICIAL) {
            return false;
        }
        
        // Última coluna deve ser CANCELADO
        if (columns.get(columns.size() - 1).getType() != ColumnType.CANCELADO) {
            return false;
        }
        
        // Penúltima coluna deve ser FINAL
        if (columns.get(columns.size() - 2).getType() != ColumnType.FINAL) {
            return false;
        }
        
        // 6. Verificar se colunas intermediárias são PENDENTE
        for (int i = 1; i < columns.size() - 2; i++) {
            if (columns.get(i).getType() != ColumnType.PENDENTE) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Conta quantas colunas existem de um tipo específico
     * @param type tipo da coluna a ser contada
     * @return quantidade de colunas do tipo especificado
     */
    public int countColumnsByType(ColumnType type) {
        if (columns == null) {
            return 0;
        }
        
        int count = 0;
        for (Column column : columns) {
            if (column.getType() == type) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Busca uma coluna por tipo
     * @param type tipo da coluna a ser encontrada
     * @return primeira coluna do tipo especificado ou null se não encontrar
     */
    public Column getColumnByType(ColumnType type) {
        if (columns == null) {
            return null;
        }
        
        for (Column column : columns) {
            if (column.getType() == type) {
                return column;
            }
        }
        return null;
    }
    
    /**
     * Valida a estrutura e lança exceção com mensagem explicativa se inválida
     * @throws IllegalStateException se a estrutura for inválida
     */
    public void validateStructure() {
        if (columns == null || columns.size() < 3) {
            throw new IllegalStateException("Board deve ter pelo menos 3 colunas");
        }
        
        // Ordenar por order
        columns.sort((c1, c2) -> Integer.compare(c1.getOrder(), c2.getOrder()));
        
        // Verificar tipos obrigatórios
        if (countColumnsByType(ColumnType.INICIAL) != 1) {
            throw new IllegalStateException("Board deve ter exatamente 1 coluna do tipo INICIAL");
        }
        if (countColumnsByType(ColumnType.FINAL) != 1) {
            throw new IllegalStateException("Board deve ter exatamente 1 coluna do tipo FINAL");
        }
        if (countColumnsByType(ColumnType.CANCELADO) != 1) {
            throw new IllegalStateException("Board deve ter exatamente 1 coluna do tipo CANCELADO");
        }
        
        // Verificar posições
        if (columns.get(0).getType() != ColumnType.INICIAL) {
            throw new IllegalStateException("Primeira coluna deve ser do tipo INICIAL");
        }
        if (columns.get(columns.size() - 1).getType() != ColumnType.CANCELADO) {
            throw new IllegalStateException("Última coluna deve ser do tipo CANCELADO");
        }
        if (columns.get(columns.size() - 2).getType() != ColumnType.FINAL) {
            throw new IllegalStateException("Penúltima coluna deve ser do tipo FINAL");
        }
        
        // Verificar colunas intermediárias
        for (int i = 1; i < columns.size() - 2; i++) {
            if (columns.get(i).getType() != ColumnType.PENDENTE) {
                throw new IllegalStateException("Colunas entre INICIAL e FINAL devem ser do tipo PENDENTE");
            }
        }
    }
    
    @Override
    public String toString() {
        return name;
    }
}

