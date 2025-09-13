package TrainTicketingSystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class TrainTicketingSystem extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	// Constants
    private static final double BASE_FARE = 15.0;
    private static final double ADDITIONAL_FARE_PER_STATION = 2.5;
    private static final double DISCOUNT_RATE = 0.20; // 20% discount
    private int cardNumber = 1000000;

    // Card Layout Panel
    private JPanel cardPanel;
    private CardLayout cardLayout;

    // Beep Card Components
    private JTextField beepCardIdField;
    private JRadioButton beepMRTRadio, beepLRTRadio;
    private JComboBox<String> beepDestinationCombo;
    private JLabel totalAmountLabel, balanceLabel;
    private double beepCardBalance = 500.0; // Default balance

    // SJT Components
    private JRadioButton aloneRadio, withCompanyRadio;
    private JTextField companionsField;
    private JCheckBox sjtMRTCheckBox, sjtLRTCheckBox;
    private JComboBox<String> lineCombo, startStationCombo, endStationCombo;
    private JTextArea stationsPassedArea;
    private JLabel totalFareLabel, totalFareLabelPayment, discountAppliedLabel, finalTotalLabel;
    private JRadioButton regularRadio, studentRadio, pwdRadio, seniorRadio;
    private JRadioButton cashRadio, debitRadio, creditRadio, qrRadio;
    private ButtonGroup paymentGroup = new ButtonGroup();
    private ButtonGroup discountGroup = new ButtonGroup();
    private JButton payButton, calculateTotalButton;
    private JTabbedPane tabbedPane;

    // Maps for stations
    private Map<String, List<String>> lineStations;

    public TrainTicketingSystem() {
        setTitle("Nexus Metro Rail Transit Ticketing System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 700);
        setLocationRelativeTo(null);

        initializeStationData();
        setupUI();

        setVisible(true);
    }

    private void initializeStationData() {
        lineStations = new HashMap<>();

        // LRT 1 stations
        lineStations.put("LRT 1", Arrays.asList(
                "Baclaran", "EDSA", "Libertad", "Gil Puyat", "Vito Cruz", "Quirino", "Pedro Gil",
                "United Nations", "Central Terminal", "Carriedo", "Doroteo Jose", "Bambang",
                "Tayuman", "Blumentritt", "R. Papa", "5th Avenue", "Monumento", "Balintawak", "Roosevelt"
        ));

        // LRT 2 stations
        lineStations.put("LRT 2", Arrays.asList(
                "Recto", "Legarda", "Pureza", "V. Mapa", "J. Ruiz", "Gilmore", "Betty Go-Belmonte",
                "Araneta Center-Cubao", "Anonas", "Katipunan", "Santolan", "Marikina", "Antipolo"
        ));

        // MRT 3 stations
        lineStations.put("MRT 3", Arrays.asList(
                "North Avenue", "Quezon Avenue", "Kamuning", "Cubao", "Santolan", "Ortigas",
                "Shaw Boulevard", "Boni", "Guadalupe", "Buendia", "Ayala", "Magallanes", "Taft"
        ));

        // MRT 4 stations (sample)
        lineStations.put("MRT 4", Arrays.asList(
                "Taytay", "Manila East Road", "Tikling Junction", "Cainta Junction"
        ));

        // MRT 7 stations
        lineStations.put("MRT 7", Arrays.asList(
                "North Avenue", "Quezon Memorial Circle", "University Avenue", "Tandang Sora",
                "Don Antonio", "Batasan", "Manggahan", "Doña Carmen", "Regalado", "Mindanao Avenue",
                "Quirino", "Sacred Heart", "Tala", "San Jose Del Monte"
        ));

        // NSCR stations
        lineStations.put("NSCR", Arrays.asList(
                "New Clark City", "Clark International Airport", "Clark", "Angeles", "San Fernando",
                "Apalit", "Calumpit", "Malolos", "Guiguinto", "Balagtas", "Bocaue", "Marilao",
                "Meycauayan", "Valenzuela", "Caloocan", "Solis", "Tutuban", "España", "Santa Mesa",
                "Paco", "Buendia", "EDSA", "Nichols", "FTI", "Bicutan", "Sucat", "Alabang",
                "Muntinlupa", "San Pedro", "Biñan", "Santa Rosa", "Cabuyao", "Calamba"
        ));

        // Metro Manila Subway stations
        lineStations.put("Metro Manila Subway", Arrays.asList(
                "Quirino Highway", "Tandang Sora", "North Avenue", "Quezon Avenue", "East Avenue",
                "Anonas", "Katipunan", "Ortigas", "Shaw Boulevard", "Kalayaan Avenue", "Bonifacio Global City",
                "Lawton", "Senate-Cayetano"
        ));
    }

    private void setupUI() {
        // Main panel with border layout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(0, 51, 153)); // Dark blue
        JLabel headerLabel = new JLabel("Nexus Metro Rail Transit Ticketing System");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Card Layout for main content
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // Main Menu Panel
        JPanel mainMenuPanel = createMainMenuPanel();
        cardPanel.add(mainMenuPanel, "MainMenu");

        // Beep Card Panel
        JPanel beepCardPanel = createBeepCardPanel();
        cardPanel.add(beepCardPanel, "BeepCard");

        // SJT Panel
        JPanel sjtPanel = createSJTPanel();
        cardPanel.add(sjtPanel, "SJT");

        mainPanel.add(cardPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createMainMenuPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 240, 240));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel welcomeLabel = new JLabel("Welcome to Nexus Metro Rail Transit Ticketing System");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(welcomeLabel, gbc);
        
        JLabel selectLabel = new JLabel("Please select your ticket type:");
        selectLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        panel.add(selectLabel, gbc);
        
        JButton beepCardButton = new JButton("Beep Card");
        beepCardButton.setFont(new Font("Arial", Font.BOLD, 14));
        beepCardButton.setBackground(Color.WHITE);
        beepCardButton.setForeground(Color.BLACK);
        beepCardButton.addActionListener(e -> cardLayout.show(cardPanel, "BeepCard"));
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        panel.add(beepCardButton, gbc);
        
        beepCardButton.addMouseListener(new MouseAdapter() {
           public void mouseEntered(MouseEvent e) {
               beepCardButton.setBackground(Color.BLUE);
               beepCardButton.setForeground(Color.WHITE);
               beepCardButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
           }
           
           public void mouseExited(MouseEvent e) {
               beepCardButton.setBackground(Color.WHITE);
               beepCardButton.setForeground(Color.BLACK);
           }
        });
        
        JButton sjtButton = new JButton("Single Journey Ticket");
        sjtButton.setFont(new Font("Arial", Font.BOLD, 14));
        sjtButton.setBackground(Color.WHITE);
        sjtButton.setForeground(Color.BLACK);
        sjtButton.addActionListener(e -> cardLayout.show(cardPanel, "SJT"));
        gbc.gridx = 1;
        panel.add(sjtButton, gbc);
        
        sjtButton.addMouseListener(new MouseAdapter() {
           public void mouseEntered(MouseEvent e) {
               sjtButton.setBackground(Color.YELLOW);
               sjtButton.setForeground(Color.BLACK);
               sjtButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
           }
           
           public void mouseExited(MouseEvent e) {
               sjtButton.setBackground(Color.WHITE);
               sjtButton.setForeground(Color.BLACK);
           }
        });
        
        // Add train map image
        JLabel mapLabel = new JLabel("Nexus Metro Rail Transit Map");
        mapLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(mapLabel, gbc);
        
        return panel;
    }

    private JPanel createBeepCardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Title and back button
        JPanel northPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Beep Card", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        northPanel.add(titleLabel, BorderLayout.CENTER);
        
    JButton backButton = new JButton("Back to Main Menu");
    backButton.addActionListener(e -> cardLayout.show(cardPanel, "MainMenu"));
    northPanel.add(backButton, BorderLayout.WEST);
    panel.add(northPanel, BorderLayout.NORTH);
    
    JPanel buttonPanel = new JPanel(new GridBagLayout());
    buttonPanel.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createEtchedBorder(), "Choose transaction", 
        TitledBorder.LEFT, TitledBorder.TOP, new Font("Arial", Font.BOLD, 14)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        ImageIcon buyCardIcon = new ImageIcon("src/metro/buy.png");
        JButton buyCardButton = new JButton("Buy BEEP Card", buyCardIcon);
        buyCardButton.setHorizontalTextPosition(SwingConstants.RIGHT); // Text beside the image
        buyCardButton.setFont(new Font("Arial", Font.ITALIC, 16)); 
        buyCardButton.setIconTextGap(10); // Small gap between image and text
        buttonPanel.add(buyCardButton, gbc);
        
        buyCardButton.addMouseListener(new MouseAdapter() {
   public void mouseEntered(MouseEvent e) {
       buyCardButton.setBackground(Color.CYAN);
       buyCardButton.setForeground(Color.BLACK);
       buyCardButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
   }
   
   public void mouseExited(MouseEvent e) {
       buyCardButton.setBackground(Color.LIGHT_GRAY);
       buyCardButton.setForeground(Color.BLACK);
   }
});
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        ImageIcon reloadCardIcon = new ImageIcon("src/metro/reload.png");
        JButton reloadCardButton = new JButton("Reload BEEP Card", reloadCardIcon);
        reloadCardButton.setHorizontalTextPosition(SwingConstants.RIGHT); // Text beside the image
        reloadCardButton.setFont(new Font("Arial", Font.ITALIC, 16)); 
        reloadCardButton.setIconTextGap(10);
        buttonPanel.add(reloadCardButton, gbc);
        
        reloadCardButton.addMouseListener(new MouseAdapter() {
   public void mouseEntered(MouseEvent e) {
       reloadCardButton.setBackground(Color.GREEN);
       reloadCardButton.setForeground(Color.BLACK);
       reloadCardButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
   }
   
   public void mouseExited(MouseEvent e) {
       reloadCardButton.setBackground(Color.LIGHT_GRAY);
       reloadCardButton.setForeground(Color.BLACK);
   }
});

    panel.add(buttonPanel, BorderLayout.CENTER);

    // Action listeners for buttons
    buyCardButton.addActionListener(e -> buyNewBeepCard());
    reloadCardButton.addActionListener(e -> openReloadPage());

    return panel;
}

    private void buyNewBeepCard() {
    cardNumber++;
    double loadAmount = 70.00;  // Load Amount
    double cardCost = 30.00;    // Card Cost
    double totalAmount = loadAmount + cardCost;  // Total Amount = Card Cost + Load Amount

    // Generate the receipt with the correct total amount
    generateReceipt("Buy New Card", cardNumber, loadAmount, totalAmount, cardCost);

}

