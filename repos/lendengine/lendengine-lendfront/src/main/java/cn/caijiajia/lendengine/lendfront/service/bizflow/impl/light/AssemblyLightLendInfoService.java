package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.light;

import cn.caijiajia.bankgateway.common.bo.FirstLoanQuestion;
import cn.caijiajia.bankgateway.common.req.GetFirstLoanQuestionReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.lendengine.common.bo.*;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.caijiajia.lendengine.lendfront.domain.FundInfo;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 整合轻资产借款信息
 * Created by zengxiaojie on 2019/11/20.
 */
@Service(BizFlowConstants.L_ASSEMBLY)
@Slf4j
public class AssemblyLightLendInfoService extends AbstractLendRouteBizFlowService {

    @Autowired
    protected BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public String getBizNodeName() {
        return BizFlowNodeEnum.L_ASSEMBLY.getBeanCode() + "-" + BizFlowNodeEnum.L_ASSEMBLY.getNodeDesc();
    }

    @Override
    public void initContext(LendRouteContext context) {

    }

    @Override
    public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {

        LendRouteV2Resp lendRouteV2Resp = Optional.ofNullable(context.getLendRouteResp()).orElseGet(LendRouteV2Resp::new);

        // 营销推荐
        final Integer availableLimit = context.getCustomerStrategy().getSourceAvailableLimit();
        List<RepaymentMethodBo> sourceRepaymentMethodRespList = context.getCustomerStrategy().getSourceRepaymentMethodRespList();

        LendRouteV2Bo lendRouteV2Bo = context.getLendRouteV2Bo();
        String key = new StringBuilder(lendRouteV2Bo.getBank()).append("-").append(lendRouteV2Bo.getAssetId()).toString();

        // 资方配置
        LendRule lendRule = context.getFundInfo().getSourceLendRuleMap().get(key);
        if (lendRule == null || lendRule.getPeriodAmountMapping() == null) {
            throwErrorException(context, ErrorRspCode.FUNDS_CONFIG_INFO);
        }

        log.info("customerStrategy is {}, lendRule is {}, for uid is {}", JSON.toJSONString(context.getCustomerStrategy().getSourceLoanPlanResp()), JSON.toJSONString(lendRule), lendRouteV2Bo.getUid());
        
        // 金融产品是否支持
        if (!lendRule.getFinancialProducts().contains(lendRouteV2Bo.getBizType())) {
            throwErrorException(context, ErrorRspCode.LIGHT_FUND_BIZTYPE_NOT_SUPPORT.getCode(), String.format(ErrorRspCode.LIGHT_FUND_BIZTYPE_NOT_SUPPORT.getMsg(), lendRouteV2Bo.getBizType()));
        }

        // key:还款方式 value:交集出来的分期和金额
        List<RepaymentData> repayTypeList = new ArrayList<>();

        List<PeriodAmount> periodAmountList = new ArrayList<>();
        // 营销的配置 与  资金的配置进行撮合取交集，如果用户输入了金额、期数、还款方式，还要再做filter
        sourceRepaymentMethodRespList.stream()
                .filter(repaymentMethodResp -> {
                    if (RepaymentEnum.ANY_REPAY.name().equals(repaymentMethodResp.getRepaymentMethodCode())) {
                        return Boolean.TRUE.equals(lendRule.getSupportLoanAndPay());
                    }
                    return true;
                })
                .sorted(Comparator.comparingInt(RepaymentMethodBo::getPriority))
                .forEach(repaymentMethodResp -> {
                    // 借款数据取交集
                    List<PeriodAmount> recommendPeriodAmtList = mixMarketAndFundLendData(lendRule, repaymentMethodResp.getRepaymentMethodCode(), repaymentMethodResp.getRecommendedPeriodList(), availableLimit);
                    if (!CollectionUtils.isEmpty(recommendPeriodAmtList)) {
                        periodAmountList.addAll(recommendPeriodAmtList);
                    }

                    List<PeriodAmount> optionalPeriodAmtList = mixMarketAndFundLendData(lendRule, repaymentMethodResp.getRepaymentMethodCode(), repaymentMethodResp.getOptionalPeriodList(), availableLimit);
                    if (!CollectionUtils.isEmpty(optionalPeriodAmtList)) {
                        periodAmountList.addAll(optionalPeriodAmtList);
                    }

                    List<RepaymentData> repaymentDataList = repayTypeList.stream()
                            .filter(repaymentData -> repaymentData.getRepaymentCode().equals(repaymentMethodResp.getRepaymentMethodCode()))
                            .collect(Collectors.toList());

                    if (CollectionUtils.isEmpty(repaymentDataList)) {
                        repayTypeList.add(RepaymentData.builder()
                                .repaymentCode(repaymentMethodResp.getRepaymentMethodCode())
                                .repaymentName(repaymentMethodResp.getRepaymentMethodName())
                                .priority(repaymentMethodResp.getPriority())
                                .cornerMark(repaymentMethodResp.getCornerMark())
                                .remark(repaymentMethodResp.getRemark())
                                .build());
                    }
                });

        Optional.ofNullable(context.getFundInfo()).orElseGet(FundInfo::new);

        context.setFundInfo(FundInfo.builder()
                .sourceLendRuleMap(context.getFundInfo().getSourceLendRuleMap())
                .sourceLendRule(lendRule)
                .lightCampaignFundLoanData(JSON.toJSONString(periodAmountList))
                .lightCampaignFundRepayTypes(JSON.toJSONString(repayTypeList))
                .build());

        if (CollectionUtils.isEmpty(periodAmountList)) {
            throwErrorException(context, ErrorRspCode.LIGHT_FUND_ASSEMBLY_FUND_LIST_EMPTY);
        }

        // 填充数据
        fillResponse(context, lendRouteV2Bo, lendRouteV2Resp, periodAmountList, repayTypeList);

        lendRouteV2Resp.setAssetBank(lendRouteV2Bo.getBank());
        lendRouteV2Resp.setAssetProductId(lendRouteV2Bo.getAssetId());

        context.setLendRouteResp(lendRouteV2Resp);
        return createSuccessProcessResult();
    }

