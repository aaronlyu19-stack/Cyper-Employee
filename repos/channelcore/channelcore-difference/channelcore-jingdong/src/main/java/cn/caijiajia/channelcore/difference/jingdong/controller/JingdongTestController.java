package cn.caijiajia.channelcore.difference.jingdong.controller;

import cn.caijiajia.channelcore.difference.jingdong.absfactory.entity.AbsFactoryBaseResponse;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.job.AbsFactoryFilePushJob;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.service.AbsFactoryNotifyService;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.lend.JingdongLendSubmitConvert;
import cn.caijiajia.channelcore.difference.jingdong.processor.rabbitmq.JingdongCreditResultRabbitMqHandler;
import cn.caijiajia.channelcore.difference.jingdong.service.JingdongUserImageService;
import cn.caijiajia.channelcore.difference.jingdong.service.PublicKeyRefreshJdService;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;


@RestController
@RequestMapping("/test")
public class JingdongTestController {
    @Autowired
    private JingdongUserImageService jingdongUserImageService;
    @Autowired
    private PublicKeyRefreshJdService publicKeyRefreshJdService;

    @Autowired
    private JingdongLendSubmitConvert jingdongLendSubmitConvert;

    @RequestMapping(value = "/testImageSftp", method = RequestMethod.GET)
    public Object testImageSftp() {
        jingdongUserImageService.getUserImages("0dbe3f8d71614ce4be6e28076c5373d6", "20220708", "JDJQ");
        return "ok";
    }

    @RequestMapping(value = "/publicKeyRefreshJdService", method = RequestMethod.GET)
    public JobResult execute(String externalData) {
        publicKeyRefreshJdService.refreshPulicKey();
        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }

    @Autowired
    private JingdongCreditResultRabbitMqHandler jingdongCreditResultRabbitMqHandler;


    @PostMapping(value = "/jingdongCreditResultRabbitMqHandler")
    public void jingdongCreditResultRabbitMqHandler(@RequestBody String externalData){
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, "JDJQ");
        jingdongCreditResultRabbitMqHandler.handle(JSON.parseObject(externalData, CreditResultRabbitMqRequest.class));
    }

    @PostMapping(value = "/jingdongConvertorToRequest")
    public void jingdongConvertorToRequest(@RequestBody Object externalData){
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, "JDJQ");
        jingdongLendSubmitConvert.convertorToRequest(externalData);
    }



    @Autowired
    private AbsFactoryFilePushJob absbsFactoryFilePushJob;

    @PostMapping(value = "/testAbsFactoryFilePushJob")
    public JobResult testAbsFactoryFilePushJob(@RequestBody String externalData) {
        return absbsFactoryFilePushJob.execute(externalData);
    }
}