private void openReloadPage() {
    JFrame reloadFrame = new JFrame("💵 Reload BEEP Card");
    reloadFrame.setSize(400, 300);
    reloadFrame.setLayout(new BorderLayout());

    JButton backButton = new JButton("Back to Main Menu");
    backButton.addActionListener(e -> cardLayout.show(cardPanel, "MainMenu"));
    reloadFrame.add(backButton, BorderLayout.WEST);
    
    JPanel buttonPanel = new JPanel(new GridBagLayout());
    buttonPanel.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createEtchedBorder(), "Add Details", 
        TitledBorder.LEFT, TitledBorder.TOP, new Font("Arial", Font.BOLD, 14)));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);

    // Card Number Input Field
    JLabel cardNumberLabel = new JLabel("Card Number:");
    JTextField cardNumberField = new JTextField(20);
    gbc.gridx = 0;
    gbc.gridy = 0;
    buttonPanel.add(cardNumberLabel, gbc);
    gbc.gridx = 1;
    buttonPanel.add(cardNumberField, gbc);
    
    cardNumberField.addKeyListener(new KeyAdapter(){
       public void keyTyped(KeyEvent e) {
           char c = e.getKeyChar();
           if (!Character.isDigit(c)) {
               e.consume();
               Toolkit.getDefaultToolkit().beep();
           }
       }
    });

    // Load Amount Input Field
    JLabel loadAmountLabel = new JLabel("Load Amount:");
    JTextField loadAmountField = new JTextField(20);
    gbc.gridx = 0;
    gbc.gridy = 1;
    buttonPanel.add(loadAmountLabel, gbc);
    gbc.gridx = 1;
    buttonPanel.add(loadAmountField, gbc);
    
        loadAmountField.addKeyListener(new KeyAdapter(){
       public void keyTyped(KeyEvent e) {
           char c = e.getKeyChar();
           if (!Character.isDigit(c)) {
               e.consume();
               Toolkit.getDefaultToolkit().beep();
           }
       }
    });
    
    // Total Amount Display
    JLabel totalAmountLabel = new JLabel("Total Amount:");
    JLabel totalAmountValueLabel = new JLabel("₱0.00");
    gbc.gridx = 0;
    gbc.gridy = 2;
    buttonPanel.add(totalAmountLabel, gbc);
    gbc.gridx = 1;
    buttonPanel.add(totalAmountValueLabel, gbc);
    
    

    // Reload Button
    JButton reloadButton = new JButton("Reload");
    reloadButton.addActionListener(e -> {
        reloadCard(reloadFrame, cardNumberField, loadAmountField);
    });

    reloadFrame.add(buttonPanel, BorderLayout.CENTER);
    reloadFrame.add(reloadButton, BorderLayout.SOUTH);
    reloadFrame.add(backButton, BorderLayout.NORTH);
    
        loadAmountField.addKeyListener(new KeyAdapter() {
    public void keyReleased(KeyEvent e) {
        calculateTotalAmount(loadAmountField, totalAmountValueLabel);
    }
 });

        reloadButton.addActionListener(e -> 
            reloadCard(reloadFrame, cardNumberField, loadAmountField));

    // Show the frame
    reloadFrame.setVisible(true);
}

    private void calculateTotalAmount(JTextField loadAmountField, JLabel totalAmountValueLabel) {
        try {
            double loadAmount = Double.parseDouble(loadAmountField.getText());
            DecimalFormat df = new DecimalFormat("0.00");
            totalAmountValueLabel.setText("₱" + df.format(loadAmount));
        } catch (Exception e) {
            totalAmountValueLabel.setText("₱0.00");
        }
    }



