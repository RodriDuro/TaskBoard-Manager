package main.view;

import main.service.CardService;
import main.service.BoardService;
import main.model.Board;
import main.model.Card;
import main.model.Column;
import main.util.Logger;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Frame para visualização e manipulação de um board específico
 * Exibe colunas e cards em layout estilo Kanban
 * 
 * Versão 2.0 - Melhorias implementadas:
 * - Interface otimizada (1400x800 fixo, colunas 600px altura)
 * - Sistema completo de bloqueio/desbloqueio de cards
 * - Tooltips informativos com HTML responsivo
 * - Logs otimizados (apenas essenciais)
 * - Renderização de cards melhorada com indicadores visuais
 * - Remoção de funcionalidades de exemplo/demonstração
 * 
 * @author TaskBoardManager
 * @version 2.0
 * @since 2025-08-02
 */
public class BoardFrame extends JFrame {
    
    private final Board board;
    private final CardService cardService;
    private final BoardService boardService;
    private JPanel columnsPanel;
    private final Logger logger = Logger.getInstance();
    
    /**
     * Construtor do BoardFrame
     * @param board Board a ser exibido
     */
    public BoardFrame(Board board) {
        this.board = board;
        this.cardService = new CardService();
        this.boardService = new BoardService();
        
        initializeComponents();
        loadBoardData();
        
        setTitle("TaskBoard Manager - " + board.getName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1400, 800);
        setResizable(false); // Travar o tamanho da janela
        setLocationRelativeTo(null);
        
        // Evento para voltar ao menu principal
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                // Encontrar e mostrar a janela principal existente
                for (java.awt.Window window : java.awt.Window.getWindows()) {
                    if (window instanceof MainMenuFrame && window.isDisplayable()) {
                        window.setVisible(true);
                        window.toFront();
                        dispose();
                        return;
                    }
                }
                // Se não encontrar, criar nova (fallback)
                logger.warn("BoardFrame", "Janela principal não encontrada - criando nova");
                new MainMenuFrame().setVisible(true);
                dispose();
            }
        });
    }
    
    /**
     * Inicializa os componentes da interface
     */
    private void initializeComponents() {
        setLayout(new BorderLayout());
        
        // Painel superior com título do board
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(45, 52, 54));
        headerPanel.setLayout(new FlowLayout());
        
        JLabel titleLabel = new JLabel(board.getName());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        JButton backButton = new JButton("← Voltar ao Menu");
        backButton.addActionListener(e -> {
            // Encontrar e mostrar a janela principal existente
            for (java.awt.Window window : java.awt.Window.getWindows()) {
                if (window instanceof MainMenuFrame && window.isDisplayable()) {
                    window.setVisible(true);
                    window.toFront();
                    dispose();
                    return;
                }
            }
            // Se não encontrar, criar nova (fallback)
            logger.warn("BoardFrame", "Janela principal não encontrada - criando nova");
            new MainMenuFrame().setVisible(true);
            dispose();
        });
        headerPanel.add(backButton);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Painel para as colunas
        columnsPanel = new JPanel();
        columnsPanel.setLayout(new GridLayout(1, 0, 10, 10));
        columnsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(columnsPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    /**
     * Carrega os dados do board (colunas e cards)
     */
    private void loadBoardData() {
        try {
            Board fullBoard = boardService.findBoardById(board.getId());
            if (fullBoard != null && fullBoard.getColumns() != null) {
                if (fullBoard.getColumns().isEmpty()) {
                    logger.warn("BoardFrame", "Board ID=" + board.getId() + " não possui colunas");
                    JOptionPane.showMessageDialog(this, 
                        "Este board não possui colunas configuradas.\nVerifique a configuração do board.", 
                        "Board sem Colunas", 
                        JOptionPane.WARNING_MESSAGE);
                } else {
                    for (Column column : fullBoard.getColumns()) {
                        createColumnPanel(column);
                    }
                }
            } else {
                logger.error("BoardFrame", "Board ID=" + board.getId() + " não encontrado ou sem colunas");
                JOptionPane.showMessageDialog(this, 
                    "Erro: Board não encontrado ou sem dados.\nVerifique se o board existe no banco de dados.", 
                    "Erro ao Carregar Board", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            logger.error("BoardFrame", "Erro SQL ao carregar dados do board ID=" + board.getId(), e);
            JOptionPane.showMessageDialog(this, 
                "Erro de banco de dados ao carregar board:\n" + e.getMessage() + 
                "\n\nVerifique a conexão com o banco de dados.", 
                "Erro de Banco de Dados", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            logger.error("BoardFrame", "Erro inesperado ao carregar dados do board ID=" + board.getId(), e);
            JOptionPane.showMessageDialog(this, 
                "Erro inesperado ao carregar board:\n" + e.getMessage(), 
                "Erro", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Cria painel para uma coluna
     * @param column Coluna a ser exibida
     */
    private void createColumnPanel(Column column) {
        JPanel columnPanel = new JPanel(new BorderLayout());
        columnPanel.setBorder(BorderFactory.createTitledBorder(column.getName()));
        columnPanel.setBackground(Color.WHITE);
        
        // Lista de cards da coluna
        DefaultListModel<Card> listModel = new DefaultListModel<>();
        JList<Card> cardList = new JList<>(listModel);
        cardList.setCellRenderer(new CardListCellRenderer());
        
        // Configurações para melhor visualização
        cardList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cardList.setLayoutOrientation(JList.VERTICAL);
        cardList.setVisibleRowCount(-1);
        cardList.setFixedCellWidth(240);
        
        // Adicionar interações com os cards
        setupCardInteractions(cardList, column, listModel);
        
        // Carregar cards da coluna
        try {
            List<Card> cards = cardService.findCardsByColumn(column.getId());
            if (cards != null) {
                for (Card card : cards) {
                    listModel.addElement(card);
                }
            }
        } catch (SQLException e) {
            logger.error("BoardFrame", "Erro SQL ao carregar cards da coluna '" + column.getName() + "' ID=" + column.getId(), e);
            JOptionPane.showMessageDialog(this, 
                "Erro ao carregar cards da coluna '" + column.getName() + "':\n" + e.getMessage(),
                "Erro de Banco de Dados",
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            logger.error("BoardFrame", "Erro inesperado ao carregar cards da coluna '" + column.getName() + "' ID=" + column.getId(), e);
            JOptionPane.showMessageDialog(this, 
                "Erro inesperado ao carregar cards da coluna '" + column.getName() + "':\n" + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE);
        }
        
        JScrollPane cardScrollPane = new JScrollPane(cardList);
        cardScrollPane.setPreferredSize(new Dimension(270, 600)); // Aumentar altura de 400 para 600
        cardScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        cardScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        columnPanel.add(cardScrollPane, BorderLayout.CENTER);
        
        // Botão para adicionar card (apenas em colunas INICIAL)
        if (column.getType().name().equals("INICIAL")) {
            JPanel buttonPanel = new JPanel(new FlowLayout());
            
            JButton addCardButton = new JButton("+ Adicionar Card");
            addCardButton.addActionListener(e -> createCard(column, listModel));
            buttonPanel.add(addCardButton);
            
            columnPanel.add(buttonPanel, BorderLayout.SOUTH);
        }
        
        columnsPanel.add(columnPanel);
    }
    
    /**
     * Cria um novo card
     * @param column Coluna onde criar o card
     * @param listModel Model da lista para atualizar
     */
    private void createCard(Column column, DefaultListModel<Card> listModel) {
        String title = JOptionPane.showInputDialog(this, "Título do card:");
        if (title != null && !title.trim().isEmpty()) {
            String description = JOptionPane.showInputDialog(this, "Descrição do card (opcional):");
            
            try {
                Card newCard = cardService.createCard(title, description, column.getId());
                if (newCard != null) {
                    listModel.addElement(newCard);
                    JOptionPane.showMessageDialog(this, "Card criado com sucesso!");
                } else {
                    logger.error("BoardFrame", "Falha ao criar card - retorno null do service");
                }
            } catch (Exception e) {
                logger.error("BoardFrame", "Erro ao criar card", e);
                JOptionPane.showMessageDialog(this, "Erro ao criar card: " + e.getMessage());
            }
        }
    }
    
    /**
     * Configura as interações com os cards (double-click, menu contexto)
     */
    private void setupCardInteractions(JList<Card> cardList, Column column, DefaultListModel<Card> listModel) {
        // Double-click para editar card
        cardList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Card selectedCard = cardList.getSelectedValue();
                    if (selectedCard != null) {
                        editCard(selectedCard, listModel);
                    }
                }
            }
        });
        
        // Menu de contexto (botão direito) - Criar dinamicamente
        cardList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                if (e.isPopupTrigger()) {
                    showContextMenu(e, cardList, column, listModel);
                }
            }
            
            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                if (e.isPopupTrigger()) {
                    showContextMenu(e, cardList, column, listModel);
                }
            }
            
            private void showContextMenu(java.awt.event.MouseEvent e, JList<Card> list, Column col, DefaultListModel<Card> model) {
                // Selecionar o item clicado
                int index = list.locationToIndex(e.getPoint());
                if (index >= 0) {
                    list.setSelectedIndex(index);
                    Card selectedCard = list.getSelectedValue();
                    if (selectedCard != null) {
                        JPopupMenu menu = createCardContextMenu(list, col, model);
                        menu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });
    }
    
    /**
     * Cria menu de contexto para os cards
     */
    private JPopupMenu createCardContextMenu(JList<Card> cardList, Column currentColumn, DefaultListModel<Card> listModel) {
        JPopupMenu menu = new JPopupMenu();
        
        JMenuItem editItem = new JMenuItem("✏️ Editar Card");
        editItem.addActionListener(e -> {
            Card selectedCard = cardList.getSelectedValue();
            if (selectedCard != null) {
                editCard(selectedCard, listModel);
            }
        });
        menu.add(editItem);
        
        menu.addSeparator();
        
        // Opções de movimentação com ícones específicos
        try {
            Card currentCard = cardList.getSelectedValue();
            Board fullBoard = boardService.findBoardById(board.getId());
            if (fullBoard != null && fullBoard.getColumns() != null) {
                for (Column targetColumn : fullBoard.getColumns()) {
                    if (!targetColumn.getId().equals(currentColumn.getId())) {
                        String icon = getMovementIcon(currentColumn, targetColumn);
                        String label = getMovementLabel(currentColumn, targetColumn);
                        
                        JMenuItem moveItem = new JMenuItem(icon + " " + label);
                        
                        // Desabilitar movimentação se o card estiver bloqueado
                        if (currentCard != null && currentCard.isBlocked()) {
                            moveItem.setEnabled(false);
                            moveItem.setToolTipText("<html><div style='width: 350px; padding: 5px;'>" +
                                                  "<b>🚫 Opção Indisponível</b><br/><br/>" +
                                                  "Este card está bloqueado e não pode ser movido.<br/><br/>" +
                                                  "<b>Motivo do bloqueio:</b><br/>" +
                                                  "<span style='margin-left: 10px; font-style: italic;'>" + 
                                                  (currentCard.getBlockReason() != null ? currentCard.getBlockReason() : "Não informado") + 
                                                  "</span><br/><br/>" +
                                                  "<span style='color: #666; font-size: 11px;'>💡 Use a opção 'Desbloquear Card' primeiro</span>" +
                                                  "</div></html>");
                        } else {
                            moveItem.addActionListener(e -> {
                                Card selectedCard = cardList.getSelectedValue();
                                if (selectedCard != null) {
                                    moveCard(selectedCard, targetColumn, listModel);
                                }
                            });
                        }
                        menu.add(moveItem);
                    }
                }
            }
        } catch (SQLException ex) {
            logger.error("BoardFrame", "Erro ao criar opções de movimentação no menu contexto", ex);
        }
        
        menu.addSeparator();

        // Opções de bloqueio/desbloqueio (sempre disponíveis)
        try {
            Card currentCard = cardList.getSelectedValue();
            if (currentCard != null) {
                if (currentCard.isBlocked()) {
                    JMenuItem unblockItem = new JMenuItem("🔓 Desbloquear Card");
                    unblockItem.addActionListener(e -> {
                        Card cardToUnblock = cardList.getSelectedValue();
                        if (cardToUnblock != null) {
                            unblockCard(cardToUnblock, listModel);
                        }
                    });
                    menu.add(unblockItem);
                } else {
                    JMenuItem blockItem = new JMenuItem("🚫 Bloquear Card");
                    blockItem.addActionListener(e -> {
                        Card cardToBlock = cardList.getSelectedValue();
                        if (cardToBlock != null) {
                            blockCard(cardToBlock, listModel);
                        }
                    });
                    menu.add(blockItem);
                }
            }
        } catch (Exception ex) {
            logger.error("BoardFrame", "Erro ao criar opções de bloqueio/desbloqueio no menu contexto", ex);
        }
        
        menu.addSeparator();
        
        JMenuItem deleteItem = new JMenuItem("🗑️ Excluir Card");
        deleteItem.addActionListener(e -> {
            Card cardToDelete = cardList.getSelectedValue();
            if (cardToDelete != null) {
                deleteCard(cardToDelete, listModel);
            }
        });
        menu.add(deleteItem);
        
        return menu;
    }
    
    /**
     * Edita um card existente
     */
    private void editCard(Card card, DefaultListModel<Card> listModel) {
        // Verificar se o card está bloqueado e alertar o usuário
        if (card.isBlocked()) {
            logger.warn("BoardFrame", "Tentativa de editar card bloqueado ID=" + card.getId() + 
                       " - Motivo do bloqueio: " + card.getBlockReason());
            int confirm = JOptionPane.showConfirmDialog(this, 
                "⚠️ ATENÇÃO: Este card está bloqueado!\n\n" +
                "Motivo do bloqueio: " + (card.getBlockReason() != null ? card.getBlockReason() : "Não informado") + "\n\n" +
                "Você pode editar o card, mas ele permanecerá bloqueado.\n" +
                "Deseja continuar com a edição?",
                "Card Bloqueado - Confirmar Edição", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
                
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }
        
        String newTitle = JOptionPane.showInputDialog(this, "Novo título:", card.getTitle());
        if (newTitle != null && !newTitle.trim().isEmpty()) {
            String newDescription = JOptionPane.showInputDialog(this, "Nova descrição:", 
                card.getDescription() != null ? card.getDescription() : "");
            
            try {
                // Criar um novo card com os dados atualizados
                Card updatedCard = new Card(card.getId(), newTitle.trim(), 
                    newDescription != null ? newDescription.trim() : null,
                    card.getCreationDate(), card.isBlocked(), card.getBlockReason(),
                    card.getUnblockReason(), card.getColumnId(), card.getCardHistory());
                
                // Usar o DAO diretamente (pois o service não tem updateCard)
                main.dao.CardDAO cardDAO = new main.dao.CardDAO();
                if (cardDAO.update(updatedCard)) {
                    // Atualizar a lista
                    int index = listModel.indexOf(card);
                    if (index >= 0) {
                        listModel.setElementAt(updatedCard, index);
                    }
                    String message = card.isBlocked() ? 
                        "Card bloqueado atualizado com sucesso!" : 
                        "Card atualizado com sucesso!";
                    JOptionPane.showMessageDialog(this, message);
                    
                    logger.info("BoardFrame", "Card ID=" + card.getId() + " editado com sucesso");
                } else {
                    logger.error("BoardFrame", "Falha ao atualizar card ID=" + card.getId() + " - DAO retornou false");
                    JOptionPane.showMessageDialog(this, "Erro ao atualizar card!");
                }
            } catch (Exception e) {
                logger.error("BoardFrame", "Erro ao atualizar card ID=" + card.getId(), e);
                JOptionPane.showMessageDialog(this, "Erro ao atualizar card: " + e.getMessage());
            }
        }
    }
    
    /**
     * Move um card para outra coluna
     */
    private void moveCard(Card card, Column targetColumn, DefaultListModel<Card> currentListModel) {
        try {
            // Verificar se o card está bloqueado
            if (card.isBlocked()) {
                logger.warn("BoardFrame", "Tentativa de mover card bloqueado ID=" + card.getId() + 
                           " - Motivo do bloqueio: " + card.getBlockReason());
                JOptionPane.showMessageDialog(this, 
                    "❌ Não é possível mover este card!\n\n" +
                    "O card está bloqueado.\n" +
                    "Motivo: " + (card.getBlockReason() != null ? card.getBlockReason() : "Não informado") + "\n\n" +
                    "Para mover este card, primeiro desbloqueie-o clicando com o botão direito e selecionando 'Desbloquear Card'.", 
                    "Card Bloqueado", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Determinar o tipo de movimento para logging específico
            String currentColumnName = getCurrentColumnName(card.getColumnId());
            String movementType = determineMovementType(currentColumnName, targetColumn.getName());
            
            // Usar o serviço para mover o card
            if (cardService.moveCard(card.getId(), targetColumn.getId())) {
                // Remover da lista atual
                currentListModel.removeElement(card);
                
                // Recarregar o board para refletir as mudanças
                refreshBoard();
                
                // Mensagem específica baseada no tipo de movimento
                String successMessage = getSuccessMessage(movementType, targetColumn.getName());
                JOptionPane.showMessageDialog(this, successMessage);
            } else {
                logger.error("BoardFrame", "Falha ao mover card ID=" + card.getId() + " - service retornou false");
                JOptionPane.showMessageDialog(this, "Erro ao mover card!");
            }
        } catch (Exception e) {
            logger.error("BoardFrame", "Erro ao mover card ID=" + card.getId() + " para coluna '" + targetColumn.getName() + "'", e);
            JOptionPane.showMessageDialog(this, "Erro ao mover card: " + e.getMessage());
        }
    }
    
    /**
     * Exclui um card
     */
    private void deleteCard(Card card, DefaultListModel<Card> listModel) {
        // Verificar se o card está bloqueado
        if (card.isBlocked()) {
            logger.warn("BoardFrame", "Tentativa de excluir card bloqueado ID=" + card.getId() + 
                       " - Motivo do bloqueio: " + card.getBlockReason());
            int confirm = JOptionPane.showConfirmDialog(this, 
                "⚠️ ATENÇÃO: Este card está bloqueado!\n\n" +
                "Card: " + card.getTitle() + "\n" +
                "Motivo do bloqueio: " + (card.getBlockReason() != null ? card.getBlockReason() : "Não informado") + "\n\n" +
                "Tem certeza que deseja excluir este card bloqueado?\n" +
                "Esta ação não pode ser desfeita!",
                "Confirmar Exclusão de Card Bloqueado", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
                
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        } else {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir o card '" + card.getTitle() + "'?",
                "Confirmar Exclusão", 
                JOptionPane.YES_NO_OPTION);
                
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }
        
        try {
            // Usar o DAO diretamente (pois o service não tem deleteCard)
            main.dao.CardDAO cardDAO = new main.dao.CardDAO();
            if (cardDAO.delete(card.getId())) {
                listModel.removeElement(card);
                String message = card.isBlocked() ? 
                    "Card bloqueado excluído com sucesso!" : 
                    "Card excluído com sucesso!";
                JOptionPane.showMessageDialog(this, message);
            } else {
                logger.error("BoardFrame", "Falha ao excluir card ID=" + card.getId() + " - DAO retornou false");
                JOptionPane.showMessageDialog(this, "Erro ao excluir card!");
            }
        } catch (Exception e) {
            logger.error("BoardFrame", "Erro ao excluir card ID=" + card.getId(), e);
            JOptionPane.showMessageDialog(this, "Erro ao excluir card: " + e.getMessage());
        }
    }
    
    /**
     * Retorna o ícone apropriado para o tipo de movimento
     */
    private String getMovementIcon(Column fromColumn, Column toColumn) {
        // Movimentos especiais de reativação/retrabalho
        if (fromColumn.getName().toLowerCase().contains("cancelado")) {
            return "🔄"; // Reativação
        }
        if (fromColumn.getName().toLowerCase().contains("final") || fromColumn.getName().toLowerCase().contains("concluído")) {
            return "🔄"; // Retrabalho
        }
        
        // Movimentos direcionais
        if (toColumn.getName().toLowerCase().contains("cancelado")) {
            return "❌"; // Cancelamento
        }
        if (toColumn.getName().toLowerCase().contains("final") || toColumn.getName().toLowerCase().contains("concluído")) {
            return "🎉"; // Finalização
        }
        
        // Movimento normal
        return "➡️";
    }
    
    /**
     * Retorna o label apropriado para o tipo de movimento
     */
    private String getMovementLabel(Column fromColumn, Column toColumn) {
        // Movimentos especiais de reativação/retrabalho
        if (fromColumn.getName().toLowerCase().contains("cancelado")) {
            return "Reativar para " + toColumn.getName();
        }
        if (fromColumn.getName().toLowerCase().contains("final") || fromColumn.getName().toLowerCase().contains("concluído")) {
            return "Retrabalhar em " + toColumn.getName();
        }
        
        // Movimentos direcionais
        if (toColumn.getName().toLowerCase().contains("cancelado")) {
            return "Cancelar";
        }
        if (toColumn.getName().toLowerCase().contains("final") || toColumn.getName().toLowerCase().contains("concluído")) {
            return "Finalizar";
        }
        
        // Movimento normal
        return "Mover para " + toColumn.getName();
    }
    
    /**
     * Obtém o nome da coluna atual de um card
     */
    private String getCurrentColumnName(Long columnId) {
        try {
            Board fullBoard = boardService.findBoardById(board.getId());
            if (fullBoard != null && fullBoard.getColumns() != null) {
                for (Column column : fullBoard.getColumns()) {
                    if (column.getId().equals(columnId)) {
                        return column.getName();
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("BoardFrame", "Erro ao buscar nome da coluna", e);
        }
        return "Desconhecida";
    }
    
    /**
     * Determina o tipo de movimento baseado nas colunas de origem e destino
     */
    private String determineMovementType(String fromColumn, String toColumn) {
        // Movimentos especiais de reativação/retrabalho
        if (fromColumn.toLowerCase().contains("cancelado")) {
            return "Reativação";
        }
        if (fromColumn.toLowerCase().contains("final") || fromColumn.toLowerCase().contains("concluído")) {
            return "Retrabalho";
        }
        
        // Movimentos direcionais
        if (toColumn.toLowerCase().contains("cancelado")) {
            return "Cancelamento";
        }
        if (toColumn.toLowerCase().contains("final") || toColumn.toLowerCase().contains("concluído")) {
            return "Finalização";
        }
        
        // Movimento de progressão normal
        return "Progressão";
    }
    
    /**
     * Retorna mensagem de sucesso específica para o tipo de movimento
     */
    private String getSuccessMessage(String movementType, String targetColumn) {
        switch (movementType) {
            case "Reativação":
                return "✅ Card reativado com sucesso!\n" +
                       "O card foi movido de 'Cancelado' para '" + targetColumn + "' e pode prosseguir no fluxo.";
            case "Retrabalho":
                return "🔄 Card enviado para retrabalho!\n" +
                       "O card foi movido para '" + targetColumn + "' para ajustes/correções.";
            case "Cancelamento":
                return "❌ Card cancelado!\n" +
                       "O card foi movido para '" + targetColumn + "'. Pode ser reativado posteriormente se necessário.";
            case "Finalização":
                return "🎉 Card finalizado!\n" +
                       "O card foi movido para '" + targetColumn + "' e marcado como concluído.";
            default:
                return "✅ Card movido para '" + targetColumn + "' com sucesso!";
        }
    }
    
    /**
     * Recarrega todo o board
     */
    private void refreshBoard() {
        columnsPanel.removeAll();
        loadBoardData();
        columnsPanel.revalidate();
        columnsPanel.repaint();
    }
    
    /**
     * Bloqueia um card
     */
    private void blockCard(Card card, DefaultListModel<Card> listModel) {
        try {
            String reason = JOptionPane.showInputDialog(this, 
                "Digite o motivo do bloqueio:", 
                "Bloquear Card", 
                JOptionPane.QUESTION_MESSAGE);
                
            if (reason != null && !reason.trim().isEmpty()) {
                boolean blocked = cardService.blockCard(card.getId(), reason.trim());
                if (blocked) {
                    // Atualizar o card na lista usando DAO
                    try {
                        main.dao.CardDAO cardDAO = new main.dao.CardDAO();
                        Card updatedCard = cardDAO.findById(card.getId());
                        if (updatedCard != null) {
                            int index = listModel.indexOf(card);
                            if (index >= 0) {
                                listModel.setElementAt(updatedCard, index);
                            }
                        }
                    } catch (SQLException ex) {
                        logger.error("BoardFrame", "Erro ao atualizar card bloqueado na lista", ex);
                    }
                    
                    JOptionPane.showMessageDialog(this, 
                        "Card bloqueado com sucesso!\nMotivo: " + reason.trim(), 
                        "Bloqueio Realizado", 
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    logger.warn("BoardFrame", "Falha ao bloquear card ID=" + card.getId() + " - service retornou false");
                    JOptionPane.showMessageDialog(this, 
                        "Erro ao bloquear o card.", 
                        "Erro", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } else {
                logger.info("BoardFrame", "Bloqueio cancelado pelo usuário");
            }
        } catch (Exception ex) {
            logger.error("BoardFrame", "Erro inesperado ao bloquear card ID=" + card.getId(), ex);
            JOptionPane.showMessageDialog(this, 
                "Erro ao bloquear card: " + ex.getMessage(), 
                "Erro", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Desbloqueia um card
     */
    private void unblockCard(Card card, DefaultListModel<Card> listModel) {
        try {
            String reason = JOptionPane.showInputDialog(this, 
                "Digite o motivo do desbloqueio:", 
                "Desbloquear Card", 
                JOptionPane.QUESTION_MESSAGE);
                
            if (reason != null && !reason.trim().isEmpty()) {
                boolean unblocked = cardService.unblockCard(card.getId(), reason.trim());
                if (unblocked) {
                    // Atualizar o card na lista usando DAO
                    try {
                        main.dao.CardDAO cardDAO = new main.dao.CardDAO();
                        Card updatedCard = cardDAO.findById(card.getId());
                        if (updatedCard != null) {
                            int index = listModel.indexOf(card);
                            if (index >= 0) {
                                listModel.setElementAt(updatedCard, index);
                            }
                        }
                    } catch (SQLException ex) {
                        logger.error("BoardFrame", "Erro ao atualizar card desbloqueado na lista", ex);
                    }
                    
                    JOptionPane.showMessageDialog(this, 
                        "Card desbloqueado com sucesso!\nMotivo: " + reason.trim(), 
                        "Desbloqueio Realizado", 
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    logger.warn("BoardFrame", "Falha ao desbloquear card ID=" + card.getId() + " - service retornou false");
                    JOptionPane.showMessageDialog(this, 
                        "Erro ao desbloquear o card.", 
                        "Erro", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } else {
                logger.info("BoardFrame", "Desbloqueio cancelado pelo usuário");
            }
        } catch (Exception ex) {
            logger.error("BoardFrame", "Erro inesperado ao desbloquear card ID=" + card.getId(), ex);
            JOptionPane.showMessageDialog(this, 
                "Erro ao desbloquear card: " + ex.getMessage(), 
                "Erro", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Renderer customizado para cards
     */
    private static class CardListCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, 
                int index, boolean isSelected, boolean cellHasFocus) {
            
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof Card) {
                Card card = (Card) value;
                
                // Texto do card com quebra de linha automática e largura limitada
                StringBuilder cardText = new StringBuilder("<html><div style='width: 210px; padding: 5px;'>");
                cardText.append("<b>").append(escapeHtml(card.getTitle())).append("</b>");
                
                if (card.isBlocked()) {
                    cardText.append("<br/><span style='color: red; font-weight: bold; font-size: 10px;'>[🚫 BLOQUEADO]</span>");
                }
                
                if (card.getDescription() != null && !card.getDescription().trim().isEmpty()) {
                    cardText.append("<br/><br/>")
                            .append("<span style='color: #555555; font-size: 11px; line-height: 1.3;'>")
                            .append(escapeHtml(card.getDescription()))
                            .append("</span>");
                }
                
                if (card.isBlocked() && card.getBlockReason() != null && !card.getBlockReason().trim().isEmpty()) {
                    cardText.append("<br/><br/>")
                            .append("<i style='color: #8B0000; font-size: 10px; line-height: 1.2;'>Motivo: ")
                            .append(escapeHtml(card.getBlockReason()))
                            .append("</i>");
                }
                
                cardText.append("</div></html>");
                setText(cardText.toString());
                
                // Garantir que o componente se redimensione adequadamente
                setVerticalAlignment(TOP);
                
                // Cor diferente para cards bloqueados
                if (card.isBlocked()) {
                    setBackground(new Color(255, 200, 200));
                    setForeground(Color.RED);
                    setBorder(BorderFactory.createLineBorder(Color.RED, 2));
                } else if (isSelected) {
                    setBackground(new Color(116, 185, 255));
                    setForeground(Color.WHITE);
                    setBorder(null);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(Color.BLACK);
                    setBorder(null);
                }
                
                // Tooltip com informações do bloqueio
                if (card.isBlocked()) {
                    setToolTipText("<html><div style='width: 400px; padding: 8px;'>" +
                                 "<b style='color: #cc0000;'>🚫 Card Bloqueado</b><br/><br/>" +
                                 "<b>Título:</b> " + escapeHtml(card.getTitle()) + "<br/><br/>" +
                                 "<b>Motivo do bloqueio:</b><br/>" +
                                 "<span style='margin-left: 10px; font-style: italic;'>" + 
                                 (card.getBlockReason() != null ? escapeHtml(card.getBlockReason()) : "Não informado") + 
                                 "</span><br/><br/>" +
                                 (card.getDescription() != null && !card.getDescription().trim().isEmpty() ? 
                                   "<b>Descrição:</b><br/><span style='margin-left: 10px;'>" + escapeHtml(card.getDescription()) + "</span><br/><br/>" : "") +
                                 "<span style='color: #666; font-size: 11px;'>💡 Para mover este card, primeiro desbloqueie-o</span>" +
                                 "</div></html>");
                } else {
                    setToolTipText("<html><div style='width: 400px; padding: 8px;'>" + 
                                 "<b style='color: #0066cc;'>📋 " + escapeHtml(card.getTitle()) + "</b><br/><br/>" +
                                 (card.getDescription() != null && !card.getDescription().trim().isEmpty() ? 
                                   "<b>Descrição:</b><br/><span style='margin-left: 10px;'>" + escapeHtml(card.getDescription()) + "</span><br/><br/>" : 
                                   "<span style='color: #666; font-style: italic;'>Sem descrição</span><br/><br/>") +
                                 "<span style='color: #666; font-size: 11px;'>💡 Clique duas vezes para editar • Clique com botão direito para mais opções</span>" +
                                 "</div></html>");
                }
            }
            
            return this;
        }
        
        /**
         * Escapa caracteres HTML para evitar problemas de renderização
         */
        private String escapeHtml(String text) {
            if (text == null) return "";
            return text.replace("&", "&amp;")
                      .replace("<", "&lt;")
                      .replace(">", "&gt;")
                      .replace("\"", "&quot;")
                      .replace("'", "&#39;");
        }
    }
}
