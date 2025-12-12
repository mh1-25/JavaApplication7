package javaapplication7;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Enhanced N-Queens GUI with real-time visualization and all solutions display
 */
public class NQueensGUI extends JFrame {
    
    // GUI Components
    private JSpinner nSpinner;
    private JSpinner threadSpinner;
    private JSpinner delaySpinner;
    private JButton startButton;
    private JButton stopButton;
    private JButton resetButton;
    private JLabel statusLabel;
    private JLabel timeLabel;
    private JLabel solutionCountLabel;
    
    // Panels
    private JPanel solutionsPanel;
    private JPanel threadStatusPanel;
    private JTextArea logArea;
    private JProgressBar progressBar;
    
    // State
    private List<int[][]> allSolutions;
    private ExecutorService executor;
    private volatile boolean isRunning = false;
    private int currentN = 8;
    private int currentThreadCount = 4;
    private int currentDelay = 50;
    
    public NQueensGUI() {
        setTitle("N-Queens Multi-threaded Solver - Real-time Visualization");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(43, 43, 43));
        
        allSolutions = new ArrayList<>();
        
        initComponents();
        setSize(1400, 900);
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        // Top control panel
        add(createControlPanel(), BorderLayout.NORTH);
        
        // Center split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setLeftComponent(createSolutionsPanel());
        splitPane.setRightComponent(createThreadPanel());
        splitPane.setDividerLocation(500);
        splitPane.setResizeWeight(0.4);
        add(splitPane, BorderLayout.CENTER);
        
