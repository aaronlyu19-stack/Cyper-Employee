package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.collect.Sets;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 扣款后置处理
 *
 * @author limingliang
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070030S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);
    /**
     * 未扣款状态
     */
    private static final Set<DeductStatus> INIT_SET = Sets.newHashSet(DeductStatus.INIT, DeductStatus.PRE_DEDUCT);
    /**
     * 模糊结束状态
     */
    private static final Set<DeductStatus> BLEAR_FINISH_SET = Sets.newHashSet(DeductStatus.DEDUCT_SUCCESS, DeductStatus.DEDUCT_FAILED, DeductStatus.ABORTED);

    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepayDataService repayDataService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070030S3;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo());
        checkDeductBillList(deductBillList);
        List<DeductBill> finishedDeductList = deductBillList.stream().filter(deductBill -> BLEAR_FINISH_SET.contains(deductBill.getDeductStatus())).collect(Collectors.toList());
        List<DeductBill> initList = deductBillList.stream().filter(deductBill -> INIT_SET.contains(deductBill.getDeductStatus())).collect(Collectors.toList());
        updateToDeductFailed(initList,finishedDeductList.stream().map(DeductBill::getRepaymentBillNo).distinct().collect(Collectors.toList()));
        return createSuccessProcessResult();
    }

    /**
     * 只需要保证置失败即可，不需要整体事务控制
     */
    private void updateToDeductFailed(List<DeductBill> initList,List<String> initRepaymentBillNoList) {

        for (DeductBill deductBill : initList) {
            deductBill.fetchExtInfo().setMessage("前序扣款失败时该单置失败");
            if(CollectionUtils.isNotEmpty(initRepaymentBillNoList) && initRepaymentBillNoList.contains(deductBill.getRepaymentBillNo())){
                deductBillService.updateSuccessAmountAndStatusAndExtInfo(deductBill.getDeductBillNo(), deductBill.getDeductAmount(), 0, DeductStatus.ABORTED, deductBill.fetchExtInfo());
                continue;
            }
            repayDataService.repayDeductBillAborted(deductBill);
        }
    }

    private void checkDeductBillList(List<DeductBill> deductBillList) {
        List<DeductBill> unFinishedList = deductBillList.stream().filter(deductBill -> !BLEAR_FINISH_SET.contains(deductBill.getDeductStatus())).collect(Collectors.toList());
        List<DeductBill> exceptList = unFinishedList.stream().filter(deductBill -> !INIT_SET.contains(deductBill.getDeductStatus())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(exceptList)) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR.getMsg(), exceptList));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR);
        }
    }
}
