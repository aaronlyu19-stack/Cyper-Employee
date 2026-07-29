package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.ProductGroupEnum;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyPayItem;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItem;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyPayItemMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyStagePlanItemMapper;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 还款申请 P020001S1 业务流处理服务，负责保存还款申请及其分期计划相关数据。
 *
 * @date：2019-08-02 15:35
 * @author：lujie
 */
@Builder
@Getter
@Setter
@Slf4j
public class RepayApplyBizFlowP020001S1ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private TRepayApplyMapper tRepayApplyMapper;
    @Autowired
    private TRepayApplyStagePlanItemMapper tRepayApplyStagePlanItemMapper;
    @Autowired
    private TRepayApplyPayItemMapper tRepayApplyPayItemMapper;
    @Autowired
    private LoanCoreQueryService loanCoreQueryService;
    @Autowired
    private ProductMappingService productMappingService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P020001S1;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        repayContext.setBo(RepayApplyBo.builder()
                .repayApplyDate(LocalDateTime.now())
                .build());
        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();
        List<String> stageOrderNoList = repayContext.getReq().getStageRepayApplyList().stream()
            .map(RepayApplyReq.StageRepayApply::getStageOrderNo).distinct().collect(Collectors.toList());
        List<String> stagePlanNoList = repayContext.getReq().getStageRepayApplyList().stream()
            .map(RepayApplyReq.StageRepayApply::getStagePlanNo).distinct().collect(Collectors.toList());

        stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayContext.getUid(), stageOrderNoList,
            stagePlanNoList, ContractQueryRangeEnum.BNP.getRange(),Lists.newArrayList(ProductGroupEnum.DCP_GROUP.name()), null,
            Lists.newArrayList(StageOrderStatus.LENDING, StageOrderStatus.EXCEED));

        // 判断分期必须属于同一个分期才可以还款
        AtomicReference<Integer> totalLeftAmt4CurrentRepay = new AtomicReference<>(0);

        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            List<String> billCycleList = stageOrderWrapper.getStagePlanList().stream()
                .map(StageOrderWrapper.StagePlan::getBillCycle).distinct().collect(Collectors.toList());
            // 每个订单的当前剩余应还款金额（仅就本次还款申请而言）
            totalLeftAmt4CurrentRepay.updateAndGet(v -> v + stageOrderWrapper.getStagePlanList().stream()
                .mapToInt(StageOrderWrapper.StagePlan::getLeftAmount).sum());

            if (CollectionUtils.isEmpty(billCycleList) || billCycleList.size() > 1) {
                throw REExceptionUtils.newClientException(ErrorCode.BILLS_NOT_EXIST_OR_NOT_SUPPORT,
                    stageOrderWrapper.getStageOrderNo());
            }
            stageOrderWrapper.setBillCycle(billCycleList.get(0));
        });

        // 如果本次还款金额大于涉及的分期的应还款金额，则还款提交报错
        if (totalLeftAmt4CurrentRepay.get().compareTo(repayContext.getReq().getRepayAmount()) < 0) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT,
                String.valueOf(repayContext.getReq().getRepayAmount()),
                String.valueOf(totalLeftAmt4CurrentRepay.get()));
        }

        refreshStageNo(repayContext.getReq().getStageRepayApplyList(), calcStagePlanList(stageOrderWrapperList));

        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = Maps.newHashMap();
        stageOrderWrapperList.stream().forEach(stageOrderWrapper -> {
            stageOrderWrapper.getStagePlanList().stream().forEach(stagePlan -> {
                stagePlanMap.putIfAbsent(stagePlan.getStagePlanNo(), stagePlan);
            });
        });
        repayContext.setStageOrderWrapperList(stageOrderWrapperList);
        repayContext.getBo().buildBoFromReq(repayContext.getReq());
        repayContext.getBo().setRepayApplyNo(UUID.randomUUID().toString());

        saveRepayApply(repayContext);
        return createSuccessProcessResult();
    }

    // @Transactional(rollbackFor = RuntimeException.class)
    public void saveRepayApply(RepayApplyContext repayContext) {
        TRepayApply record = new TRepayApply();
        BeanUtils.copyProperties(repayContext.getBo(), record);
        record.setCreateBy(CommonConst.REPAY_ENGINE);
        record.setUpdateBy(CommonConst.REPAY_ENGINE);
        record.setBizSerial(repayContext.getBizSerial());
        record.setRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        record.setRepayLockSerial(repayContext.getBo().getRepayApplyNo());
        record.setRepayType(repayContext.getBo().getRepayCategory().name());
        record.setRepayWay(repayContext.getBo().getRepayWay().name());
        record.setRepayStatus(repayContext.getBo().getRepayStatus().name());
        record.setStatusDesc(repayContext.getBo().getRepayStatus().getCaption());
        record.setExtField(safetyExtField(repayContext.getBo().getExtInfoMap()));
        tRepayApplyMapper.insertSelective(record);

        List<StagePlanItem> stagePlanItemList = repayContext.getBo().getStagePlanItemList();
        if (CollectionUtils.isNotEmpty(stagePlanItemList)) {
            List<TRepayApplyStagePlanItem> stagePlanItems = ConvertUtils.convert(stagePlanItemList, source -> {
                TRepayApplyStagePlanItem target = new TRepayApplyStagePlanItem();
                BeanUtils.copyProperties(source, target);
                target.setCreateBy(CommonConst.REPAY_ENGINE);
                target.setUpdateBy(CommonConst.REPAY_ENGINE);
                target.setRepayApplyNo(record.getRepayApplyNo());
                target.setUid(repayContext.getUid());
                return target;
            });
            tRepayApplyStagePlanItemMapper.insertBatch(stagePlanItems);
        }
        List<PayToolItem> payItemList = repayContext.getBo().getPayToolItemList();
        if (payItemList != null && payItemList.size() > 0) {
            List<TRepayApplyPayItem> payItems = ConvertUtils.convert(payItemList, source -> {
                TRepayApplyPayItem target = new TRepayApplyPayItem();
                BeanUtils.copyProperties(source, target);
                target.setPayAmount(source.getPayableAmount());
                target.setPayType(source.getPayType().name());
                target.setCreateBy(CommonConst.REPAY_ENGINE);
                target.setUpdateBy(CommonConst.REPAY_ENGINE);
                target.setRepayApplyNo(record.getRepayApplyNo());
                return target;
            });
            tRepayApplyPayItemMapper.insertBatch(payItems);
        }
    }

    private String safetyExtField(Map<String, String> repayContext) {
        if (MapUtils.isEmpty(repayContext)) {
            return "{}";
        }
        return JSON.toJSONString(repayContext);
    }

    private List<StageOrderWrapper.StagePlan> calcStagePlanList(List<StageOrderWrapper> stageOrderWrapperList) {
        return stageOrderWrapperList.stream().map(StageOrderWrapper::getStagePlanList).flatMap(Collection::stream)
            .collect(Collectors.toList());
    }

    /**
     * 上游不一定传入分期的StageNo，所以需要重新写入StageNo
     */
    @VisibleForTesting
    static void refreshStageNo(List<RepayApplyReq.StageRepayApply> targetList,
        List<StageOrderWrapper.StagePlan> sourceList) {
        if (CollectionUtils.isEmpty(targetList) || CollectionUtils.isEmpty(sourceList)) {
            return;
        }
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = sourceList.stream()
            .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        for (RepayApplyReq.StageRepayApply stagePlanReq : targetList) {
            StageOrderWrapper.StagePlan stagePlan = stagePlanMap.get(stagePlanReq.getStagePlanNo());
            if (stagePlan == null) {
                continue;
            }
            stagePlanReq.setStageNo(stagePlan.getStageNo());
        }
    }
}
