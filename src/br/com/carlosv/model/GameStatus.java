package br.com.carlosv.model;

public enum GameStatus {
    NON_STARTED("not started"),
    INCOMPLETE("incomplete"),
    COMPLETE("complete");

    private final String label;

    GameStatus(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
