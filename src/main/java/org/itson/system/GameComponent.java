/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package org.itson.system;

import javax.swing.SwingUtilities;
import org.itson.screens.frmAvatarSelection;

/**
 *
 * @author Daniel Armando Peña Garcia ID:229185
 */
public class GameComponent {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> frmAvatarSelection.getInstance().setVisible(true));
    }
}
