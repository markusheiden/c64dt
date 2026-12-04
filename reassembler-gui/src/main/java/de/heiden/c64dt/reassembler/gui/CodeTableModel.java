package de.heiden.c64dt.reassembler.gui;

import de.heiden.c64dt.reassembler.Reassembler;
import de.heiden.c64dt.reassembler.command.CommandIterator;
import org.jspecify.annotations.Nullable;

import javax.swing.table.DefaultTableModel;
import java.util.HashMap;
import java.util.Map;

import static de.heiden.c64dt.bytes.HexUtil.hexBytePlain;
import static de.heiden.c64dt.bytes.HexUtil.hexWordPlain;
import static java.util.Locale.ROOT;

/**
 * Table model for code view.
 */
public class CodeTableModel extends DefaultTableModel {
    /**
     * Underlying representation: the reassembler.
     */
    private @Nullable Reassembler reassembler;

    /**
     * Mapping from row to relative address of the code shown in that row.
     */
    private final Map<Integer, Integer> rowToIndex = new HashMap<>();
    private final Map<Integer, Integer> indexToRow = new HashMap<>();

    /**
     * Constructor.
     */
    public CodeTableModel() {
        super(new String[] { "Flags", "Index", "Addr", "Bytes", "Label", "Code" }, 0);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }

    /**
     * Get underlying reassembler.
     */
    public @Nullable Reassembler getReassembler() {
        return reassembler;
    }

    /**
     * Use another reassembler.
     *
     * @param reassembler
     *         Underlying representation.
     */
    public void use(Reassembler reassembler) {
        this.reassembler = reassembler;
        update();
    }

    /**
     * Update table model from commands.
     */
    // The null check is kept for its TODO.
    @SuppressWarnings("RedundantNullCheck")
    public void update() {
        // Clear old model.
        setRowCount(0);
        rowToIndex.clear();
        indexToRow.clear();

        // No model -> no representation.
        if (reassembler == null) {
            return;
        }

        var commands = reassembler.getCommands();

        var builder = new StringBuilder();

        var iter = new CommandIterator(commands);
        while (iter.hasNext()) {
            var command = iter.next();
            var index = iter.getIndex();
            var addr = commands.addressForIndex(index);

            builder.setLength(0);
            if (!command.isReachable()) {
                builder.append("U");
            }
            for (var i = 1; i < command.getSize(); i++) {
                if (commands.hasCodeLabel(addr + i)) {
                    builder.append("C");
                }
                if (commands.hasDataLabel(addr + i)) {
                    builder.append("D");
                }
            }
            var flags = builder.toString();

            builder.setLength(0);
            var data = command.toBytes();
            var i = index;
            for (int dataByte : data) {
                builder.append(" ");
                builder.append(commands.getType(i++).getId().toLowerCase(ROOT));
                builder.append(hexBytePlain(dataByte));
            }
            var bytes = builder.toString().trim();

            builder.setLength(0);
            var label = iter.getLabel();
            if (label != null) {
                // TODO mh: Check length of label?
                builder.append(label.toString(addr)).append(":");
            }
            var labelString = builder.toString();

            builder.setLength(0);
            if (command != null) {
                builder.append(command.toString(commands));
            } else {
                // TODO mh: Log error?
                builder.append("???");
            }
            var code = builder.toString();

            addRow(index, flags, addr, bytes, labelString, code);
        }
    }

    /**
     * Add a row to the model.
     *
     * @param index
     *         Relative address.
     * @param flags
     *         Flags.
     * @param address
     *         Absolute address.
     * @param bytes
     *         Bytes.
     * @param label
     *         Label.
     * @param code
     *         Code.
     */
    private void addRow(int index, String flags, int address, String bytes, String label, String code) {
        rowToIndex.put(getRowCount(), index);
        indexToRow.put(index, getRowCount());
        addRow(new Object[] { flags, hexWordPlain(index), hexWordPlain(address), bytes, label, code });
    }

    /**
     * The relative address of the code shown in a given row.
     *
     * @param row
     *         Row.
     */
    public @Nullable Integer getIndex(int row) {
        return rowToIndex.get(row);
    }

    /**
     * The row in which the relative address is shown.
     *
     * @param index
     *         Index.
     */
    public @Nullable Integer getRow(int index) {
        return indexToRow.get(index);
    }
}
