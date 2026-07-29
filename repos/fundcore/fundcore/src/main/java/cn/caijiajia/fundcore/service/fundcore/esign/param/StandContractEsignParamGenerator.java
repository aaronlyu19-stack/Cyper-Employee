package cn.caijiajia.fundcore.service.fundcore.esign.param;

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
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.contract.StandFlowContractElementBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.contract.LendQueryContractPropertiesConst;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoSnapshot;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.SetResultFundStatusEnum;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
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
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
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
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.*;

/**
 * @desc ：协议参数 生成器
 * 针对http://wiki.caijj.net/pages/resumedraft.action?draftId=326666974&draftShareId=9f65605e-db50-408d-9b2e-8d6d19930459 的协议治理
 * @auth ：majc
 * @date ：2024/11/8
 **/
@Slf4j
@Service
public class StandContractEsignParamGenerator {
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


    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        if (lendTransBo == null) {
            log.warn("StandContractEsignParamGenerator,[协议生成申请入参异常]");
            return null;
        }
        if (lendTransBo.getLendForm() == null) {
            log.warn("StandContractEsignParamGenerator,[协议生成申请表单异常],{}", lendTransBo);
            return null;
        }

        if (StringUtils.isAnyBlank(lendTransBo.getStageOrderNo(), lendTransBo.getUid(), lendTransBo.getBank(), lendTransBo.getLendForm().getAssetId())) {
            log.warn("StandContractEsignParamGenerator,[协议生成申请必输项缺失],{}", lendTransBo);
            return null;
        }
        StageOrder stageOrder = queryStageOrder(lendTransBo.getBizSupport(), lendTransBo.getStageOrderNo(),
                lendTransBo.getLendProcess(), lendTransBo.getLendForm(), lendTransBo.getDataJson());
        if (stageOrder == null) {
            log.warn("StandContractEsignParamGenerator,[协议生成申请订单信息缺失],{}", lendTransBo);
            return null;
        }
        // 获取基础业务数据
        List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(lendTransBo.getStageOrderNo());
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());

        //LPR信息
        BankContractCreatedReq.FeeRateInfo feeRateInfo = getFeeRateInfo(lendTransBo, stageOrder);
        //授信信息
        BankContractCreatedReq.CreditInfo esignCreditInfo = getEsignCreditInfo(lendTransBo, creditInfo);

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
        BankContractCreatedReq.LendInfo lendInfo = getLendInfo(lendTransBo, stageOrder, stagePlanList);
        // 根据授信和借款 设置合同编号
        setContractNoNew(lendTransBo, lendInfo);
        lendInfo.setOrderNo(stageOrder.getStageOrderNo());
        lendInfo.setCardInfo(cardInfo);
        lendInfo.setFeeRateInfo(feeRateInfo);
        lendInfo.setLoanNo(stageOrder.getLoanReceiptNo());
        lendInfo.setTrustName(covertTrustName(lendTransBo.getLendForm()));
        //分期还款计划
        List<BankContractCreatedReq.StagePlanInfo> listStagePlan = getStagePlanInfos(stagePlanList, stageOrder, lendTransBo);
        lendInfo.setStagePlanInfoList(listStagePlan);
        lendInfo.setBankPlanInterestAll(bankPlanInterestAll(listStagePlan));

        BankContractCreatedReq bankContractCreatedReq = BankContractCreatedReq.builder().bank(lendTransBo.getBank()).assetId(lendTransBo.getLendForm().getAssetId()).scenePeriods(buildScenePeriods(lendTransBo, processContext.getFacts(), creditInfo, stageOrder))
                .lendInfo(lendInfo).creditInfo(esignCreditInfo).uid(lendTransBo.getUid()).reqSerial(UUID.randomUUID().toString())
                .signDate(stageOrder.getBizDate() != null ? stageOrder.getBizDate() : new Date()).productCd(stageOrder.getProduct())
                .guaranteeModel(stageOrder.getGuaranteeModel())
                .build();

        buildFundDefined(bankContractCreatedReq, lendTransBo);
        return bankContractCreatedReq;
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
    private StageOrder queryStageOrder(BizSupportEnum bizSupport, String stageOrderNo,
                                       LendProcessParam lendProcess, LendForm lendForm, JSONObject dataJson) {
        // 根据分期订单号从服务中查询分期订单信息
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        // 如果未查询到订单，且当前业务为联合贷的授信业务
        if (order == null && jointLoanService.isJointLoan(lendProcess, lendForm) && BizSupportEnum.CREDIT.equals(bizSupport)) {
            // 从数据JSON对象中获取联合贷分期订单信息
            order = jointLoanService.queryJointLoanOrderFromJson(dataJson);
        }

        return order;
    }

    /**
     * 针对资方参数定制化逻辑
     *
     * @param bankContractCreatedReq
     * @param lendTransBo
     */
    private void buildFundDefined(BankContractCreatedReq bankContractCreatedReq, LendTransBo lendTransBo) {
        BankContractCreatedReq.CreditInfo creditInfo = bankContractCreatedReq.getCreditInfo();
        BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();

        StandFlowContractElementBo standFlowContractElementBo = Optional.ofNullable(lendTransBo.getStandFlowContractElementBo()).orElse(new StandFlowContractElementBo());
        if (standFlowContractElementBo.getBankCreditContractNo() != null && StringUtils.isBlank(creditInfo.getBankCreditConNo())) {
            creditInfo.setBankCreditConNo(standFlowContractElementBo.getBankCreditContractNo());
        }
        // 目前针对阳光消金需要资方返回的参数作为协议参数
        // 后续如果有资方需要以资方个性化参数来作为协议参数，则以此该标准进行处理
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        if (lendResult == null || lendResult.getLendExtParam() == null) {
            return;
        }
        Map<String, String> lendExtParam = lendResult.getLendExtParam();
        BankContractCreatedReq.FeeRateInfo feeRateInfo = bankContractCreatedReq.getLendInfo().getFeeRateInfo();

        if (lendExtParam.containsKey(LendQueryContractPropertiesConst.LPR_RELEASE_DATE) && feeRateInfo != null) {
            feeRateInfo.setPublishDate(DateUtils.stringToDate(lendExtParam.get(LendQueryContractPropertiesConst.LPR_RELEASE_DATE), DateStyle.YYYYMMDD));
        }

        if (lendExtParam.containsKey(LendQueryContractPropertiesConst.FIRST_REPAY_DUE_DATE)) {
            lendInfo.setRepaymentDay(lendExtParam.get(LendQueryContractPropertiesConst.FIRST_REPAY_DUE_DATE).substring(6));
        }
        if (lendExtParam.containsKey(LendQueryContractPropertiesConst.LPR_PRICING) && feeRateInfo != null) {
            feeRateInfo.setLPRValue(new BigDecimal(lendExtParam.get(LendQueryContractPropertiesConst.LPR_PRICING)).multiply(new BigDecimal("100"))
                    .setScale(2, BigDecimal.ROUND_HALF_EVEN).toString());
        }
        if (lendExtParam.containsKey(LendQueryContractPropertiesConst.LPR_FLOAT_POINT) && feeRateInfo != null) {
            feeRateInfo.setInterestrate(String.valueOf(new BigDecimal(lendExtParam.get(LendQueryContractPropertiesConst.LPR_FLOAT_POINT)).multiply(new BigDecimal(10000))));
        }

    }

    /**
     * 设置合同编号
     *
     * @param lendTransBo
     * @param lendInfo
     */
    private void setContractNoNew(LendTransBo lendTransBo, BankContractCreatedReq.LendInfo lendInfo) {
        if (lendTransBo.getLendProcess() != null) {
            String contractNoNew;
            if (BizSupportEnum.CREDIT == lendTransBo.getBizSupport()) {
                contractNoNew = lendTransBo.getLendProcess().getCreditApplyNo();
            } else {
                contractNoNew = lendTransBo.getLendProcess().getApplyNo();
            }
            lendInfo.setContractNoNew(contractNoNew);
        }
    }


    /**
     * 组装放款信息
     *
     * @param lendTransBo
     * @param stageOrder
     * @param stagePlanList
     * @return
     */
    private BankContractCreatedReq.LendInfo getLendInfo(LendTransBo lendTransBo, StageOrder stageOrder, List<StagePlan> stagePlanList) {
        BankContractCreatedReq.LendInfo lendInfo = new BankContractCreatedReq.LendInfo();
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
            lendInfo.setLoanEndDate(stagePlanList.stream().max(Comparator.comparingInt(StagePlan::getStageNo)).get().getRepayDate());
        } else {
            lendInfo.setLoanEndDate(loanEndDate);
        }
        lendInfo.setPrinciple(stageOrder.getAmount());
        lendInfo.setStage(stageOrder.getTotalStage());
        //资金用途
        lendInfo.setLoanUsage(getLoanUsage(lendTransBo, stageOrder));

        // 放款前担保费、服务费
        if (stageOrder.getFundStatus().equals(SetResultFundStatusEnum.UNKNOWN.name())) {
            LendForm lendForm = Optional.ofNullable(lendTransBo.getLendForm()).orElse(new LendForm());
            List<StagePlanBo> planList = Optional.ofNullable(lendForm.getPlanList()).orElse(new ArrayList<>());
            int warrantyFee = planList.stream().mapToInt(stagePlanBo -> Optional.ofNullable(stagePlanBo.getWarrentyFee())
                    .orElse(0)).sum();
            lendInfo.setShuhefuwufeiall(warrantyFee);
            lendInfo.setGuaranteeFee12(planList.stream().map(stagePlanBo -> Optional.ofNullable(stagePlanBo.getOrigSchdGuarFeeOut()).orElse(0)).reduce(Integer::sum).orElse(0));
            lendInfo.setGuaranteeFee24(planList.stream().map(stagePlanBo -> Optional.ofNullable(stagePlanBo.getOrigSchdGuarFeeIn()).orElse(0)).reduce(Integer::sum).orElse(0));
        }
        // 放款后担保费、服务费
        if (stageOrder.getFundStatus().equals(SetResultFundStatusEnum.LENDING.name()) ||
                stageOrder.getFundStatus().equals(SetResultFundStatusEnum.PAY_OFF.name())) {
            int shuhefuwufeiall = resourceMappingTool.getWarrantyFeeNew(lendTransBo.getUid(), lendTransBo.getStageOrderNo());
            lendInfo.setShuhefuwufeiall(shuhefuwufeiall);
            int GUARANTEE_FEE_IN = resourceMappingTool.getWarrantyFeeNew_D(lendTransBo.getUid(), lendTransBo.getStageOrderNo(), SubBnpTypeEnum.GUARANTEE_FEE_IN.name());
            lendInfo.setGuaranteeFee24(GUARANTEE_FEE_IN);
            int GUARANTEE_FEE_OUT = resourceMappingTool.getWarrantyFeeNew_D(lendTransBo.getUid(), lendTransBo.getStageOrderNo(), SubBnpTypeEnum.GUARANTEE_FEE_OUT.name());
            lendInfo.setGuaranteeFee12(GUARANTEE_FEE_OUT);
        }

        // 担保公司信息
        getGuaranteeCompany(stageOrder, lendInfo);

        // 联合贷放款方的名称
        //  针对WIKI问题:1.2 unionLender
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        if (creditResult != null && creditResult.getRespJson() != null) {
            lendInfo.setUnionLender(creditResult.getRespJson().getString("unionLender"));
        }
        return lendInfo;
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


    /**
     * 组装还款计划分期信息
     *
     * @param stagePlanList
     * @param lendTransBo
     * @return
     */
    private List<BankContractCreatedReq.StagePlanInfo> getStagePlanInfos(List<StagePlan> stagePlanList, StageOrder stageOrder, LendTransBo lendTransBo) {
        List<BankContractCreatedReq.StagePlanInfo> contractStagePlanList = new ArrayList<>();

        //贷款本金
        Integer totalPrincipal = stageOrder.getAmount();
        AtomicInteger prePrincipal = new AtomicInteger(0);

        // 如果未生成本地分期计划，则使用上游的分期计划进行组装
        if (CollectionUtils.isEmpty(stagePlanList)) {
            LendForm lendForm = lendTransBo.getLendForm();
            List<StagePlanBo> planList = lendForm.getPlanList();
            if (CollectionUtils.isEmpty(planList)) {
                return contractStagePlanList;
            }
            contractStagePlanList = planList.stream().sorted(Comparator.comparing(StagePlanBo::getStage)).map(o -> {
                BankContractCreatedReq.StagePlanInfo stagePlanInfo = new BankContractCreatedReq.StagePlanInfo();
                stagePlanInfo.setBankPlanInterest(o.getInterest());
                stagePlanInfo.setStageNo(o.getStage());
                stagePlanInfo.setBankPlanPrincipal(o.getPrincipal());
                stagePlanInfo.setBankPlanRepayDate(o.getRepayDate());
                stagePlanInfo.setBankPlanTotalAmount(stagePlanInfo.getBankPlanPrincipal() + stagePlanInfo.getBankPlanInterest());
                // 计算对应期次的剩余本金
                //  针对WIKI问题：1.4
                stagePlanInfo.setBankPlanRemainingPrincipal(totalPrincipal - prePrincipal.get());
                //首期至当期的本金和
                prePrincipal.addAndGet(stagePlanInfo.getBankPlanPrincipal());
                return stagePlanInfo;
            }).collect(Collectors.toList());
        } else {
            contractStagePlanList = stagePlanList.stream().sorted(Comparator.comparing(StagePlan::getStageNo)).map(o -> {
                BankContractCreatedReq.StagePlanInfo stagePlanInfo = new BankContractCreatedReq.StagePlanInfo();
                stagePlanInfo.setBankPlanInterest(o.getInterest());
                stagePlanInfo.setStageNo(o.getStageNo());
                stagePlanInfo.setBankPlanPrincipal(o.getPrincipal());
                stagePlanInfo.setBankPlanRepayDate(o.getRepayDate());
                stagePlanInfo.setBankPlanTotalAmount(o.getTotalAmount());
                // 计算对应期次的剩余本金
                //  针对WIKI问题：1.4
                stagePlanInfo.setBankPlanRemainingPrincipal(totalPrincipal - prePrincipal.get());
                //首期至当期的本金和
                prePrincipal.addAndGet(stagePlanInfo.getBankPlanPrincipal());
                return stagePlanInfo;
            }).collect(Collectors.toList());
        }

        //  针对WIKI问题：1.4
        // 不足十二期填充剩余期数为 0
        contractStagePlanList = contractStagePlanList.stream()
                .sorted(Comparator.comparing(BankContractCreatedReq.StagePlanInfo::getStageNo))
                .collect(Collectors.toList());
        Integer lastStageNo = stageOrder.getTotalStage();
        int twelve = 12;
        if (lastStageNo != null && lastStageNo > 0 && lastStageNo < twelve) {
            for (int i = lastStageNo + 1; i <= twelve; i++) {
                BankContractCreatedReq.StagePlanInfo stagePlanInfo = new BankContractCreatedReq.StagePlanInfo();
                stagePlanInfo.setBankPlanInterest(0);
                stagePlanInfo.setStageNo(i);
                stagePlanInfo.setBankPlanPrincipal(0);
                stagePlanInfo.setBankPlanTotalAmount(0);
                stagePlanInfo.setBankPlanRemainingPrincipal(0);
                contractStagePlanList.add(stagePlanInfo);
            }
        }
        return contractStagePlanList;
    }

    /**
     * 组装协议授信相关信息
     *
     * @param lendTransBo
     * @param creditInfo
     * @return
     */
    private BankContractCreatedReq.CreditInfo getEsignCreditInfo(LendTransBo lendTransBo, CreditInfo creditInfo) {
        BankContractCreatedReq.CreditInfo esignCreditInfo = new BankContractCreatedReq.CreditInfo();
        if (creditInfo != null) {
            esignCreditInfo.setBankCreditConNo(getBankCreditConNo(lendTransBo, creditInfo));
            esignCreditInfo.setBankCreditNo(creditInfo.getRsv1() != null ? creditInfo.getRsv1() : lendTransBo.getCreditApplyNo());
            esignCreditInfo.setCreditTime(creditInfo.getCreditAt() != null ? creditInfo.getCreditAt() : new Date());
            esignCreditInfo.setCreditApplyNo(creditInfo.getRsv1());
            esignCreditInfo.setCreditStartDate(creditInfo.getCreditAt() != null ? creditInfo.getCreditAt() : null);
            esignCreditInfo.setCreditEndDate(creditInfo.getRsv2() != null ? DateUtils.stringToDate(creditInfo.getRsv2()) : null);
            esignCreditInfo.setCreditLimit(Optional.ofNullable(creditInfo.getCreditLimit()).orElse(0));
        }
        return esignCreditInfo;
    }

    /**
     * @desc ： 获取资方授信的协议号
     * 1. 首先获取 授信结果中是否存在"资方授信协议号"
     * 2. 1如果不存在，则获取上下文中的授信协议号
     * 3. 2如果不存在，则获取授信表中的授信申请号
     * @auth ：majc
     * @date ：2024/11/15
     **/
    private String getBankCreditConNo(LendTransBo lendTransBo, CreditInfo creditInfo) {
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        if (creditResult != null && StringUtils.isNotBlank(creditResult.getBankCreditContractNo())) {
            return creditResult.getBankCreditContractNo();
        }
        return null;
    }

    /**
     * 组装 LPR 信息
     *
     * @param lendTransBo
     * @param stageOrder
     * @return
     */
    private BankContractCreatedReq.FeeRateInfo getFeeRateInfo(LendTransBo lendTransBo, StageOrder stageOrder) {
        BankContractCreatedReq.FeeRateInfo feeRateInfo = new BankContractCreatedReq.FeeRateInfo();
        LprQueryResult lprQueryResult = getLprQueryResult(lendTransBo);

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
                feeRateInfo.setIrrFeeRate(String.valueOf(lendTransBo.getLendForm().getAnnualFeeRate().setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                feeRateInfo.setGuaranteeRate(String.valueOf(lendTransBo.getLendForm().getAnnualFeeRate().subtract(stageOrder.getFundInterestRate()).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                feeRateInfo.setGuaranteeRate24(String.valueOf(lendTransBo.getLendForm().getAnnualFeeRate().subtract(stageOrder.getFundInterestRate()).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                if (lendTransBo.getLendForm().getAnnualFeeRate().compareTo(new BigDecimal(23.99)) > 0) {
                    feeRateInfo.setGuaranteeRate24(String.valueOf(new BigDecimal(23.99).subtract(stageOrder.getFundInterestRate()).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                }
                feeRateInfo.setIrrDailyFeeRate(lendTransBo.getLendForm().getAnnualFeeRate().divide(new BigDecimal(360), 4, RoundingMode.HALF_EVEN).toString());
                feeRateInfo.setIrrMonthlyFeeRate(lendTransBo.getLendForm().getAnnualFeeRate().divide(new BigDecimal(12), 4, BigDecimal.ROUND_HALF_EVEN).toString());
                //新增保费切割点配置传输,订单表落值就传,不配就不传
                if (stageOrder != null && stageOrder.getGuaranteeFeePointcut() != null) {
                    feeRateInfo.setGuaranteeCutRate(String.valueOf(stageOrder.getGuaranteeFeePointcut().setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                    feeRateInfo.setGuaranteeCutQuotationRate(String.valueOf(stageOrder.getGuaranteeFeePointcut().subtract(lprValue).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                    feeRateInfo.setGuaranteeCutInterestRate(String.valueOf(stageOrder.getGuaranteeFeePointcut().subtract(lprValue).multiply(new BigDecimal("100")).setScale(0, BigDecimal.ROUND_HALF_EVEN)));
                }
            }
        }
        return feeRateInfo;
    }

    private LprQueryResult getLprQueryResult(LendTransBo lendTransBo) {
        StandFlowContractElementBo standFlowContractElementBo = lendTransBo.getStandFlowContractElementBo();
        if (standFlowContractElementBo == null || standFlowContractElementBo.getLprQueryResult() == null) {
            return defaultLprInfoResolveService.getLprInfoDefault(lendTransBo.getBank(), "AIBANK");
        }
        return standFlowContractElementBo.getLprQueryResult();
    }

    /**
     * 组装担保费信息
     *
     * @param stageOder
     * @param lendInfo
     */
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

    /**
     * 根据授信表 或者 当前上下文授信结果 分析授信状态
     *
     * @param lendTransBo
     * @param creditStatus
     * @return
     */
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

    /**
     * 构建协议生成场景
     *
     * @param lendTransBo
     * @param facts
     * @param creditInfo
     * @param stageOrder
     * @return
     */
    private List<String> buildScenePeriods(LendTransBo lendTransBo, Map<String, Object> facts, CreditInfo creditInfo, StageOrder stageOrder) {
        List<String> scenePeriods = new ArrayList<>();
        // 判断当前是否是授信环节
        if (BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())) {
            // 授信前，授信状态肯定还在处理中
            String currentCreditStatus = convertCreditStatus(creditInfo, lendTransBo.getLendProcess().getCreditApplyNo());
            if (facts.containsKey(CREDIT_BEFORE_UPLOAD_INFO_FLAG) && creditInfo != null && !CREDIT_END_STATUS_LIST.contains(currentCreditStatus)) {
                scenePeriods.add(ScenePeriodsEnum.CREDIT_BANK_B.name());
            }
            String creditStatus = getCreditEndStatus(lendTransBo, currentCreditStatus);
            // 授信后，授信状态肯定已经有结果了
            if (facts.containsKey(CREDIT_AFTER_UPLOAD_INFO_FLAG) && CREDIT_END_STATUS_LIST.contains(creditStatus)) {
                scenePeriods.add(CreditStatusEnum.SUCCESS.toString().equals(creditStatus) ? ScenePeriodsEnum.CREDIT_BANK_AS.name() : ScenePeriodsEnum.CREDIT_BANK_AF.name());
            }
        }

        // 判断当前是否是借款环节
        if (BizSupportEnum.LEND.equals(lendTransBo.getBizSupport())) {
            // 放款前，订单的状态肯定是放款中
            if (facts.containsKey(LEND_BEFORE_UPLOAD_INFO_FLAG) && stageOrder != null && StagePlanStatusEnum.UNKNOWN.name().equals(stageOrder.getFundStatus())) {
                scenePeriods.add(ScenePeriodsEnum.LEND_BANK_B.name());
            }
            // 放款后，订单的状态肯定是有结果了
            if (facts.containsKey(LEND_AFTER_UPLOAD_INFO_FLAG) && stageOrder != null && !StagePlanStatusEnum.UNKNOWN.name().equals(stageOrder.getFundStatus())) {
                scenePeriods.add(LEND_SUCCESS_STATUS_LIST.contains(stageOrder.getFundStatus()) ? ScenePeriodsEnum.LEND_BANK_AS.name() : ScenePeriodsEnum.LEND_BANK_AF.name());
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

    /**
     * 根据授信快照表获取授信状态
     *
     * @param creditInfo
     * @param creditApplyNo
     * @return
     */
    private String convertCreditStatus(CreditInfo creditInfo, String creditApplyNo) {
        if (StringUtils.isNotBlank(creditApplyNo) && !Objects.equals(creditInfo.getRsv1(), creditApplyNo)) {
            CreditInfoSnapshot creditInfoSnapshot = creditInfoSnapshotService.queryCreditInfoSnapshotByApplyNo(creditApplyNo);
            return creditInfoSnapshot != null ? creditInfoSnapshot.getCreditStatus() : Optional.ofNullable(creditInfo).map(CreditInfo::getCreditStatus).orElse(null);
        }
        return Optional.ofNullable(creditInfo).map(CreditInfo::getCreditStatus).orElse(null);
    }

    /**
     * 设置修复类对应协议生成场景
     *
     * @param lendTransBo
     * @param scenePeriods
     * @param facts
     * @param stageOrder
     * @param creditInfo
     */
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

    private static final String GRAY_2_ALL = "ALL";
    private static final String GRAY_EXCLUDE = "EXCLUDE";

    /**
     * 灰度 和空跑互斥
     *
     * @param lendTransBo
     * @return
     */
    public Pair<Boolean, Boolean> checkGray2RryRun(LendTransBo lendTransBo) {
        try {
            String businessType = StandardBusinessTypeEnum.CONTRACT_PARAM.name();
            Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
            if (!businessGrayBanks.containsKey(businessType)) {
                return Pair.of(false, false);
            }
            JSONObject jsonObject = businessGrayBanks.get(businessType);
            // 判断灰度排除的资方，部分资方一直未使用， 如果后续标准流程暂时无法支持，则使用该规则排除
            if (jsonObject.containsKey(GRAY_EXCLUDE)) {
                List<String> excludeBanks = jsonObject.getJSONArray(GRAY_EXCLUDE).toJavaList(String.class);
                if (excludeBanks.contains(lendTransBo.getBank())) {
                    return Pair.of(false, false);
                }
            }

            // 如果配置了该策略，且配置了全量，则返回 true
            if (jsonObject.containsKey(GRAY_2_ALL)) {
                return Pair.of(true, false);
            }
            String uid = lendTransBo.getUid();
            // 空跑规则：是否包含bank
            String druRunBank = String.format("DRY_RUN_%s", lendTransBo.getBank());
            if (jsonObject.containsKey(druRunBank)) {
                // 取灰度 uid 前缀
                List<String> uidPrefix = jsonObject.getJSONArray(druRunBank).toJavaList(String.class);
                // uid为空，或者匹配上，在灰度内
                return Pair.of(false, CollectionUtils.isEmpty(uidPrefix) || uidPrefix.stream().anyMatch(v -> uid.indexOf(v) == 0));
            }
            // 灰度规则
            if (jsonObject.containsKey(lendTransBo.getBank())) {
                // 取灰度 uid 前缀
                List<String> uidPrefix = jsonObject.getJSONArray(lendTransBo.getBank()).toJavaList(String.class);
                // uid为空，或者匹配上，在灰度内
                return Pair.of(CollectionUtils.isEmpty(uidPrefix) || uidPrefix.stream().anyMatch(v -> uid.indexOf(v) == 0), false);
            }

        } catch (Exception e) {
            log.warn("灰度校验失败,{}", JSONObject.toJSONString(lendTransBo), e);
        }
        return Pair.of(false, false);
    }

}