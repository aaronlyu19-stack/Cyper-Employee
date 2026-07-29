package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.bankgateway.common.constant.CommonErrorResponseConstants;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundconfig.common.workshop.config.FundConfigGuaranteeCompany;
import cn.caijiajia.fundconfig.common.workshop.constant.GuaranteeModelEnum;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.LendSuccessUpdateBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.rediskey.RedisKey;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.LightAssetLoanFundModeEnum;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.DockingProducer;
import cn.caijiajia.fundcore.service.FundWallApiCaller;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.configs.StandGraySwitcher;
import cn.caijiajia.fundcore.service.equityorder.EquityOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.order.OrderQueryServiceFacotry;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundwall.common.resp.GetAmcCompanyInfoResp;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

import static cn.caijiajia.fundcore.constant.cutline.CutLineConstant.CUT_LINE_MODE;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;

import static cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum.FUND_JOINT_LOAN;
import static java.util.stream.Collectors.toList;

/**
 * @author xubiao
 * @Date 2019.01.22
 */
@Slf4j
@Service
public class LendLogService {

    @Autowired
    private Configs configs;
    @Autowired
    private StageService stageService;

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private DockingProducer dockingProducer;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private OrderQueryServiceFacotry orderQueryServiceFacotry;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    private EquityOrderService equityOrderService;


    @Autowired
    private JointLoanService jointLoanService;
    @Autowired
    private FundWallApiCaller fundWallApiCaller;
    @Autowired
    protected StandGraySwitcher graySwitcher;

    @Autowired
    private RedisSerivce redisSerivce;

    @Autowired
    private FundWorkshopConfigClient configClient;
    /**
     * 更新订单状态及交易记录状态
     *
     * @param bizSerial
     * @param stageOrderNo
     * @param errorMsg
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateFailLendInfo(String bizSerial, String stageOrderNo, String errorMsg, LendTransBo lendTransBo) {
        LendProcessParam lendProcessParam = lendTransBo.getLendProcess();
        stageService.updateStageOrder(stageOrderNo, StageOrderStatus.FAILED.toString(),
                null, lendTransBo);
        equityOrderService.setEquityOderFailed(stageOrderNo);
        String retCode = null;
        if (lendProcessParam.getLendResult() != null) {
            retCode = lendProcessParam.getLendResult().getRetCode();
        } else if (lendProcessParam.getFundLendOrderResp() != null) {
            retCode = lendProcessParam.getFundLendOrderResp().getRetCode();
        }
        List<String> failedOut = Arrays.asList(RejectPhaseEnum.CREDIT_FAILED_OUT.name(), RejectPhaseEnum.LEND_FAILED_OUT.name());
        List<String> failedIn = Arrays.asList(RejectPhaseEnum.CREDIT_FAILED_IN.name(), RejectPhaseEnum.LEND_FAILED_IN.name());
        String reasonPrefix = "";
        if (failedOut.contains(lendTransBo.getRejectPhase())) {
            reasonPrefix = "(外部)";
        } else if (failedIn.contains(lendTransBo.getRejectPhase())) {
            reasonPrefix = "(内部)";
        }
        errorMsg = reasonPrefix + errorMsg;
        transLogService.updateTransLogFail(bizSerial, errorMsg, retCode, lendTransBo.getRejectPhase());

    }

    public CreditApplyResult buildCreditApplyResult(LendForm lendForm) {
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                .uid(lendForm.getUid())
                .bank(lendForm.getBank())
                .assetId(lendForm.getAssetId())
                .build());
        if (creditInfo != null) {
            return CreditApplyResult.builder()
                    .applyNo(creditInfo.getRsv1())
                    .creditNo(creditInfo.getCreditNo())
                    .bank(creditInfo.getChannel())
                    .certNo(creditInfo.getCertNo())
                    .uid(creditInfo.getUid())
                    .accountStatus(creditInfo.getAccountStatus())
                    .retMsg(creditInfo.getResponseInfo())
                    .limitAmt(creditInfo.getCreditLimit())
                    .availLimitAmt(creditInfo.getCreditAvailableLimit())
                    .creditDate(creditInfo.getCreditAt())
                    .creditEndDt(DateUtils.stringToDate(creditInfo.getRsv2(), DateStyle.YYYY_MM_DD.getValue()))
                    .interestRate(creditInfo.getFundInterestRate())
                    .respJson(JSONObject.parseObject(JSONObject.toJSONString(creditInfo)))
                    .build();
        }
        return null;
    }

    /**
     * 推送错误信息到MQ
     *
     * @param lendForm
     * @param errorMsg
     */
    public void sendMessage(LendForm lendForm, String errorMsg, String applyNo) {
        dockingProducer.sendLendFailReason(new Date(), errorMsg,
                lendForm.getBank(), lendForm.getAmount(), lendForm.getUid(),
                lendForm.getStageOrderNo(), lendForm.getAssetId(), applyNo);
    }

