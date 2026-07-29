package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AssetBo;
import cn.caijiajia.hbloandeal.bo.FirstLendAutoRecord;
import cn.caijiajia.hbloandeal.bo.LendLogMonitorBo;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.common.bo.LendPrepositionRecordParamsBo;
import cn.caijiajia.hbloandeal.common.bo.TrialErrorInfo;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.resp.PbcAgreementResp;
import cn.caijiajia.hbloandeal.lend.v2.common.CouponDto;
import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.StageInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.UserProfessionBo;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.*;
import cn.caijiajia.hbloandeal.service.enjoypay.EnjoyPayDefaultSetCardService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.light.LightManageService;
import cn.caijiajia.hbloandeal.service.lendv4.LoanAmountService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.LightLendInfo;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.riskbizcore.common.resp.RiskBizBlockResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author: gyk
 * @date: 2021/01/27
 * @describle:借款2.0前置流水记录处理
 **/
@Slf4j
@Service
public class LendPrepositionRecordService {

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private Configs configs;

    @Autowired
    private LightManageService lightManageService;

    @Autowired
    private EnjoyPayDefaultSetCardService defaultSetCardService;

    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    private LoanAmountService loanAmountService;


    public static String TRY_LEND_RECORD_ALL = "tryLend_all";

    public static String TRIAL_SCHEME_RECORD_ALL = "trialScheme_all";

    public static String PRE_LEND_RECORD_ALL = "preLend_all";

    public static String CONFIRM_LEND_RECORD_ALL = "confirmLend_all";

    public static String LEND_STEP_TRY_LEND = "借款前置第一步";

    public static String LEND_STEP_TRIAL_SCHEME = "借款试算第二步";

    public static String LEND_STEP_PRE_LEND = "借款提交第三步";

    public static String LEND_STEP_ANTI_FRAUD = "借款账户安全校验";

    public static String LEND_STEP_CONFIRM_LEND = "借款确认第四步";

    public static String LEND_STEP_SURE_EQUITY = "借款权益确认";


    public static String PASS_WORD_STATUS_SUCCESS = "成功";

    public static String PASS_WORD_STATUS_FAIL = "失败";

    public static String LEND_STEP_COUNT_DOWN = "借款倒计时";

    public static String SUPPLEMENT_TYPE_RISK = "risk";

    public static String SUPPLEMENT_TYPE_RISK_AND_BLOCK = "riskBlock";

    public static String PRODUCT_CD_TRIAL_SCHEME_SECOND = "secondRoute";

    /**
     * 初始化
     */
    public LendPrepositionRecord initRecord(TryLendV2Req req) {
        try {
            LendPrepositionRecord record = new LendPrepositionRecord();
            record.setUid(req.getUid());
            record.setLendStep(LEND_STEP_TRY_LEND);
            record.setCjjId(ParameterThreadLocal.getCjjId());
            record.setOsType(ParameterThreadLocal.getOs());
            record.setInnVer(StringUtil.IntegerToString(ParameterThreadLocal.getIv()));
            record.setBsyType(req.getBizType());
            record.setAccountTypeLink(StringUtil.isNullOrEmpty(req.getAccountType()) ? "未知" : req.getAccountType());
            record.setAppChannel(ParameterThreadLocal.getRequestChannel());
            return record;
        } catch (Exception e) {
            log.info(String.format("uid{%s},reqId{%s},借款2.0前置流水记录处理-初始化异常", req.getUid(), ParameterThreadLocal.getRequestId()));
        }
        return new LendPrepositionRecord();
    }

    /**
     * 获取流程记录
     */
    public LendPrepositionRecord queryRecord() {
        try {
            return cacheService.queryCacheTryLendPreposition(ParameterThreadLocal.getRequestId());
        } catch (Exception e) {
            log.info(String.format("reqId{%s},借款2.0前置流水记录处理-获取流程记录异常", ParameterThreadLocal.getRequestId()));
        }
        return new LendPrepositionRecord();
    }

    /**
     * 存储流程记录
     */
    public void storageRecord(LendPrepositionRecord record) {
        try {
            cacheService.cacheTryLendPreposition(ParameterThreadLocal.getRequestId(), record);
        } catch (Exception e) {
            log.info(String.format("reqId{%s},借款2.0前置流水记录处理-存储流程记录异常", ParameterThreadLocal.getRequestId()));
        }
    }

    /**
     * 记录金额上下限、分期范围、还款方式范围
     */
    public void amountAndStageAndRepaymentMethodRecord(Integer minLend, Integer maxLend, String bizType, StageInfo stageInfo, RepaymentMethodInfo repaymentMethodInfo, String lendType, String loanLifeToken) {
        try {
            //新借款单位
            Integer minAmountUnit = loanAmountService.buildAmountUnit(loanLifeToken, bizType);
            //金额上下限
            Integer minAmount = null;
            Integer maxAmount = null;
            if (null != minLend) {
                minAmount = minLend % minAmountUnit == 0 ? minLend : (minLend / minAmountUnit + 1) * minAmountUnit;
            }
            if (null != maxLend) {
                maxAmount = (maxLend / minAmountUnit) * minAmountUnit;
            }
            //获取分期列表
            List<Integer> stages = Lists.newArrayList();
            if (stageInfo != null && CollectionUtils.isNotEmpty(stageInfo.getStageList())) {
                stages = stageInfo.getStageList().stream().map(x -> x.getKey()).collect(Collectors.toList());
            }
            //获取还款方式列表
            List<String> repaymentMethods = Lists.newArrayList();
            if (repaymentMethodInfo != null && CollectionUtils.isNotEmpty(repaymentMethodInfo.getRepaymentMethodList())) {
                repaymentMethods = repaymentMethodInfo.getRepaymentMethodList().stream().map(x -> x.getTitle()).collect(Collectors.toList());
            }
            //记录前置流水-金额上下限
            LendPrepositionRecord record = cacheService.queryCacheTryLendPreposition(ParameterThreadLocal.getRequestId());
            record.setAmountLimitLow(minAmount);
            record.setAmountLimitHigh(maxAmount);
            record.setStageAvailable(JSONObject.toJSONString(stages));
            record.setPayWay(JSONObject.toJSONString(repaymentMethods));
            //成功通过前置判断并进入借款2.0页面
            record.setIsSuccess("是");
            record.setLendType(lendType);
            if (LendTypeEnum.isLightPreLoan(lendType)) {
                record.setHasLightAccount(BooleanUtils.isTrue(cacheService.queryLightPreLoanHasOpen(loanLifeToken)) ? "1" : "0");
            }
            //全流程记录需求，此时记录，应该缓存继续记录，为了用户进入试算环节能取到数据
            storageRecord(record);
            //结束借款第一步就要发
            sendMetricsLogger(record);
        } catch (Exception e) {
            log.info(String.format("reqId{%s},借款2.0前置流水记录处理-记录金额上下限、分期范围、还款方式范围异常", ParameterThreadLocal.getRequestId()));
        }
    }

    /**
     * LE路由返回异常码记录-借款第一步
     */
    public void lendRouteExceptionCodeRecord(Integer respCode, String respMsg) {
        try {
            LendPrepositionRecord record = cacheService.queryCacheTryLendPreposition(ParameterThreadLocal.getRequestId());
            record.setReasonCode(String.valueOf(respCode));
            record.setReasonDesc(respMsg);
            sendMetricsLogger(record);
        } catch (Exception e) {
            log.info(String.format("reqId{%s},借款2.0前置流水记录处理-LE路由返回异常码记录异常", ParameterThreadLocal.getRequestId()));
        }

    }

