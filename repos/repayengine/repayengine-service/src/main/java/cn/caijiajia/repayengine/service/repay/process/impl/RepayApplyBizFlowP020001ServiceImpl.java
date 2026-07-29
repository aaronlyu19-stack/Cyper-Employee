package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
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
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.util.ConvertUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.annotations.VisibleForTesting;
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
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 还款申请 P020001 业务流处理服务，负责保存还款申请及其分期计划相关数据。
 *
 * @date：2019-08-02 15:35
 * @author：lujie
 */
@Builder
@Getter
@Setter
@Slf4j
public class RepayApplyBizFlowP020001ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private TRepayApplyMapper tRepayApplyMapper;
    @Autowired
    private TRepayApplyStagePlanItemMapper tRepayApplyStagePlanItemMapper;
    @Autowired
    private TRepayApplyPayItemMapper tRepayApplyPayItemMapper;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;
    @Autowired
    private LoanClient loanClient;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P020001;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        if (CollectionUtils.isNotEmpty(repayContext.getReq().getStageRepayApplyList())) {
            List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailNoActByConditions(repayContext.getUid(), null, calcOrderList(repayContext.getReq().getStageRepayApplyList()), null);
            refreshStageNo(repayContext.getReq().getStageRepayApplyList(), calcStagePlanList(stageOrderWrapperList));
        }
        repayContext.setBo(RepayApplyBo.builder()
                .repayApplyDate(LocalDateTime.now())
                .build());

        repayContext.getBo().buildBoFromReq(repayContext.getReq());
        repayContext.getBo().setRepayApplyNo(repayContext.getBizSerial());
        saveRepayApply(repayContext);
        //添加还款视图埋点
        repayFlowTraceProxy.repayApplyRecord(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());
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
                target.setExtInfo(MapUtils.isEmpty(source.getExtInfoMap())?null:JSON.toJSONString(source.getExtInfoMap()));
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
        return stageOrderWrapperList.stream().map(StageOrderWrapper::getStagePlanList).flatMap(Collection::stream).collect(Collectors.toList());
    }

    private List<String> calcOrderList(List<RepayApplyReq.StageRepayApply> stageRepayApplyList) {
        return stageRepayApplyList.stream().map(RepayApplyReq.StageRepayApply::getStageOrderNo).distinct().collect(Collectors.toList());
    }

    /**
     * 上游不一定传入分期的StageNo，所以需要重新写入StageNo
     */
    //TODO 该方法可以清理，stageNo 在入口处搞定，避免重复
    @VisibleForTesting
    static void refreshStageNo(List<RepayApplyReq.StageRepayApply> targetList, List<StageOrderWrapper.StagePlan> sourceList) {
        if (CollectionUtils.isEmpty(targetList) || CollectionUtils.isEmpty(sourceList)) {
            return;
        }
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = sourceList.stream().collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        for (RepayApplyReq.StageRepayApply stagePlanReq : targetList) {
            StageOrderWrapper.StagePlan stagePlan = stagePlanMap.get(stagePlanReq.getStagePlanNo());
            if (stagePlan == null) {
                continue;
            }
            stagePlanReq.setStageNo(stagePlan.getStageNo());
        }
    }
}
