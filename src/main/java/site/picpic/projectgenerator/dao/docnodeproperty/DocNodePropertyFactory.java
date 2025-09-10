package site.picpic.projectgenerator.dao.docnodeproperty;

import site.picpic.projectgenerator.dao.docnodecontent.DocNodeContent;
import site.picpic.projectgenerator.dao.docnodecontent.DocNodeImageContent;
import site.picpic.projectgenerator.dao.docnodecontent.DocNodeTextContent;
import site.picpic.projectgenerator.exception.ParamException;
import site.picpic.projectgenerator.exception.TypeNotExistException;

import java.util.HashMap;

public class DocNodePropertyFactory {
    public static DocNodeProperty getDocNodeProperty(HashMap<String, Object> params) throws TypeNotExistException, ParamException {
//        throw new TypeNotExistException();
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
            throw new TypeNotExistException("类型错误");
        }

        if (DocNodeProperty.PROPERTY_TYPE_NULL.equals(type)) {
            return null;
        }

        DocNodeProperty docNodeProperty = switch (type) {
            case DocNodeProperty.PROPERTY_TYPE_TEXT -> new TextDocNodeProperty();
            //case DocNodeProperty.PROPERTY_TYPE_IMAGE -> new ImageDocNodeProperty();
            default -> new BaseDocNodeProperty();
        };

        docNodeProperty.fromHashMap(params);
        return null;
    }
}
