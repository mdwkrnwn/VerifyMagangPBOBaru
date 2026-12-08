/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.verify.magang.view.common;

import java.awt.Component;
import java.awt.Window;
import javax.swing.JOptionPane;

import com.mycompany.verify.magang.app.SessionManager;
import javax.swing.SwingUtilities;

public final class Logout {

    private Logout() {
    }

    public static void konfirmasi(Component asal) {
        int pilih = JOptionPane.showConfirmDialog(asal,
                "Apakah Anda yakin ingin keluar dari aplikasi?",
                "Konfirmasi Logout", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (pilih != JOptionPane.YES_OPTION) {
            return;
        }
        Window window = asal instanceof Window w ? w : SwingUtilities.getWindowAncestor(asal);
        if (window != null) {
            window.dispose();
        }
        SessionManager.logout();
        new LoginFrame().setVisible(true);
    }
}
