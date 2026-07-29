package cn.caijiajia.channelcore.difference.defaults.controller;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.processor.job.*;
import cn.caijiajia.channelcore.difference.defaults.rpc.rabbitmq.AdjustlimitAndFeeRouterRabbitTriggerWarp;
import cn.caijiajia.channelcore.difference.defaults.rpc.rabbitmq.GetwayRouterRabbitTrigger;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.integration.http.feign.channelcoreconfig.ChannelCoreConfigDelegator;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.module.remoting.rpc.rabbitmq.RouterEventRabbitMqTrigger;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.config.DefaultStrategyRefusedPropertiesConfig;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import cn.caijiajia.channelcore.service.dict.DictPoxy;
import cn.caijiajia.channelcore.service.processor.bizflow.credit.PushAndGetLbsProcess;
import cn.caijiajia.channelcore.service.processor.pipeline.LendSyncAuditStatusPipeline;
import cn.caijiajia.channelcore.service.util.OrderStatusUtils;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Controller
public class TestContoller {
    protected final Logger logger = LoggerFactory
            .getLogger(getClass());
    @Autowired(required = false)
    private CommonPipelineServiceImpl commonPipelineServiceImpl;
    @Resource
    private IUserService userService;
    @Resource
    private PushAndGetLbsProcess pushAndGetLbsProcess;
    @Resource
    private LendSyncAuditStatusPipeline lendSyncAuditStatusPipeline;
    @Resource
    private PushHistoryDeviceInfoJob pushHistoryDeviceInfoJob;
    @Resource
    private RepushAcessMobileJob repushAcessMobileJob;
    @Resource
    private VivoBluescoreJob vivoBluescoreJob;
    @Autowired
    private GetwayRouterRabbitTrigger getwayRouterRabbitTrigger;
    @Autowired
    private AdjustlimitAndFeeRouterRabbitTriggerWarp adjustlimitAndFeeRouterRabbitTriggerWarp;
    @Autowired
    private RouterEventRabbitMqTrigger routerEventRabbitMqTrigger;
    @Autowired
    private DictPoxy dictPoxy;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private LoanDelegator loanDelegator;
    @Autowired
    private OrderStatusUtils orderStatusUtils;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private ChannelCoreConfigDelegator channelCoreConfigDelegator;
    @Autowired
    private ApiOrderPayOffFixJob apiOrderPayOffFixJob;
    @Autowired
    private List<ICreditSubmitService> creditSubmitServiceList;
    @Autowired
    private ApiUserBlockCodeFixJob apiUserBlockCodeFixJob;
    @Autowired
    private ApiImgFixJob apiImgFixJob;
    @Autowired
    private ApiCreditApplySubmitJob apiCreditApplySubmitJob;
    @Autowired
    private ApiIdAddressFixJob apiIdAddressFixJob;
    @Autowired
    private ApiCommonFixJob apiCommonFixJob;
    @Autowired
    private DefaultStrategyRefusedPropertiesConfig defaultStrategyRefusedPropertiesConfig;

    @RequestMapping(value = "/refusedPropertiesTest", method = RequestMethod.GET)
    @ResponseBody
    public List<String> refusedPropertiesTest(String channel, String cuid, String mobile, String md5) {
        return defaultStrategyRefusedPropertiesConfig.getAddcode();
    }


    @RequestMapping(value = "/pipelineTest", method = RequestMethod.GET)
    @ResponseBody
    public JobResult getApiWebUserInfoRespByThirdOrderNo(String cuid) {
        try {
            commonPipelineServiceImpl.retryTask();
        } catch (Exception e) {
            logger.error("pipeline job execute error: ", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE
                    , JobCodeMessages.FAIL_MESSAGE);
        }
        ;
        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }

    @RequestMapping(value = "/registerTest", method = RequestMethod.GET)
    @ResponseBody
    public UserInfo registerTest(String channel, String cuid, String mobile, String md5) {
        UserInfo userInfo = userService.registerUser(channel, cuid, mobile, md5);
        return userInfo;
    }

