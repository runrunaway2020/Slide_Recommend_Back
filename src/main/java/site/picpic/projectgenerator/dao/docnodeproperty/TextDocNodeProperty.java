package site.picpic.projectgenerator.dao.docnodeproperty;

import lombok.Data;
import site.picpic.projectgenerator.exception.ParamException;

import java.util.HashMap;

@Data
public class TextDocNodeProperty extends BaseDocNodeProperty{
    private int fontSize;
    private String color; // 6 digit string e.g.: 66ccff

    public TextDocNodeProperty() {
        super(null,0,0);
    }

    public TextDocNodeProperty(int deltaX, int deltaY, int fontSize, String color) {
        super(DocNodeProperty.PROPERTY_TYPE_TEXT, deltaX, deltaY);
        this.fontSize = fontSize;
        this.color = color;
    }

    @Override
    public HashMap<String, Object> toHashMap() {
        HashMap<String, Object> hashMap = super.toHashMap();
        hashMap.put("fontSize", this.fontSize);
        hashMap.put("color", this.color);

        return hashMap;
    }

    @Override
    public void fromHashMap(HashMap<String, Object> params) throws ParamException {
        super.fromHashMap(params);
        if (!params.containsKey("fontSize")) {
            throw new ParamException("Key: fontSize 不存在");
        }
        else if (!params.containsKey("color")) {
            throw new ParamException("Key: color 不存在");
        }

        try {
            this.fontSize = (int) params.get("fontSize");
            this.color = (String) params.get("color");
        } catch (Exception e) {
            throw new ParamException("参数类型错误");
        }
    }
}
