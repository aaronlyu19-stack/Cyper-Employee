package cn.caijiajia.channelcore.difference.aqy.controller;
import java.util.Date;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.aqy.processor.job.AqyFilePushJob;
import cn.caijiajia.channelcore.difference.aqy.processor.rabbitmq.AqyCreditAssetResultRabbitMqHandler;
import cn.caijiajia.channelcore.difference.aqy.service.credit.AqyApplyNotifyServiceImpl;
import cn.caijiajia.channelcore.difference.aqy.service.credit.AqyUserImageService;
import cn.caijiajia.channelcore.difference.defaults.processor.job.UserApplySubmitJob;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.hutool.json.JSONUtil;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * <strong>业务主入口</strong>
 */
@Controller
@RequestMapping(value = "/api_aqy")
public class AqyTestContoller extends BaseController {

    @Autowired
    private AqyUserImageService aqyUserImageService;
    @Autowired
    private AqyCreditAssetResultRabbitMqHandler aqyCreditAssetResultRabbitMqHandler;
    @Autowired
    private UserApplySubmitJob userApplySubmitJob;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private AqyApplyNotifyServiceImpl aqyApplyNotifyService;

    /**
     * 图片下载
     *
     * @param url url
     * @return
     */
    @PostMapping("/test/openapi/v2/pic/trans")
    @ResponseBody
    public String picTrans(@RequestBody String url) {
        Map<String, ImageInfoReq> userImages = aqyUserImageService.getUserImages("112233445566",url, url, url);
        // 执行方法
        return JSONUtil.toJsonStr(userImages);
    }

    /**
     * 模拟-AC授信回调消息
     * @param request request
     */
    @PostMapping("/test/aqyCreditAssetResultRabbitMqHandler")
    public void aqyCreditAssetResultRabbitMqHandler(@RequestBody CreditAssetResultRabbitMqRequest request) {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());
        aqyCreditAssetResultRabbitMqHandler.handle(request);
    }

    /**
     * 模拟-触发bizflow
     * @param lawId lawId
     * @param lawId
     */
    @GetMapping("/test/callBack")
    public void callBack(@Param("lawId") String lawId) {
        Map<String, Object> facts = Maps.newHashMap();
        facts.put(BizFact.CREDIT_SUBMIT.getCode(), Indicator.Y.name());
        bizFlowExeService.callBackBizFlow(lawId, facts);
    }

    /**
     * 模拟-发起授信回调
     * @param uid uid
     * @param channel channel
     */
    @GetMapping("/test/creditApplyNotify")
    public void creditApplyNotify(@RequestParam String uid, @RequestParam String channel){
        UserApply userApply = new UserApply();
        userApply.setUid(uid);
        userApply.setChannel(channel);
        aqyApplyNotifyService.notify("S", new UserApiAccountOutBo(), userApply, new UserApplyLog());
    }


    @Autowired
    private AqyFilePushJob aqyFilePushJob;

    /**
     * 测试job
     * @param data data
     * @return JobResult
     */
    @PostMapping(value = "/testJob")
    @ResponseBody
    public JobResult testJob(@RequestBody String data) {
        return aqyFilePushJob.execute(data);
    }


}
