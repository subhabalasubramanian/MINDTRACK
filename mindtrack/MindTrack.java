import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;
import java.text.SimpleDateFormat;

public class MindTrack extends JFrame {

    private Map<String, String> users = new HashMap<>();
    private String currentUser = "";
    private List<String> moodHistory = new ArrayList<>();
    private List<String> notes = new ArrayList<>();
    private boolean darkMode = false;
    private String selectedMood = ""; // stores selected mood

    private final String[] moods = {"Happy", "Sad", "Stressed", "Calm", "Angry", "Excited"};

    // Mood color mapping for chart and buttons
    private final Map<String, Color> moodColors = new HashMap<>();

    // Mood count for chart
    private Map<String, Integer> moodCount = new HashMap<>();

    // ---------- Page gradient theme colors (VIBRANT) ----------
    private final Color LOGIN_START     = new Color(255, 153, 204);
    private final Color LOGIN_END       = new Color(204, 0, 102);

    private final Color REGISTER_START  = new Color(255, 179, 217);
    private final Color REGISTER_END    = new Color(204, 51, 153);

    private final Color MAIN_START      = new Color(120, 180, 255);
    private final Color MAIN_END        = new Color(0, 51, 153);

    private final Color MOOD_START      = new Color(255, 230, 128);
    private final Color MOOD_END        = new Color(255, 140, 0);

    private final Color HISTORY_START   = new Color(102, 204, 204);
    private final Color HISTORY_END     = new Color(0, 102, 153);

    private final Color QUOTE_START     = new Color(193, 120, 255);
    private final Color QUOTE_END       = new Color(102, 0, 204);

    private final Color NOTES_START     = new Color(144, 238, 144);
    private final Color NOTES_END       = new Color(0, 153, 76);

    private final Color CHART_START     = new Color(255, 204, 153);
    private final Color CHART_END       = new Color(204, 102, 0);

    public MindTrack() {
        setTitle("MindTrack — Mental Wellness App");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Demo default user
        users.put("test", "pass");

        // Initialize moodColors
        moodColors.put("Happy",   new Color(102, 204, 0,   220)); // Green
        moodColors.put("Sad",     new Color(0,   102, 204, 220)); // Blue
        moodColors.put("Stressed",new Color(255, 153, 0,   220)); // Orange
        moodColors.put("Calm",    new Color(102, 102, 255, 220)); // Purple-ish
        moodColors.put("Angry",   new Color(204, 0,   0,   220)); // Red
        moodColors.put("Excited", new Color(255, 51,  153, 220)); // Pink

        // Initialize moodCount with 0 for each mood
        for (String m : moods) {
            moodCount.put(m, 0);
        }

        setJMenuBar(buildMenuBar());
        showLoginScreen();
    }

    // ======================= UI Helper Classes =======================

    // Gradient background with per-page colors and dark mode adaptation
    class GradientPanel extends JPanel {
        private Color baseStart;
        private Color baseEnd;

        GradientPanel(Color start, Color end) {
            this.baseStart = start;
            this.baseEnd = end;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            Color start = darkMode ? baseStart.darker() : baseStart;
            Color end   = darkMode ? baseEnd.darker()   : baseEnd;

            g2d.setPaint(new GradientPaint(0, 0, start, getWidth(), getHeight(), end));
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    // Rounded base button
    class RoundedButton extends JButton {
        private Color base = new Color(70, 130, 180);
        private Color hover = new Color(100, 149, 237);

        RoundedButton(String text) {
            super(text);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setBorder(new EmptyBorder(10, 20, 10, 20));
            setBackground(base);

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { setBackground(hover); }
                public void mouseExited(MouseEvent e) { setBackground(base); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));
            super.paintComponent(g);
            g2.dispose();
        }

        public void setButtonColors(Color base, Color hover) {
            this.base = base;
            this.hover = hover;
            setBackground(base);
        }
    }

