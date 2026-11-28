package de.heiden.c64dt.net.drive.stream;

/**
 * Stream for not used stream.
 */
public class NullStream implements IStream {
  private static final byte[] EMPTY = new byte[0];

  @Override
  public boolean isOpen() {
    // Stream is always closed.
    return false;
  }

  @Override
  public void open(byte[] data) {
  }

  @Override
  public void incrementPosition(int increment) {
  }

  @Override
  public byte[] read(int length) {
    // Never called, because this stream is never open.
    return EMPTY;
  }

  @Override
  public void write(byte[] data) {
  }

  @Override
  public void close() {
  }
}
