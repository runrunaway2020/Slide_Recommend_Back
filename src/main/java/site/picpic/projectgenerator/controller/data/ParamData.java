package site.picpic.projectgenerator.controller.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.HashMap;


@Data
@ToString
@AllArgsConstructor

/**
 * 封装了前端请求的类，提供参数验证和参数获取功能
 *
 * @author pic
 */
public class ParamData {
    private HashMap<Object, Object> data;

    public ParamData() {
        data = new HashMap<>();
    }

    /**
     * 验证请求是否包含参数
     * @param key 欲验证的参数
     * @return    包含则为 true，不包含为 false
     */
    public boolean containsKey(Object key) {
        return data.containsKey(key);
    }

    /**
     * 验证请求是否包含多个参数
     * @param keys 欲验证的参数
     * @return     全部包含则为 true，任意一个参数不包含为 false
     */
    public boolean checkKey(Object...keys) {
        for (Object k : keys) {
            if (!data.containsKey(k)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 通过参数名获取前端请求的参数值
     * @param key 请求参数名
     * @return    若参数名存在，则返回参数值，否则返回 null
     */
    public Object get(Object key) {
        if (data.containsKey(key)) {
            return data.get(key);
        }
        return null;
    }

}