    /**
     * 营销 和 资方配置取交集，同时还要兼容营销给的用户可用额度
     *
     * @param lendRule
     * @param marketPeriodList
     * @return
     */
    private List<PeriodAmount> mixMarketAndFundLendData(LendRule lendRule, String
            repayType, List<PeriodBo> marketPeriodList, Integer availableLimit) {

        Map<Integer, PeriodAmountMapping> fundPeriodAmountMap = lendRule.getPeriodAmountMapping().stream()
                .collect(Collectors.toMap(PeriodAmountMapping::getPeriod, Function.identity(), (v1, v2) -> v2));

        List<PeriodAmount> periodAmountList = marketPeriodList.stream()
                .filter(periodResp -> fundPeriodAmountMap.containsKey(periodResp.getPeriodCode()))
                .map(periodResp -> {
                    // 每期金额取交集
                    Integer minAmount, maxAmount;
                    PeriodAmountMapping periodAmountMapping = fundPeriodAmountMap.get(periodResp.getPeriodCode());
                    minAmount = Math.max(periodResp.getLoanAmountLimitMin(), periodAmountMapping.getMinAmt().intValue() * LFConstants.MULTIPLE_BAI);
                    maxAmount = Math.min(periodResp.getLoanAmountLimitMax(), periodAmountMapping.getMaxAmt().intValue() * LFConstants.MULTIPLE_BAI);

                    PeriodAmount periodAmount = PeriodAmount.builder()
                            .repayType(repayType)
                            .period(periodResp.getPeriodCode())
                            .priority(periodResp.getPriority())
                            .pattern(periodResp.getPattern())
                            .minAmt(minAmount)
                            .maxAmt(maxAmount)
                            .cornerMark(periodResp.getCornerMark())
                            .recommendRemark(periodResp.getRecommendRemark())
                            .build();
                    log.info("periodAmountResult:{}, marketLoan is: {}, fundPeriod is: {}", JSON.toJSONString(periodAmount), JSON.toJSONString(periodResp), JSON.toJSONString(periodAmountMapping));
                    return periodAmount;
                })
                .map(periodAmount -> {
                    if (availableLimit != null && availableLimit < periodAmount.getMaxAmt()) {
                        periodAmount.setMaxAmt(availableLimit);
                    }
                    return periodAmount;
                })
                .filter(periodAmount -> {
                    if (availableLimit != null && availableLimit < periodAmount.getMinAmt()) {
                        return false;
                    }
                    return periodAmount.minAmt <= periodAmount.getMaxAmt();
                }).sorted(Comparator.comparingInt(PeriodAmount::getPriority))
                .collect(Collectors.toList());

        return periodAmountList;
    }

