package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.adjustment.HeavyAssetAdjustmentService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 恢复额度
 * @author: wuqingwu
 * @create: 2023/09/11 17:20
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170039)
public class RepayApplyBizFlowPH170039ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private HeavyAssetAdjustmentService heavyAssetAdjustmentService;

    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170039;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repayContext.getBo().getCurrentRepaymentBillNo());
        if(deductBillList.stream().noneMatch(item -> DeductStatus.RECORD_SUCCESS == item.getDeductStatus())){
            return createSuccessProcessResult();
        }
        if(CollectionUtils.isEmpty(repayContext.getBo().getInComeComponentList())){
            return createPausedProcessResult(ErrorCode.REPAY_QUERY_LOANCORE_INCOME_DETAIL_ERROR.getMsg());
        }
        try {
            heavyAssetAdjustmentService.handleHeavyAssetAdjust(repayContext.getBo().getRepayApplyNo(), repayContext.getBo().getCurrentRepaymentBillNo(), repayContext.getUid(),repayContext.getBo().getInComeComponentList());
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("PH170039重资产额度恢复发生异常", repayContext.getBo().getRepayApplyNo()));
            return createPausedProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }
}
