package service;
 
class ThreadWorker extends Thread {
    private final WorkerLogic logic;
 
    ThreadWorker(String name, WorkerLogic logic) {
        super(name);
        this.logic = logic;
    }
 
    @Override
    public void run() { logic.execute(); }
}