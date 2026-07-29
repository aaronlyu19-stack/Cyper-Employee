package cn.caijiajia.repayengine.service.impl.repay;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResp;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.rebate.RebateBill;
import cn.caijiajia.repayengine.domain.bill.refund.RefundBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.bill.IRefundBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.impl.event.compensate.handler.StageOrderUnlockCompensateHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.rebate.IRebateService;
import cn.caijiajia.repayengine.service.repay.IRepayApplySubmitService;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplyResultOutput;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitInput;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitOutput;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repayapply.RepayApplyStagePlanItem;
import cn.caijiajia.repayengine.service.util.RepayCategoryConverter;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2018/11/28
 */
@Service
@Slf4j
public class RepayApplySubmitServiceImpl implements IRepayApplySubmitService {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IRepayDataService repayDataService;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private IRefundBillService refundBillService;

    @Autowired
    private IRebateService rebateService;

    @Autowired
    private LoanCoreQueryService loanCoreQueryService;

    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;

    @Autowired
    private Configs configs;

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private StageOrderUnlockCompensateHandler stageOrderUnlockCompensateHandler;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private DistributedLock distributedLock;

    private static List<PlanRepayDetail> buildPlanRepayDetails(Map<String, PlanRepayDetail> planDetailMap) {
        return planDetailMap.keySet().stream().map(planDetailMap::get).collect(Collectors.toList());
    }

