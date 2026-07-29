package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.BizAopSlice;
import cn.caijiajia.hbloandeal.aspect.BizScenario;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.configs.WeChatPayDarkPeriodConfig;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.bo.repay.RepayAmountBo;
import cn.caijiajia.hbloandeal.bo.repay.RepayAnyAmountDetailBo;
import cn.caijiajia.hbloandeal.bo.repay.TransDetailBo;
import cn.caijiajia.hbloandeal.common.bo.PreRepaySubmitBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constant.ThirdPayType;
import cn.caijiajia.hbloandeal.common.constant.TransStatusEnum;
import cn.caijiajia.hbloandeal.common.enums.DeductType;
import cn.caijiajia.hbloandeal.common.enums.RepayChannel;
import cn.caijiajia.hbloandeal.common.enums.ThirdRepayStatus;
import cn.caijiajia.hbloandeal.common.enums.TransType;
import cn.caijiajia.hbloandeal.common.req.PrePayReq;
import cn.caijiajia.hbloandeal.common.resp.WeChatPayResultResp;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.PreRepaySubmitResp;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.RepaymentSceneCode;
import cn.caijiajia.hbloandeal.delegator.PaymentFeignClient;
import cn.caijiajia.hbloandeal.delegator.RepayengineFeignClient;
import cn.caijiajia.hbloandeal.domain.RepayLog;
import cn.caijiajia.hbloandeal.domain.RepayLogExample;
import cn.caijiajia.hbloandeal.mapper.RepayLogMapper;
import cn.caijiajia.hbloandeal.service.RepayLogService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.thirdpay.IThirdPayService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.loanproduct.common.constant.LoanProductConstants;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.loanproduct.domain.TransLog;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.req.WeChatPayParamsReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import javax.annotation.Nullable;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants.STAGE_PLAN_NOT_CHECK_CODE;

/**
 * @author shehong
 * @date 2019/7/17
 */
@Slf4j
@Service
public class WeChatRepayService implements ApplicationContextAware {

    @Autowired
    private Configs configs;

    @Autowired
    private CommonCheckService commonCheckService;

    @Autowired
    private PaymentFeignClient paymentDelegator;

    @Autowired
    private RepayLogService repayLogService;

    @Autowired
    private RepayConfirmService repayConfirmService;

    @Autowired
    private TransLogService transLogService;

    private ApplicationContext applicationContext;

    @Autowired
    private EarlySettleService earlySettleService;

    @Autowired
    private RepayAnyService repayAnyService;

    @Autowired
    private RepayengineFeignClient repayengineFeignClient;

    @Resource
    private RepayLogMapper repayLogMapper;

    @Autowired
    private RepayDictService repayDictService;

    public static final String DETAILS = "DETAILS";

    public static final String PACK = "PACK";

    private static final String REQUEST_SOURCE = "hbloandeal";

    private static final String WECHAT_PARAMS = "weChatParams";

    private static final String EXTEND = "extend";

    private static final String PARAM_KEY_PRINCIPAL = "principal";

    private static final String PARAM_KEY_BODY = "body";

    private static final String PARAM_CLIENT_IP = "clientIp";

    private static final String PARAM_BIZ_CODE = "bizCode";

    private static final String PARAM_PACK = "pack";

    @BizAopSlice(scenario = BizScenario.WECHAT_REPAY_SUBMIT)
    public String confirmRepayment(PrePayReq prePayReq) {
        IThirdPayService thirdPayService = getThirdPayService(prePayReq.getThirdPayType());
        String uid = prePayReq.getUid();
        checkWeChatPayDarkPeriod();
        List<String> stagePlanNoList = null;
        if (!BizTypeCode.isEnjoyPay(prePayReq.getBusinessType())) {
            //非还享花
            if (StringUtils.isEmpty(prePayReq.getStageOrderIdList())) {
                throw new CjjClientException(STAGE_PLAN_NOT_CHECK_CODE, repayDictService.getRepayCheckDictItem(STAGE_PLAN_NOT_CHECK_CODE));
            }
            stagePlanNoList = Splitter.on(",").splitToList(prePayReq.getStageOrderIdList());
            String scene = DETAILS;
            if (BooleanUtils.isTrue(prePayReq.getIsPackPay())) {
                scene = PACK;
            }
            commonCheckService.checkRepay(uid, stagePlanNoList, PendingRepaymentTypeEnum.THIRTY_DAY.name(), scene);
        }

        Map<String, Object> requestParam = thirdPayService.getPayParam(prePayReq);
        String bizSerial = UUID.randomUUID().toString();
        String wechatParams = handleWechatRepayment(bizSerial, prePayReq, uid, stagePlanNoList, requestParam);
        JSONObject payParam = JSON.parseObject(wechatParams);
        payParam.put("bizSerial", bizSerial);
        return JSON.toJSONString(payParam);


    }

