package com.periut.retroapi.client.gui;

import net.minecraft.client.gui.screen.Screen;

import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.lang.reflect.Method;

/**
 * RetroClipboard access.
 *
 * <p>Beta can only read ({@link Screen#getClipboard()}), so copying finds its own way out. Under
 * retrodragon (SDL window) reads are redirected to its {@code Display.getClipboard()}, and the
 * matching {@code Display.setClipboard()} keeps copy and paste on one backend. On plain LWJGL 2 that
 * method does not exist and AWT is the fallback; as an XWayland client AWT cannot see selections
 * owned by Wayland-native applications.
 *
 * <p>Every call is guarded: a headless JVM, or a desktop that refuses clipboard access, must cost
 * the player a copy rather than the chat screen.
 */
public final class RetroClipboard {
    private RetroClipboard() {
    }

    public static String read() {
        try {
            final String contents = Screen.getClipboard();
            return contents == null ? "" : contents;
        } catch (final RuntimeException | LinkageError ignored) {
            return "";
        }
    }

    public static void write(final String contents) {
        if (contents == null || contents.isEmpty()) {
            return;
        }

        if (Display.write(contents)) {
            return;
        }

        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(contents), null);
        } catch (final RuntimeException | LinkageError ignored) {
            // Nothing to be done about it, and nothing worth interrupting the player over.
        }
    }

    /**
     * {@code org.lwjgl.opengl.Display.setClipboard}, by reflection: the compile classpath has LWJGL 2,
     * whose clipboard is read-only; the setter exists only on the replacement LWJGL 3 stack.
     */
    private static final class Display {
        private static final Method SET;

        static {
            Method set = null;
            try {
                set = Class.forName("org.lwjgl.opengl.Display").getMethod("setClipboard", String.class);
            } catch (final ReflectiveOperationException | RuntimeException | LinkageError ignored) {
                // A plain LWJGL 2 install, where AWT is the only way to write.
            }
            SET = set;
        }

        private Display() {
        }

        /** @return whether the clipboard actually took it */
        static boolean write(final String contents) {
            if (SET == null) {
                return false;
            }
            try {
                SET.invoke(null, contents);
                return true;
            } catch (final ReflectiveOperationException | RuntimeException | LinkageError ignored) {
                return false;
            }
        }
    }
}
