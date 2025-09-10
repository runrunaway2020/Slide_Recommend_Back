package site.picpic.projectgenerator.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import site.picpic.projectgenerator.dao.docnodecontent.*;
import site.picpic.projectgenerator.dao.docnodeproperty.DocNodeProperty;
import site.picpic.projectgenerator.dao.docnodeproperty.DocNodePropertyFactory;
import site.picpic.projectgenerator.exception.ParamException;
import site.picpic.projectgenerator.exception.TypeNotExistException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

@Data
@NoArgsConstructor
@AllArgsConstructor
/**
 * 文档节点，本项目的核心数据结构
 *
 * 其包含 @serial id:         节点 id
 *       @serial title:      节点标题
 *       @serial content:    节点内容，可以为 text / image / table 等
 *       @serial properties: 渲染时的属性，可以理解为游戏引擎的材质
 *       @serial subBlocks:  子块的 id 列表
 *       @serial tags:       文档块的标签
 */
public class DocNode {
    private int id;
    private String title;
    private DocNodeContent content;
    private DocNodeProperty properties;
    private ArrayList<Integer> subBlocks;
    private ArrayList<String> tags;

    /**
     * 新建空的默认节点
     * @param nodeId     节点 ID
     * @param title      节点标题
     * @param content    节点内容
     * @param properties 节点渲染属性
     * @return           新的节点
     */
    public static DocNode newEmptyNode(int nodeId, String title, DocNodeContent content, DocNodeProperty properties) {
        ArrayList<Integer> subNodeId = new ArrayList<Integer>();
        return new DocNode(nodeId, title, content, properties, subNodeId, new ArrayList<>());
    }

    /**
     * 获取节点类型
     * @return 节点类型
     */
    public String getNodeType() {
        if (this.content == null) {
            return DocNodeContent.CONTENT_TYPE_NULL;
        }

        return this.content.getNodeType();
    }

    /**
     * 改变节点类型
     * @param NodeType 新的节点类型
     */
    public String changeNodeType(String NodeType) {
        if (NodeType.equals(DocNodeContent.CONTENT_TYPE_IMAGE)){
            this.content = new DocNodeImageContent(null);
        }
        else if(NodeType.equals(DocNodeContent.CONTENT_TYPE_TEXT)){
            this.content = new DocNodeTextContent(null);
        }
        else if(NodeType.equals(DocNodeContent.CONTENT_TYPE_TABLE)){
            this.content = new DocNodeTableContent(null);
        }
//        this.content = DocNodeContentFactory.getDocNodeContent(null);
        return "ok";
    }


    /**
     * 获取节点是否可以作为根节点
     * @return 可以作为根节点则返回 true，否则返回 false
     */
    public boolean canBeRootNode() {
        if (this.content == null) {
            return true;
        }

        return this.content.canBeRootNode();
    }

    /**
     * 将本节点序列化为 HashMap，其中 subBlocks 为子节点 id，需要在 service 层递归查找子节点
     * @return 本节点序列化的 HashMap
     */
    public HashMap<String, Object> toHashMap() {
        HashMap<String, Object> hashMap = new HashMap<>();

        hashMap.put("id", this.id);
        hashMap.put("title", this.title);

        if (this.content == null) {
            hashMap.put("content", null);
        } else {
            hashMap.put("content", this.content.toHashMap());
        }

        if (this.properties == null) {
            hashMap.put("properties", null);
        } else {
            hashMap.put("properties", this.properties.toHashMap());
        }

        // TODO: 如何返回子节点的信息，而不是只返回子节点 id
        hashMap.put("subBlocks", this.subBlocks);
        hashMap.put("tags", this.tags);

        return hashMap;
    }

    /**
     * 通过键值对，生成一个 DocNode 对象
     * @param params HashTable
     * @return       一个 DocNode 对象
     * @throws ParamException         缺少参数或参数异常
     * @throws TypeNotExistException  参数数据类型错误
     */
    public ArrayList<HashMap<String, Object>> fromHashMap(HashMap<String, Object> params) throws ParamException, TypeNotExistException {
        if (!params.containsKey("id") || !params.containsKey("title") || !params.containsKey("content")
                || !params.containsKey("properties") || !params.containsKey("subBlocks") || !params.containsKey("tags")) {
            throw new ParamException("缺少参数");
        }

        ArrayList<HashMap<String, Object>> subBlocksDetail;
        try {
            this.id = (int) params.get("id");
            this.title = (String) params.get("title");

            this.content = DocNodeContentFactory.getDocNodeContent((HashMap<String, Object>) params.get("content"));
            this.properties = DocNodePropertyFactory.getDocNodeProperty((HashMap<String, Object>) params.get("properties"));

            subBlocksDetail = (ArrayList<HashMap<String, Object>>) params.get("subBlocks");
            this.subBlocks = new ArrayList<Integer>();
            for (HashMap<String, Object> subNode : subBlocksDetail) {
                if (subNode.containsKey("id")) {
                    try {
                        int id = (int) subNode.get("id");
                        this.subBlocks.add(id);
                    } catch (Exception ignored) {}
                }
            }

            this.tags = (ArrayList<String>) params.get("tags");
        } catch (Exception e) {
            throw new ParamException("参数类型错误");
        }

        return subBlocksDetail;
    }

    /**
     * 给节点添加一个tag
     * @param tag 新增标签
     */
    public void addTag(String tag) {
        this.tags.add(tag);
    }

    /**
     * 删除tag
     * @param tag 要删除的标签
     */
    public void deleteTag(String tag) {
        this.tags.remove(tag);
    }

    /**
     * 在末尾添加一个子节点
     * @param subNodeId 子节点 id
     */
    public void addSubNode(int subNodeId) {
        this.subBlocks.add(subNodeId);
    }

    /**
     * 删除某个子节点
     * @param subNodeIdx 子节点下标
     */
    public void deleteSubNode(int subNodeIdx) {
        this.subBlocks.remove(subNodeIdx);
    }

    /**
     * 下移某个子节点
     * @param subNodeIdx 子节点下标
     */
    public void downSubNode(int subNodeIdx){
        Collections.swap(this.subBlocks,subNodeIdx,subNodeIdx+1);
    }

    /**
     * 上移某个子节点
     * @param subNodeIdx 子节点下标
     */
    public void upSubNode(int subNodeIdx){
        Collections.swap(this.subBlocks,subNodeIdx,subNodeIdx-1);
    }

    /**
     * 粘贴某个子节点
     * @param subNodeIdx 粘贴位置节点下标
     * @param pasteNodeId 被粘贴节点id
     */
    public void cutPasteSubNode(int subNodeIdx,int pasteNodeId){
        subBlocks.add(subNodeIdx+1,pasteNodeId);
    }

    /**
     * 节点内容是否包含某个关键字
     * @param key 关键字
     * @return 包含返回 true，否则 false
     */
    public boolean containsKey(String key) {
        boolean hasKey = this.title.contains(key);
        for (String tag : this.tags) {
            hasKey |= tag.contains(key);
        }
        hasKey |= this.content != null && this.content.containsKey(key);
        return hasKey;
    }

}