    /**
     * 处理微信还款（提交到re）
     *
     * @param bizSerial
     * @param prePayReq
     * @param uid
     * @param stagePlanNoList
     * @param requestParam
     * @return
     */
    private String handleWechatRepayment(String bizSerial, PrePayReq prePayReq, String uid, List<String> stagePlanNoList, Map<String, Object> requestParam) {
        Integer repayAmount = (Integer) requestParam.get(PARAM_KEY_PRINCIPAL);

        if (ThirdPayType.WeChat_EnjoyPay.name().equals(prePayReq.getThirdPayType())) {
            requestParam.remove(PARAM_PACK);
        }
        WeChatPayParamsReq weChatPayParams = getWechatPayParam(requestParam);
        if (BooleanUtils.isNotTrue(prePayReq.getIsPackPay()) && !BizTypeCode.isEnjoyPay(prePayReq.getBusinessType())
                && !AppVersionConfig.supported(AppVersionEnum.EARLY_SETTLE_DEDUCT, configs)) {
            String product = "";
            List<PreRepaySubmitBo.RepayOrderInfo> repayOrderInfoList = repayConfirmService.getRepayOrderInfoList(stagePlanNoList, prePayReq.getUid(), product);
            PreRepaySubmitBo weChatPreRepaySubmitBo = PreRepaySubmitBo.builder()
                    .repayOrderInfoList(repayOrderInfoList)
                    .build();
            repayConfirmService.resetRepayOrderInfo(uid, weChatPreRepaySubmitBo);

            RepayApplySubmitReq repayApplySubmitReq = repayConfirmService.buildReWeChatSubmitReq(bizSerial,
                    prePayReq.getUid(), bizSerial, weChatPreRepaySubmitBo.getRepayOrderInfoList(), PayType.WECHAT_PAY, weChatPayParams);
            repayApplySubmitReq.setExtInfoMap(repayConfirmService.obtainExtend(RepayChannel.WECHAT.name(), DeductType.MANUAL_REPAY.name(), prePayReq.getOrderId(), prePayReq.getBusinessType(), null, prePayReq.getBehaviorId()));
            RepayApplySubmitResp submitResp;
            try {
                // 增加场景码
                repayApplySubmitReq.setSceneCode(RepaymentSceneCode.pickSeneCode(ParameterThreadLocal.getRequestChannel()));
                submitResp = repayengineFeignClient.repaySubmit(repayApplySubmitReq);
            } catch (Exception e) {
                throw new cn.caijiajia.framework.exceptions.CjjClientException(ErrorResponseConstants.REPAY_PIPELINE_INSERT_ERROR_CODE, ErrorResponseConstants.REPAY_PIPELINE_INSERT_ERROR_MSG, e);
            }
            initRepayLog(submitResp, prePayReq, bizSerial, repayAmount);
            initTransLog(submitResp, prePayReq, bizSerial, repayAmount);

            if (RepayStatus.FAILURE.equals(submitResp.getStatus()) || RepayStatus.INIT_ABORT.equals(submitResp.getStatus())) {
                throw new CjjClientException(ErrorResponseConstants.WECHAT_REPAY_ERROR_CODE, configs.getWechatPayFailMessage());
            }
        }


        return JSON.toJSONString(weChatPayParams);
    }