    /**
     * 记录loanLifeToken
     */
    public void loanLifeTokenRecord(String loanLifeToken) {
        try {
            LendPrepositionRecord record = cacheService.queryCacheTryLendPreposition(ParameterThreadLocal.getRequestId());
            record.setBizSerial(loanLifeToken);
            storageRecord(record);
        } catch (Exception e) {
            log.info(String.format("reqId{%s},loanLifeToken{%s},借款前置流水记录处理-记录loanLifeToken异常", ParameterThreadLocal.getRequestId(), loanLifeToken));
        }

    }

    /**
     * 风险阻断-禁申期管制记录
     */
    public void forceBlockRBDeregulationRecord(RiskBizBlockResp resp, LendPrepositionRecord record) {
        try {
            record.setReasonDesc("风险强制阻断");
            String RBDeregulationDate = (String) resp.getExtendInfoMap().get("RBDeregulationDate");
            if (StringUtil.isNotEmpty(RBDeregulationDate)) {
                record.setRBDeregulationDate(RBDeregulationDate);
            }
            sendMetricsLogger(record);
        } catch (Exception e) {
            log.info(String.format("reqId{%s},借款2.0前置流水记录处理-风险阻断-禁申期管制记录异常", ParameterThreadLocal.getRequestId()));
        }

    }

    /**
     * 借款第一步发送
     */
    public void sendMetricsLogger(LendPrepositionRecord record) {
        try {
            if (StringUtil.isNullOrEmpty(record.getIsSuccess())) {
                record.setIsSuccess("否");
            }
            setParamBase(record);
            record.setCreatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            record.setUpdatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            MetricsLogger.logJson("lend_preposition_record", record);
        } catch (Exception e) {
            log.info(String.format("uid{%s},reqId{%s},借款2.0前置流水记录发送异常", record.getUid(), ParameterThreadLocal.getRequestId()));
        }
    }

    /**
     * 借款第二步发送
     */
    public void sendMetricsLoggerForTrialScheme(LendPrepositionRecord record) {
        try {
            if (StringUtil.isNullOrEmpty(record.getIsTrialSchemeSuccess())) {
                record.setIsTrialSchemeSuccess("0");
            }
            record.setCreatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            record.setUpdatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            if (StringUtil.isNullOrEmpty(record.getLendProcessVersion())) {
                record.setLendProcessVersion(queryLendVersionAll(record.getBizSerial()));
            }
            if (StringUtil.isNullOrEmpty(record.getAccountTypeApi())) {
                record.setAccountTypeApi(queryAccountTypeApiAll(record.getBizSerial()));
            }
            if (StringUtil.isNullOrEmpty(record.getAccountTypeLink())) {
                record.setAccountTypeLink(queryAccountTypeLinkAll(record.getBizSerial()));
            }
            setParamBase(record);
            MetricsLogger.logJson("lend_preposition_record", record);
        } catch (Exception e) {
            log.info(String.format("uid{%s},reqId{%s},借款试算流水记录发送异常", record.getUid(), ParameterThreadLocal.getRequestId()));
        }
    }

    /**
     * 借款第三步发送
     */
    public void sendMetricsLoggerForPreLend(LendPrepositionRecord record) {
        try {

            if (StringUtil.isNullOrEmpty(record.getSelectContractTim())) {
                record.setSelectContractTim("0");
            }
            if (StringUtil.isNullOrEmpty(record.getNeedAccountOpen())) {
                record.setNeedAccountOpen("0");
            }
            if (StringUtil.isNullOrEmpty(record.getAccountOpenTim())) {
                record.setAccountOpenTim(null);
            }
            if (StringUtil.isNullOrEmpty(record.getIsSubmit())) {
                record.setAccountOpenTim("0");
            }
            if (StringUtil.isNullOrEmpty(record.getLendProcessVersion())) {
                record.setLendProcessVersion(queryLendVersionAll(record.getBizSerial()));
            }
            if (StringUtil.isNullOrEmpty(record.getAccountTypeApi())) {
                record.setAccountTypeApi(queryAccountTypeApiAll(record.getBizSerial()));
            }
            if (StringUtil.isNullOrEmpty(record.getAccountTypeLink())) {
                record.setAccountTypeLink(queryAccountTypeLinkAll(record.getBizSerial()));
            }
            if (StringUtil.isNullOrEmpty(record.getAssetBank())) {
                record.setAssetBank(cacheService.getAssetBank(record.getBizSerial()));
            }
            if (StringUtil.isNullOrEmpty(record.getAssetId())) {
                record.setAssetId(cacheService.getAssetProductId(record.getBizSerial()));
            }
            setParamBase(record);
            record.setCreatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            record.setUpdatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            MetricsLogger.logJson("lend_preposition_record", record);
        } catch (Exception e) {
            log.info(String.format("uid{%s},reqId{%s},借款提交流水记录发送异常", record.getUid(), ParameterThreadLocal.getRequestId()));
        }
    }

    /**
     * 借款第四步发送
     */
    public void sendMetricsLoggerForLendConfirm(LendPrepositionRecord record) {
        try {
            if (StringUtil.isNullOrEmpty(record.getLendProcessVersion())) {
                record.setLendProcessVersion(queryLendVersionAll(record.getBizSerial()));
            }
            if (StringUtil.isNullOrEmpty(record.getAccountTypeApi())) {
                record.setAccountTypeApi(queryAccountTypeApiAll(record.getBizSerial()));
            }
            if (StringUtil.isNullOrEmpty(record.getAccountTypeLink())) {
                record.setAccountTypeLink(queryAccountTypeLinkAll(record.getBizSerial()));
            }
            record.setAppChannel(ParameterThreadLocal.getRequestChannel());
            record.setAssetBank(cacheService.getAssetBank(record.getBizSerial()));
            record.setAssetId(cacheService.getAssetProductId(record.getBizSerial()));
            record.setCreatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            record.setUpdatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            String lendType = cacheService.getLendType(record.getBizSerial());
            record.setLendType(lendType);
            if (LendTypeEnum.isLightPreLoan(lendType)) {
                record.setHasLightAccount(BooleanUtils.isTrue(cacheService.queryLightPreLoanHasOpen(record.getBizSerial())) ? "1" : "0");
            }
            setParamBase(record);
            MetricsLogger.logJson("lend_preposition_record", record);
        } catch (Exception e) {
            log.info(String.format("uid{%s},reqId{%s},借款确认流水记录发送异常", record.getUid(), ParameterThreadLocal.getRequestId()), e);
        }
    }

    /**
     * 权益购买确认发送
     *
     * @param record 埋点信息
     */
    public void sendMetricsLoggerForSureEquity(LendPrepositionRecord record) {
        try {
            if (StringUtil.isNullOrEmpty(record.getLendProcessVersion())) {
                record.setLendProcessVersion(queryLendVersionAll(record.getBizSerial()));
            }
            if (StringUtil.isNullOrEmpty(record.getAccountTypeApi())) {
                record.setAccountTypeApi(queryAccountTypeApiAll(record.getBizSerial()));
            }
            if (StringUtil.isNullOrEmpty(record.getAccountTypeLink())) {
                record.setAccountTypeLink(queryAccountTypeLinkAll(record.getBizSerial()));
            }
            record.setAppChannel(ParameterThreadLocal.getRequestChannel());
            record.setAssetBank(cacheService.getAssetBank(record.getBizSerial()));
            record.setAssetId(cacheService.getAssetProductId(record.getBizSerial()));
            record.setCreatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            record.setUpdatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            setParamBase(record);
            MetricsLogger.logJson("lend_preposition_record", record);
        } catch (Exception e) {
            log.info(String.format("uid{%s},reqId{%s},借款确认流水记录发送异常", record.getUid(), ParameterThreadLocal.getRequestId()), e);
        }
    }

