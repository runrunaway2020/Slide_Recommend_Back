package site.picpic.projectgenerator.dao.repository.mongo;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import site.picpic.projectgenerator.dao.User;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void save() {
        User user = new User(0, new ArrayList<>(), new ArrayList<>());
        userRepository.save(user);
    }

    @Test
    void getUserById() {
        User userById = userRepository.getUserById(3);
        assertEquals(userById.getId(), 3);
    }

    @Test
    void update() {
        User userById = userRepository.getUserById(0);
        userById.getRootNodes().add(-1);
        userRepository.update(userById);

        User userById1 = userRepository.getUserById(0);
        assertEquals(userById1.getRootNodes().get(0), -1);

        userById1.getRootNodes().remove(0);
        userRepository.update(userById1);

        userById = userRepository.getUserById(0);
        assertEquals(userById.getRootNodes().size(), 0);
    }
}