    // Mood button with selection & color
    class MoodButton extends RoundedButton {
        private Color moodBaseColor;
        private Color moodHoverColor;

        MoodButton(String text, Color baseColor) {
            super(text);
            this.moodBaseColor = baseColor;
            this.moodHoverColor = new Color(
                Math.min(255, baseColor.getRed() + 30),
                Math.min(255, baseColor.getGreen() + 30),
                Math.min(255, baseColor.getBlue() + 30),
                baseColor.getAlpha()
            );

            setButtonColors(moodBaseColor, moodHoverColor);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setBorder(new EmptyBorder(8, 16, 8, 16));
            setForeground(Color.WHITE);

            // Remove old mouse listeners from RoundedButton
            for (MouseListener ml : getMouseListeners()) {
                removeMouseListener(ml);
            }

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    if (!getText().equals(selectedMood)) setBackground(moodHoverColor);
                }
                public void mouseExited(MouseEvent e) {
                    if (!getText().equals(selectedMood)) setBackground(moodBaseColor);
                }
                public void mouseClicked(MouseEvent e) {
                    selectedMood = getText();
                    Container parent = getParent();
                    if (parent != null) {
                        for (Component comp : parent.getComponents()) {
                            if (comp instanceof MoodButton) {
                                comp.repaint();
                            }
                        }
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (getText().equals(selectedMood)) {
                setBackground(moodBaseColor.brighter());
            } else {
                boolean isHovered = getBackground().equals(moodHoverColor);
                if (!isHovered) {
                    setBackground(moodBaseColor);
                }
            }
            super.paintComponent(g);
        }
    }

    // ======================= Utility Methods =======================

    private void trySetEmojiFont(JComponent component) {
        trySetEmojiFont(component, component.getFont());
    }

    private void trySetEmojiFont(JComponent component, Font baseFont) {
        String[] fontList = {"Segoe UI Emoji", "Apple Color Emoji", "Noto Color Emoji", "Segoe UI Symbol", baseFont.getFamily()};
        Font newFont = baseFont;

        Set<String> availableFonts = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));

        for (String fontName : fontList) {
            if (availableFonts.contains(fontName)) {
                newFont = new Font(fontName, baseFont.getStyle(), baseFont.getSize());
                break;
            }
        }

        component.setFont(new Font(
            newFont.getFamily(),
            baseFont.getStyle(),
            baseFont.getSize()
        ));
    }

    private JMenuBar buildMenuBar() {
        JMenuBar mb = new JMenuBar();
        JMenu view = new JMenu("View");
        JMenuItem toggle = new JMenuItem("Toggle Dark Mode");
        toggle.addActionListener(e -> {
            darkMode = !darkMode;
            repaint();
        });
        view.add(toggle);
        mb.add(view);
        return mb;
    }

    // ======================= Login & Register =======================

