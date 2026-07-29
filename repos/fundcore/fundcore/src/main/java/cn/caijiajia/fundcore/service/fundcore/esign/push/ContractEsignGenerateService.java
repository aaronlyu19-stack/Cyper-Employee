package cn.caijiajia.fundcore.service.fundcore.esign.push;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.RepayDaySetOfMonthEndConfig;
import cn.caijiajia.bankgateway.common.bo.GetLoanUseResp;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.constant.ScenePeriodsEnum;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.workshop.config.FundConfigGuaranteeCompany;
import cn.caijiajia.fundconfig.common.workshop.constant.RepayDayTypeEnum;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoSnapshot;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.SetResultFundStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ESignSourceEnum;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.*;

@Slf4j
@Service
public class ContractEsignGenerateService implements IContractEsignGenerateService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private Configs configs;
    @Autowired
    private ResourceMappingTool resourceMappingTool;
    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private CreditInfoSnapshotService creditInfoSnapshotService;
    @Autowired
    private JointLoanService jointLoanService;

    private static final List<String> LEND_SUCCESS_STATUS_LIST = Lists.newArrayList(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.PAY_OFF.name(), "EXCEED");

    private static final List<String> CREDIT_END_STATUS_LIST = Lists.newArrayList(CreditStatusEnum.SUCCESS.toString(), CreditStatusEnum.DENIED.toString());


    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        if (lendTransBo == null) {
            log.warn("ContractEsignGenerateService[协议生成申请入参异常]");
            return null;
        }
        if (lendTransBo.getLendForm() == null) {
            log.warn("ContractEsignGenerateService[协议生成申请表单异常],{}", lendTransBo);
            return null;
        }
        if (StringUtils.isAnyBlank(lendTransBo.getStageOrderNo(), lendTransBo.getUid(), lendTransBo.getBank(), lendTransBo.getLendForm().getAssetId())) {
            log.warn("ContractEsignGenerateService[协议生成申请必输项缺失],{}", lendTransBo);
            return null;
        }
        StageOrder stageOrder = queryStageOrder(lendTransBo.getBizSupport(), lendTransBo.getStageOrderNo(),
                lendTransBo.getLendProcess(), lendTransBo.getLendForm(), lendTransBo.getDataJson());
        if (stageOrder == null) {
            log.warn("ContractEsignGenerateService[协议生成申请订单信息缺失],{}", lendTransBo);
            return null;
        }
        List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(lendTransBo.getStageOrderNo());
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        LprQueryResult lprQueryResult = defaultLprInfoResolveService.getLprInfoDefault(lendTransBo.getBank(), "AIBANK");
        //LPR信息
        BankContractCreatedReq.FeeRateInfo feeRateInfo = new BankContractCreatedReq.FeeRateInfo();
        if (lprQueryResult != null) {
            feeRateInfo.setFeeRate(String.valueOf(stageOrder.getFundInterestRate() != null ? stageOrder.getFundInterestRate().setScale(2, BigDecimal.ROUND_HALF_EVEN) : stageOrder.getFundInterestRate()));
            BigDecimal lprValue = new BigDecimal(stageOrder.getTotalStage() <= 12 ? lprQueryResult.getBaseRate() : lprQueryResult.getFiveBaseRate())
                    .multiply(new BigDecimal("100"))
                    .setScale(2, BigDecimal.ROUND_HALF_EVEN);
            BigDecimal interestRate = stageOrder.getFundInterestRate().subtract(lprValue).multiply(new BigDecimal("100")).setScale(0, BigDecimal.ROUND_HALF_EVEN);
            feeRateInfo.setLPRValue(String.valueOf(lprValue));
            feeRateInfo.setPublishDate(DateUtils.stringToDate(stageOrder.getTotalStage() <= 12 ? lprQueryResult.getPublishDate() : lprQueryResult.getFivePublishDate()));
            feeRateInfo.setYearPeriod(stageOrder.getTotalStage() <= 12 ? "一" : "五");
            feeRateInfo.setInterestrate(String.valueOf(interestRate));
            feeRateInfo.setDailyRate(stageOrder.getFundInterestRate().divide(new BigDecimal(360), 4, BigDecimal.ROUND_HALF_EVEN).toString());//日利率
            feeRateInfo.setFixedMonthlyRate(stageOrder.getFundInterestRate().divide(new BigDecimal(12), 4, BigDecimal.ROUND_HALF_EVEN).toString());//月利率
            feeRateInfo.setQuotationrate(String.valueOf(stageOrder.getFundInterestRate().subtract(lprValue).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
            if (lendTransBo.getLendForm() != null && lendTransBo.getLendForm().getAnnualFeeRate() != null) {
                BigDecimal annualFeeRate=lendTransBo.getLendForm().getAnnualFeeRate();
                //对客利率限定配置处理
                annualFeeRate=applyRateLimit(annualFeeRate,lendTransBo.getBank());
                feeRateInfo.setIrrFeeRate(String.valueOf(annualFeeRate.setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                feeRateInfo.setGuaranteeRate(String.valueOf(annualFeeRate.subtract(stageOrder.getFundInterestRate()).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                feeRateInfo.setGuaranteeRate24(String.valueOf(annualFeeRate.subtract(stageOrder.getFundInterestRate()).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                if (annualFeeRate.compareTo(new BigDecimal(23.99)) > 0) {
                    feeRateInfo.setGuaranteeRate24(String.valueOf(new BigDecimal(23.99).subtract(stageOrder.getFundInterestRate()).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                }
                feeRateInfo.setIrrDailyFeeRate(annualFeeRate.divide(new BigDecimal(360), 4, RoundingMode.HALF_EVEN).toString());
                feeRateInfo.setIrrMonthlyFeeRate(annualFeeRate.divide(new BigDecimal(12), 4, BigDecimal.ROUND_HALF_EVEN).toString());

                //新增保费切割点配置传输,订单表落值就传,不配就不传
                if (stageOrder != null && stageOrder.getGuaranteeFeePointcut() != null) {
                    feeRateInfo.setGuaranteeCutRate(String.valueOf(stageOrder.getGuaranteeFeePointcut().setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                    feeRateInfo.setGuaranteeCutQuotationRate(String.valueOf(stageOrder.getGuaranteeFeePointcut().subtract(lprValue).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                    feeRateInfo.setGuaranteeCutInterestRate(String.valueOf(stageOrder.getGuaranteeFeePointcut().subtract(lprValue).multiply(new BigDecimal("100")).setScale(0, BigDecimal.ROUND_HALF_EVEN)));
                }
            }
        }
        //授信信息
        BankContractCreatedReq.CreditInfo esignCreditInfo = new BankContractCreatedReq.CreditInfo();
        if (creditInfo != null) {
            esignCreditInfo.setBankCreditNo(creditInfo.getRsv1() != null ? creditInfo.getRsv1() : lendTransBo.getCreditApplyNo());
            esignCreditInfo.setCreditTime(creditInfo.getCreditAt() != null ? creditInfo.getCreditAt() : new Date());
            esignCreditInfo.setCreditApplyNo(creditInfo.getRsv1());
            esignCreditInfo.setCreditStartDate(creditInfo.getCreditAt() != null ? creditInfo.getCreditAt() : null);
            esignCreditInfo.setCreditEndDate(creditInfo.getRsv2() != null ? DateUtils.stringToDate(creditInfo.getRsv2()) : null);
            esignCreditInfo.setCreditLimit(Optional.ofNullable(creditInfo.getCreditLimit()).orElse(0));
        }
        //分期还款计划
        List<BankContractCreatedReq.StagePlanInfo> listStagePlan = new ArrayList<>();
        if (stagePlanList != null && !stagePlanList.isEmpty()) {
            stagePlanList.forEach(o -> {
                BankContractCreatedReq.StagePlanInfo stagePlanInfo = new BankContractCreatedReq.StagePlanInfo();
                stagePlanInfo.setBankPlanInterest(o.getInterest());
                stagePlanInfo.setStageNo(o.getStageNo());
                stagePlanInfo.setBankPlanPrincipal(o.getPrincipal());
                stagePlanInfo.setBankPlanRepayDate(o.getRepayDate());
                stagePlanInfo.setBankPlanTotalAmount(o.getTotalAmount());
                listStagePlan.add(stagePlanInfo);
            });
        }
        //卡信息
        BankContractCreatedReq.CardInfo cardInfo = new BankContractCreatedReq.CardInfo();
        //借款卡信息
        CardVo lendCardInfo = resourceMappingTool.getCardNo(stageOrder.getLendCardNo(), Lists.newArrayList(ESignSourceEnum.LEND_CARD));
        CardVo repayCardInfo = resourceMappingTool.getCardNo(StringUtils.isNotBlank(lendTransBo.getLendForm().getDebitCardNo()) ? lendTransBo.getLendForm().getDebitCardNo() : stageOrder.getLendCardNo(), Lists.newArrayList(ESignSourceEnum.REPAY_CARD));
        if (lendCardInfo != null) {
            cardInfo.setLendCardId(lendCardInfo.getCardId());
        }
        //还款卡信息
        if (repayCardInfo != null) {
            cardInfo.setRepayCardId(repayCardInfo.getCardId());
            cardInfo.setBindTime(repayCardInfo.getCreatedAt());
        }
        //订单信息
        BankContractCreatedReq.LendInfo lendInfo = new BankContractCreatedReq.LendInfo();
        lendInfo.setOrderNo(stageOrder.getStageOrderNo());
        lendInfo.setCardInfo(cardInfo);
        lendInfo.setFeeRateInfo(feeRateInfo);
        lendInfo.setStagePlanInfoList(listStagePlan);
        lendInfo.setLoanNo(stageOrder.getLoanReceiptNo());
        lendInfo.setTrustName(covertTrustName(lendTransBo.getLendForm()));
        lendInfo.setBankPlanInterestAll(bankPlanInterestAll(listStagePlan));

        if (lendTransBo.getLendProcess() != null) {
            if (BizSupportEnum.CREDIT == lendTransBo.getBizSupport()) {
                lendInfo.setContractNoNew(lendTransBo.getLendProcess().getCreditApplyNo());
            } else {
                lendInfo.setContractNoNew(lendTransBo.getLendProcess().getApplyNo());
            }
        }
        lendInfo.setRepaymentDay(stageOrder.getBizDate() != null ? String.valueOf(new DateTime(stageOrder.getBizDate()).getDayOfMonth()) : String.valueOf(new DateTime().getDayOfMonth()));
        Date loanEndDate = new DateTime(stageOrder.getBizDate()).plusMonths(stageOrder.getTotalStage()).toDate();
        //如果资金配资中心配置还款日是放款日对日&月末固定日,取配置中心内配置的月末固定值
        RepayDaySetOfMonthEndConfig repayDaySetOfMonthEndConfig = fundConfigService.repayDaySetOfMonthEndConfig(lendTransBo.getBank(), lendTransBo.getAssetId());
        if (repayDaySetOfMonthEndConfig != null && RepayDayTypeEnum.DAY2DAY_ME.name().equals(repayDaySetOfMonthEndConfig.getType()) && !CollectionUtils.isEmpty(repayDaySetOfMonthEndConfig.getMonthEndDays()) && repayDaySetOfMonthEndConfig.getFixedDay() != null) {
            if (repayDaySetOfMonthEndConfig.getMonthEndDays().contains(Integer.valueOf(lendInfo.getRepaymentDay()))) {
                lendInfo.setRepaymentDay(String.valueOf(repayDaySetOfMonthEndConfig.getFixedDay()));
                loanEndDate = new DateTime(stageOrder.getBizDate())
                        .plusMonths(stageOrder.getTotalStage())
                        .withDayOfMonth(repayDaySetOfMonthEndConfig.getFixedDay())
                        .toDate();
            }
        }
        lendInfo.setLoanStartDate(stageOrder.getBizDate() != null ? stageOrder.getBizDate() : new Date());
        if (stagePlanList != null && !stagePlanList.isEmpty()) {
            lendInfo.setLoanEndDate(stagePlanList.stream().max((o1, o2) -> o1.getStageNo() - o2.getStageNo()).get().getRepayDate());
        } else {
            lendInfo.setLoanEndDate(loanEndDate);
        }
        lendInfo.setPrinciple(stageOrder.getAmount());
        lendInfo.setStage(stageOrder.getTotalStage());
        //资金用途
        lendInfo.setLoanUsage(getLoanUsage(lendTransBo, stageOrder));

        if (stageOrder.getFundStatus().equals(SetResultFundStatusEnum.UNKNOWN.name())) {
            LendForm lendForm = Optional.ofNullable(lendTransBo.getLendForm()).orElse(new LendForm());
            List<StagePlanBo> planList = Optional.ofNullable(lendForm.getPlanList()).orElse(new ArrayList<>());
            int interestAll = planList.stream().mapToInt(stagePlanBo -> Optional.ofNullable(stagePlanBo.getInterest())
                    .orElse(0)).sum();
            int warrantyFee = planList.stream().mapToInt(stagePlanBo -> Optional.ofNullable(stagePlanBo.getWarrentyFee())
                    .orElse(0)).sum();
            lendInfo.setBankPlanInterestAll(interestAll);
            lendInfo.setShuhefuwufeiall(warrantyFee);
            lendInfo.setGuaranteeFee12(planList.stream().map(stagePlanBo -> Optional.ofNullable(stagePlanBo.getOrigSchdGuarFeeOut()).orElse(0)).reduce(Integer::sum).orElse(0));
            lendInfo.setGuaranteeFee24(planList.stream().map(stagePlanBo -> Optional.ofNullable(stagePlanBo.getOrigSchdGuarFeeIn()).orElse(0)).reduce(Integer::sum).orElse(0));
        }
        //担保费
        if (stageOrder.getFundStatus().equals(SetResultFundStatusEnum.LENDING.name()) ||
                stageOrder.getFundStatus().equals(SetResultFundStatusEnum.PAY_OFF.name())) {
            int shuhefuwufeiall = resourceMappingTool.getWarrantyFeeNew(lendTransBo.getUid(), lendTransBo.getStageOrderNo());
            lendInfo.setShuhefuwufeiall(shuhefuwufeiall);
            int GUARANTEE_FEE_IN = resourceMappingTool.getWarrantyFeeNew_D(lendTransBo.getUid(), lendTransBo.getStageOrderNo(), SubBnpTypeEnum.GUARANTEE_FEE_IN.name());
            lendInfo.setGuaranteeFee24(GUARANTEE_FEE_IN);
            int GUARANTEE_FEE_OUT = resourceMappingTool.getWarrantyFeeNew_D(lendTransBo.getUid(), lendTransBo.getStageOrderNo(), SubBnpTypeEnum.GUARANTEE_FEE_OUT.name());
            lendInfo.setGuaranteeFee12(GUARANTEE_FEE_OUT);
        }

        //担保公司信息
        getGuaranteeCompany(stageOrder, lendInfo);


        return BankContractCreatedReq.builder().bank(lendTransBo.getBank()).assetId(lendTransBo.getLendForm().getAssetId()).scenePeriods(buildScenePeriods(lendTransBo, processContext.getFacts(), creditInfo, stageOrder))
                .lendInfo(lendInfo).creditInfo(esignCreditInfo).uid(lendTransBo.getUid()).reqSerial(UUID.randomUUID().toString())
                .signDate(stageOrder.getBizDate() != null ? stageOrder.getBizDate() : new Date()).productCd(stageOrder.getProduct())
                .guaranteeModel(stageOrder.getGuaranteeModel())
                .channel(getChannel(stageOrder))
                .build();
    }

    private String getChannel(StageOrder stageOrder) {
        try {
            if (StringUtils.isNotBlank(stageOrder.getExtend())) {
                OrderExtendBo orderExtendBo = JSONObject.parseObject(stageOrder.getExtend(), OrderExtendBo.class);
                return orderExtendBo.getLendSource();
            }
        } catch (Exception e) {
            log.warn("ContractCallService,getChannel,异常", e);
        }
        return null;
    }

    private String getLoanUsage(LendTransBo lendTransBo, StageOrder stageOrder) {

        String loanUsage = lendTransBo.getLendForm().getComUseType();
        List<GetLoanUseResp> loanUseResps = configs.getLoanUseConfig().get(lendTransBo.getBank());
        if (CollectionUtils.isEmpty(loanUseResps)) {
            loanUseResps = configs.getLoanUseConfig().get("DEFAULT");
        }
        if (CollectionUtils.isNotEmpty(loanUseResps)) {
            String otherKey = "999";
            String finalLoanUsage = Optional.ofNullable(loanUsage).orElse(otherKey);
            GetLoanUseResp useResp = loanUseResps.stream()
                    .filter(loanUseResp -> eval2Parser(stageOrder, finalLoanUsage, loanUseResp)).findFirst()
                    .orElse(loanUseResps.stream().filter(loanUseResp -> loanUseResp.getKey().equals(otherKey))
                            .findFirst().orElse(GetLoanUseResp.builder().key("9").label("个人消费").build()));
            return useResp.getLabel();
        }
        return loanUsage;
    }

    /**
     * 根据业务支持类型、订单号、放款处理参数和数据JSON对象查询分期订单信息。
     * 如果根据订单号未查询到订单，且满足联合贷授信业务条件，则尝试从数据JSON对象中获取联合贷分期订单信息。
     *
     * @param bizSupport   当前处理的业务类型，枚举类型
     * @param stageOrderNo 分期订单号
     * @param lendProcess  放款过程中的参数
     * @param dataJson     体系化取数结果，JSON对象
     * @return 分期订单信息，如果未查询到则返回null
     */
    private StageOrder queryStageOrder(BizSupportEnum bizSupport, String stageOrderNo, LendProcessParam lendProcess,
                                       LendForm lendForm, JSONObject dataJson) {
        // 根据分期订单号从服务中查询分期订单信息
        StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(stageOrderNo);
        // 如果未查询到订单，且当前业务为联合贷的授信业务
        if (order == null && jointLoanService.isJointLoan(lendProcess, lendForm) && BizSupportEnum.CREDIT.equals(bizSupport)) {
            // 从数据JSON对象中获取联合贷分期订单信息
            order = jointLoanService.queryJointLoanOrderFromJson(dataJson);
        }

        return order;
    }

    private static final ExpressionParser PARSER = new SpelExpressionParser();

    private boolean eval2Parser(StageOrder stageOrder, String comUseType, GetLoanUseResp resp) {
        try {
            String prefix = "SPEL@";
            if (resp.getKey().equals(comUseType)) {
                return true;
            }
            if (!resp.getKey().startsWith(prefix)) {
                return false;
            }
            String expression = resp.getKey().replaceAll(prefix, "");
            EvaluationContext context = new StandardEvaluationContext();
            context.setVariable("lendAmount", stageOrder.getAmount());
            context.setVariable("usage", Integer.parseInt(comUseType));
            boolean v1 = PARSER.parseExpression(expression).getValue(context, boolean.class);
            return v1;
        } catch (Exception e) {
            log.error("ContractEsignGenerateService.eval2Parser,处理异常,{}", JSONObject.toJSONString(resp), e);
            return false;
        }
    }

    public static void main(String[] args) {
        try {
            GetLoanUseResp resp = new GetLoanUseResp();
            resp.setKey("1");
            String comUseType = "1";

            String prefix = "SPEL@";
            if (resp.getKey().equals(comUseType)) {
                System.out.println("1");
            }
            resp.setKey("SPEL@#usage==1&&#lendAmount>=100");
            resp.setLabel("个人消费");
            if (!resp.getKey().contains(prefix)) {
                System.out.println("2");
            }
            String expression = resp.getKey().replaceAll(prefix, "");
            EvaluationContext context = new StandardEvaluationContext();
            context.setVariable("lendAmount", 100);
            context.setVariable("usage", Integer.parseInt(comUseType));
            ExpressionParser parser = new SpelExpressionParser();
            boolean v1 = parser.parseExpression(expression).getValue(context, boolean.class);
            System.out.println("1" + v1);

        } catch (Exception e) {
        }
    }


    private void getGuaranteeCompany(StageOrder stageOder, BankContractCreatedReq.LendInfo lendInfo) {
        if (stageOder.getGuaranteeModel().equals(CutLineModelEnum.UNSECURED.getModel())) {
            return;
        }
        try {
            FundConfigBasicConfig fundConfigBasicConfig = configurationService.getBasicConfig(stageOder.getFund(), stageOder.getAssetId());
            if (fundConfigBasicConfig != null && fundConfigBasicConfig.getPartnerBasicConfigModule() != null) {
                PartnerBasicConfigModule partnerBasicConfigModule = fundConfigBasicConfig.getPartnerBasicConfigModule();
                if (stageOder.getGuaranteeModel().equals(CutLineModelEnum.NORMAL.getModel())) {
                    lendInfo.setMasterGuaranteeCpy(partnerBasicConfigModule.getGuaranteeCompany());
                    FundConfigGuaranteeCompany fundConfigGuaranteeCompany = configurationService.getGuaranteeCompanyAddr(partnerBasicConfigModule.getGuaranteeCompanyCode());
                    lendInfo.setMasterGuaranteeCpyAddr(fundConfigGuaranteeCompany.getGuaranteeLocation());
                } else if (stageOder.getGuaranteeModel().equals(CutLineModelEnum.CUT_LINE_MODE_UNION.getModel())) {
                    lendInfo.setMasterGuaranteeCpy(partnerBasicConfigModule.getUnionMasterGuaranteeCompany());
                    lendInfo.setUnionGuaranteeCpy(partnerBasicConfigModule.getUnionUnionGuaranteeCompany());
                    FundConfigGuaranteeCompany fundConfigGuaranteeCompany = configurationService.getGuaranteeCompanyAddr(partnerBasicConfigModule.getUnionGuaranteeCompanyCode());
                    lendInfo.setMasterGuaranteeCpyAddr(fundConfigGuaranteeCompany.getGuaranteeLocation());
                    lendInfo.setUnionGuaranteeCpyAddr(fundConfigGuaranteeCompany.getUnionGuaranteeLocation());
                }
            }
        } catch (Exception e) {
            log.warn("ContractEsignGenerateService.getGuaranteeCompany[资金配置中心取数异常]");
        }

    }


    /**
     * Σ资方应还利息
     *
     * @param listStagePlan
     * @return
     */
    private int bankPlanInterestAll(List<BankContractCreatedReq.StagePlanInfo> listStagePlan) {
        return listStagePlan.stream()
                .filter(v -> v.getBankPlanInterest() != null)
                .mapToInt(BankContractCreatedReq.StagePlanInfo::getBankPlanInterest)
                .sum();
    }

    /**
     * 一般用于信托类的信托名称
     *
     * @param lendForm
     * @return
     */
    private String covertTrustName(LendForm lendForm) {
        FundsPartner fundsPartner = fundConfigService.getFundsPartner(lendForm.getBank(), lendForm.getAssetId());
        if (fundsPartner != null) {
            return fundsPartner.getAssetName();
        }
        return null;
    }

    private String getCreditEndStatus(LendTransBo lendTransBo, String creditStatus) {
        StatusEnum creditApplyResultStatus = Optional.ofNullable(lendTransBo.getLendProcess())
                .map(LendProcessParam::getCreditResult)
                .map(CreditApplyResult::getStatus)
                .orElse(null);
        if (Objects.equals(creditApplyResultStatus, StatusEnum.SUCCESS)
                || Objects.equals(creditStatus, CreditStatusEnum.SUCCESS.name())) {
            return CreditStatusEnum.SUCCESS.name();
        }
        if (Objects.equals(creditApplyResultStatus, StatusEnum.FAIL)
                || Objects.equals(creditStatus, CreditStatusEnum.DENIED.name())) {
            return CreditStatusEnum.DENIED.name();
        }
        return creditStatus;
    }

    public List<String> buildScenePeriods(LendTransBo lendTransBo, Map<String, Object> facts, CreditInfo creditInfo, StageOrder stageOrder) {
//        Map facts = context.getFacts();
        List<String> scenePeriods = new ArrayList<>();
        // 判断当前是否是授信环节
        if (BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())) {
            scenePeriods.add(ScenePeriodsEnum.CREDIT_BANK.name());
            // 授信前，授信状态肯定还在处理中
            if (facts.containsKey(CREDIT_BEFORE_UPLOAD_INFO_FLAG) && creditInfo != null && !CREDIT_END_STATUS_LIST.contains(convertCreditStatus(creditInfo, lendTransBo.getLendProcess().getCreditApplyNo()))) {
                scenePeriods.add(ScenePeriodsEnum.CREDIT_BANK_B.name());
            }
            String creditStatus = getCreditEndStatus(lendTransBo, convertCreditStatus(creditInfo, lendTransBo.getLendProcess().getCreditApplyNo()));
            // 授信后，授信状态肯定已经有结果了
            if (facts.containsKey(CREDIT_AFTER_UPLOAD_INFO_FLAG) && CREDIT_END_STATUS_LIST.contains(creditStatus)) {
                scenePeriods.add(CreditStatusEnum.SUCCESS.toString().equals(creditStatus) ? ScenePeriodsEnum.CREDIT_BANK_AS.name() : ScenePeriodsEnum.CREDIT_BANK_AF.name());
            }
        }

        // 判断当前是否是借款环节
        if (BizSupportEnum.LEND.equals(lendTransBo.getBizSupport())) {
            scenePeriods.add(ScenePeriodsEnum.LEND_BANK.name());
            // 放款前，订单的状态肯定是放款中
            if (facts.containsKey(LEND_BEFORE_UPLOAD_INFO_FLAG) && stageOrder != null && StagePlanStatusEnum.UNKNOWN.name().equals(stageOrder.getFundStatus())) {
                scenePeriods.add(ScenePeriodsEnum.LEND_BANK_B.name());
            }
            // 放款后，订单的状态肯定是有结果了
            if (facts.containsKey(LEND_AFTER_UPLOAD_INFO_FLAG) && stageOrder != null && !StagePlanStatusEnum.UNKNOWN.name().equals(stageOrder.getFundStatus())) {
                scenePeriods.add(LEND_SUCCESS_STATUS_LIST.contains(stageOrder.getFundStatus()) ? ScenePeriodsEnum.LEND_BANK_AS.name() : ScenePeriodsEnum.LEND_BANK_AF.name());
            }
        }

        if (BizSupportEnum.COMM_CERT_APPLY.equals(lendTransBo.getBizSupport())) {
            CertTypeEnum certTypeEnum = lendTransBo.getCertTypeEnum();
            if (CertTypeEnum.LOAN.equals(certTypeEnum)) {
                scenePeriods.add("LOAN_VOUCHER");
            }

            if (CertTypeEnum.COMPENSATION.equals(certTypeEnum)) {
                scenePeriods.add("COMPENSATION_VOUCHER");
            }

            if (CertTypeEnum.SETTLE.equals(certTypeEnum)) {
                scenePeriods.add("PAYOFF_VOUCHER");
            }
        }


        //修复协议订单协议生成
        if (lendTransBo.isFixEsignFlag()) {
            convertFixEsignFlagScenePeriods(lendTransBo, scenePeriods, facts, stageOrder, creditInfo);
            if (StringUtils.isNotBlank(lendTransBo.getExcludeScene())) {
                List<String> excludeScene = Arrays.asList(lendTransBo.getExcludeScene().split("\\|"));
                return scenePeriods.stream().filter(e -> !excludeScene.contains(e)).collect(Collectors.toList());
            }
        }

        return scenePeriods;
    }

    private String convertCreditStatus(CreditInfo creditInfo, String creditApplyNo) {
        if (StringUtils.isNotBlank(creditApplyNo) && !Objects.equals(creditInfo.getRsv1(), creditApplyNo)) {
            CreditInfoSnapshot creditInfoSnapshot = creditInfoSnapshotService.queryCreditInfoSnapshotByApplyNo(creditApplyNo);
            return creditInfoSnapshot != null ? creditInfoSnapshot.getCreditStatus() : Optional.ofNullable(creditInfo).map(CreditInfo::getCreditStatus).orElse(null);
        }
        return Optional.ofNullable(creditInfo).map(CreditInfo::getCreditStatus).orElse(null);
    }

    private void convertFixEsignFlagScenePeriods(LendTransBo lendTransBo, List<String> scenePeriods,
                                                 Map<String, Object> facts, StageOrder stageOrder, CreditInfo creditInfo) {
        // 授信前【修复协议订单协议生成】
        if (facts.containsKey(CREDIT_BEFORE_UPLOAD_INFO_FLAG) && BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())
                && creditInfo != null && lendTransBo.isFixEsignFlag()
                && CREDIT_END_STATUS_LIST.contains(creditInfo.getCreditStatus())) {
            scenePeriods.add(ScenePeriodsEnum.CREDIT_BANK_B.name());
        }
        // 放款前【修复协议订单协议生成】
        if (facts.containsKey(LEND_BEFORE_UPLOAD_INFO_FLAG) && BizSupportEnum.LEND.equals(lendTransBo.getBizSupport())
                && stageOrder != null && lendTransBo.isFixEsignFlag()
                && !StagePlanStatusEnum.UNKNOWN.name().equals(stageOrder.getFundStatus())) {
            scenePeriods.add(ScenePeriodsEnum.LEND_BANK_B.name());
        }

    }

    //对客利率限定配置处理
    private BigDecimal applyRateLimit(BigDecimal annualFeeRate, String bank) {
        try {
            Map<String, Object> rateLimitMap = configs.getBankProperties().get(CommonConstant.ANNUALFEERATE_LIMIT);
            if (rateLimitMap == null || rateLimitMap.isEmpty()) {
                return annualFeeRate;
            }
            Object rateObj = rateLimitMap.get(bank);
            if (rateObj == null) {
                return annualFeeRate;
            }
            String rateStr = rateObj.toString().trim();
            BigDecimal limitRate = new BigDecimal(rateStr);
            //如果对客利率大于限定利率,取限定利率落值
            if (annualFeeRate.compareTo(limitRate) > 0) {
               return limitRate;
            }
            return annualFeeRate;
        } catch (Exception e) {
            log.warn("利率限制配置格式错误，bank: {}", bank, e);
            return annualFeeRate;
        }
    }
}