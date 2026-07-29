package cn.caijiajia.fundcore.service.fundcore.credit.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.ApplyCreditReq;
import cn.caijiajia.bankgateway.common.resp.ApplyCreditResp;
import cn.caijiajia.fundcore.bo.common.CreditAccessResult;
import cn.caijiajia.fundcore.bo.common.TransLogBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CustomerLevelBo;
import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;
import cn.caijiajia.fundcore.bo.fundcorebo.ApplyCreditInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.track.LightAssetCreditAccessTrackBO;
import cn.caijiajia.fundcore.configuration.CreditConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.infrustracture.mq.producer.EventTrackingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.CreditAccountAssistService;
import cn.caijiajia.fundcore.service.fundcore.credit.CustomerLevelServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.FunctionGraySwitchUtil;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.fundcore.constant.ContractConstant.FUND_REASON;

@Slf4j
@Service
public class CommonCreditAccountService extends CreditAccountAssistService {
    public static final String UNDER_UID = "_uid:";
    public static final String PARAMS = "params";
    public static final String LIGHT_ASSET_CREDIT_ACCESS_GRAY_FLAG = "lightAssetCreditAccessGrayFlag";

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    private CustomerLevelServiceFactory customerLevelServiceFactory;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditConfigs creditConfigs;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private EventTrackingProducer eventTrackingProducer;


    @Override
    public ApplyCreditResp applyCredit(ApplyCreditReq applyCreditReq) {
        try {
            distributedLock.lock(applyCreditReq.getBankEnum().name() + UNDER_UID + applyCreditReq.getUid());
            return handleApplyCredit(applyCreditReq);
        } catch (Exception e) {
            log.warn("bank={},用户申请额度异常,uid={}", applyCreditReq.getBankEnum().name(), applyCreditReq.getUid(), e);
            throw CommonExceptionFactory.systemException;
        } finally {
            distributedLock.unlock(applyCreditReq.getBankEnum().name() + UNDER_UID + applyCreditReq.getUid());
        }
    }

