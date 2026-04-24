import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Premium Multi-Timer Dashboard
 * Designed for Moayed: Black & Red Aesthetics
 */
public class MultiTimerApp extends JFrame {

    // --- Design System ---
    public static final Color COLOR_BG = new Color(10, 10, 10);        // Deep Black
    public static final Color COLOR_SURFACE = new Color(24, 24, 24);   // Dark Gray
    public static final Color COLOR_ACCENT = new Color(229, 57, 53);   // Vibrant Red
    public static final Color COLOR_TEXT = new Color(245, 245, 245);   // Off-White
    public static final Color COLOR_TEXT_DIM = new Color(160, 160, 160);
    public static final Font FONT_TITLE = new Font("Inter", Font.BOLD, 22);
    public static final Font FONT_LABEL = new Font("Inter", Font.PLAIN, 14);
    public static final Font FONT_TIMER = new Font("Monospaced", Font.BOLD, 32);

    private JPanel timersPanel;
    private JSpinner hoursSpinner, minutesSpinner, secondsSpinner;

    public MultiTimerApp() {
        setTitle("PREMIUM MULTI-TIMER");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 700);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(COLOR_BG);
        headerPanel.setBorder(new EmptyBorder(30, 25, 20, 25));

        JLabel titleLabel = new JLabel("TIMER DASHBOARD");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(COLOR_ACCENT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // Input Panel
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        inputPanel.setOpaque(false);

        hoursSpinner = createStyledSpinner("HH", 99);
        minutesSpinner = createStyledSpinner("MM", 59);
        secondsSpinner = createStyledSpinner("SS", 59);

        inputPanel.add(hoursSpinner);
        inputPanel.add(minutesSpinner);
        inputPanel.add(secondsSpinner);
        headerPanel.add(inputPanel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        JButton addTimerButton = createStyledButton("START NEW TIMER", true);
        addTimerButton.addActionListener(e -> addTimer());
        addTimerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(addTimerButton);

        add(headerPanel, BorderLayout.NORTH);

        // Timers Container
        timersPanel = new JPanel();
        timersPanel.setLayout(new BoxLayout(timersPanel, BoxLayout.Y_AXIS));
        timersPanel.setBackground(COLOR_BG);
        timersPanel.setBorder(new EmptyBorder(10, 25, 20, 25));

        JScrollPane scrollPane = new JScrollPane(timersPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(COLOR_BG);
        scrollPane.getViewport().setBackground(COLOR_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0)); // Hide scrollbar for "clean" look

        add(scrollPane, BorderLayout.CENTER);
    }

    private JSpinner createStyledSpinner(String label, int max) {
        SpinnerNumberModel model = new SpinnerNumberModel(0, 0, max, 1);
        JSpinner spinner = new JSpinner(model);
        
        // Style the spinner
        spinner.setPreferredSize(new Dimension(70, 45));
        spinner.setBackground(COLOR_SURFACE);
        spinner.setForeground(COLOR_TEXT);
        spinner.setBorder(new LineBorder(new Color(50, 50, 50), 1));

        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spinner, "00");
        JFormattedTextField field = editor.getTextField();
        field.setBackground(COLOR_SURFACE);
        field.setForeground(COLOR_TEXT);
        field.setCaretColor(COLOR_ACCENT);
        field.setFont(new Font("Monospaced", Font.BOLD, 18));
        field.setBorder(null);
        spinner.setEditor(editor);

        return spinner;
    }

    private JButton createStyledButton(String text, boolean isPrimary) {
        JButton button = new JButton(text);
        button.setFont(new Font("Inter", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(200, 45));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color bg = isPrimary ? COLOR_ACCENT : COLOR_SURFACE;
        Color fg = COLOR_TEXT;

        button.setBackground(bg);
        button.setForeground(fg);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bg.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });

