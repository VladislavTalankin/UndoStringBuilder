package org.flamingpie;

/**
 * Расширение базового интерфейса {@link java.lang.Appendable}
 *
 */
public interface Undoable extends Appendable {
    Undoable undo();
}
