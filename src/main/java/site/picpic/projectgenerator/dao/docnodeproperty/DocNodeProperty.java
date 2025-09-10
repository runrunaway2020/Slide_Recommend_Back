package site.picpic.projectgenerator.dao.docnodeproperty;

import site.picpic.projectgenerator.exception.ParamException;

import java.util.HashMap;

/**
 * 节点渲染属性材质
 */
public interface DocNodeProperty {
    String PROPERTY_TYPE_TEXT = "text";
    String PROPERTY_TYPE_IMAGE = "image";
    String PROPERTY_TYPE_TABLE = "table";
    String PROPERTY_TYPE_NULL = "null";

    HashMap<String, Object> toHashMap();
    void fromHashMap(HashMap<String, Object> params) throws ParamException;
}