    /**
     * 缓存全流程记录 - by loanLifeToken
     */
    public void cacheAllLendRecord(String lendStep, String loanLifeToken, LendPrepositionRecord record) {
        try {
            cacheService.cacheLendRecordByLoanLifeToken(lendStep, loanLifeToken, record);
        } catch (Exception e) {
            log.info("前置流水记录处理-缓存-全流程记录异常:借款步骤:{}，loanLifeToken:{}，record:{}", lendStep, loanLifeToken, JSONObject.toJSONString(record));
        }
    }

    /**
     * 获取流程记录 - by loanLifeToken
     */
    public LendPrepositionRecord queryAllLendRecord(String lendStep, String loanLifeToken) {
        try {
            return cacheService.queryLendRecordByLoanLifeToken(lendStep, loanLifeToken);
        } catch (Exception e) {
            log.info("前置流水记录处理-获取-全流程记录异常:借款步骤:{}，loanLifeToken:{}", lendStep, loanLifeToken);
        }
        return new LendPrepositionRecord();
    }

    /**
     * 试算流程-通过loanLifeToken串联：记录是否触发试算
     */
    public void storageSchemeRecord(String loanLifeToken) {
        try {
            LendPrepositionRecord record = new LendPrepositionRecord();
            record.setUid(ParameterThreadLocal.getUid());
            record.setBizSerial(loanLifeToken);
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            record.setIsTrialScheme("1");
            record.setAppChannel(ParameterThreadLocal.getRequestChannel());
            cacheAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken, record);
        } catch (Exception e) {
            log.info("前置流水记录处理-缓存-是否触发试算异常:借款步骤:{}，loanLifeToken:{}", TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
        }
    }


