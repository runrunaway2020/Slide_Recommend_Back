package site.picpic.projectgenerator.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.sl.usermodel.PaintStyle;
import org.apache.poi.xslf.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import site.picpic.projectgenerator.controller.data.ResultData;
import site.picpic.projectgenerator.dao.DocNode;
import site.picpic.projectgenerator.dao.User;
import site.picpic.projectgenerator.dao.docnodecontent.DocNodeContent;
import site.picpic.projectgenerator.dao.docnodecontent.DocNodeImageContent;
import site.picpic.projectgenerator.dao.docnodecontent.DocNodeTableContent;
import site.picpic.projectgenerator.dao.docnodecontent.DocNodeTextContent;
import site.picpic.projectgenerator.dao.docnodeproperty.DocNodeProperty;
import site.picpic.projectgenerator.dao.docnodeproperty.TextDocNodeProperty;
import site.picpic.projectgenerator.dao.repository.mongo.DocNodeRepository;
import site.picpic.projectgenerator.dao.repository.mongo.UserRepository;
import site.picpic.projectgenerator.exception.ServiceException;

import javax.print.Doc;
import java.awt.*;
import java.io.*;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.List;

@Slf4j
@Service
/**
 * 用于处理节点相关业务的服务类
 */
public class DocEditService {
    @Autowired
    private DocNodeRepository docNodeRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${pwas.baseurl}")
    public String BaseUrl;

    @Value("${pwas.imagebaseurl}")
    public String imageBaseUrl;

    @Value("${pwas.mdbaseurl}")
    public String mdBaseUrl;


    /**
     * 通过根节点 id 递归地获取其信息及其所有子节点信息
     * @param nodeId {@link DocEditService#getNodeInfo(int, HashSet)}
     * @return       {@link DocEditService#getNodeInfo(int, HashSet)}
     */
    public HashMap<String, Object> getNodeInfo(int nodeId) throws ServiceException {
        return getNodeInfo(nodeId, new HashSet<>());
    }

    /**
     * 通过根节点 id 递归地获取其信息及其所有子节点信息，并使用一个 set 来避免子节点依赖存在环的情况
     * @param nodeId 根节点 id
     * @param idSet 已经遍历过的节点 id 集合
     * @return { 序列化后的文档 }
     */
    public HashMap<String, Object> getNodeInfo(int nodeId, HashSet<Integer> idSet) throws ServiceException {
        if (idSet.contains(nodeId)) {
            throw new ServiceException("子节点存在环");
        }
        idSet.add(nodeId);

        DocNode docNodeById = docNodeRepository.getDocNodeById(nodeId);
        if (docNodeById == null) {
            throw new ServiceException("子节点 [ " + nodeId + " ] 不存在");
        }

        HashMap<String, Object> res = docNodeById.toHashMap();
        ArrayList<Integer> subBlockIds = (ArrayList<Integer>) res.get("subBlocks");
        ArrayList<HashMap<String, Object>> subBlocks = new ArrayList<HashMap<String, Object>>();

        for (Integer subNodeId : subBlockIds) {
            subBlocks.add(getNodeInfo(subNodeId, idSet));
        }

        res.put("subBlocks", subBlocks);

        return res;
    }

    /**
     * 给某个文档节点添加子节点
     * @param fatherNodeId 父节点 id
     * @return             新的子节点 id
     */
    public int addNode(int fatherNodeId) throws ServiceException {
        DocNode fatherNode = docNodeRepository.getDocNodeById(fatherNodeId);
        if (fatherNode == null) {
            throw new ServiceException("父节点不存在");
        }

        DocNode newDocNode = docNodeRepository.createNewDocNode("", null, null);

        fatherNode.addSubNode(newDocNode.getId());
        docNodeRepository.update(fatherNode);

        return newDocNode.getId();
    }

