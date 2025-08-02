package main.util;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.swing.*;
import java.awt.*;

/**
 * Sistema de log em tempo real para debug e monitoramento
 * Registra todas as operações importantes do sistema
 * 
 * @author TaskBoardManager
 * @version 2.0
 * @since 2025-08-02
 */
public class Logger {
    
    public enum LogLevel {
        DEBUG("🐛", Color.GRAY),
        INFO("ℹ️", Color.BLUE),
        WARN("⚠️", Color.ORANGE),
        ERROR("❌", Color.RED),
        SUCCESS("✅", Color.GREEN);
        
        private final String icon;
        private final Color color;
        
        LogLevel(String icon, Color color) {
            this.icon = icon;
            this.color = color;
        }
        
        public String getIcon() { return icon; }
        public Color getColor() { return color; }
    }
    
    private static Logger instance;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private final ConcurrentLinkedQueue<String> logMessages = new ConcurrentLinkedQueue<>();
    private final PrintWriter fileWriter;
    private LogWindow logWindow;
    
    private Logger() {
        try {
            // Criar pasta de logs se não existir
            File logsDir = new File("logs");
            if (!logsDir.exists()) {
                if (!logsDir.mkdirs()) {
                    throw new IOException("Não foi possível criar a pasta de logs");
                }
            }
            
            // Criar arquivo de log na pasta dedicada
            String logFileName = "logs/taskboard_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".log";
            fileWriter = new PrintWriter(new FileWriter(logFileName, true));
            
            // Log inicial
            log(LogLevel.INFO, "Logger", "Sistema de log iniciado - Arquivo: " + logFileName);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao inicializar logger: " + e.getMessage(), e);
        }
    }
    
    public static Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }
        return instance;
    }
    
    /**
     * Registra uma mensagem de log
     */
    public void log(LogLevel level, String component, String message) {
        String timestamp = LocalDateTime.now().format(formatter);
        String logMessage = String.format("[%s] %s %s: %s", 
            timestamp, level.getIcon(), component, message);
        
        // Adicionar à fila de mensagens
        logMessages.offer(logMessage);
        
        // Manter apenas as últimas 1000 mensagens na memória
        while (logMessages.size() > 1000) {
            logMessages.poll();
        }
        
        // Escrever no arquivo
        fileWriter.println(logMessage);
        fileWriter.flush();
        
        // Atualizar janela de log se estiver aberta
        if (logWindow != null && logWindow.isVisible()) {
            SwingUtilities.invokeLater(() -> logWindow.addLogMessage(logMessage, level));
        }
        
        // Imprimir no console também
        System.out.println(logMessage);
    }
    
    // Métodos de conveniência
    public void debug(String component, String message) {
        log(LogLevel.DEBUG, component, message);
    }
    
    public void info(String component, String message) {
        log(LogLevel.INFO, component, message);
    }
    
    public void warn(String component, String message) {
        log(LogLevel.WARN, component, message);
    }
    
    public void error(String component, String message) {
        log(LogLevel.ERROR, component, message);
    }
    
    public void error(String component, String message, Throwable throwable) {
        log(LogLevel.ERROR, component, message + " - " + throwable.getMessage());
        
        // Log detalhado do stack trace
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        log(LogLevel.DEBUG, component, "Stack trace: " + sw.toString());
    }
    
    public void success(String component, String message) {
        log(LogLevel.SUCCESS, component, message);
    }
    
    /**
     * Abre a janela de visualização de logs em tempo real
     */
    public void showLogWindow() {
        if (logWindow == null) {
            logWindow = new LogWindow();
        }
        logWindow.setVisible(true);
        logWindow.toFront();
    }
    
    /**
     * Fecha o logger e salva todos os logs
     */
    public void close() {
        if (fileWriter != null) {
            fileWriter.close();
        }
        if (logWindow != null) {
            logWindow.dispose();
        }
    }
    
    /**
     * Janela para visualizar logs em tempo real
     */
    private class LogWindow extends JFrame {
        private final JTextArea logTextArea;
        private final JScrollPane scrollPane;
        
        public LogWindow() {
            setTitle("TaskBoard Manager - Log em Tempo Real");
            setSize(800, 600);
            setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
            setLocationRelativeTo(null);
            
            // Área de texto para logs
            logTextArea = new JTextArea();
            logTextArea.setEditable(false);
            logTextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            logTextArea.setBackground(Color.BLACK);
            logTextArea.setForeground(Color.WHITE);
            
            scrollPane = new JScrollPane(logTextArea);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
            
            // Painel de controles
            JPanel controlPanel = new JPanel(new FlowLayout());
            
            JButton clearButton = new JButton("🗑️ Limpar");
            clearButton.addActionListener(e -> logTextArea.setText(""));
            
            JButton saveButton = new JButton("💾 Salvar Como...");
            saveButton.addActionListener(e -> saveLogToFile());
            
            JButton refreshButton = new JButton("🔄 Atualizar");
            refreshButton.addActionListener(e -> refreshLogs());
            
            controlPanel.add(clearButton);
            controlPanel.add(saveButton);
            controlPanel.add(refreshButton);
            
            // Layout
            setLayout(new BorderLayout());
            add(scrollPane, BorderLayout.CENTER);
            add(controlPanel, BorderLayout.SOUTH);
            
            // Carregar logs existentes
            refreshLogs();
        }
        
        public void addLogMessage(String message, LogLevel level) {
            logTextArea.append(message + "\n");
            
            // Auto-scroll para o final
            SwingUtilities.invokeLater(() -> {
                logTextArea.setCaretPosition(logTextArea.getDocument().getLength());
            });
        }
        
        private void refreshLogs() {
            logTextArea.setText("");
            for (String message : logMessages) {
                logTextArea.append(message + "\n");
            }
            SwingUtilities.invokeLater(() -> {
                logTextArea.setCaretPosition(logTextArea.getDocument().getLength());
            });
        }
        
        private void saveLogToFile() {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new File("taskboard_log_export.txt"));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try (PrintWriter writer = new PrintWriter(new FileWriter(fileChooser.getSelectedFile()))) {
                    writer.print(logTextArea.getText());
                    JOptionPane.showMessageDialog(this, "Log salvo com sucesso!");
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(this, "Erro ao salvar: " + e.getMessage());
                }
            }
        }
    }
}
