package site.picpic.projectgenerator.dao.docnodecontent;

import lombok.Data;
import lombok.NoArgsConstructor;
import site.picpic.projectgenerator.exception.ParamException;

import java.util.HashMap;

@Data
@NoArgsConstructor
/**
 * 节点内容抽象类，其中定义了节点内容的类型，并初步实现了节点类型的序列化与反序列化
 */
public abstract class AbstractDocNodeContent implements DocNodeContent {
    protected String type;

    public AbstractDocNodeContent(String type) {
        this.type = type;
    }

    @Override
    public String getNodeType() {
        return this.type;
    }

    @Override
    public boolean canBeRootNode() {
        return true;
    }

    @Override
    public HashMap<String, Object> toHashMap() {
        HashMap<String, Object> hashMap = new HashMap<>();
        hashMap.put("type", this.type);
        return hashMap;
    }

    @Override
    public void fromHashMap(HashMap<String, Object> params) throws ParamException {
        if (!params.containsKey("type")) {
            throw new ParamException();
        }

        try {
            this.type = (String) params.get("type");
        } catch (Exception e) {
            throw new ParamException();
        }
    }

    @Override
    public boolean containsKey(String key) {
        return false;
    }
}
