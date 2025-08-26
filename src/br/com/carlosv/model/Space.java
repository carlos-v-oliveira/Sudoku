package br.com.carlosv.model;

public class Space {

    private final boolean isFixed;
    private Integer actual;
    private final int expected;

    public Space(boolean isFixed, int expected) {
        this.isFixed = isFixed;
        this.expected = expected;
        if(isFixed){
            this.actual = this.expected;
        }
    }

    public void setActual(Integer actual) {
        if(!this.isFixed) this.actual = actual;
    }

    public void clearSpace(){
        setActual(null);
    }

    public boolean isFixed() {
        return isFixed;
    }

    public Integer getActual() {
        return actual;
    }

    public int getExpected() {
        return expected;
    }
}
