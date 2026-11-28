
package com.mycompany.verify.magang.view.common;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicButtonUI;

public class RoundedButtonUI extends BasicButtonUI {

    @Override
    public void update(Graphics g, JComponent c) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(c.getBackground());

        g2.fillRoundRect(
            0, 0,
            c.getWidth(),
            c.getHeight(),
            12, 12
        );

        g2.dispose();

        paint(g, c);
    }
}
