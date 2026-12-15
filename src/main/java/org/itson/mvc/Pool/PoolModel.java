package org.itson.mvc.Pool;

/**
 * Modelo del pozo: numero de fichas restantes y si la accion de comer ficha
 * esta habilitada. Sin dependencias de Swing.
 */
public class PoolModel {

    private int remainingCount;
    private boolean drawEnabled;

    public void setRemainingCount(int count) {
        this.remainingCount = Math.max(0, count);
    }

    public int getRemainingCount() {
        return remainingCount;
    }

    public void setDrawEnabled(boolean enabled) {
        this.drawEnabled = enabled;
    }

    public boolean isDrawEnabled() {
        return drawEnabled;
    }
}
