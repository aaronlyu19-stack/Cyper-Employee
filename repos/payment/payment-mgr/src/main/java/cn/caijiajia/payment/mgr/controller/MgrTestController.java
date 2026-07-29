package cn.caijiajia.payment.mgr.controller;


import cn.caijiajia.payment.mgr.consumer.BpmMgrConsumer;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class MgrTestController {

    @Autowired
    private BpmMgrConsumer bpmMgrConsumer;

    @PostMapping(value = "/mgr/testReceiveImportRuleBpmPassedNotice")
    public void testReceiveImportRuleBpmPassedNotice(@RequestBody JSONObject messageJSON) {
        bpmMgrConsumer.receiveImportRuleBpmPassedNotice(JSONObject.toJSONString(messageJSON));
    }


    @PostMapping(value = "/mgr/testReceiveImportRuleBpmRejectedNotice")
    public void testReceiveImportRuleBpmRejectedNotice(@RequestBody JSONObject messageJSON) {
        bpmMgrConsumer.receiveImportRuleBpmRejectedNotice(JSONObject.toJSONString(messageJSON));
    }
}
