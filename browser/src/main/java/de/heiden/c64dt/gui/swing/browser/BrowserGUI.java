package de.heiden.c64dt.gui.swing.browser;

import java.awt.BorderLayout;
import java.awt.Component;

import javax.swing.JList;
import javax.swing.JPanel;

import de.heiden.c64dt.disk.IDiskImage;

/**
 * GUI of the browser.
 */
public class BrowserGUI extends JPanel {
  private final JDirectory directory = new JDirectory();
  private final JBam bam = new JBam();

  public BrowserGUI() {
    setLayout(new BorderLayout());

    add(explorer(), BorderLayout.WEST);
    add(directory(), BorderLayout.CENTER);
    add(details(), BorderLayout.EAST);
    add(new JPanel(), BorderLayout.SOUTH);
  }

  private Component explorer() {
    var result = new JPanel();
    result.setLayout(new BorderLayout());

    var list = new JList<String>(new String[]{"1", "2", "3"});
    result.add(list, BorderLayout.CENTER);

    return result;
  }

  private Component directory() {
    var result = new JPanel();
    result.setLayout(new BorderLayout());

    result.add(directory, BorderLayout.CENTER);

    return result;
  }

  private Component details() {
    var result = new JPanel();
    result.setLayout(new BorderLayout());

    result.add(bam, BorderLayout.CENTER);

    return result;
  }

  public void setDiskImage(IDiskImage diskImage) {
    bam.setDiskImage(diskImage);
    directory.setDirectory(diskImage.getDirectory());
  }
}
