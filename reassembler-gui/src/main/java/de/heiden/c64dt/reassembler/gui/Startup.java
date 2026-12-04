package de.heiden.c64dt.reassembler.gui;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import javax.swing.UIManager;

/**
 * Reassembler start class.
 */
public class Startup {
  /**
   * Start reassembler GUI.
   *
   * @param args Arguments (currently not evaluated).
   */
  public static void main(String[] args) throws Exception {
    // Just for Mac OS...
    System.setProperty("apple.laf.useScreenMenuBar", "true");
    System.setProperty("com.apple.mrj.application.apple.menu.about.name", "C64 Reassembler");

    // Native look and feel.
    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

    var context = new AnnotationConfigApplicationContext("de.heiden.c64dt");
    var gui = context.getBean(ReassemblerView.class);
    gui.setVisible(true);
  }

}