    @RequestMapping(value = "/lbsTest", method = RequestMethod.GET)
    @ResponseBody
    public void lbsTest(String channel, String cuid, String mobile) {
        CreditDataCollectResp infoResp = JSONObject.parseObject("{\"collectStatus\":\"SUCCESS\",\"creditName\":\"LBS_GEO\",\"data\":{\"LbsGetGeo\":{\"address\":\"广东省广州市教育路88号\",\"province\":\"广东省\",\"city\":\"清远市\",\"countryTown\":\"清城区\",\"meridian\":\"113.532250\",\"parallel\":\"23.861750\",\"message\":\"OK\",\"status\":\"1\"}},\"dataId\":\"303cc3d8-e34f-4f58-a3a7-6c0561446d1f\",\"dataSource\":\"EXTERNAL\",\"uid\":\"2fed7d20-144b-4a6d-84e4-0bb105f2594b\"}", CreditDataCollectResp.class);
        //返回成功
        if (null != infoResp && infoResp.getCollectStatus() == CreditCollectStatusEnum.SUCCESS) {
            JSONObject lbsGetGeo = JSONObject.parseObject(infoResp.getData().get("LbsGetGeo").toString());
            //设置经纬度
            System.out.println(lbsGetGeo.getString("meridian"));
            System.out.println(lbsGetGeo.getString("parallel"));
        } else {
            System.out.println("获取定位出错");
        }
    }

    @RequestMapping(value = "/lendAuditStatus", method = RequestMethod.GET)
    @ResponseBody
    public void lendAuditStatus() {
        lendSyncAuditStatusPipeline.pipelineProcess(null);
    }

    @RequestMapping(value = "/pushHistoryDeviceInfoJob", method = RequestMethod.GET)
    @ResponseBody
    public void pushHistoryDeviceInfoJob(String channel) {
        pushHistoryDeviceInfoJob.execute("{\"lawIdList\":[\"6e702968-0ac8-439c-a320-ef39701557f6\"]}");
    }

    @RequestMapping(value = "/repushAcessMobileJob", method = RequestMethod.GET)
    @ResponseBody
    public void repushAcessMobileJob(String channel) {
        repushAcessMobileJob.execute(null);
    }

    @RequestMapping(value = "/vivoBluescoreJob", method = RequestMethod.GET)
    @ResponseBody
    public void vivoBluescoreJob(String channel) {
        vivoBluescoreJob.execute(null);
    }

    @RequestMapping(value = "/messageTest", method = RequestMethod.POST)
    @ResponseBody
    public void messageTest(@RequestBody String date) {
        final JSONObject jsonObject = JSONObject.parseObject(date);
        final MessageProperties messageProperties = new MessageProperties();
        messageProperties.setConsumerQueue(jsonObject.getString("queue"));
        messageProperties.setMessageId(UuidUtil.randomUUID());
        Message message = new Message(jsonObject.getString("msg").getBytes(StandardCharsets.UTF_8), messageProperties);
        final String trigger = jsonObject.getString("trigger");
        if ("adjustlimitAndFeeRouterRabbitTriggerWarp".equals(trigger)) {
            adjustlimitAndFeeRouterRabbitTriggerWarp.onMessage(message);
            return;
        }
        getwayRouterRabbitTrigger.onMessage(message);
    }

    /**
     * 获取字典异常话术
     *
     * @return
     */
    @GetMapping(value = "/getDictErrorMsg")
    @ResponseBody
    public String getDictErrorMsg(@RequestParam String code, @RequestParam(required = false) String itemCode,
                                  @RequestParam ChannelBusinessErrorEnum defaultCode) {
        dictPoxy.getDictErrorMsgThrow(code, itemCode, defaultCode);
        return null;
    }

    /**
     * 订单是否状态是否出让
     */
    @GetMapping("/orderStatusSold")
    @ResponseBody
    public void orderStatusSold(@RequestParam String uid, @RequestParam String orderNo, @RequestParam String channel) {
        //获取还款计划
        StageOrdersResp stageOrdersResp = loanDelegator.getOrdersInfo(uid, null, Lists.newArrayList(orderNo), true);
        // 订单是否已出让
        boolean isSold = orderStatusUtils.isOrderStatusSold(channel, SwitchEnum.ORDER_SOLD_SWITCH, stageOrdersResp.getOrdersInfoList().get(0).getLendStatus());
        if (isSold) {
            String itemCode = String.format("%s_%s", channel, stageOrdersResp.getOrdersInfoList().get(0).getLendStatus());
            // 从字典获取订单出让话术
            dictPoxy.getDictErrorMsgThrow(CommonConsts.API_ORDER_SOLD_REPAY_CODE, itemCode,
                    ChannelBusinessErrorEnum.REPAY_ORDER_SOLD_ERROR, stageOrdersResp.getOrdersInfoList().get(0).getSoldTo());
        }
    }


