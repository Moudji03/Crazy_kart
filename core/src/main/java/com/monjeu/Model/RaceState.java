package com.monjeu.Model;

public class RaceState {

    private int currentLap = 1;
    private final int totalLaps;
    private float chrono = 0f;
    private boolean finished = false;
    private int nextCheckpointOrder = 1;
    public int getNextCheckpointOrder() { return nextCheckpointOrder; }

    public RaceState(int totalLaps) { this.totalLaps = totalLaps; }

    public void update(float delta) {
        if (!finished) chrono += delta;
    }

    public boolean registerCheckpoint(Checkpoint cp) {
        if (cp.getOrder() != nextCheckpointOrder) return false;

        if (cp.isFinish()) {
            currentLap++;
            if (currentLap > totalLaps) {
                finished = true;
                return true;
            }
            nextCheckpointOrder = 1;
        } else {
            nextCheckpointOrder++;
        }
        return false;
    }

    public int getCurrentLap() { return currentLap; }
    public int getTotalLaps()  { return totalLaps; }
    public float getChrono()   { return chrono; }
    public boolean isFinished(){ return finished; }
}
