package de.heiden.c64dt.disk;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

import static com.github.cowwoc.requirements10.java.DefaultJavaValidators.requireThat;
import static java.util.Locale.ROOT;
import static java.util.Objects.requireNonNull;

/**
 * Value type for file type.
 */
public enum FileType {
    /**
     * Deleted file.
     */
    DEL(0x00, "DEL"),

    /**
     * Sequential file.
     */
    SEQ(0x01, "SEQ"),

    /**
     * Program.
     */
    PRG(0x02, "PRG"),

    /**
     * User defined sequential file.
     */
    USR(0x03, "USR"),

    /**
     * Relative file.
     */
    REL(0x04, "REL"),

    //
    // Unknown values.
    //

    /**
     * Directory.
     */
    DIR(-1, "DIR"),

    /**
     * D64 disk image.
     */
    D64(-1, "D64"),

    /**
     * Any file.
     */
    ANY(-1, "ANY"),

    /**
     * Undefined value, which is assigned to all not defined file type codes.
     */
    UNKNOWN(-1, "XXX");

    /**
     * Logger.
     */
    private static final Logger logger = LoggerFactory.getLogger(FileType.class);

    private static @Nullable Map<Byte, FileType> types;
    private static @Nullable Map<String, FileType> extensions;

    private final byte code;
    private final String extension;

    /**
     * Get type code.
     */
    public byte getCode() {
        return (byte) (code & 0x0F);
    }

    /**
     * Get type string description.
     */
    public String getExtension() {
        return extension;
    }

    /**
     * Get type for type code.
     *
     * @param code
     *         Type code.
     */
    public static FileType fileType(int code) {
        var result = requireNonNull(types).get((byte) code);
        if (result == null) {
            logger.info("Unknown file type code {}", Integer.toHexString(code));
            result = UNKNOWN;
        }

        return result;
    }

    /**
     * Get type for extension.
     *
     * @param extension
     *         Extension.
     * @return Matching file type or ANY for undefined extensions.
     */
    public static FileType fileType(String extension) {
        var result = requireNonNull(extensions).get(extension.toUpperCase(ROOT));
        if (result == null || result.code < 0) {
            logger.debug("Unknown file extension {}", extension);
            result = ANY;
        }

        return result;
    }

    /**
     * Constructor.
     *
     * @param code
     *         Type code, -1 if none defined.
     */
    FileType(int code, String extension) {
        requireThat(extension.length(), "extension.length()").isEqualTo(3);

        this.code = (byte) code;
        this.extension = extension;

        if (code >= 0) {
            var removed = types().put((byte) code, this);
            // No doubled codes.
            requireThat(removed, "removed").isNull();
        }
        var removed = extensions().put(extension.toUpperCase(ROOT), this);
        // No doubled extensions.
        requireThat(removed, "removed").isNull();
    }

    /**
     * Map with all known defined type instances.
     */
    private Map<Byte, FileType> types() {
        if (types == null) {
            types = new HashMap<>();
        }

        return types;
    }

    /**
     * Map with all known type instances.
     */
    private Map<String, FileType> extensions() {
        if (extensions == null) {
            extensions = new HashMap<>();
        }

        return extensions;
    }
}