    /**
     * 合并多个对象相同Integer属性
     *
     * @param source
     * @param addition
     * @param <T>
     * @return
     */
    public static <T> T mergeIntValue(T source, T addition) {
        Class<T> clazz = (Class<T>) source.getClass();
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            try {
                field.setAccessible(true);
                if (field.getType() == Integer.class) {
                    Integer o1 = ObjectUtils.defaultIfNull((Integer) field.get(source), 0);
                    Integer o2 = ObjectUtils.defaultIfNull((Integer) field.get(addition), 0);
                    field.set(source, o1 + o2);
                }
            } catch (IllegalAccessException e) {
                log.error(e.getMessage(), e);
            }
        }
        return source;
    }

    private List<RepayApplyReq.StageRepayApply> convertToRepayApplyReq(List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList) {
        List<RepayApplyReq.StageRepayApply> stageRepayApplyList = Lists.newArrayList();
        stagePlanItemList.forEach(stagePlanItem -> {
            RepayApplyReq.StageRepayApply stageRepayApply = RepayApplyReq.StageRepayApply.builder()
                    .stageOrderNo(stagePlanItem.getStageOrderNo()).stagePlanNo(stagePlanItem.getStagePlanNo())
                    .stageNo(getStageNo(stagePlanItem)).amount(stagePlanItem.getAmount()).build();
            stageRepayApplyList.add(stageRepayApply);
        });
        return stageRepayApplyList;
    }

    private RepayApplyBo getRepayApplyBo(RepayApplySubmitInput input, RepayApplySubmitReq req) {
        return RepayApplyBo.builder().bizSerial(input.getBizSerial()).repayStatus(RepayStatus.INIT).uid(input.getUid())
                .stagePlanItemList(input.getStagePlanItemList()).repayCategory(RepayCategory.STAGE)
                .repayAmount(input.getRepayAmount()).repayWay(input.getRepayWay()).repayApplyDate(LocalDateTime.now())
                .repayTag(input.getRepayTag()).requestSource(input.getRequestSource()).extInfoMap(input.getExtInfoMap())
                .build();
    }

    private RepayApplyContext getRepayApplyContext(RepayApplySubmitInput input,
                                                   List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList, RepayApplySubmitReq req) {

        RepayApplyReq repayApplyReq = getRepayApplyReq(input, stagePlanItemList, req);
        RepayApplyBo repayApplyBo = getRepayApplyBo(input, req);
        return RepayApplyContext.builder().req(repayApplyReq).bo(repayApplyBo).bizSerial(input.getBizSerial())
                .uid(input.getUid()).repayWay(input.getRepayWay()).repayType(input.getRepayType()).build();
    }

    @Override
    public RepayApplySubmitOutput lightAssetRepayApplyBizFlow(String bizKey, RepayApplySubmitInput input, RepayApplySubmitReq req) {

        // 还款申请是否重复提交
        RepayApply repayApply = repayApplyService.getByBizSerial(input.getBizSerial(), false);
        if (repayApply != null) {
            return buildRepayApplySubmitOutput(repayApply.getRepayApplyNo(), repayApply.getRepayStatus(),
                    ErrorCode.REPAY_APPLY_REDUNDANCY.getMsg());
        }

        List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = req.getStagePlanItemList();

        if (BooleanUtils.isTrue(configs.getRefreshLightAssetStage())) {
            // 轻资产可能数禾分期号和资方分期号不一致的情况，需要根据还款的期次将资方分期号转换为数禾分期号
            refreshStagePlanNo(input, stagePlanItemList);
        }

        RepayApplyContext repayContext = getRepayApplyContext(input, stagePlanItemList, req);
        repayContext.getBo().setStagePlanItemList(input.getStagePlanItemList());
        Map<String, Object> facts = new HashMap<>();
        facts.put("apiName", "/apply_submit");
        facts.put("grayVersion", req.getGrayVersion());
        facts.put("grayTag", req.getGrayTag());



        try {
            //新流程
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_1_0_APPLY))
                    .bizSerial(req.getBizSerial())
                    .facts(facts)
                    .build();
             BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                return repayContext;
            }).getBizflowResp();


            // 提交还款申请提交状态进行进一步处理
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                // 如果流程异常终端，需要将还款申请置换为"废弃状态"
                RE_LOG.suppressWarn(null, LogPayLoad.of("还款申请提交出错「lightAssetRepayApplyBizFlow」 : " + bizflowResp.getMessage(), req));
                String desc = repayApplyService.mappingRepayResultDesc(bizflowResp.getMessage());
                repayApplyService.initAbortByBizSerial(bizflowResp.getBizSerial(), desc);
                return RepayApplySubmitOutput.builder().status(RepayStatus.INIT_ABORT).bizSerial(req.getBizSerial())
                        .desc(desc).code(repayContext.getCode()).build();
            }
        } catch (CjjClientException | CjjServerException ce) {
            log.warn("提交还款申请发生错误={},详细信息={}", ce.getMessage(),
                    ToStringBuilder.reflectionToString(req));
            return RepayApplySubmitOutput.builder().status(RepayStatus.INIT_ABORT).bizSerial(req.getBizSerial())
                    .desc(ce.getMessage()).code(repayContext.getCode()).build();
        }

        return buildRepayApplySubmitOutput(repayContext.getResp().getRepayApplyNo(), RepayStatus.PROCESSING,
                repayContext.getResp().getDesc());
    }


    /**
     * 更新用户的分期号，转换前台可能传入的资方分期号为数禾分期号
     *
     * @param input
     * @param stagePlanItemList
     */
    private void refreshStagePlanNo(RepayApplySubmitInput input,
                                    List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList) {

        Set<String> stagePlanNoBeforeSet = stagePlanItemList.stream().map(stagePlanItem -> stagePlanItem.getStagePlanNo()).filter(Objects::nonNull).collect(Collectors.toSet());
        String stagePlanNoBefore = stagePlanNoBeforeSet.toString();

        List<StageOrderWrapper.StagePlan> stagePlanWrapperList = Lists.newArrayList();
        Map<String, String> stagePlanWrapperMap = Maps.newHashMap();

        List<String> stageOrderNoList = stagePlanItemList.stream()
                .map(RepayApplySubmitReq.StagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());

        for (String stageOrderNo : stageOrderNoList) {
            List<Integer> stageNoList =
                    stagePlanItemList.stream().filter(stagePlanItem -> stagePlanItem.getStageOrderNo().equals(stageOrderNo))
                            .map(RepayApplySubmitReq.StagePlanItem::getStageNo).distinct().collect(Collectors.toList());
            if (CollectionUtils.isEmpty(stageNoList)) {
                continue;
            }
            try {
                List<StageOrderWrapper.StagePlan> stagePlanList =
                        loanClient.listStagePlanByOrderNo(input.getUid(), stageOrderNo, stageNoList);
                stagePlanWrapperList.addAll(stagePlanList);
                stagePlanWrapperList.stream()
                        .forEach(
                                stagePlanWrapper -> stagePlanWrapperMap.computeIfAbsent(
                                        new StringBuilder(stagePlanWrapper.getStageOrderNo()).append(CommonConst.CHAR_SEPARATOR_BAR)
                                                .append(stagePlanWrapper.getStageNo()).toString(),
                                        v -> stagePlanWrapper.getStagePlanNo()));
            } catch (CjjClientException | CjjServerException | HttpClientException e) {
                // doNothing
            }
        }
        // 更新分期号，如果没有刷新到分期号则保留原分期号
        stagePlanItemList.forEach(item -> {
            String stagePlanNoKey = new StringBuilder(item.getStageOrderNo()).append(CommonConst.CHAR_SEPARATOR_BAR)
                    .append(item.getStageNo()).toString();
            item.setStagePlanNo(stagePlanWrapperMap.getOrDefault(stagePlanNoKey, item.getStagePlanNo()));
        });
        Set<String> stagePlanNoAfterSet = stagePlanItemList.stream().map(stagePlanItem -> stagePlanItem.getStagePlanNo()).filter(Objects::nonNull).collect(Collectors.toSet());
        String stagePlanNoAfter = stagePlanNoAfterSet.toString();
        stagePlanNoBeforeSet.removeAll(stagePlanNoAfterSet);
        String diffResult = CollectionUtils.isNotEmpty(stagePlanNoBeforeSet) ? "有差异" : "无差异";
        log.info("核心与轻资方分期数差异排查结果：{}。资方：{}；loan：{}。", diffResult, stagePlanNoBefore, stagePlanNoAfter);
    }

    private boolean isSeamless(String bank, String assetId) {
        String key = new StringBuilder(bank).append("-").append(assetId).toString();
        if (configs.getFundsPartnerConfig() != null && configs.getFundsPartnerConfig().containsKey(key)) {
            return Constant.LIGHT_ASSET.equals(configs.getFundsPartnerConfig().get(key).getAssetsAttribute());
        }

        return false;
    }


    private Integer getStageNo(RepayApplySubmitReq.StagePlanItem stagePlanItem) {
        if (stagePlanItem.getStageNo() != null) {
            return stagePlanItem.getStageNo();
        }
        return (Integer.valueOf(stagePlanItem.getStagePlanNo().substring(stagePlanItem.getStagePlanNo().length() - 2))
                + 1);
    }

    private RepayApplyReq getRepayApplyReq(RepayApplySubmitInput input,
                                           List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList, RepayApplySubmitReq req) {
        return RepayApplyReq.builder().uid(input.getUid()).bizSerial(input.getBizSerial())
                .repayAmount(input.getRepayAmount()).stageRepayApplyList(convertToRepayApplyReq(stagePlanItemList))
                .repayTag(input.getRepayTag()).repayCategory(RepayCategory.STAGE).repayWay(input.getRepayWay())
                .requestSource(input.getRequestSource()).payToolList(convertToPayTool(input))
                .extInfoMap(input.getExtInfoMap())
                .grayVersion(input.getGrayVersion())
                .offLineRepayList(req.getOffLineRepayList())
                .build();
    }

    private List<RepayApplyReq.PayTool> convertToPayTool(RepayApplySubmitInput input) {
        List<RepayApplyReq.PayTool> payToolList = new ArrayList<>();
        input.getPayItemList().forEach(payItem -> {
            if (payItem.getWeChatParams() != null) {
                payItem.fetchExtInfoMap().put(CommonConst.WECHAT_PARAMS, JSON.toJSONString(payItem.getWeChatParams()));
            }
            if (StringUtils.isNotBlank(input.fetchExtInfoMap().get(CommonConst.AUTH_CODE))) {
                payItem.fetchExtInfoMap().put(CommonConst.AUTH_CODE, input.fetchExtInfoMap().get(CommonConst.AUTH_CODE));
            }
            payToolList.add(JSON.parseObject(JSON.toJSONString(payItem), RepayApplyReq.PayTool.class));
        });
        return payToolList;
    }

    @Override
    public RepayApplySubmitOutput heavyAssetRepayApplyBizFlow(String bizKey, RepayApplySubmitInput input, RepayApplySubmitReq req) {

        List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = req.getStagePlanItemList();
        RepayApplyContext repayContext = getRepayApplyContext(input, stagePlanItemList, req);
        repayContext.getBo().setStagePlanItemList(input.getStagePlanItemList());

        Map<String, Object> facts = new HashMap<>();
        facts.put("apiName", "/apply_submit");
        facts.put("grayVersion", req.getGrayVersion());
        facts.put("grayTag", req.getGrayTag());


        try {
            //新流程
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_HEAVY_V3_0_1_APPLY))
                    .bizSerial(req.getBizSerial())
                    .facts(facts)
                    .build();
            BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                return repayContext;
            }).getBizflowResp();

            // 提交还款申请提交状态进行进一步处理
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                // 如果流程异常终端，需要将还款申请置换为"废弃状态"
                RE_LOG.suppressWarn(null,
                        LogPayLoad.of("还款申请提交出错「heavyAssetRepayApplyBizFlow」 : " + bizflowResp.getMessage(), req));
                String desc = repayApplyService.mappingRepayResultDesc(bizflowResp.getMessage());
                repayApplyService.initAbortByBizSerial(bizflowResp.getBizSerial(),desc);
                unlockOrder(repayContext.getBo() == null ? null :repayContext.getBo().getRepayApplyNo(),req.getUid());
                return RepayApplySubmitOutput.builder().status(RepayStatus.INIT_ABORT).bizSerial(req.getBizSerial())
                        .desc(desc).code(repayContext.getCode()).build();
            }
        } catch (CjjClientException | CjjServerException ce) {
            log.warn("提交还款申请发生错误={},详细信息={}", ce.getMessage(),
                    ToStringBuilder.reflectionToString(req));
            unlockOrder(repayContext.getBo() == null ? null : repayContext.getBo().getRepayApplyNo(),req.getUid());
            return RepayApplySubmitOutput.builder().status(RepayStatus.INIT_ABORT).bizSerial(req.getBizSerial())
                    .desc(ce.getMessage()).code(repayContext.getCode()).build();
        }
        return RepayApplySubmitOutput.builder()
                .status(RepayStatus.PROCESSING)
                .repayApplyNo(repayContext.getResp().getRepayApplyNo())
                .desc(repayContext.getResp().getDesc())
                .extend(buildExtend(repayContext.getResp()))
                .build();
    }



    private Map<String, Object> buildExtend(RepayApplyResp repayApplyResp) {
        if (MapUtils.isNotEmpty(repayApplyResp.getWeChatParams())) {
            Map<String, Object> extendMap = Maps.newHashMap();
            extendMap.put("weChatParams", repayApplyResp.getWeChatParams());
            return extendMap;
        }
        if (MapUtils.isNotEmpty(repayApplyResp.getThirdPayParams())) {
            Map<String, Object> extendMap = Maps.newHashMap();
            extendMap.put(CommonConst.THIRD_PAY_PARAMS, repayApplyResp.getThirdPayParams());
            return extendMap;
        }
        return null;
    }

    @Override
    public RepayApplySubmitOutput heavyAssetRepayApplyBizFlow310(RepayApplySubmitInput input, RepayApplySubmitReq req) {

        List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = req.getStagePlanItemList();
        RepayApplyContext repayContext = getRepayApplyContext(input, stagePlanItemList, req);
        repayContext.getBo().setStagePlanItemList(input.getStagePlanItemList());

        Map<String, Object> facts = new HashMap<>();
        facts.put("apiName", "/apply_submit");
        facts.put("grayVersion", req.getGrayVersion());
        facts.put("grayTag", req.getGrayTag());


        try {
            //新流程
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_HEAVY_V3_1_0_APPLY))
                    .bizSerial(req.getBizSerial())
                    .facts(facts)
                    .build();
            BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                return repayContext;
            }).getBizflowResp();

            // 提交还款申请提交状态进行进一步处理
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                // 如果流程异常终端，需要将还款申请置换为"废弃状态"
                RE_LOG.suppressWarn(null, LogPayLoad.of("还款申请提交出错「heavyAssetRepayApplyBizFlow 3.1.0」 : " + bizflowResp.getMessage(), req));
                String desc = repayApplyService.mappingRepayResultDesc(bizflowResp.getMessage());
                repayApplyService.initAbortByBizSerial(bizflowResp.getBizSerial(), desc);
                unlockOrder(repayContext.getBo() == null ? null :repayContext.getBo().getRepayApplyNo(),req.getUid());
                return RepayApplySubmitOutput.builder().status(RepayStatus.INIT_ABORT).bizSerial(req.getBizSerial())
                        .desc(desc).code(repayContext.getCode()).build();
            }
        } catch (CjjClientException | CjjServerException ce) {
            log.warn("提交还款申请发生错误={},详细信息={}", ce.getMessage(),
                    ToStringBuilder.reflectionToString(req));
            unlockOrder(repayContext.getBo() == null ? null :repayContext.getBo().getRepayApplyNo(),req.getUid());
            return RepayApplySubmitOutput.builder().status(RepayStatus.INIT_ABORT).bizSerial(req.getBizSerial())
                    .desc(ce.getMessage()).code(repayContext.getCode()).build();
        }
        return RepayApplySubmitOutput.builder()
                .status(RepayStatus.PROCESSING)
                .repayApplyNo(repayContext.getResp().getRepayApplyNo())
                .desc(repayContext.getResp().getDesc())
                .extend(buildExtend(repayContext.getResp()))
                .build();
    }

    /**
     * 重资产订单制还款流程
     * @param bizKey
     * @param input
     * @param req
     * @return
     */
    @Override
    public RepayApplySubmitOutput heavyAssetOrderRepayApplyBizFlow(String bizKey, RepayApplySubmitInput input, RepayApplySubmitReq req) {
        List<String> stageOrderNoList = req.getStagePlanItemList().stream().map(RepayApplySubmitReq.StagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
        if(CollectionUtils.isEmpty(stageOrderNoList) || stageOrderNoList.size() > 1){
            return RepayApplySubmitOutput.builder()
                    .status(RepayStatus.INIT_ABORT)
                    .bizSerial(req.getBizSerial())
                    .desc(ErrorCode.REPAY_MULTIPLE_ORDER_UNSUPPORTED.getMsg())
                    .code(String.valueOf(ErrorCode.REPAY_MULTIPLE_ORDER_UNSUPPORTED.getCode()))
                    .build();
        }


        List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = req.getStagePlanItemList();
        RepayApplyContext repayContext = getRepayApplyContext(input, stagePlanItemList, req);
        repayContext.getBo().setStagePlanItemList(input.getStagePlanItemList());
        repayContext.getReq().setRepayCategory(RepayCategory.ORDER);
        repayContext.getBo().setRepayCategory(RepayCategory.ORDER);

        Map<String, Object> facts = new HashMap<>();
        facts.put("apiName", "/apply_submit");
        facts.put("grayVersion", req.getGrayVersion());
        facts.put("grayTag", req.getGrayTag());


        try {
            //新流程
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_ORDER_V3_0_0_APPLY))
                    .bizSerial(req.getBizSerial())
                    .facts(facts)
                    .build();
            BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                return repayContext;
            }).getBizflowResp();

            // 提交还款申请提交状态进行进一步处理
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                // 如果流程异常终端，需要将还款申请置换为"废弃状态"
                RE_LOG.suppressWarn(null, LogPayLoad.of("还款申请提交出错「heavyAssetOrderBizFlow 3.0.0」 : " + bizflowResp.getMessage(), req));
                String desc = repayApplyService.mappingRepayResultDesc(bizflowResp.getMessage());
                repayApplyService.initAbortByBizSerial(bizflowResp.getBizSerial(), desc);
                unlockOrder(repayContext.getBo() == null ? null : repayContext.getBo().getRepayApplyNo(),req.getUid());
                return RepayApplySubmitOutput.builder().status(RepayStatus.INIT_ABORT).bizSerial(req.getBizSerial())
                        .desc(desc).code(repayContext.getCode()).build();
            }
        } catch (CjjClientException | CjjServerException ce) {
            log.warn("提交还款申请发生错误={},详细信息={}", ce.getMessage(),
                    ToStringBuilder.reflectionToString(req));
            unlockOrder(repayContext.getBo() == null ? null :repayContext.getBo().getRepayApplyNo(),req.getUid());
            return RepayApplySubmitOutput.builder().status(RepayStatus.INIT_ABORT).bizSerial(req.getBizSerial())
                    .desc(ce.getMessage()).code(repayContext.getCode()).build();
        }
        return RepayApplySubmitOutput.builder()
                .status(RepayStatus.PROCESSING)
                .repayApplyNo(repayContext.getResp().getRepayApplyNo())
                .desc(repayContext.getResp().getDesc())
                .extend(buildExtend(repayContext.getResp()))
                .build();
    }

    /**
     * 重资产还款流程v4
     * @return
     */
    @Override
    public RepayApplySubmitOutput heavyAssetV4RepayApplyBizFlow(String bizKey,  RepayApplySubmitReq req) {

        // 还款申请是否重复提交
        RepayApply repayApply = repayApplyService.getByBizSerial(req.getBizSerial(), false);
        if (repayApply != null) {
            return RepayApplySubmitOutput.builder().status(RepayStatus.INIT_ABORT).bizSerial(req.getBizSerial())
                    .desc(ErrorCode.REPAY_APPLY_REDUNDANCY.getMsg()).code(String.valueOf(ErrorCode.REPAY_APPLY_REDUNDANCY.getCode())).build();
        }


        RepayApplyReq repayApplyReq = RepayApplyReq.builder()
                                        .uid(req.getUid())
                                        .bizSerial(req.getBizSerial())
                                        .repayAmount(req.getRepayAmount())
                                        .stageRepayApplyList(convertToRepayApplyReq(req.getStagePlanItemList()))
                                        .repayTag(req.getRepayTag())
                                        .repayCategory(RepayCategory.STAGE)
                                        .repayWay(req.getRepayWay())
                                        .requestSource(req.getRequestSource())
                                        .payToolList(buildPayTool(req))
                                        .extInfoMap(req.getExtInfoMap())
                                        .grayVersion(req.getGrayVersion())
                                        .offLineRepayList(req.getOffLineRepayList())
                                        .build();

        RepayApplyContext repayContext = RepayApplyContext.builder().bizSerial(repayApplyReq.getBizSerial()).uid(repayApplyReq.getUid()).req(repayApplyReq).build();

        Map<String, Object> facts = new HashMap<>();
        facts.put("grayVersion", req.getGrayVersion());
        facts.put("grayTag", req.getGrayTag());

        try {
            //新流程
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(configFunctions.getBizFlowBizkey(bizKey))
                    .bizSerial(req.getBizSerial())
                    .facts(facts)
                    .build();
            //灵活还款走老流程。其他按照灰度处理。灰度内走新流程
            if(!CommonConst.FLAG_Y.equals(req.fetchExtInfoMap().get(CommonConst.FREE_REPAY)) && configFunctions.checkNewHeavyRepayGray(RepayCategory.STAGE.name(),req.getUid())){
                systemPlanExecBo.setBizKey(BizFlowConstants.BIZFLOW_BIZ_KEY_HEAVY_V4_0_1_APPLY);
            }

            BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                return repayContext;
            }).getBizflowResp();

            // 提交还款申请提交状态进行进一步处理
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                // 如果流程异常终端，需要将还款申请置换为"废弃状态"
                RE_LOG.suppressWarn(null, LogPayLoad.of("还款申请提交出错「heavyAssetRepayApplyBizFlow 4.0.0」 : " + bizflowResp.getMessage(), req));
                String desc = repayApplyService.mappingRepayResultDesc(bizflowResp.getMessage());
                repayApplyService.initAbortByBizSerial(bizflowResp.getBizSerial(), desc);
                unlockOrder(req.getBizSerial(),req.getUid());
                return RepayApplySubmitOutput.builder().status(RepayStatus.INIT_ABORT).bizSerial(req.getBizSerial())
                        .desc(desc).code(repayContext.getCode()).build();
            }
        } catch (CjjClientException | CjjServerException ce) {
            log.warn("提交还款申请发生错误={},详细信息={}", ce.getMessage(), ToStringBuilder.reflectionToString(req));
            unlockOrder(req.getBizSerial(),req.getUid());
            return RepayApplySubmitOutput.builder().status(RepayStatus.INIT_ABORT).bizSerial(req.getBizSerial())
                    .desc(ce.getMessage()).code(repayContext.getCode()).build();
        }
        return RepayApplySubmitOutput.builder()
                .status(RepayStatus.PROCESSING)
                .repayApplyNo(repayContext.getResp().getRepayApplyNo())
                .desc(RepayStatus.PROCESSING.getCaption())
                .extend(buildExtend(repayContext.getResp()))
                .build();

    }

    private List<RepayApplyReq.PayTool> buildPayTool(RepayApplySubmitReq input) {
        List<RepayApplyReq.PayTool> payToolList = new ArrayList<>();
        input.getPayItemList().forEach(payItem -> {
            if (payItem.getWeChatParams() != null) {
                payItem.fetchExtInfoMap().put(CommonConst.WECHAT_PARAMS, JSON.toJSONString(payItem.getWeChatParams()));
            }
            if (StringUtils.isNotBlank(input.fetchExtInfoMap().get(CommonConst.AUTH_CODE))) {
                payItem.fetchExtInfoMap().put(CommonConst.AUTH_CODE, input.fetchExtInfoMap().get(CommonConst.AUTH_CODE));
            }
            payToolList.add(JSON.parseObject(JSON.toJSONString(payItem), RepayApplyReq.PayTool.class));
        });
        return payToolList;
    }


    /**
     * 通过指定的 Bizflow 流程 Key 调起还款申请处理流程 目前还享化还款是通过此类入口调起
     * @param bizKsfsey 流程key
     * @param req 请求对象
     * @return 响应
     */
    @Override
    public RepayApplyResp repayApplyByBizFlow(String bizKsfsey, RepayApplyReq req) {

        // 还款申请是否重复提交
        RepayApply repayApply = repayApplyService.getByBizSerial(req.getBizSerial(), false);
        if (repayApply != null) {
            return RepayApplyResp.builder().bizSeries(req.getBizSerial()).message(ErrorCode.REPAY_APPLY_REDUNDANCY.getMsg())
                    .status(RepayStatus.INIT_ABORT).desc(RepayStatus.INIT_ABORT.getCaption()).build();
        }

        req.getPayToolList().forEach(payItem -> {
            if (payItem.getWeChatParams() != null) {
                payItem.fetchExtInfoMap().put(CommonConst.WECHAT_PARAMS, JSON.toJSONString(payItem.getWeChatParams()));
            }
            if (StringUtils.isNotBlank(req.fetchExtInfoMap().get(CommonConst.AUTH_CODE))) {
                payItem.fetchExtInfoMap().put(CommonConst.AUTH_CODE, req.fetchExtInfoMap().get(CommonConst.AUTH_CODE));
            }
        });
        RepayApplyContext repayContext = RepayApplyContext.builder().uid(req.getUid()).bizSerial(req.getBizSerial())
                .repayWay(req.getRepayWay()).req(req).build();

        Map<String, Object> facts = new HashMap<>();
        facts.put("apiName", new StringBuffer("/apply_submit/").append(req.getGrayVersion()).toString());
        facts.put("grayVersion", req.getGrayVersion());
        facts.put("grayTag", req.getGrayTag());
        try {

            //新流程
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_ENJOYPAY_V3_3_0_APPLY))
                    .bizSerial(req.getBizSerial())
                    .facts(facts)
                    .build();
            //灰度处理。灰度内走新流程
            if(configFunctions.checkNewHeavyRepayGray(RepayCategory.BILL.name(),req.getUid())){
                systemPlanExecBo.setBizKey(BizFlowConstants.BIZFLOW_BIZ_KEY_ENJOYPAY_V4_0_0_APPLY);
            }
            BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                return repayContext;
            }).getBizflowResp();


            // 提交还款申请提交状态进行进一步处理
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                //如果流程异常终端，需要将还款申请置换为"废弃状态"
                RE_LOG.suppressWarn(null, LogPayLoad.of("还款申请提交出错「repayApplyByBizFlow」: " + bizflowResp.getMessage(), req));
                String respMsg = repayApplyService.mappingRepayResultDesc(bizflowResp.getMessage());
                repayApplyService.initAbortByBizSerial(bizflowResp.getBizSerial(), respMsg);
                unlockOrder(repayContext.getBo() == null ? null :repayContext.getBo().getRepayApplyNo(),req.getUid());
                repayContext.setResp(RepayApplyResp.builder().bizSeries(req.getBizSerial())
                        .status(RepayStatus.INIT_ABORT).code(repayContext.getCode()).desc(respMsg).build());
            }
        } catch (CjjClientException | CjjServerException ce) {
            log.warn("提交还款申请发生错误={},详细信息={}", ce.getMessage(),
                    ToStringBuilder.reflectionToString(req));
            unlockOrder(repayContext.getBo() == null ? null :repayContext.getBo().getRepayApplyNo(),req.getUid());
            repayContext.setResp(RepayApplyResp.builder().bizSeries(req.getBizSerial()).message(ce.getMessage())
                    .status(RepayStatus.INIT_ABORT).desc(ce.getLocalizedMessage()).build());
        }
        return repayContext.getResp();
    }


    private RepayApplySubmitOutput buildRepayApplySubmitOutput(String repayApplyNo, RepayStatus repayStatus,
                                                               String developMsg) {
        return buildRepayApplySubmitOutput(repayApplyNo, repayStatus, repayStatus.getCaption(), developMsg);
    }

    private RepayApplySubmitOutput buildRepayApplySubmitOutput(String repayApplyNo, RepayStatus repayStatus,
                                                               String statusDesc, String developMsg) {
        return RepayApplySubmitOutput.builder().status(repayStatus).desc(statusDesc).repayApplyNo(repayApplyNo)
                .developMsg(developMsg).build();
    }


    @SuppressWarnings("Duplicates")
    @Override
    public RepayApplyResultOutput repayApplyResult(String repayApplyNo, String bizSerial) {
        RepayApply repayApply = getRepayApply(repayApplyNo, bizSerial);
        if (repayApply == null) {
            return null;
        }
        //初始化返回对象
        RepayApplyResultOutput output = initRepayApplyResultOutput(repayApply);

        //更新订单和分期信息
        refreshStageOrderInfo(repayApply, output);

        //更新还款入账明细
        refreshRepayDetail(repayApply, output);

        //对于有还款成功记录的还款，增加返现信息和标准编码信息（保持与消息一致）
        refreshRefundAndRebateInfo(repayApply, output);

        //更新减免信息
        refreshReducetInfo(repayApply, output);
        return output;
    }

    private void refreshStageOrderInfo(RepayApply repayApply, RepayApplyResultOutput output) {
        List<String> stageOrderNoList = repayApply.getStagePlanItemList().stream()
                .map(RepayApplyStagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
        List<String> orderPlanNoList = repayApply.getStagePlanItemList().stream()
                .map(RepayApplyStagePlanItem::getStagePlanNo).distinct().collect(Collectors.toList());
        output.setStageOrderNoList(stageOrderNoList);
        output.setStagePlanNoList(orderPlanNoList);
    }


    private void refreshRepayDetail(RepayApply repayApply, RepayApplyResultOutput output) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApply.getRepayApplyNo());

        //从 deduct_bill 扩展域获取入账明细（逐渐下线）
        List<PlanRepayDetail> repayDetailList = refreshRepayDetailFromDeductBill(deductBillList);
        if (CollectionUtils.isNotEmpty(deductBillList) && deductBillList.stream().anyMatch(deductBill -> DeductStatus.RECORD_SUCCESS == deductBill.getDeductStatus()
                && !ObjectUtils.defaultIfNull(deductBill.fetchExtInfo().getLightAsset(), Boolean.FALSE)
                && CollectionUtils.isEmpty(deductBill.fetchExtInfo().getRepayDetailList()))) {
            //从核心获取还款入账明细
            repayDetailList = refreshRepayDetailFromLoanCore(deductBillList);
        }
        output.setRepayDetailList(repayDetailList);
        output.setRepayApplySplit(repayDataService.repayApplySplitMultiDeductBill(deductBillList));
        output.setStandardCodeList(RepayCategoryConverter.dedcutFailCode(deductBillList));
        output.setStandardMessageList(RepayCategoryConverter.dedcutFailMsg(deductBillList));
        output.setMessage(fetchDeductErrorMsg(deductBillList));
    }

    private RepayApplyResultOutput initRepayApplyResultOutput(RepayApply repayApply) {
        RepayApplyResultOutput output = RepayApplyResultOutput.builder().status(repayApply.getRepayStatus())
                .repayAmount(repayApply.getRepayAmount()).successAmount(repayApply.getRepaySuccessAmount()).failureAmount(repayApply.getRepayFailureAmount())
                .lockSerial(repayApply.getRepayLockSerial()).uid(repayApply.getUid()).bizSerial(repayApply.getBizSerial())
                .repayApplyNo(repayApply.getRepayApplyNo()).requestSource(repayApply.getRequestSource())
                .repayTag(repayApply.getRepayTag()).repayType(repayApply.getRepayType()).repayWay(repayApply.getRepayWay())
                .createAt(repayApply.getCreateAt()).updateAt(repayApply.getUpdateAt())
                .extInfoMap(ConvertUtils.convertExtInfo(repayApply.getExtField()))
                .stagePlanItemList(repayApply.getStagePlanItemList())
                .build();
        return output;
    }

    private void refreshRefundAndRebateInfo(RepayApply repayApply, RepayApplyResultOutput output) {
        if (!(RepayStatus.isSuccess(repayApply.getRepayStatus()) || RepayStatus.isPartSuccess(repayApply.getRepayStatus()))) {
            return;
        }
        AtomicInteger rebackAmount = new AtomicInteger(0);
        String refundChannel = StringUtils.EMPTY;
        String rebackCardNo = StringUtils.EMPTY;

        List<RefundBill> refundBills = refundBillService.getByRepayApplyNo(repayApply.getRepayApplyNo());
        if (CollectionUtils.isNotEmpty(refundBills)) {
            List<RefundBill> collect = refundBills.stream().filter(item -> !RefundStatus.ABORTED.equals(item.getRefundStatus())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(collect)) {
                rebackAmount.addAndGet(collect.stream().mapToInt(RefundBill::getRefundAmount).sum());
                refundChannel = collect.get(0).getPayType();
                rebackCardNo = collect.get(0).getCardNo();
            }
        }
        List<RebateBill> rebateBillList = rebateService.getByRepayApplyNo(repayApply.getRepayApplyNo());
        if (CollectionUtils.isNotEmpty(rebateBillList)) {
            List<RebateBill> collect = rebateBillList.stream().filter(item -> !RebateStatus.ABORTED.name().equals(item.getRebateStatus())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(collect)) {
                rebackAmount.addAndGet(collect.stream().mapToInt(RebateBill::getRebateAmount).sum());
                refundChannel = collect.get(0).getPayType();
            }
        }
        output.setRebackAmount(rebackAmount.get());
        output.setRebackChannel(refundChannel);
        output.setRebackCardNo(rebackCardNo);
    }

    private void refreshReducetInfo(RepayApply repayApply, RepayApplyResultOutput output) {
        HashMap<String, Object> extInfoMap = new HashMap<>();
        if (StringUtils.isNotBlank(repayApply.getExtField())) {
            JSONObject jsonObject = JSONObject.parseObject(repayApply.getExtField());
            extInfoMap.putAll(jsonObject);
        }
        output.setReduceAmount(Integer.parseInt(extInfoMap.getOrDefault(Constant.REPAY_DEDUCTED_AMOUNT, 0).toString()));
    }

    private List<PlanRepayDetail> refreshRepayDetailFromLoanCore(List<DeductBill> deductBillList) {
        if (CollectionUtils.isEmpty(deductBillList)) {
            return null;
        }
        Map<String, PlanRepayDetail> planDetailMap = Maps.newHashMap();
        if (deductBillList.stream().noneMatch(deductBill -> DeductStatus.RECORD_SUCCESS == deductBill.getDeductStatus())) {
            DeductBill deductBill = deductBillList.get(0);
            DeductBillExtInfo extInfo = deductBill.fetchExtInfo();
            PlanRepayDetail detail = new PlanRepayDetail();
            detail.setStagePlanNo("-");
            detail.setDeductCreatedAt(deductBill.getCreateAt());
            detail.setDeductStartedAt(DateUtil.toDate(extInfo.getDeductStartedAt()));
            detail.setDeductEndedAt(DateUtil.toDate(extInfo.getDeductEndedAt()));
            detail.setRecordStartedAt(DateUtil.toDate(extInfo.getRecordStartedAt()));
            detail.setRecordEndedAt(DateUtil.toDate(extInfo.getRecordEndedAt()));
            detail.setDeductBillNo(deductBill.getDeductBillNo());
            detail.setRepayChannel(extInfo.getRepayChannel());
            detail.setPayChannel(deductBill.getPayChannel());
            detail.setPayType(deductBill.getPayType());
            detail.setDeductStatus(deductBill.getDeductStatus());
            detail.setDeductDesc(deductBill.getDeductDesc());
            planDetailMap.put(detail.getStagePlanNo(), detail);
            return buildPlanRepayDetails(planDetailMap);
        }
        List<StagePlanRepayComponent> stagePlanRepayComponentList = loanCoreQueryService.queryIncomeDetailsByRepayApplyNo(deductBillList.get(0).getRepayApplyNo(), null);
        if (CollectionUtils.isEmpty(stagePlanRepayComponentList)) {
            return null;
        }

        stagePlanRepayComponentList.forEach(incomeComponentItem -> {
            BaseDeductBill deductBill = deductBillList.stream().filter(item -> item.getDeductBillNo().equals(incomeComponentItem.getDeductBillNo())).collect(Collectors.toList()).get(0);
            DeductBillExtInfo extInfo = deductBill.fetchExtInfo();
            PlanRepayDetail detail = new PlanRepayDetail();
            detail.setOrderNo(incomeComponentItem.getStageOrderNo());
            detail.setStagePlanNo(incomeComponentItem.getStagePlanNo());
            detail.setBillNo(incomeComponentItem.getBillNo());
            detail.setUid(deductBill.getUid());
            detail.setRepayAmount(incomeComponentItem.getRepayComponentInfoList().stream().mapToInt(RepayComponentInfo::getRepayAmount).sum());
            detail.setPrinciple(sumComponentAmount(ComponentsEnum.PRINCIPAL, incomeComponentItem.getRepayComponentInfoList()));
            detail.setFee(sumComponentAmount(ComponentsEnum.FEE, incomeComponentItem.getRepayComponentInfoList()));
            detail.setLateFee(sumComponentAmount(ComponentsEnum.LATE_FEE, incomeComponentItem.getRepayComponentInfoList()));
            detail.setInterest(sumComponentAmount(ComponentsEnum.INTEREST, incomeComponentItem.getRepayComponentInfoList()));
            detail.setWarrantyFee(sumComponentAmount(ComponentsEnum.WARRANTY_FEE, incomeComponentItem.getRepayComponentInfoList()));
            detail.setCompoundInterest(sumComponentAmount(ComponentsEnum.COMPOUND_INTEREST, incomeComponentItem.getRepayComponentInfoList()));
            detail.setEarlySettleFee(sumComponentAmount(ComponentsEnum.EARLY_SETTLE_FEE, incomeComponentItem.getRepayComponentInfoList()));
            detail.setAmcFee(sumComponentAmount(ComponentsEnum.AMC_FEE, incomeComponentItem.getRepayComponentInfoList()));
            //================拍拍贷API需求添加以下成分 start================
            detail.setChangePrinciple(sumChangeAmount(ComponentsEnum.PRINCIPAL, incomeComponentItem.getRepayComponentInfoList()));
            detail.setChangeFee(sumChangeAmount(ComponentsEnum.FEE, incomeComponentItem.getRepayComponentInfoList()));
            detail.setChangeInterest(sumChangeAmount(ComponentsEnum.INTEREST, incomeComponentItem.getRepayComponentInfoList()));
            detail.setChangeWarrantyFee(sumChangeAmount(ComponentsEnum.WARRANTY_FEE, incomeComponentItem.getRepayComponentInfoList()));
            detail.setChangeEarlySettleFee(sumChangeAmount(ComponentsEnum.EARLY_SETTLE_FEE, incomeComponentItem.getRepayComponentInfoList()));
            detail.setChangeAmcFee(sumChangeAmount(ComponentsEnum.AMC_FEE, incomeComponentItem.getRepayComponentInfoList()));
            //================拍拍贷API需求添加以下成分 end================



            detail.setDeductCreatedAt(deductBill.getCreateAt());
            detail.setDeductStartedAt(DateUtil.toDate(extInfo.getDeductStartedAt()));
            detail.setDeductEndedAt(DateUtil.toDate(extInfo.getDeductEndedAt()));
            detail.setRecordStartedAt(DateUtil.toDate(extInfo.getRecordStartedAt()));
            detail.setRecordEndedAt(DateUtil.toDate(extInfo.getRecordEndedAt()));
            detail.setDeductBillNo(deductBill.getDeductBillNo());
            detail.setRepayChannel(extInfo.getRepayChannel());
            detail.setPayChannel(deductBill.getPayChannel());
            detail.setPayType(deductBill.getPayType());
            detail.setDeductStatus(deductBill.getDeductStatus());
            detail.setDeductDesc(deductBill.getDeductStatus().getCaption());
            if (planDetailMap.containsKey(incomeComponentItem.getStagePlanNo())) {
                detail = mergeIntValue(planDetailMap.get(incomeComponentItem.getStagePlanNo()), detail);
            }
            planDetailMap.put(detail.getStagePlanNo(), detail);
        });
        return buildPlanRepayDetails(planDetailMap);
    }

    private Integer sumComponentAmount(ComponentsEnum componentsEnum, List<RepayComponentInfo> repayComponentInfoList) {
        return repayComponentInfoList.stream().filter(item -> componentsEnum == item.getComponentsEnum()).mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getRepayAmount(), 0)).sum();
    }

    /**
     * sum调整总金额
     * @param componentsEnum 成分
     * @param repayComponentInfoList 金额集合
     * @return 该成分的调整总额
     */
    private Integer sumChangeAmount(ComponentsEnum componentsEnum, List<RepayComponentInfo> repayComponentInfoList) {
        return repayComponentInfoList.stream().filter(item -> componentsEnum == item.getComponentsEnum()).mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getChangeAmount(), 0)).sum();
    }


    private RepayApply getRepayApply(String repayApplyNo, String bizSerial) {
        if (StringUtils.isNotBlank(repayApplyNo)) {
            return repayApplyService.getByRepayApplyNo(repayApplyNo, true);
        }
        if (StringUtils.isNotBlank(bizSerial)) {
            return repayApplyService.getByBizSerial(bizSerial, true);
        }
        return null;
    }

    /**
     * 获取扣款失败原因
     */
    private String fetchDeductErrorMsg(List<DeductBill> deductBills) {
        return deductBills.stream().filter(this::isBlearFailure).map(item -> item.fetchExtInfo().getMessage())
                .filter(StringUtils::isNotBlank).findAny().orElse(null);
    }

    private boolean isBlearFailure(DeductBill deductBill) {
        return deductBill.getDeductStatus() == DeductStatus.RECORD_FAILED
                || deductBill.getDeductStatus() == DeductStatus.DEDUCT_FAILED
                || deductBill.getDeductStatus() == DeductStatus.ABORTED;
    }

    public List<PlanRepayDetail> refreshRepayDetailFromDeductBill(List<DeductBill> deductBills) {
        Map<String, PlanRepayDetail> planDetailMap = Maps.newHashMap();
        for (DeductBill deductBill : deductBills) {
            DeductBillExtInfo extInfo = deductBill.getExtInfo();
            List<RepayDetailBo.RepayDetailPlan> repayDetails = extInfo.getRepayDetailList();
            if (repayDetails == null) {
                PlanRepayDetail detail = new PlanRepayDetail();
                detail.setStagePlanNo("-");
                detail.setDeductCreatedAt(deductBill.getCreateAt());
                detail.setDeductStartedAt(DateUtil.toDate(extInfo.getDeductStartedAt()));
                detail.setDeductEndedAt(DateUtil.toDate(extInfo.getDeductEndedAt()));
                detail.setRecordStartedAt(DateUtil.toDate(extInfo.getRecordStartedAt()));
                detail.setRecordEndedAt(DateUtil.toDate(extInfo.getRecordEndedAt()));
                detail.setDeductBillNo(deductBill.getDeductBillNo());
                detail.setRepayChannel(extInfo.getRepayChannel());
                detail.setPayChannel(deductBill.getPayChannel());
                detail.setPayType(deductBill.getPayType());
                detail.setDeductStatus(deductBill.getDeductStatus());
                detail.setDeductDesc(deductBill.getDeductDesc());
                planDetailMap.put(detail.getStagePlanNo(), detail);
                continue;
            }
            repayDetails.forEach(bo -> {
                PlanRepayDetail detail = new PlanRepayDetail();
                BeanUtils.copyProperties(bo, detail);
                detail.setEarlySettleFee(bo.getPrepaymentFee());
                detail.setCompoundInterest(bo.getCompoundInterest());
                detail.setDeductCreatedAt(deductBill.getCreateAt());
                detail.setDeductStartedAt(DateUtil.toDate(extInfo.getDeductStartedAt()));
                detail.setDeductEndedAt(DateUtil.toDate(extInfo.getDeductEndedAt()));
                detail.setRecordStartedAt(DateUtil.toDate(extInfo.getRecordStartedAt()));
                detail.setRecordEndedAt(DateUtil.toDate(extInfo.getRecordEndedAt()));
                detail.setDeductBillNo(deductBill.getDeductBillNo());
                detail.setRepayChannel(extInfo.getRepayChannel());
                detail.setPayChannel(deductBill.getPayChannel());
                detail.setPayType(deductBill.getPayType());
                detail.setDeductStatus(deductBill.getDeductStatus());
                detail.setDeductDesc(deductBill.getDeductDesc());
                detail.setRepayAmount(bo.getRealRepayAmount());
                if (planDetailMap.containsKey(bo.getStagePlanNo())) {
                    detail = mergeIntValue(planDetailMap.get(bo.getStagePlanNo()), detail);
                }
                planDetailMap.put(detail.getStagePlanNo(), detail);
            });
        }
        return buildPlanRepayDetails(planDetailMap);
    }


    private void unlockOrder(String repayApplyNo,String uid) {
        if(StringUtils.isNotBlank(repayApplyNo)){
            stageOrderUnlockCompensateHandler.unlock(repayApplyNo);
        }
    }

    /**
     * 轻资产同步还款申请提交 Vl3.2.0
     * 先提交再验码模式，支持业务流暂停
     */
    @Override
    public RepayApplySubmitOutput lightAssetSyncRepayBizFlow(RepayApplySubmitInput input, RepayApplySubmitReq req) {
        if (CollectionUtils.isEmpty(req.getStagePlanItemList())) {
            throw REExceptionUtils.newClientException(ErrorCode.LIGHT_ASSET_STAGE_ORDER_NOT_NULL);
        }
        String lockKey = String.format("repay:la_sync:lock:%s:%s", input.getUid(), req.getStagePlanItemList().get(0).getStageOrderNo());

        try {
            // 获取分布式锁
            distributedLock.lock(lockKey);

            // 还款申请是否重复提交
            RepayApply repayApply = repayApplyService.getByBizSerial(input.getBizSerial(), false);
            if (repayApply != null) {
                return buildRepayApplySubmitOutput(repayApply.getRepayApplyNo(), repayApply.getRepayStatus(),
                        ErrorCode.REPAY_APPLY_REDUNDANCY.getMsg());
            }

            List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = req.getStagePlanItemList();

            if (BooleanUtils.isTrue(configs.getRefreshLightAssetStage())) {
                refreshStagePlanNo(input, stagePlanItemList);
            }

            RepayApplyContext repayContext = getRepayApplyContext(input, stagePlanItemList, req);
            repayContext.getBo().setStagePlanItemList(input.getStagePlanItemList());

            try {
                // 使用 Vl3.2.0 业务流
                String bizSerial = req.getBizSerial();
                String bizKey = configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_2_0);
                SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                        .bizKey(bizKey)
                        .bizSerial(bizSerial)
                        .facts(new HashMap<>())
                        .build();
                BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> repayContext).getBizflowResp();

                // 处理业务流结果
                if (BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())
                        || BizFlowStatus.PAUSED.equals(bizflowResp.getResult())) {
                    // 成功/暂停：查询最新的 repay_apply（SUCCESS 和 PAUSED 统一处理）
                    RepayApply latestApply = repayApplyService.getByBizSerial(req.getBizSerial(), false);

                    if (latestApply == null) {
                        // 业务流说成功，但查不到记录 → 让上游重试（幂等会兜底）
                        RE_LOG.suppressWarn(null, LogPayLoad.of(
                                "业务流返回SUCCESS/PAUSED，但查询不到repay_apply记录，让上游重试", req));
                        throw REExceptionUtils.newServerException(ErrorCode.ERROR, "系统繁忙，请稍后重试");
                    }

                    // 统一返回（SUCCESS 时 verifyRequired=false, verifyMobile=null）
                    Map<String, String> extInfoMap = ConvertUtils.convertExtInfo(latestApply.getExtField());
                    return RepayApplySubmitOutput.builder()
                            .bizSerial(req.getBizSerial())
                            .repayApplyNo(latestApply.getRepayApplyNo())
                            .status(RepayStatus.PROCESSING)
                            .desc("还款处理中")
                            .verifyRequired(Boolean.parseBoolean(extInfoMap.getOrDefault(Constant.EXT_VERIFY_REQUIRED, Boolean.FALSE.toString())))
                            .verifyMobile(extInfoMap.get(Constant.EXT_VERIFY_MOBILE))
                            .build();
                } else {
                    // 业务流失败：查询 repay_apply 判断是否已创建
                    RepayApply failedApply = repayApplyService.getByBizSerial(req.getBizSerial(), false);
                    String failureDesc = repayApplyService.mappingRepayResultDesc(bizflowResp.getMessage());

                    if (failedApply != null) {
                        // 有记录：更新为 INIT_ABORT
                        RE_LOG.suppressWarn(null, LogPayLoad.of(
                                "还款申请提交出错「lightAssetSyncRepayBizFlow」: " + bizflowResp.getMessage(), req));
                        repayApplyService.initAbortByBizSerial(req.getBizSerial(), failureDesc);
                        return RepayApplySubmitOutput.builder()
                                .status(RepayStatus.INIT_ABORT)
                                .bizSerial(req.getBizSerial())
                                .repayApplyNo(failedApply.getRepayApplyNo())
                                .desc(failureDesc)
                                .code(repayContext.getCode())
                                .build();
                    } else {
                        // 无记录：让上游重试
                        RE_LOG.suppressWarn(null, LogPayLoad.of(
                                "业务流失败且未创建repay_apply记录，让上游重试: " + failureDesc, req));
                        throw REExceptionUtils.newServerException(ErrorCode.ERROR,
                                "系统异常，请稍后重试：" + failureDesc);
                    }
                }
            } catch (Exception ce) {
                log.warn("提交还款申请发生错误", ce);

                // 异常处理：查库判断
                RepayApply exceptionApply = repayApplyService.getByBizSerial(req.getBizSerial(), false);

                if (exceptionApply != null) {
                    // 有记录：更新为 INIT_ABORT 后返回
                    String errorDesc = ce.getMessage();
                    repayApplyService.initAbortByBizSerial(req.getBizSerial(), errorDesc);
                    return RepayApplySubmitOutput.builder()
                            .status(RepayStatus.INIT_ABORT)
                            .bizSerial(req.getBizSerial())
                            .repayApplyNo(exceptionApply.getRepayApplyNo())
                            .desc(errorDesc)
                            .code(repayContext.getCode())
                            .build();
                } else {
                    // 无记录：抛异常让上游重试（幂等会兜底）
                    throw ce;
                }
            }
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

}