    private void fillResponse(LendRouteContext context, LendRouteV2Bo lendRouteV2Bo, LendRouteV2Resp lendRouteV2Resp, List<PeriodAmount> periodAmountList, List<RepaymentData> repaymentDataList) {
        // 先根据推荐方案，在根据优先级排序
        periodAmountList = periodAmountList.stream()
                .sorted(Comparator.comparingInt(PeriodAmount::getPattern))
                .sorted(Comparator.comparingInt(PeriodAmount::getPriority))
                .collect(Collectors.toList());

        // 营销 资金交集后
        List<PeriodAmount> groupPeriodAmtList = getPeriodAmounts(periodAmountList);

        FundInfo fundInfo = Optional.ofNullable(context.getFundInfo()).orElseGet(FundInfo::new);
        fundInfo.setLightGroupCampaignFundAssemblyData(JSON.toJSONString(groupPeriodAmtList));

        // 内部需要参数
        String defaultRepayType = null;
        Integer defaultStage = null;
        Set<Integer> enableStage = new HashSet<>();
        Set<String> enableRepayType = new HashSet<>();

        //判断是否有参数输入
        boolean noParamsInput = lendRouteV2Bo.getLendAmount() == null;

        // 聚合大的范围
        if (noParamsInput) {
            defaultStage = periodAmountList.get(0).getPeriod();
            defaultRepayType = periodAmountList.get(0).getRepayType();

            periodAmountList.stream().forEach(periodAmount -> {
                enableStage.add(periodAmount.getPeriod());
                enableRepayType.add(periodAmount.getRepayType());
            });
        } else {
            // 根据用户输入的参数过滤
            Integer inputLendAmount = lendRouteV2Bo.getLendAmount();
            String inputRepayType = lendRouteV2Bo.getRepayType();
            Integer inputStage = lendRouteV2Bo.getStage();

            // 根据用户输入的借款元素，先找能否匹配到的借款方案
            if (inputLendAmount != null && !Strings.isNullOrEmpty(inputRepayType) && inputStage != null) {
                // 根据用户输入的参数，匹配默认期数和enable的期数
                List<PeriodAmount> matchRepayTypeAndStageList = periodAmountList.stream()
                        .filter(periodAmount -> periodAmount.getRepayType().equals(inputRepayType))
                        .filter(periodAmount -> periodAmount.getPeriod().equals(inputStage))
                        .filter(periodAmount -> {
                            if (inputLendAmount < periodAmount.getMinAmt() || inputLendAmount > periodAmount.getMaxAmt()) {
                                return false;
                            }
                            return true;
                        }).collect(Collectors.toList());

                if (!CollectionUtils.isEmpty(matchRepayTypeAndStageList)) {
                    defaultStage = matchRepayTypeAndStageList.get(0).getPeriod();
                    defaultRepayType = matchRepayTypeAndStageList.get(0).getRepayType();
                }

                if (defaultStage == null) {
                    // 如果没有找到，走降级逻辑 降级逻辑，根据金额，找默认推荐期数 和 默认推荐还款方式
                    List<PeriodAmount> matchLendAmountList = periodAmountList.stream()
                            .filter(periodAmount -> {
                                if (inputLendAmount < periodAmount.getMinAmt() || inputLendAmount > periodAmount.getMaxAmt()) {
                                    return false;
                                }
                                return true;
                            }).collect(Collectors.toList());

                    if (!CollectionUtils.isEmpty(matchLendAmountList)) {
                        defaultStage = matchLendAmountList.get(0).getPeriod();
                        defaultRepayType = matchLendAmountList.get(0).getRepayType();
                    }
                }
                periodAmountList.stream().filter(periodAmount -> {
                    if (inputLendAmount < periodAmount.getMinAmt() || inputLendAmount > periodAmount.getMaxAmt()) {
                        return false;
                    }
                    return true;
                }).forEach(periodAmount -> {
                    enableStage.add(periodAmount.getPeriod());
                    enableRepayType.add(periodAmount.getRepayType());
                });
            }
        }

        List<StageBoV2> stageBoV2List = new ArrayList<>();
        // 针对聚合后的结果，进行enable、default设置
        for (PeriodAmount periodAmount : groupPeriodAmtList) {
            StageBoV2 stageBoV2 = StageBoV2.builder()
                    .stage(periodAmount.getPeriod())
                    .cornerMark(periodAmount.getCornerMark())
                    .recommendRemark(periodAmount.getRecommendRemark())
                    .enable(enableStage.contains(periodAmount.getPeriod()))
                    .build();
            if (defaultStage != null) {
                stageBoV2.setDefaultStage(periodAmount.getPeriod().equals(defaultStage));
            }
            stageBoV2List.add(stageBoV2);
        }
        lendRouteV2Resp.setStageList(stageBoV2List);

        List<RepayTypeBo> repayTypeBos = new ArrayList<>();
        for (RepaymentData repaymentData : repaymentDataList) {
            RepayTypeBo repayTypeBo = RepayTypeBo.builder()
                    .repayTypCode(repaymentData.getRepaymentCode())
                    .repayTypName(repaymentData.getRepaymentName())
                    .cornerMark(repaymentData.getCornerMark())
                    .remark(repaymentData.getRemark())
                    .enable(enableRepayType.contains(repaymentData.getRepaymentCode()))
                    .build();
            if (defaultRepayType != null) {
                repayTypeBo.setDefaultRepay(repaymentData.getRepaymentCode().equals(defaultRepayType));
            }
            repayTypeBos.add(repayTypeBo);
        }
        lendRouteV2Resp.setRepayTypList(repayTypeBos);

        lendRouteV2Resp.setMinLend(groupPeriodAmtList.stream().min(Comparator.comparingInt(PeriodAmount::getMinAmt)).get().getMinAmt());
        lendRouteV2Resp.setMaxLend(groupPeriodAmtList.stream().max(Comparator.comparingInt(PeriodAmount::getMaxAmt)).get().getMaxAmt());

        Map groupMap = new HashMap();
        groupMap.put("enableStage", JSON.toJSONString(enableStage));
        groupMap.put("enableRepay", JSON.toJSONString(enableRepayType));
        groupMap.put("stageBos", JSON.toJSONString(stageBoV2List));
        groupMap.put("repayTypes", JSON.toJSONString(repayTypeBos));
        fundInfo.setLightLastAssemblyData(JSON.toJSONString(groupMap));
    }

