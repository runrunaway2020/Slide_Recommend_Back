package site.picpic.projectgenerator.dao.docnodecontent;

import lombok.Data;
import site.picpic.projectgenerator.exception.ParamException;

import java.util.HashMap;

/**
 * 文本节点内容
 */
@Data
public class DocNodeTextContent extends AbstractDocNodeContent {
    private String content;

    public DocNodeTextContent() {
        super(null);
    }

    public DocNodeTextContent(String content) {
        super(DocNodeContent.CONTENT_TYPE_TEXT);
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public boolean isEmpty() {
        return this.content==null || "".equals(this.content);
    }

    @Override
    public HashMap<String, Object> toHashMap() {
        HashMap<String, Object> hashMap = super.toHashMap();
        hashMap.put("content", this.content);

        return hashMap;
    }

    @Override
    public void fromHashMap(HashMap<String, Object> params) throws ParamException {
        super.fromHashMap(params);
        if (!params.containsKey("content")) {
            throw new ParamException("Key: content 不存在");
        }

        try {
            this.content = (String) params.get("content");
        } catch (Exception e) {
            throw new ParamException("content 类型错误");
        }
    }

    @Override
    public boolean containsKey(String key) {
        return this.content != null && this.content.contains(key);
    }
}
