package site.picpic.projectgenerator.controller;

import org.apache.poi.poifs.filesystem.Entry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import site.picpic.projectgenerator.controller.data.ParamData;
import site.picpic.projectgenerator.controller.data.ResultData;
import site.picpic.projectgenerator.dao.DocNode;
import site.picpic.projectgenerator.dao.User;
import site.picpic.projectgenerator.dao.UserTask;
import site.picpic.projectgenerator.dao.repository.mongo.UserRepository;
import site.picpic.projectgenerator.exception.ServiceException;
import site.picpic.projectgenerator.service.DocEditService;
import site.picpic.projectgenerator.service.UserService;
import site.picpic.projectgenerator.task.DebugTask;
import site.picpic.projectgenerator.task.PWASTaskManager;

import java.io.*;

//import org.apache.poi.hslf.usermodel.HSLFSlideShow;
//import org.apache.poi.hslf.extractor.*;
//import org.apache.poi.hslf.model.textproperties.*;
//import org.apache.poi.hslf.model.*;
//import org.apache.poi.hslf.usermodel.HSLFSlide;
//
//import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Controller
@ResponseBody
@RequestMapping("/node")
public class DocEditController {
    @Autowired
    DocEditService docEditService;

    @Autowired
    private UserService userService;

    @Autowired
    private PWASTaskManager taskManager;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/loadnode")
    public ResultData loadNode(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("nodeid")) {
            return ResultData.error("参数错误");
        }

        int nodeid;
        try {
            nodeid = (int) paramData.get("nodeid");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }

        HashMap<String, Object> nodeInfo = null;
        try {
            nodeInfo = docEditService.getNodeInfo(nodeid);
        } catch (ServiceException e) {
            return ResultData.error(e.getMessage());
        }