    protected ApplyCreditResp handleApplyCredit(ApplyCreditReq applyCreditReq) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(applyCreditReq.getUid())
                .bank(applyCreditReq.getBankEnum().name())
                .assetId(applyCreditReq.getAssetId() == null ? applyCreditReq.getBankEnum().name() : applyCreditReq.getAssetId().name())
                .build());
        CreditStatusEnum creditStatus = Optional.ofNullable(creditInfo).map(info -> CreditStatusEnum.valueOf(info.getCreditStatus())).orElse(CreditStatusEnum.UNCREATED);

        // 断直连重申的用户标志
        boolean reApply = false;
        if (applyCreditReq.getParams() != null && applyCreditReq.getParams().containsKey("reapply")) {
            reApply = Boolean.parseBoolean(String.valueOf(applyCreditReq.getParams().get("reapply")));
        }

        switch (creditStatus) {
            case SUCCESS:
            case UNCREATED:
                return beginCreditProcess(applyCreditReq);
            case DENIED:
                // 读取禁申期时间配置，存在则判断时间，当前时间在禁申期后，重新走授信，否则还是之前的直接返回失败
                return creditInfoService.checkFundForBidden(applyCreditReq.getBankEnum().name(), creditInfo) || reApply ? beginCreditProcess(applyCreditReq) : buildApplyCreditResp(0, CreditStatusEnum.DENIED,"");
            default:
                return buildApplyCreditResp(0, CreditStatusEnum.PROCESSING, "");
        }
    }

    protected ApplyCreditResp buildApplyCreditResp(Integer creditLimit, CreditStatusEnum creditStatus, String interceptReason) {
        boolean isSendFund = true;
        switch (creditStatus) {
            case SUCCESS:
            case UNCREATED:
                creditStatus = CreditStatusEnum.PROCESSING;
                break;
            case DENIED:
                isSendFund = false;
                if (StringUtils.isBlank(interceptReason)) {
                    interceptReason = "授信已失败";
                }
                break;
            case PROCESSING:
                isSendFund = false;
                if (StringUtils.isBlank(interceptReason)) {
                    interceptReason = "授信处理中";
                }
                break;
        }

        return ApplyCreditResp.builder().creditLimit(creditLimit).creditStatus(creditStatus)
                .isSendFund(isSendFund ? "1" : "0")
                .interceptReason(interceptReason)
                .build();
    }

    protected ApplyCreditResp beginCreditProcess(ApplyCreditReq applyCreditReq) {
        CreditAccessResult creditAccessResult = null;
        boolean creditAccessGrayFlag = getGrayFlag(applyCreditReq.getUid(),applyCreditReq.getBankEnum().name());

        // 灰度内资方 授信接口同步走撞库申请
        if (creditAccessGrayFlag) {
            // 撞库申请
            creditAccessResult = doCreditAccess(applyCreditReq);
            // 记录撞库信息
            insertCreditAccessInfo(applyCreditReq, creditAccessResult);
            // 准入失败 不推资方 返回上一次授信状态 如果没有记录 直接返回DENIED
            if (creditAccessResult.getIsAlreadyCredit()
                    && !creditConfigs.getIgnoreCreditAccessGrayBankList().contains(applyCreditReq.getBankEnum().name())) {
                CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder().uid(applyCreditReq.getUid()).build());
                String interceptReason = FUND_REASON + creditAccessResult.getRetMsg();
                if (creditInfo == null) {
                    return buildApplyCreditResp(0, CreditStatusEnum.DENIED, interceptReason);
                }
                ApplyCreditResp applyCreditResp = buildApplyCreditResp(0, CreditStatusEnum.valueOf(creditInfo.getCreditStatus()), interceptReason);
                applyCreditResp.setIsSendFund("0");
                return applyCreditResp;
            }
        }
        // 执行推送授信
        doPushCreditApply(applyCreditReq, creditAccessResult, creditAccessGrayFlag);
        return buildApplyCreditResp(0, CreditStatusEnum.UNCREATED, "");
    }

    /**
     * 获取灰度标志
     *
     * @param uid uid
     * @param bank bank
     * @return boolean
     */
    private boolean getGrayFlag(String uid, String bank) {
        try {
            Map<String, JSONObject> grayMap = configs.getBusinessGrayBanks();
            if (grayMap == null || !grayMap.containsKey(LIGHT_ASSET_CREDIT_ACCESS_GRAY_FLAG)) {
                return false;
            }
            JSONObject grayObject = grayMap.get(LIGHT_ASSET_CREDIT_ACCESS_GRAY_FLAG);
            if (grayObject.containsKey(bank)) {
                // 获取uid 前缀
                List<String> uidPrefix = grayObject.getJSONArray(bank).toJavaList(String.class);
                // uid为空，或者匹配上，在灰度内
                return CollectionUtils.isEmpty(uidPrefix) || uidPrefix.stream().anyMatch(v -> uid.indexOf(v) == 0);
            }
        } catch (Exception e) {
            log.warn("获取轻资产撞库流程拆分灰度标识异常！原因:【{}】", e.getMessage());
        }
        return false;
    }

    /**
     * 插入准入信息
     *
     * @param applyCreditReq applyCreditReq
     * @param creditAccessResult creditAccessResult
     */
    public void insertCreditAccessInfo(ApplyCreditReq applyCreditReq, CreditAccessResult creditAccessResult) {
        creditAccessResult.setAccessSerialNo(applyCreditReq.getAccessSerialNo());
        TransLogBo transLogBo = TransLogBo.builder()
                .uid(applyCreditReq.getUid())
                .bizSerial(UUID.randomUUID().toString())
                .result(creditAccessResult)
                .transType(TransType.CREDIT_ADMISSION)
                .subTransType(TransType.SECONDARY_ADMISSION)
                .build();
        // 授信二次撞库结果记录
        transLogService.insertOrUpdatedCreditAdmissionLog(transLogBo);
        // 事件埋点
        eventTrackingProducer.lightAssetCreditAccessTrack(LightAssetCreditAccessTrackBO.builder()
                .uid(applyCreditReq.getUid())
                .creditAccessResult(JSON.toJSONString(creditAccessResult))
                .transType(TransType.CREDIT_ADMISSION.name())
                .bank(applyCreditReq.getBankEnum().name())
                .requestTime(new Date())
                .cache(false)
                .build());

    }

    /**
     * 推送授信申请
     *
     * @param applyCreditReq applyCreditReq
     */
    private void doPushCreditApply(ApplyCreditReq applyCreditReq, CreditAccessResult creditAccessResult, boolean creditAccessGrayFlag) {
        LendTransBo lendTransBo = buildlendTransBo(applyCreditReq, creditAccessResult, creditAccessGrayFlag);
        if (!Strings.isNullOrEmpty(applyCreditReq.getBizSerial())) {
            Map<String, Object> params = Optional.ofNullable(applyCreditReq.getParams()).orElse(new HashMap<>());
            params.put("bizSerial", applyCreditReq.getBizSerial());
            applyCreditReq.setParams(params);
        }
        creditInfoService.insertOrUpdateCreditInfo(buildApplyCreditInfo(applyCreditReq, lendTransBo));
        createCreditApplyBizFlow(lendTransBo);
        // 触发申请，清除之前查询的缓存
        String redisKey = String.format(CREDIT_INFO_REDIS_KEY_PREFIX, applyCreditReq.getUid(), applyCreditReq.getBankEnum().name());
        redisSerivce.delete(new String[]{redisKey});
    }

    /**
     * 执行授信准入
     *
     * @param applyCreditReq applyCreditReq
     * @return {@link CreditAccessResult }
     */
    private CreditAccessResult doCreditAccess(ApplyCreditReq applyCreditReq) {
        // 组装准入参数
        JSONObject params = buildCreditAccessParam(applyCreditReq);
        // 准入申请
        CreditAccessResult creditAccessResult = fundGatewayAdaptor.sendMsg(applyCreditReq.getBankEnum().name(),
                TransCodeEnum.CREDIT_ACCESS, params.toJSONString(), CreditAccessResult.class);
        // 接口超时或通信异常
        if (creditAccessResult == null) {
            creditAccessResult = CreditAccessResult.builder().isTimeOut(true)
                    .isAlreadyCredit(false).accessSerialNo(applyCreditReq.getAccessSerialNo()).build();
        }
        return creditAccessResult;
    }

    /**
     * 构建授信准入参数
     *
     * @param applyCreditReq applyCreditReq
     * @return {@link JSONObject }
     */
    private JSONObject buildCreditAccessParam(ApplyCreditReq applyCreditReq) {
        UserApplyInfoResp userApplyInfo = obtainUserInfoService.getUserInfo(applyCreditReq.getUid());
        JSONObject params = new JSONObject();
        params.put(GwParamKeyConstant.UID, applyCreditReq.getUid());
        params.put(GwParamKeyConstant.DATA, userApplyInfo);
        params.put(GwParamKeyConstant.BANK, applyCreditReq.getBankEnum().name());
        params.put(GwParamKeyConstant.BIZ_SERIAL, applyCreditReq.getBizSerial());
        // 获取并添加客户等级
        CustomerLevelBo customerLevelBo = CustomerLevelBo.build().setUid(applyCreditReq.getUid()).setBank(applyCreditReq.getBankEnum().name());
        CustomerLevelDto customerLevelDto = customerLevelServiceFactory.getCustomerLevelService(applyCreditReq.getBankEnum().name())
                .getCustomerLevel(customerLevelBo);
        log.debug("ICustomerLevelService获取客户等级，请求参数:{}，响应结果:{}", JSON.toJSONString(customerLevelBo), JSON.toJSONString(customerLevelDto));
        if (Objects.nonNull(customerLevelDto)) {
            params.put(GwParamKeyConstant.CUSTOMER_LEVEL, customerLevelDto.getCustomerLevel());
        }
        return params;
    }
    protected void createCreditApplyBizFlow(LendTransBo lendTransBo) {
        Map<String, String> creditProcessBsKey = configs.getCreaditProcessBsKey();
        String bsKey = creditProcessBsKey.get(lendTransBo.getBank());
        Map<String, Object> facts = new HashMap<>(2);
        facts.put("uid", lendTransBo.getUid());
        setNotRequiredCreditAccess(lendTransBo, facts);
        bizFlowFactory.runBizFlow(lendTransBo.getBank(), bsKey, lendTransBo.getLendForm().getBizSerial(), facts, lendTransBo);
    }

    private void setNotRequiredCreditAccess(LendTransBo lendTransBo, Map<String, Object> facts) {
        // 支持的资方配置开关，配置了就走下面，默认false
        if (FunctionGraySwitchUtil.isSwitchOn(FunctionGraySwitchKeyEnum.NOT_REQUIRED_CREDIT_ACCESS, lendTransBo.getBank(), configs.getFunGrayConfig())) {
            facts.put("notRequiredCreditAccess", YesNoEnum.YES);
            facts.put(DecisionInputConstant.NEED_CREDIT_APPLY, "SUCCESS");
        }
    }

    /**
     * 此方法只适用于轻资产
     *
     * @param applyCreditReq
     * @return
     */
    private LendTransBo buildlendTransBo(ApplyCreditReq applyCreditReq, CreditAccessResult creditAccessResult, boolean creditAccessGrayFlag) {
        LendForm lendForm = new LendForm();
        // 轻资产这里没有订单号，默认取uid
        lendForm.setStageOrderNo(applyCreditReq.getUid());
        lendForm.setUid(applyCreditReq.getUid());
        lendForm.setBizSerial(UUID.randomUUID().toString());
        lendForm.setBank(applyCreditReq.getBankEnum().name());
        if (applyCreditReq.getAssetId() != null) {
            lendForm.setAssetId(applyCreditReq.getAssetId().name());
        } else {
            lendForm.setAssetId(applyCreditReq.getBankEnum().name());
        }
        //此处只有轻资产会用到，授信取数需用到金额
        lendForm.setAmount(50000);
        JSONObject dataJson = new JSONObject();
        dataJson.put(PARAMS, applyCreditReq.getParams());
        return LendTransBo.builder().bank(applyCreditReq.getBankEnum().name())
                .lendProcess(new LendProcessParam())
                .lendForm(lendForm).bizSupport(BizSupportEnum.CREDIT)
                .dataJson(dataJson)
                .bank(lendForm.getBank())
                .assetId(lendForm.getAssetId())
                .shareGroup(standardGrayChecker.queryShareGroup(lendForm.getBank(), lendForm.getAssetId()))
                .creditAccessResult(creditAccessResult)
                .alreadyAccess(creditAccessGrayFlag)
                .build();
    }

    private ApplyCreditInfo buildApplyCreditInfo(ApplyCreditReq applyCreditReq, LendTransBo lendTransBo) {
        return ApplyCreditInfo.builder()
                .uid(applyCreditReq.getUid())
                .bank(applyCreditReq.getBankEnum().name())
                .params(applyCreditReq.getParams())
                .assetId(lendTransBo.getAssetId())
                .shareGroup(lendTransBo.getShareGroup())
                .bizSerial(lendTransBo.getBizSerial())
                .build();
    }
}
