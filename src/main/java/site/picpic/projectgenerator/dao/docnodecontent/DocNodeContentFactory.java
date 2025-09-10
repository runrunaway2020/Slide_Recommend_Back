package site.picpic.projectgenerator.dao.docnodecontent;

import site.picpic.projectgenerator.dao.docnodecontent.DocNodeContent;
import site.picpic.projectgenerator.dao.docnodecontent.DocNodeImageContent;
import site.picpic.projectgenerator.dao.docnodecontent.DocNodeTextContent;
import site.picpic.projectgenerator.exception.ParamException;
import site.picpic.projectgenerator.exception.TypeNotExistException;

import java.util.HashMap;

/**
 * 创建节点内容的工厂类
 */
public class DocNodeContentFactory {
    /**
     * 通过 HashMap 自动选择匹配的节点内容类，并进行组装
     * @param params HashMap
     * @return       正确组装好的节点内容类
     * @throws ParamException        参数不足或类型错误
     * @throws TypeNotExistException 传入了未知的节点内容类型
     */
    public static DocNodeContent getDocNodeContent(HashMap<String, Object> params) throws ParamException, TypeNotExistException {
        if (params == null) {
            return null;
        }

        String type;
        if (!params.containsKey("type")) {
            throw new TypeNotExistException("Key: type 不存在");
        }

        try {
            type = (String) params.get("type");
        } catch (Exception e) {
            throw new TypeNotExistException("type 类型错误");
        }

        if (DocNodeContent.CONTENT_TYPE_NULL.equals(type)) {
            return null;
        }

        DocNodeContent nodeContent = switch (type) {
            case DocNodeContent.CONTENT_TYPE_TEXT -> new DocNodeTextContent();
            case DocNodeContent.CONTENT_TYPE_IMAGE -> new DocNodeImageContent();
            default -> throw new TypeNotExistException("节点类型不存在");
        };

        nodeContent.fromHashMap(params);
        return nodeContent;
    }
}
