package br.com.carlosv.ui.custom.button;

import javax.swing.*;
import java.awt.event.ActionListener;

public class GameStatusButton extends JButton {

    public GameStatusButton(final ActionListener actionListener) {
        this.setText("Check Game Status");
        this.addActionListener(actionListener);
    }
}