    /**
     * 授信-ORC图片处理
     * // 参数json, 先调用对应渠道的creditApply方法，拿到参数对象
     *
     * @param str
     */
    @PostMapping("/beforeCreditSubmit/{channel}/{uid}")
    @ResponseBody
    public void beforeCreditSubmit(@RequestBody String str, @PathVariable("channel") String channel,
                                   @PathVariable("uid") String uid) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("channel", channel);
        CreditApplyRequest creditApplyRequest = JSON.parseObject(str, CreditApplyRequest.class);
        creditApplyRequest.setChannel(channel);
        creditApplyRequest.setUid(uid);
        ICreditSubmitService submitService = null;

        for (ICreditSubmitService iCreditSubmitService : creditSubmitServiceList) {
            if (iCreditSubmitService.getCreditChannel().equals(channel)) {
                submitService = iCreditSubmitService;
                break;
            }
        }
        if (Objects.nonNull(submitService)) {
            submitService.beforeCreditSubmit(creditApplyRequest);
        }
    }


    /**
     * api订单结清补偿任务
     *
     * @return
     */
    @GetMapping(value = "/apiOrderPayOffFixJobTest")
    @ResponseBody
    public void apiOrderPayOffFixJobTest(@RequestParam String orderNo) {
        apiOrderPayOffFixJob.execute(orderNo);
    }

    /**
     * 获取配置
     */
    @PostMapping("/fetchChannelConfig")
    @ResponseBody
    public ChannelConfig fetchChannelConfig(@RequestBody Map<String, String> obj) {
        String commonGraySwitch = obj.get("commonGraySwitch");
        CommonGraySwitch commonGraySwitch1 = CommonGraySwitch.valueOf(commonGraySwitch);
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(obj.get("channel"), obj.get("garyId"), commonGraySwitch1);
        return channelConfig;
//        List<ModuleTypeEnum> moduleTypeEnums = Arrays.asList(ModuleTypeEnum.values());
//        ChannelConfigQueryListReq channelConfigQueryListReq = channelCoreConfigDelegator.buildChannelConfigQueryListReq(obj.get("channel"), "API_ASSET_AQY_36", moduleTypeEnums);
//        ChannelConfigQueryListResp channelConfigQueryListResp = channelCoreConfigDelegator.queryChannelConfigList(channelConfigQueryListReq);
//        return  null;
    }

    /**
     * api用户管制码补偿任务
     *
     * @return
     */
    @GetMapping(value = "/apiUserBlockCodeFixJob")
    @ResponseBody
    public void apiUserBlockCodeFixJobTest(@RequestParam String param) {
        param = "{\"uids\":[],\"operateType\":\"DELETE\"}";
        apiUserBlockCodeFixJob.execute(param);
    }

    @Autowired
    private SyncSensitiveCusMobJob syncSensitiveCusMobJob;

    @PostMapping(value = "/syncSensitiveCusMobJob")
    @ResponseBody
    public JobResult syncSensitiveCusMobJob(@RequestBody String data) {
        return syncSensitiveCusMobJob.execute(data);
    }

    /**
     * API影像件修复
     *
     * @return
     */
    @PostMapping(value = "/apiImgFixJob")
    @ResponseBody
    public void apiImgFixJobTest(@RequestBody String externalData) {
        apiImgFixJob.execute(externalData);
    }

    /**
     * API授信重新提交修复
     *
     * @return
     */
    @PostMapping(value = "/apiCreditApplySubmitJob")
    @ResponseBody
    public void apiCreditApplySubmitJob(@RequestBody String externalData) {
        apiCreditApplySubmitJob.execute(externalData);
    }

    /**
     * API身份证地址修复
     *
     * @return
     */
    @PostMapping(value = "/apiIdAddressFixJob")
    @ResponseBody
    public void apiIdAddressFixJob(@RequestBody String externalData) {
        apiIdAddressFixJob.execute(externalData);
    }

    /**
     * API通用数据修复任务
     *
     * @return
     */
    @PostMapping(value = "/apiCommonFixJob")
    @ResponseBody
    public void apiCommonFixJob(@RequestBody String externalData) {
        apiCommonFixJob.execute(externalData);
    }
}