        return ResultData.ok("node", nodeInfo);
    }

    @PostMapping("/addnode")
    public ResultData addNode(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("fatherid")) {
            return ResultData.error("参数错误");
        }

        int fatherId;
        try {
            fatherId = (int) paramData.get("fatherid");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }

        int nodeId;
        try {
            nodeId = docEditService.addNode(fatherId);
        } catch (ServiceException e) {
            return ResultData.error(e.getMessage());
        }

        return ResultData.ok("nodeid", nodeId);
    }

    @PostMapping("/addblock")
    public ResultData addBlock(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("fatherid","blockType")) {
            return ResultData.error("参数错误");
        }

        int fatherId;
        String blockType;
        try {
            fatherId = (int) paramData.get("fatherid");
            blockType = (String) paramData.get("blockType");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }

        int nodeId;
        try {
            nodeId = docEditService.addBlock(fatherId,blockType);
        } catch (ServiceException e) {
            return ResultData.error(e.getMessage());
        }

        return ResultData.ok("nodeid", nodeId);
    }

    @PostMapping("/add-tag")
    public ResultData addTag(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("nodeid","tag")) {
            return ResultData.error("参数错误");
        }

        int nodeId;
        String tag;
        try {
            nodeId = (int) paramData.get("nodeid");
            tag = (String) paramData.get("tag");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }
        String result = docEditService.addTag(nodeId, tag);
        if ("ok".equals(result)) {
            return ResultData.ok();
        }
        return ResultData.error(result);
    }

    @PostMapping("/delete-tag")
    public ResultData deleteTag(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("nodeid","tag")) {
            return ResultData.error("参数错误");
        }

        int nodeId;
        String tag;
        try {
            nodeId = (int) paramData.get("nodeid");
            tag = (String) paramData.get("tag");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }
        String result = docEditService.deleteTag(nodeId, tag);
        if ("ok".equals(result)) {
            return ResultData.ok();
        }
        return ResultData.error(result);
    }

    @PostMapping("/delnode")
    public ResultData deleteNode(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("fatherid", "nodeidx")) {
            return ResultData.error("参数错误");
        }

        int fatherId, nodeIdx;
        try {
            fatherId = (int) paramData.get("fatherid");
            nodeIdx = (int) paramData.get("nodeidx");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }

        try {
            docEditService.delNode(fatherId, nodeIdx);
        } catch (ServiceException e) {
            return ResultData.error(e.getMessage());
        }

        return ResultData.ok();
    }

    @PostMapping("/savenode")
    public ResultData saveNode(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("rootNode")) {
            return ResultData.error("参数错误");
        }
        HashMap<String, Object> rootNode;
        try {
            rootNode = (HashMap<String, Object>) paramData.get("rootNode");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }

        try {
            docEditService.saveNode(rootNode);
        } catch (ServiceException e) {
            return ResultData.error(e.getMessage());
        }

        return ResultData.ok();
    }

    @PostMapping("/change-type")
    public ResultData changeType(@RequestBody ParamData paramData) {
        if (!paramData.checkKey( "nodeid","type")) {
            return ResultData.error("参数错误");
        }

        int nodeId;
        String type;
        try {
            nodeId = (int) paramData.get("nodeid");
            type = (String) paramData.get("type");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }

        String result = docEditService.changeType(nodeId,type);
        if ("ok".equals(result)) {
            return ResultData.ok();
        }
        return ResultData.error(result);
    }

    @PostMapping("/up")
    public ResultData upNode(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("fatherid", "nodeidx")) {
            return ResultData.error("参数错误");
        }

        int fatherId, nodeIdx;
        try {
            fatherId = (int) paramData.get("fatherid");
            nodeIdx = (int) paramData.get("nodeidx");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }

        String result = docEditService.upNode(fatherId, nodeIdx);
        if ("ok".equals(result)) {
            return ResultData.ok();
        }
        return ResultData.error(result);
    }

    @PostMapping("/down")
    public ResultData downNode(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("fatherid", "nodeidx")) {
            return ResultData.error("参数错误");
        }

        int fatherId, nodeIdx;
        try {
            fatherId = (int) paramData.get("fatherid");
            nodeIdx = (int) paramData.get("nodeidx");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }

        String result = docEditService.downNode(fatherId, nodeIdx);
        if ("ok".equals(result)) {
            return ResultData.ok();
        }
        return ResultData.error(result);
    }

    @PostMapping("/cut-paste")
    public ResultData cutPasteNode(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("fatherid", "nodeidx","pasteNodeid")) {
            return ResultData.error("参数错误");
        }

        int fatherId, nodeIdx, pasteNodeId;
        try {
            fatherId = (int) paramData.get("fatherid");
            nodeIdx = (int) paramData.get("nodeidx");
            pasteNodeId =(int) paramData.get("pasteNodeid");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }

        String result = docEditService.cutPasteNode(fatherId, nodeIdx, pasteNodeId);
        if ("ok".equals(result)) {
            return ResultData.ok();
        }
        return ResultData.error(result);
    }

    @PostMapping("/copy-paste")
    public ResultData copyPasteNode(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("fatherid", "nodeidx","pasteNodeid")) {
            return ResultData.error("参数错误");
        }

        int fatherId, nodeIdx, pasteNodeId;
        try {
            fatherId = (int) paramData.get("fatherid");
            nodeIdx = (int) paramData.get("nodeidx");
            pasteNodeId =(int) paramData.get("pasteNodeid");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }

        HashMap<String, Object> result = null;
        try {
            result = docEditService.copyPasteNode(fatherId, nodeIdx, pasteNodeId);
        } catch (ServiceException e) {
            return ResultData.error(e.getMessage());
        }

        return ResultData.ok("node",result);

    }


    @PostMapping("/upload-image")
    public ResultData uploadImage(@RequestParam(value = "nodeid") int nodeid, @RequestParam(value = "fileImage") MultipartFile fileImage) throws IOException, NoSuchAlgorithmException {

//        if (!paramData.checkKey("nodeid","fileImage")) {
//            return ResultData.error("参数错误");
//        }
//        int nodeid;
//        MultipartFile fileImage;
//        try {
//            nodeid = (int) paramData.get("nodeid");
//            fileImage = (MultipartFile) paramData.get("fileImage");
//        } catch (Exception e) {
//            return ResultData.error("参数转换错误");
//        }
        String result = docEditService.uploadImage(nodeid,fileImage);
        return ResultData.ok();

    }

    @PostMapping("/edit-text-content")
    public ResultData editTextContent(@RequestBody ParamData paramData){
        if (!paramData.checkKey( "nodeid","content")) {
            return ResultData.error("参数错误");
        }
        int nodeId;
        String content;
        try {
            nodeId = (int) paramData.get("nodeid");
            content = (String) paramData.get("content");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }
        String result = docEditService.editTextContent(nodeId, content);
        if ("ok".equals(result)) {
            return ResultData.ok();
        }
        return ResultData.error(result);

    }

    @PostMapping("/edit-text-property")
    public ResultData editTextProperty(@RequestBody ParamData paramData){
        if (!paramData.checkKey( "nodeid","deltaX","deltaY","fontSize","color")) {
            return ResultData.error("参数错误");
        }
        int nodeId;
        int deltaX, deltaY, fontSize;
        String color;
        try {
            nodeId = (int) paramData.get("nodeid");
            deltaX = (int) paramData.get("deltaX");
            deltaY = (int) paramData.get("deltaY");
            fontSize = (int) paramData.get("fontSize");
            color = (String) paramData.get("color");

        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }
        String result = docEditService.editTextProperty(nodeId, deltaX, deltaY, fontSize, color);
        if ("ok".equals(result)) {
            return ResultData.ok();
        }
        return ResultData.error(result);

    }

    @PostMapping("/add-table")
    public ResultData addTable(@RequestBody ParamData paramData){
        if (!paramData.checkKey( "nodeid","content")) {
            return ResultData.error("参数错误");
        }
        int nodeId;
        List<HashMap<String,String>> content;
        try {
            nodeId = (int) paramData.get("nodeid");
            //
            content = (List<HashMap<String,String>>) paramData.get("content");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }
        String result = docEditService.addTable(nodeId, content);
        if ("ok".equals(result)) {
            return ResultData.ok();
        }
        return ResultData.error(result);

    }


    @PostMapping("/get-content")
    public ResultData getBlock(@RequestBody ParamData paramData) {
        if (!paramData.checkKey( "nodeid")) {
            return ResultData.error("参数错误");
        }
        int nodeId;
        try {
            nodeId = (int) paramData.get("nodeid");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }

        HashMap<String, Object> result = docEditService.getContent(nodeId);
        if (result!=null) {
            return ResultData.ok("content",result);
        }
        return ResultData.error("content不存在");
    }

    @PostMapping("/search")
    public ResultData search(@RequestBody ParamData paramData) throws ServiceException {
        if (!paramData.checkKey( "keywords","level")) {
            return ResultData.error("参数错误");
        }
        ArrayList<String> keywords;
        int level;
        try {
            keywords = (ArrayList<String>) paramData.get("keywords");
            level = (int) paramData.get("level");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }
        HashMap<String, ArrayList<DocNode> > result = null;
        try {
            result = docEditService.search(keywords,level);
        } catch (ServiceException e) {
            return ResultData.error(e.getMessage());
        }
        return ResultData.ok("nodeInfo",result);
    }

    @PostMapping("/upload-pptx")
    public ResultData uploadPptx(@RequestParam("multipartFile") MultipartFile multipartFile) throws ServiceException, IOException {
        //SizeLimitExceededException

        if (multipartFile == null) {
            return ResultData.error("文件上传错误");
        }
        String filename = multipartFile.getOriginalFilename();
        String type = filename.substring(filename.lastIndexOf("."));

        if(".pptx".equals(type)){
            //System.out.println("文件类型是.pptx");
//            try {
//                docEditService.uploadPptx(multipartFile);
//            } catch (ServiceException | IOException e) {
//                return ResultData.error(e.getMessage());
//            }
            User user = userRepository.getUserById(0);
            int taskId = userService.addUserTask(0,multipartFile.getOriginalFilename());
            taskManager.registerTask(
                    new DebugTask(userRepository, docEditService, 0, taskId, multipartFile.getInputStream(), multipartFile.getOriginalFilename())
            );
        }
        else{
            return ResultData.error("文件类型错误");
        }
        return ResultData.ok();
    }

    @PostMapping("/change-to-md")
    public ResultData toMd(@RequestBody ParamData paramData) {
        if (!paramData.checkKey( "rootnodeid")) {
            return ResultData.error("参数错误");
        }
        int rootNodeId;
        try {
            rootNodeId = (int) paramData.get("rootnodeid");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }
        try {
            docEditService.toMd(rootNodeId);
        } catch (ServiceException e) {
            return ResultData.error(e.getMessage());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ResultData.ok();
    }
}