    /**
     * 添加子块
     * @param fatherNodeId 父节点 id
     * @param blockType 子块类型
     * @return
     */
    public int addBlock(int fatherNodeId, String blockType) throws ServiceException {
        DocNode fatherNode = docNodeRepository.getDocNodeById(fatherNodeId);
        if (fatherNode == null) {
            throw new ServiceException("父节点不存在");
        }
        DocNodeContent content = null;
        if(blockType.equals(DocNodeContent.CONTENT_TYPE_TEXT)){
            content = new DocNodeTextContent(null);
        }
        else if(blockType.equals(DocNodeContent.CONTENT_TYPE_IMAGE)){
            content = new DocNodeImageContent(null);
        }
        else if(blockType.equals(DocNodeContent.CONTENT_TYPE_TABLE)){
            content = new DocNodeTableContent(null);
        }

        DocNode newDocNode = docNodeRepository.createNewDocNode("", content, null);

        fatherNode.addSubNode(newDocNode.getId());
        docNodeRepository.update(fatherNode);

        return newDocNode.getId();
    }

    /**
     * 给节点增加标签
     * @param nodeId 节点 id
     * @param tag  标签
     */
    public String addTag(int nodeId, String tag) {
        DocNode Node = docNodeRepository.getDocNodeById(nodeId);
        if (Node == null) {
            return "节点不存在";
        }

       Node.addTag(tag);
        docNodeRepository.update(Node);

        return "ok";
    }

    /**
     * 节点删除某个标签
     * @param nodeId 节点 id
     * @param tag  要删除的标签
     */
    public String deleteTag(int nodeId, String tag) {
        DocNode Node = docNodeRepository.getDocNodeById(nodeId);
        if (Node == null) {
            return "节点不存在";
        }

        Node.deleteTag(tag);
        docNodeRepository.update(Node);

        return "ok";
    }

    /**
     * 删除某个子节点
     * @param fatherNodeId 父节点 id
     * @param delNodeIdx   子节点下标
     */
    public void delNode(int fatherNodeId, int delNodeIdx) throws ServiceException {
        DocNode fatherNode = docNodeRepository.getDocNodeById(fatherNodeId);
        if (fatherNode == null) {
            throw new ServiceException("父节点不存在");
        }

        if (delNodeIdx >= fatherNode.getSubBlocks().size()) {
            throw new ServiceException("子节点id越界");
        }

        fatherNode.deleteSubNode(delNodeIdx);
        docNodeRepository.update(fatherNode);
    }

    /**
     * 更改块的类型
     * @param NodeId 节点 id
     * @param Type  更改后的类型
     */
    public String changeType(int NodeId, String Type) {
        DocNode Node = docNodeRepository.getDocNodeById(NodeId);
        if (Node == null) {
            return "节点不存在";
        }

        String result = Node.changeNodeType(Type);
        docNodeRepository.update(Node);

        return result;
    }

    /**
     * 上移某个子节点
     * @param fatherNodeId 父节点 id
     * @param upNodeIdx   子节点下标
     */
    public String upNode(int fatherNodeId, int upNodeIdx) {
        DocNode fatherNode = docNodeRepository.getDocNodeById(fatherNodeId);
        if (fatherNode == null) {
            return "父节点不存在";
        }
        if (upNodeIdx >= fatherNode.getSubBlocks().size()) {
            return "子节点id越界";
        }
        if (upNodeIdx == 0) {
            return "第一个节点不能进行上移";
        }

        fatherNode.upSubNode(upNodeIdx);
        docNodeRepository.update(fatherNode);

        return "ok";
    }

    /**
     * 下移某个子节点
     * @param fatherNodeId 父节点 id
     * @param downNodeIdx   子节点下标
     */
    public String downNode(int fatherNodeId, int downNodeIdx) {
        DocNode fatherNode = docNodeRepository.getDocNodeById(fatherNodeId);
        if (fatherNode == null) {
            return "父节点不存在";
        }
        if (downNodeIdx >= fatherNode.getSubBlocks().size()) {
            return "子节点id越界";
        }
        if (downNodeIdx == fatherNode.getSubBlocks().size()-1) {
            return "最后一个节点不能进行下移";
        }

        fatherNode.downSubNode(downNodeIdx);
        docNodeRepository.update(fatherNode);

        return "ok";
    }

