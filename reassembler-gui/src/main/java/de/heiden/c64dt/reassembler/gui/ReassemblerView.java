package de.heiden.c64dt.reassembler.gui;

import java.awt.GridLayout;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.WindowConstants;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import de.heiden.c64dt.assembler.CodeBuffer;
import de.heiden.c64dt.reassembler.Reassembler;
import de.heiden.c64dt.reassembler.xml.XmlUtil;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * GUI for {@link Reassembler}.
 */
@Component
public class ReassemblerView extends JFrame {
  /**
   * Logger.
   */
  private final Logger logger = LoggerFactory.getLogger(getClass());

  private Reassembler reassembler = new Reassembler();

  private @Nullable File currentFile;

  private final JMenuItem fileOpen = new JMenuItem("Reassemble...");
  private final JMenuItem fileLoad = new JMenuItem("Load...");
  private final JMenuItem fileSave = new JMenuItem("Save");
  private final JMenuItem fileSaveAs = new JMenuItem("Save as...");

  /**
   * The code view.
   */
  @Autowired
  private CodeView code;

  /**
   * Cross reference.
   */
  @Autowired
  private CrossReferenceView crossReference;

  /**
   * Constructor.
   */
  public ReassemblerView() {
    setTitle("C64 Reassembler");
    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
  }

  @PostConstruct
  private void init() {
    var main = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
    main.setContinuousLayout(true);
    main.setOneTouchExpandable(true);
    add(main);

    //
    // Reassembled code.
    //

    main.setRightComponent(code.createComponent());

    //
    // Helper views.
    //

    var helperPane = new JPanel();
    helperPane.setLayout(new GridLayout(2, 1));
    main.setLeftComponent(helperPane);

    helperPane.add(new JPanel());

    helperPane.add(crossReference.createComponent());

    //
    // Menu bar.
    //

    setJMenuBar(createMenu());

    pack();
    setExtendedState(JFrame.MAXIMIZED_BOTH);

    use(reassembler);
    // For testing purposes only...
    reassemble();

    updateGUI();
  }

  /**
   * Just for testing purposes: Reassemble fixed code at startup.
   */
  private void reassemble() {
    try {
      var file = new File("retro replay", "rr38q-cnet-0.xml");
      var reassembler = XmlUtil.unmarshal(new FileInputStream(file), Reassembler.class);
      use(reassembler);
      currentFile = file;
    } catch (Exception e) {
      // This method is just for test, so just output the exception.
      e.printStackTrace();
    }
  }

  /**
   * Use another reassembler.
   *
   * @param reassembler Reassembler.
   */
  public void use(Reassembler reassembler) {
    this.currentFile = null;
    this.reassembler = reassembler;

    code.use(reassembler);
    crossReference.use(reassembler);
  }

  /**
   * Update GUI state.
   */
  protected final void updateGUI() {
    var title = "C64 Reassembler";
    if (currentFile != null) {
      title = currentFile.getAbsolutePath() + " - " + title;
    }
    setTitle(title);

    fileSave.setEnabled(currentFile != null);
  }

  //
  // Menu.
  //

  /**
   * Create menu bar.
   */
  private JMenuBar createMenu() {
    var menuBar = new JMenuBar();

    var file = new JMenu("File");
    menuBar.add(file);

    file.add(fileOpen);
    fileOpen.addActionListener(actionEvent -> {
      try {
        var chooser = new JFileChooser();
        var result = chooser.showOpenDialog(ReassemblerView.this);
        if (result == JFileChooser.APPROVE_OPTION) {
          // TODO mh: Ask for start address.
          currentFile = null;
          reassembler.reassemble(CodeBuffer.fromCode(0x8000, new FileInputStream(chooser.getSelectedFile())));
        }
      } catch (IOException e) {
        logger.error("Failed to open file", e);
        use(new Reassembler());
        JOptionPane.showMessageDialog(ReassemblerView.this,
          "Failed to open file:\n" + e.getMessage(), "File error", JOptionPane.ERROR_MESSAGE);
      }
      updateGUI();
    });

    file.add(fileLoad);
    fileLoad.addActionListener(actionEvent -> {
      try {
        var chooser = new JFileChooser();
        if (currentFile != null) {
          chooser.setCurrentDirectory(currentFile.getParentFile());
        }
        var result = chooser.showOpenDialog(ReassemblerView.this);
        if (result == JFileChooser.APPROVE_OPTION) {
          use(XmlUtil.unmarshal(new FileInputStream(chooser.getSelectedFile()), Reassembler.class));
          currentFile = chooser.getSelectedFile();
        }
      } catch (Exception e) {
        logger.error("Failed to open file", e);
        use(new Reassembler());
        JOptionPane.showMessageDialog(ReassemblerView.this,
          "Failed to open file:\n" + e.getMessage(), "File error", JOptionPane.ERROR_MESSAGE);
      }
      updateGUI();
    });

    file.add(fileSave);
    fileSave.addActionListener(actionEvent -> {
      try {
        XmlUtil.marshal(reassembler, new FileOutputStream(currentFile));
      } catch (Exception e) {
        logger.error("Failed to save file", e);
        JOptionPane.showMessageDialog(ReassemblerView.this,
          "Failed to save file:\n" + e.getMessage(), "File error", JOptionPane.ERROR_MESSAGE);
      }
      updateGUI();
    });

    file.add(fileSaveAs);
    fileSaveAs.addActionListener(actionEvent -> {
      try {
        var chooser = new JFileChooser();
        if (currentFile != null) {
          chooser.setCurrentDirectory(currentFile.getParentFile());
          chooser.setSelectedFile(currentFile);
        }
        var result = chooser.showSaveDialog(ReassemblerView.this);
        if (result == JFileChooser.APPROVE_OPTION) {
          XmlUtil.marshal(reassembler, new FileOutputStream(chooser.getSelectedFile()));
          currentFile = chooser.getSelectedFile();
        }
      } catch (Exception e) {
        logger.error("Failed to save file", e);
        JOptionPane.showMessageDialog(ReassemblerView.this,
          "Failed to save file:\n" + e.getMessage(), "File error", JOptionPane.ERROR_MESSAGE);
      }
      updateGUI();
    });

    return menuBar;
  }
}
