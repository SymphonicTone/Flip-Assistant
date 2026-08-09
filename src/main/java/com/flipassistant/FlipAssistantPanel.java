package com.flipassistant;

import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class FlipAssistantPanel extends PluginPanel
{
    // ── Colors matching RuneLite's dark theme ─────────────────────────────────
    private static final Color BACKGROUND    = ColorScheme.DARK_GRAY_COLOR;
    private static final Color DARKER_BG     = ColorScheme.DARKER_GRAY_COLOR;
    private static final Color ORANGE        = new Color(255, 152, 0);
    private static final Color GREEN         = new Color(0, 230, 64);
    private static final Color RED           = new Color(255, 82, 82);
    private static final Color TEXT_COLOR    = Color.WHITE;
    private static final Color SUBTEXT_COLOR = new Color(180, 180, 180);

    // ── Action box ────────────────────────────────────────────────────────────
    private final JLabel actionLabel;

    // ── Availability buttons ──────────────────────────────────────────────────
    private final JButton btn5m;
    private final JButton btn30m;
    private final JButton btn2h;
    private final JButton btn8h;
    private JButton selectedAvailability;

    // ── Risk buttons ──────────────────────────────────────────────────────────
    private final JButton btnLow;
    private final JButton btnMed;
    private final JButton btnHigh;
    private JButton selectedRisk;

    // ── Stats ─────────────────────────────────────────────────────────────────
    private final JLabel profitLabel;
    private final JLabel unrealizedLabel;
    private final JLabel flipsLabel;
    private final JLabel roiLabel;
    private final JLabel sessionTimeLabel;
    private final JLabel hourlyProfitLabel;
    private final JLabel portfolioLabel;

    public FlipAssistantPanel()
    {
        super();
        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        // Main vertical stack
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(8, 8, 8, 8));
        mainPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ══════════════════════════════════════════════════════════════════════
        // CARD 1 — Action box
        // ══════════════════════════════════════════════════════════════════════
        JPanel actionBox = new JPanel(new BorderLayout());
        actionBox.setBackground(DARKER_BG);
        actionBox.setBorder(new EmptyBorder(14, 8, 14, 8));
        actionBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        actionLabel = new JLabel("<html><center>Log in to the game<br>to get a flip suggestion</center></html>");
        actionLabel.setForeground(SUBTEXT_COLOR);
        actionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        actionLabel.setFont(actionLabel.getFont().deriveFont(16f));
        actionBox.add(actionLabel, BorderLayout.CENTER);

        mainPanel.add(actionBox);
        mainPanel.add(Box.createVerticalStrut(8));

        // ══════════════════════════════════════════════════════════════════════
        // CARD 2 — Settings (availability + risk), grouped in one dark card
        // ══════════════════════════════════════════════════════════════════════
        JPanel settingsCard = new JPanel();
        settingsCard.setLayout(new BoxLayout(settingsCard, BoxLayout.Y_AXIS));
        settingsCard.setBackground(DARKER_BG);
        settingsCard.setBorder(new EmptyBorder(10, 8, 10, 8));
        settingsCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        settingsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Availability row
        JLabel availLabel = new JLabel("How often do you adjust offers?");
        availLabel.setForeground(SUBTEXT_COLOR);
        availLabel.setFont(availLabel.getFont().deriveFont(16f));
        availLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        settingsCard.add(availLabel);
        settingsCard.add(Box.createVerticalStrut(4));

        JPanel availButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        availButtons.setBackground(DARKER_BG);
        availButtons.setAlignmentX(Component.LEFT_ALIGNMENT);
        availButtons.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        btn5m  = makeToggleButton("5m");
        btn30m = makeToggleButton("30m");
        btn2h  = makeToggleButton("2h");
        btn8h  = makeToggleButton("8h");
        availButtons.add(btn5m);
        availButtons.add(btn30m);
        availButtons.add(btn2h);
        availButtons.add(btn8h);
        settingsCard.add(availButtons);
        settingsCard.add(Box.createVerticalStrut(8));

        // Risk row
        JPanel riskPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        riskPanel.setBackground(DARKER_BG);
        riskPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        riskPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel riskLabel = new JLabel("Risk level:");
        riskLabel.setForeground(SUBTEXT_COLOR);
        riskLabel.setFont(riskLabel.getFont().deriveFont(16f));
        riskPanel.add(riskLabel);

        btnLow  = makeToggleButton("Low");
        btnMed  = makeToggleButton("Med");
        btnHigh = makeToggleButton("High");
        riskPanel.add(btnLow);
        riskPanel.add(btnMed);
        riskPanel.add(btnHigh);

        settingsCard.add(riskPanel);

        mainPanel.add(settingsCard);
        mainPanel.add(Box.createVerticalStrut(8));

        // ══════════════════════════════════════════════════════════════════════
        // CARD 3 — Stats (session header + profit + stat grid)
        // ══════════════════════════════════════════════════════════════════════
        JPanel statsCard = new JPanel();
        statsCard.setLayout(new BoxLayout(statsCard, BoxLayout.Y_AXIS));
        statsCard.setBackground(DARKER_BG);
        statsCard.setBorder(new EmptyBorder(10, 8, 10, 8));
        statsCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Session header
        JPanel sessionHeader = new JPanel(new BorderLayout());
        sessionHeader.setBackground(DARKER_BG);
        sessionHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        sessionHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JComboBox<String> periodDropdown = new JComboBox<>(new String[]{
                "Session", "1h", "4h", "12h", "1d", "1w", "1m", "All time"
        });
        periodDropdown.setBackground(BACKGROUND);
        periodDropdown.setForeground(TEXT_COLOR);
        periodDropdown.setFont(periodDropdown.getFont().deriveFont(16f));

        JButton resetBtn = new JButton("Reset session");
        resetBtn.setBackground(BACKGROUND);
        resetBtn.setForeground(SUBTEXT_COLOR);
        resetBtn.setFont(resetBtn.getFont().deriveFont(16f));
        resetBtn.setBorder(new EmptyBorder(2, 6, 2, 6));
        resetBtn.setFocusPainted(false);
        resetBtn.addActionListener(e -> onResetSession());

        sessionHeader.add(periodDropdown, BorderLayout.WEST);
        sessionHeader.add(resetBtn, BorderLayout.EAST);
        statsCard.add(sessionHeader);
        statsCard.add(Box.createVerticalStrut(6));

        // Divider inside the card
        JSeparator sep = new JSeparator();
        sep.setForeground(BACKGROUND);
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        statsCard.add(sep);
        statsCard.add(Box.createVerticalStrut(6));

        // Profit headline
        JPanel profitRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        profitRow.setBackground(DARKER_BG);
        profitRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        profitRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel profitTitle = new JLabel("Profit:");
        profitTitle.setForeground(TEXT_COLOR);
        profitTitle.setFont(profitTitle.getFont().deriveFont(Font.BOLD, 12f));

        profitLabel = new JLabel("0 gp");
        profitLabel.setForeground(GREEN);
        profitLabel.setFont(profitLabel.getFont().deriveFont(Font.BOLD, 12f));

        profitRow.add(profitTitle);
        profitRow.add(profitLabel);
        statsCard.add(profitRow);
        statsCard.add(Box.createVerticalStrut(6));

        // Stats grid
        JPanel statsPanel = new JPanel(new GridLayout(0, 2, 4, 4));
        statsPanel.setBackground(DARKER_BG);
        statsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        unrealizedLabel   = new JLabel("0 gp");
        flipsLabel        = new JLabel("0");
        roiLabel          = new JLabel("-0.00%");
        sessionTimeLabel  = new JLabel("00:00:00");
        hourlyProfitLabel = new JLabel("0 gp/hr");
        portfolioLabel    = new JLabel("0 gp");

        addStatRow(statsPanel, "Unrealized profit:", unrealizedLabel);
        addStatRow(statsPanel, "Flips made:",        flipsLabel);
        addStatRow(statsPanel, "ROI:",               roiLabel);
        addStatRow(statsPanel, "Session time:",      sessionTimeLabel);
        addStatRow(statsPanel, "Hourly profit:",     hourlyProfitLabel);
        addStatRow(statsPanel, "Portfolio value:",   portfolioLabel);

        statsCard.add(statsPanel);

        mainPanel.add(statsCard);

        // Set default selections
        selectAvailability(btn5m);
        selectRisk(btnMed);

        // Wire availability buttons
        btn5m.addActionListener(e  -> selectAvailability(btn5m));
        btn30m.addActionListener(e -> selectAvailability(btn30m));
        btn2h.addActionListener(e  -> selectAvailability(btn2h));
        btn8h.addActionListener(e  -> selectAvailability(btn8h));

        // Wire risk buttons
        btnLow.addActionListener(e  -> selectRisk(btnLow));
        btnMed.addActionListener(e  -> selectRisk(btnMed));
        btnHigh.addActionListener(e -> selectRisk(btnHigh));

        add(mainPanel, BorderLayout.NORTH);
    }

    // ── UI helpers ────────────────────────────────────────────────────────────

    private JButton makeToggleButton(String text)
    {
        JButton btn = new JButton(text);
        btn.setBackground(BACKGROUND);
        btn.setForeground(SUBTEXT_COLOR);
        btn.setFont(btn.getFont().deriveFont(16f));
        btn.setBorder(new EmptyBorder(3, 8, 3, 8));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void addStatRow(JPanel panel, String labelText, JLabel valueLabel)
    {
        JLabel label = new JLabel(labelText);
        label.setForeground(SUBTEXT_COLOR);
        label.setFont(label.getFont().deriveFont(16f));

        valueLabel.setForeground(new Color(200, 200, 200));
        valueLabel.setFont(valueLabel.getFont().deriveFont(16f));
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        panel.add(label);
        panel.add(valueLabel);
    }

    private void selectAvailability(JButton selected)
    {
        if (selectedAvailability != null)
        {
            selectedAvailability.setBackground(BACKGROUND);
            selectedAvailability.setForeground(SUBTEXT_COLOR);
        }
        selected.setBackground(ORANGE);
        selected.setForeground(Color.WHITE);
        selectedAvailability = selected;
    }

    private void selectRisk(JButton selected)
    {
        if (selectedRisk != null)
        {
            selectedRisk.setBackground(BACKGROUND);
            selectedRisk.setForeground(SUBTEXT_COLOR);
        }

        Color riskColor;
        Color riskText;
        if(selected == btnLow){
            riskColor = GREEN;
            riskText = Color.BLACK;
        }
        else if (selected == btnMed){
            riskColor = ORANGE;
            riskText = Color.BLACK;
        }
        else {
            riskColor = RED;
            riskText = Color.WHITE;
        }
        selected.setBackground(riskColor);
        selected.setForeground(riskText);
        selectedRisk = selected;
    }

    private void onResetSession()
    {
        // Will wire to positions DB later
        profitLabel.setText("0 gp");
        unrealizedLabel.setText("0 gp");
        flipsLabel.setText("0");
        roiLabel.setText("-0.00%");
        sessionTimeLabel.setText("00:00:00");
        hourlyProfitLabel.setText("0 gp/hr");
        portfolioLabel.setText("0 gp");
    }

    // ── Public update methods (called from FlipAssistantPlugin) ───────────────

    public void setActionText(String html)
    {
        SwingUtilities.invokeLater(() -> actionLabel.setText(html));
    }

    public void setProfit(long gp)
    {
        SwingUtilities.invokeLater(() ->
        {
            profitLabel.setText(String.format("%,d gp", gp));
            profitLabel.setForeground(gp >= 0 ? GREEN : RED);
        });
    }

    public String getAvailability()
    {
        if (selectedAvailability == btn5m)  return "5m";
        if (selectedAvailability == btn30m) return "30m";
        if (selectedAvailability == btn2h)  return "2h";
        return "8h";
    }

    public String getRisk()
    {
        if (selectedRisk == btnLow)  return "low";
        if (selectedRisk == btnMed)  return "med";
        return "high";
    }
}