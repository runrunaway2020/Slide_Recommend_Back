package site.picpic.projectgenerator.controller;

import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import site.picpic.projectgenerator.controller.data.ParamData;
import site.picpic.projectgenerator.controller.data.ResultData;
import site.picpic.projectgenerator.service.DebugService;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Controller
@Slf4j
@RequestMapping("/debug")
public class DebugController {
    @Autowired
    private DebugService debugService;
    @GetMapping("/hello")
    @ResponseBody
    public String hello() {
        return debugService.Hello();
    }

    @PostMapping("/json")
    @ResponseBody
    public ResultData testJson(@RequestBody ParamData paramData) {
        if (!paramData.checkKey("username", "password")) {
            return ResultData.error("参数错误");
        }
        String username;
        String password;
        try {
            username = (String) paramData.get("username");
            password = (String) paramData.get("password");
        } catch (Exception e) {
            return ResultData.error("参数转换错误:" + e.getMessage());
        }
        return ResultData.ok();
    }

    @PostMapping("/test-param")
    @ResponseBody
    public ResultData testParam(@RequestBody ParamData paramData) {
        final HashMap<Object, Object> data = paramData.getData();
        final String jsonString = new Gson().toJson(data);
        log.info(jsonString);

        return ResultData.ok("json", jsonString);
    }
}
