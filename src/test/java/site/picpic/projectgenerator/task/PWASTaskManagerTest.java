package site.picpic.projectgenerator.task;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import site.picpic.projectgenerator.dao.repository.mongo.UserRepository;
import site.picpic.projectgenerator.service.DocEditService;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
class PWASTaskManagerTest {
    @Autowired
    private PWASTaskManager taskManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocEditService docEditService;

    @Test
    void test1() {
        taskManager.registerTask(
                new DebugTask(userRepository, docEditService, 1, 100, null, "")
        );
    }

    void test2() {

    }
}