    /**
     * 聚合借款方案 （营销 资金交集后的结果）
     *
     * @param periodAmountList
     * @return
     */
    private List<PeriodAmount> getPeriodAmounts(List<PeriodAmount> periodAmountList) {
        Map<Integer, List<PeriodAmount>> periodAmountMap = periodAmountList.stream().collect(Collectors.groupingBy(PeriodAmount::getPeriod));
        return periodAmountMap.entrySet().stream().map(entry -> {
            Integer minAmt = entry.getValue().stream().min(Comparator.comparingInt(PeriodAmount::getMinAmt)).get().getMinAmt();
            Integer maxAmt = entry.getValue().stream().max(Comparator.comparingInt(PeriodAmount::getMaxAmt)).get().getMaxAmt();
            PeriodAmount periodAmount = entry.getValue().get(0);
            periodAmount.setMinAmt(minAmt);
            periodAmount.setMaxAmt(maxAmt);

            return periodAmount;
        }).collect(Collectors.toList());
    }

    @Override
    public void postProcess(LendRouteContext context) {
        LendRouteV2Resp lendRouteV2Resp = Optional.ofNullable(context.getLendRouteResp()).orElseGet(LendRouteV2Resp::new);

        LendRouteV2Bo lendRouteV2Req = context.getLendRouteV2Bo();

        // 借款调查问卷
        try {
            List<FirstLoanQuestion> firstLoanQuestionList = bankGatewayProxyService.getFirstLoanQuestions(GetFirstLoanQuestionReq.builder()
                    .uid(lendRouteV2Req.getUid())
                    .assetId(lendRouteV2Req.getAssetId())
                    .bank(lendRouteV2Req.getBank())
                    .build());

            if (!CollectionUtils.isEmpty(firstLoanQuestionList)) {
                List<LendQuestion> lendQuestions = firstLoanQuestionList.stream().map(firstLoanQuestion -> modelMapper.map(firstLoanQuestion, LendQuestion.class))
                        .collect(Collectors.toList());
                lendRouteV2Resp.setLoanQuestions(lendQuestions);
            }
        } catch (Exception e) {
            log.warn("call bankgateway get question error, uid {} .", lendRouteV2Req.getUid(), e);
        }
    }

    @Builder
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class PeriodAmount {

        String repayType;

        Integer period;

        Integer minAmt;

        Integer maxAmt;

        Integer priority;

        /**
         * 推荐方式 1 可选 2 推荐
         */
        Integer pattern;

        private String cornerMark;

        private boolean enable;

        private String recommendRemark;
    }

    @Builder
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class RepaymentData {

        String repaymentCode;

        String repaymentName;

        Integer priority;

        String cornerMark;

        String remark;
    }

}