    private void showLoginScreen() {
        getContentPane().removeAll();
        GradientPanel bg = new GradientPanel(LOGIN_START, LOGIN_END);
        bg.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("MindTrack Login", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        gbc.gridwidth = 2; gbc.gridx = 0; gbc.gridy = 0;
        bg.add(title, gbc);

        gbc.gridwidth = 1; gbc.gridy++;
        JLabel uLabel = new JLabel("Username:", JLabel.RIGHT); uLabel.setForeground(Color.WHITE);
        bg.add(uLabel, gbc);
        JTextField userField = new JTextField(18);
        gbc.gridx = 1; bg.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        JLabel pLabel = new JLabel("Password:", JLabel.RIGHT); pLabel.setForeground(Color.WHITE);
        bg.add(pLabel, gbc);
        JPasswordField passField = new JPasswordField(18);
        gbc.gridx = 1; bg.add(passField, gbc);

        gbc.gridy++; gbc.gridx = 0;
        RoundedButton loginBtn = new RoundedButton("Login");
        RoundedButton regBtn   = new RoundedButton("Create Account");

        Dimension btnSize = new Dimension(180, 40);
        loginBtn.setPreferredSize(btnSize);
        regBtn.setPreferredSize(btnSize);

        bg.add(loginBtn, gbc); gbc.gridx = 1; bg.add(regBtn, gbc);

        loginBtn.addActionListener(e -> {
            String u = userField.getText();
            String p = new String(passField.getPassword());
            if (users.containsKey(u) && users.get(u).equals(p)) {
                currentUser = u;
                showMainMenu();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!");
            }
        });

        regBtn.addActionListener(e -> showRegisterScreen());

        add(bg);
        revalidate();
        repaint();
    }

    private void showRegisterScreen() {
        getContentPane().removeAll();
        GradientPanel bg = new GradientPanel(REGISTER_START, REGISTER_END);
        bg.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Create Account", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        gbc.gridwidth = 2; gbc.gridx = 0; gbc.gridy = 0; bg.add(title, gbc);

        gbc.gridwidth = 1; gbc.gridy++;
        JLabel uLabel = new JLabel("Username:", JLabel.RIGHT); uLabel.setForeground(Color.WHITE);
        bg.add(uLabel, gbc); JTextField userField = new JTextField(18);
        gbc.gridx = 1; bg.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        JLabel pLabel = new JLabel("Password:", JLabel.RIGHT); pLabel.setForeground(Color.WHITE);
        bg.add(pLabel, gbc); JPasswordField passField = new JPasswordField(18);
        gbc.gridx = 1; bg.add(passField, gbc);

        gbc.gridy++; gbc.gridx = 0;
        RoundedButton regBtn = new RoundedButton("Register");
        RoundedButton backBtn = new RoundedButton("Back");

        Dimension btnSize = new Dimension(180, 40);
        regBtn.setPreferredSize(btnSize);
        backBtn.setPreferredSize(btnSize);

        bg.add(regBtn, gbc); gbc.gridx = 1; bg.add(backBtn, gbc);

        regBtn.addActionListener(e -> {
            String u = userField.getText();
            String p = new String(passField.getPassword());
            if (u.isEmpty() || p.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fields cannot be empty!");
                return;
            }
            if (users.containsKey(u)) {
                JOptionPane.showMessageDialog(this, "User already exists!");
                return;
            }
            users.put(u, p);
            JOptionPane.showMessageDialog(this, "Account created! Please login.");
            showLoginScreen();
        });

        backBtn.addActionListener(e -> showLoginScreen());

        add(bg);
        revalidate();
        repaint();
    }

    // ======================= Main Menu (Layout C) =======================

    private void showMainMenu() {
        getContentPane().removeAll();
        GradientPanel bg = new GradientPanel(MAIN_START, MAIN_END);
        bg.setLayout(new BoxLayout(bg, BoxLayout.Y_AXIS));
        bg.setBorder(new EmptyBorder(40, 0, 40, 0));

        JLabel welcome = new JLabel("❀ Welcome, " + currentUser + " ❀", SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcome.setForeground(Color.WHITE);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        trySetEmojiFont(welcome, welcome.getFont());

        // card-style buttons (same size)
        Dimension cardSize = new Dimension(260, 50);

        RoundedButton moodBtn   = new RoundedButton("🎭  Record Mood");
        RoundedButton histBtn   = new RoundedButton("📊  View Mood History");
        RoundedButton quoteBtn  = new RoundedButton("💡  Daily Quote");
        RoundedButton notesBtn  = new RoundedButton("📝  Personal Notes");
        RoundedButton chartBtn  = new RoundedButton("📈  Mood Analysis");
        RoundedButton logoutBtn = new RoundedButton("🚪  Logout");

        RoundedButton[] btns = {moodBtn, histBtn, quoteBtn, notesBtn, chartBtn, logoutBtn};
        for (RoundedButton b : btns) {
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setPreferredSize(cardSize);
            b.setMaximumSize(cardSize);
            b.setMinimumSize(cardSize);
            trySetEmojiFont(b);
        }

        bg.add(welcome);
        bg.add(Box.createVerticalStrut(25));
        bg.add(moodBtn);
        bg.add(Box.createVerticalStrut(12));
        bg.add(histBtn);
        bg.add(Box.createVerticalStrut(12));
        bg.add(quoteBtn);
        bg.add(Box.createVerticalStrut(12));
        bg.add(notesBtn);
        bg.add(Box.createVerticalStrut(12));
        bg.add(chartBtn);
        bg.add(Box.createVerticalStrut(15));
        bg.add(logoutBtn);

        moodBtn.addActionListener(e -> showMoodTracker());
        histBtn.addActionListener(e -> showMoodHistory());
        quoteBtn.addActionListener(e -> showDailyQuote());
        notesBtn.addActionListener(e -> showNotesScreen());
        chartBtn.addActionListener(e -> showMoodChart());
        logoutBtn.addActionListener(e -> { currentUser = ""; showLoginScreen(); });

        add(bg);
        revalidate();
        repaint();
    }

    // ======================= Mood Tracker =======================

    private void showMoodTracker() {
        getContentPane().removeAll();
        GradientPanel bg = new GradientPanel(MOOD_START, MOOD_END);
        bg.setLayout(new BorderLayout(10, 10));

        selectedMood = ""; // reset

        JLabel label = new JLabel("How are you feeling today?", SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 22));
        label.setForeground(Color.DARK_GRAY);
        label.setBorder(new EmptyBorder(20, 0, 10, 0));

        JTextArea noteArea = new JTextArea(5, 30);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(noteArea);
        scroll.setBorder(new EmptyBorder(10, 40, 10, 40));

        RoundedButton saveBtn = new RoundedButton("Save");
        RoundedButton backBtn = new RoundedButton("Back");
        Dimension small = new Dimension(130, 40);
        saveBtn.setPreferredSize(small);
        backBtn.setPreferredSize(small);

        JPanel moodButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        moodButtonPanel.setOpaque(false);
        for (String mood : moods) {
            Color moodColor = moodColors.getOrDefault(mood, new Color(128, 128, 128, 150));
            MoodButton mb = new MoodButton(mood, moodColor);
            moodButtonPanel.add(mb);
        }

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        center.add(moodButtonPanel, gbc);

        gbc.gridy = 1;
        JLabel optionalNoteLabel = new JLabel("Optional Note:", JLabel.CENTER);
        optionalNoteLabel.setForeground(Color.DARK_GRAY);
        center.add(optionalNoteLabel, gbc);

        gbc.gridy = 2; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        center.add(scroll, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(saveBtn);
        buttonPanel.add(backBtn);

        gbc.gridy = 3; gbc.weighty = 0.0; gbc.fill = GridBagConstraints.NONE;
        center.add(buttonPanel, gbc);

        bg.add(label, BorderLayout.NORTH);
        bg.add(center, BorderLayout.CENTER);

        saveBtn.addActionListener(e -> {
            if (selectedMood.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a mood before saving!", "Missing Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            moodHistory.add(sdf.format(new Date()) + " - " + selectedMood + " | " + noteArea.getText());
            moodCount.put(selectedMood, moodCount.getOrDefault(selectedMood, 0) + 1);
            JOptionPane.showMessageDialog(this, "Mood saved!");
            noteArea.setText("");
            showMainMenu();
        });

        backBtn.addActionListener(e -> showMainMenu());

        add(bg);
        revalidate();
        repaint();
    }

    // ======================= Mood History =======================

    private void showMoodHistory() {
        getContentPane().removeAll();
        GradientPanel bg = new GradientPanel(HISTORY_START, HISTORY_END);
        bg.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("📊 Mood History", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(20, 0, 10, 0));
        trySetEmojiFont(title, title.getFont());

        JTextArea historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);

        if (moodHistory.isEmpty()) {
            historyArea.setText("No mood history recorded yet.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (String entry : moodHistory) {
                sb.append(entry).append("\n---\n");
            }
            historyArea.setText(sb.toString());
        }

        JScrollPane scroll = new JScrollPane(historyArea);
        scroll.setBorder(new EmptyBorder(10, 50, 10, 50));

        RoundedButton backBtn = new RoundedButton("Back to Menu");
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        southPanel.setOpaque(false);
        southPanel.add(backBtn);

        bg.add(title, BorderLayout.NORTH);
        bg.add(scroll, BorderLayout.CENTER);
        bg.add(southPanel, BorderLayout.SOUTH);

        backBtn.addActionListener(e -> showMainMenu());

        add(bg);
        revalidate();
        repaint();
    }

    // ======================= Daily Quote (Mood-based, Centered) =======================

    private void showDailyQuote() {
        getContentPane().removeAll();
        GradientPanel bg = new GradientPanel(QUOTE_START, QUOTE_END);
        bg.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);

        JLabel title = new JLabel("💡 Daily Motivation", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        gbc.gridy = 0;
        bg.add(title, gbc);
        trySetEmojiFont(title, title.getFont());

        // Get last mood
        String lastMood = "Happy";
        if (!moodHistory.isEmpty()) {
            String lastEntry = moodHistory.get(moodHistory.size() - 1);
            try {
                lastMood = lastEntry.split(" - ")[1].split("\\|")[0].trim();
            } catch (Exception ex) {
                lastMood = "Happy";
            }
        }

        String quoteToShow = getQuoteForMood(lastMood);

        // Center-aligned quote using JTextPane
        JTextPane quotePane = new JTextPane();
        quotePane.setEditable(false);
        quotePane.setOpaque(false);
        quotePane.setForeground(new Color(255, 255, 230));
        quotePane.setFont(new Font("Serif", Font.ITALIC, 20));
        quotePane.setText(quoteToShow);

        StyledDocument doc = quotePane.getStyledDocument();
        SimpleAttributeSet center = new SimpleAttributeSet();
        StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
        doc.setParagraphAttributes(0, doc.getLength(), center, false);

        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.ipadx = 260;
        bg.add(quotePane, gbc);

        JLabel moodInfo = new JLabel("(Based on your last mood: " + lastMood + ")", SwingConstants.CENTER);
        moodInfo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        moodInfo.setForeground(Color.WHITE);
        gbc.gridy = 2;
        gbc.ipadx = 0;
        bg.add(moodInfo, gbc);

        RoundedButton backBtn = new RoundedButton("Back");
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        bg.add(backBtn, gbc);

        backBtn.addActionListener(e -> showMainMenu());

        add(bg);
        revalidate();
        repaint();
    }

    private String getQuoteForMood(String mood) {
        Map<String, String[]> moodQuotes = new HashMap<>();

        moodQuotes.put("Happy", new String[]{
            "Keep shining, happiness looks beautiful on you! 🌟",
            "Stay grateful, stay joyful. 💛",
            "Let your smile change the world. 😊"
        });

        moodQuotes.put("Sad", new String[]{
            "This phase will pass — stay strong. 💙",
            "You are bigger than what you're going through. 🕊",
            "Every storm runs out of rain. 🌧 ➜ ☀"
        });

        moodQuotes.put("Stressed", new String[]{
            "Relax… you're doing better than you think. 🌿",
            "Take a deep breath — you’ve got this. 🌬",
            "One small step at a time. 👣"
        });

        moodQuotes.put("Calm", new String[]{
            "Peace begins within you. ✨",
            "Your calmness is your power. 🕊",
            "Breathe deeply and embrace serenity. 🌄"
        });

        moodQuotes.put("Angry", new String[]{
            "Take a pause — clarity comes with calm. ⚖",
            "Letting go brings more peace than holding on. 🌱",
            "You control your emotions, not the other way around. 🔥 ➜ 🕊"
        });

        moodQuotes.put("Excited", new String[]{
            "Your energy is your superpower! ⚡",
            "Great things are coming your way! 🚀",
            "Let your excitement lead you toward success. ✨"
        });

        if (!moodQuotes.containsKey(mood)) {
            return "Your emotions matter — you're doing your best. 🌼";
        }

        String[] list = moodQuotes.get(mood);
        return list[new Random().nextInt(list.length)];
    }

    // ======================= Notes Screen =======================

    private void showNotesScreen() {
        getContentPane().removeAll();
        GradientPanel bg = new GradientPanel(NOTES_START, NOTES_END);
        bg.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("📝 Personal Notes", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(20, 0, 10, 0));
        trySetEmojiFont(title, title.getFont());

        JTextArea notesArea = new JTextArea();
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);

        for (String note : notes) {
            notesArea.append(note + "\n---\n");
        }

        JScrollPane scroll = new JScrollPane(notesArea);
        scroll.setBorder(new EmptyBorder(10, 50, 10, 50));

        RoundedButton saveBtn = new RoundedButton("Save Notes");
        RoundedButton backBtn = new RoundedButton("Back to Menu");

        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        southPanel.setOpaque(false);
        southPanel.add(saveBtn);
        southPanel.add(backBtn);

        bg.add(title, BorderLayout.NORTH);
        bg.add(scroll, BorderLayout.CENTER);
        bg.add(southPanel, BorderLayout.SOUTH);

        saveBtn.addActionListener(e -> {
            notes.clear();
            String[] lines = notesArea.getText().split("\n---\n");
            for (String line : lines) {
                if (!line.trim().isEmpty()) {
                    notes.add(line.trim());
                }
            }
            JOptionPane.showMessageDialog(this, "Notes saved!");
        });

        backBtn.addActionListener(e -> showMainMenu());

        add(bg);
        revalidate();
        repaint();
    }

    // ======================= Mood Chart =======================

    private void showMoodChart() {
        getContentPane().removeAll();

        GradientPanel bg = new GradientPanel(CHART_START, CHART_END);
        bg.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("📈 Mood Analysis Chart", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(20, 0, 10, 0));
        trySetEmojiFont(title, title.getFont());

        JPanel chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;

                int width = getWidth();
                int height = getHeight();

                int barWidth = 60;
                int gap = 30;
                int maxBarHeight = height - 150;

                int maxCount = 1;
                for (String m : moods) {
                    maxCount = Math.max(maxCount, moodCount.get(m));
                }

                int totalWidth = moods.length * barWidth + (moods.length - 1) * gap;
                int x = (width - totalWidth) / 2; // centered

                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                g2.setColor(Color.WHITE);
                g2.drawString("Mood Frequency", width / 2 - 70, 30);

                for (String mood : moods) {
                    int count = moodCount.get(mood);
                    int barHeight = (int) ((double) count / maxCount * maxBarHeight);

                    Color c = moodColors.getOrDefault(mood, Color.GRAY);
                    g2.setColor(c);
                    g2.fillRoundRect(x, height - barHeight - 70, barWidth, barHeight, 10, 10);

                    g2.setColor(Color.WHITE);
                    g2.drawString(mood, x + 5, height - 40);
                    g2.drawString(String.valueOf(count), x + 20, height - barHeight - 80);

                    x += barWidth + gap;
                }
            }
        };

        chartPanel.setOpaque(false);

        RoundedButton backBtn = new RoundedButton("Back to Menu");
        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER));
        south.setOpaque(false);
        south.add(backBtn);

        bg.add(title, BorderLayout.NORTH);
        bg.add(chartPanel, BorderLayout.CENTER);
        bg.add(south, BorderLayout.SOUTH);

        backBtn.addActionListener(e -> showMainMenu());

        add(bg);
        revalidate();
        repaint();
    }

    // ======================= Main =======================

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(
                UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new MindTrack().setVisible(true));
    }
}