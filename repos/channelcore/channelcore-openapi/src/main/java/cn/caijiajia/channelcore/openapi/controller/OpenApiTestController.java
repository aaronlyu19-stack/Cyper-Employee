package cn.caijiajia.channelcore.openapi.controller;

import cn.caijiajia.channelcore.config.service.job.FilePushJob;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.EquityOrderStatusChangeRequest;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmChangeType;
import cn.caijiajia.channelcore.openapi.file.CommonFilePushJob;
import cn.caijiajia.channelcore.openapi.job.dxm.*;
import cn.caijiajia.channelcore.openapi.job.htjr.HtjrFilePushJob;
import cn.caijiajia.channelcore.openapi.job.ksjq.KsjqFilePushJob;
import cn.caijiajia.channelcore.openapi.job.ksqb.KsqbFilePushJob;
import cn.caijiajia.channelcore.openapi.job.msxf.MsxfFilePushJob;
import cn.caijiajia.channelcore.openapi.job.msxf.MsxjSignatureFilePushJob;
import cn.caijiajia.channelcore.openapi.mq.dxm.DxmCreditAssetResultRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.dxm.DxmEquityChangeRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.hello.HelloCreditAssetResultRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.hello.HelloQuotaChangeRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.hello.HelloRepayResultRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.htjr.HtjrCreditAssetResultRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.htjr.HtjrRepayResultRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.ksqb.KsqbRepayResultRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.lxj.LxjEquityChangeRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.msxj.MsxjQuotaChangeRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.msxj.MsxjRepayResultRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.nwd.NwdEquityChangeRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.xykd.XykdEquityChangeRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.nwd.NwdRepayResultRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.xykd.XykdRepayResultRabbitMqHandler;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmRepayPlanListChangeNotifyService;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;

/**
 * 通用测试controller
 *
 * @author wangtaotao
 */
@RestController
@RequestMapping("/test/config")
public class OpenApiTestController {

    @Autowired
    private List<ICreditSubmitService> creditSubmitServices;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private RestFulServiceContext restFulServiceContext;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private IRepayBasicService repayBasicService;
    @Autowired
    private FilePushJob filePushJob;
    @Autowired
    private CommonFilePushJob commonFilePushJob;
    @Autowired
    private MsxfFilePushJob msxfFilePushJob;
    @Autowired
    private HtjrFilePushJob htjrFilePushJob;

    @PostMapping(value = "/testJob")
    @ResponseBody
    public JobResult testJob(@RequestBody String data) {
        return filePushJob.execute(data);
    }

