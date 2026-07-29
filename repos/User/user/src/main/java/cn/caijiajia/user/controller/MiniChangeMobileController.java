package cn.caijiajia.user.controller;

import cn.caijiajia.user.consumer.MsgQueueConsumer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/mini")
public class MiniChangeMobileController {

    @Autowired
    private MsgQueueConsumer msgQueueConsumer;

    @PostMapping("/ChangeMobile")
    public void miniChangeMobile(@RequestBody Map<String,Object> miniChangeMobileInfo){
        msgQueueConsumer.changeMobile(miniChangeMobileInfo);
    }


}
