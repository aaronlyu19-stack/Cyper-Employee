package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.lendengine.common.bo.FundInfoV3;
import cn.caijiajia.lendengine.common.bo.FundModeSplResultBo;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.bo.RoutableFundBo;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.FundGuaranteeModel;
import cn.caijiajia.lendengine.common.constant.FundLendModeEnum;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.TraceNodeConstants;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.impl.trial.resolver.HeavyTrialV2Resolver;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService;
import cn.caijiajia.lendengine.service.lend.v3.NoPositionFundListService;
import cn.caijiajia.lendengine.service.lend.v3.RoutableFundListAssembler;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.tradecommon.logmonitor.service.TraceMonitor;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AssemblyV3Service extends BizFlowLendService {

    Logger logger = LoggerFactory.getLogger(AssemblyV3Service.class);

    @Autowired
    LendRouteV3FunctionService functionService;

    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Autowired
    private HeavyTrialV2Resolver heavyTrialV2Resolver;

    @Autowired
    private Configs configs;

    @Autowired
    private NoPositionFundListService noPositionFundListService;

    @Autowired
    private RoutableFundListAssembler routableFundListAssembler;


    @Override
    public String getBizNodeName() {
        return "数据装配";
    }

    @Override
    @FlowOrder
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        if (!context.getLendRouteBoV3().getLendRouteWay().equals(LendRouteWayEnum.POLL)
                && !LeBizUtils.lendRoutePreLend(context.getLendRouteBoV3())) {
            assembleRepay(context);
            assembleEnableStages(context);
        }
        assembleAsset(context);
        // REQ-34839 息费明细改造：合成支持路由的资金列表（大列表）并写入路由响应（异常降级不阻断主流程）
        assembleRoutableFundList(context);
        TraceMonitor.addStep(context.getLendRouteBoV3().getTraceSerial(), TraceNodeConstants.LEND_DATA_ASSEMBLY);
        return createSuccessProcessResult();
    }

    private void assembleEnableStages(LendRouteContextV3 context) {
        for (RepayTypeBoV3 repayTypeBoV3 : context.getLendRouteV3Resp().getRepayTypList()) {
            if (repayTypeBoV3.isEnable()) {
                List<Integer> collect = repayTypeBoV3.getStageBoV3List().stream().filter(StageBoV3::isEnable)
                        .map(x -> {
                            StageBoV3 stageBoV3 = new StageBoV3();
                            stageBoV3.setStage(x.getStage());
                            stageBoV3.setPriority(x.getPriority());
                            if (x.getPriority() == null) {
                                stageBoV3.setPriority(x.getStage());
                            }
                            return stageBoV3;
                        })
                        .sorted((o1, o2) -> o2.getPriority().compareTo(o1.getPriority())).map(StageBoV3::getStage).collect(Collectors.toList());
                context.getLendRouteV3Resp().setEnableStages(collect);
            }
        }

    }

    public void assembleAsset(LendRouteContextV3 context) {
        LendRouteV3Resp lendRouteV3Resp = context.getLendRouteV3Resp();
        lendRouteV3Resp.setAssetBank(context.getFundInfoV3().getBank());
        lendRouteV3Resp.setAssetProductId(context.getFundInfoV3().getAssetId());
        lendRouteV3Resp.setCanUseEquity(context.getFundInfoV3().getCanUseEquity());
        if (BooleanUtils.isTrue(context.getFundInfoV3().getCanUseEquity())) {

            String equityFeeRate = loanCorePricingProxyService.safetyFetchEquityFeeRate(context.getLendRouteBoV3().getUid(),
                    context.getLendRouteBoV3().getLendSource(), lendRouteV3Resp.getAssetBank(), lendRouteV3Resp.getAssetProductId());

            lendRouteV3Resp.setEquityCustomerRate(heavyTrialV2Resolver.calIRRPreposition(new BigDecimal(equityFeeRate)));
        }
        // 构建资方放款模式
        String fundLendMode = buildFundLendMode(context);
        lendRouteV3Resp.setFundLendMode(fundLendMode);
        // 构建资方担保模式
        String fundGuaranteeMode = buildFundGuaranteeMode(context);
        lendRouteV3Resp.setFundGuaranteeMode(fundGuaranteeMode);
    }

    /**
     * REQ-34839 息费明细改造：合成支持路由的资金列表（大列表，(可排序资金列表 ∪ 暂无头寸资金列表) − {ZYB}）并写入路由响应。
     *
     * <p>暂无头寸资金列表取数/合成异常均降级（支持路由的资金列表为空/不设值），不阻断主借款链路。
     */
    private void assembleRoutableFundList(LendRouteContextV3 context) {
        try {
            LendRouteV3Resp resp = context.getLendRouteV3Resp();
            FundInfoV3 fundInfo = context.getFundInfoV3();
            if (resp == null || fundInfo == null) {
                return;
            }
            // processAfterTc（头寸通过资金包）为 bank-assetId 格式，而暂无头寸资金列表在纯 assetId 维度求差集，
            // 故先转换为 assetId 再传入，否则差集维度不一致导致头寸通过资金包无法被剔除（沿用 FundTcV3Service 的 substringAfter 惯用法）
            List<String> headcountPassedAssetIds = Optional.ofNullable(fundInfo.getProcessAfterTc())
                    .orElseGet(Collections::emptyList).stream()
                    .map(bankAssetId -> StringUtils.substringAfter(bankAssetId, "-"))
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toList());
            List<String> noPositionFundList = noPositionFundListService.calcNoPositionFundList(new Date(), headcountPassedAssetIds);
            fundInfo.setNoPositionFundAssetIds(noPositionFundList);
            List<RoutableFundBo> routableFundList = routableFundListAssembler.assemble(
                    fundInfo.getSortableFundAssetIds(), noPositionFundList, fundInfo.getAssetId(),
                    fundInfo.getAssetIdWithBankDict(), configs.getRouteDefaultAssetId());
            fundInfo.setRoutableFundAssetIds(routableFundList.stream()
                    .map(x -> x.getBankCode() + "-" + x.getAssetId()).collect(Collectors.toList()));
            resp.setRoutableFundList(routableFundList);
        } catch (Exception e) {
            log.warn("REQ-34839 支持路由的资金列表合成异常，降级为不输出该列表", e);
        }
    }

    /**
     * 构建资方放款模式
     *
     * @param context
     * @return
     */
    private String buildFundLendMode(LendRouteContextV3 context) {
        String resultAssetId = context.getFundInfoV3().getAssetId();
        try {
            String fundTags = "";
            FundModeSplResultBo fundModeSplResultBo = context.getFundInfoV3().getFundModeSplResultBo();
            // 获取打标策略输出的结果，找到与排序策略吐出的资方相同的资方标签
            if (fundModeSplResultBo != null && CollectionUtils.isNotEmpty(fundModeSplResultBo.getFundTagResults())) {
                for (FundModeSplResultBo.FundTagResult fundTagResult : fundModeSplResultBo.getFundTagResults()) {
                    if (fundTagResult != null) {
                        if (StringUtils.equals(fundTagResult.getCutLineAssetId(), resultAssetId)
                                && StringUtils.isNotBlank(FundLendModeEnum.formatTags(fundTagResult.getFundTags()))) {
                            // 使用打标策略的标签进行返回
                            fundTags = FundLendModeEnum.formatTags(fundTagResult.getFundTags());
                        }
                    }
                }
            }
            if (StringUtils.isBlank(fundTags)) {
                fundTags = fundConfigService.buildDefaultFundLendMode(context.getFundInfoV3().getBank(), resultAssetId);
            }
            return fundTags;
        } catch (Exception e) {
            log.error("构建资方放款模式异常：{}", JSON.toJSONString(context), e);
            return fundConfigService.buildDefaultFundLendMode(context.getFundInfoV3().getBank(), resultAssetId);
        }
    }


    /**
     * 构建资方担保模式
     *
     * @param context
     * @return
     */
    private String buildFundGuaranteeMode(LendRouteContextV3 context) {
        String resultAssetId = context.getFundInfoV3().getAssetId();
        String bank = context.getFundInfoV3().getBank();
        if (StringUtils.isBlank(resultAssetId) || StringUtils.isBlank(bank)) {
            return null;
        }
        String fundGuaranteeMode;
        String fundLendMode = context.getLendRouteV3Resp().getFundLendMode();
        FundConfigBasicConfig fundConfigBasicConfig = null;
        try {
            if (!StringUtils.equals(FundLendModeEnum.CUT_LINE_MODE_UNION.name(), fundLendMode)) {
                /**
                 * 1：断直连、不传
                 *    担保开关未开,无担保
                 *    担保开关打开,独立担保
                 */
                // 获取联保配置
                fundConfigBasicConfig = fundConfigService.getBasicConfig(bank, resultAssetId);
                PartnerBasicConfigModule partnerBasicConfigModule = fundConfigBasicConfig.getPartnerBasicConfigModule();
                if (Boolean.TRUE.equals(partnerBasicConfigModule.getGuarantee())) {
                    fundGuaranteeMode = FundGuaranteeModel.INDEPENDENT.name();
                } else {
                    fundGuaranteeMode = FundGuaranteeModel.UNSECURED.name();
                }
            } else {
                // 2：上游传的联保，联合担保
                fundGuaranteeMode = FundGuaranteeModel.UNION.name();
            }
            return fundGuaranteeMode;
        } catch (Exception e) {
            FundConfigBasicConfig finalFundConfigBasicConfig = fundConfigBasicConfig;
            LELog.warn(log, e, () -> LogPayLoad.of("构建资方担保模式异常", finalFundConfigBasicConfig, resultAssetId, context.getLendRouteBoV3().getBizSerial()));
            return null;
        }
    }

    public void assembleRepay(LendRouteContextV3 context) {
        assembleAsset(context);
        List<RepayTypeBoV3> repayTypeBos;
        try {
            repayTypeBos = matchLogic(context);
        } catch (Exception e) {
            logger.warn("装配客群异常,进行资金兜底逻辑", e);
            repayTypeBos = fundMatch(context);
        }
        checkRepayTypeBos(repayTypeBos);
        assembleResp(context, Objects.requireNonNull(repayTypeBos));
        functionService.cacheAdmissionBanks(context.getFundInfoV3().getProcessAfterAdmission(), context);
    }

    private void checkRepayTypeBos(List<RepayTypeBoV3> repayTypeBos) {
        if (CollectionUtils.isEmpty(repayTypeBos)) {
            LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.NO_RETAIN_REPAY_FUND_ERROR.getMsg(), repayTypeBos));
        }
    }

    private List<RepayTypeBoV3> fundMatch(LendRouteContextV3 context) {
        List<RepayTypeBoV3> repayBos = context.getFundInfoV3().getAssetRepayTypes();
        LinkedHashMap<String, RepayTypeBoV3> fundRepayMap = new LinkedHashMap<>();
        LinkedHashSet<String> fundRepayCodeSet = new LinkedHashSet<>();

        repayBos.forEach(repayTypeBo -> {
            fundRepayCodeSet.add(repayTypeBo.getRepayTypCode());
            putRepayType(repayTypeBo, fundRepayMap);
        });
        List<RepayTypeBoV3> repayTypeBos = Lists.newArrayList();
        for (String repayTypeCode : fundRepayCodeSet) {
            RepayTypeBoV3 fundRepayBo = fundRepayMap.get(repayTypeCode);
            List<StageBoV3> fundStageList = fundRepayBo.getStageBoV3List();
            if (CollectionUtils.isEmpty(fundStageList)) {
                continue;
            }
            LinkedHashMap<Integer, StageBoV3> fundStageMap = new LinkedHashMap<>();
            LinkedHashSet<Integer> fundStageCodeSet = new LinkedHashSet<>();

            fundStageList.forEach(stageBo -> putStage(stageBo, fundStageMap, fundStageCodeSet));
            repayTypeBos.add(fundRepayBo);
        }

        if (CollectionUtils.isEmpty(repayTypeBos)) {
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.NO_RETAIN_REPAY_ERROR);
        }
        return repayBos;
    }


    private List<RepayTypeBoV3> matchLogic(LendRouteContextV3 context) {
        List<RepayTypeBoV3> fundRepayTypeBos = context.getFundInfoV3().getAssetRepayTypes();
        List<RepayTypeBoV3> customerRepayBos = context.getCustomerStrategyV3Bo().getProcessRepayTypes();
        LinkedHashMap<String, RepayTypeBoV3> customerRepayMap = new LinkedHashMap<>();
        LinkedHashMap<String, RepayTypeBoV3> fundRepayMap = new LinkedHashMap<>();
        LinkedHashSet<String> customerRepayCodeSet = new LinkedHashSet<>();
        LinkedHashSet<String> fundRepayCodeSet = new LinkedHashSet<>();

        buildRepayType(fundRepayTypeBos, customerRepayBos, customerRepayMap, fundRepayMap, customerRepayCodeSet, fundRepayCodeSet);
//		retainRepayType(customerRepayCodeSet, fundRepayCodeSet);
        List<RepayTypeBoV3> repayTypeBos = Lists.newArrayList();
        for (String repayTypeCode : customerRepayCodeSet) {
            RepayTypeBoV3 customerRepayBo = customerRepayMap.get(repayTypeCode);
            RepayTypeBoV3 fundRepayBo = fundRepayMap.get(repayTypeCode);

            List<StageBoV3> customerStageList = customerRepayBo.getStageBoV3List();
            boolean fundSupportRepayFlag = !ObjectUtils.isEmpty(fundRepayBo);
            List<StageBoV3> fundStageList = fundSupportRepayFlag ? fundRepayBo.getStageBoV3List() : new ArrayList<>();
            if (CollectionUtils.isEmpty(customerStageList)) {
                continue;
            }
            LinkedHashMap<Integer, StageBoV3> customerStageMap = new LinkedHashMap<>();
            LinkedHashMap<Integer, StageBoV3> fundStageMap = new LinkedHashMap<>();
            LinkedHashSet<Integer> customerStageCodeSet = new LinkedHashSet<>();
            LinkedHashSet<Integer> fundStageCodeSet = new LinkedHashSet<>();

            customerStageList.forEach(stageBo -> putStage(stageBo, customerStageMap, customerStageCodeSet));
            fundStageList.forEach(stageBo -> putStage(stageBo, fundStageMap, fundStageCodeSet));

            RepayTypeBoV3 mergedRepayTypeBo = calcMergedToCusRepayTpeBo(customerRepayBo, customerStageMap, fundStageMap, customerStageCodeSet, fundSupportRepayFlag);
            mergedRepayTypeBo.setEnable(fundSupportRepayFlag && mergedRepayTypeBo.isEnable());
//			customerStageCodeSet.retainAll(fundStageCodeSet);
//			if (CollectionUtils.isEmpty(customerStageCodeSet)) {
//				continue;
//			}
//			RepayTypeBoV3 mergedRepayTypeBo = calcMergedRepayTpeBo(context.getLendRouteBoV3().getUid(),
//					customerRepayBo, customerStageMap, fundStageMap, customerStageCodeSet);
            repayTypeBos.add(mergedRepayTypeBo);
        }
        if (CollectionUtils.isEmpty(repayTypeBos)) {
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.NO_RETAIN_REPAY_FUND_ERROR);
        }
        return repayTypeBos;
    }

    /**
     * 向营销方案合并还款计划
     * 灵活还款需求：需要展示所有营销方案支持的还款计划，如果资方不支持，状态置为不启用
     *
     * @return 还款方式对应的还款计划
     */
    private RepayTypeBoV3 calcMergedToCusRepayTpeBo(RepayTypeBoV3 customerRepayBo,
                                                    LinkedHashMap<Integer, StageBoV3> customerStageMap,
                                                    LinkedHashMap<Integer, StageBoV3> fundStageMap,
                                                    LinkedHashSet<Integer> customerStageCodeSet,
                                                    Boolean isEnable) {
        RepayTypeBoV3 mergedRepayTypeBo = cloneForMergedRepayTypeBo(customerRepayBo);
        customerStageCodeSet.forEach(stageCode -> {
            StageBoV3 customerStageBo = customerStageMap.get(stageCode);
            StageBoV3 fundStageBo = fundStageMap.get(stageCode);
            if (ObjectUtils.isEmpty(fundStageBo)) {
                // 如果资方不支持，状态置为不启用
                customerStageBo.setEnable(false);
                mergedRepayTypeBo.getStageBoV3List().add(customerStageBo);
                return;
            }
            customerStageBo.setEnable(isEnable);
            Integer min = Math.max(customerStageBo.getMin(), fundStageBo.getMin());
            Integer max = Math.min(customerStageBo.getMax(), fundStageBo.getMax());
            if (max >= min) {
                customerStageBo.setMin(min);
                customerStageBo.setMax(max);
                mergedRepayTypeBo.getStageBoV3List().add(customerStageBo);
            }
        });
        return mergedRepayTypeBo;

    }

    private RepayTypeBoV3 calcMergedRepayTpeBo(String uid, RepayTypeBoV3 customerRepayBo, LinkedHashMap<Integer, StageBoV3> customerStageMap, LinkedHashMap<Integer, StageBoV3> fundStageMap, LinkedHashSet<Integer> customerStageCodeSet) {

        customerStageCodeSet.forEach(stageCode -> {
            StageBoV3 customerStageBo = customerStageMap.get(stageCode);
            StageBoV3 fundStageBo = fundStageMap.get(stageCode);
            Integer min = Math.max(customerStageBo.getMin(), fundStageBo.getMin());
            Integer max = Math.min(customerStageBo.getMax(), fundStageBo.getMax());
            if (max >= min) {
                customerStageBo.setMin(min);
                customerStageBo.setMax(max);
                customerRepayBo.getStageBoV3List().add(customerStageBo);
            }
        });
        return customerRepayBo;
    }

    private RepayTypeBoV3 cloneForMergedRepayTypeBo(RepayTypeBoV3 customerRepayBo) {
        RepayTypeBoV3 mergedRepayTypeBo = new RepayTypeBoV3();
        mergedRepayTypeBo.setRepayTypCode(customerRepayBo.getRepayTypCode());
        mergedRepayTypeBo.setRepayTypName(customerRepayBo.getRepayTypName());
        mergedRepayTypeBo.setDefaultRepay(customerRepayBo.isDefaultRepay());
        mergedRepayTypeBo.setEnable(customerRepayBo.isEnable());
        mergedRepayTypeBo.setCornerMark(customerRepayBo.getCornerMark());
        mergedRepayTypeBo.setRemark(customerRepayBo.getRemark());
        mergedRepayTypeBo.setPriority(customerRepayBo.getPriority());
        mergedRepayTypeBo.setStageBoV3List(Lists.newArrayList());
        mergedRepayTypeBo.setProductCd(customerRepayBo.getProductCd());
        return mergedRepayTypeBo;
    }

    protected void assembleResp(LendRouteContextV3 context, List<RepayTypeBoV3> repayTypeBos) {
        LinkedHashMap<Integer, StageBoV3> outerStageMap = new LinkedHashMap<>();
        List<RepayTypeBoV3> repayTypeBoList = Lists.newArrayList();
        boolean repayFlag = false;
        boolean stageFlag = false;
        Integer lendAmountMax = null;
        Integer lendAmountMin = null;
        for (RepayTypeBoV3 repayTypeBo : repayTypeBos) {
            LinkedHashMap<Integer, StageBoV3> repayStageBoMap = new LinkedHashMap<>();
            if (CollectionUtils.isNotEmpty(repayTypeBo.getStageBoV3List())) {
                if (context.getFundInfoV3().isStFlag()) {
                    if (StringUtils.equals(repayTypeBo.getRepayTypCode(), context.getFundInfoV3().getRepayTyeCode())) {
                        repayTypeBo.setDefaultRepay(true);
                    }
                } else {
                    // 如果没有过策略，第一个还款方式为默认（营销策略的原始顺序）
                    if (!repayFlag) {
                        repayFlag = true;
                        repayTypeBo.setDefaultRepay(true);
                    }
                }
                for (StageBoV3 stageBoV3 : repayTypeBo.getStageBoV3List()) {
                    StageBoV3 stageBo = outerStageMap.get(stageBoV3.getStage());

                    if (ObjectUtils.isEmpty(stageBo)) {
                        stageBo = buildStageBo(stageBoV3);
                        outerStageMap.put(stageBo.getStage(), stageBo);
                    }
                    stageBo.setEnable(stageBo.isEnable() || stageBoV3.isEnable());

                    if (context.getFundInfoV3().isStFlag()) {
                        if (stageBo.getStage().equals(context.getFundInfoV3().getStage())
                                && stageBoV3.isEnable()) {
                            stageBo.setDefaultStage(true);
                            stageBoV3.setDefaultStage(true);
                        }
                    } else {
                        if (!stageFlag && stageBoV3.isEnable()) {
                            stageFlag = true;
                            stageBo.setDefaultStage(true);
                            stageBoV3.setDefaultStage(true);
                        }
                    }
                    lendAmountMax = ObjectUtils.isEmpty(lendAmountMax) ? stageBoV3.getMax() : lendAmountMax;
                    lendAmountMin = ObjectUtils.isEmpty(lendAmountMin) ? stageBoV3.getMin() : lendAmountMin;
                    lendAmountMax = Math.max(lendAmountMax, stageBoV3.getMax());
                    lendAmountMin = Math.min(lendAmountMin, stageBoV3.getMin());
                    stageBo.setMax(Math.max(stageBo.getMax(), stageBoV3.getMax()));
                    stageBo.setMin(Math.min(stageBo.getMin(), stageBoV3.getMin()));


                    repayStageBoMap.put(stageBoV3.getStage(), stageBoV3);

                }
            }
            // 还款方式是否可用
            isEnable(context, repayTypeBo, repayStageBoMap);
            repayTypeBoList.add(repayTypeBo);
        }
        context.getLendRouteV3Resp().setRepayTypList(repayTypeBoList);
        if (CollectionUtils.isEmpty(outerStageMap.values())) {
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.NO_RETAIN_STAGE_ERROR);
        }
        context.getLendRouteV3Resp().setStageList(outerStageMap.values()
                .stream().sorted(Comparator.comparing(StageBoV3::getStage)).collect(Collectors.toList()));
        context.getLendRouteV3Resp().setMaxLend(lendAmountMax);
        context.getLendRouteV3Resp().setMinLend(lendAmountMin);
        // 对客额度需求 - 新加真实额度
        Integer availableMaxLimit = context.getLendRouteBoV3().getAvailableMaxLimit();
        if (null != availableMaxLimit && null != lendAmountMax) {
            context.getLendRouteV3Resp().setAvailableMaxLend(availableMaxLimit > lendAmountMax ? lendAmountMax : availableMaxLimit);
        }
    }

    private void isEnable(LendRouteContextV3 context, RepayTypeBoV3 repayTypeBo, LinkedHashMap<Integer, StageBoV3> repayStageBoMap) {
        if (MapUtils.isNotEmpty(repayStageBoMap)) {
            List<StageBoV3> stageBoV3List = repayStageBoMap.values().stream()
                    .peek(v -> v.setEnable(v.isEnable() && isStageFitLendAmount(context, v)))
                    .sorted(Comparator.comparing(StageBoV3::getStage)).collect(Collectors.toList());
            repayTypeBo.setStageBoV3List(stageBoV3List);
            repayTypeBo.setEnable(Optional.ofNullable(repayTypeBo.getStageBoV3List()).orElse(new ArrayList<>()).stream().anyMatch(StageBoV3::isEnable));
        } else {
            repayTypeBo.setEnable(false);
        }
    }

    private boolean isStageFitLendAmount(LendRouteContextV3 context, StageBoV3 v) {
        if (ObjectUtils.isEmpty(context.getLendRouteBoV3().getLendAmount())) {
            return true;
        }
        return context.getLendRouteBoV3().getLendAmount() >= v.getMin()
                && context.getLendRouteBoV3().getLendAmount() <= v.getMax();
    }


    private void retainRepayType(LinkedHashSet<String> customerRepayCodeSet, LinkedHashSet<String> fundRepayCodeSet) {
        customerRepayCodeSet.retainAll(fundRepayCodeSet);
        if (CollectionUtils.isEmpty(customerRepayCodeSet)) {
            BizFlowExceptionUtil.throwException(ErrorRspCode.NO_RETAIN_REPAY_ERROR);
        }
    }

    private void buildRepayType(List<RepayTypeBoV3> fundRepayTypeBos,
                                List<RepayTypeBoV3> customerRepayBos,
                                LinkedHashMap<String, RepayTypeBoV3> customerRepayMap,
                                LinkedHashMap<String, RepayTypeBoV3> fundRepayMap,
                                LinkedHashSet<String> customerRepayCodeSet,
                                LinkedHashSet<String> fundRepayCodeSet) {
        //保证原始顺序 营销
        customerRepayBos.forEach(repayTypeBo -> {
            customerRepayCodeSet.add(repayTypeBo.getRepayTypCode());
            putRepayType(repayTypeBo, customerRepayMap);
        });

        fundRepayTypeBos.forEach(repayTypeBo -> {
            fundRepayCodeSet.add(repayTypeBo.getRepayTypCode());
            putRepayType(repayTypeBo, fundRepayMap);
        });
    }

    private void putRepayType(RepayTypeBoV3 repayTypeBo, LinkedHashMap<String, RepayTypeBoV3> map) {
        if (ObjectUtils.isEmpty(map.get(repayTypeBo.getRepayTypCode()))) {
            map.put(repayTypeBo.getRepayTypCode(), repayTypeBo);
        }

    }

    protected void putStage(StageBoV3 stageBoV3,
                            LinkedHashMap<Integer, StageBoV3> map,
                            LinkedHashSet<Integer> stageSet) {
        if (ObjectUtils.isEmpty(map.get(stageBoV3.getStage()))) {
            map.put(stageBoV3.getStage(), buildStageBo(stageBoV3));
        }
        StageBoV3 inStage = map.get(stageBoV3.getStage());
        inStage.setMin(Math.min(inStage.getMin(), stageBoV3.getMin()));
        inStage.setMax(Math.max(inStage.getMax(), stageBoV3.getMax()));
        stageSet.add(inStage.getStage());
    }

    private StageBoV3 buildStageBo(StageBoV3 stageBoV3) {
        StageBoV3 v3 = new StageBoV3();
        v3.setEnable(stageBoV3.isEnable());
        v3.setDefaultStage(stageBoV3.isDefaultStage());
        v3.setMax(stageBoV3.getMax());
        v3.setMin(stageBoV3.getMin());
        v3.setStage(stageBoV3.getStage());
        v3.setCornerMark(stageBoV3.getCornerMark());
        v3.setRecommendRemark(stageBoV3.getRecommendRemark());
        v3.setPriority(stageBoV3.getPriority());
        return v3;
    }


}
