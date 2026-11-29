package de.heiden.c64dt.disk;

/**
 * Mode of a file.
 *
 * @param type File type.
 * @param replaced Is the file being replaced?
 * @param locked Is the file locked? (&lt; is displayed, when locked).
 * @param closed Has the file correctly been closed? (* is displayed, when not correctly closed).
 */
public record FileMode(FileType type, boolean replaced, boolean locked, boolean closed) {
  /**
   * Convenience constructor with default values.
   *
   * @param type Type.
   */
  public FileMode(FileType type) {
    this(type, false, false, true);
  }

  /**
   * Get mode for mode code.
   *
   * @param mode Mode code.
   */
  public static FileMode fileMode(int mode) {
    var type = FileType.fileType(mode & 0x0F);
    var replaced = (mode & (1 << 5)) != 0;
    var locked = (mode & (1 << 6)) != 0;
    var closed = (mode & (1 << 7)) != 0;

    return new FileMode(type, replaced, locked, closed);
  }

  /**
   * Should the file be displayed in the directory?.
   */
  public boolean isVisible() {
    return closed || type != FileType.DEL;
  }

  /**
   * Is the file deleted?.
   */
  public boolean isDeleted() {
    return type == FileType.DEL;
  }
}
