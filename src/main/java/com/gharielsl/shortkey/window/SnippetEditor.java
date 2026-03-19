package com.gharielsl.shortkey.window;

import com.gharielsl.shortkey.App;
import com.gharielsl.shortkey.Snippet;
import com.gharielsl.shortkey.StartupManager;
import com.gharielsl.shortkey.data.AppSettings;
import com.gharielsl.shortkey.data.SnippetLoader;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.List;

import static com.gharielsl.shortkey.window.Theme.*;

public class SnippetEditor extends JFrame {
    private List<Snippet> snippets;
    private int selectedIndex = -1;
    private final java.util.Set<Integer> checkedIndices = new java.util.LinkedHashSet<>();
    private JCheckBox selectAllCheck;
    private JLabel deleteCheckedBtn;
    private JPanel listBottomBar;
    private CardLayout bottomBarCards;
    private JPanel snippetListPanel;
    private JScrollPane snippetScroll;
    private JTextField snippetSearchField;
    private JTextField keyField;
    private JTextArea valueArea;
    private JCheckBox hiddenCheck;
    private JButton deleteBtn;
    private JButton saveBtn;
    private JLabel formTitle;

    private AppSettings settings;
    private JToggleButton modCtrl, modAlt, modShift;
    private JButton keyInput;
    private JButton keyCancelBtn;
    private JPanel keyRow;
    private boolean listeningForKey = false;
    private JLabel hotkeyPreview;
    private JToggleButton startupToggle;
    private App appRef;

    private JPanel tabSnippets, tabSettings;
    private JButton btnTabSnippets, btnTabSettings;
    private JPanel contentArea;
    private CardLayout cardLayout;

    public SnippetEditor(App app) {
        super();
        this.appRef = app;
        this.settings = AppSettings.load();
        setUndecorated(true);
        setType(Window.Type.UTILITY);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        buildUI();
        setupKeyBindings();
    }

    public void open() {
        snippets = SnippetLoader.load();
        settings = AppSettings.load();
        checkedIndices.clear();
        selectedIndex = -1;
        renderSnippetList("");
        showEmptyForm();
        refreshSettingsTab();

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int w = 860, h = 560;
        setBounds((screen.width - w) / 2, (screen.height - h) / 3, w, h);
        setAlwaysOnTop(true);
        setVisible(true);
        toFront();
        requestFocus();
    }

    public void close() {
        setVisible(false);
        if (appRef != null) SwingUtilities.invokeLater(appRef.getSnippetMenu()::open);
    }

