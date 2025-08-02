package main;

import main.dao.DatabaseConnection;
import main.view.MainMenuFrame;
import javax.swing.*;
import java.sql.SQLException;

/**
 * TaskBoard Manager - Sistema de Gerenciamento de Quadros Kanban
 * 
 * Sistema completo para gerenciamento de boards estilo Kanban com funcionalidades
 * avançadas de bloqueio de cards, movimentação entre colunas, e interface otimizada.
 * 
 * Versão 2.0 - Produção Ready:
 * - Interface limpa e profissional (1400x800 fixo)
 * - Sistema de bloqueio/desbloqueio de cards
 * - Logs otimizados para produção
 * - Banco de dados limpo (sem dados de exemplo)
 * - Tooltips informativos e responsivos
 * 
 * @author TaskBoardManager
 * @version 2.0
 * @since 2025-08-02
 */
public class Main {
    
    /**
     * Método principal - ponto de entrada da aplicação
     * @param args argumentos da linha de comando
     */
    public static void main(String[] args) {
        // Configurar look and feel do sistema
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            System.err.println("Erro ao configurar aparência: " + e.getMessage());
        }
        
        // Verificar e inicializar banco de dados
        if (!initializeDatabase()) {
            showErrorAndExit("Não foi possível conectar ao banco de dados.\n" +
                           "Verifique se o MySQL está rodando e as configurações estão corretas.");
            return;
        }
        
        // Inicializar interface gráfica
        SwingUtilities.invokeLater(() -> {
            try {
                new MainMenuFrame().setVisible(true);
                System.out.println("TaskBoard Manager iniciado com sucesso!");
            } catch (Exception e) {
                showErrorAndExit("Erro ao inicializar interface: " + e.getMessage());
            }
        });
    }
    
    /**
     * Inicializa e verifica a conexão com o banco de dados
     * @return true se conexão bem-sucedida, false caso contrário
     */
    private static boolean initializeDatabase() {
        try {
            System.out.println("Verificando conexão com banco de dados...");
            
            // Primeiro criar o banco de dados se não existir
            DatabaseConnection.createDatabaseIfNotExists();
            
            // Depois criar as tabelas se não existirem
            DatabaseConnection.createTablesIfNotExists();
            
            // Testar conexão final
            DatabaseConnection.getConnection().close();
            
            System.out.println("Conexão com banco de dados estabelecida com sucesso!");
            System.out.println("Database 'taskboard' criado/verificado com sucesso!");
            System.out.println("Tabelas criadas/verificadas com sucesso!");
            
            return true;
            
        } catch (SQLException e) {
            System.err.println("Erro ao conectar com banco de dados:");
            System.err.println("- " + e.getMessage());
            System.err.println("\nVerifique:");
            System.err.println("1. MySQL Server está rodando");
            System.err.println("2. Usuário 'root' existe e senha está correta");
            System.err.println("3. Porta 3306 está disponível");
            
            return false;
        }
    }
    
    /**
     * Exibe mensagem de erro e encerra a aplicação
     * @param message Mensagem de erro a ser exibida
     */
    private static void showErrorAndExit(String message) {
        System.err.println("ERRO FATAL: " + message);
        
        // Tentar exibir dialog se possível
        try {
            JOptionPane.showMessageDialog(
                null, 
                message, 
                "Erro Fatal - TaskBoard Manager", 
                JOptionPane.ERROR_MESSAGE
            );
        } catch (Exception e) {
            // Se não conseguir exibir dialog, apenas imprimir no console
            System.err.println("Não foi possível exibir dialog de erro.");
        }
        
        System.exit(1);
    }
}