    /**
     * 剪切粘贴某个子节点
     * @param fatherNodeId 父节点 id
     * @param pasteNodeIdx   粘贴位置节点下标
     * @param pasteNodeId   被粘贴节点id
     */
    public String cutPasteNode(int fatherNodeId, int pasteNodeIdx, int pasteNodeId) {
        DocNode fatherNode = docNodeRepository.getDocNodeById(fatherNodeId);
        if (fatherNode == null) {
            return "父节点不存在";
        }
        if (pasteNodeIdx >= fatherNode.getSubBlocks().size()) {
            return "子节点id越界";
        }

        fatherNode.cutPasteSubNode(pasteNodeIdx,pasteNodeId);
        docNodeRepository.update(fatherNode);

        return "ok";
    }


    /**
     * 复制粘贴某个子节点
     * @param fatherNodeId 父节点 id
     * @param pasteNodeIdx   粘贴位置节点下标
     * @param pasteNodeId   被粘贴节点id
     * @return
     */
    public HashMap<String, Object> copyPasteNode(int fatherNodeId, int pasteNodeIdx, int pasteNodeId) throws ServiceException {

        DocNode fatherNode = docNodeRepository.getDocNodeById(fatherNodeId);
        if (fatherNode == null) {
            throw new ServiceException("父节点不存在");
        }
        if (pasteNodeIdx >= fatherNode.getSubBlocks().size()) {
            throw new ServiceException("子节点id越界");
        }
        DocNode pastedNode = docNodeRepository.getDocNodeById(pasteNodeId);
        if(pastedNode == null) {
            throw new ServiceException("被粘贴节点不存在");
        }
        DocNode newDocNode = docNodeRepository.createNewDocNode(pastedNode.getTitle(),pastedNode.getContent(),pastedNode.getProperties());
        newDocNode.setTags(pastedNode.getTags());

        if(pasteNodeIdx==-1)
            fatherNode.addSubNode(newDocNode.getId());
        else
            fatherNode.cutPasteSubNode(pasteNodeIdx,newDocNode.getId());
        docNodeRepository.update(newDocNode);

        for (Integer subNodeId : pastedNode.getSubBlocks()) {
            copyPasteNode(newDocNode.getId(),-1, subNodeId);
        }
        docNodeRepository.update(fatherNode);

        return this.getNodeInfo(newDocNode.getId());
    }


    /**
     * 递归地保存节点
     * @param rootNode 根节点及其子节点的 HashMap
     */
    public void saveNode(HashMap<String, Object> rootNode) throws ServiceException {
        DocNode root = new DocNode();
        ArrayList<HashMap<String, Object>> subNodes;
        try {
            subNodes = root.fromHashMap(rootNode);
            docNodeRepository.update(root);
        } catch (Exception e) {
            throw new ServiceException(e.getMessage());
        }

        for (HashMap<String, Object> subNode : subNodes) {
            saveNode(subNode);
        }
    }

    /**
     * 复制粘贴某个子节点
     * @param NodeId  节点id
     * @param fileImage 图片数据
     */

