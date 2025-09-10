package site.picpic.projectgenerator.dao.docnodecontent;

import lombok.Data;
import site.picpic.projectgenerator.exception.ParamException;

import java.util.HashMap;
import java.util.List;

/**
 * 表格节点内容
 */
@Data
public class DocNodeTableContent extends AbstractDocNodeContent {

    private List<String> header;
    private List<HashMap<String,String>> table;
    public DocNodeTableContent() {
        super(null);
    }

    public DocNodeTableContent(List<HashMap<String,String>> table) {
        super(DocNodeContent.CONTENT_TYPE_TABLE);
        this.table = table;
    }

    @Override
    public boolean isEmpty() {
        return this.table==null || table.isEmpty();
    }

    @Override
    public boolean canBeRootNode() {
        return false;
    }

    @Override
    public HashMap<String, Object> toHashMap() {
        HashMap<String, Object> hashMap = super.toHashMap();
        hashMap.put("content", this.table);

        return hashMap;
    }

    @Override
    public void fromHashMap(HashMap<String, Object> params) throws ParamException {
        super.fromHashMap(params);
        if (!params.containsKey("content")) {
            throw new ParamException("Key: content 不存在");
        }

        try {
            this.table = (List<HashMap<String,String>>) params.get("content");
        } catch (Exception e) {
            throw new ParamException("content 类型错误");
        }
    }

}
