package org.itson.mvc.Pool;

/**
 * Fachada del componente del pozo: construye y expone Model, View y Controller.
 */
public class PoolComponent {

    private final PoolModel poolModel;
    private final PoolView poolView;
    private final PoolController poolController;

    public PoolComponent() {
        this.poolModel = new PoolModel();
        this.poolView = new PoolView(poolModel);
        this.poolController = new PoolController(poolModel, poolView);
    }

    public void setRemainingCount(int count) {
        poolModel.setRemainingCount(count);
        poolView.refresh();
    }

    public int getRemainingCount() {
        return poolModel.getRemainingCount();
    }

    public void setDrawEnabled(boolean enabled) {
        poolModel.setDrawEnabled(enabled);
        poolController.syncCursor();
        poolView.refresh();
    }

    public boolean isDrawEnabled() {
        return poolModel.isDrawEnabled();
    }

    public void setOnDrawListener(Runnable listener) {
        poolController.setOnDrawListener(listener);
    }

    public void refresh() {
        poolController.syncCursor();
        poolView.refresh();
    }

    public PoolView getPoolView() {
        return poolView;
    }

    public PoolModel getPoolModel() {
        return poolModel;
    }

    public PoolController getPoolController() {
        return poolController;
    }
}