    public String uploadImage(int NodeId, MultipartFile fileImage) throws IOException, NoSuchAlgorithmException {

        DocNode Node = docNodeRepository.getDocNodeById(NodeId);
        if (Node == null) {
            return "节点不存在";
        }

        String imagePathRoot = BaseUrl+imageBaseUrl;
        File file = new File(imagePathRoot);

        if (!file.exists()) {
            file.mkdirs();
        }

//        //SHA256编码
//        MessageDigest md = MessageDigest.getInstance("SHA-256");
//        md.update(fileImage.getBytes());
//        byte[] digesta = md.digest();

        String fileName = fileImage.getOriginalFilename();
        String fileType = fileName.substring(fileName.lastIndexOf("."));
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String imageFilePath = imagePathRoot + uuid + fileType;
        fileImage.transferTo(new File(imageFilePath));

        DocNodeImageContent content = new DocNodeImageContent(uuid+fileType);
        Node.setContent(content);
        docNodeRepository.update(Node);

        return "ok" ;
    }

    /**
     * 编辑文本节点的content
     * @param nodeId 节点 id
     * @param content  修改后的content
     */
    public String editTextContent(int nodeId, String content) {
        DocNode Node = docNodeRepository.getDocNodeById(nodeId);
        if (Node == null) {
            return "节点不存在";
        }

        DocNodeTextContent textContent = new DocNodeTextContent(content);
        Node.setContent(textContent);
        docNodeRepository.update(Node);

        return "ok";
    }

    /**
     * 编辑文本节点的property
     * @param nodeId 节点 id
     */
    public String editTextProperty(int nodeId, int deltaX, int deltaY, int fontSize, String color) {
        DocNode Node = docNodeRepository.getDocNodeById(nodeId);
        if (Node == null) {
            return "节点不存在";
        }

        TextDocNodeProperty textProperty = new TextDocNodeProperty(deltaX, deltaY, fontSize, color);
        Node.setProperties(textProperty);
        docNodeRepository.update(Node);

        return "ok";
    }

    /**
     * 增加表格节点的content
     * @param nodeId 节点 id
     * @param content  表格 List<HashMap<String, String>>
     */
    public String addTable(int nodeId, List<HashMap<String, String>> content) {
        DocNode Node = docNodeRepository.getDocNodeById(nodeId);
        if (Node == null) {
            return "节点不存在";
        }

        DocNodeTableContent tableContent = new DocNodeTableContent(content);
        Node.setContent(tableContent);
        docNodeRepository.update(Node);

        return "ok";
    }


    /**
     * 展示块
     * @param NodeId  节点id
     * @return 对于text返回节点content的HashMap,对于Image返回图片的base64编码
     */
    public HashMap<String, Object> getContent(int NodeId) {
        DocNode Node = docNodeRepository.getDocNodeById(NodeId);
        if (Node == null) {
            return null;
        }
        HashMap<String, Object> result = new HashMap<>();
        if(Node.getContent() == null){
            return null;
        }
        if(Node.getContent().getNodeType().equals(DocNodeContent.CONTENT_TYPE_TEXT)){
            result = Node.getContent().toHashMap();
        }

        else if(Node.getNodeType().equals(DocNodeContent.CONTENT_TYPE_IMAGE)){
            result.put("type",DocNodeContent.CONTENT_TYPE_IMAGE);

            InputStream in = null;
            byte[] data = null;

            String imgPath = BaseUrl + imageBaseUrl + ((DocNodeImageContent)Node.getContent()).getImageUrl();
            File file = new File(imgPath);
            if(!file.exists()){
                result.put("Error","File not found");
                return result;
            }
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
            result.put("ImageBase64",encodedText);

        }

        return result;
    }

    /**
     * 搜索所有包含关键词的节点
     * @param keywords 关键词数组
     * @param level level层内的子节点被选择后，父节点也被加入候选队列
     * @return 所有包含关键词的节点信息。按照tag分类
     */
    public HashMap<String, ArrayList<DocNode>> search(ArrayList<String> keywords, int level) throws ServiceException {
        HashMap<String, ArrayList<DocNode>> result = new HashMap<String, ArrayList<DocNode>>();
        HashSet<String> tags = new HashSet<>();
        User user = userRepository.getUserById(0);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        for(Integer rootNode : user.getRootNodes()){
            searchNode(keywords, rootNode, result, tags, level, false);
        }
        return result;
    }

