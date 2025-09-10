package site.picpic.projectgenerator.dao.docnodecontent;


import org.springframework.beans.factory.annotation.Autowired;
import site.picpic.projectgenerator.exception.ParamException;

import java.util.HashMap;

/**
 * 文档节点内容
 */
public interface DocNodeContent {
    String CONTENT_TYPE_TEXT = "text";
    String CONTENT_TYPE_IMAGE = "image";
    String CONTENT_TYPE_TABLE = "table";
    String CONTENT_TYPE_NULL = "null";

    boolean isEmpty();
    /**
     * 获取节点内容类型
     * @return 节点内容类型
     */
    String getNodeType();

    /**
     * 获取本节点内容是否使得节点可以作为跟节点
     * @return 节点可以作为根节点则返回 true，否则返回 false
     */
    boolean canBeRootNode();

    /**
     * 序列化 content 为 HashMap
     * @return 序列化的 HashMap,对于Image返回图片的base64编码
     */

    HashMap<String, Object> toHashMap();

    /**
     * 通过一个 HashMap 生成一个 content
     * @param params HashMap
     * @throws ParamException 参数缺失或参数类型不正确
     */
    void fromHashMap(HashMap<String, Object> params) throws ParamException;

    /**
     * 节点内容是否包含某个关键字
     * @param key 关键字
     * @return 包含返回 true，否则 false
     */
    public boolean containsKey(String key);
}
