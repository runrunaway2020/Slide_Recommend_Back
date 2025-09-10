package site.picpic.projectgenerator.task;

import site.picpic.projectgenerator.exception.ServiceException;

import java.io.IOException;

public interface PWASTask {
    void run() throws ServiceException, IOException;
    void onError(Exception e);
    void onSuccess();
}