    /**
     * 通过关键字搜索节点
     * @param kws             关键词列表
     * @param rootNodeId      当前节点的Id
     * @param result          搜索结果 {tag: [DocNode]}
     * @param fatherTags      存储所有父节点的tag
     * @param maxLevel        maxLevel 层内的子节点被选择后，父节点也被加入候选队列
     * @param fatherSeleced   父节点是否被选择
     * @return                最近被选择子节点的层数
     */
    public int searchNode(ArrayList<String> kws, int rootNodeId, HashMap<String, ArrayList<DocNode>> result, HashSet<String> fatherTags, int maxLevel, boolean fatherSeleced) throws ServiceException {
        DocNode rootNode = docNodeRepository.getDocNodeById(rootNodeId);

        // 最近被选择子节点的层数
        int selectedLevel = maxLevel + 1;

        if(rootNode == null){
            //throw new ServiceException("节点不存在");
            return selectedLevel;
        }

        // 维护 tags
        HashSet<String> tags = new HashSet<>(fatherTags);
        tags.addAll(rootNode.getTags());

        //如果父节点已经被选择
        if(fatherSeleced == true){
            for (String tag : tags) {
                if (!result.containsKey(tag)) {
                    result.put(tag, new ArrayList<>());
                }
                result.get(tag).add(rootNode);
            }
            selectedLevel = 0;
        }
        else{// 如果自己包含关键字
            for (String kw : kws) {
                if (rootNode.containsKey(kw)) {
                    fatherSeleced = true;
                    for (String tag : tags) {
                        if (!result.containsKey(tag)) {
                            result.put(tag, new ArrayList<>());
                        }
                        result.get(tag).add(rootNode);
                    }
                    selectedLevel = 0;
                    break;
                }
            }
        }

        // 搜索子节点
        for (int subNodeId : rootNode.getSubBlocks()) {
            int subSelectedLevel = searchNode(kws, subNodeId, result, tags, maxLevel, fatherSeleced) + 1;
            selectedLevel = Math.min(subSelectedLevel, selectedLevel);
        }

        // 一定范围内的子节点包含关键字
        if (selectedLevel > 0 && selectedLevel < maxLevel) {
            for (String tag : tags) {
                if (!result.containsKey(tag)) {
                    result.put(tag, new ArrayList<>());
                }
                result.get(tag).add(rootNode);
            }
        }

        return selectedLevel;
    }

