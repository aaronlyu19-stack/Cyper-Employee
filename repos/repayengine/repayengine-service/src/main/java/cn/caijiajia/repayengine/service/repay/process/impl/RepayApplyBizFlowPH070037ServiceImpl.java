package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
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
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @description: 获取入账明细
 * @author: wuqingwu
 * @create: 2021/08/30 14:39
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPH070037ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private LoanCoreQueryService loanCoreQueryService;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH070037;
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
        try {
            AtomicInteger earlySettleAmtTotal = new AtomicInteger(0);
            List<StagePlanRepayComponent> stagePlanRepayComponentList = loanCoreQueryService.queryIncomeDetailsByRepayApplyNo(repayContext.getBo().getRepayApplyNo(),earlySettleAmtTotal);
            if(CollectionUtils.isEmpty(stagePlanRepayComponentList)){
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION, repayContext.getBo().getRepayApplyNo());
            }
            List<String> deductBillNoList = deductBillList.stream().map(DeductBill::getDeductBillNo).collect(Collectors.toList());
            List<StagePlanRepayComponent> currStagePlanRepayComponentList = stagePlanRepayComponentList.stream().filter(item -> deductBillNoList.contains(item.getDeductBillNo())).collect(Collectors.toList());
            if(CollectionUtils.isEmpty(currStagePlanRepayComponentList)){
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION, repayContext.getBo().getRepayApplyNo());
            }
            if(earlySettleAmtTotal.get() > 0){
                repayApplyService.addExtInfoReduceAmount(repayContext.getBo().getRepayApplyNo(), Constant.REPAY_DEDUCTED_AMOUNT, earlySettleAmtTotal.get());
            }
            repayContext.getBo().setInComeComponentList(currStagePlanRepayComponentList);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("PH070037查询入账明细异常", repayContext.getBo().getRepayApplyNo()));
            return createPausedProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }
}