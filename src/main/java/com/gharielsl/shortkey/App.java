package com.gharielsl.shortkey;

import com.gharielsl.shortkey.data.AppSettings;
import com.gharielsl.shortkey.window.AppIcon;
import com.gharielsl.shortkey.window.SnippetMenu;
import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.logging.Level;
import java.util.logging.Logger;

public class App implements NativeKeyListener {

    private boolean ctrlPressed  = false;
    private boolean shiftPressed = false;
    private boolean altPressed = false;

    private final SnippetMenu snippetMenu;
    private AppSettings settings;

    public App() {
        settings = AppSettings.load();
        snippetMenu = new SnippetMenu(this);
    }

    public SnippetMenu getSnippetMenu() { return snippetMenu; }

    public void reloadHotkey(AppSettings newSettings) {
        this.settings = newSettings;
    }

    @Override
    public void nativeKeyPressed(NativeKeyEvent e) {
        if (e.getKeyCode() == NativeKeyEvent.VC_CONTROL) ctrlPressed  = true;
        if (e.getKeyCode() == NativeKeyEvent.VC_SHIFT) shiftPressed = true;
        if (e.getKeyCode() == NativeKeyEvent.VC_ALT) altPressed = true;

        boolean ctrlOk = !settings.ctrl || ctrlPressed;
        boolean shiftOk = !settings.shift || shiftPressed;
        boolean altOk = !settings.alt || altPressed;

        boolean noExtraCtrl = settings.ctrl || !ctrlPressed;
        boolean noExtraShift = settings.shift || !shiftPressed;
        boolean noExtraAlt = settings.alt || !altPressed;

        boolean triggerKey = nativeKeyName(e).equalsIgnoreCase(settings.key);

        if (ctrlOk && shiftOk && altOk && noExtraCtrl && noExtraShift && noExtraAlt && triggerKey) {
            SwingUtilities.invokeLater(snippetMenu::open);
        }
    }

    @Override
    public void nativeKeyReleased(NativeKeyEvent e) {
        if (e.getKeyCode() == NativeKeyEvent.VC_CONTROL) ctrlPressed  = false;
        if (e.getKeyCode() == NativeKeyEvent.VC_SHIFT) shiftPressed = false;
        if (e.getKeyCode() == NativeKeyEvent.VC_ALT) altPressed   = false;
    }

    @Override public void nativeKeyTyped(NativeKeyEvent e) {}

    private static String nativeKeyName(NativeKeyEvent e) {
        return NativeKeyEvent.getKeyText(e.getKeyCode());
    }

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "false");

        Logger logger = Logger.getLogger(GlobalScreen.class.getPackage().getName());
        logger.setLevel(Level.WARNING);
        logger.setUseParentHandlers(false);

        try {
            GlobalScreen.registerNativeHook();
        } catch (NativeHookException e) {
            System.exit(1);
        }

        App app = new App();
        GlobalScreen.addNativeKeyListener(app);

        SwingUtilities.invokeLater(app::setupTray);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                GlobalScreen.unregisterNativeHook();
            } catch (NativeHookException ignored) {}
        }));
    }

    private void setupTray() {
        if (!SystemTray.isSupported()) {
            return;
        }

        SystemTray tray = SystemTray.getSystemTray();
        Image icon = AppIcon.buildTrayIcon(tray.getTrayIconSize().width, tray.getTrayIconSize().height);

        PopupMenu popup = new PopupMenu();

        MenuItem openItem = new MenuItem("Open menu");
        openItem.addActionListener(e -> SwingUtilities.invokeLater(snippetMenu::open));

        MenuItem exitItem = new MenuItem("Exit");
        exitItem.addActionListener(e -> exit());

        popup.add(openItem);
        popup.addSeparator();
        popup.add(exitItem);

        TrayIcon trayIcon = new TrayIcon(icon, "ShortKey Manager", popup);
        trayIcon.setImageAutoSize(true);
        trayIcon.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                SwingUtilities.invokeLater(snippetMenu::open);
            }
        });

        try {
            tray.add(trayIcon);
        } catch (AWTException ignored) {}
    }

    private static void exit() {
        try {
            GlobalScreen.unregisterNativeHook();
        } catch (NativeHookException ignored) {}

        SystemTray tray = SystemTray.getSystemTray();
        for (TrayIcon ti : tray.getTrayIcons()) tray.remove(ti);
        System.exit(0);
    }
}