package site.picpic.projectgenerator.controller.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import javax.print.attribute.standard.JobKOctets;
import java.util.HashMap;

@Data
@ToString
@AllArgsConstructor

/**
 * 用于封装返回给前端的响应
 *
 * @author pic
 */
public class ResultData {
    private Integer status;
    private String details;
    private HashMap<Object, Object> data;

    /**
     * 将输入的参数转换为 HashMap，最后将被 springboot 框架转化为 json
     * @param params 参数列表 (key1, value1, key2, value2, ...)
     * @return 返回 HashMap
     */
    public static HashMap<Object, Object> converToHashMap(Object... params) {
        HashMap<Object, Object> map = new HashMap<>();
        for (int i = 0; i < params.length - 1; i = i + 2) {
            Object key = params[i];
            Object value = params[i + 1];
            map.put(key, value);
        }
        return map;
    }

    /**
     * 返回给前端 status 为 200 的响应
     * @param params 参数列表 (key1, value1, key2, value2, ...)
     * @return 一个响应类，最后将被 springboot 框架转化为 json
     */
    public static ResultData ok(Object... params) {
        return new ResultData(200, "成功", converToHashMap(params));
    }

    /**
     * 返回给前端 status 为 500 的响应
     * @param reason 错误原因
     * @param params 参数列表 (key1, value1, key2, value2, ...)
     * @return 一个响应类，最后将被 springboot 框架转化为 json
     */
    public static ResultData error(String reason, Object... params) {
        return new ResultData(500, reason, converToHashMap(params));
    }

    /**
     * 用于添加响应关键字
     * @param key   响应关键字键
     * @param value 响应关键字值
     * @return 自己
     */
    public ResultData addParam(Object key, Object value) {
        this.data.put(key, value);
        return this;
    }
}