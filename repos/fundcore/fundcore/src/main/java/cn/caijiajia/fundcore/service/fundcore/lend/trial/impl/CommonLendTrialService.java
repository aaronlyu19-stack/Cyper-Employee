package cn.caijiajia.fundcore.service.fundcore.lend.trial.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.LendSparklingModule;
import cn.caijiajia.bankgateway.common.bo.*;
import cn.caijiajia.bankgateway.common.req.StageOrderTrialReq;
import cn.caijiajia.bankgateway.common.resp.StageOrderTrialResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundcore.bo.common.FundAmcTrialInfo;
import cn.caijiajia.fundcore.bo.common.FundEquityTrialInfo;
import cn.caijiajia.fundcore.bo.common.LendTrialBo;
import cn.caijiajia.fundcore.bo.common.LendTrialResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditChangeDto;
import cn.caijiajia.fundcore.bo.obtaindata.AnnualInterestReq;
import cn.caijiajia.fundcore.bo.track.LightAssetEquityTrialTrackBO;
import cn.caijiajia.fundcore.bo.validate.StageOrderTrialValidationBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.infrustracture.mq.producer.DockingProducer;
import cn.caijiajia.fundcore.infrustracture.mq.producer.EventTrackingProducer;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.InputItemReqResolverService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.ILendTrialService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.AnnotationValidateUtils;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 通用还款计划试算
 *
 * @Author wangjingyuan
 * @Date 2019-07-21 09:58
 * @Version 1.0
 **/
@Slf4j
@Service
public class CommonLendTrialService implements ILendTrialService {

    private static final String AMOUNT_ERROR_CODE = "500";

    private static final String IS_ALL_CREDIT_LIMIT_TRIAL = "isAllCreditLimitTrial";

    @Autowired
    private Configs configs;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private DockingProducer dockingProducer;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private RateService rateService;

    @Resource
    private CreditInfoService creditInfoService;

    @Autowired
    private InputItemReqResolverService inputItemReqResolverService;
    @Autowired
    private LightAssetCreditService lightAssetCreditService;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private EventTrackingProducer eventTrackingProducer;
    @Autowired
    private FundWorkshopConfigClient workshopConfigClient;

