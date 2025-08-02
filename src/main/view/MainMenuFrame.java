package main.view;

import main.service.BoardService;
import main.model.Board;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Frame principal do sistema - Menu de boards
 * Permite criar, selecionar e excluir boards
 * 
 * @author TaskBoardManager
 * @version 2.0
 * @since 2025-08-02
 */
public class MainMenuFrame extends JFrame {
    
    private final BoardService boardService;
    private JList<Board> boardList;
    private DefaultListModel<Board> listModel;
    
    /**
     * Construtor do MainMenuFrame
     */
    public MainMenuFrame() {
        this.boardService = new BoardService();
        initializeComponents();
        
        setTitle("TaskBoard Manager - Menu Principal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
    }
    
    /**
     * Inicializa os componentes da interface
     */
    private void initializeComponents() {
        setLayout(new BorderLayout());
        
        // Criar modelo da lista e lista de boards
        listModel = new DefaultListModel<>();
        boardList = new JList<>(listModel);
        boardList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Carregar boards existentes
        loadBoards();
        
        // Painel principal com lista de boards
        JScrollPane scrollPane = new JScrollPane(boardList);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Boards Disponíveis"));
        add(scrollPane, BorderLayout.CENTER);
        
        // Painel de botões
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.EAST);
        
        // Painel de status
        JLabel statusLabel = new JLabel("Selecione um board para abrir ou use os botões para gerenciar boards");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(statusLabel, BorderLayout.SOUTH);
    }
    
    /**
     * Cria o painel de botões com todas as funcionalidades
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Botão Criar Board
        JButton createButton = new JButton("Criar Novo Board");
        createButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        createButton.addActionListener(e -> createNewBoard());
        
        // Botão Abrir Board
        JButton openButton = new JButton("Abrir Board");
        openButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        openButton.addActionListener(e -> openSelectedBoard());
        
        // Botão Deletar Board
        JButton deleteButton = new JButton("Deletar Board");
        deleteButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        deleteButton.addActionListener(e -> deleteSelectedBoard());
        
        // Botão Log
        JButton logButton = new JButton("📋 Visualizar Logs");
        logButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logButton.addActionListener(e -> openLogs());
        
        // Botão Sair
        JButton exitButton = new JButton("Sair");
        exitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitButton.addActionListener(e -> System.exit(0));
        
        // Adicionar botões ao painel
        panel.add(createButton);
        panel.add(Box.createVerticalStrut(10));
        panel.add(openButton);
        panel.add(Box.createVerticalStrut(10));
        panel.add(deleteButton);
        panel.add(Box.createVerticalStrut(20));
        panel.add(logButton);
        panel.add(Box.createVerticalStrut(20));
        panel.add(exitButton);
        
        return panel;
    }
    
    /**
     * Carrega a lista de boards do banco de dados
     */
    private void loadBoards() {
        try {
            listModel.clear();
            List<Board> boards = boardService.findAllBoards();
            for (Board board : boards) {
                listModel.addElement(board);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao carregar boards: " + e.getMessage(), 
                "Erro", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Cria um novo board
     */
    private void createNewBoard() {
        String boardName = JOptionPane.showInputDialog(
            this,
            "Digite o nome do novo board:",
            "Criar Novo Board",
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (boardName != null && !boardName.trim().isEmpty()) {
            try {
                Board newBoard = boardService.createBoard(boardName.trim());
                listModel.addElement(newBoard);
                JOptionPane.showMessageDialog(this, 
                    "Board '" + boardName + "' criado com sucesso!", 
                    "Sucesso", 
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, 
                    "Erro ao criar board: " + e.getMessage(), 
                    "Erro", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Abre o board selecionado
     */
    private void openSelectedBoard() {
        Board selectedBoard = boardList.getSelectedValue();
        if (selectedBoard == null) {
            JOptionPane.showMessageDialog(this, 
                "Selecione um board para abrir.", 
                "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // Criar e abrir a janela do board
            BoardFrame boardFrame = new BoardFrame(selectedBoard);
            boardFrame.setVisible(true);
            // Não fechar a janela principal, permitir múltiplos boards abertos
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao abrir board: " + e.getMessage(), 
                "Erro", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Deleta o board selecionado
     */
    private void deleteSelectedBoard() {
        Board selectedBoard = boardList.getSelectedValue();
        if (selectedBoard == null) {
            JOptionPane.showMessageDialog(this, 
                "Selecione um board para deletar.", 
                "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Tem certeza que deseja deletar o board '" + selectedBoard.getName() + "'?\n" +
            "Esta ação não pode ser desfeita e todos os cards serão perdidos!",
            "Confirmar Exclusão",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean deleted = boardService.deleteBoard(selectedBoard.getId());
                if (deleted) {
                    listModel.removeElement(selectedBoard);
                    JOptionPane.showMessageDialog(this, 
                        "Board deletado com sucesso!", 
                        "Sucesso", 
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Não foi possível deletar o board.", 
                        "Erro", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, 
                    "Erro ao deletar board: " + e.getMessage(), 
                    "Erro", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Abre a janela de logs do sistema
     */
    private void openLogs() {
        try {
            main.util.Logger logger = main.util.Logger.getInstance();
            logger.showLogWindow();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao abrir janela de logs: " + e.getMessage(), 
                "Erro", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
