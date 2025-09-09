package org.flamingpie;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UndoStringBuilderTest {

    @Test
    void undoEmptyBuilder()
    {
        UndoStringBuilder stringBuilder = new UndoStringBuilder();
        assertDoesNotThrow(() ->
        {
            stringBuilder.undo();
            assertEquals("", stringBuilder.toString());
        });
    }

    @Test
    void undoNotEmptyBuilder()
    {
        UndoStringBuilder stringBuilder = new UndoStringBuilder()
                .append("Test1");
        assertDoesNotThrow(() ->
        {
            stringBuilder.undo();
            assertEquals("", stringBuilder.toString());
        });
    }

    @Test
    void undoLengthyBuilder()
    {
        UndoStringBuilder stringBuilder = new UndoStringBuilder()
                .append("Test1")
                .append("Test2");
        stringBuilder.undo();
        assertEquals("Test1", stringBuilder.toString());
    }

    @Test
    void testHistoryCapacity()
    {
        UndoStringBuilder stringBuilder = new UndoStringBuilder(16, 1)
                .append("Test1")
                .append("Test2")
                .append("Test3")
                .undo()
                .undo()
                .undo()
                .undo()
                .undo();
        assertEquals("Test1Test2", stringBuilder.toString());
    }

    @Test
    void undoAppendedChar()
    {
        UndoStringBuilder stringBuilder = new UndoStringBuilder()
                .append("Test1")
                .append('c')
                .undo();
        assertEquals("Test1", stringBuilder.toString());
    }

    @Test
    void append() {
        UndoStringBuilder stringBuilder = new UndoStringBuilder()
                .append("Test1");
        assertEquals("Test1", stringBuilder.toString());
    }

    @Test
    void length() {
        UndoStringBuilder stringBuilder = new UndoStringBuilder("Test1");
        assertEquals(5, stringBuilder.length());

        stringBuilder.append("   3");
        assertEquals(9, stringBuilder.length());

        stringBuilder.undo();
        assertEquals(5, stringBuilder.length());
    }

    @Test
    void charAt() {
        UndoStringBuilder stringBuilder = new UndoStringBuilder("Test1");

        assertThrows(IndexOutOfBoundsException.class, () -> stringBuilder.charAt(9));
        assertThrows(IndexOutOfBoundsException.class, () -> stringBuilder.charAt(-9));

        assertEquals('s', stringBuilder.charAt(2));
    }

    @Test
    void subSequence() {
        UndoStringBuilder stringBuilder = new UndoStringBuilder("Test1");
        assertThrows(IndexOutOfBoundsException.class, () -> stringBuilder.subSequence(-1, 4));
        assertThrows(IndexOutOfBoundsException.class, () -> stringBuilder.subSequence(1, 9));
        assertThrows(IndexOutOfBoundsException.class, () -> stringBuilder.subSequence(-1, 9));

        assertEquals("", stringBuilder.subSequence(0, 0).toString());
        assertEquals("est", stringBuilder.subSequence(1, 4).toString());
    }
}