package service;
 
class RunnableWorker implements Runnable {
    private final WorkerLogic logic;
 
    RunnableWorker(WorkerLogic logic) { this.logic = logic; }
 
    @Override
    public void run() { logic.execute(); }
}