    /**
     * pptx转node
     * @param multipartFile 上传的.pptx文件
     */
    public void uploadPptx(InputStream multipartFile, String filename) throws ServiceException, IOException {

        XMLSlideShow xss = new XMLSlideShow(multipartFile);

        List<XSLFSlide> xslfSlideList = xss.getSlides();

        int userId = 0;
        //新建rootNode
        User user = userRepository.getUserById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        DocNode pptx = docNodeRepository.createNewDocNode(filename, null, null);
        user.getRootNodes().add(pptx.getId());
        userRepository.update(user);

        int nodeId = pptx.getId();
        for (XSLFSlide xslfSlide : xslfSlideList) {
            DocNode slide = docNodeRepository.createNewDocNode("", null, null);

            List<XSLFShape> xslfShapeList = xslfSlide.getShapes();
            for (XSLFShape xslfShape : xslfShapeList){
                DocNodeContent content = null;
                DocNodeProperty property = null;
                //TEXT
                if (xslfShape instanceof XSLFTextShape){
                    XSLFTextShape textShape = (XSLFTextShape) xslfShape;
                    if(textShape.getText() == null || "".equals(textShape.getText()))
                            continue;
                    content = new DocNodeTextContent(textShape.getText());
                    XSLFTextParagraph tp = textShape.getTextParagraphs().get(0);
                    XSLFTextRun rt = tp.getTextRuns().get(0);
                    //rt.setFontColor(new Color(0,0,0));
                    try{
                        //Color c = (Color) rt.getFontColor();

                        PaintStyle fontColor = rt.getFontColor();
                        //Color color = ((PaintStyle.SolidPaint) fontColor).getSolidColor().getColor();
                        String colorString = Integer.toHexString(((PaintStyle.SolidPaint) fontColor).getSolidColor().getColor().getRGB() & 0xffffff);
                        log.info(colorString);



                    }catch (Exception e){
                        log.error(e.getMessage());
                    }

                    //Color c = rt.getFontColor().solidColor.color;
                    property = new TextDocNodeProperty((int)textShape.getAnchor().getX(),(int)textShape.getAnchor().getY(), rt.getFontSize().intValue(), rt.getFontColor().toString());
                }
                //PICTURE
                else if(xslfShape instanceof XSLFPictureShape){
                    XSLFPictureShape pictureShape = (XSLFPictureShape) xslfShape;
                    byte[] data = pictureShape.getPictureData().getData();
                    String imageUrl = UUID.randomUUID().toString() + "." + pictureShape.getPictureData().getType();
                    String imagePathRoot = BaseUrl + mdBaseUrl + imageBaseUrl;
                    File file = new File(imagePathRoot);
                    if (!file.exists()) {
                        file.mkdirs();
                    }
                    FileOutputStream out = new FileOutputStream(imagePathRoot + imageUrl);
                    out.write(data);
                    out.close();
                    content = new DocNodeImageContent(imageUrl);
                }
                else{
                    continue;
                }
                DocNode shape = docNodeRepository.createNewDocNode("", content, property);
                docNodeRepository.update(shape);
                slide.addSubNode(shape.getId());
                docNodeRepository.update(slide);
            }
            pptx.addSubNode(slide.getId());
            docNodeRepository.update(pptx);
        }
        return ;
    }

    /**
     * 节点转md文件
     * @param rootNodeId 被转化的根节点id
     */
    public void toMd(int rootNodeId) throws ServiceException, IOException {
        DocNode rootNode = docNodeRepository.getDocNodeById(rootNodeId);
        if(rootNode == null){
            throw new ServiceException("节点不存在");
        }
        String mdPathRoot = BaseUrl + mdBaseUrl;
        File file = new File(mdPathRoot);
        if (!file.exists()) {
            file.mkdirs();
        }
        String fileName = rootNode.getTitle();
        String name = fileName.substring(0,fileName.lastIndexOf("."));
        String mdFilePath = mdPathRoot + name + ".md";
        File mdFile = new File(mdFilePath);
        if (!mdFile.exists()) {
            mdFile.createNewFile();
        }
        FileWriter fileWriter = new FileWriter(mdFile.getAbsoluteFile());
        BufferedWriter bw = new BufferedWriter(fileWriter);

        for (int slipeNodeId : rootNode.getSubBlocks()){
            DocNode slipeNode = docNodeRepository.getDocNodeById(slipeNodeId);
            for(int shapeNodeId : slipeNode.getSubBlocks()){
                DocNode shapeNode = docNodeRepository.getDocNodeById(shapeNodeId);
                if(shapeNode.getContent().getNodeType().equals(DocNodeContent.CONTENT_TYPE_TEXT)){
                    bw.write(((DocNodeTextContent)shapeNode.getContent()).getContent());
                }

                else if(shapeNode.getNodeType().equals(DocNodeContent.CONTENT_TYPE_IMAGE)){
                    String imgPath = imageBaseUrl + ((DocNodeImageContent)shapeNode.getContent()).getImageUrl();
                    bw.newLine();
                    bw.write("!["+"picture"+"]("+imgPath+")");
                    bw.newLine();
                }
            }
            bw.newLine();
            bw.newLine();
            bw.write("---");
            bw.newLine();
        }
        bw.close();
        fileWriter.close();

        return;
    }
}
