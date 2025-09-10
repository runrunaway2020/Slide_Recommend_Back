package site.picpic.projectgenerator.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import site.picpic.projectgenerator.controller.data.ParamData;
import site.picpic.projectgenerator.controller.data.ResultData;
import site.picpic.projectgenerator.exception.ServiceException;
import site.picpic.projectgenerator.service.UserService;

import java.util.ArrayList;
import java.util.HashMap;

@Controller
@ResponseBody
@RequestMapping("/user")
@Slf4j
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/get-root-nodes")
    public ResultData getRootNodes(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("userid")) {
            return ResultData.error("参数错误");
        }

        int userId;
        try {
            userId = (int) paramData.get("userid");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }

        ArrayList<HashMap<String, Object>> rootNodesByUserId = null;
        try {
            rootNodesByUserId = userService.getRootNodesByUserId(userId);
        } catch (ServiceException e) {
            return ResultData.error(e.getMessage());
        }

        return ResultData.ok("nodes", rootNodesByUserId);
    }

    @PostMapping("/add-root-node")
    public ResultData addRootNode(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("userid")) {
            log.error(paramData.toString());
            return ResultData.error("参数错误");
        }

        int userId;
        try {
            userId = (int) paramData.get("userid");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }
        int nodeId;
        try {
            nodeId = userService.addRootNode(userId);
        } catch (ServiceException e) {
            return ResultData.error(e.getMessage());
        }

        return ResultData.ok("nodeid", nodeId);
    }

    @PostMapping("/del-root-node")
    public ResultData delRootNode(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("userid", "nodeid")) {
            return ResultData.error("参数错误");
        }

        int userId, nodeid;
        try {
            userId = (int) paramData.get("userid");
            nodeid = (int) paramData.get("nodeid");
        } catch (Exception e) {
            return ResultData.error("参数转换错误");
        }

        try {
            userService.delRootNode(userId, nodeid);
        } catch (ServiceException e) {
            return ResultData.error(e.getMessage());
        }

        return ResultData.ok();
    }
}
