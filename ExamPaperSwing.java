import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * ExamPaperSwing.java
 * Advanced Swing GUI for Question Paper Generator (embedded split-up panel)
 *
 * Save as ExamPaperSwing.java
 */
public class ExamPaperSwing {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginSignupFrame());
    }
}

/* -------------------- Data model -------------------- */
class Question {
    String text;
    String subject;
    String difficulty;
    int marks;

    Question(String text, String subject, String difficulty, int marks) {
        this.text = text;
        this.subject = subject;
        this.difficulty = difficulty;
        this.marks = marks;
    }
}

/* -------------------- Login & Signup Frame -------------------- */
class LoginSignupFrame extends JFrame {
    private CardLayout cards = new CardLayout();
    private JPanel cardPanel = new JPanel(cards);

    LoginSignupFrame() {
        setTitle("Teacher Portal - Login / Sign Up");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 360);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(32, 136, 203));
        header.setBorder(new EmptyBorder(12, 12, 12, 12));
        JLabel title = new JLabel("Question Paper Generator");
        title.setForeground(Color.white);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        cardPanel.add(new LoginPanel(this), "login");
        cardPanel.add(new SignupPanel(this), "signup");

        add(cardPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton exitBtn = new JButton("Exit");
        exitBtn.addActionListener(e -> System.exit(0));
        footer.add(exitBtn);
        add(footer, BorderLayout.SOUTH);

        cards.show(cardPanel, "login");
        setVisible(true);
    }

    void showSignup() {
        cards.show(cardPanel, "signup");
    }

    void showLogin() {
        cards.show(cardPanel, "login");
    }
}

class LoginPanel extends JPanel {
    private JTextField userField;
    private JPasswordField passField;
    private LoginSignupFrame parent;

    LoginPanel(LoginSignupFrame parent) {
        this.parent = parent;
        setLayout(new GridBagLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel head = new JLabel("Teacher Login");
        head.setFont(new Font("SansSerif", Font.BOLD, 18));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        add(head, c);

        c.gridwidth = 1;
        c.gridy++;
        add(new JLabel("Username:"), c);
        userField = new JTextField();
        c.gridx = 1; add(userField, c);

        c.gridx = 0; c.gridy++;
        add(new JLabel("Password:"), c);
        passField = new JPasswordField();
        c.gridx = 1; add(passField, c);

        c.gridx = 0; c.gridy++;
        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(e -> login());
        add(loginBtn, c);

        c.gridx = 1;
        JButton signupBtn = new JButton("Create account");
        signupBtn.addActionListener(e -> parent.showSignup());
        add(signupBtn, c);
    }

    private void login() {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username & password", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        boolean ok = checkCredentials(user, pass);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Login successful!", "Welcome", JOptionPane.INFORMATION_MESSAGE);
            SwingUtilities.invokeLater(() -> {
                new GeneratorFrame(user);
                SwingUtilities.getWindowAncestor(this).dispose();
            });
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean checkCredentials(String username, String password) {
        Path p = Paths.get("users.txt");
        if (!Files.exists(p)) return false;
        try (BufferedReader br = Files.newBufferedReader(p)) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] tok = line.split(",", 2);
                if (tok.length == 2 && tok[0].equals(username) && tok[1].equals(password)) return true;
            }
        } catch (IOException e) { /* ignore */ }
        return false;
    }
}

class SignupPanel extends JPanel {
    private JTextField userField;
    private JPasswordField passField;
    private LoginSignupFrame parent;

