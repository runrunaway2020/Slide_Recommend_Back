package site.picpic.projectgenerator.dao.repository.mongo;

import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import site.picpic.projectgenerator.dao.DocNode;
import site.picpic.projectgenerator.dao.docnodecontent.DocNodeContent;
import site.picpic.projectgenerator.dao.docnodeproperty.DocNodeProperty;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Slf4j
@Component
/**
 * 文档节点的数据库抽象类
 */
public class DocNodeRepository {
    @Autowired
    private MongoTemplate mongoTemplate;

    /**
     * 存储一个新的节点，若节点 id 已存在，则会直接覆盖
     * @param docNode 节点类
     */
    public void save(DocNode docNode) {
        mongoTemplate.save(docNode);
    }

    /**
     * 通过节点 id 找到节点并返回
     * @param id 节点 id
     * @return   若节点存在，则返回节点类，若不存在则返回 null
     */
    public DocNode getDocNodeById(int id) {
        Query query = new Query();
        query.addCriteria(Criteria.where("id").is(id));

        List<DocNode> docNodes = mongoTemplate.find(query, DocNode.class);
        if (docNodes.size() > 0) {
            return docNodes.get(0);
        }
        return null;
    }

    /**
     * 更新节点信息
     * @param docNode 节点类
     * @return 数据库中有几个 id 重复的节点，正常应为 1
     */
    public long update(DocNode docNode) {
        Query query = new Query();
        query.addCriteria(Criteria.where("id").is(docNode.getId()));

        Update update = new Update().set("id", docNode.getId())
                .set("title", docNode.getTitle())
                .set("content", docNode.getContent())
                .set("properties", docNode.getProperties())
                .set("subBlocks", docNode.getSubBlocks())
                .set("tags", docNode.getTags());

        UpdateResult result = mongoTemplate.updateFirst(query, update, DocNode.class);
        return result.getMatchedCount();
    }

    /**
     * 获取数据库中最大的节点 id，用于创建新节点等
     * @return 数据库中最大的节点 id
     */
    public int getMaxNodeId() {
        Query query = new Query().with(Sort.by(Sort.Direction.DESC, "id")).limit(1);
        List<DocNode> allObjects = mongoTemplate.find(query, DocNode.class);
        if (allObjects.size() > 0) {
            return allObjects.get(0).getId();
        }
        return 0;
    }

    /**
     * 线程安全的创建新节点
     * @param title    节点标题
     * @param content  节点内容
     * @param property 节点渲染属性材质
     * @return         创建好的新节点
     */
    public synchronized DocNode createNewDocNode(String title, DocNodeContent content, DocNodeProperty property) {
        int maxNodeId = getMaxNodeId() + 1;
        DocNode newNode = DocNode.newEmptyNode(maxNodeId, title, content, property);
        save(newNode);
        return newNode;
    }

//    /**
//     * 根据关键词搜索节点信息
//     * @param keyword 关键词
//     * @return 包含关键词的节点信息
//     */
//    public List<DocNode> getDocNodeByKeyword(String keyword) {
//
//        Criteria criteriaTags = Criteria.where("tags").in(keyword);
//        String pattern = "^.*"+keyword+".*$";
//        Criteria criteriaTitle = Criteria.where("title").regex(pattern);
//        Criteria criteriaContent = Criteria.where("content.content").regex(pattern);
//        Criteria criteria = new Criteria();
//        criteria.orOperator(criteriaContent,criteriaTitle,criteriaTags);
//
//        Query query = new Query(criteria);
//        List<DocNode> docNodes = mongoTemplate.find(query, DocNode.class);
//        return docNodes;
//    }


}

