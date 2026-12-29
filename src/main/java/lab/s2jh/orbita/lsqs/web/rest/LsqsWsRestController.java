package lab.s2jh.orbita.lsqs.web.rest;

import com.alibaba.fastjson.JSONObject;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.lsqs.ws.LsqsWebSocket;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("lsqsws")
public class LsqsWsRestController {

    @Autowired
    private LsqsWebSocket lsqsWebSocket;

    @PostMapping("{key}")
    public OperationResult post(@RequestParam String message, @PathVariable String key) {
        Map<String, String> map = new HashMap<>();
        map.put("key", key);
        map.put("msg", message);
        lsqsWebSocket.sendMsg(JSONObject.toJSONString(map));
        return OperationResult.buildSuccessResult("指令发送成功");
    }

}
