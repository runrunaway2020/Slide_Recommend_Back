package site.picpic.projectgenerator.dao.repository.mongo;

import com.mongodb.client.result.UpdateResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import site.picpic.projectgenerator.dao.User;

import java.util.List;

@Component
/**
 * 用户的数据库抽象类
 */
public class UserRepository {
    @Autowired
    private MongoTemplate mongoTemplate;

    /**
     * 存储一个新的用户，若用户 id 已存在，则会直接覆盖
     * @param user 用户类
     */
    public void save(User user) {
        mongoTemplate.save(user);
    }

    /**
     * 通过用户 id 找到用户并返回
     * @param id 用户 id
     * @return   若用户存在，则返回用户类，若不存在则返回 null
     */
    public User getUserById(int id) {
        Query query = new Query();
        query.addCriteria(Criteria.where("id").is(id));

        List<User> users = mongoTemplate.find(query, User.class);
        if (users.size() > 0) {
            return users.get(0);
        }
        return null;
    }

    /**
     * 更新用户信息
     * @param user 用户类
     * @return 数据库中有几个 id 重复的用户，正常应为 1
     */
    public long update(User user) {
        Query query = new Query();
        query.addCriteria(Criteria.where("id").is(user.getId()));

        Update update = new Update().set("id", user.getId())
                .set("rootNodes", user.getRootNodes()).set("userTasks", user.getUserTasks());

        UpdateResult result = mongoTemplate.updateFirst(query, update, User.class);
        return result.getMatchedCount();
    }
}