    SignupPanel(LoginSignupFrame parent) {
        this.parent = parent;
        setLayout(new GridBagLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel head = new JLabel("Create Teacher Account");
        head.setFont(new Font("SansSerif", Font.BOLD, 18));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        add(head, c);

        c.gridwidth = 1;
        c.gridy++;
        add(new JLabel("Username:"), c);
        userField = new JTextField();
        c.gridx = 1; add(userField, c);

        c.gridx = 0; c.gridy++;
        add(new JLabel("Password:"), c);
        passField = new JPasswordField();
        c.gridx = 1; add(passField, c);

        c.gridy++;
        JButton createBtn = new JButton("Sign Up");
        createBtn.addActionListener(e -> createAccount());
        add(createBtn, c);

        c.gridx = 1;
        JButton backBtn = new JButton("Back to Login");
        backBtn.addActionListener(e -> parent.showLogin());
        add(backBtn, c);
    }

    private void createAccount() {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get("users.txt"), StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            bw.write(user + "," + pass);
            bw.newLine();
            JOptionPane.showMessageDialog(this, "Account created. Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            parent.showLogin();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Cannot save user: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

/* -------------------- Generator Frame (Main App) -------------------- */
class GeneratorFrame extends JFrame {
    private String username;
    private java.util.List<Question> questionBank = new ArrayList<>();

    // UI components
    private JTextField csvPathField;
    private JButton browseButton, loadCsvButton;
    private JLabel csvStatusLabel;

    private JTextField totalMarksField;
    private JSpinner easyField, mediumField, hardField;

    private JPanel markTypesPanel; // dynamic rows
    private java.util.List<MarkTypeRow> markRows = new ArrayList<>();

    private JButton addMarkRowBtn;
    private JButton generateBtn;
    private JButton saveBtn;

    private JTextArea outputArea;

    // split configuration: markValue -> (qNo -> int[] parts)
    private Map<Integer, Map<Integer, int[]>> splitConfig = new HashMap<>();

    // Embedded split UI components
    private JPanel splitPanel;
    private JComboBox<Integer> splitMarkCombo;
    private JTextField splitQNumbersField;
    private JTextField splitValuesField;
    private JButton addSplitBtn;
    private JTextArea splitDisplayArea;

    GeneratorFrame(String username) {
        this.username = username;
        setTitle("Question Paper Generator - " + username);
        setSize(980, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel buildTopPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new CompoundBorder(new EmptyBorder(12, 12, 12, 12), new EtchedBorder()));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        p.add(new JLabel("CSV Path:"), c);
        csvPathField = new JTextField(40);
        c.gridx = 1; c.weightx = 1.0;
        p.add(csvPathField, c);

        browseButton = new JButton("Browse");
        browseButton.addActionListener(e -> browseCsv());
        c.gridx = 2; c.weightx = 0;
        p.add(browseButton, c);

        loadCsvButton = new JButton("Load CSV");
        loadCsvButton.addActionListener(e -> loadCsvFile());
        c.gridx = 3;
        p.add(loadCsvButton, c);

        csvStatusLabel = new JLabel("No file loaded");
        csvStatusLabel.setForeground(Color.GRAY);
        c.gridx = 4;
        p.add(csvStatusLabel, c);

        // Second row: total marks & difficulty counts
        c.gridy = 1; c.gridx = 0;
        p.add(new JLabel("Total Marks:"), c);
        totalMarksField = new JTextField("60", 6);
        c.gridx = 1; p.add(totalMarksField, c);

        c.gridx = 2;
        p.add(new JLabel("Easy:"), c);
        easyField = new JSpinner(new SpinnerNumberModel(5, 0, 100, 1));
        ((JSpinner.DefaultEditor) easyField.getEditor()).getTextField().setColumns(4);
        c.gridx = 3; p.add(easyField, c);

        c.gridx = 4;
        p.add(new JLabel("Medium:"), c);
        mediumField = new JSpinner(new SpinnerNumberModel(3, 0, 100, 1));
        ((JSpinner.DefaultEditor) mediumField.getEditor()).getTextField().setColumns(4);
        c.gridx = 5; p.add(mediumField, c);

        c.gridx = 6;
        p.add(new JLabel("Hard:"), c);
        hardField = new JSpinner(new SpinnerNumberModel(2, 0, 100, 1));
        ((JSpinner.DefaultEditor) hardField.getEditor()).getTextField().setColumns(4);
        c.gridx = 7; p.add(hardField, c);

        return p;
    }

    private Component buildCenterPanel() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBorder(new EmptyBorder(8, 8, 8, 8));

        // Left: Mark types + Split panel
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(420, 400));

        // Mark types control
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(new TitledBorder("Mark Types (enter mark value and number of questions)"));

        markTypesPanel = new JPanel();
        markTypesPanel.setLayout(new BoxLayout(markTypesPanel, BoxLayout.Y_AXIS));
        JScrollPane sc = new JScrollPane(markTypesPanel);
        sc.setPreferredSize(new Dimension(400, 180));
        top.add(sc, BorderLayout.CENTER);

        JPanel rowBtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addMarkRowBtn = new JButton("Add Mark Type");
        addMarkRowBtn.addActionListener(e -> { addMarkRow(2, 1); updateSplitMarkCombo(); });
        rowBtns.add(addMarkRowBtn);

        JButton removeBtn = new JButton("Remove Last");
        removeBtn.addActionListener(e -> { removeLastMarkRow(); updateSplitMarkCombo(); });
        rowBtns.add(removeBtn);

        top.add(rowBtns, BorderLayout.SOUTH);

        left.add(top);

        // Split-up embedded panel (small)
        splitPanel = new JPanel();
        splitPanel.setBorder(new TitledBorder("Split-up (embedded)"));
        splitPanel.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; splitPanel.add(new JLabel("Mark Type:"), c);
        splitMarkCombo = new JComboBox<>();
        c.gridx = 1; splitPanel.add(splitMarkCombo, c);

        c.gridx = 0; c.gridy++;
        splitPanel.add(new JLabel("Question No(s):"), c);
        splitQNumbersField = new JTextField();
        splitQNumbersField.setToolTipText("Comma-separated question numbers in that section (e.g., 1 or 1,3)");
        c.gridx = 1; splitPanel.add(splitQNumbersField, c);

        c.gridx = 0; c.gridy++;
        splitPanel.add(new JLabel("Split values:"), c);
        splitValuesField = new JTextField();
        splitValuesField.setToolTipText("Space-separated values (e.g., 6 6)");
        c.gridx = 1; splitPanel.add(splitValuesField, c);

        c.gridx = 0; c.gridy++;
        addSplitBtn = new JButton("Add Split");
        addSplitBtn.addActionListener(e -> addSplitFromPanel());
        splitPanel.add(addSplitBtn, c);

        c.gridx = 1;
        JButton clearSplitsBtn = new JButton("Clear Splits");
        clearSplitsBtn.addActionListener(e -> { splitConfig.clear(); updateSplitDisplay(); });
        splitPanel.add(clearSplitsBtn, c);

        // display of current splits
        c.gridx = 0; c.gridy++;
        c.gridwidth = 2;
        splitDisplayArea = new JTextArea(6, 30);
        splitDisplayArea.setEditable(false);
        JScrollPane spd = new JScrollPane(splitDisplayArea);
        splitPanel.add(spd, c);

        left.add(splitPanel);

        // initial mark rows
        addMarkRow(2, 6);
        addMarkRow(12, 4);
        updateSplitMarkCombo();

        // Right: Output panel
        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(new TitledBorder("Generated Paper"));
        outputArea = new JTextArea();
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        outputArea.setEditable(false);
        JScrollPane outSc = new JScrollPane(outputArea);
        right.add(outSc, BorderLayout.CENTER);

        JPanel genRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        generateBtn = new JButton("Generate Paper");
        generateBtn.addActionListener(e -> generatePaper());
        saveBtn = new JButton("Save as .txt");
        saveBtn.addActionListener(e -> savePaper());
        saveBtn.setEnabled(false);
        genRow.add(saveBtn);
        genRow.add(generateBtn);
        right.add(genRow, BorderLayout.SOUTH);

        main.add(left, BorderLayout.WEST);
        main.add(right, BorderLayout.CENTER);
        return main;
    }

    private JPanel buildBottomPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBorder(new EmptyBorder(6, 12, 6, 12));
        JLabel help = new JLabel("<html><b>Note:</b> CSV header must be: <i>Question,Subject,Difficulty,Marks</i>. Question may contain commas.</html>");
        p.add(help);
        return p;
    }

    private void browseCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));
        int res = chooser.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            csvPathField.setText(f.getAbsolutePath());
        }
    }

    private void loadCsvFile() {
        String path = csvPathField.getText().trim();
        if (path.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter or browse CSV path", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Path p = Paths.get(path);
        if (!Files.exists(p)) {
            JOptionPane.showMessageDialog(this, "File not found", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        questionBank.clear();
        try (BufferedReader br = Files.newBufferedReader(p)) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; } // skip header
                if (line.trim().isEmpty()) continue;
                // split into at most 4 parts so Question may contain commas
                String[] parts = line.split(",", 4);
                if (parts.length < 4) continue;
                String q = parts[0].trim();
                String subj = parts[1].trim();
                String diff = parts[2].trim();
                String marksStr = parts[3].trim().replaceAll("[^0-9.]", "");
                if (marksStr.isEmpty()) continue;
                int marks = (int)Math.round(Double.parseDouble(marksStr));
                questionBank.add(new Question(q, subj, diff, marks));
            }
            csvStatusLabel.setText("Loaded: " + questionBank.size() + " questions");
            csvStatusLabel.setForeground(new Color(0, 128, 0));
            JOptionPane.showMessageDialog(this, "CSV loaded. Total questions: " + questionBank.size(), "Loaded", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading CSV: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            csvStatusLabel.setText("Load failed");
            csvStatusLabel.setForeground(Color.RED);
        }
    }

    private void addMarkRow(int defaultMark, int defaultCount) {
        MarkTypeRow row = new MarkTypeRow(defaultMark, defaultCount);
        markRows.add(row);
        markTypesPanel.add(row.panel);
        markTypesPanel.revalidate();
        markTypesPanel.repaint();
        updateSplitMarkCombo();
    }

    private void removeLastMarkRow() {
        if (!markRows.isEmpty()) {
            MarkTypeRow last = markRows.remove(markRows.size()-1);
            markTypesPanel.remove(last.panel);
            markTypesPanel.revalidate();
            markTypesPanel.repaint();
            updateSplitMarkCombo();
        }
    }

    private void updateSplitMarkCombo() {
        // rebuild combo items from current markRows
        Integer selected = (Integer) (splitMarkCombo.getSelectedItem());
        splitMarkCombo.removeAllItems();
        for (MarkTypeRow r : markRows) {
            try {
                int v = Integer.parseInt(r.markValue.getText().trim());
                splitMarkCombo.addItem(v);
            } catch (Exception ex) { /* ignore invalid rows */ }
        }
        if (selected != null) {
            splitMarkCombo.setSelectedItem(selected);
        }
        updateSplitDisplay();
    }

    private void addSplitFromPanel() {
        Integer markType = (Integer) splitMarkCombo.getSelectedItem();
        if (markType == null) {
            JOptionPane.showMessageDialog(this, "Select a mark type first", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String qnums = splitQNumbersField.getText().trim();
        String splitVals = splitValuesField.getText().trim();
        if (qnums.isEmpty() || splitVals.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter question numbers and split values", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String[] qParts = qnums.split(",");
        String[] valParts = splitVals.split("\\s+");
        int[] parts = new int[valParts.length];
        try {
            for (int i = 0; i < valParts.length; i++) parts[i] = Integer.parseInt(valParts[i]);
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Invalid split values, must be integers", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Map<Integer, int[]> map = splitConfig.computeIfAbsent(markType, k -> new LinkedHashMap<>());
        try {
            for (String qp : qParts) {
                int qn = Integer.parseInt(qp.trim());
                if (qn <= 0) continue;
                map.put(qn, Arrays.copyOf(parts, parts.length));
            }
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Invalid question numbers", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        updateSplitDisplay();
        JOptionPane.showMessageDialog(this, "Split added for mark " + markType, "Added", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateSplitDisplay() {
        StringBuilder sb = new StringBuilder();
        if (splitConfig.isEmpty()) {
            sb.append("No splits configured.");
        } else {
            for (Integer mark : splitConfig.keySet()) {
                sb.append("Mark ").append(mark).append(": ");
                Map<Integer, int[]> qmap = splitConfig.get(mark);
                List<String> entries = new ArrayList<>();
                for (Integer qn : qmap.keySet()) {
                    int[] parts = qmap.get(qn);
                    entries.add(qn + " -> " + Arrays.toString(parts));
                }
                sb.append(String.join(", ", entries)).append("\n");
            }
        }
        splitDisplayArea.setText(sb.toString());
    }

    private void generatePaper() {
        if (questionBank.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Load CSV first", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // read setup
        int totalMarks = safeInt(totalMarksField.getText().trim(), 0);
        // easy/medium/hard are informational here; read like:
        // int easyCount = (Integer) easyField.getValue(); etc., if needed.
        // build markRequests map in order of rows
        Map<Integer, Integer> markRequests = new LinkedHashMap<>();
        for (MarkTypeRow r : markRows) {
            int markVal = safeInt(r.markValue.getText().trim(), -1);
            int count = safeInt(r.qCount.getText().trim(), 0);
            if (markVal <= 0) {
                JOptionPane.showMessageDialog(this, "Invalid mark value in mark types", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            markRequests.put(markVal, count);
        }

        outputArea.setText("");
        StringBuilder out = new StringBuilder();
        out.append("Question Paper\n");
        out.append("Generated by: ").append(username).append("    ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date())).append("\n\n");

        int totalSelectedMarks = 0;
        Random rnd = new Random();

        // For each mark type, filter questions, shuffle, pick required
        for (Map.Entry<Integer, Integer> entry : markRequests.entrySet()) {
            int markValue = entry.getKey();
            int req = entry.getValue();

            java.util.List<Question> pool = new ArrayList<>();
            for (Question q : questionBank) if (q.marks == markValue) pool.add(q);

            out.append(markValue).append(" MARK QUESTIONS:\n");

            // Table header
            out.append(String.format("%-7s | %-60s | %-5s\n", "Q.No", "Question", "Marks"));
            out.append(new String(new char[75]).replace("\0", "-")).append("\n");

            if (pool.isEmpty()) {
                out.append("No questions available for ").append(markValue).append(" marks.\n\n");
                continue;
            }
            Collections.shuffle(pool, rnd);

            int take = Math.min(req, pool.size());
            for (int i = 0; i < take; i++) {
                int localQNo = i + 1;
                Question q = pool.get(i);

                if (splitConfig.containsKey(markValue) && splitConfig.get(markValue).containsKey(localQNo)) {
                    int[] parts = splitConfig.get(markValue).get(localQNo);
                    for (int p = 0; p < parts.length; p++) {
                        char label = (char) ('a' + p);
                        int subIndex = (i + p) % pool.size();
                        Question subQ = pool.get(subIndex);
                        // Updated numbering format: 1.(a) 1.(b)
                        String qLabel = localQNo + ".(" + label + ")";
                        out.append(String.format("%-7s | %-60s | %-5s\n", qLabel, subQ.text, parts[p]));
                        totalSelectedMarks += parts[p];
                    }
                } else {
                    // Non-split question label: 1.
                    String qLabel = localQNo + ".";
                    out.append(String.format("%-7s | %-60s | %-5s\n", qLabel, q.text, q.marks));
                    totalSelectedMarks += q.marks;
                }
            }
            out.append("\n");
        }

        out.append("Total Selected Marks: ").append(totalSelectedMarks).append(" / ").append(totalMarks).append("\n");
        if (totalSelectedMarks != totalMarks) {
            out.append("Note: Selected marks do not equal the requested total. Adjust counts or CSV.\n");
        }

        outputArea.setText(out.toString());
        saveBtn.setEnabled(true);
    }

    private int safeInt(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private void savePaper() {
        String text = outputArea.getText();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nothing to save", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            String fname = "QuestionPaper_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".txt";
            Files.write(Paths.get(fname), text.getBytes());
            JOptionPane.showMessageDialog(this, "Saved to " + fname, "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Save failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /* -------------------- helper classes -------------------- */
    private static class MarkTypeRow {
        JPanel panel;
        JTextField markValue;
        JTextField qCount;

        MarkTypeRow(int markVal, int count) {
            panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            panel.setMaximumSize(new Dimension(420, 36));
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(new JLabel("Mark value:"));
            markValue = new JTextField(String.valueOf(markVal), 5);
            panel.add(markValue);
            panel.add(new JLabel("No. of Qs:"));
            qCount = new JTextField(String.valueOf(count), 5);
            panel.add(qCount);
        }
    }
}