    /**
     * 推送借款成功信息到MQ
     *
     * @param orderNo
     * @param bank
     */
    public void sendLendSuccessMessage(String orderNo, String bank) {
        Map<String, Object> resultMap = orderQueryServiceFacotry.getOrderQueryService(bank).queryLendOrder(orderNo);
        if (resultMap != null && resultMap.get(CommonConstant.RESULT).toString().equals(TransResultStatus.SUCCESS.toString())) {
            dockingProducer.sendLendSuccess(resultMap, getDelayMillis(bank));
        }
    }


    private static final String DEFAULT = "DEFAULT";

    private long getDelayMillis(String bank) {
        long delayMillis = 300l;
        try {
            Map<String, Integer> lendMsgDelayTime = configs.getLendMsgDelayTime();
            if (!MapUtils.isEmpty(lendMsgDelayTime)) {
                if (lendMsgDelayTime.containsKey(bank)) {
                    delayMillis = Optional.ofNullable(lendMsgDelayTime.get(bank).longValue()).orElse(delayMillis);
                }
                if (lendMsgDelayTime.containsKey(DEFAULT)) {
                    delayMillis = Optional.ofNullable(lendMsgDelayTime.get(DEFAULT).longValue()).orElse(delayMillis);
                }
            }
            log.info("getDelayMillis:{}", delayMillis);
        } catch (Exception e) {
            log.warn("获取配置异常", e);
        }
        return delayMillis;
    }

    /**
     * 更新订单和业务号
     *
     * @param updateBo
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSuccessLendInfo(LendSuccessUpdateBo updateBo, LendTransBo lendTransBo, LendForm lendForm) {
        LendProcessParam lendProcessParam = lendTransBo.getLendProcess();
        CreditApplyResult creditResult = lendProcessParam.getCreditResult();
        if (creditResult == null) {
            lendProcessParam.setCreditResult(buildCreditApplyResult(lendForm));
        }
        stageService.updateStageOrderSuccess(updateBo, lendTransBo, lendForm);
        transLogService.updateTransLogSuccess(updateBo.getBizSerial(), updateBo.getBank(), updateBo.getMerchDate(), lendProcessParam.getLendResult().getRetCode());
        equityOrderService.updateEquityOrderSuccess(lendTransBo);
    }

    @Transactional(rollbackFor = Exception.class)
    public void preLendInfo(LendForm lendForm, StageOrderStatus orderStatus, PartnerBasicConfigModule partnerBasicConfigModule, String fundLendModel, String message) {
        createLendTransLog(lendForm, orderStatus, fundLendModel, message);
        createStageOrder(lendForm, orderStatus, partnerBasicConfigModule, fundLendModel);
        createEquityOrder(lendForm);

        if (Objects.equals(StageOrderStatus.UNKNOWN, orderStatus)) {
            createBizFlowTask(lendForm, fundLendModel, partnerBasicConfigModule);
        }
    }

    /**
     * 创建权益订单
     * @param lendForm 放款参数
     */
    private void createEquityOrder(LendForm lendForm) {
         equityOrderService.initEquityOrder(lendForm);
    }