    public void openSnippet(String key) {
        open();
        for (int i = 0; i < snippets.size(); i++) {
            if (snippets.get(i).getKey().equals(key)) {
                selectedIndex = i;
                renderSnippetList("");
                loadForm(i);
                switchTab("snippets");
                return;
            }
        }
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(BORDER_COL);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        root.add(buildTitleBar(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        setContentPane(root);
        setBackground(new Color(0, 0, 0, 0));
    }

    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new BorderLayout(0, 0));
        bar.setBackground(SURFACE);
        bar.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COL),
                BorderFactory.createEmptyBorder(0, 16, 0, 10)));

        JLabel appName = new JLabel("ShortKey Manager");
        appName.setFont(FONT_TITLE);
        appName.setForeground(TEXT_PRI);

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tabs.setBackground(SURFACE);
        tabs.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        btnTabSnippets = tabButton("Snippets", true);
        btnTabSettings = tabButton("Settings", false);
        tabs.add(btnTabSnippets);
        tabs.add(btnTabSettings);
        btnTabSnippets.addActionListener(e -> switchTab("snippets"));
        btnTabSettings.addActionListener(e -> switchTab("settings"));

        JButton closeBtn = new JButton("\u2715");
        closeBtn.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 13));
        closeBtn.setForeground(TEXT_SEC);
        closeBtn.setBackground(SURFACE);
        closeBtn.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 6));
        closeBtn.setFocusPainted(false);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> close());
        closeBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                closeBtn.setForeground(DANGER);
            }

            public void mouseExited(MouseEvent e) {
                closeBtn.setForeground(TEXT_SEC);
            }
        });

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setBackground(SURFACE);
        left.add(appName);
        left.add(tabs);
        bar.add(left, BorderLayout.CENTER);
        bar.add(closeBtn, BorderLayout.EAST);

        int[] drag = {0, 0};
        bar.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                drag[0] = e.getXOnScreen() - getX();
                drag[1] = e.getYOnScreen() - getY();
            }
        });
        bar.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                setLocation(e.getXOnScreen() - drag[0], e.getYOnScreen() - drag[1]);
            }
        });
        return bar;
    }

    private JButton tabButton(String text, boolean active) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                boolean sel = Boolean.TRUE.equals(getClientProperty("selected"));
                if (sel) {
                    g2.setColor(BG);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(ACCENT);
                    g2.fillRect(0, getHeight() - 2, getWidth(), 2);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_UI);
        b.setForeground(active ? TEXT_PRI : TEXT_SEC);
        b.setBackground(SURFACE);
        b.putClientProperty("selected", active);
        b.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void switchTab(String name) {
        cardLayout.show(contentArea, name);
        boolean sn = "snippets".equals(name);
        btnTabSnippets.putClientProperty("selected", sn);
        btnTabSettings.putClientProperty("selected", !sn);
        btnTabSnippets.setForeground(sn ? TEXT_PRI : TEXT_SEC);
        btnTabSettings.setForeground(!sn ? TEXT_PRI : TEXT_SEC);
        btnTabSnippets.repaint();
        btnTabSettings.repaint();
    }

    private JPanel buildBody() {
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(BG);
        tabSnippets = buildSnippetsTab();
        tabSettings = buildSettingsTab();
        contentArea.add(tabSnippets, "snippets");
        contentArea.add(tabSettings, "settings");
        return contentArea;
    }

    private JPanel buildSnippetsTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildSnippetList(), buildSnippetForm());
        split.setDividerLocation(260);
        split.setDividerSize(1);
        split.setBorder(null);
        split.setBackground(BORDER_COL);
        split.setContinuousLayout(true);
        p.add(split, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildSnippetList() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(SURFACE);

        JPanel topBar = new JPanel(new BorderLayout(0, 0));
        topBar.setBackground(SURFACE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COL));

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setBackground(SURFACE);
        searchRow.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JLabel icon = new JLabel("\u2315");
        icon.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 16));
        icon.setForeground(ACCENT);
        snippetSearchField = styledTextField(SURFACE2);
        snippetSearchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                renderSnippetList(snippetSearchField.getText().trim());
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                renderSnippetList(snippetSearchField.getText().trim());
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                renderSnippetList(snippetSearchField.getText().trim());
            }
        });
        searchRow.add(icon, BorderLayout.WEST);
        searchRow.add(snippetSearchField, BorderLayout.CENTER);

        JPanel selectAllRow = new JPanel(new BorderLayout());
        selectAllRow.setBackground(SURFACE2);
        selectAllRow.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COL),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        selectAllCheck = new JCheckBox("Select all");
        selectAllCheck.setFont(FONT_UI_SM);
        selectAllCheck.setForeground(TEXT_SEC);
        selectAllCheck.setBackground(SURFACE2);
        selectAllCheck.setFocusPainted(false);
        selectAllCheck.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        selectAllCheck.addActionListener(e -> {
            checkedIndices.clear();
            if (selectAllCheck.isSelected())
                for (int i = 0; i < snippets.size(); i++) checkedIndices.add(i);
            renderSnippetList(snippetSearchField.getText().trim());
            updateBottomBar();
        });
        selectAllRow.add(selectAllCheck, BorderLayout.WEST);
        topBar.add(searchRow, BorderLayout.NORTH);
        topBar.add(selectAllRow, BorderLayout.SOUTH);

        snippetListPanel = new JPanel();
        snippetListPanel.setLayout(new BoxLayout(snippetListPanel, BoxLayout.Y_AXIS));
        snippetListPanel.setBackground(SURFACE);
        snippetScroll = darkScroll(snippetListPanel, SURFACE);

        snippetListPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getSource() == snippetListPanel) {
                    selectedIndex = -1;
                    renderSnippetList(snippetSearchField.getText().trim());
                    showEmptyForm();
                }
            }
        });

        bottomBarCards = new CardLayout();
        listBottomBar = new JPanel(bottomBarCards);
        listBottomBar.setBackground(SURFACE2);

        JButton addBtn = new JButton("+ New Snippet");
        addBtn.setFont(FONT_UI);
        addBtn.setForeground(TEXT_PRI);
        addBtn.setBackground(SURFACE2);
        addBtn.setOpaque(true);
        addBtn.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COL),
                BorderFactory.createEmptyBorder(11, 16, 11, 16)));
        addBtn.setFocusPainted(false);
        addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                addBtn.setBackground(SURFACE3);
            }

            public void mouseExited(MouseEvent e) {
                addBtn.setBackground(SURFACE2);
            }
        });
        addBtn.addActionListener(e -> startNewSnippet());

        JPanel deleteManyPanel = new JPanel(new BorderLayout());
        deleteManyPanel.setBackground(SURFACE2);
        deleteManyPanel.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COL),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        deleteCheckedBtn = new JLabel("Delete selected");
        deleteCheckedBtn.setFont(FONT_UI);
        deleteCheckedBtn.setForeground(DANGER);
        deleteCheckedBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteCheckedBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                deleteCheckedBtn.setForeground(new Color(255, 140, 130));
            }

            public void mouseExited(MouseEvent e) {
                deleteCheckedBtn.setForeground(DANGER);
            }

            public void mouseClicked(MouseEvent e) {
                deleteCheckedSnippets();
            }
        });
        deleteManyPanel.add(deleteCheckedBtn, BorderLayout.WEST);

        listBottomBar.add(addBtn, "add");
        listBottomBar.add(deleteManyPanel, "deleteMany");

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(snippetScroll, BorderLayout.CENTER);
        panel.add(listBottomBar, BorderLayout.SOUTH);
        return panel;
    }

    private void updateBottomBar() {
        boolean anyChecked = !checkedIndices.isEmpty();
        bottomBarCards.show(listBottomBar, anyChecked ? "deleteMany" : "add");
        if (anyChecked)
            deleteCheckedBtn.setText("Delete " + checkedIndices.size()
                    + " snippet" + (checkedIndices.size() == 1 ? "" : "s"));
        selectAllCheck.setSelected(!snippets.isEmpty() && checkedIndices.size() == snippets.size());
    }

    private void deleteCheckedSnippets() {
        if (checkedIndices.isEmpty()) return;
        int count = checkedIndices.size();
        String label = "Delete " + count + " snippet" + (count == 1 ? "" : "s") + "?";
        showMiniDialog("\u26a0", WARN, label, "Delete", () -> {
            java.util.List<Integer> sorted = new java.util.ArrayList<>(checkedIndices);
            sorted.sort(java.util.Collections.reverseOrder());
            for (int idx : sorted)
                if (idx >= 0 && idx < snippets.size()) snippets.remove(idx);
            checkedIndices.clear();
            try {
                SnippetLoader.save(snippets);
            } catch (IOException e) {
                showSavedDialog(false);
            }
            selectedIndex = -1;
            renderSnippetList(snippetSearchField.getText().trim());
            updateBottomBar();
            showEmptyForm();
        });
    }

    private void renderSnippetList(String query) {
        snippetListPanel.removeAll();
        String q = query.toLowerCase();
        int rendered = 0;
        for (int i = 0; i < snippets.size(); i++) {
            Snippet s = snippets.get(i);
            if (!q.isEmpty() && !s.getKey().toLowerCase().contains(q)) continue;
            snippetListPanel.add(buildSnippetRow(i, s));
            rendered++;
        }
        if (rendered == 0) {
            JLabel empty = new JLabel("No snippets found");
            empty.setFont(FONT_UI_SM);
            empty.setForeground(TEXT_SEC);
            empty.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
            snippetListPanel.add(empty);
        }
        snippetListPanel.revalidate();
        snippetListPanel.repaint();
    }

    private static final int ROW_H_LIST = 40;

    private JPanel buildSnippetRow(int index, Snippet snippet) {
        boolean[] hovered = {false};
        boolean checked = checkedIndices.contains(index);

        JPanel row = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                boolean sel = (index == selectedIndex);
                boolean chk = checkedIndices.contains(index);
                Color bg = chk ? new Color(20, 45, 70) : (sel ? SEL_BG : (hovered[0] ? HOVER_BG : SURFACE));
                g2.setColor(bg);
                g2.fillRect(0, 0, getWidth(), getHeight());
                if (sel && !chk) {
                    g2.setColor(ACCENT);
                    g2.fillRect(0, 0, 3, getHeight());
                }
                g2.setColor(BORDER_COL);
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g2.setFont(FONT_BOLD);
                g2.setColor(sel ? ACCENT : TEXT_PRI);
                g2.drawString(snippet.getKey(), 34, getHeight() / 2 + 5);
                if (snippet.isHidden()) {
                    FontMetrics fm = g2.getFontMetrics(FONT_BOLD);
                    int kw = fm.stringWidth(snippet.getKey());
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                    g2.setColor(WARN);
                    g2.drawString("hidden", 34 + kw + 8, getHeight() / 2 + 5);
                }
                g2.dispose();
            }
        };
        row.setPreferredSize(new Dimension(0, ROW_H_LIST));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW_H_LIST));
        row.setBackground(SURFACE);

        JCheckBox cb = new JCheckBox();
        cb.setSelected(checked);
        cb.setBackground(SURFACE);
        cb.setFocusPainted(false);
        cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cb.addActionListener(e -> {
            if (cb.isSelected()) checkedIndices.add(index);
            else checkedIndices.remove(index);
            updateBottomBar();
            row.repaint();
        });
        cb.setBounds(4, (ROW_H_LIST - 20) / 2, 22, 20);
        row.add(cb);

        row.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                hovered[0] = true;
                row.repaint();
            }

            public void mouseExited(MouseEvent e) {
                hovered[0] = false;
                row.repaint();
            }

            public void mouseClicked(MouseEvent e) {
                if (e.getX() < 30) return;
                if (selectedIndex == index) {
                    selectedIndex = -1;
                    renderSnippetList(snippetSearchField.getText().trim());
                    showEmptyForm();
                } else {
                    selectedIndex = index;
                    renderSnippetList(snippetSearchField.getText().trim());
                    loadForm(index);
                }
            }
        });
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return row;
    }

    private JPanel formWrapper;
    private CardLayout formCards;

    private JPanel buildSnippetForm() {
        formCards = new CardLayout();
        formWrapper = new JPanel(formCards);
        formWrapper.setBackground(BG);
        formWrapper.add(buildEmptyFormState(), "empty");
        formWrapper.add(buildEditFormState(), "edit");
        return formWrapper;
    }

    private JPanel buildEmptyFormState() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG);
        JLabel hint = new JLabel("Select a snippet from the list to edit it");
        hint.setFont(FONT_UI);
        hint.setForeground(TEXT_SEC);
        p.add(hint);
        return p;
    }

    private JPanel buildEditFormState() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);

        formTitle = new JLabel("");
        formTitle.setFont(FONT_TITLE);
        formTitle.setForeground(TEXT_PRI);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG);
        header.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COL),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)));
        header.add(formTitle, BorderLayout.WEST);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BG);
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints lc = new GridBagConstraints();
        lc.anchor = GridBagConstraints.NORTHWEST;
        lc.insets = new Insets(0, 0, 6, 14);
        lc.gridx = 0;

        GridBagConstraints fc = new GridBagConstraints();
        fc.fill = GridBagConstraints.HORIZONTAL;
        fc.weightx = 1;
        fc.insets = new Insets(0, 0, 16, 0);
        fc.gridx = 1;

        lc.gridy = 0;
        fc.gridy = 0;
        form.add(sectionLabel("KEY"), lc);
        keyField = styledTextField(SURFACE2);
        keyField.setEditable(false);
        keyField.setForeground(TEXT_SEC);
        keyField.setBackground(new Color(20, 22, 30));
        form.add(keyField, fc);

        lc.gridy = 1;
        fc.gridy = 1;
        form.add(sectionLabel("VALUE"), lc);
        valueArea = new JTextArea(6, 20);
        valueArea.setFont(FONT_MONO);
        valueArea.setForeground(TEXT_PRI);
        valueArea.setBackground(SURFACE2);
        valueArea.setCaretColor(ACCENT);
        valueArea.setLineWrap(true);
        valueArea.setWrapStyleWord(true);
        valueArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COL, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        fc.fill = GridBagConstraints.BOTH;
        fc.weighty = 1;
        form.add(darkScroll(valueArea, SURFACE2), fc);
        fc.weighty = 0;
        fc.fill = GridBagConstraints.HORIZONTAL;

        lc.gridy = 2;
        fc.gridy = 2;
        form.add(sectionLabel("HIDDEN"), lc);
        hiddenCheck = new JCheckBox("Value will be encrypted and shown as \u2022\u2022\u2022\u2022");
        hiddenCheck.setFont(FONT_UI);
        hiddenCheck.setForeground(TEXT_SEC);
        hiddenCheck.setBackground(BG);
        hiddenCheck.setFocusPainted(false);
        hiddenCheck.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        form.add(hiddenCheck, fc);

        JPanel btnRow = new JPanel(new BorderLayout());
        btnRow.setBackground(BG);
        btnRow.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COL),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        deleteBtn = dangerButton("Delete Snippet");
        deleteBtn.addActionListener(e -> deleteSelected());
        saveBtn = primaryButton("Save");
        saveBtn.addActionListener(e -> saveSnippet());
        JPanel btnRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRight.setBackground(BG);
        btnRight.add(deleteBtn);
        btnRight.add(saveBtn);
        btnRow.add(btnRight, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(btnRow, BorderLayout.SOUTH);
        return panel;
    }

    private void loadForm(int index) {
        if (index < 0 || index >= snippets.size()) {
            showEmptyForm();
            return;
        }
        Snippet s = snippets.get(index);
        formTitle.setText(s.getKey());
        keyField.setText(s.getKey());
        valueArea.setText(s.getValue());
        hiddenCheck.setSelected(s.isHidden());
        formCards.show(formWrapper, "edit");
        valueArea.requestFocusInWindow();
    }

    private void showEmptyForm() {
        selectedIndex = -1;
        formCards.show(formWrapper, "empty");
    }

    private void startNewSnippet() {
        showNewSnippetDialog();
    }

    private void showNewSnippetDialog() {
        JDialog dialog = new JDialog(SnippetEditor.this, true);
        dialog.setUndecorated(true);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(BORDER_COL);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(SURFACE);
        header.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COL),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        JLabel title = new JLabel("New Snippet");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_PRI);
        header.add(title, BorderLayout.WEST);

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(SURFACE);
        body.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(0, 0, 6, 0);
        gc.gridwidth = 2;
        JLabel lbl = new JLabel("Enter a name for the new snippet:");
        lbl.setFont(FONT_UI);
        lbl.setForeground(TEXT_SEC);
        body.add(lbl, gc);
        gc.gridy = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        JTextField nameField = styledTextField(SURFACE2);
        nameField.setPreferredSize(new Dimension(280, 34));
        body.add(nameField, gc);
        JLabel errorLabel = new JLabel(" ");
        errorLabel.setFont(FONT_UI_SM);
        errorLabel.setForeground(DANGER);
        gc.gridy = 2;
        gc.insets = new Insets(4, 0, 0, 0);
        body.add(errorLabel, gc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setBackground(SURFACE);
        btnRow.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COL),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        JButton cancelBtn = cancelButton("Cancel");