        // Bottom status panel
        add(createBottomPanel(), BorderLayout.SOUTH);
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(43, 43, 43));
        
        // Input panel
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        inputPanel.setBackground(new Color(43, 43, 43));
        
        JLabel boardLabel = new JLabel("Board Size (N):");
        boardLabel.setForeground(Color.WHITE);
        inputPanel.add(boardLabel);
        nSpinner = new JSpinner(new SpinnerNumberModel(4, 1, 16, 1));
        nSpinner.setFont(new Font("Arial", Font.PLAIN, 14));
        ((JSpinner.DefaultEditor) nSpinner.getEditor()).getTextField().setColumns(3);
        inputPanel.add(nSpinner);
        
        inputPanel.add(Box.createHorizontalStrut(10));
        
        JLabel threadsLabel = new JLabel("Threads:");
        threadsLabel.setForeground(Color.WHITE);
        inputPanel.add(threadsLabel);
        threadSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 16, 1));
        threadSpinner.setFont(new Font("Arial", Font.PLAIN, 14));
        ((JSpinner.DefaultEditor) threadSpinner.getEditor()).getTextField().setColumns(3);
        inputPanel.add(threadSpinner);
        
        inputPanel.add(Box.createHorizontalStrut(10));
        
        JLabel delayLabel = new JLabel("Delay (ms):");
        delayLabel.setForeground(Color.WHITE);
        inputPanel.add(delayLabel);
        delaySpinner = new JSpinner(new SpinnerNumberModel(50, 0, 2000, 10));
        delaySpinner.setFont(new Font("Arial", Font.PLAIN, 14));
        ((JSpinner.DefaultEditor) delaySpinner.getEditor()).getTextField().setColumns(3);
        inputPanel.add(delaySpinner);
        
        inputPanel.add(Box.createHorizontalStrut(20));
        
        startButton = new JButton("Start Solving");
        startButton.setFont(new Font("Arial", Font.BOLD, 14));
        startButton.setBackground(new Color(76, 175, 80));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setOpaque(true);
        startButton.setBorderPainted(false);
        startButton.addActionListener(e -> startSolving());
        inputPanel.add(startButton);
        
        stopButton = new JButton("Stop");
        stopButton.setFont(new Font("Arial", Font.BOLD, 14));
        stopButton.setBackground(new Color(244, 67, 54));
        stopButton.setForeground(Color.WHITE);
        stopButton.setFocusPainted(false);
        stopButton.setOpaque(true);
        stopButton.setBorderPainted(false);
        stopButton.setEnabled(false);
        stopButton.addActionListener(e -> stopSolving());
        inputPanel.add(stopButton);
        
        resetButton = new JButton("Reset");
        resetButton.setFont(new Font("Arial", Font.BOLD, 14));
        resetButton.setBackground(new Color(158, 158, 158));
        resetButton.setForeground(Color.WHITE);
        resetButton.setFocusPainted(false);
        resetButton.setOpaque(true);
        resetButton.setBorderPainted(false);
        resetButton.addActionListener(e -> resetGUI());
        inputPanel.add(resetButton);
        
        panel.add(inputPanel, BorderLayout.NORTH);
        
        // Status panel
        JPanel statusPanel = new JPanel(new BorderLayout(5, 5));
        statusPanel.setBackground(new Color(43, 43, 43));
        
        solutionCountLabel = new JLabel("Solutions Found: 0");
        solutionCountLabel.setFont(new Font("Arial", Font.BOLD, 16));
        solutionCountLabel.setForeground(new Color(100, 150, 255));
        statusPanel.add(solutionCountLabel, BorderLayout.WEST);
        
        statusLabel = new JLabel("Ready to solve");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(Color.LIGHT_GRAY);
        statusPanel.add(statusLabel, BorderLayout.CENTER);
        
        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(250, 20));
        progressBar.setForeground(new Color(100, 150, 255));
        progressBar.setBackground(new Color(60, 60, 60));
        statusPanel.add(progressBar, BorderLayout.EAST);
        
        panel.add(statusPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createSolutionsPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(5, 5));
        mainPanel.setBackground(new Color(43, 43, 43));
        mainPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 120, 200), 2),
            "All Solutions Found",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            new Color(100, 150, 255)
        ));
        
        solutionsPanel = new JPanel();
        solutionsPanel.setLayout(new BoxLayout(solutionsPanel, BoxLayout.Y_AXIS));
        solutionsPanel.setBackground(new Color(30, 30, 30));
        
        JScrollPane scrollPane = new JScrollPane(solutionsPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(new Color(30, 30, 30));
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    private JPanel createThreadPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(5, 5));
        mainPanel.setBackground(new Color(43, 43, 43));
        mainPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 120, 200), 2),
            "Thread Status & Progress",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            new Color(100, 150, 255)
        ));
        
        threadStatusPanel = new JPanel();
        threadStatusPanel.setLayout(new BoxLayout(threadStatusPanel, BoxLayout.Y_AXIS));
        threadStatusPanel.setBackground(new Color(30, 30, 30));
        
        JScrollPane scrollPane = new JScrollPane(threadStatusPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getViewport().setBackground(new Color(30, 30, 30));
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new EmptyBorder(5, 10, 10, 10));
        panel.setBackground(new Color(43, 43, 43));
        
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topRow.setBackground(new Color(43, 43, 43));
        timeLabel = new JLabel("Time: 0 ms");
        timeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        timeLabel.setForeground(Color.WHITE);
        topRow.add(timeLabel);
        
        panel.add(topRow, BorderLayout.NORTH);
        
        logArea = new JTextArea(4, 50);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logArea.setBackground(new Color(30, 30, 30));
        logArea.setForeground(Color.LIGHT_GRAY);
        logArea.setCaretColor(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(logArea);
        TitledBorder logBorder = BorderFactory.createTitledBorder("Execution Log");
        logBorder.setTitleColor(Color.LIGHT_GRAY);
        scrollPane.setBorder(logBorder);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void startSolving() {
        if (isRunning) return;
        
        try {
            currentN = (Integer) nSpinner.getValue();
            currentThreadCount = (Integer) threadSpinner.getValue();
            currentDelay = (Integer) delaySpinner.getValue();
            
            if (currentN < 1 || currentN > 20) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter N between 1 and 20", 
                    "Invalid Input", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Clear previous results
            allSolutions.clear();
            solutionsPanel.removeAll();
            threadStatusPanel.removeAll();
            logArea.setText("");
            solutionCountLabel.setText("Solutions Found: 0");
            
            // Update UI state
            isRunning = true;
            startButton.setEnabled(false);
            stopButton.setEnabled(true);
            nSpinner.setEnabled(false);
            threadSpinner.setEnabled(false);
            delaySpinner.setEnabled(false);
            
            statusLabel.setText("Solving...");
            progressBar.setIndeterminate(true);
            
            log("Starting solver with N=" + currentN + ", Threads=" + currentThreadCount + ", Delay=" + currentDelay + "ms");
            
            // Create thread pool
            executor = Executors.newFixedThreadPool(currentThreadCount);
            
            // Create thread status panels
            List<ThreadStatusPanel> threadPanels = new ArrayList<>();
            for (int i = 0; i < currentThreadCount; i++) {
                ThreadStatusPanel tsp = new ThreadStatusPanel(i, currentN);
                threadPanels.add(tsp);
                threadStatusPanel.add(tsp);
                threadStatusPanel.add(Box.createVerticalStrut(5));
            }
            threadStatusPanel.revalidate();
            threadStatusPanel.repaint();
            
            long startTime = System.currentTimeMillis();
            
            // Submit tasks
            List<Future<?>> futures = new ArrayList<>();
            AtomicInteger solutionsFound = new AtomicInteger(0);
            
            for (int col = 0; col < currentN; col++) {
                final int startCol = col;
                final int threadIndex = col % currentThreadCount;
                final ThreadStatusPanel tsp = threadPanels.get(threadIndex);
                
                Future<?> future = executor.submit(() -> {
                    if (!isRunning) return;
                    
                    SwingUtilities.invokeLater(() -> {
                        tsp.setStatus("Exploring column " + startCol);
                        tsp.setWorking(true);
                    });
                    
                    try {
                        RealTimeIterativeNQueenSolver solver = new RealTimeIterativeNQueenSolver(
                            currentN, 
                            currentDelay, 
                            tsp
                        );
                        
                        List<int[][]> solutions = solver.solveFromColumn(startCol);
                        
                        if (isRunning && !solutions.isEmpty()) {
                            synchronized (allSolutions) {
                                allSolutions.addAll(solutions);
                                int totalFound = solutionsFound.addAndGet(solutions.size());
                                
                                SwingUtilities.invokeLater(() -> {
                                    for (int[][] sol : solutions) {
                                        addSolutionToPanel(sol, startCol, threadIndex);
                                    }
                                    solutionCountLabel.setText("Solutions Found: " + totalFound);
                                });
                            }
                            
                            log("Thread " + threadIndex + " found " + solutions.size() + 
                                " solution(s) from column " + startCol);
                        }
                        
                        SwingUtilities.invokeLater(() -> {
                            tsp.setStatus("Completed column " + startCol);
                            tsp.setSolved(solutions.size() > 0);
                            tsp.setWorking(false);
                        });
                        
                    } catch (Exception e) {
                        log("Thread " + threadIndex + " error: " + e.getMessage());
                        SwingUtilities.invokeLater(() -> {
                            tsp.setStatus("Error");
                            tsp.setWorking(false);
                        });
                    }
                });
                
                futures.add(future);
            }
            
            // Wait for completion
            new Thread(() -> {
                try {
                    for (Future<?> f : futures) {
                        if (!isRunning) break;
                        f.get();
                    }
                } catch (Exception e) {
                    log("Error: " + e.getMessage());
                } finally {
                    long endTime = System.currentTimeMillis();
                    long duration = endTime - startTime;
                    
                    SwingUtilities.invokeLater(() -> {
                        progressBar.setIndeterminate(false);
                        progressBar.setValue(100);
                        
                        if (isRunning) {
                            statusLabel.setText("Completed!");
                            timeLabel.setText("Time: " + duration + " ms");
                            log("Solving completed in " + duration + " ms. Total solutions: " + allSolutions.size());
                            
                            if (allSolutions.isEmpty()) {
                                log("No solutions found for N=" + currentN);
                            }
                        } else {
                            statusLabel.setText("Stopped");
                            timeLabel.setText("Time: " + duration + " ms (interrupted)");
                            log("Stopped. Solutions found: " + allSolutions.size());
                        }
                        
                        finishSolving();
                    });
                }
            }).start();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            finishSolving();
        }
    }
    
    private void stopSolving() {
        isRunning = false;
        if (executor != null) {
            executor.shutdownNow();
        }
        log("Stop requested by user");
    }
    
    private void resetGUI() {
        if (isRunning) {
            stopSolving();
        }
        
        allSolutions.clear();
        solutionsPanel.removeAll();
        threadStatusPanel.removeAll();
        logArea.setText("");
        
        solutionCountLabel.setText("Solutions Found: 0");
        statusLabel.setText("Ready to solve");
        timeLabel.setText("Time: 0 ms");
        progressBar.setValue(0);
        
        solutionsPanel.revalidate();
        solutionsPanel.repaint();
        threadStatusPanel.revalidate();
        threadStatusPanel.repaint();
        
        log("GUI reset");
    }
    
    private void finishSolving() {
        isRunning = false;
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        nSpinner.setEnabled(true);
        threadSpinner.setEnabled(true);
        delaySpinner.setEnabled(true);
        
        if (executor != null) {
            executor.shutdown();
        }
    }
    
    private void addSolutionToPanel(int[][] board, int startCol, int threadId) {
        JPanel solutionContainer = new JPanel(new BorderLayout(5, 5));
        solutionContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 70), 1),
            new EmptyBorder(5, 5, 5, 5)
        ));
        solutionContainer.setBackground(new Color(50, 50, 50));
        solutionContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        
        ChessBoardPanel boardPanel = new ChessBoardPanel(board);
        solutionContainer.add(boardPanel, BorderLayout.CENTER);
        
        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        infoPanel.setBackground(new Color(50, 50, 50));
        
        JLabel solutionLabel = new JLabel("Solution #" + (allSolutions.size()), SwingConstants.CENTER);
        solutionLabel.setFont(new Font("Arial", Font.BOLD, 12));
        solutionLabel.setForeground(Color.WHITE);
        infoPanel.add(solutionLabel);
        
        JLabel detailLabel = new JLabel("Thread " + threadId + " | Col " + startCol, SwingConstants.CENTER);
        detailLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        detailLabel.setForeground(Color.LIGHT_GRAY);
        infoPanel.add(detailLabel);
        
        solutionContainer.add(infoPanel, BorderLayout.SOUTH);
        
        solutionsPanel.add(solutionContainer);
        solutionsPanel.add(Box.createVerticalStrut(10));
        solutionsPanel.revalidate();
        solutionsPanel.repaint();
    }
    
    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = java.time.LocalTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
            logArea.append("[" + timestamp + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
    
    // Chess board display panel
    class ChessBoardPanel extends JPanel {
        private int[][] board;
        private static final int CELL_SIZE = 25;
        
        public ChessBoardPanel(int[][] board) {
            this.board = board;
            int size = board.length;
            setPreferredSize(new Dimension(size * CELL_SIZE, size * CELL_SIZE));
            setBackground(new Color(50, 50, 50));
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int n = board.length;
            
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if ((i + j) % 2 == 0) {
                        g2d.setColor(new Color(240, 217, 181));
                    } else {
                        g2d.setColor(new Color(181, 136, 99));
                    }
                    g2d.fillRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                    
                    if (board[i][j] == 1) {
                        g2d.setColor(new Color(220, 50, 50));
                        g2d.setFont(new Font("Arial Unicode MS", Font.BOLD, CELL_SIZE - 2));
                        String queen = "♛";
                        FontMetrics fm = g2d.getFontMetrics();
                        int x = j * CELL_SIZE + (CELL_SIZE - fm.stringWidth(queen)) / 2;
                        int y = i * CELL_SIZE + (CELL_SIZE + fm.getAscent() - fm.getDescent()) / 2;
                        g2d.drawString(queen, x, y);
                    }
                }
            }
            
            g2d.setColor(new Color(100, 100, 100));
            for (int i = 0; i <= n; i++) {
                g2d.drawLine(0, i * CELL_SIZE, n * CELL_SIZE, i * CELL_SIZE);
                g2d.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, n * CELL_SIZE);
            }
        }
    }
    
    // Thread status panel with mini board
    class ThreadStatusPanel extends JPanel {
        private JLabel threadLabel;
        private JLabel statusLabel;
        private JLabel rowLabel;
        private JProgressBar progressBar;
        private MiniBoard miniBoard;
        private boolean solved = false;
        
        public ThreadStatusPanel(int threadId, int size) {
            setLayout(new BorderLayout(5, 5));
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 70, 70)),
                new EmptyBorder(8, 8, 8, 8)
            ));
            setBackground(new Color(50, 50, 50));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
            
            JPanel infoPanel = new JPanel(new GridLayout(3, 1, 2, 2));
            infoPanel.setBackground(new Color(50, 50, 50));
            
            threadLabel = new JLabel("Thread " + threadId);
            threadLabel.setFont(new Font("Arial", Font.BOLD, 13));
            threadLabel.setForeground(Color.WHITE);
            infoPanel.add(threadLabel);
            
            statusLabel = new JLabel("Idle");
            statusLabel.setFont(new Font("Arial", Font.PLAIN, 11));
            statusLabel.setForeground(Color.LIGHT_GRAY);
            infoPanel.add(statusLabel);
            
            rowLabel = new JLabel("Row: -");
            rowLabel.setFont(new Font("Arial", Font.PLAIN, 10));
            rowLabel.setForeground(Color.GRAY);
            infoPanel.add(rowLabel);
            
            add(infoPanel, BorderLayout.NORTH);
            
            miniBoard = new MiniBoard(size);
            add(miniBoard, BorderLayout.CENTER);
            
            progressBar = new JProgressBar();
            progressBar.setIndeterminate(false);
            progressBar.setStringPainted(true);
            progressBar.setPreferredSize(new Dimension(100, 18));
            progressBar.setForeground(new Color(100, 150, 255));
            progressBar.setBackground(new Color(40, 40, 40));
            add(progressBar, BorderLayout.SOUTH);
        }
        
        public void setStatus(String status) {
            statusLabel.setText(status);
        }
        
        public void setWorking(boolean working) {
            progressBar.setIndeterminate(working);
            if (!working) {
                progressBar.setValue(100);
            }
            if (working && !solved) {
                setBackground(new Color(70, 60, 40));
                progressBar.setForeground(new Color(255, 152, 0));
            } else if (!working && !solved) {
                setBackground(new Color(50, 50, 50));
                progressBar.setForeground(new Color(100, 150, 255));
            }
        }
        
        public void setSolved(boolean solved) {
            this.solved = solved;
            if (solved) {
                statusLabel.setForeground(new Color(76, 175, 80));
                threadLabel.setForeground(new Color(76, 175, 80));
                setBackground(new Color(40, 60, 40));
                progressBar.setForeground(new Color(76, 175, 80));
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(76, 175, 80), 2),
                    new EmptyBorder(8, 8, 8, 8)
                ));
            }
        }
        
        public void updateBoard(int[][] board, int currentRow) {
            SwingUtilities.invokeLater(() -> {
                miniBoard.updateBoard(board);
                rowLabel.setText("Row: " + currentRow + "/" + board.length);
            });
        }
        
        class MiniBoard extends JPanel {
            private int[][] board;
            private int size;
            private static final int CELL = 15;
            
            public MiniBoard(int size) {
                this.size = size;
                this.board = new int[size][size];
                setPreferredSize(new Dimension(size * CELL, size * CELL));
                setBackground(new Color(50, 50, 50));
            }
            
            public void updateBoard(int[][] board) {
                this.board = board;
                repaint();
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                for (int i = 0; i < size; i++) {
                    for (int j = 0; j < size; j++) {
                        if ((i + j) % 2 == 0) {
                            g2d.setColor(new Color(240, 217, 181));
                        } else {
                            g2d.setColor(new Color(181, 136, 99));
                        }
                        g2d.fillRect(j * CELL, i * CELL, CELL, CELL);
                        
                        if (board[i][j] == 1) {
                            g2d.setColor(new Color(220, 50, 50));
                            int m = CELL / 4;
                            g2d.fillOval(j * CELL + m, i * CELL + m, CELL - 2 * m, CELL - 2 * m);
                        }
                    }
                }
                
                g2d.setColor(Color.GRAY);
                for (int i = 0; i <= size; i++) {
                    g2d.drawLine(0, i * CELL, size * CELL, i * CELL);
                    g2d.drawLine(i * CELL, 0, i * CELL, size * CELL);
                }
            }
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new NQueensGUI().setVisible(true);
        });
    }

    public void updateThreadPanel(int threadId, int[][] copyBoard, int size, boolean b) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateThreadPanel'");
    }
}