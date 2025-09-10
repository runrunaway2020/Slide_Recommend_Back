package site.picpic.projectgenerator.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import site.picpic.projectgenerator.dao.DocNode;
import site.picpic.projectgenerator.dao.User;
import site.picpic.projectgenerator.dao.UserTask;
import site.picpic.projectgenerator.dao.repository.mongo.DocNodeRepository;
import site.picpic.projectgenerator.dao.repository.mongo.UserRepository;
import site.picpic.projectgenerator.exception.ServiceException;

import java.util.ArrayList;
import java.util.HashMap;

@Service
/**
 * 用于处理用户相关业务的服务类
 */
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocNodeRepository docNodeRepository;

    /**
     * 通过用户 id 获取用户跟节点信息
     * @param userId 用户 id
     * @return       [ {"id": ..., "title": ...} ]
     * @throws ServiceException 服务异常，详情见 e.getMessage()
     */
    public ArrayList<HashMap<String, Object>> getRootNodesByUserId(int userId) throws ServiceException {
        User user = userRepository.getUserById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        ArrayList<HashMap<String, Object>> result = new ArrayList<>();
        for (int rootNodeId : user.getRootNodes()) {
            DocNode rootNode = docNodeRepository.getDocNodeById(rootNodeId);

            if (rootNode == null || !rootNode.canBeRootNode()) {
                continue;
            }

            HashMap<String, Object> tempNode = new HashMap<>();
            tempNode.put("id", rootNodeId);
            tempNode.put("title", rootNode.getTitle());

            result.add(tempNode);
        }
        return result;
    }

    /**
     * 给用户添加一个默认的根节点
     * @param userId 用户id
     * @return       新的节点 id
     * @throws ServiceException 服务异常，详情见 e.getMessage()
     */
    public int addRootNode(int userId) throws ServiceException {
        User user = userRepository.getUserById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        DocNode newDocNode = docNodeRepository.createNewDocNode("", null, null);

        user.getRootNodes().add(newDocNode.getId());
        userRepository.update(user);

        return newDocNode.getId();
    }

    /**
     * 删除用户根节点
     * @param userId 用户 id
     * @param nodeId 欲删除的节点 id
     * @throws ServiceException 服务异常，详情见 e.getMessage()
     */
    public void delRootNode(int userId, int nodeId) throws ServiceException {
        User user = userRepository.getUserById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        DocNode docNodeById = docNodeRepository.getDocNodeById(nodeId);
        if (docNodeById == null) {
            throw new ServiceException("节点不存在");
        }

        ArrayList<Integer> rootNodes = user.getRootNodes();

        int nodeIdx = rootNodes.indexOf(nodeId);

        if (nodeIdx == -1) {
            throw new ServiceException("用户无该节点");
        }

        rootNodes.remove(nodeIdx);
        user.setRootNodes(rootNodes);
        userRepository.update(user);
    }


    public int addUserTask(int userId, String name) throws ServiceException {
        User user = userRepository.getUserById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        UserTask userTask = new UserTask(userId, name, UserTask.TASK_STATUS.CREATED);
        user.getUserTasks().add(userTask);
        userRepository.update(user);

        return user.getUserTasks().size()-1;
    }
}
