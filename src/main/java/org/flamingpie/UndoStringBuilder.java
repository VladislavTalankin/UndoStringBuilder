package org.flamingpie;

import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedList;

/**
 * Реализация StringBuilder с возможностью возврата к предыдущему состоянию.
 * @see org.flamingpie.Undoable
 */
public final class UndoStringBuilder implements Undoable, CharSequence {

    private char[] chars;
    private int length;
    private final History history;

    public UndoStringBuilder(String str)
    {
        this(str, 16);
    }

    public UndoStringBuilder(String str, int historyCapacity)
    {
        this(str.toCharArray(), str.length(), historyCapacity);
        history.save();
    }

    public UndoStringBuilder(int capacity)
    {
        this(capacity, 16);
    }

    public UndoStringBuilder(int capacity, int historyCapacity)
    {
        this(new char[capacity], 0, historyCapacity);
    }

    public UndoStringBuilder()
    {
        this(new char[16], 0, 16);
    }

    private UndoStringBuilder(char[] chars, int length, int historyCapacity)
    {
        history = new History(historyCapacity);
        this.chars = chars;
        this.length = length;
    }

    /**
     * Внутренний класс хранящий состояния {@link org.flamingpie.UndoStringBuilder}.
     * </br>
     * Размер очереди снимков ограничен для избежания утечек. По-умолчанию значение равно 16, но возможно изменить использовав конструктор с параметром historyCapacity.
     */
    private class History {
        private final Deque<Snapshot> snapshotDeque;
        private final int capacity;

        private record Snapshot(char[] chars, int length) { }

        public History(int capacity)
        {
            snapshotDeque = new LinkedList<>();
            this.capacity = capacity;
        }

        public void save()
        {
            snapshotDeque.push(new Snapshot(Arrays.copyOf(chars, chars.length), length));
            if (snapshotDeque.size() > capacity)
                snapshotDeque.pollLast();
        }

        public void restore()
        {
            if (snapshotDeque.isEmpty())
                return;
            Snapshot snapshot = snapshotDeque.pop();
            chars = snapshot.chars;
            length = snapshot.length;
        }

        public int getCapacity() {
            return capacity;
        }
    }

    @Override
    public UndoStringBuilder undo()
    {
        history.restore();
        return this;
    }

    @Override
    public UndoStringBuilder append(CharSequence csq) {
        if (csq == null) {
            csq = "null";
        }
        if (!csq.isEmpty())
            history.save();
        ensureCapacity(csq.length());
        for (int i = 0; i < csq.length(); i++)
            chars[length++] = csq.charAt(i);
        return this;
    }

    @Override
    public UndoStringBuilder append(CharSequence csq, int start, int end) {
        return append(csq.subSequence(start, end));
    }

    @Override
    public UndoStringBuilder append(char c) {
        history.save();
        ensureCapacity(1);
        chars[length++] = c;
        return this;
    }

    @Override
    public int length() {
        return length;
    }

    @Override
    public char charAt(int index) {
        checkRange(index, index, length);
        return chars[index];
    }

    @Override
    public CharSequence subSequence(int start, int end) {
        checkRange(start, end, length);
        char[] subSequence = Arrays.copyOfRange(chars, start, end);
        return new UndoStringBuilder(subSequence, subSequence.length, history.getCapacity()); //копируем только длину истории оригинала
    }

    @Override
    public String toString()
    {
        return new String(Arrays.copyOfRange(chars, 0, length));
    }

    private void ensureCapacity(int csqLength)
    {
        if (length + csqLength > chars.length)
            chars = Arrays.copyOf(chars, length + csqLength + 16); // добавляем сверху еще несколько ячеек, чтобы реже вызывать расширение массива
    }

    private static void checkRange(int start, int end, int len) {
        if (start < 0 || start > end || end > len) {
            throw new IndexOutOfBoundsException("start " + start + ", end " + end + ", length " + len);
        }
    }
}
