package cn.caijiajia.channelcore.difference.fql.controller;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.constants.FqlConstants;
import cn.caijiajia.channelcore.difference.fql.entity.notify.FqlQueryCreditNotify;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditResponse;
import cn.caijiajia.channelcore.difference.fql.mapstruct.FqlExtendInfoReqMapping;
import cn.caijiajia.channelcore.difference.fql.processor.job.FqlFilePushJob;
import cn.caijiajia.channelcore.difference.fql.processor.rabbitmq.FqlCreditAssetResultRabbitMqHandler;
import cn.caijiajia.channelcore.difference.fql.processor.rabbitmq.FqlRepayResultRabbitMqHandler;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;
import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;

/**
 * <strong>业务主入口</strong>
 */
@Controller
@RequestMapping(value = "/api_fql")
public class FqlTestContoller extends BaseController {


    @Autowired
    private FqlCreditAssetResultRabbitMqHandler mqHandler;

    @Resource
    private CommonService commonService;
//    @Autowired
//    private FqlCreditSubmitServiceImpl fqlCreditSubmitService;

    /**
     * 模拟授信结果回调
     *
     * @param str
     */
    @PostMapping("/fqlCreditAssetResultRabbitMqHandlerTest")
    @ResponseBody
    public void fqlCreditAssetResultRabbitMqHandler(@RequestBody String str) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("channel", "FQL");

        CreditAssetResultRabbitMqRequest request = JSON.parseObject(str, CreditAssetResultRabbitMqRequest.class);
        mqHandler.handle(request);
    }

    /**
     * 模拟授信图片处理
     *
     * @param str
     */
    @PostMapping("/beforeCreditSubmit")
    @ResponseBody
    public void beforeCreditSubmit(@RequestBody String str) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("channel", "FQL");

        CreditApplyRequest request = JSON.parseObject(str, CreditApplyRequest.class);
//        fqlCreditSubmitService.beforeCreditSubmit(request);
    }

    @Autowired
    private FqlRepayResultRabbitMqHandler fqlRepayResultRabbitMqHandler;

    @PostMapping("/fqlRepayResultRabbitMqHandler")
    @ResponseBody
    public void fqlRepayResultRabbitMqHandler(@RequestBody RepayApplyResultMsg request) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME,FQL_ROUTENAME);
        fqlRepayResultRabbitMqHandler.handle(request);
    }

    /**
     * 模拟授信回调
     */
    @GetMapping("fqlCreditResultCllBack")
    public void fqlCreditResultCllBack(){
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("channel", "FQL");
        String str = "{\"availCreditQuota\":\"100000.00\",\"availCreditQuotaBranch\":10000000,\"creditQuota\":\"100000.00\",\"creditQuotaBranch\":10000000,\"creditQuotaState\":0,\"creditState\":1000,\"creditSuccessTime\":\"2023-04-07 17:57:10\",\"interestRate\":3499,\"openId\":\"7e6b4a0c1b5978f84a880cb7e8f92b8437aa9539\"}";
        FqlQueryCreditResponse fqlQueryCreditResponse = JSON.parseObject(str, FqlQueryCreditResponse.class);
        FqlQueryCreditNotify fqlQueryCreditNotify = FqlExtendInfoReqMapping.INSTANCE.toFqlQueryCreditNotify(fqlQueryCreditResponse);
        fqlQueryCreditNotify.setOpenId("7e6b4a0c1b5978f84a880cb7e8f92b8437aa9539");
        // 默认1-合作方新户（已与渠道确认）
        fqlQueryCreditNotify.setPartnerUserType(1);
        HttpReqContextLocal.getArgs().put(FqlConstants.BIZ_REQUEST_METHOD, "callback.notify.creditResultChange");
        commonService.egressPost(SystemConstant.FQL_ROUTENAME, "creditResultNotify", fqlQueryCreditNotify, null, null);
    }

    @Autowired
    private FqlFilePushJob fqlFilePushJob;

    @PostMapping(value = "/testJob")
    @ResponseBody
    public JobResult testJob(@RequestBody String data) {
        return fqlFilePushJob.execute(data);
    }
}