    /**
     * 创建放款交易记录
     *
     * @param lendForm
     */
    protected void createLendTransLog(LendForm lendForm, StageOrderStatus orderStatus, String fundLendModel,String message) {
        TransLog log = transLogService.selectTransLogByOrderNoAndTransType(lendForm.getStageOrderNo(), TranType.LEND.toString());
        if (log != null) {
            throw new CjjClientException(CommonErrorResponseConstants.STAGE_ORDER_ALREADY_LENDING_CODE,
                    CommonErrorResponseConstants.STAGE_ORDER_ALREADY_LENDING_MSG);
        }
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(lendForm.getBizSerial());
        transLog.setTransType(TranType.LEND.toString());
        transLog.setSubTransType(lendForm.getBank() + "_" + TranType.LEND.toString());
        transLog.setCardNo(getLendCardNo(lendForm));
        transLog.setStageOrderNo(lendForm.getStageOrderNo());
        transLog.setResult(orderStatus.name());
        if (Objects.equals(StageOrderStatus.FAILED, orderStatus)) {
            transLog.setMessage(StringUtils.isBlank(fundLendModel) ? "担保模式不能为空" : "断直连模式匹配失败");
        }
        if (StringUtils.isNotEmpty(message)) {
            transLog.setMessage(message);
        }
        transLog.setUid(lendForm.getUid());
        transLog.setAmount(lendForm.getAmount());
        transLog.setTryNo("0");
        transLog.setBank(lendForm.getBank());
        transLog.setAssetId(lendForm.getAssetId());
        transLog.setName(lendForm.getCustName());
        transLogService.insertSelective(transLog);
    }

