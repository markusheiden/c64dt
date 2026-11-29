package de.heiden.c64dt.reassembler.command;

import de.heiden.c64dt.assembler.CodeType;

/**
 * Description of a subroutine.
 *
 * @param address Absolute address of subroutine.
 * @param arguments Number of bytes which follow the JSR as argument.
 * @param type Code type of argument bytes.
 */
public record Subroutine(int address, int arguments, CodeType type) {
  /**
   * Constructor for subroutines with data arguments.
   *
   * @param address Absolute address of subroutine.
   * @param arguments Number of bytes which follow the JSR as argument.
   */
  public Subroutine(int address, int arguments) {
    this(address, arguments, CodeType.DATA);
  }
}
