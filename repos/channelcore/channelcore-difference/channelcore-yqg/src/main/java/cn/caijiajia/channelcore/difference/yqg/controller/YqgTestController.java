package cn.caijiajia.channelcore.difference.yqg.controller;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.entity.notify.credit.YqgCreditImgRequest;
import cn.caijiajia.channelcore.difference.yqg.processor.rabbitmq.YqgRepayResultRabbitMqHandler;
import cn.caijiajia.channelcore.difference.yqg.service.credit.YqgResourceService;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;


/**
 * <strong>业务主入口</strong>
 *
 * @author shaowei.duan
 */
@Profile({"local", "sit", "dev"})
@Controller
@RequestMapping(value = "/test/api_yqg/gateway")
public class YqgTestController {

    @Autowired
    private YqgResourceService yqgResourceService;

    @RequestMapping(value = "imageDownload", method = RequestMethod.POST)
    @ResponseBody
    public Object imageDownload(@RequestBody YqgCreditImgRequest requestBody) {
        return yqgResourceService.conventPhoto(requestBody);
    }

    @Autowired
    private YqgRepayResultRabbitMqHandler yqgRepayResultRabbitMqHandler;

    @RequestMapping(value = "yqgRepayResultRabbitMqHandler", method = RequestMethod.POST)
    @ResponseBody
    public void yqgRepayResultRabbitMqHandler(@RequestBody String data) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemConstant.YQG_ROUTENAME);
        yqgRepayResultRabbitMqHandler.handle(JSON.parseObject(data, RepayApplyResultMsg.class));
    }

}