private void reloadCard(JFrame frame, JTextField cardNumberField, JTextField loadAmountField) {
    try {
        int cardNumberInput = Integer.parseInt(cardNumberField.getText());
        double loadAmount = Double.parseDouble(loadAmountField.getText());

        if (loadAmount <= 0) {
            JOptionPane.showMessageDialog(this, "Amount must be greater than ₱0.00.");
            return;
        }

        beepCardBalance += loadAmount;  // Update balance
        generateReceipt("Reload Card", cardNumberInput, loadAmount, loadAmount, 0.00);

        int option = JOptionPane.showConfirmDialog(frame, "Return to Main Menu?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (option == JOptionPane.YES_OPTION) {
            frame.dispose();
            // Navigate back to the main menu
        }
        cardNumberField.setText("");
        loadAmountField.setText("");

    } catch (NumberFormatException ex) {
    }
}

private void generateReceipt(String transactionType, int cardNumber, double loadAmount, double totalAmount, double cardCost) {
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String formattedDate = now.format(formatter);

    StringBuilder receipt = new StringBuilder();
    receipt.append("==============================================\n");
    receipt.append("         Department of Transportation          \n");
    receipt.append("          Metro Manila, Philippines    \n");
    receipt.append("           BIR # 123-456-789-100         \n");
    receipt.append("==============================================\n");
    receipt.append("Date & Time: " + formattedDate + "\n");
    receipt.append("Transaction Type: " + transactionType + "\n");
    receipt.append("Card Number: " + cardNumber + "\n");
    receipt.append("==============================================\n");
    receipt.append("Load Amount: ₱" + loadAmount + "\n");
    receipt.append(cardCost > 0 ? "Card Cost: ₱" + cardCost + "\n" : "");
    receipt.append("Total Amount: ₱" + totalAmount + "\n");
    receipt.append("==============================================\n");
    receipt.append("       This serves as a Sales Invoice!          \n");
    receipt.append("     For inquiries, visit www.dotr.gov.ph       \n");
    receipt.append("==============================================\n");
    
    JTextArea receiptArea = new JTextArea(receipt.toString());
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        receiptArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(receiptArea);
        scrollPane.setPreferredSize(new Dimension(400, 500));

        JOptionPane.showMessageDialog(this, scrollPane, "Receipt", JOptionPane.INFORMATION_MESSAGE);

        JOptionPane.showMessageDialog(this, "Thank you for using our service!", "Message", JOptionPane.INFORMATION_MESSAGE);
}

