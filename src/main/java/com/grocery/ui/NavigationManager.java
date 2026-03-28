package com.grocery.ui;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Singleton Navigation Manager to handle CardLayout transitions safely 
 * without passing the MainFrame to every single panel.
 */
public class NavigationManager {

    private static NavigationManager instance;
    private JPanel mainCardPanel;
    private CardLayout cardLayout;
    private final Map<String, JPanel> registeredPanels;

    private NavigationManager() {
        this.registeredPanels = new HashMap<>();
    }

    public static synchronized NavigationManager getInstance() {
        if (instance == null) {
            instance = new NavigationManager();
        }
        return instance;
    }

    /**
     * Initializes the manager with the main container and its layout.
     */
    public void init(JPanel mainCardPanel, CardLayout cardLayout) {
        this.mainCardPanel = mainCardPanel;
        this.cardLayout = cardLayout;
    }

    /**
     * Registers a panel with a specific name.
     */
    public void registerPanel(String name, JPanel panel) {
        registeredPanels.put(name, panel);
        mainCardPanel.add(panel, name);
    }

    /**
     * Switches to the given panel if it exists.
     */
    public void showPanel(String name) {
        if (mainCardPanel != null && cardLayout != null && registeredPanels.containsKey(name)) {
            cardLayout.show(mainCardPanel, name);
            
            // Optional: call a method to refresh the panel's data when it's shown
            JPanel panel = registeredPanels.get(name);
            if (panel instanceof Refreshable) {
                ((Refreshable) panel).refresh();
            }
        } else {
            System.err.println("❌ Panel not registered: " + name);
        }
    }
}
