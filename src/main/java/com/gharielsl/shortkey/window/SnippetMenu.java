package com.gharielsl.shortkey.window;

import com.gharielsl.shortkey.App;
import com.gharielsl.shortkey.Snippet;
import com.gharielsl.shortkey.SnippetTyper;
import com.gharielsl.shortkey.data.SnippetLoader;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import static com.gharielsl.shortkey.window.Theme.*;

public class SnippetMenu extends JFrame {
    private static final int WINDOW_W = 580;
    private static final int ROW_H = 58;
    private static final int MAX_VIS = 7;
    private static final int COPY_BTN_W = 46;
    private static final int COPY_BTN_H = 24;
    private static final int COPY_BTN_RPAD = 10;

    private List<Snippet> allSnippets = new ArrayList<>();
    private List<Snippet> filtered = new ArrayList<>();
    private int selectedIndex = 0;

    private JTextField searchField;
    private JPanel listPanel;
    private JScrollPane scrollPane;
    private JLabel countLabel;

    private final SnippetEditor editor;

    public SnippetMenu(App app) {
        editor = new SnippetEditor(app);
        super();
        setUndecorated(true);
        setType(Window.Type.UTILITY);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        buildUI();
        setupKeyBindings();
    }

    private void buildUI() {
        setBackground(new Color(0, 0, 0, 0));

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

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setBackground(SURFACE);
        searchRow.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COL),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        JLabel searchIcon = new JLabel("\u2315");
        searchIcon.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 18));
        searchIcon.setForeground(ACCENT);
        searchIcon.setPreferredSize(new Dimension(22, 24));

        searchField = new JTextField();
        searchField.setFont(FONT_SEARCH);
        searchField.setForeground(TEXT_PRI);
        searchField.setBackground(SURFACE);
        searchField.setCaretColor(ACCENT);
        searchField.setBorder(BorderFactory.createEmptyBorder());

        countLabel = new JLabel();
        countLabel.setFont(FONT_HINT);
        countLabel.setForeground(TEXT_SEC);

        JButton editBtn = new JButton("\u2699 Settings");
        editBtn.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 14));
        editBtn.setForeground(TEXT_SEC);
        editBtn.setBackground(SURFACE);
        editBtn.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        editBtn.setFocusPainted(false);
        editBtn.setContentAreaFilled(false);
        editBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        editBtn.setToolTipText("Manage snippets");
        editBtn.addActionListener(e -> {
            close();
            editor.open();
        });
        editBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                editBtn.setForeground(ACCENT_DIM);
            }

            public void mouseExited(MouseEvent e) {
                editBtn.setForeground(TEXT_SEC);
            }
        });

        JPanel rightSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        rightSearch.setBackground(SURFACE);
        rightSearch.add(editBtn);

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
        rightSearch.add(closeBtn);

        searchRow.add(searchIcon, BorderLayout.WEST);
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(rightSearch, BorderLayout.EAST);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(BG);

        scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(BG);
        scrollPane.getViewport().setBackground(BG);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(4, 0));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        footer.setBackground(SURFACE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COL));
        footer.add(hintChip("\u2191\u2193", "select", null));
        footer.add(hintChip("\u21b5", "pick", null));
        footer.add(hintChip("Esc", "close", this::close));

        root.add(searchRow, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });
    }

    private JPanel hintChip(String key, String label, Runnable onClick) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        p.setBackground(SURFACE);
        JLabel k = new JLabel(key);
        k.setFont(new Font("JetBrains Mono", Font.BOLD, 10));
        k.setForeground(ACCENT);
        k.setBorder(new CompoundBorder(new LineBorder(ACCENT_DIM, 1, true),
                BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        JLabel l = new JLabel(label);
        l.setFont(FONT_HINT);
        l.setForeground(TEXT_SEC);
        if (onClick != null) {
            p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            MouseAdapter ma = new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    onClick.run();
                }

                public void mouseEntered(MouseEvent e) {
                    l.setForeground(TEXT_PRI);
                }

                public void mouseExited(MouseEvent e) {
                    l.setForeground(TEXT_SEC);
                }
            };
            p.addMouseListener(ma);
            k.addMouseListener(ma);
            l.addMouseListener(ma);
        }
        p.add(k);
        p.add(l);
        return p;
    }

    private void setupKeyBindings() {
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                        moveSelection(-1);
                        e.consume();
                        break;
                    case KeyEvent.VK_DOWN:
                        moveSelection(1);
                        e.consume();
                        break;
                    case KeyEvent.VK_ENTER:
                        insertSelected();
                        break;
                    case KeyEvent.VK_ESCAPE:
                        close();
                        break;
                }
            }
        });
    }

    public void open() {
        allSnippets = SnippetLoader.load();
        searchField.setText("");
        refresh();
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int visRows = Math.min(Math.max(filtered.size(), 1), MAX_VIS);
        int totalH = 56 + visRows * ROW_H + 32;
        setBounds((screen.width - WINDOW_W) / 2, (screen.height - totalH) / 3, WINDOW_W, totalH);
        setAlwaysOnTop(true);
        setVisible(true);
        toFront();
        requestFocus();
        searchField.requestFocusInWindow();
    }

    public void close() {
        setVisible(false);
        searchField.setText("");
    }

    private void moveSelection(int delta) {
        if (filtered.isEmpty()) return;
        selectedIndex = Math.max(0, Math.min(filtered.size() - 1, selectedIndex + delta));
        renderList(searchField.getText().trim());
        scrollToSelected();
    }

    private void scrollToSelected() {
        if (filtered.isEmpty() || listPanel.getComponentCount() == 0) return;
        Component row = listPanel.getComponent(Math.min(selectedIndex, listPanel.getComponentCount() - 1));
        listPanel.scrollRectToVisible(row.getBounds());
    }

    private void insertSelected() {
        if (filtered.isEmpty()) return;
        String value = filtered.get(selectedIndex).getValue();
        close();
        new Thread(() -> SnippetTyper.type(value)).start();
    }

    private void copyToClipboard(String value) {
        StringSelection sel = new StringSelection(value);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, sel);
        close();
    }

    private void refresh() {
        String query = searchField.getText().trim().toLowerCase();
        filtered = allSnippets.stream()
                .filter(s -> query.isEmpty()
                        || s.getKey().toLowerCase().contains(query)
                        || (!s.isHidden() && s.getValue().toLowerCase().contains(query)))
                .sorted(Comparator.comparing(s -> s.getKey().toLowerCase().startsWith(query) ? 0 : 1))
                .collect(Collectors.toList());
        selectedIndex = Math.min(selectedIndex, Math.max(0, filtered.size() - 1));
        renderList(query);
        repackHeight();
    }

    private void renderList(String query) {
        listPanel.removeAll();
        if (filtered.isEmpty()) {
            if (allSnippets.isEmpty()) {
                JPanel emptyState = new JPanel(new GridBagLayout());
                emptyState.setBackground(BG);
                GridBagConstraints gc = new GridBagConstraints();
                gc.gridx = 0;
                gc.gridy = 0;
                gc.insets = new Insets(0, 0, 10, 0);

                JLabel msg = new JLabel("No snippets yet");
                msg.setFont(FONT_HINT);
                msg.setForeground(TEXT_SEC);
                emptyState.add(msg, gc);

                gc.gridy = 1;
                gc.insets = new Insets(0, 0, 0, 0);
                JButton createBtn = new JButton("+ Create your first snippet") {
                    boolean h = false;
                    {
                        addMouseListener(new MouseAdapter() {
                            public void mouseEntered(MouseEvent e) {
                                h = true;
                                repaint();
                            }

                            public void mouseExited(MouseEvent e) {
                                h = false;
                                repaint();
                            }
                        });
                    }

                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(h ? COPY_HOVER : ACCENT);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };
                createBtn.setFont(FONT_HINT);
                createBtn.setForeground(TEXT_PRI);
                createBtn.setOpaque(false);
                createBtn.setContentAreaFilled(false);
                createBtn.setBorderPainted(false);
                createBtn.setFocusPainted(false);
                createBtn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
                createBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                createBtn.addActionListener(e -> {
                    close();
                    editor.open();
                });
                emptyState.add(createBtn, gc);

                listPanel.add(emptyState);
            } else {
                JLabel empty = new JLabel("No snippets match \"" + query + "\"");
                empty.setFont(FONT_HINT);
                empty.setForeground(TEXT_SEC);
                empty.setHorizontalAlignment(SwingConstants.CENTER);
                empty.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
                listPanel.add(empty);
            }
        } else {
            for (int i = 0; i < filtered.size(); i++) {
                listPanel.add(buildRow(i, filtered.get(i), query));
            }
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel buildRow(int index, Snippet snippet, String query) {
        boolean[] hovered = {false};

        JPanel row = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                boolean sel = (index == selectedIndex);
                g2.setColor(sel ? SEL_BG : (hovered[0] ? HOVER_BG : BG));
                g2.fillRect(0, 0, getWidth(), getHeight());
                if (sel) {
                    g2.setColor(ACCENT);
                    g2.fillRect(0, 0, 3, getHeight());
                }
                g2.setColor(BORDER_COL);
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);

                int textX = 42;
                int maxTextW = getWidth() - textX - COPY_BTN_W - COPY_BTN_RPAD - 8;
                int keyY = getHeight() / 2 - 4;
                int valY = getHeight() / 2 + 13;

                g2.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 14));
                g2.setColor(sel ? ACCENT : TEXT_SEC);
                drawCentered(g2, "\u2328", 0, 38, 0, getHeight());

                drawHighlightedText(g2, FONT_KEY, snippet.getKey(), query,
                        sel ? ACCENT : TEXT_PRI, TEXT_MATCH, MATCH_BG, textX, keyY, maxTextW);

                if (snippet.isHidden()) {
                    g2.setFont(FONT_VAL);
                    g2.setColor(HIDDEN_FG);
                    g2.drawString("\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022", textX, valY);
                } else {
                    String val = snippet.getValue().replace("\n", " \u21b5 ");
                    if (val.length() > 60) val = val.substring(0, 57) + "\u2026";
                    drawHighlightedText(g2, FONT_VAL, val, query,
                            TEXT_SEC, TEXT_MATCH, MATCH_BG, textX, valY, maxTextW);
                }
                g2.dispose();
            }
        };

        row.setPreferredSize(new Dimension(WINDOW_W, ROW_H));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW_H));
        row.setBackground(BG);
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JButton menuBtn = new JButton("⋯") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover() || getModel().isPressed()) {
                    g2.setColor(selectedIndex == index ? COPY_HOVER : HOVER_BG);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                    g2.setColor(BORDER_COL);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        menuBtn.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 16));
        menuBtn.setForeground(TEXT_SEC);
        menuBtn.setOpaque(false);
        menuBtn.setContentAreaFilled(false);
        menuBtn.setBorderPainted(false);
        menuBtn.setFocusPainted(false);
        menuBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        menuBtn.setToolTipText("More options");

        menuBtn.setBounds(WINDOW_W - COPY_BTN_W - COPY_BTN_RPAD,
                (ROW_H - COPY_BTN_H) / 2,
                COPY_BTN_W, COPY_BTN_H);
        row.add(menuBtn);

        row.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                menuBtn.setBounds(row.getWidth() - COPY_BTN_W - COPY_BTN_RPAD,
                        (ROW_H - COPY_BTN_H) / 2,
                        COPY_BTN_W, COPY_BTN_H);
            }
        });

        menuBtn.addActionListener(e -> showRowMenu(menuBtn, index));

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
                if (e.getX() >= row.getWidth() - COPY_BTN_W - COPY_BTN_RPAD - 4) return;
                String value = filtered.get(index).getValue();
                close();
                new Thread(() -> SnippetTyper.type(value)).start();
            }
        });

        return row;
    }

    private void showRowMenu(JButton anchor, int index) {
        Snippet snippet = filtered.get(index);

        JWindow popup = new JWindow(this);
        popup.setBackground(new Color(0, 0, 0, 0));

        JPanel panel = new JPanel(new GridLayout(3, 1, 0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(BORDER_COL);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        popup.setContentPane(panel);

        String[] labels = {"Copy value", "Edit", "Delete"};
        Color[] colors = {TEXT_PRI, TEXT_PRI, DANGER};

        for (int i = 0; i < labels.length; i++) {
            final String label = labels[i];
            final Color fg = colors[i];
            boolean[] itemHov = {false};

            JLabel item = new JLabel(label) {
                @Override
                protected void paintComponent(Graphics g) {
                    if (itemHov[0]) {
                        g.setColor(HOVER_BG);
                        g.fillRect(0, 0, getWidth(), getHeight());
                    }
                    super.paintComponent(g);
                }
            };
            item.setFont(FONT_HINT);
            item.setForeground(fg);
            item.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
            item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            item.setOpaque(false);
            item.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    itemHov[0] = true;
                    item.repaint();
                }

                public void mouseExited(MouseEvent e) {
                    itemHov[0] = false;
                    item.repaint();
                }

                public void mouseClicked(MouseEvent e) {
                    popup.dispose();
                    handleRowMenuAction(label, index);
                }
            });

            if (i < labels.length - 1) {
                JPanel wrapper = new JPanel(new BorderLayout());
                wrapper.setOpaque(false);
                wrapper.add(item, BorderLayout.CENTER);
                JPanel sep = new JPanel();
                sep.setBackground(BORDER_COL);
                sep.setPreferredSize(new Dimension(0, 1));
                wrapper.add(sep, BorderLayout.SOUTH);
                panel.add(wrapper);
            } else {
                panel.add(item);
            }
        }

        popup.pack();
        Point anchorPt = anchor.getLocationOnScreen();
        int popupX = anchorPt.x + anchor.getWidth() - popup.getWidth();
        int popupY = anchorPt.y - popup.getHeight() - 4;
        if (popupY < 0) popupY = anchorPt.y + anchor.getHeight() + 4;
        popup.setLocation(popupX, popupY);
        popup.setVisible(true);

        AWTEventListener outsideClickListener = new AWTEventListener() {
            @Override
            public void eventDispatched(AWTEvent event) {
                if (!(event instanceof MouseEvent)) return;
                MouseEvent me = (MouseEvent) event;
                if (me.getID() != MouseEvent.MOUSE_PRESSED) return;
                Point clickScreen = me.getLocationOnScreen();
                Rectangle popupBounds = new Rectangle(
                        popup.getLocationOnScreen().x,
                        popup.getLocationOnScreen().y,
                        popup.getWidth(),
                        popup.getHeight());
                if (!popupBounds.contains(clickScreen)) {
                    Toolkit.getDefaultToolkit().removeAWTEventListener(this);
                    popup.dispose();
                }
            }
        };
        Toolkit.getDefaultToolkit().addAWTEventListener(outsideClickListener, AWTEvent.MOUSE_EVENT_MASK);

        popup.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                Toolkit.getDefaultToolkit().removeAWTEventListener(outsideClickListener);
            }
        });
    }

    private void showDeleteConfirm(Snippet snippet) {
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
        gc.insets = new Insets(0, 0, 8, 0);

        JLabel icon = new JLabel("\u26a0");
        icon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 30));
        icon.setForeground(new Color(245, 180, 60));
        body.add(icon, gc);

        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 0, 0);
        JLabel msg = new JLabel("Delete \"" + snippet.getKey() + "\"?");
        msg.setFont(new Font("Segoe UI", Font.BOLD, 14));
        msg.setForeground(TEXT_PRI);
        body.add(msg, gc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRow.setBackground(SURFACE);
        btnRow.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COL),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        JButton cancelBtn = cancelButton("Cancel");
        cancelBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton deleteBtn = dangerButton("Delete");
        deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteBtn.addActionListener(e -> {
            dialog.dispose();
            allSnippets.removeIf(s -> s.getKey().equals(snippet.getKey()));
            try {
                SnippetLoader.save(allSnippets);
                refresh();
            } catch (IOException ignored) {
            }
        });

        btnRow.add(cancelBtn);
        btnRow.add(deleteBtn);
        root.add(body, BorderLayout.CENTER);
        root.add(btnRow, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(deleteBtn);
        dialog.getRootPane().registerKeyboardAction(
                ev -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void handleRowMenuAction(String action, int index) {
        Snippet snippet = filtered.get(index);
        switch (action) {
            case "Copy":
                copyToClipboard(snippet.getValue());
                break;
            case "Edit":
                close();
                editor.openSnippet(snippet.getKey());
                break;
            case "Delete":
                showDeleteConfirm(snippet);
                break;
        }
    }

    private void drawHighlightedText(Graphics2D g2, Font font, String text, String query,
                                     Color normalFg, Color matchFg, Color matchBg,
                                     int x, int baseline, int maxWidth) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        while (text.length() > 1 && fm.stringWidth(text) > maxWidth) {
            text = text.substring(0, text.length() - 2) + "\u2026";
        }
        if (query.isEmpty()) {
            g2.setColor(normalFg);
            g2.drawString(text, x, baseline);
            return;
        }
        int matchIdx = text.toLowerCase().indexOf(query.toLowerCase());
        if (matchIdx < 0) {
            g2.setColor(normalFg);
            g2.drawString(text, x, baseline);
            return;
        }
        String before = text.substring(0, matchIdx);
        String match = text.substring(matchIdx, Math.min(matchIdx + query.length(), text.length()));
        String after = text.substring(Math.min(matchIdx + query.length(), text.length()));
        int xCursor = x;
        if (!before.isEmpty()) {
            g2.setColor(normalFg);
            g2.drawString(before, xCursor, baseline);
            xCursor += fm.stringWidth(before);
        }
        int matchW = fm.stringWidth(match);
        g2.setColor(matchBg);
        g2.fillRoundRect(xCursor - 1, baseline - fm.getAscent(), matchW + 2, fm.getAscent() + fm.getDescent(), 3, 3);
        g2.setColor(matchFg);
        g2.drawString(match, xCursor, baseline);
        xCursor += matchW;
        if (!after.isEmpty()) {
            g2.setColor(normalFg);
            g2.drawString(after, xCursor, baseline);
        }
    }

    private void drawCentered(Graphics2D g2, String s, int x, int w, int y, int h) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(s, x + (w - fm.stringWidth(s)) / 2,
                y + (h - fm.getHeight()) / 2 + fm.getAscent());
    }

    private void repackHeight() {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int visRows = Math.min(Math.max(filtered.size(), 1), MAX_VIS);
        int totalH = 56 + visRows * ROW_H + 32;
        setBounds((screen.width - WINDOW_W) / 2, (screen.height - totalH) / 3, WINDOW_W, totalH);
    }
}