//        cancelBtn.setFont(FONT_UI);
//        cancelBtn.setForeground(TEXT_SEC);
//        cancelBtn.setBackground(SURFACE2);
//        cancelBtn.setBorder(BorderFactory.createCompoundBorder(
//                new LineBorder(BORDER_COL, 1, true),
//                BorderFactory.createEmptyBorder(7, 16, 7, 16)));
//        cancelBtn.setFocusPainted(false);
        cancelBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> dialog.dispose());
        JButton addBtn = primaryButton("Add Snippet");
        addBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                errorLabel.setText("Name cannot be empty.");
                shake(nameField);
                return;
            }
            for (Snippet s : snippets) {
                if (s.getKey().equals(name)) {
                    errorLabel.setText("A snippet with this name already exists.");
                    shake(nameField);
                    return;
                }
            }
            dialog.dispose();
            snippets.add(new Snippet(name, "", false));
            try {
                SnippetLoader.save(snippets);
            } catch (IOException ex) {
                showSavedDialog(false);
            }
            selectedIndex = snippets.size() - 1;
            renderSnippetList(snippetSearchField.getText().trim());
            loadForm(selectedIndex);
        });
        btnRow.add(cancelBtn);
        btnRow.add(addBtn);

        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        root.add(btnRow, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.setBackground(new Color(0, 0, 0, 0));
        dialog.pack();
        dialog.setLocationRelativeTo(SnippetEditor.this);
        nameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) addBtn.doClick();
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) dialog.dispose();
            }
        });
        nameField.requestFocusInWindow();
        dialog.setVisible(true);
    }

    private void saveSnippet() {
        if (selectedIndex < 0 || selectedIndex >= snippets.size()) return;
        try {
            Snippet s = snippets.get(selectedIndex);
            s.setValue(valueArea.getText());
            s.setHidden(hiddenCheck.isSelected());
            SnippetLoader.save(snippets);
            snippetListPanel.repaint();
            showSavedDialog(true);
        } catch (IOException e) {
            showSavedDialog(false);
        }
    }

    private void showSavedDialog(boolean success) {
        if (success) showMiniDialog("\u2713", SUCCESS, "Snippet saved", "OK", null);
        else showMiniDialog("\u26a0", DANGER, "Not saved", "OK", null);
    }

    private void showMiniDialog(String iconText, Color iconColor, String message, String confirmLabel, Runnable onConfirm) {
        JFrame dialog = new JFrame();
        dialog.setUndecorated(true);
        dialog.setAlwaysOnTop(true);
        dialog.setType(Window.Type.UTILITY);
        dialog.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        dialog.setBackground(new Color(0, 0, 0, 0));

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(BORDER_COL);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(BG);
        body.setBorder(BorderFactory.createEmptyBorder(28, 32, 16, 32));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.CENTER;
        gc.insets = new Insets(0, 0, 8, 0);
        JLabel icon = new JLabel(iconText);
        icon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 30));
        icon.setForeground(iconColor);
        body.add(icon, gc);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 0, 0);
        JLabel msg = new JLabel(message);
        msg.setFont(FONT_TITLE);
        msg.setForeground(TEXT_PRI);
        body.add(msg, gc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRow.setBackground(SURFACE);
        btnRow.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COL),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        if (onConfirm != null) {
            JButton cancelBtn = cancelButton("Cancel");
            cancelBtn.addActionListener(e -> dialog.dispose());
            btnRow.add(cancelBtn);
        }

        JButton confirmBtn = new JButton(confirmLabel) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean isDel = onConfirm != null && confirmLabel.toLowerCase().contains("delete");
                g2.setColor(isDel
                        ? (getModel().isRollover() ? DANGER : DANGER_DIM)
                        : (getModel().isRollover() ? ACCENT : ACCENT_DIM));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        confirmBtn.setFont(FONT_UI);
        boolean isDel = onConfirm != null && confirmLabel.toLowerCase().contains("delete");
        confirmBtn.setForeground(TEXT_PRI);
        confirmBtn.setOpaque(false);
        confirmBtn.setContentAreaFilled(false);
        confirmBtn.setBorderPainted(false);
        confirmBtn.setFocusPainted(false);
        confirmBtn.setBorder(BorderFactory.createEmptyBorder(7, 18, 7, 18));
        confirmBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        confirmBtn.addActionListener(e -> {
            dialog.dispose();
            if (onConfirm != null) onConfirm.run();
        });
        btnRow.add(confirmBtn);

        root.add(body, BorderLayout.CENTER);
        root.add(btnRow, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(confirmBtn);
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setLocationRelativeTo(SnippetEditor.this);
        dialog.setVisible(true);
    }

    private void deleteSelected() {
        if (selectedIndex < 0 || selectedIndex >= snippets.size()) return;
        String key = snippets.get(selectedIndex).getKey();
        showMiniDialog("\u26a0", WARN, "Delete \"" + key + "\"?", "Delete", () -> {
            int idx = selectedIndex;
            if (idx < 0 || idx >= snippets.size()) return;
            snippets.remove(idx);
            checkedIndices.remove(idx);
            java.util.Set<Integer> shifted = new java.util.LinkedHashSet<>();
            for (int i : checkedIndices) shifted.add(i > idx ? i - 1 : i);
            checkedIndices.clear();
            checkedIndices.addAll(shifted);
            try {
                SnippetLoader.save(snippets);
            } catch (IOException e) {
                showSavedDialog(false);
            }
            selectedIndex = snippets.isEmpty() ? -1 : Math.min(idx, snippets.size() - 1);
            renderSnippetList(snippetSearchField.getText().trim());
            updateBottomBar();
            if (selectedIndex >= 0) loadForm(selectedIndex);
            else showEmptyForm();
        });
    }

    private JPanel buildSettingsTab() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG);
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(BG);
        inner.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        inner.add(buildHotkeySection());
        inner.add(Box.createVerticalStrut(24));
        inner.add(buildStartupSection());
        inner.add(Box.createVerticalGlue());
        outer.add(inner, BorderLayout.NORTH);
        return outer;
    }

    private JPanel buildHotkeySection() {
        JPanel card = new JPanel(new BorderLayout(32, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(BORDER_COL);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // left
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(SURFACE);
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(180, 0));
        GridBagConstraints tc = new GridBagConstraints();
        tc.gridx = 0;
        tc.gridy = 0;
        tc.anchor = GridBagConstraints.NORTHWEST;
        tc.weightx = 1;
        tc.fill = GridBagConstraints.HORIZONTAL;
        tc.insets = new Insets(0, 0, 4, 0);
        left.add(sectionTitle("Hotkey"), tc);
        tc.gridy = 1;
        tc.insets = new Insets(0, 0, 0, 0);
        left.add(descLabel("The key combination that opens the menu."), tc);
        tc.gridy = 2;
        tc.weighty = 1;
        tc.fill = GridBagConstraints.VERTICAL;
        left.add(Box.createVerticalGlue(), tc);

        // right
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBackground(SURFACE);
        right.setOpaque(false);

        // modifiers
        JPanel modRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        modRow.setBackground(SURFACE);
        modRow.setOpaque(false);
        modRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        modCtrl = modToggle("Ctrl");
        modAlt = modToggle("Alt");
        modShift = modToggle("Shift");
        modCtrl.setSelected(settings.ctrl);
        modAlt.setSelected(settings.alt);
        modShift.setSelected(settings.shift);
        JLabel modLabel = new JLabel("Modifiers:");
        modLabel.setFont(FONT_UI);
        modLabel.setForeground(TEXT_SEC);
        modRow.add(modLabel);
        modRow.add(modCtrl);
        modRow.add(modAlt);
        modRow.add(modShift);
        right.add(modRow);
        right.add(Box.createVerticalStrut(10));

        // key
        keyRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        keyRow.setBackground(SURFACE);
        keyRow.setOpaque(false);
        keyRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel keyLabel = new JLabel("Key:");
        keyLabel.setFont(FONT_UI);
        keyLabel.setForeground(TEXT_SEC);
        keyRow.add(keyLabel);

        keyInput = new JButton(settings.key) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//                g2.setColor(listeningForKey ? new Color(25, 50, 80) : SURFACE2);
                g2.setColor(SURFACE2);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
//                g2.setColor(listeningForKey ? ACCENT : BORDER_COL);
                g2.setColor(BORDER_COL);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        keyInput.setFont(FONT_BOLD);
        keyInput.setForeground(TEXT_PRI);
        keyInput.setOpaque(false);
        keyInput.setContentAreaFilled(false);
        keyInput.setBorderPainted(false);
        keyInput.setFocusPainted(false);
        keyInput.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        keyInput.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        keyInput.setPreferredSize(new Dimension(80, 32));

//        keyCancelBtn = new JButton("Cancel");
        keyCancelBtn = new JButton("Cancel") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//                g2.setColor(listeningForKey ? new Color(25, 50, 80) : SURFACE2);
                g2.setColor(SURFACE2);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
//                g2.setColor(listeningForKey ? ACCENT : BORDER_COL);
                g2.setColor(BORDER_COL);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        keyCancelBtn.setFont(FONT_BOLD);
        keyCancelBtn.setForeground(TEXT_PRI);
        keyCancelBtn.setOpaque(false);
        keyCancelBtn.setContentAreaFilled(false);
        keyCancelBtn.setBorderPainted(false);
        keyCancelBtn.setFocusPainted(false);
        keyCancelBtn.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        keyCancelBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
//        keyCancelBtn.setFont(FONT_UI_SM);
//        keyCancelBtn.setForeground(TEXT_SEC);
//        keyCancelBtn.setBackground(SURFACE2);
//        keyCancelBtn.setOpaque(true);
//        keyCancelBtn.setBorder(BorderFactory.createCompoundBorder(
//                new LineBorder(BORDER_COL, 1, true),
//                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
//        keyCancelBtn.setPreferredSize(new Dimension(70, 32));
//        keyCancelBtn.setFocusPainted(false);
//        keyCancelBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        keyCancelBtn.setVisible(false);
        keyCancelBtn.addActionListener(e -> stopListening(false));

        keyInput.addActionListener(e -> startListening());
        keyInput.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!listeningForKey) return;
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_ESCAPE) {
                    stopListening(false);
                    return;
                }
                if (code == KeyEvent.VK_CONTROL || code == KeyEvent.VK_SHIFT
                        || code == KeyEvent.VK_ALT || code == KeyEvent.VK_META
                        || code == KeyEvent.VK_CAPS_LOCK) return;
                String name = KeyEvent.getKeyText(code);
                stopListening(true);
                keyInput.setText(name);
                updateHotkeyPreview();
                try {
                    saveHotkey();
                } catch (IOException ignored) {
                }
            }
        });

        keyRow.add(keyInput);
        keyRow.add(keyCancelBtn);
        right.add(keyRow);
        right.add(Box.createVerticalStrut(12));

        JPanel previewRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        previewRow.setBackground(SURFACE);
        previewRow.setOpaque(false);
        previewRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        hotkeyPreview = new JLabel(settings.hotkeyLabel());
        hotkeyPreview.setFont(FONT_BOLD);
        hotkeyPreview.setForeground(TEXT_SEC);
        hotkeyPreview.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COL, 1, true),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        hotkeyPreview.setBackground(SURFACE2);
        hotkeyPreview.setOpaque(true);
        previewRow.add(hotkeyPreview);
        right.add(previewRow);

        ActionListener saveOnModifier = e -> {
            long selected = java.util.stream.Stream.of(modCtrl, modAlt, modShift)
                    .filter(JToggleButton::isSelected).count();
            if (selected == 0) {
                ((JToggleButton) e.getSource()).setSelected(true);
                return;
            }
            try {
                saveHotkey();
            } catch (IOException ignored) {
            }
        };
        modCtrl.addActionListener(saveOnModifier);
        modAlt.addActionListener(saveOnModifier);
        modShift.addActionListener(saveOnModifier);

        card.add(left, BorderLayout.WEST);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private void startListening() {
        listeningForKey = true;
        keyInput.setText("press a key...");
        keyInput.setForeground(TEXT_SEC);
        keyCancelBtn.setVisible(true);
        keyRow.revalidate();
        keyInput.repaint();
        keyInput.requestFocusInWindow();
    }

    private void stopListening(boolean keepKey) {
        listeningForKey = false;
        if (!keepKey) {
            keyInput.setText(settings.key);
            keyInput.setForeground(TEXT_PRI);
        } else {
            keyInput.setForeground(TEXT_PRI);
        }
        keyCancelBtn.setVisible(false);
        keyRow.revalidate();
        keyInput.repaint();
    }

    private void updateHotkeyPreview() {
        StringBuilder sb = new StringBuilder();
        if (modCtrl.isSelected()) sb.append("Ctrl + ");
        if (modAlt.isSelected()) sb.append("Alt + ");
        if (modShift.isSelected()) sb.append("Shift + ");
        String k = keyInput.getText().trim();
        sb.append(k.isEmpty() || k.startsWith("press") ? "?" : k);
        hotkeyPreview.setText(sb.toString());
    }

    private void saveHotkey() throws IOException {
        String k = keyInput.getText().trim();
        if (k.isEmpty() || k.startsWith("press")) return;
        if (!modCtrl.isSelected() && !modAlt.isSelected() && !modShift.isSelected()) return;
        settings.ctrl = modCtrl.isSelected();
        settings.alt = modAlt.isSelected();
        settings.shift = modShift.isSelected();
        settings.key = k;
        settings.save();
        if (appRef != null) appRef.reloadHotkey(settings);
    }

    private JPanel buildStartupSection() {
        JPanel card = new JPanel(new BorderLayout(32, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(BORDER_COL);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // left
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(SURFACE);
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(180, 0));
        GridBagConstraints tc = new GridBagConstraints();
        tc.gridx = 0;
        tc.gridy = 0;
        tc.anchor = GridBagConstraints.NORTHWEST;
        tc.weightx = 1;
        tc.fill = GridBagConstraints.HORIZONTAL;
        tc.insets = new Insets(0, 0, 4, 0);
        left.add(sectionTitle("Startup"), tc);
        tc.gridy = 1;
        tc.insets = new Insets(0, 0, 0, 0);
        tc.gridy = 2;
        tc.weighty = 1;
        tc.fill = GridBagConstraints.VERTICAL;
        left.add(Box.createVerticalGlue(), tc);

        // right
        JPanel right = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        right.setBackground(SURFACE);
        right.setOpaque(false);
        startupToggle = buildToggleSwitch();
        startupToggle.addActionListener(e -> {
            if (startupToggle.isSelected()) StartupManager.enable();
            else StartupManager.disable();
            startupToggle.repaint();
        });
        JLabel toggleLabel = new JLabel("Start on login");
        toggleLabel.setFont(FONT_UI);
        toggleLabel.setForeground(TEXT_PRI);
        right.add(startupToggle);
        right.add(toggleLabel);

        card.add(left, BorderLayout.WEST);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private void refreshSettingsTab() {
        modCtrl.setSelected(settings.ctrl);
        modAlt.setSelected(settings.alt);
        modShift.setSelected(settings.shift);
        keyInput.setText(settings.key);
        keyInput.setForeground(TEXT_PRI);
        updateHotkeyPreview();
        startupToggle.setSelected(StartupManager.isEnabled());
        startupToggle.repaint();
    }

//    private JPanel card() {
//        JPanel p = new JPanel() {
//            @Override protected void paintComponent(Graphics g) {
//                Graphics2D g2 = (Graphics2D) g.create();
//                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//                g2.setColor(SURFACE);
//                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
//                g2.setColor(BORDER_COL);
//                g2.setStroke(new BasicStroke(1f));
//                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
//                g2.dispose();
//            }
//        };
//        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
//        p.setOpaque(false);
//        p.setBorder(BorderFactory.createEmptyBorder(18,20,18,20));
//        p.setAlignmentX(Component.LEFT_ALIGNMENT);
//        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
//        return p;
//    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_TITLE);
        l.setForeground(TEXT_PRI);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_SEC);
        return l;
    }

    private JTextArea descLabel(String text) {
        JTextArea a = new JTextArea(text);
        a.setFont(FONT_UI_SM);
        a.setForeground(TEXT_SEC);
        a.setBackground(SURFACE);
        a.setOpaque(false);
        a.setEditable(false);
        a.setFocusable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(null);
        a.setAlignmentX(Component.LEFT_ALIGNMENT);
        return a;
    }

    private JTextField styledTextField(Color bg) {
        JTextField f = new JTextField();
        f.setFont(FONT_MONO);
        f.setForeground(TEXT_PRI);
        f.setBackground(bg);
        f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COL, 1, true),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        return f;
    }

    private JToggleButton modToggle(String text) {
        JToggleButton b = new JToggleButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected() ? ACCENT_DIM : SURFACE2);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.setColor(isSelected() ? ACCENT : BORDER_COL);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_UI);
        b.setForeground(TEXT_PRI);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JToggleButton buildToggleSwitch() {
        JToggleButton t = new JToggleButton() {
            final int w = 44;
            final int h = 24;

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(w, h);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected() ? ACCENT : BORDER_COL);
                g2.fillRoundRect(0, 0, w, h, h, h);
                int cx = isSelected() ? w - h + 2 : 2;
                g2.setColor(Color.WHITE);
                g2.fillOval(cx, 2, h - 4, h - 4);
                g2.dispose();
            }
        };
        t.setOpaque(false);
        t.setContentAreaFilled(false);
        t.setBorderPainted(false);
        t.setFocusPainted(false);
        t.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return t;
    }

    private JScrollPane darkScroll(JComponent c, Color bg) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(null);
        s.setBackground(bg);
        s.getViewport().setBackground(bg);
        s.getVerticalScrollBar().setPreferredSize(new Dimension(4, 0));
        return s;
    }

    private void shake(JComponent c) {
        Point origin = c.getLocation();
        int[] offsets = {-6, 6, -4, 4, -2, 2, 0};
        int[] step = {0};
        javax.swing.Timer t = new javax.swing.Timer(30, null);
        t.addActionListener(e -> {
            if (step[0] >= offsets.length) {
                t.stop();
                c.setLocation(origin);
                return;
            }
            c.setLocation(origin.x + offsets[step[0]++], origin.y);
        });
        t.start();
    }

//    private void flash(JButton btn, Color color, String originalText) {
//        Color orig = btn.getForeground();
//        btn.setForeground(color);
//        new javax.swing.Timer(700, e -> btn.setForeground(orig)) {{ setRepeats(false); start(); }};
//    }

    private void setupKeyBindings() {
        getRootPane().registerKeyboardAction(e -> close(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> saveSnippet(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.CTRL_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }
}