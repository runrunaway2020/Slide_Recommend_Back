package site.picpic.projectgenerator.task;

import org.springframework.stereotype.Component;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;

@Component
public class PWASTaskManager {
    // 任务队列
    private BlockingQueue<PWASTask> taskQueue;

    // 执行任务的线程
    private Thread taskExecuteThread;

    public PWASTaskManager() {
        this.taskQueue = new LinkedBlockingDeque<>();
        this.taskExecuteThread = new Thread(new Runnable() {
            @Override
            public void run() {
                doTask();
            }
        });

        this.taskExecuteThread.start();
    }

    // 注册任务

    /**
     * 添加任务
     * @param task  任务
     * @return true 如果添加成功，否则返回 false
     */
    public boolean registerTask(PWASTask task) {

        return this.taskQueue.offer(task);
    }

    // 按计划执行任务
    private void doTask() {
        while (true) {
            try {
                final PWASTask task = this.taskQueue.take();
                try {
                    task.run();
                    task.onSuccess();
                } catch (Exception e) {
                    task.onError(e);
                }

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