    @PostMapping(value = "/creditSubmit")
    public void creditSubmit(@RequestParam("applyNo") String applyNo, @RequestParam("channel") String channel) {
        if (CollectionUtils.isNotEmpty(creditSubmitServices)) {
            final ICreditSubmitService creditSubmitService = creditSubmitServices.stream().filter(service -> service.getCreditChannel().equals(channel))
                    .findFirst().orElse(null);
            if (creditSubmitService != null) {
                UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyNo, channel);
                if (userApplyLog != null) {
                    HttpReqContextLocal.creation();
                    HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, channel);
                    final String applyInfo = userApplyLog.getApplyInfo();
                    final CreditApplyRequest creditApplyRequest = JSON.parseObject(applyInfo, CreditApplyRequest.class);
                    creditApplyRequest.setUid(userApplyLog.getUid());
                    creditSubmitService.beforeCreditSubmit(creditApplyRequest);
                }
            }
        }
    }

    @PostMapping(value = "/creditApplyNotify")
    public void creditApplyNotify(@RequestParam("applyNo") String applyNo, @RequestParam("channel") String channel) {
        ICreditApplyNotifyService creditApplyNotifyService = (ICreditApplyNotifyService) restFulServiceContext.fetchRestFulService(channel, RestFulServices.CREDIT_APPLY_NOTIFY.getServiceId());
        if (creditApplyNotifyService != null) {
            UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyNo, channel);
            UserApply ua = userApplyWrapMapper.getUserApply(userApplyLog.getUid(), channel);
            creditApplyNotifyService.notify("ACCEPT", new UserApiAccountOutBo(), ua, userApplyLog);
        }
    }

    @Autowired
    private XykdRepayResultRabbitMqHandler xykdRepayResultRabbitMqHandler;
    @Autowired
    private XykdEquityChangeRabbitMqHandler xykdEquityChangeRabbitMqHandler;

    @Autowired
    private DxmCreditAssetResultRabbitMqHandler dxmCreditAssetResultRabbitMqHandler;
    @Autowired
    private DxmFilePushJob dxmFilePushJob;
    @Autowired
    private DxmSignatureFilePushJob dxmSignatureFilePushJob;
    @Autowired
    private DxmRepayPlanListChangeNotifyService dxmRepayPlanListChangeNotifyService;
    @Autowired
    private ILendBasicService lendBasicService;
    @Autowired
    private List<IRepayResultService> repayResultServiceList;
    @Autowired
    private List<ILendResultService> lendResultServiceList;
    @Autowired
    @Qualifier("RabbitHandler_KSQBchannelcore.queue.repayengine.repayResult")
    private KsqbRepayResultRabbitMqHandler ksqbRepayResultRabbitMqHandler;
    @Autowired
    private MsxjRepayResultRabbitMqHandler msxjRepayResultRabbitMqHandler;
    @Autowired
    private MsxjQuotaChangeRabbitMqHandler msxjQuotaChangeRabbitMqHandler;
    @Autowired
    private HtjrRepayResultRabbitMqHandler htjrRepayResultRabbitMqHandler;
    @Autowired
    private HtjrCreditAssetResultRabbitMqHandler htjrCreditAssetResultRabbitMqHandler;
    @Autowired
    private HelloCreditAssetResultRabbitMqHandler helloCreditAssetResultRabbitMqHandler;
    @Autowired
    private HelloRepayResultRabbitMqHandler helloRepayResultRabbitMqHandler;
    @Autowired
    private HelloQuotaChangeRabbitMqHandler helloQuotaChangeRabbitMqHandler;
    @Autowired
    private NwdEquityChangeRabbitMqHandler nwdEquityChangeRabbitMqHandler;
    @Autowired
    private DxmEquityChangeRabbitMqHandler dxmEquityChangeRabbitMqHandler;
    @Autowired
    private NwdRepayResultRabbitMqHandler nwdRepayResultRabbitMqHandler;
    @Autowired
    private LxjEquityChangeRabbitMqHandler lxjEquityChangeRabbitMqHandler;

    @RequestMapping(value = "/messageHandle", method = RequestMethod.POST)
    @ResponseBody
    public void messageHandle(@RequestBody String data) {
        JSONObject jsonObject = JSON.parseObject(data);
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, jsonObject.getString("channel"));
        if ("xykdEquityChangeRabbitMqHandler".equals(jsonObject.getString("handler"))) {
            xykdEquityChangeRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), EquityOrderStatusChangeRequest.class));
        } else if ("xykdRepayResultRabbitMqHandler".equals(jsonObject.getString("handler"))) {
            xykdRepayResultRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), RepayApplyResultMsg.class));
        } else if ("dxmCreditAssetResultRabbitMqHandler".equals(jsonObject.getString("handler"))) {
            dxmCreditAssetResultRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), CreditAssetResultRabbitMqRequest.class));
        } else if ("ksqbRepayResultRabbitMqHandler".equals(jsonObject.getString("handler"))) {
            ksqbRepayResultRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), RepayApplyResultMsg.class));
        }else if ("msxjRepayResultRabbitMqHandler".equals(jsonObject.getString("handler"))) {
            msxjRepayResultRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), RepayApplyResultMsg.class));
        }else if("msxjQuotaChangeRabbitMqHandler".equals(jsonObject.getString("handler"))){
            msxjQuotaChangeRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), AvailableQuotaChangeRabbitMqRequest.class));
        }else if("htjrCreditAssetResultRabbitMqHandler".equals(jsonObject.getString("handler"))){
            htjrCreditAssetResultRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), CreditAssetResultRabbitMqRequest.class));
        }else if("htjrRepayResultRabbitMqHandler".equals(jsonObject.getString("handler"))){
            htjrRepayResultRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), RepayApplyResultMsg.class));
        }else if("helloCreditAssetResultRabbitMqHandler".equals(jsonObject.getString("handler"))){
            helloCreditAssetResultRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), CreditAssetResultRabbitMqRequest.class));
        }else if("helloRepayResultRabbitMqHandler".equals(jsonObject.getString("handler"))){
            helloRepayResultRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), RepayApplyResultMsg.class));
        } else if("nwdRepayResultRabbitMqHandler".equals(jsonObject.getString("handler"))){
            nwdRepayResultRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), RepayApplyResultMsg.class));
        } else if("helloQuotaChangeRabbitMqHandler".equals(jsonObject.getString("handler"))){
            helloQuotaChangeRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), AvailableQuotaChangeRabbitMqRequest.class));
        } else if("dxmFilePushJob".equals(jsonObject.getString("handler"))) {
            dxmFilePushJob.execute(jsonObject.getString("data"));
        } else if ("nwdEquityChangeRabbitMqHandler".equals(jsonObject.getString("handler"))) {
            nwdEquityChangeRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), EquityOrderStatusChangeRequest.class));
        }else if("dxmEquityChangeRabbitMqHandler".equals(jsonObject.getString("handler"))){
            dxmEquityChangeRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), EquityOrderStatusChangeRequest.class));
        } else if("lxjEquityChangeRabbitMqHandler".equals(jsonObject.getString("handler"))){
            lxjEquityChangeRabbitMqHandler.handle(JSON.parseObject(jsonObject.getString("data"), EquityOrderStatusChangeRequest.class));
        }
    }

    @RequestMapping(value = "/dxmfilePush", method = RequestMethod.POST)
    @ResponseBody
    public void filePush(@RequestBody String data) {
        dxmFilePushJob.execute(data);
    }

    @Autowired
    private KsqbFilePushJob ksqbFilePushJob;

    @Autowired
    private KsjqFilePushJob ksjqFilePushJob;

    @RequestMapping(value = "/ksqbFilePush", method = RequestMethod.POST)
    @ResponseBody
    public void ksqbFilePush(@RequestBody String data) {
        ksqbFilePushJob.execute(data);
    }

    @RequestMapping(value = "/ksjqFilePush", method = RequestMethod.POST)
    @ResponseBody
    public void ksjqFilePush(@RequestBody String data) {
        ksjqFilePushJob.execute(data);
    }

    @RequestMapping(value = "/dxmSignatureFilePush", method = RequestMethod.POST)
    @ResponseBody
    public void DxmSignatureFilePushJob(@RequestBody String data) {
        dxmSignatureFilePushJob.execute(data);
    }

    @Autowired
    private MsxjSignatureFilePushJob msxjSignatureFilePushJob;

    /**
     * 签章文件推送
     * @param data
     */
    @RequestMapping(value = "/msxjSignatureFilePush", method = RequestMethod.POST)
    @ResponseBody
    public void msxjSignatureFilePushJob(@RequestBody String data) {
        msxjSignatureFilePushJob.execute(data);
    }

    @RequestMapping(value = "/repayPlanListChangeNotify", method = RequestMethod.POST)
    @ResponseBody
    public void repayPlanListChangeNotify(@RequestParam("channel") String channel, @RequestParam("serial") String serial) {
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(serial, channel);
        dxmRepayPlanListChangeNotifyService.repayPlanListChangeNotify(lendOrder, DxmChangeType.ACCOUNT_FIX);
    }

    @RequestMapping(value = "/commonFilePushJobTest", method = RequestMethod.POST)
    public JobResult commonFilePushJobTest(@RequestBody String externalData) {
        return commonFilePushJob.execute(externalData);
    }

    @PostMapping(value = "/repayResultNotify")
    public void repayResultNotify(@RequestParam("repaySerial") String repaySerial, @RequestParam("channel") String channel) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, channel);
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(repaySerial, channel);
        if (Objects.isNull(repayOrder)) {
            return;
        }
        for (int i = 0; (repayResultServiceList != null
                && i < repayResultServiceList.size()); i++) {
            if (channel.equals(repayResultServiceList.get(i).getCreditChannel())) {
                repayResultServiceList.get(i).repayResultNotify(repayOrder);
            }
        }
    }

    /**
     * 处理借阅结果通知的接口方法。
     * 该方法用于接收来自特定渠道的借阅结果通知，并根据渠道信息分发通知到相应的借阅结果处理服务。
     *
     * @param lendSerial 借阅序列号，用于标识具体的借阅操作。
     * @param channel 通知渠道，用于确定通知的处理服务。
     */
    @PostMapping(value = "/lendResultNotify")
    public void lendResultNotify(@RequestParam("lendSerial") String lendSerial, @RequestParam("channel") String channel) {
        // 初始化Http请求上下文，用于存储和传递请求相关的数据。
        HttpReqContextLocal.creation();
        // 将通知渠道信息存储到Http请求上下文中，供后续处理使用。
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, channel);

        // 遍历借阅结果处理服务列表，寻找与当前通知渠道匹配的服务。
        for (int i = 0; (lendResultServiceList != null
                && i < lendResultServiceList.size()); i++) {
            // 如果当前服务的渠道与通知渠道匹配，则调用该服务的处理方法。
            if (channel.equals(lendResultServiceList.get(i).getCreditChannel())) {
                lendResultServiceList.get(i).lendAuditResultNotify(lendSerial, channel);
            }
        }
    }

    @Resource
    private ICreditResultService creditResultService;

    /**
     * 更新外部风险代码。
     *
     * 通过此接口，可以为指定的用户更新其外部风险代码。这可能用于在系统中同步外部风险评估平台的风险代码，
     * 以便于对用户进行相应的风险管控。
     *
     * @param uid 用户唯一标识。此标识用于确定要更新风险代码的用户。
     * @param id 风险代码ID。此ID用于确定要更新的具体风险代码。
     */
    @PostMapping(value = "/updateOuterRiskCode")
    public void updateOuterRiskCode(@RequestParam("uid") String uid, @RequestParam("id") Long id) {
        creditResultService.updateOuterRiskCode(uid, id);
    }

    @Autowired
    private DxmOfflineAccessFileJob dxmOfflineAccessJob;

    @PostMapping(value = "/dxmOfflineAccessJob")
    public void dxmOfflineAccessJob(@RequestBody String externalData) {
        dxmOfflineAccessJob.execute(externalData);
    }

    @Autowired
    private DxmRepayResultNotifyJob dxmRepayResultNotifyJob;

    @PostMapping(value = "/dxmRepayResultNotify")
    public void dxmRepayResultNotifyJob(@RequestBody String externalData) {
        dxmRepayResultNotifyJob.execute(externalData);
    }

    /**
     * 马消文件推送
     * @param data
     */
    @RequestMapping(value = "/msxfFilePush", method = RequestMethod.POST)
    @ResponseBody
    public void msxfFilePush(@RequestBody String data) {
        msxfFilePushJob.execute(data);
    }

    /**
     * OPPO文件推送
     * @param data 请求参数
     */
    @RequestMapping(value = "/htjrFilePushJob", method = RequestMethod.POST)
    @ResponseBody
    public void htjrFilePushJob(@RequestBody String data) {
        htjrFilePushJob.execute(data);
    }

    @Autowired
    private DxmLendResultNotifyJob dxmLendResultNotifyJob;

    @RequestMapping(value = "/dxmLendResultNotifyJob", method = RequestMethod.POST)
    @ResponseBody
    public void dxmLendResultNotifyJob(@RequestBody String data) {
        dxmLendResultNotifyJob.execute(data);
    }

    @Autowired
    private DxmLendingNationFixJob dxmLendingNationFixJob;

    /**
     * job 测试
     * @param param 请求参数
     */
    @RequestMapping(value = "/job", method = RequestMethod.POST)
    @ResponseBody
    public void job(@RequestBody String param) {
        JSONObject params = JSON.parseObject(param);
        String jobName = params.getString("jobName");
        if ("dxmLendingNationFixJob".equals(jobName)) {
            dxmLendingNationFixJob.execute(params.getString("params"));
        }
    }
}
