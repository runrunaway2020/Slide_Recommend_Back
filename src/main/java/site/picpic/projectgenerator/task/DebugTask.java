package site.picpic.projectgenerator.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;
import site.picpic.projectgenerator.dao.User;
import site.picpic.projectgenerator.dao.UserTask;
import site.picpic.projectgenerator.dao.repository.mongo.UserRepository;
import site.picpic.projectgenerator.exception.ServiceException;
import site.picpic.projectgenerator.service.DocEditService;

import java.io.IOException;
import java.io.InputStream;

@Slf4j
public class DebugTask implements PWASTask {

//    @Autowired
//    DocEditService docEditService;
//    //null

    private  DocEditService docEditService;
    private UserRepository userRepository;
    private int userId;
    private int taskId;
    //private String fileUrl;
    private InputStream multipartFile;
    private String fileName;

    public DebugTask(UserRepository userRepository, DocEditService docEditService, int userId, int taskId, InputStream multipartFile, String fileName) {
        this.docEditService = docEditService;
        this.userRepository = userRepository;
        this.userId = userId;
        this.taskId = taskId;
        this.multipartFile = multipartFile;
        this.fileName = fileName;
    }

    @Override
    public void run() throws ServiceException, IOException {
        // 做 PPT 转换
        final User user = userRepository.getUserById(this.userId);
        user.getUserTasks().get(taskId).setStatus(UserTask.TASK_STATUS.EXECUTING);
        userRepository.update(user);
        docEditService.uploadPptx(multipartFile, fileName);
    }

    @Override
    public void onError(Exception e) {
        log.info("task error, Exception: " + e.getMessage());
        final User user = userRepository.getUserById(this.userId);
        user.getUserTasks().get(taskId).setStatus(UserTask.TASK_STATUS.ERROR);
        userRepository.update(user);
        log.info("set status to ERR");
    }

    @Override
    public void onSuccess() {
        //log.info("task completed");
        final User user = userRepository.getUserById(this.userId);
        user.getUserTasks().get(taskId).setStatus(UserTask.TASK_STATUS.DONE);
        userRepository.update(user);
        //log.info("set status to DONE");
    }
}