    /**
     * 试算流程-通过loanLifeToken串联:记录是否带优惠券触发试算
     */
    public void storageCouponSchemeRecord(String couponId, boolean useCoupon, CouponDto couponDto, String loanLifeToken) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            if (null == couponDto || StringUtil.isNullOrEmpty(couponId)) {
                record.setIsTrialSchemeWithCoupon("0");
            } else if (useCoupon && StringUtil.isNotEmpty(couponId)) {
                record.setIsTrialSchemeWithCoupon("1");
            }
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            cacheAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken, record);
        } catch (Exception e) {
            log.info("前置流水记录处理-缓存-是否带优惠券触发试算异常:借款步骤:{}，loanLifeToken:{}", TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
        }
    }


    /**
     * 轻资产重构-特殊字段记录-借款第一步 新撮合
     */
    public void storageLightLendRecordForTryLendV2(String accountType, LendMatchV2Resp lendMatch, String loanLifeToken) {
        try {
            if (!AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
                return;
            }
            if (!(1 == configs.getLendV3Gray() && 1 == configs.getLightLendGray())) {
                return;
            }
            if (null == lendMatch) {
                return;
            }
            if (null == lendMatch.getLightLendInfo()) {
                return;
            }
            LightLendInfo lightLendInfo = lendMatch.getLightLendInfo();
            cn.caijiajia.lendengine.common.bo.BankInfoBo bankInfoBo = lightManageService.getBankInfoByBankV2(lendMatch, null);
            LendPrepositionRecord record = queryRecord();
            record.setLendStep(LEND_STEP_TRY_LEND);
            record.setLoanAllow(lightLendInfo.getLoanAllow());
            record.setReasonLoanAllow(lightLendInfo.getLoanMsg());
            record.setLoanList(JSON.toJSONString(lightManageService.getAllLightBanksV2(lendMatch)));
            record.setBanksInfoFBsyType(lightLendInfo.getAssetBank());
            record.setBanksInfoFLoanType(bankInfoBo == null ? "" : bankInfoBo.getRepayType());
            record.setBanksInfoFCornerMark(bankInfoBo == null ? "" : bankInfoBo.getCornerMark());
            record.setBanksInfoFEbable(bankInfoBo == null ? "" : bankInfoBo.getStatus());
            record.setBanksInfoFAccountType(bankInfoBo == null ? "" : bankInfoBo.getAccountType());
            record.setBanksInfoFAvailableLimit(bankInfoBo == null ? "" : String.valueOf(bankInfoBo.getAvailableLimit()));
            //根据 r_i 放缓存中
            storageRecord(record);
        } catch (Exception e) {
            log.info("借款第一步-记录-轻资产重构特殊字段(新撮合):{}，loanLifeToken:{}", ParameterThreadLocal.getRequestId(), loanLifeToken);
        }
    }

    /**
     * 轻资产重构-特殊字段记录-借款第二步(新撮合)
     */
    public void storageLightLendRecordForTrialSchemeV2(String bank, String loanLifeToken) {
        try {
            LendMatchV2Resp lendMatchV2Resp = cacheService.queryLendMatchV2(loanLifeToken);
            //获取轻资产缓存数据
            cn.caijiajia.lendengine.common.bo.BankInfoBo bankInfoBo = lightManageService.getBankInfoByBankV2(lendMatchV2Resp, bank);
            LightLendInfo lightLendInfo = lendMatchV2Resp.getLightLendInfo();

            //新起一行重新记录试算环节
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            record.setLoanAllow(lightLendInfo.getLoanAllow());
            record.setReasonLoanAllow(lightLendInfo.getLoanMsg());
            record.setLoanList(JSON.toJSONString(lightManageService.getAllLightBanksV2(lendMatchV2Resp)));
            record.setBanksInfoFBsyType(lightLendInfo.getAssetBank());
            record.setBanksInfoFLoanType(bankInfoBo == null ? "" : bankInfoBo.getRepayType());
            record.setBanksInfoFCornerMark(bankInfoBo == null ? "" : bankInfoBo.getCornerMark());
            record.setBanksInfoFEbable(bankInfoBo == null ? "" : bankInfoBo.getStatus());
            record.setBanksInfoFAccountType(bankInfoBo == null ? "" : bankInfoBo.getAccountType());
            record.setBanksInfoFAvailableLimit(bankInfoBo == null ? "" : String.valueOf(bankInfoBo.getAvailableLimit()));
            cacheAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken, record);
        } catch (Exception e) {
            log.info("借款第二步-记录-轻资产重构特殊字段(新撮合):{}，loanLifeToken:{}", ParameterThreadLocal.getRequestId(), loanLifeToken);
        }
    }

    /**
     * 试算流程-通过loanLifeToken串联:记录用户的金额、期数、还款方式
     */
    public void storageAmountRecord(TrialSchemeV2Req req) {
        try {
            String loanLifeToken = req.getLoanLifeToken();
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            record.setLendAmount(String.valueOf(req.getLendAmount()));
            record.setRepayType(req.getRepaymentWayType());
            record.setStage(String.valueOf(req.getStage()));
            record.setCouponId(req.getCouponId());
            record.setLendCardId(req.getLendCardId());
            record.setRepayCardId(req.getRepayCardId());
            record.setPayWay(req.getRepaymentWayType());
            record.setVipCode(req.getVipProductCode());
            record.setVipSelect(req.getSelectVipProduct());
            CardVo cardVo = defaultSetCardService.queryCardByCardId(req.getUid(), req.getLendCardId());
            record.setLendCardBank(cardVo == null ? null : cardVo.getCardName());
            if (BooleanUtils.isTrue(req.getAmountOverSecondReRouteFlag())) {
                record.setProductCd(PRODUCT_CD_TRIAL_SCHEME_SECOND);
            }
            cacheAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken, record);
        } catch (Exception e) {
            log.info("借款第二步-记录用户的金额、期数、还款方式:loanLifeToken-{}", req.getLoanLifeToken());
        }
    }

    /**
     * 试算流程-通过loanLifeToken串联:记录用户的可用卡数量
     */
    public void storageSchemeSupportCardTotalRecord(String loanLifeToken, Integer creditSum, Integer debitSum) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            record.setUid(ParameterThreadLocal.getUid());
            record.setBizSerial(loanLifeToken);
            record.setSchemeSupportDebitCardTotal(StringUtil.isNotEmptyToString(debitSum));
            record.setSchemeSupportCreditCardTotal(StringUtil.isNotEmptyToString(creditSum));
            cacheAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken, record);
        } catch (Exception e) {
            log.info("借款第二步-记录用户的可用卡数量:loanLifeToken-{}", loanLifeToken);
        }
    }

    /**
     * 试算流程-通过loanLifeToken串联:记录试算后的信息
     */
    public void storageLendSchemeRecord(LendSchemeTrailResp resp, String loanLifeToken, AssetBo assetBo, TrialSchemeV2Req req) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            //年化利率待定
            record.setYearRate(resp.getCustomerIRRPreposition() == null ? null : resp.getCustomerIRRPreposition().toString());
            //productCd待定
            record.setAssetBank(assetBo.getAssetBank());
            record.setAssetId(assetBo.getAssetId());
            record.setRiskIrr(resp.getRiskPricing() == null ? null : resp.getRiskPricing().toString());
            record.setEquitySelectStep(req.getEquitySelectStep());
            record.setSureEquity(req.getHasSelectedEquity());
            record.setCanUseEquity(cacheService.queryCanUseEquity(loanLifeToken));
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            record.setTwentyFourTrialGray(resp.getTwentyFourTrialGray());
            cacheAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken, record);
        } catch (Exception e) {
            log.info("借款第二步-记录试算后的信息:loanLifeToken-{}", loanLifeToken);
        }
    }

    /**
     * 试算流程-通过loanLifeToken串联:记录收入、婚姻、公司、借款降息相关
     */
    public void storageIncomeAndMoreRecord(UsersDiscountInfo usersDiscountInfo, IncomeInfo incomeInfo, MarriageInfo marriageInfo, CompanyInfo companyInfo, String loanLifeToken) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            if (null != usersDiscountInfo) {
                record.setIsTotalPremiumOffers("1");
            } else {
                record.setIsTotalPremiumOffers("0");
            }
            if (null != incomeInfo) {
                record.setIsIncome("1");
            } else {
                record.setIsIncome("0");
            }
            if (null != marriageInfo) {
                record.setIsMarried("1");
            } else {
                record.setIsMarried("0");
            }
            if (null != companyInfo) {
                record.setIsCompany("1");
            } else {
                record.setIsCompany("0");
            }
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            cacheAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken, record);
        } catch (Exception e) {
            log.info("借款第二步-记录收入、婚姻、公司、借款降息相关:loanLifeToken-{}", loanLifeToken);
        }
    }

    /**
     * 试算组件化流程-通过loanLifeToken串联:记录收入、婚姻、公司、借款降息相关
     */
    public void storageLayoutIncomeAndMoreRecord(IncomeInfo incomeInfo, MarriageInfo marriageInfo, CompanyInfo companyInfo, String loanLifeToken) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            if (null != incomeInfo) {
                record.setIsIncome("1");
            } else {
                record.setIsIncome("0");
            }
            if (null != marriageInfo) {
                record.setIsMarried("1");
            } else {
                record.setIsMarried("0");
            }
            if (null != companyInfo) {
                record.setIsCompany("1");
            } else {
                record.setIsCompany("0");
            }
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            cacheAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken, record);
        } catch (Exception e) {
            log.info("借款第二步-记录收入、婚姻、公司:loanLifeToken-{}", loanLifeToken);
        }
    }

    /**
     * 试算组件化流程-通过loanLifeToken串联:记录借款降息相关
     */
    public void storageDiscountRecord(UsersDiscountInfo usersDiscountInfo, String loanLifeToken) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            if (null != usersDiscountInfo) {
                record.setIsTotalPremiumOffers("1");
            } else {
                record.setIsTotalPremiumOffers("0");
            }
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            cacheAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken, record);
        } catch (Exception e) {
            log.info("借款第二步-记录借款降息相关:loanLifeToken-{}", loanLifeToken);
        }
    }

    /**
     * 试算流程-通过loanLifeToken串联:是否展示职业信息
     */
    public void storageUserOccupationRecord(UserProfessionBo userProfessionBo, String loanLifeToken) {
        String isProfession = "";
        try {
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            if (userProfessionBo == null) {
                isProfession = "0";
            } else {
                isProfession = "1";
            }
            record.setIsProfession(isProfession);
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            cacheAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken, record);
        } catch (Exception e) {
            log.info("借款第二步-是否展示职业信息:IsProfession-{},loanLifeToken-{}", isProfession, loanLifeToken);
        }
    }

    /**
     * 试算流程-通过loanLifeToken串联:记录成功是否成功试算
     */
    public void storageSuccessSchemeRecord(String loanLifeToken, LendPrepositionRecordParamsBo recordParams) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            String lendType = cacheService.getLendType(loanLifeToken);
            record.setIsTrialSchemeSuccess("1");
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            record.setLendType(lendType);
            if (LendTypeEnum.isLightPreLoan(lendType)) {
                record.setHasLightAccount(BooleanUtils.isTrue(cacheService.queryLightPreLoanHasOpen(loanLifeToken)) ? "1" : "0");
            }
            if (Objects.nonNull(recordParams)) {
                record.setNeedSelectContract(recordParams.getNeedSelectContract());
            }
            sendMetricsLoggerForTrialScheme(record);
        } catch (Exception e) {
            log.info("借款第二步-记录是否成功试算:IsTrialSchemeSuccess-{},loanLifeToken-{}", "成功", loanLifeToken);
        }
    }

    /**
     * 试算流程-LE路由返回异常码记录-借款第二步
     */
    public void lendRouteExceptionCodeRecordForTrialScheme(Integer respCode, String respMsg, String loanLifeToken) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            record.setReasonCode(String.valueOf(respCode));
            record.setReasonDesc(respMsg);
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            record.setAssetBank(cacheService.getAssetBank(loanLifeToken));
            record.setAssetId(cacheService.getAssetProductId(loanLifeToken));
            sendMetricsLoggerForTrialScheme(record);
        } catch (Exception e) {
            log.info(String.format("借款试算流水记录处理-LE路由返回异常码记录异常:reqId{%s}", ParameterThreadLocal.getRequestId()));
        }
    }

    /**
     * 试算流程-LE未路由出资方-借款第二步
     */
    public void lendRouteNullRecordForTrialScheme(Integer respCode, String respMsg, String loanLifeToken) {
        try {
            if (null == respCode) {
                respCode = 1874;
            }
            if (StringUtil.isNullOrEmpty(respMsg)) {
                respMsg = "LE未路由出资方";
            } else {
                respMsg = respMsg + "#LE未路由出资方";
            }
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            record.setReasonCode(String.valueOf(respCode));
            record.setReasonDesc(respMsg);
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            record.setAssetBank(null);
            record.setAssetId(null);
            sendMetricsLoggerForTrialScheme(record);
        } catch (Exception e) {
            log.info(String.format("借款试算流水记录处理-LE未路由出资方记录异常:reqId{%s}", ParameterThreadLocal.getRequestId()));
        }
    }

    /**
     * 借款提交流程-初始化记录-借款第三步
     */
    public void lendSubmitInitRecord(PreLendV2Req req, boolean Intercept, String errorMessage, String reasonCode) {
        String loanLifeToken = req.getLoanLifeToken();
        String couponId = req.getCouponId();
        try {
            LendPrepositionRecord record = new LendPrepositionRecord();
            if (BooleanUtils.isTrue(req.getLendV5Flag())) {
                record.setLendProcessVersion("5");
            } else {
                record.setLendProcessVersion("4");
            }
            record.setSubmitLendAmount(String.valueOf(req.getLendAmount()));
            record.setUid(ParameterThreadLocal.getUid());
            record.setCjjId(ParameterThreadLocal.getCjjId());
            record.setOsType(ParameterThreadLocal.getOs());
            record.setBorrowVersion(String.valueOf(ParameterThreadLocal.getBorrowVersion()));
            record.setInnVer(StringUtil.IntegerToString(ParameterThreadLocal.getIv()));
            record.setBizSerial(loanLifeToken);
            record.setLendStep(LEND_STEP_PRE_LEND);
            record.setIsSubmit("1");
            if (StringUtil.isNotEmpty(couponId)) {
                record.setIsSubmitWithCoupon("1");
            } else {
                record.setIsSubmitWithCoupon("0");
            }
            record.setAssetBank(cacheService.getAssetBank(loanLifeToken));
            record.setAssetId(cacheService.getAssetProductId(loanLifeToken));
            String lendType = cacheService.getLendType(loanLifeToken);
            record.setLendType(lendType);
            if (LendTypeEnum.isLightPreLoan(lendType)) {
                record.setHasLightAccount(BooleanUtils.isTrue(cacheService.queryLightPreLoanHasOpen(loanLifeToken)) ? "1" : "0");
            }
            if (Intercept) {
                record.setReasonDesc(errorMessage);
                record.setReasonCode(reasonCode);
                sendMetricsLoggerForPreLend(record);
            } else {
                cacheAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第二步-初始化记录:couponId{},loanLifeToken{}", couponId, loanLifeToken);
        }

    }

    /**
     * 借款提交流程-协议-借款第三步
     */
    public void lendSubmitAgreementRecord(String needSelectContract, PbcAgreementResp resp, String loanLifeToken, boolean needSend) {
        Integer selectContractTim = null;
        try {
            LendPrepositionRecord record = queryAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken);
            record.setLendStep(LEND_STEP_PRE_LEND);
            record.setIsSubmit("1");
            record.setBizSerial(loanLifeToken);
            if (StringUtils.isNotBlank(needSelectContract)) {
                record.setNeedSelectContract(needSelectContract);
            }
            if (resp != null && CollectionUtils.isNotEmpty(resp.getPopContractBeanList())) {
                record.setSelectContractTim(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            } else {
                record.setSelectContractTim(null);
            }
            if (needSend) {
                sendMetricsLoggerForPreLend(record);
            } else {
                cacheAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第二步-协议记录:needSelectContract{},selectContractTim{},loanLifeToken{}", needSelectContract, selectContractTim, loanLifeToken);
        }
    }

    /**
     * 借款提交流程-人脸识别-借款第三步
     */
    public void lendSubmitFaceRecord(String needFaceIdentify, String loanLifeToken, boolean needSend) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken);
            record.setLendStep(LEND_STEP_PRE_LEND);
            record.setIsSubmit("1");
            record.setBizSerial(loanLifeToken);
            record.setNeedFaceIdentify(needFaceIdentify);
            if (needSend) {
                sendMetricsLoggerForPreLend(record);
            } else {
                cacheAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第三步-人脸识别记录:needFaceIdentify{},loanLifeToken{}", needFaceIdentify, loanLifeToken);
        }
    }

    /**
     * 借款提交流程-开户-借款第三步
     */
    public void lendSubmitOpenAccountRecord(String needAccountOpen, String accountOpenTim, String accountOpenStatus, String loanLifeToken, boolean needSend) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken);
            record.setLendStep(LEND_STEP_PRE_LEND);
            record.setIsSubmit("1");
            record.setNeedAccountOpen(needAccountOpen);
            record.setAccountOpenTim(accountOpenTim);
            record.setAccountOpenStatus(accountOpenStatus);
            record.setBizSerial(loanLifeToken);
            if (needSend) {
                sendMetricsLoggerForPreLend(record);
            } else {
                cacheAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第三步-协议记录:needAccountOpen{},accountOpenTim{},loanLifeToken{}", needAccountOpen, accountOpenTim, loanLifeToken);
        }

    }

    /**
     * 借款提交流程-后置补件-借款第三步
     */
    public void lendSubmitSupplementRecord(String needSupplement, String supplementTim, String loanLifeToken, boolean needSend) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken);
            record.setLendStep(LEND_STEP_PRE_LEND);
            record.setIsSubmit("1");
            record.setNeedSupplement(needSupplement);
            record.setSupplementTim(supplementTim);
            record.setBizSerial(loanLifeToken);
            if (needSend) {
                sendMetricsLoggerForPreLend(record);
            } else {
                cacheAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第三步-后置补件:needSupplement{},supplementTim{},loanLifeToken{}", needSupplement, supplementTim, loanLifeToken);
        }

    }

    public String buildErrorMsg(Exception e, String response) {
        LendLogMonitorBo bo = new LendLogMonitorBo();
        bo = (LendLogMonitorBo) logMonitorService.initExceptionMsg(e, JSON.toJSONString(response), bo);
        return StringUtil.isNotEmpty(bo.getRespMsg()) ? bo.getRespMsg() : bo.getDevMsg();
    }

    /**
     * 借款提交流程-提交拦截-借款第三步
     */
    public void lendSubmitInterceptRecord(String errorMessage, String loanLifeToken, boolean needSend, String reasonCode) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken);
            record.setLendStep(LEND_STEP_PRE_LEND);
            record.setIsSubmit("1");
            record.setReasonDesc(errorMessage);
            record.setReasonCode(reasonCode);
            record.setSubmitLeStatus("fail");
            record.setBizSerial(loanLifeToken);
            if (needSend) {
                sendMetricsLoggerForPreLend(record);
            } else {
                cacheAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第三步-提交拦截:errorMessage{},loanLifeToken{}", errorMessage, loanLifeToken);
        }
    }

    /**
     * 借款提交流程-动码-借款第三步
     */
    public void lendSubmitVCodeRecord(String vCodeMobile, String loanLifeToken, boolean needSend) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken);
            record.setBizSerial(loanLifeToken);
            record.setVCodeMobile(vCodeMobile);
            record.setLendStep(LEND_STEP_PRE_LEND);
            if (needSend) {
                sendMetricsLoggerForPreLend(record);
            } else {
                cacheAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第三步-动码记录:vCodeMobile{},loanLifeToken{}", vCodeMobile, loanLifeToken);
        }

    }

    /**
     * 借款确认流程-动码-借款第三步
     */
    public void lendConfirmVCodeRecord(String vCodeVerifyTim, String vCodeSendSuccess, String loanLifeToken, boolean needSend) {
        try {
            LendPrepositionRecord record = new LendPrepositionRecord();
            record.setBizSerial(loanLifeToken);
            record.setLendStep(LEND_STEP_PRE_LEND);
            record.setVCodeVerifyTim(vCodeVerifyTim);
            record.setVCodeSendSuccess(vCodeSendSuccess);
            record.setBizSerial(loanLifeToken);
            if (needSend) {
                sendMetricsLoggerForLendConfirm(record);
            } else {
                cacheAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第四步-动码记录:vCodeVerifyTim{},vCodeSendSuccess{},loanLifeToken{}", vCodeVerifyTim, vCodeSendSuccess, loanLifeToken);
        }

    }

    /**
     * 借款确认流程-交易密码相关-借款第四步
     */
    public void lendConfirmPassWordRecord(String needPassWord, String passWordFailReason, String passWordStatus, String passWordUpdateDate, String loanLifeToken, boolean needSend) {
        try {
            LendPrepositionRecord record = new LendPrepositionRecord();
            record.setIsConfirm("是");
            record.setBizSerial(loanLifeToken);
            record.setLendStep(LEND_STEP_CONFIRM_LEND);
            record.setNeedPassWord(needPassWord);
            record.setPassWordFailReason(passWordFailReason);
            record.setPassWordStatus(passWordStatus);
            record.setPassWordUpdateDate(passWordUpdateDate);
            if (needSend) {
                sendMetricsLoggerForLendConfirm(record);
            } else {
                cacheAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第四步-交易密码相关记录:needPassWord{},passWordFailReason{},passWordStatus{},passWordUpdateDate{},loanLifeToken{}", needPassWord, passWordFailReason, passWordStatus, passWordUpdateDate, loanLifeToken);
        }
    }

    /**
     * 借款确认流程-借款结果-借款第四步
     */
    public void lendConfirmResultRecord(Integer lendAmount, String confirmSuccessTim, String confirmStatus, String orderNo, String loanLifeToken, boolean needSend) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken);
            record.setBizSerial(loanLifeToken);
            record.setLendStep(LEND_STEP_CONFIRM_LEND);
            record.setConfirmStatus(confirmStatus);
            record.setOrderNo(orderNo);
            record.setLendAmount(StringUtil.isNotEmptyToString(lendAmount));
            if (needSend) {
                sendMetricsLoggerForLendConfirm(record);
            } else {
                cacheAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第四步-借款结果记录:confirmSuccessTim{},orderNo{},loanLifeToken{}", confirmSuccessTim, orderNo, loanLifeToken);
        }
    }

    /**
     * 借款确认流程-确认购买权益
     */
    public void lendConfirmSureEquityRecord(String loanLifeToken, Boolean sureEquity, String equityProductCd, String equitySelectStep, String scene) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken);
            record.setBizSerial(loanLifeToken);
            record.setSureEquity(sureEquity);
            record.setEquityProductCd(equityProductCd);
            record.setEquitySelectStep(equitySelectStep);
            record.setEquityBuyScene(scene);
            cacheAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken, record);
        } catch (Exception e) {
            log.info("借款第四步-借款结果记录:sureEquity{},loanLifeToken{}", sureEquity, loanLifeToken, e);
        }
    }

    /**
     * 权益召回购买记录
     *
     * @param loanLifeToken    借款流水号
     * @param sureEquity       是否购买
     * @param equityProductCd  权益产品编号
     * @param equitySelectStep 权益勾选步骤
     * @param scene            场景
     */
    public void sureEquityRecord(String loanLifeToken, Boolean sureEquity, String equityProductCd, String equitySelectStep, String scene) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken);
            record.setBizSerial(loanLifeToken);
            record.setLendStep(LEND_STEP_SURE_EQUITY);
            record.setSureEquity(sureEquity);
            record.setEquityProductCd(equityProductCd);
            record.setEquitySelectStep(equitySelectStep);
            record.setEquityBuyScene(scene);
            record.setAppChannel(ParameterThreadLocal.getRequestChannel());
            record.setCreatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            record.setUpdatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            setParamBase(record);
            MetricsLogger.logJson("lend_preposition_record", record);
        } catch (Exception e) {
            log.info("借款第四步-借款结果记录:sureEquity{},loanLifeToken{}", sureEquity, loanLifeToken, e);
        }
    }


    /**
     * 借款确认流程-借款资料项-借款第四步
     */
    public void lendConfirmItemRecord(ConfirmLendV2Req req, boolean needSend) {
        String loanLifeToken = req.getLoanLifeToken();
        try {
            LendPrepositionRecord record = queryAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken);
            record.setBizSerial(loanLifeToken);
            record.setLendStep(LEND_STEP_CONFIRM_LEND);
            if (MapUtils.isNotEmpty(req.getMarriageStatus())) {
                record.setIsSubmitWithMarriage("1");
            } else {
                record.setIsSubmitWithMarriage("0");
            }
            if (MapUtils.isNotEmpty(req.getIncome())) {
                record.setIsSubmitWithIncome("1");
            } else {
                record.setIsSubmitWithIncome("0");
            }
            if (StringUtil.isNotEmpty(req.getCompany())) {
                record.setIsSubmitWithCompany("1");
            } else {
                record.setIsSubmitWithCompany("0");
            }
            if (MapUtils.isNotEmpty(req.getUserProfessionMap())) {
                record.setIsSubmitWithOccupation("1");
            } else {
                record.setIsSubmitWithOccupation("0");
            }
            record.setUsageOfLoan(req.getLendPurposeLabel());
            if (needSend) {
                sendMetricsLoggerForLendConfirm(record);
            } else {
                cacheAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第四步-借款资料项记录:loanLifeToken{}", loanLifeToken);
        }

    }

    /**
     * 借款确认流程-借款最终结果-重资产借款第四步
     */
    public void heavyLendConfirmResultRecord(String loanLifeToken) {
        try {
            String accountType = cacheService.getAccountType(loanLifeToken);
            if (AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
                return;
            }
            LendPrepositionRecord record = queryAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken);
            record.setBizSerial(loanLifeToken);
            record.setLendStep(LEND_STEP_CONFIRM_LEND);
            record.setIsSubmitAndConfirmByHeavy("1");
            sendMetricsLoggerForLendConfirm(record);
        } catch (Exception e) {
            log.info("借款第四步-重资产借款结果记录异常");
        }
    }

    /**
     * 资方H5跳转埋点记录 REQ-34771
     */
    public void lendConfirmFundH5RedirectRecord(String loanLifeToken, boolean needRedirect) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken);
            record.setNeedFundH5Redirect(String.valueOf(needRedirect));
            cacheAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken, record);
        } catch (Exception e) {
            log.info("借款第四步-资方H5跳转埋点记录异常, loanLifeToken={}", loanLifeToken);
        }
    }

    /**
     * 借款确认流程-借款最终结果-借款第四步
     */
    public void lendConfirmResultFinalRecord(ConfirmLendV2Req req, String confirmSuccessTim, String loanLifeToken, boolean needSend) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken);
            record.setBizSerial(loanLifeToken);
            record.setLendStep(LEND_STEP_CONFIRM_LEND);
            record.setConfirmSuccessTim(confirmSuccessTim);
            if (MapUtils.isNotEmpty(req.getMarriageStatus())) {
                record.setIsSubmitWithMarriage("1");
            } else {
                record.setIsSubmitWithMarriage("0");
            }
            if (MapUtils.isNotEmpty(req.getIncome())) {
                record.setIsSubmitWithIncome("1");
            } else {
                record.setIsSubmitWithIncome("0");
            }
            if (StringUtil.isNotEmpty(req.getCompany())) {
                record.setIsSubmitWithCompany("1");
            } else {
                record.setIsSubmitWithCompany("0");
            }
            if (MapUtils.isNotEmpty(req.getUserProfessionMap())) {
                record.setIsSubmitWithOccupation("1");
            } else {
                record.setIsSubmitWithOccupation("0");
            }
            record.setUsageOfLoan(req.getLendPurposeLabel());
            if (needSend) {
                sendMetricsLoggerForLendConfirm(record);
            } else {
                cacheAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第四步-借款结果记录:confirmSuccessTim{},loanLifeToken{}", confirmSuccessTim, loanLifeToken);
        }
    }

    /**
     * 借款确认流程-借款确认拦截-借款第四步
     */
    public void lendConfirmInterceptRecord(String errorMessage, String loanLifeToken, boolean needSend, String reasonCode) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken);
            record.setLendStep(LEND_STEP_CONFIRM_LEND);
            record.setReasonDesc(errorMessage);
            record.setReasonCode(reasonCode);
            record.setBizSerial(loanLifeToken);
            if (needSend) {
                sendMetricsLoggerForLendConfirm(record);
            } else {
                cacheAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第四步-确认拦截:errorMessage{},loanLifeToken{}", errorMessage, loanLifeToken);
        }
    }

    /**
     * 借款第一步流程-根据loanLifeToken缓存借款版本
     */
    public void lendVersionAllRecord(String loanLifeToken) {
        try {
            String lendVersion = cacheService.queryLendVersionByRequestId(ParameterThreadLocal.getRequestId());
            cacheService.cacheLendVersionByLoanLifeToken(loanLifeToken, lendVersion);
        } catch (Exception e) {
            log.info("借款第一步流程-根据loanLifeToken缓存借款版本-异常");
        }
    }

    /**
     * 借款后续流程-根据loanLifeToken获取借款版本
     */
    public String queryLendVersionAll(String loanLifeToken) {
        try {
            return cacheService.queryLendVersionByLoanLifeToken(loanLifeToken);
        } catch (Exception e) {
            log.info("借款后续流程-根据loanLifeToken获取借款版本-异常");
        }
        return null;
    }

    /**
     * 借款第一步流程-根据loanLifeToken缓存轻重标识byLink
     */
    public void accountTypeLinkAllRecord(String loanLifeToken) {
        try {
            String accountType = cacheService.queryAccountTypeLinkByRequestId(ParameterThreadLocal.getRequestId());
            cacheService.cacheAccountTypeLinkByLoanLifeToken(loanLifeToken, accountType);
        } catch (Exception e) {
            log.info("借款第一步流程-根据loanLifeToken缓存缓存轻重标识byLink-异常");
        }
    }

    /**
     * 借款后续流程-根据loanLifeToken获取轻重标识byLink
     */
    public String queryAccountTypeLinkAll(String loanLifeToken) {
        try {
            return cacheService.queryAccountTypeLinkByLoanLifeToken(loanLifeToken);
        } catch (Exception e) {
            log.info("借款后续流程-根据loanLifeToken获取轻重标识byLink-异常");
        }
        return null;
    }

    /**
     * 借款第一步流程-根据loanLifeToken缓存轻重标识byAPI
     */
    public void accountTypeApiAllRecord(String loanLifeToken) {
        try {
            String accountType = cacheService.queryAccountTypeApiByRequestId(ParameterThreadLocal.getRequestId());
            cacheService.cacheAccountTypeApiByLoanLifeToken(loanLifeToken, accountType);
        } catch (Exception e) {
            log.info("借款第一步流程-根据loanLifeToken缓存缓存轻重标识Api-异常");
        }
    }

    /**
     * 借款后续流程-根据loanLifeToken获取轻重标识byAPI
     */
    public String queryAccountTypeApiAll(String loanLifeToken) {
        try {
            return cacheService.queryAccountTypeApiByLoanLifeToken(loanLifeToken);
        } catch (Exception e) {
            log.info("借款后续流程-根据loanLifeToken获取轻重标识byAPI-异常");
        }
        return null;
    }

    /**
     * 借款反欺诈流程-初始化记录-借款第3.5步
     */
    public void lendStrategyInitRecord(String loanLifeToken, Exception ex) {
        try {
            LendLogMonitorBo bo = new LendLogMonitorBo();
            bo = (LendLogMonitorBo) logMonitorService.initExceptionMsg(ex, null, bo);
            LendPrepositionRecord record = new LendPrepositionRecord();
            record.setBizSerial(loanLifeToken);
            record.setLendStep(LEND_STEP_ANTI_FRAUD);
            record.setReasonDesc(bo.getRespMsg() == null ? bo.getDevMsg() : bo.getRespMsg());
            record.setReasonCode(bo.getRespCode());
            record.setAccountTypeApi(queryAccountTypeApiAll(loanLifeToken));
            record.setAccountTypeLink(queryAccountTypeLinkAll(loanLifeToken));
            record.setAssetBank(cacheService.getAssetBank(loanLifeToken));
            record.setAssetId(cacheService.getAssetProductId(loanLifeToken));
            setParamBase(record);
            record.setCreatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            record.setUpdatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            MetricsLogger.logJson("lend_preposition_record", record);
        } catch (Exception e) {
            log.info("借款反欺诈流程-初始化记录:loanLifeToken{}", loanLifeToken, e);
        }

    }

    /**
     * 首借自动试算记录
     *
     * @param req                    请求
     * @param autoTrialSchemeSuccess 是否成功进入自动试算
     * @param autoTrialSchemeRatio   autoTrialSchemeRatio
     */
    public void firstLendRecord(TryLendV2Req req, boolean autoTrialSchemeSuccess, String autoTrialSchemeRatio) {
        FirstLendAutoRecord record = FirstLendAutoRecord.builder().uid(req.getUid()).triggerautotrialscheme(true).autotrialschemesuccess(autoTrialSchemeSuccess).autotrialschemeratio(autoTrialSchemeRatio).createdate(DateUtil.convert2Str(new Date(), DateUtil.ALL_2)).build();
        MetricsLogger.logJson("first_lend_auto_scheme_record", record);
    }

    /**
     * 借款倒计时调用记录
     */
    public void countDownCallRecord(String uid, String loanLifeToken) {
        try {
            LendPrepositionRecord record = new LendPrepositionRecord();
            record.setUid(uid);
            record.setLendStep(LEND_STEP_COUNT_DOWN);
            record.setBizSerial(loanLifeToken);
            record.setIsCallCountDown("1");
            setParamBase(record);
            record.setCreatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            record.setUpdatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            MetricsLogger.logJson("lend_preposition_record", record);
        } catch (Exception e) {
            log.info("借款倒计时调用记录异常");
        }
    }


    /**
     * 补件后类型记录(借款4.0记录)
     *
     * @param lendStep       借款步骤
     * @param loanLifeToken  借款生命周期
     * @param supplementType 补件后类型
     * @param reasonDesc     拦截原因
     * @param code           拦截码
     * @param rbDays         禁申期
     */
    public void recordSupplementType(String lendStep, String loanLifeToken, String supplementType, String reasonDesc, String code, String rbDays) {
        try {
            LendPrepositionRecord record = new LendPrepositionRecord();
            if (TRY_LEND_RECORD_ALL.equals(lendStep)) {
                record = queryRecord();
                record.setPreSupplementType(supplementType);
            }
            if (PRE_LEND_RECORD_ALL.equals(lendStep)) {
                record = queryAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken);
                record.setPostSupplementType(supplementType);
            }
            if (StringUtil.isNotEmpty(rbDays)) {
                record.setRBDeregulationDate(rbDays);
            }
            record.setReasonDesc(reasonDesc);
            record.setReasonCode(code);
            record.setCreatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            record.setUpdatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            record.setAccountTypeApi(queryAccountTypeApiAll(loanLifeToken));
            record.setAccountTypeLink(queryAccountTypeLinkAll(loanLifeToken));
            // 极速借款相关
            String convenientLendV2Version = cacheService.queryConvenientLendV2Version(loanLifeToken);
            if (StringUtil.isNotEmpty(convenientLendV2Version)) {
                record.setConvenientVersion(convenientLendV2Version);
            }
            setParamBase(record);
            MetricsLogger.logJson("lend_preposition_record", record);
        } catch (Exception e) {
            log.info("补件后阻断类型记录异常");
        }
    }

    /**
     * 调用T0接口(借款4.0记录)
     *
     * @param accountType 轻重类型
     */
    public void recordCallT0(String accountType) {
        try {
            LendPrepositionRecord record = new LendPrepositionRecord();
            record.setIsCallT0("1");
            record.setAccountTypeApi(accountType);
            record.setAccountTypeLink(accountType);
            record.setCreatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            record.setUpdatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            setParamBase(record);
            MetricsLogger.logJson("lend_preposition_record", record);
        } catch (Exception e) {
            log.info("补件后阻断类型记录异常");
        }
    }

    /**
     * 借款提交流程-记录调用LE提交接口-借款第三步
     */
    public void lendSubmitLeRecord(String status, String loanLifeToken, boolean needSend) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken);
            record.setLendStep(LEND_STEP_PRE_LEND);
            record.setIsSubmit("1");
            record.setSubmitLeStatus(status);
            record.setBizSerial(loanLifeToken);
            if (needSend) {
                sendMetricsLoggerForPreLend(record);
            } else {
                cacheAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken, record);
            }
        } catch (Exception e) {
            log.info("借款第三步-记录调用LE提交接口:loanLifeToken{}", loanLifeToken);
        }
    }

    /**
     * 极速借款2期流程记录-风险消息接受
     */
    public void storageConvenientV2MessageRecord(String uid, String type, String amount, String stage) {
        try {
            LendPrepositionRecord record = new LendPrepositionRecord();
            record.setUid(uid);
            record.setConvenientMessageType(type);
            if (null != amount) {
                record.setLendAmount(amount);
            }
            if (null != stage) {
                record.setStage(stage);
            }
            record.setCreatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            record.setUpdatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
            setParamBase(record);
            MetricsLogger.logJson("lend_preposition_record", record);
        } catch (Exception e) {
            log.info("极速借款2期流程记录-风险消息接受异常:uid-{}，类型-{}", uid, type);
        }
    }

    /**
     * 处理保存公参数据
     *
     * @param record 前置表Bo
     */
    private void setParamBase(LendPrepositionRecord record) {
        if (StringUtil.isNullOrEmpty(record.getUid())) {
            record.setUid(ParameterThreadLocal.getUid());
        }
        if (StringUtil.isNullOrEmpty(record.getBorrowVersion())) {
            record.setBorrowVersion(StringUtil.IntegerToString(ParameterThreadLocal.getBorrowVersion()));
        }
        if (StringUtil.isNullOrEmpty(record.getCjjId())) {
            record.setCjjId(StringUtil.isNotEmptyToString(ParameterThreadLocal.getCjjId()));
        }
        if (StringUtil.isNullOrEmpty(record.getOsType())) {
            record.setOsType(StringUtil.isNotEmptyToString(ParameterThreadLocal.getOs()));
        }
        if (StringUtil.isNullOrEmpty(record.getInnVer())) {
            record.setInnVer(StringUtil.IntegerToString(ParameterThreadLocal.getIv()));
        }
        if (StringUtil.isNullOrEmpty(record.getAppChannel())) {
            record.setAppChannel(StringUtil.isNotEmptyToString(ParameterThreadLocal.getRequestChannel()));
        }
        try {
            // 因场景不同，存在从缓存中获取不到业务类型
            if (StringUtil.isNotEmpty(record.getBizSerial())) {
                String bizType = cacheService.getBizType(record.getBizSerial());
                record.setBsyType(bizType);
            }
        } catch (Exception e) {
            log.info("前置表基础参数未获取到bizType:loanLifeToken-{}", record.getBizSerial(), e);
        }
    }


    /**
     * 存储路由信息记录。
     * 该方法用于在试算方案阶段记录用户的期数和还款方式选择，为后续业务操作提供必要信息。
     *
     * @param loanLifeToken         用户的贷款生命周期令牌，用于唯一标识用户。
     * @param routeStage            路由阶段标识，用于记录用户当前所在的路由阶段。
     * @param routeRepaymentWayType 还款方式类型，用于记录用户选择的还款方式。
     */
    public void storageRouteInfoRecord(String loanLifeToken, String routeStage, String routeRepaymentWayType) {
        try {
            // 根据loanLifeToken查询所有的借贷记录。
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            // 设置当前记录的借贷步骤为试算方案阶段。
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            // 设置路由阶段。
            record.setRoutestage(routeStage);
            // 设置还款方式类型。
            record.setRouterepaytype(routeRepaymentWayType);
            // 设置降级标记为1，表示记录已经降级处理。
            record.setDowngrading("1");
            // 将更新后的借贷记录缓存起来。
            cacheAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken, record);
            log.info("逻辑梳理与专项优化: 路由发生降级");
        } catch (Exception e) {
            // 如果发生异常，记录日志信息，包括loanLifeToken，用于问题排查。
            log.info("借款第二步-记录用户的路由后的期数、还款方式:loanLifeToken-{}", loanLifeToken);
        }
    }

    /**
     * 记录借款确认会员勾选信息
     *
     * @param loanLifeToken 借款流水号
     * @param vipInfo       勾选的会员信息
     */
    public void recordSureLendVipSelectInfo(String loanLifeToken, VipInfo vipInfo) {
        LendPrepositionRecord record = queryAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken);
        record.setBizSerial(loanLifeToken);
        record.setLendStep(LEND_STEP_CONFIRM_LEND);
        record.setVipCode(vipInfo.getVipProduct());
        record.setVipSelect(true);
        record.setEquitySelectStep(vipInfo.getSelectStep());
        record.setEquityBuyScene(vipInfo.getScene());
        cacheAllLendRecord(CONFIRM_LEND_RECORD_ALL, loanLifeToken, record);
    }

    /**
     * 轻资产试算资方异常埋点日志
     *
     * @param loanLifeToken  借款流水
     * @param trialErrorInfo 试算异常
     */
    public void recordLightTrialErrorInfo(String loanLifeToken, TrialErrorInfo trialErrorInfo) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(TRIAL_SCHEME_RECORD_ALL, loanLifeToken);
            record.setBizSerial(loanLifeToken);
            if (trialErrorInfo != null) {
                record.setLightTrialErrorCode(trialErrorInfo.getCode());
                record.setLightTrialStandardErrorCode(trialErrorInfo.getStandardErrorCode());
                record.setLightTrialFundErrorMessage(trialErrorInfo.getMessage());
            }
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);
            sendMetricsLoggerForTrialScheme(record);
        } catch (Exception e) {
            log.info("借款第二步-轻资产试算异常:loanLifeToken{}", loanLifeToken);
        }
    }

    // ========== REQ-34839 息费明细改造：数据记录方法 ==========

    /**
     * 记录路由资方列表信息（REQ-34839）
     *
     * @param loanLifeToken   借款流水号
     * @param routeAssetList  路由资方列表
     * @param needCostDetailShow 是否展示息费明细弹窗 (1/0)
     * @param showAssetList   外露展示资方列表
     */
    public void storageCostDetailRecord(String loanLifeToken, String routeAssetList,
                                        String needCostDetailShow, String showAssetList) {
        storageCostDetailRecord(loanLifeToken, routeAssetList, needCostDetailShow, showAssetList, null);
    }

    /**
     * 记录路由资方列表信息 + 弹窗展示形态（REQ-35108）
     *
     * @param loanLifeToken      借款流水号
     * @param routeAssetList     路由资方列表
     * @param needCostDetailShow 是否展示息费明细弹窗 (1/0)
     * @param showAssetList      外露展示资方列表
     * @param costDetailShowType 弹窗展示形态：combine 融合 / separate 分区确认，可空（不展示时）
     */
    public void storageCostDetailRecord(String loanLifeToken, String routeAssetList,
                                        String needCostDetailShow, String showAssetList, String costDetailShowType) {
        try {
            LendPrepositionRecord record = queryAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken);
            record.setRoutedAssetList(routeAssetList);
            record.setNeedCostDetailShow(needCostDetailShow);
            record.setShowAssetList(showAssetList);
            record.setCostDetailShowType(costDetailShowType);
            cacheAllLendRecord(PRE_LEND_RECORD_ALL, loanLifeToken, record);
            log.info("REQ-34839 storageCostDetailRecord loanLifeToken={}, needShow={}, showList={}, showType={}",
                    loanLifeToken, needCostDetailShow, showAssetList, costDetailShowType);
        } catch (Exception e) {
            log.info("REQ-34839 storageCostDetailRecord error, loanLifeToken={}", loanLifeToken, e);
        }
    }
}
