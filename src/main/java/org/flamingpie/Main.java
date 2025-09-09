package org.flamingpie;

public class Main {

    public static void main(String[] args) {

        UndoStringBuilder stringBuilder = new UndoStringBuilder()
                .append("Hello")
                .append(", World!")
                .undo();

        System.out.println(stringBuilder);
    }
}