private JPanel createSJTPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(new EmptyBorder(10, 10, 10, 10));

    // North panel for title and back button
    JPanel northPanel = new JPanel(new BorderLayout());
    JLabel titleLabel = new JLabel("Single Journey Ticket", JLabel.CENTER);
    titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
    northPanel.add(titleLabel, BorderLayout.CENTER);

    JButton backButton = new JButton("Back to Main Menu");
    backButton.addActionListener(e -> cardLayout.show(cardPanel, "MainMenu"));
    northPanel.add(backButton, BorderLayout.WEST);
    panel.add(northPanel, BorderLayout.NORTH);

    // Center panel with tabs
    tabbedPane = new JTabbedPane(); 

    // Journey Tab
    JPanel journeyPanel = createSJTJourneyPanel();
    tabbedPane.addTab("Journey Details", journeyPanel);

    // Payment Tab
    JPanel paymentPanel = createSJTPaymentPanel();
    tabbedPane.addTab("Payment", paymentPanel);
    tabbedPane.setEnabledAt(tabbedPane.indexOfTab("Payment"), false); // Disable Payment tab initially

    panel.add(tabbedPane, BorderLayout.CENTER);

    return panel;
}


    private JPanel createSJTJourneyPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Welcome message
        JLabel welcomeLabel = new JLabel("Order tickets for your journey!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(welcomeLabel, gbc);
        
        // Traveling alone or with company
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Traveling:"), gbc);
        
        ButtonGroup travelGroup = new ButtonGroup();
        aloneRadio = new JRadioButton("Alone");
        withCompanyRadio = new JRadioButton("With Company");
        travelGroup.add(aloneRadio);
        travelGroup.add(withCompanyRadio);
        aloneRadio.setSelected(true);
        
        JPanel travelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        travelPanel.add(aloneRadio);
        travelPanel.add(withCompanyRadio);
        
        gbc.gridx = 1;
        panel.add(travelPanel, gbc);
        
        // Number of companions
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel companionsLabel = new JLabel("Number of companions:");
        panel.add(companionsLabel, gbc);
        
        gbc.gridx = 1;
        companionsField = new JTextField(5);
        companionsField.setEnabled(false);
        panel.add(companionsField, gbc);
        
        withCompanyRadio.addItemListener(e -> {
            companionsField.setEnabled(e.getStateChange() == ItemEvent.SELECTED);
        });
        
        // Rail System Selection
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Select Rail System:"), gbc);
        
        sjtMRTCheckBox = new JCheckBox("MRT");
        sjtLRTCheckBox = new JCheckBox("LRT");

        sjtMRTCheckBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                sjtLRTCheckBox.setSelected(false);
                updateLineCombo("MRT");
                lineCombo.setEnabled(true);
                startStationCombo.setEnabled(true);
                endStationCombo.setEnabled(true);
            } else if (!sjtLRTCheckBox.isSelected()) {
                lineCombo.setEnabled(false);
                startStationCombo.setEnabled(false);
                startStationCombo.removeAllItems();
                endStationCombo.setEnabled(false);
                endStationCombo.removeAllItems();
            }
        });
    
        sjtLRTCheckBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                sjtMRTCheckBox.setSelected(false);
                updateLineCombo("LRT");
                lineCombo.setEnabled(true);
                startStationCombo.setEnabled(true);
                endStationCombo.setEnabled(true);
            } else if (!sjtMRTCheckBox.isSelected()) {
                lineCombo.setEnabled(false);
                startStationCombo.setEnabled(false);
                startStationCombo.removeAllItems();
                endStationCombo.setEnabled(false);
                endStationCombo.removeAllItems();
            }
        });
        
        JPanel sjtRailPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sjtRailPanel.add(sjtMRTCheckBox);
        sjtRailPanel.add(sjtLRTCheckBox);
        
        gbc.gridx = 1;
        panel.add(sjtRailPanel, gbc);
        
        // Line Selection
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Select Line:"), gbc);
        
        gbc.gridx = 1;
        lineCombo = new JComboBox<>(new String[]{"", "LRT 1", "LRT 2", "MRT 3", "MRT 4", "MRT 7"});
        lineCombo.setEnabled(false);
        panel.add(lineCombo, gbc);
        
        // Starting Station
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(new JLabel("Starting Station:"), gbc);
        
        gbc.gridx = 1;
        startStationCombo = new JComboBox<>();
        startStationCombo.setEnabled(false);
        panel.add(startStationCombo, gbc);
        
        // Target Station
        gbc.gridx = 0;
        gbc.gridy = 6;
        panel.add(new JLabel("Target Station:"), gbc);
        
        gbc.gridx = 1;
        endStationCombo = new JComboBox<>();
        endStationCombo.setEnabled(false);
        panel.add(endStationCombo, gbc);
        
        lineCombo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selectedLine = (String) lineCombo.getSelectedItem();
                updateDestinationCombo(startStationCombo, selectedLine);
                updateDestinationCombo(endStationCombo, selectedLine);
            }
        });

        startStationCombo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selectedLine = (String) lineCombo.getSelectedItem();
                String selectedStartStation = (String) startStationCombo.getSelectedItem();
                updateEndStationCombo(endStationCombo, selectedLine, selectedStartStation);
            }
        });
    
        lineCombo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selectedLine = (String) lineCombo.getSelectedItem();
                updateDestinationCombo(startStationCombo, selectedLine);
                updateDestinationCombo(endStationCombo, selectedLine);
            }
        });
        
        // Stations Passed
        gbc.gridx = 0;
        gbc.gridy = 7;
        panel.add(new JLabel("Stations Passed:"), gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        stationsPassedArea = new JTextArea(5, 30);
        stationsPassedArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(stationsPassedArea);
        panel.add(scrollPane, gbc);
        
        // Calculate Button
        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JButton calculateRouteButton = new JButton("Calculate Route");
        calculateRouteButton.setBackground(new Color(0, 102, 204)); // Blue
        calculateRouteButton.setForeground(Color.WHITE);
        calculateRouteButton.addActionListener(e -> calculateRoute());
        panel.add(calculateRouteButton, gbc);
        
        // Total Fare
        gbc.gridx = 0;
        gbc.gridy = 10;
        panel.add(new JLabel("Total Fare:"), gbc);

        gbc.gridx = 1;
        totalFareLabel = new JLabel("₱0.00");
        totalFareLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(totalFareLabel, gbc);

        return panel;
    }

    private void updateLineCombo(String railSystem) {
        lineCombo.removeAllItems();
        if (railSystem.equals("MRT")) {
            lineCombo.addItem("MRT 3");
            lineCombo.addItem("MRT 4");
            lineCombo.addItem("MRT 7");
        } else if (railSystem.equals("LRT")) {
            lineCombo.addItem("LRT 1");
            lineCombo.addItem("LRT 2");
        }
    }

    private void updateEndStationCombo(JComboBox<String> comboBox, String line, String excludeStation) {
        comboBox.removeAllItems();
        List<String> stations = lineStations.get(line);
        for (String station : stations) {
            if (!station.equals(excludeStation)) {
                comboBox.addItem(station);
            }
        }
    }

    private JPanel createSJTPaymentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Discount Selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Select Discount (if applicable):"), gbc);

        discountGroup = new ButtonGroup();
        regularRadio = new JRadioButton("Regular (No Discount)");
        studentRadio = new JRadioButton("Student");
        pwdRadio = new JRadioButton("PWD");
        seniorRadio = new JRadioButton("Senior");

        discountGroup.add(regularRadio);
        discountGroup.add(studentRadio);
        discountGroup.add(pwdRadio);
        discountGroup.add(seniorRadio);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(regularRadio, gbc);

        gbc.gridy = 2;
        panel.add(studentRadio, gbc);

        gbc.gridy = 3;
        panel.add(pwdRadio, gbc);

        gbc.gridy = 4;
        panel.add(seniorRadio, gbc);

        gbc.gridy = 5;
        gbc.gridwidth = 2;
        panel.add(Box.createVerticalStrut(10), gbc);

        // Payment Method Selection
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 20, 5, 5);
        panel.add(new JLabel("Select Payment Method:"), gbc);

        paymentGroup = new ButtonGroup();
        cashRadio = new JRadioButton("Cash");
        debitRadio = new JRadioButton("Debit Card");
        creditRadio = new JRadioButton("Credit Card");
        qrRadio = new JRadioButton("QR Code");

        paymentGroup.add(cashRadio);
        paymentGroup.add(debitRadio);
        paymentGroup.add(creditRadio);
        paymentGroup.add(qrRadio);

        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(cashRadio, gbc);

        gbc.gridx = 2;
        panel.add(debitRadio, gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        panel.add(creditRadio, gbc);

        gbc.gridx = 2;
        panel.add(qrRadio, gbc);

        gbc.gridy = 4;
        gbc.gridwidth = 3;
        panel.add(Box.createVerticalStrut(10), gbc);

        // Total Fare
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Total Fare:"), gbc);

        gbc.gridx = 1;
        totalFareLabelPayment = new JLabel("₱0.00");
        totalFareLabelPayment.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(totalFareLabelPayment, gbc);

        // Discount Applied
        gbc.gridx = 0;
        gbc.gridy = 7;
        panel.add(new JLabel("Discount Applied:"), gbc);

        gbc.gridx = 1;
        discountAppliedLabel = new JLabel("₱0.00");
        discountAppliedLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(discountAppliedLabel, gbc);

        // Final Total
        gbc.gridx = 0;
        gbc.gridy = 8;
        panel.add(new JLabel("Final Total:"), gbc);

        gbc.gridx = 1;
        finalTotalLabel = new JLabel("₱0.00");
        finalTotalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(finalTotalLabel, gbc);

        gbc.gridy = 9;
        gbc.gridwidth = 2;
        panel.add(Box.createVerticalStrut(10), gbc);

        // Calculate Button
        gbc.gridx = 0;
        gbc.gridy = 13;
        gbc.anchor = GridBagConstraints.CENTER;
        calculateTotalButton = new JButton("Calculate Total");
        calculateTotalButton.setBackground(new Color(0, 102, 204)); // Blue
        calculateTotalButton.setForeground(Color.WHITE);
        calculateTotalButton.setEnabled(false);
        calculateTotalButton.addActionListener(e -> calculateTotalFare());
        panel.add(calculateTotalButton, gbc);

        // Pay Button
        gbc.gridx = 1;
        gbc.gridy = 13;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        payButton = new JButton("Pay"); // Initialize the instance variable
        payButton.setBackground(new Color(204, 0, 0)); // Red
        payButton.setForeground(Color.WHITE);
        payButton.setEnabled(false);
        payButton.addActionListener(e -> processSJTPayment());
        panel.add(payButton, gbc);

        // Add ItemListener to travel options
        aloneRadio.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                enableDiscountOptions(true);
            }
        });

        withCompanyRadio.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                enableDiscountOptions(false);
            }
        });

        // ItemListener to discount options
        regularRadio.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                calculateTotalFare(); // Automatically calculate total when Regular is selected
            }
        });

        ActionListener discountSelectionListener = e -> calculateTotalButton.setEnabled(true);
        studentRadio.addActionListener(discountSelectionListener);
        pwdRadio.addActionListener(discountSelectionListener);
        seniorRadio.addActionListener(discountSelectionListener);

        ActionListener paymentMethodListener = e -> payButton.setEnabled(true);
        cashRadio.addActionListener(paymentMethodListener);
        debitRadio.addActionListener(paymentMethodListener);
        creditRadio.addActionListener(paymentMethodListener);
        qrRadio.addActionListener(paymentMethodListener);

        return panel;
    }
    private void enableDiscountOptions(boolean enable) {
        studentRadio.setEnabled(enable);
        pwdRadio.setEnabled(enable);
        seniorRadio.setEnabled(enable);
        if (!enable) {
            discountGroup.clearSelection(); // Clear selection if discounts are disabled
        }
    }



    private void calculateRoute() {
        // Check if journey details are missing
    if (lineCombo.getSelectedItem() == null || startStationCombo.getSelectedItem() == null || endStationCombo.getSelectedItem() == null) {
        JOptionPane.showMessageDialog(this, "Please input your journey details.", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
        String startStation = (String) startStationCombo.getSelectedItem();
        String endStation = (String) endStationCombo.getSelectedItem();
        String selectedLine = (String) lineCombo.getSelectedItem();

        List<String> stations = lineStations.get(selectedLine);
        int startIndex = stations.indexOf(startStation);
        int endIndex = stations.indexOf(endStation);

        if (startIndex < 0 || endIndex < 0) {
            stationsPassedArea.setText("Invalid stations selected.");
            return;
        }

        StringBuilder stationsPassed = new StringBuilder();
        int stationCount = 1;
        if (startIndex < endIndex) {
            for (int i = startIndex; i <= endIndex; i++) {
                if (i == endIndex) {
                    stationsPassed.append(stationCount).append(". ").append(stations.get(i)).append(" (Target Station)\n");
                } else {
                    stationsPassed.append(stationCount).append(". ").append(stations.get(i)).append("\n");
                }
                stationCount++;
            }
        } else {
            for (int i = startIndex; i >= endIndex; i--) {
                if (i == endIndex) {
                    stationsPassed.append(stationCount).append(". ").append(stations.get(i)).append(" (Target Station)\n");
                } else {
                    stationsPassed.append(stationCount).append(". ").append(stations.get(i)).append("\n");
                }
                stationCount++;
            }
        }

        stationsPassedArea.setText(stationsPassed.toString());

        // Calculate and display total fare
        int numberOfStations = Math.abs(endIndex - startIndex);
        double totalFare = BASE_FARE + (numberOfStations * ADDITIONAL_FARE_PER_STATION);

        // Multiply the fare by the number of companions if traveling with company
        if (withCompanyRadio.isSelected()) {
            try {
                int companions = Integer.parseInt(companionsField.getText());
                totalFare *= (companions + 1); // +1 to include the user
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid number of companions. Please enter a valid number.");
                return;
            }
        }

        String formattedFare = "₱" + new DecimalFormat("0.00").format(totalFare);
        totalFareLabel.setText(formattedFare);
        totalFareLabelPayment.setText(formattedFare);
        tabbedPane.setEnabledAt(tabbedPane.indexOfTab("Payment"), true);



    }
    
    private void calculateTotalFare() {
        double totalFare = Double.parseDouble(totalFareLabelPayment.getText().replace("₱", "").replace(",", ""));
        double discountApplied = 0.0;

        // Check if Regular is selected
        if (regularRadio.isSelected()) {
            // No discount, just display the total fare
            discountAppliedLabel.setText("₱0.00");
            finalTotalLabel.setText(totalFareLabelPayment.getText()); // Set final total to total fare
            return; // Exit the method early
        }

        // Apply discount if applicable
        if (studentRadio.isSelected() || pwdRadio.isSelected() || seniorRadio.isSelected()) {
            discountApplied = totalFare * DISCOUNT_RATE;
        }

        double finalTotal = totalFare - discountApplied;

        String formattedDiscount = "-₱" + new DecimalFormat("0.00").format(discountApplied);
        String formattedFinalTotal = "₱" + new DecimalFormat("0.00").format(finalTotal);

        // Update the labels
        discountAppliedLabel.setText(formattedDiscount);
        finalTotalLabel.setText(formattedFinalTotal);
    }
private void processSJTPayment() {
    double totalFare = Double.parseDouble(totalFareLabel.getText().replace("₱", "").replace(",", "")); // Pre-discount fare
    double finalTotal = Double.parseDouble(finalTotalLabel.getText().replace("₱", "").replace(",", "")); // Final amount after discount
    double discount = totalFare - finalTotal; // Calculate discount based on difference

    // If no discount is applied, ensure final total matches total fare
    if (discount <= 0) {
        discount = 0.0;
        finalTotal = totalFare;
    }

    if (cashRadio.isSelected()) {
        showReceipt("Cash Payment", totalFare, discount, finalTotal);
    } else if (debitRadio.isSelected() || creditRadio.isSelected()) {
JPasswordField pinField = new JPasswordField();
int option = JOptionPane.showConfirmDialog(this, pinField, "Enter your PIN:", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
if (option == JOptionPane.OK_OPTION) {
    String pin = new String(pinField.getPassword());
    if (pin != null && !pin.isEmpty()) {
        showReceipt("Card Payment", totalFare, discount, finalTotal);
    }
}

    } else if (qrRadio.isSelected()) {
        try {
            ImageIcon qrCodeIcon = new ImageIcon("src/metro/qr.png");
            JOptionPane.showMessageDialog(this, 
                null,
                "Payment Confirmation", 
                JOptionPane.INFORMATION_MESSAGE, 
                qrCodeIcon);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error displaying QR Code", "Error", JOptionPane.ERROR_MESSAGE);
        }
        showReceipt("QR Code Payment", totalFare, discount, finalTotal);
    }

    calculateTotalButton.setEnabled(false);
    payButton.setEnabled(false);

    clearDetails();
}

private void showReceipt(String paymentMethod, double totalFare, double discount, double finalTotal) {
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String formattedDate = now.format(formatter);

    StringBuilder receipt = new StringBuilder();
    receipt.append("==============================================\n");
    receipt.append("         Department of Transportation          \n");
    receipt.append("          Metro Manila, Philippines            \n");
    receipt.append("           BIR # 123-456-789-100               \n");
    receipt.append("==============================================\n");
    receipt.append("Date & Time: " + formattedDate + "\n");
    receipt.append("Transaction Type: Single Journey Ticket\n");
    receipt.append("Payment Method: " + paymentMethod + "\n");
    receipt.append("----------------------------------------------\n");
    receipt.append(String.format("Total Fare: ₱%.2f\n", totalFare));
    receipt.append(String.format("Discount Applied: ₱%.2f\n", discount));
    receipt.append(String.format("Final Amount: ₱%.2f\n", finalTotal));
    receipt.append("==============================================\n");
    receipt.append("       This serves as a Sales Invoice!          \n");
    receipt.append("     For inquiries, visit www.dotr.gov.ph       \n");
    receipt.append("==============================================\n");

    JTextArea receiptArea = new JTextArea(receipt.toString());
    receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
    receiptArea.setEditable(false);
    JScrollPane scrollPane = new JScrollPane(receiptArea);
    scrollPane.setPreferredSize(new Dimension(400, 500));

    JOptionPane.showMessageDialog(this, scrollPane, "Receipt", JOptionPane.INFORMATION_MESSAGE);

    int choice = JOptionPane.showConfirmDialog(this, "Return to Main Menu?", "Confirmation", JOptionPane.YES_NO_OPTION);
    if (choice == JOptionPane.YES_OPTION) {
        cardLayout.show(cardPanel, "MainMenu");
    }
}

    private void updateDestinationCombo(JComboBox<String> comboBox, String line) {
        comboBox.removeAllItems();
        List<String> stations = lineStations.get(line);
        for (String station : stations) {
            comboBox.addItem(station);
        }
    }

    private void clearDetails() {
        // Clear details
        startStationCombo.setSelectedIndex(-1);
        endStationCombo.setSelectedIndex(-1);
        stationsPassedArea.setText("");
        totalFareLabel.setText("₱0.00");
        totalFareLabelPayment.setText("₱0.00");
        discountAppliedLabel.setText("₱0.00");
        finalTotalLabel.setText("₱0.00");
    
        // Clear payment method selection
        paymentGroup.clearSelection();
        discountGroup.clearSelection();
    
        payButton.setEnabled(false);
        calculateTotalButton.setEnabled(false);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TrainTicketingSystem::new);
    }
}
