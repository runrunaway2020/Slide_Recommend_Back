package site.picpic.projectgenerator.dao.docnodeproperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import site.picpic.projectgenerator.exception.ParamException;

import java.util.HashMap;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaseDocNodeProperty implements DocNodeProperty{
    private String type;
    private int deltaX, deltaY;

    @Override
    public HashMap<String, Object> toHashMap() {
        HashMap<String, Object> hashMap = new HashMap<>();
        hashMap.put("type", this.type);
        hashMap.put("deltaX", this.deltaX);
        hashMap.put("deltaY", this.deltaY);
        return hashMap;
    }

    @Override
    public void fromHashMap(HashMap<String, Object> params) throws ParamException {
        if (!(params.containsKey("type")&&params.containsKey("deltaX")&&params.containsKey("deltaY"))) {
            throw new ParamException("参数错误");
        }

        try {
            this.type = (String) params.get("type");
            this.deltaX = (int) params.get("deltaX");
            this.deltaY = (int) params.get("deltaY");

        } catch (Exception e) {
            throw new ParamException("参数类型转换错误");
        }
    }
}