    /**
     * 创建订单
     *
     * @param form
     */
    protected void createStageOrder(LendForm form, StageOrderStatus orderStatus, PartnerBasicConfigModule partnerBasicConfigModule, String fundLendModel) {
        if (stageOrderService.getStageOrderByStageOrderNo(form.getStageOrderNo()) != null) {
            throw new CjjServerException(CommonErrorResponseConstants.STAGE_ORDER_ALREADY_LENDING_CODE,
                    CommonErrorResponseConstants.STAGE_ORDER_ALREADY_LENDING_MSG);
        }
        StageOrder stageOrder = new StageOrder();
        // 还呗订单号
        stageOrder.setStageOrderNo(form.getStageOrderNo());
        // 借款金额
        stageOrder.setAmount(form.getAmount());
        // 分期期数
        stageOrder.setTotalStage(form.getTotalStage());
        // 资金方年化利率
        stageOrder.setInterestRate(form.getAnnualFeeRate());
        // 用户ID
        stageOrder.setUid(form.getUid());
        // 账号
        stageOrder.setAccountNo(form.getAccountNo());
        // 还呗状态
        stageOrder.setHbStatus(orderStatus.toString());
        // 资方状态
        stageOrder.setFundStatus(orderStatus.toString());
        // 放款卡号
        stageOrder.setLendCardNo(getLendCardNo(form));
        // 资金方
        stageOrder.setFund(form.getBank());
        // 业务类型
        stageOrder.setBizType(form.getBizType());
        // 产品类型
        stageOrder.setProduct(form.getProduct());
        // 借款请求序号
        stageOrder.setBizSerial(form.getBizSerial());
        // 资方的业务类型
        stageOrder.setAssetId(form.getAssetId());
        // 断直连打标
        setCutLineFlag(stageOrder, form);
        // 担保模式
        stageOrder.setGuaranteeModel(fundLendModel);

        CreditInfo creditInfo = this.creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                .uid(form.getUid()).bank(form.getBank())
                .assetId(form.getAssetId()).build());
        if (null != creditInfo) {
            stageOrder.setFundInterestRate(creditInfo.getFundInterestRate());
            stageOrder.setUserType(creditInfo.getUserType());
            stageOrder.setCreditApplyNo(creditInfo.getRsv1());
        }
        try {
            // 不是轻资产资方，设置资方利率
            if (!configs.getSupportLoanTrial().contains(form.getBank())) {
                String interestRateByPeriods = configurationService.getInterestRateByPeriods(form.getBank(), form.getAssetId(), form.getTotalStage());
                stageOrder.setFundInterestRate(new BigDecimal(interestRateByPeriods));
            }

            //保费切割点落值
            FundConfigLendConfig lendConfig = configurationService.getLendConfig(form.getBank(), form.getAssetId());
            // 无担保 + 资金包灰度内，对客利率超过对客利率上限时，按上限落值
            applyCustomerRateCap(form, stageOrder, lendConfig);

            setGuaranteeFeePointcut(stageOrder,form,lendConfig);

            // 新增对客利率落值限定
            applyRateLimit(form, stageOrder);

            // 保存扩展字段的信息
            setExtend(stageOrder, partnerBasicConfigModule, fundLendModel, form, lendConfig);

        } catch (Exception e) {
            log.warn("获取资金配置中心异常", e);
        }
        stageOrderService.insertSelective(stageOrder);
    }

    /**
     * 设置stageOrder的扩展字段，后续新增属性需在对象中新增：OrderExtendBo
     *
     * @param stageOrder 订单信息
     * @param partnerBasicConfigModule 合作方基础信息
     * @param fundLendModel 断直连联合担保
     * @param form 放款参数
     */
    private void setExtend(StageOrder stageOrder, PartnerBasicConfigModule partnerBasicConfigModule,
                           String fundLendModel, LendForm form, FundConfigLendConfig lendConfig) {
        OrderExtendBo extendJson = new OrderExtendBo();
        // 断直连联合担保数据
        if (partnerBasicConfigModule != null && StringUtils.isNotBlank(fundLendModel)) {
            boolean isUnionGuarantee = CutLineModelEnum.CUT_LINE_MODE_UNION.getModel().equals(fundLendModel);
            // 担保担保公司编码
            String guaranteeCompanyCode = isUnionGuarantee ? partnerBasicConfigModule.getUnionGuaranteeCompanyCode() : partnerBasicConfigModule.getGuaranteeCompanyCode();
            extendJson.setGuaranteeCompanyCode(guaranteeCompanyCode);
            // 担保公司信用代码
            FundConfigGuaranteeCompany guaranteeCompanyAddr = configurationService.getGuaranteeCompanyAddr(guaranteeCompanyCode);
            Optional.ofNullable(guaranteeCompanyAddr).ifPresent(
                    guaranteeCompany -> extendJson.setGuaranteeCreditCode(guaranteeCompany.getGuaranteeCreditCode()));
            // 主担保主担保公司
            extendJson.setMasterGuaranteeCompany(isUnionGuarantee ? partnerBasicConfigModule.getUnionMasterGuaranteeCompany() : partnerBasicConfigModule.getGuaranteeCompany());
            // 主担保主担保比例
            extendJson.setMasterGuaranteeRatio(isUnionGuarantee ? partnerBasicConfigModule.getUnionMasterGuaranteeRatio() : partnerBasicConfigModule.getGuaranteeRatio());
            if (isUnionGuarantee) {
                // 联合担保主担保公司
                extendJson.setUnionGuaranteeCompany(partnerBasicConfigModule.getUnionUnionGuaranteeCompany());
                // 联合担保主担保比例
                extendJson.setUnionGuaranteeRatio(partnerBasicConfigModule.getUnionUnionGuaranteeRatio());
            }
        }
        if (StringUtils.isNotEmpty(form.getLendSource())) {
            extendJson.setLendSource(form.getLendSource());
        }
        if(Objects.nonNull(form.getExtField()) && form.getExtField().containsKey("collaborativeEntity")){
            stageOrder.setCollaborativeEntity(form.getExtField().getString("collaborativeEntity"));
        }
        //独立担保， “是否反担保”和“反担保主体”
        if (partnerBasicConfigModule != null
                && StringUtils.isNotBlank(fundLendModel)
                && Objects.equals(fundLendModel,GuaranteeModelEnum.INDEPENDENT.name())) {
            //是否反担保
            extendJson.setReverseGuarantee(partnerBasicConfigModule.getReverseGuarantee());
            if((Objects.equals(partnerBasicConfigModule.getReverseGuarantee(), Boolean.TRUE))){
                //反担保主体
                extendJson.setReverseGuaranteeEntity(partnerBasicConfigModule.getReverseGuaranteeEntity());
            }
        }
        //联合担保，“是否反担保”和“反担保主体”
        if (partnerBasicConfigModule != null
                && StringUtils.isNotBlank(fundLendModel)
                && Objects.equals(fundLendModel,GuaranteeModelEnum.UNION.name())) {
            //是否反担保（联合担保主担保）
            extendJson.setUnionMasterReverseGuarantee(partnerBasicConfigModule.getUnionMasterReverseGuarantee());
            if (Objects.equals(partnerBasicConfigModule.getUnionMasterReverseGuarantee(), Boolean.TRUE)) {
                //联合反担保主体
                extendJson.setUnionMasterReverseGuaranteeEntity(partnerBasicConfigModule.getUnionMasterReverseGuaranteeEntity());
            }
            //是否反担保（联合担保联合担保）
            extendJson.setUnionUnionReverseGuarantee(partnerBasicConfigModule.getUnionUnionReverseGuarantee());
            if (Objects.equals(partnerBasicConfigModule.getUnionUnionReverseGuarantee(), Boolean.TRUE)) {
                //联合担保联合反担保主体
                extendJson.setUnionUnionReverseGuaranteeEntity(partnerBasicConfigModule.getUnionUnionReverseGuaranteeEntity());
            }
        }

        // 判断是否联合贷，将联合贷信息放到扩展字段中
        extendJson.setJointLoan(jointLoanService.isJointLoan(partnerBasicConfigModule));
        if (BooleanUtils.isTrue(extendJson.getJointLoan()) && partnerBasicConfigModule != null) {
            jointLoanService.buildJointLoanConfig(partnerBasicConfigModule, extendJson, lendConfig);
        }

        extendJson.setHasUsedEquity(form.isHasUsedEquity());
        extendJson.setHasUsedAmc(this.buildHasUsedAmc(form.isHasUsedEquity(), form.getLoanFundMode()));
        setAmcConfigInfo(partnerBasicConfigModule, extendJson);
        setBenefitId(extendJson,stageOrder);
        stageOrder.setExtend(JSONObject.toJSONString(extendJson));
    }

    /**
     * 轻资产放款订单，判断是否为AMC模式订单
     * 资金模式有AMC，且是否搭建权益为否时，返回true
     * @param hasUsedEquity 是否搭建权益
     * @param loanFundMode 上游放款申请传入的LendForm中的资金模式字段
     * @return 是否为AMC模式订单
     */
    private boolean buildHasUsedAmc(boolean hasUsedEquity, String loanFundMode) {
        if (hasUsedEquity || StringUtils.isBlank(loanFundMode)) {
            return false;
        }
        return Arrays.stream(loanFundMode.split(","))
                .map(String::trim)
                .anyMatch(mode -> LightAssetLoanFundModeEnum.AMC.name().equals(mode));
    }

    /**
     * 根据缓存结果，设置权益id
     *
     * @param extendJson
     */
    private void setBenefitId(OrderExtendBo extendJson,StageOrder stageOrder){
        try {
            String benefitId = redisSerivce.get(String.format(RedisKey.BENEFIT_ID, stageOrder.getFund() ,stageOrder.getUid(),stageOrder.getBizSerial()));
            if(StringUtils.isNotBlank(benefitId)){
                extendJson.setBenefitId(benefitId);
            }
        } catch (Exception e) {
            log.warn("setBenefitId,异常,{}", e.getMessage());
        }

    }

    /**
     * 根据配置，设置AMC信息
     *
     * @param partnerBasicConfigModule
     * @param extendJson
     */
    public void setAmcConfigInfo(PartnerBasicConfigModule partnerBasicConfigModule, OrderExtendBo extendJson) {
        try {
            if (partnerBasicConfigModule == null) {
                return;
            }
            extendJson.setWhetherAMC(Optional.ofNullable(partnerBasicConfigModule.getWhetherAMC()).orElse(false));
            extendJson.setAmcCompanyCode(partnerBasicConfigModule.getAmcCompany());
            if (extendJson.isWhetherAMC()) {
                GetAmcCompanyInfoResp amcCompanyInfo = fundWallApiCaller.getAmcCompanyInfo(extendJson.getAmcCompanyCode());
                extendJson.setProfitSharingRatio1(amcCompanyInfo.getProfitSharingRatio1());
                extendJson.setProfitSharingRatio2(amcCompanyInfo.getProfitSharingRatio2());
            }
        } catch (Exception e) {
            log.warn("setAmcConfigInfo,异常,{}", e.getMessage());
        }
    }


    /**
     * 创建决策任务
     *
     * @param lendForm
     */
    private void createBizFlowTask(LendForm lendForm, String fundLendModel, PartnerBasicConfigModule partnerBasicConfigModule) {
        String bsKey = getBizKey(lendForm, partnerBasicConfigModule);
        // 资方业务流输入项
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(lendForm.getBank());

        // 判断断直连订单是否需要走信息提交
        if (Objects.equals(lendForm.getFundLendMode(), CUT_LINE_MODE)) {
            facts.put("cutLineMode", YesNoEnum.YES.name());
        }

        LendProcessParam param = LendProcessParam.builder()
                .stageOrder(lendForm.getStageOrderNo())
                .amount(lendForm.getAmount())
                .annualFeeRate(lendForm.getAnnualFeeRate())
                .custName(lendForm.getCustName())
                .build();

        // 判断是否联合贷
        param.setJointLoan(jointLoanService.isJointLoan(partnerBasicConfigModule));
        if (BooleanUtils.isTrue(param.getJointLoan())) {
            jointLoanService.buildJointLoanParam(param, partnerBasicConfigModule, lendForm);
        }

        // 请求参数及处理过程中获取的参数
        LendTransBo bo = LendTransBo.builder()
                .bank(lendForm.getBank())
                .assetId(lendForm.getAssetId())
                .bizSupport(BizSupportEnum.LEND)
                .lendProcess(param)
                .lendForm(lendForm)
                .dataJson(getBankPropertiesConfig(lendForm.getBank()))
                .guaranteeModel(fundLendModel)
                .shareGroup(standardGrayChecker.queryShareGroup(lendForm.getBank(), lendForm.getAssetId()))
                .maxFundInterestRate(getMaxFundInterestRate(lendForm))
                .build();
        bizFlowFactory.createBizFlow(bsKey, lendForm.getBizSerial(), facts, bo);
    }

    private BigDecimal getMaxFundInterestRate(LendForm lendForm) {
        try {
            FundConfigLendConfig lendConfig = configClient.getLendConfig(lendForm.getBank(), lendForm.getAssetId());
            FundBasicConfigModule fundBasicConfigModule = lendConfig.getFundBasicConfigModule();
            if (fundBasicConfigModule != null && fundBasicConfigModule.getCustomerRateCap() != null) {
                return fundBasicConfigModule.getCustomerRateCap();
            }

        } catch (Exception e) {
            log.warn("getMaxFundInterestRate,异常,{}", e.getMessage());
        }
        return null;
    }

    /**
     * 获取资方的配置参数
     */

    private JSONObject getBankPropertiesConfig(String bank) {
        Map<String, Object> bankPropertiesConfig = configs.getBankProperties().get(bank);
        JSONObject dataJson = new JSONObject();
        Optional.ofNullable(bankPropertiesConfig).ifPresent(properties -> dataJson.putAll(properties));
        return dataJson;
    }


    /**
     * 默认取储蓄卡
     * <p>
     *
     * @param lendForm
     * @return
     */
    protected String getLendCardNo(LendForm lendForm) {
        if (supportDebitCard(lendForm.getBank())) {
            return lendForm.getDebitCardNo();
        } else {
            return lendForm.getCreditCardNo();
        }
    }


    /**
     * 默认支持储蓄卡
     *
     * @param bank
     * @return
     */
    public boolean supportDebitCard(String bank) {
        Map<String, List<String>> lendCardType = configs.getLendCardType();
        if (lendCardType == null) {
            return true;
        } else {
            List<String> cardTypes = lendCardType.keySet().stream().filter(cardType ->
                    lendCardType.get(cardType).contains(bank)
            ).collect(toList());
            return cardTypes == null || cardTypes.size() != 1 || "DEBIT".equals(cardTypes.get(0));
        }
    }

    private void setCutLineFlag(StageOrder stageOrder, LendForm lendForm) {
        // 断直连
        if (Objects.equals(lendForm.getFundLendMode(), CUT_LINE_MODE)) {
            // 订单打标
            stageOrder.setLoanOrg(CUT_LINE_MODE);
        }
    }

    /**
     * 根据订单表数据将订单置失败
     *
     * @param order
     * @param rejectPhase
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderToFailed(StageOrder order, String rejectPhase) {
        order.setHbStatus(StageOrderStatus.FAILED.name());
        order.setFundStatus(StageOrderStatus.FAILED.name());
        stageOrderService.updateByPrimaryKeySelective(order);

        TransLog transLog = transLogService.queryTransLogByBizSerialAndBank(order.getBizSerial(), order.getFund());
        TransLog updateLog = new TransLog();
        updateLog.setTransSerial(transLog.getTransSerial());
        updateLog.setResult(StageOrderStatus.FAILED.name());
        updateLog.setMessage("失败");
        updateLog.setMerchDate(order.getBizDate());
        updateLog.setRejectPhase(rejectPhase);
        transLogService.updateByPrimaryKeySelective(updateLog);
    }

    /**
     * 获取放款业务流key
     *
     * @param lendForm 放款表单
     * @param partnerBasicConfigModule 基础参数
     * @return 业务流key
     */
    public String getBizKey(LendForm lendForm, PartnerBasicConfigModule partnerBasicConfigModule) {
        Boolean isJointLoan = Optional.ofNullable(partnerBasicConfigModule)
                .map(PartnerBasicConfigModule::getJointLoan).orElse(false);
        String bsKey = configs.getLendBsKey().get(lendForm.getBank());
        if (BooleanUtils.isTrue(isJointLoan)) {
            // 根据配置判断是走  资方联合贷放款流程 还是 小贷联合贷放款业务流  配置了走资方联合贷 否则 走小贷联合贷流程
            boolean supportFundJointLoan = jointLoanService.isOtherJointLoan(lendForm.getBank(),
                    lendForm.getUid(), lendForm.getAssetId());
            return supportFundJointLoan ?
                    configs.getLendBsKey().get(AssetIdConstant.FUND_JOINT_LOAN_LEND_BIZ_KEY) :
                    configs.getLendBsKey().get(AssetIdConstant.JOINT_LOAN_BIZ_KEY);
        }
        if (AssetIdConstant.LEND_BIZKEY_BY_ASSETID_LIST.contains(lendForm.getAssetId())) {
            bsKey = configs.getLendBsKey().get(lendForm.getAssetId());
        }
        return bsKey;
    }

    /**
     * 保费切割点落表
     * @param stageOrder
     * @param form
     * @param lendConfig
     * @return
     */
    private void setGuaranteeFeePointcut(StageOrder stageOrder, LendForm form, FundConfigLendConfig lendConfig) {
        boolean containWarrantyFee = configurationService.isContainWarrantyFee(form.getBank(), form.getAssetId());
        //保费切割点落配置值
        if (containWarrantyFee && isValidLendConfig(lendConfig)) {
            stageOrder.setGuaranteeFeePointcut(lendConfig.getFundBasicConfigModule().getGuaranteeFeePointcut());
            return;
        }
        //保费切割点落amc切割点
        if (isAmcFeeConfigured(lendConfig, form)) {
            stageOrder.setGuaranteeFeePointcut(lendConfig.getFundBasicConfigModule().getAmcFeePointcut());
            return;
        }
        //保费切割点落对客利率
        stageOrder.setGuaranteeFeePointcut(stageOrder.getInterestRate());
    }

    //非空校验
    private boolean isValidLendConfig(FundConfigLendConfig lendConfig) {
        return lendConfig != null
                && lendConfig.getFundBasicConfigModule() != null
                && lendConfig.getFundBasicConfigModule().getGuaranteeFeePointcut() != null;
    }

    //非空校验
    private boolean isAmcFeeConfigured(FundConfigLendConfig lendConfig, LendForm form) {
        if (lendConfig == null || lendConfig.getFundBasicConfigModule() == null) {
            return false;
        }

        FundBasicConfigModule basicConfig = lendConfig.getFundBasicConfigModule();
        Boolean containAMCFee = basicConfig.getContainAMCFee();
        return Boolean.TRUE.equals(containAMCFee)
                && basicConfig.getAmcFeePointcut() != null
                && graySwitcher.saveAmcPoint(form.getAssetId(), form.getUid());
    }

    //利率限定处理
    private void applyRateLimit(LendForm form, StageOrder stageOrder) {
        try {
            Map<String, Object> rateLimitMap = configs.getBankProperties().get(CommonConstant.ANNUALFEERATE_LIMIT);
            if (rateLimitMap == null || rateLimitMap.isEmpty()) {
                return;
            }
            Object rateObj = rateLimitMap.get(form.getBank());
            if (rateObj == null) {
                return;
            }
            String rateStr = rateObj.toString().trim();
            BigDecimal limitRate = new BigDecimal(rateStr);
            //如果对客利率大于限定利率,取限定利率落值
            if (stageOrder.getInterestRate().compareTo(limitRate) > 0) {
                stageOrder.setInterestRate(limitRate);
            }
        } catch (Exception e) {
            log.warn("利率限制配置格式错误，bank: {}", form.getBank(), e);
        }
    }

    //无担保对客利率上限限定处理
    private void applyCustomerRateCap(LendForm form, StageOrder stageOrder, FundConfigLendConfig lendConfig) {
        try {
            // 仅资金包在灰度配置内才处理
            if (!standardGrayChecker.supportByAssetId(
                    StandardBusinessTypeEnum.CUSTOMER_RATE_CAP_LIMIT.name(), form.getAssetId())) {
                return;
            }
            if (lendConfig == null || lendConfig.getFundBasicConfigModule() == null) {
                return;
            }
            FundBasicConfigModule fundBasicConfigModule = lendConfig.getFundBasicConfigModule();
            // 仅处理无担保（无担保费）
            if (Boolean.TRUE.equals(fundBasicConfigModule.getContainWarrantyFee())) {
                return;
            }
            BigDecimal customerRateCap = fundBasicConfigModule.getCustomerRateCap();
            if (customerRateCap == null || stageOrder.getInterestRate() == null) {
                return;
            }
            // 对客利率超过对客利率上限，按上限落值
            if (stageOrder.getInterestRate().compareTo(customerRateCap) > 0) {
                stageOrder.setInterestRate(customerRateCap);
            }
        } catch (Exception e) {
            log.warn("对客利率上限限定异常, bank: {}, assetId: {}", form.getBank(), form.getAssetId(), e);
        }
    }
}
