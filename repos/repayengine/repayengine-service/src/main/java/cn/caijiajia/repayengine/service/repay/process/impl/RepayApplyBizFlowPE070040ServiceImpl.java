package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.adjustment.NHeavyAssetAdjustmentService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 还享花额度恢复
 * @author: wuqingwu
 * @create: 2021/08/16 19:49
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPE070040ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private NHeavyAssetAdjustmentService nHeavyAssetAdjustmentService;

    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070040;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        if(deductBillList.stream().noneMatch(item -> DeductStatus.RECORD_SUCCESS == item.getDeductStatus())){
            return createSuccessProcessResult();
        }
        try {
            nHeavyAssetAdjustmentService.handleEnjoyAdjust(repayContext.getBo().getRepayApplyNo(), repayContext.getUid(),repayContext.getBo().getInComeComponentList());
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("PE070040还享花额度恢复发生异常", repayContext.getBo().getRepayApplyNo()));
            return createPausedProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }
}
