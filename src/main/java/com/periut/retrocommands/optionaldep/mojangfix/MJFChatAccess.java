package com.periut.retrocommands.optionaldep.mojangfix;

import net.minecraft.client.gui.widget.TextFieldWidget;

import java.lang.reflect.Field;

import static com.periut.retrocommands.RetroCommands.mojangFix;

public class MJFChatAccess {
    private static Field textField;
    private static Field chatCursorPosition;

    private static void lookup() throws ReflectiveOperationException {
        if (textField == null) {
            Class<?> variables = Class.forName("pl.telvarost.mojangfixstationapi.client.text.chat.ChatScreenVariables");
            textField = variables.getField("textField");
            chatCursorPosition = variables.getField("chatCursorPosition");
        }
    }

    private static TextFieldWidget getTextField() throws ReflectiveOperationException {
        lookup();
        return (TextFieldWidget) textField.get(null);
    }

    public static Integer getCursorPosition() {
        try {
            lookup();
            return chatCursorPosition.getInt(null);
        } catch (Exception e) {
            mojangFix = false;
            return 0;
        }
    }

    public static String getText() {
        try {
            return getTextField().getText();
        } catch (Exception e) {
            mojangFix = false;
            return "";
        }
    }

    public static void setText(String s) {
        try {
            TextFieldWidget field = getTextField();
            if (field != null)
                field.setText(s);
        } catch (Exception e) {
            mojangFix = false;
        }
    }
}
