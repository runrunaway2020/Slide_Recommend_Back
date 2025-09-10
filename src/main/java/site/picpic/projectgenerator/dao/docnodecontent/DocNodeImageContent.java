package site.picpic.projectgenerator.dao.docnodecontent;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import site.picpic.projectgenerator.dao.PwasConfig;
import site.picpic.projectgenerator.exception.ParamException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.HashMap;

/**
 * 图片节点内容
 */
@Data
public class DocNodeImageContent extends AbstractDocNodeContent {
    private PwasConfig pwasConfig;
    private String imageUrl;

    public DocNodeImageContent() {
        super(CONTENT_TYPE_IMAGE);
    }

    public DocNodeImageContent(String imageUrl) {
        super(CONTENT_TYPE_IMAGE);
        this.imageUrl = imageUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    @Override
    public boolean isEmpty() {
        return this.imageUrl==null || "".equals(this.imageUrl);
    }

    @Override
    public boolean canBeRootNode() {
        return false;
    }

    @Override
    public HashMap<String, Object> toHashMap() {
        HashMap<String, Object> hashMap = super.toHashMap();
        //hashMap.put("imageUrl", this.imageUrl);

        if(this.isEmpty()){
            hashMap.put("imageUrl",null);
            return hashMap;
        }

        String imgPath = pwasConfig.getBaseUrl() + pwasConfig.getImageBaseUrl() + this.imageUrl;
        File file = new File(imgPath);
        if(!file.exists()){
            hashMap.put("Error","File not found");
            return hashMap;
        }
        //返回图片的base64编码
        InputStream in = null;
        byte[] data = null;

        // 读取图片字节数组
        try {

            in = new FileInputStream(imgPath);
            data = new byte[in.available()];
            in.read(data);
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        // 对字节数组Base64编码
        Base64.Encoder encoder = Base64.getEncoder();
        // 返回Base64编码过的字节数组字符串
        String encodedText = encoder.encodeToString(data);
        hashMap.put("ImageBase64",encodedText);

        return hashMap;
    }

    @Override
    public void fromHashMap(HashMap<String, Object> params) throws ParamException {
        super.fromHashMap(params);
        if (!params.containsKey("imageUrl")) {
            throw new ParamException("Key: imageUrl 不存在");
        }

        try {
            this.imageUrl = (String) params.get("imageUrl");
        } catch (Exception e) {
            throw new ParamException("imageUrl 类型错误");
        }
    }
}
