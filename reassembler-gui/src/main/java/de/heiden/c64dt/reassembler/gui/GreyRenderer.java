package de.heiden.c64dt.reassembler.gui;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;

/**
 * Renders text with grey foreground color.
 */
public class GreyRenderer extends DefaultTableCellRenderer {
  @Override
  public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    var result = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
    result.setForeground(Color.GRAY);
    return result;
  }
}
