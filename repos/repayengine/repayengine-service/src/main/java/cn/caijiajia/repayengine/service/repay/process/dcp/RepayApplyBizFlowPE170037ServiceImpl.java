package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 获取入账明细
 * @author: wuqingwu
 * @create: 2024/04/12 11:25
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170037)
public class RepayApplyBizFlowPE170037ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private LoanCoreQueryService loanCoreQueryService;


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170037;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repayContext.getBo().getCurrentRepaymentBillNo());
        if(deductBillList.stream().noneMatch(item -> DeductStatus.RECORD_SUCCESS == item.getDeductStatus())){
            return createSuccessProcessResult();
        }
        try {
            List<StagePlanRepayComponent> stagePlanRepayComponentList = loanCoreQueryService.queryIncomeDetailsByRepayApplyNo(repayContext.getBo().getRepayApplyNo(),null);
            if(CollectionUtils.isEmpty(stagePlanRepayComponentList)){
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION, repayContext.getBo().getRepayApplyNo());
            }
            List<String> deductBillNoList = deductBillList.stream().map(DeductBill::getDeductBillNo).collect(Collectors.toList());
            List<StagePlanRepayComponent> currStagePlanRepayComponentList = stagePlanRepayComponentList.stream().filter(item -> deductBillNoList.contains(item.getDeductBillNo())).collect(Collectors.toList());
            if(CollectionUtils.isEmpty(currStagePlanRepayComponentList)){
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION, repayContext.getBo().getRepayApplyNo());
            }
            repayContext.getBo().setInComeComponentList(currStagePlanRepayComponentList);
            return createSuccessProcessResult();
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("PE170037查询入账明细异常", repayContext.getBo().getRepayApplyNo()));
            return createPausedProcessResult(e.getMessage());
        }
    }

}
