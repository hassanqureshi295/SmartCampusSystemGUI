package utils;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;

public class Theme {
    
    // Core Colors
    public static final Color PRIMARY       = new Color(67, 56, 202); // Indigo 700
    public static final Color PRIMARY_HOVER = new Color(79, 70, 229); // Indigo 600
    public static final Color BACKGROUND    = new Color(248, 250, 252); // Slate 50
    public static final Color PANEL_BG      = new Color(255, 255, 255); // White
    public static final Color TEXT_MAIN     = new Color(15, 23, 42); // Slate 900
    public static final Color TEXT_MUTED    = new Color(100, 116, 139); // Slate 500
    public static final Color BORDER        = new Color(226, 232, 240); // Slate 200

    public static void applyGlobalTheme() {
        try {
            // Use CrossPlatform LAF so our custom backgrounds aren't overridden by Windows Native LAF
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Global Fonts
        Font mainFont = new Font("SansSerif", Font.PLAIN, 14);
        Font boldFont = new Font("SansSerif", Font.BOLD, 14);

        UIManager.put("Label.font", mainFont);
        UIManager.put("Label.foreground", TEXT_MAIN);

        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("ScrollPane.background", BACKGROUND);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());

        // Button Styling
        UIManager.put("Button.font", boldFont);
        UIManager.put("Button.background", PRIMARY);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        UIManager.put("Button.border", BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY, 1, true),
            BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));

        // TextField & ComboBox Styling
        Border inputBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        );
        UIManager.put("TextField.font", mainFont);
        UIManager.put("TextField.border", inputBorder);
        UIManager.put("TextField.background", PANEL_BG);
        UIManager.put("TextField.foreground", TEXT_MAIN);
        UIManager.put("TextField.caretForeground", PRIMARY);
        
        UIManager.put("PasswordField.font", mainFont);
        UIManager.put("PasswordField.border", inputBorder);
        
        UIManager.put("ComboBox.font", mainFont);
        UIManager.put("ComboBox.border", inputBorder);
        UIManager.put("ComboBox.background", PANEL_BG);
        UIManager.put("ComboBox.foreground", TEXT_MAIN);

        // Table Styling
        UIManager.put("Table.font", mainFont);
        UIManager.put("Table.rowHeight", 32);
        UIManager.put("Table.background", PANEL_BG);
        UIManager.put("Table.foreground", TEXT_MAIN);
        UIManager.put("Table.selectionBackground", new Color(224, 231, 255)); // Indigo 100
        UIManager.put("Table.selectionForeground", TEXT_MAIN);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));

        UIManager.put("TableHeader.font", boldFont);
        UIManager.put("TableHeader.background", new Color(241, 245, 249)); // Slate 100
        UIManager.put("TableHeader.foreground", TEXT_MAIN);
        UIManager.put("TableHeader.cellBorder", BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        // Dialog backgrounds
        UIManager.put("OptionPane.background", PANEL_BG);
        UIManager.put("OptionPane.messageForeground", TEXT_MAIN);
        UIManager.put("OptionPane.messageFont", mainFont);
        
        // Titled borders
        UIManager.put("TitledBorder.font", boldFont);
        UIManager.put("TitledBorder.titleColor", PRIMARY);
        UIManager.put("TitledBorder.border", BorderFactory.createLineBorder(BORDER));
    }
}