    /**
     * 还款计划试算
     *
     * @param trialReq 还款计划试算请求报文
     * @return 还款计划试算响应报文
     */
    @Override
    public StageOrderTrialResp makeStageOrderTrial(StageOrderTrialReq trialReq) {
        // 请求参数合规性校验
        validateParam(trialReq);
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(trialReq.getUid());
        String bank = trialReq.getBank();
        JSONObject dataJson = obtainDataService.obtainDate(trialReq.getBank(), ObtainTypeEnum.LOAN_TRIAL, trialReq);
        CreditInfo info = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(trialReq.getUid()).bank(trialReq.getBank())
                .assetId(trialReq.getAssetId()).build());
        if (dataJson == null) {
            dataJson = new JSONObject();
        }
        dataJson.put("creditInfo", info);
        dataJson.put("costOfCapital", getCostOfCapital(bank, trialReq.getAssetId(), trialReq.getStage()));
        dataJson.put("discountRate", trialReq.getDiscountRate());
        dataJson.put("validationLog", validationLogService.getValidationLog(trialReq.getUid(), CardBindStatus.SUCCESS));
        LendTrialBo lendTrialBo = LendTrialBo.builder()
                // TODO 未创建，如果需要使用需先申请sequence
                .requestNo(sequenceUtil.getSeqNo(bank, BizSupportEnum.LEND_TRIAL))
                .trialDate(new Date())
                .channel(configs.getChannel().get(bank))
                .idCardNo(userApplyInfoResp.getIdentificationNo())
                .uid(trialReq.getUid())
                .loanAmount(trialReq.getAmount())
                .stageNo(trialReq.getStage())
                .uid(trialReq.getUid())
                .annualRate(getAnnualRate(trialReq))
                .data(dataJson)
                .assetId(trialReq.getAssetId())
                .trialReq(trialReq)
                .build();
        String openId = creditInfoService.obtainFundOpenId(CreditInfoCondition.builder()
                .uid(trialReq.getUid())
                .bank(trialReq.getBank()).assetId(trialReq.getAssetId()).build());
        lendTrialBo.setBankAccountNo(openId);
        //试算校验
        if (configs.getBankAssetidList().containsKey(IS_ALL_CREDIT_LIMIT_TRIAL) && configs.getBankAssetidList().get(IS_ALL_CREDIT_LIMIT_TRIAL).contains(bank)) {
            isAllCreditLimitTrial(trialReq.getAmount(), info);
        }
        LendTrialResult resp = fundGatewayAdaptor.sendMsg(trialReq.getBank(), TransCodeEnum.LEND_TRIAL, JSONObject.toJSONString(lendTrialBo),
                LendTrialResult.class);
        if (resp == null || !Objects.equals(StatusEnum.SUCCESS, resp.getStatus())) {
            //sensorsDataService.sendLoanTrialFailedMsg(trialReq, resp);
            String retMsg = resp == null ? "" : resp.getRetMsg();
            if (resp != null && StringUtils.isNotBlank(resp.getRetCode()) && AMOUNT_ERROR_CODE.equals(resp.getRetCode())) {
                throw new CjjClientException(ErrorResponse.LEND_AMOUNT_ERROR_CODE, retMsg);
            }
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, retMsg);
        } else {
            // 将试算放入缓存，并设置过期时间
            redisSerivce.setCache(String.format(ContractConstant.LEND_TRIAL_CACHE_TEMPLATE, trialReq.getBank(), trialReq.getUid()), JSONObject.toJSONString(resp));
            // 这里是指支持轻资产试算的资方
            List<StageOrderTrialResp.StagePlan> stagePlans = resp.getStagePlans();
            Integer totalAmount = stagePlans.stream().map(StageOrderTrialResp.StagePlan::getAmount).reduce((p1, p2) -> p1 + p2).orElse(0);
            // 轻资产试算接口的客户利率，实时拿，实时更新redis
            BigDecimal loanRate = null;
            if (Objects.nonNull(resp.getRatioYear())) {
                loanRate = new BigDecimal(resp.getRatioYear());
            } else {
                // 如果响应中不存在利率，则尝试调用资方利率的接口获取最新利率
                loanRate = getRate(trialReq);
            }
            if (loanRate != null) {
                // 资方试算时会返回最新的借款利率，同步更新到授信表
                updateCreditInfoByLoanRate(trialReq, loanRate);
            }
            // 轻资产权益数据埋点
            if (Boolean.TRUE.equals(isEquityTrial(bank))) {
                LightAssetEquityTrialTrackBO lightAssetEquityTrialTrackBO = buildLightAssetEquityTrialTrack(resp, trialReq);
                if (lightAssetEquityTrialTrackBO != null) {
                    eventTrackingProducer.lightAssetEquityTrialTrack(lightAssetEquityTrialTrackBO);
                }
            }

            return StageOrderTrialResp.builder()
                    .assetId(trialReq.getAssetId()) //业务类型
                    .repaymentTot(totalAmount) //应还总金额
                    .stageAmount(trialReq.getStage()) //期数
                    .stagePlans(stagePlans) //分期计划
                    .principal(trialReq.getAmount()) //总本金
                    .interest(totalAmount > 0 ? totalAmount - trialReq.getAmount() : 0) //总利息=总还款金额-总本金
                    .customerIRR(loanRate) // 年化利率
                    .equityTrialInfo(buildEquityTrialInfo(resp))
                    .amcTrialInfo(buildAmcTrialInfo(resp))
                    .normalTrialInfo(buildNormalTrialInfo(trialReq, resp))
                    .loanFundMode(buildLoanFundMode(resp))
                    .build();

        }
    }

    /**
     * 是否权益试算
     *
     * @param bank bank
     * @return {@link Boolean }
     */
    private Boolean isEquityTrial(String bank) {
        LendSparklingModule lendSparklingModule = workshopConfigClient.getLendConfig(bank, bank).getLendSparklingModule();
        return Optional.ofNullable(lendSparklingModule).map(LendSparklingModule::getSupportBenefits).orElse(false);
    }

    /**
     * 构建轻资产权益埋点BO
     *
     * @param resp resp
     * @param trialReq trialReq
     * @return {@link LightAssetEquityTrialTrackBO }
     */
    private LightAssetEquityTrialTrackBO buildLightAssetEquityTrialTrack(LendTrialResult resp, StageOrderTrialReq trialReq) {
        try {
            FundEquityTrialInfo fundEquityTrialInfo = resp.getFundEquityTrialInfo();
            boolean notProvideIsEquitySelected = fundEquityTrialInfo == null;
            if (StringUtils.isBlank(resp.getLoanFundMode()) && notProvideIsEquitySelected) {
                // 既没有资金模式，也没传是否搭建权益，不埋点
                return null;
            }

            // 权益信息埋点，是否搭建权益
            boolean hasEquity = buildEquityTrialTrackHasEquity(resp.getLoanFundMode(), fundEquityTrialInfo);
            // 权益信息埋点，是否有权益还款计划：是否搭建权益判断为是且资方传了权益还款计划
            boolean hasEquityPlan = hasEquity && fundEquityTrialInfo != null && fundEquityTrialInfo.getEquityPlanInfo() != null;
            // 权益信息埋点，资金模式。若资方传了资金模式字段，则记录资方传的值；
            String trackLoanFundMode = resp.getLoanFundMode();
            if (StringUtils.isBlank(trackLoanFundMode)) {
                // 若资方仅传了是否搭建权益字段：根据是否搭建权益字段来做映射
                trackLoanFundMode = hasEquity ? LightAssetLoanFundModeEnum.BENEFIT.name() : LightAssetLoanFundModeEnum.NORMAL.name();
            }

            // 权益信息埋点，权益金额
            Integer equityAmount = Optional.ofNullable(fundEquityTrialInfo)
                    .map(FundEquityTrialInfo::getEquityAmount)
                    .orElse(null);
            // 权益信息埋点，权益个数
            Integer equityNumber = Optional.ofNullable(fundEquityTrialInfo)
                    .map(FundEquityTrialInfo::getEquityNumber)
                    .orElse(null);
            // 权益信息埋点，权益面值 单位：分
            Integer equityParValue = Optional.ofNullable(fundEquityTrialInfo)
                    .map(FundEquityTrialInfo::getEquityParValue)
                    .orElse(null);
            // 权益信息埋点，权益供应商简称
            String equitySupplierAbbreviation = Optional.ofNullable(fundEquityTrialInfo)
                    .map(FundEquityTrialInfo::getEquitySupplierAbbreviation)
                    .orElse(null);
            // 权益信息埋点，供应商全称
            String equitySupplierFullName = Optional.ofNullable(fundEquityTrialInfo)
                    .map(FundEquityTrialInfo::getEquitySupplierFullName)
                    .orElse(null);
            // 权益信息埋点，权益供应商客服电话
            String equitySupplierCustomerServiceLine = Optional.ofNullable(fundEquityTrialInfo)
                    .map(FundEquityTrialInfo::getEquitySupplierCustomerServiceLine)
                    .orElse(null);

            // 权益信息埋点，权益介绍详情H5链接
            String equityIntroductionUrl = Optional.ofNullable(fundEquityTrialInfo)
                    .map(FundEquityTrialInfo::getEquityUrl)
                    .orElse(null);

            // 获取权益合同信息
            List<FundEquityTrialInfo.ContractInfo> contractInfoList =
                    Optional.ofNullable(fundEquityTrialInfo)
                            .map(FundEquityTrialInfo::getContractInfoList)
                            .orElseGet(ArrayList::new);
            // 获取权益合同链接
            List<String> urlList = contractInfoList.stream()
                    .map(FundEquityTrialInfo.ContractInfo::getUrl)
                    .collect(Collectors.toList());

            // 获取权益合同名称
            List<String> urlNameList = contractInfoList.stream()
                    .map(FundEquityTrialInfo.ContractInfo::getContractName)
                    .collect(Collectors.toList());

            return LightAssetEquityTrialTrackBO.builder()
                    .uid(trialReq.getUid())
                    .reqSerial(trialReq.getReqSerial())
                    .bank(trialReq.getBank())
                    .hasEquity(String.valueOf(hasEquity))
                    .equityAmount(String.valueOf(equityAmount))
                    .equityIntroductionUrl(equityIntroductionUrl)
                    .equityContractUrl(String.valueOf(urlList))
                    .equityContractName(String.valueOf(urlNameList))
                    .hasEquityPlan(String.valueOf(hasEquityPlan))
                    .equityNumber(equityNumber)
                    .equityParValue(equityParValue)
                    .equitySupplierAbbreviation(equitySupplierAbbreviation)
                    .equitySupplierFullName(equitySupplierFullName)
                    .equitySupplierCustomerServiceLine(equitySupplierCustomerServiceLine)
                    .loanFundMode(trackLoanFundMode)
                    .build();
        } catch (Exception e) {
            log.warn("埋点数据组装异常，uid:{},bank:{}", trialReq.getUid(), trialReq.getBank(), e);
        }
        return null;
    }

    /**
     * 根据资方返回的放款试算结果，构建放款试算权益信息埋点中的是否搭建权益字段值
     * 1.若资方传了是否搭建权益字段，使用资方传值结果
     * 2.若资方没传该字段，则根据 loanFundMode 构建结果
     * @param loanFundMode 资方返回的loanFundMode资金模式字段
     * @param fundEquityTrialInfo 资方返回的权益模式试算结果
     * @return boolean 是否搭建权益
     */
    private static boolean buildEquityTrialTrackHasEquity(String loanFundMode, FundEquityTrialInfo fundEquityTrialInfo) {
        String[] loanFundModeArray = loanFundMode == null ? new String[0] : loanFundMode.split(",");

        // 资方返回的是否搭建权益字段
        boolean isEquitySelected;
        if (fundEquityTrialInfo == null) {
            // 资方没传是否搭建权益字段，则根据 loanFundMode 判断是否搭建权益；loanFundMode存在BENEFIT则是否搭建权益=是；否则是否搭建权益=否
            isEquitySelected = Arrays.asList(loanFundModeArray).contains(LightAssetLoanFundModeEnum.BENEFIT.name());
        } else {
            isEquitySelected = fundEquityTrialInfo.isEquitySelected();
        }
        return isEquitySelected;
    }

    /**
     * 更新授信表的放款利率
     * @param trialReq
     * @param loanRate
     */
    private void updateCreditInfoByLoanRate(StageOrderTrialReq trialReq, BigDecimal loanRate) {
        inputItemReqResolverService.setCacheData(InputItemSupportEnum.LOAN_INTEREST_RATE.getInputName(), trialReq.getBank(), trialReq.getUid(), String.valueOf(loanRate), trialReq.getAssetId());
        CreditInfo creditInfo = this.creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                .uid(trialReq.getUid()).bank(trialReq.getBank())
                .assetId(trialReq.getAssetId()).build());
        if (null != creditInfo) {
            this.creditInfoService.updateAccountStatusAndFundInterestRateById(creditInfo.getId(), null, loanRate);
            saveRateLog(creditInfo.getUid(), loanRate);
        }
    }

    /**
     * 构建普通模式的试算信息，用于拆分结构
     *
     * @param trialReq 试算请求
     * @param resp     资方试算响应
     * @return
     */
    private NormalTrialInfo buildNormalTrialInfo(StageOrderTrialReq trialReq, LendTrialResult resp) {
        try {
            List<StageOrderTrialResp.StagePlan> stagePlans = resp.getStagePlans();
            if (CollectionUtils.isEmpty(stagePlans)) {
                return null;
            }
            Integer totalAmount = stagePlans.stream().map(StageOrderTrialResp.StagePlan::getAmount).reduce((p1, p2) -> p1 + p2).orElse(0);

            BigDecimal loanRate = null;
            if (Objects.nonNull(resp.getRatioYear())) {
                loanRate = new BigDecimal(resp.getRatioYear());
            } else {
                loanRate = getRate(trialReq);
            }
            if (loanRate != null) {
                updateCreditInfoByLoanRate(trialReq, loanRate);
            }
            NormalTrialInfo normalTrialInfo = new NormalTrialInfo();
            normalTrialInfo.setTotalPrincipal(trialReq.getAmount());
            normalTrialInfo.setTotalInterest(totalAmount - trialReq.getAmount());
            normalTrialInfo.setRatioYear(loanRate);
            // 构建试算分期计划
            normalTrialInfo.setStagePlanInfoList(stagePlans.stream().map(a -> {

                TrialStagePlanInfo trialStagePlanInfo = TrialStagePlanInfo.builder()
                        .principal(a.getPrincipal())
                        .interest(a.getInterest())
                        .repayDate(DateUtils.stringToDate(a.getRepayDate(), DateStyle.YYYYMMDD)).build();
                if (CollectionUtils.isNotEmpty(a.getComponents())) {
                    trialStagePlanInfo.setComponentList(a.getComponents().stream().map(b -> AmountComponentBo.builder()
                            .type(b.getType())
                            .amount(b.getAmount())
                            .build()).collect(Collectors.toList()));
                }
                return trialStagePlanInfo;
            }).collect(Collectors.toList()));
            AtomicInteger atomicInteger = new AtomicInteger(1);
            normalTrialInfo.getStagePlanInfoList().stream().sorted(Comparator.comparing(a -> a.getRepayDate())).forEach(a -> a.setStage(atomicInteger.getAndIncrement()));
            return normalTrialInfo;
        } catch (Exception e) {
            log.warn("buildNormalTrialInfo,异常,{}", JSONObject.toJSONString(resp), e);
        }
        return null;
    }

    /**
     * 构建权益试算信息
     *
     * @param resp 资方试算结果
     * @return 权益试算信息
     */
    private EquityTrialInfo buildEquityTrialInfo(LendTrialResult resp) {
        if (resp == null) {
            return null;
        }
        if (resp.getFundEquityTrialInfo() == null) {
            return null;
        }
        FundEquityTrialInfo fundEquityTrialInfo = resp.getFundEquityTrialInfo();
        EquityTrialInfo equityTrialInfo = new EquityTrialInfo();
        equityTrialInfo.setEquitySelected(fundEquityTrialInfo.isEquitySelected());
        if (!fundEquityTrialInfo.isEquitySelected()) {
            return null;
        }
        equityTrialInfo.setEquityAmount(fundEquityTrialInfo.getEquityAmount());
        equityTrialInfo.setEquityParValue(fundEquityTrialInfo.getEquityParValue());
        equityTrialInfo.setEquityNumber(fundEquityTrialInfo.getEquityNumber());
        equityTrialInfo.setEquitySupplierAbbreviation(fundEquityTrialInfo.getEquitySupplierAbbreviation());
        equityTrialInfo.setEquitySupplierFullName(fundEquityTrialInfo.getEquitySupplierFullName());
        equityTrialInfo.setEquitySupplierCustomerServiceLine(fundEquityTrialInfo.getEquitySupplierCustomerServiceLine());
        equityTrialInfo.setUseEquityUrl(fundEquityTrialInfo.getEquityUrl());
        // 构建试算协议
        if (CollectionUtils.isNotEmpty(fundEquityTrialInfo.getContractInfoList())) {
            equityTrialInfo.setContractInfoList(fundEquityTrialInfo.getContractInfoList().stream().map(a -> {
                EquityTrialInfo.ContractInfo contractInfo = new EquityTrialInfo.ContractInfo();
                contractInfo.setUrl(a.getUrl());
                contractInfo.setContractName(a.getContractName());
                return contractInfo;
            }).collect(Collectors.toList()));
        }
        // 构建试算分期计划
        if (fundEquityTrialInfo.getEquityPlanInfo() != null) {
            FundEquityTrialInfo.EquityPlanInfo benefitPlanInfo = fundEquityTrialInfo.getEquityPlanInfo();
            equityTrialInfo.setTotalPrincipal(benefitPlanInfo.getTotalPrincipal());
            equityTrialInfo.setTotalInterest(benefitPlanInfo.getTotalInterest());
            equityTrialInfo.setRatioYear(new BigDecimal(benefitPlanInfo.getRatioYear()));
            List<FundEquityTrialInfo.FundTrialStagePlanInfo> stagePlanList = benefitPlanInfo.getStagePlanList();
            equityTrialInfo.setStagePlanInfoList(stagePlanList.stream().map(a -> TrialStagePlanInfo.builder()
                    .principal(a.getPrincipal())
                    .interest(a.getInterest())
                    .repayDate(DateUtils.stringToDate(a.getRepayDate(), DateStyle.YYYYMMDD))
                    .stage(a.getStage())
                    .componentList(a.getComponentList())
                    .build()).collect(Collectors.toList()));
        }
        return equityTrialInfo;
    }

    /**
     * 构建AMC模式的试算信息
     * @param resp 资方试算结果
     * @return AMC模式的试算信息
     */
    private AmcTrialInfo buildAmcTrialInfo(LendTrialResult resp) {
        if (resp == null) {
            return null;
        }
        FundAmcTrialInfo fundAmcTrialInfo = resp.getFundAmcTrialInfo();
        if (fundAmcTrialInfo == null) {
            return null;
        }

        AmcTrialInfo result = new AmcTrialInfo();
        // 总本金
        result.setTotalPrincipal(fundAmcTrialInfo.getTotalPrincipal());
        // 总利息
        result.setTotalInterest(fundAmcTrialInfo.getTotalInterest());
        // 年利率
        result.setRatioYear(new BigDecimal(fundAmcTrialInfo.getRatioYear()));
        // 构建试算分期计划
        List<TrialStagePlanInfo> stagePlanInfoList = new ArrayList<>();
        result.setStagePlanInfoList(stagePlanInfoList);
        if (CollectionUtils.isNotEmpty(fundAmcTrialInfo.getStagePlanInfoList())) {
            stagePlanInfoList.addAll(fundAmcTrialInfo.getStagePlanInfoList().stream().map(
                    a -> TrialStagePlanInfo.builder()
                            .principal(a.getPrincipal())
                            .interest(a.getInterest())
                            .repayDate(DateUtils.stringToDate(a.getRepayDate(), DateStyle.YYYYMMDD))
                            .stage(a.getStage())
                            .componentList(a.getComponentList())
                            .build()
                    ).toList());
        }
        return result;
    }

    /**
     * 借款试算，根据fundgw结果组装结果；loanFundMode字段取值
     * 兼容未返回loanFundMode字段的资方
     * 1. 资方对应的报文脚本如果返回了loanFundMode字段则透传
     * 2. 如果未返回，则看是否构建权益；构建权益则为BENEFIT；否则为NORMAL
     * @param resp 资方试算结果
     * @return loanFundMode资金模式
     */
    private String buildLoanFundMode(LendTrialResult resp) {
        if (resp == null) {
            return null;
        }
        if (StringUtils.isNotBlank(resp.getLoanFundMode())) {
            return resp.getLoanFundMode();
        }
        if (resp.getFundEquityTrialInfo() != null && resp.getFundEquityTrialInfo().isEquitySelected()) {
            return LightAssetLoanFundModeEnum.BENEFIT.name();
        }
        return LightAssetLoanFundModeEnum.NORMAL.name();
    }

    private BigDecimal getAnnualRate(StageOrderTrialReq trialReq) {
        BigDecimal annualRate = BigDecimal.TEN;
        if (BankEnum.ZYXFBANK.name().equals(trialReq.getBank())
                || BankEnum.ZYXJBANK.name().equals(trialReq.getBank())
                || BankEnum.HAIERCFC.name().equals(trialReq.getBank())
                || BankEnum.HAIERCASH.name().equals(trialReq.getBank())
                || BankEnum.ZYXFBANKV4.name().equals(trialReq.getBank())) {
            if (trialReq.getDiscountRate() != null) {
                annualRate = trialReq.getDiscountRate();
            } else {
                annualRate = trialReq.getLoanRate();
            }
        }
        return annualRate;
    }

    //    校验年化利率的返回值
    private BigDecimal getRate(StageOrderTrialReq trialReq) {
        AnnualInterestReq annualInterestReq = AnnualInterestReq.builder().uid(trialReq.getUid())
                .stageTerm(trialReq.getStage())
                .bank(trialReq.getBank())
                .assetId(trialReq.getAssetId())
                .amount(0).build();
        String rate = rateService.getRate(annualInterestReq);
        if (null == rate) {
            return null;
        } else {
            return new BigDecimal(rate);
        }
    }

    /**
     * 记录利率操作日志
     *
     * @param uid
     * @param interestRate
     */
    private void saveRateLog(String uid, BigDecimal interestRate) {
        if (interestRate != null) {
            lightAssetCreditService.saveChangeRateLog(CreditChangeDto.builder().bizType(OperationLogBizTypeEnum.INTEREST_RATE).uid(uid).value(interestRate.toPlainString()).build());
        }
    }


    /**
     * 校验请求参数的合规性
     *
     * @param trialReq 试算申请
     */
    private void validateParam(StageOrderTrialReq trialReq) {
        // 用户ID
        String uid = trialReq.getUid();
        // 资方
        String bank = trialReq.getBank();
        // 试算金额
        Integer amount = trialReq.getAmount();
        // 试算期数
        Integer stage = trialReq.getStage();
        StageOrderTrialValidationBo validationBo = StageOrderTrialValidationBo.builder()
                .uid(uid)
                .bank(bank)
                .amount(amount)
                .stage(stage)
                .build();
        AnnotationValidateUtils.validate(validationBo);

        // 试算金额限制校验
        checkTrialAmount(trialReq);
    }

    /**
     * 校验是否超出试算限制金额
     *
     * @param trialReq 还款计划试算请求报文
     */
    private void checkTrialAmount(StageOrderTrialReq trialReq) {
        //校验最小试算金额
        if (trialReq.getAmount() < configs.getLendMinAmount()) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    "试算金额不能小于" + configs.getLendMinAmount() / 100);
        }
    }

    private String getCostOfCapital(String bank, String assetId, Integer stage) {
        String costOfCapital = null;
        try {
            costOfCapital = configurationService.getInterestRateByPeriods(bank, assetId, stage);
            log.info("{},{},资金配置成本：{}", bank, assetId, costOfCapital);
        } catch (Exception e) {
            log.warn("{},{},资金配置成本获取异常", bank, assetId, e);
            return costOfCapital;
        }
        return costOfCapital;
    }

    /**
     * 校验是否全额动支
     *
     * @param totalAmount,creditInfo
     */
    private void isAllCreditLimitTrial(Integer totalAmount, CreditInfo creditInfo) {
        //校验最小试算金额
        if (totalAmount < creditInfo.getCreditLimit()) {
            throw new CjjClientException(ErrorResponse.TRIAL_ALL_LIMIT_CODE, ErrorResponse.TRIAL_ALL_LIMIT_MSG);
        }
    }
}
