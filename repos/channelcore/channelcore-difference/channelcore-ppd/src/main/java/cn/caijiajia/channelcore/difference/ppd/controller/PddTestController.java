package cn.caijiajia.channelcore.difference.ppd.controller;

import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq.PPdRepayResultRabbitMqHandler;
import cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq.PPdRepayengineResultRabbitMqHandler;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author wuxiaoxing
 * @date 2024/4/23 13:50
 */
@RestController
@RequestMapping("/test/ppd")
public class PddTestController {

    @Autowired
    private PPdRepayResultRabbitMqHandler pPdRepayResultRabbitMqHandler;

    @PostMapping(value = "/manualRepayResult")
    public void manualRepayResult(@RequestBody String param) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, PPdSystemConstant.RouteName_Code);
        pPdRepayResultRabbitMqHandler.handle(JSON.parseObject(param, RepayResultRabbitMqRequest.class));
    }

    @Autowired
    private PPdRepayengineResultRabbitMqHandler pPdRepayengineResultRabbitMqHandler;

    @PostMapping(value = "/deductRepayResult")
    public void deductRepayResult(@RequestBody String param) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, PPdSystemConstant.RouteName_Code);
        pPdRepayengineResultRabbitMqHandler.handle(JSON.parseObject(param, RepayApplyResultMsg.class));
    }
}