    /**
     * 微信支付黑暗期校验
     */
    public void checkWeChatPayDarkPeriod() {
        WeChatPayDarkPeriodConfig weChatPayDarkPeriodConfig = configs.getWeChatPayDarkPeriodConfig();
        if (null != weChatPayDarkPeriodConfig) {
            String[] startTime = weChatPayDarkPeriodConfig.getStartTime().split(":");
            String[] duration = weChatPayDarkPeriodConfig.getDuration().split(":");
            int startHour = Integer.parseInt(startTime[0]);
            int startMinute = Integer.parseInt(startTime[1]);
            int startSecond = Integer.parseInt(startTime[2]);
            int durationHour = Integer.parseInt(duration[0]);
            int durationMinute = Integer.parseInt(duration[1]);
            int durationSecond = Integer.parseInt(duration[2]);

            Date now = new Date();
            DateTime startTimeOfToday = DateUtil.getStartDateTimeOfDay(now);

            DateTime darkPeriodStart = startTimeOfToday.plusHours(startHour).plusMinutes(startMinute).plusSeconds(startSecond);
            DateTime darkPeriodEnd = darkPeriodStart.plusHours(durationHour).plusMinutes(durationMinute).plusSeconds(durationSecond);

            DateTime previousDarkPeriodStart = darkPeriodStart.minusDays(1);
            DateTime previousDarkPeriodEnd = darkPeriodEnd.minusDays(1);

            boolean isDarkPeriod = (now.after(darkPeriodStart.toDate()) && now.before(darkPeriodEnd.toDate())) || (now.after(previousDarkPeriodStart.toDate()) && now.before(previousDarkPeriodEnd.toDate()));
            if (isDarkPeriod) {
                throw new CjjClientException(ErrorResponseConstants.DARK_PERIOD_CODE, weChatPayDarkPeriodConfig.getMsg());
            }
        }
    }

    private IThirdPayService getThirdPayService(String thirdPayType) {
        switch (ThirdPayType.valueOf(thirdPayType)) {
            case WeChat:
            case WeChat_Pack:
            case WeChat_EnjoyPay:
                return applicationContext.getBean(ThirdPayType.valueOf(thirdPayType).getName(), IThirdPayService.class);
            default:
                throw new CjjClientException(ErrorResponseConstants.ONLY_SUPPORT_WECHAT_ERROR_CODE, ErrorResponseConstants.ONLY_SUPPORT_WECHAT_ERROR_MSG);
        }
    }


    public WeChatPayResultResp queryWeChatPayResult(String bizSerial, String uid) {
        RepayLogExample example = new RepayLogExample();
        RepayLog repayLog = null;
        example.createCriteria().andUidEqualTo(uid).andRepayChannelEqualTo("WECHAT").andCreatedAtGreaterThan(new DateTime(new Date()).minusMinutes(10).toDate());
        List<RepayLog> repayLogs = repayLogMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(repayLogs)) {
            return null;
        }
        try {
            repayLog = repayLogs.stream().filter(repayLog1 -> !StringUtils.isBlank(repayLog1.getExtend()) && repayLog1.getExtend().contains(bizSerial)).findFirst().orElse(null);
        } catch (Exception e) {
            log.warn("queryWeChatPayResult is {}", e.getMessage());
        }