        return button;
    }

    private void addTimer() {
        int hours = (Integer) hoursSpinner.getValue();
        int minutes = (Integer) minutesSpinner.getValue();
        int seconds = (Integer) secondsSpinner.getValue();

        int totalSeconds = (hours * 3600) + (minutes * 60) + seconds;

        if (totalSeconds <= 0) {
            showNotification("Please set a duration first.");
            return;
        }

        TimerCard card = new TimerCard(totalSeconds, this);
        timersPanel.add(card);
        timersPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        timersPanel.revalidate();
        timersPanel.repaint();

        // Reset spinners
        hoursSpinner.setValue(0);
        minutesSpinner.setValue(0);
        secondsSpinner.setValue(0);
        
        card.startTimer();
    }

    public void removeTimerCard(TimerCard card) {
        card.stopTimer();
        timersPanel.remove(card);
        timersPanel.revalidate();
        timersPanel.repaint();
    }

    private void showNotification(String msg) {
        UIManager.put("OptionPane.background", COLOR_SURFACE);
        UIManager.put("Panel.background", COLOR_SURFACE);
        UIManager.put("OptionPane.messageForeground", COLOR_TEXT);
        JOptionPane.showMessageDialog(this, msg, "ALERT", JOptionPane.PLAIN_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            new MultiTimerApp().setVisible(true);
        });
    }
}

class TimerCard extends JPanel {
    private final int totalSeconds;
    private int remainingSeconds;
    private ScheduledExecutorService executor;

    private JLabel timeLabel;
    private JProgressBar progressBar;
    private JButton cancelButton;
    private MultiTimerApp parentContainer;

    public TimerCard(int totalSeconds, MultiTimerApp parentContainer) {
        this.totalSeconds = totalSeconds;
        this.remainingSeconds = totalSeconds;
        this.parentContainer = parentContainer;

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 10));
        setBackground(MultiTimerApp.COLOR_SURFACE);
        setBorder(new EmptyBorder(15, 20, 15, 20));
        setMaximumSize(new Dimension(Short.MAX_VALUE, 110));

        // Time Display
        timeLabel = new JLabel(formatTime(remainingSeconds));
        timeLabel.setFont(MultiTimerApp.FONT_TIMER);
        timeLabel.setForeground(MultiTimerApp.COLOR_TEXT);
        
        // Progress Bar
        progressBar = new JProgressBar(0, totalSeconds);
        progressBar.setValue(totalSeconds);
        progressBar.setBackground(new Color(40, 40, 40));
        progressBar.setForeground(MultiTimerApp.COLOR_ACCENT);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(Short.MAX_VALUE, 6));
        progressBar.setUI(new BasicProgressBarUI() {
            protected void paintDeterminate(Graphics g, JComponent c) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(progressBar.getBackground());
                g2d.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 6, 6);
                g2d.setColor(progressBar.getForeground());
                int width = (int) (c.getWidth() * progressBar.getPercentComplete());
                g2d.fillRoundRect(0, 0, width, c.getHeight(), 6, 6);
            }
        });

        // Cancel/Remove Button
        cancelButton = new JButton("×");
        cancelButton.setFont(new Font("Arial", Font.BOLD, 20));
        cancelButton.setForeground(MultiTimerApp.COLOR_TEXT_DIM);
        cancelButton.setBorder(null);
        cancelButton.setContentAreaFilled(false);
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(e -> parentContainer.removeTimerCard(this));
        cancelButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { cancelButton.setForeground(MultiTimerApp.COLOR_ACCENT); }
            @Override
            public void mouseExited(MouseEvent e) { cancelButton.setForeground(MultiTimerApp.COLOR_TEXT_DIM); }
        });

        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(timeLabel, BorderLayout.CENTER);
        centerPanel.add(progressBar, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);
        add(cancelButton, BorderLayout.EAST);
    }

    public void startTimer() {
        executor = Executors.newSingleThreadScheduledExecutor();
        Runnable task = () -> {
            remainingSeconds--;

            SwingUtilities.invokeLater(() -> {
                timeLabel.setText(formatTime(remainingSeconds));
                progressBar.setValue(remainingSeconds);

                if (remainingSeconds <= 0) {
                    stopTimer();
                    timeLabel.setForeground(MultiTimerApp.COLOR_ACCENT);
                    timeLabel.setText("FINISHED");
                    // Simple shake effect simulation could go here
                }
            });
        };
        executor.scheduleAtFixedRate(task, 1, 1, TimeUnit.SECONDS);
    }

    public void stopTimer() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

    private String formatTime(int totalSecs) {
        int h = totalSecs / 3600;
        int m = (totalSecs % 3600) / 60;
        int s = totalSecs % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }
}
