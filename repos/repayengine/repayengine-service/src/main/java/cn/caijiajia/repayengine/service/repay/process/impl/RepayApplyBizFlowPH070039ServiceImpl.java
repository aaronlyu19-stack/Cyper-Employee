package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.adjustment.HeavyAssetAdjustmentService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 重资产分期制调整额度
 * @author: wuqingwu
 * @create: 2021/08/30 15:05
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPH070039ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private HeavyAssetAdjustmentService heavyAssetAdjustmentService;

    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH070039;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        if(StringUtils.isNotBlank(repayContext.getSubBizSerial())){
            //仅处理当前流程应该处理的扣款单
            deductBillList = deductBillList.stream()
                    .filter(deductBill -> deductBill.getRepaymentBillNo().equals(repayContext.getSubBizSerial()))
                    .collect(Collectors.toList());
        }
        if(deductBillList.stream().noneMatch(item -> DeductStatus.RECORD_SUCCESS == item.getDeductStatus())){
            return createSuccessProcessResult();
        }
        if(CollectionUtils.isEmpty(repayContext.getBo().getInComeComponentList())){
            return createPausedProcessResult(ErrorCode.REPAY_QUERY_LOANCORE_INCOME_DETAIL_ERROR.getMsg());
        }
        try {
            heavyAssetAdjustmentService.handleHeavyAssetAdjust(repayContext.getBo().getRepayApplyNo(), repayContext.getSubBizSerial(), repayContext.getUid(),repayContext.getBo().getInComeComponentList());
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("PH070039重资产额度恢复发生异常", repayContext.getBo().getRepayApplyNo()));
            return createPausedProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }
}