        if (repayLog == null) {
            return null;
        }
        ThirdRepayStatus thirdRepayStatus = ThirdRepayStatus.CREATED;
        String status = repayLog.getStatus();
        if (TransStatusEnum.PAY_SUCCESS.name().equals(status)) {
            thirdRepayStatus = ThirdRepayStatus.SUCCESS;
        }
        if (TransStatusEnum.PAY_FAILED.name().equals(status)) {
            thirdRepayStatus = ThirdRepayStatus.FAILED;
        }
        return WeChatPayResultResp.builder().status(thirdRepayStatus.getDesc()).build();
    }

    @Override
    public void setApplicationContext(@Nullable ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    public PreRepaySubmitBo getActualRepayAmount(String uid, List<String> stagePlanNoList) {
        if (earlySettleService.earlySettleSubmitSupported(uid, stagePlanNoList, PendingRepaymentTypeEnum.THIRTY_DAY.name())) {
            List<PreRepaySubmitBo.RepayOrderInfo> repayOrderInfoList = repayConfirmService.getRepayOrderInfoList(stagePlanNoList, uid, "");
            PreRepaySubmitBo weChatPreRepaySubmitBo = PreRepaySubmitBo.builder()
                    .repayOrderInfoList(repayOrderInfoList)
                    .build();
            repayConfirmService.resetRepayOrderInfo(uid, weChatPreRepaySubmitBo);
            return weChatPreRepaySubmitBo;
        } else {
            RepayAnyAmountDetailBo repayAnyAmountBo = repayAnyService.getRepayAnyAmountDetail(stagePlanNoList, PendingRepaymentTypeEnum.THIRTY_DAY.name(), uid);
            if (repayAnyAmountBo != null && repayAnyAmountBo.getAmount() > 0) {
                return PreRepaySubmitBo.builder().actualRepayAmount(repayAnyAmountBo.getAmount()).build();
            } else {
                return PreRepaySubmitBo.builder().actualRepayAmount(getTotalAmount(stagePlanNoList, uid)).build();
            }
        }
    }

    private Integer getTotalAmount(List<String> stagePlanNoList, String uid) {
        RepayAmountBo thirtyDayRepayAmountBo = repayAnyService.getThirtyDayRepayAmountBo(stagePlanNoList, uid);
        return thirtyDayRepayAmountBo.getActualTotalAmount();
    }

    public void buildTransAndOrderDetailBySubmitBo(PreRepaySubmitBo weChatPreRepaySubmitBo, List<TransDetailBo> transDetailBos, Map<String, Object> orderDetailMap, boolean pack) {
        weChatPreRepaySubmitBo.getRepayOrderInfoList().forEach(repayOrderInfo -> repayOrderInfo.getRepayList().forEach(repayPlanInfo -> {
                    orderDetailMap.put(repayPlanInfo.getStagePlanNo(), repayPlanInfo.getStageRepayAmount());
                    transDetailBos.add(TransDetailBo.builder()
                            .amount(repayPlanInfo.getStageRepayAmount())
                            .bizCode(repayOrderInfo.getBank())
                            .stagePlanNo(repayPlanInfo.getStagePlanNo())
                            .packed(pack)
                            .build());
                })
        );
    }

    public WeChatPayParamsReq buildWechatParams(PreRepaySubmitResp.WechatPayMethod wechatPayMethod, String openId) {
        String tradeType = HbloandealCommonConstant.CHANNEL_NAME_APP;
        WeChatPayParamsReq weChatPayParams = new WeChatPayParamsReq();
        weChatPayParams.setBizCode(wechatPayMethod.getBizCode());
        weChatPayParams.setBody(wechatPayMethod.getBody());
        weChatPayParams.setClientIp(ParameterThreadLocal.getRemoteAddr());
        weChatPayParams.setSubject(LoanProductConstants.SUBJECT);
        weChatPayParams.setTradeType(tradeType);
        weChatPayParams.setOpenid(openId);
        weChatPayParams.setPacked(false);
        return weChatPayParams;
    }

    /**
     * 构建返回给app的微信参数
     *
     * @param repayApplySubmitResp
     * @return
     */
    public JSONObject buildAppWechatParams(RepayApplySubmitResp repayApplySubmitResp) {
        JSONObject json = null;
        Map<String, Object> extend = repayApplySubmitResp.getExtend();
        if (null != extend && null != extend.get(WECHAT_PARAMS)) {
            json = JSON.parseObject(extend.get(WECHAT_PARAMS).toString());
            if (null != json.get(EXTEND)) {
                Map<String, Object> wechatExtend = JSON.parseObject(json.get(EXTEND).toString(), Map.class);
                for (Map.Entry<String, Object> entry : wechatExtend.entrySet()) {
                    json.put(entry.getKey(), String.valueOf(entry.getValue()));
                }
            }
        }
        return json;
    }

    /**
     * 获取微信还款的bizSerial
     *
     * @param repayApplySubmitResp
     * @return
     */
    public String pickWechatBizSerial(RepayApplySubmitResp repayApplySubmitResp) {
        try {
            if (null == repayApplySubmitResp) {
                return null;
            }
            Map<String, Object> extend = repayApplySubmitResp.getExtend();
            if (null != extend && null != extend.get(WECHAT_PARAMS)) {
                JSONObject json = JSON.parseObject(extend.get(WECHAT_PARAMS).toString());
                if (null != json.get(EXTEND)) {
                    Map<String, Object> wechatExtend = JSON.parseObject(json.get(EXTEND).toString(), Map.class);
                    log.debug("wechatExtend info is {}", JSON.toJSONString(wechatExtend));
                    return JSON.toJSONString(wechatExtend);
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }


    /**
     * 加工之前逻辑，拼装给re
     *
     * @param requestParam
     * @return
     */
    private WeChatPayParamsReq getWechatPayParam(Map<String, Object> requestParam) {
        log.info("wechatPay refact uid {} have requestParam is {}", ParameterThreadLocal.getUid(), JSON.toJSONString(requestParam));
        WeChatPayParamsReq weChatPayParams = new WeChatPayParamsReq();
        weChatPayParams.setBizCode(requestParam.get(PARAM_BIZ_CODE).toString());
        weChatPayParams.setBody(requestParam.get(PARAM_KEY_BODY).toString());
        String cilentIp = ParameterThreadLocal.getRemoteAddr();
        if (null != requestParam.get(PARAM_CLIENT_IP)) {
            cilentIp = requestParam.get(PARAM_CLIENT_IP).toString();
        }
        weChatPayParams.setClientIp(cilentIp);
        weChatPayParams.setSubject(LoanProductConstants.SUBJECT);
        weChatPayParams.setTradeType(HbloandealCommonConstant.CHANNEL_NAME_APP);
        weChatPayParams.setOpenid(null);
        weChatPayParams.setPacked(Boolean.TRUE.equals(requestParam.get(PARAM_PACK)));
        return weChatPayParams;
    }


    /**
     * 初始化微信还款日志
     *
     * @param repayApplySubmitResp
     * @param prePayReq
     * @param bizSerial
     * @param repayAmount
     */
    private void initRepayLog(RepayApplySubmitResp repayApplySubmitResp, PrePayReq prePayReq, String bizSerial, Integer repayAmount) {
        RepayLog repayLog = new RepayLog();
        repayLog.setRepayLogId(bizSerial);
        repayLog.setUid(prePayReq.getUid());
        String status;
        switch (repayApplySubmitResp.getStatus()) {
            case SUCCESS:
                status = TransStatusEnum.PAY_SUCCESS.name();
                break;
            case FAILURE:
            case INIT_ABORT:
                status = TransStatusEnum.PAY_FAILED.name();
                break;
            default:
                status = TransStatusEnum.REPAYMENT_UNKNOWN.name();
                break;
        }
        repayLog.setStatus(status);
        repayLog.setBusinessType(prePayReq.getBusinessType());
        repayLog.setCreatedAt(new Date());
        repayLog.setIsPack(false);
        repayLog.setOrderNo(prePayReq.getOrderId());
        List<String> stagePlanNoList = Splitter.on(",").splitToList(prePayReq.getStageOrderIdList());
        repayLog.setPlanNo(JSON.toJSONString(stagePlanNoList));
        repayLog.setRepayAmount(repayAmount);
        repayLog.setRepayChannel(RepayChannel.WECHAT.name());
        repayLog.setSuccessAmount(0);
        repayLogService.insertRepayLog(repayLog);
    }

    /**
     * 初始化微信交易日志
     *
     * @param repayApplySubmitResp
     * @param prePayReq
     * @param bizSerial
     * @param repayAmount
     */
    private void initTransLog(RepayApplySubmitResp repayApplySubmitResp, PrePayReq prePayReq, String bizSerial, Integer repayAmount) {
        TransLog transLog = new TransLog();
        transLog.setTransLogId(bizSerial);
        transLog.setUid(prePayReq.getUid());
        switch (repayApplySubmitResp.getStatus()) {
            case SUCCESS:
                transLog.setStatus(TransStatusEnum.PAY_SUCCESS.name());
                break;
            case FAILURE:
            case INIT_ABORT:
                transLog.setStatus(TransStatusEnum.PAY_FAILED.name());
                break;
            default:
                transLog.setStatus(TransStatusEnum.REPAYMENT_UNKNOWN.name());
                break;
        }
        transLog.setBusinessType(prePayReq.getBusinessType());
        transLog.setCreatedAt(new Date());
        transLog.setIsPack(false);
        transLog.setOrderNo(prePayReq.getOrderId());
        transLog.setAmount(repayAmount);
        transLog.setRepayChannel(RepayChannel.WECHAT.name());
        transLog.setSuccessAmount(0);
        transLog.setTransType(TransType.USER_PAY.name());
        transLog.setDeductType(DeductType.MANUAL_REPAY.name());
        transLog.setTransTime(new Date());
        transLog.setOrderNo(prePayReq.getOrderId());
        List<String> stagePlanNoList = Splitter.on(",").splitToList(prePayReq.getStageOrderIdList());
        transLog.setPlanNo(JSON.toJSONString(stagePlanNoList));
        transLog.setOrderDescrible(REQUEST_SOURCE);
        transLog.setIncomeSerial(repayConfirmService.transferRepayLogStatus(repayApplySubmitResp));
        transLogService.insertLpTransLog(transLog);
    }

}
