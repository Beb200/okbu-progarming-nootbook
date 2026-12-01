package cis3723.okbu.edu;

public enum Player {
    X(1),
    O(-1);

    private final int result;

    Player(int result) {
        this.result = result;
    }

    public int getResult() {
        return result;
    }

    public Player other() {
        return this == X ? O : X;
    }
}